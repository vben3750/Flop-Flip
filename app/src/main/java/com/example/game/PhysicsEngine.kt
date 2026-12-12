package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.FoodSkin
import com.example.data.FoodState
import com.example.data.GameMode
import com.example.data.GameOptions
import com.example.data.PanSkin
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

const val NUM_NODES = 6
const val NODE_RADIUS = 5.2f
const val SUBSTEPS = 6
const val FRAME_DT = 1f / 60f
const val SUB_DT = FRAME_DT / SUBSTEPS
const val CHARGE_DURATION = 1.25f
const val SETTLE_TOTAL_TIME = 1.55f
const val PAN_PIVOT_X = 82f
const val PAN_PIVOT_Y = 532f

private val BASE_GRAVITY_SUB = 0.32f / (SUBSTEPS * SUBSTEPS)
private val AIR_DRAG_SUB = 0.996f.pow(1f / SUBSTEPS)
private val BOUNCE_THRESH_SUB = 1.65f / SUBSTEPS

class VerletNode(
    var x: Float,
    var y: Float,
    var ox: Float,
    var oy: Float,
    var onAnySolid: Boolean = false,
    var relSpeed: Float = 0f
)

class ConfettiParticle(
    var x: Float, var y: Float, var vx: Float, var vy: Float,
    val size: Float, var rot: Float, val vrot: Float, val color: Color, var life: Float
)

class WindParticle(var x: Float, val y: Float, val len: Float, val speed: Float)

class SplashParticle(
    var x: Float, var y: Float, var vx: Float, var vy: Float,
    val r: Float, val color: Color, val shape: String, var life: Float, val maxLife: Float
)

class SplatMark(val x: Float, val y: Float, val r: Float, val color: Color, var life: Float, val maxLife: Float)

class TrailDot(val x: Float, val y: Float, var life: Float, val color: Color)

class FloatingPop(
    var x: Float,
    var y: Float,
    var vy: Float,
    val text: String,
    val color: Color,
    var life: Float,
    val maxLife: Float
)

data class FlipTrickMetrics(
    val totalRotationRad: Float,
    val minAirY: Float,
    val usedPortal: Boolean,
    val hitBumper: Boolean,
    val hitTrampoline: Boolean,
    val brokeGlass: Boolean,
    val rodeConveyor: Boolean
)

interface PhysicsCallbacks {
    fun onFlip(power: Float)
    fun onChargeTick(stepIndex: Int)
    fun onChargeCancelled()
    fun onImpact(intensity: Float, material: String, food: FoodSkin, surface: String, modelKey: String)
    fun onGlassBroken()
    fun onBumperHit()
    fun onTrampolineHit()
    fun onPortalUsed()
    fun onFloorMiss()
    fun onSkyHigh()
    fun onLevelWin(tricks: FlipTrickMetrics)
    fun onAddAirTime(dt: Float)
}

/**
 * Reusable flat-array polygon buffer to avoid per-substep object/list allocations.
 */
private class ActiveColliderCache {
    var col: ColliderDef? = null
    var hasTransform: Boolean = false
    var prevX: Float = 0f
    var prevY: Float = 0f
    var prevAngle: Float = 0f
    var curX: Float = 0f
    var curY: Float = 0f
    var curAngle: Float = 0f
    var count: Int = 0
    var xs: FloatArray = FloatArray(16)
    var ys: FloatArray = FloatArray(16)

    fun ensureCapacity(n: Int) {
        if (xs.size < n) {
            xs = FloatArray(n)
            ys = FloatArray(n)
        }
    }
}

class PhysicsEngine(private val callbacks: PhysicsCallbacks) {

    val nodes: ArrayList<VerletNode> = ArrayList(NUM_NODES)
    val confetti: ArrayList<ConfettiParticle> = ArrayList(64)
    val windParticles: ArrayList<WindParticle> = ArrayList(32)
    val splashParticles: ArrayList<SplashParticle> = ArrayList(64)
    val splatMarks: ArrayList<SplatMark> = ArrayList(32)
    val flightTrail: ArrayList<TrailDot> = ArrayList(28)
    val floatingPops: ArrayList<FloatingPop> = ArrayList(16)

    // Mechanic runtime state (reset cleanly per attempt)
    val brokenColliders: MutableSet<Int> = mutableSetOf()
    val crackedColliders: MutableSet<Int> = mutableSetOf()
    val bumperFlashTimers: MutableMap<Int, Float> = mutableMapOf()

    private val colliderCache: ArrayList<ActiveColliderCache> = ArrayList(16)
    private var subAccumulator: Float = 0f
    private var trailEmitTimer: Float = 0f
    private var windEmitTimer: Float = 0f
    private var lastChargeStep: Int = -1
    private var portalCooldown: Float = 0f
    private var bumperCooldown: Float = 0f
    private var trampolineCooldown: Float = 0f

    // Per-flip trick shot tracking
    private var prevFoodAngle: Float = 0f
    private var hasPrevFoodAngle: Boolean = false
    private var flipTotalRotationRad: Float = 0f
    private var minAirY: Float = WORLD_H
    private var usedPortalThisFlip: Boolean = false
    private var hitBumperThisFlip: Boolean = false
    private var hitTrampolineThisFlip: Boolean = false
    private var brokeGlassThisFlip: Boolean = false
    private var rodeConveyorThisFlip: Boolean = false

    // Physical tactile animation states (pan recoil + food squash/stretch)
    var panRecoilX: Float = 0f
    var panRecoilY: Float = 0f
    var panRecoilVelX: Float = 0f
    var panRecoilVelY: Float = 0f
    var foodSquash: Float = 0f
    var foodSquashVel: Float = 0f

    // Drag-to-aim & cancel zone state
    var isDragAimActive: Boolean = false
    var dragAnchorX: Float = PAN_PIVOT_X + 36f
    var dragAnchorY: Float = PAN_PIVOT_Y
    var dragCurX: Float = PAN_PIVOT_X + 36f
    var dragCurY: Float = PAN_PIVOT_Y
    var aimAngleOffset: Float = 0f
    var inCancelZone: Boolean = false

    var interactBoost: Float = 0f
    var modelToggled: Boolean = false

    var panAngle: Float = -0.07f
    var panFlickTimer: Float = 0f
    var isCharging: Boolean = false
    var chargePower: Float = 0f
    var foodState: FoodState = FoodState.ON_PAN
    var respawnTimer: Float = 0f
    var settleTimer: Float = 0f
    var simTime: Float = 0f
    var plopCooldown: Float = 0f
    var shakeTimer: Float = 0f
    var shakeMag: Float = 0f

