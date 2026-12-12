package com.example.data

import com.example.game.LevelsCatalog
import kotlin.math.min

object AchievementsCatalog {

    private fun countCat(s: GameSaveState, cat: String): Int =
        s.cleared.count { (idx, cleared) ->
            cleared && idx in LevelsCatalog.LEVELS.indices && LevelsCatalog.LEVELS[idx].cat == cat
        }

    val ACHIEVEMENTS: List<AchievementDef> = listOf(
        // ==================== MASTERY ====================
        AchievementDef("a_first", false, "", "First Flip!", "Clear your 1st level", "food", "fried_egg", "Sunny Fried Egg", "Mastery") { s -> AchievementProgress(min(s.completedCount, 1), 1) },
        AchievementDef("a_lvl5", false, "", "Line Cook", "Clear 5 campaign levels", "food", "pancake_stack", "Pancake Stack", "Mastery") { s -> AchievementProgress(min(s.completedCount, 5), 5) },
        AchievementDef("a_lvl10", false, "", "Sous Chef", "Clear 10 campaign levels", "pan", "copper", "Copper Chef Pan", "Mastery") { s -> AchievementProgress(min(s.completedCount, 10), 10) },
        AchievementDef("a_lvl15", false, "", "Grill Master", "Clear 15 campaign levels", "food", "steak", "Sizzling Steak", "Mastery") { s -> AchievementProgress(min(s.completedCount, 15), 15) },
        AchievementDef("a_lvl25", false, "", "Quarter Century", "Clear 25 campaign levels", "food", "sushi_nigiri", "Salmon Nigiri", "Mastery") { s -> AchievementProgress(min(s.completedCount, 25), 25) },
        AchievementDef("a_lvl40", false, "", "Pastry Virtuoso", "Clear 40 campaign levels", "food", "croissant", "Butter Croissant", "Mastery") { s -> AchievementProgress(min(s.completedCount, 40), 40) },
        AchievementDef("a_lvl60", false, "", "Fiesta Flipper", "Clear 60 campaign levels", "food", "taco", "Crunchy Taco", "Mastery") { s -> AchievementProgress(min(s.completedCount, 60), 60) },
        AchievementDef("a_lvl75", false, "", "Obsidian Chef", "Clear 75 campaign levels", "pan", "obsidian", "Obsidian Lava", "Mastery") { s -> AchievementProgress(min(s.completedCount, 75), 75) },
        AchievementDef("a_lvl80", false, "", "Summer Slice", "Clear 80 campaign levels", "food", "watermelon", "Watermelon Slice", "Mastery") { s -> AchievementProgress(min(s.completedCount, 80), 80) },
        AchievementDef("a_lvl120", false, "", "Void Walker", "Clear 120 campaign levels", "pan", "cosmic_void", "Cosmic Void Pan", "Mastery") { s -> AchievementProgress(min(s.completedCount, 120), 120) },
        AchievementDef("a_lvl150", false, "", "Diamond Grill", "Clear 150 campaign levels", "food", "diamond_steak", "Diamond Steak", "Mastery") { s -> AchievementProgress(min(s.completedCount, 150), 150) },
        AchievementDef("a_lvl200", false, "", "Grandmaster 200", "Clear 200 campaign levels", "food", "golden_bacon", "24K Golden Bacon", "Mastery") { s -> AchievementProgress(min(s.completedCount, 200), 200) },
        AchievementDef("a_lvl300", false, "", "Infinity Legend", "Clear 300 campaign levels", "none", "", "Infinity Crown Badge", "Mastery") { s -> AchievementProgress(min(s.completedCount, 300), 300) },
        AchievementDef("a_stars60", false, "", "Michelin Rising", "Earn 60 total Mastery Stars", "food", "star_souffle", "3-Star Souffle", "Mastery") { s -> AchievementProgress(min(s.totalStars, 60), 60) },
        AchievementDef("a_stars150", false, "", "Par Sovereign", "Earn 150 total Mastery Stars", "pan", "starlight_crown", "3-Star Sovereign", "Mastery") { s -> AchievementProgress(min(s.totalStars, 150), 150) },
        AchievementDef("a_endless10", false, "", "Endless Chef", "Reach Stage 10 in Endless Mode", "food", "endless_mochi", "Infinity Mochi", "Mastery") { s -> AchievementProgress(min(s.endlessBestStage, 10), 10) },

        // ==================== TRICKS ====================
        AchievementDef("a_sniper1", false, "", "First-Try Sniper", "Clear any level in 1 flip", "food", "pizza_slice", "Pepperoni Pizza", "Tricks") { s -> AchievementProgress(min(s.firstTryWins, 1), 1) },
        AchievementDef("a_sniper5", false, "", "Golden Wrist", "Get 5 First-Try clears", "pan", "gold", "24K Gold Pan", "Tricks") { s -> AchievementProgress(min(s.firstTryWins, 5), 5) },
        AchievementDef("a_trick5", false, "", "Showstopper", "Reach a 5x Trick Shot streak", "pan", "trick_prism", "Trickster Prism", "Tricks") { s -> AchievementProgress(min(s.bestTrickStreak, 5), 5) },
        AchievementDef("a_flips25", false, "", "Wrist Flicker", "Flip 25 times total", "food", "waffle", "Belgian Waffle", "Tricks") { s -> AchievementProgress(min(s.totalFlips, 25), 25) },
        AchievementDef("a_flips100", false, "", "Persistent Flipper", "Flip 100 times total", "pan", "neon", "Neon Cyber Pan", "Tricks") { s -> AchievementProgress(min(s.totalFlips, 100), 100) },
        AchievementDef("a_daily1", false, "", "Daily Special", "Clear a Daily Level", "food", "avocado", "Avocado Half", "Tricks") { s -> AchievementProgress(min(s.dailyWins, 1), 1) },

        // ==================== MECHANICS ====================
        AchievementDef("a_liberty", false, "", "Lady Liberty", "Clear Statue of Liberty", "pan", "steel", "Stainless Steel", "Mechanics") { s ->
            val i = LevelsCatalog.indexOfName("Statue of Liberty")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("a_moving", false, "", "Motion Rider", "Clear a moving/rotating level", "pan", "teal", "Non-Stick Teal", "Mechanics") { s -> AchievementProgress(min(s.movingWins, 1), 1) },
        AchievementDef("a_slick", false, "", "Smooth Operator", "Clear a slick glass/ice level", "pan", "rosegold", "Rose Gold Pan", "Mechanics") { s -> AchievementProgress(min(s.slickWins, 1), 1) },
        AchievementDef("a_wind", false, "", "Against the Wind", "Clear a wind/fan level", "pan", "rainbow", "Party Rainbow", "Mechanics") { s -> AchievementProgress(min(s.windWins, 1), 1) },
        AchievementDef("a_bh", false, "", "Event Horizon", "Beat A Black Hole level", "food", "galaxy_egg", "Galaxy Egg", "Mechanics") { s -> AchievementProgress(min(s.blackHoleWins, 1), 1) },
        AchievementDef("a_portals10", false, "", "Portal Hopper", "Warp through 10 Portals", "food", "portal_tart", "Quantum Tart", "Mechanics") { s -> AchievementProgress(min(s.portalsUsed, 10), 10) },
        AchievementDef("a_glass5", false, "", "Glass Breaker", "Shatter 5 Breakable Glass panes", "none", "", "Shard Emblem", "Mechanics") { s -> AchievementProgress(min(s.glassBroken, 5), 5) },
        AchievementDef("a_bumpers10", false, "", "Pinball Chef", "Bank off 10 Bumper Pads", "none", "", "Arcade Bumper Emblem", "Mechanics") { s -> AchievementProgress(min(s.bumpersHit, 10), 10) },
        AchievementDef("a_conveyor3", false, "", "Belt Master", "Win 3 Conveyor Belt levels", "none", "", "Express Belt Emblem", "Mechanics") { s -> AchievementProgress(min(s.conveyorWins, 3), 3) },

        // ==================== COLLECTION ====================
        AchievementDef("a_custom1", false, "", "Level Architect", "Build & beat a Custom Level", "food", "donut", "Pink Sprinkles", "Collection") { s -> AchievementProgress(min(s.customWins, 1), 1) },
        AchievementDef("a_community1", false, "", "Community Chef", "Share a level with the Community", "pan", "community_forge", "Creator's Forge", "Collection") { s -> AchievementProgress(min(s.communityUploads, 1), 1) },
        AchievementDef("a_art10", false, "", "Art Connoisseur", "Clear 10 Art & Pop Culture levels", "pan", "sakura", "Sakura Blossom", "Collection") { s -> AchievementProgress(min(countCat(s, "Art"), 10), 10) },
        AchievementDef("a_space10", false, "", "Astronaut Chef", "Clear 10 Landmarks & Space levels", "pan", "nebula", "Galactic Nebula", "Collection") { s -> AchievementProgress(min(countCat(s, "Space"), 10), 10) },
        AchievementDef("a_meta10", false, "", "Fourth Wall", "Clear 10 Meta & Abstract levels", "pan", "pixel", "8-Bit Pixel Pan", "Collection") { s -> AchievementProgress(min(countCat(s, "Meta"), 10), 10) },
        AchievementDef("a_animals", false, "", "Animal Whisperer", "Clear 5 Animal levels", "none", "", "Safari Badge", "Collection") { s -> AchievementProgress(min(countCat(s, "Animals"), 5), 5) },
        AchievementDef("a_wheel1", false, "", "Lucky Spinner", "Spin a Drop Box Wheel", "none", "", "Spinner Badge", "Collection") { s -> AchievementProgress(min(s.wheelSpins, 1), 1) },
        AchievementDef("a_wheel10", false, "", "High Roller", "Spin 10 Drop Box Wheels", "none", "", "VIP Badge", "Collection") { s -> AchievementProgress(min(s.wheelSpins, 10), 10) },
        AchievementDef("a_col20", false, "", "Trophy Collector", "Unlock 20 achievements", "pan", "diamond", "Royal Diamond", "Collection") { s ->
            AchievementProgress(min(s.unlockedAchievements.count { it != "a_col20" && it != "a_col35" }, 20), 20)
        },
        AchievementDef("a_col35", false, "", "Grand Master Chef", "Unlock 35 achievements", "pan", "masterpiece", "Chef's Masterpiece", "Collection") { s ->
            AchievementProgress(min(s.unlockedAchievements.count { it != "a_col35" }, 35), 35)
        },

        // ==================== SECRET (12) ====================
        AchievementDef("s_stubborn", true, "Never give up on a tricky flip...", "Stubborn Flipper", "Win a level after 10+ flips", "food", "rainbow_toast", "Rainbow Toast", "Secret") { s -> AchievementProgress(min(s.stubbornWins, 1), 1) },
        AchievementDef("s_skyhigh", true, "Launch your food to the stratosphere!", "To The Moon!", "Send food above the top ceiling", "pan", "invisible", "Invisible Glass", "Secret") { s -> AchievementProgress(min(s.skyHighFlips, 1), 1) },
        AchievementDef("s_streak5", true, "Five flawless flips in a row...", "Unstoppable Streak", "Get 5 First-Try wins in a row", "none", "", "Hot Streak Badge", "Secret") { s -> AchievementProgress(min(s.bestFirstStreak, 5), 5) },
        AchievementDef("s_airtime", true, "Spend a whole minute airborne.", "Frequent Flyer", "Accumulate 60s of food air time", "none", "", "Aviator Badge", "Secret") { s -> AchievementProgress(min(s.airTime.toInt(), 60), 60) },
        AchievementDef("s_flips500", true, "Your wrist must be made of steel.", "Five Hundred Flips", "Flip 500 times total", "none", "", "Iron Wrist Badge", "Secret") { s -> AchievementProgress(min(s.totalFlips, 500), 500) },
        AchievementDef("s_daily3", true, "Come back three days in a row.", "Daily Devotee", "Reach a 3-day Daily streak", "none", "", "Calendar Badge", "Secret") { s -> AchievementProgress(min(s.dailyStreak, 3), 3) },
        AchievementDef("s_photo", true, "Bring your own photo into the kitchen.", "Photo Finish", "Upload a photo in Level Creator", "none", "", "Camera Badge", "Secret") { s -> AchievementProgress(min(s.photoUploads, 1), 1) },
        AchievementDef("s_monalisa", true, "Put breakfast on a Renaissance smile.", "Fine Dining Art", "Clear the Mona Lisa level", "none", "", "Louvre Badge", "Secret") { s ->
            val i = LevelsCatalog.indexOfName("Mona Lisa")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("s_bill", true, "Check, please!", "Tip Included", "Clear The Bill level", "none", "", "Receipt Badge", "Secret") { s ->
            val i = LevelsCatalog.indexOfName("The Bill")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("s_kevin", true, "Six degrees of crispy breakfast.", "Six Degrees", "Clear the Kevin Bacon level", "none", "", "Hollywood Badge", "Secret") { s ->
            val i = LevelsCatalog.indexOfName("Kevin Bacon")
            AchievementProgress(if (i >= 0 && s.cleared[i] == true) 1 else 0, 1)
        },
        AchievementDef("s_lowg", true, "One small flip for a chef...", "Lunar Landing", "Clear a Low-Gravity space level", "none", "", "Moon Badge", "Secret") { s -> AchievementProgress(min(s.lowGWins, 1), 1) },
        AchievementDef("s_foodie", true, "Fill your pantry with 20 foods.", "Full Pantry", "Unlock 20 different foods", "none", "", "Pantry Badge", "Secret") { s -> AchievementProgress(min(s.unlockedFood.size, 20), 20) }
    )
}
