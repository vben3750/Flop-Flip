package com.example.game

import com.example.data.CreatorShape
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

sealed class LevelVisual {
    data class Signature(val index: Int) : LevelVisual()
    data class Handcrafted(
        val model: String,
        val idx: Int,
        val cx: Float,
        val topY: Float,
        val w: Float,
        val h: Float,
        val motion: String,
        val spd: Float,
        val obs: String?,
        val bh: BlackHoleDef?,
        val updraft: UpdraftDef?
    ) : LevelVisual()
    data class Custom(val shapes: List<CreatorShape>) : LevelVisual()
}

data class LevelDef(
    val name: String,
    val cat: String,
    val material: String = "normal",
    val wind: ((Float) -> Float)? = null,
    val updraft: UpdraftDef? = null,
    val gravityMul: Float = 1.0f,
    val blackHole: BlackHoleDef? = null,
    val colliders: List<ColliderDef>,
    val visual: LevelVisual
) {
    val moving: Boolean get() = colliders.any { it.getTransform != null }
}

private data class HandcraftedSpec(
    val name: String,
    val cat: String,
    val m: String,
    val w: Float,
    val h: Float,
    val mat: String = "normal",
    val grav: Float = 1.0f,
    val motion: String = "static",
    val windBase: Float? = null,
    val updraft: UpdraftDef? = null,
    val bh: BlackHoleDef? = null,
    val obs: String? = null
)

object LevelsCatalog {