    fun clearEffects() {
        confetti.clear()
        windParticles.clear()
        splashParticles.clear()
        splatMarks.clear()
        flightTrail.clear()
        floatingPops.clear()
        brokenColliders.clear()
        crackedColliders.clear()
        bumperFlashTimers.clear()
        interactBoost = 0f
        modelToggled = false
        lastChargeStep = -1
        shakeTimer = 0f
        simTime = 0f
        subAccumulator = 0f
        panRecoilX = 0f
        panRecoilY = 0f
        panRecoilVelX = 0f
        panRecoilVelY = 0f
        foodSquash = 0f
        foodSquashVel = 0f
        bufferedPressActive = false
        pendingModelTap = false
        hasDraggedInAim = false
        chargeElapsedSec = 0f
        maxDragDist = 0f
        resetFlipTricks()
    }

    private fun resetFlipTricks() {
        hasPrevFoodAngle = false
        flipTotalRotationRad = 0f
        minAirY = WORLD_H
        usedPortalThisFlip = false
        hitBumperThisFlip = false
        hitTrampolineThisFlip = false
        brokeGlassThisFlip = false
        rodeConveyorThisFlip = false
        portalCooldown = 0f
        bumperCooldown = 0f
        trampolineCooldown = 0f
    }

    fun resetFoodToPan(fdef: FoodSkin, resetBroken: Boolean = true) {
        nodes.clear()
        val baseX = PAN_PIVOT_X + 18f
        val baseY = PAN_PIVOT_Y - 10f
        for (i in 0 until NUM_NODES) {
            val nx = baseX + i * fdef.segLen
            val ny = baseY - sin((i.toFloat() / (NUM_NODES - 1)) * PI.toFloat()) * 2.5f
            nodes.add(VerletNode(nx, ny, nx, ny))
        }
        foodState = FoodState.ON_PAN
        settleTimer = 0f
        isCharging = false
        isDragAimActive = false
        inCancelZone = false
        chargePower = 0f
        aimAngleOffset = 0f
        lastChargeStep = -1
        panAngle = -0.07f
        panFlickTimer = 0f
        subAccumulator = 0f
        foodSquash = 0f
        foodSquashVel = 0f
        if (resetBroken) {
            brokenColliders.clear()
            crackedColliders.clear()
        }
        resetFlipTricks()
    }

    // Non-blocking quick-tap model interaction & respawn press buffering
    private var chargeElapsedSec: Float = 0f
    private var maxDragDist: Float = 0f
    private var hasDraggedInAim: Boolean = false
    private var pendingModelTap: Boolean = false
    private var pendingTapX: Float = 0f
    private var pendingTapY: Float = 0f
    private var bufferedPressActive: Boolean = false
    private var bufferedPressX: Float = 0f
    private var bufferedPressY: Float = 0f

    fun startCharge(wx: Float, wy: Float, opts: GameOptions, hitModelOnDown: Boolean = false) {
        if (foodState == FoodState.RESPAWNING) {
            // Buffer player's press during short 0.34s respawn so throwing feels instant
            bufferedPressActive = true
            bufferedPressX = wx
            bufferedPressY = wy
            pendingModelTap = false
            return
        }
        if (foodState != FoodState.ON_PAN) return
        bufferedPressActive = false
        isCharging = true
        isDragAimActive = opts.dragAim
        inCancelZone = false
        dragAnchorX = wx
        dragAnchorY = wy
        dragCurX = wx
        dragCurY = wy
        aimAngleOffset = 0f
        chargeElapsedSec = 0f
        maxDragDist = 0f
        hasDraggedInAim = false
        pendingModelTap = hitModelOnDown
        pendingTapX = wx
        pendingTapY = wy
        chargePower = if (opts.dragAim) 0.22f else 0f
        lastChargeStep = -1
    }

    fun updateChargePointer(wx: Float, wy: Float, opts: GameOptions) {
        if (bufferedPressActive) {
            bufferedPressX = wx
            bufferedPressY = wy
            if (foodState == FoodState.ON_PAN) {
                startCharge(wx, wy, opts, hitModelOnDown = false)
            }
            return
        }
        if (!isCharging || foodState != FoodState.ON_PAN) return
        dragCurX = wx
        dragCurY = wy

        val pullX = dragAnchorX - wx
        val pullY = dragAnchorY - wy
        val dist = hypot(pullX, pullY)
        if (dist > maxDragDist) maxDragDist = dist
        if (maxDragDist > 14f) pendingModelTap = false

        if (opts.dragAim) {
            if (dist > 12f) {
                hasDraggedInAim = true
                // Smoothly map drag distance (12..155 world px) to power (0.14..1.0)
                chargePower = ((dist - 8f) / 147f).coerceIn(0.14f, 1.0f)
                // Support BOTH slingshot pull-back (dragging downward) AND direct aim (dragging upward-right)
                val rawAngle = if (wy > dragAnchorY + 8f) {
                    // Slingshot pull-back: pulling down-left launches up-right smoothly
                    val aimDx = pullX.coerceAtLeast(16f)
                    val aimDy = pullY.coerceAtMost(-18f)
                    atan2(aimDy, aimDx)
                } else {
                    // Direct aim: dragging up-right aims toward the finger direction
                    val aimDx = (wx - dragAnchorX).coerceAtLeast(16f)
                    val aimDy = (wy - dragAnchorY).coerceAtMost(-18f)
                    atan2(aimDy, aimDx)
                }
                val baseAngle = -1.16f
                aimAngleOffset = (rawAngle - baseAngle).coerceIn(-0.36f, 0.48f)
                panAngle = -0.07f + chargePower * 0.34f
                val stepIdx = (chargePower * 8f).toInt().coerceIn(0, 7)
                if (stepIdx > lastChargeStep) {
                    lastChargeStep = stepIdx
                    callbacks.onChargeTick(stepIdx)
                } else if (stepIdx < lastChargeStep) {
                    lastChargeStep = stepIdx
                }
            }
        }
    }

    fun shouldTriggerModelTapOnRelease(): Boolean {
        return isCharging &&
            foodState == FoodState.ON_PAN &&
            pendingModelTap &&
            chargeElapsedSec < 0.22f &&
            maxDragDist < 14f
    }

