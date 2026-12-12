package com.example.game

import com.example.data.FoodSkin
import com.example.data.FoodState
import com.example.data.GameMode
import com.example.data.GameOptions
import com.example.data.SkinsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AllLevelsPhysicsTrialTest {

    private fun isConvex(poly: List<Vec2>): Boolean {
        if (poly.size < 3) return false
        var sign = 0
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[(i + 1) % poly.size]
            val c = poly[(i + 2) % poly.size]
            val cross = (b.x - a.x) * (c.y - b.y) - (b.y - a.y) * (c.x - b.x)
            if (abs(cross) > 1e-3f) {
                val s = if (cross > 0f) 1 else -1
                if (sign == 0) sign = s else if (s != sign) return false
            }
        }
        return true
    }

    private fun simulateLevel(lvl: LevelDef, power: Float, t0: Float = 0f): Pair<Boolean, FlipTrickMetrics?> {
        var won = false
        var winMetrics: FlipTrickMetrics? = null
        val callbacks = object : PhysicsCallbacks {
            override fun onFlip(power: Float) {}
            override fun onChargeTick(stepIndex: Int) {}
            override fun onChargeCancelled() {}
            override fun onImpact(intensity: Float, material: String, food: FoodSkin, surface: String, modelKey: String) {}
            override fun onGlassBroken() {}
            override fun onBumperHit() {}
            override fun onTrampolineHit() {}
            override fun onPortalUsed() {}
            override fun onFloorMiss() {}
            override fun onSkyHigh() {}
            override fun onLevelWin(tricks: FlipTrickMetrics) {
                won = true
                winMetrics = tricks
            }
            override fun onAddAirTime(dt: Float) {}
        }
        val engine = PhysicsEngine(callbacks)
        val food = SkinsCatalog.FOOD_SKINS[0]
        val pan = SkinsCatalog.PAN_SKINS[0]
        val opts = GameOptions(particles = "off", shake = false, trail = false, dragAim = false)

        engine.clearEffects()
        engine.resetFoodToPan(food, resetBroken = true)
        engine.simTime = t0
        engine.startCharge(PAN_PIVOT_X + 20f, PAN_PIVOT_Y, opts, hitModelOnDown = false)
        engine.chargePower = power
        engine.releaseCharge(opts, pan)

        for (frame in 0 until 460) {
            engine.stepRealTime(FRAME_DT, GameMode.PLAYING, lvl, food, pan, opts)
            if (won || engine.foodState == FoodState.RESPAWNING) break
        }
        return won to winMetrics
    }

    @Test
    fun all340LevelsHaveConvexCollidersAndAreBeatable() {
        val levels = LevelsCatalog.LEVELS
        assertEquals("Expected 340 campaign levels", 340, levels.size)

        val concave = mutableListOf<String>()
        for (i in levels.indices) {
            val lvl = levels[i]
            lvl.colliders.forEachIndexed { ci, col ->
                if (!isConvex(col.localPoly)) {
                    concave.add("#${i + 1} ${lvl.name} col[$ci]")
                }
            }
        }
        assertTrue("Found concave colliders: $concave", concave.isEmpty())

        val failedLevels = mutableListOf<String>()
        val mechBypassed = mutableListOf<String>()

        for (i in levels.indices) {
            val lvl = levels[i]
            val hasB = lvl.colliders.any { it.bumperImpulse > 0f }
            val hasT = lvl.colliders.any { it.trampolineMul > 0f }
            val hasC = lvl.colliders.any { it.conveyorSpeed != 0f }
            val hasG = lvl.colliders.any { it.breakable }
            val hasP = lvl.portals.isNotEmpty()
            val hasMech = hasB || hasT || hasC || hasG || hasP

            var anyWin = false
            var mechWin = false

            // Coarse sweep first at t0 = 0
            var p = 0.06f
            while (p <= 1.001f) {
                val (w, m) = simulateLevel(lvl, p.coerceAtMost(1f), 0f)
                if (w) {
                    anyWin = true
                    if (!hasMech || (m != null &&
                            (!hasB || m.hitBumper) &&
                            (!hasT || m.hitTrampoline) &&
                            (!hasC || m.rodeConveyor) &&
                            (!hasG || m.brokeGlass) &&
                            (!hasP || m.usedPortal))
                    ) {
                        mechWin = true
                        break
                    }
                }
                p += 0.02f
            }

            // If still not won (e.g., moving/timed obstacle), try fine sweep + launch timing offsets
            if (!mechWin) {
                val timings = floatArrayOf(0f, 0.5f, 1.0f, 1.5f, 2.0f)
                outer@ for (t0 in timings) {
                    var pf = 0.05f
                    while (pf <= 1.001f) {
                        val (w, m) = simulateLevel(lvl, pf.coerceAtMost(1f), t0)
                        if (w) {
                            anyWin = true
                            if (!hasMech || (m != null &&
                                    (!hasB || m.hitBumper) &&
                                    (!hasT || m.hitTrampoline) &&
                                    (!hasC || m.rodeConveyor) &&
                                    (!hasG || m.brokeGlass) &&
                                    (!hasP || m.usedPortal))
                            ) {
                                mechWin = true
                                break@outer
                            }
                        }
                        pf += 0.01f
                    }
                }
            }

            if (!anyWin) {
                failedLevels.add("#${i + 1} ${lvl.name}")
            } else if (hasMech && !mechWin) {
                mechBypassed.add("#${i + 1} ${lvl.name}")
            }
        }

        assertTrue("Unbeatable Android levels: $failedLevels", failedLevels.isEmpty())
        assertTrue("Mechanic-bypassed Android levels: $mechBypassed", mechBypassed.isEmpty())
    }
}
