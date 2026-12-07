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
        val amp: Float,
        val tiltAngle: Float,
        val bh: BlackHoleDef?,
        val updraft: UpdraftDef?
    ) : LevelVisual()
    data class Custom(val shapes: List<CreatorShape>) : LevelVisual()
}

data class LevelDef(
    val name: String,
    val cat: String,
    val bgTheme: String = "diner",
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
    val bg: String,
    val m: String,
    val w: Float,
    val h: Float,
    val cx: Float = 308f,
    val elevY: Float? = null, // optional custom topY (for floating/elevated structures)
    val mat: String = "normal",
    val grav: Float = 1.0f,
    val motion: String = "static",
    val spd: Float = 1.2f,
    val amp: Float = 38f,
    val tilt: Float = 0f,
    val windBase: Float? = null,
    val updraft: UpdraftDef? = null,
    val bh: BlackHoleDef? = null,
    val sigIdx: Int? = null // reuse one of the 20 signature level arts at exact difficulty order
)

object LevelsCatalog {

    private fun buildSignatureLevel(sigIdx: Int, bg: String): LevelDef = when (sigIdx) {
        0 -> LevelDef(
            name = "Cheeseburger", cat = "Foods", bgTheme = bg,
            colliders = listOf(
                staticCol(boxPoly(258f, 592f, 104f, 64f)),
                staticCol(listOf(Vec2(260f, 592f), Vec2(274f, 568f), Vec2(296f, 558f), Vec2(326f, 558f), Vec2(348f, 568f), Vec2(362f, 592f)), 0.9f)
            ),
            visual = LevelVisual.Signature(0)
        )
        1 -> LevelDef(
            name = "Pancake Stack", cat = "Foods", bgTheme = bg,
            colliders = listOf(
                staticCol(boxPoly(254f, 638f, 114f, 18f)),
                staticCol(boxPoly(264f, 558f, 94f, 80f))
            ),
            visual = LevelVisual.Signature(1)
        )
        2 -> LevelDef(
            name = "French Fries", cat = "Foods", bgTheme = bg,
            colliders = listOf(
                staticCol(boxPoly(274f, 566f, 74f, 90f)),
                staticCol(boxPoly(278f, 526f, 66f, 40f))
            ),
            visual = LevelVisual.Signature(2)
        )
        3 -> LevelDef(
            name = "Piña Colada", cat = "Foods", bgTheme = bg, material = "glass",
            colliders = listOf(
                staticCol(boxPoly(286f, 646f, 50f, 10f), 0.65f),
                staticCol(boxPoly(306f, 594f, 10f, 52f), 0.65f),
                staticCol(boxPoly(282f, 514f, 58f, 80f), 0.62f)
            ),
            visual = LevelVisual.Signature(3)
        )
        4 -> LevelDef(
            name = "Mona Lisa", cat = "Art", bgTheme = bg,
            colliders = listOf(staticCol(boxPoly(262f, 504f, 98f, 152f))),
            visual = LevelVisual.Signature(4)
        )
        5 -> LevelDef(
            name = "Moai Statue", cat = "Space", bgTheme = bg,
            colliders = listOf(
                staticCol(boxPoly(282f, 488f, 58f, 168f)),
                staticCol(boxPoly(268f, 538f, 16f, 44f))
            ),
            visual = LevelVisual.Signature(5)
        )
        6 -> LevelDef(
            name = "Ice Cream Cone", cat = "Foods", bgTheme = bg,
            colliders = listOf(
                staticCol(listOf(Vec2(282f, 556f), Vec2(340f, 556f), Vec2(311f, 656f)), 0.9f),
                staticCol(boxPoly(284f, 514f, 54f, 42f), 0.88f)
            ),
            visual = LevelVisual.Signature(6)
        )
        7 -> LevelDef(
            name = "Statue of Liberty", cat = "Space", bgTheme = bg, material = "metal",
            colliders = listOf(
                staticCol(boxPoly(262f, 582f, 96f, 74f)),
                staticCol(boxPoly(286f, 470f, 48f, 112f)),
                staticCol(boxPoly(294f, 442f, 32f, 30f)),
                staticCol(boxPoly(266f, 418f, 22f, 60f))
            ),
            visual = LevelVisual.Signature(7)
        )
        8 -> LevelDef(
            name = "Van Gogh's Ear", cat = "Art", bgTheme = bg,
            colliders = listOf(staticCol(boxPoly(278f, 530f, 62f, 126f), 0.9f)),
            visual = LevelVisual.Signature(8)
        )
        9 -> LevelDef(
            name = "The Moon", cat = "Space", bgTheme = bg, gravityMul = 0.44f,
            colliders = listOf(
                staticCol(listOf(Vec2(252f, 608f), Vec2(268f, 558f), Vec2(311f, 540f), Vec2(354f, 558f), Vec2(370f, 608f), Vec2(354f, 656f), Vec2(268f, 656f)), 0.92f)
            ),
            visual = LevelVisual.Signature(9)
        )
        10 -> LevelDef(
            name = "Whistler's Mother", cat = "Art", bgTheme = bg,
            colliders = listOf(staticCol(boxPoly(258f, 514f, 106f, 142f))),
            visual = LevelVisual.Signature(10)
        )
        11 -> LevelDef(
            name = "The Bill", cat = "Meta", bgTheme = bg,
            colliders = listOf(staticCol(boxPoly(266f, 518f, 90f, 138f))),
            visual = LevelVisual.Signature(11)
        )
        12 -> LevelDef(
            name = "Saturn", cat = "Space", bgTheme = bg, gravityMul = 0.52f,
            colliders = listOf(
                staticCol(rotatedBoxPoly(242f, 574f, 138f, 14f, 311f, 581f, -0.22f), 0.85f),
                staticCol(boxPoly(282f, 552f, 58f, 58f), 0.88f)
            ),
            visual = LevelVisual.Signature(12)
        )
        13 -> LevelDef(
            name = "Stamp Collection", cat = "Meta", bgTheme = bg,
            colliders = listOf(staticCol(boxPoly(256f, 536f, 110f, 120f))),
            visual = LevelVisual.Signature(13)
        )
        14 -> LevelDef(
            name = "Kevin Bacon", cat = "Art", bgTheme = bg,
            colliders = listOf(staticCol(boxPoly(268f, 514f, 86f, 142f))),
            visual = LevelVisual.Signature(14)
        )
        15 -> LevelDef(
            name = "A Black Hole", cat = "Space", bgTheme = bg, gravityMul = 0.42f,
            blackHole = BlackHoleDef(308f, 534f, 0.14f),
            colliders = listOf(staticCol(boxPoly(268f, 496f, 80f, 18f), 0.96f, 0.72f)),
            visual = LevelVisual.Signature(15)
        )
        16 -> LevelDef(
            name = "Eiffel Tower", cat = "Space", bgTheme = bg, material = "metal",
            colliders = listOf(
                staticCol(listOf(Vec2(256f, 656f), Vec2(286f, 540f), Vec2(336f, 540f), Vec2(366f, 656f))),
                staticCol(listOf(Vec2(294f, 540f), Vec2(303f, 444f), Vec2(319f, 444f), Vec2(328f, 540f))),
                staticCol(boxPoly(296f, 440f, 30f, 8f))
            ),
            visual = LevelVisual.Signature(16)
        )
        17 -> LevelDef(
            name = "Leaning Tower", cat = "Space", bgTheme = bg,
            colliders = listOf(
                staticCol(rotatedBoxPoly(274f, 470f, 60f, 186f, 304f, 656f, 0.16f), 0.88f),
                staticCol(rotatedBoxPoly(282f, 438f, 44f, 32f, 304f, 656f, 0.16f), 0.88f)
            ),
            visual = LevelVisual.Signature(17)
        )
        18 -> LevelDef(
            name = "Loading Bar", cat = "Meta", bgTheme = bg,
            colliders = listOf(
                dynamicCol(boxPoly(-44f, -10f, 88f, 20f), { t -> Transform2D(298f + sin(t * 1.4f) * 38f, 554f, 0f) }, 0.94f)
            ),
            visual = LevelVisual.Signature(18)
        )
        else -> LevelDef(
            name = "Wi-Fi Signal", cat = "Meta", bgTheme = bg,
            colliders = listOf(
                staticCol(boxPoly(296f, 626f, 30f, 30f)),
                staticCol(boxPoly(274f, 578f, 74f, 16f)),
                staticCol(boxPoly(254f, 534f, 114f, 16f))
            ),
            visual = LevelVisual.Signature(19)
        )
    }