    fun consumePendingModelTapCoords(): Pair<Float, Float> = pendingTapX to pendingTapY

    fun releaseCharge(opts: GameOptions, panSkin: PanSkin): Boolean {
        bufferedPressActive = false
        if (!isCharging || foodState != FoodState.ON_PAN) {
            cancelCharge(notifyUser = false)
            return false
        }
        val p = max(0.10f, chargePower)
        val angleOff = if (isDragAimActive && hasDraggedInAim) aimAngleOffset else 0f
        isCharging = false
        isDragAimActive = false
        inCancelZone = false
        pendingModelTap = false
        hasDraggedInAim = false
        chargePower = 0f
        aimAngleOffset = 0f
        chargeElapsedSec = 0f
        maxDragDist = 0f
        lastChargeStep = -1
        launchFood(p, angleOff, opts, panSkin)
        return true
    }

    fun cancelCharge(notifyUser: Boolean = false) {
        val wasCharging = isCharging
        bufferedPressActive = false
        isCharging = false
        isDragAimActive = false
        inCancelZone = false
        pendingModelTap = false
        hasDraggedInAim = false
        chargePower = 0f
        aimAngleOffset = 0f
        chargeElapsedSec = 0f
        maxDragDist = 0f
        lastChargeStep = -1
        if (wasCharging && notifyUser) {
            callbacks.onChargeCancelled()
            addFloatingPop(PAN_PIVOT_X + 46f, PAN_PIVOT_Y - 40f, "CANCELED", Color(0xFFEF4444))
        }
    }

    fun computeLaunchVelocity(power: Float, angleOffset: Float, opts: GameOptions, panSkin: PanSkin): Pair<Float, Float> {
        val eased = power.coerceIn(0f, 1f).pow(1.2f) * opts.powerScale * panSkin.powerMul
        val baseVx = 1.95f + eased * 4.75f
        val baseVy = -(5.95f + eased * 9.35f)
        if (abs(angleOffset) < 0.001f) return baseVx to baseVy
        val speed = hypot(baseVx, baseVy)
        val baseAng = atan2(baseVy, baseVx)
        val finalAng = (baseAng + angleOffset).coerceIn(-1.46f, -0.54f)
        return (cos(finalAng) * speed) to (sin(finalAng) * speed)
    }

    fun addFloatingPop(x: Float, y: Float, text: String, color: Color) {
        floatingPops.add(FloatingPop(x.coerceIn(64f, WORLD_W - 64f), y.coerceIn(100f, FLOOR_Y - 24f), -0.85f, text, color, 1.15f, 1.15f))
        if (floatingPops.size > 14) floatingPops.removeAt(0)
    }

    fun hitTestModelBounds(lvl: LevelDef, wx: Float, wy: Float): Boolean {
        if (wx < 155f && wy > 440f) return false
        updateColliderCache(lvl, simTime, simTime)

        for (i in 0 until lvl.colliders.size) {
            if (i in brokenColliders) continue
            val c = colliderCache[i]
            if (c.count <= 0) continue
            var minX = Float.POSITIVE_INFINITY
            var maxX = Float.NEGATIVE_INFINITY
            var minY = Float.POSITIVE_INFINITY
            var maxY = Float.NEGATIVE_INFINITY
            for (j in 0 until c.count) {
                val px = c.xs[j]
                val py = c.ys[j]
                if (px < minX) minX = px
                if (px > maxX) maxX = px
                if (py < minY) minY = py
                if (py > maxY) maxY = py
            }
            if (wx in (minX - 10f)..(maxX + 10f) && wy in (minY - 10f)..(maxY + 10f)) {
                return true
            }
        }
        if (lvl.visual is LevelVisual.Handcrafted) {
            val v = lvl.visual
            if (wx in (v.cx - v.w / 2f - 8f)..(v.cx + v.w / 2f + 8f) && wy in (v.topY - 8f)..(v.topY + v.h + 8f)) {
                return true
            }
        }
        return false
    }

    fun triggerModelInteraction(lvl: LevelDef, wx: Float, wy: Float) {
        interactBoost = 1.0f
        val modelKey = LevelsCatalog.resolveModelKey(lvl)
        if (modelKey == "pause_btn") {
            modelToggled = !modelToggled
        }
        val label = LevelsCatalog.resolveInteractionLabel(lvl, modelToggled)
        val popCol = when {
            modelKey == "pause_btn" && modelToggled -> Color(0xFF10B981)
            modelKey == "pause_btn" -> Color(0xFFF59E0B)
            AnimalModels.isAnimal(modelKey) -> Color(0xFFEC4899)
            else -> Color(0xFF38BDF8)
        }
        addFloatingPop(wx, wy - 14f, label, popCol)
        spawnInteractSparkles(wx, wy, popCol, Color(0xFFFDE047))
    }

    fun hitTestModel(lvl: LevelDef, wx: Float, wy: Float): Boolean {
        if (!hitTestModelBounds(lvl, wx, wy)) return false
        triggerModelInteraction(lvl, wx, wy)
        return true
    }

    private fun spawnInteractSparkles(x: Float, y: Float, c1: Color, c2: Color) {
        for (i in 0 until 8) {
            if (splashParticles.size >= 64) splashParticles.removeAt(0)
            val a = (i / 8f) * PI.toFloat() * 2f + Random.nextFloat() * 0.4f
            val spd = 1.4f + Random.nextFloat() * 2.4f
            splashParticles.add(
                SplashParticle(
                    x = x,
                    y = y,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd - 0.8f,
                    r = 2.4f + Random.nextFloat() * 2.2f,
                    color = if (i % 2 == 0) c1 else c2,
                    shape = "star",
                    life = 0.45f + Random.nextFloat() * 0.25f,
                    maxLife = 0.7f
                )
            )
        }
    }

    private fun spawnGlassShards(x: Float, y: Float) {
        for (i in 0 until 16) {
            if (splashParticles.size >= 64) splashParticles.removeAt(0)
            val a = Random.nextFloat() * PI.toFloat() * 2f
            val spd = 1.8f + Random.nextFloat() * 4.5f
            splashParticles.add(
                SplashParticle(
                    x = x + (Random.nextFloat() - 0.5f) * 24f,
                    y = y + (Random.nextFloat() - 0.5f) * 14f,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd - 1.6f,
                    r = 3.2f + Random.nextFloat() * 3.8f,
                    color = if (i % 2 == 0) Color(0xFFBAE6FD) else Color(0xFFFFFFFF),
                    shape = "rect",
                    life = 0.55f + Random.nextFloat() * 0.35f,
                    maxLife = 0.9f
                )
            )
        }
    }

