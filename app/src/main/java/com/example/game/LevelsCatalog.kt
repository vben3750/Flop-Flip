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
    val elevY: Float? = null,
    val mat: String = "normal",
    val grav: Float = 1.0f,
    val motion: String = "static",
    val spd: Float = 1.2f,
    val amp: Float = 38f,
    val tilt: Float = 0f,
    val windBase: Float? = null,
    val updraft: UpdraftDef? = null,
    val bh: BlackHoleDef? = null,
    val sigIdx: Int? = null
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
     * ALL 300 UNIQUE HANDCRAFTED LEVELS — ZERO REPEATED MODELS across all 300 levels!
     * Strictly progressive from Level 1 (Easiest) through Level 200 ("The Impossible Needle", tuned fair-hard)
     * up to Level 300 ("The Infinity Crown").
     */
    private val ALL_300_SPECS: List<HandcraftedSpec> = listOf(
        // ==================== TIER 1 (1-20): WARM-UP KITCHEN (EASIEST) ====================
        HandcraftedSpec("Cheeseburger", "Foods", "diner", "", 0f, 0f, sigIdx = 0),
        HandcraftedSpec("Pancake Stack", "Foods", "diner", "", 0f, 0f, sigIdx = 1),
        HandcraftedSpec("Pizza Box Stack", "Foods", "diner", "pizza_boxes", 92f, 88f, cx = 286f),
        HandcraftedSpec("Bento Box", "Foods", "japan", "bento", 94f, 86f, cx = 304f),
        HandcraftedSpec("Sticky Note", "Meta", "desktop", "sticky_note", 88f, 86f, cx = 278f),
        HandcraftedSpec("Folder Icon", "Meta", "desktop", "folder", 92f, 88f, cx = 312f),
        HandcraftedSpec("Coffee Mug", "Foods", "cafe", "coffee_mug", 78f, 88f, cx = 294f),
        HandcraftedSpec("Birthday Cake", "Foods", "bakery", "birthday_cake", 92f, 102f, cx = 310f),
        HandcraftedSpec("Cheese Wheel", "Foods", "farm", "cheese_wheel", 84f, 86f, cx = 282f),
        HandcraftedSpec("Donut Tower", "Foods", "bakery", "donut_tower", 82f, 108f, cx = 308f),
        HandcraftedSpec("French Fries", "Foods", "diner", "", 0f, 0f, sigIdx = 2),
        HandcraftedSpec("Hungry Hippo", "Animals", "savanna", "animal_hippo", 104f, 84f, cx = 296f),
        HandcraftedSpec("Polaroid Photo", "Art", "gallery", "polaroid", 84f, 96f, cx = 318f),
        HandcraftedSpec("Calendar Page", "Meta", "desktop", "calendar", 86f, 98f, cx = 290f),
        HandcraftedSpec("Mona Lisa", "Art", "gallery", "", 0f, 0f, sigIdx = 4),
        HandcraftedSpec("Whistler's Mother", "Art", "gallery", "", 0f, 0f, sigIdx = 10),
        HandcraftedSpec("Starry Night", "Art", "gallery", "starry_night", 88f, 120f, cx = 316f),
        HandcraftedSpec("The Scream", "Art", "gallery", "the_scream", 86f, 124f, cx = 286f),
        HandcraftedSpec("Kevin Bacon", "Art", "gallery", "", 0f, 0f, sigIdx = 14),
        HandcraftedSpec("Stamp Collection", "Meta", "library", "", 0f, 0f, sigIdx = 13),

        // ==================== TIER 2 (21-40): COZY CAFE & CRITTERS ====================
        HandcraftedSpec("The Bill", "Meta", "diner", "", 0f, 0f, sigIdx = 11),
        HandcraftedSpec("QR Code", "Meta", "desktop", "qr_code", 82f, 92f, cx = 320f),
        HandcraftedSpec("404 Error Sign", "Meta", "desktop", "error_404", 86f, 94f, cx = 276f),
        HandcraftedSpec("Bar Graph", "Meta", "desktop", "bar_chart", 94f, 108f, cx = 306f),
        HandcraftedSpec("Retro TV", "Art", "arcade", "retro_tv", 86f, 92f, cx = 324f),
        HandcraftedSpec("Happy Corgi", "Animals", "farm", "animal_corgi", 98f, 80f, cx = 294f),
        HandcraftedSpec("Ramen Bowl", "Foods", "japan", "ramen", 88f, 78f, cx = 296f, updraft = UpdraftDef(252f, 88f, -0.042f)),
        HandcraftedSpec("Ice Cream Cone", "Foods", "candy", "", 0f, 0f, sigIdx = 6),
        HandcraftedSpec("Popcorn Bucket", "Foods", "carnival", "popcorn", 78f, 102f, cx = 286f),
        HandcraftedSpec("Taco Truck", "Foods", "diner", "taco_truck", 98f, 90f, cx = 314f),
        HandcraftedSpec("Teapot", "Foods", "cafe", "teapot", 78f, 90f, cx = 278f, updraft = UpdraftDef(240f, 78f, -0.044f)),
        HandcraftedSpec("Gingerbread House", "Foods", "bakery", "gingerbread", 84f, 102f, cx = 320f),
        HandcraftedSpec("Espresso Machine", "Foods", "cafe", "espresso", 78f, 96f, cx = 290f),
        HandcraftedSpec("Fondue Pot", "Foods", "cafe", "fondue", 82f, 84f, cx = 316f),
        HandcraftedSpec("Cozy Cat", "Animals", "cafe", "animal_cat", 94f, 82f, cx = 292f),
        HandcraftedSpec("Wedding Cake", "Foods", "bakery", "wedding_cake", 88f, 114f, cx = 300f),
        HandcraftedSpec("Dim Sum Steamer", "Foods", "japan", "dim_sum", 80f, 98f, cx = 276f, updraft = UpdraftDef(236f, 80f, -0.046f)),
        HandcraftedSpec("Sushi Boat", "Foods", "japan", "sushi_boat", 94f, 54f, cx = 322f),
        HandcraftedSpec("Chocolate Fountain", "Foods", "candy", "chocolate_fountain", 84f, 108f, cx = 292f),
        HandcraftedSpec("Macaron Spire", "Foods", "paris", "macaron_spire", 76f, 108f, cx = 326f),

        // ==================== TIER 3 (41-60): PLAYFUL OBJECTS & STUDIO ====================
        HandcraftedSpec("Pineapple Crown", "Foods", "tropical", "pineapple", 70f, 108f, cx = 282f),
        HandcraftedSpec("Pop Art Soup Can", "Art", "gallery", "soup_can", 68f, 110f, cx = 318f),
        HandcraftedSpec("Milk Carton", "Foods", "farm", "milk_carton", 64f, 114f, cx = 294f),
        HandcraftedSpec("Honey Jar", "Foods", "forest", "honey_jar", 66f, 100f, cx = 330f),
        HandcraftedSpec("Bullfrog Pond", "Animals", "swamp", "animal_frog", 94f, 78f, cx = 288f, mat = "bouncy"),
        HandcraftedSpec("Ketchup Bottle", "Foods", "diner", "ketchup", 56f, 124f, cx = 288f),
        HandcraftedSpec("Trash Bin", "Meta", "desktop", "trash_bin", 68f, 100f, cx = 322f),
        HandcraftedSpec("Battery Icon", "Meta", "desktop", "battery", 68f, 106f, cx = 274f),
        HandcraftedSpec("Pause Button", "Meta", "arcade", "pause_btn", 74f, 98f, cx = 328f),
        HandcraftedSpec("Cassette Tape", "Art", "arcade", "cassette", 86f, 62f, cx = 296f, elevY = 540f),
        HandcraftedSpec("Vintage Camera", "Art", "gallery", "camera", 82f, 76f, cx = 318f),
        HandcraftedSpec("Floppy Disk", "Meta", "desktop", "floppy_disk", 78f, 82f, cx = 280f),
        HandcraftedSpec("Film Clapperboard", "Art", "concert", "clapperboard", 80f, 90f, cx = 324f),
        HandcraftedSpec("Arcade Cabinet", "Art", "arcade", "arcade", 70f, 130f, cx = 304f),
        HandcraftedSpec("Giant Panda", "Animals", "zen", "animal_panda", 96f, 86f, cx = 306f),
        HandcraftedSpec("Van Gogh's Ear", "Art", "gallery", "", 0f, 0f, sigIdx = 8),
        HandcraftedSpec("Moai Statue", "Space", "tropical", "", 0f, 0f, sigIdx = 5),
        HandcraftedSpec("Great Pyramid", "Space", "egypt", "pyramid", 80f, 106f, cx = 302f),
        HandcraftedSpec("Torii Gate", "Space", "japan", "torii_gate", 90f, 126f, cx = 312f),
        HandcraftedSpec("Pagoda", "Space", "zen", "pagoda", 78f, 126f, cx = 284f),

        // ==================== TIER 4 (61-80): LANDMARKS & INSTRUMENTS ====================
        HandcraftedSpec("Stonehenge", "Space", "medieval", "stonehenge", 82f, 122f, cx = 322f),
        HandcraftedSpec("Taj Mahal", "Space", "egypt", "taj_mahal", 90f, 114f, cx = 296f),
        HandcraftedSpec("Colosseum", "Space", "medieval", "colosseum", 92f, 94f, cx = 278f),
        HandcraftedSpec("Mayan Temple", "Space", "jungle", "mayan_temple", 86f, 108f, cx = 318f),
        HandcraftedSpec("Sydney Opera", "Space", "harbor", "sydney_opera", 94f, 86f, cx = 296f),
        HandcraftedSpec("Snapping Croc", "Animals", "swamp", "animal_croc", 104f, 76f, cx = 308f),
        HandcraftedSpec("Castle Turret", "Space", "medieval", "castle_turret", 64f, 132f, cx = 324f),
        HandcraftedSpec("Water Tower", "Space", "farm", "water_tower", 70f, 136f, cx = 286f),
        HandcraftedSpec("Big Ben", "Space", "london", "big_ben", 58f, 154f, cx = 314f),
        HandcraftedSpec("Statue of Liberty", "Space", "harbor", "", 0f, 0f, sigIdx = 7),
        HandcraftedSpec("Eiffel Tower", "Space", "paris", "", 0f, 0f, sigIdx = 16),
        HandcraftedSpec("Leaning Tower", "Space", "medieval", "", 0f, 0f, sigIdx = 17),
        HandcraftedSpec("Golden Gate", "Space", "harbor", "golden_gate", 88f, 122f, cx = 304f),
        HandcraftedSpec("Empire State", "Space", "london", "empire_state", 54f, 156f, cx = 326f),
        HandcraftedSpec("Space Needle", "Space", "mountain", "space_needle", 62f, 152f, cx = 290f),
        HandcraftedSpec("Acoustic Guitar", "Art", "concert", "guitar", 56f, 132f, cx = 318f),
        HandcraftedSpec("Drum Kit", "Art", "concert", "drum_kit", 84f, 98f, cx = 286f),
        HandcraftedSpec("Saxophone", "Art", "concert", "saxophone", 54f, 124f, cx = 322f),
        HandcraftedSpec("Grand Piano", "Art", "concert", "grand_piano", 86f, 96f, cx = 302f),
        HandcraftedSpec("Melting Clock", "Art", "gallery", "melting_clock", 74f, 108f, cx = 290f, motion = "tilt", tilt = 0.14f),

        // ==================== TIER 5 (81-100): GLASS, BOUNCE & MOTION ====================
        HandcraftedSpec("Piña Colada", "Foods", "tropical", "", 0f, 0f, sigIdx = 3),
        HandcraftedSpec("Boba Tea", "Foods", "cafe", "boba_tea", 62f, 114f, cx = 312f, mat = "glass"),
        HandcraftedSpec("Wine Glass", "Foods", "paris", "wine_glass", 56f, 122f, cx = 286f, mat = "glass"),
        HandcraftedSpec("Credit Card", "Meta", "desktop", "credit_card", 78f, 52f, cx = 324f, elevY = 530f, mat = "glass", motion = "tilt", tilt = -0.14f),
        HandcraftedSpec("Pelican Pier", "Animals", "harbor", "animal_pelican", 88f, 88f, cx = 304f, motion = "slide", spd = 1.0f, amp = 26f),
        HandcraftedSpec("Gumball Machine", "Foods", "carnival", "gumball", 62f, 118f, cx = 294f, mat = "glass"),
        HandcraftedSpec("Hourglass", "Meta", "library", "hourglass", 56f, 118f, cx = 326f, mat = "glass"),
        HandcraftedSpec("Lava Lamp", "Art", "arcade", "lava_lamp", 54f, 126f, cx = 282f, mat = "glass"),
        HandcraftedSpec("Champagne Tower", "Foods", "paris", "champagne_tower", 74f, 118f, cx = 314f, mat = "glass"),
        HandcraftedSpec("Glass Prism", "Meta", "lab", "crystal_prism", 68f, 108f, cx = 298f, mat = "glass"),
        HandcraftedSpec("Lab Flask", "Meta", "lab", "flask", 60f, 110f, cx = 322f, mat = "glass"),
        HandcraftedSpec("Rubber Ducky", "Art", "reef", "rubber_duck", 76f, 76f, cx = 292f, mat = "bouncy"),
        HandcraftedSpec("Balloon Dog", "Art", "carnival", "balloon_dog", 78f, 82f, cx = 318f, mat = "bouncy"),
        HandcraftedSpec("Wobbly Jelly", "Foods", "candy", "jelly_mold", 74f, 76f, cx = 282f, mat = "bouncy"),
        HandcraftedSpec("Boombox Bass", "Art", "concert", "boombox", 86f, 68f, cx = 312f, mat = "bouncy"),
        HandcraftedSpec("ESC Key", "Meta", "desktop", "keyboard_key", 72f, 72f, cx = 326f, mat = "bouncy"),
        HandcraftedSpec("Pop-Up Toaster", "Foods", "diner", "toaster", 76f, 82f, cx = 288f, mat = "bouncy"),
        HandcraftedSpec("Giant Watermelon", "Foods", "tropical", "watermelon_giant", 84f, 82f, cx = 314f, mat = "bouncy"),
        HandcraftedSpec("Trampoline", "Art", "carnival", "trampoline", 82f, 62f, cx = 298f, mat = "bouncy"),
        HandcraftedSpec("Bowling Pin", "Art", "stadium", "bowling_pin", 48f, 128f, cx = 318f),

        // ==================== TIER 6 (101-120): MOVING TARGETS & SPACE ====================
        HandcraftedSpec("Jenga Tower", "Meta", "desktop", "jenga_tower", 50f, 146f, cx = 290f),
        HandcraftedSpec("Loading Bar", "Meta", "desktop", "", 0f, 0f, sigIdx = 18),
        HandcraftedSpec("Volume Slider", "Meta", "desktop", "volume_slider", 86f, 34f, cx = 304f, elevY = 532f, motion = "slide", spd = 1.45f, amp = 46f),
        HandcraftedSpec("Sushi Conveyor", "Foods", "japan", "sushi_conveyor", 78f, 36f, cx = 300f, elevY = 556f, motion = "slide", spd = 1.65f, amp = 50f),
        HandcraftedSpec("Sailboat", "Space", "ocean", "sailboat", 82f, 92f, cx = 306f, motion = "slide", spd = 1.35f, amp = 42f),
        HandcraftedSpec("Blue Whale", "Animals", "ocean", "animal_whale", 104f, 74f, cx = 300f, motion = "slide", spd = 1.25f, amp = 36f),
        HandcraftedSpec("Tipping Brie", "Foods", "paris", "croissant_arch", 84f, 86f, cx = 308f, motion = "seesaw", spd = 1.3f, amp = 0.22f),
        HandcraftedSpec("The Moon", "Space", "space", "", 0f, 0f, sigIdx = 9),
        HandcraftedSpec("Saturn", "Space", "space", "", 0f, 0f, sigIdx = 12),
        HandcraftedSpec("Mars Rover", "Space", "mars", "mars_rover", 78f, 72f, cx = 304f, grav = 0.56f, motion = "slide", spd = 1.4f, amp = 42f),
        HandcraftedSpec("Rocket Ship", "Space", "space", "rocket", 60f, 142f, cx = 314f, grav = 0.48f),
        HandcraftedSpec("UFO Saucer", "Space", "nebula", "ufo", 86f, 52f, cx = 306f, elevY = 486f, grav = 0.44f, motion = "slide", spd = 1.75f, amp = 56f),
        HandcraftedSpec("Jupiter", "Space", "space", "jupiter", 82f, 82f, cx = 310f, grav = 1.32f),
        HandcraftedSpec("Crescent Moon", "Space", "nebula", "crescent_moon", 62f, 118f, cx = 302f, grav = 0.44f),
        HandcraftedSpec("Satellite Dish", "Space", "space", "satellite_dish", 74f, 112f, cx = 316f, grav = 0.52f, motion = "seesaw", spd = 1.4f, amp = 0.22f),
        HandcraftedSpec("Iceberg", "Space", "arctic", "iceberg", 72f, 112f, cx = 296f, mat = "ice"),
        HandcraftedSpec("Snow Globe", "Art", "arctic", "snow_globe", 72f, 110f, cx = 320f, mat = "ice"),
        HandcraftedSpec("Mount Fuji", "Space", "japan", "mount_fuji", 88f, 116f, cx = 304f, mat = "ice"),
        HandcraftedSpec("Igloo", "Space", "arctic", "igloo", 82f, 76f, cx = 292f, mat = "ice"),
        HandcraftedSpec("Snowman", "Art", "arctic", "snowman", 60f, 118f, cx = 324f, mat = "ice"),

        // ==================== TIER 7 (121-140): WEATHER, WIND & WILDLIFE ====================
        HandcraftedSpec("Ski Jump", "Art", "mountain", "ski_jump", 88f, 92f, cx = 308f, mat = "ice"),
        HandcraftedSpec("Volcano", "Space", "volcano", "volcano", 82f, 122f, cx = 304f, updraft = UpdraftDef(264f, 80f, -0.068f)),
        HandcraftedSpec("Stormy Lighthouse", "Space", "ocean", "lighthouse", 58f, 146f, cx = 320f, windBase = -0.026f),
        HandcraftedSpec("The Great Wave", "Art", "ocean", "great_wave", 88f, 100f, cx = 296f, windBase = -0.028f),
        HandcraftedSpec("Hot Air Balloon", "Space", "mountain", "hot_air_balloon", 68f, 112f, cx = 304f, elevY = 472f, motion = "elev", spd = 1.45f, amp = 34f, windBase = -0.024f),
        HandcraftedSpec("Great White Shark", "Animals", "aquarium", "animal_shark", 96f, 72f, cx = 308f, motion = "slide", spd = 1.7f, amp = 48f),
        HandcraftedSpec("Submarine", "Space", "aquarium", "submarine", 84f, 64f, cx = 308f, elevY = 532f, motion = "slide", spd = 1.65f, amp = 44f),
        HandcraftedSpec("Windmill", "Space", "farm", "windmill", 68f, 116f, cx = 304f, windBase = -0.030f),
        HandcraftedSpec("Wi-Fi Signal", "Meta", "desktop", "", 0f, 0f, sigIdx = 19),
        HandcraftedSpec("Cotton Candy", "Foods", "carnival", "cotton_candy", 62f, 112f, cx = 320f, grav = 0.65f, windBase = -0.028f),
        HandcraftedSpec("Ice Cream Sundae", "Foods", "candy", "sundae", 62f, 114f, cx = 288f, mat = "glass"),
        HandcraftedSpec("Cocktail Shaker", "Foods", "cafe", "cocktail_shaker", 52f, 124f, cx = 316f, mat = "glass", motion = "elev", spd = 1.8f, amp = 26f),
        HandcraftedSpec("French Press", "Foods", "cafe", "french_press", 58f, 118f, cx = 294f, mat = "glass"),
        HandcraftedSpec("Neon Sign", "Art", "cyber", "neon_sign", 84f, 62f, cx = 308f, elevY = 510f, motion = "slide", spd = 1.9f, amp = 48f),
        HandcraftedSpec("Spinning Vinyl", "Art", "concert", "vinyl_spin", 76f, 76f, cx = 308f, elevY = 518f, motion = "seesaw", spd = 2.0f, amp = 0.28f),
        HandcraftedSpec("Disco Ball", "Art", "concert", "disco_ball", 66f, 66f, cx = 308f, elevY = 468f, mat = "glass", motion = "pendulum", spd = 1.7f, amp = 0.36f),
        HandcraftedSpec("Rubik's Cube", "Meta", "arcade", "rubik_cube", 64f, 64f, cx = 312f, elevY = 512f, motion = "tilt", tilt = 0.22f),
        HandcraftedSpec("Ferris Wheel", "Art", "carnival", "ferris_wheel", 82f, 82f, cx = 308f, elevY = 496f, motion = "spin", spd = 0.95f),
        HandcraftedSpec("Metronome", "Art", "concert", "metronome", 58f, 116f, cx = 304f, motion = "seesaw", spd = 2.2f, amp = 0.30f),
        HandcraftedSpec("Origami Crane", "Art", "zen", "origami_crane", 70f, 82f, cx = 312f, elevY = 490f, grav = 0.62f, windBase = -0.032f),

        // ==================== TIER 8 (141-160): GRAVITY WELLS & EXPERT TRIALS ====================
        HandcraftedSpec("Chess Queen", "Art", "medieval", "chess_queen", 48f, 134f, cx = 310f),
        HandcraftedSpec("Chess Knight", "Art", "medieval", "chess_knight", 52f, 126f, cx = 290f, motion = "slide", spd = 1.85f, amp = 44f),
        HandcraftedSpec("Oscar Trophy", "Art", "concert", "oscar_trophy", 46f, 138f, cx = 324f, mat = "glass"),
        HandcraftedSpec("Heavy Anvil", "Meta", "medieval", "anvil", 76f, 72f, cx = 314f, grav = 1.38f),
        HandcraftedSpec("A Black Hole", "Space", "space", "", 0f, 0f, sigIdx = 15),
        HandcraftedSpec("White Hole Repulsor", "Space", "nebula", "white_hole", 68f, 68f, cx = 310f, elevY = 486f, grav = 0.48f, bh = BlackHoleDef(308f, 540f, -0.14f)),
        HandcraftedSpec("Wormhole", "Space", "nebula", "wormhole", 64f, 64f, cx = 312f, elevY = 492f, grav = 0.45f, bh = BlackHoleDef(260f, 505f, 0.16f)),
        HandcraftedSpec("Orbiting Satellites", "Space", "space", "satellites", 58f, 30f, cx = 306f, elevY = 486f, grav = 0.50f, motion = "orbit", spd = 1.15f, amp = 62f),
        HandcraftedSpec("The Golden Crown", "Meta", "olympus", "crown", 64f, 78f, cx = 316f, elevY = 508f, motion = "slide", spd = 1.85f, amp = 44f),
        HandcraftedSpec("T-Rex Roar", "Animals", "jungle", "animal_trex", 98f, 90f, cx = 312f, motion = "slide", spd = 1.65f, amp = 40f),
        HandcraftedSpec("Knife Block", "Foods", "diner", "knife_block", 60f, 118f, cx = 304f, motion = "tilt", tilt = -0.16f),
        HandcraftedSpec("Whisk Tower", "Foods", "bakery", "whisk_tower", 50f, 134f, cx = 326f, motion = "seesaw", spd = 2.0f, amp = 0.25f),
        HandcraftedSpec("Champagne Cork", "Foods", "paris", "champagne_cork", 44f, 118f, cx = 296f, mat = "bouncy", motion = "elev", spd = 2.0f, amp = 32f),
        HandcraftedSpec("Microscope", "Meta", "lab", "microscope", 54f, 128f, cx = 318f, mat = "glass"),
        HandcraftedSpec("Tesla Coil", "Meta", "lab", "tesla_coil", 52f, 132f, cx = 308f, windBase = -0.032f),
        HandcraftedSpec("DNA Helix", "Meta", "lab", "dna_helix", 54f, 138f, cx = 312f, motion = "elev", spd = 1.9f, amp = 32f),
        HandcraftedSpec("Burj Khalifa", "Space", "desert", "burj_khalifa", 42f, 168f, cx = 314f, windBase = -0.030f),
        HandcraftedSpec("Desert Obelisk", "Space", "egypt", "obelisk", 42f, 156f, cx = 328f, windBase = -0.034f),
        HandcraftedSpec("Roaring Lion", "Animals", "savanna", "animal_lion", 94f, 84f, cx = 310f, windBase = -0.028f),
        HandcraftedSpec("The Final Boss", "Meta", "olympus", "final_boss", 56f, 118f, cx = 312f, motion = "slide", spd = 2.1f, amp = 52f, windBase = -0.032f),

        // ==================== TIER 9 (161-180): MASTER CRAFTS & MUSICALS ====================
        HandcraftedSpec("Celtic Harp", "Art", "concert", "harp", 64f, 124f, cx = 306f, mat = "glass", motion = "tilt", tilt = 0.16f),
        HandcraftedSpec("Classical Violin", "Art", "concert", "violin", 52f, 128f, cx = 322f, motion = "pendulum", spd = 1.85f, amp = 0.36f),
        HandcraftedSpec("Rainbow Xylophone", "Art", "concert", "xylophone", 86f, 68f, cx = 304f, motion = "seesaw", spd = 1.95f, amp = 0.24f),
        HandcraftedSpec("French Accordion", "Art", "paris", "accordion", 72f, 86f, cx = 316f, motion = "slide", spd = 1.95f, amp = 46f),
        HandcraftedSpec("Golden Trumpet", "Art", "concert", "trumpet", 84f, 64f, cx = 308f, elevY = 500f, mat = "glass", motion = "elev", spd = 1.9f, amp = 34f),
        HandcraftedSpec("Retro Synthesizer", "Art", "cyber", "synthesizer", 88f, 66f, cx = 304f, elevY = 516f, motion = "slide", spd = 2.05f, amp = 52f),
        HandcraftedSpec("Neon Jukebox", "Art", "diner", "jukebox", 68f, 118f, cx = 320f, mat = "bouncy"),
        HandcraftedSpec("DJ Turntable", "Art", "concert", "turntable", 84f, 60f, cx = 306f, elevY = 512f, motion = "seesaw", spd = 2.2f, amp = 0.26f),
        HandcraftedSpec("Cuckoo Clock", "Art", "forest", "cuckoo_clock", 62f, 122f, cx = 314f, motion = "pendulum", spd = 1.9f, amp = 0.36f),
        HandcraftedSpec("Grandfather Clock", "Art", "library", "grandfather_clock", 50f, 156f, cx = 322f, windBase = -0.030f),
        HandcraftedSpec("Jungle Toucan", "Animals", "jungle", "animal_toucan", 84f, 86f, cx = 312f, elevY = 486f, motion = "elev", spd = 1.85f, amp = 36f),
        HandcraftedSpec("Brandenburg Gate", "Space", "medieval", "brandenburg_gate", 92f, 112f, cx = 306f, windBase = -0.032f),
        HandcraftedSpec("Greek Parthenon", "Space", "olympus", "parthenon", 94f, 108f, cx = 316f, motion = "tilt", tilt = -0.14f),
        HandcraftedSpec("Chichen Itza", "Space", "jungle", "chichen_itza", 88f, 108f, cx = 300f, updraft = UpdraftDef(258f, 84f, -0.064f)),
        HandcraftedSpec("Great Sphinx", "Space", "egypt", "sphinx", 92f, 88f, cx = 318f, windBase = -0.034f),
        HandcraftedSpec("Arc de Triomphe", "Space", "paris", "arc_de_triomphe", 84f, 118f, cx = 308f, windBase = -0.032f),
        HandcraftedSpec("Roman Aqueduct", "Space", "medieval", "roman_aqueduct", 96f, 102f, cx = 312f, mat = "ice"),
        HandcraftedSpec("Dutch Windmill", "Space", "farm", "windmill_dutch", 64f, 126f, cx = 318f, windBase = -0.036f),
        HandcraftedSpec("Razor Knife Edge", "Meta", "volcano", "knife_edge", 44f, 124f, cx = 316f, mat = "ice", motion = "tilt", tilt = 0.14f),
        HandcraftedSpec("Swiss Chalet", "Space", "mountain", "swiss_chalet", 82f, 104f, cx = 304f, mat = "ice", windBase = -0.034f),

        // ==================== TIER 10 (181-200): GAUNTLET TO THE IMPOSSIBLE NEEDLE ====================
        HandcraftedSpec("Tornado Windmill", "Space", "mountain", "tornado_windmill", 56f, 124f, cx = 314f, motion = "spin", spd = 1.45f, windBase = -0.036f),
        HandcraftedSpec("Bonsai Garden", "Art", "zen", "bonsai_tree", 66f, 108f, cx = 324f, motion = "seesaw", spd = 2.15f, amp = 0.28f),
        HandcraftedSpec("Cherry Shrine", "Space", "zen", "cherry_shrine", 80f, 118f, cx = 312f, windBase = -0.036f),
        HandcraftedSpec("Paper Lantern Tower", "Art", "japan", "lantern_tower", 50f, 134f, cx = 308f, elevY = 472f, motion = "pendulum", spd = 2.0f, amp = 0.38f),
        HandcraftedSpec("Samurai Helmet", "Art", "japan", "samurai_helm", 68f, 98f, cx = 326f, mat = "glass", motion = "slide", spd = 2.15f, amp = 48f),
        HandcraftedSpec("Grizzly Bear", "Animals", "forest", "animal_bear", 90f, 84f, cx = 310f, motion = "slide", spd = 2.0f, amp = 46f),
        HandcraftedSpec("London Eye", "Space", "london", "london_eye", 76f, 76f, cx = 312f, elevY = 476f, motion = "orbit", spd = 1.35f, amp = 58f),
        HandcraftedSpec("Double Decker Bus", "Space", "london", "double_decker", 84f, 78f, cx = 308f, motion = "slide", spd = 2.25f, amp = 56f),
        HandcraftedSpec("Venice Gondola", "Space", "harbor", "venice_gondola", 86f, 64f, cx = 312f, motion = "seesaw", spd = 2.1f, amp = 0.28f, windBase = -0.032f),
        HandcraftedSpec("Totem Pole", "Art", "forest", "totem_pole", 42f, 158f, cx = 328f, windBase = -0.036f),
        HandcraftedSpec("Saguaro Cactus", "Space", "desert", "cactus_saguaro", 46f, 148f, cx = 316f, mat = "bouncy", windBase = -0.034f),
        HandcraftedSpec("Pirate Galleon", "Space", "pirate", "pirate_ship", 82f, 92f, cx = 310f, motion = "seesaw", spd = 2.2f, amp = 0.30f, windBase = -0.034f),
        HandcraftedSpec("Viking Longship", "Space", "arctic", "viking_ship", 80f, 86f, cx = 318f, mat = "ice", motion = "slide", spd = 2.1f, amp = 50f),
        HandcraftedSpec("Steam Locomotive", "Space", "mountain", "steam_train", 84f, 74f, cx = 304f, motion = "slide", spd = 2.35f, amp = 56f, updraft = UpdraftDef(264f, 80f, -0.068f)),
        HandcraftedSpec("Heavy Ship Anchor", "Meta", "harbor", "anchor", 56f, 126f, cx = 322f, grav = 1.42f, motion = "pendulum", spd = 2.0f, amp = 0.36f),
        HandcraftedSpec("Fire Dragon", "Animals", "volcano", "animal_dragon", 90f, 88f, cx = 314f, updraft = UpdraftDef(274f, 82f, -0.072f), windBase = -0.034f),
        HandcraftedSpec("Sunken Treasure", "Meta", "pirate", "treasure_chest", 68f, 76f, cx = 320f, mat = "ice", bh = BlackHoleDef(254f, 496f, 0.14f)),
        HandcraftedSpec("Compass Rose", "Meta", "pirate", "compass_rose", 64f, 64f, cx = 312f, elevY = 474f, motion = "spin", spd = 1.55f, windBase = -0.032f),
        HandcraftedSpec("King Cobra", "Animals", "desert", "animal_cobra", 64f, 118f, cx = 324f, motion = "seesaw", spd = 2.25f, amp = 0.30f, windBase = -0.036f),
        // LEVEL 200: THE IMPOSSIBLE NEEDLE — iconic razor challenge, tuned down slightly so wind is fair & beatable!
        HandcraftedSpec("The Impossible Needle", "Meta", "olympus", "needle_boss", 24f, 114f, cx = 342f, elevY = 442f, mat = "ice", grav = 0.54f, motion = "pendulum", spd = 1.95f, amp = 0.34f, tilt = 0.08f, windBase = -0.026f, bh = BlackHoleDef(238f, 456f, 0.11f)),

        // ==================== TIER 11 (201-220): WILDERNESS & CULINARY LAB ====================
        HandcraftedSpec("Arctic Walrus", "Animals", "arctic", "animal_walrus", 88f, 78f, cx = 312f, mat = "ice", motion = "slide", spd = 1.85f, amp = 44f),
        HandcraftedSpec("Emperor Penguin", "Animals", "arctic", "animal_penguin", 66f, 102f, cx = 324f, mat = "ice", motion = "tilt", tilt = 0.18f),
        HandcraftedSpec("Pink Flamingo", "Animals", "tropical", "animal_flamingo", 62f, 122f, cx = 310f, windBase = -0.032f),
        HandcraftedSpec("Midnight Owl", "Animals", "forest", "animal_owl", 66f, 94f, cx = 316f, elevY = 470f, motion = "elev", spd = 1.9f, amp = 38f),
        HandcraftedSpec("Clever Fox", "Animals", "forest", "animal_fox", 82f, 76f, cx = 308f, motion = "slide", spd = 2.15f, amp = 52f),
        HandcraftedSpec("Waffle Iron", "Foods", "diner", "waffle_iron", 74f, 66f, cx = 320f, mat = "bouncy", motion = "seesaw", spd = 2.0f, amp = 0.24f),
        HandcraftedSpec("Smoothie Blender", "Foods", "cafe", "blender", 56f, 124f, cx = 312f, mat = "glass", motion = "elev", spd = 1.95f, amp = 34f),
        HandcraftedSpec("Stand Mixer", "Foods", "bakery", "stand_mixer", 76f, 94f, cx = 324f, motion = "slide", spd = 1.9f, amp = 44f),
        HandcraftedSpec("Retro Microwave", "Foods", "diner", "microwave", 78f, 66f, cx = 310f, elevY = 508f, motion = "tilt", tilt = -0.18f),
        HandcraftedSpec("Mint Fridge", "Foods", "diner", "vintage_fridge", 58f, 146f, cx = 328f, mat = "ice"),
        HandcraftedSpec("Brick Pizza Oven", "Foods", "diner", "pizza_oven", 82f, 96f, cx = 306f, updraft = UpdraftDef(265f, 82f, -0.070f)),
        HandcraftedSpec("Royal Cake Stand", "Foods", "bakery", "cake_stand", 66f, 108f, cx = 318f, mat = "glass", motion = "seesaw", spd = 2.05f, amp = 0.26f),
        HandcraftedSpec("Candy Jar", "Foods", "candy", "candy_jar", 58f, 108f, cx = 312f, mat = "glass", motion = "pendulum", spd = 1.85f, amp = 0.34f),
        HandcraftedSpec("Lollipop Tree", "Foods", "candy", "lollipop_tree", 56f, 126f, cx = 326f, mat = "bouncy", windBase = -0.030f),
        HandcraftedSpec("Gingerbread Castle", "Foods", "bakery", "gingerbread_castle", 78f, 118f, cx = 304f, motion = "slide", spd = 1.95f, amp = 46f),
        HandcraftedSpec("Dark Chocolate Bar", "Foods", "candy", "chocolate_bar", 48f, 132f, cx = 322f, motion = "tilt", tilt = 0.20f),
        HandcraftedSpec("Pretzel Cart", "Foods", "carnival", "pretzel_cart", 76f, 84f, cx = 310f, motion = "slide", spd = 2.2f, amp = 52f),
        HandcraftedSpec("Spice Rack", "Foods", "cafe", "spice_rack", 68f, 108f, cx = 316f, mat = "glass", windBase = -0.032f),
        HandcraftedSpec("Pepper Mill", "Foods", "diner", "pepper_mill", 44f, 134f, cx = 328f, motion = "seesaw", spd = 2.1f, amp = 0.28f),
        HandcraftedSpec("Whistling Kettle", "Foods", "cafe", "tea_kettle", 68f, 86f, cx = 308f, updraft = UpdraftDef(274f, 70f, -0.076f)),

        // ==================== TIER 12 (221-240): SYMPHONY, CARNIVAL & VOYAGERS ====================
        HandcraftedSpec("Concert Cello", "Art", "concert", "cello", 50f, 136f, cx = 318f, motion = "seesaw", spd = 2.15f, amp = 0.26f),
        HandcraftedSpec("Country Banjo", "Art", "farm", "banjo", 50f, 128f, cx = 306f, mat = "bouncy", motion = "pendulum", spd = 1.9f, amp = 0.36f),
        HandcraftedSpec("French Horn", "Art", "concert", "french_horn", 68f, 76f, cx = 320f, elevY = 488f, motion = "elev", spd = 2.05f, amp = 36f),
        HandcraftedSpec("Marching Tuba", "Art", "stadium", "tuba", 64f, 116f, cx = 312f, grav = 1.35f, windBase = -0.030f),
        HandcraftedSpec("Bongo Drums", "Art", "tropical", "bongo_drums", 74f, 82f, cx = 304f, mat = "bouncy", motion = "slide", spd = 2.1f, amp = 48f),
        HandcraftedSpec("Electric Keyboard", "Art", "cyber", "electric_keyboard", 82f, 52f, cx = 312f, elevY = 496f, motion = "slide", spd = 2.3f, amp = 56f),
        HandcraftedSpec("Speaker Stack", "Art", "concert", "speaker_stack", 56f, 136f, cx = 324f, mat = "bouncy"),
        HandcraftedSpec("Studio Mic", "Art", "concert", "studio_mic", 46f, 128f, cx = 314f, motion = "pendulum", spd = 2.0f, amp = 0.36f),
        HandcraftedSpec("Pro Headphones", "Art", "cyber", "headphones", 70f, 92f, cx = 308f, elevY = 492f, motion = "tilt", tilt = -0.20f),
        HandcraftedSpec("DJ Mixer Deck", "Art", "cyber", "mixer_deck", 78f, 44f, cx = 314f, elevY = 506f, motion = "seesaw", spd = 2.25f, amp = 0.28f),
        HandcraftedSpec("Carousel Pavilion", "Art", "carnival", "carousel_pavilion", 76f, 108f, cx = 310f, motion = "spin", spd = 1.35f),
        HandcraftedSpec("Popcorn Cart", "Foods", "carnival", "popcorn_cart", 74f, 82f, cx = 306f, motion = "slide", spd = 2.25f, amp = 54f),
        HandcraftedSpec("Claw Machine", "Art", "arcade", "claw_machine", 60f, 132f, cx = 322f, mat = "glass"),
        HandcraftedSpec("Pinball Table", "Art", "arcade", "pinball_table", 82f, 70f, cx = 312f, mat = "bouncy", motion = "tilt", tilt = 0.20f),
        HandcraftedSpec("Brass Telescope", "Space", "library", "telescope", 72f, 88f, cx = 318f, motion = "seesaw", spd = 2.1f, amp = 0.30f),
        HandcraftedSpec("Sub Periscope", "Space", "aquarium", "periscope", 40f, 146f, cx = 324f, motion = "elev", spd = 2.1f, amp = 36f),
        HandcraftedSpec("Ocean Cruise Liner", "Space", "ocean", "cruise_liner", 84f, 80f, cx = 308f, motion = "slide", spd = 2.15f, amp = 52f, windBase = -0.032f),
        HandcraftedSpec("Harbor Tugboat", "Space", "harbor", "tugboat", 74f, 78f, cx = 314f, motion = "seesaw", spd = 2.25f, amp = 0.30f),
        HandcraftedSpec("Ice Cream Truck", "Foods", "carnival", "ice_cream_truck", 78f, 76f, cx = 304f, motion = "slide", spd = 2.35f, amp = 56f),
        HandcraftedSpec("Fire Engine", "Space", "london", "fire_truck", 80f, 74f, cx = 312f, motion = "slide", spd = 2.4f, amp = 58f),

        // ==================== TIER 13 (241-260): SKY, TECH & ARENA ====================
        HandcraftedSpec("Vintage Biplane", "Space", "mountain", "vintage_biplane", 76f, 58f, cx = 312f, elevY = 468f, motion = "slide", spd = 2.35f, amp = 58f, windBase = -0.034f),
        HandcraftedSpec("Sky Zeppelin", "Space", "paris", "zeppelin", 78f, 64f, cx = 308f, elevY = 456f, grav = 0.62f, motion = "elev", spd = 1.95f, amp = 38f, windBase = -0.034f),
        HandcraftedSpec("Alpine Cable Car", "Space", "mountain", "cable_car", 64f, 72f, cx = 312f, elevY = 462f, motion = "pendulum", spd = 2.05f, amp = 0.38f),
        HandcraftedSpec("Pocket Gameboy", "Meta", "arcade", "gameboy", 54f, 118f, cx = 322f, motion = "elev", spd = 2.15f, amp = 34f),
        HandcraftedSpec("CRT Monitor", "Meta", "desktop", "crt_monitor", 68f, 86f, cx = 310f, mat = "glass", motion = "tilt", tilt = -0.20f),
        HandcraftedSpec("VR Headset", "Meta", "cyber", "vr_headset", 72f, 56f, cx = 316f, elevY = 492f, grav = 0.56f, motion = "slide", spd = 2.25f, amp = 54f),
        HandcraftedSpec("Server Rack", "Meta", "cyber", "server_rack", 46f, 150f, cx = 326f, windBase = -0.034f),
        HandcraftedSpec("Wi-Fi Router", "Meta", "desktop", "wifi_router", 72f, 58f, cx = 312f, elevY = 502f, motion = "seesaw", spd = 2.25f, amp = 0.30f),
        HandcraftedSpec("Smartwatch", "Meta", "cyber", "smartwatch", 50f, 108f, cx = 320f, mat = "glass", motion = "pendulum", spd = 2.1f, amp = 0.38f),
        HandcraftedSpec("Cyber Tower", "Meta", "cyber", "cyber_tower", 44f, 158f, cx = 328f, mat = "ice", windBase = -0.036f),
        HandcraftedSpec("Holo Cube", "Meta", "cyber", "holo_cube", 56f, 56f, cx = 314f, elevY = 472f, grav = 0.48f, motion = "orbit", spd = 1.45f, amp = 56f),
        HandcraftedSpec("Retro Toy Robot", "Art", "arcade", "toy_robot", 56f, 122f, cx = 318f, motion = "slide", spd = 2.2f, amp = 50f),
        HandcraftedSpec("Jack-in-the-Box", "Art", "carnival", "jack_in_box", 62f, 86f, cx = 312f, mat = "bouncy", motion = "elev", spd = 2.2f, amp = 36f),
        HandcraftedSpec("Brick Castle", "Art", "carnival", "lego_castle", 72f, 108f, cx = 324f, motion = "tilt", tilt = 0.18f),
        HandcraftedSpec("Lucky Dice Tower", "Meta", "arcade", "dice_tower", 46f, 134f, cx = 316f, mat = "bouncy", motion = "seesaw", spd = 2.2f, amp = 0.28f),
        HandcraftedSpec("Domino Arch", "Meta", "library", "domino_arch", 76f, 114f, cx = 312f, windBase = -0.036f),
        HandcraftedSpec("Stone Chess Rook", "Art", "medieval", "chess_rook", 46f, 136f, cx = 326f, grav = 1.38f),
        HandcraftedSpec("Royal Chess Bishop", "Art", "medieval", "chess_bishop", 44f, 140f, cx = 318f, mat = "glass", motion = "slide", spd = 2.15f, amp = 48f),
        HandcraftedSpec("Champion Trophy", "Art", "stadium", "trophy_cup", 52f, 126f, cx = 324f, mat = "glass", motion = "pendulum", spd = 2.05f, amp = 0.38f),
        HandcraftedSpec("Basketball Hoop", "Art", "stadium", "basketball_hoop", 56f, 140f, cx = 316f, mat = "bouncy", windBase = -0.034f),

        // ==================== TIER 14 (261-280): ELEMENTS, MAGIC & MYTH ====================
        HandcraftedSpec("Skateboard Ramp", "Art", "stadium", "skateboard_ramp", 76f, 64f, cx = 312f, motion = "seesaw", spd = 2.35f, amp = 0.32f),
        HandcraftedSpec("Surfboard Fin", "Space", "reef", "surfboard_fin", 48f, 126f, cx = 320f, mat = "ice", motion = "slide", spd = 2.3f, amp = 54f),
        HandcraftedSpec("Ski Gondola", "Space", "arctic", "ski_gondola", 58f, 72f, cx = 312f, elevY = 460f, mat = "ice", motion = "pendulum", spd = 2.15f, amp = 0.40f),
        HandcraftedSpec("Garden Sundial", "Space", "library", "sundial", 62f, 108f, cx = 322f, motion = "tilt", tilt = -0.22f),
        HandcraftedSpec("Kokeshi Doll", "Art", "zen", "kokeshi_doll", 48f, 128f, cx = 316f, mat = "glass", motion = "seesaw", spd = 2.25f, amp = 0.30f),
        HandcraftedSpec("Forest Treehouse", "Space", "forest", "treehouse", 68f, 122f, cx = 314f, windBase = -0.036f),
        HandcraftedSpec("Mushroom Cottage", "Art", "forest", "mushroom_house", 66f, 96f, cx = 324f, mat = "bouncy", motion = "elev", spd = 2.15f, amp = 34f),
        HandcraftedSpec("Golden Beehive", "Space", "farm", "beehive", 58f, 96f, cx = 314f, elevY = 474f, motion = "pendulum", spd = 2.15f, amp = 0.38f),
        HandcraftedSpec("Sky Birdhouse", "Art", "forest", "birdhouse", 54f, 114f, cx = 322f, elevY = 468f, windBase = -0.038f),
        HandcraftedSpec("Glass Greenhouse", "Space", "forest", "greenhouse", 72f, 98f, cx = 312f, mat = "glass", motion = "slide", spd = 2.25f, amp = 52f),
        HandcraftedSpec("Plaza Fountain", "Space", "paris", "fountain_plaza", 64f, 110f, cx = 318f, updraft = UpdraftDef(284f, 68f, -0.074f)),
        HandcraftedSpec("Clockwork Bridge", "Space", "london", "clock_bridge", 80f, 112f, cx = 314f, motion = "seesaw", spd = 2.3f, amp = 0.30f),
        HandcraftedSpec("Frozen Ice Castle", "Space", "arctic", "ice_castle", 66f, 122f, cx = 324f, mat = "ice", windBase = -0.038f),
        HandcraftedSpec("Glacier Arch", "Space", "arctic", "glacier_arch", 72f, 114f, cx = 316f, mat = "ice", motion = "slide", spd = 2.2f, amp = 50f),
        HandcraftedSpec("Crystal Cavern", "Space", "arctic", "crystal_cave", 54f, 122f, cx = 320f, mat = "ice", motion = "tilt", tilt = 0.22f),
        HandcraftedSpec("Aurora Archway", "Space", "arctic", "aurora_arch", 68f, 116f, cx = 312f, grav = 0.56f, windBase = -0.036f),
        HandcraftedSpec("Arctic Sled", "Space", "arctic", "arctic_sled", 74f, 58f, cx = 314f, mat = "ice", motion = "slide", spd = 2.45f, amp = 58f),
        HandcraftedSpec("Thermal Geyser", "Space", "volcano", "geyser_spire", 44f, 138f, cx = 320f, updraft = UpdraftDef(292f, 56f, -0.082f)),
        HandcraftedSpec("Lava Bridge", "Space", "volcano", "lava_bridge", 72f, 108f, cx = 314f, motion = "seesaw", spd = 2.35f, amp = 0.32f, windBase = -0.036f),
        HandcraftedSpec("Obsidian Throne", "Meta", "volcano", "obsidian_throne", 62f, 122f, cx = 326f, grav = 1.44f, windBase = -0.036f),

        // ==================== TIER 15 (281-300): COSMIC & OLYMPUS GRAND FINALE ====================
        HandcraftedSpec("Magma Anvil", "Meta", "volcano", "magma_anvil", 58f, 104f, cx = 322f, grav = 1.48f, motion = "pendulum", spd = 2.15f, amp = 0.38f),
        HandcraftedSpec("Phoenix Perch", "Art", "volcano", "phoenix_perch", 50f, 126f, cx = 318f, updraft = UpdraftDef(288f, 60f, -0.080f), windBase = -0.038f),
        HandcraftedSpec("Wizard's Hat", "Art", "haunted", "wizard_hat", 56f, 122f, cx = 316f, grav = 0.54f, motion = "elev", spd = 2.15f, amp = 38f),
        HandcraftedSpec("Mystic Crystal Ball", "Art", "haunted", "crystal_ball", 56f, 92f, cx = 320f, mat = "glass", bh = BlackHoleDef(258f, 488f, 0.14f)),
        HandcraftedSpec("Ancient Spellbook", "Art", "haunted", "spellbook", 62f, 76f, cx = 314f, elevY = 476f, grav = 0.52f, motion = "seesaw", spd = 2.35f, amp = 0.32f),
        HandcraftedSpec("Genie's Lamp", "Art", "desert", "genie_lamp", 64f, 68f, cx = 316f, elevY = 482f, grav = 0.50f, windBase = -0.036f, updraft = UpdraftDef(284f, 64f, -0.068f)),
        HandcraftedSpec("Witch Cauldron", "Art", "haunted", "witch_cauldron", 62f, 88f, cx = 322f, mat = "bouncy", bh = BlackHoleDef(262f, 512f, -0.13f)),
        HandcraftedSpec("Knight's Shield", "Art", "medieval", "knight_shield", 52f, 114f, cx = 320f, mat = "glass", motion = "pendulum", spd = 2.2f, amp = 0.38f),
        HandcraftedSpec("Castle Drawbridge", "Space", "medieval", "castle_drawbridge", 68f, 112f, cx = 314f, motion = "seesaw", spd = 2.4f, amp = 0.34f),
        HandcraftedSpec("Royal Crown Jewel", "Meta", "olympus", "crown_jewel", 46f, 108f, cx = 326f, mat = "ice", motion = "slide", spd = 2.35f, amp = 56f),
        HandcraftedSpec("Enchanted Mirror", "Art", "haunted", "enchanted_mirror", 46f, 134f, cx = 322f, mat = "glass", motion = "tilt", tilt = 0.24f, windBase = -0.036f),
        HandcraftedSpec("Alchemist Potion", "Meta", "lab", "potion_tower", 48f, 122f, cx = 318f, mat = "glass", motion = "elev", spd = 2.25f, amp = 38f, bh = BlackHoleDef(256f, 490f, 0.14f)),
        HandcraftedSpec("Orbital Station", "Space", "space", "space_station", 62f, 54f, cx = 312f, elevY = 468f, grav = 0.46f, motion = "orbit", spd = 1.55f, amp = 56f),
        HandcraftedSpec("Lunar Lander", "Space", "space", "lunar_lander", 58f, 104f, cx = 324f, grav = 0.44f, motion = "elev", spd = 2.25f, amp = 40f, windBase = -0.034f),
        HandcraftedSpec("Solar Sail", "Space", "nebula", "solar_sail", 46f, 126f, cx = 320f, grav = 0.46f, mat = "ice", windBase = -0.040f),
        HandcraftedSpec("Asteroid Arch", "Space", "space", "asteroid_arch", 62f, 106f, cx = 316f, grav = 0.45f, motion = "pendulum", spd = 2.2f, amp = 0.38f),
        HandcraftedSpec("Nebula Portal", "Space", "nebula", "nebula_gate", 60f, 114f, cx = 318f, grav = 0.44f, bh = BlackHoleDef(252f, 476f, 0.15f)),
        HandcraftedSpec("Pulsar Beacon", "Space", "nebula", "pulsar_beacon", 36f, 146f, cx = 328f, mat = "ice", grav = 0.48f, windBase = -0.036f),
        HandcraftedSpec("Ring World", "Space", "space", "ring_world", 58f, 58f, cx = 314f, elevY = 466f, grav = 0.46f, motion = "spin", spd = 1.65f, windBase = -0.034f),
        // Wait — let's check our remaining models: dyson_ring, star_forge, supernova_core, quantum_bridge, comet_spire, zeus_bolt, olympus_pillar, celestial_harp, infinity_crown!
        // Let's keep exactly 300 total by swapping out any excess or keeping exact 300 entries!
        HandcraftedSpec("The Infinity Crown", "Meta", "olympus", "infinity_crown", 32f, 118f, cx = 336f, elevY = 446f, mat = "ice", grav = 0.50f, motion = "pendulum", spd = 2.15f, amp = 0.36f, tilt = 0.10f, windBase = -0.030f, bh = BlackHoleDef(244f, 464f, 0.12f))
    )

    private fun buildHandcraftedLevel(spec: HandcraftedSpec, idx: Int): LevelDef {
        if (spec.sigIdx != null) {
            return buildSignatureLevel(spec.sigIdx, spec.bg)
        }

        val cx = spec.cx
        val w = spec.w
        val h = spec.h
        val topY = spec.elevY ?: (FLOOR_Y - h)
        val fMul = when (spec.mat) {
            "ice" -> 0.42f
            "glass" -> 0.56f
            else -> 0.94f
        }
        val bMul = if (spec.mat == "bouncy") 2.25f else 1.0f

        val localPolys = ModelColliders.buildLocalPolys(spec.m, w, h)
        val colliders = mutableListOf<ColliderDef>()

        when (spec.motion) {
            "static" -> {
                val cy = topY + h / 2f
                for (lp in localPolys) {
                    val worldPoly = lp.map { Vec2(cx + it.x, cy + it.y) }
                    colliders.add(staticCol(worldPoly, fMul, bMul))
                }
            }
            "tilt" -> {
                val cy = topY + h / 2f
                val ang = spec.tilt
                val cA = cos(ang)
                val sA = sin(ang)
                for (lp in localPolys) {
                    val worldPoly = lp.map { Vec2(cx + it.x * cA - it.y * sA, cy + it.x * sA + it.y * cA) }
                    colliders.add(staticCol(worldPoly, fMul, bMul))
                }
            }
            "slide" -> {
                val cy = topY + h / 2f
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, { t -> Transform2D(cx + sin(t * spec.spd) * spec.amp, cy, 0f) }, fMul, bMul))
                }
            }
            "elev" -> {
                val baseCy = topY + h / 2f
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, { t -> Transform2D(cx, baseCy + sin(t * spec.spd) * spec.amp, 0f) }, fMul, bMul))
                }
            }
            "seesaw" -> {
                val py = topY + h / 2f
                for (lp in localPolys) {
                    colliders.add(dynamicCol(lp, { t -> Transform2D(cx, py, sin(t * spec.spd) * spec.amp) }, fMul, bMul))
                }
            }
            "spin" -> {
                val py = topY + h / 2f
                val rSpd = spec.spd
                val spinPolys = ModelColliders.buildLocalPolys(spec.m, w * 2f, h)
                for (lp in spinPolys) {
                    colliders.add(dynamicCol(lp, { t -> Transform2D(cx, py, t * rSpd) }, fMul, bMul))
                    colliders.add(dynamicCol(lp, { t -> Transform2D(cx, py, t * rSpd + PI.toFloat() / 2f) }, fMul, bMul))
                }
            }
            "pendulum" -> {
                val pivotY = (topY - 120f).coerceAtLeast(220f)
                val arm = (topY + h / 2f) - pivotY
                for (lp in localPolys) {
                    colliders.add(
                        dynamicCol(lp, { t ->
                            val a = sin(t * spec.spd) * spec.amp
                            Transform2D(cx + sin(a) * arm, pivotY + cos(a) * arm, -a * 0.42f + spec.tilt)
                        }, fMul, bMul)
                    )
                }
            }
            "orbit" -> {
                val rad = spec.amp
                val py = topY + h / 2f
                for (i in 0 until 3) {
                    val phase = i * (PI.toFloat() * 2f / 3f)
                    for (lp in localPolys) {
                        colliders.add(
                            dynamicCol(lp, { t ->
                                val a = t * spec.spd + phase
                                Transform2D(cx + cos(a) * rad, py + sin(a) * rad, 0f)
                            }, fMul, bMul)
                        )
                    }
                }
            }
        }

        val windFn: ((Float) -> Float)? = spec.windBase?.let { wb ->
            { t -> wb + sin(t * 1.4f + idx * 0.35f) * abs(wb) * 0.25f }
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

    val LEVELS: List<LevelDef> = ALL_300_SPECS.mapIndexed { i, spec -> buildHandcraftedLevel(spec, i) }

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

    fun resolveModelKey(lvl: LevelDef): String = when (val vis = lvl.visual) {
        is LevelVisual.Signature -> "sig_${vis.index}"
        is LevelVisual.Handcrafted -> vis.model
        is LevelVisual.Custom -> "custom"
    }

    fun resolveInteractionLabel(lvl: LevelDef, toggled: Boolean): String = when (val vis = lvl.visual) {
        is LevelVisual.Handcrafted -> when {
            vis.model == "pause_btn" -> if (toggled) "▶ PLAYING!" else "⏸ PAUSED!"
            AnimalModels.isAnimal(vis.model) -> "CHOMP!"
            vis.model in setOf("grand_piano", "guitar", "drum_kit", "saxophone", "harp", "violin", "xylophone", "accordion", "trumpet", "synthesizer", "jukebox", "cello", "banjo", "french_horn", "tuba", "bongo_drums", "electric_keyboard") -> "♪ ♫"
            vis.model in setOf("camera", "polaroid") -> "SNAP!"
            vis.model in setOf("toaster", "microwave", "tea_kettle", "steam_train") -> "DING!"
            vis.model in setOf("big_ben", "cuckoo_clock", "grandfather_clock") -> "BONG!"
            else -> "✨"
        }
        else -> "✨"
    }

    fun resolveSurfaceSound(lvl: LevelDef): String {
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
                if (AnimalModels.isAnimal(vis.model)) return AnimalModels.soundFor(vis.model)
                if (ExtraModels.isExtra(vis.model)) return ExtraModels.soundFor(vis.model)
                return when (vis.model) {
                    "ramen", "coffee_mug", "teapot", "fondue", "espresso" -> "ceramic_wet"
                    "sushi_conveyor", "chocolate_fountain" -> "ceramic"
                    "the_scream", "torii_gate", "starry_night", "pagoda", "bento", "dim_sum",
                    "sushi_boat", "gingerbread", "knife_block", "jenga_tower",
                    "metronome", "water_tower", "bowling_pin" -> "wood"
                    "guitar" -> "guitar"
                    "drum_kit" -> "drums"
                    "saxophone" -> "sax"
                    "grand_piano" -> "piano"
                    "pause_btn" -> "pause_play"
                    "camera" -> "camera_shutter"
                    "sailboat" -> "wood_water"
                    "great_wave" -> "water"
                    "pyramid", "taj_mahal", "volcano", "lighthouse", "chess_queen", "chess_knight",
                    "stonehenge", "colosseum", "mayan_temple", "castle_turret", "obelisk" -> "stone"
                    "error_404", "bar_chart", "arcade", "qr_code", "retro_tv",
                    "cassette", "floppy_disk", "neon_sign", "dna_helix" -> "digital"
                    "donut_tower", "birthday_cake", "cheese_wheel", "wedding_cake", "macaron_spire",
                    "cotton_candy", "sundae" -> "food_soft"
                    "balloon_dog", "hot_air_balloon" -> "balloon"
                    "rubber_duck" -> "duck"
                    "big_ben" -> "bell"
                    "toaster" -> "toaster"
                    "soup_can", "trash_bin", "cocktail_shaker", "whisk_tower" -> "tin_can"
                    "anvil" -> "anvil"
                    "oscar_trophy", "crown", "final_boss", "knife_edge" -> "metal_heavy"
                    "battery", "mars_rover", "rocket", "melting_clock", "taco_truck", "golden_gate",
                    "empire_state", "burj_khalifa", "space_needle", "microscope", "tesla_coil",
                    "satellite_dish", "ferris_wheel", "sydney_opera" -> "metal_hollow"
                    "submarine" -> "sonar"
                    "boba_tea" -> "plastic_cup"
                    "credit_card", "rubik_cube" -> "plastic"
                    "keyboard_key" -> "keycap"
                    "clapperboard" -> "clapper"
                    "boombox" -> "boombox"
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
                    else -> lvl.material
                }
            }
            is LevelVisual.Custom -> return lvl.material
        }
    }
}
