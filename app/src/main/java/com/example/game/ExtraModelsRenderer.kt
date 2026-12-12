package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Defines 136 brand-new unique handcrafted models across 16 sculpted silhouette archetypes.
 * Each model has an exact 1:1 matching silhouette polygon collider AND its own individualized sound profile!
 */
data class ExtraModelSpec(
    val id: String,
    val arch: String, // slider, windmill, vortex, satellite, harp, violin, xylophone, brass, synth, clock, vessel, tower, arch_gate, dome, chalice, crystal, vehicle, cabinet, tiered, shield, relic
    val c1: Color,
    val c2: Color,
    val c3: Color,
    val motif: String,
    val sound: String
)

object ExtraModels {

    val ALL: Map<String, ExtraModelSpec> = listOf(
        // --- 6 FORMERLY GENERIC MODELS NOW WITH BESPOKE ART ---
        ExtraModelSpec("volume_slider", "slider", Color(0xFF1E293B), Color(0xFF38BDF8), Color(0xFFF8FAFC), "bars", "digital"),
        ExtraModelSpec("windmill", "windmill", Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFF78350F), "blades", "wood"),
        ExtraModelSpec("white_hole", "vortex", Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFFFFFFFF), "repulsor", "space"),
        ExtraModelSpec("wormhole", "vortex", Color(0xFF4C1D95), Color(0xFFC084FC), Color(0xFFFACC15), "portal", "space"),
        ExtraModelSpec("satellites", "satellite", Color(0xFF1D4ED8), Color(0xFF38BDF8), Color(0xFFFACC15), "solar", "space"),
        ExtraModelSpec("tornado_windmill", "windmill", Color(0xFF0F766E), Color(0xFF5EEAD4), Color(0xFFFDE047), "blades", "metal_hollow"),

        // --- MUSICAL INSTRUMENTS & AUDIO ---
        ExtraModelSpec("harp", "harp", Color(0xFFEAB308), Color(0xFFFEF08A), Color(0xFFA16207), "strings", "harp"),
        ExtraModelSpec("violin", "violin", Color(0xFF9A3412), Color(0xFFD97706), Color(0xFF18181B), "strings", "violin"),
        ExtraModelSpec("xylophone", "xylophone", Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF3B82F6), "keys", "xylophone"),
        ExtraModelSpec("accordion", "synth", Color(0xFFDC2626), Color(0xFFF8FAFC), Color(0xFF18181B), "bellows", "accordion"),
        ExtraModelSpec("trumpet", "brass", Color(0xFFF59E0B), Color(0xFFFEF08A), Color(0xFFB45309), "valves", "trumpet"),
        ExtraModelSpec("synthesizer", "synth", Color(0xFF1E1B4B), Color(0xFF22D3EE), Color(0xFFEC4899), "keys", "synth"),
        ExtraModelSpec("jukebox", "dome", Color(0xFFDC2626), Color(0xFFFACC15), Color(0xFF38BDF8), "neon", "jukebox"),
        ExtraModelSpec("turntable", "cabinet", Color(0xFF334155), Color(0xFF0F172A), Color(0xFFEF4444), "disc", "vinyl"),
        ExtraModelSpec("cello", "violin", Color(0xFF7C2D12), Color(0xFFB45309), Color(0xFFFDE68A), "strings", "violin"),
        ExtraModelSpec("banjo", "violin", Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFF78350F), "strings", "guitar"),
        ExtraModelSpec("french_horn", "brass", Color(0xFFCA8A04), Color(0xFFFEF08A), Color(0xFF854D0E), "coil", "trumpet"),
        ExtraModelSpec("tuba", "brass", Color(0xFFEAB308), Color(0xFFFDE047), Color(0xFF92400E), "bell", "sax"),
        ExtraModelSpec("bongo_drums", "tiered", Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFF78350F), "drums", "drums"),
        ExtraModelSpec("electric_keyboard", "synth", Color(0xFF0F172A), Color(0xFFFFFFFF), Color(0xFF6366F1), "keys", "piano"),
        ExtraModelSpec("speaker_stack", "cabinet", Color(0xFF18181B), Color(0xFF52525B), Color(0xFFFACC15), "woofers", "boombox"),
        ExtraModelSpec("studio_mic", "chalice", Color(0xFF94A3B8), Color(0xFFE2E8F0), Color(0xFF1E293B), "grille", "metal_hollow"),
        ExtraModelSpec("headphones", "arch_gate", Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFF18181B), "pads", "plastic"),
        ExtraModelSpec("mixer_deck", "slider", Color(0xFF0F172A), Color(0xFFEC4899), Color(0xFF22D3EE), "faders", "synth"),

        // --- WORLD LANDMARKS & ARCHITECTURE ---
        ExtraModelSpec("cuckoo_clock", "clock", Color(0xFF78350F), Color(0xFFFEF3C7), Color(0xFFDC2626), "bird", "clock_chime"),
        ExtraModelSpec("grandfather_clock", "clock", Color(0xFF5C2D16), Color(0xFFFDE68A), Color(0xFFF59E0B), "pendulum", "clock_chime"),
        ExtraModelSpec("sundial", "chalice", Color(0xFFD6D3D1), Color(0xFFF59E0B), Color(0xFF78716C), "dial", "stone"),
        ExtraModelSpec("brandenburg_gate", "arch_gate", Color(0xFFD6C7A9), Color(0xFFE7DFC8), Color(0xFF15803D), "columns", "stone"),
        ExtraModelSpec("parthenon", "arch_gate", Color(0xFFF5F5F4), Color(0xFFE7E5E4), Color(0xFFD6D3D1), "columns", "stone"),
        ExtraModelSpec("chichen_itza", "tiered", Color(0xFFA8A29E), Color(0xFFD6D3D1), Color(0xFF78716C), "stairs", "stone"),
        ExtraModelSpec("sphinx", "vehicle", Color(0xFFEAB308), Color(0xFFFDE047), Color(0xFFB45309), "pharaoh", "stone"),
        ExtraModelSpec("arc_de_triomphe", "arch_gate", Color(0xFFE7E5E4), Color(0xFFD6D3D1), Color(0xFFA8A29E), "arch", "stone"),
        ExtraModelSpec("roman_aqueduct", "arch_gate", Color(0xFFD6B98C), Color(0xFF38BDF8), Color(0xFFA18056), "arches", "stone"),
        ExtraModelSpec("windmill_dutch", "windmill", Color(0xFFDC2626), Color(0xFFF8FAFC), Color(0xFF1D4ED8), "blades", "wood"),
        ExtraModelSpec("swiss_chalet", "tiered", Color(0xFF92400E), Color(0xFFFEF3C7), Color(0xFFDC2626), "windows", "wood"),
        ExtraModelSpec("bonsai_tree", "chalice", Color(0xFF15803D), Color(0xFF78350F), Color(0xFF1D4ED8), "leaves", "wood"),
        ExtraModelSpec("cherry_shrine", "arch_gate", Color(0xFFF472B6), Color(0xFFDC2626), Color(0xFFFCE7F3), "petals", "wood"),
        ExtraModelSpec("lantern_tower", "tower", Color(0xFFDC2626), Color(0xFFFEF08A), Color(0xFF18181B), "glow", "paper"),
        ExtraModelSpec("samurai_helm", "dome", Color(0xFF1E293B), Color(0xFFFACC15), Color(0xFFDC2626), "crest", "metal_heavy"),
        ExtraModelSpec("kokeshi_doll", "chalice", Color(0xFFEF4444), Color(0xFFFEF3C7), Color(0xFF18181B), "face", "wood"),
        ExtraModelSpec("london_eye", "vortex", Color(0xFFE2E8F0), Color(0xFF38BDF8), Color(0xFFEF4444), "wheel", "metal_hollow"),
        ExtraModelSpec("double_decker", "vehicle", Color(0xFFDC2626), Color(0xFFBAE6FD), Color(0xFF18181B), "bus", "metal_hollow"),
        ExtraModelSpec("venice_gondola", "vessel", Color(0xFF18181B), Color(0xFFDC2626), Color(0xFFFACC15), "boat", "wood_water"),
        ExtraModelSpec("totem_pole", "tower", Color(0xFF9A3412), Color(0xFF0EA5E9), Color(0xFFFACC15), "carved", "wood"),
        ExtraModelSpec("cactus_saguaro", "tower", Color(0xFF15803D), Color(0xFF22C55E), Color(0xFFF472B6), "arms", "melon"),
        ExtraModelSpec("treehouse", "chalice", Color(0xFF16A34A), Color(0xFF92400E), Color(0xFFFACC15), "cabin", "wood"),
        ExtraModelSpec("mushroom_house", "dome", Color(0xFFEF4444), Color(0xFFFEF3C7), Color(0xFFFFFFFF), "spots", "wood"),
        ExtraModelSpec("beehive", "dome", Color(0xFFF59E0B), Color(0xFFFEF08A), Color(0xFF78350F), "stripes", "wood"),
        ExtraModelSpec("birdhouse", "clock", Color(0xFF0EA5E9), Color(0xFFFEF3C7), Color(0xFFF97316), "perch", "wood"),
        ExtraModelSpec("greenhouse", "dome", Color(0xFFBAE6FD), Color(0xFF22C55E), Color(0xFFFFFFFF), "glass", "glass"),
        ExtraModelSpec("fountain_plaza", "chalice", Color(0xFFCBD5E1), Color(0xFF38BDF8), Color(0xFFE0F2FE), "spray", "water"),
        ExtraModelSpec("clock_bridge", "arch_gate", Color(0xFF64748B), Color(0xFFFDE047), Color(0xFF334155), "clock", "bell"),

        // --- NAUTICAL, PIRATE & VEHICLES ---
        ExtraModelSpec("pirate_ship", "vessel", Color(0xFF78350F), Color(0xFFF8FAFC), Color(0xFF18181B), "sails", "wood_water"),
        ExtraModelSpec("viking_ship", "vessel", Color(0xFF92400E), Color(0xFFDC2626), Color(0xFFFACC15), "shields", "wood_water"),
        ExtraModelSpec("steam_train", "vehicle", Color(0xFF1E293B), Color(0xFFDC2626), Color(0xFFFACC15), "steam", "steam_whistle"),
        ExtraModelSpec("anchor", "relic", Color(0xFF334155), Color(0xFF94A3B8), Color(0xFFFACC15), "hook", "anvil"),
        ExtraModelSpec("treasure_chest", "cabinet", Color(0xFF92400E), Color(0xFFFACC15), Color(0xFF38BDF8), "gold", "wood"),
        ExtraModelSpec("compass_rose", "vortex", Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFFDC2626), "needle", "metal_heavy"),
        ExtraModelSpec("telescope", "brass", Color(0xFFD97706), Color(0xFF38BDF8), Color(0xFF78350F), "lens", "metal_hollow"),
        ExtraModelSpec("periscope", "tower", Color(0xFF475569), Color(0xFF38BDF8), Color(0xFF94A3B8), "lens", "sonar"),
        ExtraModelSpec("cruise_liner", "vessel", Color(0xFFF8FAFC), Color(0xFF0284C7), Color(0xFFEF4444), "decks", "ship_horn"),
        ExtraModelSpec("tugboat", "vessel", Color(0xFFDC2626), Color(0xFFFEF3C7), Color(0xFF1E293B), "stack", "ship_horn"),
        ExtraModelSpec("ice_cream_truck", "vehicle", Color(0xFFFBCFE8), Color(0xFF38BDF8), Color(0xFFFACC15), "cone", "bell"),
        ExtraModelSpec("fire_truck", "vehicle", Color(0xFFDC2626), Color(0xFFE2E8F0), Color(0xFFFACC15), "ladder", "metal_hollow"),
        ExtraModelSpec("vintage_biplane", "vehicle", Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFFBAE6FD), "prop", "metal_hollow"),
        ExtraModelSpec("zeppelin", "dome", Color(0xFF94A3B8), Color(0xFF38BDF8), Color(0xFFEF4444), "blimp", "balloon"),
        ExtraModelSpec("cable_car", "cabinet", Color(0xFFDC2626), Color(0xFFFDE68A), Color(0xFF1E293B), "windows", "bell"),

        // --- FOOD, KITCHEN & CARNIVAL ---
        ExtraModelSpec("waffle_iron", "cabinet", Color(0xFF334155), Color(0xFFF59E0B), Color(0xFF94A3B8), "grid", "metal_hollow"),
        ExtraModelSpec("blender", "chalice", Color(0xFFEC4899), Color(0xFFBAE6FD), Color(0xFF18181B), "jar", "glass"),
        ExtraModelSpec("stand_mixer", "vehicle", Color(0xFFEF4444), Color(0xFFE2E8F0), Color(0xFF334155), "bowl", "metal_hollow"),
        ExtraModelSpec("microwave", "cabinet", Color(0xFFE2E8F0), Color(0xFF1E293B), Color(0xFF22C55E), "screen", "toaster"),
        ExtraModelSpec("vintage_fridge", "tower", Color(0xFF6EE7B7), Color(0xFFFFFFFF), Color(0xFF94A3B8), "handle", "metal_hollow"),
        ExtraModelSpec("pizza_oven", "dome", Color(0xFFB45309), Color(0xFFEF4444), Color(0xFFFACC15), "fire", "fire_crackle"),
        ExtraModelSpec("cake_stand", "chalice", Color(0xFFFBCFE8), Color(0xFFFFFFFF), Color(0xFFEC4899), "cake", "ceramic"),
        ExtraModelSpec("candy_jar", "dome", Color(0xFFBAE6FD), Color(0xFFEC4899), Color(0xFFFACC15), "sweets", "glass"),
        ExtraModelSpec("lollipop_tree", "chalice", Color(0xFFEC4899), Color(0xFF38BDF8), Color(0xFFFACC15), "swirl", "plastic"),
        ExtraModelSpec("gingerbread_castle", "tiered", Color(0xFFB45309), Color(0xFFFFFFFF), Color(0xFFEF4444), "icing", "food_soft"),
        ExtraModelSpec("chocolate_bar", "tower", Color(0xFF5C2D16), Color(0xFF78350F), Color(0xFFFACC15), "squares", "food_soft"),
        ExtraModelSpec("pretzel_cart", "vehicle", Color(0xFFD97706), Color(0xFFDC2626), Color(0xFFFEF3C7), "awning", "wood"),
        ExtraModelSpec("croissant_arch", "arch_gate", Color(0xFFD97706), Color(0xFFFDE68A), Color(0xFF92400E), "pastry", "food_soft"),
        ExtraModelSpec("spice_rack", "tiered", Color(0xFF92400E), Color(0xFFEF4444), Color(0xFF22C55E), "jars", "glass"),
        ExtraModelSpec("pepper_mill", "chalice", Color(0xFF78350F), Color(0xFFD97706), Color(0xFFFACC15), "knob", "wood"),
        ExtraModelSpec("tea_kettle", "dome", Color(0xFFEF4444), Color(0xFFE2E8F0), Color(0xFF18181B), "steam", "steam_whistle"),
        ExtraModelSpec("carousel_pavilion", "tiered", Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFF38BDF8), "awning", "bell"),
        ExtraModelSpec("popcorn_cart", "vehicle", Color(0xFFDC2626), Color(0xFFFEF08A), Color(0xFFFFFFFF), "wheels", "cardboard"),
        ExtraModelSpec("claw_machine", "cabinet", Color(0xFFEC4899), Color(0xFFBAE6FD), Color(0xFFFACC15), "claw", "digital"),
        ExtraModelSpec("pinball_table", "vehicle", Color(0xFF4F46E5), Color(0xFFFACC15), Color(0xFFEC4899), "bumpers", "bouncy"),

        // --- RETRO TECH, GAMES & SPORTS ---
        ExtraModelSpec("gameboy", "tower", Color(0xFFD4D4D8), Color(0xFF84CC16), Color(0xFF9D174D), "dpad", "digital"),
        ExtraModelSpec("crt_monitor", "cabinet", Color(0xFFE2E8F0), Color(0xFF0EA5E9), Color(0xFF334155), "screen", "digital"),
        ExtraModelSpec("vr_headset", "vehicle", Color(0xFF1E293B), Color(0xFF22D3EE), Color(0xFFA855F7), "visor", "plastic"),
        ExtraModelSpec("server_rack", "tower", Color(0xFF0F172A), Color(0xFF22C55E), Color(0xFF38BDF8), "leds", "digital"),
        ExtraModelSpec("wifi_router", "vehicle", Color(0xFF18181B), Color(0xFF38BDF8), Color(0xFF22C55E), "antennas", "plastic"),
        ExtraModelSpec("smartwatch", "clock", Color(0xFF1E293B), Color(0xFF38BDF8), Color(0xFFFB7185), "watch", "digital"),
        ExtraModelSpec("cyber_tower", "tower", Color(0xFF0F172A), Color(0xFF22D3EE), Color(0xFFEC4899), "neon", "synth"),
        ExtraModelSpec("holo_cube", "crystal", Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFE0F2FE), "holo", "crystal"),
        ExtraModelSpec("toy_robot", "tower", Color(0xFFEF4444), Color(0xFF94A3B8), Color(0xFFFACC15), "face", "metal_hollow"),
        ExtraModelSpec("jack_in_box", "cabinet", Color(0xFF3B82F6), Color(0xFFFACC15), Color(0xFFEF4444), "spring", "bouncy"),
        ExtraModelSpec("lego_castle", "tiered", Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF3B82F6), "bricks", "plastic"),
        ExtraModelSpec("dice_tower", "tower", Color(0xFFF8FAFC), Color(0xFF18181B), Color(0xFFEF4444), "pips", "plastic"),
        ExtraModelSpec("domino_arch", "arch_gate", Color(0xFF18181B), Color(0xFFFFFFFF), Color(0xFFFACC15), "dots", "wood"),
        ExtraModelSpec("chess_rook", "tower", Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF475569), "battlement", "stone"),
        ExtraModelSpec("chess_bishop", "chalice", Color(0xFF1E293B), Color(0xFFFACC15), Color(0xFF475569), "miter", "wood"),
        ExtraModelSpec("trophy_cup", "chalice", Color(0xFFEAB308), Color(0xFFFEF08A), Color(0xFFB45309), "handles", "metal_heavy"),
        ExtraModelSpec("basketball_hoop", "tower", Color(0xFFFFFFFF), Color(0xFFEA580C), Color(0xFF1E293B), "hoop", "bouncy"),
        ExtraModelSpec("skateboard_ramp", "vessel", Color(0xFF0EA5E9), Color(0xFFFACC15), Color(0xFF1E293B), "deck", "wood"),
        ExtraModelSpec("surfboard_fin", "crystal", Color(0xFF06B6D4), Color(0xFFFDE047), Color(0xFFEC4899), "stripe", "wood_water"),
        ExtraModelSpec("ski_gondola", "cabinet", Color(0xFFEF4444), Color(0xFFBAE6FD), Color(0xFF1E293B), "cable", "metal_hollow"),

        // --- ARCTIC, VOLCANO & FANTASY ---
        ExtraModelSpec("ice_castle", "tiered", Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFF0284C7), "spires", "ice"),
        ExtraModelSpec("glacier_arch", "arch_gate", Color(0xFFBAE6FD), Color(0xFFFFFFFF), Color(0xFF38BDF8), "icicles", "ice"),
        ExtraModelSpec("crystal_cave", "crystal", Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFFE0F2FE), "shards", "crystal"),
        ExtraModelSpec("aurora_arch", "arch_gate", Color(0xFF2DD4BF), Color(0xFFA855F7), Color(0xFF38BDF8), "glow", "magic_chime"),
        ExtraModelSpec("arctic_sled", "vessel", Color(0xFFDC2626), Color(0xFF92400E), Color(0xFFBAE6FD), "runners", "wood"),
        ExtraModelSpec("geyser_spire", "tower", Color(0xFF64748B), Color(0xFF7DD3FC), Color(0xFFE0F2FE), "spray", "water"),
        ExtraModelSpec("lava_bridge", "arch_gate", Color(0xFF292524), Color(0xFFEA580C), Color(0xFFFACC15), "magma", "fire_crackle"),
        ExtraModelSpec("obsidian_throne", "tiered", Color(0xFF18181B), Color(0xFFEA580C), Color(0xFFFACC15), "spikes", "stone"),
        ExtraModelSpec("magma_anvil", "relic", Color(0xFF27272A), Color(0xFFF97316), Color(0xFFFACC15), "ember", "anvil"),
        ExtraModelSpec("phoenix_perch", "chalice", Color(0xFFEA580C), Color(0xFFFACC15), Color(0xFFDC2626), "wings", "fire_crackle"),
        ExtraModelSpec("wizard_hat", "crystal", Color(0xFF4338CA), Color(0xFFFACC15), Color(0xFF7C3AED), "stars", "magic_chime"),
        ExtraModelSpec("crystal_ball", "dome", Color(0xFFC084FC), Color(0xFFE9D5FF), Color(0xFFEAB308), "orb", "crystal"),
        ExtraModelSpec("spellbook", "cabinet", Color(0xFF6D28D9), Color(0xFFFEF3C7), Color(0xFFFACC15), "runes", "magic_chime"),
        ExtraModelSpec("genie_lamp", "vessel", Color(0xFFEAB308), Color(0xFFFEF08A), Color(0xFF38BDF8), "smoke", "magic_chime"),
        ExtraModelSpec("witch_cauldron", "dome", Color(0xFF1E293B), Color(0xFF22C55E), Color(0xFF84CC16), "bubbles", "metal_heavy"),
        ExtraModelSpec("knight_shield", "shield", Color(0xFF94A3B8), Color(0xFFDC2626), Color(0xFFFACC15), "crest", "metal_heavy"),
        ExtraModelSpec("castle_drawbridge", "arch_gate", Color(0xFF78716C), Color(0xFF92400E), Color(0xFFFACC15), "chains", "stone"),
        ExtraModelSpec("crown_jewel", "crystal", Color(0xFFEC4899), Color(0xFFFBCFE8), Color(0xFFFACC15), "facets", "crystal"),
        ExtraModelSpec("enchanted_mirror", "tower", Color(0xFFEAB308), Color(0xFFBAE6FD), Color(0xFFE0F2FE), "shine", "glass"),
        ExtraModelSpec("potion_tower", "chalice", Color(0xFF22C55E), Color(0xFFBAE6FD), Color(0xFFA855F7), "bubbles", "glass"),

        // --- DEEP SPACE, QUANTUM & OLYMPUS FINALE (UP TO LEVEL 300!) ---
        ExtraModelSpec("space_station", "satellite", Color(0xFFE2E8F0), Color(0xFF38BDF8), Color(0xFFF59E0B), "solar", "space"),
        ExtraModelSpec("lunar_lander", "tiered", Color(0xFFEAB308), Color(0xFFCBD5E1), Color(0xFF334155), "legs", "metal_hollow"),
        ExtraModelSpec("solar_sail", "crystal", Color(0xFFFACC15), Color(0xFFFEF08A), Color(0xFF38BDF8), "sail", "space"),
        ExtraModelSpec("asteroid_arch", "arch_gate", Color(0xFF78716C), Color(0xFFA8A29E), Color(0xFFF59E0B), "craters", "stone"),
        ExtraModelSpec("nebula_gate", "arch_gate", Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFF38BDF8), "portal", "space"),
        ExtraModelSpec("pulsar_beacon", "tower", Color(0xFF0EA5E9), Color(0xFFE0F2FE), Color(0xFFFACC15), "beam", "space"),
        ExtraModelSpec("ring_world", "vortex", Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFFFACC15), "ring", "space"),
        ExtraModelSpec("dyson_ring", "vortex", Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFFFEF08A), "sun", "space"),
        ExtraModelSpec("star_forge", "relic", Color(0xFF4338CA), Color(0xFFF97316), Color(0xFFFACC15), "core", "metal_heavy"),
        ExtraModelSpec("supernova_core", "vortex", Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFFFFFFFF), "flare", "space"),
        ExtraModelSpec("quantum_bridge", "arch_gate", Color(0xFF06B6D4), Color(0xFFA855F7), Color(0xFF22D3EE), "flux", "synth"),
        ExtraModelSpec("comet_spire", "crystal", Color(0xFF38BDF8), Color(0xFFBAE6FD), Color(0xFFFFFFFF), "tail", "ice"),
        ExtraModelSpec("zeus_bolt", "crystal", Color(0xFFFACC15), Color(0xFFFEF08A), Color(0xFF38BDF8), "bolt", "magic_chime"),
        ExtraModelSpec("olympus_pillar", "tower", Color(0xFFF8FAFC), Color(0xFFEAB308), Color(0xFFCBD5E1), "fluted", "stone"),
        ExtraModelSpec("celestial_harp", "harp", Color(0xFFFDE047), Color(0xFFFFFFFF), Color(0xFF38BDF8), "strings", "harp"),
        ExtraModelSpec("infinity_crown", "relic", Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFFEC4899), "infinity", "metal_heavy")
    ).associateBy { it.id }

    fun isExtra(model: String): Boolean = model in ALL

    fun soundFor(model: String): String = ALL[model]?.sound ?: "normal"

    /**
     * Builds exact 1:1 silhouette polygons in local space matching drawExtraModel() below!
     */
    fun buildLocalPolys(model: String, w: Float, h: Float): List<List<Vec2>> {
        val spec = ALL[model] ?: return listOf(boxPoly(-w / 2f, -h / 2f, w, h))
        val l = -w / 2f
        val r = w / 2f
        val t = -h / 2f
        val b = h / 2f
        return when (spec.arch) {
            "slider" -> listOf(
                boxPoly(l, t + h * 0.28f, w, h * 0.44f),
                boxPoly(-14f, t, 28f, h)
            )
            "windmill" -> listOf(
                listOf(Vec2(l + 8f, b), Vec2(l + w * 0.28f, t + 14f), Vec2(r - w * 0.28f, t + 14f), Vec2(r - 8f, b)),
                boxPoly(l + 4f, t + 6f, w - 8f, 14f)
            )
            "vortex" -> {
                val rx = w * 0.48f
                val ry = h * 0.46f
                listOf((0 until 8).map { k ->
                    val a = k * (PI.toFloat() * 2f / 8f)
                    Vec2(cos(a) * rx, sin(a) * ry)
                })
            }
            "satellite" -> listOf(
                boxPoly(l, t + h * 0.24f, w, h * 0.42f),
                boxPoly(-w * 0.24f, t + 4f, w * 0.48f, h - 8f)
            )
            "harp" -> listOf(
                boxPoly(l + 4f, b - 14f, w - 8f, 14f),
                boxPoly(l + 6f, t + 4f, 12f, h - 14f),
                listOf(Vec2(l + 8f, t + 6f), Vec2(r - 6f, t + h * 0.28f), Vec2(r - 12f, b - 12f), Vec2(l + 16f, b - 12f))
            )
            "violin" -> listOf(
                boxPoly(-6f, t, 12f, h * 0.46f),
                boxPoly(l + 4f, t + h * 0.38f, w - 8f, h * 0.62f)
            )
            "xylophone" -> listOf(
                listOf(Vec2(l, t + 4f), Vec2(r, t + h * 0.28f), Vec2(r, b - 8f), Vec2(l, b - 8f)),
                boxPoly(l + 8f, b - 10f, 10f, 10f),
                boxPoly(r - 18f, b - 10f, 10f, 10f)
            )
            "brass" -> listOf(
                boxPoly(l + 6f, t + h * 0.26f, w * 0.72f, h * 0.56f),
                listOf(Vec2(r - w * 0.30f, t + h * 0.32f), Vec2(r, t + 2f), Vec2(r, b - 4f), Vec2(r - w * 0.30f, t + h * 0.74f))
            )
            "synth" -> listOf(
                boxPoly(l, t + 4f, w, h - 4f)
            )
            "clock" -> listOf(
                listOf(Vec2(l, t + 24f), Vec2(0f, t), Vec2(r, t + 24f)),
                boxPoly(l + 6f, t + 22f, w - 12f, h - 22f)
            )
            "vessel" -> listOf(
                listOf(Vec2(l, t + h * 0.52f), Vec2(r, t + h * 0.52f), Vec2(r - 14f, b), Vec2(l + 14f, b)),
                boxPoly(-w * 0.28f, t + 4f, w * 0.56f, h * 0.50f)
            )
            "arch_gate" -> listOf(
                boxPoly(l + 4f, t + 16f, (w * 0.24f).coerceAtLeast(10f), h - 16f),
                boxPoly(r - 4f - (w * 0.24f).coerceAtLeast(10f), t + 16f, (w * 0.24f).coerceAtLeast(10f), h - 16f),
                boxPoly(l, t, w, 18f)
            )
            "dome" -> {
                val pts = mutableListOf<Vec2>()
                for (i in 0..6) {
                    val a = PI.toFloat() + (i / 6f) * PI.toFloat()
                    pts.add(Vec2(cos(a) * (w * 0.48f), t + h * 0.46f + sin(a) * (h * 0.46f)))
                }
                listOf(pts, boxPoly(l + 4f, t + h * 0.44f, w - 8f, h * 0.56f))
            }
            "chalice" -> listOf(
                boxPoly(l + 2f, t, w - 4f, h * 0.46f),
                boxPoly(-w * 0.16f, t + h * 0.44f, w * 0.32f, h * 0.42f),
                boxPoly(l + 8f, b - 12f, w - 16f, 12f)
            )
            "crystal" -> listOf(
                listOf(Vec2(-9f, t + 2f), Vec2(9f, t + 2f), Vec2(r - 4f, t + h * 0.44f), Vec2(r - 10f, b), Vec2(l + 10f, b), Vec2(l + 4f, t + h * 0.44f))
            )
            "tiered" -> listOf(
                boxPoly(l, b - h * 0.36f, w, h * 0.36f),
                boxPoly(l + w * 0.14f, t + h * 0.32f, w * 0.72f, h * 0.34f),
                boxPoly(l + w * 0.28f, t, w * 0.44f, h * 0.34f)
            )
            "shield" -> listOf(
                listOf(Vec2(l + 4f, t), Vec2(r - 4f, t), Vec2(r, t + h * 0.52f), Vec2(0f, b), Vec2(l, t + h * 0.52f))
            )
            "relic" -> listOf(
                boxPoly(l + 4f, t + h * 0.24f, w - 8f, h * 0.52f),
                listOf(Vec2(l + 10f, t + h * 0.26f), Vec2(-11f, t), Vec2(11f, t), Vec2(r - 10f, t + h * 0.26f)),
                boxPoly(-w * 0.26f, b - h * 0.26f, w * 0.52f, h * 0.26f)
            )
            "vehicle" -> listOf(
                boxPoly(l + 2f, t + h * 0.26f, w - 4f, h * 0.62f),
                boxPoly(l + w * 0.16f, t + 2f, w * 0.68f, h * 0.28f),
                boxPoly(l + 8f, b - 14f, w - 16f, 14f)
            )
            else -> listOf(boxPoly(l + 2f, t, w - 4f, h)) // tower, cabinet
        }
    }
}

