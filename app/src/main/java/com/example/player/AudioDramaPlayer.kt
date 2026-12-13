package com.example.player

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.data.EpisodeEntity
import com.example.data.SeriesEntity
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioPlayerState(
    val series: SeriesEntity? = null,
    val episode: EpisodeEntity? = null,
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 185,
    val durationSeconds: Int = 630,
    val speed: Float = 1.0f,
    val isMuted: Boolean = false,
    val sleepTimerMinutes: Int? = null
) {
    val progress: Float
        get() = (positionSeconds.toFloat() / durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
}

class AudioDramaPlayer(
    context: Context,
    private val scope: CoroutineScope,
    private val onProgressTick: (seriesId: String, episodeId: String, episodeNumber: Int, seconds: Int, duration: Int) -> Unit,
    private val onEpisodeCompleted: () -> Unit
) {
    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var tickerJob: Job? = null
    private var sleepJob: Job? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        tts?.language = Locale.US
                        ttsReady = true
                        val current = _state.value
                        if (current.isPlaying && !current.isMuted) {
                            speakCurrentScript()
                        }
                    } catch (_: Exception) {
                        ttsReady = false
                    }
                }
            }
        } catch (_: Exception) {
            tts = null
            ttsReady = false
        }
    }

    fun loadTrack(series: SeriesEntity, episode: EpisodeEntity, autoPlay: Boolean) {
        stopSpeech()
        val safeDuration = episode.durationSeconds.coerceAtLeast(60)
        val initialPosition = if (episode.listenedSeconds >= safeDuration) 0 else episode.listenedSeconds.coerceIn(0, safeDuration)
        _state.update {
            it.copy(
                series = series,
                episode = episode,
                positionSeconds = initialPosition,
                durationSeconds = safeDuration,
                isPlaying = autoPlay
            )
        }
        if (autoPlay) {
            startPlaybackInternal()
        } else {
            tickerJob?.cancel()
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        if (current.series == null || current.episode == null) return
        if (current.isPlaying) {
            pause()
        } else {
            if (current.positionSeconds >= current.durationSeconds) {
                _state.update { it.copy(positionSeconds = 0, isPlaying = true) }
            } else {
                _state.update { it.copy(isPlaying = true) }
            }
            startPlaybackInternal()
        }
    }

    fun pause() {
        _state.update { it.copy(isPlaying = false) }
        tickerJob?.cancel()
        stopSpeech()
    }

    fun seekTo(seconds: Int) {
        val maxDur = _state.value.durationSeconds
        val clamped = seconds.coerceIn(0, maxDur)
        _state.update { it.copy(positionSeconds = clamped) }
        val st = _state.value
        if (st.series != null && st.episode != null) {
            onProgressTick(st.series.id, st.episode.id, st.episode.episodeNumber, clamped, maxDur)
        }
    }

    fun seekBy(deltaSeconds: Int) {
        seekTo(_state.value.positionSeconds + deltaSeconds)
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(speed = speed) }
        try {
            tts?.setSpeechRate(speed)
        } catch (_: Exception) {}
    }

    fun toggleMute() {
        val nextMuted = !_state.value.isMuted
        _state.update { it.copy(isMuted = nextMuted) }
        if (nextMuted) {
            stopSpeech()
        } else if (_state.value.isPlaying) {
            speakCurrentScript()
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        _state.update { it.copy(sleepTimerMinutes = minutes) }
        if (minutes != null && minutes > 0) {
            sleepJob = scope.launch {
                delay(minutes * 60_000L)
                pause()
                _state.update { it.copy(sleepTimerMinutes = null) }
            }
        }
    }

    private fun startPlaybackInternal() {
        speakCurrentScript()
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (_state.value.isPlaying) {
                val speed = _state.value.speed.coerceAtLeast(0.5f)
                delay((1000L / speed).toLong().coerceAtLeast(250L))
                val current = _state.value
                if (!current.isPlaying) break
                val nextPos = current.positionSeconds + 1
                if (nextPos >= current.durationSeconds) {
                    _state.update { it.copy(positionSeconds = current.durationSeconds, isPlaying = false) }
                    stopSpeech()
                    onEpisodeCompleted()
                    break
                } else {
                    _state.update { it.copy(positionSeconds = nextPos) }
                    if (current.series != null && current.episode != null && nextPos % 5 == 0) {
                        onProgressTick(
                            current.series.id,
                            current.episode.id,
                            current.episode.episodeNumber,
                            nextPos,
                            current.durationSeconds
                        )
                    }
                }
            }
        }
    }

    private fun speakCurrentScript() {
        val current = _state.value
        if (!ttsReady || current.isMuted) return
        val script = current.episode?.scriptText ?: return
        try {
            tts?.setSpeechRate(current.speed)
            tts?.speak(script, TextToSpeech.QUEUE_FLUSH, null, current.episode.id)
        } catch (_: Exception) {}
    }

    private fun stopSpeech() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun release() {
        tickerJob?.cancel()
        sleepJob?.cancel()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
    }
}
