package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.data.FoodSkin
import com.example.data.PanSkin
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max

fun DrawScope.drawPolyFilled(poly: List<Vec2>, color: Color) {
    if (poly.size < 3) return
    val path = Path().apply {
        moveTo(poly[0].x, poly[0].y)
        for (i in 1 until poly.size) lineTo(poly[i].x, poly[i].y)
        close()
    }
    drawPath(path, color = color, style = Fill)
}

private val sharedLabelPaint = Paint().apply {
    isAntiAlias = true
}
private val sharedPanPath = Path()
private val sharedStripPath = Path()

fun DrawScope.drawCanvasLabel(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    textSizePx: Float,
    bold: Boolean = true
) {
    drawIntoCanvas { canvas ->
        sharedLabelPaint.color = color.toArgb()
        sharedLabelPaint.textSize = textSizePx
        sharedLabelPaint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        canvas.nativeCanvas.drawText(text, x, y, sharedLabelPaint)
    }
}

fun DrawScope.drawPanGraphic(
    skin: PanSkin,
    x: Float,
    y: Float,
    angleRad: Float,
    scale: Float = 1f,
    isCharging: Boolean = false,
    chargePower: Float = 0f,
    inCancelZone: Boolean = false
) {
    withTransform({
        translate(left = x, top = y)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        if (isCharging && chargePower > 0.01f) {
            val bx = -58f
            val by = 24f
            val bw = 76f
            val bh = 7.5f
            drawRoundRect(
                color = Color(0xFFE4E4E7),
                topLeft = Offset(bx, by),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(3.75f, 3.75f)
            )
            val fw = max(5f, bw * chargePower)
            val barColor = when {
                inCancelZone -> Color(0xFF94A3B8)
                chargePower > 0.85f -> Color(0xFFEF4444)
                chargePower > 0.55f -> Color(0xFFF59E0B)
                else -> Color(0xFF18181B)
            }
            drawRoundRect(
                color = barColor,
                topLeft = Offset(bx, by),
                size = Size(fw, bh),
                cornerRadius = CornerRadius(3.75f, 3.75f)
            )
            // Subtle tactile notch ticks along the charge meter
            for (n in 1..7) {
                val nx = bx + (bw / 8f) * n
                drawLine(Color.White.copy(alpha = 0.55f), Offset(nx, by + 1f), Offset(nx, by + bh - 1f), 1f)
            }
        }

        rotate(degrees = angleRad * 180f / PI.toFloat(), pivot = Offset.Zero) {
            // Handle
            drawRoundRect(
                color = skin.handle,
                topLeft = Offset(-60f, -4f),
                size = Size(66f, 10f),
                cornerRadius = CornerRadius(3.5f, 3.5f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.22f),
                radius = 2.5f,
                center = Offset(-50f, 1f)
            )

            val panPath = sharedPanPath.apply {
                reset()
                moveTo(2f, -5.5f)
                lineTo(94f, -5.5f)
                lineTo(86f, 11f)
                quadraticTo(83f, 15f, 76f, 15f)
                lineTo(14f, 15f)
                quadraticTo(8f, 15f, 5f, 10f)
                close()
            }

            if (skin.glow != null) {
                drawPath(panPath, color = skin.glow.copy(alpha = 0.32f), style = Stroke(width = 5f))
            }
            drawPath(panPath, color = skin.body)

            clipPath(panPath) {
                when (skin.pat) {
                    "stripe" -> {
                        var px = 6f
                        while (px < 94f) {
                            drawRect(Color.White.copy(alpha = 0.22f), Offset(px, -6f), Size(5f, 22f))
                            px += 12f
                        }
                    }
                    "dots" -> {
                        var px = 12f
                        while (px < 88f) {
                            drawCircle(Color.White.copy(alpha = 0.28f), 2.8f, Offset(px, 5f))
                            px += 14f
                        }
                    }
                    "checker" -> {
                        var px = 4f
                        while (px < 92f) {
                            drawRect(Color.White.copy(alpha = 0.25f), Offset(px, -5f), Size(6f, 10f))
                            drawRect(Color.White.copy(alpha = 0.25f), Offset(px + 6f, 5f), Size(6f, 10f))
                            px += 12f
                        }
                    }
                    "rainbow" -> {
                        val cols = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFFA855F7))
                        cols.forEachIndexed { idx, c ->
                            drawRect(c, Offset(2f + idx * 18.5f, -5.5f), Size(19f, 21f))
                        }
                    }
                    "grid", "circuit" -> {
                        var px = 10f
                        while (px < 90f) {
                            drawLine(skin.rim, Offset(px, -6f), Offset(px, 16f), strokeWidth = 1.2f)
                            px += 14f
                        }
                        drawLine(skin.rim, Offset(4f, 5f), Offset(90f, 5f), strokeWidth = 1.2f)
                    }
                    "stars" -> {
                        listOf(18f, 38f, 58f, 76f).forEachIndexed { i, px ->
                            drawCircle(Color(0xFFFEF08A), 2f, Offset(px, if (i % 2 == 0) 3f else 8f))
                        }
                    }
                    "lava" -> {
                        val lava = Path().apply {
                            moveTo(14f, 2f); lineTo(32f, 9f); lineTo(54f, 1f); lineTo(78f, 10f)
                        }
                        drawPath(lava, Color(0xFFF97316), style = Stroke(width = 2f))
                    }
                    "holo" -> {
                        drawRect(Color(0x44F472B6), Offset(2f, -6f), Size(32f, 22f))
                        drawRect(Color(0x4438BDF8), Offset(34f, -6f), Size(32f, 22f))
                        drawRect(Color(0x44A855F7), Offset(66f, -6f), Size(30f, 22f))
                    }
                    "aztec" -> {
                        var px = 10f
                        while (px < 86f) {
                            drawRect(skin.rim.copy(alpha = 0.5f), Offset(px, 1f), Size(8f, 8f), style = Stroke(1.4f))
                            px += 16f
                        }
                    }
                    "camo" -> {
                        drawOval(Color(0xFF1A2E05), Offset(10f, -2f), Size(18f, 10f))
                        drawOval(Color(0xFF65A30D), Offset(38f, 3f), Size(22f, 10f))
                        drawOval(Color(0xFF1A2E05), Offset(64f, -3f), Size(18f, 11f))
                    }
                }
            }

            // Rim
            drawRect(skin.rim, Offset(2f, -5.5f), Size(92f, 3f))
        }
    }
}

