package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AchievementsCatalog
import com.example.data.CreatorTool
import com.example.data.GameMode
import com.example.data.PlaySource
import com.example.data.ToastItem
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.game.LevelsCatalog
import com.example.game.isLevelBgDark
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentCyanContainer
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentPurpleContainer
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentSkyContainer
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceSubtle
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.viewmodel.ActiveModal
import com.example.viewmodel.CommunityViewModel
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel

@Composable
fun FlopFlipApp(
    viewModel: GameViewModel = viewModel(),
    communityViewModel: CommunityViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Strict background silence: immediately mute music, SFX & cancel charge on pause/stop
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.onAppBackgrounded()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onAppBackgrounded()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAppForegrounded()
    }

    // Smooth vsync frame loop (paused on opaque Start Menu to save CPU/GPU)
    LaunchedEffect(uiState.mode) {
        if (uiState.mode == GameMode.MENU) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.stepAnimationFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    // Zero-permission Android Photo Picker for Custom Level Creator background
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.loadCreatorPhoto(uri)
    }

    // Back button closes modals first, then returns to Main Menu
    BackHandler(enabled = uiState.activeModal != ActiveModal.NONE || uiState.mode != GameMode.MENU) {
        when {
            uiState.activeModal == ActiveModal.WIN ||
                uiState.activeModal == ActiveModal.CREDITS ||
                uiState.activeModal == ActiveModal.ENDLESS_OVER -> viewModel.returnToMainMenu()
            uiState.activeModal != ActiveModal.NONE && !uiState.wheel.spinning -> viewModel.closeModals()
            uiState.mode != GameMode.MENU -> viewModel.returnToMainMenu()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Interactive Physics / Creator Canvas
        GameCanvasView(
            uiState = uiState,
            physics = viewModel.physics,
            drawTick = viewModel.drawTick,
            onPlayDown = { wx, wy -> viewModel.onPlayPointerDown(wx, wy) },
            onPlayMove = { wx, wy -> viewModel.onPlayPointerMove(wx, wy) },
            onPlayUp = { viewModel.onPlayPointerUp() },
            onPlayCancel = { notify -> viewModel.onPlayPointerCancel(notify) },
            onCreatorDown = { wx, wy -> viewModel.onCreatorPointerDown(wx, wy) },
            onCreatorMove = { wx, wy -> viewModel.onCreatorPointerMove(wx, wy) },
            onCreatorUp = { viewModel.onCreatorPointerUp() }
        )

        // 2. Top Gameplay HUD (all interactive buttons kept at top; lower-center thumb zone stays 100% clear)
        if (uiState.mode == GameMode.PLAYING || uiState.mode == GameMode.WON) {
            TopGameHud(
                uiState = uiState,
                onOpenLevels = { viewModel.openModal(ActiveModal.LEVELS) },
                onMenu = { viewModel.returnToMainMenu() },
                onOptions = { viewModel.openModal(ActiveModal.OPTIONS) },
                onDropBox = { viewModel.openDropBoxModal() },
                onSkins = { viewModel.openModal(ActiveModal.SKINS) },
                onAwards = { viewModel.openModal(ActiveModal.ACHIEVEMENTS) },
                onReset = { viewModel.quickResetFood() },
                onMute = { viewModel.toggleMute() }
            )

            // Non-interactive Bottom Hint Pill pinned cleanly clear of navigation bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp)
            ) {
                val isDark = isLevelBgDark(uiState.activeLevel, uiState.save.opts.theme)
                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0x38000000) else Color(0x1818181B)
                ) {
                    Text(
                        text = if (uiState.save.opts.dragAim) stringResource(R.string.hint_drag_to_aim)
                        else stringResource(R.string.hint_hold_to_flip),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = if (uiState.save.opts.largeHud) 12.5.sp else 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isDark) Color(0xFFE4E4E7) else InkMuted,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // 3. Level Creator Toolbar
        if (uiState.mode == GameMode.CREATOR) {
            CreatorToolbar(
                uiState = uiState,
                onSelectTool = { viewModel.setCreatorTool(it) },
                onCycleMat = { viewModel.cycleCreatorMat() },
                onCycleEnv = { viewModel.cycleCreatorEnv() },
                onPickPhoto = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onOpenShare = { viewModel.openModal(ActiveModal.COMMUNITY) },
                onClear = { viewModel.clearCreatorLevel() },
                onPlay = { viewModel.playCustomLevel() },
                onExit = { viewModel.returnToMainMenu() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            )
        }

        // 4. Start Menu Overlay
        AnimatedVisibility(
            visible = uiState.mode == GameMode.MENU,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            StartMenuOverlay(uiState = uiState, viewModel = viewModel)
        }

        // 5. Active Modal Overlay (Win, Endless Over, Wheel, Levels, Wardrobe, Achievements, Options, Community)
        ModalsOverlay(uiState = uiState, viewModel = viewModel, communityViewModel = communityViewModel)

        // 6. Floating Achievement Toasts
        ToastOverlay(
            toasts = uiState.toasts,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun TopGameHud(
    uiState: GameUiState,
    onOpenLevels: () -> Unit,
    onMenu: () -> Unit,
    onOptions: () -> Unit,
    onDropBox: () -> Unit,
    onSkins: () -> Unit,
    onAwards: () -> Unit,
    onReset: () -> Unit,
    onMute: () -> Unit
) {
    val lvl = uiState.activeLevel
    val largeHud = uiState.save.opts.largeHud
    val highContrast = uiState.save.opts.highContrast
    val lvlTag = when (uiState.playSource) {
        PlaySource.CAMPAIGN -> "LVL ${uiState.currentLevelIdx + 1}/${LevelsCatalog.LEVELS.size}"
        PlaySource.DAILY -> "DAILY"
        PlaySource.CUSTOM -> "CUSTOM"
        PlaySource.ENDLESS -> "ENDLESS #${uiState.endlessStage}"
        PlaySource.COMMUNITY -> "COMMUNITY"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Level card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (highContrast) Color.White else Color(0xF0FFFFFF),
            border = BorderStroke(if (highContrast) 2.dp else 1.dp, if (highContrast) InkPrimary else BorderLight),
            shadowElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 196.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenLevels)
                .testTag("hud_level_card")
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(lvlTag, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    Box(Modifier.size(3.dp).clip(CircleShape).background(Color(0xFFD4D4D8)))
                    Text("Flips ${uiState.levelFlips}/${lvl.par}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
                Text(
                    text = lvl.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (largeHud) 15.5.sp else 13.5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (uiState.playSource == PlaySource.ENDLESS) {
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) { i ->
                            Icon(
                                imageVector = if (i < uiState.endlessLives) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (i < uiState.endlessLives) Color(0xFFEF4444) else InkMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text("${uiState.endlessScore} pts", style = MaterialTheme.typography.labelSmall, color = AccentOrange)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (uiState.save.curTrickStreak >= 2) {
                        HudBadge("Streak x${uiState.save.curTrickStreak}", Color(0xFFFEF3C7), AccentOrange)
                    }
                    lvl.twistTag?.let { HudBadge(it, Color(0xFFF3E8FF), AccentPurple) }
                    if (lvl.wind != null) HudBadge("Wind", AccentSkyContainer, AccentSky)
                    if (lvl.updraft != null) HudBadge("Updraft", AccentSkyContainer, AccentSky)
                    if (lvl.material == "glass" || lvl.material == "ice") HudBadge("Slick", AccentCyanContainer, AccentCyan)
                    if (lvl.gravityMul < 0.8f) HudBadge("Low-G", AccentPurpleContainer, AccentPurple)
                    else if (lvl.gravityMul > 1.15f) HudBadge("Heavy-G", AccentPurpleContainer, AccentPurple)
                    if (lvl.hasPortals && lvl.twistTag == null) HudBadge("Portal", AccentPurpleContainer, AccentPurple)
                    if (lvl.hasConveyor && lvl.twistTag == null) HudBadge("Conveyor", SurfaceSubtle, InkPrimary)
                    if (lvl.hasGlass && lvl.twistTag == null) HudBadge("Glass", AccentCyanContainer, AccentCyan)
                    if (lvl.hasBumper && lvl.twistTag == null) HudBadge("Bumper", Color(0xFFFCE7F3), Color(0xFFBE185D))
                    if (lvl.hasTrampoline && lvl.twistTag == null) HudBadge("Spring", Color(0xFFDCFCE7), Color(0xFF15803D))
                    lvl.blackHole?.let { bh ->
                        HudBadge(if (bh.strength < 0f) "White Hole" else "Black Hole", InkPrimary, Color(0xFFFACC15))
                    }
                }
            }
        }

        // Action buttons (2 compact rows on narrow screens if needed, single clean wrap)
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                if (uiState.save.totalBoxes > 0) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Brush.linearGradient(listOf(AccentAmber, AccentOrange)))
                                .clickable(onClick = onDropBox)
                                .testTag("hud_dropbox_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = stringResource(R.string.cd_drop_box), tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                        Surface(
                            shape = CircleShape,
                            color = InkPrimary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                        ) {
                            Text(
                                "${uiState.save.totalBoxes}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                HudIconBtn(Icons.Default.Home, stringResource(R.string.cd_main_menu), "hud_menu_button", onMenu)
                HudIconBtn(Icons.Default.Refresh, stringResource(R.string.cd_quick_retry), "hud_retry_button", onReset)
                HudIconBtn(
                    if (uiState.save.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    stringResource(R.string.cd_toggle_mute),
                    "hud_mute_button",
                    onMute
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                HudIconBtn(Icons.Default.Restaurant, stringResource(R.string.cd_wardrobe), "hud_wardrobe_button", onSkins)
                HudIconBtn(Icons.Default.EmojiEvents, stringResource(R.string.cd_achievements), "hud_awards_button", onAwards)
                HudIconBtn(Icons.Default.Settings, stringResource(R.string.cd_options), "hud_options_button", onOptions)
            }
        }
    }
}

@Composable
private fun HudBadge(text: String, bg: Color, fg: Color) {
    Surface(shape = CircleShape, color = bg) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun HudIconBtn(icon: ImageVector, cd: String, tag: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = Color(0xF2F4F4F5),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = cd, tint = InkPrimary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun StartMenuOverlay(uiState: GameUiState, viewModel: GameViewModel) {
    val completed = uiState.save.completedCount
    val nextIdx = minOf(uiState.save.highestUnlocked, LevelsCatalog.LEVELS.lastIndex)
    val playLabel = if (completed > 0) "Continue — Level ${nextIdx + 1}" else stringResource(R.string.btn_play_level_one)
    val opts = uiState.save.opts
    val period = remember(opts.homeTimeMode) { resolveHomeSkyPeriod(opts.homeTimeMode) }
    val isDarkSky = period.isDark
    var showCustomize by remember { mutableStateOf(false) }

    val cardBg = if (isDarkSky) Color(0xD8111827) else Color(0xE8FFFFFF)
    val cardBorder = if (isDarkSky) Color(0x33FFFFFF) else Color(0x55FFFFFF)
    val titleColor = if (isDarkSky) Color.White else InkPrimary
    val subColor = if (isDarkSky) Color(0xFFCBD5E1) else InkSecondary
    val tileBg = if (isDarkSky) Color(0xB81E293B) else Color(0xF0F4F4F5)
    val tileFg = if (isDarkSky) Color.White else InkPrimary

    Box(modifier = Modifier.fillMaxSize()) {
        // Live Dynamic Time-of-Day Sky + Customizable Home Scene
        HomeBackdropCanvas(
            homeTimeMode = opts.homeTimeMode,
            homeScene = opts.homeScene,
            showFloating = opts.homeFloating,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Top bar: Time-of-day indicator + Customize Home toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 368.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isDarkSky) Color(0x550F172A) else Color(0x99FFFFFF),
                    border = BorderStroke(1.dp, if (isDarkSky) Color(0x38FFFFFF) else Color(0x88FFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkSky) Icons.Default.NightsStay else Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = if (isDarkSky) Color(0xFFFDE047) else Color(0xFFF59E0B),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = period.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkSky) Color.White else InkPrimary
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (showCustomize) AccentAmber else if (isDarkSky) Color(0x660F172A) else Color(0xB8FFFFFF),
                    border = BorderStroke(1.dp, if (showCustomize) AccentOrange else if (isDarkSky) Color(0x40FFFFFF) else Color(0x99FFFFFF)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showCustomize = !showCustomize }
                        .testTag("home_customize_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Customize Home Screen",
                            tint = if (showCustomize) Color.White else if (isDarkSky) Color.White else InkPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (showCustomize) "Done" else "Customize Home",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (showCustomize) Color.White else if (isDarkSky) Color.White else InkPrimary
                        )
                    }
                }
            }

            // Expandable Home Screen Customizer Tray
            AnimatedVisibility(visible = showCustomize) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 368.dp)
                        .padding(top = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "SKY & TIME OF DAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = subColor,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("auto" to "Auto", "day" to "Sunny", "sunset" to "Sunset", "night" to "Night").forEach { (k, lbl) ->
                                val active = opts.homeTimeMode == k
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) AccentAmber else tileBg,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateOptions { it.copy(homeTimeMode = k) } }
                                        .testTag("home_sky_$k")
                                ) {
                                    Text(
                                        lbl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) InkPrimary else tileFg,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            "HOME SCENE",
                            style = MaterialTheme.typography.labelSmall,
                            color = subColor,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            listOf("kitchen" to "Hills", "rooftop" to "City", "cafe" to "Cafe", "arcade" to "Neon", "starlight" to "Aurora").forEach { (k, lbl) ->
                                val active = opts.homeScene == k
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) AccentSky else tileBg,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateOptions { it.copy(homeScene = k) } }
                                        .testTag("home_scene_$k")
                                ) {
                                    Text(
                                        lbl,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (active) Color.White else tileFg,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (opts.homeFloating) AccentEmerald else tileBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.updateOptions { it.copy(homeFloating = !it.homeFloating) } }
                                .testTag("home_floating_toggle")
                        ) {
                            Text(
                                text = "Ambient Glow Particles: ${if (opts.homeFloating) "ON" else "OFF"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (opts.homeFloating) Color.White else tileFg,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Main frosted glass menu container
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 368.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Hero Pan + Bacon Vector Logo
                    Canvas(modifier = Modifier.size(136.dp, 80.dp)) {
                        val sx = size.width / 136f
                        val sy = size.height / 84f
                        val bacon = Path().apply {
                            moveTo(62f * sx, 24f * sy)
                            cubicTo(74f * sx, 10f * sy, 96f * sx, 14f * sy, 104f * sx, 28f * sy)
                            cubicTo(108f * sx, 35f * sy, 102f * sx, 42f * sy, 95f * sx, 36f * sy)
                            cubicTo(88f * sx, 30f * sy, 74f * sx, 27f * sy, 66f * sx, 36f * sy)
                            cubicTo(60f * sx, 42f * sy, 55f * sx, 32f * sy, 62f * sx, 24f * sy)
                            close()
                        }
                        drawPath(bacon, Color(0xFFE6645C))
                        val stripe = Path().apply {
                            moveTo(65f * sx, 27f * sy)
                            cubicTo(75f * sx, 16f * sy, 93f * sx, 19f * sy, 100f * sx, 30f * sy)
                        }
                        drawPath(stripe, Color(0xFFFAD4C8), style = Stroke(width = 3.5f * sx, cap = StrokeCap.Round))

                        rotate(-10f, Offset(14f * sx, 54f * sy)) {
                            drawRoundRect(
                                color = Color(0xFFB5895A),
                                topLeft = Offset(14f * sx, 54f * sy),
                                size = Size(38f * sx, 9f * sy),
                                cornerRadius = CornerRadius(3f * sx, 3f * sy)
                            )
                        }
                        val skillet = Path().apply {
                            moveTo(48f * sx, 48f * sy)
                            lineTo(112f * sx, 37f * sy)
                            lineTo(107f * sx, 52f * sy)
                            cubicTo(106f * sx, 55f * sy, 103f * sx, 57f * sy, 99f * sx, 58f * sy)
                            lineTo(55f * sx, 65f * sy)
                            cubicTo(51f * sx, 66f * sy, 48f * sx, 63f * sy, 48f * sx, 59f * sy)
                            close()
                        }
                        drawPath(skillet, if (isDarkSky) Color(0xFF334155) else Color(0xFF232325))
                    }

                    Text(
                        text = "FLOP & FLIP",
                        style = MaterialTheme.typography.displayLarge,
                        color = titleColor
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.subtitle_home),
                        style = MaterialTheme.typography.bodyMedium,
                        color = subColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))

                    // Stats Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tileBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                                Text("$completed/${LevelsCatalog.LEVELS.size}", style = MaterialTheme.typography.labelSmall, color = tileFg)
                            }
                            Box(Modifier.size(3.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(14.dp))
                                Text("${uiState.save.totalStars}", style = MaterialTheme.typography.labelSmall, color = tileFg)
                            }
                            Box(Modifier.size(3.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                            Text("${uiState.save.unlockedAchievements.size}/${AchievementsCatalog.ACHIEVEMENTS.size}", style = MaterialTheme.typography.labelSmall, color = tileFg)
                            Box(Modifier.size(3.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(14.dp))
                                Text("${uiState.save.dailyStreak}", style = MaterialTheme.typography.labelSmall, color = tileFg)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.startContinueCampaign() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDarkSky) AccentAmber else InkPrimary,
                            contentColor = if (isDarkSky) InkPrimary else Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_continue_button")
                    ) {
                        Text(
                            playLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDarkSky) InkPrimary else Color.White
                        )
                    }

                    if (uiState.save.totalBoxes > 0) {
                        Spacer(Modifier.height(8.dp))
                        GradientActionButton(
                            text = "Open Drop Box (${uiState.save.totalBoxes})",
                            onClick = { viewModel.openDropBoxModal() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("menu_dropbox_button")
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuTileButton(Icons.Default.Map, stringResource(R.string.btn_levels_100), "menu_levels_button", Modifier.weight(1f), tileBg, tileFg) {
                            viewModel.openModal(ActiveModal.LEVELS)
                        }
                        MenuTileButton(Icons.Default.Restaurant, stringResource(R.string.btn_wardrobe), "menu_wardrobe_button", Modifier.weight(1f), tileBg, tileFg) {
                            viewModel.openModal(ActiveModal.SKINS)
                        }
                        MenuTileButton(Icons.Default.EmojiEvents, stringResource(R.string.btn_awards), "menu_awards_button", Modifier.weight(1f), tileBg, tileFg) {
                            viewModel.openModal(ActiveModal.ACHIEVEMENTS)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuRowButton(
                            Icons.Default.AllInclusive,
                            stringResource(R.string.btn_endless_mode),
                            "menu_endless_button",
                            Modifier.weight(1f),
                            if (isDarkSky) Color(0xCC7C2D12) else Color(0xFFFFF7ED),
                            if (isDarkSky) Color(0xFFFDE68A) else AccentOrange
                        ) {
                            viewModel.startEndlessMode()
                        }
                        MenuRowButton(
                            Icons.Default.Public,
                            stringResource(R.string.btn_community_hub),
                            "menu_community_button",
                            Modifier.weight(1f),
                            if (isDarkSky) Color(0xCC0C4A6E) else AccentSkyContainer,
                            if (isDarkSky) Color(0xFF7DD3FC) else AccentSky
                        ) {
                            viewModel.openModal(ActiveModal.COMMUNITY)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuRowButton(Icons.Default.CalendarMonth, stringResource(R.string.btn_daily_level), "menu_daily_button", Modifier.weight(1f), tileBg, tileFg) {
                            viewModel.enterDailyLevel()
                        }
                        MenuRowButton(Icons.Default.Edit, stringResource(R.string.btn_level_creator), "menu_creator_button", Modifier.weight(1f), tileBg, tileFg) {
                            viewModel.enterCreatorMode()
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    MenuRowButton(
                        icon = Icons.Default.Settings,
                        label = stringResource(R.string.btn_options),
                        tag = "menu_options_button",
                        modifier = Modifier.fillMaxWidth(),
                        bg = tileBg,
                        fg = tileFg
                    ) {
                        viewModel.openModal(ActiveModal.OPTIONS)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTileButton(icon: ImageVector, label: String, tag: String, modifier: Modifier, bg: Color = SurfaceSubtle, fg: Color = InkPrimary, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun MenuRowButton(icon: ImageVector, label: String, tag: String, modifier: Modifier, bg: Color = SurfaceSubtle, fg: Color = InkPrimary, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun CreatorToolbar(
    uiState: GameUiState,
    onSelectTool: (CreatorTool) -> Unit,
    onCycleMat: () -> Unit,
    onCycleEnv: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenShare: () -> Unit,
    onClear: () -> Unit,
    onPlay: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val matLabel = "Mat: ${uiState.creatorMat.replaceFirstChar { it.uppercase() }}"
    val envLabel = "Env: " + when (uiState.creatorEnv) {
        "wind" -> "Wind"
        "lowg" -> "Low-G"
        "heavyg" -> "Heavy-G"
        "updraft" -> "Updraft"
        else -> "None"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xF5FFFFFF),
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 10.dp,
        modifier = modifier.fillMaxWidth().widthIn(max = 540.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CreatorChip("Block", uiState.creatorTool == CreatorTool.BLOCK, false, Modifier.widthIn(min = 58.dp).testTag("creator_block")) {
                    onSelectTool(CreatorTool.BLOCK)
                }
                CreatorChip("Line", uiState.creatorTool == CreatorTool.LINE, false, Modifier.widthIn(min = 54.dp).testTag("creator_line")) {
                    onSelectTool(CreatorTool.LINE)
                }
                CreatorChip("Belt", uiState.creatorTool == CreatorTool.CONVEYOR, false, Modifier.widthIn(min = 54.dp).testTag("creator_conveyor")) {
                    onSelectTool(CreatorTool.CONVEYOR)
                }
                CreatorChip("Glass", uiState.creatorTool == CreatorTool.GLASS, false, Modifier.widthIn(min = 58.dp).testTag("creator_glass")) {
                    onSelectTool(CreatorTool.GLASS)
                }
                CreatorChip("Bumper", uiState.creatorTool == CreatorTool.BUMPER, false, Modifier.widthIn(min = 64.dp).testTag("creator_bumper")) {
                    onSelectTool(CreatorTool.BUMPER)
                }
                CreatorChip("Spring", uiState.creatorTool == CreatorTool.TRAMPOLINE, false, Modifier.widthIn(min = 60.dp).testTag("creator_trampoline")) {
                    onSelectTool(CreatorTool.TRAMPOLINE)
                }
                CreatorChip("Portal", uiState.creatorTool == CreatorTool.PORTAL, false, Modifier.widthIn(min = 58.dp).testTag("creator_portal")) {
                    onSelectTool(CreatorTool.PORTAL)
                }
                CreatorChip("Erase", uiState.creatorTool == CreatorTool.ERASE, false, Modifier.widthIn(min = 56.dp).testTag("creator_erase")) {
                    onSelectTool(CreatorTool.ERASE)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CreatorChip(matLabel, false, false, Modifier.widthIn(min = 78.dp).testTag("creator_mat"), onCycleMat)
                CreatorChip(envLabel, false, false, Modifier.widthIn(min = 82.dp).testTag("creator_env"), onCycleEnv)
                CreatorChip("Photo", false, false, Modifier.widthIn(min = 58.dp).testTag("creator_photo"), onPickPhoto)
                CreatorChip("Share", false, false, Modifier.widthIn(min = 60.dp).testTag("creator_share"), onOpenShare)
                CreatorChip("Clear", false, false, Modifier.widthIn(min = 54.dp).testTag("creator_clear"), onClear)
                CreatorChip("Play!", false, true, Modifier.widthIn(min = 62.dp).testTag("creator_play"), onPlay)
                CreatorChip("Menu", false, false, Modifier.widthIn(min = 54.dp).testTag("creator_exit"), onExit)
            }
        }
    }
}

@Composable
private fun CreatorChip(text: String, active: Boolean, isPlay: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bg = when {
        isPlay -> AccentEmerald
        active -> InkPrimary
        else -> SurfaceSubtle
    }
    val fg = if (isPlay || active) Color.White else InkPrimary
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(text, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ToastOverlay(toasts: List<ToastItem>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().widthIn(max = 420.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (toast in toasts) {
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = InkPrimary,
                    border = BorderStroke(1.dp, Color(0x1FFFFFFF)),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x2EFBBF24)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (toast.isSecret) Icons.Default.AutoAwesome else Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (toast.isSecret) "SECRET UNLOCKED!" else "ACHIEVEMENT UNLOCKED",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color(0xFFFBBF24),
                                letterSpacing = 0.7.sp
                            )
                            Text(
                                text = toast.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Reward: ${toast.rewardName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                color = Color(0xFFD4D4D8)
                            )
                        }
                    }
                }
            }
        }
    }
}
