package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class AnimalStyle(
    val id: String,
    val bodyColor: Color,
    val bellyColor: Color,
    val accentColor: Color,
    val mouthColor: Color,
    val shape: String, // "chomper", "croc", "aquatic", "dino", "bird", "pet", "dragon", "cobra"
    val soundProfile: String
)

object AnimalModels {
    val ALL: Map<String, AnimalStyle> = listOf(
        AnimalStyle("animal_hippo", Color(0xFF8B7BA8), Color(0xFFC4B5FD), Color(0xFF6D5E8A), Color(0xFFF472B6), "chomper", "animal_hippo"),
        AnimalStyle("animal_croc", Color(0xFF15803D), Color(0xFFBEF264), Color(0xFF14532D), Color(0xFFFB7185), "croc", "animal_croc"),
        AnimalStyle("animal_shark", Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155), Color(0xFFEF4444), "aquatic", "animal_shark"),
        AnimalStyle("animal_whale", Color(0xFF1D4ED8), Color(0xFFDBEAFE), Color(0xFF1E3A8A), Color(0xFFF472B6), "aquatic", "animal_whale"),
        AnimalStyle("animal_trex", Color(0xFF22C55E), Color(0xFFFEF08A), Color(0xFF166534), Color(0xFFF43F5E), "dino", "animal_dino"),
        AnimalStyle("animal_frog", Color(0xFF4ADE80), Color(0xFFFEF9C3), Color(0xFF15803D), Color(0xFFFB7185), "chomper", "animal_frog"),
        AnimalStyle("animal_pelican", Color(0xFFF8FAFC), Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFFF97316), "bird", "animal_bird"),
        AnimalStyle("animal_lion", Color(0xFFF59E0B), Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFEF4444), "pet", "animal_lion"),
        AnimalStyle("animal_panda", Color(0xFFF8FAFC), Color(0xFF18181B), Color(0xFF27272A), Color(0xFFF472B6), "chomper", "animal_bear"),
        AnimalStyle("animal_toucan", Color(0xFF18181B), Color(0xFFFACC15), Color(0xFFF97316), Color(0xFFFB7185), "bird", "animal_bird"),
        AnimalStyle("animal_cat", Color(0xFFFB923C), Color(0xFFFFEDD5), Color(0xFFEA580C), Color(0xFFF472B6), "pet", "animal_cat"),
        AnimalStyle("animal_corgi", Color(0xFFD97706), Color(0xFFFFFFFF), Color(0xFF92400E), Color(0xFFFB7185), "pet", "animal_dog"),
        AnimalStyle("animal_bear", Color(0xFF78350F), Color(0xFFD6B28D), Color(0xFF451A03), Color(0xFFFB7185), "chomper", "animal_bear"),
        AnimalStyle("animal_dragon", Color(0xFFDC2626), Color(0xFFFACC15), Color(0xFF7F1D1D), Color(0xFFF97316), "dragon", "animal_dragon"),
        AnimalStyle("animal_cobra", Color(0xFF059669), Color(0xFFA7F3D0), Color(0xFF065F46), Color(0xFFEF4444), "cobra", "animal_snake"),
        AnimalStyle("animal_walrus", Color(0xFF92400E), Color(0xFFD6D3D1), Color(0xFF78350F), Color(0xFFF472B6), "chomper", "animal_hippo"),
        AnimalStyle("animal_penguin", Color(0xFF1E293B), Color(0xFFFFFFFF), Color(0xFFF97316), Color(0xFFF59E0B), "bird", "animal_bird"),
        AnimalStyle("animal_flamingo", Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFFDB2777), Color(0xFF18181B), "bird", "animal_bird"),
        AnimalStyle("animal_owl", Color(0xFF9A5B25), Color(0xFFFEF3C7), Color(0xFF78350F), Color(0xFFF59E0B), "bird", "animal_bird"),
        AnimalStyle("animal_fox", Color(0xFFEA580C), Color(0xFFFFFFFF), Color(0xFF9A3412), Color(0xFFFB7185), "pet", "animal_dog")
    ).associateBy { it.id }

    fun isAnimal(model: String): Boolean = model in ALL

    fun soundFor(model: String): String = ALL[model]?.soundProfile ?: "animal_hippo"

    /**
     * Exact tight local-space colliders for each animal matching its silhouette (body + snout/jaw platform).
     */
    fun buildLocalPolys(model: String, w: Float, h: Float): List<List<Vec2>> {
        val style = ALL[model] ?: return listOf(boxPoly(-w / 2f, -h / 2f, w, h))
        val l = -w / 2f
        val r = w / 2f
        val t = -h / 2f
        val b = h / 2f
        return when (style.shape) {
            "croc" -> listOf(
                boxPoly(l + 4f, t + h * 0.42f, w * 0.56f, h * 0.58f), // scaly back & body
                boxPoly(l + w * 0.46f, t + h * 0.56f, w * 0.52f, h * 0.34f), // open lower jaw landing deck!
                boxPoly(l + w * 0.42f, t + h * 0.14f, w * 0.40f, h * 0.22f)  // raised upper snout
            )
            "aquatic" -> listOf(
                boxPoly(l + 10f, t + h * 0.26f, w - 20f, h * 0.70f),
                listOf(Vec2(-12f, t + h * 0.28f), Vec2(0f, t), Vec2(16f, t + h * 0.28f)) // dorsal fin / spout crest
            )
            "dino", "dragon" -> listOf(
                boxPoly(l + 6f, t + h * 0.38f, w * 0.58f, h * 0.62f), // body & tail
                boxPoly(l + w * 0.36f, t + 4f, w * 0.58f, h * 0.34f), // head & jaw shelf
                boxPoly(l + w * 0.44f, t + h * 0.42f, w * 0.46f, h * 0.16f) // lower jaw lip
            )
            "bird" -> listOf(
                boxPoly(l + 10f, t + h * 0.28f, w * 0.64f, h * 0.72f), // torso
                boxPoly(l + w * 0.14f, t + 2f, w * 0.44f, h * 0.34f),  // head
                boxPoly(l + w * 0.54f, t + h * 0.18f, w * 0.42f, h * 0.20f) // open beak shelf!
            )
            "cobra" -> listOf(
                boxPoly(l + 6f, b - h * 0.32f, w - 12f, h * 0.32f), // coiled base
                boxPoly(-w * 0.28f, t + 8f, w * 0.56f, h * 0.66f),  // flared hood
                boxPoly(-w * 0.16f, t, w * 0.38f, h * 0.22f)        // crown head
            )
            else -> listOf( // chomper & pet
                boxPoly(l + 4f, t + h * 0.32f, w * 0.62f, h * 0.68f), // chunky back
                boxPoly(l + w * 0.36f, t + 6f, w * 0.58f, h * 0.42f), // head
                boxPoly(l + w * 0.42f, t + h * 0.52f, w * 0.52f, h * 0.24f) // lower jaw platform
            )
        }
    }
}

