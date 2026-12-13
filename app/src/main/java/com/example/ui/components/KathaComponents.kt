package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.KathaSeedData
import com.example.data.SeriesEntity
import com.example.data.UserProfileEntity
import com.example.player.AudioPlayerState
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun coverDrawableForVariant(variant: Int): Int = when (((variant % 4) + 4) % 4) {
    0 -> R.drawable.img_hero_divine_warrior_1797146808245
    1 -> R.drawable.img_cover_gangster_1797146807395
    2 -> R.drawable.img_cover_romance_1797146809943
    else -> R.drawable.img_cover_scifi_fantasy_1797146808076
}

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

@Composable
fun SeriesPosterArt(
    series: SeriesEntity,
    modifier: Modifier = Modifier,
    showProgress: Boolean = false,
    badgeText: String? = null,
    showOverlayTitle: Boolean = false
) {
    val tintColor = Color(series.tintHex)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CardSurface)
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
                    Brush.verticalGradient(
                        colors = listOf(
                            tintColor.copy(alpha = 0.22f),
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        if (badgeText != null) {
            Surface(
                color = CrimsonPrimary,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
        if (showOverlayTitle) {
            Text(
                text = series.localizedTitle.ifBlank { series.title },
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            )
        }
        if (showProgress && series.progressFraction > 0f) {
            LinearProgressIndicator(
                progress = { series.progressFraction.coerceIn(0.05f, 1f) },
                color = CrimsonPrimary,
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }
    }
}

@Composable
fun ProfileAvatar(
    profile: UserProfileEntity,
    size: Dp = 56.dp,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    val avatarColor = Color(profile.avatarColorHex)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(size + 14.dp)
            .clickable(onClick = onClick)
            .testTag("profile_avatar_${profile.id}")
    ) {
        Box(modifier = Modifier.size(size)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                avatarColor.copy(alpha = 0.95f),
                                avatarColor.copy(alpha = 0.55f)
                            )
                        )
                    )
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) Color.White else SubtleBorder,
                        shape = CircleShape
                    )
            ) {
                if (profile.avatarStyle == 0) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cover_gangster_1797146807395),
                        contentDescription = profile.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = profile.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (profile.isPrimary) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(CoinGold)
                        .border(1.5.dp, ObsidianBg, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Primary profile",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = profile.name,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun PersistentMiniPlayerBar(
    playerState: AudioPlayerState,
    onTogglePlay: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onOpenCarMode: () -> Unit = {},
    isWideScreen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val series = playerState.series ?: return
    val episode = playerState.episode ?: return
    Surface(
        color = CardSurfaceHigh.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        tonalElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenFullPlayer)
            .testTag("mini_player_bar")
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isWideScreen) 18.dp else 12.dp, vertical = 8.dp)
            ) {
                SeriesPosterArt(
                    series = series,
                    modifier = Modifier
                        .size(if (isWideScreen) 48.dp else 44.dp)
                        .aspectRatio(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ep${episode.episodeNumber} - ${episode.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = series.displayTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isWideScreen) {
                    Text(
                        text = "${formatDuration(playerState.positionSeconds)} / ${formatDuration(playerState.durationSeconds)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
                IconButton(
                    onClick = onOpenCarMode,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("mini_player_car_mode")
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Car Drive Mode",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenFullPlayer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Audio mode",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable(onClick = onTogglePlay)
                        .testTag("mini_player_play_pause")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = ObsidianBg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { playerState.progress },
                color = CrimsonPrimary,
                trackColor = SubtleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
            )
        }
    }
}

@Composable
fun LanguageSelectorOverlay(
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg.copy(alpha = 0.82f))
                .clickable(onClick = onDismiss)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clickable(enabled = false) {}
            ) {
                Surface(
                    color = CardSurfaceHigh,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("language_modal_close")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close language picker",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = CinemaSurface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = "Choose Audio Language",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(bottom = 14.dp, start = 4.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 104.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            modifier = Modifier.heightIn(max = 310.dp)
                        ) {
                            items(KathaSeedData.supportedLanguages) { lang ->
                                val isSelected = lang.nativeLabel == selectedLanguage
                                Surface(
                                    color = if (isSelected) Color.White else CardSurface,
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color.White else SubtleBorder
                                    ),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clickable { onSelectLanguage(lang.nativeLabel) }
                                        .testTag("lang_chip_${lang.code}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    ) {
                                        Text(
                                            text = lang.nativeLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                            color = if (isSelected) ObsidianBg else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
}
