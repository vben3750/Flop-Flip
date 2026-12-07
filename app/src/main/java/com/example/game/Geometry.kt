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

data class ColliderDef(
    val localPoly: List<Vec2>,
    val frictionMul: Float = 1.0f,
    val bounceMul: Float = 1.0f,
    val getTransform: ((Float) -> Transform2D)? = null,
    val surfaceSound: String? = null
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
    surfaceSound: String? = null
): ColliderDef =
    ColliderDef(ensureCW(poly), frictionMul, bounceMul, null, surfaceSound)

fun dynamicCol(
    localPoly: List<Vec2>,
    getTransform: (Float) -> Transform2D,
    frictionMul: Float = 1.0f,
    bounceMul: Float = 1.0f,
    surfaceSound: String? = null
): ColliderDef = ColliderDef(ensureCW(localPoly), frictionMul, bounceMul, getTransform, surfaceSound)

fun transformPoly(localPoly: List<Vec2>, tf: Transform2D?): List<Vec2> {
    if (tf == null) return localPoly
    val c = cos(tf.angle)
    val s = sin(tf.angle)
    return localPoly.map { p ->
        Vec2(tf.x + p.x * c - p.y * s, tf.y + p.x * s + p.y * c)
    }
}
