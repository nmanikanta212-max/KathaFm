package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kathaPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kathafm_prefs")

data class UserPreferences(
    val selectedLanguage: String = "తెలుగు",
    val activeProfileId: String = "profile_primary",
    val reminderDismissed: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val autoPlayNext: Boolean = true,
    val downloadWifiOnly: Boolean = true,
    val audioQuality: String = "High (320 kbps)",
    val adsWatchedToday: Int = 0,
    val claimedAdMilestone7: Boolean = false,
    val claimedAdMilestone13: Boolean = false
)

class UserPrefsRepository(private val context: Context) {
    private object Keys {
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val REMINDER_DISMISSED = booleanPreferencesKey("reminder_dismissed")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val DOWNLOAD_WIFI_ONLY = booleanPreferencesKey("download_wifi_only")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val ADS_WATCHED_TODAY = intPreferencesKey("ads_watched_today")
        val CLAIMED_AD_MILESTONE_7 = booleanPreferencesKey("claimed_ad_milestone_7")
        val CLAIMED_AD_MILESTONE_13 = booleanPreferencesKey("claimed_ad_milestone_13")
    }

    val preferencesFlow: Flow<UserPreferences> = context.kathaPrefsDataStore.data.map { prefs ->
        UserPreferences(
            selectedLanguage = prefs[Keys.SELECTED_LANGUAGE] ?: "తెలుగు",
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: "profile_primary",
            reminderDismissed = prefs[Keys.REMINDER_DISMISSED] ?: false,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            downloadWifiOnly = prefs[Keys.DOWNLOAD_WIFI_ONLY] ?: true,
            audioQuality = prefs[Keys.AUDIO_QUALITY] ?: "High (320 kbps)",
            adsWatchedToday = prefs[Keys.ADS_WATCHED_TODAY] ?: 0,
            claimedAdMilestone7 = prefs[Keys.CLAIMED_AD_MILESTONE_7] ?: false,
            claimedAdMilestone13 = prefs[Keys.CLAIMED_AD_MILESTONE_13] ?: false
        )
    }

    suspend fun setLanguage(language: String) {
        context.kathaPrefsDataStore.edit { it[Keys.SELECTED_LANGUAGE] = language }
    }

    suspend fun setActiveProfile(profileId: String) {
        context.kathaPrefsDataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = profileId }
    }

    suspend fun setReminderDismissed(dismissed: Boolean) {
        context.kathaPrefsDataStore.edit { it[Keys.REMINDER_DISMISSED] = dismissed }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.kathaPrefsDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.kathaPrefsDataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    }

    suspend fun setDownloadWifiOnly(enabled: Boolean) {
        context.kathaPrefsDataStore.edit { it[Keys.DOWNLOAD_WIFI_ONLY] = enabled }
    }

    suspend fun setAudioQuality(quality: String) {
        context.kathaPrefsDataStore.edit { it[Keys.AUDIO_QUALITY] = quality }
    }

    suspend fun setAdsWatchedToday(count: Int) {
        context.kathaPrefsDataStore.edit { it[Keys.ADS_WATCHED_TODAY] = count.coerceIn(0, 13) }
    }

    suspend fun markAdMilestoneClaimed(milestoneAds: Int) {
        context.kathaPrefsDataStore.edit {
            when (milestoneAds) {
                7 -> it[Keys.CLAIMED_AD_MILESTONE_7] = true
                13 -> it[Keys.CLAIMED_AD_MILESTONE_13] = true
            }
        }
    }

    suspend fun resetDailyAds() {
        context.kathaPrefsDataStore.edit {
            it[Keys.ADS_WATCHED_TODAY] = 0
            it[Keys.CLAIMED_AD_MILESTONE_7] = false
            it[Keys.CLAIMED_AD_MILESTONE_13] = false
        }
    }
}