    private val SIGNATURE_LEVELS: List<LevelDef> = listOf(
        // 1. Cheeseburger
        LevelDef(
            name = "Cheeseburger", cat = "Foods",
            colliders = listOf(
                staticCol(boxPoly(258f, 592f, 104f, 64f)),
                staticCol(listOf(Vec2(260f, 592f), Vec2(274f, 568f), Vec2(296f, 558f), Vec2(326f, 558f), Vec2(348f, 568f), Vec2(362f, 592f)), 0.9f)
            ),
            visual = LevelVisual.Signature(0)
        ),
        // 2. Pancake Stack
        LevelDef(
            name = "Pancake Stack", cat = "Foods",
            colliders = listOf(
                staticCol(boxPoly(254f, 638f, 114f, 18f)),
                staticCol(boxPoly(264f, 558f, 94f, 80f))
            ),
            visual = LevelVisual.Signature(1)
        ),
        // 3. French Fries
        LevelDef(
            name = "French Fries", cat = "Foods",
            colliders = listOf(
                staticCol(boxPoly(274f, 566f, 74f, 90f)),
                staticCol(boxPoly(278f, 526f, 66f, 40f))
            ),
            visual = LevelVisual.Signature(2)
        ),
        // 4. Piña Colada
        LevelDef(
            name = "Piña Colada", cat = "Foods", material = "glass",
            colliders = listOf(
                staticCol(boxPoly(286f, 646f, 50f, 10f), 0.65f),
                staticCol(boxPoly(306f, 594f, 10f, 52f), 0.65f),
                staticCol(boxPoly(282f, 514f, 58f, 80f), 0.62f)
            ),
            visual = LevelVisual.Signature(3)
        ),
        // 5. Mona Lisa
        LevelDef(
            name = "Mona Lisa", cat = "Art",
            colliders = listOf(staticCol(boxPoly(262f, 504f, 98f, 152f))),
            visual = LevelVisual.Signature(4)
        ),
        // 6. Moai Statue
        LevelDef(
            name = "Moai Statue", cat = "Art",
            colliders = listOf(
                staticCol(boxPoly(282f, 488f, 58f, 168f)),
                staticCol(boxPoly(268f, 538f, 16f, 44f))
            ),
            visual = LevelVisual.Signature(5)
        ),
        // 7. Ice Cream Cone
        LevelDef(
            name = "Ice Cream Cone", cat = "Foods",
            colliders = listOf(
                staticCol(listOf(Vec2(282f, 556f), Vec2(340f, 556f), Vec2(311f, 656f)), 0.9f),
                staticCol(boxPoly(284f, 514f, 54f, 42f), 0.88f)
            ),
            visual = LevelVisual.Signature(6)
        ),
        // 8. Statue of Liberty
        LevelDef(
            name = "Statue of Liberty", cat = "Space",
            colliders = listOf(
                staticCol(boxPoly(262f, 582f, 96f, 74f)),
                staticCol(boxPoly(286f, 470f, 48f, 112f)),
                staticCol(boxPoly(294f, 442f, 32f, 30f)),
                staticCol(boxPoly(266f, 418f, 22f, 60f))
            ),
            visual = LevelVisual.Signature(7)
        ),
        // 9. Van Gogh's Ear
        LevelDef(
            name = "Van Gogh's Ear", cat = "Art",
            colliders = listOf(staticCol(boxPoly(278f, 530f, 62f, 126f), 0.9f)),
            visual = LevelVisual.Signature(8)
        ),
        // 10. The Moon
        LevelDef(
            name = "The Moon", cat = "Space", gravityMul = 0.44f,
            colliders = listOf(
                staticCol(listOf(Vec2(252f, 608f), Vec2(268f, 558f), Vec2(311f, 540f), Vec2(354f, 558f), Vec2(370f, 608f), Vec2(354f, 656f), Vec2(268f, 656f)), 0.92f)
            ),
            visual = LevelVisual.Signature(9)
        ),
        // 11. Whistler's Mother
        LevelDef(
            name = "Whistler's Mother", cat = "Art",
            colliders = listOf(staticCol(boxPoly(258f, 514f, 106f, 142f))),
            visual = LevelVisual.Signature(10)
        ),
        // 12. The Bill
        LevelDef(
            name = "The Bill", cat = "Meta",
            colliders = listOf(staticCol(boxPoly(266f, 518f, 90f, 138f))),
            visual = LevelVisual.Signature(11)
        ),
        // 13. Saturn
        LevelDef(
            name = "Saturn", cat = "Space", gravityMul = 0.52f,
            colliders = listOf(
                staticCol(rotatedBoxPoly(242f, 574f, 138f, 14f, 311f, 581f, -0.22f), 0.85f),
                staticCol(boxPoly(282f, 552f, 58f, 58f), 0.88f)
            ),
            visual = LevelVisual.Signature(12)
        ),
        // 14. Stamp Collection
        LevelDef(
            name = "Stamp Collection", cat = "Meta",
            colliders = listOf(staticCol(boxPoly(256f, 536f, 110f, 120f))),
            visual = LevelVisual.Signature(13)
        ),
        // 15. Kevin Bacon
        LevelDef(
            name = "Kevin Bacon", cat = "Art",
            colliders = listOf(staticCol(boxPoly(268f, 514f, 86f, 142f))),
            visual = LevelVisual.Signature(14)
        ),
        // 16. A Black Hole
        LevelDef(
            name = "A Black Hole", cat = "Space", gravityMul = 0.42f,
            blackHole = BlackHoleDef(308f, 534f, 0.14f),
            colliders = listOf(staticCol(boxPoly(268f, 496f, 80f, 18f), 0.96f, 0.72f)),
            visual = LevelVisual.Signature(15)
        ),
        // 17. Eiffel Tower
        LevelDef(
            name = "Eiffel Tower", cat = "Space", material = "metal",
            colliders = listOf(
                staticCol(listOf(Vec2(256f, 656f), Vec2(286f, 540f), Vec2(336f, 540f), Vec2(366f, 656f))),
                staticCol(listOf(Vec2(294f, 540f), Vec2(303f, 444f), Vec2(319f, 444f), Vec2(328f, 540f))),
                staticCol(boxPoly(296f, 440f, 30f, 8f))
            ),
            visual = LevelVisual.Signature(16)
        ),
        // 18. Leaning Tower
        LevelDef(
            name = "Leaning Tower", cat = "Space",
            colliders = listOf(
                staticCol(rotatedBoxPoly(274f, 470f, 60f, 186f, 304f, 656f, 0.16f), 0.88f),
                staticCol(rotatedBoxPoly(282f, 438f, 44f, 32f, 304f, 656f, 0.16f), 0.88f)
            ),
            visual = LevelVisual.Signature(17)
        ),
        // 19. Loading Bar
        LevelDef(
            name = "Loading Bar", cat = "Meta",
            colliders = listOf(
                dynamicCol(boxPoly(-44f, -10f, 88f, 20f), { t -> Transform2D(298f + sin(t * 1.4f) * 38f, 554f, 0f) }, 0.94f)
            ),
            visual = LevelVisual.Signature(18)
        ),
        // 20. Wi-Fi Signal
        LevelDef(
            name = "Wi-Fi Signal", cat = "Meta",
            colliders = listOf(
                staticCol(boxPoly(296f, 626f, 30f, 30f)),
                staticCol(boxPoly(274f, 578f, 74f, 16f)),
                staticCol(boxPoly(254f, 534f, 114f, 16f))
            ),
            visual = LevelVisual.Signature(19)
        )
    )

