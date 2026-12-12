package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Lightweight procedural looping soundtrack synthesizer correlated to each level's landscape & name.
 * Uses AudioTrack MODE_STREAM on a background coroutine with zero external audio assets.
 */
class LevelMusicPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 16000

    @Volatile var muted: Boolean = false
    @Volatile var volMaster: Float = 0.85f
    @Volatile var volMusic: Float = 0.42f
    @Volatile var activeTheme: String = "diner"
    @Volatile var activeSeed: Int = 0
    @Volatile var playing: Boolean = false
    @Volatile var appBackgrounded: Boolean = false

    private var musicJob: Job? = null
    @Volatile private var currentTrack: AudioTrack? = null
    private val trackLock = Any()

    private data class MusicProfile(
        val bpm: Double,
        val scale: DoubleArray,
        val bassScale: DoubleArray,
        val leadWave: String, // "sine", "triangle", "square", "softsaw"
        val pattern: IntArray
    )

    private fun profileFor(theme: String, seed: Int): MusicProfile {
        val transpose = when (abs(seed) % 4) {
            1 -> 1.05946 // +1 semitone
            2 -> 0.94387 // -1 semitone
            3 -> 1.12246 // +2 semitones
            else -> 1.0
        }
        fun sc(vararg hz: Double) = DoubleArray(hz.size) { hz[it] * transpose }
        return when (theme) {
            "japan", "zen" -> MusicProfile(
                bpm = 96.0,
                scale = sc(293.66, 329.63, 392.00, 440.00, 523.25, 587.33),
                bassScale = sc(146.83, 196.00, 164.81, 146.83),
                leadWave = "sine",
                pattern = intArrayOf(0, 2, 4, 3, 5, 4, 2, 1)
            )
            "egypt", "desert" -> MusicProfile(
                bpm = 104.0,
                scale = sc(293.66, 311.13, 369.99, 392.00, 440.00, 466.16, 587.33),
                bassScale = sc(146.83, 155.56, 146.83, 110.00),
                leadWave = "triangle",
                pattern = intArrayOf(0, 1, 2, 4, 3, 2, 1, 0)
            )
            "space", "nebula", "mars" -> MusicProfile(
                bpm = 84.0,
                scale = sc(261.63, 329.63, 392.00, 493.88, 587.33, 659.25),
                bassScale = sc(130.81, 110.00, 146.83, 98.00),
                leadWave = "sine",
                pattern = intArrayOf(0, 2, 3, 5, 4, 3, 2, 1)
            )
            "arcade", "cyber" -> MusicProfile(
                bpm = 128.0,
                scale = sc(329.63, 392.00, 440.00, 493.88, 587.33, 659.25),
                bassScale = sc(164.81, 130.81, 146.83, 196.00),
                leadWave = "square",
                pattern = intArrayOf(0, 2, 4, 2, 5, 4, 3, 1)
            )
            "tropical", "pirate", "harbor" -> MusicProfile(
                bpm = 114.0,
                scale = sc(261.63, 293.66, 329.63, 392.00, 440.00, 523.25),
                bassScale = sc(130.81, 196.00, 174.61, 196.00),
                leadWave = "triangle",
                pattern = intArrayOf(0, 2, 3, 5, 3, 4, 2, 0)
            )
            "ocean", "aquarium", "reef" -> MusicProfile(
                bpm = 88.0,
                scale = sc(261.63, 293.66, 349.23, 392.00, 440.00, 523.25),
                bassScale = sc(130.81, 174.61, 146.83, 196.00),
                leadWave = "sine",
                pattern = intArrayOf(0, 1, 3, 5, 4, 3, 1, 2)
            )
            "arctic", "mountain" -> MusicProfile(
                bpm = 92.0,
                scale = sc(392.00, 440.00, 493.88, 587.33, 659.25, 783.99),
                bassScale = sc(196.00, 164.81, 146.83, 196.00),
                leadWave = "sine",
                pattern = intArrayOf(0, 3, 4, 5, 4, 2, 3, 1)
            )
            "volcano", "haunted" -> MusicProfile(
                bpm = 118.0,
                scale = sc(220.00, 246.94, 261.63, 311.13, 329.63, 440.00),
                bassScale = sc(110.00, 110.00, 103.83, 98.00),
                leadWave = "softsaw",
                pattern = intArrayOf(0, 0, 3, 2, 4, 3, 1, 0)
            )
            "concert", "carnival", "stadium" -> MusicProfile(
                bpm = 122.0,
                scale = sc(261.63, 329.63, 392.00, 440.00, 523.25, 587.33),
                bassScale = sc(130.81, 164.81, 174.61, 196.00),
                leadWave = "triangle",
                pattern = intArrayOf(0, 1, 2, 4, 5, 4, 2, 3)
            )
            "savanna", "jungle", "farm", "swamp", "forest" -> MusicProfile(
                bpm = 110.0,
                scale = sc(293.66, 329.63, 369.99, 440.00, 493.88, 587.33),
                bassScale = sc(146.83, 110.00, 123.47, 146.83),
                leadWave = "triangle",
                pattern = intArrayOf(0, 3, 2, 4, 5, 3, 1, 2)
            )
            "bakery", "candy", "paris" -> MusicProfile(
                bpm = 102.0,
                scale = sc(349.23, 392.00, 440.00, 523.25, 587.33, 698.46),
                bassScale = sc(174.61, 130.81, 146.83, 196.00),
                leadWave = "sine",
                pattern = intArrayOf(0, 2, 3, 5, 4, 2, 3, 1)
            )
            "cafe", "gallery", "library", "london" -> MusicProfile(
                bpm = 90.0,
                scale = sc(261.63, 311.13, 349.23, 392.00, 466.16, 523.25),
                bassScale = sc(130.81, 155.56, 174.61, 146.83),
                leadWave = "sine",
                pattern = intArrayOf(0, 2, 4, 3, 5, 3, 2, 1)
            )
            "olympus" -> MusicProfile(
                bpm = 124.0,
                scale = sc(293.66, 349.23, 440.00, 523.25, 587.33, 698.46),
                bassScale = sc(146.83, 116.54, 130.81, 146.83),
                leadWave = "softsaw",
                pattern = intArrayOf(0, 2, 4, 5, 4, 3, 2, 4)
            )
            else -> MusicProfile( // diner, desktop, lab, medieval, skyline
                bpm = 108.0,
                scale = sc(261.63, 293.66, 329.63, 392.00, 440.00, 523.25),
                bassScale = sc(130.81, 174.61, 196.00, 130.81),
                leadWave = "triangle",
                pattern = intArrayOf(0, 2, 4, 3, 5, 3, 2, 0)
            )
        }
    }

    fun setTrack(theme: String, levelSeed: Int, shouldPlay: Boolean) {
        activeTheme = theme
        activeSeed = levelSeed
        playing = shouldPlay
        if (shouldPlay && !appBackgrounded) {
            startIfNeeded()
        } else if (!shouldPlay) {
            killTrackImmediately()
        }
    }

    fun pauseForBackground() {
        appBackgrounded = true
        killTrackImmediately()
    }

    fun resumeFromBackground() {
        appBackgrounded = false
        if (playing && !muted) {
            startIfNeeded()
        }
    }

    fun stop() {
        playing = false
        killTrackImmediately()
    }

    private fun killTrackImmediately() {
        synchronized(trackLock) {
            musicJob?.cancel()
            musicJob = null
            val t = currentTrack
            currentTrack = null
            try {
                t?.pause()
                t?.flush()
                t?.stop()
                t?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun startIfNeeded() {
        if (appBackgrounded) return
        synchronized(trackLock) {
            if (musicJob?.isActive == true) return
            musicJob = scope.launch {
                var track: AudioTrack? = null
                try {
                    val minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ).coerceAtLeast(2048)
                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(minBuf)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()
                    synchronized(trackLock) {
                        if (appBackgrounded || !playing) {
                            track?.release()
                            return@launch
                        }
                        currentTrack = track
                    }
                    track.play()

                    var stepIdx = 0
                    var leadPhase = 0.0
                    var bassPhase = 0.0
                    var padPhase = 0.0
                    val chunkSamples = 1024
                    val pcm = ShortArray(chunkSamples)
                    var sampleInStep = 0

                    while (isActive && !appBackgrounded && playing) {
                        val gain = if (muted || !playing || appBackgrounded) 0.0 else (volMaster * volMusic).toDouble().coerceIn(0.0, 1.0)
                        if (gain <= 0.005) {
                            pcm.fill(0)
                            track.write(pcm, 0, pcm.size)
                            delay(35L)
                            continue
                        }

                        val prof = profileFor(activeTheme, activeSeed)
                        val stepDurSec = 60.0 / prof.bpm / 2.0
                        val stepLenSamples = (stepDurSec * sampleRate).toInt().coerceAtLeast(800)

                        for (i in 0 until chunkSamples) {
                            val patPos = stepIdx % prof.pattern.size
                            val noteSlot = (prof.pattern[patPos] + (abs(activeSeed) % 3)) % prof.scale.size
                            val leadFreq = prof.scale[noteSlot]
                            val bassFreq = prof.bassScale[(stepIdx / 2) % prof.bassScale.size]
                            val padFreq = bassFreq * 1.5

                            val p = sampleInStep.toDouble() / stepLenSamples
                            val leadEnv = (1.0 - exp(-p * 32.0)) * exp(-p * 4.4)
                            val bassEnv = (1.0 - exp(-p * 24.0)) * exp(-p * 2.6)

                            leadPhase += 2.0 * PI * leadFreq / sampleRate
                            bassPhase += 2.0 * PI * bassFreq / sampleRate
                            padPhase += 2.0 * PI * padFreq / sampleRate

                            val leadRaw = when (prof.leadWave) {
                                "triangle" -> (2.0 / PI) * asin(sin(leadPhase))
                                "square" -> if (sin(leadPhase) >= 0.0) 0.45 else -0.45
                                "softsaw" -> sin(leadPhase) * 0.65 + sin(leadPhase * 2.0) * 0.25 + sin(leadPhase * 3.0) * 0.10
                                else -> sin(leadPhase)
                            }
                            val bassRaw = sin(bassPhase) * 0.72 + (2.0 / PI) * asin(sin(bassPhase)) * 0.28
                            val padRaw = sin(padPhase) * 0.16

                            val mixed = (leadRaw * leadEnv * 0.11 + bassRaw * bassEnv * 0.12 + padRaw * 0.05) * gain
                            pcm[i] = (tanh(mixed * 1.1).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()

                            sampleInStep++
                            if (sampleInStep >= stepLenSamples) {
                                sampleInStep = 0
                                stepIdx++
                            }
                        }
                        if (!appBackgrounded && playing) {
                            track.write(pcm, 0, pcm.size)
                        }
                    }
                } catch (_: Throwable) {
                } finally {
                    synchronized(trackLock) {
                        if (currentTrack === track) currentTrack = null
                    }
                    try {
                        track?.pause()
                        track?.flush()
                        track?.stop()
                        track?.release()
                    } catch (_: Throwable) {
                    }
                }
            }
        }
    }
}
