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
    creatorPhoto: ImageBitmap? = null
) {
    when (val v = level.visual) {
        is LevelVisual.Signature -> drawSignatureLevel(v.index, t)
        is LevelVisual.Handcrafted -> drawHandcraftedLevel(v, t)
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
                val col = when (s.mat) {
                    "ice" -> Color(0xFF7DD3FC)
                    "bouncy" -> Color(0xFFEC4899)
                    else -> Color(0xFF334155)
                }
                drawPolyFilled(s.poly, col)
            }
        }
    }
}

private fun DrawScope.drawHandcraftedLevel(v: LevelVisual.Handcrafted, t: Float) {
    // 1. Updraft column
    v.updraft?.let { upd ->
        drawRect(Color(0x1438BDF8), Offset(upd.x, 180f), Size(upd.w, FLOOR_Y - 180f))
        for (k in 0 until 4) {
            val ux = upd.x + 12f + (k / 3f) * (upd.w - 24f)
            val uy = FLOOR_Y - 20f - ((t * 95f + k * 72f) % 340f)
            drawLine(Color(0x5238BDF8), Offset(ux, uy), Offset(ux, uy - 22f), strokeWidth = 2f, cap = StrokeCap.Round)
        }
    }

    // 2. Obstacles
    when (v.obs) {
        "wall" -> {
            val wh = 128f + (v.idx % 3) * 16f
            drawRoundRect(Color(0xFF64748B), Offset(208f, FLOOR_Y - wh), Size(16f, wh), CornerRadius(5f, 5f))
            var y = FLOOR_Y - wh + 8f
            while (y < FLOOR_Y - 8f) {
                drawRect(Color(0xFFF59E0B), Offset(208f, y), Size(16f, 6f))
                y += 22f
            }
        }
        "ceiling" -> {
            drawRoundRect(Color(0xFF334155), Offset(170f, 290f), Size(118f, 16f), CornerRadius(6f, 6f))
            drawRect(Color(0xFFEF4444), Offset(178f, 302f), Size(102f, 4f))
        }
        "bumper" -> {
            val pulse = 1f + sin(t * 5f) * 0.06f
            withTransform({
                translate(216f, 456f)
                scale(pulse, pulse, Offset.Zero)
            }) {
                drawCircle(Color(0xFFEC4899), 18f, Offset.Zero)
                drawCircle(Color(0xFFFEF08A), 14f, Offset.Zero, style = Stroke(3f))
            }
        }
        "gate" -> {
            val gy = 486f + sin(t * 1.8f) * 56f
            drawLine(Color(0xFFE4E4E7), Offset(214f, 390f), Offset(214f, 580f), 2f)
            drawRoundRect(Color(0xFF475569), Offset(207f, gy - 38f), Size(14f, 76f), CornerRadius(5f, 5f))
            drawRect(Color(0xFF38BDF8), Offset(211f, gy - 26f), Size(6f, 52f))
        }
        "spinner_gate" -> {
            withTransform({
                translate(216f, 488f)
                rotate(t * 1.45f * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawRoundRect(Color(0xFFDC2626), Offset(-36f, -6f), Size(72f, 12f), CornerRadius(5f, 5f))
                drawCircle(Color(0xFFFEF08A), 5f, Offset.Zero)
            }
        }
        "twin_bounce" -> {
            drawRoundRect(Color(0xFF2563EB), Offset(196f, FLOOR_Y - 22f), Size(54f, 14f), CornerRadius(6f, 6f))
            drawRect(Color(0xFF1E293B), Offset(202f, FLOOR_Y - 8f), Size(6f, 8f))
            drawRect(Color(0xFF1E293B), Offset(238f, FLOOR_Y - 8f), Size(6f, 8f))
            drawRect(Color(0xFFFACC15), Offset(204f, FLOOR_Y - 20f), Size(38f, 4f))
        }
    }

    // 3. Main Target Model + Motion
    when (v.motion) {
        "static" -> {
            if (v.bh != null) {
                val bh = v.bh
                val isRepulsor = bh.strength < 0f
                for (r in 3 downTo 1) {
                    val ringCol = if (isRepulsor) Color(0xFF38BDF8).copy(alpha = 0.18f * r) else Color(0xFFA855F7).copy(alpha = 0.18f * r)
                    drawCircle(ringCol, 16f + r * 11f + sin(t * 3.5f + r) * 3f, Offset(bh.x, bh.y), style = Stroke(4f))
                }
                drawCircle(if (isRepulsor) Color(0xFFE0F2FE) else Color(0xFF09090B), 18f, Offset(bh.x, bh.y))
                drawCircle(if (isRepulsor) Color(0xFF0284C7) else Color(0xFFFACC15), 19f, Offset(bh.x, bh.y), style = Stroke(3f))
                val padY = 538f
                drawRoundRect(if (isRepulsor) Color(0xFF0369A1) else Color(0xFF4C1D95), Offset(v.cx - v.w / 2f, padY), Size(v.w, v.h), CornerRadius(6f, 6f))
                drawRect(Color(0xFFFACC15), Offset(v.cx - v.w / 2f + 4f, padY), Size(v.w - 8f, 4f))
            } else {
                drawDetailedModel(v.model, v.cx, v.topY, v.w, v.h, t)
            }
        }
        "slide" -> {
            val baseY = if (v.h < 40f) 548f else FLOOR_Y - v.h
            val sx = v.cx + sin(t * v.spd) * 38f
            if (v.h < 40f) {
                drawLine(Color(0xFFE4E4E7), Offset(v.cx - 56f, baseY + v.h / 2f), Offset(v.cx + 56f, baseY + v.h / 2f), 3f)
            }
            drawDetailedModel(v.model, sx, baseY, v.w, v.h, t)
        }
        "elev" -> {
            val py = 532f + sin(t * v.spd) * 44f
            drawLine(Color(0xFFE4E4E7), Offset(v.cx, 440f), Offset(v.cx, FLOOR_Y), 3f)
            drawDetailedModel(v.model, v.cx, py - v.h / 2f, v.w, v.h, t)
        }
        "seesaw" -> {
            val py = 564f
            val baseTri = Path().apply { moveTo(v.cx - 18f, FLOOR_Y); lineTo(v.cx, py); lineTo(v.cx + 18f, FLOOR_Y); close() }
            drawPath(baseTri, Color(0xFF94A3B8))
            withTransform({
                translate(v.cx, py)
                rotate(sin(t * v.spd) * 0.22f * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w, v.h, t)
            }
        }
        "spin" -> {
            val py = 520f
            val rSpd = 0.62f + (v.idx / 100f) * 0.3f
            drawRect(Color(0xFFCBD5E1), Offset(v.cx - 4f, py), Size(8f, FLOOR_Y - py))
            withTransform({
                translate(v.cx, py)
                rotate(t * rSpd * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w * 2f, v.h, t)
                rotate(90f, Offset.Zero) {
                    drawDetailedModel(v.model, 0f, -v.h / 2f, v.w * 2f, v.h, t)
                }
                drawCircle(Color(0xFFFACC15), 8f, Offset.Zero)
            }
        }
        "pendulum" -> {
            val pivotY = 368f
            val arm = 148f
            val a = sin(t * v.spd) * 0.34f
            val px = v.cx + sin(a) * arm
            val py = pivotY + cos(a) * arm
            drawLine(Color(0xFF94A3B8), Offset(v.cx, pivotY), Offset(px, py), 2.5f)
            withTransform({
                translate(px, py)
                rotate(-a * 0.35f * 180f / PI.toFloat(), Offset.Zero)
            }) {
                drawDetailedModel(v.model, 0f, -v.h / 2f, v.w, v.h, t)
            }
        }
        "orbit" -> {
            val rad = 52f
            val py = 524f
            drawCircle(Color(0xFFE4E4E7), rad, Offset(v.cx, py), style = Stroke(2f))
            drawCircle(Color(0xFF3B82F6), 16f, Offset(v.cx, py))
            for (i in 0 until 3) {
                val a = t * 0.78f + i * (PI.toFloat() * 2f / 3f)
                val px = v.cx + cos(a) * rad
                val py2 = py + sin(a) * rad
                drawRoundRect(Color(0xFF38BDF8), Offset(px - v.w / 2f, py2 - v.h / 2f), Size(v.w, v.h), CornerRadius(4f, 4f))
                drawRect(Color(0xFF1E3A8A), Offset(px - 6f, py2 - v.h / 2f), Size(12f, v.h))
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
