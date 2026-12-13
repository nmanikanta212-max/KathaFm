package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceFormFactor {
    COMPACT,   // Phones (< 600dp)
    MEDIUM,    // Tablets portrait, foldables unfolded, car dashboards (600dp..839dp)
    EXPANDED   // Tablets landscape, laptops, ChromeOS, desktop displays (>= 840dp)
}

@Immutable
data class AdaptiveMetrics(
    val formFactor: DeviceFormFactor = DeviceFormFactor.COMPACT,
    val isLandscape: Boolean = false,
    val availableWidth: Dp = 412.dp,
    val availableHeight: Dp = 915.dp
) {
    val isCompact: Boolean get() = formFactor == DeviceFormFactor.COMPACT
    val isMedium: Boolean get() = formFactor == DeviceFormFactor.MEDIUM
    val isExpanded: Boolean get() = formFactor == DeviceFormFactor.EXPANDED
    val isWideScreen: Boolean get() = formFactor != DeviceFormFactor.COMPACT

    val gridColumns: Int
        get() = when (formFactor) {
            DeviceFormFactor.COMPACT -> 1
            DeviceFormFactor.MEDIUM -> 2
            DeviceFormFactor.EXPANDED -> 3
        }

    val cardSize: Dp
        get() = when (formFactor) {
            DeviceFormFactor.COMPACT -> 114.dp
            DeviceFormFactor.MEDIUM -> 136.dp
            DeviceFormFactor.EXPANDED -> 150.dp
        }
}

fun calculateAdaptiveMetrics(maxWidth: Dp, maxHeight: Dp): AdaptiveMetrics {
    val factor = when {
        maxWidth >= 840.dp -> DeviceFormFactor.EXPANDED
        maxWidth >= 600.dp -> DeviceFormFactor.MEDIUM
        else -> DeviceFormFactor.COMPACT
    }
    return AdaptiveMetrics(
        formFactor = factor,
        isLandscape = maxWidth > maxHeight,
        availableWidth = maxWidth,
        availableHeight = maxHeight
    )
}

val LocalAdaptiveMetrics = staticCompositionLocalOf { AdaptiveMetrics() }
