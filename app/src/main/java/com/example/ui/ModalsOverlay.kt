package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AchievementsCatalog
import com.example.data.PlaySource
import com.example.data.SkinsCatalog
import com.example.game.LevelsCatalog
import com.example.game.Vec2
import com.example.game.drawFoodGraphic
import com.example.game.drawPanGraphic
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentEmeraldBorder
import com.example.ui.theme.AccentEmeraldContainer
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceSubtle
import com.example.viewmodel.ActiveModal
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun ModalsOverlay(
    uiState: GameUiState,
    viewModel: GameViewModel
) {
    if (uiState.activeModal == ActiveModal.NONE) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x5218181B))
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(enabled = uiState.activeModal != ActiveModal.WIN && !uiState.wheel.spinning) {
                viewModel.closeModals()
            }
            .padding(horizontal = 14.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        when (uiState.activeModal) {
            ActiveModal.WIN -> WinModalCard(uiState, viewModel)
            ActiveModal.WHEEL -> WheelModalCard(uiState, viewModel)
            ActiveModal.LEVELS -> LevelsModalCard(uiState, viewModel)
            ActiveModal.SKINS -> SkinsModalCard(uiState, viewModel)
            ActiveModal.ACHIEVEMENTS -> AchievementsModalCard(uiState, viewModel)
            ActiveModal.OPTIONS -> OptionsModalCard(uiState, viewModel)
            ActiveModal.NONE -> Unit
        }
    }
}

@Composable
private fun ModalHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    extraAction: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = InkPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            extraAction?.invoke()
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceSubtle)
                    .testTag("close_modal_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_modal), tint = InkPrimary)
            }
        }
    }
    HorizontalDivider(color = SurfaceSubtle)
}

