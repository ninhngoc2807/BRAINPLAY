package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AmbientFocusMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes gentle ambient focus soundscapes (Rain, Ocean Waves, Warm White Noise)
 * offline using streaming AudioTrack without large bundled audio files.
 */
object AmbientFocusPlayer {
    private const val SAMPLE_RATE = 16000
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playbackJob: Job? = null
    private var currentMode: AmbientFocusMode = AmbientFocusMode.OFF

    fun start(mode: AmbientFocusMode) {
        if (mode == AmbientFocusMode.OFF) {
            stop()
            return
        }
        if (currentMode == mode && playbackJob?.isActive == true) return
        stop()
        currentMode = mode
        playbackJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                val chunkSize = 2048
                val buffer = ShortArray(chunkSize)
                val rng = Random(42)
                var lp1 = 0.0
                var lp2 = 0.0
                var phase = 0L

                while (isActive) {
                    for (i in 0 until chunkSize) {
                        val white = rng.nextDouble(-1.0, 1.0)
                        val sample = when (mode) {
                            AmbientFocusMode.RAIN -> {
                                // Filtered pink-like rain hiss + subtle droplet shimmer
                                lp1 = lp1 * 0.88 + white * 0.12
                                lp2 = lp2 * 0.72 + white * 0.28
                                val droplet = if (rng.nextInt(1400) == 0) 0.22 else 0.0
                                (lp1 * 0.75 + lp2 * 0.35 + droplet) * 0.22
                            }
                            AmbientFocusMode.OCEAN -> {
                                // Deep brown-filtered noise modulated by slow wave LFO (~0.11 Hz)
                                lp1 = (lp1 + white * 0.04).coerceIn(-1.0, 1.0)
                                val t = phase.toDouble() / SAMPLE_RATE
                                val lfo = 0.35 + 0.65 * (0.5 + 0.5 * sin(2.0 * PI * 0.11 * t))
                                lp1 * lfo * 0.35
                            }
                            AmbientFocusMode.WHITE_NOISE -> {
                                // Warm softened white noise (gentle low-pass)
                                lp1 = lp1 * 0.55 + white * 0.45
                                lp1 * 0.14
                            }
                            AmbientFocusMode.OFF -> 0.0
                        }
                        phase++
                        buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Exception) {
                // Safe no-op in headless/test environments
            } finally {
                runCatching {
                    track?.stop()
                    track?.release()
                }
            }
        }
    }

    fun stop() {
        currentMode = AmbientFocusMode.OFF
        playbackJob?.cancel()
        playbackJob = null
    }
}