    private fun spawnPortalBurst(x: Float, y: Float, color: Color) {
        for (i in 0 until 12) {
            if (splashParticles.size >= 64) splashParticles.removeAt(0)
            val a = (i / 12f) * PI.toFloat() * 2f
            val spd = 1.6f + Random.nextFloat() * 2.6f
            splashParticles.add(
                SplashParticle(
                    x = x,
                    y = y,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd,
                    r = 2.6f + Random.nextFloat() * 2.2f,
                    color = if (i % 2 == 0) color else Color.White,
                    shape = "star",
                    life = 0.38f + Random.nextFloat() * 0.22f,
                    maxLife = 0.6f
                )
            )
        }
    }

    private fun launchFood(power: Float, angleOffset: Float, opts: GameOptions, panSkin: PanSkin) {
        if (foodState != FoodState.ON_PAN) return
        foodState = FoodState.FLYING
        panFlickTimer = 0.24f
        resetFlipTricks()

        // Physical pan recoil kickback + food stretch on launch
        panRecoilVelX = -(2.4f + power * 3.8f)
        panRecoilVelY = 1.8f + power * 2.8f
        foodSquash = 0.24f + power * 0.22f
        foodSquashVel = 1.2f

        callbacks.onFlip(power)

        val (vxFrame, vyFrame) = computeLaunchVelocity(power, angleOffset, opts, panSkin)
        val eased = power.coerceIn(0f, 1f).pow(1.2f) * opts.powerScale * panSkin.powerMul
        val spinScale = panSkin.spinMul

        for (i in 0 until nodes.size) {
            val t = i - (NUM_NODES - 1) / 2f
            val spinVx = -t * (0.15f + eased * 0.26f) * spinScale
            val spinVy = -t * (0.22f + eased * 0.38f) * spinScale
            nodes[i].ox = nodes[i].x - (vxFrame + spinVx) / SUBSTEPS
            nodes[i].oy = nodes[i].y - (vyFrame + spinVy) / SUBSTEPS
        }
    }

    fun spawnConfetti() {
        val colors = arrayOf(
            Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
            Color(0xFF3B82F6), Color(0xFFA855F7), Color(0xFFEC4899)
        )
        val midX = if (nodes.size > 2) nodes[2].x else 300f
        val midY = if (nodes.size > 2) nodes[2].y else 480f
        for (i in 0 until 44) {
            val a = Random.nextFloat() * PI.toFloat() * 2f
            val spd = 2f + Random.nextFloat() * 5f
            confetti.add(
                ConfettiParticle(
                    x = midX,
                    y = midY - 16f,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd - 3.2f,
                    size = 4f + Random.nextFloat() * 4f,
                    rot = Random.nextFloat() * PI.toFloat(),
                    vrot = (Random.nextFloat() - 0.5f) * 0.25f,
                    color = colors[i % colors.size],
                    life = 1.4f + Random.nextFloat() * 0.8f
                )
            )
        }
    }

    private fun spawnFoodSplash(x: Float, y: Float, nx: Float, ny: Float, intensity: Float, fdef: FoodSkin, opts: GameOptions) {
        if (opts.particles == "off") return
        val count = if (opts.particles == "high") (5 + intensity * 9).roundToInt() else (3 + intensity * 4).roundToInt()
        val st = fdef.st
        val c1 = fdef.sc1
        val c2 = fdef.sc2
        for (i in 0 until count) {
            if (splashParticles.size >= 64) splashParticles.removeAt(0)
            val spread = (Random.nextFloat() - 0.5f) * 2.4f
            val baseAng = atan2(ny, nx) + spread
            val spd = (1.2f + Random.nextFloat() * 3.4f) * (0.6f + intensity * 0.7f)
            splashParticles.add(
                SplashParticle(
                    x = x,
                    y = y,
                    vx = cos(baseAng) * spd,
                    vy = sin(baseAng) * spd - (if (st == "sparkle") 0.5f else 1.0f),
                    r = if (st == "crumb") 1.8f + Random.nextFloat() * 2.2f else 2.2f + Random.nextFloat() * 3.2f,
                    color = if (i % 3 == 0) c2 else c1,
                    shape = when (st) {
                        "crumb" -> "rect"
                        "sparkle" -> "star"
                        else -> "drop"
                    },
                    life = 0.35f + Random.nextFloat() * 0.45f,
                    maxLife = 0.8f
                )
            )
        }
        if ((st == "sauce" || st == "syrup" || st == "yolk" || st == "frosting" || st == "juice") && intensity > 0.22f) {
            splatMarks.add(SplatMark(x, y, 4f + intensity * 6f, c1, 2.2f, 2.2f))
            if (splatMarks.size > 24) splatMarks.removeAt(0)
        }
    }