/**
 * Draws charming animated animals whose mouths smoothly open and close (and chomp wide on tap!).
 */
fun DrawScope.drawAnimalModel(
    model: String,
    cx: Float,
    topY: Float,
    w: Float,
    h: Float,
    t: Float,
    interactBoost: Float = 0f
): Boolean {
    val style = AnimalModels.ALL[model] ?: return false
    val l = cx - w / 2f
    val r = cx + w / 2f
    val bot = topY + h
    // Smooth periodic mouth opening (plus wide chomp when tapped/interacted!)
    val jawOpen = ((0.5f + 0.5f * sin(t * 2.5f + model.hashCode() * 0.17f)) * 0.75f + interactBoost * 0.55f).coerceIn(0f, 1.15f)
    val jawDeg = jawOpen * 26f

    when (style.shape) {
        "croc" -> {
            // Tail & chunky body
            drawRoundRect(style.bodyColor, Offset(l + 2f, topY + h * 0.44f), Size(w * 0.60f, h * 0.52f), CornerRadius(14f, 14f))
            drawRoundRect(style.bellyColor, Offset(l + 10f, topY + h * 0.74f), Size(w * 0.46f, h * 0.20f), CornerRadius(8f, 8f))
            // Back ridges
            for (k in 0..3) {
                val rx = l + 10f + k * (w * 0.12f)
                val sp = Path().apply {
                    moveTo(rx, topY + h * 0.44f)
                    lineTo(rx + 6f, topY + h * 0.32f)
                    lineTo(rx + 12f, topY + h * 0.44f)
                    close()
                }
                drawPath(sp, style.accentColor)
            }
            // Legs
            drawRoundRect(style.accentColor, Offset(l + 12f, bot - 14f), Size(14f, 14f), CornerRadius(5f, 5f))
            drawRoundRect(style.accentColor, Offset(l + w * 0.40f, bot - 14f), Size(14f, 14f), CornerRadius(5f, 5f))

            // Open pink mouth cavity & lower jaw landing deck
            val hinge = Offset(l + w * 0.50f, topY + h * 0.54f)
            drawRoundRect(style.mouthColor, Offset(hinge.x - 2f, hinge.y - 6f), Size(w * 0.44f, 18f), CornerRadius(6f, 6f))
            drawRoundRect(style.bodyColor, Offset(hinge.x - 4f, hinge.y + 4f), Size(w * 0.50f, h * 0.26f), CornerRadius(8f, 8f))
            // Lower teeth
            for (k in 0..2) {
                val tx = hinge.x + 8f + k * 12f
                drawCircle(Color.White, 3.2f, Offset(tx, hinge.y + 4f))
            }
            // Animated upper snout rotating open!
            rotate(-jawDeg - 6f, hinge) {
                drawRoundRect(style.bodyColor, Offset(hinge.x - 6f, hinge.y - 20f), Size(w * 0.48f, 20f), CornerRadius(9f, 9f))
                for (k in 0..2) {
                    val tx = hinge.x + 10f + k * 11f
                    drawCircle(Color.White, 3f, Offset(tx, hinge.y - 1f))
                }
                // Eye bump
                drawCircle(style.bodyColor, 9f, Offset(hinge.x + 4f, hinge.y - 20f))
                drawCircle(Color.White, 5.5f, Offset(hinge.x + 5f, hinge.y - 21f))
                drawCircle(Color(0xFF18181B), 2.8f, Offset(hinge.x + 7f, hinge.y - 21f))
            }
        }
        "aquatic" -> {
            // Whale / Shark body + tail fluke
            val tailWag = sin(t * 4f) * 4f
            val tail = Path().apply {
                moveTo(l + 14f, topY + h * 0.56f)
                lineTo(l - 8f, topY + h * 0.34f + tailWag)
                lineTo(l - 4f, topY + h * 0.78f + tailWag)
                close()
            }
            drawPath(tail, style.accentColor)
            // Dorsal fin (shark) or water spout (whale)
            if (model == "animal_shark") {
                val fin = Path().apply {
                    moveTo(cx - 12f, topY + h * 0.30f)
                    lineTo(cx + 2f, topY)
                    lineTo(cx + 16f, topY + h * 0.30f)
                    close()
                }
                drawPath(fin, style.accentColor)
            } else {
                // Whale joyful water spray!
                val spH = 14f + jawOpen * 12f
                drawLine(Color(0xFF7DD3FC), Offset(cx, topY + h * 0.28f), Offset(cx - 8f, topY + h * 0.28f - spH), 4f, cap = StrokeCap.Round)
                drawLine(Color(0xFF7DD3FC), Offset(cx, topY + h * 0.28f), Offset(cx + 8f, topY + h * 0.28f - spH), 4f, cap = StrokeCap.Round)
            }
            // Main body
            drawRoundRect(style.bodyColor, Offset(l + 8f, topY + h * 0.26f), Size(w - 16f, h * 0.70f), CornerRadius(24f, 24f))
            drawRoundRect(style.bellyColor, Offset(l + 16f, topY + h * 0.64f), Size(w - 28f, h * 0.28f), CornerRadius(14f, 14f))
            // Animated gaping mouth on right side!
            val hinge = Offset(cx + w * 0.14f, topY + h * 0.60f)
            val mouthH = 10f + jawOpen * 18f
            drawOval(style.mouthColor, Offset(hinge.x - 4f, hinge.y - mouthH / 2f), Size(w * 0.34f, mouthH))
            if (model == "animal_shark") {
                for (k in 0..3) {
                    val tx = hinge.x + 2f + k * 7f
                    drawCircle(Color.White, 2.6f, Offset(tx, hinge.y - mouthH * 0.36f))
                    drawCircle(Color.White, 2.6f, Offset(tx, hinge.y + mouthH * 0.36f))
                }
            }
            // Eye
            drawCircle(Color.White, 6.5f, Offset(cx + w * 0.18f, topY + h * 0.42f))
            drawCircle(Color(0xFF0F172A), 3.4f, Offset(cx + w * 0.20f, topY + h * 0.42f))
        }
        "dino", "dragon" -> {
            // Body & legs
            drawRoundRect(style.bodyColor, Offset(l + 6f, topY + h * 0.40f), Size(w * 0.56f, h * 0.54f), CornerRadius(16f, 16f))
            drawRoundRect(style.bellyColor, Offset(l + w * 0.24f, topY + h * 0.52f), Size(w * 0.30f, h * 0.38f), CornerRadius(10f, 10f))
            drawRoundRect(style.accentColor, Offset(l + 14f, bot - 16f), Size(15f, 16f), CornerRadius(5f, 5f))
            drawRoundRect(style.accentColor, Offset(l + w * 0.40f, bot - 16f), Size(15f, 16f), CornerRadius(5f, 5f))
            // Dragon wing!
            if (style.shape == "dragon") {
                val wing = Path().apply {
                    moveTo(l + 18f, topY + h * 0.46f)
                    lineTo(l - 12f, topY + h * 0.18f - jawOpen * 6f)
                    lineTo(l + 24f, topY + h * 0.28f)
                    close()
                }
                drawPath(wing, style.accentColor)
            }
            // Neck & animated chomping jaw!
            val hinge = Offset(l + w * 0.50f, topY + h * 0.34f)
            drawRoundRect(style.mouthColor, Offset(hinge.x, hinge.y - 6f), Size(w * 0.38f, 18f), CornerRadius(6f, 6f))
            // Lower jaw
            rotate(jawDeg * 0.55f, hinge) {
                drawRoundRect(style.bodyColor, Offset(hinge.x - 4f, hinge.y + 4f), Size(w * 0.44f, 14f), CornerRadius(6f, 6f))
            }
            // Dragon fire puff when mouth opens wide!
            if (style.shape == "dragon" && jawOpen > 0.45f) {
                drawCircle(Color(0xAAFB923C), 8f + jawOpen * 6f, Offset(r + 6f, hinge.y + 2f))
                drawCircle(Color(0xCCFACC15), 5f + jawOpen * 3f, Offset(r + 12f, hinge.y))
            }
            // Upper head
            rotate(-jawDeg * 0.7f, hinge) {
                drawRoundRect(style.bodyColor, Offset(hinge.x - 14f, hinge.y - 26f), Size(w * 0.56f, 28f), CornerRadius(11f, 11f))
                for (k in 0..2) {
                    drawCircle(Color.White, 3f, Offset(hinge.x + 8f + k * 10f, hinge.y + 1f))
                }
                drawCircle(Color.White, 6f, Offset(hinge.x + 4f, hinge.y - 14f))
                drawCircle(Color(0xFF0F172A), 3f, Offset(hinge.x + 6f, hinge.y - 14f))
            }
        }
        "bird" -> {
            // Plump bird body
            drawRoundRect(style.bodyColor, Offset(l + 8f, topY + h * 0.32f), Size(w * 0.64f, h * 0.62f), CornerRadius(22f, 22f))
            drawOval(style.bellyColor, Offset(l + 18f, topY + h * 0.46f), Size(w * 0.42f, h * 0.42f))
            // Feet
            drawLine(style.accentColor, Offset(l + w * 0.28f, bot - 8f), Offset(l + w * 0.28f, bot), 4f, cap = StrokeCap.Round)
            drawLine(style.accentColor, Offset(l + w * 0.52f, bot - 8f), Offset(l + w * 0.52f, bot), 4f, cap = StrokeCap.Round)
            // Head
            val hx = l + w * 0.44f
            val hy = topY + h * 0.22f
            drawCircle(style.bodyColor, w * 0.24f, Offset(hx, hy))
            // Animated opening beak!
            val beakPivot = Offset(hx + w * 0.14f, hy + 2f)
            rotate(-jawDeg * 0.65f, beakPivot) {
                val topBeak = Path().apply {
                    moveTo(beakPivot.x, beakPivot.y - 8f)
                    lineTo(beakPivot.x + w * 0.42f, beakPivot.y - 1f)
                    lineTo(beakPivot.x, beakPivot.y + 1f)
                    close()
                }
                drawPath(topBeak, style.accentColor)
            }
            rotate(jawDeg * 0.85f, beakPivot) {
                val botBeak = Path().apply {
                    moveTo(beakPivot.x, beakPivot.y)
                    lineTo(beakPivot.x + w * 0.38f, beakPivot.y + 4f)
                    lineTo(beakPivot.x, beakPivot.y + 12f)
                    close()
                }
                drawPath(botBeak, style.mouthColor)
            }
            // Eye
            drawCircle(Color.White, 6f, Offset(hx + 4f, hy - 4f))
            drawCircle(Color(0xFF0F172A), 3f, Offset(hx + 6f, hy - 4f))
        }
        "cobra" -> {
            // Coiled base
            drawOval(style.bodyColor, Offset(l + 4f, bot - h * 0.32f), Size(w - 8f, h * 0.32f))
            drawOval(style.accentColor, Offset(l + 12f, bot - h * 0.24f), Size(w - 24f, h * 0.18f))
            // Flared hood
            drawOval(style.bodyColor, Offset(cx - w * 0.32f, topY + 10f), Size(w * 0.64f, h * 0.66f))
            drawOval(style.bellyColor, Offset(cx - w * 0.18f, topY + 22f), Size(w * 0.36f, h * 0.50f))
            // Head + flickering tongue
            drawCircle(style.bodyColor, w * 0.22f, Offset(cx, topY + 18f))
            drawCircle(Color(0xFFFEF08A), 4.5f, Offset(cx - 7f, topY + 15f))
            drawCircle(Color(0xFFFEF08A), 4.5f, Offset(cx + 7f, topY + 15f))
            drawCircle(Color(0xFF0F172A), 2f, Offset(cx - 7f, topY + 15f))
            drawCircle(Color(0xFF0F172A), 2f, Offset(cx + 7f, topY + 15f))
            // Open mouth & forked tongue
            val mH = 4f + jawOpen * 9f
            drawOval(style.mouthColor, Offset(cx - 7f, topY + 22f), Size(14f, mH))
            if (jawOpen > 0.35f) {
                val ty = topY + 26f + mH
                drawLine(Color(0xFFEF4444), Offset(cx, topY + 26f), Offset(cx, ty + 8f), 2.5f)
                drawLine(Color(0xFFEF4444), Offset(cx, ty + 8f), Offset(cx - 4f, ty + 13f), 2f)
                drawLine(Color(0xFFEF4444), Offset(cx, ty + 8f), Offset(cx + 4f, ty + 13f), 2f)
            }
        }
        else -> {
            // Chomper (Hippo, Frog, Panda, Bear, Walrus) & Pet (Lion, Cat, Corgi, Fox)
            // Body
            drawRoundRect(style.bodyColor, Offset(l + 4f, topY + h * 0.34f), Size(w * 0.66f, h * 0.60f), CornerRadius(18f, 18f))
            drawRoundRect(style.bellyColor, Offset(l + 14f, topY + h * 0.56f), Size(w * 0.44f, h * 0.34f), CornerRadius(12f, 12f))
            // Feet
            drawRoundRect(style.accentColor, Offset(l + 10f, bot - 14f), Size(15f, 14f), CornerRadius(6f, 6f))
            drawRoundRect(style.accentColor, Offset(l + w * 0.44f, bot - 14f), Size(15f, 14f), CornerRadius(6f, 6f))

            val hx = l + w * 0.58f
            val hy = topY + h * 0.34f
            // Lion mane ring
            if (model == "animal_lion") {
                for (k in 0 until 10) {
                    val a = k * (PI.toFloat() * 2f / 10f)
                    drawCircle(style.accentColor, 11f, Offset(hx + cos(a) * 20f, hy + sin(a) * 20f))
                }
            }
            // Ears
            drawCircle(style.accentColor, 8.5f, Offset(hx - 14f, hy - 18f))
            drawCircle(style.accentColor, 8.5f, Offset(hx + 8f, hy - 18f))

            // Open mouth interior + animated jaw!
            val hinge = Offset(hx + 2f, hy + 10f)
            val openH = 10f + jawOpen * 18f
            drawOval(style.mouthColor, Offset(hinge.x - 4f, hinge.y - openH * 0.45f), Size(w * 0.38f, openH))
            // Lower jaw
            rotate(jawDeg * 0.6f, hinge) {
                drawRoundRect(style.bodyColor, Offset(hinge.x - 6f, hinge.y + 4f), Size(w * 0.40f, 14f), CornerRadius(7f, 7f))
                if (model == "animal_hippo") {
                    drawRect(Color.White, Offset(hinge.x + 12f, hinge.y - 1f), Size(5f, 6f))
                    drawRect(Color.White, Offset(hinge.x + 22f, hinge.y - 1f), Size(5f, 6f))
                }
            }
            // Upper head & snout
            rotate(-jawDeg * 0.55f, hinge) {
                drawRoundRect(style.bodyColor, Offset(hx - 20f, hy - 20f), Size(w * 0.52f, 30f), CornerRadius(14f, 14f))
                if (model == "animal_walrus") {
                    drawRoundRect(Color.White, Offset(hx + 10f, hy + 6f), Size(5f, 16f), CornerRadius(2f, 2f))
                    drawRoundRect(Color.White, Offset(hx + 19f, hy + 6f), Size(5f, 16f), CornerRadius(2f, 2f))
                }
                if (model == "animal_panda") {
                    drawCircle(Color(0xFF18181B), 7.5f, Offset(hx + 2f, hy - 7f))
                }
                drawCircle(Color.White, 5.5f, Offset(hx + 2f, hy - 7f))
                drawCircle(Color(0xFF0F172A), 2.8f, Offset(hx + 4f, hy - 7f))
                // Cute nose
                drawCircle(style.accentColor, 4.5f, Offset(hx + w * 0.25f, hy - 3f))
            }
        }
    }

    // Subtle cheerful sparkle ring on tap interaction!
    if (interactBoost > 0.05f) {
        drawCircle(
            color = Color(0xFFFACC15).copy(alpha = (interactBoost * 0.65f).coerceIn(0f, 0.7f)),
            radius = (w * 0.55f) * (1f + (1f - interactBoost) * 0.25f),
            center = Offset(cx, topY + h * 0.5f),
            style = Stroke(width = 3f)
        )
    }
    return true
}
