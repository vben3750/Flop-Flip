package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.Vec2
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.flopFlipStore by preferencesDataStore(name = "flop_flip_save_v1")

class SaveRepository(private val context: Context) {

    private val KEY_SAVE_JSON = stringPreferencesKey("save_json")

    suspend fun load(): GameSaveState {
        return try {
            val prefs = context.flopFlipStore.data.first()
            val raw = prefs[KEY_SAVE_JSON] ?: return GameSaveState()
            decode(raw)
        } catch (_: Throwable) {
            GameSaveState()
        }
    }

    suspend fun save(state: GameSaveState) {
        try {
            val encoded = encode(state)
            context.flopFlipStore.edit { prefs ->
                prefs[KEY_SAVE_JSON] = encoded
            }
        } catch (_: Throwable) {
        }
    }

    suspend fun clearAll() {
        try {
            context.flopFlipStore.edit { prefs ->
                prefs.clear()
            }
        } catch (_: Throwable) {
        }
    }

    private fun encode(s: GameSaveState): String {
        val root = JSONObject()
        val clearedObj = JSONObject()
        s.cleared.forEach { (k, v) -> if (v) clearedObj.put(k.toString(), true) }
        root.put("cleared", clearedObj)

        val bestObj = JSONObject()
        s.levelBestFlips.forEach { (k, v) -> bestObj.put(k.toString(), v) }
        root.put("levelBestFlips", bestObj)

        val starsObj = JSONObject()
        s.levelStars.forEach { (k, v) -> starsObj.put(k.toString(), v) }
        root.put("levelStars", starsObj)

        root.put("highestUnlocked", s.highestUnlocked)
        root.put("unlockAll", s.unlockAll)
        root.put("totalFlips", s.totalFlips)
        root.put("firstTryWins", s.firstTryWins)
        root.put("curFirstStreak", s.curFirstStreak)
        root.put("bestFirstStreak", s.bestFirstStreak)
        root.put("curTrickStreak", s.curTrickStreak)
        root.put("bestTrickStreak", s.bestTrickStreak)
        root.put("bestTrickScore", s.bestTrickScore)
        root.put("totalTrickPoints", s.totalTrickPoints)
        root.put("endlessBestStage", s.endlessBestStage)
        root.put("endlessBestScore", s.endlessBestScore)
        root.put("movingWins", s.movingWins)
        root.put("slickWins", s.slickWins)
        root.put("windWins", s.windWins)
        root.put("lowGWins", s.lowGWins)
        root.put("blackHoleWins", s.blackHoleWins)
        root.put("portalsUsed", s.portalsUsed)
        root.put("glassBroken", s.glassBroken)
        root.put("bumpersHit", s.bumpersHit)
        root.put("conveyorWins", s.conveyorWins)
        root.put("communityUploads", s.communityUploads)
        root.put("dailyWins", s.dailyWins)
        root.put("dailyStreak", s.dailyStreak)
        root.put("lastDailyDate", s.lastDailyDate)
        root.put("customWins", s.customWins)
        root.put("wheelSpins", s.wheelSpins)
        root.put("stubbornWins", s.stubbornWins)
        root.put("skyHighFlips", s.skyHighFlips)
        root.put("photoUploads", s.photoUploads)
        root.put("airTime", s.airTime.toDouble())
        root.put("foodBoxes", s.foodBoxes)
        root.put("panBoxes", s.panBoxes)
        root.put("claimedFoodMilestones", s.claimedFoodMilestones)
        root.put("claimedPanMilestones", s.claimedPanMilestones)
        root.put("unlockedFood", JSONArray(s.unlockedFood.toList()))
        root.put("unlockedPan", JSONArray(s.unlockedPan.toList()))
        root.put("unlockedAchievements", JSONArray(s.unlockedAchievements.toList()))
        root.put("equippedFood", s.equippedFood)
        root.put("equippedPan", s.equippedPan)
        root.put("muted", s.muted)
        root.put("customEnv", s.customEnv)

        val shapesArr = JSONArray()
        for (sh in s.customShapes) {
            val so = JSONObject()
            so.put("type", sh.type)
            so.put("mat", sh.mat)
            so.put("aux", sh.aux.toDouble())
            val polyArr = JSONArray()
            for (pt in sh.poly) {
                val pa = JSONArray()
                pa.put(pt.x.toDouble())
                pa.put(pt.y.toDouble())
                polyArr.put(pa)
            }
            so.put("poly", polyArr)
            shapesArr.put(so)
        }
        root.put("customShapes", shapesArr)

        val portalsArr = JSONArray()
        for (p in s.customPortals) {
            val po = JSONObject()
            po.put("x1", p.x1.toDouble())
            po.put("y1", p.y1.toDouble())
            po.put("x2", p.x2.toDouble())
            po.put("y2", p.y2.toDouble())
            portalsArr.put(po)
        }
        root.put("customPortals", portalsArr)

        val opts = JSONObject().apply {
            put("theme", s.opts.theme)
            put("particles", s.opts.particles)
            put("shake", s.opts.shake)
            put("trail", s.opts.trail)
            put("dragAim", s.opts.dragAim)
            put("haptics", s.opts.haptics)
            put("powerScale", s.opts.powerScale.toDouble())
            put("chargeSpeed", s.opts.chargeSpeed.toDouble())
            put("aimMode", s.opts.aimMode)
            put("slowMo", s.opts.slowMo)
            put("highContrast", s.opts.highContrast)
            put("largeHud", s.opts.largeHud)
            put("homeTimeMode", s.opts.homeTimeMode)
            put("homeScene", s.opts.homeScene)
            put("homeFloating", s.opts.homeFloating)
            put("volMaster", s.opts.volMaster.toDouble())
            put("volMusic", s.opts.volMusic.toDouble())
            put("volFoodSfx", s.opts.volFoodSfx.toDouble())
            put("volModelSfx", s.opts.volModelSfx.toDouble())
            put("volChargeSfx", s.opts.volChargeSfx.toDouble())
            put("volUiSfx", s.opts.volUiSfx.toDouble())
        }
        root.put("opts", opts)
        return root.toString()
    }