    private fun resolveNodePolygon(
        node: VerletNode,
        cIdx: Int,
        cache: ActiveColliderCache,
        col: ColliderDef,
        fdef: FoodSkin,
        lvl: LevelDef,
        opts: GameOptions
    ): Boolean {
        if (cIdx in brokenColliders) return false
        val len = cache.count
        val xs = cache.xs
        val ys = cache.ys

        var minPen = Float.POSITIVE_INFINITY
        var bestNx = 0f
        var bestNy = 0f
        var inside = true

        for (i in 0 until len) {
            val next = if (i + 1 == len) 0 else i + 1
            val ax = xs[i]
            val ay = ys[i]
            val ex = xs[next] - ax
            val ey = ys[next] - ay
            val elen = hypot(ex, ey).let { if (it == 0f) 1f else it }
            val nx = ey / elen
            val ny = -ex / elen
            val dist = (node.x - ax) * nx + (node.y - ay) * ny
            if (dist > NODE_RADIUS) return false
            if (dist > 0f) inside = false
            val pen = NODE_RADIUS - dist
            if (pen < minPen) {
                minPen = pen
                bestNx = nx
                bestNy = ny
            }
        }

        var nx = bestNx
        var ny = bestNy
        var pen = minPen

        if (!inside) {
            var closestDistSq = Float.POSITIVE_INFINITY
            var cx = 0f
            var cy = 0f
            for (i in 0 until len) {
                val next = if (i + 1 == len) 0 else i + 1
                val ax = xs[i]
                val ay = ys[i]
                val ex = xs[next] - ax
                val ey = ys[next] - ay
                val l2 = (ex * ex + ey * ey).let { if (it == 0f) 1f else it }
                val t = (((node.x - ax) * ex + (node.y - ay) * ey) / l2).coerceIn(0f, 1f)
                val px = ax + t * ex
                val py = ay + t * ey
                val dx = node.x - px
                val dy = node.y - py
                val d2 = dx * dx + dy * dy
                if (d2 < closestDistSq) {
                    closestDistSq = d2
                    cx = px
                    cy = py
                }
            }
            if (closestDistSq >= NODE_RADIUS * NODE_RADIUS) return false
            val dist = sqrt(closestDistSq).let { if (it < 0.0001f) 0.0001f else it }
            nx = (node.x - cx) / dist
            ny = (node.y - cy) / dist
            pen = NODE_RADIUS - dist
        }

        var dsx = 0f
        var dsy = 0f
        if (cache.hasTransform) {
            val contactX = node.x - nx * NODE_RADIUS
            val contactY = node.y - ny * NODE_RADIUS
            val dx = contactX - cache.curX
            val dy = contactY - cache.curY
            val cCur = cos(-cache.curAngle)
            val sCur = sin(-cache.curAngle)
            val lx = dx * cCur - dy * sCur
            val ly = dx * sCur + dy * cCur
            val cPrev = cos(cache.prevAngle)
            val sPrev = sin(cache.prevAngle)
            val prevCx = cache.prevX + lx * cPrev - ly * sPrev
            val prevCy = cache.prevY + lx * sPrev + ly * cPrev
            dsx = contactX - prevCx
            dsy = contactY - prevCy
        }

        val rvx = (node.x - node.ox) - dsx
        val rvy = (node.y - node.oy) - dsy

        val vn = rvx * nx + rvy * ny
        val totalImpactSpd = hypot(rvx, rvy) * SUBSTEPS
        val impSpeed = abs(vn * SUBSTEPS)

        // Breakable glass shatters cleanly on impact and preserves 92% velocity across all nodes!
        if (col.breakable && totalImpactSpd > 2.1f) {
            brokenColliders.add(cIdx)
            crackedColliders.remove(cIdx)
            brokeGlassThisFlip = true
            spawnGlassShards(node.x, node.y)
            callbacks.onGlassBroken()
            addFloatingPop(node.x, node.y - 16f, "SHATTER!", Color(0xFF38BDF8))
            if (opts.shake) {
                shakeTimer = 0.14f
                shakeMag = 4.2f
            }
            for (k in 0 until nodes.size) {
                val kvx = (nodes[k].x - nodes[k].ox) * 0.92f
                val kvy = (nodes[k].y - nodes[k].oy) * 0.92f
                nodes[k].ox = nodes[k].x - kvx
                nodes[k].oy = nodes[k].y - kvy
            }
            return true
        }

        node.x += nx * pen
        node.y += ny * pen

        val tx = -ny
        val ty = nx
        val vt = rvx * tx + rvy * ty

        // Radial Bumper Pad cohesive whole-body bounce (gravity-scaled for clean pinball banks!)
        if (col.bumperImpulse > 0f) {
            if (bumperCooldown > 0f) return true
            bumperCooldown = 0.16f
            settleTimer = 0f
            bumperFlashTimers[cIdx] = 0.30f
            hitBumperThisFlip = true
            foodSquash = -0.32f
            val gScale = sqrt(lvl.gravityMul.coerceIn(0.45f, 1.6f))
            val baseKick = (col.bumperImpulse * 1.60f).coerceIn(2.15f, 3.15f) * gScale
            val speedOut = max(baseKick, min(3.35f * gScale, totalImpactSpd * 0.44f)) / SUBSTEPS
            val bvx = nx * speedOut * 0.78f
            val bvy = ny * speedOut - if (ny < 0.25f) (0.95f * gScale / SUBSTEPS) else 0f
            val pushX = nx * (pen + 2.0f)
            val pushY = ny * (pen + 2.0f)
            for (k in 0 until nodes.size) {
                nodes[k].x += pushX
                nodes[k].y += pushY
                nodes[k].ox = nodes[k].x - bvx
                nodes[k].oy = nodes[k].y - bvy
            }
            callbacks.onBumperHit()
            addFloatingPop(node.x, node.y - 18f, "BOING!", Color(0xFFEC4899))
            spawnInteractSparkles(node.x, node.y, Color(0xFFEC4899), Color(0xFFFDE047))
            if (opts.shake) {
                shakeTimer = 0.11f
                shakeMag = 3.8f
            }
            return true
        }

        // Spring Trampoline cohesive whole-body launch (gravity-scaled & wind-compensated!)
        if (col.trampolineMul > 0f && ny < -0.25f) {
            if (trampolineCooldown > 0f) return true
            trampolineCooldown = 0.16f
            settleTimer = 0f
            bumperFlashTimers[cIdx] = 0.36f
            hitTrampolineThisFlip = true
            foodSquash = -0.36f
            val gScale = sqrt(lvl.gravityMul.coerceIn(0.45f, 1.6f))
            val mul = col.trampolineMul
            var avgVx = 0f
            for (k in 0 until nodes.size) avgVx += (nodes[k].x - nodes[k].ox)
            avgVx /= max(1, nodes.size)
            val baseLaunch = (11.6f + (mul - 2.0f).coerceIn(0f, 1.2f) * 1.4f) * gScale
            val launchUp = max(baseLaunch, min(15.6f * gScale, impSpeed * mul)) / SUBSTEPS
            val windComp = if (lvl.wind != null) 0.65f / SUBSTEPS else 0f
            val launchVx = if (avgVx >= -0.4f / SUBSTEPS) {
                max((1.75f / SUBSTEPS) + windComp, min(3.85f / SUBSTEPS, avgVx * 0.85f + 0.35f / SUBSTEPS + windComp))
            } else {
                max(-3.6f / SUBSTEPS, avgVx * 0.86f)
            }
            val lift = max(pen + 3.2f, 4.0f)
            for (k in 0 until nodes.size) {
                nodes[k].y -= lift
                nodes[k].ox = nodes[k].x - launchVx
                nodes[k].oy = nodes[k].y + launchUp
            }
            callbacks.onTrampolineHit()
            addFloatingPop(node.x, node.y - 20f, "SPRING!", Color(0xFF10B981))
            spawnInteractSparkles(node.x, node.y, Color(0xFF10B981), Color(0xFFFDE047))
            plopCooldown = 0.16f
            return true
        }

        if (vn < -BOUNCE_THRESH_SUB * 1.15f && plopCooldown <= 0f) {
            val imp = min(1f, impSpeed / 8.5f)
            val surface = col.surfaceSound ?: LevelsCatalog.resolveSurfaceSound(lvl)
            val modelKey = LevelsCatalog.resolveModelKey(lvl)
            foodSquash = -(0.16f + imp * 0.24f)
            callbacks.onImpact(imp, lvl.material, fdef, surface, modelKey)
            spawnFoodSplash(node.x - nx * NODE_RADIUS, node.y - ny * NODE_RADIUS, nx, ny, imp, fdef, opts)
            if (opts.shake && imp > 0.32f) {
                shakeTimer = 0.12f
                shakeMag = imp * 4.5f
            }
            plopCooldown = 0.11f
        }

        val bounceEff = fdef.bounce * col.bounceMul
        val newVn = when {
            vn < -BOUNCE_THRESH_SUB -> -vn * bounceEff
            vn < 0f -> 0f
            else -> vn
        }

        val mu = min(0.86f, fdef.grip * col.frictionMul)
        val stickThresh = (0.20f / SUBSTEPS) * mu
        val newVt = when {
            col.conveyorSpeed != 0f && ny < -0.45f -> {
                rodeConveyorThisFlip = true
                val beltTarget = (col.conveyorSpeed * (if (tx >= 0f) 1f else -1f) * 1.48f) / SUBSTEPS
                vt + (beltTarget - vt) * 0.34f
            }
            abs(vt) < stickThresh && ny < -0.52f -> 0f
            else -> vt * (1f - mu * 0.48f)
        }

        val newRvx = newVn * nx + newVt * tx
        val newRvy = newVn * ny + newVt * ty
        node.ox = node.x - (dsx + newRvx)
        node.oy = node.y - (dsy + newRvy)

        if (!col.noSettle && col.kind != "trampoline" && col.kind != "bumper") {
            node.onAnySolid = true
        }
        node.relSpeed = hypot(newRvx, newRvy) * SUBSTEPS
        return true
    }