    private val HANDCRAFTED_80: List<HandcraftedSpec> = listOf(
        // 21-40
        HandcraftedSpec("Ramen Bowl", "Foods", "ramen", 84f, 78f, updraft = UpdraftDef(262f, 84f, -0.052f)),
        HandcraftedSpec("The Scream", "Art", "the_scream", 84f, 126f),
        HandcraftedSpec("Great Pyramid", "Space", "pyramid", 76f, 108f),
        HandcraftedSpec("404 Error Sign", "Meta", "error_404", 82f, 96f, obs = "wall"),
        HandcraftedSpec("Donut Tower", "Foods", "donut_tower", 74f, 110f),
        HandcraftedSpec("Balloon Dog", "Art", "balloon_dog", 78f, 94f, mat = "bouncy"),
        HandcraftedSpec("Torii Gate", "Space", "torii_gate", 86f, 124f, obs = "ceiling"),
        HandcraftedSpec("Battery Icon", "Meta", "battery", 64f, 108f),
        HandcraftedSpec("Coffee Mug", "Foods", "coffee_mug", 66f, 86f, updraft = UpdraftDef(270f, 68f, -0.045f)),
        HandcraftedSpec("Starry Night", "Art", "starry_night", 86f, 122f, obs = "bumper"),
        HandcraftedSpec("Mars Rover", "Space", "mars_rover", 82f, 74f, grav = 0.56f),
        HandcraftedSpec("Sticky Note", "Meta", "sticky_note", 74f, 84f, obs = "wall"),
        HandcraftedSpec("Toaster", "Foods", "toaster", 78f, 88f, mat = "bouncy", updraft = UpdraftDef(266f, 76f, -0.055f)),
        HandcraftedSpec("Pop Art Soup Can", "Art", "soup_can", 64f, 112f),
        HandcraftedSpec("Big Ben", "Space", "big_ben", 58f, 146f, obs = "wall"),
        HandcraftedSpec("Bar Graph", "Meta", "bar_chart", 86f, 110f, obs = "twin_bounce"),
        HandcraftedSpec("Boba Tea", "Foods", "boba_tea", 62f, 114f, mat = "glass"),
        HandcraftedSpec("Rubber Duck", "Art", "rubber_duck", 76f, 84f, mat = "bouncy", obs = "bumper"),
        HandcraftedSpec("Rocket Ship", "Space", "rocket", 56f, 138f, grav = 0.52f),
        HandcraftedSpec("Folder Icon", "Meta", "folder", 82f, 88f, obs = "ceiling"),

        // 41-60
        HandcraftedSpec("Sushi Conveyor", "Foods", "sushi_conveyor", 72f, 20f, motion = "slide"),
        HandcraftedSpec("Melting Clock", "Art", "melting_clock", 72f, 114f, obs = "gate"),
        HandcraftedSpec("UFO Saucer", "Space", "ufo", 76f, 100f, grav = 0.46f, motion = "slide"),
        HandcraftedSpec("Volume Slider", "Meta", "default", 66f, 16f, motion = "elev"),
        HandcraftedSpec("Birthday Cake", "Foods", "birthday_cake", 82f, 104f, obs = "bumper"),
        HandcraftedSpec("Grand Piano", "Art", "grand_piano", 88f, 102f, obs = "ceiling"),
        HandcraftedSpec("Windmill", "Space", "default", 64f, 14f, motion = "spin", windBase = -0.028f),
        HandcraftedSpec("Hourglass", "Meta", "hourglass", 64f, 118f, mat = "glass", obs = "wall"),
        HandcraftedSpec("Wine Glass", "Foods", "wine_glass", 56f, 122f, mat = "glass"),
        HandcraftedSpec("Arcade Cabinet", "Art", "arcade", 68f, 132f, obs = "bumper"),
        HandcraftedSpec("Iceberg", "Space", "iceberg", 78f, 106f, mat = "ice"),
        HandcraftedSpec("Calendar Page", "Meta", "calendar", 76f, 102f, obs = "gate"),
        HandcraftedSpec("Popcorn Bucket", "Foods", "popcorn", 68f, 106f, obs = "twin_bounce"),
        HandcraftedSpec("Boombox", "Art", "boombox", 88f, 84f, mat = "bouncy"),
        HandcraftedSpec("Sailboat", "Space", "sailboat", 78f, 24f, motion = "seesaw", windBase = -0.025f),
        HandcraftedSpec("QR Code", "Meta", "qr_code", 76f, 94f, obs = "spinner_gate"),
        HandcraftedSpec("Jelly Mold", "Foods", "jelly_mold", 78f, 82f, mat = "bouncy"),
        HandcraftedSpec("Film Clapperboard", "Art", "clapperboard", 78f, 92f, obs = "ceiling"),
        HandcraftedSpec("Taj Mahal", "Space", "taj_mahal", 88f, 114f, obs = "wall"),
        HandcraftedSpec("Pause Button", "Meta", "pause_btn", 72f, 102f, obs = "gate"),

        // 61-80
        HandcraftedSpec("Taco Truck", "Foods", "taco_truck", 94f, 92f, obs = "twin_bounce"),
        HandcraftedSpec("Vinyl Turntable", "Art", "vinyl_spin", 74f, 14f, motion = "spin"),
        HandcraftedSpec("Jupiter Storm", "Space", "jupiter", 78f, 96f, grav = 1.32f, windBase = -0.030f),
        HandcraftedSpec("Credit Card", "Meta", "credit_card", 84f, 64f, mat = "glass", obs = "ceiling"),
        HandcraftedSpec("Gumball Machine", "Foods", "gumball", 62f, 122f, mat = "glass", obs = "bumper"),
        HandcraftedSpec("Great Wave", "Art", "great_wave", 82f, 106f, windBase = -0.030f),
        HandcraftedSpec("Orbiting Satellites", "Space", "default", 50f, 12f, grav = 0.48f, motion = "orbit"),
        HandcraftedSpec("Trash Bin", "Meta", "trash_bin", 64f, 102f, obs = "wall"),
        HandcraftedSpec("Pizza Box Stack", "Foods", "pizza_boxes", 78f, 92f, obs = "gate"),
        HandcraftedSpec("Oscar Trophy", "Art", "oscar_trophy", 50f, 128f, mat = "metal"),
        HandcraftedSpec("Hot Air Balloon", "Space", "hot_air_balloon", 56f, 20f, motion = "elev", updraft = UpdraftDef(210f, 66f, -0.06f)),
        HandcraftedSpec("Keyboard ESC Key", "Meta", "keyboard_key", 68f, 72f, mat = "bouncy", obs = "ceiling"),
        HandcraftedSpec("Milk Carton", "Foods", "milk_carton", 56f, 118f, obs = "spinner_gate"),
        HandcraftedSpec("Polaroid Photo", "Art", "polaroid", 72f, 98f, obs = "bumper"),
        HandcraftedSpec("White Hole Repulsor", "Space", "default", 74f, 18f, grav = 0.48f, bh = BlackHoleDef(222f, 492f, -0.13f)),
        HandcraftedSpec("Heavy Anvil", "Meta", "anvil", 68f, 86f, grav = 1.36f, mat = "metal"),
        HandcraftedSpec("Teapot", "Foods", "teapot", 72f, 92f, updraft = UpdraftDef(266f, 72f, -0.05f)),
        HandcraftedSpec("Retro TV", "Art", "retro_tv", 78f, 94f, obs = "wall"),
        HandcraftedSpec("Pagoda", "Space", "pagoda", 74f, 126f, obs = "gate"),
        HandcraftedSpec("Trampoline Park", "Meta", "trampoline", 82f, 64f, mat = "bouncy", motion = "slide"),

        // 81-100
        HandcraftedSpec("Champagne Tower", "Foods", "champagne_tower", 76f, 92f, mat = "glass"),
        HandcraftedSpec("Rubik Cube", "Art", "rubik_cube", 64f, 74f, motion = "pendulum"),
        HandcraftedSpec("Volcano Rim", "Space", "volcano", 62f, 126f, updraft = UpdraftDef(274f, 62f, -0.072f), windBase = -0.025f),
        HandcraftedSpec("Bento Box", "Foods", "bento", 78f, 86f, obs = "spinner_gate"),
        HandcraftedSpec("Snow Globe", "Art", "snow_globe", 62f, 108f, mat = "ice", obs = "ceiling"),
        HandcraftedSpec("Stormy Lighthouse", "Space", "lighthouse", 52f, 146f, windBase = -0.042f),
        HandcraftedSpec("Cheese Wheel", "Foods", "cheese_wheel", 68f, 88f, motion = "seesaw"),
        HandcraftedSpec("Chess Queen", "Art", "chess_queen", 48f, 136f, obs = "wall"),
        HandcraftedSpec("Golden Gate Bridge", "Space", "golden_gate", 88f, 134f, windBase = -0.036f, obs = "ceiling"),
        HandcraftedSpec("Honey Jar", "Foods", "honey_jar", 58f, 102f, obs = "bumper"),
        HandcraftedSpec("Lava Lamp", "Art", "lava_lamp", 48f, 136f, mat = "glass"),
        HandcraftedSpec("Mount Fuji", "Space", "mount_fuji", 64f, 124f, mat = "ice", windBase = -0.030f),
        HandcraftedSpec("Ketchup Bottle", "Foods", "ketchup", 48f, 128f, obs = "gate"),
        HandcraftedSpec("Disco Ball", "Art", "disco_ball", 58f, 14f, motion = "spin", mat = "glass"),
        HandcraftedSpec("Submarine", "Space", "submarine", 76f, 56f, motion = "elev", obs = "ceiling"),
        HandcraftedSpec("Giant Watermelon", "Foods", "watermelon_giant", 84f, 52f, mat = "bouncy", obs = "twin_bounce"),
        HandcraftedSpec("Stonehenge", "Space", "stonehenge", 76f, 122f, obs = "spinner_gate"),
        HandcraftedSpec("Wormhole", "Space", "default", 68f, 18f, grav = 0.44f, bh = BlackHoleDef(224f, 446f, 0.14f)),
        HandcraftedSpec("The Golden Crown", "Space", "crown", 66f, 84f, mat = "metal", motion = "pendulum"),
        HandcraftedSpec("The Final Boss", "Meta", "final_boss", 64f, 112f, grav = 1.22f, windBase = -0.030f, motion = "slide", obs = "bumper")
    )

