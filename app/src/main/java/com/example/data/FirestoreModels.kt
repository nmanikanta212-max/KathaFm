package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CatalogSeriesDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val localizedTitle: String = "",
    val author: String = "",
    val genre: String = "",
    val language: String = "తెలుగు",
    val tagsCsv: String = "",
    val synopsis: String = "",
    val playsLabel: String = "1.0M",
    val rating: Double = 4.8,
    val totalEpisodes: Int = 10,
    val coverVariant: Int = 0,
    val tintHex: Long = 0xFFE91E63,
    val likesCount: Int = 0,
    val featuredHero: Boolean = false,
    val newArrival: Boolean = false,
    val trailer: Boolean = false,
    val topPick: Boolean = false,
    val popularRank: Int = 0,
    val completed: Boolean = false,
    val topRated: Boolean = false,
    val licenseInfo: String = "Public Domain (CC0) • 100% Free",
    val freePublicDomain: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogEpisodeDto(
    @DocumentId val id: String = "",
    val seriesId: String = "",
    val episodeNumber: Int = 1,
    val title: String = "",
    val durationSeconds: Int = 180,
    val lockedByDefault: Boolean = false,
    val coinCost: Int = 0,
    val scriptText: String = "",
    val freePublicDomain: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAccountDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Listener",
    val email: String = "",
    val selectedLanguage: String = "తెలుగు",
    val activeProfileId: String = "profile_primary",
    val reminderDismissed: Boolean = false,
    val playbackSpeed: Double = 1.0,
    val autoPlayNext: Boolean = true,
    val downloadWifiOnly: Boolean = true,
    val audioQuality: String = "High (320 kbps)",
    val adsWatchedToday: Int = 0,
    val claimedAdMilestone7: Boolean = false,
    val claimedAdMilestone13: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ListenerProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Listener",
    val avatarStyle: Int = 0,
    val avatarColorHex: Long = 0xFF3A2D4F,
    val primary: Boolean = false,
    val joined: Boolean = true,
    val streakDays: Int = 0,
    val coinBalance: Int = 10,
    val premiumMinutesLeft: Int = 300,
    val premiumExpiry: String = "FREE FOREVER • CC0",
    val totalMinutesListened: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserLibraryEntryDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val seriesId: String = "",
    val currentEpisode: Int = 1,
    val progressFraction: Double = 0.0,
    val inMyList: Boolean = false,
    val downloaded: Boolean = false,
    val inHistory: Boolean = false,
    val liked: Boolean = false,
    val savedEpisodesCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserEpisodeStateDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val seriesId: String = "",
    val unlocked: Boolean = true,
    val downloaded: Boolean = false,
    val saved: Boolean = false,
    val listenedSeconds: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserStreakDayDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val year: Int = 2026,
    val month: Int = 12,
    val dayOfMonth: Int = 1,
    val completed: Boolean = false,
    val rewardCoins: Int = 2,
    val jackpotDay: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinTransactionDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val coinsDelta: Int = 0,
    val category: String = "REWARD",
    val timestampMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
