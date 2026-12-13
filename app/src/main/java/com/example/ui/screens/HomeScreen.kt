package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SeriesEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.SeriesPosterArt
import com.example.ui.components.coverDrawableForVariant
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PremiumPurple
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    allSeries: List<SeriesEntity>,
    activeProfile: UserProfileEntity?,
    selectedLanguage: String,
    onOpenSearch: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenStreaks: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenLibrary: () -> Unit,
    onSeriesClick: (SeriesEntity) -> Unit,
    onPlaySeries: (SeriesEntity) -> Unit,
    onToggleMyList: (SeriesEntity) -> Unit
) {
    val orderedSeries = remember(allSeries, selectedLanguage) {
        allSeries.sortedByDescending { it.language.equals(selectedLanguage, ignoreCase = true) }
    }
    val heroSeries = remember(orderedSeries) {
        orderedSeries.firstOrNull { it.isFeaturedHero } ?: orderedSeries.firstOrNull()
    }
    val continuePlaying = remember(allSeries) {
        allSeries.filter { it.inHistory }.sortedByDescending { it.lastPlayedAt }
    }
    val newArrivals = remember(orderedSeries) {
        orderedSeries.filter { it.isNewArrival }
    }
    val trailers = remember(orderedSeries) {
        orderedSeries.filter { it.isTrailer }
    }
    val topPicks = remember(orderedSeries) {
        orderedSeries.filter { it.isTopPick }
    }
    val popularRanked = remember(allSeries) {
        allSeries.filter { it.popularRank > 0 }.sortedBy { it.popularRank }
    }
    val completedSeries = remember(orderedSeries) {
        orderedSeries.filter { it.isCompleted }
    }
    val topRated = remember(orderedSeries) {
        orderedSeries.filter { it.isTopRated }
    }
    val genreSections = remember(orderedSeries) {
        listOf(
            "Epic Fantasy",
            "Male Drama",
            "Eastern Fantasy",
            "Low Fantasy",
            "Female Drama",
            "Contemporary Romance"
        ).mapNotNull { genre ->
            val items = orderedSeries.filter { it.genre == genre }
            if (items.isNotEmpty()) genre to items else null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Top App Bar
        item(key = "top_bar") {
            HomeTopBar(
                streakDays = activeProfile?.streakDays ?: 565,
                selectedLanguage = selectedLanguage,
                onPremiumClick = onOpenStore,
                onSearchClick = onOpenSearch,
                onLanguageClick = onOpenLanguagePicker,
                onStreakClick = onOpenStreaks
            )
        }

        // Hero Featured Banner
        if (heroSeries != null) {
            item(key = "hero_banner") {
                HeroFeaturedBanner(
                    series = heroSeries,
                    onListenNow = { onPlaySeries(heroSeries) },
                    onToggleMyList = { onToggleMyList(heroSeries) },
                    onOpenDetail = { onSeriesClick(heroSeries) }
                )
            }
        }

        // Continue Playing Carousel
        if (continuePlaying.isNotEmpty()) {
            item(key = "continue_playing") {
                SectionHeader(title = stringResource(R.string.continue_playing))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(continuePlaying, key = { "cp_${it.id}" }) { series ->
                        StandardSeriesCard(
                            series = series,
                            showProgress = true,
                            onClick = { onSeriesClick(series) }
                        )
                    }
                    item(key = "view_and_edit_card") {
                        val cardSize = LocalAdaptiveMetrics.current.cardSize
                        Surface(
                            color = CardSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier
                                .size(cardSize)
                                .clickable(onClick = onOpenLibrary)
                                .testTag("continue_playing_view_edit")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = stringResource(R.string.view_and_edit),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.view_and_edit),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // New Arrivals
        if (newArrivals.isNotEmpty()) {
            item(key = "new_arrivals") {
                SectionHeader(title = stringResource(R.string.new_arrivals))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(newArrivals, key = { "na_${it.id}" }) { series ->
                        StandardSeriesCard(
                            series = series,
                            badgeText = "NEW",
                            onClick = { onSeriesClick(series) }
                        )
                    }
                }
            }
        }

        // Trailers for you (portrait cards + SEE ALL + Gold Pro promo strip)
        if (trailers.isNotEmpty()) {
            item(key = "trailers_for_you") {
                SectionHeader(
                    title = stringResource(R.string.trailers_for_you),
                    actionLabel = stringResource(R.string.see_all),
                    onActionClick = onOpenDiscover
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trailers, key = { "tr_${it.id}" }) { series ->
                        TrailerPortraitCard(
                            series = series,
                            onClick = onOpenDiscover
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                GoldProStrip(onClick = onOpenStore)
            }
        }

        // Top picks for you
        if (topPicks.isNotEmpty()) {
            item(key = "top_picks") {
                SectionHeader(title = stringResource(R.string.top_picks_for_you))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(topPicks, key = { "tp_${it.id}" }) { series ->
                        StandardSeriesCard(
                            series = series,
                            onClick = { onSeriesClick(series) }
                        )
                    }
                }
            }
        }

        // Popular on KathaFM (Ranked 1, 2, 3...)
        if (popularRanked.isNotEmpty()) {
            item(key = "popular_ranked") {
                SectionHeader(title = stringResource(R.string.popular_on_app))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(popularRanked, key = { "pop_${it.id}" }) { series ->
                        RankedPopularCard(
                            series = series,
                            rank = series.popularRank,
                            onClick = { onSeriesClick(series) }
                        )
                    }
                }
            }
        }

        // Top Completed Series
        if (completedSeries.isNotEmpty()) {
            item(key = "top_completed") {
                SectionHeader(title = stringResource(R.string.top_completed_series))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(completedSeries, key = { "comp_${it.id}" }) { series ->
                        StandardSeriesCard(
                            series = series,
                            badgeText = "FULL",
                            onClick = { onSeriesClick(series) }
                        )
                    }
                }
            }
        }

        // Top Rated Audio Series
        if (topRated.isNotEmpty()) {
            item(key = "top_rated") {
                SectionHeader(title = stringResource(R.string.top_rated_audio_series))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(topRated, key = { "rated_${it.id}" }) { series ->
                        StandardSeriesCard(
                            series = series,
                            badgeText = "★ ${series.rating}",
                            onClick = { onSeriesClick(series) }
                        )
                    }
                }
            }
        }

        // Genre Carousels (Epic Fantasy, Male Drama, Eastern Fantasy, Low Fantasy, Female Drama, Contemporary Romance)
        genreSections.forEach { (genreTitle, itemsInGenre) ->
            item(key = "genre_$genreTitle") {
                SectionHeader(title = genreTitle)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(itemsInGenre, key = { "${genreTitle}_${it.id}" }) { series ->
                        StandardSeriesCard(
                            series = series,
                            onClick = { onSeriesClick(series) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    streakDays: Int,
    selectedLanguage: String,
    onPremiumClick: () -> Unit,
    onSearchClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onStreakClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onPremiumClick)
                .padding(vertical = 4.dp, horizontal = 2.dp)
                .testTag("home_premium_badge")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(CrimsonPrimary, PremiumPurple))
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "KathaFM logo",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.premium_label),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(
            onClick = onSearchClick,
            modifier = Modifier.testTag("home_search_button")
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = TextPrimary
            )
        }

        IconButton(
            onClick = onLanguageClick,
            modifier = Modifier.testTag("home_language_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = stringResource(R.string.cd_language),
                    tint = TextPrimary
                )
                if (selectedLanguage.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(CrimsonPrimary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        Surface(
            color = CardSurfaceHigh,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.45f)),
            modifier = Modifier
                .clickable(onClick = onStreakClick)
                .testTag("home_streak_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = stringResource(R.string.cd_streaks),
                    tint = FlameOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = streakDays.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = CoinGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HeroFeaturedBanner(
    series: SeriesEntity,
    onListenNow: () -> Unit,
    onToggleMyList: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val metrics = LocalAdaptiveMetrics.current
    val isWide = metrics.isWideScreen
    val heroHeight = if (isWide) 330.dp else 430.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .height(heroHeight)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDetail)
            .testTag("home_hero_banner")
    ) {
        Image(
            painter = painterResource(id = coverDrawableForVariant(series.coverVariant)),
            contentDescription = series.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isWide) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.94f),
                                ObsidianBg.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.45f),
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.72f),
                                ObsidianBg.copy(alpha = 0.96f)
                            )
                        )
                    }
                )
        )

        // Top badges row
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Surface(
                color = ObsidianBg.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                    Text(
                        text = "Katha",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGold
                    )
                    Text(
                        text = "Blockbuster",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = series.playsLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Plays this week",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        // Bottom content stack (left-aligned on tablets/laptops, centered on phones)
        Column(
            horizontalAlignment = if (isWide) Alignment.Start else Alignment.CenterHorizontally,
            modifier = Modifier
                .align(if (isWide) Alignment.BottomStart else Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = if (isWide) 460.dp else 600.dp)
                .padding(horizontal = if (isWide) 24.dp else 16.dp, vertical = 18.dp)
        ) {
            Text(
                text = series.localizedTitle.ifBlank { series.title },
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = if (isWide) 34.sp else 30.sp,
                    letterSpacing = 0.5.sp
                ),
                color = CoinGold,
                textAlign = if (isWide) TextAlign.Start else TextAlign.Center
            )
            Text(
                text = series.title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                color = Color.White,
                textAlign = if (isWide) TextAlign.Start else TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))

            // 3 Tags separated by dividers
            Row(
                horizontalArrangement = if (isWide) Arrangement.Start else Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                series.tags.take(3).forEachIndexed { idx, tag ->
                    if (idx > 0) {
                        Text(
                            text = "  |  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = series.synopsis,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (isWide) TextAlign.Start else TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onListenNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_listen_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.listen_now),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = CardSurfaceHigh.copy(alpha = 0.85f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onToggleMyList)
                        .testTag("hero_add_list_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (series.inMyList) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = stringResource(R.string.cd_add_to_list),
                            tint = if (series.inMyList) CoinGold else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        if (actionLabel != null && onActionClick != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("section_see_all_${title.lowercase().replace(" ", "_")}")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StandardSeriesCard(
    series: SeriesEntity,
    showProgress: Boolean = false,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    val cardSize = LocalAdaptiveMetrics.current.cardSize
    Column(
        modifier = Modifier
            .width(cardSize)
            .clickable(onClick = onClick)
            .testTag("series_card_${series.id}")
    ) {
        SeriesPosterArt(
            series = series,
            showProgress = showProgress,
            badgeText = badgeText,
            showOverlayTitle = true,
            modifier = Modifier
                .size(cardSize)
                .aspectRatio(1f)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = series.displayTitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TrailerPortraitCard(
    series: SeriesEntity,
    onClick: () -> Unit
) {
    val isWide = LocalAdaptiveMetrics.current.isWideScreen
    val cardWidth = if (isWide) 152.dp else 126.dp
    val cardHeight = if (isWide) 224.dp else 190.dp
    Column(
        modifier = Modifier
            .width(cardWidth)
            .clickable(onClick = onClick)
            .testTag("trailer_card_${series.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .clip(RoundedCornerShape(12.dp))
        ) {
            SeriesPosterArt(
                series = series,
                modifier = Modifier.fillMaxSize()
            )
            Icon(
                imageVector = Icons.Default.PlayCircleFilled,
                contentDescription = "Play trailer",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = series.title,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RankedPopularCard(
    series: SeriesEntity,
    rank: Int,
    onClick: () -> Unit
) {
    val isWide = LocalAdaptiveMetrics.current.isWideScreen
    val containerW = if (isWide) 172.dp else 142.dp
    val containerH = if (isWide) 174.dp else 146.dp
    val posterSize = if (isWide) 144.dp else 118.dp
    Box(
        modifier = Modifier
            .width(containerW)
            .height(containerH)
            .clickable(onClick = onClick)
            .testTag("popular_rank_$rank")
    ) {
        SeriesPosterArt(
            series = series,
            showOverlayTitle = true,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(posterSize)
        )
        Text(
            text = rank.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = if (isWide) 78.sp else 68.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 0.dp, y = 4.dp)
        )
    }
}

@Composable
private fun GoldProStrip(onClick: () -> Unit) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
            .testTag("home_gold_pro_strip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(SubtleBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.horizontalGradient(listOf(CoinGold, FlameOrange)))
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = "Gold Pro",
                tint = CoinGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "PRO  •  30% EXTRA",
                style = MaterialTheme.typography.labelSmall,
                color = CoinGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
