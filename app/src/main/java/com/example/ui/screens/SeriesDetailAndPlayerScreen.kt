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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.EpisodeEntity
import com.example.data.SeriesEntity
import com.example.player.AudioPlayerState
import com.example.ui.components.coverDrawableForVariant
import com.example.ui.components.formatDuration
import com.example.ui.theme.BonusGreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PremiumPurple
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SeriesDetailScreen(
    series: SeriesEntity?,
    episodes: List<EpisodeEntity>,
    currentPlayingEpisodeId: String?,
    isPlaying: Boolean,
    coinBalance: Int,
    onBack: () -> Unit,
    onPlaySeries: (SeriesEntity) -> Unit,
    onPlayEpisode: (SeriesEntity, EpisodeEntity) -> Unit,
    onToggleMyList: (SeriesEntity) -> Unit,
    onToggleSeriesDownload: (SeriesEntity) -> Unit,
    onToggleEpisodeDownload: (EpisodeEntity) -> Unit,
    onToggleEpisodeSaved: (EpisodeEntity) -> Unit
) {
    if (series == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            CircularProgressIndicator(color = CrimsonPrimary)
        }
        return
    }
    val context = LocalContext.current

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 920.dp)
            .testTag("series_detail_screen")
    ) {
        // Hero Backdrop
        item(key = "detail_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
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
                                listOf(
                                    ObsidianBg.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    ObsidianBg
                                )
                            )
                        )
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Listen to '${series.displayTitle}' on KathaFM!")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Audio Series"))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share series",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Surface(
                        color = CrimsonPrimary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${series.genre.uppercase()}  •  ${series.language}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = series.displayTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "By ${series.author}  •  ${series.playsLabel} Plays  •  ",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = " ${series.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoinGold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = BonusGreen.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BonusGreen.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = series.licenseInfo,
                            style = MaterialTheme.typography.labelSmall,
                            color = BonusGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Actions + Synopsis
        item(key = "detail_actions") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = series.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onPlaySeries(series) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detail_play_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Play Ep ${series.currentEpisode}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { onToggleMyList(series) },
                        border = BorderStroke(1.dp, SubtleBorder),
                        shape = RoundedCornerShape(26.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (series.inMyList) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            tint = if (series.inMyList) CoinGold else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (series.inMyList) "Listed" else "My List",
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    IconButton(
                        onClick = { onToggleSeriesDownload(series) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CardSurface)
                    ) {
                        Icon(
                            imageVector = if (series.isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = "Download series",
                            tint = if (series.isDownloaded) BonusGreen else TextPrimary
                        )
                    }
                }
            }
        }

        // Episodes Header
        item(key = "episodes_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Episodes (${episodes.size} of ${series.totalEpisodes})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$coinBalance coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoinGold
                    )
                }
            }
        }

        items(episodes, key = { it.id }) { ep ->
            val isActive = ep.id == currentPlayingEpisodeId
            Surface(
                color = if (isActive) CardSurfaceHigh else CardSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isActive) CrimsonPrimary else SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clickable { onPlayEpisode(series, ep) }
                    .testTag("episode_row_${ep.episodeNumber}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (ep.isLocked) CoinGold.copy(alpha = 0.16f)
                                else if (isActive) CrimsonPrimary
                                else CardSurfaceHigh
                            )
                    ) {
                        Icon(
                            imageVector = when {
                                ep.isLocked -> Icons.Default.Lock
                                isActive && isPlaying -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = null,
                            tint = if (ep.isLocked) CoinGold else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ep${ep.episodeNumber} - ${ep.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (ep.isLocked) "Unlock with ${ep.coinCost} coins  •  ${formatDuration(ep.durationSeconds)}"
                            else "Free  •  ${formatDuration(ep.durationSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ep.isLocked) CoinGold else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = { onToggleEpisodeSaved(ep) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (ep.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save episode",
                            tint = if (ep.isSaved) CoinGold else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onToggleEpisodeDownload(ep) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (ep.isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = "Download episode",
                            tint = if (ep.isDownloaded) BonusGreen else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
fun FullAudioPlayerModal(
    playerState: AudioPlayerState,
    onDismiss: () -> Unit,
    onOpenCarMode: () -> Unit = {},
    onTogglePlay: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSeekBy: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSleepTimerChange: (Int?) -> Unit,
    onToggleMute: () -> Unit
) {
    val series = playerState.series ?: return
    val episode = playerState.episode ?: return
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    val sleepOptions = listOf(null, 5, 15, 30)
    var showTranscript by remember { mutableStateOf(true) }
    val metrics = LocalAdaptiveMetrics.current
    val useTwoPane = metrics.isWideScreen || metrics.isLandscape

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(series.tintHex).copy(alpha = 0.28f),
                            ObsidianBg,
                            ObsidianBg
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("full_audio_player_modal")
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("player_collapse_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize player",
                        tint = TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = series.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenCarMode,
                        modifier = Modifier.testTag("player_car_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Car Drive Mode",
                            tint = Color(0xFF38BDF8)
                        )
                    }
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            imageVector = if (playerState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Toggle narration voice",
                            tint = TextPrimary
                        )
                    }
                }
            }

            if (useTwoPane) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 960.dp)
                        .weight(1f)
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            shadowElevation = 16.dp,
                            modifier = Modifier.size(if (metrics.isExpanded) 260.dp else 190.dp)
                        ) {
                            Image(
                                painter = painterResource(id = coverDrawableForVariant(series.coverVariant)),
                                contentDescription = series.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        AudioWaveformBars(isPlaying = playerState.isPlaying)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1.1f)
                    ) {
                        Text(
                            text = "Ep${episode.episodeNumber} - ${episode.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${series.displayTitle}  •  ${series.author}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = CardSurface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTranscript = !showTranscript }
                        ) {
                            Text(
                                text = if (showTranscript) episode.scriptText else "Tap to show episode transcript",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (showTranscript) TextSecondary else CoinGold,
                                maxLines = if (showTranscript) 3 else 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        PlayerControlsBlock(
                            playerState = playerState,
                            speeds = speeds,
                            sleepOptions = sleepOptions,
                            onSeekTo = onSeekTo,
                            onSeekBy = onSeekBy,
                            onPrevious = onPrevious,
                            onNext = onNext,
                            onTogglePlay = onTogglePlay,
                            onSpeedChange = onSpeedChange,
                            onSleepTimerChange = onSleepTimerChange
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(18.dp))

                // Cover Art
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 16.dp,
                    modifier = Modifier.size(240.dp)
                ) {
                    Image(
                        painter = painterResource(id = coverDrawableForVariant(series.coverVariant)),
                        contentDescription = series.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                AudioWaveformBars(isPlaying = playerState.isPlaying)

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Ep${episode.episodeNumber} - ${episode.title}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${series.displayTitle}  •  ${series.author}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = CardSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTranscript = !showTranscript }
                ) {
                    Text(
                        text = if (showTranscript) episode.scriptText else "Tap to show episode transcript",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (showTranscript) TextSecondary else CoinGold,
                        maxLines = if (showTranscript) 3 else 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                PlayerControlsBlock(
                    playerState = playerState,
                    speeds = speeds,
                    sleepOptions = sleepOptions,
                    onSeekTo = onSeekTo,
                    onSeekBy = onSeekBy,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onTogglePlay = onTogglePlay,
                    onSpeedChange = onSpeedChange,
                    onSleepTimerChange = onSleepTimerChange
                )
            }
        }
    }
}

@Composable
private fun PlayerControlsBlock(
    playerState: AudioPlayerState,
    speeds: List<Float>,
    sleepOptions: List<Int?>,
    onSeekTo: (Int) -> Unit,
    onSeekBy: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTogglePlay: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSleepTimerChange: (Int?) -> Unit
) {
    Slider(
        value = playerState.positionSeconds.toFloat(),
        onValueChange = { onSeekTo(it.toInt()) },
        valueRange = 0f..playerState.durationSeconds.toFloat().coerceAtLeast(1f),
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = CrimsonPrimary,
            inactiveTrackColor = SubtleBorder
        ),
        modifier = Modifier.fillMaxWidth()
    )
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = formatDuration(playerState.positionSeconds),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = formatDuration(playerState.durationSeconds),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous episode", tint = TextPrimary, modifier = Modifier.size(30.dp))
        }
        IconButton(onClick = { onSeekBy(-10) }) {
            Icon(Icons.Default.Replay10, contentDescription = "Rewind 10 seconds", tint = TextPrimary, modifier = Modifier.size(30.dp))
        }
        Surface(
            color = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .size(66.dp)
                .clickable(onClick = onTogglePlay)
                .testTag("full_player_play_pause")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_pause),
                    tint = ObsidianBg,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        IconButton(onClick = { onSeekBy(10) }) {
            Icon(Icons.Default.Forward10, contentDescription = "Forward 10 seconds", tint = TextPrimary, modifier = Modifier.size(30.dp))
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Default.SkipNext, contentDescription = "Next episode", tint = TextPrimary, modifier = Modifier.size(30.dp))
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.clickable {
                val nextIdx = (speeds.indexOf(playerState.speed) + 1) % speeds.size
                onSpeedChange(speeds[nextIdx])
            }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${playerState.speed}x Speed", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            }
        }

        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.clickable {
                val nextIdx = (sleepOptions.indexOf(playerState.sleepTimerMinutes) + 1) % sleepOptions.size
                onSleepTimerChange(sleepOptions[nextIdx])
            }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.NightlightRound, contentDescription = null, tint = PremiumPurple, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = playerState.sleepTimerMinutes?.let { "${it}m Sleep" } ?: "Sleep Off",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun AudioWaveformBars(isPlaying: Boolean) {
    val transition = rememberInfiniteTransition(label = "wave")
    val bars = 14
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(26.dp)
    ) {
        for (i in 0 until bars) {
            val anim by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 360 + (i % 5) * 110, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$i"
            )
            val heightFraction = if (isPlaying) anim else 0.22f
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height((24 * heightFraction).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (i % 2 == 0) CrimsonPrimary else CoinGold)
            )
        }
    }
}