    private fun updateColliderCache(lvl: LevelDef, prevT: Float, curT: Float) {
        val cols = lvl.colliders
        while (colliderCache.size < cols.size) {
            colliderCache.add(ActiveColliderCache())
        }
        for (i in cols.indices) {
            val col = cols[i]
            val c = colliderCache[i]
            c.col = col
            val local = col.localPoly
            val n = local.size
            c.count = n
            c.ensureCapacity(n)
            val tfFn = col.getTransform
            if (tfFn == null) {
                c.hasTransform = false
                for (j in 0 until n) {
                    val p = local[j]
                    c.xs[j] = p.x
                    c.ys[j] = p.y
                }
            } else {
                val prevTf = tfFn(prevT)
                val curTf = tfFn(curT)
                c.hasTransform = true
                c.prevX = prevTf.x
                c.prevY = prevTf.y
                c.prevAngle = prevTf.angle
                c.curX = curTf.x
                c.curY = curTf.y
                c.curAngle = curTf.angle
                val cosA = cos(curTf.angle)
                val sinA = sin(curTf.angle)
                val tx = curTf.x
                val ty = curTf.y
                for (j in 0 until n) {
                    val p = local[j]
                    c.xs[j] = tx + p.x * cosA - p.y * sinA
                    c.ys[j] = ty + p.x * sinA + p.y * cosA
                }
            }
        }
    }

