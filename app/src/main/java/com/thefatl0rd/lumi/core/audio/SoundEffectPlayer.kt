package com.thefatl0rd.lumi.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface SoundEffectPlayer {
    fun playOnChime()
    fun playOffPop()
    fun release()
}

/**
 * Synthesizes gentle, original sine-envelope UI chimes in memory using [AudioTrack].
 * Uses no external copyrighted audio or network calls, and never blocks torch operations.
 */
class AndroidSoundEffectPlayer(
    context: Context
) : SoundEffectPlayer {

    private val audioManager: AudioManager? =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activeJob: Job? = null

    override fun playOnChime() {
        if (!canPlayUiSound()) return
        playSamples(generateOnChimeSamples())
    }

    override fun playOffPop() {
        if (!canPlayUiSound()) return
        playSamples(generateOffPopSamples())
    }

    override fun release() {
        activeJob?.cancel()
        activeJob = null
    }

    private fun canPlayUiSound(): Boolean {
        val manager = audioManager ?: return false
        return manager.ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    private fun playSamples(samples: ShortArray) {
        activeJob?.cancel()
        activeJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val bufferBytes = samples.size * 2
                track = AudioTrack.Builder()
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

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
                kotlinx.coroutines.delay(durationMs)
            } catch (_: Exception) {
                // Audio failure must never disrupt flashlight control.
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun generateOnChimeSamples(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.22).toInt()
        val half = totalSamples / 2
        return ShortArray(totalSamples) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val freq = if (i < half) 1046.5 else 1567.98 // C6 -> G6
            val localT = if (i < half) t else (i - half).toDouble() / SAMPLE_RATE
            val env = exp(-localT * 18.0) * (1.0 - exp(-localT * 180.0))
            val value = sin(2.0 * PI * freq * localT) * env * 0.18
            (value * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun generateOffPopSamples(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.12).toInt()
        return ShortArray(totalSamples) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / totalSamples
            val freq = 780.0 - (360.0 * progress)
            val env = exp(-t * 28.0) * (1.0 - exp(-t * 220.0))
            val value = sin(2.0 * PI * freq * t) * env * 0.16
            (value * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private companion object {
        const val SAMPLE_RATE = 22050
    }
}

object NoOpSoundEffectPlayer : SoundEffectPlayer {
    override fun playOnChime() = Unit
    override fun playOffPop() = Unit
    override fun release() = Unit
}
