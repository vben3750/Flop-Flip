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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.example.game.PortalDef
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.game.drawCanvasLabel
import com.example.game.drawFoodNodes
import com.example.game.drawLevelBackground
import com.example.game.drawLevelVisual
import com.example.game.drawPanGraphic
import com.example.game.drawPolyFilled
import com.example.game.drawPortalPair
import com.example.game.levelBgGradientColors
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
import kotlin.random.Random

@Composable
fun GameCanvasView(
    uiState: GameUiState,
    physics: PhysicsEngine,
    drawTick: State<Long>,
    onPlayDown: (Float, Float) -> Unit,
    onPlayMove: (Float, Float) -> Unit,
    onPlayUp: () -> Unit,
    onPlayCancel: (Boolean) -> Unit,
    onCreatorDown: (Float, Float) -> Unit,
    onCreatorMove: (Float, Float) -> Unit,
    onCreatorUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestState by rememberUpdatedState(uiState)
    val latestPlayDown by rememberUpdatedState(onPlayDown)
    val latestPlayMove by rememberUpdatedState(onPlayMove)
    val latestPlayUp by rememberUpdatedState(onPlayUp)
    val latestPlayCancel by rememberUpdatedState(onPlayCancel)
    val latestCreatorDown by rememberUpdatedState(onCreatorDown)
    val latestCreatorMove by rememberUpdatedState(onCreatorMove)
    val latestCreatorUp by rememberUpdatedState(onCreatorUp)
    val panSkin = remember(uiState.save.equippedPan) { SkinsCatalog.panById(uiState.save.equippedPan) }
    val foodSkin = remember(uiState.save.equippedFood) { SkinsCatalog.foodById(uiState.save.equippedFood) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer()
            .testTag("game_canvas")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    val curScale = min(size.width / WORLD_W, size.height / WORLD_H).coerceAtLeast(0.01f)
                    val curOffX = (size.width - WORLD_W * curScale) / 2f
                    val curOffY = (size.height - WORLD_H * curScale) / 2f

                    val st = latestState
                    if (st.mode == GameMode.CREATOR) {
                        down.consume()
                        val wx = (down.position.x - curOffX) / curScale
                        val wy = (down.position.y - curOffY) / curScale
                        latestCreatorDown(wx, wy)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                change?.consume()
                                latestCreatorUp()
                                break
                            }
                            val mx = (change.position.x - curOffX) / curScale
                            val my = (change.position.y - curOffY) / curScale
                            latestCreatorMove(mx, my)
                            change.consume()
                        }
                    } else if (st.mode == GameMode.PLAYING && st.activeModal == com.example.viewmodel.ActiveModal.NONE) {
                        down.consume()
                        val wx = (down.position.x - curOffX) / curScale
                        val wy = (down.position.y - curOffY) / curScale
                        latestPlayDown(wx, wy)
                        var canceledBySecondFinger = false
                        while (true) {
                            val event = awaitPointerEvent()
                            // Multi-touch second-finger tap while charging immediately cancels charge!
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount >= 2 && physics.isCharging) {
                                event.changes.forEach { it.consume() }
                                latestPlayCancel(true)
                                canceledBySecondFinger = true
                                break
                            }
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                latestPlayCancel(false)
                                break
                            }
                            val mx = (change.position.x - curOffX) / curScale
                            val my = (change.position.y - curOffY) / curScale
                            change.consume()
                            if (!change.pressed) {
                                latestPlayMove(mx, my)
                                if (!canceledBySecondFinger) latestPlayUp()
                                break
                            }
                            latestPlayMove(mx, my)
                        }
                        if (canceledBySecondFinger) {
                            // Drain remaining fingers so lifting them doesn't start a stray flip
                            while (true) {
                                val ev = awaitPointerEvent()
                                ev.changes.forEach { it.consume() }
                                if (ev.changes.none { it.pressed }) break
                            }
                        }
                    }
                }
            }
    ) {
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
                for (cp in uiState.creatorPortals) {
                    drawPortalPair(PortalDef(cp.x1, cp.y1, cp.x2, cp.y2), physics.simTime)
                }
                for (s in uiState.creatorShapes) {
                    val col = when (s.type) {
                        "conveyor" -> Color(0xFFF59E0B)
                        "glass" -> Color(0x887DD3FC)
                        "bumper" -> Color(0xFFEC4899)
                        "trampoline" -> Color(0xFF10B981)
                        else -> when (s.mat) {
                            "ice" -> Color(0xFF7DD3FC)
                            "bouncy" -> Color(0xFFEC4899)
                            else -> Color(0xFF334155)
                        }
                    }
                    drawPolyFilled(s.poly, col)
                }
                uiState.creatorDrag?.let { drag ->
                    val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                    val guideColor = if (isDark) Color.White else Color(0xFF18181B)
                    when (uiState.creatorTool) {
                        CreatorTool.BLOCK, CreatorTool.CONVEYOR, CreatorTool.GLASS, CreatorTool.TRAMPOLINE -> {
                            drawRect(
                                color = guideColor,
                                topLeft = Offset(min(drag.x1, drag.x2), min(drag.y1, drag.y2)),
                                size = Size(abs(drag.x2 - drag.x1), abs(drag.y2 - drag.y1)),
                                style = Stroke(width = 2f, pathEffect = dash)
                            )
                        }
                        CreatorTool.BUMPER -> {
                            drawCircle(
                                color = Color(0xFFEC4899),
                                radius = 18f,
                                center = Offset(drag.x2, drag.y2),
                                style = Stroke(width = 2.5f, pathEffect = dash)
                            )
                        }
                        CreatorTool.PORTAL -> {
                            drawCircle(Color(0xFF22D3EE), 20f, Offset(drag.x1, drag.y1), style = Stroke(2.5f))
                            drawCircle(Color(0xFFA855F7), 20f, Offset(drag.x2, drag.y2), style = Stroke(2.5f))
                            drawLine(Color(0xFF22D3EE), Offset(drag.x1, drag.y1), Offset(drag.x2, drag.y2), 2f, pathEffect = dash)
                        }
                        CreatorTool.LINE -> {
                            drawLine(
                                color = guideColor,
                                start = Offset(drag.x1, drag.y1),
                                end = Offset(drag.x2, drag.y2),
                                strokeWidth = 2.5f,
                                pathEffect = dash
                            )
                        }
                        CreatorTool.ERASE -> {}
                    }
                }
                drawPanGraphic(panSkin, PAN_PIVOT_X, PAN_PIVOT_Y, -0.07f, 1f, false, 0f)
            } else {
                // Draw level art + special mechanics
                drawLevelVisual(
                    level = uiState.activeLevel,
                    t = physics.simTime,
                    creatorPhoto = uiState.creatorPhoto,
                    interactBoost = physics.interactBoost,
                    modelToggled = physics.modelToggled,
                    brokenColliders = physics.brokenColliders,
                    crackedColliders = physics.crackedColliders,
                    bumperFlashTimers = physics.bumperFlashTimers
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

                // Drag-to-Aim slingshot line + Aim trajectory preview dots
                if (uiState.mode == GameMode.PLAYING && physics.foodState == FoodState.ON_PAN && physics.isCharging) {
                    if (physics.isDragAimActive) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                        drawLine(
                            color = Color(0x88F59E0B),
                            start = Offset(physics.dragAnchorX, physics.dragAnchorY),
                            end = Offset(physics.dragCurX, physics.dragCurY),
                            strokeWidth = 2.5f,
                            pathEffect = dash
                        )
                        drawCircle(Color(0xAAF59E0B), 6f, Offset(physics.dragAnchorX, physics.dragAnchorY))
                        drawCircle(Color(0xFFEF4444), 5f, Offset(physics.dragCurX, physics.dragCurY))
                    }

                    if (opts.aimMode != "off" || physics.isDragAimActive) {
                        val (vxFrame, vyFrame) = physics.computeLaunchVelocity(
                            physics.chargePower,
                            if (physics.isDragAimActive) physics.aimAngleOffset else 0f,
                            opts,
                            panSkin
                        )
                        val vx0 = vxFrame * 60f
                        val vy0 = vyFrame * 60f
                        val gEff = 0.32f * 3600f * foodSkin.gravMul * uiState.activeLevel.gravityMul
                        val dotCount = if (opts.aimMode == "long" || physics.isDragAimActive) 10 else 6
                        val dotCol = if (isDark) Color(0xAEFACC15) else Color(0x6618181B)
                        for (d in 1..dotCount) {
                            val td = d * 0.068f
                            val px = PAN_PIVOT_X + 36f + vx0 * td
                            val py = PAN_PIVOT_Y - 12f + vy0 * td + 0.5f * gEff * td * td
                            if (py < FLOOR_Y) {
                                drawCircle(dotCol, max(1.5f, 3.6f - d * 0.22f), Offset(px, py))
                            }
                        }
                    }
                }

                // Pan (with live recoil kickback!) & Food (with live squash & stretch!)
                drawPanGraphic(
                    skin = panSkin,
                    x = PAN_PIVOT_X + physics.panRecoilX,
                    y = PAN_PIVOT_Y + physics.panRecoilY,
                    angleRad = physics.panAngle,
                    scale = 1f,
                    isCharging = physics.isCharging,
                    chargePower = physics.chargePower
                )
                drawFoodNodes(foodSkin, physics.nodes, squash = physics.foodSquash)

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

                // Floating Pop Labels (interactions, trick shots, warp, shatter, cancel)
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