    private fun stepSubstep(subDt: Float, lvl: LevelDef, fdef: FoodSkin, panSkin: PanSkin, opts: GameOptions): Boolean {
        val prevT = simTime
        simTime += subDt
        val curT = simTime
        if (portalCooldown > 0f) portalCooldown = max(0f, portalCooldown - subDt)
        if (bumperCooldown > 0f) bumperCooldown = max(0f, bumperCooldown - subDt)
        if (trampolineCooldown > 0f) trampolineCooldown = max(0f, trampolineCooldown - subDt)

        if (foodState == FoodState.ON_PAN) {
            if (isCharging) {
                chargeElapsedSec += subDt
                val shouldRampPower = !isDragAimActive || (!hasDraggedInAim && chargeElapsedSec > 0.22f)
                if (shouldRampPower) {
                    val rate = (opts.chargeSpeed / panSkin.controlMul.coerceIn(0.85f, 1.25f))
                    chargePower = min(1f, chargePower + (subDt * rate) / CHARGE_DURATION)
                    panAngle = -0.07f + chargePower * 0.34f
                    val stepIdx = (chargePower * 8f).toInt().coerceIn(0, 7)
                    if (stepIdx > lastChargeStep) {
                        lastChargeStep = stepIdx
                        callbacks.onChargeTick(stepIdx)
                    }
                } else {
                    panAngle = -0.07f + chargePower * 0.34f
                }
            } else {
                panAngle += (-0.07f - panAngle) * (0.22f / SUBSTEPS)
            }
            val c = cos(panAngle)
            val s = sin(panAngle)
            for (i in 0 until nodes.size) {
                val lx = 18f + i * fdef.segLen
                val ly = -9f - sin((i.toFloat() / (NUM_NODES - 1)) * PI.toFloat()) * 2f
                val wx = PAN_PIVOT_X + panRecoilX + lx * c - ly * s
                val wy = PAN_PIVOT_Y + panRecoilY + lx * s + ly * c
                val node = nodes[i]
                node.x = wx
                node.y = wy
                node.ox = wx
                node.oy = wy
            }
            return false
        }

        if (panFlickTimer > 0f) {
            panFlickTimer -= subDt
            panAngle += (-0.54f - panAngle) * (0.38f / SUBSTEPS)
        } else {
            panAngle += (-0.07f - panAngle) * (0.15f / SUBSTEPS)
        }

        if (foodState == FoodState.RESPAWNING) {
            respawnTimer -= subDt
            if (respawnTimer <= 0f) {
                val hadBufferedPress = bufferedPressActive
                val bx = bufferedPressX
                val by = bufferedPressY
                resetFoodToPan(fdef, resetBroken = true)
                if (hadBufferedPress) {
                    startCharge(bx, by, opts, hitModelOnDown = false)
                }
            }
            return false
        }

        val windAcc = (lvl.wind?.invoke(curT) ?: 0f) / (SUBSTEPS * SUBSTEPS)
        val gravSub = BASE_GRAVITY_SUB * fdef.gravMul * lvl.gravityMul
        val upd = lvl.updraft
        val bh = lvl.blackHole

        for (i in 0 until nodes.size) {
            val n = nodes[i]
            val wasOnSolid = n.onAnySolid
            val vx = (n.x - n.ox) * AIR_DRAG_SUB
            val vy = (n.y - n.oy) * AIR_DRAG_SUB
            n.ox = n.x
            n.oy = n.y
            var ax = windAcc
            var ay = gravSub

            if (upd != null && n.x >= upd.x && n.x <= upd.x + upd.w && !wasOnSolid) {
                ay += upd.strength / (SUBSTEPS * SUBSTEPS)
            }

            if (bh != null && !wasOnSolid) {
                val bdx = bh.x - n.x
                val bdy = bh.y - n.y
                val bdist = hypot(bdx, bdy)
                if (bdist > 26f && bdist < 220f) {
                    val falloff = 1f - bdist / 220f
                    val pull = (bh.strength / (SUBSTEPS * SUBSTEPS)) * (0.35f + falloff * 0.75f)
                    ax += (bdx / bdist) * pull
                    ay += (bdy / bdist) * pull
                }
            }

            n.x += vx + ax
            n.y += vy + ay
            n.onAnySolid = false
            n.relSpeed = hypot(vx, vy) * SUBSTEPS

            if (n.y < minAirY) minAirY = n.y
            if (n.y < -15f) callbacks.onSkyHigh()
        }

        // Track cumulative spin rotation during flight for 360° / 720° trick shots
        if (nodes.size >= 2) {
            val curAng = atan2(nodes.last().y - nodes.first().y, nodes.last().x - nodes.first().x)
            if (hasPrevFoodAngle) {
                var dAng = curAng - prevFoodAngle
                while (dAng > PI.toFloat()) dAng -= (2f * PI.toFloat())
                while (dAng < -PI.toFloat()) dAng += (2f * PI.toFloat())
                flipTotalRotationRad += dAng
            }
            prevFoodAngle = curAng
            hasPrevFoodAngle = true
        }

        // Portals / Teleporters check!
        if (lvl.portals.isNotEmpty() && portalCooldown <= 0f && nodes.isNotEmpty()) {
            var cx = 0f
            var cy = 0f
            var avgVx = 0f
            var avgVy = 0f
            for (n in nodes) {
                cx += n.x
                cy += n.y
                avgVx += (n.x - n.ox)
                avgVy += (n.y - n.oy)
            }
            cx /= nodes.size
            cy /= nodes.size
            avgVx /= nodes.size
            avgVy /= nodes.size
            for (portal in lvl.portals) {
                val d1 = hypot(cx - portal.x1, cy - portal.y1)
                val d2 = hypot(cx - portal.x2, cy - portal.y2)
                val hitR = portal.radius + 5f
                if (d1 < hitR || d2 < hitR) {
                    val fromA = d1 < hitR
                    val sx = if (fromA) portal.x1 else portal.x2
                    val sy = if (fromA) portal.y1 else portal.y2
                    val tx = if (fromA) portal.x2 else portal.x1
                    val ty = if (fromA) portal.y2 else portal.y1
                    val gScale = sqrt(lvl.gravityMul.coerceIn(0.45f, 1.6f))
                    val shiftX = tx - cx
                    val shiftY = ty - cy
                    val exitVx = (avgVx * 0.28f * gScale).coerceIn(-1.25f * gScale / SUBSTEPS, 1.25f * gScale / SUBSTEPS)
                    val exitVy = (avgVy * 0.30f + 1.15f * gScale / SUBSTEPS).coerceIn(-1.4f * gScale / SUBSTEPS, 3.0f * gScale / SUBSTEPS)
                    for (n in nodes) {
                        n.x += shiftX
                        n.y += shiftY
                        n.ox = n.x - exitVx
                        n.oy = n.y - exitVy
                    }
                    portalCooldown = 0.50f
                    usedPortalThisFlip = true
                    foodSquash = 0.34f
                    val pCol = Color(portal.colorHex)
                    spawnPortalBurst(sx, sy, pCol)
                    spawnPortalBurst(tx, ty, pCol)
                    callbacks.onPortalUsed()
                    addFloatingPop(tx, ty - 22f, "WARP!", pCol)
                    break
                }
            }
        }

        updateColliderCache(lvl, prevT, curT)
        val colCount = lvl.colliders.size
        val minSpan = fdef.segLen * (if (fdef.rig == "shape") 1.88f else 1.62f)

        for (iter in 0 until 4) {
            for (i in 0 until nodes.size - 1) {
                val a = nodes[i]
                val b = nodes[i + 1]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = hypot(dx, dy).let { if (it < 0.0001f) 0.0001f else it }
                val diff = ((dist - fdef.segLen) / dist) * 0.5f
                a.x += dx * diff
                a.y += dy * diff
                b.x -= dx * diff
                b.y -= dy * diff
            }
            for (i in 0 until nodes.size - 2) {
                val a = nodes[i]
                val b = nodes[i + 2]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = hypot(dx, dy).let { if (it < 0.0001f) 0.0001f else it }
                if (dist < minSpan) {
                    val diff = ((dist - minSpan) / dist) * fdef.bend
                    a.x += dx * diff
                    a.y += dy * diff
                    b.x -= dx * diff
                    b.y -= dy * diff
                }
            }
            for (i in 0 until nodes.size) {
                val node = nodes[i]
                for (cIdx in 0 until colCount) {
                    val cache = colliderCache[cIdx]
                    val col = cache.col ?: continue
                    resolveNodePolygon(node, cIdx, cache, col, fdef, lvl, opts)
                }
            }
        }

        var fellOff = false
        var touchingCount = 0
        var totalRelSpeed = 0f
        for (i in 0 until nodes.size) {
            val n = nodes[i]
            if (n.onAnySolid) touchingCount++
            totalRelSpeed += n.relSpeed
            if (n.y + NODE_RADIUS >= FLOOR_Y || n.x < -50f || n.x > WORLD_W + 50f || n.y > WORLD_H + 50f) {
                fellOff = true
            }
        }

        if (fellOff) {
            for (i in 0 until nodes.size) {
                val n = nodes[i]
                if (n.y + NODE_RADIUS > FLOOR_Y) {
                    n.y = FLOOR_Y - NODE_RADIUS
                    n.oy = n.y
                }
            }
            if (plopCooldown <= 0f) {
                callbacks.onImpact(0.45f, "normal", fdef, "floor", "floor")
                val mid = if (nodes.size > 2) nodes[2] else nodes[0]
                spawnFoodSplash(mid.x, min(FLOOR_Y - 4f, mid.y), 0f, -1f, 0.55f, fdef, opts)
                plopCooldown = 0.2f
            }
            callbacks.onFloorMiss()
            foodState = FoodState.RESPAWNING
            respawnTimer = 0.34f
            settleTimer = 0f
            return false
        }

        val avgRelSpeed = totalRelSpeed / NUM_NODES
        if (touchingCount >= 2 && avgRelSpeed < 0.72f) {
            settleTimer += subDt
            if (settleTimer >= SETTLE_TOTAL_TIME) {
                callbacks.onLevelWin(
                    FlipTrickMetrics(
                        totalRotationRad = flipTotalRotationRad,
                        minAirY = minAirY,
                        usedPortal = usedPortalThisFlip,
                        hitBumper = hitBumperThisFlip,
                        hitTrampoline = hitTrampolineThisFlip,
                        brokeGlass = brokeGlassThisFlip,
                        rodeConveyor = rodeConveyorThisFlip
                    )
                )
                return true
            }
        } else {
            settleTimer = 0f
        }
        return false
    }

