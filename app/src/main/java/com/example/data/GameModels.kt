package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.game.Vec2

enum class GameMode { MENU, PLAYING, WON, CREATOR }
enum class PlaySource { CAMPAIGN, DAILY, CUSTOM }
enum class FoodState { ON_PAN, FLYING, RESPAWNING }
enum class CreatorTool { BLOCK, LINE, ERASE }

data class FoodSkin(
    val id: String,
    val name: String,
    val src: String, // "starter", "ach", "box"
    val req: String,
    val rig: String, // "strip", "shape"
    val bend: Float,
    val bounce: Float,
    val grip: Float,
    val gravMul: Float,
    val segLen: Float,
    val c1: Color,
    val c2: Color,
    val c3: Color,
    val st: String, // grease, yolk, syrup, sauce, crumb, juice, frosting, sparkle
    val sc1: Color,
    val sc2: Color,
    val tag: String
)

data class PanSkin(
    val id: String,
    val name: String,
    val src: String,
    val req: String,
    val body: Color,
    val rim: Color,
    val handle: Color,
    val pat: String, // solid, stripe, dots, stars, grid, rainbow, lava, holo, checker, glass, aztec, circuit, camo
    val glow: Color? = null
)

data class AchievementProgress(val cur: Int, val max: Int)

data class AchievementDef(
    val id: String,
    val secret: Boolean,
    val hint: String = "",
    val title: String,
    val desc: String,
    val rewardType: String, // "food", "pan", "none"
    val rewardId: String,
    val rewardName: String,
    val getProgress: (GameSaveState) -> AchievementProgress
)

data class CreatorShape(
    val type: String, // "block" or "line"
    val poly: List<Vec2>,
    val mat: String // "normal", "ice", "bouncy"
)

data class GameOptions(
    val theme: String = "clean", // clean (level-matched), warm, mint, sky, blueprint, night
    val particles: String = "high", // high, normal, off
    val shake: Boolean = true,
    val trail: Boolean = true,
    val powerScale: Float = 1.0f, // 0.88f, 1.0f, 1.14f
    val chargeSpeed: Float = 1.0f, // 0.78f, 1.0f, 1.32f
    val aimMode: String = "short", // off, short, long
    val slowMo: Boolean = false,
    val highContrast: Boolean = false,
    val largeHud: Boolean = false,
    val homeTimeMode: String = "auto", // auto, day, sunset, night
    val homeScene: String = "kitchen", // kitchen, rooftop, cafe, arcade, starlight
    val homeFloating: Boolean = true,
    val volMaster: Float = 0.85f,
    val volMusic: Float = 0.42f,
    val volFoodSfx: Float = 0.85f,
    val volModelSfx: Float = 0.90f,
    val volChargeSfx: Float = 0.28f,
    val volUiSfx: Float = 0.72f
)

data class GameSaveState(
    val cleared: Map<Int, Boolean> = emptyMap(),
    val levelBestFlips: Map<Int, Int> = emptyMap(),
    val highestUnlocked: Int = 0,
    val unlockAll: Boolean = false,
    val totalFlips: Int = 0,
    val firstTryWins: Int = 0,
    val curFirstStreak: Int = 0,
    val bestFirstStreak: Int = 0,
    val movingWins: Int = 0,
    val slickWins: Int = 0,
    val windWins: Int = 0,
    val lowGWins: Int = 0,
    val blackHoleWins: Int = 0,
    val dailyWins: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyDate: String = "",
    val customWins: Int = 0,
    val wheelSpins: Int = 0,
    val stubbornWins: Int = 0,
    val skyHighFlips: Int = 0,
    val photoUploads: Int = 0,
    val airTime: Float = 0f,
    val foodBoxes: Int = 0,
    val panBoxes: Int = 0,
    val claimedFoodMilestones: Int = 0,
    val claimedPanMilestones: Int = 0,
    val unlockedFood: Set<String> = setOf("bacon"),
    val unlockedPan: Set<String> = setOf("cast_iron"),
    val unlockedAchievements: Set<String> = emptySet(),
    val equippedFood: String = "bacon",
    val equippedPan: String = "cast_iron",
    val muted: Boolean = false,
    val customShapes: List<CreatorShape> = emptyList(),
    val customEnv: String = "none",
    val opts: GameOptions = GameOptions()
) {
    val completedCount: Int get() = cleared.count { it.value }
    val totalBoxes: Int get() = foodBoxes + panBoxes
}

data class ToastItem(
    val id: Long,
    val isSecret: Boolean,
    val title: String,
    val rewardName: String
)
