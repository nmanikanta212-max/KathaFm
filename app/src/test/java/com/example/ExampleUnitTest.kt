package com.example

import androidx.compose.ui.unit.dp
import com.example.data.KathaSeedData
import com.example.ui.components.formatDuration
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.calculateAdaptiveMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun seedDataContainsFeaturedHeroAndEpisodes() {
        val series = KathaSeedData.initialSeries()
        assertTrue("Expected non-empty catalog", series.size >= 24)
        assertTrue("Expected featured hero series", series.any { it.isFeaturedHero })
        assertTrue(
            "Every series must include a transparent Public Domain / CC0 license",
            series.all { it.licenseInfo.contains("100% Free") && (it.licenseInfo.contains("Public Domain") || it.licenseInfo.contains("CC0")) }
        )
        val episodes = KathaSeedData.initialEpisodes(series)
        assertEquals(series.size * 10, episodes.size)
        val ep13 = episodes.find { it.seriesId == "count_of_obsidian" && it.episodeNumber == 13 }
        assertEquals("Cunning Idea", ep13?.title)
    }

    @Test
    fun streakSeedHasJackpotInTwoDaysInitially() {
        val decDays = KathaSeedData.initialStreakDays().filter { it.year == 2026 && it.month == 12 }
        val nextUnclaimed = decDays.first { !it.completed }
        val nextJackpot = decDays.first { !it.completed && it.isJackpotDay }
        assertEquals(13, nextUnclaimed.dayOfMonth)
        assertEquals(15, nextJackpot.dayOfMonth)
        assertEquals(2, nextJackpot.dayOfMonth - nextUnclaimed.dayOfMonth)
    }

    @Test
    fun formatDurationHandlesNormalAndNegativeValues() {
        assertEquals("00:00", formatDuration(-5))
        assertEquals("00:00", formatDuration(0))
        assertEquals("03:05", formatDuration(185))
        assertEquals("10:30", formatDuration(630))
    }

    @Test
    fun supportedLanguagesAndCoinPacksAreValid() {
        assertEquals(17, KathaSeedData.supportedLanguages.size)
        assertTrue(KathaSeedData.coinPacks.all { it.coins > 0 && it.costLabel == "FREE" })
        assertTrue(KathaSeedData.triviaQuestions.all { it.correctIndex in it.options.indices })
    }

    @Test
    fun watchAdsPreferencesStartAtZeroAndUnclaimed() {
        val prefs = com.example.data.UserPreferences()
        assertEquals(0, prefs.adsWatchedToday)
        assertEquals(false, prefs.claimedAdMilestone7)
        assertEquals(false, prefs.claimedAdMilestone13)
    }

    @Test
    fun adaptiveMetricsClassifyPhoneTabletLaptopAndCarScreens() {
        val phone = calculateAdaptiveMetrics(maxWidth = 412.dp, maxHeight = 915.dp)
        assertEquals(DeviceFormFactor.COMPACT, phone.formFactor)
        assertEquals(false, phone.isWideScreen)
        assertEquals(false, phone.isLandscape)

        val tablet = calculateAdaptiveMetrics(maxWidth = 720.dp, maxHeight = 1024.dp)
        assertEquals(DeviceFormFactor.MEDIUM, tablet.formFactor)
        assertEquals(true, tablet.isWideScreen)
        assertTrue(tablet.cardSize > phone.cardSize)

        val laptop = calculateAdaptiveMetrics(maxWidth = 1280.dp, maxHeight = 800.dp)
        assertEquals(DeviceFormFactor.EXPANDED, laptop.formFactor)
        assertEquals(true, laptop.isWideScreen)
        assertEquals(true, laptop.isLandscape)
        assertEquals(3, laptop.gridColumns)
        assertTrue(laptop.cardSize > tablet.cardSize)
    }

    @Test
    fun coverDrawableForVariantHandlesNegativeAndWrapAroundValues() {
        val v0 = com.example.ui.components.coverDrawableForVariant(0)
        val v3 = com.example.ui.components.coverDrawableForVariant(3)
        assertEquals(v3, com.example.ui.components.coverDrawableForVariant(-1))
        assertEquals(v0, com.example.ui.components.coverDrawableForVariant(4))
        assertEquals(v0, com.example.ui.components.coverDrawableForVariant(-4))
    }
}