    fun stepRealTime(rawFrameDt: Float, mode: GameMode, lvl: LevelDef, fdef: FoodSkin, panSkin: PanSkin, opts: GameOptions) {
        val dt = rawFrameDt.coerceIn(0.001f, 0.045f)
        val effDt = if (opts.slowMo) dt * 0.75f else dt
        val frameScale = dt * 60f

        if (plopCooldown > 0f) plopCooldown -= effDt
        if (shakeTimer > 0f) shakeTimer = max(0f, shakeTimer - dt)
        if (interactBoost > 0f) interactBoost = max(0f, interactBoost - dt * 2.2f)

        // Spring-damped pan recoil recovery
        panRecoilVelX += (-panRecoilX * 190f - panRecoilVelX * 16f) * dt
        panRecoilVelY += (-panRecoilY * 190f - panRecoilVelY * 16f) * dt
        panRecoilX = (panRecoilX + panRecoilVelX * dt).coerceIn(-18f, 18f)
        panRecoilY = (panRecoilY + panRecoilVelY * dt).coerceIn(-16f, 16f)
        if (abs(panRecoilX) < 0.05f && abs(panRecoilVelX) < 0.05f) { panRecoilX = 0f; panRecoilVelX = 0f }
        if (abs(panRecoilY) < 0.05f && abs(panRecoilVelY) < 0.05f) { panRecoilY = 0f; panRecoilVelY = 0f }

        // Spring-damped food squash & stretch recovery
        foodSquashVel += (-foodSquash * 170f - foodSquashVel * 14f) * dt
        foodSquash = (foodSquash + foodSquashVel * dt).coerceIn(-0.42f, 0.45f)
        if (abs(foodSquash) < 0.005f && abs(foodSquashVel) < 0.01f) { foodSquash = 0f; foodSquashVel = 0f }

        // Decay bumper/trampoline flash timers
        val iterFlash = bumperFlashTimers.entries.iterator()
        while (iterFlash.hasNext()) {
            val e = iterFlash.next()
            val rem = e.value - dt
            if (rem <= 0f) iterFlash.remove() else e.setValue(rem)
        }

        for (i in floatingPops.size - 1 downTo 0) {
            val fp = floatingPops[i]
            fp.y += fp.vy * frameScale
            fp.life -= dt
            if (fp.life <= 0f) floatingPops.removeAt(i)
        }

        for (i in confetti.size - 1 downTo 0) {
            val c = confetti[i]
            c.x += c.vx * frameScale
            c.y += c.vy * frameScale
            c.vy += 0.13f * frameScale
            c.rot += c.vrot * frameScale
            c.life -= dt
            if (c.life <= 0f) confetti.removeAt(i)
        }
        for (i in splashParticles.size - 1 downTo 0) {
            val sp = splashParticles[i]
            sp.x += sp.vx * frameScale
            sp.y += sp.vy * frameScale
            sp.vy += 0.14f * frameScale
            sp.life -= dt
            if (sp.life <= 0f) splashParticles.removeAt(i)
        }
        for (i in splatMarks.size - 1 downTo 0) {
            splatMarks[i].life -= dt
            if (splatMarks[i].life <= 0f) splatMarks.removeAt(i)
        }
        if (mode == GameMode.PLAYING && foodState == FoodState.FLYING && opts.trail && nodes.size > 2) {
            trailEmitTimer += dt
            if (trailEmitTimer >= FRAME_DT) {
                trailEmitTimer = 0f
                flightTrail.add(TrailDot(nodes[2].x, nodes[2].y, 0.28f, fdef.sc1))
                if (flightTrail.size > 22) flightTrail.removeAt(0)
            }
        }
        for (i in flightTrail.size - 1 downTo 0) {
            flightTrail[i].life -= dt
            if (flightTrail[i].life <= 0f) flightTrail.removeAt(i)
        }
        if (lvl.wind != null) {
            windEmitTimer += dt
            if (windEmitTimer >= 0.045f) {
                windEmitTimer = 0f
                if (windParticles.size < 24) {
                    windParticles.add(WindParticle(WORLD_W + 10f, 120f + Random.nextFloat() * 480f, 18f + Random.nextFloat() * 24f, 4.5f + Random.nextFloat() * 3f))
                }
            }
        }
        for (i in windParticles.size - 1 downTo 0) {
            val wp = windParticles[i]
            wp.x -= wp.speed * frameScale
            if (wp.x + wp.len < -10f) windParticles.removeAt(i)
        }

        if (mode == GameMode.PLAYING) {
            if (foodState == FoodState.FLYING) callbacks.onAddAirTime(effDt)
            subAccumulator = min(subAccumulator + effDt, SUB_DT * 16f)
            var steps = 0
            while (subAccumulator >= SUB_DT && steps < 14) {
                subAccumulator -= SUB_DT
                steps++
                val won = stepSubstep(SUB_DT, lvl, fdef, panSkin, opts)
                if (won) {
                    subAccumulator = 0f
                    break
                }
            }
        } else {
            simTime += effDt
        }
    }
}
