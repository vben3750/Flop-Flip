package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawLevelVisual(
    level: LevelDef,
    t: Float,
    creatorPhoto: ImageBitmap? = null,
    interactBoost: Float = 0f,
    modelToggled: Boolean = false,
    brokenColliders: Set<Int> = emptySet(),
    crackedColliders: Set<Int> = emptySet(),
    bumperFlashTimers: Map<Int, Float> = emptyMap()
) {
    // Draw swirling portal pairs behind/around scene
    for (p in level.portals) {
        drawPortalPair(p, t)
    }

    when (val v = level.visual) {
        is LevelVisual.Signature -> drawSignatureLevel(v.index, t)
        is LevelVisual.Handcrafted -> drawHandcraftedLevel(v, t, interactBoost, modelToggled)
        is LevelVisual.TwistStage -> drawTwistStage(v, t)
        is LevelVisual.Custom -> {
            if (creatorPhoto != null) {
                drawImage(
                    image = creatorPhoto,
                    dstOffset = IntOffset(0, 80),
                    dstSize = IntSize(WORLD_W.toInt(), (FLOOR_Y - 80f).toInt()),
                    alpha = 0.42f
                )
            }
            for (s in v.shapes) {
                if (s.type in listOf("conveyor", "glass", "bumper", "trampoline")) continue
                val col = when (s.mat) {
                    "ice" -> Color(0xFF7DD3FC)
                    "bouncy" -> Color(0xFFEC4899)
                    else -> Color(0xFF334155)
                }
                drawPolyFilled(s.poly, col)
            }
        }
    }

    // Draw special interactive mechanic colliders (conveyors, breakable glass, bumpers, trampolines)
    for (idx in level.colliders.indices) {
        if (idx in brokenColliders) continue
        val col = level.colliders[idx]
        if (col.kind == "solid") continue
        val poly = transformPoly(col.localPoly, col.getTransform?.invoke(t))
        if (poly.size < 3) continue
        val minX = poly.minOf { it.x }
        val maxX = poly.maxOf { it.x }
        val minY = poly.minOf { it.y }
        val maxY = poly.maxOf { it.y }
        val w = (maxX - minX).coerceAtLeast(4f)
        val h = (maxY - minY).coerceAtLeast(4f)
        val flash = (bumperFlashTimers[idx] ?: 0f).coerceIn(0f, 0.36f) / 0.36f

        when (col.kind) {
            "conveyor" -> {
                drawRoundRect(Color(0xFF1E293B), Offset(minX, minY), Size(w, h), CornerRadius(h / 2f, h / 2f))
                drawRoundRect(Color(0xFF334155), Offset(minX + 2f, minY + 2f), Size(w - 4f, h - 4f), CornerRadius(h / 2f, h / 2f))
                // Scrolling amber chevrons showing belt speed & direction
                val dir = if (col.conveyorSpeed >= 0f) 1f else -1f
                val step = 16f
                val phase = ((t * 48f * dir) % step + step) % step
                var cx = minX + 6f + phase
                while (cx < maxX - 6f) {
                    val midY = minY + h / 2f
                    val chev = Path().apply {
                        moveTo(cx - 3.5f * dir, midY - 3.5f)
                        lineTo(cx + 2.5f * dir, midY)
                        lineTo(cx - 3.5f * dir, midY + 3.5f)
                    }
                    drawPath(chev, Color(0xFFFACC15), style = Stroke(2f, cap = StrokeCap.Round))
                    cx += step
                }
                // End rollers
                drawCircle(Color(0xFF94A3B8), h * 0.36f, Offset(minX + h * 0.5f, minY + h * 0.5f))
                drawCircle(Color(0xFF94A3B8), h * 0.36f, Offset(maxX - h * 0.5f, minY + h * 0.5f))
            }
            "glass" -> {
                val cracked = idx in crackedColliders
                drawPolyFilled(poly, if (cracked) Color(0x78BAE6FD) else Color(0x5293C5FD))
                val border = Path().apply {
                    moveTo(poly[0].x, poly[0].y)
                    for (i in 1 until poly.size) lineTo(poly[i].x, poly[i].y)
                    close()
                }
                drawPath(border, Color(0xCCFFFFFF), style = Stroke(2f))
                // Diagonal glass glint
                drawLine(Color(0x99FFFFFF), Offset(minX + 4f, maxY - 4f), Offset(minX + minOf(w - 4f, 18f), minY + 4f), 2f)
                if (cracked) {
                    val mx = (minX + maxX) / 2f
                    val my = (minY + maxY) / 2f
                    drawLine(Color.White, Offset(mx - 8f, my - 6f), Offset(mx + 4f, my + 2f), 1.6f)
                    drawLine(Color.White, Offset(mx + 4f, my + 2f), Offset(mx + 9f, my - 5f), 1.6f)
                    drawLine(Color.White, Offset(mx + 4f, my + 2f), Offset(mx - 3f, my + 8f), 1.6f)
                }
            }
            "bumper" -> {
                val cx = (minX + maxX) / 2f
                val cy = (minY + maxY) / 2f
                val rad = (w * 0.5f) * (1f + flash * 0.22f)
                drawCircle(Color(0x44EC4899), rad + 5f + sin(t * 5f) * 1.5f, Offset(cx, cy))
                drawCircle(if (flash > 0.1f) Color(0xFFFDE047) else Color(0xFFEC4899), rad, Offset(cx, cy))
                drawCircle(Color.White, rad * 0.62f, Offset(cx, cy), style = Stroke(2.5f))
                drawCircle(Color(0xFFF43F5E), rad * 0.34f, Offset(cx, cy))
            }
            "trampoline" -> {
                val dip = flash * 5f
                // Coiled spring legs
                drawLine(Color(0xFF64748B), Offset(minX + 10f, minY + h), Offset(minX + 10f, minY + h + 10f), 3f)
                drawLine(Color(0xFF64748B), Offset(maxX - 10f, minY + h), Offset(maxX - 10f, minY + h + 10f), 3f)
                // Bouncy emerald mat
                drawRoundRect(Color(0xFF065F46), Offset(minX, minY + dip), Size(w, h), CornerRadius(6f, 6f))
                drawRoundRect(
                    if (flash > 0.1f) Color(0xFF6EE7B7) else Color(0xFF10B981),
                    Offset(minX + 3f, minY + dip),
                    Size(w - 6f, h * 0.55f),
                    CornerRadius(5f, 5f)
                )
                // Upward spring chevron
                val mx = (minX + maxX) / 2f
                val my = minY + dip + h * 0.45f
                val arrow = Path().apply {
                    moveTo(mx - 7f, my + 3f)
                    lineTo(mx, my - 3f)
                    lineTo(mx + 7f, my + 3f)
                }
                drawPath(arrow, Color.White, style = Stroke(2f, cap = StrokeCap.Round))
            }
        }
    }
}

