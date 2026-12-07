package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ResolvedSkyPeriod(val label: String, val isDark: Boolean) {
    DAWN("Morning Glow", false),
    DAY("Sunny Day", false),
    SUNSET("Golden Hour", true),
    NIGHT("Starry Night", true)
}

fun resolveHomeSkyPeriod(homeTimeMode: String): ResolvedSkyPeriod {
    return when (homeTimeMode) {
        "day" -> ResolvedSkyPeriod.DAY
        "sunset" -> ResolvedSkyPeriod.SUNSET
        "night" -> ResolvedSkyPeriod.NIGHT
        else -> {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 5..7 -> ResolvedSkyPeriod.DAWN
                in 8..16 -> ResolvedSkyPeriod.DAY
                in 17..19 -> ResolvedSkyPeriod.SUNSET
                else -> ResolvedSkyPeriod.NIGHT
            }
        }
    }
}

@Composable
fun HomeBackdropCanvas(
    homeTimeMode: String,
    homeScene: String,
    showFloating: Boolean,
    modifier: Modifier = Modifier
) {
    val period = remember(homeTimeMode) { resolveHomeSkyPeriod(homeTimeMode) }
    val transition = rememberInfiniteTransition(label = "home_sky")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sky_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "celestial_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Dynamic Time-of-Day Sky Gradient
        val skyColors = when (period) {
            ResolvedSkyPeriod.DAWN -> listOf(
                Color(0xFF6366F1),
                Color(0xFFF472B6),
                Color(0xFFFDE68A),
                Color(0xFFFFF7ED)
            )
            ResolvedSkyPeriod.DAY -> listOf(
                Color(0xFF0284C7),
                Color(0xFF38BDF8),
                Color(0xFFBAE6FD),
                Color(0xFFF0F9FF)
            )
            ResolvedSkyPeriod.SUNSET -> listOf(
                Color(0xFF1E1B4B),
                Color(0xFF7C2D12),
                Color(0xFFEA580C),
                Color(0xFFFBBF24)
            )
            ResolvedSkyPeriod.NIGHT -> listOf(
                Color(0xFF030712),
                Color(0xFF0F172A),
                Color(0xFF1E1B4B),
                Color(0xFF312E81)
            )
        }
        drawRect(Brush.verticalGradient(skyColors, startY = 0f, endY = h))

        // 2. Celestial Bodies (Glowing Sun / Golden Sunset Sun / Glowing Crescent Moon + Twinkling Stars)
        when (period) {
            ResolvedSkyPeriod.DAY, ResolvedSkyPeriod.DAWN -> {
                val sunX = if (period == ResolvedSkyPeriod.DAY) w * 0.80f else w * 0.24f
                val sunY = if (period == ResolvedSkyPeriod.DAY) h * 0.14f else h * 0.22f
                val baseR = minOf(w, h) * 0.085f
                val haloR = baseR * (2.6f + pulse * 0.45f)
                // Outer glowing sun halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x88FEF08A), Color(0x33FBBF24), Color.Transparent),
                        center = Offset(sunX, sunY),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(sunX, sunY)
                )
                // Animated rotating sunbeams
                for (i in 0 until 12) {
                    val ang = phase * 0.35f + i * (PI.toFloat() / 6f)
                    val r1 = baseR * 1.18f
                    val r2 = baseR * (1.58f + (i % 2) * 0.22f + pulse * 0.12f)
                    drawLine(
                        color = Color(0x70FEF08A),
                        start = Offset(sunX + cos(ang) * r1, sunY + sin(ang) * r1),
                        end = Offset(sunX + cos(ang) * r2, sunY + sin(ang) * r2),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                // Bright sun core
                drawCircle(Color(0xFFFDE047), baseR, Offset(sunX, sunY))
                drawCircle(Color(0xFFFFFEF0), baseR * 0.72f, Offset(sunX - baseR * 0.1f, sunY - baseR * 0.1f))

                // Drifting sunlit clouds
                val drift1 = sin(phase) * w * 0.06f
                val drift2 = cos(phase * 0.7f) * w * 0.05f
                drawCloud(w * 0.18f + drift1, h * 0.16f, w * 0.28f, Color(0xA8FFFFFF))
                drawCloud(w * 0.68f + drift2, h * 0.27f, w * 0.24f, Color(0x8CFFFFFF))
                drawCloud(w * 0.36f - drift1 * 0.7f, h * 0.34f, w * 0.20f, Color(0x70FFFFFF))
            }
            ResolvedSkyPeriod.SUNSET -> {
                val sunX = w * 0.50f
                val sunY = h * 0.26f
                val baseR = minOf(w, h) * 0.10f
                val haloR = baseR * (3.1f + pulse * 0.4f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99FDE047), Color(0x44FB923C), Color.Transparent),
                        center = Offset(sunX, sunY),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(sunX, sunY)
                )
                drawCircle(Color(0xFFFBBF24), baseR, Offset(sunX, sunY))
                drawCircle(Color(0xFFFEF08A), baseR * 0.7f, Offset(sunX, sunY))
                // Dusk stars emerging at the top
                for (i in 0 until 22) {
                    val sx = ((i * 89 + 29) % 100) / 100f * w
                    val sy = ((i * 53 + 11) % 24) / 100f * h
                    val tw = 0.25f + 0.55f * (0.5f + 0.5f * sin(phase * 2f + i * 1.4f))
                    drawCircle(Color.White.copy(alpha = tw), 1.8f + (i % 2), Offset(sx, sy))
                }
                val drift = sin(phase) * w * 0.05f
                drawCloud(w * 0.20f + drift, h * 0.21f, w * 0.30f, Color(0x44FDBA74))
                drawCloud(w * 0.78f - drift, h * 0.25f, w * 0.26f, Color(0x38FB7185))
            }
            ResolvedSkyPeriod.NIGHT -> {
                // Twinkling starfield
                for (i in 0 until 54) {
                    val sx = ((i * 97 + 19) % 100) / 100f * w
                    val sy = ((i * 67 + 7) % 68) / 100f * h
                    val twinkle = 0.22f + 0.72f * (0.5f + 0.5f * sin(phase * 3f + i * 1.1f))
                    val sr = if (i % 7 == 0) 2.8f else 1.5f + (i % 2) * 0.6f
                    drawCircle(Color(0xFFF8FAFC).copy(alpha = twinkle), sr, Offset(sx, sy))
                }
                // Subtle diagonal shooting star
                val shootT = (phase / (2f * PI.toFloat()))
                if (shootT < 0.22f) {
                    val p = shootT / 0.22f
                    val sx = w * (0.12f + p * 0.45f)
                    val sy = h * (0.08f + p * 0.16f)
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color(0xCCFEF08A)),
                            start = Offset(sx - 56f, sy - 20f),
                            end = Offset(sx, sy)
                        ),
                        start = Offset(sx - 56f, sy - 20f),
                        end = Offset(sx, sy),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
                // Glowing Moon + Crescent shadow
                val moonX = w * 0.80f
                val moonY = h * 0.14f
                val moonR = minOf(w, h) * 0.078f
                val moonHalo = moonR * (2.8f + pulse * 0.35f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66E0F2FE), Color(0x2293C5FD), Color.Transparent),
                        center = Offset(moonX, moonY),
                        radius = moonHalo
                    ),
                    radius = moonHalo,
                    center = Offset(moonX, moonY)
                )
                drawCircle(Color(0xFFFEF9C3), moonR, Offset(moonX, moonY))
                // Crescent cutout tinted to night sky
                drawCircle(Color(0xFF0F172A), moonR * 0.86f, Offset(moonX + moonR * 0.36f, moonY - moonR * 0.14f))
            }
        }

        // 3. Customizable Home Backdrop Scene (Bottom Horizon Silhouette)
        when (homeScene) {
            "rooftop" -> {
                val col = if (period.isDark) Color(0xFF0B1120) else Color(0x401E293B)
                val winCol = if (period.isDark) Color(0x99FDE047) else Color(0x55FFFFFF)
                val bars = listOf(0.0f to 0.16f, 0.14f to 0.23f, 0.28f to 0.18f, 0.44f to 0.26f, 0.62f to 0.19f, 0.78f to 0.24f, 0.90f to 0.17f)
                for ((i, pair) in bars.withIndex()) {
                    val bx = w * pair.first
                    val bw = w * 0.16f
                    val bh = h * pair.second
                    drawRect(col, Offset(bx, h - bh), Size(bw, bh))
                    val rows = 4
                    for (r in 0 until rows) {
                        for (c in 0 until 2) {
                            if ((i + r + c) % 2 == 0) {
                                drawRect(winCol, Offset(bx + bw * (0.2f + c * 0.4f), h - bh + 16f + r * 22f), Size(bw * 0.18f, 10f))
                            }
                        }
                    }
                }
            }
            "cafe" -> {
                // Warm cafe striped awning top + silhouette tables bottom
                val stripes = 10
                val sw = w / stripes
                for (i in 0 until stripes) {
                    val sc = if (i % 2 == 0) Color(0x2AE11D48) else Color(0x1EFFFFFF)
                    drawRoundRect(sc, Offset(i * sw, 0f), Size(sw, h * 0.055f), CornerRadius(14f, 14f))
                }
                val col = if (period.isDark) Color(0x991C1917) else Color(0x2878350F)
                drawRect(col, Offset(0f, h * 0.87f), Size(w, h * 0.13f))
                // Hanging bistro string lights
                for (i in 0 until 7) {
                    val lx = w * (0.08f + i * 0.14f)
                    val ly = h * (0.075f + sin(i * 0.9f) * 0.015f)
                    drawCircle(Color(0x55FDE047), 12f, Offset(lx, ly))
                    drawCircle(Color(0xFFFDE047), 4.5f, Offset(lx, ly))
                }
            }
            "arcade" -> {
                // Retro synthwave horizon grid
                val gridCol = if (period.isDark) Color(0x45EC4899) else Color(0x307C3AED)
                val horizY = h * 0.76f
                drawLine(gridCol, Offset(0f, horizY), Offset(w, horizY), 2f)
                for (i in 1..6) {
                    val gy = horizY + (h - horizY) * (i * i / 36f)
                    drawLine(gridCol, Offset(0f, gy), Offset(w, gy), 1.6f)
                }
                for (i in -4..4) {
                    drawLine(gridCol, Offset(w * 0.5f + i * w * 0.07f, horizY), Offset(w * 0.5f + i * w * 0.26f, h), 1.6f)
                }
            }
            "starlight" -> {
                // Dreamy aurora waves
                val aurora1 = Path().apply {
                    moveTo(0f, h * 0.45f)
                    cubicTo(w * 0.3f, h * (0.35f + sin(phase) * 0.05f), w * 0.7f, h * (0.55f - sin(phase) * 0.05f), w, h * 0.40f)
                    lineTo(w, h * 0.55f)
                    cubicTo(w * 0.7f, h * 0.66f, w * 0.3f, h * 0.48f, 0f, h * 0.60f)
                    close()
                }
                drawPath(
                    aurora1,
                    Brush.horizontalGradient(listOf(Color(0x2A34D399), Color(0x3338BDF8), Color(0x2EA855F7)))
                )
            }
            else -> {
                // "kitchen" — soft rolling hills + subtle kitchen counter silhouette at bottom
                val hill1 = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.84f)
                    cubicTo(w * 0.30f, h * 0.78f, w * 0.65f, h * 0.90f, w, h * 0.82f)
                    lineTo(w, h)
                    close()
                }
                val hillCol = if (period.isDark) Color(0x550F172A) else Color(0x28FFFFFF)
                drawPath(hill1, hillCol)
                val hill2 = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.90f)
                    cubicTo(w * 0.38f, h * 0.84f, w * 0.72f, h * 0.94f, w, h * 0.88f)
                    lineTo(w, h)
                    close()
                }
                drawPath(hill2, if (period.isDark) Color(0x88090D1A) else Color(0x3DFFFFFF))
            }
        }

        // 4. Optional floating ambient kitchen sparks / bokeh
        if (showFloating) {
            val dotCol = if (period.isDark) Color(0x38FDE047) else Color(0x42FFFFFF)
            for (i in 0 until 9) {
                val fx = w * (0.08f + ((i * 23) % 86) / 100f) + sin(phase + i) * 14f
                val fy = h * (0.18f + ((i * 31) % 68) / 100f) + cos(phase * 0.8f + i * 1.3f) * 18f
                val r = 5f + (i % 3) * 4f
                drawCircle(dotCol, r, Offset(fx, fy))
                if (i % 3 == 0) {
                    drawCircle(dotCol.copy(alpha = 0.25f), r * 1.7f, Offset(fx, fy), style = Stroke(1.5f))
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(cx: Float, cy: Float, width: Float, col: Color) {
    val h = width * 0.36f
    drawOval(col, Offset(cx - width * 0.5f, cy - h * 0.35f), Size(width, h * 0.7f))
    drawCircle(col, width * 0.22f, Offset(cx - width * 0.16f, cy - h * 0.25f))
    drawCircle(col, width * 0.26f, Offset(cx + width * 0.10f, cy - h * 0.32f))
}