    /**
     * ALL 200 HANDCRAFTED LEVELS — strictly ordered from Tier 1 (Easiest) to Tier 8 (Level 200: Virtually Impossible).
     * Zero random obstacles; every level has accurate model-matching silhouette colliders, varied position & size,
     * and a custom thematic background tied to its name and model.
     */
    private val ALL_200_SPECS: List<HandcraftedSpec> = listOf(
        // ==================== TIER 1 (1-25): WARM-UP KITCHEN (EASIEST) ====================
        HandcraftedSpec("Cheeseburger", "Foods", "diner", "", 0f, 0f, sigIdx = 0),
        HandcraftedSpec("Pancake Stack", "Foods", "diner", "", 0f, 0f, sigIdx = 1),
        HandcraftedSpec("Pizza Box Stack", "Foods", "diner", "pizza_boxes", 92f, 88f, cx = 286f),
        HandcraftedSpec("Bento Box", "Foods", "japan", "bento", 94f, 86f, cx = 304f),
        HandcraftedSpec("Sticky Note", "Meta", "desktop", "sticky_note", 88f, 86f, cx = 278f),
        HandcraftedSpec("Folder Icon", "Meta", "desktop", "folder", 92f, 88f, cx = 312f),
        HandcraftedSpec("Coffee Mug", "Foods", "cafe", "coffee_mug", 76f, 88f, cx = 294f),
        HandcraftedSpec("Birthday Cake", "Foods", "bakery", "birthday_cake", 92f, 102f, cx = 310f),
        HandcraftedSpec("Cheese Wheel", "Foods", "diner", "cheese_wheel", 84f, 86f, cx = 282f),
        HandcraftedSpec("Donut Tower", "Foods", "bakery", "donut_tower", 82f, 108f, cx = 308f),
        HandcraftedSpec("French Fries", "Foods", "diner", "", 0f, 0f, sigIdx = 2),
        HandcraftedSpec("Polaroid Photo", "Art", "gallery", "polaroid", 84f, 96f, cx = 318f),
        HandcraftedSpec("Calendar Page", "Meta", "desktop", "calendar", 86f, 98f, cx = 290f),
        HandcraftedSpec("Mona Lisa", "Art", "gallery", "", 0f, 0f, sigIdx = 4),
        HandcraftedSpec("Whistler's Mother", "Art", "gallery", "", 0f, 0f, sigIdx = 10),
        HandcraftedSpec("Starry Night", "Art", "gallery", "starry_night", 88f, 120f, cx = 316f),
        HandcraftedSpec("The Scream", "Art", "gallery", "the_scream", 86f, 124f, cx = 286f),
        HandcraftedSpec("Kevin Bacon", "Art", "gallery", "", 0f, 0f, sigIdx = 14),
        HandcraftedSpec("Stamp Collection", "Meta", "gallery", "", 0f, 0f, sigIdx = 13),
        HandcraftedSpec("The Bill", "Meta", "diner", "", 0f, 0f, sigIdx = 11),
        HandcraftedSpec("QR Code", "Meta", "desktop", "qr_code", 82f, 92f, cx = 320f),
        HandcraftedSpec("404 Error Sign", "Meta", "desktop", "error_404", 86f, 94f, cx = 276f),
        HandcraftedSpec("Bar Graph", "Meta", "desktop", "bar_chart", 94f, 108f, cx = 306f),
        HandcraftedSpec("Retro TV", "Art", "arcade", "retro_tv", 86f, 92f, cx = 324f),
        HandcraftedSpec("Ramen Bowl", "Foods", "japan", "ramen", 88f, 78f, cx = 296f, updraft = UpdraftDef(252f, 88f, -0.042f)),

        // ==================== TIER 2 (26-50): SCULPTED SILHOUETTES ====================
        HandcraftedSpec("Ice Cream Cone", "Foods", "bakery", "", 0f, 0f, sigIdx = 6),
        HandcraftedSpec("Popcorn Bucket", "Foods", "carnival", "popcorn", 78f, 102f, cx = 286f),
        HandcraftedSpec("Taco Truck", "Foods", "diner", "taco_truck", 98f, 90f, cx = 314f),
        HandcraftedSpec("Teapot", "Foods", "cafe", "teapot", 78f, 90f, cx = 278f, updraft = UpdraftDef(240f, 78f, -0.044f)),
        HandcraftedSpec("Gingerbread House", "Foods", "bakery", "gingerbread", 84f, 102f, cx = 320f),
        HandcraftedSpec("Espresso Machine", "Foods", "cafe", "espresso", 78f, 96f, cx = 290f),
        HandcraftedSpec("Fondue Pot", "Foods", "cafe", "fondue", 82f, 84f, cx = 316f),
        HandcraftedSpec("Wedding Cake", "Foods", "bakery", "wedding_cake", 88f, 114f, cx = 300f),
        HandcraftedSpec("Dim Sum Steamer", "Foods", "japan", "dim_sum", 80f, 98f, cx = 276f, updraft = UpdraftDef(236f, 80f, -0.046f)),
        HandcraftedSpec("Sushi Boat", "Foods", "japan", "sushi_boat", 94f, 54f, cx = 322f),
        HandcraftedSpec("Chocolate Fountain", "Foods", "bakery", "chocolate_fountain", 84f, 108f, cx = 292f),
        HandcraftedSpec("Macaron Spire", "Foods", "bakery", "macaron_spire", 76f, 108f, cx = 326f),
        HandcraftedSpec("Pineapple Crown", "Foods", "tropical", "pineapple", 70f, 108f, cx = 282f),
        HandcraftedSpec("Pop Art Soup Can", "Art", "gallery", "soup_can", 68f, 110f, cx = 318f),
        HandcraftedSpec("Milk Carton", "Foods", "diner", "milk_carton", 64f, 114f, cx = 294f),
        HandcraftedSpec("Honey Jar", "Foods", "cafe", "honey_jar", 66f, 100f, cx = 330f),
        HandcraftedSpec("Ketchup Bottle", "Foods", "diner", "ketchup", 56f, 124f, cx = 288f),
        HandcraftedSpec("Trash Bin", "Meta", "desktop", "trash_bin", 68f, 100f, cx = 322f),
        HandcraftedSpec("Battery Icon", "Meta", "desktop", "battery", 68f, 106f, cx = 274f),
        HandcraftedSpec("Pause Button", "Meta", "arcade", "pause_btn", 74f, 98f, cx = 328f),
        HandcraftedSpec("Cassette Tape", "Art", "arcade", "cassette", 86f, 62f, cx = 296f, elevY = 540f),
        HandcraftedSpec("Vintage Camera", "Art", "gallery", "camera", 82f, 76f, cx = 318f),
        HandcraftedSpec("Floppy Disk", "Meta", "desktop", "floppy_disk", 78f, 82f, cx = 280f),
        HandcraftedSpec("Film Clapperboard", "Art", "concert", "clapperboard", 80f, 90f, cx = 324f),
        HandcraftedSpec("Arcade Cabinet", "Art", "arcade", "arcade", 70f, 130f, cx = 304f),

        // ==================== TIER 3 (51-75): PRECISION LANDMARKS & HEIGHTS ====================
        HandcraftedSpec("Van Gogh's Ear", "Art", "gallery", "", 0f, 0f, sigIdx = 8),
        HandcraftedSpec("Moai Statue", "Space", "tropical", "", 0f, 0f, sigIdx = 5),
        HandcraftedSpec("Great Pyramid", "Space", "egypt", "pyramid", 80f, 106f, cx = 302f),
        HandcraftedSpec("Torii Gate", "Space", "japan", "torii_gate", 90f, 126f, cx = 312f),
        HandcraftedSpec("Pagoda", "Space", "japan", "pagoda", 78f, 126f, cx = 284f),
        HandcraftedSpec("Stonehenge", "Space", "medieval", "stonehenge", 82f, 122f, cx = 322f),
        HandcraftedSpec("Taj Mahal", "Space", "egypt", "taj_mahal", 90f, 114f, cx = 296f),
        HandcraftedSpec("Colosseum Arch", "Space", "medieval", "colosseum", 92f, 96f, cx = 326f),
        HandcraftedSpec("Mayan Temple", "Space", "tropical", "mayan_temple", 86f, 108f, cx = 282f),
        HandcraftedSpec("Sydney Opera House", "Space", "ocean", "sydney_opera", 94f, 86f, cx = 318f),
        HandcraftedSpec("Castle Turret", "Space", "medieval", "castle_turret", 76f, 130f, cx = 290f),
        HandcraftedSpec("Water Tower", "Space", "london", "water_tower", 72f, 128f, cx = 330f),
        HandcraftedSpec("Wi-Fi Signal", "Meta", "desktop", "", 0f, 0f, sigIdx = 19),
        HandcraftedSpec("Leaning Tower", "Space", "medieval", "", 0f, 0f, sigIdx = 17),
        HandcraftedSpec("Statue of Liberty", "Space", "paris", "", 0f, 0f, sigIdx = 7),
        HandcraftedSpec("Big Ben", "Space", "london", "big_ben", 62f, 148f, cx = 314f),
        HandcraftedSpec("Eiffel Tower", "Space", "paris", "", 0f, 0f, sigIdx = 16),
        HandcraftedSpec("Golden Gate Bridge", "Space", "ocean", "golden_gate", 94f, 134f, cx = 304f, windBase = -0.022f),
        HandcraftedSpec("Empire State", "Space", "london", "empire_state", 66f, 152f, cx = 332f),
        HandcraftedSpec("Space Needle", "Space", "mountain", "space_needle", 70f, 148f, cx = 284f),
        HandcraftedSpec("Acoustic Guitar", "Art", "concert", "guitar", 64f, 132f, cx = 320f),
        HandcraftedSpec("Drum Kit", "Art", "concert", "drum_kit", 84f, 92f, cx = 294f, mat = "bouncy"),
        HandcraftedSpec("Saxophone Bell", "Art", "concert", "saxophone", 68f, 118f, cx = 328f, mat = "metal"),
        HandcraftedSpec("Grand Piano", "Art", "concert", "grand_piano", 90f, 102f, cx = 300f),
        HandcraftedSpec("Melting Clock", "Art", "gallery", "melting_clock", 72f, 114f, cx = 334f),

        // ==================== TIER 4 (76-100): GLASS, BOUNCE & MOTION ====================
        HandcraftedSpec("Piña Colada", "Foods", "tropical", "", 0f, 0f, sigIdx = 3),
        HandcraftedSpec("Boba Tea", "Foods", "bakery", "boba_tea", 62f, 114f, cx = 294f, mat = "glass"),
        HandcraftedSpec("Wine Glass", "Foods", "paris", "wine_glass", 58f, 122f, cx = 324f, mat = "glass"),
        HandcraftedSpec("Credit Card", "Meta", "desktop", "credit_card", 84f, 62f, cx = 282f, elevY = 532f, mat = "glass"),
        HandcraftedSpec("Gumball Machine", "Foods", "carnival", "gumball", 64f, 122f, cx = 318f, mat = "glass"),
        HandcraftedSpec("Hourglass", "Meta", "egypt", "hourglass", 64f, 118f, cx = 292f, mat = "glass"),
        HandcraftedSpec("Lava Lamp", "Art", "arcade", "lava_lamp", 52f, 136f, cx = 330f, mat = "glass"),
        HandcraftedSpec("Champagne Tower", "Foods", "paris", "champagne_tower", 82f, 92f, cx = 304f, mat = "glass"),
        HandcraftedSpec("Glass Prism", "Art", "lab", "crystal_prism", 68f, 88f, cx = 326f, mat = "glass"),
        HandcraftedSpec("Lab Flask", "Meta", "lab", "flask", 64f, 108f, cx = 284f, mat = "glass"),
        HandcraftedSpec("Rubber Duck", "Art", "ocean", "rubber_duck", 78f, 84f, cx = 312f, mat = "bouncy"),
        HandcraftedSpec("Balloon Dog", "Art", "carnival", "balloon_dog", 80f, 94f, cx = 286f, mat = "bouncy"),
        HandcraftedSpec("Jelly Mold", "Foods", "bakery", "jelly_mold", 80f, 82f, cx = 324f, mat = "bouncy"),
        HandcraftedSpec("Boombox", "Art", "arcade", "boombox", 88f, 84f, cx = 298f, mat = "bouncy"),
        HandcraftedSpec("Keyboard ESC Key", "Meta", "desktop", "keyboard_key", 70f, 70f, cx = 332f, mat = "bouncy"),
        HandcraftedSpec("Toaster", "Foods", "diner", "toaster", 78f, 88f, cx = 284f, mat = "bouncy", updraft = UpdraftDef(244f, 78f, -0.052f)),
        HandcraftedSpec("Giant Watermelon", "Foods", "tropical", "watermelon_giant", 84f, 52f, cx = 316f, mat = "bouncy"),
        HandcraftedSpec("Trampoline Park", "Meta", "carnival", "trampoline", 82f, 62f, cx = 302f, mat = "bouncy", motion = "slide", spd = 1.15f, amp = 34f),
        HandcraftedSpec("Bowling Pin", "Art", "carnival", "bowling_pin", 48f, 126f, cx = 326f),
        HandcraftedSpec("Jenga Tower", "Art", "cafe", "jenga_tower", 62f, 114f, cx = 290f),
        HandcraftedSpec("Loading Bar", "Meta", "desktop", "", 0f, 0f, sigIdx = 18),
        HandcraftedSpec("Volume Slider", "Meta", "desktop", "default", 68f, 16f, cx = 308f, elevY = 524f, motion = "elev", spd = 1.25f, amp = 44f),
        HandcraftedSpec("Sushi Conveyor", "Foods", "japan", "sushi_conveyor", 74f, 22f, cx = 304f, elevY = 548f, motion = "slide", spd = 1.25f, amp = 42f),
        HandcraftedSpec("Sailboat", "Space", "ocean", "sailboat", 80f, 26f, cx = 312f, elevY = 556f, motion = "seesaw", spd = 1.25f, amp = 0.22f, windBase = -0.022f),
        HandcraftedSpec("Tipping Cheese Wheel", "Foods", "diner", "cheese_wheel", 70f, 84f, cx = 304f, elevY = 520f, motion = "seesaw", spd = 1.3f, amp = 0.24f),

        // ==================== TIER 5 (101-125): SPACE, ICE, WIND & ELEVATION ====================
        HandcraftedSpec("The Moon", "Space", "space", "", 0f, 0f, sigIdx = 9),
        HandcraftedSpec("Mars Rover", "Space", "mars", "mars_rover", 82f, 74f, cx = 320f, grav = 0.56f),
        HandcraftedSpec("Rocket Ship", "Space", "space", "rocket", 60f, 138f, cx = 306f, grav = 0.52f),
        HandcraftedSpec("Saturn", "Space", "space", "", 0f, 0f, sigIdx = 12),
        HandcraftedSpec("UFO Saucer", "Space", "space", "ufo", 76f, 96f, cx = 308f, elevY = 486f, grav = 0.46f, motion = "slide", spd = 1.35f, amp = 44f),
        HandcraftedSpec("Jupiter Storm", "Space", "nebula", "jupiter", 78f, 96f, cx = 318f, grav = 1.30f, windBase = -0.028f),
        HandcraftedSpec("Crescent Moon", "Space", "space", "crescent_moon", 62f, 108f, cx = 326f, elevY = 456f, grav = 0.46f),
        HandcraftedSpec("Satellite Dish", "Space", "space", "satellite_dish", 74f, 102f, cx = 290f, grav = 0.58f),
        HandcraftedSpec("Iceberg", "Space", "arctic", "iceberg", 78f, 108f, cx = 314f, mat = "ice"),
        HandcraftedSpec("Snow Globe", "Art", "arctic", "snow_globe", 64f, 108f, cx = 286f, mat = "ice"),
        HandcraftedSpec("Mount Fuji", "Space", "japan", "mount_fuji", 70f, 126f, cx = 324f, mat = "ice", windBase = -0.028f),
        HandcraftedSpec("Igloo Dome", "Space", "arctic", "igloo", 82f, 72f, cx = 336f, mat = "ice"),
        HandcraftedSpec("Frosty Snowman", "Art", "arctic", "snowman", 62f, 118f, cx = 294f, mat = "ice"),
        HandcraftedSpec("Ski Jump Ramp", "Space", "mountain", "ski_jump", 84f, 92f, cx = 320f, mat = "ice", windBase = -0.024f),
        HandcraftedSpec("Volcano Rim", "Space", "volcano", "volcano", 64f, 128f, cx = 312f, updraft = UpdraftDef(278f, 64f, -0.068f), windBase = -0.024f),
        HandcraftedSpec("Stormy Lighthouse", "Space", "ocean", "lighthouse", 54f, 148f, cx = 336f, windBase = -0.038f),
        HandcraftedSpec("Great Wave", "Art", "ocean", "great_wave", 84f, 104f, cx = 304f, windBase = -0.030f),
        HandcraftedSpec("Hot Air Balloon", "Space", "mountain", "hot_air_balloon", 58f, 24f, cx = 308f, elevY = 504f, motion = "elev", spd = 1.35f, amp = 46f, updraft = UpdraftDef(220f, 66f, -0.055f)),
        HandcraftedSpec("Submarine", "Space", "ocean", "submarine", 78f, 56f, cx = 314f, elevY = 508f, motion = "elev", spd = 1.4f, amp = 44f),
        HandcraftedSpec("Windmill", "Space", "mountain", "default", 64f, 14f, cx = 310f, elevY = 514f, motion = "spin", spd = 0.72f, windBase = -0.028f),
        HandcraftedSpec("Cotton Candy Cloud", "Foods", "carnival", "cotton_candy", 64f, 108f, cx = 338f, elevY = 472f, grav = 0.62f, windBase = -0.022f),
        HandcraftedSpec("Ice Cream Sundae", "Foods", "bakery", "sundae", 66f, 112f, cx = 282f, mat = "ice"),
        HandcraftedSpec("Cocktail Shaker", "Foods", "concert", "cocktail_shaker", 54f, 116f, cx = 332f, mat = "metal", motion = "tilt", tilt = 0.14f),
        HandcraftedSpec("French Press", "Foods", "cafe", "french_press", 58f, 114f, cx = 300f, mat = "glass"),
        HandcraftedSpec("Neon Diner Sign", "Meta", "arcade", "neon_sign", 78f, 58f, cx = 338f, elevY = 468f, motion = "slide", spd = 1.35f, amp = 34f),

        // ==================== TIER 6 (126-150): DYNAMIC MOTION & NARROW PERCHES ====================
        HandcraftedSpec("Vinyl Turntable", "Art", "concert", "vinyl_spin", 72f, 14f, cx = 308f, elevY = 516f, motion = "spin", spd = 0.80f),
        HandcraftedSpec("Disco Ball", "Art", "arcade", "disco_ball", 58f, 14f, cx = 314f, elevY = 504f, mat = "glass", motion = "spin", spd = 0.86f),
        HandcraftedSpec("Rubik Cube", "Art", "arcade", "rubik_cube", 64f, 70f, cx = 310f, elevY = 492f, motion = "pendulum", spd = 1.4f, amp = 0.34f),
        HandcraftedSpec("Ferris Wheel", "Space", "carnival", "ferris_wheel", 82f, 82f, cx = 316f, elevY = 476f, motion = "seesaw", spd = 1.25f, amp = 0.25f),
        HandcraftedSpec("Metronome", "Art", "concert", "metronome", 56f, 116f, cx = 310f, motion = "seesaw", elevY = 508f, spd = 1.65f, amp = 0.28f),
        HandcraftedSpec("Origami Crane", "Art", "japan", "origami_crane", 72f, 82f, cx = 326f, elevY = 464f, grav = 0.56f, motion = "slide", spd = 1.45f, amp = 42f),
        HandcraftedSpec("Chess Queen", "Art", "medieval", "chess_queen", 48f, 136f, cx = 324f),
        HandcraftedSpec("Chess Knight", "Art", "medieval", "chess_knight", 52f, 124f, cx = 286f, motion = "tilt", tilt = -0.10f),
        HandcraftedSpec("Oscar Trophy", "Art", "concert", "oscar_trophy", 50f, 130f, cx = 334f, mat = "metal"),
        HandcraftedSpec("Heavy Anvil", "Meta", "medieval", "anvil", 68f, 86f, cx = 322f, grav = 1.36f, mat = "metal"),
        HandcraftedSpec("A Black Hole", "Space", "space", "", 0f, 0f, sigIdx = 15),
        HandcraftedSpec("White Hole Repulsor", "Space", "nebula", "default", 72f, 18f, cx = 316f, elevY = 532f, grav = 0.48f, bh = BlackHoleDef(228f, 492f, -0.13f)),
        HandcraftedSpec("Wormhole", "Space", "nebula", "default", 66f, 18f, cx = 320f, elevY = 524f, grav = 0.44f, bh = BlackHoleDef(224f, 448f, 0.14f)),
        HandcraftedSpec("Orbiting Satellites", "Space", "space", "default", 50f, 12f, cx = 310f, elevY = 516f, grav = 0.48f, motion = "orbit", spd = 0.80f, amp = 52f),
        HandcraftedSpec("The Golden Crown", "Space", "medieval", "crown", 66f, 82f, cx = 312f, elevY = 486f, mat = "metal", motion = "pendulum", spd = 1.45f, amp = 0.34f),
        HandcraftedSpec("Knife Block", "Foods", "diner", "knife_block", 64f, 108f, cx = 336f, motion = "tilt", tilt = 0.12f),
        HandcraftedSpec("Whisk Tower", "Foods", "bakery", "whisk_tower", 50f, 126f, cx = 304f, mat = "metal"),
        HandcraftedSpec("Champagne Cork", "Foods", "paris", "champagne_cork", 48f, 118f, cx = 332f, mat = "bouncy"),
        HandcraftedSpec("Microscope", "Meta", "lab", "microscope", 64f, 118f, cx = 294f, mat = "metal"),
        HandcraftedSpec("Tesla Coil", "Meta", "lab", "tesla_coil", 58f, 128f, cx = 324f, mat = "metal", updraft = UpdraftDef(294f, 60f, -0.056f)),
        HandcraftedSpec("DNA Helix", "Meta", "lab", "dna_helix", 54f, 134f, cx = 316f, motion = "elev", elevY = 468f, spd = 1.45f, amp = 42f),
        HandcraftedSpec("Burj Khalifa", "Space", "egypt", "burj_khalifa", 46f, 168f, cx = 334f, windBase = -0.030f),
        HandcraftedSpec("Desert Obelisk", "Space", "egypt", "obelisk", 42f, 152f, cx = 328f),
        HandcraftedSpec("High-Altitude UFO", "Space", "space", "ufo", 64f, 78f, cx = 326f, elevY = 418f, grav = 0.45f, motion = "slide", spd = 1.55f, amp = 48f),
        HandcraftedSpec("The Final Boss", "Meta", "olympus", "final_boss", 64f, 112f, cx = 312f, grav = 1.24f, windBase = -0.030f, motion = "slide", spd = 1.55f, amp = 42f),

        // ==================== TIER 7 (151-175): MASTER CHEF GAUNTLET ====================
        HandcraftedSpec("Tilted Wine Glass", "Foods", "paris", "wine_glass", 50f, 122f, cx = 332f, mat = "glass", motion = "tilt", tilt = -0.15f),
        HandcraftedSpec("Swinging Tea Cup", "Foods", "cafe", "coffee_mug", 54f, 76f, cx = 318f, elevY = 472f, motion = "pendulum", spd = 1.60f, amp = 0.36f),
        HandcraftedSpec("Windy Eiffel Tip", "Space", "paris", "burj_khalifa", 44f, 164f, cx = 342f, mat = "metal", windBase = -0.042f),
        HandcraftedSpec("Icy Champagne Tower", "Foods", "arctic", "champagne_tower", 72f, 88f, cx = 328f, mat = "ice", motion = "slide", spd = 1.5f, amp = 36f),
        HandcraftedSpec("Glacier Pyramid", "Space", "arctic", "pyramid", 60f, 114f, cx = 338f, mat = "ice", windBase = -0.036f),
        HandcraftedSpec("Bouncing Balloon Dog", "Art", "carnival", "balloon_dog", 66f, 84f, cx = 314f, elevY = 492f, mat = "bouncy", motion = "slide", spd = 1.65f, amp = 44f),
        HandcraftedSpec("Swinging Bowling Pin", "Art", "carnival", "bowling_pin", 42f, 118f, cx = 322f, elevY = 478f, motion = "pendulum", spd = 1.62f, amp = 0.38f),
        HandcraftedSpec("Gravity Well Flask", "Meta", "lab", "flask", 52f, 102f, cx = 328f, mat = "glass", grav = 0.46f, bh = BlackHoleDef(234f, 468f, 0.15f)),
        HandcraftedSpec("High-Wind Pagoda", "Space", "japan", "pagoda", 64f, 134f, cx = 344f, windBase = -0.044f),
        HandcraftedSpec("Slick Crystal Prism", "Art", "lab", "crystal_prism", 56f, 82f, cx = 326f, elevY = 484f, mat = "ice", motion = "seesaw", spd = 1.65f, amp = 0.24f),
        HandcraftedSpec("Orbiting Crowns", "Space", "medieval", "crown", 48f, 54f, cx = 314f, elevY = 496f, mat = "metal", grav = 0.50f, motion = "orbit", spd = 0.90f, amp = 56f),
        HandcraftedSpec("Swinging Grand Piano", "Art", "concert", "grand_piano", 74f, 84f, cx = 312f, elevY = 468f, motion = "pendulum", spd = 1.65f, amp = 0.38f),
        HandcraftedSpec("Submarine Depth Run", "Space", "ocean", "submarine", 64f, 48f, cx = 336f, elevY = 472f, motion = "elev", spd = 1.75f, amp = 56f),
        HandcraftedSpec("Volcano Thermal Spire", "Space", "volcano", "obelisk", 38f, 144f, cx = 334f, updraft = UpdraftDef(296f, 64f, -0.075f), windBase = -0.036f),
        HandcraftedSpec("Fast Sushi Express", "Foods", "japan", "sushi_boat", 68f, 42f, cx = 314f, elevY = 510f, motion = "slide", spd = 1.95f, amp = 52f),
        HandcraftedSpec("Turbo Disco Spin", "Art", "arcade", "disco_ball", 48f, 12f, cx = 322f, elevY = 486f, mat = "glass", motion = "spin", spd = 1.15f),
        HandcraftedSpec("Razor Knife Edge", "Foods", "diner", "knife_edge", 46f, 104f, cx = 336f, mat = "metal"),
        HandcraftedSpec("Solar Space Needle", "Space", "space", "space_needle", 56f, 146f, cx = 342f, grav = 0.44f, windBase = -0.038f),
        HandcraftedSpec("Tesla Storm Coil", "Meta", "lab", "tesla_coil", 48f, 126f, cx = 330f, mat = "metal", motion = "slide", spd = 1.75f, amp = 42f, windBase = -0.034f),
        HandcraftedSpec("Swinging Anvil", "Meta", "medieval", "anvil", 56f, 74f, cx = 320f, elevY = 482f, grav = 1.32f, mat = "metal", motion = "pendulum", spd = 1.72f, amp = 0.36f),
        HandcraftedSpec("Elevated Macaron", "Foods", "bakery", "macaron_spire", 54f, 96f, cx = 346f, elevY = 452f, motion = "elev", spd = 1.75f, amp = 48f),
        HandcraftedSpec("Arctic Lighthouse", "Space", "arctic", "lighthouse", 46f, 152f, cx = 348f, mat = "ice", windBase = -0.046f),
        HandcraftedSpec("Bouncy Champagne Cork", "Foods", "paris", "champagne_cork", 40f, 114f, cx = 336f, mat = "bouncy", motion = "seesaw", elevY = 502f, spd = 1.75f, amp = 0.24f),
        HandcraftedSpec("Martian Rocket", "Space", "mars", "rocket", 46f, 134f, cx = 344f, grav = 0.48f, windBase = -0.040f, motion = "slide", spd = 1.75f, amp = 38f),
        HandcraftedSpec("Orbiting Ice Crystals", "Space", "arctic", "crystal_prism", 40f, 44f, cx = 318f, elevY = 492f, mat = "ice", grav = 0.48f, motion = "orbit", spd = 0.96f, amp = 58f),

        // ==================== TIER 8 (176-200): GRANDMASTER TO VIRTUALLY IMPOSSIBLE ====================
        HandcraftedSpec("Ice Wine Glass", "Foods", "arctic", "wine_glass", 42f, 118f, cx = 344f, elevY = 456f, mat = "ice", windBase = -0.040f),
        HandcraftedSpec("Swinging Rocket Spire", "Space", "space", "rocket", 42f, 112f, cx = 326f, elevY = 468f, grav = 0.46f, motion = "pendulum", spd = 1.85f, amp = 0.40f),
        HandcraftedSpec("Orbiting Flutes", "Foods", "paris", "champagne_cork", 34f, 64f, cx = 322f, elevY = 482f, mat = "glass", grav = 0.48f, motion = "orbit", spd = 1.05f, amp = 60f),
        HandcraftedSpec("Gale Force Obelisk", "Space", "egypt", "obelisk", 34f, 152f, cx = 352f, mat = "glass", windBase = -0.052f),
        HandcraftedSpec("Black Hole Crown", "Space", "nebula", "crown", 50f, 68f, cx = 338f, elevY = 462f, mat = "metal", grav = 0.42f, bh = BlackHoleDef(236f, 464f, 0.16f)),
        HandcraftedSpec("Tornado Windmill", "Space", "mountain", "default", 46f, 12f, cx = 328f, elevY = 482f, mat = "ice", motion = "spin", spd = 1.32f, windBase = -0.048f),
        HandcraftedSpec("Slippery Space Needle", "Space", "arctic", "space_needle", 48f, 152f, cx = 350f, mat = "ice", windBase = -0.046f),
        HandcraftedSpec("Hyper Metronome", "Art", "concert", "metronome", 42f, 114f, cx = 332f, elevY = 488f, mat = "glass", motion = "seesaw", spd = 2.15f, amp = 0.34f),
        HandcraftedSpec("Orbital Disco Crystal", "Art", "arcade", "disco_ball", 38f, 10f, cx = 328f, elevY = 474f, mat = "ice", motion = "spin", spd = 1.42f),
        HandcraftedSpec("Volcano Pendulum", "Space", "volcano", "obelisk", 34f, 110f, cx = 330f, elevY = 462f, motion = "pendulum", spd = 1.95f, amp = 0.42f, updraft = UpdraftDef(294f, 68f, -0.078f)),
        HandcraftedSpec("Gravity Well Anvil", "Meta", "nebula", "anvil", 48f, 68f, cx = 342f, elevY = 480f, grav = 1.42f, mat = "metal", bh = BlackHoleDef(232f, 476f, -0.15f)),
        HandcraftedSpec("Razor Chess Queen", "Art", "medieval", "chess_queen", 36f, 138f, cx = 352f, mat = "ice", windBase = -0.048f),
        HandcraftedSpec("Comet Tail Perch", "Space", "space", "crescent_moon", 44f, 86f, cx = 336f, elevY = 432f, grav = 0.42f, mat = "ice", motion = "slide", spd = 2.05f, amp = 46f),
        HandcraftedSpec("Supersonic UFO", "Space", "nebula", "ufo", 48f, 64f, cx = 326f, elevY = 420f, grav = 0.44f, mat = "glass", motion = "slide", spd = 2.25f, amp = 56f),
        HandcraftedSpec("Frozen Burj Khalifa", "Space", "arctic", "burj_khalifa", 34f, 174f, cx = 356f, mat = "ice", windBase = -0.054f),
        HandcraftedSpec("Quantum DNA Helix", "Meta", "lab", "dna_helix", 38f, 126f, cx = 340f, elevY = 446f, mat = "glass", motion = "elev", spd = 2.15f, amp = 58f, windBase = -0.044f),
        HandcraftedSpec("Tempest Lighthouse", "Space", "ocean", "lighthouse", 36f, 158f, cx = 356f, mat = "ice", windBase = -0.058f, motion = "tilt", tilt = 0.14f),
        HandcraftedSpec("Zero-G Crystal Prism", "Art", "nebula", "crystal_prism", 38f, 68f, cx = 344f, elevY = 438f, grav = 0.40f, mat = "ice", motion = "pendulum", spd = 2.05f, amp = 0.42f),
        HandcraftedSpec("Phantom Knife Edge", "Foods", "olympus", "knife_edge", 32f, 108f, cx = 352f, mat = "ice", motion = "slide", spd = 2.10f, amp = 44f, windBase = -0.050f),
        HandcraftedSpec("Stormy Golden Crown", "Space", "olympus", "crown", 42f, 66f, cx = 338f, elevY = 446f, mat = "ice", motion = "pendulum", spd = 2.15f, amp = 0.44f, windBase = -0.052f),
        HandcraftedSpec("Twin Vortex Pendulum", "Space", "nebula", "hourglass", 36f, 94f, cx = 342f, elevY = 440f, grav = 0.42f, mat = "ice", motion = "pendulum", spd = 2.22f, amp = 0.44f, bh = BlackHoleDef(228f, 456f, 0.17f)),
        HandcraftedSpec("Tesla Singularity", "Meta", "olympus", "tesla_coil", 34f, 102f, cx = 344f, elevY = 446f, grav = 0.44f, mat = "ice", motion = "orbit", spd = 1.24f, amp = 58f, bh = BlackHoleDef(232f, 470f, -0.16f)),
        HandcraftedSpec("Quantum Metronome", "Art", "olympus", "metronome", 30f, 108f, cx = 350f, elevY = 456f, mat = "ice", motion = "seesaw", spd = 2.45f, amp = 0.38f, windBase = -0.058f),
        HandcraftedSpec("The Final Boss EX", "Meta", "olympus", "final_boss", 42f, 96f, cx = 344f, elevY = 468f, grav = 1.38f, mat = "bouncy", motion = "slide", spd = 2.38f, amp = 54f, windBase = -0.058f),
        // LEVEL 200 — VIRTUALLY IMPOSSIBLE!
        HandcraftedSpec(
            name = "The Impossible Needle",
            cat = "Meta",
            bg = "olympus",
            m = "needle_boss",
            w = 18f,
            h = 112f,
            cx = 354f,
            elevY = 434f,
            mat = "ice",
            grav = 0.50f,
            motion = "pendulum",
            spd = 2.48f,
            amp = 0.46f,
            tilt = 0.12f,
            windBase = -0.062f,
            bh = BlackHoleDef(236f, 452f, 0.18f)
        )
    )

