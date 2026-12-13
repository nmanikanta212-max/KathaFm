package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.coverDrawableForVariant
import com.example.ui.theme.BonusGreen
import com.example.ui.theme.BonusGreenDark
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PremiumPurple
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun WatchAdsQuickStoreCard(
    adsWatched: Int,
    claimed7: Boolean,
    claimed13: Boolean,
    onWatchAdClick: () -> Unit,
    onOpenEarnScreen: () -> Unit
) {
    val hasClaimableBonus = (adsWatched >= 7 && !claimed7) || (adsWatched >= 13 && !claimed13)

    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onOpenEarnScreen)
            .testTag("store_watch_ads_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CoinGold.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = Icons.Default.OndemandVideo,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Watch Ads & Earn Free Coins",
                        style = MaterialTheme.typography.titleSmall,
                        color = CoinGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1 Ad = 1 Coin  •  7 Ads = 10 Coins  •  13 Ads = 20 Coins",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Earn Free Coins",
                    tint = CoinGold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { (adsWatched.toFloat() / 13f).coerceIn(0f, 1f) },
                color = CoinGold,
                trackColor = SubtleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (hasClaimableBonus) "Bonus Milestone Ready to Claim!" else "$adsWatched / 13 Ads watched today",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasClaimableBonus) BonusGreen else TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Button(
                    onClick = if (hasClaimableBonus || adsWatched >= 13) onOpenEarnScreen else onWatchAdClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasClaimableBonus) BonusGreen else CoinGold,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("store_quick_watch_ad_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasClaimableBonus) "Claim Bonus" else if (adsWatched < 13) "Watch Ad" else "View All",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun WatchAndEarnMilestoneSection(
    adsWatched: Int,
    claimed7: Boolean,
    claimed13: Boolean,
    countdownLabel: String,
    onWatchAdClick: () -> Unit,
    onClaimMilestone: (Int) -> Unit,
    onResetDailyAds: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "Watch and earn",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = CoinGold.copy(alpha = 0.16f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "$adsWatched / 13 Ads Today",
                    style = MaterialTheme.typography.labelMedium,
                    color = CoinGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("watch_and_earn_panel")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Watch short audio drama promos to earn instant coins & milestone chests:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Track 0..13
                LinearProgressIndicator(
                    progress = { (adsWatched.toFloat() / 13f).coerceIn(0f, 1f) },
                    color = CoinGold,
                    trackColor = CardSurfaceHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 3 Milestone Cards: 1 Ad -> 1 Coin, 7 Ads -> 10 Coins, 13 Ads -> 20 Coins
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdMilestoneTile(
                        adsRequired = 1,
                        rewardCoins = 1,
                        adsWatched = adsWatched,
                        isClaimed = adsWatched >= 1,
                        isAutoReward = true,
                        onClaim = {},
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milestone_tile_1")
                    )
                    AdMilestoneTile(
                        adsRequired = 7,
                        rewardCoins = 10,
                        adsWatched = adsWatched,
                        isClaimed = claimed7,
                        isAutoReward = false,
                        onClaim = { onClaimMilestone(7) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milestone_tile_7")
                    )
                    AdMilestoneTile(
                        adsRequired = 13,
                        rewardCoins = 20,
                        adsWatched = adsWatched,
                        isClaimed = claimed13,
                        isAutoReward = false,
                        onClaim = { onClaimMilestone(13) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milestone_tile_13")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (adsWatched < 13) {
                    Button(
                        onClick = onWatchAdClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("watch_ad_primary_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Watch Ad #${adsWatched + 1}  •  Earn +1 Coin",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Surface(
                        color = CardSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Daily limit reached (13/13)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BonusGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Next reset in $countdownLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            OutlinedButton(
                                onClick = onResetDailyAds,
                                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("reset_daily_ads_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset",
                                    tint = CoinGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", color = CoinGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdMilestoneTile(
    adsRequired: Int,
    rewardCoins: Int,
    adsWatched: Int,
    isClaimed: Boolean,
    isAutoReward: Boolean,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlocked = adsWatched >= adsRequired
    val canClaim = unlocked && !isClaimed && !isAutoReward

    val borderColor = when {
        canClaim -> BonusGreen
        isClaimed -> CoinGold.copy(alpha = 0.7f)
        else -> SubtleBorder
    }
    val bgColor = when {
        canClaim -> BonusGreenDark.copy(alpha = 0.65f)
        isClaimed -> CoinGoldDeep.copy(alpha = 0.22f)
        else -> CardSurfaceHigh
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier.clickable(enabled = canClaim, onClick = onClaim)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (adsRequired == 1) "1 Ad" else "$adsRequired Ads",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$rewardCoins",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = if (rewardCoins == 1) "Coin" else "Coins",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = CoinGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            when {
                isClaimed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Claimed",
                            tint = BonusGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isAutoReward) "Earned" else "Claimed",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = BonusGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                canClaim -> {
                    Surface(
                        color = BonusGreen,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "CLAIM",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${adsWatched.coerceAtMost(adsRequired)}/$adsRequired",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardedAdPlayerDialog(
    adNumber: Int,
    onCompleted: () -> Unit,
    onDismissWithoutReward: () -> Unit
) {
    val totalSeconds = 5
    var secondsRemaining by remember { mutableIntStateOf(totalSeconds) }
    val promoTitles = listOf(
        "Surya Kavacham - New Season" to "Discover this 100% free CC0 epic saga in Spatial Stereo Audio.",
        "Count of Obsidian" to "Episode 14 drops tonight — unlock with your free earned coins!",
        "Kaveri Vaibhavam" to "Immerse yourself in this copyright-free royal family audio drama.",
        "Chronicles of 2500 AD" to "Experience public-domain sci-fi audio cinema from the year 2500."
    )
    val (promoTitle, promoDesc) = promoTitles[(adNumber - 1).coerceAtLeast(0) % promoTitles.size]

    LaunchedEffect(Unit) {
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
        }
    }

    val rewardReady = secondsRemaining == 0
    val progress = ((totalSeconds - secondsRemaining).toFloat() / totalSeconds).coerceIn(0f, 1f)

    val metrics = LocalAdaptiveMetrics.current
    val heroHeight = if (metrics.isLandscape) 168.dp else 250.dp

    Dialog(
        onDismissRequest = {
            if (rewardReady) onCompleted() else onDismissWithoutReward()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg.copy(alpha = 0.94f))
                .padding(20.dp)
                .testTag("rewarded_ad_dialog")
        ) {
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroHeight)
                    ) {
                        Image(
                            painter = painterResource(id = coverDrawableForVariant(adNumber - 1)),
                            contentDescription = promoTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ObsidianBg.copy(alpha = 0.72f),
                                            Color.Transparent,
                                            ObsidianBg.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )

                        // Top AD badge & Close/Timer
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Surface(
                                color = ObsidianBg.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "AD #$adNumber  •  ${if (rewardReady) "REWARD READY" else "${secondsRemaining}s LEFT"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rewardReady) BonusGreen else CoinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (rewardReady) onCompleted() else onDismissWithoutReward()
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBg.copy(alpha = 0.75f))
                                    .testTag("ad_dialog_close")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close ad",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Bottom Promo Copy
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Surface(
                                color = PremiumPurple,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "FEATURED SPOTLIGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = promoTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = promoDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (rewardReady) BonusGreen else CoinGold,
                        trackColor = SubtleBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        val milestoneHint = when (adNumber) {
                            7 -> "Completing this ad unlocks the 7-Ads 10-Coin Bonus!"
                            13 -> "Completing this ad unlocks the 13-Ads 20-Coin Bonus!"
                            else -> "Finish watching to earn +1 Coin (Progress: $adNumber/13)"
                        }
                        Text(
                            text = milestoneHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (adNumber == 7 || adNumber == 13) CoinGold else TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onCompleted,
                            enabled = rewardReady,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoinGold,
                                contentColor = ObsidianBg,
                                disabledContainerColor = CardSurfaceHigh,
                                disabledContentColor = TextMuted
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ad_collect_reward_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (rewardReady) "Collect +1 Coin" else "Reward unlocks in ${secondsRemaining}s...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
