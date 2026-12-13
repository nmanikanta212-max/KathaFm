package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class KathaRepository(
    private val dao: KathaDao,
    private val prefs: UserPrefsRepository,
    private val cloud: KathaCloudRepository,
    private val userId: String
) {
    val allSeries: Flow<List<SeriesEntity>> = dao.observeAllSeries()
    val allProfiles: Flow<List<UserProfileEntity>> = dao.observeProfiles()
    val transactions: Flow<List<CoinTransactionEntity>> = dao.observeTransactions()
    val downloadedEpisodes: Flow<List<EpisodeEntity>> = dao.observeDownloadedEpisodes()
    val userPreferences: Flow<UserPreferences> = prefs.preferencesFlow

    fun observeSeries(seriesId: String): Flow<SeriesEntity?> = dao.observeSeriesById(seriesId)

    fun observeEpisodes(seriesId: String): Flow<List<EpisodeEntity>> =
        dao.observeEpisodesForSeries(seriesId)

    fun observeStreakMonth(year: Int, month: Int): Flow<List<StreakDayEntity>> =
        dao.observeStreakMonth(year, month)

    suspend fun ensureSeeded(displayName: String?, email: String?) {
        // 1. Ensure immediate local Room availability for zero-lag playback
        if (dao.countSeries() == 0) {
            val series = KathaSeedData.initialSeries()
            dao.insertSeriesList(series)
            dao.insertEpisodes(KathaSeedData.initialEpisodes(series))
        }
        if (dao.countProfiles() == 0) {
            val cleanName = displayName?.trim()?.take(24).takeIf { !it.isNullOrBlank() } ?: "Listener"
            val profiles = KathaSeedData.initialProfiles().map { p ->
                if (p.isPrimary) p.copy(name = cleanName) else p
            }
            dao.insertProfiles(profiles)
        }
        if (dao.countStreakDays() == 0) {
            dao.insertStreakDays(KathaSeedData.initialStreakDays())
            dao.insertTransaction(
                CoinTransactionEntity(
                    title = "Welcome Cloud Sync Bonus (100% Free Catalog)",
                    coinsDelta = 15,
                    category = "STREAK"
                )
            )
        }

        // 2. Ensure cloud Firestore catalog & per-user records are seeded
        cloud.ensureCloudCatalogAndUserSeeded(userId, displayName, email)
    }

    fun startCloudSync(scope: CoroutineScope) {
        // Sync cloud catalog metadata updates
        scope.launch {
            cloud.observeCatalogSeries().collect { cloudSeriesList ->
                if (cloudSeriesList.isEmpty()) return@collect
                val merged = cloudSeriesList.map { dto ->
                    val existing = dao.getSeriesById(dto.id)
                    SeriesEntity(
                        id = dto.id,
                        title = dto.title,
                        localizedTitle = dto.localizedTitle,
                        author = dto.author,
                        genre = dto.genre,
                        language = dto.language,
                        tagsCsv = dto.tagsCsv,
                        synopsis = dto.synopsis,
                        playsLabel = dto.playsLabel,
                        rating = dto.rating.toFloat(),
                        totalEpisodes = dto.totalEpisodes,
                        currentEpisode = existing?.currentEpisode ?: 1,
                        progressFraction = existing?.progressFraction ?: 0f,
                        isFeaturedHero = dto.featuredHero,
                        isNewArrival = dto.newArrival,
                        isTrailer = dto.trailer,
                        isTopPick = dto.topPick,
                        popularRank = dto.popularRank,
                        isCompleted = dto.completed,
                        isTopRated = dto.topRated,
                        inMyList = existing?.inMyList ?: false,
                        isDownloaded = existing?.isDownloaded ?: false,
                        inHistory = existing?.inHistory ?: false,
                        lastPlayedAt = existing?.lastPlayedAt ?: 0L,
                        savedEpisodesCount = existing?.savedEpisodesCount ?: 0,
                        coverVariant = dto.coverVariant,
                        tintHex = dto.tintHex,
                        likesCount = dto.likesCount,
                        isLiked = existing?.isLiked ?: false,
                        licenseInfo = dto.licenseInfo
                    )
                }
                dao.insertSeriesList(merged)
            }
        }

        // Sync user account preferences & daily ad progress
        scope.launch {
            cloud.observeUserAccount(userId).collect { account ->
                if (account == null) return@collect
                prefs.setLanguage(account.selectedLanguage)
                prefs.setActiveProfile(account.activeProfileId)
                prefs.setReminderDismissed(account.reminderDismissed)
                prefs.setPlaybackSpeed(account.playbackSpeed.toFloat())
                prefs.setAutoPlayNext(account.autoPlayNext)
                prefs.setDownloadWifiOnly(account.downloadWifiOnly)
                prefs.setAudioQuality(account.audioQuality)
                prefs.setAdsWatchedToday(account.adsWatchedToday)
                if (account.claimedAdMilestone7) prefs.markAdMilestoneClaimed(7)
                if (account.claimedAdMilestone13) prefs.markAdMilestoneClaimed(13)
            }
        }

        // Sync family listener profiles
        scope.launch {
            cloud.observeProfiles(userId).collect { cloudProfiles ->
                if (cloudProfiles.isEmpty()) return@collect
                val entities = cloudProfiles.map { dto ->
                    UserProfileEntity(
                        id = dto.id,
                        name = dto.name,
                        avatarStyle = dto.avatarStyle,
                        avatarColorHex = dto.avatarColorHex,
                        isPrimary = dto.primary,
                        isJoined = dto.joined,
                        streakDays = dto.streakDays,
                        coinBalance = dto.coinBalance,
                        premiumMinutesLeft = dto.premiumMinutesLeft,
                        premiumExpiry = dto.premiumExpiry,
                        totalMinutesListened = dto.totalMinutesListened
                    )
                }
                dao.insertProfiles(entities)
            }
        }

        // Sync per-user library states (myList, history, progress, likes, downloads)
        scope.launch {
            cloud.observeLibrary(userId).collect { entries ->
                entries.forEach { dto ->
                    val local = dao.getSeriesById(dto.seriesId) ?: return@forEach
                    dao.updateSeries(
                        local.copy(
                            currentEpisode = dto.currentEpisode,
                            progressFraction = dto.progressFraction.toFloat(),
                            inMyList = dto.inMyList,
                            isDownloaded = dto.downloaded,
                            inHistory = dto.inHistory,
                            isLiked = dto.liked,
                            savedEpisodesCount = dto.savedEpisodesCount,
                            lastPlayedAt = dto.lastPlayedAt
                        )
                    )
                }
            }
        }

        // Sync per-user episode unlock / download / bookmark / playback progress
        scope.launch {
            cloud.observeEpisodeStates(userId).collect { states ->
                states.forEach { dto ->
                    val local = dao.getEpisodeById(dto.id) ?: return@forEach
                    if (dto.unlocked && local.isLocked) dao.unlockEpisode(dto.id)
                    if (dto.downloaded != local.isDownloaded) dao.setEpisodeDownloaded(dto.id, dto.downloaded)
                    if (dto.saved != local.isSaved) dao.setEpisodeSaved(dto.id, dto.saved)
                    if (dto.listenedSeconds > local.listenedSeconds) {
                        dao.updateEpisodeProgress(dto.id, dto.listenedSeconds)
                    }
                }
            }
        }

        // Sync streak calendar days
        scope.launch {
            cloud.observeStreaks(userId).collect { days ->
                if (days.isEmpty()) return@collect
                dao.insertStreakDays(
                    days.map { dto ->
                        StreakDayEntity(
                            dayKey = dto.id,
                            year = dto.year,
                            month = dto.month,
                            dayOfMonth = dto.dayOfMonth,
                            completed = dto.completed,
                            rewardCoins = dto.rewardCoins,
                            isJackpotDay = dto.jackpotDay
                        )
                    }
                )
            }
        }

        // Sync append-only coin transaction history
        scope.launch {
            cloud.observeTransactions(userId).collect { cloudTxs ->
                if (cloudTxs.isEmpty()) return@collect
                dao.clearTransactions()
                dao.insertTransactions(
                    cloudTxs.sortedByDescending { it.timestampMs }.map { dto ->
                        CoinTransactionEntity(
                            title = dto.title,
                            coinsDelta = dto.coinsDelta,
                            timestamp = dto.timestampMs,
                            category = dto.category
                        )
                    }
                )
            }
        }
    }

    suspend fun toggleMyList(series: SeriesEntity) {
        val next = !series.inMyList
        dao.setInMyList(series.id, next)
        cloud.syncLibraryEntry(userId, series.copy(inMyList = next))
    }

    suspend fun toggleSeriesDownload(series: SeriesEntity) {
        val nextDownloaded = !series.isDownloaded
        dao.setSeriesDownloaded(series.id, nextDownloaded)
        dao.setUnlockedEpisodesDownloaded(series.id, nextDownloaded)
        cloud.syncLibraryEntry(userId, series.copy(isDownloaded = nextDownloaded))
    }

    suspend fun removeFromHistory(seriesId: String) {
        dao.setInHistory(seriesId, false)
        dao.getSeriesById(seriesId)?.let { cloud.syncLibraryEntry(userId, it) }
    }

    suspend fun toggleLike(series: SeriesEntity) {
        val nextLiked = !series.isLiked
        val nextCount = if (nextLiked) series.likesCount + 1 else (series.likesCount - 1).coerceAtLeast(0)
        dao.setSeriesLiked(series.id, nextLiked, nextCount)
        cloud.syncLibraryEntry(userId, series.copy(isLiked = nextLiked, likesCount = nextCount))
    }

    suspend fun updatePlaybackProgress(
        seriesId: String,
        episodeId: String,
        episodeNumber: Int,
        listenedSeconds: Int,
        durationSeconds: Int,
        profileId: String
    ) {
        val fraction = (listenedSeconds.toFloat() / durationSeconds.coerceAtLeast(1)).coerceIn(0.02f, 1f)
        val now = System.currentTimeMillis()
        dao.updateEpisodeProgress(episodeId, listenedSeconds)
        dao.updateSeriesPlayback(seriesId, episodeNumber, fraction, now)
        if (listenedSeconds > 0 && listenedSeconds % 60 == 0) {
            dao.addListeningMinutes(profileId, 1)
            dao.getProfileById(profileId)?.let { cloud.upsertProfile(userId, it) }
        }
        // Throttle cloud playback writes to start of episode or every 15s
        if (listenedSeconds <= 2 || listenedSeconds % 15 == 0) {
            dao.getSeriesById(seriesId)?.let { cloud.syncLibraryEntry(userId, it) }
            dao.getEpisodeById(episodeId)?.let { cloud.syncEpisodeState(userId, it) }
        }
    }

    suspend fun getEpisodeByNumber(seriesId: String, episodeNumber: Int): EpisodeEntity? =
        dao.getEpisodeByNumber(seriesId, episodeNumber)

    suspend fun unlockEpisode(episode: EpisodeEntity, profileId: String, currentCoins: Int): Boolean {
        if (!episode.isLocked) return true
        if (currentCoins < episode.coinCost) return false
        dao.adjustCoins(profileId, -episode.coinCost)
        dao.unlockEpisode(episode.id)
        val txTitle = "Unlocked Ep${episode.episodeNumber} - ${episode.title}"
        dao.insertTransaction(
            CoinTransactionEntity(
                title = txTitle,
                coinsDelta = -episode.coinCost,
                category = "UNLOCK"
            )
        )
        dao.getProfileById(profileId)?.let { cloud.upsertProfile(userId, it) }
        dao.getEpisodeById(episode.id)?.let { cloud.syncEpisodeState(userId, it) }
        cloud.recordTransaction(userId, txTitle, -episode.coinCost, "UNLOCK")
        return true
    }

    suspend fun toggleEpisodeDownload(episode: EpisodeEntity) {
        val next = !episode.isDownloaded
        dao.setEpisodeDownloaded(episode.id, next)
        val count = dao.countDownloadedEpisodesForSeries(episode.seriesId)
        dao.setSeriesDownloaded(episode.seriesId, count > 0)
        cloud.syncEpisodeState(userId, episode.copy(isDownloaded = next))
        dao.getSeriesById(episode.seriesId)?.let { cloud.syncLibraryEntry(userId, it) }
    }

    suspend fun toggleEpisodeSaved(episode: EpisodeEntity) {
        val next = !episode.isSaved
        dao.setEpisodeSaved(episode.id, next)
        val count = dao.countSavedEpisodesForSeries(episode.seriesId)
        dao.updateSavedEpisodesCount(episode.seriesId, count)
        cloud.syncEpisodeState(userId, episode.copy(isSaved = next))
        dao.getSeriesById(episode.seriesId)?.let { cloud.syncLibraryEntry(userId, it) }
    }

    suspend fun addCoins(profileId: String, amount: Int, title: String, category: String) {
        dao.adjustCoins(profileId, amount)
        dao.insertTransaction(
            CoinTransactionEntity(
                title = title,
                coinsDelta = amount,
                category = category
            )
        )
        dao.getProfileById(profileId)?.let { cloud.upsertProfile(userId, it) }
        cloud.recordTransaction(userId, title, amount, category)
    }

    suspend fun claimStreakDay(dayKey: String, rewardCoins: Int, profileId: String) {
        dao.markStreakDayCompleted(dayKey)
        dao.incrementStreak(profileId)
        cloud.markStreakDayCompleted(userId, dayKey)
        addCoins(profileId, rewardCoins, "Streak Check-in Bonus", "STREAK")
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile)
        cloud.upsertProfile(userId, profile)
    }

    suspend fun deleteProfile(profileId: String) {
        dao.deleteProfile(profileId)
        cloud.deleteProfile(userId, profileId)
    }

    suspend fun setLanguage(language: String) {
        prefs.setLanguage(language)
        cloud.updateUserPreferences(userId, mapOf("selectedLanguage" to language))
    }

    suspend fun setActiveProfile(profileId: String) {
        prefs.setActiveProfile(profileId)
        cloud.updateUserPreferences(userId, mapOf("activeProfileId" to profileId))
    }

    suspend fun dismissReminder() {
        prefs.setReminderDismissed(true)
        cloud.updateUserPreferences(userId, mapOf("reminderDismissed" to true))
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        prefs.setPlaybackSpeed(speed)
        cloud.updateUserPreferences(userId, mapOf("playbackSpeed" to speed.toDouble()))
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        prefs.setAutoPlayNext(enabled)
        cloud.updateUserPreferences(userId, mapOf("autoPlayNext" to enabled))
    }

    suspend fun setDownloadWifiOnly(enabled: Boolean) {
        prefs.setDownloadWifiOnly(enabled)
        cloud.updateUserPreferences(userId, mapOf("downloadWifiOnly" to enabled))
    }

    suspend fun setAudioQuality(quality: String) {
        prefs.setAudioQuality(quality)
        cloud.updateUserPreferences(userId, mapOf("audioQuality" to quality))
    }

    suspend fun setAdsWatchedToday(count: Int) {
        val clamped = count.coerceIn(0, 13)
        prefs.setAdsWatchedToday(clamped)
        cloud.updateUserPreferences(userId, mapOf("adsWatchedToday" to clamped))
    }

    suspend fun markAdMilestoneClaimed(milestoneAds: Int) {
        prefs.markAdMilestoneClaimed(milestoneAds)
        val field = when (milestoneAds) {
            7 -> "claimedAdMilestone7"
            13 -> "claimedAdMilestone13"
            else -> return
        }
        cloud.updateUserPreferences(userId, mapOf(field to true))
    }

    suspend fun resetDailyAds() {
        prefs.resetDailyAds()
        cloud.updateUserPreferences(
            userId,
            mapOf(
                "adsWatchedToday" to 0,
                "claimedAdMilestone7" to false,
                "claimedAdMilestone13" to false
            )
        )
    }
}
