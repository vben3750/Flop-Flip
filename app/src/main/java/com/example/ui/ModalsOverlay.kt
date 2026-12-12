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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.data.GameMode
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import com.example.viewmodel.ActiveModal
import com.example.viewmodel.CommunityViewModel
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun ModalsOverlay(
    uiState: GameUiState,
    viewModel: GameViewModel,
    communityViewModel: CommunityViewModel
) {
    if (uiState.activeModal == ActiveModal.NONE) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x5218181B))
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(
                enabled = uiState.activeModal != ActiveModal.WIN &&
                    uiState.activeModal != ActiveModal.CREDITS &&
                    uiState.activeModal != ActiveModal.ENDLESS_OVER &&
                    !uiState.wheel.spinning
            ) {
                viewModel.closeModals()
            }
            .padding(horizontal = 14.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        when (uiState.activeModal) {
            ActiveModal.WIN -> WinModalCard(uiState, viewModel)
            ActiveModal.ENDLESS_OVER -> EndlessGameOverCard(uiState, viewModel)
            ActiveModal.CREDITS -> CreditsCelebrationCard(uiState, viewModel)
            ActiveModal.WHEEL -> WheelModalCard(uiState, viewModel)
            ActiveModal.LEVELS -> LevelsModalCard(uiState, viewModel)
            ActiveModal.SKINS -> SkinsModalCard(uiState, viewModel)
            ActiveModal.ACHIEVEMENTS -> AchievementsShowcaseModalCard(uiState, viewModel)
            ActiveModal.OPTIONS -> OptionsModalCard(uiState, viewModel)
            ActiveModal.COMMUNITY -> CommunityHubModalCard(uiState, viewModel, communityViewModel)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WinModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    val totalBoxes = uiState.save.totalBoxes
    val nextLabel = when (uiState.playSource) {
        PlaySource.CAMPAIGN -> if (uiState.currentLevelIdx >= LevelsCatalog.LEVELS.lastIndex) {
            "Play Again (Level 1)"
        } else {
            "Next: ${LevelsCatalog.LEVELS[uiState.currentLevelIdx + 1].name}"
        }
        PlaySource.COMMUNITY -> "Back to Community Hub"
        else -> "Back to Campaign"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 380.dp)
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isMilestone200 = uiState.playSource == PlaySource.CAMPAIGN && uiState.activeLevel.name == "The Impossible Needle"
            val isMilestoneFinal = uiState.playSource == PlaySource.CAMPAIGN && uiState.currentLevelIdx == LevelsCatalog.LEVELS.lastIndex

            Text(
                text = when {
                    isMilestoneFinal -> "ALL ${LevelsCatalog.LEVELS.size} LEVELS CONQUERED!"
                    isMilestone200 -> "THE IMPOSSIBLE NEEDLE CLEARED!"
                    else -> stringResource(R.string.level_clear)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isMilestone200 || isMilestoneFinal) AccentAmber else AccentEmerald,
                letterSpacing = 1.6.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = uiState.activeLevel.name,
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )

            // 3-Star Mastery Display + Par
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (starIdx in 1..3) {
                    val earned = starIdx <= uiState.lastWinStars
                    Icon(
                        imageVector = if (earned) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (earned) AccentAmber else Color(0xFFD4D4D8),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Landed in ${uiState.levelFlips} ${if (uiState.levelFlips == 1) "flip" else "flips"} • Par ${uiState.lastWinPar}",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            // Trick Shot Bonus Breakdown & Streak Multiplier
            val ts = uiState.lastTrickSummary
            if (ts.totalPoints > 0) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (ts.streakMultiplier > 1) "TRICK STREAK ×${ts.streakMultiplier}" else "FLIP SCORE",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentOrange
                            )
                            Text(
                                text = "+${ts.totalPoints} pts",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = InkPrimary
                            )
                        }
                        if (ts.tricks.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ts.tricks.forEach { tag ->
                                    Surface(shape = CircleShape, color = Color.White, border = BorderStroke(1.dp, Color(0xFFFDE68A))) {
                                        Text(
                                            tag,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = InkPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (isMilestone200 || isMilestoneFinal) {
                SecondaryActionButton(
                    text = "View Credits & AI Disclosure",
                    onClick = { viewModel.openModal(ActiveModal.CREDITS) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("win_credits_button")
                )
                Spacer(Modifier.height(8.dp))
            }

            if (totalBoxes > 0) {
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
private fun EndlessGameOverCard(uiState: GameUiState, viewModel: GameViewModel) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, AccentOrange),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("ENDLESS RUN COMPLETE", style = MaterialTheme.typography.labelSmall, color = AccentOrange, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(4.dp))
            Text("Stage ${uiState.endlessStage} Reached!", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFF7ED),
                border = BorderStroke(1.dp, Color(0xFFFED7AA)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SCORE", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text("${uiState.endlessScore}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = InkPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BEST STAGE", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text("#${uiState.save.endlessBestStage}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = AccentOrange)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BEST SCORE", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text("${uiState.save.endlessBestScore}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = AccentEmerald)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { viewModel.startEndlessMode() },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentOrange, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("endless_play_again_button")
            ) {
                Text("Play Endless Again", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(8.dp))
            SecondaryActionButton(
                text = stringResource(R.string.btn_main_menu),
                onClick = { viewModel.returnToMainMenu() },
                modifier = Modifier.fillMaxWidth().testTag("endless_menu_button")
            )
        }
    }
}

@Composable
private fun CreditsCelebrationCard(uiState: GameUiState, viewModel: GameViewModel) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, AccentAmber),
        shadowElevation = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentAmber, AccentOrange))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "CAMPAIGN VICTORY • ${LevelsCatalog.LEVELS.size} LEVELS",
                style = MaterialTheme.typography.labelSmall,
                color = AccentOrange,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "You Beat Flop & Flip!",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cleared ${uiState.activeLevel.name} in ${uiState.levelFlips} ${if (uiState.levelFlips == 1) "flip" else "flips"}",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            CreditsAndAiDisclosureContent()

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { viewModel.openModal(ActiveModal.LEVELS) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("credits_levels_button")
            ) {
                Text("Explore All ${LevelsCatalog.LEVELS.size} Levels", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionButton(
                    text = "Replay Finale",
                    onClick = { viewModel.replayFromWin() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("credits_replay_button")
                )
                SecondaryActionButton(
                    text = stringResource(R.string.btn_main_menu),
                    onClick = { viewModel.returnToMainMenu() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("credits_menu_button")
                )
            }
        }
    }
}

@Composable
private fun CreditsAndAiDisclosureContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CREATOR & DESIGNER",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentOrange,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Designed by Benjamin Vega Diaz",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${LevelsCatalog.LEVELS.size} Unique Levels • 74 Foods & 74 Pans • Endless Mode • Community Hub • Custom Physics & Correlated Music",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                    Text(
                        text = "AI DISCLOSURE",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Flop & Flip was conceived, directed, and designed by Benjamin Vega Diaz. Artificial intelligence tools were used during development to assist with code implementation, procedural vector graphics, hitbox geometry, and synthesized sound effects/music under the creator's direction and curation.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp, lineHeight = 17.sp),
                    color = InkSecondary
                )
            }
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
                        val equipLabel = when {
                            uiState.save.totalBoxes > 0 -> "Equip & Next Box"
                            uiState.mode == GameMode.WON -> "Equip & Continue"
                            else -> stringResource(R.string.btn_equip_now)
                        }
                        Button(
                            onClick = { viewModel.equipWheelRewardAndContinue() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("wheel_equip_button")
                        ) {
                            Text(equipLabel, style = MaterialTheme.typography.labelLarge)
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
    var animalsOnly by remember { mutableStateOf(false) }
    val totalPages = (LevelsCatalog.LEVELS.size + 19) / 20
    val pageIndices = remember(page, animalsOnly) {
        if (animalsOnly) {
            LevelsCatalog.LEVELS.indices.filter { LevelsCatalog.LEVELS[it].cat == "Animals" }
        } else {
            val startIdx = page * 20
            val endIdx = minOf(LevelsCatalog.LEVELS.size, startIdx + 20)
            (startIdx until endIdx).toList()
        }
    }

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
            val tierLabel = if (animalsOnly) {
                "20 Animated Mouth-Opening Animals"
            } else when (page) {
                0 -> "Tier 1 • Warmup"
                1 -> "Tier 2 • Precision"
                2 -> "Tier 3 • Narrow & Elevated"
                3 -> "Tier 4 • Glass & Motion"
                4 -> "Tier 5 • Wind & Gravity"
                5 -> "Tier 6 • Multi-Hazard"
                6 -> "Tier 7 • Expert Landmarks"
                7 -> "Tier 8 • Master Trials"
                8 -> "Tier 9 • Cosmic Gauntlet"
                9 -> "Tier 10 • Sky & Cosmic Trials"
                10 -> "Tier 11 • Impossible Needle & Wilds"
                11 -> "Tier 12 • Symphony & Craft"
                12 -> "Tier 13 • World Wonders"
                13 -> "Tier 14 • Grandmaster Trials"
                14 -> "Tier 15 • Mythic Relics"
                15 -> "Tier 16 • Cosmic Summit"
                else -> "Tier 17 • Showcase & Infinity Finale (340)"
            }
            ModalHeader(
                title = "${LevelsCatalog.LEVELS.size} Unique Levels",
                subtitle = "${uiState.save.completedCount}/${LevelsCatalog.LEVELS.size} Cleared • ★ ${uiState.save.totalStars} • $tierLabel",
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
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (animalsOnly) Color(0xFFEC4899) else SurfaceSubtle,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { animalsOnly = !animalsOnly }
                        .testTag("level_filter_animals")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Pets,
                            contentDescription = null,
                            tint = if (animalsOnly) Color.White else InkSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Animals",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (animalsOnly) Color.White else InkSecondary
                        )
                    }
                }

                for (p in 0 until totalPages) {
                    val active = !animalsOnly && page == p
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (active) InkPrimary else SurfaceSubtle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .clickable {
                                animalsOnly = false
                                page = p
                            }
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
                    val stars = uiState.save.levelStars[idx] ?: if (isCleared) 1 else 0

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
                            .heightIn(min = 74.dp)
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    if (isCleared) {
                                        repeat(3) { sIdx ->
                                            Icon(
                                                imageVector = if (sIdx < stars) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = null,
                                                tint = if (sIdx < stars) AccentAmber else Color(0xFFD4D4D8),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    } else if (!unlocked) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = InkMuted, modifier = Modifier.size(12.dp))
                                    }
                                }
                                Surface(shape = CircleShape, color = if (lvl.twistTag != null) Color(0xFFF3E8FF) else SurfaceSubtle) {
                                    Text(
                                        lvl.twistTag ?: lvl.cat,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                        color = if (lvl.twistTag != null) Color(0xFF7E22CE) else InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
                                    best != null -> "Best: $best • Par ${lvl.par}"
                                    unlocked -> "Par ${lvl.par} • Ready"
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
                subtitle = "${uiState.save.unlockedFood.size}/${SkinsCatalog.FOOD_SKINS.size} Foods • ${uiState.save.unlockedPan.size}/${SkinsCatalog.PAN_SKINS.size} Pans",
                onClose = { viewModel.closeModals() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabChip("Foods (${SkinsCatalog.FOOD_SKINS.size})", showFoods, { showFoods = true }, Modifier.weight(1f).testTag("tab_foods"))
                TabChip("Pans (${SkinsCatalog.PAN_SKINS.size})", !showFoods, { showFoods = false }, Modifier.weight(1f).testTag("tab_pans"))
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
                            subtitle = if (unlocked) "${food.tag} • Grip ${(food.grip * 100).toInt()}% • Grav ${(food.gravMul * 100).toInt()}%" else food.req,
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
                        val pwr = (pan.powerMul * 100).toInt()
                        val spn = (pan.spinMul * 100).toInt()
                        val ctl = (pan.controlMul * 100).toInt()
                        SkinRowCard(
                            name = pan.name,
                            subtitle = if (unlocked) "${pan.trait} • Pwr $pwr% • Spin $spn% • Ctrl $ctl%" else "${pan.req} (${pan.trait})",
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



@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionsModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    var tab by remember { mutableIntStateOf(0) } // 0 Visuals, 1 Sound Mixer, 2 Gameplay, 3 Credits, 4 Access & Data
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
            .widthIn(max = 480.dp)
            .fillMaxHeight(0.84f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ModalHeader(
                title = "Options & Sound",
                subtitle = "Sky, sound mixer, gameplay, credits & privacy",
                onClose = { viewModel.closeModals() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TabChip("Visuals", tab == 0, { tab = 0 }, Modifier.widthIn(min = 74.dp).testTag("opt_tab_visuals"))
                TabChip("Sound", tab == 1, { tab = 1 }, Modifier.widthIn(min = 74.dp).testTag("opt_tab_sound"))
                TabChip("Gameplay", tab == 2, { tab = 2 }, Modifier.widthIn(min = 84.dp).testTag("opt_tab_gameplay"))
                TabChip("Credits", tab == 3, { tab = 3 }, Modifier.widthIn(min = 74.dp).testTag("opt_tab_credits"))
                TabChip("Data", tab == 4, { tab = 4 }, Modifier.widthIn(min = 68.dp).testTag("opt_tab_access"))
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
                        OptionSection("Sound Mixer Controls") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val sndOn = !uiState.save.muted
                                OptionChip(if (sndOn) "All Audio: ON" else "All Audio: MUTED", sndOn) {
                                    viewModel.toggleMute()
                                }
                                OptionChip("Reset Defaults", false) {
                                    viewModel.updateOptions {
                                        it.copy(
                                            volMaster = 0.85f,
                                            volMusic = 0.42f,
                                            volFoodSfx = 0.85f,
                                            volModelSfx = 0.90f,
                                            volChargeSfx = 0.28f,
                                            volUiSfx = 0.72f
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            VolumeSliderRow(
                                label = "Master Volume",
                                value = opts.volMaster,
                                testTag = "slider_master",
                                onChange = { v -> viewModel.updateOptions { it.copy(volMaster = v) } }
                            )
                            VolumeSliderRow(
                                label = "Level Music (Correlated Soundtrack)",
                                value = opts.volMusic,
                                testTag = "slider_music",
                                onChange = { v -> viewModel.updateOptions { it.copy(volMusic = v) } }
                            )
                            VolumeSliderRow(
                                label = "Food Landing & Flip Sounds",
                                value = opts.volFoodSfx,
                                testTag = "slider_food_sfx",
                                testLabel = "Test",
                                onTest = { viewModel.previewFoodSound() },
                                onChange = { v -> viewModel.updateOptions { it.copy(volFoodSfx = v) } }
                            )
                            VolumeSliderRow(
                                label = "Model & Surface Sounds (Piano, Animals…)",
                                value = opts.volModelSfx,
                                testTag = "slider_model_sfx",
                                testLabel = "Test",
                                onTest = { viewModel.previewModelSound() },
                                onChange = { v -> viewModel.updateOptions { it.copy(volModelSfx = v) } }
                            )
                            VolumeSliderRow(
                                label = "Pan Charge Ticks (Soft Incremental)",
                                value = opts.volChargeSfx,
                                testTag = "slider_charge_sfx",
                                testLabel = "Test",
                                onTest = { viewModel.previewChargeTick() },
                                onChange = { v -> viewModel.updateOptions { it.copy(volChargeSfx = v) } }
                            )
                            VolumeSliderRow(
                                label = "UI & Celebrations",
                                value = opts.volUiSfx,
                                testTag = "slider_ui_sfx",
                                testLabel = "Test",
                                onTest = { viewModel.previewUiSound() },
                                onChange = { v -> viewModel.updateOptions { it.copy(volUiSfx = v) } }
                            )
                        }
                    }
                    2 -> {
                        OptionSection("Aim & Feel Controls") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OptionChip(
                                    text = "Drag-to-Aim + Power: ${if (opts.dragAim) "ON" else "OFF"}",
                                    active = opts.dragAim
                                ) {
                                    viewModel.updateOptions { it.copy(dragAim = !it.dragAim) }
                                }
                                OptionChip(
                                    text = "Tactile Haptics: ${if (opts.haptics) "ON" else "OFF"}",
                                    active = opts.haptics
                                ) {
                                    viewModel.updateOptions { it.copy(haptics = !it.haptics) }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Tap a 2nd finger while charging to cancel a flip safely without launching.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                color = InkMuted
                            )
                        }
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
                    3 -> {
                        CreditsAndAiDisclosureContent()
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
                        OptionSection("Navigation") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
private fun VolumeSliderRow(
    label: String,
    value: Float,
    testTag: String,
    testLabel: String? = null,
    onTest: (() -> Unit)? = null,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${(value * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                if (testLabel != null && onTest != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceSubtle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTest)
                            .testTag("${testTag}_test")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(12.dp))
                            Text(testLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = InkPrimary)
                        }
                    }
                }
            }
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = InkPrimary,
                activeTrackColor = AccentAmber,
                inactiveTrackColor = BorderLight
            ),
            modifier = Modifier.fillMaxWidth().testTag(testTag)
        )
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