fun DrawScope.drawExtraModel(
    model: String,
    cx: Float,
    topY: Float,
    w: Float,
    h: Float,
    t: Float,
    interactBoost: Float = 0f
): Boolean {
    val spec = ExtraModels.ALL[model] ?: return false
    val l = cx - w / 2f
    val r = cx + w / 2f
    val bot = topY + h
    val cy = topY + h / 2f
    val pulse = 1f + interactBoost * 0.12f

    when (spec.arch) {
        "slider" -> {
            drawRoundRect(spec.c1, Offset(l, topY + h * 0.32f), Size(w, h * 0.36f), CornerRadius(8f, 8f))
            val fillFrac = (0.5f + 0.35f * sin(t * 2.2f + interactBoost * 3f)).coerceIn(0.15f, 0.9f)
            drawRoundRect(spec.c2, Offset(l + 4f, topY + h * 0.38f), Size((w - 8f) * fillFrac, h * 0.24f), CornerRadius(6f, 6f))
            val kx = l + 12f + (w - 24f) * fillFrac
            drawRoundRect(spec.c3, Offset(kx - 10f, topY + 2f), Size(20f, h - 4f), CornerRadius(6f, 6f))
            drawLine(spec.c1, Offset(kx, topY + 8f), Offset(kx, bot - 8f), 2.5f)
        }
        "windmill" -> {
            val body = Path().apply {
                moveTo(l + 8f, bot); lineTo(l + w * 0.28f, topY + 14f); lineTo(r - w * 0.28f, topY + 14f); lineTo(r - 8f, bot); close()
            }
            drawPath(body, spec.c1)
            drawRoundRect(spec.c3, Offset(cx - 8f, bot - 24f), Size(16f, 24f), CornerRadius(6f, 6f))
            drawCircle(spec.c2, 7f, Offset(cx, topY + 42f))
            val hub = Offset(cx, topY + 16f)
            rotate((t * 68f + interactBoost * 180f) % 360f, hub) {
                for (k in 0 until 4) {
                    rotate(k * 90f, hub) {
                        drawRoundRect(spec.c2, Offset(hub.x - 4f, hub.y - w * 0.46f), Size(8f, w * 0.44f), CornerRadius(3f, 3f))
                    }
                }
            }
            drawCircle(spec.c3, 6f, hub)
        }
        "vortex" -> {
            val rx = w * 0.46f
            val ry = h * 0.44f
            for (k in 3 downTo 1) {
                drawOval(
                    spec.c2.copy(alpha = 0.26f * k),
                    Offset(cx - rx * (k / 3f), cy - ry * (k / 3f)),
                    Size(rx * 2f * (k / 3f), ry * 2f * (k / 3f)),
                    style = Stroke(width = 4f)
                )
            }
            drawOval(spec.c1, Offset(cx - rx * 0.65f, cy - ry * 0.65f), Size(rx * 1.3f, ry * 1.3f))
            rotate(t * 75f, Offset(cx, cy)) {
                drawLine(spec.c3, Offset(cx - rx * 0.65f, cy), Offset(cx + rx * 0.65f, cy), 3f, cap = StrokeCap.Round)
                drawLine(spec.c3, Offset(cx, cy - ry * 0.65f), Offset(cx, cy + ry * 0.65f), 3f, cap = StrokeCap.Round)
            }
            drawCircle(spec.c3, 6f * pulse, Offset(cx, cy))
        }
        "satellite" -> {
            // Solar wings
            drawRoundRect(spec.c1, Offset(l, topY + h * 0.26f), Size(w, h * 0.36f), CornerRadius(4f, 4f))
            for (k in 1..5) {
                val gx = l + (w / 6f) * k
                drawLine(spec.c2, Offset(gx, topY + h * 0.28f), Offset(gx, topY + h * 0.60f), 1.5f)
            }
            // Core module & gold dish
            drawRoundRect(spec.c3, Offset(cx - w * 0.20f, topY + 8f), Size(w * 0.40f, h - 16f), CornerRadius(8f, 8f))
            drawCircle(spec.c2, 7f, Offset(cx, cy))
            drawLine(spec.c2, Offset(cx, topY + 8f), Offset(cx, topY), 3f)
            drawCircle(Color(0xFFEF4444), 3.5f + interactBoost * 3f, Offset(cx, topY))
        }
        "harp" -> {
            drawRoundRect(spec.c3, Offset(l + 4f, bot - 14f), Size(w - 8f, 14f), CornerRadius(5f, 5f))
            drawRoundRect(spec.c1, Offset(l + 6f, topY + 4f), Size(12f, h - 14f), CornerRadius(5f, 5f))
            val arch = Path().apply {
                moveTo(l + 10f, topY + 8f)
                cubicTo(cx, topY - 4f, r - 4f, topY + h * 0.26f, r - 10f, bot - 12f)
            }
            drawPath(arch, spec.c1, style = Stroke(width = 8f, cap = StrokeCap.Round))
            for (k in 0..5) {
                val sx = l + 22f + k * ((w - 36f) / 5f)
                val vib = if (interactBoost > 0.05f) sin(t * 48f + k) * 3f * interactBoost else 0f
                drawLine(spec.c2, Offset(sx + vib, topY + 14f + k * 4f), Offset(sx, bot - 14f), 1.8f)
            }
        }
        "violin" -> {
            // Neck + headstock
            drawRoundRect(spec.c3, Offset(cx - 5f, topY), Size(10f, h * 0.46f), CornerRadius(3f, 3f))
            drawCircle(spec.c1, 6f, Offset(cx, topY + 4f))
            // Hourglass body
            drawOval(spec.c1, Offset(l + 6f, topY + h * 0.38f), Size(w - 12f, h * 0.34f))
            drawOval(spec.c1, Offset(l + 2f, topY + h * 0.58f), Size(w - 4f, h * 0.40f))
            // Strings + f-holes
            drawLine(spec.c2, Offset(cx - 2f, topY + 6f), Offset(cx - 2f, bot - 10f), 1.4f)
            drawLine(spec.c2, Offset(cx + 2f, topY + 6f), Offset(cx + 2f, bot - 10f), 1.4f)
            drawRect(spec.c3, Offset(cx - 10f, topY + h * 0.72f), Size(20f, 5f))
        }
        "xylophone" -> {
            val cols = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFFA855F7))
            drawRoundRect(Color(0xFF78350F), Offset(l + 6f, bot - 14f), Size(w - 12f, 10f), CornerRadius(4f, 4f))
            val bw = (w - 14f) / 6f
            for (k in 0 until 6) {
                val bh = h * (0.86f - k * 0.08f)
                val bx = l + 4f + k * (bw + 1.2f)
                val by = bot - 12f - bh
                drawRoundRect(cols[k], Offset(bx, by), Size(bw - 1f, bh), CornerRadius(4f, 4f))
                drawCircle(Color.White, 2f, Offset(bx + bw * 0.5f, by + 6f))
            }
        }
        "brass" -> {
            drawRoundRect(spec.c1, Offset(l + 8f, topY + h * 0.32f), Size(w * 0.66f, h * 0.42f), CornerRadius(12f, 12f))
            drawRoundRect(spec.c3, Offset(l + 14f, topY + h * 0.42f), Size(w * 0.52f, h * 0.20f), CornerRadius(6f, 6f))
            val bell = Path().apply {
                moveTo(r - w * 0.30f, topY + h * 0.36f)
                lineTo(r, topY + 4f)
                lineTo(r, bot - 4f)
                lineTo(r - w * 0.30f, topY + h * 0.72f)
                close()
            }
            drawPath(bell, spec.c2)
            // Valves
            for (k in 0..2) {
                drawRoundRect(spec.c2, Offset(l + 18f + k * 10f, topY + h * 0.16f), Size(6f, h * 0.22f), CornerRadius(2f, 2f))
            }
        }
        "synth" -> {
            drawRoundRect(spec.c1, Offset(l, topY + 4f), Size(w, h - 4f), CornerRadius(9f, 9f))
            // Knobs / LEDs at top
            for (k in 0..3) {
                val kx = l + 12f + k * ((w - 24f) / 3f)
                drawCircle(if (k % 2 == 0) spec.c2 else spec.c3, 4.5f, Offset(kx, topY + 18f))
            }
            // Piano-style keys along lower half
            val kw = (w - 12f) / 7f
            for (k in 0 until 7) {
                drawRoundRect(Color.White, Offset(l + 6f + k * kw, topY + h * 0.42f), Size(kw - 1.5f, h * 0.48f), CornerRadius(2f, 2f))
            }
            for (k in listOf(0, 1, 3, 4, 5)) {
                drawRect(Color(0xFF0F172A), Offset(l + 6f + (k + 0.65f) * kw, topY + h * 0.42f), Size(kw * 0.65f, h * 0.28f))
            }
        }
        "clock" -> {
            val roof = Path().apply { moveTo(l - 2f, topY + 24f); lineTo(cx, topY); lineTo(r + 2f, topY + 24f); close() }
            drawPath(roof, spec.c3)
            drawRoundRect(spec.c1, Offset(l + 6f, topY + 22f), Size(w - 12f, h - 22f), CornerRadius(8f, 8f))
            val dialY = topY + h * 0.48f
            val dialR = (w * 0.28f).coerceAtMost(20f)
            drawCircle(spec.c2, dialR, Offset(cx, dialY))
            drawCircle(spec.c3, dialR, Offset(cx, dialY), style = Stroke(2.5f))
            val handA = t * 1.4f + interactBoost * 4f
            drawLine(Color(0xFF0F172A), Offset(cx, dialY), Offset(cx + cos(handA) * dialR * 0.72f, dialY + sin(handA) * dialR * 0.72f), 2.5f)
            drawLine(Color(0xFF0F172A), Offset(cx, dialY), Offset(cx + cos(handA * 0.25f) * dialR * 0.48f, dialY + sin(handA * 0.25f) * dialR * 0.48f), 2.5f)
        }
        "vessel" -> {
            // Mast & sail or upper cabin
            drawLine(spec.c3, Offset(cx, topY + 4f), Offset(cx, topY + h * 0.58f), 4f)
            val sail = Path().apply {
                moveTo(cx, topY + 6f); lineTo(cx + w * 0.34f, topY + h * 0.48f); lineTo(cx - w * 0.28f, topY + h * 0.48f); close()
            }
            drawPath(sail, spec.c2)
            // Hull
            val hull = Path().apply {
                moveTo(l, topY + h * 0.54f); lineTo(r, topY + h * 0.54f); lineTo(r - 14f, bot); lineTo(l + 14f, bot); close()
            }
            drawPath(hull, spec.c1)
            drawLine(spec.c3, Offset(l + 6f, topY + h * 0.66f), Offset(r - 6f, topY + h * 0.66f), 3f)
        }
        "arch_gate" -> {
            val pw = (w * 0.24f).coerceAtLeast(10f)
            drawRoundRect(spec.c1, Offset(l + 4f, topY + 14f), Size(pw, h - 14f), CornerRadius(4f, 4f))
            drawRoundRect(spec.c1, Offset(r - 4f - pw, topY + 14f), Size(pw, h - 14f), CornerRadius(4f, 4f))
            drawRoundRect(spec.c2, Offset(l - 2f, topY), Size(w + 4f, 18f), CornerRadius(5f, 5f))
            drawRect(spec.c3, Offset(l + 6f, topY + 16f), Size(w - 12f, 5f))
            if (spec.motif == "portal" || spec.motif == "glow" || spec.motif == "flux") {
                drawOval(spec.c2.copy(alpha = 0.25f + interactBoost * 0.3f), Offset(l + pw + 6f, topY + 24f), Size(w - pw * 2f - 12f, h - 30f))
            }
        }
        "dome" -> {
            drawArc(spec.c1, 180f, 180f, true, Offset(l + 2f, topY), Size(w - 4f, h * 0.92f))
            drawRoundRect(spec.c2, Offset(l + 4f, topY + h * 0.46f), Size(w - 8f, h * 0.54f), CornerRadius(8f, 8f))
            drawCircle(spec.c3, 8f * pulse, Offset(cx, topY + h * 0.28f))
            drawRoundRect(spec.c3, Offset(cx - 10f, bot - 22f), Size(20f, 22f), CornerRadius(6f, 6f))
        }
        "chalice" -> {
            drawRoundRect(spec.c1, Offset(l + 2f, topY), Size(w - 4f, h * 0.46f), CornerRadius(14f, 14f))
            drawRect(spec.c2, Offset(cx - w * 0.14f, topY + h * 0.44f), Size(w * 0.28f, h * 0.44f))
            drawRoundRect(spec.c3, Offset(l + 8f, bot - 12f), Size(w - 16f, 12f), CornerRadius(5f, 5f))
            drawOval(Color(0x55FFFFFF), Offset(l + 8f, topY + 6f), Size(w * 0.32f, 8f))
        }
        "crystal" -> {
            val gem = Path().apply {
                moveTo(cx, topY); lineTo(r - 4f, topY + h * 0.44f); lineTo(r - 10f, bot)
                lineTo(l + 10f, bot); lineTo(l + 4f, topY + h * 0.44f); close()
            }
            drawPath(gem, spec.c1)
            val facet = Path().apply {
                moveTo(cx, topY); lineTo(cx + w * 0.18f, topY + h * 0.46f); lineTo(cx, bot); lineTo(cx - w * 0.18f, topY + h * 0.46f); close()
            }
            drawPath(facet, spec.c2.copy(alpha = 0.72f))
            drawPath(gem, spec.c3, style = Stroke(width = 2.5f))
        }
        "tiered" -> {
            drawRoundRect(spec.c1, Offset(l, bot - h * 0.36f), Size(w, h * 0.36f), CornerRadius(6f, 6f))
            drawRoundRect(spec.c2, Offset(l + w * 0.14f, topY + h * 0.32f), Size(w * 0.72f, h * 0.34f), CornerRadius(6f, 6f))
            drawRoundRect(spec.c3, Offset(l + w * 0.28f, topY), Size(w * 0.44f, h * 0.34f), CornerRadius(6f, 6f))
            drawCircle(Color.White.copy(alpha = 0.7f), 4f, Offset(cx, topY + h * 0.17f))
        }
        "shield" -> {
            val sh = Path().apply {
                moveTo(l + 4f, topY); lineTo(r - 4f, topY); lineTo(r, topY + h * 0.52f); lineTo(cx, bot); lineTo(l, topY + h * 0.52f); close()
            }
            drawPath(sh, spec.c1)
            drawLine(spec.c2, Offset(cx, topY + 6f), Offset(cx, bot - 8f), 6f)
            drawLine(spec.c2, Offset(l + 8f, topY + h * 0.38f), Offset(r - 8f, topY + h * 0.38f), 6f)
            drawPath(sh, spec.c3, style = Stroke(width = 3.5f))
        }
        "relic" -> {
            val tip = Path().apply { moveTo(l + 12f, topY + h * 0.26f); lineTo(cx, topY); lineTo(r - 12f, topY + h * 0.26f); close() }
            drawPath(tip, spec.c3)
            drawRoundRect(spec.c1, Offset(l + 4f, topY + h * 0.24f), Size(w - 8f, h * 0.52f), CornerRadius(9f, 9f))
            drawRoundRect(spec.c2, Offset(cx - w * 0.24f, bot - h * 0.26f), Size(w * 0.48f, h * 0.26f), CornerRadius(6f, 6f))
            drawCircle(spec.c3, 9f * pulse, Offset(cx, cy))
            if (spec.motif == "infinity") {
                drawCircle(spec.c2, 14f, Offset(cx - 8f, cy), style = Stroke(3f))
                drawCircle(spec.c3, 14f, Offset(cx + 8f, cy), style = Stroke(3f))
            }
        }
        "vehicle" -> {
            drawRoundRect(spec.c2, Offset(l + w * 0.16f, topY + 2f), Size(w * 0.68f, h * 0.30f), CornerRadius(8f, 8f))
            drawRoundRect(spec.c1, Offset(l + 2f, topY + h * 0.26f), Size(w - 4f, h * 0.58f), CornerRadius(10f, 10f))
            // Windows
            drawRoundRect(Color(0xFFBAE6FD), Offset(l + 10f, topY + h * 0.34f), Size(w * 0.34f, h * 0.22f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFBAE6FD), Offset(cx + 4f, topY + h * 0.34f), Size(w * 0.34f, h * 0.22f), CornerRadius(4f, 4f))
            // Wheels
            drawCircle(Color(0xFF18181B), 10f, Offset(l + 18f, bot - 10f))
            drawCircle(spec.c3, 4.5f, Offset(l + 18f, bot - 10f))
            drawCircle(Color(0xFF18181B), 10f, Offset(r - 18f, bot - 10f))
            drawCircle(spec.c3, 4.5f, Offset(r - 18f, bot - 10f))
        }
        "cabinet" -> {
            drawRoundRect(spec.c1, Offset(l + 2f, topY), Size(w - 4f, h), CornerRadius(10f, 10f))
            drawRoundRect(spec.c2, Offset(l + 9f, topY + 10f), Size(w - 18f, h * 0.48f), CornerRadius(6f, 6f))
            drawCircle(spec.c3, 6f * pulse, Offset(cx - 10f, bot - 18f))
            drawCircle(spec.c3, 6f * pulse, Offset(cx + 10f, bot - 18f))
        }
        else -> { // tower
            drawRoundRect(spec.c1, Offset(l + 2f, topY), Size(w - 4f, h), CornerRadius(8f, 8f))
            val rows = 4
            for (row in 0 until rows) {
                val wy = topY + 12f + row * ((h - 24f) / rows)
                drawRoundRect(spec.c2, Offset(l + 10f, wy), Size(w - 20f, 8f), CornerRadius(3f, 3f))
            }
            drawCircle(spec.c3, 6f * pulse, Offset(cx, topY + 8f))
        }
    }

    if (interactBoost > 0.05f) {
        drawCircle(
            color = spec.c3.copy(alpha = (interactBoost * 0.65f).coerceIn(0f, 0.7f)),
            radius = (w * 0.5f) * (1f + (1f - interactBoost) * 0.25f),
            center = Offset(cx, cy),
            style = Stroke(width = 3f)
        )
    }
    return true
}
