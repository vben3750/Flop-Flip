package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a dedicated, atmospheric background tied directly to each level's name, model, and theme.
 * Low-contrast pastel/soft-lit backdrops keep the food, pan, and target model crystal clear.
 */
fun levelBgGradientColors(level: LevelDef, userTheme: String): Triple<Color, Color, Boolean> {
    val bg = level.bgTheme
    val (topCol, botCol, darkBg) = when (bg) {
        "diner" -> Triple(Color(0xFFFFF7ED), Color(0xFFFED7AA), false)
        "bakery" -> Triple(Color(0xFFFDF2F8), Color(0xFFFCE7F3), false)
        "cafe" -> Triple(Color(0xFFFEF3C7), Color(0xFFFDE68A), false)
        "gallery" -> Triple(Color(0xFFFAF5FF), Color(0xFFE9D5FF), false)
        "paris" -> Triple(Color(0xFFE0E7FF), Color(0xFFFCE7F3), false)
        "london" -> Triple(Color(0xFFE2E8F0), Color(0xFFCBD5E1), false)
        "egypt" -> Triple(Color(0xFFFEF9C3), Color(0xFFFDBA74), false)
        "japan" -> Triple(Color(0xFFFFF1F2), Color(0xFFFECDD3), false)
        "tropical" -> Triple(Color(0xFFE0F2FE), Color(0xFFBAE6FD), false)
        "ocean" -> Triple(Color(0xFFDBEAFE), Color(0xFF93C5FD), false)
        "arctic" -> Triple(Color(0xFFECFEFF), Color(0xFFCFFAFE), false)
        "volcano" -> Triple(Color(0xFF431407), Color(0xFF7C2D12), true)
        "space" -> Triple(Color(0xFF09091A), Color(0xFF1E1B4B), true)
        "nebula" -> Triple(Color(0xFF1E1038), Color(0xFF3B0764), true)
        "mars" -> Triple(Color(0xFF7C2D12), Color(0xFFEA580C), true)
        "concert" -> Triple(Color(0xFF1E1B4B), Color(0xFF312E81), true)
        "arcade" -> Triple(Color(0xFF0F172A), Color(0xFF3B0764), true)
        "desktop" -> Triple(Color(0xFFEFF6FF), Color(0xFFDBEAFE), false)
        "medieval" -> Triple(Color(0xFFF5F5F4), Color(0xFFD6D3D1), false)
        "lab" -> Triple(Color(0xFFECFDF5), Color(0xFFD1FAE5), false)
        "carnival" -> Triple(Color(0xFFFFFBEB), Color(0xFFFECACA), false)
        "mountain" -> Triple(Color(0xFFF0F9FF), Color(0xFFBAE6FD), false)
        "olympus" -> Triple(Color(0xFF09091A), Color(0xFF451A03), true)
        "savanna" -> Triple(Color(0xFFFEF3C7), Color(0xFFFDBA74), false)
        "jungle" -> Triple(Color(0xFFDCFCE7), Color(0xFF86EFAC), false)
        "farm" -> Triple(Color(0xFFFEF9C3), Color(0xFFBBF7D0), false)
        "aquarium" -> Triple(Color(0xFF0C4A6E), Color(0xFF0284C7), true)
        "swamp" -> Triple(Color(0xFFECFCCB), Color(0xFFA3E635), false)
        "reef" -> Triple(Color(0xFFCFFAFE), Color(0xFF67E8F9), false)
        "candy" -> Triple(Color(0xFFFCE7F3), Color(0xFFF5D0FE), false)
        "desert" -> Triple(Color(0xFFFFEDD5), Color(0xFFFED7AA), false)
        "forest" -> Triple(Color(0xFFD1FAE5), Color(0xFFA7F3D0), false)
        "library" -> Triple(Color(0xFFFEF3C7), Color(0xFFE7E5E4), false)
        "stadium" -> Triple(Color(0xFFE0F2FE), Color(0xFFBBF7D0), false)
        "harbor" -> Triple(Color(0xFFE0F2FE), Color(0xFF93C5FD), false)
        "cyber" -> Triple(Color(0xFF09091A), Color(0xFF312E81), true)
        "zen" -> Triple(Color(0xFFECFDF5), Color(0xFFFECDD3), false)
        "haunted" -> Triple(Color(0xFF1E1B4B), Color(0xFF3B0764), true)
        "pirate" -> Triple(Color(0xFFFEF3C7), Color(0xFF7DD3FC), false)
        else -> Triple(Color(0xFFFAFAFA), Color(0xFFF4F4F5), false)
    }

    val finalTop = when (userTheme) {
        "night" -> Color(0xFF0F172A)
        "blueprint" -> Color(0xFF1E3A8A)
        else -> topCol
    }
    val finalBot = when (userTheme) {
        "night" -> Color(0xFF1E293B)
        "blueprint" -> Color(0xFF1D4ED8)
        else -> botCol
    }
    val isDark = darkBg || userTheme == "night" || userTheme == "blueprint"
    return Triple(finalTop, finalBot, isDark)
}