    private fun buildHandcraftedLevel(spec: HandcraftedSpec, idx: Int): LevelDef {
        val cx = 308f
        val w = spec.w
        val h = spec.h
        val topY = FLOOR_Y - h
        val fMul = when (spec.mat) {
            "ice" -> 0.45f
            "glass" -> 0.56f
            else -> 0.94f
        }
        val bMul = if (spec.mat == "bouncy") 2.15f else 1.0f
        val windFn: ((Float) -> Float)? = spec.windBase?.let { base -> { t -> base + sin(t * 2.2f) * 0.01f } }
        val spd = 1.05f + (idx / 100f) * 0.65f
        val colliders = mutableListOf<ColliderDef>()

        when (spec.obs) {
            "wall" -> {
                val wh = 128f + (idx % 3) * 16f
                colliders.add(staticCol(boxPoly(208f, FLOOR_Y - wh, 16f, wh), 0.72f, 1.1f, "stone"))
            }
            "ceiling" -> {
                colliders.add(staticCol(boxPoly(170f, 290f, 118f, 16f), 0.7f, 1.15f, "wood"))
            }
            "bumper" -> {
                val bx = 216f
                val by = 456f
                val br = 18f
                val oct = (0 until 8).map { k ->
                    val a = (k * PI / 4.0).toFloat()
                    Vec2(bx + cos(a) * br, by + sin(a) * br)
                }
                colliders.add(staticCol(oct, 0.5f, 2.35f, "bouncy"))
            }
            "gate" -> {
                colliders.add(
                    dynamicCol(boxPoly(-7f, -38f, 14f, 76f), { t -> Transform2D(214f, 486f + sin(t * 1.8f) * 56f, 0f) }, 0.7f, 1.1f, "metal_hollow")
                )
            }
            "spinner_gate" -> {
                colliders.add(
                    dynamicCol(boxPoly(-36f, -6f, 72f, 12f), { t -> Transform2D(216f, 488f, t * 1.45f) }, 0.7f, 1.2f, "metal_hollow")
                )
            }
            "twin_bounce" -> {
                colliders.add(staticCol(boxPoly(196f, FLOOR_Y - 22f, 54f, 22f), 0.55f, 2.45f, "bouncy"))
            }
        }

        when (spec.motion) {
            "static" -> {
                if (spec.bh != null) {
                    val padY = 538f
                    colliders.add(staticCol(boxPoly(cx - w / 2f, padY, w, h), fMul, bMul))
                } else {
                    colliders.add(staticCol(boxPoly(cx - w / 2f, topY, w, h), fMul, bMul))
                }
            }
            "slide" -> {
                val baseY = if (h < 40f) 548f else FLOOR_Y - h
                colliders.add(
                    dynamicCol(boxPoly(-w / 2f, -h / 2f, w, h), { t -> Transform2D(cx + sin(t * spd) * 38f, baseY + h / 2f, 0f) }, fMul, bMul)
                )
            }
            "elev" -> {
                val midY = 532f
                colliders.add(
                    dynamicCol(boxPoly(-w / 2f, -h / 2f, w, h), { t -> Transform2D(cx, midY + sin(t * spd) * 44f, 0f) }, fMul, bMul)
                )
            }
            "seesaw" -> {
                val py = 564f
                colliders.add(
                    dynamicCol(boxPoly(-w / 2f, -h / 2f, w, h), { t -> Transform2D(cx, py, sin(t * spd) * 0.22f) }, fMul, bMul)
                )
            }
            "spin" -> {
                val py = 520f
                val rSpd = 0.62f + (idx / 100f) * 0.3f
                colliders.add(dynamicCol(boxPoly(-w, -h / 2f, w * 2f, h), { t -> Transform2D(cx, py, t * rSpd) }, fMul, bMul))
                colliders.add(dynamicCol(boxPoly(-h / 2f, -w, h, w * 2f), { t -> Transform2D(cx, py, t * rSpd) }, fMul, bMul))
            }
            "pendulum" -> {
                val pivotY = 368f
                val arm = 148f
                colliders.add(
                    dynamicCol(boxPoly(-w / 2f, -h / 2f, w, h), { t ->
                        val a = sin(t * spd) * 0.34f
                        Transform2D(cx + sin(a) * arm, pivotY + cos(a) * arm, -a * 0.35f)
                    }, fMul, bMul)
                )
            }
            "orbit" -> {
                val rad = 52f
                val py = 524f
                for (i in 0 until 3) {
                    colliders.add(
                        dynamicCol(boxPoly(-w / 2f, -h / 2f, w, h), { t ->
                            val a = t * 0.78f + i * (PI.toFloat() * 2f / 3f)
                            Transform2D(cx + cos(a) * rad, py + sin(a) * rad, 0f)
                        }, fMul, bMul)
                    )
                }
            }
        }

        return LevelDef(
            name = spec.name,
            cat = spec.cat,
            material = spec.mat,
            wind = windFn,
            updraft = spec.updraft,
            gravityMul = spec.grav,
            blackHole = spec.bh,
            colliders = colliders,
            visual = LevelVisual.Handcrafted(
                model = spec.m,
                idx = idx,
                cx = cx,
                topY = topY,
                w = w,
                h = h,
                motion = spec.motion,
                spd = spd,
                obs = spec.obs,
                bh = spec.bh,
                updraft = spec.updraft
            )
        )
    }

