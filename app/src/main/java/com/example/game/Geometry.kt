package com.example.game

import kotlin.math.cos
import kotlin.math.sin

const val WORLD_W = 420f
const val WORLD_H = 720f
const val FLOOR_Y = 656f

data class Vec2(val x: Float, val y: Float)

data class Transform2D(val x: Float, val y: Float, val angle: Float = 0f)

data class UpdraftDef(val x: Float, val w: Float, val strength: Float)

data class BlackHoleDef(val x: Float, val y: Float, val strength: Float)

data class PortalDef(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val radius: Float = 22f,
    val colorHex: Long = 0xFF22D3EE
)

data class ColliderDef(
    val localPoly: List<Vec2>,
    val frictionMul: Float = 1.0f,
    val bounceMul: Float = 1.0f,
    val getTransform: ((Float) -> Transform2D)? = null,
    val surfaceSound: String? = null,
    val conveyorSpeed: Float = 0f,
    val breakable: Boolean = false,
    val bumperImpulse: Float = 0f,
    val trampolineMul: Float = 0f,
    val kind: String = "solid", // solid, conveyor, glass, bumper, trampoline
    val noSettle: Boolean = false
)

fun ensureCW(poly: List<Vec2>): List<Vec2> {
    var area2 = 0f
    for (i in poly.indices) {
        val p1 = poly[i]
        val p2 = poly[(i + 1) % poly.size]
        area2 += (p2.x - p1.x) * (p2.y + p1.y)
    }
    return if (area2 > 0f) poly.reversed() else poly
}

fun boxPoly(x: Float, y: Float, w: Float, h: Float): List<Vec2> = listOf(
    Vec2(x, y),
    Vec2(x + w, y),
    Vec2(x + w, y + h),
    Vec2(x, y + h)
)

fun octPoly(cx: Float, cy: Float, r: Float): List<Vec2> {
    val pts = ArrayList<Vec2>(8)
    for (i in 0 until 8) {
        val a = (i * Math.PI / 4.0).toFloat()
        pts.add(Vec2(cx + cos(a) * r, cy + sin(a) * r))
    }
    return ensureCW(pts)
}

fun rotatePoint(x: Float, y: Float, cx: Float, cy: Float, angle: Float): Vec2 {
    val dx = x - cx
    val dy = y - cy
    val c = cos(angle)
    val s = sin(angle)
    return Vec2(cx + dx * c - dy * s, cy + dx * s + dy * c)
}

fun rotatedBoxPoly(x: Float, y: Float, w: Float, h: Float, cx: Float, cy: Float, angle: Float): List<Vec2> =
    ensureCW(
        listOf(
            rotatePoint(x, y, cx, cy, angle),
            rotatePoint(x + w, y, cx, cy, angle),
            rotatePoint(x + w, y + h, cx, cy, angle),
            rotatePoint(x, y + h, cx, cy, angle)
        )
    )

fun staticCol(
    poly: List<Vec2>,
    frictionMul: Float = 1.0f,
    bounceMul: Float = 1.0f,
    surfaceSound: String? = null,
    noSettle: Boolean = false
): ColliderDef =
    ColliderDef(ensureCW(poly), frictionMul, bounceMul, null, surfaceSound, noSettle = noSettle)

fun dynamicCol(
    localPoly: List<Vec2>,
    getTransform: (Float) -> Transform2D,
    frictionMul: Float = 1.0f,
    bounceMul: Float = 1.0f,
    surfaceSound: String? = null
): ColliderDef = ColliderDef(ensureCW(localPoly), frictionMul, bounceMul, getTransform, surfaceSound)

fun conveyorCol(
    x: Float,
    y: Float,
    w: Float,
    h: Float = 16f,
    speed: Float = 1.08f
): ColliderDef = ColliderDef(
    localPoly = ensureCW(boxPoly(x, y, w, h)),
    frictionMul = 0.88f,
    bounceMul = 0.85f,
    surfaceSound = "metal_hollow",
    conveyorSpeed = speed,
    kind = "conveyor"
)

fun breakableGlassCol(
    x: Float,
    y: Float,
    w: Float,
    h: Float
): ColliderDef = ColliderDef(
    localPoly = ensureCW(boxPoly(x, y, w, h)),
    frictionMul = 0.55f,
    bounceMul = 0.85f,
    surfaceSound = "glass",
    breakable = true,
    kind = "glass"
)

fun bumperCol(
    cx: Float,
    cy: Float,
    r: Float = 18f,
    impulse: Float = 1.50f
): ColliderDef = ColliderDef(
    localPoly = octPoly(cx, cy, r),
    frictionMul = 0.35f,
    bounceMul = 2.0f,
    surfaceSound = "bouncy",
    bumperImpulse = impulse,
    kind = "bumper",
    noSettle = true
)

fun trampolineCol(
    x: Float,
    y: Float,
    w: Float = 74f,
    h: Float = 16f,
    mul: Float = 2.65f
): ColliderDef = ColliderDef(
    localPoly = ensureCW(boxPoly(x, y, w, h)),
    frictionMul = 0.55f,
    bounceMul = mul,
    surfaceSound = "bouncy",
    trampolineMul = mul,
    kind = "trampoline",
    noSettle = true
)

fun conveyorCol(poly: List<Vec2>, speed: Float = 1.08f): ColliderDef = ColliderDef(
    localPoly = ensureCW(poly),
    frictionMul = 0.88f,
    bounceMul = 0.85f,
    surfaceSound = "metal_hollow",
    conveyorSpeed = speed,
    kind = "conveyor"
)

fun breakableGlassCol(poly: List<Vec2>): ColliderDef = ColliderDef(
    localPoly = ensureCW(poly),
    frictionMul = 0.55f,
    bounceMul = 0.85f,
    surfaceSound = "glass",
    breakable = true,
    kind = "glass"
)

fun bumperCol(poly: List<Vec2>, impulse: Float = 1.50f): ColliderDef = ColliderDef(
    localPoly = ensureCW(poly),
    frictionMul = 0.35f,
    bounceMul = 2.0f,
    surfaceSound = "bouncy",
    bumperImpulse = impulse,
    kind = "bumper",
    noSettle = true
)

fun trampolineCol(poly: List<Vec2>, mul: Float = 2.65f): ColliderDef = ColliderDef(
    localPoly = ensureCW(poly),
    frictionMul = 0.55f,
    bounceMul = mul,
    surfaceSound = "bouncy",
    trampolineMul = mul,
    kind = "trampoline",
    noSettle = true
)

fun transformPoly(localPoly: List<Vec2>, tf: Transform2D?): List<Vec2> {
    if (tf == null) return localPoly
    val c = cos(tf.angle)
    val s = sin(tf.angle)
    return localPoly.map { p ->
        Vec2(tf.x + p.x * c - p.y * s, tf.y + p.x * s + p.y * c)
    }
}
