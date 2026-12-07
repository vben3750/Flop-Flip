package com.example.data

import com.example.game.LevelsCatalog
import kotlin.math.min

object AchievementsCatalog {

    private fun countCat(s: GameSaveState, cat: String): Int =
        s.cleared.count { (idx, cleared) ->
            cleared && idx in LevelsCatalog.LEVELS.indices && LevelsCatalog.LEVELS[idx].cat == cat
        }

    val ACHIEVEMENTS: List<AchievementDef> = listOf(
        AchievementDef("a_first", false, "", "First Flip!", "Clear your 1st level", "food", "fried_egg", "Sunny Fried Egg") { s -> AchievementProgress(min(s.completedCount, 1), 1) },
        AchievementDef("a_lvl5", false, "", "Line Cook", "Clear 5 campaign levels", "food", "pancake_stack", "Pancake Stack") { s -> AchievementProgress(min(s.completedCount, 5), 5) },
        AchievementDef("a_sniper1", false, "", "First-Try Sniper", "Clear any level in 1 flip", "food", "pizza_slice", "Pepperoni Pizza") { s -> AchievementProgress(min(s.firstTryWins, 1), 1) },
        AchievementDef("a_lvl10", false, "", "Sous Chef", "Clear 10 campaign levels", "pan", "copper", "Copper Chef Pan") { s -> AchievementProgress(min(s.completedCount, 10), 10) },
        AchievementDef("a_liberty", false, "", "Lady Liberty", "Clear Statue of Liberty", "pan", "steel", "Stainless Steel") { s ->
            val i = LevelsCatalog.indexOfName("Statue of Liberty")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("a_flips25", false, "", "Wrist Flicker", "Flip 25 times total", "food", "waffle", "Belgian Waffle") { s -> AchievementProgress(min(s.totalFlips, 25), 25) },
        AchievementDef("a_moving", false, "", "Motion Rider", "Clear a moving/rotating level", "pan", "teal", "Non-Stick Teal") { s -> AchievementProgress(min(s.movingWins, 1), 1) },
        AchievementDef("a_lvl15", false, "", "Grill Master", "Clear 15 campaign levels", "food", "steak", "Sizzling Steak") { s -> AchievementProgress(min(s.completedCount, 15), 15) },
        AchievementDef("a_slick", false, "", "Smooth Operator", "Clear a slick glass/ice level", "pan", "rosegold", "Rose Gold Pan") { s -> AchievementProgress(min(s.slickWins, 1), 1) },
        AchievementDef("a_lvl25", false, "", "Quarter Century", "Clear 25 campaign levels", "food", "sushi_nigiri", "Salmon Nigiri") { s -> AchievementProgress(min(s.completedCount, 25), 25) },
        AchievementDef("a_sniper5", false, "", "Golden Wrist", "Get 5 First-Try clears", "pan", "gold", "24K Gold Pan") { s -> AchievementProgress(min(s.firstTryWins, 5), 5) },
        AchievementDef("a_wind", false, "", "Against the Wind", "Clear a wind/fan level", "pan", "rainbow", "Party Rainbow") { s -> AchievementProgress(min(s.windWins, 1), 1) },
        AchievementDef("a_lvl40", false, "", "Pastry Virtuoso", "Clear 40 campaign levels", "food", "croissant", "Butter Croissant") { s -> AchievementProgress(min(s.completedCount, 40), 40) },
        AchievementDef("a_daily1", false, "", "Daily Special", "Clear a Daily Level", "food", "avocado", "Avocado Half") { s -> AchievementProgress(min(s.dailyWins, 1), 1) },
        AchievementDef("a_custom1", false, "", "Level Architect", "Build & beat a Custom Level", "food", "donut", "Pink Sprinkles") { s -> AchievementProgress(min(s.customWins, 1), 1) },
        AchievementDef("a_flips100", false, "", "Persistent Flipper", "Flip 100 times total", "pan", "neon", "Neon Cyber Pan") { s -> AchievementProgress(min(s.totalFlips, 100), 100) },
        AchievementDef("a_lvl60", false, "", "Fiesta Flipper", "Clear 60 campaign levels", "food", "taco", "Crunchy Taco") { s -> AchievementProgress(min(s.completedCount, 60), 60) },
        AchievementDef("a_art10", false, "", "Art Connoisseur", "Clear 10 Art & Pop Culture levels", "pan", "sakura", "Sakura Blossom") { s -> AchievementProgress(min(countCat(s, "Art"), 10), 10) },
        AchievementDef("a_space10", false, "", "Astronaut Chef", "Clear 10 Landmarks & Space levels", "pan", "nebula", "Galactic Nebula") { s -> AchievementProgress(min(countCat(s, "Space"), 10), 10) },
        AchievementDef("a_meta10", false, "", "Fourth Wall", "Clear 10 Meta & Abstract levels", "pan", "pixel", "8-Bit Pixel Pan") { s -> AchievementProgress(min(countCat(s, "Meta"), 10), 10) },
        AchievementDef("a_lvl75", false, "", "Obsidian Chef", "Clear 75 campaign levels", "pan", "obsidian", "Obsidian Lava") { s -> AchievementProgress(min(s.completedCount, 75), 75) },
        AchievementDef("a_lvl80", false, "", "Summer Slice", "Clear 80 campaign levels", "food", "watermelon", "Watermelon Slice") { s -> AchievementProgress(min(s.completedCount, 80), 80) },
        AchievementDef("a_bh", false, "", "Event Horizon", "Beat A Black Hole level", "food", "galaxy_egg", "Galaxy Egg") { s -> AchievementProgress(min(s.blackHoleWins, 1), 1) },
        AchievementDef("a_wheel1", false, "", "Lucky Spinner", "Spin a Drop Box Wheel", "none", "", "Spinner Badge") { s -> AchievementProgress(min(s.wheelSpins, 1), 1) },
        AchievementDef("a_wheel10", false, "", "High Roller", "Spin 10 Drop Box Wheels", "none", "", "VIP Badge") { s -> AchievementProgress(min(s.wheelSpins, 10), 10) },
        AchievementDef("a_lvl120", false, "", "Void Walker", "Clear 120 campaign levels", "pan", "cosmic_void", "Cosmic Void Pan") { s -> AchievementProgress(min(s.completedCount, 120), 120) },
        AchievementDef("a_lvl150", false, "", "Diamond Grill", "Clear 150 campaign levels", "food", "diamond_steak", "Diamond Steak") { s -> AchievementProgress(min(s.completedCount, 150), 150) },
        AchievementDef("a_lvl200", false, "", "Grandmaster 200", "Clear 200 campaign levels", "food", "golden_bacon", "24K Golden Bacon") { s -> AchievementProgress(min(s.completedCount, 200), 200) },
        AchievementDef("a_animals", false, "", "Animal Whisperer", "Clear 5 Animal levels", "none", "", "Safari Badge") { s -> AchievementProgress(min(countCat(s, "Animals"), 5), 5) },
        AchievementDef("a_lvl300", false, "", "Infinity Legend 300", "Clear all 300 unique levels", "none", "", "Infinity Crown Badge") { s -> AchievementProgress(min(s.completedCount, 300), 300) },
        AchievementDef("a_col20", false, "", "Trophy Collector", "Unlock 20 achievements", "pan", "diamond", "Royal Diamond") { s ->
            AchievementProgress(min(s.unlockedAchievements.count { it != "a_col20" && it != "a_col35" }, 20), 20)
        },
        AchievementDef("a_col35", false, "", "Grand Master Chef", "Unlock 35 achievements", "pan", "masterpiece", "Chef's Masterpiece") { s ->
            AchievementProgress(min(s.unlockedAchievements.count { it != "a_col35" }, 35), 35)
        },

        // 12 Secret Achievements
        AchievementDef("s_stubborn", true, "Never give up on a tricky flip...", "Stubborn Flipper", "Win a level after 10+ flips", "food", "rainbow_toast", "Rainbow Toast") { s -> AchievementProgress(min(s.stubbornWins, 1), 1) },
        AchievementDef("s_skyhigh", true, "Launch your food to the stratosphere!", "To The Moon!", "Send food above the top ceiling", "pan", "invisible", "Invisible Glass") { s -> AchievementProgress(min(s.skyHighFlips, 1), 1) },
        AchievementDef("s_streak5", true, "Five flawless flips in a row...", "Unstoppable Streak", "Get 5 First-Try wins in a row", "none", "", "Hot Streak Badge") { s -> AchievementProgress(min(s.bestFirstStreak, 5), 5) },
        AchievementDef("s_airtime", true, "Spend a whole minute airborne.", "Frequent Flyer", "Accumulate 60s of food air time", "none", "", "Aviator Badge") { s -> AchievementProgress(min(s.airTime.toInt(), 60), 60) },
        AchievementDef("s_flips500", true, "Your wrist must be made of steel.", "Five Hundred Flips", "Flip 500 times total", "none", "", "Iron Wrist Badge") { s -> AchievementProgress(min(s.totalFlips, 500), 500) },
        AchievementDef("s_daily3", true, "Come back three days in a row.", "Daily Devotee", "Reach a 3-day Daily streak", "none", "", "Calendar Badge") { s -> AchievementProgress(min(s.dailyStreak, 3), 3) },
        AchievementDef("s_photo", true, "Bring your own photo into the kitchen.", "Photo Finish", "Upload a photo in Level Creator", "none", "", "Camera Badge") { s -> AchievementProgress(min(s.photoUploads, 1), 1) },
        AchievementDef("s_monalisa", true, "Put breakfast on a Renaissance smile.", "Fine Dining Art", "Clear the Mona Lisa level", "none", "", "Louvre Badge") { s ->
            val i = LevelsCatalog.indexOfName("Mona Lisa")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("s_bill", true, "Check, please!", "Tip Included", "Clear The Bill level", "none", "", "Receipt Badge") { s ->
            val i = LevelsCatalog.indexOfName("The Bill")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("s_kevin", true, "Six degrees of crispy breakfast.", "Six Degrees", "Clear the Kevin Bacon level", "none", "", "Hollywood Badge") { s ->
            val i = LevelsCatalog.indexOfName("Kevin Bacon")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("s_lowg", true, "One small flip for a chef...", "Lunar Landing", "Clear a Low-Gravity space level", "none", "", "Moon Badge") { s -> AchievementProgress(min(s.lowGWins, 1), 1) },
        AchievementDef("s_foodie", true, "Fill your pantry with 20 foods.", "Full Pantry", "Unlock 20 different foods", "none", "", "Pantry Badge") { s -> AchievementProgress(min(s.unlockedFood.size, 20), 20) }
    )
}