    private fun decode(raw: String): GameSaveState {
        val r = JSONObject(raw)
        val cleared = mutableMapOf<Int, Boolean>()
        r.optJSONObject("cleared")?.let { obj ->
            obj.keys().forEach { k ->
                k.toIntOrNull()?.let { idx -> if (obj.optBoolean(k)) cleared[idx] = true }
            }
        }
        val best = mutableMapOf<Int, Int>()
        r.optJSONObject("levelBestFlips")?.let { obj ->
            obj.keys().forEach { k ->
                k.toIntOrNull()?.let { idx -> best[idx] = obj.optInt(k, 1) }
            }
        }
        val stars = mutableMapOf<Int, Int>()
        r.optJSONObject("levelStars")?.let { obj ->
            obj.keys().forEach { k ->
                k.toIntOrNull()?.let { idx -> stars[idx] = obj.optInt(k, 1).coerceIn(1, 3) }
            }
        }
        // Backfill stars for existing cleared levels on upgrade to v3.0
        for ((idx, isCleared) in cleared) {
            if (isCleared && idx !in stars) {
                val bf = best[idx] ?: 2
                stars[idx] = when {
                    bf <= 1 -> 3
                    bf <= 3 -> 2
                    else -> 1
                }
            }
        }

        fun JSONArray?.toStringSet(defaultVal: Set<String>): Set<String> {
            if (this == null) return defaultVal
            val out = mutableSetOf<String>()
            for (i in 0 until length()) out.add(optString(i))
            return out.ifEmpty { defaultVal }
        }
        val shapes = mutableListOf<CreatorShape>()
        r.optJSONArray("customShapes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val so = arr.optJSONObject(i) ?: continue
                val polyArr = so.optJSONArray("poly") ?: continue
                val pts = mutableListOf<Vec2>()
                for (j in 0 until polyArr.length()) {
                    val pa = polyArr.optJSONArray(j) ?: continue
                    pts.add(Vec2(pa.optDouble(0).toFloat(), pa.optDouble(1).toFloat()))
                }
                if (pts.size >= 3) {
                    shapes.add(
                        CreatorShape(
                            type = so.optString("type", "block"),
                            poly = pts,
                            mat = so.optString("mat", "normal"),
                            aux = so.optDouble("aux", 0.0).toFloat()
                        )
                    )
                }
            }
        }
        val portals = mutableListOf<CreatorPortal>()
        r.optJSONArray("customPortals")?.let { arr ->
            for (i in 0 until arr.length()) {
                val po = arr.optJSONObject(i) ?: continue
                portals.add(
                    CreatorPortal(
                        x1 = po.optDouble("x1", 160.0).toFloat(),
                        y1 = po.optDouble("y1", 320.0).toFloat(),
                        x2 = po.optDouble("x2", 300.0).toFloat(),
                        y2 = po.optDouble("y2", 380.0).toFloat()
                    )
                )
            }
        }
        val o = r.optJSONObject("opts")
        val opts = GameOptions(
            theme = o?.optString("theme", "clean") ?: "clean",
            particles = o?.optString("particles", "high") ?: "high",
            shake = o?.optBoolean("shake", true) ?: true,
            trail = o?.optBoolean("trail", true) ?: true,
            dragAim = o?.optBoolean("dragAim", false) ?: false,
            haptics = o?.optBoolean("haptics", true) ?: true,
            powerScale = (o?.optDouble("powerScale", 1.0) ?: 1.0).toFloat(),
            chargeSpeed = (o?.optDouble("chargeSpeed", 1.0) ?: 1.0).toFloat(),
            aimMode = o?.optString("aimMode", "short") ?: "short",
            slowMo = o?.optBoolean("slowMo", false) ?: false,
            highContrast = o?.optBoolean("highContrast", false) ?: false,
            largeHud = o?.optBoolean("largeHud", false) ?: false,
            homeTimeMode = o?.optString("homeTimeMode", "auto") ?: "auto",
            homeScene = o?.optString("homeScene", "kitchen") ?: "kitchen",
            homeFloating = o?.optBoolean("homeFloating", true) ?: true,
            volMaster = (o?.optDouble("volMaster", 0.85) ?: 0.85).toFloat().coerceIn(0f, 1f),
            volMusic = (o?.optDouble("volMusic", 0.42) ?: 0.42).toFloat().coerceIn(0f, 1f),
            volFoodSfx = (o?.optDouble("volFoodSfx", 0.85) ?: 0.85).toFloat().coerceIn(0f, 1f),
            volModelSfx = (o?.optDouble("volModelSfx", 0.90) ?: 0.90).toFloat().coerceIn(0f, 1f),
            volChargeSfx = (o?.optDouble("volChargeSfx", 0.28) ?: 0.28).toFloat().coerceIn(0f, 1f),
            volUiSfx = (o?.optDouble("volUiSfx", 0.72) ?: 0.72).toFloat().coerceIn(0f, 1f)
        )

