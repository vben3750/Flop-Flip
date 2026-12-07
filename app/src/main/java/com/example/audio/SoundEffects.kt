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
    private val maxConcurrentTracks = 4

    @Volatile
    var muted: Boolean = false

    private val pianoNotes = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)

    fun playFlip(power: Float, foodId: String = "bacon", splashType: String = "grease") {
        if (muted) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        val pwr = power.coerceIn(0f, 1f)
        scope.launch {
            val durSec = 0.20
            val n = (durSec * sampleRate).toInt()
            val mix = DoubleArray(n)
            val baseFreq = 165.0 + pwr * 165.0
            val foodProfile = classifyFood(foodId, splashType)

            when (foodProfile) {
                "sizzle" -> {
                    addSweep(mix, 0.0, 0.16, baseFreq * 0.95, baseFreq * 2.0, 0.24, "sine")
                    addFilteredNoise(mix, 0.0, 0.15, 0.18 + pwr * 0.08, highPass = true, cutoff = 0.65)
                }
                "gooey" -> {
                    addSweep(mix, 0.0, 0.17, baseFreq * 0.8, baseFreq * 1.85, 0.25, "sine")
                    addSweep(mix, 0.02, 0.09, 260.0, 520.0, 0.12, "sine")
                }
                "saucy" -> {
                    addSweep(mix, 0.0, 0.15, baseFreq * 0.9, baseFreq * 1.9, 0.23, "triangle")
                    addFilteredNoise(mix, 0.01, 0.09, 0.12, highPass = false, cutoff = 0.22)
                }
                "syrup" -> {
                    addSweep(mix, 0.0, 0.18, baseFreq * 0.78, baseFreq * 1.75, 0.26, "sine")
                    addSweep(mix, 0.0, 0.07, 150.0, 420.0, 0.11, "sine")
                }
                "crispy" -> {
                    addSweep(mix, 0.0, 0.14, baseFreq * 1.15, baseFreq * 2.3, 0.20, "triangle")
                    addFilteredNoise(mix, 0.0, 0.07, 0.14, highPass = true, cutoff = 0.55)
                }
                "soft" -> {
                    addSweep(mix, 0.0, 0.16, baseFreq * 0.92, baseFreq * 1.85, 0.23, "sine")
                    addFilteredNoise(mix, 0.0, 0.10, 0.09, highPass = false, cutoff = 0.16)
                }
                "slippery" -> {
                    addSweep(mix, 0.0, 0.18, baseFreq * 1.1, baseFreq * 2.85, 0.25, "sine")
                }
                "rubbery" -> {
                    addVibratoTone(mix, 0.0, 0.18, baseFreq * 0.95, baseFreq * 2.2, 24.0, 0.12, 0.25)
                }
                "juicy" -> {
                    addSweep(mix, 0.0, 0.16, baseFreq, baseFreq * 2.1, 0.23, "sine")
                    addFilteredNoise(mix, 0.01, 0.08, 0.11, highPass = false, cutoff = 0.30)
                }
                "crystal", "cosmic", "golden", "prism" -> {
                    addSweep(mix, 0.0, 0.16, baseFreq * 1.1, baseFreq * 2.25, 0.20, "sine")
                    addSweep(mix, 0.02, 0.14, 1120.0 + pwr * 280.0, 1560.0 + pwr * 320.0, 0.12, "sine")
                }
                else -> {
                    addSweep(mix, 0.0, 0.16, baseFreq, baseFreq * 2.1, 0.26, "sine")
                }
            }

            writeAudioTrack(mixToPcm(mix), 240L)
        }
    }

    fun playImpact(
        intensity: Float = 0.5f,
        material: String = "normal",
        foodId: String = "bacon",
        splashType: String = "grease",
        surface: String = ""
    ) {
        if (muted) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        val imp = intensity.coerceIn(0.12f, 1f).toDouble()
        val surf = surface.ifEmpty { material }
        scope.launch {
            val durSec = when (surf) {
                "piano", "bell", "anvil", "crystal", "sonar", "jelly", "space", "metal_heavy" -> 0.34
                "duck", "balloon", "bouncy", "ketchup", "boombox", "toaster" -> 0.26
                else -> 0.22
            }
            val n = (durSec * sampleRate).toInt()
            val mix = DoubleArray(n)
            val vol = min(0.34, max(0.08, imp * 0.28))

            // Layer 1: Food-specific impact sound
            synthesizeFoodImpact(mix, imp, vol, classifyFood(foodId, splashType))

            // Layer 2: Target / landing surface-specific sound
            synthesizeSurfaceImpact(mix, imp, vol, surf)

            writeAudioTrack(mixToPcm(mix), (durSec * 1000).toLong() + 45L)
        }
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

    private fun synthesizeFoodImpact(mix: DoubleArray, imp: Double, vol: Double, profile: String) {
        when (profile) {
            "sizzle" -> {
                // Warm meaty slap + hot pan sizzle fizz
                addSweep(mix, 0.0, 0.075, 165.0 + imp * 55.0, 62.0, vol * 0.72, "triangle")
                addFilteredNoise(mix, 0.004, 0.16, vol * (0.48 + imp * 0.25), highPass = true, cutoff = 0.68)
            }
            "gooey" -> {
                // Wet yolk / melted cheese squelch-splorch
                addSweep(mix, 0.0, 0.07, 230.0 + imp * 60.0, 95.0, vol * 0.70, "sine")
                addSweep(mix, 0.032, 0.08, 125.0, 340.0 + imp * 110.0, vol * 0.50, "sine")
                addFilteredNoise(mix, 0.01, 0.06, vol * 0.32, highPass = false, cutoff = 0.25)
            }
            "saucy" -> {
                // Juicy splat + wet sauce bubble
                addSweep(mix, 0.0, 0.08, 185.0 + imp * 45.0, 68.0, vol * 0.68, "triangle")
                addSweep(mix, 0.022, 0.055, 290.0, 480.0, vol * 0.34, "sine")
                addFilteredNoise(mix, 0.005, 0.09, vol * 0.42, highPass = false, cutoff = 0.32)
            }
            "syrup" -> {
                // Cushioned syrupy plop + sticky suction pop
                addSweep(mix, 0.0, 0.095, 145.0 + imp * 35.0, 56.0, vol * 0.75, "sine")
                addSweep(mix, 0.045, 0.055, 190.0, 430.0, vol * 0.36, "sine")
            }
            "crispy" -> {
                // Multi-burst crunchy crackle!
                addFilteredNoise(mix, 0.0, 0.032, vol * 0.72, highPass = true, cutoff = 0.52)
                addFilteredNoise(mix, 0.022, 0.028, vol * 0.56, highPass = true, cutoff = 0.60)
                addFilteredNoise(mix, 0.044, 0.034, vol * 0.44, highPass = true, cutoff = 0.56)
                addSweep(mix, 0.0, 0.045, 420.0 + imp * 140.0, 145.0, vol * 0.45, "triangle")
            }
            "soft" -> {
                // Cushioned doughy puff-thump
                addSweep(mix, 0.0, 0.085, 128.0 + imp * 32.0, 52.0, vol * 0.72, "sine")
                addFilteredNoise(mix, 0.0, 0.05, vol * 0.22, highPass = false, cutoff = 0.18)
            }
            "slippery" -> {
                // Comical banana slip-squish
                addSweep(mix, 0.0, 0.095, 260.0 + imp * 80.0, 620.0 + imp * 140.0, vol * 0.55, "sine")
                addSweep(mix, 0.0, 0.06, 175.0, 82.0, vol * 0.48, "triangle")
            }
            "rubbery" -> {
                // Whippy licorice boing-slap
                addVibratoTone(mix, 0.0, 0.14, 190.0, 390.0 + imp * 90.0, 32.0, 0.16, vol * 0.62)
            }
            "juicy" -> {
                // Wet fruity splosh
                addSweep(mix, 0.0, 0.075, 210.0 + imp * 50.0, 84.0, vol * 0.64, "sine")
                addFilteredNoise(mix, 0.006, 0.10, vol * 0.46, highPass = false, cutoff = 0.36)
                addSweep(mix, 0.03, 0.05, 380.0, 640.0, vol * 0.24, "sine")
            }
            "crystal" -> {
                // Diamond steak crystal clink
                addSweep(mix, 0.0, 0.16, 1820.0 + imp * 320.0, 1740.0, vol * 0.46, "sine")
                addSweep(mix, 0.01, 0.14, 2740.0, 2660.0, vol * 0.32, "sine")
            }
            "cosmic" -> {
                // Galaxy egg sci-fi warp shimmer
                addVibratoTone(mix, 0.0, 0.17, 520.0 + imp * 140.0, 880.0, 18.0, 0.14, vol * 0.48)
                addSweep(mix, 0.02, 0.13, 1280.0, 960.0, vol * 0.25, "sine")
            }
            "golden" -> {
                // 24K golden bacon: metallic chime + sizzle
                addSweep(mix, 0.0, 0.15, 1180.0 + imp * 180.0, 1090.0, vol * 0.42, "triangle")
                addFilteredNoise(mix, 0.005, 0.12, vol * 0.36, highPass = true, cutoff = 0.68)
            }
            "prism" -> {
                // Rainbow toast: bright sparkle triad
                addSweep(mix, 0.0, 0.12, 1046.5, 1060.0, vol * 0.30, "sine")
                addSweep(mix, 0.022, 0.12, 1318.5, 1330.0, vol * 0.28, "sine")
                addSweep(mix, 0.044, 0.12, 1568.0, 1580.0, vol * 0.26, "sine")
            }
        }
    }

    private fun synthesizeSurfaceImpact(mix: DoubleArray, imp: Double, vol: Double, surface: String) {
        when (surface) {
            "floor" -> {
                // Solid kitchen counter / floor thud
                addSweep(mix, 0.0, 0.09, 115.0 + imp * 30.0, 40.0, vol * 0.90, "triangle")
                addFilteredNoise(mix, 0.0, 0.035, vol * 0.32, highPass = false, cutoff = 0.15)
            }
            "food_soft" -> {
                // Landing on another soft food (burger, pancake, cake, donut, cheese wheel)
                addSweep(mix, 0.0, 0.085, 118.0 + imp * 28.0, 48.0, vol * 0.65, "sine")
            }
            "cardboard" -> {
                // Hollow cardboard box tap (pizza boxes, fries, popcorn, milk carton)
                addSweep(mix, 0.0, 0.065, 225.0 + imp * 55.0, 105.0, vol * 0.74, "triangle")
                addFilteredNoise(mix, 0.0, 0.045, vol * 0.40, highPass = false, cutoff = 0.35)
            }
            "paper" -> {
                // Crisp paper crinkle / rustle (the bill, sticky note, calendar, stamps, polaroid, folder)
                addFilteredNoise(mix, 0.0, 0.09, vol * 0.56, highPass = true, cutoff = 0.45)
                addSweep(mix, 0.0, 0.04, 340.0, 190.0, vol * 0.28, "triangle")
            }
            "glass" -> {
                // Resonant glass clink
                val f = 1440.0 + imp * 340.0
                addSweep(mix, 0.0, 0.15, f, f * 0.92, vol * 0.62, "sine")
                addSweep(mix, 0.0, 0.11, f * 1.51, f * 1.44, vol * 0.34, "sine")
            }
            "crystal" -> {
                // Delicate high wine glass / champagne tower / disco ball ring
                val f = 1980.0 + imp * 360.0
                addSweep(mix, 0.0, 0.28, f, f * 0.985, vol * 0.56, "sine")
                addSweep(mix, 0.0, 0.20, f * 1.505, f * 1.49, vol * 0.28, "sine")
            }
            "ice" -> {
                // Crisp icy clink + frosty scrape
                addSweep(mix, 0.0, 0.12, 1650.0 + imp * 380.0, 1220.0, vol * 0.52, "sine")
                addFilteredNoise(mix, 0.005, 0.11, vol * 0.46, highPass = true, cutoff = 0.72)
            }
            "ceramic" -> {
                // Porcelain dish tap
                addSweep(mix, 0.0, 0.10, 960.0 + imp * 200.0, 740.0, vol * 0.58, "sine")
                addSweep(mix, 0.0, 0.06, 1720.0, 1480.0, vol * 0.26, "sine")
            }
            "ceramic_wet" -> {
                // Ramen bowl / coffee mug / teapot: ceramic clink + warm splash
                addSweep(mix, 0.0, 0.11, 920.0 + imp * 180.0, 720.0, vol * 0.54, "sine")
                addSweep(mix, 0.018, 0.075, 290.0, 580.0, vol * 0.34, "sine")
                addFilteredNoise(mix, 0.012, 0.08, vol * 0.30, highPass = false, cutoff = 0.28)
            }
            "wood" -> {
                // Warm hollow wooden knock (frames, torii gate, pagoda, windmill, bento)
                addSweep(mix, 0.0, 0.07, 310.0 + imp * 75.0, 138.0, vol * 0.78, "triangle")
                addSweep(mix, 0.0, 0.04, 620.0, 390.0, vol * 0.32, "sine")
            }
            "wood_water" -> {
                // Sailboat: wooden hull knock + water splash
                addSweep(mix, 0.0, 0.07, 290.0 + imp * 60.0, 130.0, vol * 0.68, "triangle")
                addFilteredNoise(mix, 0.015, 0.12, vol * 0.42, highPass = false, cutoff = 0.34)
                addSweep(mix, 0.02, 0.08, 250.0, 520.0, vol * 0.26, "sine")
            }
            "water" -> {
                // Great Wave: ocean splash
                addFilteredNoise(mix, 0.0, 0.16, vol * 0.62, highPass = false, cutoff = 0.38)
                addSweep(mix, 0.01, 0.09, 240.0, 590.0, vol * 0.36, "sine")
            }
            "stone" -> {
                // Heavy granite clack (Moai, Pyramid, Moon, Leaning Tower, Taj Mahal, Stonehenge)
                addSweep(mix, 0.0, 0.065, 195.0 + imp * 65.0, 72.0, vol * 0.84, "triangle")
                addFilteredNoise(mix, 0.0, 0.04, vol * 0.48, highPass = false, cutoff = 0.26)
            }
            "metal_hollow" -> {
                // Hollow steel clang (Eiffel Tower, Statue of Liberty, Rocket, Mars Rover, Taco Truck)
                val f = 540.0 + imp * 160.0
                addSweep(mix, 0.0, 0.15, f, f * 0.74, vol * 0.64, "triangle")
                addSweep(mix, 0.0, 0.12, f * 1.63, f * 1.48, vol * 0.34, "sine")
            }
            "tin_can" -> {
                // Hollow tin rattle (Soup Can, Trash Bin)
                val f = 680.0 + imp * 180.0
                addSweep(mix, 0.0, 0.13, f, f * 0.80, vol * 0.58, "triangle")
                addSweep(mix, 0.025, 0.10, f * 1.38, f * 1.15, vol * 0.36, "triangle")
            }
            "metal_heavy" -> {
                // Brass trophy / Golden Crown / Final Boss resonant gong
                val f = 430.0 + imp * 110.0
                addSweep(mix, 0.0, 0.28, f, f * 0.94, vol * 0.66, "triangle")
                addSweep(mix, 0.0, 0.24, f * 1.47, f * 1.42, vol * 0.40, "sine")
                addSweep(mix, 0.0, 0.16, f * 2.31, f * 2.24, vol * 0.22, "sine")
            }
            "anvil" -> {
                // Iconic cartoon anvil CLANG!
                addSweep(mix, 0.0, 0.30, 880.0 + imp * 120.0, 845.0, vol * 0.64, "triangle")
                addSweep(mix, 0.0, 0.26, 1340.0, 1310.0, vol * 0.44, "sine")
                addSweep(mix, 0.0, 0.18, 2120.0, 2060.0, vol * 0.24, "sine")
            }
            "bell" -> {
                // Big Ben bronze clocktower chime
                addSweep(mix, 0.0, 0.32, 330.0, 326.0, vol * 0.62, "sine")
                addSweep(mix, 0.0, 0.28, 660.0, 654.0, vol * 0.42, "sine")
                addSweep(mix, 0.0, 0.20, 990.0, 982.0, vol * 0.24, "triangle")
            }
            "toaster" -> {
                // Metallic toaster spring + bright ding!
                addSweep(mix, 0.0, 0.14, 240.0, 560.0, vol * 0.55, "sine")
                addSweep(mix, 0.02, 0.22, 1680.0, 1650.0, vol * 0.48, "sine")
            }
            "sonar" -> {
                // Submarine metal hull + sonar ping!
                addSweep(mix, 0.0, 0.10, 440.0, 260.0, vol * 0.54, "triangle")
                addSweep(mix, 0.03, 0.28, 1260.0, 1245.0, vol * 0.52, "sine")
            }
            "piano" -> {
                // Real musical piano note + warm chord harmonic!
                val root = pianoNotes[Random.nextInt(pianoNotes.size)]
                addSweep(mix, 0.0, 0.32, root, root, vol * 0.66, "triangle")
                addSweep(mix, 0.0, 0.26, root * 2.0, root * 2.0, vol * 0.34, "sine")
                addSweep(mix, 0.0, 0.20, root * 1.25, root * 1.25, vol * 0.28, "sine")
            }
            "duck" -> {
                // Classic rubber ducky SQUEAK!
                addSweep(mix, 0.0, 0.085, 860.0 + imp * 180.0, 1520.0 + imp * 220.0, vol * 0.66, "sine")
                addSweep(mix, 0.08, 0.095, 1480.0, 920.0, vol * 0.54, "sine")
            }
            "balloon" -> {
                // Rubbery balloon boing-squeak
                addSweep(mix, 0.0, 0.14, 250.0, 640.0 + imp * 120.0, vol * 0.68, "sine")
                addSweep(mix, 0.04, 0.09, 680.0, 980.0, vol * 0.32, "sine")
            }
            "bouncy" -> {
                // Springy trampoline / bumper BOING!
                addVibratoTone(mix, 0.0, 0.20, 185.0, 560.0 + imp * 120.0, 26.0, 0.14, vol * 0.78)
            }
            "jelly" -> {
                // Wobbly jello boioioing!
                addVibratoTone(mix, 0.0, 0.28, 220.0 + imp * 40.0, 340.0, 34.0, 0.26, vol * 0.74)
            }
            "boombox" -> {
                // Punchy 808 bass kick + synth stab!
                addSweep(mix, 0.0, 0.20, 150.0, 42.0, vol * 0.92, "sine")
                addSweep(mix, 0.01, 0.12, 330.0, 440.0, vol * 0.38, "square")
            }
            "vinyl" -> {
                // Quick vinyl record scratch zip!
                addSweep(mix, 0.0, 0.06, 380.0, 1280.0, vol * 0.55, "sawtooth")
                addSweep(mix, 0.055, 0.06, 1220.0, 340.0, vol * 0.45, "sawtooth")
            }
            "digital" -> {
                // Crisp 8-bit retro UI blip / arcade boop!
                val f = 520.0 + imp * 260.0
                addSweep(mix, 0.0, 0.055, f, f * 1.45, vol * 0.48, "square")
                addSweep(mix, 0.05, 0.065, f * 1.45, f * 1.85, vol * 0.36, "square")
            }
            "keycap" -> {
                // Mechanical keyboard switch CLICK-CLACK!
                addFilteredNoise(mix, 0.0, 0.02, vol * 0.66, highPass = true, cutoff = 0.58)
                addSweep(mix, 0.0, 0.03, 980.0, 420.0, vol * 0.48, "triangle")
                addSweep(mix, 0.032, 0.035, 620.0, 260.0, vol * 0.42, "triangle")
            }
            "clapper" -> {
                // Film clapperboard sharp CLACK!
                addFilteredNoise(mix, 0.0, 0.045, vol * 0.85, highPass = true, cutoff = 0.42)
                addSweep(mix, 0.0, 0.045, 760.0, 210.0, vol * 0.62, "triangle")
            }
            "plastic", "plastic_cup" -> {
                // Crisp plastic tap (Credit Card, Rubik Cube, Boba Tea)
                addSweep(mix, 0.0, 0.06, 660.0 + imp * 160.0, 310.0, vol * 0.62, "triangle")
                if (surface == "plastic_cup") {
                    addSweep(mix, 0.022, 0.06, 320.0, 610.0, vol * 0.34, "sine")
                }
            }
            "ketchup" -> {
                // Comical ketchup bottle squirt/pffft!
                addFilteredNoise(mix, 0.0, 0.14, vol * 0.62, highPass = false, cutoff = 0.30)
                addVibratoTone(mix, 0.0, 0.14, 175.0, 92.0, 42.0, 0.25, vol * 0.56)
            }
            "melon" -> {
                // Hollow ripe watermelon THUNK!
                addSweep(mix, 0.0, 0.11, 240.0 + imp * 40.0, 118.0, vol * 0.86, "sine")
                addSweep(mix, 0.0, 0.06, 460.0, 290.0, vol * 0.34, "triangle")
            }
            "space" -> {
                // Sci-fi cosmic warp hum (Saturn, Black Hole, UFO, Jupiter, Wormhole)
                addVibratoTone(mix, 0.0, 0.26, 360.0 + imp * 140.0, 740.0, 16.0, 0.18, vol * 0.56)
                addSweep(mix, 0.02, 0.18, 920.0, 520.0, vol * 0.28, "sine")
            }
            "metal" -> {
                val f = 520.0 + imp * 180.0
                addSweep(mix, 0.0, 0.12, f, f * 0.55, vol * 0.72, "triangle")
            }
            else -> {
                addSweep(mix, 0.0, 0.09, 135.0 + imp * 45.0, 48.0, vol * 0.78, "triangle")
            }
        }
    }

    fun playTick() {
        if (muted) return
        if (activeTracks.get() >= maxConcurrentTracks) return
        scope.launch {
            val n = (0.032 * sampleRate).toInt()
            val mix = DoubleArray(n)
            addSweep(mix, 0.0, 0.03, 880.0, 320.0, 0.22, "triangle")
            writeAudioTrack(mixToPcm(mix), 65L)
        }
    }

    fun playWin() {
        if (muted) return
        playArpeggio(listOf(523.25, 659.25, 783.99, 1046.5), stepSec = 0.075, noteSec = 0.30, volume = 0.26, waveform = "sine")
    }

    fun playAchievement() {
        if (muted) return
        playArpeggio(listOf(659.25, 987.77, 1318.5), stepSec = 0.085, noteSec = 0.28, volume = 0.24, waveform = "triangle")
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
