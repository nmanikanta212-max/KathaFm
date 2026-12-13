package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KathaDao {
    @Query("SELECT * FROM series ORDER BY lastPlayedAt DESC")
    fun observeAllSeries(): Flow<List<SeriesEntity>>

    @Query("SELECT * FROM series WHERE id = :seriesId LIMIT 1")
    fun observeSeriesById(seriesId: String): Flow<SeriesEntity?>

    @Query("SELECT COUNT(*) FROM series")
    suspend fun countSeries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeriesList(items: List<SeriesEntity>)

    @Update
    suspend fun updateSeries(item: SeriesEntity)

    @Query("UPDATE series SET inMyList = :inMyList WHERE id = :seriesId")
    suspend fun setInMyList(seriesId: String, inMyList: Boolean)

    @Query("UPDATE series SET isDownloaded = :downloaded WHERE id = :seriesId")
    suspend fun setSeriesDownloaded(seriesId: String, downloaded: Boolean)

    @Query("UPDATE series SET inHistory = :inHistory WHERE id = :seriesId")
    suspend fun setInHistory(seriesId: String, inHistory: Boolean)

    @Query("UPDATE series SET isLiked = :liked, likesCount = :likesCount WHERE id = :seriesId")
    suspend fun setSeriesLiked(seriesId: String, liked: Boolean, likesCount: Int)

    @Query("UPDATE series SET currentEpisode = :episodeNum, progressFraction = :progress, inHistory = 1, lastPlayedAt = :timestamp WHERE id = :seriesId")
    suspend fun updateSeriesPlayback(seriesId: String, episodeNum: Int, progress: Float, timestamp: Long)

    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId ORDER BY episodeNumber ASC")
    fun observeEpisodesForSeries(seriesId: String): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE id = :episodeId LIMIT 1")
    suspend fun getEpisodeById(episodeId: String): EpisodeEntity?

    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId AND episodeNumber = :episodeNumber LIMIT 1")
    suspend fun getEpisodeByNumber(seriesId: String, episodeNumber: Int): EpisodeEntity?

    @Query("SELECT * FROM episodes WHERE isDownloaded = 1 ORDER BY seriesId, episodeNumber")
    fun observeDownloadedEpisodes(): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(items: List<EpisodeEntity>)

    @Query("UPDATE episodes SET isLocked = 0 WHERE id = :episodeId")
    suspend fun unlockEpisode(episodeId: String)

    @Query("UPDATE episodes SET isDownloaded = :downloaded WHERE id = :episodeId")
    suspend fun setEpisodeDownloaded(episodeId: String, downloaded: Boolean)

    @Query("UPDATE episodes SET isDownloaded = :downloaded WHERE seriesId = :seriesId AND isLocked = 0")
    suspend fun setUnlockedEpisodesDownloaded(seriesId: String, downloaded: Boolean)

    @Query("SELECT COUNT(*) FROM episodes WHERE seriesId = :seriesId AND isDownloaded = 1")
    suspend fun countDownloadedEpisodesForSeries(seriesId: String): Int

    @Query("UPDATE episodes SET isSaved = :saved WHERE id = :episodeId")
    suspend fun setEpisodeSaved(episodeId: String, saved: Boolean)

    @Query("SELECT COUNT(*) FROM episodes WHERE seriesId = :seriesId AND isSaved = 1")
    suspend fun countSavedEpisodesForSeries(seriesId: String): Int

    @Query("UPDATE series SET savedEpisodesCount = :count WHERE id = :seriesId")
    suspend fun updateSavedEpisodesCount(seriesId: String, count: Int)

    @Query("UPDATE episodes SET listenedSeconds = :seconds WHERE id = :episodeId")
    suspend fun updateEpisodeProgress(episodeId: String, seconds: Int)

    @Query("SELECT * FROM profiles ORDER BY isPrimary DESC, name ASC")
    fun observeProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(items: List<UserProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :profileId AND isPrimary = 0")
    suspend fun deleteProfile(profileId: String)

    @Query("UPDATE profiles SET coinBalance = MAX(0, coinBalance + :delta) WHERE id = :profileId")
    suspend fun adjustCoins(profileId: String, delta: Int)

    @Query("UPDATE profiles SET streakDays = streakDays + 1 WHERE id = :profileId")
    suspend fun incrementStreak(profileId: String)

    @Query("UPDATE profiles SET totalMinutesListened = totalMinutesListened + :minutes WHERE id = :profileId")
    suspend fun addListeningMinutes(profileId: String, minutes: Int)

    @Query("SELECT * FROM series WHERE id = :seriesId LIMIT 1")
    suspend fun getSeriesById(seriesId: String): SeriesEntity?

    @Query("SELECT * FROM profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileById(profileId: String): UserProfileEntity?

    @Query("SELECT * FROM streak_days WHERE year = :year AND month = :month ORDER BY dayOfMonth ASC")
    fun observeStreakMonth(year: Int, month: Int): Flow<List<StreakDayEntity>>

    @Query("SELECT COUNT(*) FROM streak_days")
    suspend fun countStreakDays(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreakDays(items: List<StreakDayEntity>)

    @Query("UPDATE streak_days SET completed = 1 WHERE dayKey = :dayKey")
    suspend fun markStreakDayCompleted(dayKey: String)

    @Query("SELECT * FROM coin_transactions ORDER BY timestamp DESC")
    fun observeTransactions(): Flow<List<CoinTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CoinTransactionEntity)

    @Query("DELETE FROM coin_transactions")
    suspend fun clearTransactions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<CoinTransactionEntity>)
}
