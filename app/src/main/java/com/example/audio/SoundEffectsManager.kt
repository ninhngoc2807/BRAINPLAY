package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Low-latency synthesized UI sound engine (soft marimba / glass chimes)
 * using Android AudioTrack with zero external audio asset bloat.
 */
object SoundEffectsManager {
    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val enabled = AtomicBoolean(true)

    fun setEnabled(isEnabled: Boolean) {
        enabled.set(isEnabled)
    }

    fun isEnabled(): Boolean = enabled.get()

    fun playTap() {
        playSequence(listOf(660.0 to 42), volume = 0.22f)
    }

    fun playFlip() {
        playSequence(listOf(523.25 to 45, 659.25 to 55), volume = 0.20f)
    }

    fun playCorrect() {
        playSequence(listOf(523.25 to 85, 659.25 to 140), volume = 0.34f)
    }

    fun playWrong() {
        playSequence(listOf(293.66 to 110, 220.0 to 160), volume = 0.28f)
    }

    fun playCelebration() {
        playSequence(
            listOf(
                523.25 to 80,
                659.25 to 80,
                783.99 to 90,
                1046.50 to 210
            ),
            volume = 0.36f
        )
    }

    fun playPetHappy() {
        playSequence(listOf(783.99 to 70, 987.77 to 120), volume = 0.30f)
    }

    private fun playSequence(notes: List<Pair<Double, Int>>, volume: Float) {
        if (!enabled.get()) return
        scope.launch {
            runCatching {
                val totalSamples = notes.sumOf { (_, ms) -> (SAMPLE_RATE * ms) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var offset = 0

                for ((freq, durationMs) in notes) {
                    val count = (SAMPLE_RATE * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val attack = (i.toDouble() / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-6.5 * t)
                        val fundamental = sin(2.0 * PI * freq * t)
                        val harmonic = 0.22 * sin(2.0 * PI * freq * 2.0 * t)
                        val sample = (fundamental + harmonic) * attack * decay * volume
                        pcm[offset + i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += count
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferBytes = maxOf(minBuf, pcm.size * 2)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalDurationMs = notes.sumOf { it.second }.toLong() + 80L
                kotlinx.coroutines.delay(totalDurationMs)
                track.stop()
                track.release()
            }
        }
    }
}