fun DrawScope.drawFoodNodes(fdef: FoodSkin, nodes: List<VerletNode>, squash: Float = 0f) {
    if (nodes.size < 2) return
    drawFoodFromCoords(
        fdef = fdef,
        count = nodes.size,
        getX = { nodes[it].x },
        getY = { nodes[it].y },
        squash = squash
    )
}

fun DrawScope.drawFoodGraphic(fdef: FoodSkin, pts: List<Vec2>) {
    if (pts.size < 2) return
    drawFoodFromCoords(
        fdef = fdef,
        count = pts.size,
        getX = { pts[it].x },
        getY = { pts[it].y },
        squash = 0f
    )
}

private inline fun DrawScope.drawFoodFromCoords(
    fdef: FoodSkin,
    count: Int,
    getX: (Int) -> Float,
    getY: (Int) -> Float,
    squash: Float = 0f
) {
    if (fdef.rig == "strip") {
        val path = sharedStripPath.apply {
            reset()
            moveTo(getX(0), getY(0))
            for (i in 1 until count - 1) {
                val xi = getX(i)
                val yi = getY(i)
                val xc = (xi + getX(i + 1)) * 0.5f
                val yc = (yi + getY(i + 1)) * 0.5f
                quadraticTo(xi, yi, xc, yc)
            }
            lineTo(getX(count - 1), getY(count - 1))
        }
        val cap = StrokeCap.Round
        val join = StrokeJoin.Round
        val thicknessScale = (1f - squash * 0.35f).coerceIn(0.75f, 1.32f)
        drawPath(path, fdef.c3, style = Stroke(width = 13.5f * thicknessScale, cap = cap, join = join))
        drawPath(path, fdef.c1, style = Stroke(width = 10.5f * thicknessScale, cap = cap, join = join))
        drawPath(path, fdef.c2, style = Stroke(width = 4.2f * thicknessScale, cap = cap, join = join))
        drawPath(path, fdef.c1, style = Stroke(width = 1.6f * thicknessScale, cap = cap, join = join))
        return
    }

    val p0x = getX(0)
    val p0y = getY(0)
    val pLastX = getX(count - 1)
    val pLastY = getY(count - 1)
    val midIdx = count / 2
    val midX = getX(midIdx)
    val midY = getY(midIdx)
    val chainFlex = (midY - (p0y + pLastY) * 0.5f) * 0.55f
    val cx = (p0x + pLastX + midX) / 3f
    val cy = (p0y + pLastY + midY) / 3f
    val angDeg = atan2(pLastY - p0y, pLastX - p0x) * 180f / PI.toFloat()

    val sx = (1f + squash * 0.42f).coerceIn(0.72f, 1.35f)
    val sy = (1f - squash * 0.34f + abs(chainFlex) * 0.008f).coerceIn(0.72f, 1.38f)

    withTransform({
        translate(cx, cy)
        rotate(angDeg, Offset.Zero)
        scale(sx, sy, Offset.Zero)
        translate(0f, chainFlex * 0.22f)
    }) {
        when (fdef.id) {
            "fried_egg", "galaxy_egg" -> {
                drawOval(
                    color = if (fdef.id == "galaxy_egg") Color(0xFF6366F1) else Color(0xFFD97706),
                    topLeft = Offset(-24f, -14f),
                    size = Size(48f, 30f)
                )
                val whitePath = Path().apply {
                    moveTo(-21f, -2f)
                    cubicTo(-23f, -13f, -6f, -15f, 4f, -12f)
                    cubicTo(16f, -14f, 24f, -5f, 22f, 4f)
                    cubicTo(20f, 13f, 4f, 14f, -7f, 11f)
                    cubicTo(-18f, 13f, -24f, 6f, -21f, -2f)
                    close()
                }
                drawPath(whitePath, fdef.c1)
                drawCircle(Color.Black.copy(alpha = 0.12f), 8.5f, Offset(2f, 1f))
                drawCircle(fdef.c2, 8.2f, Offset(1f, -1f))
                drawOval(Color.White.copy(alpha = 0.75f), Offset(-5f, -5.8f), Size(6.4f, 3.6f))
                val speckCol = if (fdef.id == "galaxy_egg") Color(0xFFFEF08A) else Color(0xFF27272A)
                listOf(Offset(-11f, -3f), Offset(13f, 3f), Offset(-8f, 6f), Offset(11f, -5f)).forEach {
                    drawCircle(speckCol, 1.1f, it)
                }
            }
            "pizza_slice", "pie_slice", "cheese_wedge" -> {
                drawRoundRect(fdef.c3, Offset(-23f, -10f), Size(9f, 20f), CornerRadius(4f, 4f))
                val tri = Path().apply {
                    moveTo(-16f, -10f); lineTo(24f, 0f); lineTo(-16f, 10f); close()
                }
                drawPath(tri, fdef.c1)
                listOf(Offset(-7f, -4f), Offset(4f, 2f), Offset(-5f, 4f)).forEach {
                    drawCircle(fdef.c2, 3.2f, it)
                }
            }
            "donut", "bagel", "cinnamon_roll" -> {
                drawOval(fdef.c1, Offset(-19f, -14f), Size(38f, 28f))
                drawOval(fdef.c2, Offset(-16f, -12f), Size(32f, 22f))
                drawOval(Color(0xFFFAFAFA), Offset(-5.5f, -4f), Size(11f, 8f))
                if (fdef.id == "donut") {
                    listOf(Offset(-9f, -5f), Offset(8f, -5f), Offset(0f, -8f), Offset(-10f, 4f), Offset(9f, 4f)).forEach {
                        drawRect(fdef.c3, it, Size(3f, 1.8f))
                    }
                }
            }
            "pancake_stack", "burger_patty", "smore", "macaron" -> {
                drawRoundRect(fdef.c1, Offset(-20f, 2f), Size(40f, 8f), CornerRadius(4f, 4f))
                drawRoundRect(fdef.c3, Offset(-19f, -4f), Size(38f, 7f), CornerRadius(3f, 3f))
                drawRoundRect(fdef.c1, Offset(-20f, -10f), Size(40f, 8f), CornerRadius(4f, 4f))
                drawRoundRect(fdef.c2, Offset(-6f, -13f), Size(12f, 5f), CornerRadius(2f, 2f))
            }
            "watermelon" -> {
                drawArc(fdef.c2, startAngle = 10f, sweepAngle = 160f, useCenter = true, topLeft = Offset(-21f, -25f), size = Size(42f, 42f))
                drawArc(Color.White, startAngle = 10f, sweepAngle = 160f, useCenter = true, topLeft = Offset(-18f, -22f), size = Size(36f, 36f))
                drawArc(fdef.c1, startAngle = 10f, sweepAngle = 160f, useCenter = true, topLeft = Offset(-16f, -20f), size = Size(32f, 32f))
                listOf(Offset(-7f, 2f), Offset(0f, 4f), Offset(7f, 2f)).forEach { drawCircle(fdef.c3, 1.6f, it) }
            }
            "avocado" -> {
                drawOval(fdef.c3, Offset(-20f, -13f), Size(40f, 26f))
                drawOval(fdef.c1, Offset(-17f, -10.5f), Size(34f, 21f))
                drawCircle(fdef.c2, 6.2f, Offset(4f, 0f))
            }
            "sushi_nigiri" -> {
                drawRoundRect(fdef.c2, Offset(-17f, -4f), Size(34f, 12f), CornerRadius(5f, 5f))
                drawRoundRect(fdef.c1, Offset(-20f, -10f), Size(40f, 9f), CornerRadius(5f, 5f))
                drawRect(fdef.c3, Offset(-4f, -10f), Size(8f, 18f))
            }
            "onigiri" -> {
                val p = Path().apply { moveTo(0f, -14f); lineTo(16f, 11f); lineTo(-16f, 11f); close() }
                drawPath(p, fdef.c1)
                drawPath(p, fdef.c3, style = Stroke(1.5f))
                drawRect(fdef.c2, Offset(-7f, 2f), Size(14f, 9f))
            }
            "taco", "croissant", "banana" -> {
                drawArc(fdef.c1, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(-20f, -14f), size = Size(40f, 40f))
                if (fdef.id == "taco") {
                    drawRect(fdef.c2, Offset(-16f, -2f), Size(32f, 4f))
                    drawCircle(fdef.c3, 3f, Offset(-6f, -4f))
                    drawCircle(fdef.c3, 3f, Offset(6f, -4f))
                }
            }
            "waffle", "jam_toast", "grilled_cheese", "brownie", "rainbow_toast" -> {
                drawRoundRect(fdef.c1, Offset(-18f, -11f), Size(36f, 22f), CornerRadius(5f, 5f))
                drawRoundRect(fdef.c2, Offset(-14f, -7f), Size(28f, 14f), CornerRadius(3f, 3f))
                if (fdef.id == "waffle") {
                    drawLine(fdef.c1, Offset(-6f, -9f), Offset(-6f, 9f), 2f)
                    drawLine(fdef.c1, Offset(6f, -9f), Offset(6f, 9f), 2f)
                    drawLine(fdef.c1, Offset(-16f, 0f), Offset(16f, 0f), 2f)
                } else if (fdef.id == "rainbow_toast") {
                    listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFFA855F7)).forEachIndexed { i, c ->
                        drawRect(c, Offset(-14f + i * 5.6f, -7f), Size(5.8f, 14f))
                    }
                }
            }
            else -> {
                drawRoundRect(fdef.c3, Offset(-21f, -10f), Size(42f, 20f), CornerRadius(10f, 10f))
                drawRoundRect(fdef.c1, Offset(-19f, -8.5f), Size(38f, 17f), CornerRadius(8.5f, 8.5f))
                drawRoundRect(fdef.c2, Offset(-12f, -3f), Size(24f, 6f), CornerRadius(3f, 3f))
            }
        }
    }
}
