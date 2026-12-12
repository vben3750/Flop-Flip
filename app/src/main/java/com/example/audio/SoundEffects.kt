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
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val activeTracks = AtomicInteger(0)
    private val maxConcurrentTracks = 5

    @Volatile var muted: Boolean = false
    @Volatile var appBackgrounded: Boolean = false
    @Volatile var volMaster: Float = 0.85f
    @Volatile var volFoodSfx: Float = 0.85f
    @Volatile var volModelSfx: Float = 0.90f
    @Volatile var volChargeSfx: Float = 0.28f
    @Volatile var volUiSfx: Float = 0.72f

    private val trackRegistry = mutableSetOf<AudioTrack>()

    private val pianoNotes = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33)
    private val chargePentatonic = doubleArrayOf(329.63, 369.99, 440.00, 493.88, 554.37, 659.25, 739.99, 880.00)

    private fun effFoodGain(): Double = if (muted || appBackgrounded) 0.0 else (volMaster * volFoodSfx).toDouble().coerceIn(0.0, 1.0)
    private fun effModelGain(): Double = if (muted || appBackgrounded) 0.0 else (volMaster * volModelSfx).toDouble().coerceIn(0.0, 1.0)
    private fun effChargeGain(): Double = if (muted || appBackgrounded) 0.0 else (volMaster * volChargeSfx).toDouble().coerceIn(0.0, 1.0)
    private fun effUiGain(): Double = if (muted || appBackgrounded) 0.0 else (volMaster * volUiSfx).toDouble().coerceIn(0.0, 1.0)

    fun pauseForBackground() {
        appBackgrounded = true
        val copy = synchronized(trackRegistry) { trackRegistry.toList() }
        for (t in copy) {
            try {
                t.pause()
                t.flush()
                t.stop()
            } catch (_: Throwable) {
            }
        }
    }

    fun resumeFromBackground() {
        appBackgrounded = false
    }

    /**
     * Gentle, dimmed incremental pan-charge pluck at discrete power notches (replaces harsh buzz).
     */
    fun playChargeTick(stepIndex: Int) {
        val gain = effChargeGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val durSec = 0.065
            val n = (durSec * sampleRate).toInt()
            val mix = DoubleArray(n)
            val freq = chargePentatonic[stepIndex.coerceIn(0, chargePentatonic.lastIndex)]
            val v = 0.14 * gain
            // Warm marimba-like soft pluck
            addSweep(mix, 0.0, 0.058, freq, freq * 1.01, v, "sine")
            addSweep(mix, 0.0, 0.025, freq * 2.0, freq * 1.98, v * 0.22, "triangle")
            writeAudioTrack(mixToPcm(mix), 85L)
        }
    }

    fun playFlip(power: Float, foodId: String = "bacon", splashType: String = "grease") {
        val gain = effFoodGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        val pwr = power.coerceIn(0f, 1f)
        scope.launch {
            val durSec = 0.19
            val n = (durSec * sampleRate).toInt()
            val mix = DoubleArray(n)
            val pitchJitter = 0.90 + (abs(foodId.hashCode()) % 22) * 0.01
            val baseFreq = (160.0 + pwr * 155.0) * pitchJitter
            val foodProfile = classifyFood(foodId, splashType)
            val g = gain * 0.9

            when (foodProfile) {
                "sizzle" -> {
                    addSweep(mix, 0.0, 0.15, baseFreq * 0.95, baseFreq * 2.0, 0.21 * g, "sine")
                    addFilteredNoise(mix, 0.0, 0.14, (0.15 + pwr * 0.07) * g, highPass = true, cutoff = 0.65)
                }
                "gooey" -> {
                    addSweep(mix, 0.0, 0.16, baseFreq * 0.8, baseFreq * 1.85, 0.22 * g, "sine")
                    addSweep(mix, 0.02, 0.09, 250.0 * pitchJitter, 500.0 * pitchJitter, 0.11 * g, "sine")
                }
                "saucy" -> {
                    addSweep(mix, 0.0, 0.14, baseFreq * 0.9, baseFreq * 1.9, 0.21 * g, "triangle")
                    addFilteredNoise(mix, 0.01, 0.08, 0.11 * g, highPass = false, cutoff = 0.22)
                }
                "syrup" -> {
                    addSweep(mix, 0.0, 0.17, baseFreq * 0.78, baseFreq * 1.75, 0.23 * g, "sine")
                    addSweep(mix, 0.0, 0.07, 150.0, 410.0, 0.10 * g, "sine")
                }
                "crispy" -> {
                    addSweep(mix, 0.0, 0.13, baseFreq * 1.15, baseFreq * 2.25, 0.18 * g, "triangle")
                    addFilteredNoise(mix, 0.0, 0.065, 0.13 * g, highPass = true, cutoff = 0.55)
                }
                "soft" -> {
                    addSweep(mix, 0.0, 0.15, baseFreq * 0.92, baseFreq * 1.82, 0.21 * g, "sine")
                    addFilteredNoise(mix, 0.0, 0.09, 0.08 * g, highPass = false, cutoff = 0.16)
                }
                "slippery" -> addSweep(mix, 0.0, 0.17, baseFreq * 1.1, baseFreq * 2.8, 0.22 * g, "sine")
                "rubbery" -> addVibratoTone(mix, 0.0, 0.17, baseFreq * 0.95, baseFreq * 2.15, 24.0, 0.12, 0.22 * g)
                "juicy" -> {
                    addSweep(mix, 0.0, 0.15, baseFreq, baseFreq * 2.05, 0.21 * g, "sine")
                    addFilteredNoise(mix, 0.01, 0.075, 0.10 * g, highPass = false, cutoff = 0.30)
                }
                "crystal", "cosmic", "golden", "prism" -> {
                    addSweep(mix, 0.0, 0.15, baseFreq * 1.1, baseFreq * 2.2, 0.18 * g, "sine")
                    addSweep(mix, 0.02, 0.13, 1100.0 + pwr * 260.0, 1540.0 + pwr * 280.0, 0.11 * g, "sine")
                }
                else -> addSweep(mix, 0.0, 0.15, baseFreq, baseFreq * 2.05, 0.22 * g, "sine")
            }

            writeAudioTrack(mixToPcm(mix), 220L)
        }
    }

    fun playImpact(
        intensity: Float = 0.5f,
        material: String = "normal",
        foodId: String = "bacon",
        splashType: String = "grease",
        surface: String = "",
        modelKey: String = ""
    ) {
        val foodGain = effFoodGain()
        val modelGain = effModelGain()
        if (foodGain <= 0.01 && modelGain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        val imp = intensity.coerceIn(0.12f, 1f).toDouble()
        val surf = surface.ifEmpty { material }
        scope.launch {
            val durSec = when {
                surf in listOf(
                    "piano", "guitar", "harp", "violin", "trumpet", "sax", "accordion", "synth", "xylophone",
                    "bell", "anvil", "crystal", "sonar", "jelly", "space", "metal_heavy", "jukebox",
                    "animal_whale", "animal_lion", "animal_dino", "animal_dragon", "clock_chime", "ship_horn"
                ) -> 0.36
                surf.startsWith("animal_") || surf in listOf("duck", "balloon", "bouncy", "ketchup", "boombox", "toaster", "drums") -> 0.28
                else -> 0.22
            }
            val n = (durSec * sampleRate).toInt()
            val mix = DoubleArray(n)
            val baseVol = min(0.34, max(0.08, imp * 0.28))

            // Layer 1: Individualized Food landing sound (controlled by Food SFX slider)
            if (foodGain > 0.01) {
                val foodPitch = 0.86 + (abs(foodId.hashCode()) % 29) * 0.01
                synthesizeFoodImpact(mix, imp, baseVol * foodGain, classifyFood(foodId, splashType), foodPitch)
            }

            // Layer 2: Individualized Model/Surface landing sound (controlled by Model SFX slider)
            if (modelGain > 0.01) {
                val modelKeyFinal = modelKey.ifEmpty { surf }
                val modelPitch = 0.88 + (abs(modelKeyFinal.hashCode()) % 25) * 0.01
                synthesizeSurfaceImpact(mix, imp, baseVol * modelGain, surf, modelPitch)
            }

            writeAudioTrack(mixToPcm(mix), (durSec * 1000).toLong() + 45L)
        }
    }

    /**
     * Triggered when the player taps/clicks directly on an interactive level model!
     */
    fun playModelInteraction(surface: String, modelKey: String, toggledOn: Boolean = true) {
        val gain = effModelGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val durSec = 0.34
            val n = (durSec * sampleRate).toInt()
            val mix = DoubleArray(n)
            val vol = 0.28 * gain
            val pitch = 0.90 + (abs(modelKey.hashCode()) % 21) * 0.01
            if (surface == "pause_play") {
                val f1 = if (toggledOn) 523.25 else 659.25
                val f2 = if (toggledOn) 659.25 else 440.00
                addSweep(mix, 0.0, 0.09, f1, f1, vol * 0.85, "triangle")
                addSweep(mix, 0.075, 0.14, f2, f2, vol * 0.90, "triangle")
            } else {
                synthesizeSurfaceImpact(mix, 0.82, vol, surface, pitch)
            }
            writeAudioTrack(mixToPcm(mix), 360L)
        }
    }

    fun playTick() {
        val gain = effUiGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.032 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addSweep(mix, 0.0, 0.03, 880.0, 320.0, 0.20 * gain, "triangle")
            writeAudioTrack(mixToPcm(mix), 65L)
        }
    }

    fun playWin() {
        val gain = effUiGain()
        if (gain <= 0.01) return
        playArpeggio(listOf(523.25, 659.25, 783.99, 1046.5), stepSec = 0.075, noteSec = 0.30, volume = 0.25 * gain, waveform = "sine")
    }

    fun playAchievement() {
        val gain = effUiGain()
        if (gain <= 0.01) return
        playArpeggio(listOf(659.25, 987.77, 1318.5), stepSec = 0.085, noteSec = 0.28, volume = 0.23 * gain, waveform = "triangle")
    }

    fun playCancelCharge() {
        val gain = effChargeGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.09 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addSweep(mix, 0.0, 0.085, 290.0, 145.0, 0.16 * gain, "sine")
            writeAudioTrack(mixToPcm(mix), 100L)
        }
    }

    fun playGlassShatter() {
        val gain = effModelGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.28 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addFilteredNoise(mix, 0.0, 0.18, 0.26 * gain, highPass = true, cutoff = 0.78)
            addSweep(mix, 0.0, 0.14, 2480.0, 1820.0, 0.18 * gain, "sine")
            addSweep(mix, 0.03, 0.16, 3120.0, 2240.0, 0.14 * gain, "sine")
            addSweep(mix, 0.06, 0.15, 1920.0, 1320.0, 0.12 * gain, "triangle")
            writeAudioTrack(mixToPcm(mix), 300L)
        }
    }

    fun playBumperBoing() {
        val gain = effModelGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.24 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addVibratoTone(mix, 0.0, 0.22, 240.0, 760.0, 28.0, 0.16, 0.25 * gain)
            addSweep(mix, 0.0, 0.12, 880.0, 1320.0, 0.14 * gain, "triangle")
            writeAudioTrack(mixToPcm(mix), 260L)
        }
    }

    fun playTrampolineBoing() {
        val gain = effModelGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.28 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addVibratoTone(mix, 0.0, 0.26, 150.0, 540.0, 22.0, 0.22, 0.28 * gain)
            addSweep(mix, 0.02, 0.18, 220.0, 620.0, 0.14 * gain, "sine")
            writeAudioTrack(mixToPcm(mix), 290L)
        }
    }

    fun playPortalWarp() {
        val gain = effModelGain()
        if (gain <= 0.01) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.30 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addVibratoTone(mix, 0.0, 0.26, 320.0, 1180.0, 18.0, 0.18, 0.22 * gain)
            addSweep(mix, 0.05, 0.22, 1280.0, 440.0, 0.16 * gain, "sine")
            writeAudioTrack(mixToPcm(mix), 310L)
        }
    }

    fun playTrickShot(streak: Int) {
        val gain = effUiGain()
        if (gain <= 0.01) return
        val mult = 1.0 + (streak.coerceIn(0, 8) * 0.045)
        playArpeggio(
            listOf(587.33 * mult, 880.0 * mult, 1174.66 * mult),
            stepSec = 0.055,
            noteSec = 0.20,
            volume = 0.20 * gain,
            waveform = "triangle"
        )
    }

    fun playHeartLost() {
        val gain = effUiGain()
        if (gain <= 0.01) return
        playArpeggio(listOf(392.0, 311.13, 233.08), stepSec = 0.08, noteSec = 0.22, volume = 0.22 * gain, waveform = "triangle")
    }

    private fun classifyFood(foodId: String, splashType: String): String = when (foodId) {
        "bacon", "steak" -> "sizzle"
        "golden_bacon" -> "golden"
        "diamond_steak" -> "crystal"
        "galaxy_egg" -> "cosmic"
        "rainbow_toast" -> "prism"
        "fried_egg", "cheese_pull", "grilled_cheese", "smore", "bao_bun", "dumpling" -> "gooey"
        "taco", "croissant", "seaweed", "churro", "drumstick", "pretzel", "macaron", "bagel",
        "french_fry", "shrimp_tempura", "cookie" -> "crispy"
        "banana" -> "slippery"
        "licorice" -> "rubbery"
        "watermelon", "avocado", "fruit_roll" -> "juicy"
        "pancake_stack", "waffle", "crepe", "grilled_eel", "pie_slice" -> "syrup"
        "pizza_slice", "lasagna", "ribbon_pasta", "burger_patty", "ravioli", "hot_dog",
        "burrito", "jam_toast", "corn_dog" -> "saucy"
        "donut", "cinnamon_roll", "cupcake", "waffle_cone", "brownie", "onigiri",
        "sushi_nigiri", "cheese_wedge" -> "soft"
        else -> when (splashType) {
            "grease" -> "sizzle"
            "yolk" -> "gooey"
            "syrup" -> "syrup"
            "sauce" -> "saucy"
            "crumb" -> "crispy"
            "juice" -> "juicy"
            "frosting" -> "soft"
            "sparkle" -> "prism"
            else -> "soft"
        }
    }

    private fun synthesizeFoodImpact(mix: DoubleArray, imp: Double, vol: Double, profile: String, pMul: Double) {
        when (profile) {
            "sizzle" -> {
                addSweep(mix, 0.0, 0.075, (165.0 + imp * 55.0) * pMul, 62.0 * pMul, vol * 0.70, "triangle")
                addFilteredNoise(mix, 0.004, 0.16, vol * (0.46 + imp * 0.24), highPass = true, cutoff = 0.68)
            }
            "gooey" -> {
                addSweep(mix, 0.0, 0.07, (230.0 + imp * 60.0) * pMul, 95.0 * pMul, vol * 0.68, "sine")
                addSweep(mix, 0.032, 0.08, 125.0 * pMul, (340.0 + imp * 110.0) * pMul, vol * 0.48, "sine")
                addFilteredNoise(mix, 0.01, 0.06, vol * 0.30, highPass = false, cutoff = 0.25)
            }
            "saucy" -> {
                addSweep(mix, 0.0, 0.08, (185.0 + imp * 45.0) * pMul, 68.0 * pMul, vol * 0.66, "triangle")
                addSweep(mix, 0.022, 0.055, 290.0 * pMul, 480.0 * pMul, vol * 0.32, "sine")
                addFilteredNoise(mix, 0.005, 0.09, vol * 0.40, highPass = false, cutoff = 0.32)
            }
            "syrup" -> {
                addSweep(mix, 0.0, 0.095, (145.0 + imp * 35.0) * pMul, 56.0 * pMul, vol * 0.72, "sine")
                addSweep(mix, 0.045, 0.055, 190.0 * pMul, 430.0 * pMul, vol * 0.34, "sine")
            }
            "crispy" -> {
                addFilteredNoise(mix, 0.0, 0.032, vol * 0.70, highPass = true, cutoff = 0.52)
                addFilteredNoise(mix, 0.022, 0.028, vol * 0.54, highPass = true, cutoff = 0.60)
                addFilteredNoise(mix, 0.044, 0.034, vol * 0.42, highPass = true, cutoff = 0.56)
                addSweep(mix, 0.0, 0.045, (420.0 + imp * 140.0) * pMul, 145.0 * pMul, vol * 0.42, "triangle")
            }
            "soft" -> {
                addSweep(mix, 0.0, 0.085, (128.0 + imp * 32.0) * pMul, 52.0 * pMul, vol * 0.70, "sine")
                addFilteredNoise(mix, 0.0, 0.05, vol * 0.20, highPass = false, cutoff = 0.18)
            }
            "slippery" -> {
                addSweep(mix, 0.0, 0.095, (260.0 + imp * 80.0) * pMul, (620.0 + imp * 140.0) * pMul, vol * 0.54, "sine")
                addSweep(mix, 0.0, 0.06, 175.0 * pMul, 82.0 * pMul, vol * 0.46, "triangle")
            }
            "rubbery" -> addVibratoTone(mix, 0.0, 0.14, 190.0 * pMul, (390.0 + imp * 90.0) * pMul, 32.0, 0.16, vol * 0.60)
            "juicy" -> {
                addSweep(mix, 0.0, 0.075, (210.0 + imp * 50.0) * pMul, 84.0 * pMul, vol * 0.62, "sine")
                addFilteredNoise(mix, 0.006, 0.10, vol * 0.44, highPass = false, cutoff = 0.36)
                addSweep(mix, 0.03, 0.05, 380.0 * pMul, 640.0 * pMul, vol * 0.22, "sine")
            }
            "crystal" -> {
                addSweep(mix, 0.0, 0.16, (1820.0 + imp * 320.0) * pMul, 1740.0 * pMul, vol * 0.44, "sine")
                addSweep(mix, 0.01, 0.14, 2740.0 * pMul, 2660.0 * pMul, vol * 0.30, "sine")
            }
            "cosmic" -> {
                addVibratoTone(mix, 0.0, 0.17, (520.0 + imp * 140.0) * pMul, 880.0 * pMul, 18.0, 0.14, vol * 0.46)
                addSweep(mix, 0.02, 0.13, 1280.0 * pMul, 960.0 * pMul, vol * 0.24, "sine")
            }
            "golden" -> {
                addSweep(mix, 0.0, 0.15, (1180.0 + imp * 180.0) * pMul, 1090.0 * pMul, vol * 0.40, "triangle")
                addFilteredNoise(mix, 0.005, 0.12, vol * 0.34, highPass = true, cutoff = 0.68)
            }
            "prism" -> {
                addSweep(mix, 0.0, 0.12, 1046.5 * pMul, 1060.0 * pMul, vol * 0.28, "sine")
                addSweep(mix, 0.022, 0.12, 1318.5 * pMul, 1330.0 * pMul, vol * 0.26, "sine")
                addSweep(mix, 0.044, 0.12, 1568.0 * pMul, 1580.0 * pMul, vol * 0.24, "sine")
            }
        }
    }

    private fun synthesizeSurfaceImpact(mix: DoubleArray, imp: Double, vol: Double, surface: String, pMul: Double) {
        when (surface) {
            "floor" -> {
                addSweep(mix, 0.0, 0.09, 115.0 + imp * 30.0, 40.0, vol * 0.88, "triangle")
                addFilteredNoise(mix, 0.0, 0.035, vol * 0.30, highPass = false, cutoff = 0.15)
            }
            "food_soft" -> addSweep(mix, 0.0, 0.085, (118.0 + imp * 28.0) * pMul, 48.0 * pMul, vol * 0.64, "sine")
            "cardboard" -> {
                addSweep(mix, 0.0, 0.065, (225.0 + imp * 55.0) * pMul, 105.0 * pMul, vol * 0.72, "triangle")
                addFilteredNoise(mix, 0.0, 0.045, vol * 0.38, highPass = false, cutoff = 0.35)
            }
            "paper" -> {
                addFilteredNoise(mix, 0.0, 0.09, vol * 0.54, highPass = true, cutoff = 0.45)
                addSweep(mix, 0.0, 0.04, 340.0 * pMul, 190.0 * pMul, vol * 0.26, "triangle")
            }
            "glass" -> {
                val f = (1440.0 + imp * 340.0) * pMul
                addSweep(mix, 0.0, 0.15, f, f * 0.92, vol * 0.60, "sine")
                addSweep(mix, 0.0, 0.11, f * 1.51, f * 1.44, vol * 0.32, "sine")
            }
            "crystal" -> {
                val f = (1980.0 + imp * 360.0) * pMul
                addSweep(mix, 0.0, 0.28, f, f * 0.985, vol * 0.54, "sine")
                addSweep(mix, 0.0, 0.20, f * 1.505, f * 1.49, vol * 0.28, "sine")
            }
            "ice" -> {
                addSweep(mix, 0.0, 0.12, (1650.0 + imp * 380.0) * pMul, 1220.0 * pMul, vol * 0.50, "sine")
                addFilteredNoise(mix, 0.005, 0.11, vol * 0.44, highPass = true, cutoff = 0.72)
            }
            "ceramic" -> {
                addSweep(mix, 0.0, 0.10, (960.0 + imp * 200.0) * pMul, 740.0 * pMul, vol * 0.56, "sine")
                addSweep(mix, 0.0, 0.06, 1720.0 * pMul, 1480.0 * pMul, vol * 0.25, "sine")
            }
            "ceramic_wet" -> {
                addSweep(mix, 0.0, 0.11, (920.0 + imp * 180.0) * pMul, 720.0 * pMul, vol * 0.52, "sine")
                addSweep(mix, 0.018, 0.075, 290.0 * pMul, 580.0 * pMul, vol * 0.32, "sine")
                addFilteredNoise(mix, 0.012, 0.08, vol * 0.28, highPass = false, cutoff = 0.28)
            }
            "wood" -> {
                addSweep(mix, 0.0, 0.07, (310.0 + imp * 75.0) * pMul, 138.0 * pMul, vol * 0.76, "triangle")
                addSweep(mix, 0.0, 0.04, 620.0 * pMul, 390.0 * pMul, vol * 0.30, "sine")
            }
            "wood_water" -> {
                addSweep(mix, 0.0, 0.07, (290.0 + imp * 60.0) * pMul, 130.0 * pMul, vol * 0.66, "triangle")
                addFilteredNoise(mix, 0.015, 0.12, vol * 0.40, highPass = false, cutoff = 0.34)
                addSweep(mix, 0.02, 0.08, 250.0, 520.0, vol * 0.25, "sine")
            }
            "water" -> {
                addFilteredNoise(mix, 0.0, 0.16, vol * 0.60, highPass = false, cutoff = 0.38)
                addSweep(mix, 0.01, 0.09, 240.0 * pMul, 590.0 * pMul, vol * 0.34, "sine")
            }
            "stone" -> {
                addSweep(mix, 0.0, 0.065, (195.0 + imp * 65.0) * pMul, 72.0 * pMul, vol * 0.82, "triangle")
                addFilteredNoise(mix, 0.0, 0.04, vol * 0.46, highPass = false, cutoff = 0.26)
            }
            "metal_hollow" -> {
                val f = (540.0 + imp * 160.0) * pMul
                addSweep(mix, 0.0, 0.15, f, f * 0.74, vol * 0.62, "triangle")
                addSweep(mix, 0.0, 0.12, f * 1.63, f * 1.48, vol * 0.32, "sine")
            }
            "tin_can" -> {
                val f = (680.0 + imp * 180.0) * pMul
                addSweep(mix, 0.0, 0.13, f, f * 0.80, vol * 0.56, "triangle")
                addSweep(mix, 0.025, 0.10, f * 1.38, f * 1.15, vol * 0.34, "triangle")
            }
            "metal_heavy" -> {
                val f = (430.0 + imp * 110.0) * pMul
                addSweep(mix, 0.0, 0.28, f, f * 0.94, vol * 0.64, "triangle")
                addSweep(mix, 0.0, 0.24, f * 1.47, f * 1.42, vol * 0.38, "sine")
                addSweep(mix, 0.0, 0.16, f * 2.31, f * 2.24, vol * 0.20, "sine")
            }
            "anvil" -> {
                addSweep(mix, 0.0, 0.30, (880.0 + imp * 120.0) * pMul, 845.0 * pMul, vol * 0.62, "triangle")
                addSweep(mix, 0.0, 0.26, 1340.0 * pMul, 1310.0 * pMul, vol * 0.42, "sine")
                addSweep(mix, 0.0, 0.18, 2120.0 * pMul, 2060.0 * pMul, vol * 0.22, "sine")
            }
            "bell", "clock_chime" -> {
                val f = 330.0 * pMul
                addSweep(mix, 0.0, 0.32, f, f * 0.99, vol * 0.60, "sine")
                addSweep(mix, 0.0, 0.28, f * 2.0, f * 1.98, vol * 0.40, "sine")
                addSweep(mix, 0.0, 0.20, f * 3.0, f * 2.97, vol * 0.22, "triangle")
            }
            "toaster" -> {
                addSweep(mix, 0.0, 0.14, 240.0, 560.0, vol * 0.52, "sine")
                addSweep(mix, 0.02, 0.22, 1680.0 * pMul, 1650.0 * pMul, vol * 0.46, "sine")
            }
            "sonar" -> {
                addSweep(mix, 0.0, 0.10, 440.0, 260.0, vol * 0.52, "triangle")
                addSweep(mix, 0.03, 0.28, 1260.0 * pMul, 1245.0 * pMul, vol * 0.50, "sine")
            }
            // ---- MUSICAL INSTRUMENTS ----
            "piano" -> {
                val root = pianoNotes[Random.nextInt(pianoNotes.size)]
                addSweep(mix, 0.0, 0.34, root, root, vol * 0.66, "triangle")
                addSweep(mix, 0.0, 0.28, root * 1.25, root * 1.25, vol * 0.36, "sine")
                addSweep(mix, 0.0, 0.24, root * 1.5, root * 1.5, vol * 0.32, "sine")
                addSweep(mix, 0.0, 0.16, root * 2.0, root * 2.0, vol * 0.20, "sine")
            }
            "guitar" -> {
                val notes = doubleArrayOf(196.0, 246.94, 293.66, 392.0)
                notes.forEachIndexed { idx, f ->
                    addSweep(mix, idx * 0.018, 0.28, f * pMul, f * pMul * 0.996, vol * 0.42, "triangle")
                }
            }
            "harp" -> {
                val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 1318.5)
                notes.forEachIndexed { idx, f ->
                    addSweep(mix, idx * 0.024, 0.26, f, f, vol * 0.36, "sine")
                }
            }
            "violin" -> {
                val f = 440.0 * pMul
                addVibratoTone(mix, 0.0, 0.32, f, f * 1.01, 6.2, 0.025, vol * 0.52)
                addSweep(mix, 0.0, 0.28, f * 2.0, f * 2.0, vol * 0.24, "sawtooth")
            }
            "drums" -> {
                addSweep(mix, 0.0, 0.14, 170.0, 52.0, vol * 0.90, "sine")
                addFilteredNoise(mix, 0.015, 0.12, vol * 0.62, highPass = true, cutoff = 0.58)
            }
            "sax" -> {
                val f = 311.13 * pMul
                addVibratoTone(mix, 0.0, 0.28, f * 0.94, f * 1.06, 5.5, 0.03, vol * 0.56)
                addSweep(mix, 0.0, 0.22, f * 2.0, f * 2.08, vol * 0.26, "sawtooth")
            }
            "trumpet" -> {
                val f = 523.25 * pMul
                addSweep(mix, 0.0, 0.11, f, f, vol * 0.50, "sawtooth")
                addSweep(mix, 0.10, 0.22, f * 1.25, f * 1.25, vol * 0.54, "sawtooth")
            }
            "xylophone" -> {
                val f = pianoNotes[Random.nextInt(pianoNotes.size)] * 2.0
                addSweep(mix, 0.0, 0.18, f, f, vol * 0.64, "sine")
                addSweep(mix, 0.0, 0.06, f * 3.0, f * 2.95, vol * 0.28, "triangle")
            }
            "accordion" -> {
                val f = 261.63 * pMul
                addSweep(mix, 0.0, 0.28, f, f, vol * 0.36, "sawtooth")
                addSweep(mix, 0.0, 0.28, f * 1.25, f * 1.25, vol * 0.32, "sawtooth")
                addSweep(mix, 0.0, 0.28, f * 1.50, f * 1.50, vol * 0.28, "triangle")
            }
            "synth", "jukebox" -> {
                val f = pianoNotes[Random.nextInt(pianoNotes.size)]
                addSweep(mix, 0.0, 0.22, f, f * 1.005, vol * 0.44, "square")
                addSweep(mix, 0.04, 0.24, f * 1.5, f * 1.5, vol * 0.34, "sawtooth")
            }
            // ---- ANIMATED ANIMALS ----
            "animal_hippo" -> {
                addSweep(mix, 0.0, 0.12, 130.0, 65.0, vol * 0.82, "sawtooth")
                addSweep(mix, 0.09, 0.12, 95.0, 145.0, vol * 0.62, "triangle")
            }
            "animal_croc" -> {
                addFilteredNoise(mix, 0.0, 0.04, vol * 0.85, highPass = true, cutoff = 0.48)
                addSweep(mix, 0.0, 0.07, 460.0, 110.0, vol * 0.78, "triangle")
            }
            "animal_shark" -> {
                addSweep(mix, 0.0, 0.08, 280.0, 75.0, vol * 0.76, "sawtooth")
                addFilteredNoise(mix, 0.02, 0.16, vol * 0.56, highPass = false, cutoff = 0.34)
            }
            "animal_whale" -> {
                addVibratoTone(mix, 0.0, 0.34, 240.0, 440.0, 4.5, 0.06, vol * 0.64)
                addFilteredNoise(mix, 0.05, 0.15, vol * 0.32, highPass = true, cutoff = 0.42)
            }
            "animal_dino" -> {
                addVibratoTone(mix, 0.0, 0.28, 220.0, 95.0, 28.0, 0.18, vol * 0.74)
                addFilteredNoise(mix, 0.01, 0.18, vol * 0.44, highPass = false, cutoff = 0.28)
            }
            "animal_frog" -> {
                addVibratoTone(mix, 0.0, 0.10, 180.0, 390.0, 38.0, 0.16, vol * 0.68)
                addVibratoTone(mix, 0.11, 0.11, 210.0, 480.0, 38.0, 0.16, vol * 0.60)
            }
            "animal_bird" -> {
                addSweep(mix, 0.0, 0.08, 1280.0 * pMul, 2140.0 * pMul, vol * 0.60, "sine")
                addSweep(mix, 0.09, 0.09, 1780.0 * pMul, 1180.0 * pMul, vol * 0.52, "sine")
            }
            "animal_lion" -> {
                addVibratoTone(mix, 0.0, 0.30, 195.0, 82.0, 22.0, 0.20, vol * 0.72)
                addFilteredNoise(mix, 0.02, 0.22, vol * 0.38, highPass = false, cutoff = 0.22)
            }
            "animal_cat" -> {
                addSweep(mix, 0.0, 0.12, 620.0 * pMul, 920.0 * pMul, vol * 0.58, "triangle")
                addSweep(mix, 0.11, 0.14, 920.0 * pMul, 540.0 * pMul, vol * 0.50, "sine")
            }
            "animal_dog" -> {
                addSweep(mix, 0.0, 0.08, 360.0 * pMul, 580.0 * pMul, vol * 0.64, "triangle")
                addSweep(mix, 0.06, 0.09, 540.0 * pMul, 220.0 * pMul, vol * 0.58, "sawtooth")
            }
            "animal_bear" -> {
                addVibratoTone(mix, 0.0, 0.24, 140.0 * pMul, 85.0 * pMul, 24.0, 0.15, vol * 0.72)
            }
            "animal_dragon" -> {
                addVibratoTone(mix, 0.0, 0.26, 260.0, 120.0, 30.0, 0.16, vol * 0.66)
                addFilteredNoise(mix, 0.02, 0.24, vol * 0.52, highPass = true, cutoff = 0.50)
            }
            "animal_snake" -> {
                addFilteredNoise(mix, 0.0, 0.22, vol * 0.64, highPass = true, cutoff = 0.74)
                addSweep(mix, 0.02, 0.14, 1800.0, 1450.0, vol * 0.18, "sine")
            }
            // ---- SPECIAL EFFECTS & TOYS ----
            "duck" -> {
                addSweep(mix, 0.0, 0.085, 860.0 + imp * 180.0, 1520.0 + imp * 220.0, vol * 0.64, "sine")
                addSweep(mix, 0.08, 0.095, 1480.0, 920.0, vol * 0.52, "sine")
            }
            "balloon" -> {
                addSweep(mix, 0.0, 0.14, 250.0, 640.0 + imp * 120.0, vol * 0.66, "sine")
                addSweep(mix, 0.04, 0.09, 680.0, 980.0, vol * 0.30, "sine")
            }
            "bouncy" -> addVibratoTone(mix, 0.0, 0.20, 185.0 * pMul, (560.0 + imp * 120.0) * pMul, 26.0, 0.14, vol * 0.76)
            "jelly" -> addVibratoTone(mix, 0.0, 0.28, (220.0 + imp * 40.0) * pMul, 340.0 * pMul, 34.0, 0.26, vol * 0.72)
            "boombox" -> {
                addSweep(mix, 0.0, 0.20, 150.0, 42.0, vol * 0.90, "sine")
                addSweep(mix, 0.01, 0.12, 330.0 * pMul, 440.0 * pMul, vol * 0.36, "square")
            }
            "vinyl" -> {
                addSweep(mix, 0.0, 0.06, 380.0, 1280.0, vol * 0.52, "sawtooth")
                addSweep(mix, 0.055, 0.06, 1220.0, 340.0, vol * 0.42, "sawtooth")
            }
            "digital", "pause_play" -> {
                val f = (520.0 + imp * 260.0) * pMul
                addSweep(mix, 0.0, 0.055, f, f * 1.45, vol * 0.46, "square")
                addSweep(mix, 0.05, 0.065, f * 1.45, f * 1.85, vol * 0.34, "square")
            }
            "keycap" -> {
                addFilteredNoise(mix, 0.0, 0.02, vol * 0.64, highPass = true, cutoff = 0.58)
                addSweep(mix, 0.0, 0.03, 980.0 * pMul, 420.0 * pMul, vol * 0.46, "triangle")
                addSweep(mix, 0.032, 0.035, 620.0 * pMul, 260.0 * pMul, vol * 0.40, "triangle")
            }
            "clapper" -> {
                addFilteredNoise(mix, 0.0, 0.045, vol * 0.82, highPass = true, cutoff = 0.42)
                addSweep(mix, 0.0, 0.045, 760.0, 210.0, vol * 0.60, "triangle")
            }
            "camera_shutter" -> {
                addFilteredNoise(mix, 0.0, 0.028, vol * 0.72, highPass = true, cutoff = 0.62)
                addSweep(mix, 0.03, 0.06, 920.0, 1380.0, vol * 0.34, "sine")
            }
            "steam_whistle" -> {
                addSweep(mix, 0.0, 0.22, 740.0 * pMul, 760.0 * pMul, vol * 0.44, "sine")
                addSweep(mix, 0.0, 0.22, 932.0 * pMul, 945.0 * pMul, vol * 0.32, "sine")
                addFilteredNoise(mix, 0.0, 0.18, vol * 0.28, highPass = true, cutoff = 0.56)
            }
            "ship_horn" -> {
                addSweep(mix, 0.0, 0.32, 138.0 * pMul, 134.0 * pMul, vol * 0.66, "sawtooth")
                addSweep(mix, 0.0, 0.30, 207.0 * pMul, 201.0 * pMul, vol * 0.34, "triangle")
            }
            "magic_chime" -> {
                addSweep(mix, 0.0, 0.18, 1046.5 * pMul, 1060.0 * pMul, vol * 0.40, "sine")
                addSweep(mix, 0.04, 0.18, 1318.5 * pMul, 1330.0 * pMul, vol * 0.36, "sine")
                addSweep(mix, 0.08, 0.20, 1568.0 * pMul, 1580.0 * pMul, vol * 0.34, "sine")
            }
            "fire_crackle" -> {
                addFilteredNoise(mix, 0.0, 0.18, vol * 0.58, highPass = true, cutoff = 0.64)
                addSweep(mix, 0.0, 0.12, 180.0, 68.0, vol * 0.62, "triangle")
            }
            "plastic", "plastic_cup" -> {
                addSweep(mix, 0.0, 0.06, (660.0 + imp * 160.0) * pMul, 310.0 * pMul, vol * 0.60, "triangle")
                if (surface == "plastic_cup") {
                    addSweep(mix, 0.022, 0.06, 320.0, 610.0, vol * 0.32, "sine")
                }
            }
            "ketchup" -> {
                addFilteredNoise(mix, 0.0, 0.14, vol * 0.60, highPass = false, cutoff = 0.30)
                addVibratoTone(mix, 0.0, 0.14, 175.0, 92.0, 42.0, 0.25, vol * 0.54)
            }
            "melon" -> {
                addSweep(mix, 0.0, 0.11, (240.0 + imp * 40.0) * pMul, 118.0 * pMul, vol * 0.84, "sine")
                addSweep(mix, 0.0, 0.06, 460.0 * pMul, 290.0 * pMul, vol * 0.32, "triangle")
            }
            "space" -> {
                addVibratoTone(mix, 0.0, 0.26, (360.0 + imp * 140.0) * pMul, 740.0 * pMul, 16.0, 0.18, vol * 0.54)
                addSweep(mix, 0.02, 0.18, 920.0 * pMul, 520.0 * pMul, vol * 0.26, "sine")
            }
            "metal" -> {
                val f = (520.0 + imp * 180.0) * pMul
                addSweep(mix, 0.0, 0.12, f, f * 0.55, vol * 0.70, "triangle")
            }
            else -> addSweep(mix, 0.0, 0.09, (135.0 + imp * 45.0) * pMul, 48.0 * pMul, vol * 0.76, "triangle")
        }
    }

    private fun addSweep(
        mix: DoubleArray,
        startSec: Double,
        durSec: Double,
        startFreq: Double,
        endFreq: Double,
        volume: Double,
        waveform: String
    ) {
        val startIdx = (startSec * sampleRate).toInt().coerceAtLeast(0)
        val total = max(16, (durSec * sampleRate).toInt())
        var phase = 0.0
        val safeStart = max(20.0, startFreq)
        val safeEnd = max(20.0, endFreq)
        for (i in 0 until total) {
            val pos = startIdx + i
            if (pos >= mix.size) break
            val p = i.toDouble() / total
            val freq = safeStart * (safeEnd / safeStart).pow(p)
            phase += 2.0 * PI * freq / sampleRate
            val raw = when (waveform) {
                "triangle" -> (2.0 / PI) * asin(sin(phase))
                "square" -> if (sin(phase) >= 0.0) 0.7 else -0.7
                "sawtooth" -> (((phase / (2.0 * PI)) % 1.0) * 2.0 - 1.0) * 0.75
                else -> sin(phase)
            }
            val attack = min(1.0, i / (sampleRate * 0.008))
            val decay = (1.0 - p).pow(1.65)
            mix[pos] += raw * volume * attack * decay
        }
    }

    private fun addVibratoTone(
        mix: DoubleArray,
        startSec: Double,
        durSec: Double,
        startFreq: Double,
        endFreq: Double,
        vibHz: Double,
        vibDepth: Double,
        volume: Double
    ) {
        val startIdx = (startSec * sampleRate).toInt().coerceAtLeast(0)
        val total = max(16, (durSec * sampleRate).toInt())
        var phase = 0.0
        val safeStart = max(20.0, startFreq)
        val safeEnd = max(20.0, endFreq)
        for (i in 0 until total) {
            val pos = startIdx + i
            if (pos >= mix.size) break
            val p = i.toDouble() / total
            val t = i.toDouble() / sampleRate
            val baseF = safeStart * (safeEnd / safeStart).pow(p)
            val freq = baseF * (1.0 + sin(2.0 * PI * vibHz * t) * vibDepth)
            phase += 2.0 * PI * freq / sampleRate
            val attack = min(1.0, i / (sampleRate * 0.008))
            val decay = (1.0 - p).pow(1.45)
            mix[pos] += sin(phase) * volume * attack * decay
        }
    }

    private fun addFilteredNoise(
        mix: DoubleArray,
        startSec: Double,
        durSec: Double,
        volume: Double,
        highPass: Boolean,
        cutoff: Double
    ) {
        val startIdx = (startSec * sampleRate).toInt().coerceAtLeast(0)
        val total = max(16, (durSec * sampleRate).toInt())
        var lp = 0.0
        val alpha = cutoff.coerceIn(0.05, 0.95)
        for (i in 0 until total) {
            val pos = startIdx + i
            if (pos >= mix.size) break
            val p = i.toDouble() / total
            val white = Random.nextDouble() * 2.0 - 1.0
            lp += alpha * (white - lp)
            val filtered = if (highPass) (white - lp) else lp
            val attack = min(1.0, i / (sampleRate * 0.004))
            val decay = exp(-p * 3.6) * (1.0 - p)
            mix[pos] += filtered * volume * attack * decay
        }
    }

    private fun mixToPcm(mix: DoubleArray): ShortArray = ShortArray(mix.size) { i ->
        val softClipped = tanh(mix[i] * 1.15)
        (softClipped.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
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
                addSweep(mix, idx * stepSec, noteSec, freq, freq, volume, waveform)
            }
            writeAudioTrack(mixToPcm(mix), (totalDur * 1000).toLong() + 50L)
        }
    }

    private suspend fun writeAudioTrack(pcm: ShortArray, releaseDelayMs: Long) {
        if (appBackgrounded || muted) return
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
            if (appBackgrounded) {
                track.release()
                return
            }
            synchronized(trackRegistry) { trackRegistry.add(track) }
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(releaseDelayMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/muted environments
        } finally {
            if (track != null) {
                synchronized(trackRegistry) { trackRegistry.remove(track) }
            }
            try {
                track?.pause()
                track?.flush()
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
            activeTracks.decrementAndGet()
        }
    }
}
