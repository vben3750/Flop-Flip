package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws all new handcrafted models for Levels 101-200, matching ModelColliders 1:1.
 * Returns true if the model was handled here.
 */
fun DrawScope.drawNewHandcraftedModel(m: String, cx: Float, topY: Float, w: Float, h: Float, t: Float): Boolean {
    val left = cx - w / 2f
    val right = cx + w / 2f
    val bot = topY + h

    when (m) {
        "wedding_cake" -> {
            drawRoundRect(Color(0xFFFFFBF5), Offset(left, bot - 34f), Size(w, 34f), CornerRadius(6f, 6f))
            drawRect(Color(0xFFF472B6), Offset(left + 2f, bot - 12f), Size(w - 4f, 5f))
            drawRoundRect(Color(0xFFFFF5F7), Offset(left + 10f, bot - 64f), Size(w - 20f, 30f), CornerRadius(6f, 6f))
            drawRect(Color(0xFFFBBF24), Offset(left + 12f, bot - 42f), Size(w - 24f, 4f))
            val w3 = (w - 40f).coerceAtLeast(24f)
            drawRoundRect(Color.White, Offset(cx - w3 / 2f, bot - 90f), Size(w3, 26f), CornerRadius(5f, 5f))
            drawCircle(Color(0xFFEC4899), 6f, Offset(cx, bot - 96f))
            drawCircle(Color(0xFFFACC15), 3f, Offset(cx, bot - 96f))
        }
        "espresso" -> {
            drawRoundRect(Color(0xFFDC2626), Offset(left, topY), Size(w, 24f), CornerRadius(6f, 6f))
            drawRect(Color(0xFFB91C1C), Offset(left, topY + 24f), Size(18f, h - 38f))
            drawRoundRect(Color(0xFF94A3B8), Offset(left, bot - 16f), Size(w, 16f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFFEF08A), 5f, Offset(cx + 8f, topY + 12f))
            drawRoundRect(Color.White, Offset(cx + 2f, bot - 36f), Size(20f, 20f), CornerRadius(4f, 4f))
            drawRect(Color(0xFF78350F), Offset(cx + 10f, topY + 24f), Size(4f, bot - 60f - topY))
        }
        "fondue" -> {
            drawOval(Color(0xFFDC2626), Offset(cx - w * 0.46f, topY + 2f), Size(w * 0.92f, 44f))
            drawOval(Color(0xFFFACC15), Offset(cx - w * 0.36f, topY + 6f), Size(w * 0.72f, 16f))
            drawRoundRect(Color(0xFF334155), Offset(cx - w * 0.34f, topY + 40f), Size(w * 0.68f, bot - (topY + 40f)), CornerRadius(4f, 4f))
            drawOval(Color(0xFFF97316), Offset(cx - 7f, bot - 20f), Size(14f, 14f))
        }
        "gingerbread" -> {
            drawRoundRect(Color(0xFFB45309), Offset(left + 6f, topY + 32f), Size(w - 12f, h - 32f), CornerRadius(4f, 4f))
            val roof = Path().apply { moveTo(left - 4f, topY + 34f); lineTo(cx, topY); lineTo(right + 4f, topY + 34f); close() }
            drawPath(roof, Color(0xFF92400E))
            drawPath(roof, Color.White, style = Stroke(4f))
            drawRoundRect(Color(0xFF78350F), Offset(cx - 10f, bot - 28f), Size(20f, 28f), CornerRadius(8f, 8f))
            drawCircle(Color(0xFFEF4444), 4f, Offset(cx, topY + 18f))
            drawCircle(Color(0xFF22C55E), 4f, Offset(left + 18f, topY + 48f))
            drawCircle(Color(0xFF38BDF8), 4f, Offset(right - 18f, topY + 48f))
        }
        "chocolate_fountain" -> {
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, bot - 24f), Size(w, 24f), CornerRadius(6f, 6f))
            drawRect(Color(0xFF5C2D16), Offset(cx - 8f, topY), Size(16f, h - 22f))
            drawRoundRect(Color(0xFF78350F), Offset(left + 8f, bot - 52f), Size(w - 16f, 14f), CornerRadius(6f, 6f))
            val w2 = (w - 32f).coerceAtLeast(22f)
            drawRoundRect(Color(0xFF92400E), Offset(cx - w2 / 2f, bot - 78f), Size(w2, 12f), CornerRadius(6f, 6f))
            drawCircle(Color(0xFF78350F), 9f, Offset(cx, topY + 6f))
        }
        "macaron_spire" -> {
            val cols = listOf(Color(0xFFF472B6), Color(0xFF34D399), Color(0xFFA78BFA), Color(0xFFFBBF24))
            for (i in 0 until 4) {
                val my = bot - 12f - i * 24f
                val mw = (w - i * 8f).coerceAtLeast(22f)
                drawRoundRect(cols[i], Offset(cx - mw / 2f, my - 10f), Size(mw, 20f), CornerRadius(9f, 9f))
                drawRect(Color.White, Offset(cx - mw / 2f + 2f, my - 2f), Size(mw - 4f, 4f))
            }
        }
        "pineapple" -> {
            val l1 = Path().apply { moveTo(cx - 14f, topY + 28f); lineTo(cx, topY); lineTo(cx + 14f, topY + 28f); close() }
            val l2 = Path().apply { moveTo(cx - 20f, topY + 34f); lineTo(cx - 18f, topY + 8f); lineTo(cx - 4f, topY + 30f); close() }
            val l3 = Path().apply { moveTo(cx + 4f, topY + 30f); lineTo(cx + 18f, topY + 8f); lineTo(cx + 20f, topY + 34f); close() }
            drawPath(l2, Color(0xFF15803D)); drawPath(l3, Color(0xFF15803D)); drawPath(l1, Color(0xFF22C55E))
            drawOval(Color(0xFFF59E0B), Offset(cx - w * 0.44f, bot - h * 0.68f), Size(w * 0.88f, h * 0.68f))
            drawOval(Color(0xFFD97706), Offset(cx - w * 0.44f, bot - h * 0.68f), Size(w * 0.88f, h * 0.68f), style = Stroke(2f))
        }
        "dim_sum" -> {
            for (i in 0 until 3) {
                val y = bot - 26f - i * 25f
                val bw = w - i * 4f
                drawRoundRect(Color(0xFFD6A86E), Offset(cx - bw / 2f, y), Size(bw, 24f), CornerRadius(5f, 5f))
                drawRect(Color(0xFFA16207), Offset(cx - bw / 2f, y + 18f), Size(bw, 4f))
            }
            drawArc(Color(0xFFE7C798), 180f, 180f, true, Offset(cx - w * 0.42f, bot - 92f), Size(w * 0.84f, 32f))
        }
        "sushi_boat" -> {
            val boat = Path().apply { moveTo(left - 6f, topY + 14f); lineTo(right + 6f, topY + 14f); lineTo(right - 12f, bot); lineTo(left + 12f, bot); close() }
            drawPath(boat, Color(0xFF92400E))
            drawRect(Color(0xFFB45309), Offset(left + 6f, topY + 18f), Size(w - 12f, 5f))
            drawRoundRect(Color.White, Offset(cx - 22f, topY + 4f), Size(18f, 10f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFFB7185), Offset(cx - 22f, topY + 1f), Size(18f, 5f), CornerRadius(3f, 3f))
            drawRoundRect(Color.White, Offset(cx + 4f, topY + 2f), Size(20f, 12f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFF97316), Offset(cx + 4f, topY - 1f), Size(20f, 5f), CornerRadius(3f, 3f))
        }
        "sundae" -> {
            drawRoundRect(Color(0xFFBAE6FD), Offset(cx - 20f, bot - 10f), Size(40f, 10f), CornerRadius(4f, 4f))
            val dish = Path().apply { moveTo(left + 4f, topY + 26f); lineTo(right - 4f, topY + 26f); lineTo(cx + 12f, bot - 10f); lineTo(cx - 12f, bot - 10f); close() }
            drawPath(dish, Color(0xFFE0F2FE))
            drawOval(Color(0xFFFFFBF5), Offset(cx - w * 0.38f, topY + 4f), Size(w * 0.76f, 34f))
            drawArc(Color(0xFF78350F), 180f, 180f, true, Offset(cx - w * 0.34f, topY + 6f), Size(w * 0.68f, 20f))
            drawCircle(Color(0xFFDC2626), 7f, Offset(cx, topY + 4f))
        }
        "cocktail_shaker" -> {
            val body = Path().apply { moveTo(left + 6f, topY + 26f); lineTo(right - 6f, topY + 26f); lineTo(right - 12f, bot); lineTo(left + 12f, bot); close() }
            drawPath(body, Color(0xFFCBD5E1))
            val cone = Path().apply { moveTo(cx - 10f, topY + 10f); lineTo(cx + 10f, topY + 10f); lineTo(right - 6f, topY + 26f); lineTo(left + 6f, topY + 26f); close() }
            drawPath(cone, Color(0xFFE2E8F0))
            drawRoundRect(Color(0xFF94A3B8), Offset(cx - 8f, topY), Size(16f, 10f), CornerRadius(3f, 3f))
            drawRect(Color.White.copy(alpha = 0.55f), Offset(cx - 6f, topY + 28f), Size(4f, h - 34f))
        }
        "french_press" -> {
            drawRoundRect(Color(0xCCE0F2FE), Offset(left + 6f, topY + 18f), Size(w - 12f, h - 18f), CornerRadius(6f, 6f))
            drawRect(Color(0xFF78350F), Offset(left + 8f, topY + h * 0.42f), Size(w - 16f, h * 0.54f))
            drawRoundRect(Color(0xFF334155), Offset(left + 4f, topY + 12f), Size(w - 8f, 8f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFF334155), 6f, Offset(cx, topY + 6f))
            drawLine(Color(0xFF94A3B8), Offset(cx, topY + 12f), Offset(cx, bot - 16f), 3f)
        }
        "cotton_candy" -> {
            val cone = Path().apply { moveTo(cx - 7f, topY + 48f); lineTo(cx + 7f, topY + 48f); lineTo(cx + 3f, bot); lineTo(cx - 3f, bot); close() }
            drawPath(cone, Color(0xFFF5F5F4))
            drawOval(Color(0xFFF472B6), Offset(cx - w * 0.46f, topY + 2f), Size(w * 0.92f, 52f))
            drawOval(Color(0xFFFBCFE8), Offset(cx - w * 0.34f, topY + 8f), Size(w * 0.68f, 32f))
        }
        "knife_block" -> {
            val blk = Path().apply { moveTo(left + 8f, topY + 24f); lineTo(right, topY + 32f); lineTo(right - 6f, bot); lineTo(left, bot); close() }
            drawPath(blk, Color(0xFFB45309))
            drawRoundRect(Color(0xFF18181B), Offset(left + 14f, topY + 2f), Size(10f, 24f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF18181B), Offset(cx + 2f, topY + 8f), Size(10f, 22f), CornerRadius(3f, 3f))
        }
        "whisk_tower" -> {
            drawRoundRect(Color(0xFF64748B), Offset(cx - 8f, bot - 42f), Size(16f, 42f), CornerRadius(6f, 6f))
            drawOval(Color(0xFFCBD5E1), Offset(cx - w * 0.42f, topY), Size(w * 0.84f, 56f), style = Stroke(3.5f))
            drawOval(Color(0xFF94A3B8), Offset(cx - w * 0.24f, topY + 2f), Size(w * 0.48f, 52f), style = Stroke(3f))
            drawLine(Color(0xFFCBD5E1), Offset(cx, topY), Offset(cx, bot - 42f), 3f)
        }
        "champagne_cork" -> {
            drawRoundRect(Color(0xFFD6A86E), Offset(cx - 11f, topY + 22f), Size(22f, h - 22f), CornerRadius(4f, 4f))
            drawOval(Color(0xFFE7C798), Offset(cx - w * 0.44f, topY), Size(w * 0.88f, 28f))
            drawRect(Color(0xFFCA8A04), Offset(cx - 12f, topY + 24f), Size(24f, 4f))
        }
        "sydney_opera" -> {
            drawRoundRect(Color(0xFF64748B), Offset(left - 4f, bot - 14f), Size(w + 8f, 14f), CornerRadius(3f, 3f))
            val s1 = Path().apply { moveTo(left + 2f, bot - 14f); quadraticTo(left + 6f, topY + 24f, left + 14f, topY + 14f); lineTo(left + 32f, bot - 14f); close() }
            val s2 = Path().apply { moveTo(cx - 14f, bot - 14f); quadraticTo(cx - 8f, topY + 12f, cx + 4f, topY); lineTo(cx + 24f, bot - 14f); close() }
            val s3 = Path().apply { moveTo(cx + 14f, bot - 14f); quadraticTo(cx + 22f, topY + 26f, right - 12f, topY + 18f); lineTo(right, bot - 14f); close() }
            drawPath(s1, Color(0xFFF8FAFC)); drawPath(s2, Color.White); drawPath(s3, Color(0xFFE2E8F0))
            drawPath(s2, Color(0xFFCBD5E1), style = Stroke(1.5f))
        }
        "colosseum" -> {
            drawRoundRect(Color(0xFFD6B98C), Offset(left, topY + 16f), Size(w, h - 16f), CornerRadius(5f, 5f))
            val upper = Path().apply { moveTo(left, topY + 16f); lineTo(left, topY); lineTo(cx + 10f, topY + 4f); lineTo(right, topY + 16f); close() }
            drawPath(upper, Color(0xFFC2A374))
            for (r in 0 until 2) for (c in 0 until 4) {
                val ax = left + 8f + c * ((w - 22f) / 3f)
                val ay = topY + 26f + r * 26f
                drawRoundRect(Color(0xFF785A3A), Offset(ax, ay), Size(10f, 16f), CornerRadius(5f, 5f))
            }
        }
        "mayan_temple" -> {
            drawRect(Color(0xFFA8A29E), Offset(left - 6f, bot - 22f), Size(w + 12f, 22f))
            drawRect(Color(0xFF78716C), Offset(left + 4f, bot - 44f), Size(w - 8f, 22f))
            val w3 = (w - 28f).coerceAtLeast(24f)
            drawRect(Color(0xFFA8A29E), Offset(cx - w3 / 2f, bot - 66f), Size(w3, 22f))
            drawRect(Color(0xFF57534E), Offset(cx - 14f, topY), Size(28f, (bot - 66f - topY).coerceAtLeast(16f)))
            drawRect(Color(0xFFD6D3D1), Offset(cx - 6f, bot - 66f), Size(12f, 66f))
        }
        "castle_turret" -> {
            drawRect(Color(0xFF94A3B8), Offset(left + 6f, topY + 14f), Size(w - 12f, h - 14f))
            drawRect(Color(0xFF64748B), Offset(left + 2f, topY), Size(14f, 16f))
            drawRect(Color(0xFF64748B), Offset(cx - 7f, topY), Size(14f, 16f))
            drawRect(Color(0xFF64748B), Offset(right - 16f, topY), Size(14f, 16f))
            drawRoundRect(Color(0xFF1E293B), Offset(cx - 10f, bot - 30f), Size(20f, 30f), CornerRadius(10f, 10f))
            drawRect(Color(0xFFFEF08A), Offset(cx - 4f, topY + 34f), Size(8f, 14f))
        }
        "empire_state" -> {
            drawRect(Color(0xFF94A3B8), Offset(left + 4f, bot - 34f), Size(w - 8f, 34f))
            val w2 = (w - 24f).coerceAtLeast(22f)
            drawRect(Color(0xFFCBD5E1), Offset(cx - w2 / 2f, topY + 38f), Size(w2, h - 72f))
            drawRect(Color(0xFFE2E8F0), Offset(cx - 10f, topY + 18f), Size(20f, 22f))
            drawRect(Color(0xFF64748B), Offset(cx - 3f, topY), Size(6f, 20f))
            var wy = topY + 46f
            while (wy < bot - 38f) {
                drawRect(Color(0xFFFEF08A), Offset(cx - 6f, wy), Size(4f, 5f))
                drawRect(Color(0xFFFEF08A), Offset(cx + 2f, wy), Size(4f, 5f))
                wy += 12f
            }
        }
        "burj_khalifa" -> {
            drawRect(Color(0xFF94A3B8), Offset(left + 4f, bot - 24f), Size(w - 8f, 24f))
            drawRect(Color(0xFFBAE6FD), Offset(cx - 14f, bot - 58f), Size(28f, 34f))
            drawRect(Color(0xFFE0F2FE), Offset(cx - 9f, topY + 28f), Size(18f, h - 86f))
            val spire = Path().apply { moveTo(cx - 6f, topY + 28f); lineTo(cx, topY); lineTo(cx + 6f, topY + 28f); close() }
            drawPath(spire, Color(0xFF38BDF8))
        }
        "space_needle" -> {
            val legs = Path().apply { moveTo(cx - 14f, bot); lineTo(cx - 6f, topY + 28f); lineTo(cx + 6f, topY + 28f); lineTo(cx + 14f, bot); close() }
            drawPath(legs, Color(0xFFE2E8F0))
            drawOval(Color(0xFFF8FAFC), Offset(cx - w * 0.52f, topY + 13f), Size(w * 1.04f, 18f))
            drawOval(Color(0xFF38BDF8), Offset(cx - w * 0.40f, topY + 17f), Size(w * 0.80f, 7f))
            drawRect(Color(0xFF94A3B8), Offset(cx - 3f, topY), Size(6f, 16f))
        }
        "water_tower" -> {
            drawRect(Color(0xFF475569), Offset(left + 12f, bot - 36f), Size(6f, 36f))
            drawRect(Color(0xFF475569), Offset(right - 18f, bot - 36f), Size(6f, 36f))
            drawRoundRect(Color(0xFFB45309), Offset(left + 6f, topY + 20f), Size(w - 12f, h - 54f), CornerRadius(4f, 4f))
            val roof = Path().apply { moveTo(left + 2f, topY + 20f); lineTo(cx, topY); lineTo(right - 2f, topY + 20f); close() }
            drawPath(roof, Color(0xFF78350F))
        }
        "igloo" -> {
            drawArc(Color(0xFFE0F2FE), 180f, 180f, true, Offset(cx - w * 0.5f, bot - h * 0.88f), Size(w, h * 1.76f))
            drawArc(Color(0xFF7DD3FC), 180f, 180f, false, Offset(cx - w * 0.5f, bot - h * 0.88f), Size(w, h * 1.76f), style = Stroke(2f))
            drawArc(Color(0xFF0C4A6E), 180f, 180f, true, Offset(cx - 12f, bot - 18f), Size(24f, 36f))
        }
        "snowman" -> {
            drawCircle(Color.White, w * 0.44f, Offset(cx, bot - 22f))
            drawCircle(Color.White, w * 0.34f, Offset(cx, bot - 54f))
            drawCircle(Color.White, 13f, Offset(cx, topY + 26f))
            drawRect(Color(0xFFEF4444), Offset(cx - 14f, topY + 35f), Size(28f, 6f))
            drawRect(Color(0xFF18181B), Offset(cx - 11f, topY), Size(22f, 15f))
            drawRect(Color(0xFF18181B), Offset(cx - 16f, topY + 13f), Size(32f, 4f))
            drawCircle(Color(0xFFF97316), 3.5f, Offset(cx + 8f, topY + 26f))
        }
        "guitar" -> {
            drawOval(Color(0xFFD97706), Offset(cx - w * 0.46f, bot - 52f), Size(w * 0.92f, 52f))
            drawCircle(Color(0xFF451A03), 10f, Offset(cx, bot - 28f))
            drawRect(Color(0xFF78350F), Offset(cx - 7f, topY + 10f), Size(14f, h - 52f))
            drawRoundRect(Color(0xFF451A03), Offset(cx - 10f, topY), Size(20f, 12f), CornerRadius(3f, 3f))
            drawLine(Color(0xFFFEF3C7), Offset(cx - 2f, topY + 10f), Offset(cx - 2f, bot - 14f), 1.2f)
            drawLine(Color(0xFFFEF3C7), Offset(cx + 2f, topY + 10f), Offset(cx + 2f, bot - 14f), 1.2f)
        }
        "drum_kit" -> {
            drawCircle(Color(0xFFDC2626), 22f, Offset(cx, bot - 22f))
            drawCircle(Color(0xFFFEF3C7), 16f, Offset(cx, bot - 22f))
            drawRect(Color(0xFF94A3B8), Offset(left + 9f, topY + 24f), Size(4f, h - 24f))
            drawRect(Color(0xFF94A3B8), Offset(right - 13f, topY + 20f), Size(4f, h - 20f))
            drawOval(Color(0xFFFACC15), Offset(left, topY + 18f), Size(22f, 10f))
            drawOval(Color(0xFFFACC15), Offset(right - 22f, topY + 14f), Size(22f, 10f))
            drawRoundRect(Color(0xFF3B82F6), Offset(cx - 14f, topY + 28f), Size(28f, 14f), CornerRadius(4f, 4f))
        }
        "saxophone" -> {
            drawRoundRect(Color(0xFFEAB308), Offset(left + 8f, topY + 10f), Size(16f, h - 22f), CornerRadius(6f, 6f))
            drawOval(Color(0xFFEAB308), Offset(cx - 16f, bot - 36f), Size(40f, 36f))
            val bell = Path().apply { moveTo(cx + 4f, topY + 26f); lineTo(right, topY + 16f); lineTo(right - 4f, bot - 22f); lineTo(cx + 6f, bot - 22f); close() }
            drawPath(bell, Color(0xFFFACC15))
            drawCircle(Color(0xFFFEF08A), 3f, Offset(left + 16f, topY + 32f))
            drawCircle(Color(0xFFFEF08A), 3f, Offset(left + 16f, topY + 46f))
        }
        "bowling_pin" -> {
            drawOval(Color.White, Offset(cx - 17f, bot - 52f), Size(34f, 52f))
            drawRect(Color.White, Offset(cx - 7f, topY + 20f), Size(14f, h - 62f))
            drawCircle(Color.White, 10f, Offset(cx, topY + 11f))
            drawRect(Color(0xFFEF4444), Offset(cx - 8f, topY + 24f), Size(16f, 5f))
            drawRect(Color(0xFFEF4444), Offset(cx - 9f, topY + 33f), Size(18f, 4f))
        }
        "origami_crane" -> {
            val wings = Path().apply { moveTo(left, topY + 22f); lineTo(cx, topY + 30f); lineTo(right, topY + 14f); lineTo(cx, bot - 6f); close() }
            drawPath(wings, Color(0xFFF472B6))
            val neck = Path().apply { moveTo(cx - 12f, topY + 32f); lineTo(cx - 6f, topY); lineTo(cx + 6f, topY + 32f); close() }
            drawPath(neck, Color(0xFFEC4899))
            drawPath(wings, Color.White.copy(alpha = 0.5f), style = Stroke(1.5f))
        }
        "chess_knight" -> {
            drawRoundRect(Color(0xFFF8FAFC), Offset(cx - 20f, bot - 14f), Size(40f, 14f), CornerRadius(4f, 4f))
            val head = Path().apply {
                moveTo(cx - 14f, bot - 14f); lineTo(cx - 12f, topY + 18f); lineTo(cx + 4f, topY)
                lineTo(cx + 18f, topY + 18f); lineTo(cx + 12f, bot - 14f); close()
            }
            drawPath(head, Color(0xFFE2E8F0))
            drawPath(head, Color(0xFF94A3B8), style = Stroke(2f))
            drawCircle(Color(0xFF18181B), 2.5f, Offset(cx + 4f, topY + 16f))
        }
        "microscope" -> {
            drawRoundRect(Color(0xFF334155), Offset(left + 4f, bot - 14f), Size(w - 8f, 14f), CornerRadius(4f, 4f))
            drawRect(Color(0xFF475569), Offset(right - 18f, topY + 24f), Size(12f, h - 38f))
            drawRect(Color(0xFF18181B), Offset(left + 6f, topY + h * 0.56f), Size(w * 0.55f, 8f))
            val tube = Path().apply { moveTo(cx - 10f, topY); lineTo(cx + 6f, topY); lineTo(cx + 14f, topY + 36f); lineTo(cx - 2f, topY + 36f); close() }
            drawPath(tube, Color(0xFFE2E8F0))
            drawCircle(Color(0xFF38BDF8), 5f, Offset(right - 12f, topY + h * 0.56f))
        }
        "tesla_coil" -> {
            drawRoundRect(Color(0xFF334155), Offset(cx - 20f, bot - 18f), Size(40f, 18f), CornerRadius(5f, 5f))
            drawRect(Color(0xFFB45309), Offset(cx - 8f, topY + 24f), Size(16f, h - 42f))
            drawOval(Color(0xFFCBD5E1), Offset(cx - w * 0.44f, topY), Size(w * 0.88f, 24f))
            val spark = sin(t * 14f) * 8f
            drawLine(Color(0xFF38BDF8), Offset(cx - w * 0.4f, topY + 12f), Offset(cx - w * 0.65f, topY + spark), 2.5f)
            drawLine(Color(0xFF38BDF8), Offset(cx + w * 0.4f, topY + 12f), Offset(cx + w * 0.65f, topY - spark), 2.5f)
        }
        "satellite_dish" -> {
            drawRoundRect(Color(0xFF475569), Offset(cx - 14f, bot - 16f), Size(28f, 16f), CornerRadius(4f, 4f))
            drawRect(Color(0xFF64748B), Offset(cx - 5f, topY + 38f), Size(10f, h - 54f))
            val dish = Path().apply { moveTo(left, topY + 12f); lineTo(right, topY + 26f); lineTo(cx + 10f, topY + 44f); lineTo(cx - 14f, topY + 34f); close() }
            drawPath(dish, Color(0xFFE2E8F0))
            drawCircle(Color(0xFF38BDF8), 5f, Offset(cx + 4f, topY + 12f))
        }
        "crescent_moon" -> {
            val moon = Path().apply {
                moveTo(cx - 6f, topY); lineTo(cx + 14f, topY + 12f); lineTo(cx - 4f, topY + h * 0.5f)
                lineTo(cx + 14f, bot - 12f); lineTo(cx - 6f, bot); lineTo(left + 4f, bot - 18f); lineTo(left + 4f, topY + 18f); close()
            }
            drawPath(moon, Color(0xFFFEF08A))
            drawPath(moon, Color(0xFFFACC15), style = Stroke(2f))
        }
        "flask" -> {
            val body = Path().apply { moveTo(cx - 10f, topY + 28f); lineTo(cx + 10f, topY + 28f); lineTo(right - 2f, bot); lineTo(left + 2f, bot); close() }
            drawPath(body, Color(0xCCE0F2FE))
            val liq = Path().apply { moveTo(cx - 16f, bot - 28f); lineTo(cx + 16f, bot - 28f); lineTo(right - 4f, bot - 2f); lineTo(left + 4f, bot - 2f); close() }
            drawPath(liq, Color(0xFF22C55E))
            drawRect(Color(0xCCE0F2FE), Offset(cx - 10f, topY), Size(20f, 30f))
            drawPath(body, Color(0xFF94A3B8), style = Stroke(2f))
        }
        "crystal_prism" -> {
            val tri = Path().apply { moveTo(cx, topY); lineTo(right, bot); lineTo(left, bot); close() }
            drawPath(tri, Brush.linearGradient(listOf(Color(0xCC38BDF8), Color(0xCCA855F7), Color(0xCCEC4899)), Offset(left, topY), Offset(right, bot)))
            drawPath(tri, Color.White, style = Stroke(2.5f))
        }
        "obelisk" -> {
            drawRect(Color(0xFFD6D3D1), Offset(left + 2f, topY + 18f), Size((w - 4f).coerceAtLeast(12f), h - 18f))
            val tip = Path().apply { moveTo(left + 2f, topY + 18f); lineTo(cx, topY); lineTo(right - 2f, topY + 18f); close() }
            drawPath(tip, Color(0xFFEAB308))
        }
        "needle_boss" -> {
            // Level 200: The Impossible Needle — glowing icy-gold crystal obelisk needle!
            val glow = 0.45f + sin(t * 6f) * 0.2f
            drawCircle(Color(0xFF38BDF8).copy(alpha = glow * 0.4f), w * 1.1f, Offset(cx, topY + 12f))
            val nw = (w - 4f).coerceAtLeast(12f)
            drawRect(Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF1E3A8A)), topY, bot), Offset(cx - nw / 2f, topY + 18f), Size(nw, h - 18f))
            val tip = Path().apply { moveTo(cx - nw / 2f, topY + 18f); lineTo(cx, topY); lineTo(cx + nw / 2f, topY + 18f); close() }
            drawPath(tip, Color(0xFFFACC15))
            drawRect(Color.White.copy(alpha = 0.7f), Offset(cx - 2f, topY + 18f), Size(4f, h - 22f))
        }
        "metronome" -> {
            val body = Path().apply { moveTo(cx - 12f, topY + 14f); lineTo(cx + 12f, topY + 14f); lineTo(right - 4f, bot); lineTo(left + 4f, bot); close() }
            drawPath(body, Color(0xFF92400E))
            drawRect(Color(0xFFFEF3C7), Offset(cx - 6f, topY + 22f), Size(12f, h - 34f))
            drawRect(Color(0xFFEAB308), Offset(cx - 6f, topY), Size(12f, 18f))
        }
        "camera" -> {
            drawRoundRect(Color(0xFF1E293B), Offset(left, topY + 12f), Size(w, h - 12f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF475569), Offset(cx - 14f, topY), Size(28f, 14f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFCBD5E1), 16f, Offset(cx, topY + h * 0.56f))
            drawCircle(Color(0xFF0F172A), 11f, Offset(cx, topY + h * 0.56f))
            drawCircle(Color(0xFF38BDF8), 4f, Offset(cx - 3f, topY + h * 0.52f))
        }
        "ski_jump" -> {
            val ramp = Path().apply { moveTo(left, topY + 10f); lineTo(left + 18f, topY + 14f); lineTo(right, bot - 16f); lineTo(right, bot); lineTo(left, bot); close() }
            drawPath(ramp, Color(0xFFBAE6FD))
            drawPath(ramp, Color.White, style = Stroke(3f))
        }
        "dna_helix" -> {
            val cols = listOf(Color(0xFF38BDF8), Color(0xFFEC4899), Color(0xFF22C55E), Color(0xFFFACC15), Color(0xFFA855F7))
            for (i in 0 until 5) {
                val y = topY + i * (h * 0.22f)
                val inset = if (i % 2 == 1) 12f else 6f
                drawRoundRect(cols[i], Offset(left + inset, y), Size((w - inset * 2f).coerceAtLeast(18f), 10f), CornerRadius(5f, 5f))
                drawCircle(Color.White, 5f, Offset(left + inset, y + 5f))
                drawCircle(Color.White, 5f, Offset(right - inset, y + 5f))
            }
        }
        "knife_edge" -> {
            val blade = Path().apply { moveTo(left + 4f, bot); lineTo(cx, topY); lineTo(right - 4f, bot); close() }
            drawPath(blade, Color(0xFFE2E8F0))
            drawPath(blade, Color(0xFF64748B), style = Stroke(2f))
        }
        "ferris_wheel" -> {
            val r = w * 0.48f
            val cy = topY + h * 0.5f
            drawCircle(Color(0xFFEF4444), r, Offset(cx, cy), style = Stroke(4f))
            for (k in 0 until 6) {
                val a = t * 0.8f + k * (PI.toFloat() / 3f)
                val px = cx + cos(a) * r
                val py = cy + sin(a) * r
                drawLine(Color(0xFF94A3B8), Offset(cx, cy), Offset(px, py), 2f)
                drawCircle(Color(0xFFFACC15), 6f, Offset(px, py))
            }
            drawCircle(Color(0xFF1E293B), 7f, Offset(cx, cy))
        }
        "cassette" -> {
            drawRoundRect(Color(0xFF18181B), Offset(left, topY), Size(w, h), CornerRadius(7f, 7f))
            drawRoundRect(Color(0xFFF97316), Offset(left + 6f, topY + 8f), Size(w - 12f, h * 0.52f), CornerRadius(4f, 4f))
            drawCircle(Color.White, 8f, Offset(cx - 14f, topY + h * 0.42f))
            drawCircle(Color.White, 8f, Offset(cx + 14f, topY + h * 0.42f))
        }
        "floppy_disk" -> {
            drawRoundRect(Color(0xFF2563EB), Offset(left, topY), Size(w, h), CornerRadius(5f, 5f))
            drawRect(Color(0xFFE2E8F0), Offset(cx - 14f, topY), Size(28f, 26f))
            drawRect(Color.White, Offset(left + 8f, bot - 36f), Size(w - 16f, 30f))
        }
        "jenga_tower" -> {
            for (i in 0 until 5) {
                val y = bot - 18f - i * 19f
                val off = if (i % 2 == 0) -3f else 3f
                drawRoundRect(Color(0xFFD6A86E), Offset(left + off, y), Size(w, 17f), CornerRadius(2f, 2f))
                drawRoundRect(Color(0xFFA16207), Offset(left + off, y), Size(w, 17f), CornerRadius(2f, 2f), style = Stroke(1.5f))
            }
        }
        "neon_sign" -> {
            drawRoundRect(Color(0xFF0F172A), Offset(left, topY), Size(w, h), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFEC4899), Offset(left + 3f, topY + 3f), Size(w - 6f, h - 6f), CornerRadius(6f, 6f), style = Stroke(3f))
            drawCanvasLabel("OPEN", cx - 18f, topY + h * 0.58f, Color(0xFF22D3EE), 14f)
        }
        else -> return false
    }
    return true
}
