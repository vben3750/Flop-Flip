package com.example.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates tight, multi-polygon convex silhouette colliders in local space centered at (0, 0)
 * matching the exact pixel geometry rendered by DetailedModelsRenderer & NewModelsRenderer.
 * Local bounds: left = -w/2, right = +w/2, top = -h/2, bottom = +h/2.
 */
object ModelColliders {

    private fun ovalPoly(cx: Float, cy: Float, rx: Float, ry: Float, sides: Int = 8): List<Vec2> =
        (0 until sides).map { k ->
            val a = (k.toFloat() / sides) * (PI.toFloat() * 2f)
            Vec2(cx + cos(a) * rx, cy + sin(a) * ry)
        }

    private fun domePoly(cx: Float, baseY: Float, rx: Float, ry: Float, steps: Int = 7): List<Vec2> {
        val pts = mutableListOf<Vec2>()
        for (i in 0..steps) {
            val a = PI.toFloat() + (i.toFloat() / steps) * PI.toFloat()
            pts.add(Vec2(cx + cos(a) * rx, baseY + sin(a) * ry))
        }
        return pts
    }

    fun buildLocalPolys(model: String, w: Float, h: Float): List<List<Vec2>> {
        val l = -w / 2f
        val r = w / 2f
        val t = -h / 2f
        val b = h / 2f

        return when (model) {
            // --- FIXED ORIGINAL MODELS WITH EXACT SILHOUETTES ---
            "donut_tower" -> {
                (0 until 4).map { i ->
                    val dy = b - 14f - i * 24f
                    val dw = (w - i * 6f).coerceAtLeast(24f)
                    boxPoly(-dw / 2f + 2f, dy - 10f, dw - 4f, 22f)
                }
            }
            "balloon_dog" -> listOf(
                boxPoly(-26f, t + 28f, 46f, 18f),            // torso
                boxPoly(10f, t + 4f, 16f, 30f),              // neck & head
                boxPoly(18f, t + 2f, 18f, 12f),              // snout
                boxPoly(-22f, t + 42f, 12f, b - (t + 42f)),  // back leg
                boxPoly(8f, t + 42f, 12f, b - (t + 42f))     // front leg
            )
            "torii_gate" -> listOf(
                boxPoly(l + 8f, t + 12f, 10f, h - 12f),      // left pillar (open center!)
                boxPoly(r - 18f, t + 12f, 10f, h - 12f),     // right pillar
                boxPoly(l, t + 22f, w, 9f),                  // lower nuki beam
                boxPoly(l - 6f, t, w + 12f, 12f)             // top kasagi beam
            )
            "big_ben" -> listOf(
                boxPoly(l + 6f, t + 22f, w - 12f, h - 22f),  // clock tower shaft
                listOf(Vec2(l + 4f, t + 22f), Vec2(0f, t), Vec2(r - 4f, t + 22f)) // pointed spire
            )
            "boba_tea" -> listOf(
                listOf(Vec2(l + 4f, t + 14f), Vec2(r - 4f, t + 14f), Vec2(r - 12f, b), Vec2(l + 12f, b)), // tapered cup
                boxPoly(l, t + 10f, w, 8f),                  // lid
                boxPoly(-4f, t - 16f, 8f, 28f)               // straw
            )
            "rubber_duck" -> listOf(
                ovalPoly(0f, b - 26f, w * 0.47f, 25f, 8),    // rounded body
                ovalPoly(12f, t + 20f, 17f, 17f, 8),         // head
                boxPoly(20f, t + 17f, 18f, 10f)              // beak
            )
            "rocket" -> listOf(
                listOf(Vec2(-18f, t + 26f), Vec2(0f, t), Vec2(18f, t + 26f)), // triangular nose cone!
                boxPoly(-18f, t + 24f, 36f, h - 34f),                         // narrow fuselage
                listOf(Vec2(-18f, b - 26f), Vec2(-18f, b - 10f), Vec2(-30f, b - 6f)), // left fin
                listOf(Vec2(18f, b - 26f), Vec2(30f, b - 6f), Vec2(18f, b - 10f))     // right fin
            )
            "grand_piano" -> listOf(
                listOf(Vec2(l + 4f, t + 18f), Vec2(r - 6f, t), Vec2(r - 4f, t + 18f)), // angled open lid
                boxPoly(l, t + 16f, w, 34f),                                           // piano body
                boxPoly(l + 6f, t + 46f, 8f, b - (t + 46f)),                           // left leg
                boxPoly(r - 14f, t + 46f, 8f, b - (t + 46f))                           // right leg
            )
            "crown" -> listOf(
                boxPoly(l, t + 24f, w, h - 24f),                                       // crown band
                listOf(Vec2(l, t + 26f), Vec2(l - 4f, t + 8f), Vec2(-14f, t + 26f)),   // left prong
                listOf(Vec2(-14f, t + 26f), Vec2(0f, t), Vec2(14f, t + 26f)),          // center peak
                listOf(Vec2(14f, t + 26f), Vec2(r + 4f, t + 8f), Vec2(r, t + 26f))     // right prong
            )
            "golden_gate" -> listOf(
                boxPoly(l + 8f, t, 10f, h),                  // left tower
                boxPoly(r - 18f, t, 10f, h),                 // right tower
                boxPoly(l - 8f, t + h * 0.45f, w + 16f, 10f) // bridge deck
            )
            "stonehenge" -> listOf(
                boxPoly(l + 6f, t + 16f, 16f, h - 16f),      // left stone
                boxPoly(r - 22f, t + 16f, 16f, h - 16f),     // right stone
                boxPoly(l, t, w, 18f)                        // lintel
            )
            "bar_chart" -> {
                // Individual stepped bars on a baseline!
                val bars = listOf(0.42f, 0.68f, 0.90f, 0.58f)
                val bw = (w - 18f) / 4f
                val out = mutableListOf<List<Vec2>>()
                out.add(boxPoly(l, b - 8f, w, 8f))
                bars.forEachIndexed { i, p ->
                    val bh = (h - 10f) * p
                    out.add(boxPoly(l + 5f + i * (bw + 2.5f), b - 8f - bh, bw, bh))
                }
                out
            }
            "ramen" -> listOf(
                boxPoly(l + 4f, t + 14f, w - 8f, 16f),       // noodle mound rim
                listOf(Vec2(l, t + 24f), Vec2(r, t + 24f), Vec2(w * 0.34f, b - 10f), Vec2(-w * 0.34f, b - 10f)), // bowl
                boxPoly(-w * 0.25f, b - 12f, w * 0.5f, 12f)  // foot
            )
            "coffee_mug" -> listOf(
                boxPoly(l, t, w, h),
                boxPoly(r - 2f, t + h * 0.28f, 14f, h * 0.36f)
            )
            "toaster" -> listOf(
                boxPoly(l, t + 18f, w, h - 18f),             // body
                boxPoly(-22f, t, 18f, 22f),                  // left toast
                boxPoly(4f, t, 18f, 22f)                     // right toast
            )
            "birthday_cake" -> listOf(
                boxPoly(l - 2f, t + 24f, w + 4f, h - 24f),   // cake body
                boxPoly(-19f, t + 4f, 6f, 22f),              // left candle
                boxPoly(-3f, t + 4f, 6f, 22f),               // center candle
                boxPoly(13f, t + 4f, 6f, 22f)                // right candle
            )
            "popcorn" -> listOf(
                listOf(Vec2(l, t + 18f), Vec2(r, t + 18f), Vec2(r - 10f, b), Vec2(l + 10f, b)),
                domePoly(0f, t + 20f, w * 0.44f, 16f, 6)
            )
            "gumball" -> listOf(
                listOf(Vec2(-18f, t + 46f), Vec2(18f, t + 46f), Vec2(28f, b), Vec2(-28f, b)),
                ovalPoly(0f, t + 26f, 27f, 27f, 8),
                boxPoly(-12f, t - 4f, 24f, 7f)
            )
            "wine_glass" -> listOf(
                boxPoly(-22f, b - 8f, 44f, 8f),
                boxPoly(-3f, t + 52f, 6f, h - 60f),
                listOf(Vec2(l + 4f, t), Vec2(r - 4f, t), Vec2(r - 2f, t + 30f), Vec2(12f, t + 54f), Vec2(-12f, t + 54f), Vec2(l + 2f, t + 30f))
            )
            "champagne_tower" -> listOf(
                boxPoly(-40f, b - 28f, 80f, 28f),
                boxPoly(-27f, b - 56f, 54f, 28f),
                boxPoly(-15f, b - 84f, 30f, 28f)
            )
            "taco_truck" -> listOf(
                boxPoly(l, t + 12f, w, h - 18f),
                domePoly(0f, t + 13f, 16f, 15f, 6)
            )
            "milk_carton" -> listOf(
                boxPoly(l, t + 24f, w, h - 24f),
                listOf(Vec2(l, t + 24f), Vec2(0f, t + 4f), Vec2(r, t + 24f)),
                boxPoly(l + 6f, t, w - 12f, 8f)
            )
            "teapot" -> listOf(
                ovalPoly(0f, t + h * 0.62f, w * 0.45f, h * 0.36f, 8),
                boxPoly(-18f, t + 12f, 36f, 12f),
                ovalPoly(0f, t + 8f, 6f, 6f, 6)
            )
            "jelly_mold" -> listOf(
                domePoly(0f, b - 4f, w * 0.48f, h - 4f, 8),
                boxPoly(l - 6f, b - 8f, w + 12f, 8f)
            )
            "honey_jar" -> listOf(
                boxPoly(l + 4f, t + 16f, w - 8f, h - 16f),
                boxPoly(l + 10f, t, w - 20f, 16f)
            )
            "ketchup" -> listOf(
                boxPoly(l + 8f, t + 26f, w - 16f, h - 26f),
                boxPoly(-8f, t + 8f, 16f, 18f),
                boxPoly(-10f, t, 20f, 10f)
            )
            "watermelon_giant" -> listOf(
                domePoly(0f, b, w * 0.5f, w * 0.5f, 8)
            )
            "sushi_conveyor" -> listOf(
                boxPoly(l, t + 6f, w, h - 6f),
                boxPoly(-22f, t - 4f, 44f, 12f),
                boxPoly(-16f, t - 10f, 32f, 8f)
            )
            "melting_clock" -> listOf(
                boxPoly(l, t + 12f, w, h - 12f),
                ovalPoly(0f, t + 14f, 28f, 12f, 8)
            )
            "great_wave" -> listOf(
                listOf(Vec2(l, b), Vec2(l + 6f, t + 16f), Vec2(10f, t + 4f), Vec2(r - 4f, t + 26f), Vec2(r, b))
            )
            "boombox" -> listOf(
                boxPoly(l, t + 14f, w, h - 14f),
                boxPoly(l + 10f, t + 2f, w - 20f, 6f)
            )
            "clapperboard" -> listOf(
                boxPoly(l, t + 16f, w, h - 16f),
                boxPoly(l, t + 2f, w, 14f)
            )
            "oscar_trophy" -> listOf(
                boxPoly(-22f, b - 22f, 44f, 22f),
                boxPoly(-8f, t + 26f, 16f, h - 48f),
                ovalPoly(0f, t + 14f, 12f, 12f, 8)
            )
            "retro_tv" -> listOf(
                boxPoly(l, t + 16f, w, h - 16f)
            )
            "chess_queen" -> listOf(
                boxPoly(-22f, b - 14f, 44f, 14f),
                listOf(Vec2(-10f, t + 22f), Vec2(10f, t + 22f), Vec2(16f, b - 14f), Vec2(-16f, b - 14f)),
                listOf(Vec2(-18f, t + 6f), Vec2(0f, t + 2f), Vec2(18f, t + 6f), Vec2(16f, t + 22f), Vec2(-16f, t + 22f))
            )
            "snow_globe" -> listOf(
                boxPoly(-24f, b - 20f, 48f, 20f),
                ovalPoly(0f, b - 44f, 30f, 30f, 10)
            )
            "lava_lamp" -> listOf(
                listOf(Vec2(-12f, b - 24f), Vec2(12f, b - 24f), Vec2(20f, b), Vec2(-20f, b)),
                listOf(Vec2(-10f, t + 16f), Vec2(10f, t + 16f), Vec2(16f, b - 24f), Vec2(-16f, b - 24f)),
                boxPoly(-10f, t, 20f, 16f)
            )
            "pyramid" -> listOf(
                listOf(Vec2(-12f, t), Vec2(12f, t), Vec2(r + 12f, b), Vec2(l - 12f, b))
            )
            "volcano" -> listOf(
                listOf(Vec2(-16f, t), Vec2(16f, t), Vec2(r + 14f, b), Vec2(l - 14f, b))
            )
            "mount_fuji" -> listOf(
                listOf(Vec2(-16f, t), Vec2(16f, t), Vec2(r + 18f, b), Vec2(l - 18f, b))
            )
            "iceberg" -> listOf(
                listOf(Vec2(l - 8f, b), Vec2(l + 8f, t + 16f), Vec2(-8f, t), Vec2(14f, t + 6f), Vec2(r + 8f, b))
            )
            "taj_mahal" -> listOf(
                boxPoly(l, t + 32f, w, h - 32f),
                domePoly(0f, t + 32f, 22f, 22f, 8),
                boxPoly(l - 6f, t + 20f, 8f, h - 20f),
                boxPoly(r - 2f, t + 20f, 8f, h - 20f)
            )
            "mars_rover" -> listOf(
                boxPoly(l + 8f, t + 20f, w - 16f, 28f),
                boxPoly(-10f, t, 20f, 14f),
                boxPoly(-3f, t + 10f, 6f, 12f)
            )
            "ufo" -> listOf(
                ovalPoly(0f, t + 22f, w * 0.52f, 12f, 8),
                domePoly(0f, t + 18f, 16f, 16f, 6)
            )
            "lighthouse" -> listOf(
                listOf(Vec2(-14f, t + 22f), Vec2(14f, t + 22f), Vec2(24f, b), Vec2(-24f, b)),
                boxPoly(-10f, t + 10f, 20f, 12f),
                listOf(Vec2(-14f, t + 10f), Vec2(0f, t), Vec2(14f, t + 10f))
            )
            "pagoda" -> (0 until 3).flatMap { i ->
                val py = b - 28f - i * 30f
                val pw = (w - i * 12f).coerceAtLeast(24f)
                listOf(
                    boxPoly(-pw * 0.36f, py, pw * 0.72f, 24f),
                    listOf(Vec2(-pw * 0.56f, py + 2f), Vec2(0f, py - 10f), Vec2(pw * 0.56f, py + 2f))
                )
            }
            "sailboat" -> listOf(
                listOf(Vec2(l, t + 6f), Vec2(r, t + 6f), Vec2(r - 10f, b), Vec2(l + 10f, b)),
                listOf(Vec2(0f, t + 6f), Vec2(0f, t - 46f), Vec2(26f, t + 2f)),
                listOf(Vec2(-2f, t + 6f), Vec2(-20f, t + 2f), Vec2(-2f, t - 36f))
            )
            "hot_air_balloon" -> listOf(
                ovalPoly(0f, t - 22f, 28f, 28f, 10),
                boxPoly(-14f, t + 4f, 28f, 16f)
            )
            "submarine" -> listOf(
                boxPoly(l, t + 18f, w, 32f),
                boxPoly(-10f, t + 2f, 20f, 18f)
            )
            "jupiter" -> listOf(
                ovalPoly(0f, 0f, w * 0.50f, w * 0.50f, 10)
            )
            "trampoline" -> listOf(
                boxPoly(l, t, w, 14f),
                boxPoly(l + 6f, t + 12f, 6f, h - 12f),
                boxPoly(r - 12f, t + 12f, 6f, h - 12f)
            )
            "anvil" -> listOf(
                listOf(Vec2(l - 14f, t + 10f), Vec2(r + 6f, t), Vec2(r, t + 24f), Vec2(l, t + 22f)),
                boxPoly(-14f, t + 22f, 28f, h - 38f),
                boxPoly(-22f, b - 18f, 44f, 18f)
            )
            "battery" -> listOf(
                boxPoly(-12f, t, 24f, 8f),
                boxPoly(l, t + 8f, w, h - 8f)
            )
            "hourglass" -> listOf(
                boxPoly(l, t, w, 9f),
                boxPoly(l, b - 9f, w, 9f),
                listOf(Vec2(l + 6f, t + 8f), Vec2(r - 6f, t + 8f), Vec2(4f, 0f), Vec2(-4f, 0f)),
                listOf(Vec2(-4f, 0f), Vec2(4f, 0f), Vec2(r - 6f, b - 8f), Vec2(l + 6f, b - 8f))
            )
            "folder" -> listOf(
                boxPoly(l, t, w * 0.44f, 14f),
                boxPoly(l, t + 10f, w, h - 10f)
            )
            "trash_bin" -> listOf(
                listOf(Vec2(l + 4f, t + 12f), Vec2(r - 4f, t + 12f), Vec2(r - 10f, b), Vec2(l + 10f, b)),
                boxPoly(l, t + 4f, w, 10f),
                boxPoly(-10f, t, 20f, 6f)
            )
            "final_boss" -> listOf(
                boxPoly(l, t + 14f, w, h - 14f),
                listOf(Vec2(l + 6f, t + 16f), Vec2(l + 12f, t), Vec2(0f, t + 12f)),
                listOf(Vec2(0f, t + 12f), Vec2(r - 12f, t), Vec2(r - 6f, t + 16f))
            )

            // --- NEW MODELS (LEVELS 101-200) WITH EXACT SILHOUETTES ---
            "wedding_cake" -> listOf(
                boxPoly(l, b - 34f, w, 34f),
                boxPoly(l + 10f, b - 64f, w - 20f, 30f),
                boxPoly(l + 20f, b - 90f, (w - 40f).coerceAtLeast(24f), 26f),
                boxPoly(-8f, b - 102f, 16f, 12f)
            )
            "espresso" -> listOf(
                boxPoly(l, t, w, 24f),                       // top boiler deck
                boxPoly(l, t + 24f, 18f, h - 38f),           // back column
                boxPoly(l, b - 16f, w, 16f),                 // drip tray
                boxPoly(2f, b - 36f, 20f, 20f)               // espresso cup
            )
            "fondue" -> listOf(
                ovalPoly(0f, t + 24f, w * 0.46f, 22f, 8),
                boxPoly(-w * 0.34f, t + 40f, w * 0.68f, b - (t + 40f))
            )
            "gingerbread" -> listOf(
                boxPoly(l + 6f, t + 32f, w - 12f, h - 32f),
                listOf(Vec2(l - 4f, t + 34f), Vec2(0f, t), Vec2(r + 4f, t + 34f))
            )
            "chocolate_fountain" -> listOf(
                boxPoly(l, b - 24f, w, 24f),
                boxPoly(l + 8f, b - 52f, w - 16f, 14f),
                boxPoly(l + 16f, b - 78f, (w - 32f).coerceAtLeast(22f), 12f),
                boxPoly(-8f, t, 16f, h - 20f)
            )
            "macaron_spire" -> (0 until 4).map { i ->
                val my = b - 12f - i * 24f
                val mw = (w - i * 8f).coerceAtLeast(22f)
                boxPoly(-mw / 2f, my - 10f, mw, 20f)
            }
            "pineapple" -> listOf(
                ovalPoly(0f, b - h * 0.34f, w * 0.44f, h * 0.34f, 8),
                listOf(Vec2(-14f, t + 28f), Vec2(0f, t), Vec2(14f, t + 28f)),
                listOf(Vec2(-20f, t + 34f), Vec2(-18f, t + 8f), Vec2(-4f, t + 30f)),
                listOf(Vec2(4f, t + 30f), Vec2(18f, t + 8f), Vec2(20f, t + 34f))
            )
            "dim_sum" -> listOf(
                boxPoly(l, b - 26f, w, 26f),
                boxPoly(l + 2f, b - 52f, w - 4f, 26f),
                boxPoly(l + 4f, b - 76f, w - 8f, 24f),
                domePoly(0f, b - 76f, w * 0.42f, 16f, 6)
            )
            "sushi_boat" -> listOf(
                listOf(Vec2(l - 6f, t + 14f), Vec2(r + 6f, t + 14f), Vec2(r - 12f, b), Vec2(l + 12f, b)),
                boxPoly(-22f, t + 2f, 18f, 12f),
                boxPoly(4f, t, 20f, 14f)
            )
            "sundae" -> listOf(
                boxPoly(-20f, b - 10f, 40f, 10f),
                listOf(Vec2(l + 4f, t + 26f), Vec2(r - 4f, t + 26f), Vec2(12f, b - 10f), Vec2(-12f, b - 10f)),
                ovalPoly(0f, t + 20f, w * 0.38f, 18f, 8),
                ovalPoly(0f, t + 4f, 7f, 7f, 6)
            )
            "cocktail_shaker" -> listOf(
                listOf(Vec2(l + 6f, t + 26f), Vec2(r - 6f, t + 26f), Vec2(r - 12f, b), Vec2(l + 12f, b)),
                listOf(Vec2(-10f, t + 10f), Vec2(10f, t + 10f), Vec2(r - 6f, t + 26f), Vec2(l + 6f, t + 26f)),
                boxPoly(-8f, t, 16f, 10f)
            )
            "french_press" -> listOf(
                boxPoly(l + 6f, t + 18f, w - 12f, h - 18f),
                boxPoly(l + 4f, t + 12f, w - 8f, 8f),
                boxPoly(-6f, t, 12f, 12f)
            )
            "cotton_candy" -> listOf(
                listOf(Vec2(-7f, t + 48f), Vec2(7f, t + 48f), Vec2(3f, b), Vec2(-3f, b)),
                ovalPoly(0f, t + 28f, w * 0.46f, 26f, 8)
            )
            "knife_block" -> listOf(
                listOf(Vec2(l + 8f, t + 24f), Vec2(r, t + 32f), Vec2(r - 6f, b), Vec2(l, b)),
                boxPoly(l + 14f, t + 2f, 10f, 24f),
                boxPoly(2f, t + 8f, 10f, 22f)
            )
            "whisk_tower" -> listOf(
                boxPoly(-8f, b - 42f, 16f, 42f),
                ovalPoly(0f, t + 28f, w * 0.42f, 28f, 8)
            )
            "champagne_cork" -> listOf(
                boxPoly(-11f, t + 22f, 22f, h - 22f),
                ovalPoly(0f, t + 14f, w * 0.44f, 14f, 8)
            )
            "sydney_opera" -> listOf(
                boxPoly(l - 4f, b - 14f, w + 8f, 14f),
                listOf(Vec2(l + 2f, b - 14f), Vec2(l + 14f, t + 14f), Vec2(l + 32f, b - 14f)),
                listOf(Vec2(-14f, b - 14f), Vec2(4f, t), Vec2(24f, b - 14f)),
                listOf(Vec2(14f, b - 14f), Vec2(r - 12f, t + 18f), Vec2(r, b - 14f))
            )
            "colosseum" -> listOf(
                boxPoly(l, t + 16f, w, h - 16f),
                listOf(Vec2(l, t + 16f), Vec2(l, t), Vec2(10f, t + 4f), Vec2(r, t + 16f))
            )
            "mayan_temple" -> listOf(
                boxPoly(l - 6f, b - 22f, w + 12f, 22f),
                boxPoly(l + 4f, b - 44f, w - 8f, 22f),
                boxPoly(l + 14f, b - 66f, (w - 28f).coerceAtLeast(24f), 22f),
                boxPoly(-14f, t, 28f, (b - 66f - t).coerceAtLeast(16f))
            )
            "castle_turret" -> listOf(
                boxPoly(l + 6f, t + 14f, w - 12f, h - 14f),
                boxPoly(l + 2f, t, 14f, 16f),
                boxPoly(-7f, t, 14f, 16f),
                boxPoly(r - 16f, t, 14f, 16f)
            )
            "empire_state" -> listOf(
                boxPoly(l + 4f, b - 34f, w - 8f, 34f),
                boxPoly(l + 12f, t + 38f, (w - 24f).coerceAtLeast(22f), h - 72f),
                boxPoly(-10f, t + 18f, 20f, 22f),
                boxPoly(-3f, t, 6f, 20f)
            )
            "burj_khalifa" -> listOf(
                boxPoly(l + 4f, b - 24f, w - 8f, 24f),
                boxPoly(-14f, b - 58f, 28f, 34f),
                boxPoly(-9f, t + 28f, 18f, h - 86f),
                listOf(Vec2(-6f, t + 28f), Vec2(0f, t), Vec2(6f, t + 28f))
            )
            "space_needle" -> listOf(
                listOf(Vec2(-14f, b), Vec2(-6f, t + 28f), Vec2(6f, t + 28f), Vec2(14f, b)),
                ovalPoly(0f, t + 22f, w * 0.52f, 9f, 8),
                boxPoly(-3f, t, 6f, 16f)
            )
            "water_tower" -> listOf(
                boxPoly(l + 12f, b - 36f, 6f, 36f),
                boxPoly(r - 18f, b - 36f, 6f, 36f),
                boxPoly(l + 6f, t + 20f, w - 12f, h - 54f),
                listOf(Vec2(l + 2f, t + 20f), Vec2(0f, t), Vec2(r - 2f, t + 20f))
            )
            "igloo" -> listOf(
                domePoly(0f, b, w * 0.5f, h * 0.88f, 8)
            )
            "snowman" -> listOf(
                ovalPoly(0f, b - 22f, w * 0.44f, 22f, 8),
                ovalPoly(0f, b - 54f, w * 0.34f, 17f, 8),
                ovalPoly(0f, t + 26f, 13f, 13f, 8),
                boxPoly(-11f, t, 22f, 15f)
            )
            "guitar" -> listOf(
                ovalPoly(0f, b - 26f, w * 0.46f, 26f, 8),
                boxPoly(-7f, t + 10f, 14f, h - 52f),
                boxPoly(-10f, t, 20f, 12f)
            )
            "drum_kit" -> listOf(
                ovalPoly(0f, b - 22f, 24f, 22f, 8),
                boxPoly(l, t + 18f, 22f, 10f),
                boxPoly(r - 22f, t + 14f, 22f, 10f),
                boxPoly(-14f, t + 28f, 28f, 14f)
            )
            "saxophone" -> listOf(
                boxPoly(l + 8f, t + 10f, 16f, h - 22f),
                ovalPoly(4f, b - 18f, 20f, 18f, 8),
                listOf(Vec2(4f, t + 26f), Vec2(r, t + 16f), Vec2(r - 4f, b - 22f), Vec2(6f, b - 22f))
            )
            "bowling_pin" -> listOf(
                ovalPoly(0f, b - 26f, 17f, 26f, 8),
                boxPoly(-7f, t + 20f, 14f, h - 62f),
                ovalPoly(0f, t + 11f, 10f, 11f, 8)
            )
            "origami_crane" -> listOf(
                listOf(Vec2(l, t + 22f), Vec2(0f, t + 26f), Vec2(0f, b - 6f)),
                listOf(Vec2(0f, t + 26f), Vec2(r, t + 14f), Vec2(0f, b - 6f)),
                listOf(Vec2(-12f, t + 32f), Vec2(-6f, t), Vec2(6f, t + 32f))
            )
            "chess_knight" -> listOf(
                boxPoly(-20f, b - 14f, 40f, 14f),
                listOf(Vec2(-14f, b - 14f), Vec2(-12f, t + 18f), Vec2(4f, t), Vec2(18f, t + 18f), Vec2(12f, b - 14f))
            )
            "microscope" -> listOf(
                boxPoly(l + 4f, b - 14f, w - 8f, 14f),
                boxPoly(r - 18f, t + 24f, 12f, h - 38f),
                boxPoly(l + 6f, t + h * 0.56f, w * 0.55f, 8f),
                listOf(Vec2(-10f, t), Vec2(6f, t), Vec2(14f, t + 36f), Vec2(-2f, t + 36f))
            )
            "tesla_coil" -> listOf(
                boxPoly(-20f, b - 18f, 40f, 18f),
                boxPoly(-8f, t + 24f, 16f, h - 42f),
                ovalPoly(0f, t + 12f, w * 0.44f, 12f, 8)
            )
            "satellite_dish" -> listOf(
                boxPoly(-14f, b - 16f, 28f, 16f),
                boxPoly(-5f, t + 38f, 10f, h - 54f),
                listOf(Vec2(l, t + 12f), Vec2(r, t + 26f), Vec2(10f, t + 44f), Vec2(-14f, t + 34f))
            )
            "crescent_moon" -> listOf(
                // Strictly convex 3-piece crescent (top horn, spine, bottom horn) for clean SAT collision
                listOf(Vec2(l + 4f, t + 18f), Vec2(-6f, t), Vec2(14f, t + 12f), Vec2(-2f, t + 24f)),
                listOf(Vec2(l + 4f, t + 18f), Vec2(-2f, t + 22f), Vec2(-2f, b - 22f), Vec2(l + 4f, b - 18f)),
                listOf(Vec2(l + 4f, b - 18f), Vec2(-2f, b - 24f), Vec2(14f, b - 12f), Vec2(-6f, b))
            )
            "flask" -> listOf(
                listOf(Vec2(-10f, t + 28f), Vec2(10f, t + 28f), Vec2(r - 2f, b), Vec2(l + 2f, b)),
                boxPoly(-10f, t, 20f, 30f)
            )
            "crystal_prism" -> listOf(
                listOf(Vec2(0f, t), Vec2(r, b), Vec2(l, b))
            )
            "obelisk", "needle_boss" -> listOf(
                boxPoly(l + 2f, t + 18f, (w - 4f).coerceAtLeast(12f), h - 18f),
                listOf(Vec2(l + 2f, t + 18f), Vec2(0f, t), Vec2(r - 2f, t + 18f))
            )
            "metronome" -> listOf(
                listOf(Vec2(-12f, t + 14f), Vec2(12f, t + 14f), Vec2(r - 4f, b), Vec2(l + 4f, b)),
                boxPoly(-6f, t, 12f, 18f)
            )
            "camera" -> listOf(
                boxPoly(l, t + 12f, w, h - 12f),
                boxPoly(-14f, t, 28f, 14f)
            )
            "ski_jump" -> listOf(
                listOf(Vec2(l, t + 10f), Vec2(l + 18f, t + 14f), Vec2(r, b - 16f), Vec2(r, b), Vec2(l, b))
            )
            "dna_helix" -> listOf(
                boxPoly(l + 6f, t, w - 12f, 12f),
                boxPoly(l + 12f, t + h * 0.25f, (w - 24f).coerceAtLeast(18f), 10f),
                boxPoly(l + 6f, t + h * 0.5f, w - 12f, 10f),
                boxPoly(l + 12f, t + h * 0.75f, (w - 24f).coerceAtLeast(18f), 10f),
                boxPoly(l + 6f, b - 10f, w - 12f, 10f)
            )
            "knife_edge" -> listOf(
                listOf(Vec2(l + 4f, b), Vec2(0f, t), Vec2(r - 4f, b))
            )
            "ferris_wheel" -> listOf(
                ovalPoly(0f, 0f, w * 0.48f, w * 0.48f, 10)
            )
            else -> when {
                AnimalModels.isAnimal(model) -> AnimalModels.buildLocalPolys(model, w, h)
                ExtraModels.isExtra(model) -> ExtraModels.buildLocalPolys(model, w, h)
                else -> listOf(boxPoly(l, t, w, h))
            }
        }
    }
}
