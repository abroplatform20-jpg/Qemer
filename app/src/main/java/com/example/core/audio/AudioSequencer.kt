package com.example.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.core.engine.SoundPack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural Ethiopian pentatonic audio synthesizer (krar/begena plucked transients,
 * kebero rhythmic bass thump, warm resolve chimes, and gentle basalt fracture taps)
 * with tactile stone haptic feedback.
 */
class AudioSequencer(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22_050
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile var audioEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile var soundPack: SoundPack = SoundPack.TIZITA

    fun playTilePluck(pitchIndex: Int, accent: Boolean = false) {
        if (audioEnabled) {
            val scale = soundPack.scaleHz
            val freq = scale[pitchIndex.coerceIn(0, scale.lastIndex)]
            scope.launch {
                val pcm = synthesizePluck(
                    frequencyHz = freq,
                    durationSec = if (accent) 0.42 else 0.30,
                    brightness = if (soundPack == SoundPack.BATI) 0.28 else 0.42,
                    gain = if (accent) 0.65 else 0.52,
                )
                playPcm(pcm)
            }
        }
        vibrateTap(if (accent) 22L else 12L, if (accent) 160 else 100)
    }

    fun playTelegraphPulse(pitchIndex: Int) {
        if (audioEnabled) {
            val scale = soundPack.scaleHz
            val freq = scale[pitchIndex.coerceIn(0, scale.lastIndex)]
            scope.launch {
                val pcm = synthesizePluck(
                    frequencyHz = freq,
                    durationSec = 0.36,
                    brightness = 0.36,
                    gain = 0.48,
                )
                playPcm(pcm)
            }
        }
    }

    fun playKeberoStart() {
        if (audioEnabled) {
            scope.launch {
                val pcm = synthesizeKebero(durationSec = 0.24, startHz = 140.0, endHz = 56.0, gain = 0.58)
                playPcm(pcm)
            }
        }
        vibrateTap(18L, 120)
    }

    fun playFracturedEcho() {
        if (audioEnabled) {
            scope.launch {
                // Soft, low hollow basalt tone — never a punishing buzzer
                val pcm = synthesizeHollowTap(frequencyHz = 165.0, durationSec = 0.22, gain = 0.42)
                playPcm(pcm)
            }
        }
        vibrateDoubleSoft()
    }

    fun playBoardCleared() {
        if (audioEnabled) {
            val scale = soundPack.scaleHz
            scope.launch {
                val chordIndices = listOf(0, 2, 4, 5)
                chordIndices.forEachIndexed { idx, scaleIdx ->
                    val freq = scale[scaleIdx.coerceIn(0, scale.lastIndex)]
                    val pcm = synthesizePluck(freq, durationSec = 0.55, brightness = 0.45, gain = 0.45)
                    scope.launch { playPcm(pcm) }
                    delay(75L)
                }
                val drum = synthesizeKebero(durationSec = 0.26, startHz = 132.0, endHz = 54.0, gain = 0.45)
                playPcm(drum)
            }
        }
        vibrateSuccessPattern()
    }

    fun playStampUnlocked() {
        if (audioEnabled) {
            val scale = soundPack.scaleHz
            scope.launch {
                listOf(4, 6, 8).forEach { i ->
                    val pcm = synthesizePluck(scale[i], durationSec = 0.48, brightness = 0.5, gain = 0.48)
                    launch { playPcm(pcm) }
                    delay(85L)
                }
            }
        }
    }

    private fun synthesizePluck(
        frequencyHz: Double,
        durationSec: Double,
        brightness: Double,
        gain: Double,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Fast tactile pluck attack, warm exponential string decay
            val attack = (t / 0.006).coerceAtMost(1.0)
            val env = attack * exp(-t * 6.5)
            val fundamental = sin(2.0 * PI * frequencyHz * t)
            val second = sin(2.0 * PI * frequencyHz * 2.0 * t) * brightness * exp(-t * 10.0)
            val third = sin(2.0 * PI * frequencyHz * 3.0 * t) * (brightness * 0.4) * exp(-t * 15.0)
            val sample = (fundamental + second + third) * env * gain
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeKebero(
        durationSec: Double,
        startHz: Double,
        endHz: Double,
        gain: Double,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = endHz + (startHz - endHz) * exp(-t * 24.0)
            phase += 2.0 * PI * freq / sampleRate
            val env = (t / 0.004).coerceAtMost(1.0) * exp(-t * 12.5)
            val body = sin(phase) + 0.2 * sin(phase * 2.1) * exp(-t * 20.0)
            val sample = body * env * gain
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeHollowTap(
        frequencyHz: Double,
        durationSec: Double,
        gain: Double,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (t / 0.005).coerceAtMost(1.0) * exp(-t * 14.0)
            val tone = sin(2.0 * PI * frequencyHz * t) + 0.35 * sin(2.0 * PI * (frequencyHz * 0.72) * t)
            val sample = tone * env * gain
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(pcm: ShortArray) {
        try {
            val byteSize = pcm.size * 2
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
                .setBufferSizeInBytes(byteSize)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Silently tolerate audio-device unavailability on headless/muted environments
        }
    }

    private fun vibrateTap(durationMs: Long, amplitude: Int) {
        if (!hapticsEnabled || vibrator?.hasVibrator() != true) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibrateDoubleSoft() {
        if (!hapticsEnabled || vibrator?.hasVibrator() != true) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 24L, 48L, 18L)
                val amps = intArrayOf(0, 120, 0, 80)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibrateSuccessPattern() {
        if (!hapticsEnabled || vibrator?.hasVibrator() != true) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 16L, 40L, 28L)
                val amps = intArrayOf(0, 110, 0, 180)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            }
        } catch (_: Throwable) {
        }
    }
}