fun DrawScope.drawLevelBackground(level: LevelDef, t: Float, userTheme: String) {
    val bg = level.bgTheme
    val seed = abs(level.name.hashCode())
    val hueShift = ((seed % 7) - 3) * 0.015f

    val (finalTop, finalBot, isDark) = levelBgGradientColors(level, userTheme)

    drawRect(Brush.verticalGradient(listOf(finalTop, finalBot), 0f, WORLD_H))

    // Theme-specific scene motifs (kept subtle so gameplay stays super readable)
    when (bg) {
        "diner" -> {
            // Subtle diner tile stripe + warm pendant glow
            val tileY = FLOOR_Y - 26f
            for (i in 0 until 14) {
                val col = if (i % 2 == 0) Color(0x22EF4444) else Color(0x14FFFFFF)
                drawRect(col, Offset(i * 30f, tileY), Size(30f, 26f))
            }
            drawCircle(Color(0x28FBBF24), 70f, Offset(100f + (seed % 80), 130f))
            drawCircle(Color(0x20F97316), 55f, Offset(310f, 150f))
        }
        "bakery" -> {
            // Pastel striped awning along the top
            for (i in 0 until 11) {
                val c = if (i % 2 == 0) Color(0x2EF472B6) else Color(0x22FFFFFF)
                drawRoundRect(c, Offset(i * 40f, 74f), Size(40f, 34f), CornerRadius(12f, 12f))
            }
            drawCircle(Color(0x22F472B6), 44f, Offset(80f, 240f + (seed % 50)))
            drawCircle(Color(0x22FBBF24), 36f, Offset(340f, 220f))
        }
        "cafe" -> {
            // Cozy cafe steam curls & warm hanging bulbs
            drawCircle(Color(0x28D97706), 65f, Offset(120f, 150f))
            drawCircle(Color(0x24F59E0B), 55f, Offset(320f, 170f))
            for (i in 0 until 3) {
                val sx = 90f + i * 115f
                val sway = sin(t * 1.4f + i) * 8f
                drawLine(Color(0x2278350F), Offset(sx, FLOOR_Y - 120f), Offset(sx + sway, FLOOR_Y - 210f), 4f)
            }
        }
        "gallery" -> {
            // Museum frames on wall + spotlights
            drawRect(Color(0x167C3AED), Offset(34f, 160f), Size(72f, 92f), style = Stroke(4f))
            drawRect(Color(0x167C3AED), Offset(164f, 145f), Size(86f, 70f), style = Stroke(4f))
            drawRect(Color(0x167C3AED), Offset(312f, 168f), Size(74f, 88f), style = Stroke(4f))
            val cone = Path().apply { moveTo(WORLD_W * 0.5f, 80f); lineTo(WORLD_W * 0.2f, FLOOR_Y); lineTo(WORLD_W * 0.8f, FLOOR_Y); close() }
            drawPath(cone, Color(0x14FEF08A))
        }
        "paris" -> {
            // Romantic twilight sun & soft Paris rooftops
            drawCircle(Color(0x38FB7185), 52f, Offset(210f, 210f))
            val sky = Path().apply {
                moveTo(0f, FLOOR_Y); lineTo(0f, 540f); lineTo(60f, 540f); lineTo(60f, 510f)
                lineTo(130f, 510f); lineTo(130f, 550f); lineTo(240f, 550f); lineTo(240f, 520f)
                lineTo(350f, 520f); lineTo(350f, 548f); lineTo(WORLD_W, 548f); lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(sky, Color(0x1A4338CA))
        }
        "london" -> {
            // Misty London clouds + soft Thames bridge silhouette
            drawOval(Color(0x45FFFFFF), Offset(30f + sin(t * 0.25f) * 14f, 140f), Size(140f, 36f))
            drawOval(Color(0x40FFFFFF), Offset(220f - sin(t * 0.2f) * 12f, 180f), Size(160f, 40f))
            drawRect(Color(0x18334155), Offset(0f, FLOOR_Y - 40f), Size(WORLD_W, 40f))
        }
        "egypt" -> {
            // Glowing desert sun & layered dunes
            drawCircle(Color(0x48F59E0B), 56f, Offset(320f, 175f))
            drawCircle(Color(0x30FACC15), 82f, Offset(320f, 175f))
            val dune = Path().apply {
                moveTo(0f, FLOOR_Y); quadraticTo(120f, FLOOR_Y - 95f, 260f, FLOOR_Y - 35f)
                quadraticTo(350f, FLOOR_Y - 75f, WORLD_W, FLOOR_Y - 25f); lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(dune, Color(0x30D97706))
        }
        "japan" -> {
            // Rising red sun + drifting cherry blossom petals
            drawCircle(Color(0x30EF4444), 68f, Offset(210f, 225f))
            for (i in 0 until 8) {
                val px = ((i * 57f + t * 24f + seed % 40) % (WORLD_W + 20f)) - 10f
                val py = 120f + ((i * 68f + t * 18f) % 420f)
                drawOval(Color(0x55FB7185), Offset(px, py), Size(8f, 5f))
            }
        }
        "tropical" -> {
            // Bright beach sun + turquoise sea horizon
            drawCircle(Color(0x45FACC15), 48f, Offset(95f, 155f))
            drawRect(Color(0x280284C7), Offset(0f, FLOOR_Y - 54f), Size(WORLD_W, 54f))
            drawOval(Color(0x48FFFFFF), Offset(180f + sin(t * 0.3f) * 18f, 130f), Size(120f, 30f))
        }
        "ocean" -> {
            // Underwater light shafts + rising bubbles
            for (i in 0 until 3) {
                val rx = 65f + i * 130f
                val ray = Path().apply { moveTo(rx, 80f); lineTo(rx + 42f, 80f); lineTo(rx + 80f, FLOOR_Y); lineTo(rx - 12f, FLOOR_Y); close() }
                drawPath(ray, Color(0x18FFFFFF))
            }
            for (i in 0 until 10) {
                val bx = (35f + i * 38f + sin(t * 2f + i) * 6f) % WORLD_W
                val by = FLOOR_Y - ((t * 36f + i * 54f) % 480f)
                drawCircle(Color(0x45FFFFFF), 4f + (i % 3) * 2f, Offset(bx, by), style = Stroke(1.5f))
            }
        }
        "arctic" -> {
            // Soft aurora ribbons + falling snowflakes
            val aurora = Path().apply {
                moveTo(0f, 190f); quadraticTo(140f, 140f + sin(t) * 14f, 280f, 185f); quadraticTo(360f, 210f, WORLD_W, 165f)
            }
            drawPath(aurora, Color(0x2C10B981), style = Stroke(24f))
            for (i in 0 until 14) {
                val sx = (i * 33f + sin(t + i) * 12f + seed % 25) % WORLD_W
                val sy = 100f + ((t * 28f + i * 44f) % 520f)
                drawCircle(Color(0x70FFFFFF), 2.5f + (i % 2), Offset(sx, sy))
            }
        }
        "volcano" -> {
            // Glowing magma horizon + rising glowing embers
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x45EF4444)), FLOOR_Y - 140f, FLOOR_Y), Offset(0f, FLOOR_Y - 140f), Size(WORLD_W, 140f))
            for (i in 0 until 12) {
                val ex = (24f + i * 34f + sin(t * 2.5f + i) * 9f) % WORLD_W
                val ey = FLOOR_Y - ((t * 48f + i * 49f) % 500f)
                drawCircle(Color(0x88FACC15), 2.6f, Offset(ex, ey))
            }
        }
        "space", "nebula", "olympus" -> {
            // Deep cosmos stars + glowing nebula/planet
            if (bg == "nebula") {
                drawCircle(Color(0x28EC4899), 110f, Offset(110f, 220f))
                drawCircle(Color(0x2438BDF8), 100f, Offset(320f, 300f))
            } else if (bg == "olympus") {
                drawCircle(Color(0x34FACC15), 115f, Offset(WORLD_W * 0.5f, 250f))
                drawCircle(Color(0x2238BDF8), 75f, Offset(WORLD_W * 0.5f, 250f))
            }
            for (i in 0 until 24) {
                val sx = ((i * 73 + seed * 11) % 396) + 12f
                val sy = ((i * 59 + seed * 7) % 490) + 90f
                val twinkle = 0.35f + 0.55f * abs(sin(t * 2.2f + i))
                drawCircle(Color.White.copy(alpha = twinkle), if (i % 5 == 0) 2.4f else 1.4f, Offset(sx, sy))
            }
        }
        "mars" -> {
            // Dusty Martian sky + distant Phobos moon & craters
            drawCircle(Color(0x36FDE68A), 22f, Offset(330f, 165f))
            val ridge = Path().apply {
                moveTo(0f, FLOOR_Y); lineTo(0f, 560f); lineTo(90f, 520f); lineTo(180f, 555f)
                lineTo(290f, 512f); lineTo(WORLD_W, 548f); lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(ridge, Color(0x38431407))
        }
        "concert" -> {
            // Velvet stage curtains + dramatic warm spotlights
            drawRect(Color(0x38991B1B), Offset(0f, 80f), Size(38f, FLOOR_Y - 80f))
            drawRect(Color(0x38991B1B), Offset(WORLD_W - 38f, 80f), Size(38f, FLOOR_Y - 80f))
            val spot = Path().apply { moveTo(120f, 80f); lineTo(260f, FLOOR_Y); lineTo(380f, FLOOR_Y); close() }
            drawPath(spot, Color(0x1CFACC15))
        }
        "arcade" -> {
            // Synthwave horizon grid + neon sun
            drawCircle(Color(0x34EC4899), 58f, Offset(210f, 230f))
            var gx = 30f
            while (gx < WORLD_W) {
                drawLine(Color(0x1E22D3EE), Offset(gx, 420f), Offset(gx, FLOOR_Y), 1f)
                gx += 32f
            }
            var gy = 430f
            while (gy < FLOOR_Y) {
                drawLine(Color(0x1EEC4899), Offset(0f, gy), Offset(WORLD_W, gy), 1f)
                gy += 28f
            }
        }
        "desktop" -> {
            // Subtle OS window grid & corner dots
            var gx = 36f
            while (gx < WORLD_W) {
                drawLine(Color(0x163B82F6), Offset(gx, 96f), Offset(gx, FLOOR_Y), 1f)
                gx += 36f
            }
            var gy = 112f
            while (gy < FLOOR_Y) {
                drawLine(Color(0x163B82F6), Offset(18f, gy), Offset(WORLD_W - 18f, gy), 1f)
                gy += 36f
            }
        }
        "medieval" -> {
            // Soft stone castle battlements silhouette
            val wall = Path().apply {
                moveTo(0f, FLOOR_Y); lineTo(0f, 540f)
                var x = 0f
                while (x < WORLD_W) {
                    lineTo(x + 22f, 540f); lineTo(x + 22f, 520f); lineTo(x + 44f, 520f); lineTo(x + 44f, 540f)
                    x += 60f
                }
                lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(wall, Color(0x1C57534E))
        }
        "lab" -> {
            // Clean hexagonal science lab grid + subtle formula glow
            var gx = 40f
            while (gx < WORLD_W) {
                drawLine(Color(0x1C10B981), Offset(gx, 95f), Offset(gx, FLOOR_Y), 1f)
                gx += 40f
            }
            drawCircle(Color(0x1A10B981), 62f, Offset(320f, 200f))
        }
        "carnival" -> {
            // Festive pennant bunting across upper sky
            val pennantCols = listOf(Color(0x45EF4444), Color(0x45FACC15), Color(0x453B82F6), Color(0x45EC4899))
            for (i in 0 until 9) {
                val px = 16f + i * 44f
                val tri = Path().apply { moveTo(px, 108f); lineTo(px + 34f, 108f); lineTo(px + 17f, 134f); close() }
                drawPath(tri, pennantCols[i % pennantCols.size])
            }
        }
        "mountain" -> {
            // Layered alpine peaks & clouds
            val m1 = Path().apply { moveTo(-20f, FLOOR_Y); lineTo(110f, 440f); lineTo(240f, FLOOR_Y); close() }
            val m2 = Path().apply { moveTo(170f, FLOOR_Y); lineTo(310f, 420f); lineTo(WORLD_W + 20f, FLOOR_Y); close() }
            drawPath(m1, Color(0x1E0284C7)); drawPath(m2, Color(0x160369A1))
            drawOval(Color(0x55FFFFFF), Offset(60f + sin(t * 0.3f) * 14f, 150f), Size(110f, 28f))
        }
        "savanna", "desert" -> {
            drawCircle(Color(0x44F97316), 54f, Offset(320f - (seed % 70), 175f))
            val dune = Path().apply {
                moveTo(0f, FLOOR_Y); quadraticTo(120f, 540f, 240f, 580f)
                quadraticTo(340f, 540f, WORLD_W, 590f); lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(dune, Color(0x28B45309))
            // Acacia / cactus silhouette
            drawRect(Color(0x2278350F), Offset(56f, 520f), Size(8f, 65f))
            drawOval(Color(0x2615803D), Offset(28f, 508f), Size(64f, 20f))
        }
        "jungle", "forest", "swamp" -> {
            // Layered lush canopy & drifting sunbeams
            for (k in 0..4) {
                val tx = 20f + k * 95f
                drawCircle(Color(0x1E15803D), 54f + (k % 2) * 16f, Offset(tx, 128f))
            }
            val hills = Path().apply {
                moveTo(0f, FLOOR_Y); quadraticTo(140f, 520f, 270f, 575f)
                quadraticTo(360f, 525f, WORLD_W, 565f); lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(hills, Color(0x20166534))
        }
        "farm" -> {
            drawCircle(Color(0x40FACC15), 44f, Offset(78f, 150f))
            val hill = Path().apply { moveTo(0f, FLOOR_Y); quadraticTo(210f, 530f, WORLD_W, 580f); lineTo(WORLD_W, FLOOR_Y); close() }
            drawPath(hill, Color(0x2216A34A))
            // Distant red barn silhouette
            drawRect(Color(0x24DC2626), Offset(46f, 540f), Size(44f, 34f))
            val roof = Path().apply { moveTo(42f, 540f); lineTo(68f, 522f); lineTo(94f, 540f); close() }
            drawPath(roof, Color(0x2A991B1B))
        }
        "aquarium", "reef" -> {
            // Underwater light rays + gently rising bubbles
            for (k in 0..3) {
                val bx = 65f + k * 95f + sin(t * 1.6f + k) * 10f
                val by = FLOOR_Y - ((t * 42f + k * 110f) % 440f)
                drawCircle(Color(0x40E0F2FE), 4f + (k % 3) * 2.5f, Offset(bx, by), style = Stroke(1.8f))
            }
            val coral = Path().apply {
                moveTo(0f, FLOOR_Y); quadraticTo(90f, 560f, 180f, 610f)
                quadraticTo(310f, 545f, WORLD_W, 600f); lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(coral, Color(0x240F766E))
        }
        "candy" -> {
            for (k in 0..5) {
                val col = if (k % 2 == 0) Color(0x22EC4899) else Color(0x2238BDF8)
                drawCircle(col, 34f + (k % 3) * 14f, Offset(45f + k * 72f, 180f + (k % 2) * 80f))
            }
        }
        "library" -> {
            // Warm wooden bookshelf lines
            for (row in 0..4) {
                val ry = 160f + row * 95f
                drawLine(Color(0x2078350F), Offset(24f, ry), Offset(WORLD_W - 24f, ry), 4f)
            }
            drawCircle(Color(0x24F59E0B), 76f, Offset(210f, 150f))
        }
        "stadium" -> {
            // Stadium floodlights & turf stripes
            drawCircle(Color(0x40FEF08A), 28f, Offset(66f, 130f))
            drawCircle(Color(0x40FEF08A), 28f, Offset(WORLD_W - 66f, 130f))
            for (i in 0..7) {
                if (i % 2 == 0) drawRect(Color(0x1816A34A), Offset(i * 54f, FLOOR_Y - 30f), Size(54f, 30f))
            }
        }
        "harbor", "pirate" -> {
            drawCircle(Color(0x40F59E0B), 46f, Offset(320f, 170f))
            val sea = Path().apply {
                moveTo(0f, FLOOR_Y); lineTo(0f, 590f)
                var wx = 0f
                while (wx <= WORLD_W) {
                    lineTo(wx, 590f + sin(wx * 0.05f + t * 2f) * 6f)
                    wx += 24f
                }
                lineTo(WORLD_W, FLOOR_Y); close()
            }
            drawPath(sea, Color(0x260284C7))
        }
        "cyber" -> {
            // Neon perspective grid + skyline glow
            var gx = 32f
            while (gx < WORLD_W) {
                drawLine(Color(0x2222D3EE), Offset(gx, 120f), Offset(gx, FLOOR_Y), 1f)
                gx += 32f
            }
            var gy = 140f
            while (gy < FLOOR_Y) {
                drawLine(Color(0x1CEC4899), Offset(16f, gy), Offset(WORLD_W - 16f, gy), 1f)
                gy += 40f
            }
            drawCircle(Color(0x28EC4899), 64f, Offset(210f, 200f))
        }
        "zen" -> {
            drawCircle(Color(0x32F472B6), 54f, Offset(110f, 190f))
            // Floating sakura petals
            for (k in 0..5) {
                val px = ((seed * 31 + k * 74 + t * 22f) % (WORLD_W + 40f)) - 20f
                val py = 120f + ((k * 85 + t * 18f) % 420f)
                drawOval(Color(0x55F472B6), Offset(px, py), Size(8f, 4.5f))
            }
        }
        "haunted" -> {
            // Full moon + mist bands
            drawCircle(Color(0x55FEF08A), 42f, Offset(310f, 175f))
            drawOval(Color(0x1C94A3B8), Offset(20f + sin(t * 0.5f) * 18f, 540f), Size(220f, 44f))
            drawOval(Color(0x1894A3B8), Offset(180f - sin(t * 0.4f) * 16f, 575f), Size(220f, 40f))
        }
    }

    // Subtle per-level unique atmospheric light orb tied to the level seed
    if (abs(hueShift) > 0.001f) {
        val orbColor = if (isDark) Color(0x12FFFFFF) else Color(0x10F59E0B)
        drawCircle(orbColor, 48f + (seed % 28), Offset(60f + (seed % 280), 160f + (seed % 120)))
    }
}

fun isLevelBgDark(level: LevelDef, userTheme: String): Boolean {
    if (userTheme == "night" || userTheme == "blueprint") return true
    return level.bgTheme in setOf("volcano", "space", "nebula", "mars", "concert", "arcade", "olympus", "aquarium", "cyber", "haunted")
}