fun DrawScope.drawPortalPair(p: PortalDef, t: Float) {
    val c = Color(p.colorHex)
    val c2 = Color(0xFFA855F7)
    // Faint quantum tether line between linked portals
    drawLine(c.copy(alpha = 0.22f), Offset(p.x1, p.y1), Offset(p.x2, p.y2), 2f)
    listOf(Pair(p.x1, p.y1) to c, Pair(p.x2, p.y2) to c2).forEachIndexed { idx, (pt, ringCol) ->
        val (px, py) = pt
        val pulse = sin(t * 4.5f + idx * 1.6f) * 2.2f
        drawCircle(ringCol.copy(alpha = 0.22f), p.radius + 7f + pulse, Offset(px, py))
        drawCircle(Color(0xCC0F172A), p.radius - 2f, Offset(px, py))
        drawCircle(ringCol, p.radius, Offset(px, py), style = Stroke(3.2f))
        withTransform({
            translate(px, py)
            rotate((t * 140f * (if (idx == 0) 1f else -1f)) % 360f, Offset.Zero)
        }) {
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(-p.radius * 0.65f, -p.radius * 0.65f),
                size = Size(p.radius * 1.3f, p.radius * 1.3f),
                style = Stroke(2.2f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringCol.copy(alpha = 0.9f),
                startAngle = 180f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(-p.radius * 0.65f, -p.radius * 0.65f),
                size = Size(p.radius * 1.3f, p.radius * 1.3f),
                style = Stroke(2.2f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawTwistStage(v: LevelVisual.TwistStage, t: Float) {
    v.updraft?.let { upd ->
        drawRect(Color(0x1438BDF8), Offset(upd.x, 180f), Size(upd.w, FLOOR_Y - 180f))
        for (k in 0 until 4) {
            val ux = upd.x + 12f + (k / 3f) * (upd.w - 24f)
            val uy = FLOOR_Y - 20f - ((t * 95f + k * 72f) % 340f)
            drawLine(Color(0x5238BDF8), Offset(ux, uy), Offset(ux, uy - 22f), strokeWidth = 2f, cap = StrokeCap.Round)
        }
    }
    v.bh?.let { bh ->
        val isRepulsor = bh.strength < 0f
        for (r in 3 downTo 1) {
            val ringCol = if (isRepulsor) Color(0xFF38BDF8).copy(alpha = 0.18f * r) else Color(0xFFA855F7).copy(alpha = 0.18f * r)
            drawCircle(ringCol, 16f + r * 11f + sin(t * 3.5f + r) * 3f, Offset(bh.x, bh.y), style = Stroke(4f))
        }
        drawCircle(if (isRepulsor) Color(0xFFE0F2FE) else Color(0xFF09090B), 18f, Offset(bh.x, bh.y))
        drawCircle(if (isRepulsor) Color(0xFF0284C7) else Color(0xFFFACC15), 19f, Offset(bh.x, bh.y), style = Stroke(3f))
    }

    // Decorative support legs & pillars first
    for (p in v.props) {
        when (p.kind) {
            "leg" -> {
                drawRect(Color(0xFF475569), Offset(p.x, p.y), Size(p.w, p.h))
                drawRect(Color(0xFF334155), Offset(p.x - 3f, p.y + p.h - 5f), Size(p.w + 6f, 5f))
            }
            "pillar" -> {
                drawRect(Color(0xFF64748B), Offset(p.x, p.y), Size(p.w, p.h))
                drawRect(Color(0xFF94A3B8), Offset(p.x + 2f, p.y), Size((p.w * 0.35f).coerceAtLeast(3f), p.h))
                drawRoundRect(Color(0xFF334155), Offset(p.x - 6f, p.y + p.h - 7f), Size(p.w + 12f, 7f), CornerRadius(3f, 3f))
            }
            "plinth" -> {
                drawRoundRect(Color(0xFF334155), Offset(p.x, p.y), Size(p.w, p.h), CornerRadius(4f, 4f))
                drawRect(Color(0xFF64748B), Offset(p.x + 3f, p.y + 4f), Size(p.w - 6f, 6f))
            }
            "wall" -> {
                drawRoundRect(Color(0xFF1E293B), Offset(p.x, p.y), Size(p.w, p.h), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFF38BDF8), Offset(p.x + 2f, p.y + 4f), Size(p.w - 4f, 6f), CornerRadius(3f, 3f))
                drawRoundRect(Color(0xFF475569), Offset(p.x + 3f, p.y + 16f), Size(p.w - 6f, (p.h - 24f).coerceAtLeast(4f)), CornerRadius(2f, 2f))
            }
            "rim" -> {
                drawRoundRect(Color(0xFFD97706), Offset(p.x, p.y), Size(p.w, p.h), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFFFDE68A), Offset(p.x + 2f, p.y + 2f), Size((p.w - 4f).coerceAtLeast(2f), 5f), CornerRadius(2f, 2f))
            }
            "counter" -> {
                // Warm diner/bistro serving counter with crisp oak top
                drawRoundRect(Color(0xFF334155), Offset(p.x, p.y + 10f), Size(p.w, (p.h - 10f).coerceAtLeast(10f)), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFF475569), Offset(p.x + 6f, p.y + 18f), Size((p.w - 12f).coerceAtLeast(8f), (p.h - 26f).coerceAtLeast(6f)), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFFD97706), Offset(p.x - 2f, p.y), Size(p.w + 4f, 13f), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFFFDE68A), Offset(p.x + 3f, p.y + 2.5f), Size((p.w - 6f).coerceAtLeast(8f), 3.5f), CornerRadius(2f, 2f))
            }
            "pedestal" -> {
                drawRoundRect(Color(0xFF1E293B), Offset(p.x, p.y + 8f), Size(p.w, (p.h - 8f).coerceAtLeast(10f)), CornerRadius(6f, 6f))
                drawRoundRect(Color(0xFF334155), Offset(p.x + 7f, p.y + 18f), Size((p.w - 14f).coerceAtLeast(8f), (p.h - 26f).coerceAtLeast(6f)), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFF6366F1), Offset(p.x - 2f, p.y), Size(p.w + 4f, 11f), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFFC7D2FE), Offset(p.x + 4f, p.y + 2.5f), Size((p.w - 8f).coerceAtLeast(8f), 3f), CornerRadius(2f, 2f))
            }
            "deck" -> {
                drawRoundRect(Color(0xFF0F172A), Offset(p.x, p.y), Size(p.w, p.h), CornerRadius(7f, 7f))
                drawRoundRect(Color(0xFF10B981), Offset(p.x + 2f, p.y + 2f), Size((p.w - 4f).coerceAtLeast(8f), 6f), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFFA7F3D0), Offset(p.x + 6f, p.y + 3f), Size((p.w - 12f).coerceAtLeast(6f), 2.5f), CornerRadius(2f, 2f))
            }
            "ice_deck" -> {
                drawRoundRect(Color(0xFF0284C7), Offset(p.x, p.y + 6f), Size(p.w, (p.h - 6f).coerceAtLeast(10f)), CornerRadius(6f, 6f))
                drawRoundRect(Color(0xFF7DD3FC), Offset(p.x - 2f, p.y), Size(p.w + 4f, 12f), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFFE0F2FE), Offset(p.x + 4f, p.y + 2.5f), Size((p.w - 8f).coerceAtLeast(8f), 3.5f), CornerRadius(2f, 2f))
            }
            else -> {
                drawRoundRect(Color(0xFF334155), Offset(p.x, p.y), Size(p.w, p.h), CornerRadius(5f, 5f))
            }
        }
    }
}