    val LEVELS: List<LevelDef> = SIGNATURE_LEVELS + HANDCRAFTED_80.mapIndexed { i, spec ->
        buildHandcraftedLevel(spec, 20 + i)
    }

    fun getTodayKey(): String {
        val cal = Calendar.getInstance()
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun getDailyLevel(): LevelDef {
        val key = getTodayKey()
        var hash = 2166136261L.toInt()
        for (ch in key) {
            hash = (hash xor ch.code) * 16777619
        }
        val pick = LEVELS[abs(hash) % LEVELS.size]
        return pick.copy(name = "Daily: ${pick.name}")
    }

    fun buildCustomLevel(shapes: List<CreatorShape>, env: String, mat: String): LevelDef {
        val cols = shapes.map { s ->
            val fMul = if (s.mat == "ice") 0.45f else 0.94f
            val bMul = if (s.mat == "bouncy") 2.2f else 1.0f
            staticCol(s.poly, fMul, bMul, s.mat)
        }.ifEmpty {
            listOf(staticCol(boxPoly(270f, 560f, 84f, 96f), 0.94f, 1.0f, mat))
        }
        return LevelDef(
            name = "Custom Level",
            cat = "Custom",
            material = mat,
            gravityMul = if (env == "lowg") 0.48f else 1.0f,
            wind = if (env == "wind") { _ -> -0.042f } else null,
            colliders = cols,
            visual = LevelVisual.Custom(shapes)
        )
    }

    fun resolveSurfaceSound(lvl: LevelDef): String {
        val cleanName = lvl.name.removePrefix("Daily: ").lowercase()
        when (val vis = lvl.visual) {
            is LevelVisual.Signature -> return when (vis.index) {
                0, 1, 6 -> "food_soft"       // Cheeseburger, Pancake Stack, Ice Cream Cone
                2 -> "cardboard"             // French Fries box
                3 -> "glass"                 // Piña Colada glass
                4, 8, 10, 14 -> "wood"       // Mona Lisa, Van Gogh's Ear, Whistler's Mother, Kevin Bacon (frames)
                5, 9, 17 -> "stone"          // Moai Statue, The Moon, Leaning Tower
                7, 16 -> "metal_hollow"      // Statue of Liberty, Eiffel Tower
                11, 13 -> "paper"            // The Bill, Stamp Collection
                12, 15 -> "space"            // Saturn, Black Hole
                18, 19 -> "digital"          // Loading Bar, Wi-Fi Signal
                else -> lvl.material
            }
            is LevelVisual.Handcrafted -> {
                val byModel = when (vis.model) {
                    "ramen", "coffee_mug", "teapot" -> "ceramic_wet"
                    "sushi_conveyor" -> "ceramic"
                    "the_scream", "torii_gate", "starry_night", "pagoda", "bento" -> "wood"
                    "sailboat" -> "wood_water"
                    "great_wave" -> "water"
                    "pyramid", "taj_mahal", "volcano", "lighthouse", "chess_queen", "stonehenge" -> "stone"
                    "error_404", "bar_chart", "arcade", "qr_code", "pause_btn", "retro_tv" -> "digital"
                    "donut_tower", "birthday_cake", "cheese_wheel" -> "food_soft"
                    "balloon_dog", "hot_air_balloon" -> "balloon"
                    "rubber_duck" -> "duck"
                    "grand_piano" -> "piano"
                    "big_ben" -> "bell"
                    "toaster" -> "toaster"
                    "soup_can", "trash_bin" -> "tin_can"
                    "anvil" -> "anvil"
                    "oscar_trophy", "crown", "final_boss" -> "metal_heavy"
                    "battery", "mars_rover", "rocket", "melting_clock", "taco_truck", "golden_gate" -> "metal_hollow"
                    "submarine" -> "sonar"
                    "boba_tea" -> "plastic_cup"
                    "credit_card", "rubik_cube" -> "plastic"
                    "keyboard_key" -> "keycap"
                    "clapperboard" -> "clapper"
                    "boombox" -> "boombox"
                    "vinyl_spin" -> "vinyl"
                    "jelly_mold" -> "jelly"
                    "ketchup" -> "ketchup"
                    "watermelon_giant" -> "melon"
                    "trampoline" -> "bouncy"
                    "wine_glass", "champagne_tower", "disco_ball" -> "crystal"
                    "hourglass", "gumball", "honey_jar", "lava_lamp" -> "glass"
                    "iceberg", "snow_globe", "mount_fuji" -> "ice"
                    "popcorn", "pizza_boxes", "milk_carton" -> "cardboard"
                    "sticky_note", "folder", "calendar", "polaroid" -> "paper"
                    "ufo", "jupiter" -> "space"
                    else -> null
                }
                if (byModel != null) return byModel
                return when {
                    "volume" in cleanName -> "digital"
                    "windmill" in cleanName -> "wood"
                    "orbit" in cleanName || "hole" in cleanName || "wormhole" in cleanName -> "space"
                    else -> lvl.material
                }
            }
            is LevelVisual.Custom -> return lvl.material
        }
    }
}
