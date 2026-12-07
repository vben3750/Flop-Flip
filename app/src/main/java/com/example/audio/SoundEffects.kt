package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val activeTracks = AtomicInteger(0)
    private val maxConcurrentTracks = 4

    @Volatile
    var muted: Boolean = false

    fun playFlip(power: Float) {
        if (muted) return
        val f0 = 170.0 + power * 165.0
        playTone(durationSec = 0.16, startFreq = f0, endFreq = f0 * 2.1, volume = 0.28, waveform = "sine")
    }

    fun playImpact(intensity: Float = 0.5f, material: String = "normal") {
        if (muted) return
        val vol = min(0.32, max(0.06, intensity * 0.26))
        when (material) {
            "glass", "ice" -> playTone(0.10, 1460.0 + intensity * 380.0, 1100.0, vol * 0.72, "sine")
            "bouncy" -> playTone(0.13, 210.0, 540.0, vol * 0.90, "sine")
            "metal" -> playTone(0.11, 520.0 + intensity * 180.0, 270.0, vol * 0.85, "triangle")
            else -> playTone(0.09, 135.0 + intensity * 45.0, 48.0, vol, "triangle")
        }
    }

    fun playTick() {
        if (muted) return
        playTone(0.03, 880.0, 320.0, 0.22, "triangle")
    }

    fun playWin() {
        if (muted) return
        playArpeggio(listOf(523.25, 659.25, 783.99, 1046.5), stepSec = 0.075, noteSec = 0.30, volume = 0.26, waveform = "sine")
    }

    fun playAchievement() {
        if (muted) return
        playArpeggio(listOf(659.25, 987.77, 1318.5), stepSec = 0.085, noteSec = 0.28, volume = 0.24, waveform = "triangle")
    }

    private fun playTone(
        durationSec: Double,
        startFreq: Double,
        endFreq: Double,
        volume: Double,
        waveform: String
    ) {
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val totalSamples = max(64, (durationSec * sampleRate).toInt())
            val pcm = ShortArray(totalSamples)
            var phase = 0.0
            for (i in 0 until totalSamples) {
                val p = i.toDouble() / totalSamples
                val freq = startFreq * (endFreq / startFreq).pow(p)
                phase += 2.0 * PI * freq / sampleRate
                val raw = if (waveform == "triangle") (2.0 / PI) * asin(sin(phase)) else sin(phase)
                val attack = min(1.0, i / (sampleRate * 0.012))
                val decay = (1.0 - p).pow(1.6)
                val sample = (raw * volume * attack * decay * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[i] = sample.toShort()
            }
            writeAudioTrack(pcm, (durationSec * 1000).toLong() + 40L)
        }
    }

    private fun playArpeggio(
        freqs: List<Double>,
        stepSec: Double,
        noteSec: Double,
        volume: Double,
        waveform: String
    ) {
        scope.launch {
            val totalDur = (freqs.size - 1) * stepSec + noteSec
            val totalSamples = max(64, (totalDur * sampleRate).toInt())
            val mix = DoubleArray(totalSamples)
            freqs.forEachIndexed { idx, freq ->
                val startIdx = (idx * stepSec * sampleRate).toInt()
                val noteSamples = (noteSec * sampleRate).toInt()
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    val pos = startIdx + i
                    if (pos >= totalSamples) break
                    val p = i.toDouble() / noteSamples
                    phase += 2.0 * PI * freq / sampleRate
                    val raw = if (waveform == "triangle") (2.0 / PI) * asin(sin(phase)) else sin(phase)
                    val attack = min(1.0, i / (sampleRate * 0.015))
                    val decay = (1.0 - p).pow(1.8)
                    mix[pos] += raw * volume * attack * decay
                }
            }
            val pcm = ShortArray(totalSamples) { i ->
                (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            writeAudioTrack(pcm, (totalDur * 1000).toLong() + 50L)
        }
    }

    private suspend fun writeAudioTrack(pcm: ShortArray, releaseDelayMs: Long) {
        if (activeTracks.incrementAndGet() > maxConcurrentTracks + 1) {
            activeTracks.decrementAndGet()
            return
        }
        var track: AudioTrack? = null
        try {
            val byteLen = pcm.size * 2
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
                .setBufferSizeInBytes(byteLen)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(releaseDelayMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/muted environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
            activeTracks.decrementAndGet()
        }
    }
}
