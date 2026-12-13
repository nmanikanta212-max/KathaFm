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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoinPackItem
import com.example.data.CoinTransactionEntity
import com.example.data.KathaSeedData
import com.example.data.UserProfileEntity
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
import com.example.ui.theme.PremiumPurpleDark
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StoreScreen(
    activeProfile: UserProfileEntity?,
    transactions: List<CoinTransactionEntity>,
    adsWatchedToday: Int,
    claimedAdMilestone7: Boolean,
    claimedAdMilestone13: Boolean,
    onWatchAdCompleted: () -> Unit,
    onClaimPack: (CoinPackItem) -> Unit,
    onRedeemPromoCode: (String) -> Boolean,
    onOpenEarnFreeCoins: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val coinBalance = activeProfile?.coinBalance ?: 1
    val premiumMinutes = activeProfile?.premiumMinutesLeft ?: 300
    val premiumExpiry = activeProfile?.premiumExpiry ?: "EXPIRING ON 06 JAN 2027"
    val recommendedPacks = remember { KathaSeedData.coinPacks.filter { it.isRecommended } }
    val morePacks = remember { KathaSeedData.coinPacks.filter { !it.isRecommended } }

    var selectedPackForConfirm by remember { mutableStateOf<CoinPackItem?>(null) }
    var showPromoDialog by remember { mutableStateOf(false) }
    var promoCodeInput by remember { mutableStateOf("") }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showPremiumDialog by remember { mutableStateOf(false) }
    var showPolicyTitle by remember { mutableStateOf<String?>(null) }
    var showRewardedAd by remember { mutableStateOf(false) }
    var expandedFaqIndex by remember { mutableIntStateOf(-1) }

    val pagerState = rememberPagerState(pageCount = { 3 })
    val metrics = LocalAdaptiveMetrics.current

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
    ) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 920.dp)
            .testTag("store_screen")
    ) {
        // Coin Balance Header
        item(key = "coin_balance_header") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF281A06), ObsidianBg)
                        )
                    )
                    .padding(vertical = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.coin_balance),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showHistoryDialog = true }
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("store_coin_balance_row")
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins",
                        tint = CoinGold,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = coinBalance.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View coin history",
                        tint = TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Swipeable Promo Carousel (Cashback / Gold Pro / Earn Free Coins)
        item(key = "promo_carousel") {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> StorePromoBanner(
                        title = "100% Free Audio Catalog",
                        subtitle = "Public Domain & CC0 dramas — claim free bonus coins anytime",
                        ctaLabel = "CLAIM FREE",
                        gradient = listOf(Color(0xFF0B5C8A), Color(0xFF1995D4)),
                        icon = Icons.Default.CardGiftcard,
                        onClick = { selectedPackForConfirm = recommendedPacks.first() },
                        testTag = "store_banner_cashback"
                    )
                    1 -> StorePromoBanner(
                        title = "GOLD PRO REWARDS",
                        subtitle = "Cloud-synced loyalty bonus: extra free coins on every bundle",
                        ctaLabel = "ACTIVE",
                        gradient = listOf(Color(0xFF3A280A), Color(0xFF8C6214)),
                        icon = Icons.Default.WorkspacePremium,
                        onClick = { showHistoryDialog = true },
                        testTag = "store_banner_gold_pro"
                    )
                    else -> StorePromoBanner(
                        title = "Earn Free Coins",
                        subtitle = "Watch spotlights, solve story quizzes & build daily streaks",
                        ctaLabel = "KNOW MORE >",
                        gradient = listOf(Color(0xFF3E2605), Color(0xFFC28212)),
                        icon = Icons.Default.MonetizationOn,
                        onClick = onOpenEarnFreeCoins,
                        testTag = "store_banner_earn_free"
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (pagerState.currentPage == idx) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (pagerState.currentPage == idx) CoinGold else SubtleBorder)
                    )
                }
            }
        }

        // Purple PREMIUM Card
        item(key = "premium_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PremiumPurple.copy(alpha = 0.55f)),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .clickable { showPremiumDialog = true }
                    .testTag("store_premium_card")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(PremiumPurpleDark, Color(0xFF1B1438))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonPrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.premium_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(
                            color = CoinGold.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = premiumExpiry,
                                style = MaterialTheme.typography.labelSmall,
                                color = CoinGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "$premiumMinutes mins unlocked with Premium >",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Continue listening to your favorite series & save more",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // Watch Ads & Earn Free Coins Card (1 Ad = 1 Coin, 7 Ads = 10 Coins, 13 Ads = 20 Coins)
        item(key = "quick_watch_ads_card") {
            WatchAdsQuickStoreCard(
                adsWatched = adsWatchedToday,
                claimed7 = claimedAdMilestone7,
                claimed13 = claimedAdMilestone13,
                onWatchAdClick = { showRewardedAd = true },
                onOpenEarnScreen = onOpenEarnFreeCoins
            )
        }

        // Recommended Packs
        item(key = "rec_header") {
            Text(
                text = stringResource(R.string.recommended_packs),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 10.dp)
            )
        }
        if (metrics.isWideScreen) {
            items(recommendedPacks.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    pair.forEach { pack ->
                        Box(modifier = Modifier.weight(1f)) {
                            CoinPackCard(
                                pack = pack,
                                horizontalMargin = 0.dp,
                                onClick = { selectedPackForConfirm = pack }
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(recommendedPacks, key = { it.id }) { pack ->
                CoinPackCard(
                    pack = pack,
                    onClick = { selectedPackForConfirm = pack }
                )
            }
        }

        // More Coin Packs
        item(key = "more_header") {
            Text(
                text = stringResource(R.string.more_coin_packs),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 10.dp)
            )
        }
        if (metrics.isWideScreen) {
            items(morePacks.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    pair.forEach { pack ->
                        Box(modifier = Modifier.weight(1f)) {
                            CoinPackCard(
                                pack = pack,
                                horizontalMargin = 0.dp,
                                onClick = { selectedPackForConfirm = pack }
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(morePacks, key = { it.id }) { pack ->
                CoinPackCard(
                    pack = pack,
                    onClick = { selectedPackForConfirm = pack }
                )
            }
        }

        // Use Promo Code Button
        item(key = "promo_code_btn") {
            OutlinedButton(
                onClick = { showPromoDialog = true },
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .height(50.dp)
                    .testTag("store_use_promo_code")
            ) {
                Icon(
                    imageVector = Icons.Default.ConfirmationNumber,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.use_promo_code),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
        }

        // About Coins section
        item(key = "about_coins") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = stringResource(R.string.about_coins),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                val bullets = listOf(
                    "100% Free — KathaFM never charges real money or collects UPI/card data",
                    "Your reward coins sync automatically via Firebase Cloud Firestore",
                    "Use free coins to unlock bonus episodes across all Public Domain & CC0 series",
                    "Earn coins via Watch & Earn (1 Ad = 1 Coin, 7 Ads = 10 Coins, 13 Ads = 20 Coins)",
                    "Collect extra coins from listening streaks, story trivia, and promo codes"
                )
                bullets.forEach { bullet ->
                    Text(
                        text = "•  $bullet",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        }

        // FAQs Accordion
        item(key = "store_faqs_header") {
            Text(
                text = "FAQs",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp)
            )
        }
        itemsIndexed(KathaSeedData.storeFaqs) { idx, faq ->
            val expanded = expandedFaqIndex == idx
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { expandedFaqIndex = if (expanded) -1 else idx }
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
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        // Footer links
        item(key = "store_footer") {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp)
            ) {
                Text(
                    text = "PRIVACY POLICY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier
                        .clickable { showPolicyTitle = "Privacy Policy" }
                        .padding(8.dp)
                )
                Text(text = "•", color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "TERMS OF SERVICE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier
                        .clickable { showPolicyTitle = "Terms of Service" }
                        .padding(8.dp)
                )
            }
        }
    }
    }

    // Coin Pack Confirmation Dialog
    selectedPackForConfirm?.let { pack ->
        val total = pack.coins + pack.freeCoins + pack.goldProExtraCoins
        AlertDialog(
            onDismissRequest = { selectedPackForConfirm = null },
            containerColor = CardSurfaceHigh,
            title = { Text("Claim Free Reward Bundle", color = TextPrimary) },
            text = {
                Text(
                    "Claim $total free reward coins (${pack.coins} + ${pack.freeCoins} bonus + ${pack.goldProExtraCoins} Gold Pro loyalty extra) into your cloud-synced wallet at zero cost?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClaimPack(pack)
                        selectedPackForConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = ObsidianBg)
                ) {
                    Text("Claim $total Free Coins", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPackForConfirm = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Promo Code Dialog
    if (showPromoDialog) {
        AlertDialog(
            onDismissRequest = { showPromoDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Redeem Promo Code", color = TextPrimary) },
            text = {
                Column {
                    Text(
                        "Try KATHA50, GOLD100, or STREAK25 to earn bonus coins.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = promoCodeInput,
                        onValueChange = { promoCodeInput = it },
                        singleLine = true,
                        placeholder = { Text("Enter promo code") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("promo_code_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onRedeemPromoCode(promoCodeInput)) {
                            promoCodeInput = ""
                            showPromoDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPromoDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    // Coin Transaction History Dialog
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Coin Wallet History", color = TextPrimary) },
            text = {
                if (transactions.isEmpty()) {
                    Text("No coin transactions yet.", color = TextSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        transactions.take(8).forEach { tx ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (tx.coinsDelta >= 0) "+${tx.coinsDelta}" else "${tx.coinsDelta}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tx.coinsDelta >= 0) BonusGreen else CrimsonPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("Close", color = CoinGold)
                }
            }
        )
    }

    showPolicyTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { showPolicyTitle = null },
            containerColor = CardSurfaceHigh,
            title = { Text(title, color = TextPrimary) },
            text = {
                Text(
                    "KathaFM uses Google Sign-In and Firebase Cloud Firestore to sync your listener profiles, playback history, streaks, and free reward coins strictly within your private account. All audio series are 100% free Public Domain (Pre-1928 adaptations) or Original CC0 1.0 Audio Dramas. No payment credentials are ever collected.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showPolicyTitle = null }) {
                    Text("OK", color = CoinGold)
                }
            }
        )
    }

    if (showPremiumDialog) {
        AlertDialog(
            onDismissRequest = { showPremiumDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("KathaFM Free Access Active", color = CoinGold) },
            text = {
                Text(
                    "Status: $premiumExpiry\n\n• 100% Free Public Domain & CC0 Audio Drama Catalog\n• $premiumMinutes listening reward minutes active\n• Cloud sync across Phone, Tablet, Laptop & Car Drive Mode\n• Offline downloads enabled with zero subscription fees.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showPremiumDialog = false }) {
                    Text("Awesome", color = CoinGold)
                }
            }
        )
    }

    if (showRewardedAd) {
        RewardedAdPlayerDialog(
            adNumber = (adsWatchedToday + 1).coerceAtMost(13),
            onCompleted = {
                showRewardedAd = false
                onWatchAdCompleted()
            },
            onDismissWithoutReward = {
                showRewardedAd = false
                onShowMessage("Ad skipped early — watch the full 5s to earn +1 Coin!")
            }
        )
    }
}

@Composable
private fun StorePromoBanner(
    title: String,
    subtitle: String,
    ctaLabel: String,
    gradient: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(102.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradient))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CoinGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CoinGold,
                modifier = Modifier.size(44.dp)
            )
        }
    }
}

@Composable
private fun CoinPackCard(
    pack: CoinPackItem,
    horizontalMargin: androidx.compose.ui.unit.Dp = 16.dp,
    onClick: () -> Unit
) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalMargin, vertical = if (horizontalMargin == 0.dp) 0.dp else 6.dp)
            .clickable(onClick = onClick)
            .testTag("coin_pack_${pack.id}")
    ) {
        Column {
            // Green Bonus Ribbon
            Surface(
                color = BonusGreenDark,
                shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 10.dp)
            ) {
                Text(
                    text = pack.bonusBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = BonusGreen,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${pack.coins}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "+${pack.freeCoins} Free coins",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = BonusGreenDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BonusGreen.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = pack.costLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = BonusGreen,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Gold Pro extra coins strip
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CoinGoldDeep.copy(alpha = 0.22f))
                    .padding(vertical = 5.dp)
            ) {
                Text(
                    text = "+ ${pack.goldProExtraCoins} EXTRA COINS WITH GOLD PRO",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoinGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EarnFreeCoinsScreen(
    adsWatchedToday: Int,
    claimedAdMilestone7: Boolean,
    claimedAdMilestone13: Boolean,
    onWatchAdCompleted: () -> Unit,
    onClaimAdMilestone: (Int) -> Unit,
    onResetDailyAds: () -> Unit,
    onEarnCoins: (Int, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    var activeQuizIndex by remember { mutableStateOf<Int?>(null) }
    var showPuzzleDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showRewardedAd by remember { mutableStateOf(false) }
    var completedQuestions by remember { mutableStateOf(setOf<Int>()) }
    var remainingWatchSeconds by remember { mutableIntStateOf(8 * 3600 + 12 * 60 + 17) }

    LaunchedEffect(Unit) {
        while (remainingWatchSeconds > 0) {
            delay(1000L)
            remainingWatchSeconds -= 1
        }
    }

    val watchCountdownLabel = remember(remainingWatchSeconds) {
        val h = remainingWatchSeconds / 3600
        val m = (remainingWatchSeconds % 3600) / 60
        val s = remainingWatchSeconds % 60
        "%02dh:%02dm:%02ds".format(h, m, s)
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 820.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
            .testTag("earn_free_coins_screen")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("earn_coins_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = TextPrimary
                )
            }
            Text(
                text = stringResource(R.string.earn_free_coins),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showHelpDialog = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "Help",
                    tint = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Watch and Earn Rewarded Ad Milestones (1 Ad -> 1 Coin, 7 Ads -> 10 Coins, 13 Ads -> 20 Coins)
        WatchAndEarnMilestoneSection(
            adsWatched = adsWatchedToday,
            claimed7 = claimedAdMilestone7,
            claimed13 = claimedAdMilestone13,
            countdownLabel = watchCountdownLabel,
            onWatchAdClick = { showRewardedAd = true },
            onClaimMilestone = onClaimAdMilestone,
            onResetDailyAds = onResetDailyAds
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "More ways to earn",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        // Task 1: Complete tasks, puzzles, etc.
        EarnTaskRow(
            icon = Icons.Default.Extension,
            iconTint = PremiumPurple,
            title = "Complete tasks, puzzles, etc.",
            subtitle = "Earn up to 1000 coins",
            onClick = { showPuzzleDialog = true },
            testTag = "earn_task_puzzles"
        )

        // Task 2: Complete games, quizzes, etc.
        EarnTaskRow(
            icon = Icons.Default.Quiz,
            iconTint = CoinGold,
            title = "Complete games, quizzes, etc.",
            subtitle = "Earn up to 1000 coins",
            onClick = { activeQuizIndex = 0 },
            testTag = "earn_task_quizzes"
        )
    }
    }

    if (showRewardedAd) {
        RewardedAdPlayerDialog(
            adNumber = (adsWatchedToday + 1).coerceAtMost(13),
            onCompleted = {
                showRewardedAd = false
                onWatchAdCompleted()
            },
            onDismissWithoutReward = {
                showRewardedAd = false
                onShowMessage("Ad skipped early — watch the full 5s to earn +1 Coin!")
            }
        )
    }

    // Story Puzzle Dialog
    if (showPuzzleDialog) {
        AlertDialog(
            onDismissRequest = { showPuzzleDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Daily Audio Riddle (+25 Coins)", color = TextPrimary) },
            text = {
                Text(
                    "I have chapters without pages, voices without faces, and cliffhangers that keep you listening past midnight. What am I?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEarnCoins(25, "Solved Daily Audio Riddle")
                        showPuzzleDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = ObsidianBg)
                ) {
                    Text("An Audio Series! (+25)", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPuzzleDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    // Trivia Quiz Dialog
    activeQuizIndex?.let { idx ->
        val question = KathaSeedData.triviaQuestions.getOrNull(idx)
        if (question != null) {
            AlertDialog(
                onDismissRequest = { activeQuizIndex = null },
                containerColor = CardSurfaceHigh,
                title = {
                    Text(
                        "Story Trivia ${idx + 1}/${KathaSeedData.triviaQuestions.size}",
                        color = CoinGold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(question.question, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        question.options.forEachIndexed { optIdx, option ->
                            OutlinedButton(
                                onClick = {
                                    if (optIdx == question.correctIndex) {
                                        if (question.id !in completedQuestions) {
                                            completedQuestions = completedQuestions + question.id
                                            onEarnCoins(question.rewardCoins, "Trivia Quiz #${question.id}")
                                        } else {
                                            onShowMessage("Correct! You already claimed coins for this question.")
                                        }
                                    } else {
                                        onShowMessage("Not quite! Try the next question.")
                                    }
                                    val next = idx + 1
                                    activeQuizIndex = if (next < KathaSeedData.triviaQuestions.size) next else null
                                },
                                border = BorderStroke(1.dp, SubtleBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(option, color = TextPrimary)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeQuizIndex = null }) {
                        Text("Close", color = TextSecondary)
                    }
                }
            )
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("How Free Coins Work", color = TextPrimary) },
            text = {
                Text(
                    "Solve daily story riddles or play KathaFM audio drama trivia to instantly credit free coins into your wallet.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", color = CoinGold)
                }
            }
        )
    }
}

@Composable
private fun EarnTaskRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}
