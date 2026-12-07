package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.CreatorTool
import com.example.data.FoodState
import com.example.data.GameMode
import com.example.data.SkinsCatalog
import com.example.game.FLOOR_Y
import com.example.game.PAN_PIVOT_X
import com.example.game.PAN_PIVOT_Y
import com.example.game.PhysicsEngine
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.game.drawCanvasLabel
import com.example.game.drawFoodNodes
import com.example.game.drawLevelBackground
import com.example.game.drawLevelVisual
import com.example.game.drawPanGraphic
import com.example.game.drawPolyFilled
import com.example.game.levelBgGradientColors
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.ThemeBlueprintBg
import com.example.ui.theme.ThemeCleanBg
import com.example.ui.theme.ThemeMintBg
import com.example.ui.theme.ThemeNightBg
import com.example.ui.theme.ThemeSkyBg
import com.example.ui.theme.ThemeWarmBg
import com.example.viewmodel.GameUiState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

@Composable
fun GameCanvasView(
    uiState: GameUiState,
    physics: PhysicsEngine,
    drawTick: State<Long>,
    onPlayDown: (Float, Float) -> Unit,
    onPlayUp: () -> Unit,
    onPlayCancel: () -> Unit,
    onCreatorDown: (Float, Float) -> Unit,
    onCreatorMove: (Float, Float) -> Unit,
    onCreatorUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestState by rememberUpdatedState(uiState)
    val panSkin = remember(uiState.save.equippedPan) { SkinsCatalog.panById(uiState.save.equippedPan) }
    val foodSkin = remember(uiState.save.equippedFood) { SkinsCatalog.foodById(uiState.save.equippedFood) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer()
            .testTag("game_canvas")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val curScale = min(size.width / WORLD_W, size.height / WORLD_H).coerceAtLeast(0.01f)
                    val curOffX = (size.width - WORLD_W * curScale) / 2f
                    val curOffY = (size.height - WORLD_H * curScale) / 2f

                    val st = latestState
                    if (st.mode == GameMode.CREATOR) {
                        val wx = (down.position.x - curOffX) / curScale
                        val wy = (down.position.y - curOffY) / curScale
                        onCreatorDown(wx, wy)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                onCreatorUp()
                                break
                            }
                            val mx = (change.position.x - curOffX) / curScale
                            val my = (change.position.y - curOffY) / curScale
                            onCreatorMove(mx, my)
                            change.consume()
                        }
                    } else if (st.mode == GameMode.PLAYING) {
                        val wx = (down.position.x - curOffX) / curScale
                        val wy = (down.position.y - curOffY) / curScale
                        onPlayDown(wx, wy)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                onPlayCancel()
                                break
                            }
                            if (!change.pressed) {
                                onPlayUp()
                                break
                            }
                        }
                    }
                }
            }
    ) {
        // Read drawTick ONLY inside DrawScope so Compose skips composition & layout every frame!
        @Suppress("UNUSED_VARIABLE")
        val tick = drawTick.value

        val opts = uiState.save.opts
        val theme = opts.theme
        val (outerTop, outerBot, isDark) = if (uiState.mode == GameMode.CREATOR) {
            val bgColor = when (theme) {
                "warm" -> ThemeWarmBg
                "mint" -> ThemeMintBg
                "sky" -> ThemeSkyBg
                "blueprint" -> ThemeBlueprintBg
                "night" -> ThemeNightBg
                else -> ThemeCleanBg
            }
            Triple(bgColor, bgColor, theme == "night" || theme == "blueprint")
        } else {
            levelBgGradientColors(uiState.activeLevel, theme)
        }
        drawRect(Brush.verticalGradient(listOf(outerTop, outerBot)))

        val viewScale = min(size.width / WORLD_W, size.height / WORLD_H)
        val viewOffsetX = (size.width - WORLD_W * viewScale) / 2f
        val viewOffsetY = (size.height - WORLD_H * viewScale) / 2f

        val shakeX = if (physics.shakeTimer > 0f) (Random.nextFloat() - 0.5f) * physics.shakeMag * 2f else 0f
        val shakeY = if (physics.shakeTimer > 0f) (Random.nextFloat() - 0.5f) * physics.shakeMag * 2f else 0f

        withTransform({
            translate(viewOffsetX + shakeX, viewOffsetY + shakeY)
            scale(viewScale, viewScale, Offset.Zero)
        }) {
            if (uiState.mode != GameMode.CREATOR) {
                drawLevelBackground(uiState.activeLevel, physics.simTime, theme)
            }
            // Subtle backdrop grid when user picks mint/blueprint/night
            if (theme == "mint" || theme == "blueprint") {
                val gridCol = if (theme == "blueprint") Color(0x2993C5FD) else Color(0x1F10B981)
                var gx = 30f
                while (gx < WORLD_W) {
                    drawLine(gridCol, Offset(gx, 80f), Offset(gx, FLOOR_Y), 1f)
                    gx += 30f
                }
                var gy = 110f
                while (gy < FLOOR_Y) {
                    drawLine(gridCol, Offset(20f, gy), Offset(WORLD_W - 20f, gy), 1f)
                    gy += 30f
                }
            } else if (theme == "night") {
                var gy = 140f
                while (gy < FLOOR_Y) {
                    drawLine(Color(0x0FFFFFFF), Offset(20f, gy), Offset(WORLD_W - 20f, gy), 1f)
                    gy += 45f
                }
            }

            // Floor line
            drawLine(
                color = when {
                    opts.highContrast && isDark -> Color.White
                    opts.highContrast -> Color(0xFF18181B)
                    isDark -> Color(0x38FFFFFF)
                    else -> Color(0xFFE4E4E7)
                },
                start = Offset(20f, FLOOR_Y),
                end = Offset(WORLD_W - 20f, FLOOR_Y),
                strokeWidth = if (opts.highContrast) 3.5f else 2f
            )

            // Wind streaks
            if (physics.windParticles.isNotEmpty()) {
                for (wp in physics.windParticles) {
                    drawLine(
                        color = Color(0x5938BDF8),
                        start = Offset(wp.x, wp.y),
                        end = Offset(wp.x + wp.len, wp.y),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
            }

            if (uiState.mode == GameMode.CREATOR) {
                uiState.creatorPhoto?.let { photo ->
                    drawImage(
                        image = photo,
                        dstOffset = IntOffset(0, 80),
                        dstSize = IntSize(WORLD_W.toInt(), (FLOOR_Y - 80f).toInt()),
                        alpha = 0.42f
                    )
                }
                for (s in uiState.creatorShapes) {
                    val col = when (s.mat) {
                        "ice" -> Color(0xFF7DD3FC)
                        "bouncy" -> Color(0xFFEC4899)
                        else -> Color(0xFF334155)
                    }
                    drawPolyFilled(s.poly, col)
                }
                uiState.creatorDrag?.let { drag ->
                    val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                    val guideColor = if (isDark) Color.White else Color(0xFF18181B)
                    if (uiState.creatorTool == CreatorTool.BLOCK) {
                        drawRect(
                            color = guideColor,
                            topLeft = Offset(min(drag.x1, drag.x2), min(drag.y1, drag.y2)),
                            size = Size(abs(drag.x2 - drag.x1), abs(drag.y2 - drag.y1)),
                            style = Stroke(width = 2f, pathEffect = dash)
                        )
                    } else if (uiState.creatorTool == CreatorTool.LINE) {
                        drawLine(
                            color = guideColor,
                            start = Offset(drag.x1, drag.y1),
                            end = Offset(drag.x2, drag.y2),
                            strokeWidth = 2.5f,
                            pathEffect = dash
                        )
                    }
                }
                drawPanGraphic(panSkin, PAN_PIVOT_X, PAN_PIVOT_Y, -0.07f, 1f, false, 0f)
            } else {
                // Draw level art
                drawLevelVisual(
                    level = uiState.activeLevel,
                    t = physics.simTime,
                    creatorPhoto = uiState.creatorPhoto,
                    interactBoost = physics.interactBoost,
                    modelToggled = physics.modelToggled
                )

                // Fading splat marks
                for (sm in physics.splatMarks) {
                    val alpha = min(0.65f, (sm.life / sm.maxLife) * 0.7f).coerceAtLeast(0f)
                    drawOval(
                        color = sm.color.copy(alpha = alpha),
                        topLeft = Offset(sm.x - sm.r, sm.y - sm.r * 0.48f),
                        size = Size(sm.r * 2f, sm.r * 0.96f)
                    )
                }

                // Flight trail
                for (tr in physics.flightTrail) {
                    val alpha = (tr.life * 1.6f).coerceIn(0f, 1f)
                    drawCircle(
                        color = tr.color.copy(alpha = alpha),
                        radius = 2.2f + tr.life * 4f,
                        center = Offset(tr.x, tr.y)
                    )
                }

                // Aim trajectory dots
                if (uiState.mode == GameMode.PLAYING && physics.foodState == FoodState.ON_PAN && physics.isCharging && opts.aimMode != "off") {
                    val eased = physics.chargePower.coerceIn(0f, 1f).pow(1.2f) * opts.powerScale
                    val vx0 = (1.95f + eased * 4.75f) * 60f
                    val vy0 = -(5.95f + eased * 9.35f) * 60f
                    val gEff = 0.32f * 3600f * foodSkin.gravMul * uiState.activeLevel.gravityMul
                    val dotCount = if (opts.aimMode == "long") 9 else 5
                    val dotCol = if (isDark) Color(0x9EFACC15) else Color(0x4D18181B)
                    for (d in 1..dotCount) {
                        val td = d * 0.075f
                        val px = PAN_PIVOT_X + 36f + vx0 * td
                        val py = PAN_PIVOT_Y - 12f + vy0 * td + 0.5f * gEff * td * td
                        if (py < FLOOR_Y) {
                            drawCircle(dotCol, max(1.4f, 3.4f - d * 0.22f), Offset(px, py))
                        }
                    }
                }

                // Pan & Food
                drawPanGraphic(
                    skin = panSkin,
                    x = PAN_PIVOT_X,
                    y = PAN_PIVOT_Y,
                    angleRad = physics.panAngle,
                    scale = 1f,
                    isCharging = physics.isCharging,
                    chargePower = physics.chargePower
                )
                drawFoodNodes(foodSkin, physics.nodes)

                // Splash particles
                for (sp in physics.splashParticles) {
                    val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
                    if (sp.shape == "rect") {
                        drawRect(
                            color = sp.color.copy(alpha = alpha),
                            topLeft = Offset(sp.x - sp.r / 2f, sp.y - sp.r / 2f),
                            size = Size(sp.r, sp.r)
                        )
                    } else {
                        drawCircle(
                            color = sp.color.copy(alpha = alpha),
                            radius = sp.r,
                            center = Offset(sp.x, sp.y)
                        )
                    }
                }

                // Win confetti
                for (c in physics.confetti) {
                    val alpha = c.life.coerceIn(0f, 1f)
                    withTransform({
                        translate(c.x, c.y)
                        rotate(c.rot * 180f / PI.toFloat(), Offset.Zero)
                    }) {
                        drawRect(
                            color = c.color.copy(alpha = alpha),
                            topLeft = Offset(-c.size / 2f, -c.size * 0.325f),
                            size = Size(c.size, c.size * 0.65f)
                        )
                    }
                }

                // Interactive / Easter Egg Floating Pop Labels
                for (fp in physics.floatingPops) {
                    val alpha = (fp.life / fp.maxLife).coerceIn(0f, 1f)
                    drawCanvasLabel(
                        text = fp.text,
                        x = fp.x - fp.text.length * 4f,
                        y = fp.y,
                        color = Color.Black.copy(alpha = alpha * 0.45f),
                        textSizePx = 15f
                    )
                    drawCanvasLabel(
                        text = fp.text,
                        x = fp.x - fp.text.length * 4f - 1f,
                        y = fp.y - 1f,
                        color = fp.color.copy(alpha = alpha),
                        textSizePx = 15f
                    )
                }
            }
        }
    }
}
