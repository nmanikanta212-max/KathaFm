package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SeriesEntity
import com.example.ui.components.SeriesPosterArt
import com.example.ui.components.coverDrawableForVariant
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DiscoverScreen(
    allSeries: List<SeriesEntity>,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onToggleLike: (SeriesEntity) -> Unit,
    onToggleMyList: (SeriesEntity) -> Unit,
    onPlaySeries: (SeriesEntity) -> Unit
) {
    val trailers = remember(allSeries) {
        val preferred = allSeries.filter { it.isTrailer }
        if (preferred.isNotEmpty()) preferred else allSeries
    }
    if (trailers.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { trailers.size })
    val context = LocalContext.current
    val isWide = LocalAdaptiveMetrics.current.isWideScreen

    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("discover_vertical_pager")
    ) { page ->
        val series = trailers[page]
        val infiniteTransition = rememberInfiniteTransition(label = "trailer_motion")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ken_burns_scale"
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            Box(
                modifier = if (isWide) {
                    Modifier
                        .navigationBarsPadding()
                        .widthIn(max = 500.dp)
                        .fillMaxSize()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(22.dp))
                } else {
                    Modifier.fillMaxSize()
                }
            ) {
            Image(
                painter = painterResource(id = coverDrawableForVariant(series.coverVariant)),
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = scale, scaleY = scale)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.5f),
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.75f),
                                ObsidianBg.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            // Top badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Audio Trailer  •  ${page + 1}/${trailers.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }

            // Right-side Action Rail
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 136.dp)
            ) {
                DiscoverActionItem(
                    icon = if (series.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    label = series.likesCount.toString(),
                    tint = if (series.isLiked) CrimsonPrimary else Color.White,
                    onClick = { onToggleLike(series) },
                    testTag = "discover_like_${series.id}"
                )
                DiscoverActionItem(
                    icon = if (series.inMyList) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    label = if (series.inMyList) "Saved" else "My List",
                    tint = if (series.inMyList) CoinGold else Color.White,
                    onClick = { onToggleMyList(series) },
                    testTag = "discover_bookmark_${series.id}"
                )
                DiscoverActionItem(
                    icon = Icons.Default.Share,
                    label = "Share",
                    tint = Color.White,
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Listen to '${series.displayTitle}' on KathaFM! ${series.playsLabel} plays."
                            )
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Series"))
                    },
                    testTag = "discover_share_${series.id}"
                )
                DiscoverActionItem(
                    icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    label = if (isMuted) "Muted" else "Sound",
                    tint = Color.White,
                    onClick = onToggleMute,
                    testTag = "discover_mute_button"
                )
            }

            // Bottom Series Info & Play Series CTA
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 68.dp)
                ) {
                    SeriesPosterArt(
                        series = series,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = series.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${series.playsLabel} PLAYS  •  ${series.genre.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = series.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 68.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onPlaySeries(series) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CardSurfaceHigh.copy(alpha = 0.88f),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("discover_play_series_${series.id}")
                ) {
                    Text(
                        text = stringResource(R.string.play_series),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun DiscoverActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Surface(
            color = ObsidianBg.copy(alpha = 0.55f),
            shape = CircleShape,
            modifier = Modifier.size(46.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}
