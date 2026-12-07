package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin

fun DrawScope.drawDetailedModel(
    m: String,
    cx: Float,
    topY: Float,
    w: Float,
    h: Float,
    t: Float,
    interactBoost: Float = 0f,
    modelToggled: Boolean = false
) {
    val left = cx - w / 2f
    val bot = topY + h

    when (m) {
        "ramen" -> {
            val r = w * 0.5f
            drawArc(Color(0xFFB91C1C), 0f, 180f, true, Offset(cx - r, topY + 26f - r), Size(r * 2f, r * 2f))
            drawRect(Color(0xFFB91C1C), Offset(cx - w * 0.25f, bot - 12f), Size(w * 0.5f, 12f))
            drawRoundRect(Color(0xFFFEF08A), Offset(left + 4f, topY + 14f), Size(w - 8f, 14f), CornerRadius(6f, 6f))
            drawCircle(Color.White, 8f, Offset(cx - 12f, topY + 16f))
            drawCircle(Color(0xFFF59E0B), 4.5f, Offset(cx - 12f, topY + 16f))
            drawCircle(Color(0xFFF472B6), 7f, Offset(cx + 10f, topY + 16f))
            drawLine(Color(0xFF78350F), Offset(cx + 4f, topY + 18f), Offset(cx + 30f, topY - 12f), 3f)
            drawLine(Color(0xFF78350F), Offset(cx + 12f, topY + 18f), Offset(cx + 36f, topY - 8f), 3f)
        }
        "donut_tower" -> {
            val cols = listOf(Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFFACC15))
            for (i in 0 until 4) {
                val dy = bot - 14f - i * 24f
                val dw = w - i * 6f
                drawRoundRect(Color(0xFFD97706), Offset(cx - dw / 2f, dy - 10f), Size(dw, 22f), CornerRadius(11f, 11f))
                drawRoundRect(cols[i], Offset(cx - dw / 2f + 2f, dy - 10f), Size(dw - 4f, 12f), CornerRadius(8f, 8f))
                var s = -12f
                while (s <= 12f) {
                    drawRect(Color.White, Offset(cx + s, dy - 6f), Size(3f, 2f))
                    s += 8f
                }
            }
        }
        "coffee_mug" -> {
            drawRoundRect(Color.White, Offset(left, topY), Size(w, h), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, topY), Size(w, h), CornerRadius(10f, 10f), style = Stroke(2f))
            drawRect(Color(0xFF78350F), Offset(left + 5f, topY + 4f), Size(w - 10f, 10f))
            drawArc(Color.White, -90f, 180f, false, Offset(left + w - 16f, topY + h * 0.45f - 16f), Size(32f, 32f), style = Stroke(8f))
            drawArc(Color(0xFFCBD5E1), -90f, 180f, false, Offset(left + w - 20f, topY + h * 0.45f - 20f), Size(40f, 40f), style = Stroke(2f))
        }
        "toaster" -> {
            drawRoundRect(Color(0xFFE2E8F0), Offset(left, topY + 18f), Size(w, h - 18f), CornerRadius(12f, 12f))
            drawRect(Color(0xFF94A3B8), Offset(left + 8f, bot - 8f), Size(w - 16f, 8f))
            drawRoundRect(Color(0xFFD97706), Offset(cx - 22f, topY), Size(18f, 22f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFFD97706), Offset(cx + 4f, topY), Size(18f, 22f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFFFEF3C7), Offset(cx - 19f, topY + 3f), Size(12f, 16f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFFEF3C7), Offset(cx + 7f, topY + 3f), Size(12f, 16f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFEF4444), Offset(left + w - 12f, topY + 38f), Size(8f, 16f), CornerRadius(3f, 3f))
        }
        "boba_tea" -> {
            val cup = Path().apply { moveTo(left + 4f, topY + 14f); lineTo(left + w - 4f, topY + 14f); lineTo(left + w - 12f, bot); lineTo(left + 12f, bot); close() }
            drawPath(cup, Color(0xFFF3D299))
            drawRoundRect(Color(0xFFE2E8F0), Offset(left, topY + 10f), Size(w, 8f), CornerRadius(4f, 4f))
            var bx = -14f
            while (bx <= 14f) { drawCircle(Color(0xFF18181B), 3.8f, Offset(cx + bx, bot - 8f)); bx += 9f }
            bx = -10f
            while (bx <= 10f) { drawCircle(Color(0xFF18181B), 3.8f, Offset(cx + bx, bot - 16f)); bx += 10f }
            drawRect(Color(0xFFEC4899), Offset(cx - 4f, topY - 16f), Size(8f, 32f))
        }
        "birthday_cake" -> {
            drawRoundRect(Color(0xFFF472B6), Offset(left, topY + 26f), Size(w, h - 26f), CornerRadius(8f, 8f))
            drawRoundRect(Color.White, Offset(left - 2f, topY + 24f), Size(w + 4f, 16f), CornerRadius(8f, 8f))
            drawRect(Color(0xFFFDE047), Offset(left + 6f, topY + 56f), Size(w - 12f, 8f))
            listOf(-16f, 0f, 16f).forEach { ox ->
                drawRect(Color(0xFF38BDF8), Offset(cx + ox - 3f, topY + 4f), Size(6f, 22f))
                drawOval(Color(0xFFF97316), Offset(cx + ox - 3.5f, topY - 6f), Size(7f, 12f))
            }
        }
        "popcorn" -> {
            val bkt = Path().apply { moveTo(left, topY + 18f); lineTo(left + w, topY + 18f); lineTo(left + w - 10f, bot); lineTo(left + 10f, bot); close() }
            drawPath(bkt, Color(0xFFEF4444))
            drawRect(Color.White, Offset(cx - 18f, topY + 18f), Size(10f, h - 18f))
            drawRect(Color.White, Offset(cx + 8f, topY + 18f), Size(10f, h - 18f))
            listOf(Offset(-18f, 16f), Offset(-6f, 8f), Offset(8f, 10f), Offset(18f, 16f), Offset(0f, 16f)).forEach {
                drawCircle(Color(0xFFFEF08A), 10f, Offset(cx + it.x, topY + it.y))
            }
        }
        "gumball" -> {
            val base = Path().apply { moveTo(cx - 18f, topY + 46f); lineTo(cx + 18f, topY + 46f); lineTo(cx + 28f, bot); lineTo(cx - 28f, bot); close() }
            drawPath(base, Color(0xFFDC2626))
            drawCircle(Color(0xFFE0F2FE), 28f, Offset(cx, topY + 26f))
            val gCols = listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFFEC4899), Color(0xFFA855F7))
            listOf(Offset(-12f, 32f), Offset(0f, 36f), Offset(12f, 32f), Offset(-6f, 22f), Offset(8f, 22f), Offset(0f, 14f)).forEachIndexed { i, o ->
                drawCircle(gCols[i % gCols.size], 6f, Offset(cx + o.x, topY + o.y))
            }
            drawRoundRect(Color(0xFFB91C1C), Offset(cx - 12f, topY - 4f), Size(24f, 7f), CornerRadius(3f, 3f))
        }
        "wine_glass" -> {
            val glassCol = Color(0xD9E2E8F0)
            drawRoundRect(glassCol, Offset(cx - 22f, bot - 8f), Size(44f, 8f), CornerRadius(4f, 4f))
            drawRect(glassCol, Offset(cx - 3f, topY + 52f), Size(6f, h - 60f))
            val bowl = Path().apply {
                moveTo(left + 4f, topY); lineTo(left + w - 4f, topY)
                quadraticTo(left + w, topY + 54f, cx, topY + 54f)
                quadraticTo(left, topY + 54f, left + 4f, topY); close()
            }
            drawPath(bowl, glassCol)
            drawPath(bowl, Color(0xFF94A3B8), style = Stroke(2f))
            val wine = Path().apply {
                moveTo(left + 8f, topY + 24f); lineTo(left + w - 8f, topY + 24f)
                quadraticTo(left + w - 4f, topY + 50f, cx, topY + 50f)
                quadraticTo(left + 4f, topY + 50f, left + 8f, topY + 24f); close()
            }
            drawPath(wine, Color(0xFF991B1B))
        }
        "champagne_tower" -> {
            fun glass(gx: Float, gy: Float) {
                drawRect(Color(0xE6FEF9C3), Offset(gx - 12f, gy + 24f), Size(24f, 4f))
                drawRect(Color(0xE6FEF9C3), Offset(gx - 2f, gy + 12f), Size(4f, 12f))
                val p = Path().apply { moveTo(gx - 15f, gy); lineTo(gx + 15f, gy); lineTo(gx + 10f, gy + 13f); lineTo(gx - 10f, gy + 13f); close() }
                drawPath(p, Color(0xE6FEF9C3))
                drawPath(p, Color(0xFF94A3B8), style = Stroke(1.5f))
            }
            glass(cx - 26f, bot - 28f); glass(cx, bot - 28f); glass(cx + 26f, bot - 28f)
            glass(cx - 13f, bot - 56f); glass(cx + 13f, bot - 56f)
            glass(cx, bot - 84f)
        }
        "taco_truck" -> {
            drawRoundRect(Color(0xFFF59E0B), Offset(left, topY + 12f), Size(w, h - 22f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFFEF3C7), Offset(left + 10f, topY + 24f), Size(w * 0.48f, 28f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF38BDF8), Offset(left + w * 0.66f, topY + 24f), Size(w * 0.26f, 28f), CornerRadius(4f, 4f))
            drawRect(Color(0xFFEF4444), Offset(left + 8f, topY + 20f), Size(w * 0.52f, 7f))
            drawArc(Color(0xFFFACC15), 180f, 180f, true, Offset(cx - 16f, topY - 4f), Size(32f, 32f))
            drawCircle(Color(0xFF18181B), 11f, Offset(left + 20f, bot - 10f))
            drawCircle(Color(0xFF18181B), 11f, Offset(left + w - 20f, bot - 10f))
        }
        "pizza_boxes" -> {
            for (i in 0 until 4) {
                val py = bot - 18f - i * 19f
                val off = if (i % 2 == 0) -3f else 3f
                drawRoundRect(Color(0xFFF5F5F4), Offset(left + off, py), Size(w, 17f), CornerRadius(3f, 3f))
                drawRoundRect(Color(0xFFD6D3D1), Offset(left + off, py), Size(w, 17f), CornerRadius(3f, 3f), style = Stroke(1.5f))
                drawRect(Color(0xFFDC2626), Offset(left + off + 10f, py + 6f), Size(w - 20f, 4f))
            }
        }
        "milk_carton" -> {
            drawRect(Color.White, Offset(left, topY + 24f), Size(w, h - 24f))
            drawRect(Color(0xFFCBD5E1), Offset(left, topY + 24f), Size(w, h - 24f), style = Stroke(2f))
            val roof = Path().apply { moveTo(left, topY + 24f); lineTo(cx, topY + 4f); lineTo(left + w, topY + 24f); close() }
            drawPath(roof, Color(0xFF3B82F6))
            drawRect(Color(0xFF3B82F6), Offset(left + 6f, topY), Size(w - 12f, 8f))
            drawRect(Color(0xFF60A5FA), Offset(left + 8f, topY + 44f), Size(w - 16f, 24f))
        }
        "teapot" -> {
            drawOval(Color(0xFF0D9488), Offset(cx - w * 0.46f, topY + h * 0.26f), Size(w * 0.92f, h * 0.72f))
            drawRoundRect(Color(0xFF14B8A6), Offset(cx - 18f, topY + 12f), Size(36f, 12f), CornerRadius(6f, 6f))
            drawCircle(Color(0xFF14B8A6), 6f, Offset(cx, topY + 8f))
            val spout = Path().apply { moveTo(left + 6f, topY + h * 0.55f); quadraticTo(left - 14f, topY + h * 0.3f, left - 6f, topY + 18f) }
            drawPath(spout, Color(0xFF0D9488), style = Stroke(7f, cap = StrokeCap.Round))
            drawArc(Color(0xFF0D9488), -90f, 180f, false, Offset(left + w - 19f, topY + h * 0.58f - 15f), Size(30f, 30f), style = Stroke(7f, cap = StrokeCap.Round))
        }
        "bento" -> {
            drawRoundRect(Color(0xFF18181B), Offset(left, topY), Size(w, h), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFDC2626), Offset(left + 5f, topY + 5f), Size(w - 10f, h - 10f), CornerRadius(5f, 5f))
            drawRoundRect(Color.White, Offset(left + 10f, topY + 10f), Size(w * 0.4f, h - 20f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFEF4444), 6f, Offset(left + 10f + w * 0.2f, topY + h / 2f))
            drawRoundRect(Color(0xFF22C55E), Offset(left + w * 0.55f, topY + 10f), Size(w * 0.34f, h * 0.36f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFFACC15), Offset(left + w * 0.55f, topY + h * 0.52f), Size(w * 0.34f, h * 0.36f), CornerRadius(4f, 4f))
        }
        "cheese_wheel" -> {
            drawRoundRect(Color(0xFFFACC15), Offset(left, topY), Size(w, h), CornerRadius(10f, 10f))
            listOf(Triple(-18f, 22f, 7f), Triple(12f, 18f, 5f), Triple(0f, 42f, 8f), Triple(20f, 46f, 6f), Triple(-14f, 58f, 5f)).forEach { (ox, oy, r) ->
                drawCircle(Color(0xFFEAB308), r, Offset(cx + ox, topY + oy))
            }
        }
        "jelly_mold" -> {
            val j = Path().apply {
                moveTo(left, bot); quadraticTo(left + 6f, topY, cx, topY); quadraticTo(left + w - 6f, topY, left + w, bot); close()
            }
            drawPath(j, Color(0xFFEC4899))
            drawOval(Color.White.copy(alpha = 0.4f), Offset(cx - 18f, topY + 6f), Size(12f, 24f))
            drawRoundRect(Color.White, Offset(left - 6f, bot - 8f), Size(w + 12f, 8f), CornerRadius(4f, 4f))
        }
        "honey_jar" -> {
            drawRoundRect(Color(0xFFF59E0B), Offset(left + 4f, topY + 16f), Size(w - 8f, h - 16f), CornerRadius(16f, 16f))
            drawRect(Color(0xFFFEF3C7), Offset(left + 10f, topY + 38f), Size(w - 20f, 26f))
            drawCanvasLabel("HONEY", cx - 18f, topY + 55f, Color(0xFF78350F), 10f)
            drawRoundRect(Color(0xFFD97706), Offset(left + 10f, topY), Size(w - 20f, 16f), CornerRadius(5f, 5f))
        }
        "ketchup" -> {
            drawRoundRect(Color(0xFFDC2626), Offset(left + 8f, topY + 26f), Size(w - 16f, h - 26f), CornerRadius(12f, 12f))
            drawRoundRect(Color.White, Offset(left + 14f, topY + 46f), Size(w - 28f, 30f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFDC2626), 8f, Offset(cx, topY + 61f))
            drawRect(Color(0xFFEF4444), Offset(cx - 8f, topY + 8f), Size(16f, 18f))
            drawRoundRect(Color.White, Offset(cx - 10f, topY), Size(20f, 10f), CornerRadius(3f, 3f))
        }
        "watermelon_giant" -> {
            val r = w * 0.5f
            drawArc(Color(0xFF15803D), 180f, 180f, true, Offset(cx - r, bot - r), Size(r * 2f, r * 2f))
            val r2 = w * 0.44f
            drawArc(Color.White, 180f, 180f, true, Offset(cx - r2, bot - r2), Size(r2 * 2f, r2 * 2f))
            val r3 = w * 0.39f
            drawArc(Color(0xFFEF4444), 180f, 180f, true, Offset(cx - r3, bot - r3), Size(r3 * 2f, r3 * 2f))
            listOf(Offset(-16f, -14f), Offset(0f, -24f), Offset(16f, -14f), Offset(-8f, -8f), Offset(10f, -8f)).forEach {
                drawCircle(Color(0xFF18181B), 2.5f, Offset(cx + it.x, bot + it.y))
            }
        }
        "sushi_conveyor" -> {
            drawRoundRect(Color(0xFF334155), Offset(left, topY + 6f), Size(w, h - 6f), CornerRadius(8f, 8f))
            drawRoundRect(Color.White, Offset(cx - 22f, topY - 4f), Size(44f, 12f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFFFB7185), Offset(cx - 16f, topY - 10f), Size(32f, 8f), CornerRadius(4f, 4f))
        }
        "the_scream" -> {
            drawRoundRect(Color(0xFF78350F), Offset(left, topY), Size(w, h), CornerRadius(4f, 4f))
            drawRect(Color(0xFFF97316), Offset(left + 6f, topY + 6f), Size(w - 12f, h * 0.35f))
            drawRect(Color(0xFF1E3A8A), Offset(left + 6f, topY + 6f + h * 0.35f), Size(w - 12f, h * 0.65f - 12f))
            drawOval(Color(0xFF18181B), Offset(cx - 18f, bot - 52f), Size(36f, 52f))
            drawOval(Color(0xFFFEF3C7), Offset(cx - 13f, topY + 28f), Size(26f, 36f))
            drawCircle(Color(0xFF18181B), 2.2f, Offset(cx - 4f, topY + 42f))
            drawCircle(Color(0xFF18181B), 2.2f, Offset(cx + 4f, topY + 42f))
            drawOval(Color(0xFF18181B), Offset(cx - 4f, topY + 45f), Size(8f, 14f))
        }
        "starry_night" -> {
            drawRoundRect(Color(0xFF1E3A8A), Offset(left, topY), Size(w, h), CornerRadius(5f, 5f))
            drawArc(Color(0xFF60A5FA), 0f, 270f, false, Offset(cx - 24f, topY + 20f), Size(28f, 28f), style = Stroke(4f))
            drawCircle(Color(0xFFFACC15), 10f, Offset(left + w - 18f, topY + 22f))
            val cypr = Path().apply { moveTo(left + 12f, bot); quadraticTo(left + 18f, topY + 24f, left + 26f, topY + 36f); lineTo(left + 32f, bot); close() }
            drawPath(cypr, Color(0xFF1E293B))
        }
        "soup_can" -> {
            drawRoundRect(Color(0xFFDC2626), Offset(left, topY + 6f), Size(w, h * 0.5f), CornerRadius(4f, 4f))
            drawRoundRect(Color.White, Offset(left, topY + h * 0.5f), Size(w, h * 0.5f - 6f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left - 2f, topY), Size(w + 4f, 8f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left - 2f, bot - 8f), Size(w + 4f, 8f), CornerRadius(3f, 3f))
            drawCircle(Color(0xFFFACC15), 11f, Offset(cx, topY + h * 0.5f))
        }
        "balloon_dog" -> {
            val pink = Color(0xFFEC4899)
            drawRoundRect(pink, Offset(cx - 26f, topY + 28f), Size(46f, 18f), CornerRadius(9f, 9f))
            drawRoundRect(pink, Offset(cx + 10f, topY + 4f), Size(16f, 30f), CornerRadius(8f, 8f))
            drawRoundRect(pink, Offset(cx + 18f, topY + 2f), Size(18f, 12f), CornerRadius(6f, 6f))
            drawRoundRect(pink, Offset(cx - 22f, topY + 42f), Size(12f, bot - (topY + 42f)), CornerRadius(6f, 6f))
            drawRoundRect(pink, Offset(cx + 8f, topY + 42f), Size(12f, bot - (topY + 42f)), CornerRadius(6f, 6f))
            drawOval(Color.White.copy(alpha = 0.45f), Offset(cx - 16f, topY + 30f), Size(20f, 6f))
        }
        "melting_clock" -> {
            drawRoundRect(Color(0xFF92400E), Offset(left, topY + 12f), Size(w, h - 12f), CornerRadius(6f, 6f))
            drawOval(Color(0xFFFACC15), Offset(cx - 28f, topY + 2f), Size(56f, 24f))
            drawOval(Color.White, Offset(cx - 22f, topY + 6f), Size(44f, 16f))
            drawRoundRect(Color(0xFFFACC15), Offset(cx - 10f, topY + 18f), Size(20f, 36f), CornerRadius(10f, 10f))
            drawRoundRect(Color.White, Offset(cx - 6f, topY + 22f), Size(12f, 28f), CornerRadius(6f, 6f))
            drawLine(Color(0xFF18181B), Offset(cx, topY + 14f), Offset(cx + 10f, topY + 14f), 2f)
            drawLine(Color(0xFF18181B), Offset(cx, topY + 14f), Offset(cx, topY + 34f), 2f)
        }
        "great_wave" -> {
            val wave = Path().apply {
                moveTo(left, bot); quadraticTo(left + 4f, topY, cx + 10f, topY + 8f); quadraticTo(left + w, topY + 24f, left + w, bot); close()
            }
            drawPath(wave, Color(0xFF1E40AF))
            drawArc(Color(0xFFE0F2FE), 180f, 160f, true, Offset(cx - 8f, topY), Size(28f, 28f))
            listOf(Offset(-6f, 8f), Offset(6f, 4f), Offset(16f, 12f)).forEach { drawCircle(Color.White, 5f, Offset(cx + it.x, topY + it.y)) }
        }
        "rubber_duck" -> {
            drawOval(Color(0xFFFACC15), Offset(cx - w * 0.48f, bot - 52f), Size(w * 0.96f, 52f))
            drawCircle(Color(0xFFFACC15), 18f, Offset(cx + 12f, topY + 20f))
            drawOval(Color(0xFFF97316), Offset(cx + 18f, topY + 17f), Size(20f, 10f))
            drawCircle(Color(0xFF18181B), 2.5f, Offset(cx + 18f, topY + 16f))
        }
        "arcade" -> {
            drawRoundRect(Color(0xFF4F46E5), Offset(left, topY), Size(w, h), CornerRadius(8f, 8f))
            drawRect(Color(0xFFFACC15), Offset(left + 4f, topY + 6f), Size(w - 8f, 12f))
            drawRoundRect(Color(0xFF0F172A), Offset(left + 8f, topY + 24f), Size(w - 16f, 32f), CornerRadius(4f, 4f))
            drawRect(Color(0xFF22C55E), Offset(left + 16f, topY + 34f), Size(8f, 8f))
            drawRect(Color(0xFF22C55E), Offset(left + 32f, topY + 40f), Size(12f, 4f))
            drawCircle(Color(0xFFEF4444), 4f, Offset(left + 18f, topY + 66f))
        }
        "boombox" -> {
            drawRoundRect(Color(0xFF334155), Offset(left, topY + 14f), Size(w, h - 14f), CornerRadius(8f, 8f))
            val handle = Path().apply { moveTo(left + 12f, topY + 14f); lineTo(left + 12f, topY + 2f); lineTo(left + w - 12f, topY + 2f); lineTo(left + w - 12f, topY + 14f) }
            drawPath(handle, Color(0xFF64748B), style = Stroke(4f))
            drawCircle(Color(0xFF0F172A), 14f, Offset(left + 20f, topY + h * 0.6f))
            drawCircle(Color(0xFF0F172A), 14f, Offset(left + w - 20f, topY + h * 0.6f))
            drawCircle(Color(0xFFFACC15), 5f, Offset(left + 20f, topY + h * 0.6f))
            drawCircle(Color(0xFFFACC15), 5f, Offset(left + w - 20f, topY + h * 0.6f))
        }
        "grand_piano" -> {
            drawRoundRect(Color(0xFF18181B), Offset(left, topY + 16f), Size(w, 34f), CornerRadius(6f, 6f))
            drawRect(Color(0xFF18181B), Offset(left + 6f, topY + 46f), Size(8f, bot - (topY + 46f)))
            drawRect(Color(0xFF18181B), Offset(left + w - 14f, topY + 46f), Size(8f, bot - (topY + 46f)))
            val lid = Path().apply { moveTo(left + 4f, topY + 18f); lineTo(left + w - 6f, topY); lineTo(left + w - 4f, topY + 18f); close() }
            drawPath(lid, Color(0xFF18181B))
            drawRect(Color.White, Offset(left + 4f, topY + 34f), Size(w - 8f, 10f))
            var kx = left + 10f
            while (kx < left + w - 10f) { drawRect(Color(0xFF18181B), Offset(kx, topY + 34f), Size(4f, 6f)); kx += 10f }
        }
        "clapperboard" -> {
            drawRoundRect(Color(0xFF18181B), Offset(left, topY + 16f), Size(w, h - 16f), CornerRadius(5f, 5f))
            for (i in 0 until 4) drawRect(Color.White, Offset(left + 4f + i * (w / 4f), topY + 2f), Size(w / 8f, 12f))
            drawRect(Color(0xFF94A3B8), Offset(left + 8f, topY + 32f), Size(w - 16f, 4f))
            drawRect(Color(0xFF94A3B8), Offset(left + 8f, topY + 46f), Size(w - 16f, 4f))
        }
        "oscar_trophy" -> {
            drawRoundRect(Color(0xFF18181B), Offset(cx - 22f, bot - 22f), Size(44f, 22f), CornerRadius(4f, 4f))
            drawRect(Color(0xFFEAB308), Offset(cx - 8f, topY + 26f), Size(16f, bot - 48f - topY))
            drawCircle(Color(0xFFEAB308), 12f, Offset(cx, topY + 14f))
            drawRect(Color(0xFFFEF08A), Offset(cx - 3f, topY + 28f), Size(4f, bot - 54f - topY))
        }
        "polaroid" -> {
            drawRoundRect(Color.White, Offset(left, topY), Size(w, h), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, topY), Size(w, h), CornerRadius(4f, 4f), style = Stroke(2f))
            drawRect(Color(0xFF38BDF8), Offset(left + 7f, topY + 8f), Size(w - 14f, h * 0.65f))
            val mtn = Path().apply { moveTo(left + 7f, topY + 8f + h * 0.65f); lineTo(cx - 4f, topY + 26f); lineTo(left + w - 7f, topY + 8f + h * 0.65f); close() }
            drawPath(mtn, Color(0xFF10B981))
        }
        "retro_tv" -> {
            drawRoundRect(Color(0xFF78350F), Offset(left, topY + 16f), Size(w, h - 16f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF60A5FA), Offset(left + 8f, topY + 24f), Size(w * 0.65f, h - 32f), CornerRadius(8f, 8f))
            drawCircle(Color(0xFFCBD5E1), 5f, Offset(left + w - 12f, topY + 38f))
            drawCircle(Color(0xFFCBD5E1), 5f, Offset(left + w - 12f, topY + 54f))
            drawLine(Color(0xFF64748B), Offset(cx, topY + 16f), Offset(cx - 16f, topY), 3f)
            drawLine(Color(0xFF64748B), Offset(cx, topY + 16f), Offset(cx + 16f, topY), 3f)
        }
        "rubik_cube" -> {
            val cols = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFFF97316), Color.White)
            drawRoundRect(Color(0xFF18181B), Offset(left, topY), Size(w, h), CornerRadius(5f, 5f))
            val cw = (w - 12f) / 3f
            val ch = (h - 12f) / 3f
            for (r in 0 until 3) for (c in 0 until 3) {
                drawRoundRect(cols[(r * 3 + c) % cols.size], Offset(left + 4f + c * (cw + 2f), topY + 4f + r * (ch + 2f)), Size(cw, ch), CornerRadius(2f, 2f))
            }
        }
        "chess_queen" -> {
            drawRoundRect(Color(0xFF18181B), Offset(cx - 22f, bot - 14f), Size(44f, 14f), CornerRadius(5f, 5f))
            val body = Path().apply { moveTo(cx - 16f, bot - 14f); lineTo(cx - 10f, topY + 22f); lineTo(cx + 10f, topY + 22f); lineTo(cx + 16f, bot - 14f); close() }
            drawPath(body, Color(0xFF18181B))
            val crn = Path().apply {
                moveTo(cx - 16f, topY + 22f); lineTo(cx - 18f, topY + 6f); lineTo(cx - 6f, topY + 16f)
                lineTo(cx, topY + 4f); lineTo(cx + 6f, topY + 16f); lineTo(cx + 18f, topY + 6f); lineTo(cx + 16f, topY + 22f); close()
            }
            drawPath(crn, Color(0xFF18181B))
            drawCircle(Color(0xFFFACC15), 4f, Offset(cx, topY + 3f))
        }
        "snow_globe" -> {
            drawRoundRect(Color(0xFF78350F), Offset(cx - 24f, bot - 20f), Size(48f, 20f), CornerRadius(5f, 5f))
            drawCircle(Color(0xFFE0F2FE), 30f, Offset(cx, bot - 44f))
            drawCircle(Color(0xFF7DD3FC), 30f, Offset(cx, bot - 44f), style = Stroke(2f))
            val tree = Path().apply { moveTo(cx, bot - 62f); lineTo(cx + 12f, bot - 36f); lineTo(cx - 12f, bot - 36f); close() }
            drawPath(tree, Color(0xFF15803D))
            listOf(Offset(-12f, -54f), Offset(10f, -56f), Offset(-4f, -46f), Offset(14f, -44f)).forEach {
                drawCircle(Color.White, 2.2f, Offset(cx + it.x, bot + it.y))
            }
        }
        "lava_lamp" -> {
            val base = Path().apply { moveTo(cx - 20f, bot); lineTo(cx - 12f, bot - 24f); lineTo(cx + 12f, bot - 24f); lineTo(cx + 20f, bot); close() }
            drawPath(base, Color(0xFF94A3B8))
            val glass = Path().apply { moveTo(cx - 16f, bot - 24f); lineTo(cx - 10f, topY + 16f); lineTo(cx + 10f, topY + 16f); lineTo(cx + 16f, bot - 24f); close() }
            drawPath(glass, Color(0xFF312E81))
            drawCircle(Color(0xFFEC4899), 8f, Offset(cx, bot - 42f + sin(t * 2f) * 14f))
            drawCircle(Color(0xFFEC4899), 6f, Offset(cx + 3f, topY + 40f - sin(t * 2f) * 10f))
            drawRoundRect(Color(0xFF94A3B8), Offset(cx - 10f, topY), Size(20f, 16f), CornerRadius(4f, 4f))
        }
        "vinyl_spin" -> {
            drawRoundRect(Color(0xFF18181B), Offset(left, topY), Size(w, h), CornerRadius(6f, 6f))
            drawRect(Color(0xFFEF4444), Offset(cx - 14f, topY + 2f), Size(28f, h - 4f))
        }
        "disco_ball" -> {
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, topY), Size(w, h), CornerRadius(4f, 4f))
            var x = left + 4f
            while (x < left + w - 4f) { drawRect(Color.White, Offset(x, topY + 2f), Size(5f, h - 4f)); x += 10f }
        }
        "pyramid" -> {
            val p1 = Path().apply { moveTo(left - 12f, bot); lineTo(cx - 12f, topY); lineTo(cx + 12f, topY); lineTo(left + w + 12f, bot); close() }
            drawPath(p1, Color(0xFFEAB308))
            val p2 = Path().apply { moveTo(cx, topY); lineTo(cx + 12f, topY); lineTo(left + w + 12f, bot); lineTo(cx, bot); close() }
            drawPath(p2, Color(0xFFCA8A04))
        }
        "torii_gate" -> {
            drawRect(Color(0xFFDC2626), Offset(left + 8f, topY + 12f), Size(10f, h - 12f))
            drawRect(Color(0xFFDC2626), Offset(left + w - 18f, topY + 12f), Size(10f, h - 12f))
            drawRect(Color(0xFFDC2626), Offset(left, topY + 22f), Size(w, 9f))
            drawRoundRect(Color(0xFFDC2626), Offset(left - 6f, topY), Size(w + 12f, 12f), CornerRadius(4f, 4f))
            drawRect(Color(0xFF18181B), Offset(left - 6f, topY), Size(w + 12f, 4f))
        }
        "big_ben" -> {
            drawRect(Color(0xFFD6D3D1), Offset(left + 6f, topY + 22f), Size(w - 12f, h - 22f))
            val spire = Path().apply { moveTo(left + 4f, topY + 22f); lineTo(cx, topY); lineTo(left + w - 4f, topY + 22f); close() }
            drawPath(spire, Color(0xFF475569))
            drawCircle(Color.White, 12f, Offset(cx, topY + 42f))
            drawLine(Color(0xFF18181B), Offset(cx, topY + 42f), Offset(cx, topY + 34f), 2f)
            drawLine(Color(0xFF18181B), Offset(cx, topY + 42f), Offset(cx + 7f, topY + 42f), 2f)
        }
        "taj_mahal" -> {
            drawRect(Color(0xFFF8FAFC), Offset(left, topY + 32f), Size(w, h - 32f))
            drawRect(Color(0xFFCBD5E1), Offset(left, topY + 32f), Size(w, h - 32f), style = Stroke(1.5f))
            drawArc(Color(0xFFF8FAFC), 180f, 180f, true, Offset(cx - 22f, topY + 10f), Size(44f, 44f))
            drawRect(Color(0xFFF8FAFC), Offset(left - 6f, topY + 20f), Size(8f, h - 20f))
            drawRect(Color(0xFFF8FAFC), Offset(left + w - 2f, topY + 20f), Size(8f, h - 20f))
            drawArc(Color(0xFF94A3B8), 180f, 180f, true, Offset(cx - 14f, bot - 14f), Size(28f, 28f))
        }
        "mars_rover" -> {
            drawRoundRect(Color(0xFFE2E8F0), Offset(left + 8f, topY + 20f), Size(w - 16f, 26f), CornerRadius(5f, 5f))
            drawRect(Color(0xFF334155), Offset(cx - 2f, topY + 4f), Size(4f, 18f))
            drawRoundRect(Color(0xFF38BDF8), Offset(cx - 10f, topY), Size(20f, 10f), CornerRadius(3f, 3f))
            listOf(left + 12f, cx, left + w - 12f).forEach { wx -> drawCircle(Color(0xFF18181B), 9f, Offset(wx, bot - 10f)) }
        }
        "rocket" -> {
            drawRoundRect(Color(0xFFF8FAFC), Offset(cx - 18f, topY + 24f), Size(36f, h - 34f), CornerRadius(6f, 6f))
            val nose = Path().apply { moveTo(cx - 18f, topY + 26f); lineTo(cx, topY); lineTo(cx + 18f, topY + 26f); close() }
            drawPath(nose, Color(0xFFEF4444))
            val f1 = Path().apply { moveTo(cx - 18f, bot - 26f); lineTo(cx - 30f, bot - 6f); lineTo(cx - 18f, bot - 10f); close() }
            val f2 = Path().apply { moveTo(cx + 18f, bot - 26f); lineTo(cx + 30f, bot - 6f); lineTo(cx + 18f, bot - 10f); close() }
            drawPath(f1, Color(0xFFEF4444)); drawPath(f2, Color(0xFFEF4444))
            drawCircle(Color(0xFF38BDF8), 8f, Offset(cx, topY + 48f))
        }
        "ufo" -> {
            drawOval(Color(0xFF94A3B8), Offset(cx - w * 0.52f, topY + 10f), Size(w * 1.04f, 24f))
            drawArc(Color(0xFF38BDF8), 180f, 180f, true, Offset(cx - 16f, topY + 2f), Size(32f, 32f))
            listOf(-18f, 0f, 18f).forEach { ox -> drawCircle(Color(0xFFFACC15), 3f, Offset(cx + ox, topY + 22f)) }
            val beam = Path().apply { moveTo(cx - 16f, topY + 32f); lineTo(cx + 16f, topY + 32f); lineTo(cx + 28f, bot); lineTo(cx - 28f, bot); close() }
            drawPath(beam, Color(0x3838BDF8))
        }
        "lighthouse" -> {
            val body = Path().apply { moveTo(cx - 14f, topY + 22f); lineTo(cx + 14f, topY + 22f); lineTo(cx + 24f, bot); lineTo(cx - 24f, bot); close() }
            drawPath(body, Color.White)
            drawRect(Color(0xFFDC2626), Offset(cx - 16f, topY + 44f), Size(32f, 18f))
            drawRect(Color(0xFFDC2626), Offset(cx - 20f, topY + 84f), Size(40f, 18f))
            drawRect(Color(0xFFFACC15), Offset(cx - 10f, topY + 10f), Size(20f, 12f))
            val cap = Path().apply { moveTo(cx - 14f, topY + 10f); lineTo(cx, topY); lineTo(cx + 14f, topY + 10f); close() }
            drawPath(cap, Color(0xFF18181B))
        }
        "pagoda" -> {
            for (i in 0 until 3) {
                val py = bot - 28f - i * 30f
                val pw = w - i * 12f
                drawRect(Color(0xFFFEF3C7), Offset(cx - pw * 0.36f, py), Size(pw * 0.72f, 24f))
                val roof = Path().apply { moveTo(cx - pw * 0.56f, py + 2f); lineTo(cx, py - 10f); lineTo(cx + pw * 0.56f, py + 2f); close() }
                drawPath(roof, Color(0xFFB91C1C))
            }
        }
        "volcano" -> {
            val v = Path().apply { moveTo(left - 14f, bot); lineTo(cx - 16f, topY); lineTo(cx + 16f, topY); lineTo(left + w + 14f, bot); close() }
            drawPath(v, Color(0xFF57534E))
            val lava = Path().apply { moveTo(cx - 14f, topY); lineTo(cx + 14f, topY); lineTo(cx + 6f, topY + 26f); lineTo(cx - 4f, topY + 16f); close() }
            drawPath(lava, Color(0xFFEF4444))
        }
        "iceberg" -> {
            val p1 = Path().apply { moveTo(left - 8f, bot); lineTo(left + 8f, topY + 16f); lineTo(cx - 8f, topY); lineTo(cx + 14f, topY + 6f); lineTo(left + w + 8f, bot); close() }
            drawPath(p1, Color(0xFFBAE6FD))
            val p2 = Path().apply { moveTo(left + 8f, topY + 16f); lineTo(cx - 8f, topY); lineTo(cx, bot); lineTo(left - 8f, bot); close() }
            drawPath(p2, Color(0xFFE0F2FE))
        }
        "sailboat" -> {
            val hull = Path().apply { moveTo(left, topY + 6f); lineTo(left + w, topY + 6f); lineTo(left + w - 10f, bot); lineTo(left + 10f, bot); close() }
            drawPath(hull, Color(0xFFB45309))
            val s1 = Path().apply { moveTo(cx, topY + 6f); lineTo(cx, topY - 46f); lineTo(cx + 26f, topY + 2f); close() }
            drawPath(s1, Color.White)
            val s2 = Path().apply { moveTo(cx - 2f, topY + 6f); lineTo(cx - 2f, topY - 36f); lineTo(cx - 20f, topY + 2f); close() }
            drawPath(s2, Color(0xFFEF4444))
        }
        "hot_air_balloon" -> {
            drawCircle(Color(0xFFEF4444), 28f, Offset(cx, topY - 22f))
            drawOval(Color(0xFFFACC15), Offset(cx - 12f, topY - 50f), Size(24f, 56f))
            drawRoundRect(Color(0xFF92400E), Offset(cx - 14f, topY + 4f), Size(28f, 16f), CornerRadius(4f, 4f))
        }
        "submarine" -> {
            drawRoundRect(Color(0xFFEAB308), Offset(left, topY + 18f), Size(w, 32f), CornerRadius(16f, 16f))
            drawRect(Color(0xFFEAB308), Offset(cx - 10f, topY + 2f), Size(20f, 18f))
            listOf(-18f, 0f, 18f).forEach { ox -> drawCircle(Color(0xFF38BDF8), 5f, Offset(cx + ox, topY + 34f)) }
        }
        "golden_gate" -> {
            drawRect(Color(0xFFDC2626), Offset(left + 8f, topY), Size(10f, h))
            drawRect(Color(0xFFDC2626), Offset(left + w - 18f, topY), Size(10f, h))
            drawRect(Color(0xFFDC2626), Offset(left - 8f, topY + h * 0.45f), Size(w + 16f, 10f))
            val cable = Path().apply { moveTo(left + 13f, topY + 6f); quadraticTo(cx, topY + h * 0.48f, left + w - 13f, topY + 6f) }
            drawPath(cable, Color(0xFFDC2626), style = Stroke(3f))
        }
        "mount_fuji" -> {
            val m1 = Path().apply { moveTo(left - 18f, bot); lineTo(cx - 16f, topY); lineTo(cx + 16f, topY); lineTo(left + w + 18f, bot); close() }
            drawPath(m1, Color(0xFF334155))
            val snow = Path().apply { moveTo(cx - 24f, topY + 28f); lineTo(cx - 16f, topY); lineTo(cx + 16f, topY); lineTo(cx + 24f, topY + 28f); lineTo(cx + 8f, topY + 20f); lineTo(cx - 6f, topY + 28f); close() }
            drawPath(snow, Color.White)
        }
        "stonehenge" -> {
            drawRoundRect(Color(0xFF78716C), Offset(left + 6f, topY + 16f), Size(16f, h - 16f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF78716C), Offset(left + w - 22f, topY + 16f), Size(16f, h - 16f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF78716C), Offset(left, topY), Size(w, 18f), CornerRadius(4f, 4f))
        }
        "jupiter" -> {
            drawCircle(Color(0xFFD97706), w * 0.52f, Offset(cx, topY + h * 0.5f))
            drawRect(Color(0xFFFEF3C7), Offset(cx - w * 0.48f, topY + h * 0.35f), Size(w * 0.96f, 8f))
            drawOval(Color(0xFFDC2626), Offset(cx - 2f, topY + h * 0.56f - 7f), Size(24f, 14f))
        }
        "crown" -> {
            val p = Path().apply {
                moveTo(left, bot); lineTo(left - 4f, topY + 8f); lineTo(cx - 14f, topY + 26f)
                lineTo(cx, topY); lineTo(cx + 14f, topY + 26f); lineTo(left + w + 4f, topY + 8f); lineTo(left + w, bot); close()
            }
            drawPath(p, Color(0xFFEAB308))
            drawCircle(Color(0xFFEF4444), 5f, Offset(cx, bot - 14f))
            drawCircle(Color(0xFF3B82F6), 4f, Offset(cx - 18f, bot - 14f))
            drawCircle(Color(0xFF3B82F6), 4f, Offset(cx + 18f, bot - 14f))
        }
        "trampoline" -> {
            drawRect(Color(0xFF18181B), Offset(left + 6f, topY + 12f), Size(5f, h - 12f))
            drawRect(Color(0xFF18181B), Offset(left + w - 11f, topY + 12f), Size(5f, h - 12f))
            drawRoundRect(Color(0xFF3B82F6), Offset(left, topY), Size(w, 14f), CornerRadius(6f, 6f))
            drawRect(Color(0xFF1E293B), Offset(left + 10f, topY + 2f), Size(w - 20f, 8f))
        }
        "anvil" -> {
            val p = Path().apply {
                moveTo(left - 14f, topY + 10f); lineTo(left + w + 6f, topY); lineTo(left + w, topY + 24f)
                lineTo(cx + 14f, topY + 34f); lineTo(cx + 22f, bot); lineTo(cx - 22f, bot)
                lineTo(cx - 14f, topY + 34f); lineTo(left, topY + 22f); close()
            }
            drawPath(p, Color(0xFF334155))
        }
        "error_404" -> {
            drawRoundRect(Color.White, Offset(left, topY), Size(w, h), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF18181B), Offset(left, topY), Size(w, h), CornerRadius(8f, 8f), style = Stroke(2.5f))
            drawRect(Color(0xFFEF4444), Offset(left + 2f, topY + 2f), Size(w - 4f, 16f))
            drawCanvasLabel("404", cx - 18f, topY + 46f, Color(0xFF18181B), 20f)
            drawRect(Color(0xFF94A3B8), Offset(left + 12f, topY + 58f), Size(w - 24f, 5f))
        }
        "battery" -> {
            drawRoundRect(Color(0xFF18181B), Offset(cx - 12f, topY), Size(24f, 8f), CornerRadius(2f, 2f))
            drawRoundRect(Color.White, Offset(left, topY + 8f), Size(w, h - 8f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF18181B), Offset(left, topY + 8f), Size(w, h - 8f), CornerRadius(6f, 6f), style = Stroke(3f))
            drawRoundRect(Color(0xFF22C55E), Offset(left + 6f, topY + 22f), Size(w - 12f, h - 28f), CornerRadius(3f, 3f))
        }
        "hourglass" -> {
            drawRoundRect(Color(0xFF92400E), Offset(left, topY), Size(w, 8f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF92400E), Offset(left, bot - 8f), Size(w, 8f), CornerRadius(3f, 3f))
            val gl = Path().apply {
                moveTo(left + 6f, topY + 8f); lineTo(left + w - 6f, topY + 8f); lineTo(cx, topY + h / 2f)
                lineTo(left + w - 6f, bot - 8f); lineTo(left + 6f, bot - 8f); lineTo(cx, topY + h / 2f); close()
            }
            drawPath(gl, Color(0xFFE0F2FE))
            drawPath(gl, Color(0xFF94A3B8), style = Stroke(2f))
            val sand = Path().apply { moveTo(left + 12f, bot - 10f); lineTo(left + w - 12f, bot - 10f); lineTo(cx, bot - 28f); close() }
            drawPath(sand, Color(0xFFFACC15))
        }
        "qr_code" -> {
            drawRoundRect(Color.White, Offset(left, topY), Size(w, h), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, topY), Size(w, h), CornerRadius(6f, 6f), style = Stroke(2f))
            drawRect(Color(0xFF18181B), Offset(left + 8f, topY + 8f), Size(16f, 16f))
            drawRect(Color(0xFF18181B), Offset(left + w - 24f, topY + 8f), Size(16f, 16f))
            drawRect(Color(0xFF18181B), Offset(left + 8f, bot - 24f), Size(16f, 16f))
            drawRect(Color.White, Offset(left + 12f, topY + 12f), Size(8f, 8f))
            drawRect(Color.White, Offset(left + w - 20f, topY + 12f), Size(8f, 8f))
            drawRect(Color.White, Offset(left + 12f, bot - 20f), Size(8f, 8f))
            drawRect(Color(0xFF18181B), Offset(cx - 4f, topY + 28f), Size(8f, 8f))
            drawRect(Color(0xFF18181B), Offset(cx + 8f, topY + 38f), Size(10f, 10f))
            drawRect(Color(0xFF18181B), Offset(cx - 10f, bot - 22f), Size(12f, 8f))
        }
        "sticky_note" -> {
            drawRect(Color(0xFFFEF08A), Offset(left, topY), Size(w, h))
            drawRect(Color(0xFFFACC15), Offset(left, topY), Size(w, 12f))
            val fold = Path().apply { moveTo(left + w - 16f, bot); lineTo(left + w, bot - 16f); lineTo(left + w - 16f, bot - 16f); close() }
            drawPath(fold, Color(0xFFEAB308))
            drawRect(Color(0xFFA16207), Offset(left + 10f, topY + 26f), Size(w - 20f, 4f))
            drawRect(Color(0xFFA16207), Offset(left + 10f, topY + 38f), Size(w - 28f, 4f))
            drawRect(Color(0xFFA16207), Offset(left + 10f, topY + 50f), Size(w - 24f, 4f))
        }
        "bar_chart" -> {
            val bars = listOf(0.42f, 0.68f, 0.90f, 0.58f)
            val cols = listOf(Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEC4899))
            val bw = (w - 18f) / 4f
            drawRoundRect(Color(0xFF334155), Offset(left, bot - 8f), Size(w, 8f), CornerRadius(3f, 3f))
            bars.forEachIndexed { idx, p ->
                val bh = (h - 10f) * p
                drawRoundRect(cols[idx], Offset(left + 5f + idx * (bw + 2.5f), bot - 8f - bh), Size(bw, bh), CornerRadius(3f, 3f))
            }
        }
        "folder" -> {
            drawRoundRect(Color(0xFFF59E0B), Offset(left, topY), Size(w * 0.44f, 16f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFFFBBF24), Offset(left, topY + 10f), Size(w, h - 10f), CornerRadius(6f, 6f))
            drawRect(Color(0xFFFEF3C7), Offset(left + 8f, topY + 20f), Size(w - 16f, 6f))
        }
        "calendar" -> {
            drawRoundRect(Color.White, Offset(left, topY + 6f), Size(w, h - 6f), CornerRadius(7f, 7f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, topY + 6f), Size(w, h - 6f), CornerRadius(7f, 7f), style = Stroke(2f))
            drawRoundRect(Color(0xFFEF4444), Offset(left, topY + 6f), Size(w, 22f), CornerRadius(7f, 7f))
            drawRect(Color(0xFF18181B), Offset(left + 14f, topY), Size(6f, 12f))
            drawRect(Color(0xFF18181B), Offset(left + w - 20f, topY), Size(6f, 12f))
            drawCanvasLabel("24", cx - 13f, topY + 58f, Color(0xFF18181B), 22f)
        }
        "pause_btn" -> {
            drawRoundRect(if (modelToggled) Color(0xFF10B981) else Color(0xFF18181B), Offset(left, topY), Size(w, h), CornerRadius(14f, 14f))
            if (modelToggled) {
                val playTri = Path().apply {
                    moveTo(cx - 14f, topY + 22f)
                    lineTo(cx + 18f, topY + h * 0.5f)
                    lineTo(cx - 14f, bot - 22f)
                    close()
                }
                drawPath(playTri, Color.White)
            } else {
                drawRoundRect(Color.White, Offset(cx - 18f, topY + 20f), Size(12f, h - 40f), CornerRadius(4f, 4f))
                drawRoundRect(Color.White, Offset(cx + 6f, topY + 20f), Size(12f, h - 40f), CornerRadius(4f, 4f))
            }
        }
        "credit_card" -> {
            drawRoundRect(Color(0xFF1E293B), Offset(left, topY), Size(w, h), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFFACC15), Offset(left + 10f, topY + 14f), Size(16f, 12f), CornerRadius(2f, 2f))
            drawRect(Color(0xFF94A3B8), Offset(left + 10f, topY + 38f), Size(w - 20f, 5f))
            drawCircle(Color(0xFFEF4444), 7f, Offset(left + w - 20f, bot - 14f))
            drawCircle(Color(0xFFF59E0B), 7f, Offset(left + w - 12f, bot - 14f))
        }
        "trash_bin" -> {
            val bin = Path().apply { moveTo(left + 4f, topY + 12f); lineTo(left + w - 4f, topY + 12f); lineTo(left + w - 10f, bot); lineTo(left + 10f, bot); close() }
            drawPath(bin, Color(0xFF64748B))
            drawRoundRect(Color(0xFF475569), Offset(left, topY + 4f), Size(w, 10f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF475569), Offset(cx - 10f, topY), Size(20f, 6f), CornerRadius(3f, 3f))
            listOf(-12f, 0f, 12f).forEach { ox -> drawRect(Color(0xFF94A3B8), Offset(cx + ox - 2f, topY + 24f), Size(4f, h - 36f)) }
        }
        "keyboard_key" -> {
            drawRoundRect(Color(0xFFCBD5E1), Offset(left, topY), Size(w, h), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFF8FAFC), Offset(left + 6f, topY + 5f), Size(w - 12f, h - 14f), CornerRadius(7f, 7f))
            drawCanvasLabel("ESC", cx - 16f, topY + h * 0.54f, Color(0xFF18181B), 16f)
        }
        "final_boss" -> {
            drawRoundRect(Color(0xFF18181B), Offset(left, topY + 14f), Size(w, h - 14f), CornerRadius(10f, 10f))
            val crn = Path().apply {
                moveTo(left + 6f, topY + 16f); lineTo(left + 12f, topY); lineTo(cx, topY + 10f)
                lineTo(left + w - 12f, topY); lineTo(left + w - 6f, topY + 16f); close()
            }
            drawPath(crn, Color(0xFFFACC15))
            drawRect(Color(0xFFEF4444), Offset(cx - 18f, topY + 34f), Size(12f, 7f))
            drawRect(Color(0xFFEF4444), Offset(cx + 6f, topY + 34f), Size(12f, 7f))
            drawRect(Color.White, Offset(cx - 16f, topY + 58f), Size(32f, 6f))
        }
        else -> {
            if (!drawAnimalModel(m, cx, topY, w, h, t, interactBoost) &&
                !drawExtraModel(m, cx, topY, w, h, t, interactBoost) &&
                !drawNewHandcraftedModel(m, cx, topY, w, h, t)
            ) {
                drawRoundRect(Color(0xFF334155), Offset(left, topY), Size(w, h), CornerRadius(7f, 7f))
                drawRect(Color(0xFF38BDF8), Offset(left + 4f, topY), Size(w - 8f, 5f))
            }
        }
    }
    if (interactBoost > 0.05f && !AnimalModels.isAnimal(m) && !ExtraModels.isExtra(m)) {
        drawRoundRect(
            color = Color(0xFFFACC15).copy(alpha = (interactBoost * 0.65f).coerceIn(0f, 0.7f)),
            topLeft = Offset(left - 4f, topY - 4f),
            size = Size(w + 8f, h + 8f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 3f)
        )
    }
}
