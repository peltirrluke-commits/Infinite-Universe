package com.example.platform

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundHapticsEngine {
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    fun playDockClick() {
        if (!enabled) return
        playToneSequence(listOf(ToneStep(freqHz = 620.0, durationMs = 38, volume = 0.22f)))
    }

    fun playColliderHum() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneStep(freqHz = 180.0, durationMs = 70, volume = 0.16f),
                ToneStep(freqHz = 270.0, durationMs = 80, volume = 0.18f)
            )
        )
    }

    fun playDiscoveryChime(isRareOrUnique: Boolean) {
        if (!enabled) return
        val steps = if (isRareOrUnique) {
            listOf(
                ToneStep(freqHz = 523.25, durationMs = 75, volume = 0.24f),
                ToneStep(freqHz = 659.25, durationMs = 75, volume = 0.24f),
                ToneStep(freqHz = 783.99, durationMs = 90, volume = 0.26f),
                ToneStep(freqHz = 1046.50, durationMs = 150, volume = 0.26f)
            )
        } else {
            listOf(
                ToneStep(freqHz = 440.0, durationMs = 65, volume = 0.20f),
                ToneStep(freqHz = 587.33, durationMs = 110, volume = 0.22f)
            )
        }
        playToneSequence(steps)
    }

    fun playIncidentBeep() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneStep(freqHz = 330.0, durationMs = 85, volume = 0.22f),
                ToneStep(freqHz = 293.66, durationMs = 115, volume = 0.22f)
            )
        )
    }

    private data class ToneStep(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Float
    )

    private fun playToneSequence(steps: List<ToneStep>) {
        audioScope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = steps.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                for (step in steps) {
                    val count = (sampleRate * step.durationMs) / 1000
                    for (i in 0 until count) {
                        if (cursor >= pcm.size) break
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-3.4 * progress)
                        val sample = sin(2.0 * PI * step.freqHz * i / sampleRate)
                        val value = (sample * attack * decay * step.volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[cursor++] = value.toShort()
                    }
                }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .build()
                try {
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    val waitMs = steps.sumOf { it.durationMs.toLong() } + 40L
                    kotlinx.coroutines.delay(waitMs)
                } finally {
                    try {
                        track.stop()
                    } catch (_: Exception) {
                    }
                    track.release()
                }
            } catch (_: Throwable) {
                // Gracefully ignored in Robolectric or headless environments
            }
        }
    }
}
