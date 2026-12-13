package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.player.AudioPlayerState
import com.example.ui.components.coverDrawableForVariant
import com.example.ui.components.formatDuration
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PremiumPurple
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun CarDriveModeOverlay(
    playerState: AudioPlayerState,
    isLandscape: Boolean,
    onTogglePlay: () -> Unit,
    onSeekBy: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onExitCarMode: () -> Unit
) {
    val series = playerState.series ?: return
    val episode = playerState.episode ?: return

    val infiniteTransition = rememberInfiniteTransition(label = "car_spectrum")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "car_wave_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PremiumPurple.copy(alpha = 0.25f),
                        Color(0xFF070912),
                        Color(0xFF04050A)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("car_drive_mode_overlay")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Car Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = CardSurfaceHigh,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Drive Mode",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CAR DRIVE MODE",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                Surface(
                    color = CardSurfaceHigh,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onExitCarMode)
                        .testTag("car_mode_exit_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit Drive Mode",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exit", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLandscape) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // Left: Art + Title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                    ) {
                        val metrics = LocalAdaptiveMetrics.current
                        val artSize = if (metrics.availableHeight < 460.dp) 124.dp else 164.dp
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.size(artSize)
                        ) {
                            Image(
                                painter = painterResource(id = coverDrawableForVariant(series.coverVariant)),
                                contentDescription = series.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Ep${episode.episodeNumber} - ${episode.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = series.displayTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Right: Glowing Car Spectrum + Giant Safe Controls
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxHeight()
                    ) {
                        CarSpectrumVisualizer(
                            isPlaying = playerState.isPlaying,
                            phase = wavePhase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CarProgressReadout(playerState)
                        Spacer(modifier = Modifier.height(18.dp))
                        CarLargeControlRow(
                            isPlaying = playerState.isPlaying,
                            onPrevious = onPrevious,
                            onRewind = { onSeekBy(-10) },
                            onTogglePlay = onTogglePlay,
                            onForward = { onSeekBy(10) },
                            onNext = onNext
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.size(190.dp)
                    ) {
                        Image(
                            painter = painterResource(id = coverDrawableForVariant(series.coverVariant)),
                            contentDescription = series.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Ep${episode.episodeNumber} - ${episode.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = series.displayTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    CarSpectrumVisualizer(
                        isPlaying = playerState.isPlaying,
                        phase = wavePhase,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                    )

                    CarProgressReadout(playerState)

                    CarLargeControlRow(
                        isPlaying = playerState.isPlaying,
                        onPrevious = onPrevious,
                        onRewind = { onSeekBy(-10) },
                        onTogglePlay = onTogglePlay,
                        onForward = { onSeekBy(10) },
                        onNext = onNext
                    )
                }
            }
        }
    }
}

@Composable
private fun CarProgressReadout(playerState: AudioPlayerState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { playerState.progress },
            color = Color(0xFF38BDF8),
            trackColor = SubtleBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(formatDuration(playerState.positionSeconds), color = TextSecondary, style = MaterialTheme.typography.labelLarge)
            Text(formatDuration(playerState.durationSeconds), color = TextSecondary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun CarLargeControlRow(
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onRewind: () -> Unit,
    onTogglePlay: () -> Unit,
    onForward: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        CarCircleButton(icon = Icons.Default.SkipPrevious, desc = "Previous", onClick = onPrevious)
        CarCircleButton(icon = Icons.Default.Replay10, desc = "Rewind 10s", onClick = onRewind)
        Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 12.dp,
            modifier = Modifier
                .size(80.dp)
                .clickable(onClick = onTogglePlay)
                .testTag("car_mode_play_pause")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play or pause",
                    tint = ObsidianBg,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        CarCircleButton(icon = Icons.Default.Forward10, desc = "Forward 10s", onClick = onForward)
        CarCircleButton(icon = Icons.Default.SkipNext, desc = "Next", onClick = onNext)
    }
}

@Composable
private fun CarCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Surface(
        color = CardSurface,
        shape = CircleShape,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .size(58.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = desc,
                tint = TextPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun CarSpectrumVisualizer(
    isPlaying: Boolean,
    phase: Float,
    modifier: Modifier = Modifier
) {
    val spectrumColors = listOf(
        Color(0xFF38BDF8),
        PremiumPurple,
        CrimsonPrimary,
        CoinGold
    )
    Canvas(modifier = modifier) {
        val barCount = 28
        val gap = size.width / (barCount * 1.9f)
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val normalizedPos = i.toFloat() / (barCount - 1)
            val envelope = 1f - abs(normalizedPos - 0.5f) * 1.55f
            val wave = if (isPlaying) {
                (0.35f + 0.65f * abs(sin(phase + i * 0.48f))).toFloat()
            } else {
                0.22f
            }
            val barHeight = (size.height * 0.9f * envelope.coerceAtLeast(0.18f) * wave).coerceAtLeast(10f)
            val x = i * (barWidth + gap)
            val color = spectrumColors[i % spectrumColors.size]
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = 0.45f)),
                    startY = centerY - barHeight / 2f,
                    endY = centerY + barHeight / 2f
                ),
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