@Composable
private fun WinModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    val totalBoxes = uiState.save.totalBoxes
    val nextLabel = when (uiState.playSource) {
        PlaySource.CAMPAIGN -> if (uiState.currentLevelIdx >= LevelsCatalog.LEVELS.lastIndex) {
            "Play Again (Level 1)"
        } else {
            "Next: ${LevelsCatalog.LEVELS[uiState.currentLevelIdx + 1].name}"
        }
        else -> "Back to Campaign"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.level_clear),
                style = MaterialTheme.typography.labelSmall,
                color = AccentEmerald,
                letterSpacing = 1.6.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = uiState.activeLevel.name,
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Landed in ${uiState.levelFlips} ${if (uiState.levelFlips == 1) "flip" else "flips"}",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
            Spacer(Modifier.height(16.dp))

            if (uiState.earnedBoxOnWin || totalBoxes > 0) {
                GradientActionButton(
                    text = "Claim Drop Box! ($totalBoxes)",
                    onClick = { viewModel.openDropBoxModal() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("win_claim_box_button")
                )
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = { viewModel.nextLevelFromWin() },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("win_next_level_button")
            ) {
                Text(nextLabel, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionButton(
                    text = stringResource(R.string.btn_replay),
                    onClick = { viewModel.replayFromWin() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("win_replay_button")
                )
                SecondaryActionButton(
                    text = stringResource(R.string.btn_levels),
                    onClick = { viewModel.openModal(ActiveModal.LEVELS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("win_levels_button")
                )
            }
            Spacer(Modifier.height(8.dp))
            SecondaryActionButton(
                text = stringResource(R.string.btn_main_menu),
                onClick = { viewModel.returnToMainMenu() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("win_menu_button")
            )
        }
    }
}

@Composable
private fun WheelModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    val wheel = uiState.wheel
    val remaining = if (wheel.type == "food") uiState.save.foodBoxes else uiState.save.panBoxes

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (wheel.type == "food") "FOOD DROP BOX" else "PAN DROP BOX",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentOrange,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "$remaining remaining — Spin to unlock!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
                IconButton(
                    onClick = { if (!wheel.spinning) viewModel.closeModals() },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceSubtle)
                        .testTag("wheel_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_modal), tint = InkPrimary)
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier.size(248.dp),
                contentAlignment = Alignment.Center
            ) {
                val wedgeCols = listOf(
                    Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6),
                    Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF14B8A6), Color(0xFFF97316)
                )
                val wheelAngleState = viewModel.wheelAngleState
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = (minOf(cx, cy) - 10f)
                    val n = wheel.itemNames.size.coerceAtLeast(1)
                    val sweepDeg = 360f / n
                    val angleRad = wheelAngleState.floatValue

                    withTransform({
                        translate(cx, cy)
                        rotate(angleRad * 180f / PI.toFloat(), Offset.Zero)
                    }) {
                        for (i in 0 until n) {
                            val startDeg = i * sweepDeg
                            drawArc(
                                color = wedgeCols[i % wedgeCols.size],
                                startAngle = startDeg,
                                sweepAngle = sweepDeg,
                                useCenter = true,
                                topLeft = Offset(-r, -r),
                                size = Size(r * 2f, r * 2f)
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = startDeg,
                                sweepAngle = sweepDeg,
                                useCenter = true,
                                topLeft = Offset(-r, -r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(width = 3.5f)
                            )

                            rotate(startDeg + sweepDeg / 2f, Offset.Zero) {
                                val rawName = wheel.itemNames.getOrElse(i) { "" }
                                val label = if (rawName.length > 13) rawName.take(12) + "…" else rawName
                                drawIntoCanvas { c ->
                                    val paint = Paint().apply {
                                        isAntiAlias = true
                                        color = Color.White.toArgb()
                                        textSize = r * 0.105f
                                        textAlign = Paint.Align.RIGHT
                                        typeface = Typeface.DEFAULT_BOLD
                                    }
                                    c.nativeCanvas.drawText(label, r - 16f, paint.textSize * 0.35f, paint)
                                }
                            }
                        }
                        drawCircle(InkPrimary, 20f, Offset.Zero)
                        drawCircle(Color.White, 8f, Offset.Zero)
                    }

                    // Pointer triangle at top center
                    val pointer = Path().apply {
                        moveTo(cx - 12f, 0f)
                        lineTo(cx + 12f, 0f)
                        lineTo(cx, 22f)
                        close()
                    }
                    drawPath(pointer, InkPrimary)
                }
            }

            Spacer(Modifier.height(14.dp))

            if (wheel.wonName != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AccentEmeraldContainer,
                    border = BorderStroke(1.dp, AccentEmeraldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("UNLOCKED!", style = MaterialTheme.typography.labelSmall, color = Color(0xFF059669))
                        Spacer(Modifier.height(2.dp))
                        Text(wheel.wonName, style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.equipWheelRewardAndContinue() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("wheel_equip_button")
                        ) {
                            Text(stringResource(R.string.btn_equip_now), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                GradientActionButton(
                    text = stringResource(R.string.btn_spin_wheel),
                    enabled = !wheel.spinning,
                    onClick = { viewModel.spinWheel() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wheel_spin_button")
                )
            }
        }
    }
}

@Composable
private fun LevelsModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    var page by remember { mutableIntStateOf(uiState.currentLevelIdx / 20) }
    val totalPages = (LevelsCatalog.LEVELS.size + 19) / 20
    val startIdx = page * 20
    val endIdx = minOf(LevelsCatalog.LEVELS.size, startIdx + 20)
    val pageIndices = (startIdx until endIdx).toList()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp)
            .fillMaxHeight(0.88f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val tierLabel = when (page) {
                0 -> "Tier 1 • Warmup"
                1 -> "Tier 2 • Precision"
                2 -> "Tier 3 • Narrow & Elevated"
                3 -> "Tier 4 • Glass & Motion"
                4 -> "Tier 5 • Wind & Gravity"
                5 -> "Tier 6 • Multi-Hazard"
                6 -> "Tier 7 • Expert Landmarks"
                7 -> "Tier 8 • Master Trials"
                8 -> "Tier 9 • Cosmic Gauntlet"
                else -> "Tier 10 • Virtually Impossible"
            }
            ModalHeader(
                title = "200 Levels",
                subtitle = "${uiState.save.completedCount} / ${LevelsCatalog.LEVELS.size} Cleared • $tierLabel",
                onClose = { viewModel.closeModals() },
                extraAction = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (uiState.save.unlockAll) InkPrimary else SurfaceSubtle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleUnlockAll() }
                            .testTag("unlock_all_button")
                    ) {
                        Text(
                            text = if (uiState.save.unlockAll) "All Unlocked" else "Unlock All",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.save.unlockAll) Color.White else InkSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (p in 0 until totalPages) {
                    val active = page == p
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (active) InkPrimary else SurfaceSubtle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { page = p }
                            .testTag("level_page_tab_$p")
                    ) {
                        Text(
                            text = "${p * 20 + 1}-${minOf(LevelsCatalog.LEVELS.size, (p + 1) * 20)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else InkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(pageIndices, key = { it }) { idx ->
                    val lvl = LevelsCatalog.LEVELS[idx]
                    val unlocked = uiState.save.unlockAll || idx <= uiState.save.highestUnlocked
                    val isCleared = uiState.save.cleared[idx] == true
                    val isCurrent = idx == uiState.currentLevelIdx
                    val best = uiState.save.levelBestFlips[idx]

                    val bg = when {
                        !unlocked -> SurfaceSubtle.copy(alpha = 0.7f)
                        isCleared -> Color(0xFFF0FDF4)
                        isCurrent -> Color(0xFFFAFAFA)
                        else -> Color.White
                    }
                    val borderCol = when {
                        !unlocked -> SurfaceSubtle
                        isCurrent -> InkPrimary
                        isCleared -> AccentEmeraldBorder
                        else -> BorderLight
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.dp, borderCol),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = unlocked) { viewModel.enterCampaignLevel(idx) }
                            .testTag("level_tile_${idx + 1}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    if (isCleared) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(13.dp))
                                    } else if (!unlocked) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = InkMuted, modifier = Modifier.size(12.dp))
                                    }
                                }
                                Surface(shape = CircleShape, color = SurfaceSubtle) {
                                    Text(
                                        lvl.cat,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = InkSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = lvl.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (unlocked) InkPrimary else InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    best != null -> "Best: $best ${if (best == 1) "flip" else "flips"}"
                                    unlocked -> "Ready"
                                    else -> "Locked"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinsModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    var showFoods by remember { mutableStateOf(true) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp)
            .fillMaxHeight(0.88f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ModalHeader(
                title = "Wardrobe",
                subtitle = "${uiState.save.unlockedFood.size}/50 Foods • ${uiState.save.unlockedPan.size}/50 Pans",
                onClose = { viewModel.closeModals() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabChip("Foods (50)", showFoods, { showFoods = true }, Modifier.weight(1f).testTag("tab_foods"))
                TabChip("Pans (50)", !showFoods, { showFoods = false }, Modifier.weight(1f).testTag("tab_pans"))
            }

            if (showFoods) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(SkinsCatalog.FOOD_SKINS, key = { it.id }) { food ->
                        val unlocked = food.id in uiState.save.unlockedFood
                        val equipped = uiState.save.equippedFood == food.id
                        SkinRowCard(
                            name = food.name,
                            subtitle = if (unlocked) "${food.tag} • Grip ${(food.grip * 100).toInt()}%" else food.req,
                            unlocked = unlocked,
                            equipped = equipped,
                            onEquip = { viewModel.equipFood(food.id) },
                            thumbnail = {
                                Canvas(
                                    modifier = Modifier
                                        .size(56.dp, 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                ) {
                                    val sx = size.width / 88f
                                    val sy = size.height / 68f
                                    val pts = (0 until 6).map { k ->
                                        Vec2(18f + k * 10.4f, 36f - sin(k / 5f * PI.toFloat()) * 5f)
                                    }
                                    withTransform({ scale(sx, sy, Offset.Zero) }) {
                                        drawFoodGraphic(food, pts)
                                    }
                                }
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(SkinsCatalog.PAN_SKINS, key = { it.id }) { pan ->
                        val unlocked = pan.id in uiState.save.unlockedPan
                        val equipped = uiState.save.equippedPan == pan.id
                        SkinRowCard(
                            name = pan.name,
                            subtitle = if (unlocked) "Unlocked" else pan.req,
                            unlocked = unlocked,
                            equipped = equipped,
                            onEquip = { viewModel.equipPan(pan.id) },
                            thumbnail = {
                                Canvas(
                                    modifier = Modifier
                                        .size(56.dp, 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                ) {
                                    val sx = size.width / 88f
                                    val sy = size.height / 68f
                                    withTransform({ scale(sx, sy, Offset.Zero) }) {
                                        drawPanGraphic(pan, 36f, 36f, -0.06f, 0.52f, false, 0f)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinRowCard(
    name: String,
    subtitle: String,
    unlocked: Boolean,
    equipped: Boolean,
    onEquip: () -> Unit,
    thumbnail: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (equipped) Color(0xFFFAFAFA) else Color.White,
        border = BorderStroke(1.dp, if (equipped) InkPrimary else BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            thumbnail()
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.labelLarge, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    equipped -> AccentEmerald
                    unlocked -> InkPrimary
                    else -> SurfaceSubtle
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = unlocked && !equipped) { onEquip() }
            ) {
                Text(
                    text = when {
                        equipped -> "Equipped"
                        unlocked -> "Equip"
                        else -> "Locked"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (equipped || unlocked) Color.White else InkMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AchievementsModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp)
            .fillMaxHeight(0.88f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ModalHeader(
                title = "Achievements",
                subtitle = "${uiState.save.unlockedAchievements.size} / ${AchievementsCatalog.ACHIEVEMENTS.size} Unlocked (12 Secret)",
                onClose = { viewModel.closeModals() }
            )
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(AchievementsCatalog.ACHIEVEMENTS, key = { it.id }) { ach ->
                    val unlocked = ach.id in uiState.save.unlockedAchievements
                    val prog = ach.getProgress(uiState.save)
                    val pct = (prog.cur.toFloat() / prog.max.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val hiddenSecret = ach.secret && !unlocked

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            unlocked -> AccentEmeraldContainer
                            hiddenSecret -> Color(0xFFFAFAFA)
                            else -> Color.White
                        },
                        border = BorderStroke(1.dp, if (unlocked) AccentEmeraldBorder else BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(
                                            imageVector = when {
                                                unlocked -> Icons.Default.Check
                                                hiddenSecret -> Icons.Default.Lock
                                                else -> Icons.Default.EmojiEvents
                                            },
                                            contentDescription = null,
                                            tint = if (unlocked) AccentEmerald else if (hiddenSecret) InkMuted else AccentAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (hiddenSecret) "??? — Secret Achievement" else ach.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkPrimary
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (hiddenSecret) ach.hint else ach.desc,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (unlocked) Color(0xFFD1FAE5) else SurfaceSubtle
                                ) {
                                    Text(
                                        text = if (hiddenSecret) "???" else ach.rewardName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = if (unlocked) Color(0xFF047857) else InkSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (!hiddenSecret) {
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceSubtle)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(pct)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(if (unlocked) AccentEmerald else InkPrimary)
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "${prog.cur} / ${prog.max}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = InkMuted,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionsModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    var tab by remember { mutableIntStateOf(0) } // 0 Visuals, 1 Gameplay, 2 Access & Data
    var confirmDeleteDialog by remember { mutableStateOf(false) }
    val opts = uiState.save.opts

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text("Delete Account & App Data?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This permanently erases all local progress, cleared levels, unlocked foods and pans, achievements, custom levels, and preferences from this device. Flop & Flip does not require an online account, so deleting local data removes all stored user data immediately."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeleteDialog = false
                        viewModel.deleteAllUserData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_data_button")
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmDeleteDialog = false },
                    modifier = Modifier.testTag("cancel_delete_data_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .fillMaxHeight(0.80f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ModalHeader(
                title = "Options & Privacy",
                subtitle = "Home sky, gameplay feel, accessibility & data",
                onClose = { viewModel.closeModals() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TabChip("Visuals", tab == 0, { tab = 0 }, Modifier.weight(1f).testTag("opt_tab_visuals"))
                TabChip("Gameplay", tab == 1, { tab = 1 }, Modifier.weight(1f).testTag("opt_tab_gameplay"))
                TabChip("Access & Data", tab == 2, { tab = 2 }, Modifier.weight(1f).testTag("opt_tab_access"))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tab) {
                    0 -> {
                        OptionSection("Home Screen Sky (Time of Day)") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "auto" to "Auto (Live Clock)",
                                    "day" to "Sunny Day",
                                    "sunset" to "Golden Sunset",
                                    "night" to "Starry Night"
                                ).forEach { (key, label) ->
                                    OptionChip(label, opts.homeTimeMode == key) {
                                        viewModel.updateOptions { it.copy(homeTimeMode = key) }
                                    }
                                }
                            }
                        }
                        OptionSection("Home Backdrop Scene") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "kitchen" to "Rolling Hills",
                                    "rooftop" to "City Rooftop",
                                    "cafe" to "Bistro Cafe",
                                    "arcade" to "Neon Grid",
                                    "starlight" to "Aurora Glow"
                                ).forEach { (key, label) ->
                                    OptionChip(label, opts.homeScene == key) {
                                        viewModel.updateOptions { it.copy(homeScene = key) }
                                    }
                                }
                                OptionChip("Ambient Glow: ${if (opts.homeFloating) "ON" else "OFF"}", opts.homeFloating) {
                                    viewModel.updateOptions { it.copy(homeFloating = !it.homeFloating) }
                                }
                            }
                        }
                        OptionSection("Level Backdrop Style") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "clean" to "Level-Matched",
                                    "mint" to "Mint Grid",
                                    "blueprint" to "Blueprint",
                                    "night" to "Night Override"
                                ).forEach { (key, label) ->
                                    OptionChip(label, opts.theme == key) {
                                        viewModel.updateOptions { it.copy(theme = key) }
                                    }
                                }
                            }
                        }
                        OptionSection("Effects & Splashes") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val pLabel = when (opts.particles) {
                                    "high" -> "Splashes: High"
                                    "normal" -> "Splashes: Normal"
                                    else -> "Splashes: Off"
                                }
                                OptionChip(pLabel, opts.particles != "off") {
                                    val order = listOf("high", "normal", "off")
                                    val next = order[(order.indexOf(opts.particles) + 1) % order.size]
                                    viewModel.updateOptions { it.copy(particles = next) }
                                }
                                OptionChip("Screen Shake: ${if (opts.shake) "ON" else "OFF"}", opts.shake) {
                                    viewModel.updateOptions { it.copy(shake = !it.shake) }
                                }
                                OptionChip("Flight Trail: ${if (opts.trail) "ON" else "OFF"}", opts.trail) {
                                    viewModel.updateOptions { it.copy(trail = !it.trail) }
                                }
                            }
                        }
                    }
                    1 -> {
                        OptionSection("Throw Power Scale") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0.88f to "Soft (88%)", 1.0f to "Normal (100%)", 1.14f to "Strong (114%)").forEach { (v, label) ->
                                    OptionChip(label, abs(opts.powerScale - v) < 0.02f) {
                                        viewModel.updateOptions { it.copy(powerScale = v) }
                                    }
                                }
                            }
                        }
                        OptionSection("Charge Speed") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0.78f to "Slow", 1.0f to "Normal", 1.32f to "Fast").forEach { (v, label) ->
                                    OptionChip(label, abs(opts.chargeSpeed - v) < 0.02f) {
                                        viewModel.updateOptions { it.copy(chargeSpeed = v) }
                                    }
                                }
                            }
                        }
                        OptionSection("Aim Trajectory Dots") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("off" to "Off", "short" to "Short (5)", "long" to "Long (9)").forEach { (v, label) ->
                                    OptionChip(label, opts.aimMode == v) {
                                        viewModel.updateOptions { it.copy(aimMode = v) }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        OptionSection("Accessibility") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OptionChip("High Contrast: ${if (opts.highContrast) "ON" else "OFF"}", opts.highContrast) {
                                    viewModel.updateOptions { it.copy(highContrast = !it.highContrast) }
                                }
                                OptionChip("Large Text: ${if (opts.largeHud) "ON" else "OFF"}", opts.largeHud) {
                                    viewModel.updateOptions { it.copy(largeHud = !it.largeHud) }
                                }
                                OptionChip("Slow-Mo (75%): ${if (opts.slowMo) "ON" else "OFF"}", opts.slowMo) {
                                    viewModel.updateOptions { it.copy(slowMo = !it.slowMo) }
                                }
                            }
                        }
                        OptionSection("Audio & Navigation") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val sndOn = !uiState.save.muted
                                OptionChip("Sound: ${if (sndOn) "ON" else "OFF"}", sndOn) {
                                    viewModel.toggleMute()
                                }
                                OptionChip("Main Menu", false) {
                                    viewModel.returnToMainMenu()
                                }
                            }
                        }
                        OptionSection("Privacy & Account Data") {
                            Text(
                                text = "Flop & Flip stores progress locally on your device with no login required. You can permanently erase all saved progress, unlocked items, and settings at any time.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                                color = InkMuted
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { confirmDeleteDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFDC2626),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("delete_account_data_button")
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Delete Account & All App Data", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionSection(label: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFAFAFA),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = InkMuted, letterSpacing = 0.8.sp)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun OptionChip(text: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) InkPrimary else SurfaceSubtle,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            color = if (active) Color.White else InkPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun TabChip(text: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) InkPrimary else SurfaceSubtle,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = if (active) Color.White else InkSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    if (enabled) listOf(AccentAmber, AccentOrange) else listOf(Color(0xFFD4D4D8), Color(0xFFA1A1AA))
                )
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceSubtle,
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(text, style = MaterialTheme.typography.labelLarge, color = InkPrimary, maxLines = 1)
        }
    }
}

