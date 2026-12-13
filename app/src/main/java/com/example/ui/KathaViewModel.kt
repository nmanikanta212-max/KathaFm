package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoinPackItem
import com.example.data.CoinTransactionEntity
import com.example.data.EpisodeEntity
import com.example.data.KathaCloudRepository
import com.example.data.KathaDatabase
import com.example.data.KathaRepository
import com.example.data.LibraryTab
import com.example.data.SeriesEntity
import com.example.data.SortOption
import com.example.data.StreakDayEntity
import com.example.data.UserPreferences
import com.example.data.UserPrefsRepository
import com.example.data.UserProfileEntity
import com.example.player.AudioDramaPlayer
import com.example.player.AudioPlayerState
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class KathaViewModel(
    application: Application,
    val userId: String,
    val userDisplayName: String?,
    val userEmail: String?
) : AndroidViewModel(application) {

    private val database = KathaDatabase.getInstance(application)
    private val prefsRepo = UserPrefsRepository(application)
    private val cloudRepo = KathaCloudRepository(application)
    private val repository = KathaRepository(database.kathaDao(), prefsRepo, cloudRepo, userId)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val allSeries: StateFlow<List<SeriesEntity>> = repository.allSeries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProfiles: StateFlow<List<UserProfileEntity>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userPreferences: StateFlow<UserPreferences> = repository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val transactions: StateFlow<List<CoinTransactionEntity>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedEpisodes: StateFlow<List<EpisodeEntity>> = repository.downloadedEpisodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<UserProfileEntity?> = combine(
        allProfiles,
        userPreferences
    ) { profiles, prefs ->
        profiles.find { it.id == prefs.activeProfileId } ?: profiles.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLibraryTab = MutableStateFlow(LibraryTab.HISTORY)
    val selectedLibraryTab: StateFlow<LibraryTab> = _selectedLibraryTab.asStateFlow()

    private val _librarySort = MutableStateFlow(SortOption.RECENT_ACTIVITY)
    val librarySort: StateFlow<SortOption> = _librarySort.asStateFlow()

    private val _streakYearMonth = MutableStateFlow(2026 to 12)
    val streakYearMonth: StateFlow<Pair<Int, Int>> = _streakYearMonth.asStateFlow()

    val streakDays: StateFlow<List<StreakDayEntity>> = _streakYearMonth
        .flatMapLatest { (year, month) -> repository.observeStreakMonth(year, month) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showLanguageModal = MutableStateFlow(false)
    val showLanguageModal: StateFlow<Boolean> = _showLanguageModal.asStateFlow()

    private val _showFullPlayer = MutableStateFlow(false)
    val showFullPlayer: StateFlow<Boolean> = _showFullPlayer.asStateFlow()

    private val _showCarMode = MutableStateFlow(false)
    val showCarMode: StateFlow<Boolean> = _showCarMode.asStateFlow()

    private var isClaimingStreak = false
    private var isProcessingAdReward = false

    private val player = AudioDramaPlayer(
        context = application,
        scope = viewModelScope,
        onProgressTick = { seriesId, episodeId, epNum, seconds, duration ->
            viewModelScope.launch {
                val profId = activeProfile.value?.id ?: "profile_primary"
                repository.updatePlaybackProgress(seriesId, episodeId, epNum, seconds, duration, profId)
            }
        },
        onEpisodeCompleted = {
            viewModelScope.launch {
                if (userPreferences.value.autoPlayNext) {
                    playNextEpisode()
                }
            }
        }
    )

    val playerState: StateFlow<AudioPlayerState> = player.state

    init {
        viewModelScope.launch {
            repository.ensureSeeded(userDisplayName, userEmail)
            repository.startCloudSync(viewModelScope)
            val savedPrefs = repository.userPreferences.first()
            player.setSpeed(savedPrefs.playbackSpeed)
            // Initialize mini-player with Ep13 - Cunning Idea from Count of Obsidian (Public Domain Adaptation)
            val seriesList = repository.allSeries.first()
            val defaultSeries = seriesList.find { it.id == "count_of_obsidian" } ?: seriesList.firstOrNull()
            if (defaultSeries != null) {
                val ep = repository.getEpisodeByNumber(defaultSeries.id, 13)
                    ?: repository.observeEpisodes(defaultSeries.id).first().firstOrNull()
                if (ep != null) {
                    player.loadTrack(defaultSeries, ep, autoPlay = false)
                }
            }
        }
    }

    fun observeSeries(seriesId: String): Flow<SeriesEntity?> = repository.observeSeries(seriesId)

    fun observeEpisodes(seriesId: String): Flow<List<EpisodeEntity>> = repository.observeEpisodes(seriesId)

    fun openLanguageModal() { _showLanguageModal.value = true }
    fun closeLanguageModal() { _showLanguageModal.value = false }

    fun openFullPlayer() {
        if (playerState.value.series == null || playerState.value.episode == null) {
            _toastMessage.tryEmit("Select an audio series to start listening")
            return
        }
        _showFullPlayer.value = true
    }

    fun closeFullPlayer() { _showFullPlayer.value = false }

    fun openCarMode() {
        if (playerState.value.series == null || playerState.value.episode == null) {
            _toastMessage.tryEmit("Play any series first to enter Car Drive Mode")
            return
        }
        _showFullPlayer.value = false
        _showCarMode.value = true
    }

    fun closeCarMode() { _showCarMode.value = false }

    fun selectLanguage(language: String) {
        viewModelScope.launch {
            repository.setLanguage(language)
            _showLanguageModal.value = false
            _toastMessage.tryEmit("Language set to $language")
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectLibraryTab(tab: LibraryTab) {
        _selectedLibraryTab.value = tab
    }

    fun cycleLibrarySort() {
        val all = SortOption.entries
        val nextIndex = (all.indexOf(_librarySort.value) + 1) % all.size
        _librarySort.value = all[nextIndex]
    }

    fun changeStreakMonth(delta: Int) {
        val (year, month) = _streakYearMonth.value
        val nextMonth = (month + delta).coerceIn(11, 12)
        _streakYearMonth.value = year to nextMonth
    }

    fun claimTodayStreak() {
        if (isClaimingStreak) return
        viewModelScope.launch {
            isClaimingStreak = true
            try {
                val profile = activeProfile.value ?: return@launch
                val nextUnclaimed = streakDays.value.firstOrNull { !it.completed }
                if (nextUnclaimed != null) {
                    repository.claimStreakDay(nextUnclaimed.dayKey, nextUnclaimed.rewardCoins, profile.id)
                    _toastMessage.tryEmit("+${nextUnclaimed.rewardCoins} coins! Day ${profile.streakDays + 1} streak synced!")
                } else {
                    _toastMessage.tryEmit("All streak days for this month are already claimed!")
                }
            } finally {
                isClaimingStreak = false
            }
        }
    }

    fun playSeries(series: SeriesEntity, openPlayer: Boolean = false) {
        viewModelScope.launch {
            val episodes = repository.observeEpisodes(series.id).first()
            val target = episodes.find { it.episodeNumber == series.currentEpisode && !it.isLocked }
                ?: episodes.firstOrNull { !it.isLocked }
                ?: return@launch
            player.loadTrack(series, target, autoPlay = true)
            if (openPlayer) {
                _showFullPlayer.value = true
            }
            val profId = activeProfile.value?.id ?: "profile_primary"
            repository.updatePlaybackProgress(
                series.id,
                target.id,
                target.episodeNumber,
                target.listenedSeconds.coerceAtLeast(1),
                target.durationSeconds,
                profId
            )
        }
    }

    fun playEpisode(series: SeriesEntity, episode: EpisodeEntity, openPlayer: Boolean = true) {
        viewModelScope.launch {
            if (episode.isLocked) {
                val profile = activeProfile.value ?: return@launch
                val unlocked = repository.unlockEpisode(episode, profile.id, profile.coinBalance)
                if (!unlocked) {
                    _toastMessage.tryEmit("Need ${episode.coinCost} coins to unlock. Visit My Store or Earn Free Coins!")
                    return@launch
                }
                _toastMessage.tryEmit("Unlocked Ep${episode.episodeNumber} (-${episode.coinCost} coins)")
            }
            val refreshed = repository.getEpisodeByNumber(series.id, episode.episodeNumber) ?: episode
            player.loadTrack(series, refreshed, autoPlay = true)
            if (openPlayer && !_showCarMode.value) {
                _showFullPlayer.value = true
            }
            val profId = activeProfile.value?.id ?: "profile_primary"
            repository.updatePlaybackProgress(
                series.id,
                refreshed.id,
                refreshed.episodeNumber,
                refreshed.listenedSeconds.coerceAtLeast(1),
                refreshed.durationSeconds,
                profId
            )
        }
    }

    fun showMessage(message: String) {
        _toastMessage.tryEmit(message)
    }

    fun togglePlayPause() = player.togglePlayPause()
    fun seekTo(seconds: Int) = player.seekTo(seconds)
    fun seekBy(deltaSeconds: Int) = player.seekBy(deltaSeconds)
    fun toggleMute() = player.toggleMute()
    fun setSleepTimer(minutes: Int?) {
        player.setSleepTimer(minutes)
        _toastMessage.tryEmit(if (minutes == null) "Sleep timer off" else "Sleep timer set for $minutes min")
    }

    fun setPlaybackSpeed(speed: Float) {
        player.setSpeed(speed)
        viewModelScope.launch { repository.setPlaybackSpeed(speed) }
    }

    fun playNextEpisode() {
        viewModelScope.launch {
            val currentSeries = playerState.value.series ?: return@launch
            val currentEp = playerState.value.episode ?: return@launch
            val nextEp = repository.getEpisodeByNumber(currentSeries.id, currentEp.episodeNumber + 1)
            if (nextEp != null) {
                playEpisode(currentSeries, nextEp, openPlayer = false)
            } else {
                _toastMessage.tryEmit("You've reached the latest episode!")
            }
        }
    }

    fun playPreviousEpisode() {
        viewModelScope.launch {
            val currentSeries = playerState.value.series ?: return@launch
            val currentEp = playerState.value.episode ?: return@launch
            val prevEp = repository.getEpisodeByNumber(currentSeries.id, currentEp.episodeNumber - 1)
            if (prevEp != null) {
                playEpisode(currentSeries, prevEp, openPlayer = false)
            } else {
                player.seekTo(0)
            }
        }
    }

    fun toggleMyList(series: SeriesEntity) {
        viewModelScope.launch {
            repository.toggleMyList(series)
            _toastMessage.tryEmit(
                if (!series.inMyList) "Added '${series.title}' to My List"
                else "Removed '${series.title}' from My List"
            )
        }
    }

    fun toggleSeriesDownload(series: SeriesEntity) {
        viewModelScope.launch {
            repository.toggleSeriesDownload(series)
            _toastMessage.tryEmit(
                if (!series.isDownloaded) "Downloaded '${series.title}' for offline listening"
                else "Removed download for '${series.title}'"
            )
        }
    }

    fun toggleEpisodeDownload(episode: EpisodeEntity) {
        if (episode.isLocked && !episode.isDownloaded) {
            _toastMessage.tryEmit("Unlock Ep${episode.episodeNumber} (${episode.coinCost} coins) before downloading")
            return
        }
        viewModelScope.launch {
            repository.toggleEpisodeDownload(episode)
            _toastMessage.tryEmit(
                if (!episode.isDownloaded) "Episode ${episode.episodeNumber} downloaded"
                else "Removed episode ${episode.episodeNumber} download"
            )
        }
    }

    fun toggleEpisodeSaved(episode: EpisodeEntity) {
        viewModelScope.launch {
            repository.toggleEpisodeSaved(episode)
            _toastMessage.tryEmit(
                if (!episode.isSaved) "Saved Episode ${episode.episodeNumber} to My Episodes"
                else "Removed Episode ${episode.episodeNumber} from My Episodes"
            )
        }
    }

    fun removeFromHistory(series: SeriesEntity) {
        viewModelScope.launch {
            repository.removeFromHistory(series.id)
            _toastMessage.tryEmit("Removed '${series.title}' from History")
        }
    }

    fun toggleLike(series: SeriesEntity) {
        viewModelScope.launch { repository.toggleLike(series) }
    }

    fun switchProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            repository.setActiveProfile(profile.id)
            _toastMessage.tryEmit("Switched to ${profile.name}'s profile")
        }
    }

    fun addOrUpdateProfile(existing: UserProfileEntity?, name: String, colorHex: Long) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val profile = existing?.copy(name = cleanName, avatarColorHex = colorHex, isJoined = true)
                ?: UserProfileEntity(
                    id = "profile_${UUID.randomUUID().toString().take(8)}",
                    name = cleanName,
                    avatarStyle = (1..4).random(),
                    avatarColorHex = colorHex,
                    isPrimary = false,
                    isJoined = true,
                    streakDays = 1,
                    coinBalance = 15,
                    premiumMinutesLeft = 300
                )
            repository.saveProfile(profile)
            _toastMessage.tryEmit(if (existing == null) "Created profile '$cleanName'" else "Updated profile '$cleanName'")
        }
    }

    fun deleteProfile(profile: UserProfileEntity) {
        if (profile.isPrimary) return
        viewModelScope.launch {
            repository.deleteProfile(profile.id)
            if (userPreferences.value.activeProfileId == profile.id) {
                repository.setActiveProfile("profile_primary")
            }
            _toastMessage.tryEmit("Deleted profile '${profile.name}'")
        }
    }

    fun dismissReminderBanner() {
        viewModelScope.launch { repository.dismissReminder() }
    }

    fun claimCoinPack(pack: CoinPackItem) {
        viewModelScope.launch {
            val profile = activeProfile.value ?: return@launch
            val totalCoins = pack.coins + pack.freeCoins + pack.goldProExtraCoins
            repository.addCoins(
                profile.id,
                totalCoins,
                "Free Reward Bundle (${pack.coins}+${pack.freeCoins}+${pack.goldProExtraCoins})",
                "PACK"
            )
            _toastMessage.tryEmit("Added $totalCoins free coins to your cloud wallet!")
        }
    }

    fun redeemPromoCode(code: String): Boolean {
        val normalized = code.trim().uppercase()
        val reward = when (normalized) {
            "KATHA50", "FREE50", "WELCOME" -> 50
            "GOLD100", "BONUS100" -> 100
            "STREAK25" -> 25
            else -> 0
        }
        return if (reward > 0) {
            viewModelScope.launch {
                val profile = activeProfile.value ?: return@launch
                repository.addCoins(profile.id, reward, "Promo Code: $normalized", "PROMO")
                _toastMessage.tryEmit("Promo '$normalized' applied! +$reward coins added.")
            }
            true
        } else {
            _toastMessage.tryEmit("Invalid code. Try KATHA50 or GOLD100")
            false
        }
    }

    fun rewardQuizCoins(amount: Int, label: String) {
        viewModelScope.launch {
            val profile = activeProfile.value ?: return@launch
            repository.addCoins(profile.id, amount, label, "REWARD")
            _toastMessage.tryEmit("+$amount free coins earned!")
        }
    }

    fun completeWatchedAd() {
        if (isProcessingAdReward) return
        viewModelScope.launch {
            isProcessingAdReward = true
            try {
                val profile = activeProfile.value ?: return@launch
                val prefs = userPreferences.value
                if (prefs.adsWatchedToday >= 13) {
                    _toastMessage.tryEmit("Daily limit of 13 ads reached!")
                    return@launch
                }
                val nextCount = prefs.adsWatchedToday + 1
                repository.setAdsWatchedToday(nextCount)
                repository.addCoins(profile.id, 1, "Watched Ad #$nextCount (1 Ad = 1 Coin)", "AD_REWARD")
                val message = when (nextCount) {
                    1 -> "Ad #1 complete! +1 coin added to your cloud wallet."
                    7 -> "Ad #7 complete! +1 coin added — Claim your 10-Coin Bonus!"
                    13 -> "Ad #13 complete! +1 coin added — Claim your 20-Coin Bonus!"
                    else -> "Ad #$nextCount complete! +1 coin added ($nextCount/13)."
                }
                _toastMessage.tryEmit(message)
            } finally {
                isProcessingAdReward = false
            }
        }
    }

    fun claimAdMilestone(milestoneAds: Int) {
        if (isProcessingAdReward) return
        viewModelScope.launch {
            isProcessingAdReward = true
            try {
                val profile = activeProfile.value ?: return@launch
                val prefs = userPreferences.value
                when (milestoneAds) {
                    7 -> {
                        if (prefs.adsWatchedToday < 7) {
                            _toastMessage.tryEmit("Watch ${7 - prefs.adsWatchedToday} more ads to unlock 10 coins!")
                            return@launch
                        }
                        if (prefs.claimedAdMilestone7) return@launch
                        repository.markAdMilestoneClaimed(7)
                        repository.addCoins(profile.id, 10, "7 Ads Milestone Bonus", "AD_MILESTONE")
                        _toastMessage.tryEmit("7 Ads Milestone claimed! +10 coins added!")
                    }
                    13 -> {
                        if (prefs.adsWatchedToday < 13) {
                            _toastMessage.tryEmit("Watch ${13 - prefs.adsWatchedToday} more ads to unlock 20 coins!")
                            return@launch
                        }
                        if (prefs.claimedAdMilestone13) return@launch
                        repository.markAdMilestoneClaimed(13)
                        repository.addCoins(profile.id, 20, "13 Ads Milestone Bonus", "AD_MILESTONE")
                        _toastMessage.tryEmit("13 Ads Milestone claimed! +20 coins added!")
                    }
                }
            } finally {
                isProcessingAdReward = false
            }
        }
    }

    fun resetDailyAds() {
        viewModelScope.launch {
            repository.resetDailyAds()
            _toastMessage.tryEmit("Daily Watch & Earn ads reset (0/13).")
        }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoPlayNext(enabled) }
    }

    fun setDownloadWifiOnly(enabled: Boolean) {
        viewModelScope.launch { repository.setDownloadWifiOnly(enabled) }
    }

    fun setAudioQuality(quality: String) {
        viewModelScope.launch { repository.setAudioQuality(quality) }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