private fun DrawScope.drawHandcraftedLevel(
    v: LevelVisual.Handcrafted,
    t: Float,
    interactBoost: Float = 0f,
    modelToggled: Boolean = false
) {
    // 1. Thermal updraft column (tied to steam/heat/volcano models)
    v.updraft?.let { upd ->
        drawRect(Color(0x1438BDF8), Offset(upd.x, 180f), Size(upd.w, FLOOR_Y - 180f))
        for (k in 0 until 4) {
            val ux = upd.x + 12f + (k / 3f) * (upd.w - 24f)
            val uy = FLOOR_Y - 20f - ((t * 95f + k * 72f) % 340f)
            drawLine(Color(0x5238BDF8), Offset(ux, uy), Offset(ux, uy - 22f), strokeWidth = 2f, cap = StrokeCap.Round)
        }
    }

    // 2. Black hole / White hole gravity field (drawn cleanly behind the target model)
    v.bh?.let { bh ->
        val isRepulsor = bh.strength < 0f
        for (r in 3 downTo 1) {
            val ringCol = if (isRepulsor) Color(0xFF38BDF8).copy(alpha = 0.18f * r) else Color(0xFFA855F7).copy(alpha = 0.18f * r)
            drawCircle(ringCol, 16f + r * 11f + sin(t * 3.5f + r) * 3f, Offset(bh.x, bh.y), style = Stroke(4f))
        }
        drawCircle(if (isRepulsor) Color(0xFFE0F2FE) else Color(0xFF09090B), 18f, Offset(bh.x, bh.y))
        drawCircle(if (isRepulsor) Color(0xFF0284C7) else Color(0xFFFACC15), 19f, Offset(bh.x, bh.y), style = Stroke(3f))
    }

    // 3. Main Target Model + Motion (100% aligned with ModelColliders transforms — zero random objects!)
    when (v.motion) {
        "static" -> {
            drawDetailedModel(v.model, v.cx, v.topY, v.w, v.h, t, interactBoost, modelToggled)
        }
        "tilt" -> {
            val cy = v.topY + v.h / 2f
            withTransform({
                translate(v.cx, cy)
                rotate(v.tiltAngle * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w, v.h, t, interactBoost, modelToggled)
            }
        }
        "slide" -> {
            val sx = v.cx + sin(t * v.spd) * v.amp
            if (v.topY + v.h < FLOOR_Y - 10f) {
                drawLine(Color(0x6694A3B8), Offset(v.cx - v.amp - 16f, v.topY + v.h / 2f), Offset(v.cx + v.amp + 16f, v.topY + v.h / 2f), 3f)
            }
            drawDetailedModel(v.model, sx, v.topY, v.w, v.h, t, interactBoost, modelToggled)
        }
        "elev" -> {
            val cy = v.topY + v.h / 2f + sin(t * v.spd) * v.amp
            drawLine(Color(0x6694A3B8), Offset(v.cx, (v.topY - v.amp).coerceAtLeast(180f)), Offset(v.cx, FLOOR_Y), 2.5f)
            drawDetailedModel(v.model, v.cx, cy - v.h / 2f, v.w, v.h, t, interactBoost, modelToggled)
        }
        "seesaw" -> {
            val py = v.topY + v.h / 2f
            val baseTri = Path().apply { moveTo(v.cx - 16f, FLOOR_Y); lineTo(v.cx, py); lineTo(v.cx + 16f, FLOOR_Y); close() }
            drawPath(baseTri, Color(0xFF94A3B8))
            withTransform({
                translate(v.cx, py)
                rotate(sin(t * v.spd) * v.amp * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w, v.h, t, interactBoost, modelToggled)
            }
        }
        "spin" -> {
            val py = v.topY + v.h / 2f
            val rSpd = v.spd
            drawRect(Color(0xFFCBD5E1), Offset(v.cx - 4f, py), Size(8f, FLOOR_Y - py))
            withTransform({
                translate(v.cx, py)
                rotate(t * rSpd * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w * 2f, v.h, t, interactBoost, modelToggled)
                rotate(90f, Offset.Zero) {
                    drawDetailedModel(v.model, 0f, -v.h / 2f, v.w * 2f, v.h, t, interactBoost, modelToggled)
                }
                drawCircle(Color(0xFFFACC15), 8f, Offset.Zero)
            }
        }
        "pendulum" -> {
            val pivotY = (v.topY - 120f).coerceAtLeast(220f)
            val arm = (v.topY + v.h / 2f) - pivotY
            val a = sin(t * v.spd) * v.amp
            val px = v.cx + sin(a) * arm
            val py = pivotY + cos(a) * arm
            drawLine(Color(0xFF94A3B8), Offset(v.cx, pivotY), Offset(px, py), 2.5f)
            drawCircle(Color(0xFF64748B), 4.5f, Offset(v.cx, pivotY))
            withTransform({
                translate(px, py)
                rotate((-a * 0.42f + v.tiltAngle) * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w, v.h, t, interactBoost, modelToggled)
            }
        }
        "orbit" -> {
            val rad = v.amp
            val py = v.topY + v.h / 2f
            drawCircle(Color(0x5594A3B8), rad, Offset(v.cx, py), style = Stroke(2f))
            drawCircle(Color(0xFF3B82F6), 14f, Offset(v.cx, py))
            for (i in 0 until 3) {
                val a = t * v.spd + i * (PI.toFloat() * 2f / 3f)
                val px = v.cx + cos(a) * rad
                val py2 = py + sin(a) * rad
                drawDetailedModel(v.model, px, py2 - v.h / 2f, v.w, v.h, t, interactBoost, modelToggled)
            }
        }
    }
}

private fun DrawScope.drawSignatureLevel(idx: Int, t: Float) {
    when (idx) {
        0 -> { // Cheeseburger
            drawRoundRect(Color(0xFFE5A34E), Offset(262f, 634f), Size(96f, 22f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF6B3423), Offset(256f, 613f), Size(108f, 22f), CornerRadius(8f, 8f))
            drawRect(Color(0xFFFBBF24), Offset(260f, 613f), Size(100f, 10f))
            drawRoundRect(Color(0xFF22C55E), Offset(258f, 600f), Size(104f, 13f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFFEF4444), Offset(264f, 591f), Size(92f, 10f), CornerRadius(5f, 5f))
            val bun = Path().apply {
                moveTo(260f, 592f)
                quadraticTo(266f, 556f, 311f, 556f)
                quadraticTo(356f, 556f, 362f, 592f)
                close()
            }
            drawPath(bun, Color(0xFFE5A34E))
            listOf(Offset(292f, 572f), Offset(310f, 566f), Offset(328f, 572f), Offset(302f, 580f), Offset(320f, 580f)).forEach {
                drawOval(Color(0xFFFEF3C7), Offset(it.x - 3f, it.y - 1.5f), Size(6f, 3f))
            }
        }
        1 -> { // Pancake Stack
            drawRoundRect(Color(0xFFE2E8F0), Offset(254f, 638f), Size(114f, 18f), CornerRadius(9f, 9f))
            for (i in 0 until 4) {
                val y = 620f - i * 19f
                drawRoundRect(Color(0xFFD99B38), Offset(264f + i * 2f, y), Size(94f - i * 4f, 18f), CornerRadius(9f, 9f))
                drawRoundRect(Color(0xFFF3C677), Offset(266f + i * 2f, y), Size(90f - i * 4f, 7f), CornerRadius(4f, 4f))
            }
            drawRoundRect(Color(0xFFFEF08A), Offset(298f, 551f), Size(26f, 12f), CornerRadius(3f, 3f))
        }
        2 -> { // French Fries
            listOf(280f, 292f, 304f, 316f, 328f).forEachIndexed { i, x ->
                drawRoundRect(Color(0xFFFACC15), Offset(x, 524f + (i % 2) * 8f), Size(10f, 54f), CornerRadius(3f, 3f))
            }
            val cup = Path().apply { moveTo(270f, 566f); lineTo(352f, 566f); lineTo(342f, 656f); lineTo(280f, 656f); close() }
            drawPath(cup, Color(0xFFDC2626))
            drawCircle(Color(0xFFFACC15), 14f, Offset(311f, 610f))
        }
        3 -> { // Piña Colada
            drawRoundRect(Color(0xFFCBD5E1), Offset(286f, 646f), Size(50f, 10f), CornerRadius(4f, 4f))
            drawRect(Color(0xFFCBD5E1), Offset(306f, 594f), Size(10f, 52f))
            drawRoundRect(Color(0xFFFEF9C3), Offset(282f, 514f), Size(58f, 82f), CornerRadius(14f, 14f))
            drawCircle(Color(0xFFFACC15), 14f, Offset(340f, 518f))
            drawLine(Color(0xFFEC4899), Offset(298f, 514f), Offset(288f, 482f), 4f)
        }
        4 -> { // Mona Lisa
            drawRoundRect(Color(0xFF92400E), Offset(262f, 504f), Size(98f, 152f), CornerRadius(5f, 5f))
            drawRect(Color(0xFFD97706), Offset(268f, 510f), Size(86f, 140f))
            drawRect(Color(0xFF6B7280), Offset(274f, 516f), Size(74f, 128f))
            drawRect(Color(0xFF4B5563), Offset(274f, 578f), Size(74f, 66f))
            drawCircle(Color(0xFF27272A), 22f, Offset(311f, 558f))
            drawOval(Color(0xFFFDE68A), Offset(297f, 542f), Size(28f, 36f))
            drawCircle(Color(0xFF18181B), 2f, Offset(306f, 557f))
            drawCircle(Color(0xFF18181B), 2f, Offset(316f, 557f))
            drawArc(Color(0xFF78350F), 20f, 140f, false, Offset(306f, 559f), Size(10f, 10f), style = Stroke(1.5f))
        }
        5 -> { // Moai Statue
            drawRoundRect(Color(0xFF78716C), Offset(282f, 488f), Size(58f, 168f), CornerRadius(8f, 8f))
            drawRect(Color(0xFF57534E), Offset(274f, 518f), Size(48f, 12f))
            val nose = Path().apply { moveTo(282f, 530f); lineTo(266f, 578f); lineTo(282f, 582f); close() }
            drawPath(nose, Color(0xFFA8A29E))
            drawRect(Color(0xFF44403C), Offset(280f, 602f), Size(24f, 5f))
        }
        6 -> { // Ice Cream Cone
            val cone = Path().apply { moveTo(282f, 556f); lineTo(340f, 556f); lineTo(311f, 656f); close() }
            drawPath(cone, Color(0xFFD97706))
            drawCircle(Color(0xFFF472B6), 28f, Offset(311f, 538f))
            drawCircle(Color(0xFFFEF08A), 18f, Offset(311f, 514f))
            drawCircle(Color(0xFFEF4444), 6f, Offset(311f, 494f))
        }
        7 -> { // Statue of Liberty
            drawRect(Color(0xFF6B421D), Offset(252f, 642f), Size(116f, 14f))
            drawRect(Color(0xFF7C4D23), Offset(260f, 628f), Size(100f, 14f))
            drawRect(Color(0xFF6B421D), Offset(266f, 594f), Size(88f, 34f))
            drawRect(Color(0xFF8C5828), Offset(262f, 582f), Size(96f, 12f))
            val robe = Path().apply { moveTo(284f, 582f); lineTo(336f, 582f); lineTo(331f, 488f); lineTo(289f, 488f); close() }
            drawPath(robe, Color(0xFF5B9A8B))
            val arm = Path().apply { moveTo(290f, 496f); lineTo(270f, 434f); lineTo(281f, 431f); lineTo(299f, 488f); close() }
            drawPath(arm, Color(0xFF5B9A8B))
            drawRect(Color(0xFF5B9A8B), Offset(268f, 426f), Size(18f, 8f))
            val flame = Path().apply {
                moveTo(277f, 405f); quadraticTo(287f, 417f, 282f, 426f); lineTo(272f, 426f); quadraticTo(267f, 417f, 277f, 405f); close()
            }
            drawPath(flame, Color(0xFFFACC15))
            drawCircle(Color(0xFF5B9A8B), 13f, Offset(310f, 458f))
            drawRect(Color(0xFF5B9A8B), Offset(303f, 470f), Size(14f, 20f))
            listOf(-63f, -31.5f, 0f, 31.5f, 63f).forEach { deg ->
                withTransform({ translate(310f, 454f); rotate(deg, Offset.Zero) }) {
                    val spike = Path().apply { moveTo(-3f, -10f); lineTo(0f, -23f); lineTo(3f, -10f); close() }
                    drawPath(spike, Color(0xFF5B9A8B))
                }
            }
        }
        8 -> { // Van Gogh's Ear
            drawRoundRect(Color(0xFFFDBA74), Offset(278f, 530f), Size(62f, 126f), CornerRadius(28f, 28f))
            drawArc(Color(0xFFEA580C), 144f, 234f, false, Offset(291f, 560f), Size(36f, 36f), style = Stroke(6f, cap = StrokeCap.Round))
            drawArc(Color(0xFFEA580C), 0f, 250f, false, Offset(296f, 605f), Size(22f, 22f), style = Stroke(6f, cap = StrokeCap.Round))
        }
        9 -> { // The Moon
            drawCircle(Color(0xFFE2E8F0), 58f, Offset(311f, 598f))
            drawCircle(Color(0xFFCBD5E1), 12f, Offset(292f, 578f))
            drawCircle(Color(0xFFCBD5E1), 15f, Offset(330f, 592f))
            drawCircle(Color(0xFFCBD5E1), 9f, Offset(304f, 622f))
        }
        10 -> { // Whistler's Mother
            drawRoundRect(Color(0xFF18181B), Offset(258f, 514f), Size(106f, 142f), CornerRadius(4f, 4f))
            drawRect(Color(0xFFD4D4D8), Offset(266f, 522f), Size(90f, 126f))
            drawRect(Color(0xFF27272A), Offset(306f, 566f), Size(36f, 76f))
            drawCircle(Color(0xFFFDE68A), 12f, Offset(314f, 556f))
            drawCircle(Color.White, 9f, Offset(320f, 550f))
        }
        11 -> { // The Bill
            drawRect(Color.White, Offset(266f, 518f), Size(90f, 138f))
            drawRect(Color(0xFFD4D4D8), Offset(266f, 518f), Size(90f, 138f), style = Stroke(2f))
            drawCanvasLabel("CHECK", 290f, 538f, Color(0xFF18181B), 11f)
            var y = 552f
            while (y < 626f) {
                drawRect(Color(0xFFA1A1AA), Offset(276f, y), Size(42f, 4f))
                drawRect(Color(0xFFA1A1AA), Offset(328f, y), Size(18f, 4f))
                y += 16f
            }
            drawRect(Color(0xFF10B981), Offset(276f, 636f), Size(70f, 6f))
        }
        12 -> { // Saturn
            drawCircle(Color(0xFFF59E0B), 32f, Offset(311f, 581f))
            withTransform({ translate(311f, 581f); rotate(-12.6f, Offset.Zero) }) {
                drawOval(Color(0xFFFDE68A), Offset(-68f, -12f), Size(136f, 24f), style = Stroke(10f))
            }
        }
        13 -> { // Stamp Collection
            drawRoundRect(Color(0xFFFEF3C7), Offset(256f, 536f), Size(110f, 120f), CornerRadius(6f, 6f))
            val cols = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFA855F7))
            for (i in 0 until 4) {
                val x = 266f + (i % 2) * 48f
                val y = 548f + (i / 2) * 52f
                drawRect(Color.White, Offset(x, y), Size(40f, 42f))
                drawRect(cols[i], Offset(x + 4f, y + 4f), Size(32f, 34f))
            }
        }
        14 -> { // Kevin Bacon
            drawRoundRect(Color(0xFFFDE68A), Offset(268f, 514f), Size(86f, 142f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF78350F), Offset(268f, 510f), Size(86f, 32f), CornerRadius(12f, 12f))
            drawRect(Color(0xFF18181B), Offset(280f, 558f), Size(22f, 12f))
            drawRect(Color(0xFF18181B), Offset(320f, 558f), Size(22f, 12f))
            drawRect(Color(0xFF18181B), Offset(302f, 562f), Size(18f, 4f))
            drawArc(Color(0xFF92400E), 15f, 150f, false, Offset(297f, 580f), Size(28f, 28f), style = Stroke(3f))
            drawRect(Color(0xFF18181B), Offset(274f, 624f), Size(74f, 32f))
        }
        15 -> { // A Black Hole
            for (i in 3 downTo 1) {
                drawCircle(Color(0xFFA855F7).copy(alpha = 0.18f * i), 26f + i * 14f + sin(t * 3f + i) * 3f, Offset(308f, 526f), style = Stroke(4.5f))
            }
            drawCircle(Color(0xFF09090B), 26f, Offset(308f, 526f))
            drawCircle(Color(0xFFFACC15), 27f, Offset(308f, 526f), style = Stroke(3f))
            drawRoundRect(Color(0xFF4C1D95), Offset(268f, 496f), Size(80f, 18f), CornerRadius(9f, 9f))
            drawRoundRect(Color(0xFFFACC15), Offset(274f, 496f), Size(68f, 5f), CornerRadius(3f, 3f))
        }
        16 -> { // Eiffel Tower
            val tower = Path().apply {
                moveTo(256f, 656f); lineTo(286f, 540f); lineTo(303f, 444f); lineTo(319f, 444f)
                lineTo(336f, 540f); lineTo(366f, 656f); lineTo(340f, 656f)
                quadraticTo(311f, 606f, 282f, 656f); close()
            }
            drawPath(tower, Color(0xFF78716C))
            drawRect(Color(0xFF57534E), Offset(272f, 588f), Size(78f, 8f))
            drawRect(Color(0xFF57534E), Offset(286f, 536f), Size(50f, 8f))
            drawRect(Color(0xFF57534E), Offset(296f, 440f), Size(30f, 8f))
        }
        17 -> { // Leaning Tower
            drawPolyFilled(rotatedBoxPoly(274f, 470f, 60f, 186f, 304f, 656f, 0.16f), Color(0xFFE7E5E4))
            drawPolyFilled(rotatedBoxPoly(282f, 438f, 44f, 32f, 304f, 656f, 0.16f), Color(0xFFD6D3D1))
        }
        18 -> { // Loading Bar
            val x = 298f + sin(t * 1.4f) * 38f
            drawRoundRect(Color(0xFFE4E4E7), Offset(x - 44f, 544f), Size(88f, 20f), CornerRadius(10f, 10f))
            val pct = 0.25f + (sin(t * 2f) * 0.5f + 0.5f) * 0.7f
            drawRoundRect(Color(0xFF10B981), Offset(x - 42f, 546f), Size(84f * pct, 16f), CornerRadius(8f, 8f))
        }
        19 -> { // Wi-Fi Signal
            drawCircle(Color(0xFF3B82F6), 14f, Offset(311f, 641f))
            drawArc(Color(0xFF3B82F6), 225f, 90f, false, Offset(255f, 585f), Size(112f, 112f), style = Stroke(12f, cap = StrokeCap.Round))
            drawArc(Color(0xFF3B82F6), 225f, 90f, false, Offset(213f, 543f), Size(196f, 196f), style = Stroke(12f, cap = StrokeCap.Round))
        }
    }
}