        return GameSaveState(
            cleared = cleared,
            levelBestFlips = best,
            levelStars = stars,
            highestUnlocked = r.optInt("highestUnlocked", 0),
            unlockAll = r.optBoolean("unlockAll", false),
            totalFlips = r.optInt("totalFlips", 0),
            firstTryWins = r.optInt("firstTryWins", 0),
            curFirstStreak = r.optInt("curFirstStreak", 0),
            bestFirstStreak = r.optInt("bestFirstStreak", 0),
            curTrickStreak = r.optInt("curTrickStreak", 0),
            bestTrickStreak = r.optInt("bestTrickStreak", 0),
            bestTrickScore = r.optInt("bestTrickScore", 0),
            totalTrickPoints = r.optInt("totalTrickPoints", 0),
            endlessBestStage = r.optInt("endlessBestStage", 0),
            endlessBestScore = r.optInt("endlessBestScore", 0),
            movingWins = r.optInt("movingWins", 0),
            slickWins = r.optInt("slickWins", 0),
            windWins = r.optInt("windWins", 0),
            lowGWins = r.optInt("lowGWins", 0),
            blackHoleWins = r.optInt("blackHoleWins", 0),
            portalsUsed = r.optInt("portalsUsed", 0),
            glassBroken = r.optInt("glassBroken", 0),
            bumpersHit = r.optInt("bumpersHit", 0),
            conveyorWins = r.optInt("conveyorWins", 0),
            communityUploads = r.optInt("communityUploads", 0),
            dailyWins = r.optInt("dailyWins", 0),
            dailyStreak = r.optInt("dailyStreak", 0),
            lastDailyDate = r.optString("lastDailyDate", ""),
            customWins = r.optInt("customWins", 0),
            wheelSpins = r.optInt("wheelSpins", 0),
            stubbornWins = r.optInt("stubbornWins", 0),
            skyHighFlips = r.optInt("skyHighFlips", 0),
            photoUploads = r.optInt("photoUploads", 0),
            airTime = r.optDouble("airTime", 0.0).toFloat(),
            foodBoxes = r.optInt("foodBoxes", 0),
            panBoxes = r.optInt("panBoxes", 0),
            claimedFoodMilestones = r.optInt("claimedFoodMilestones", 0),
            claimedPanMilestones = r.optInt("claimedPanMilestones", 0),
            unlockedFood = r.optJSONArray("unlockedFood").toStringSet(setOf("bacon")),
            unlockedPan = r.optJSONArray("unlockedPan").toStringSet(setOf("cast_iron")),
            unlockedAchievements = r.optJSONArray("unlockedAchievements").toStringSet(emptySet()),
            equippedFood = r.optString("equippedFood", "bacon"),
            equippedPan = r.optString("equippedPan", "cast_iron"),
            muted = r.optBoolean("muted", false),
            customShapes = shapes,
            customPortals = portals,
            customEnv = r.optString("customEnv", "none"),
            opts = opts
        )
    }
}
