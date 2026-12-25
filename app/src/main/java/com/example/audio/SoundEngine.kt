package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    var soundEnabled: Boolean = true
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playPop() {
        vibrateLight(25L)
        if (!soundEnabled) return
        scope.launch {
            playSamples(generatePopSamples())
        }
    }

    fun playTrickLanded(streak: Int, isNewRecord: Boolean) {
        if (isNewRecord) {
            vibratePattern(longArrayOf(0, 40, 40, 60, 40, 90))
        } else {
            vibratePattern(longArrayOf(0, 35, 30, 55))
        }
        if (!soundEnabled) return
        scope.launch {
            val semitoneBoost = (streak - 1).coerceIn(0, 8)
            val pitchFactor = Math.pow(2.0, semitoneBoost / 12.0).toFloat()
            val samples = if (isNewRecord) {
                generateFanfareSamples(pitchFactor)
            } else {
                generateLandChordSamples(pitchFactor)
            }
            playSamples(samples)
        }
    }

    fun playBail() {
        vibratePattern(longArrayOf(0, 140, 50, 220))
        if (!soundEnabled) return
        scope.launch {
            playSamples(generateBailSamples())
        }
    }

    fun playTap() {
        vibrateLight(16L)
        if (!soundEnabled) return
        scope.launch {
            playSamples(generateClickSamples())
        }
    }

    private fun vibrateLight(durationMs: Long) {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(durationMs)
        }
    }

    private fun vibratePattern(timings: LongArray) {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(timings, -1))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(timings, -1)
        }
    }

    private fun playSamples(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteSize = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(minBuf, byteSize)
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 60L
            Thread.sleep(durationMs)
        } catch (_: Throwable) {
            // AudioTrack may fail in headless/test environments; ignore safely
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun generateClickSamples(): ShortArray {
        val count = (sampleRate * 0.045f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 85f)
            val v = sin(2.0 * PI * 980.0 * t) * env * 0.35
            (v * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun generatePopSamples(): ShortArray {
        val count = (sampleRate * 0.09f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val freq = 180.0 + 460.0 * exp(-t * 24.0)
            val env = exp(-t * 36.0)
            val v = sin(2.0 * PI * freq * t) * env * 0.55
            (v * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun generateLandChordSamples(pitchFactor: Float): ShortArray {
        val count = (sampleRate * 0.32f).toInt()
        val f1 = 440.0 * pitchFactor
        val f2 = 554.37 * pitchFactor
        val f3 = 659.25 * pitchFactor
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 7.5f) * (1f - exp(-t * 180f))
            val n1 = sin(2.0 * PI * f1 * t)
            val n2 = if (t > 0.04f) sin(2.0 * PI * f2 * t) else 0.0
            val n3 = if (t > 0.08f) sin(2.0 * PI * f3 * t) else 0.0
            val v = (n1 * 0.35 + n2 * 0.32 + n3 * 0.33) * env * 0.6
            (v * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun generateFanfareSamples(pitchFactor: Float): ShortArray {
        val count = (sampleRate * 0.52f).toInt()
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            var sample = 0.0
            for (idx in notes.indices) {
                val start = idx * 0.085f
                if (t >= start) {
                    val lt = t - start
                    val env = exp(-lt * 6.0f) * (1f - exp(-lt * 200f))
                    sample += sin(2.0 * PI * notes[idx] * pitchFactor * lt) * env * 0.25
                }
            }
            (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun generateBailSamples(): ShortArray {
        val count = (sampleRate * 0.38f).toInt()
        var seed = 42L
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val freq = 150.0 * exp(-t * 4.5) + 45.0
            val tone = sin(2.0 * PI * freq * t)
            seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
            val noise = ((seed % 2000L) - 1000L) / 1000.0
            val env = exp(-t * 6.5f)
            val v = (tone * 0.65 + noise * 0.35 * exp(-t * 14f)) * env * 0.72
            (v * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
