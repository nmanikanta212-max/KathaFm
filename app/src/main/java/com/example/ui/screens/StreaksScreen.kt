package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KathaSeedData
import com.example.data.StreakDayEntity
import com.example.ui.theme.BonusGreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PremiumPurple
import com.example.ui.theme.PremiumPurpleDark
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StreaksScreen(
    streakDaysCount: Int,
    yearMonth: Pair<Int, Int>,
    days: List<StreakDayEntity>,
    onChangeMonth: (Int) -> Unit,
    onClaimToday: () -> Unit,
    onBack: () -> Unit
) {
    var showKnowMoreDialog by remember { mutableStateOf(false) }
    var expandedFaqIndex by remember { mutableIntStateOf(0) }
    val monthLabel = when (yearMonth.second) {
        11 -> "NOVEMBER ${yearMonth.first}"
        else -> "DECEMBER ${yearMonth.first}"
    }
    val nextUnclaimed = remember(days) { days.firstOrNull { !it.completed } }
    val latestCompletedDay = remember(days) { days.lastOrNull { it.completed }?.dayOfMonth }
    val jackpotBadgeLabel = remember(days, nextUnclaimed) {
        if (nextUnclaimed == null) {
            "MONTH COMPLETE"
        } else {
            val nextJackpot = days.firstOrNull { !it.completed && it.isJackpotDay }
            val diff = (nextJackpot?.dayOfMonth ?: nextUnclaimed.dayOfMonth) - nextUnclaimed.dayOfMonth
            when {
                nextJackpot == null -> "STREAK ACTIVE"
                diff <= 0 -> "JACKPOT TODAY!"
                diff == 1 -> "JACKPOT IN 1 DAY"
                else -> "JACKPOT IN $diff DAYS"
            }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PremiumPurpleDark.copy(alpha = 0.65f),
                        ObsidianBg,
                        ObsidianBg
                    )
                )
            )
    ) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 860.dp)
            .statusBarsPadding()
    ) {
        // Top Header
        item(key = "streaks_top_bar") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("streaks_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
                Text(
                    text = stringResource(R.string.streaks_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { showKnowMoreDialog = true },
                    border = BorderStroke(1.dp, SubtleBorder),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("streaks_know_more")
                ) {
                    Text(
                        text = stringResource(R.string.know_more),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // Flame Hero Summary
        item(key = "streaks_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Streak flame",
                        tint = FlameOrange,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = streakDaysCount.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "DAY STREAK",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CoinGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = jackpotBadgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CoinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (nextUnclaimed != null) {
                        Button(
                            onClick = onClaimToday,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BonusGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("claim_streak_button")
                        ) {
                            Text(
                                text = "Check-in Day ${nextUnclaimed.dayOfMonth} (+${nextUnclaimed.rewardCoins})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Calendar Card
        item(key = "streaks_calendar") {
            Surface(
                color = CardSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(
                                onClick = { onChangeMonth(-1) },
                                enabled = yearMonth.second > 11,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous month",
                                    tint = if (yearMonth.second > 11) TextPrimary else TextSecondary.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = { onChangeMonth(1) },
                                enabled = yearMonth.second < 12,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next month",
                                    tint = if (yearMonth.second < 12) TextPrimary else TextSecondary.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val weekHeaders = listOf("SU", "MO", "TU", "WE", "TH", "FR", "SA")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekHeaders.forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // December 2026 starts on Tuesday (offset = 2), Nov 2026 starts on Sunday (offset = 0)
                    val leadingBlanks = if (yearMonth.second == 12) 2 else 0
                    val paddedCells: List<StreakDayEntity?> =
                        List(leadingBlanks) { null } + days
                    val rows = paddedCells.chunked(7)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (i in 0 until 7) {
                                    val cell = week.getOrNull(i)
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (cell != null) {
                                            val isNextClaimable = cell.dayKey == nextUnclaimed?.dayKey
                                            StreakCalendarCell(
                                                day = cell,
                                                isHighlightToday = cell.dayOfMonth == latestCompletedDay,
                                                isNextClaimable = isNextClaimable,
                                                onClick = {
                                                    if (isNextClaimable) {
                                                        onClaimToday()
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAQ Section
        item(key = "faq_title") {
            Text(
                text = stringResource(R.string.faq_header),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 18.dp, top = 20.dp, bottom = 8.dp)
            )
        }

        itemsIndexed(KathaSeedData.streakFaqs) { index, faq ->
            val expanded = expandedFaqIndex == index
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clickable { expandedFaqIndex = if (expanded) -1 else index }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = faq.question,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
    }

    if (showKnowMoreDialog) {
        AlertDialog(
            onDismissRequest = { showKnowMoreDialog = false },
            containerColor = CardSurfaceHigh,
            title = {
                Text("Streak Rewards Guide", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Text(
                    "Listen daily to grow your flame streak. Each completed day earns +2 bonus coins, and every 7-day Jackpot Chest unlocks +15 bonus coins to unlock premium episodes.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showKnowMoreDialog = false }) {
                    Text("Got it", color = CoinGold)
                }
            }
        )
    }
}

@Composable
private fun StreakCalendarCell(
    day: StreakDayEntity,
    isHighlightToday: Boolean,
    isNextClaimable: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isHighlightToday -> BonusGreen
        day.completed -> PremiumPurple.copy(alpha = 0.85f)
        isNextClaimable -> CoinGold.copy(alpha = 0.28f)
        else -> CardSurfaceHigh.copy(alpha = 0.6f)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(enabled = isNextClaimable, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bgColor)
        ) {
            if (day.isJackpotDay) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Jackpot day",
                    tint = CoinGold,
                    modifier = Modifier.size(22.dp)
                )
            } else if (day.completed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${day.rewardCoins}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = "Upcoming reward",
                    tint = PremiumPurple.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = day.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (day.completed) TextPrimary else TextSecondary
        )
    }
}
