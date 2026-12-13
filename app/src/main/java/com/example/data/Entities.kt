package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey val id: String,
    val title: String,
    val localizedTitle: String,
    val author: String,
    val genre: String,
    val language: String,
    val tagsCsv: String,
    val synopsis: String,
    val playsLabel: String,
    val rating: Float,
    val totalEpisodes: Int,
    val currentEpisode: Int,
    val progressFraction: Float,
    val isFeaturedHero: Boolean = false,
    val isNewArrival: Boolean = false,
    val isTrailer: Boolean = false,
    val isTopPick: Boolean = false,
    val popularRank: Int = 0,
    val isCompleted: Boolean = false,
    val isTopRated: Boolean = false,
    val inMyList: Boolean = false,
    val isDownloaded: Boolean = false,
    val inHistory: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val savedEpisodesCount: Int = 0,
    val coverVariant: Int = 0,
    val tintHex: Long = 0xFFE91E63,
    val likesCount: Int = 264,
    val isLiked: Boolean = false,
    val licenseInfo: String = "Public Domain (CC0) • 100% Free"
) {
    val displayTitle: String
        get() = if (localizedTitle.isNotBlank()) "$title | $localizedTitle" else title

    val tags: List<String>
        get() = tagsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val seriesId: String,
    val episodeNumber: Int,
    val title: String,
    val durationSeconds: Int,
    val listenedSeconds: Int = 0,
    val isLocked: Boolean = false,
    val coinCost: Int = 0,
    val isDownloaded: Boolean = false,
    val isSaved: Boolean = false,
    val scriptText: String
)

@Entity(tableName = "profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarStyle: Int,
    val avatarColorHex: Long,
    val isPrimary: Boolean = false,
    val isJoined: Boolean = true,
    val streakDays: Int = 565,
    val coinBalance: Int = 10,
    val premiumMinutesLeft: Int = 300,
    val premiumExpiry: String = "FREE FOREVER • CC0",
    val totalMinutesListened: Int = 1420
)

@Entity(tableName = "streak_days")
data class StreakDayEntity(
    @PrimaryKey val dayKey: String,
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val completed: Boolean,
    val rewardCoins: Int,
    val isJackpotDay: Boolean = false
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val coinsDelta: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String
)

data class AppLanguageOption(
    val code: String,
    val nativeLabel: String,
    val englishName: String
)

data class CoinPackItem(
    val id: String,
    val coins: Int,
    val freeCoins: Int,
    val goldProExtraCoins: Int,
    val costLabel: String,
    val bonusBadge: String,
    val isRecommended: Boolean
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class TriviaQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val rewardCoins: Int
)

enum class LibraryTab(val label: String) {
    HISTORY("History"),
    ADDED_BY_ME("Added by me"),
    DOWNLOADS("Downloads"),
    MY_EPISODES("My episodes")
}

enum class SortOption(val label: String) {
    RECENT_ACTIVITY("Recent Activity"),
    TITLE_AZ("Title A–Z"),
    MOST_PLAYED("Progress")
}