    private fun offsetPoly(poly: List<Vec2>, dx: Float, dy: Float): List<Vec2> =
        poly.map { Vec2(it.x + dx, it.y + dy) }

    private fun buildHandcraftedLevel(spec: HandcraftedSpec, idx: Int): LevelDef {
        if (spec.sigIdx != null) {
            return buildSignatureLevel(spec.sigIdx, spec.bg)
        }

        val cx = spec.cx
        val w = spec.w
        val h = spec.h
        val topY = spec.elevY ?: (FLOOR_Y - h)
        val cy = topY + h / 2f

        val fMul = when (spec.mat) {
            "ice" -> 0.42f
            "glass" -> 0.56f
            else -> 0.94f
        }
        val bMul = if (spec.mat == "bouncy") 2.15f else 1.0f
        val windFn: ((Float) -> Float)? = spec.windBase?.let { base -> { t -> base + sin(t * 2.2f) * 0.012f } }

        val localPolys = ModelColliders.buildLocalPolys(spec.m, w, h)
        val colliders = mutableListOf<ColliderDef>()

        when (spec.motion) {
            "static" -> {
                for (lp in localPolys) {
                    colliders.add(staticCol(offsetPoly(lp, cx, cy), fMul, bMul))
                }
            }
            "tilt" -> {
                val c = cos(spec.tilt)
                val s = sin(spec.tilt)
                for (lp in localPolys) {
                    val rot = lp.map { p -> Vec2(cx + p.x * c - p.y * s, cy + p.x * s + p.y * c) }
                    colliders.add(staticCol(rot, fMul, bMul))
                }
            }
            "slide" -> {
                val tf: (Float) -> Transform2D = { t -> Transform2D(cx + sin(t * spec.spd) * spec.amp, cy, 0f) }
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, tf, fMul, bMul))
                }
            }
            "elev" -> {
                val tf: (Float) -> Transform2D = { t -> Transform2D(cx, cy + sin(t * spec.spd) * spec.amp, 0f) }
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, tf, fMul, bMul))
                }
            }
            "seesaw" -> {
                val tf: (Float) -> Transform2D = { t -> Transform2D(cx, cy, sin(t * spec.spd) * spec.amp) }
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, tf, fMul, bMul))
                }
            }
            "spin" -> {
                val tf: (Float) -> Transform2D = { t -> Transform2D(cx, cy, t * spec.spd) }
                colliders.add(dynamicCol(boxPoly(-w, -h / 2f, w * 2f, h), tf, fMul, bMul))
                colliders.add(dynamicCol(boxPoly(-h / 2f, -w, h, w * 2f), tf, fMul, bMul))
            }
            "pendulum" -> {
                val pivotY = (topY - 120f).coerceAtLeast(220f)
                val arm = cy - pivotY
                val tf: (Float) -> Transform2D = { t ->
                    val a = sin(t * spec.spd) * spec.amp
                    Transform2D(cx + sin(a) * arm, pivotY + cos(a) * arm, -a * 0.42f + spec.tilt)
                }
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, tf, fMul, bMul))
                }
            }
            "orbit" -> {
                for (i in 0 until 3) {
                    val tf: (Float) -> Transform2D = { t ->
                        val a = t * spec.spd + i * (PI.toFloat() * 2f / 3f)
                        Transform2D(cx + cos(a) * spec.amp, cy + sin(a) * spec.amp, 0f)
                    }
                    for (lp in localPolys) {
                        colliders.add(dynamicCol(lp, tf, fMul, bMul))
                    }
                }
            }
        }

        return LevelDef(
            name = spec.name,
            cat = spec.cat,
            bgTheme = spec.bg,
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
                spd = spec.spd,
                amp = spec.amp,
                tiltAngle = spec.tilt,
                bh = spec.bh,
                updraft = spec.updraft
            )
        )
    }

    val LEVELS: List<LevelDef> = ALL_200_SPECS.mapIndexed { i, spec -> buildHandcraftedLevel(spec, i) }

    fun indexOfName(name: String): Int = LEVELS.indexOfFirst { it.name.equals(name, ignoreCase = true) }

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
            bgTheme = if (env == "lowg") "space" else if (env == "wind") "mountain" else "desktop",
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
                0, 1, 6 -> "food_soft"
                2 -> "cardboard"
                3 -> "glass"
                4, 8, 10, 14 -> "wood"
                5, 9, 17 -> "stone"
                7, 16 -> "metal_hollow"
                11, 13 -> "paper"
                12, 15 -> "space"
                18, 19 -> "digital"
                else -> lvl.material
            }
            is LevelVisual.Handcrafted -> {
                val byModel = when (vis.model) {
                    "ramen", "coffee_mug", "teapot", "fondue", "espresso" -> "ceramic_wet"
                    "sushi_conveyor", "chocolate_fountain" -> "ceramic"
                    "the_scream", "torii_gate", "starry_night", "pagoda", "bento", "dim_sum",
                    "sushi_boat", "gingerbread", "knife_block", "jenga_tower", "guitar",
                    "metronome", "water_tower", "bowling_pin" -> "wood"
                    "sailboat" -> "wood_water"
                    "great_wave" -> "water"
                    "pyramid", "taj_mahal", "volcano", "lighthouse", "chess_queen", "chess_knight",
                    "stonehenge", "colosseum", "mayan_temple", "castle_turret", "obelisk" -> "stone"
                    "error_404", "bar_chart", "arcade", "qr_code", "pause_btn", "retro_tv",
                    "cassette", "floppy_disk", "neon_sign", "dna_helix" -> "digital"
                    "donut_tower", "birthday_cake", "cheese_wheel", "wedding_cake", "macaron_spire",
                    "cotton_candy", "sundae" -> "food_soft"
                    "balloon_dog", "hot_air_balloon" -> "balloon"
                    "rubber_duck" -> "duck"
                    "grand_piano" -> "piano"
                    "big_ben" -> "bell"
                    "toaster" -> "toaster"
                    "soup_can", "trash_bin", "cocktail_shaker", "whisk_tower" -> "tin_can"
                    "anvil" -> "anvil"
                    "oscar_trophy", "crown", "final_boss", "saxophone", "knife_edge" -> "metal_heavy"
                    "battery", "mars_rover", "rocket", "melting_clock", "taco_truck", "golden_gate",
                    "empire_state", "burj_khalifa", "space_needle", "microscope", "tesla_coil",
                    "satellite_dish", "ferris_wheel", "sydney_opera" -> "metal_hollow"
                    "submarine" -> "sonar"
                    "boba_tea" -> "plastic_cup"
                    "credit_card", "rubik_cube", "camera" -> "plastic"
                    "keyboard_key" -> "keycap"
                    "clapperboard" -> "clapper"
                    "boombox", "drum_kit" -> "boombox"
                    "vinyl_spin" -> "vinyl"
                    "jelly_mold" -> "jelly"
                    "ketchup" -> "ketchup"
                    "watermelon_giant", "pineapple", "champagne_cork" -> "melon"
                    "trampoline" -> "bouncy"
                    "wine_glass", "champagne_tower", "disco_ball", "crystal_prism", "needle_boss" -> "crystal"
                    "hourglass", "gumball", "honey_jar", "lava_lamp", "flask", "french_press" -> "glass"
                    "iceberg", "snow_globe", "mount_fuji", "igloo", "snowman", "ski_jump" -> "ice"
                    "popcorn", "pizza_boxes", "milk_carton" -> "cardboard"
                    "sticky_note", "folder", "calendar", "polaroid", "origami_crane" -> "paper"
                    "ufo", "jupiter", "crescent_moon" -> "space"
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
