package com.example.viewmodel

import android.app.Application
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LevelMusicPlayer
import com.example.audio.SoundEffects
import com.example.data.AchievementDef
import com.example.data.AchievementsCatalog
import com.example.data.CreatorShape
import com.example.data.CreatorTool
import com.example.data.FoodSkin
import com.example.data.FoodState
import com.example.data.GameMode
import com.example.data.GameOptions
import com.example.data.GameSaveState
import com.example.data.PlaySource
import com.example.data.SaveRepository
import com.example.data.SkinsCatalog
import com.example.data.ToastItem
import com.example.game.FRAME_DT
import com.example.game.LevelDef
import com.example.game.LevelsCatalog
import com.example.game.PhysicsCallbacks
import com.example.game.PhysicsEngine
import com.example.game.Vec2
import com.example.game.boxPoly
import com.example.game.rotatedBoxPoly
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

enum class ActiveModal { NONE, WIN, WHEEL, LEVELS, SKINS, ACHIEVEMENTS, OPTIONS, CREDITS }

data class CreatorDragState(val x1: Float, val y1: Float, val x2: Float, val y2: Float)

data class WheelUiState(
    val type: String = "food", // "food" or "pan"
    val itemIds: List<String> = emptyList(),
    val itemNames: List<String> = emptyList(),
    val spinning: Boolean = false,
    val wonId: String? = null,
    val wonName: String? = null
)

data class GameUiState(
    val mode: GameMode = GameMode.MENU,
    val playSource: PlaySource = PlaySource.CAMPAIGN,
    val activeLevel: LevelDef = LevelsCatalog.LEVELS.first(),
    val currentLevelIdx: Int = 0,
    val levelFlips: Int = 0,
    val save: GameSaveState = GameSaveState(),
    val activeModal: ActiveModal = ActiveModal.NONE,
    val earnedBoxOnWin: Boolean = false,
    val wheel: WheelUiState = WheelUiState(),
    val creatorTool: CreatorTool = CreatorTool.BLOCK,
    val creatorMat: String = "normal",
    val creatorEnv: String = "none",
    val creatorShapes: List<CreatorShape> = emptyList(),
    val creatorDrag: CreatorDragState? = null,
    val creatorPhoto: ImageBitmap? = null,
    val toasts: List<ToastItem> = emptyList()
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SaveRepository(application.applicationContext)
    private val sound = SoundEffects()
    private val musicPlayer = LevelMusicPlayer()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    /**
     * Draw-phase-only snapshot states: read ONLY inside Canvas DrawScope so
     * 60-120 FPS physics and wheel animations trigger ZERO Compose recompositions!
     */
    val drawTick = mutableLongStateOf(0L)
    val wheelAngleState = mutableFloatStateOf(0f)

    private var pendingAirTime: Float = 0f
    private var toastIdCounter = 1L

    val physics = PhysicsEngine(object : PhysicsCallbacks {
        override fun onFlip(power: Float) {
            val fdef = SkinsCatalog.foodById(_uiState.value.save.equippedFood)
            sound.playFlip(power, fdef.id, fdef.st)
            _uiState.update { st ->
                val updatedSave = st.save.copy(totalFlips = st.save.totalFlips + 1)
                st.copy(levelFlips = st.levelFlips + 1, save = updatedSave)
            }
            checkAchievements()
            persistAsync()
        }

        override fun onChargeTick(stepIndex: Int) {
            sound.playChargeTick(stepIndex)
        }

        override fun onImpact(intensity: Float, material: String, food: FoodSkin, surface: String, modelKey: String) {
            sound.playImpact(intensity, material, food.id, food.st, surface, modelKey)
        }

        override fun onSkyHigh() {
            if (_uiState.value.save.skyHighFlips == 0) {
                _uiState.update { it.copy(save = it.save.copy(skyHighFlips = 1)) }
                checkAchievements()
                persistAsync()
            }
        }

        override fun onLevelWin() {
            handleLevelWin()
        }

        override fun onAddAirTime(dt: Float) {
            pendingAirTime += dt
            if (pendingAirTime >= 1.0f) {
                val add = pendingAirTime
                pendingAirTime = 0f
                val prevSec = _uiState.value.save.airTime.toInt()
                val nextAir = _uiState.value.save.airTime + add
                _uiState.update { it.copy(save = it.save.copy(airTime = nextAir)) }
                if (nextAir.toInt() >= 60 && prevSec < 60) {
                    checkAchievements()
                    persistAsync()
                }
            }
        }
    })

    private fun syncAudioSettings(save: GameSaveState) {
        sound.muted = save.muted
        sound.volMaster = save.opts.volMaster
        sound.volFoodSfx = save.opts.volFoodSfx
        sound.volModelSfx = save.opts.volModelSfx
        sound.volChargeSfx = save.opts.volChargeSfx
        sound.volUiSfx = save.opts.volUiSfx

        musicPlayer.muted = save.muted
        musicPlayer.volMaster = save.opts.volMaster
        musicPlayer.volMusic = save.opts.volMusic
    }

    private fun syncLevelMusic(mode: GameMode, lvl: LevelDef) {
        val shouldPlay = mode == GameMode.PLAYING || mode == GameMode.WON
        musicPlayer.setTrack(lvl.bgTheme, lvl.name.hashCode(), shouldPlay)
    }

    override fun onCleared() {
        super.onCleared()
        musicPlayer.stop()
    }

    init {
        physics.resetFoodToPan(SkinsCatalog.foodById("bacon"))
        viewModelScope.launch {
            val loaded = repo.load()
            syncAudioSettings(loaded)
            _uiState.update { st ->
                st.copy(
                    save = loaded,
                    creatorShapes = loaded.customShapes,
                    creatorEnv = loaded.customEnv
                )
            }
            physics.resetFoodToPan(SkinsCatalog.foodById(loaded.equippedFood))
            drawTick.longValue++
        }
    }

    fun stepAnimationFrame(frameDtSec: Float) {
        val cur = _uiState.value
        if (cur.mode == GameMode.MENU) return
        val fdef = SkinsCatalog.foodById(cur.save.equippedFood)
        physics.stepRealTime(frameDtSec, cur.mode, cur.activeLevel, fdef, cur.save.opts)
        drawTick.longValue++
    }

    // ---- Gameplay Actions ----

    fun startContinueCampaign() {
        val nextIdx = min(_uiState.value.save.highestUnlocked, LevelsCatalog.LEVELS.lastIndex)
        enterCampaignLevel(nextIdx)
    }

    fun enterCampaignLevel(idx: Int) {
        val safeIdx = idx.coerceIn(0, LevelsCatalog.LEVELS.lastIndex)
        val lvl = LevelsCatalog.LEVELS[safeIdx]
        physics.clearEffects()
        physics.resetFoodToPan(SkinsCatalog.foodById(_uiState.value.save.equippedFood))
        syncLevelMusic(GameMode.PLAYING, lvl)
        drawTick.longValue++
        _uiState.update {
            it.copy(
                mode = GameMode.PLAYING,
                playSource = PlaySource.CAMPAIGN,
                currentLevelIdx = safeIdx,
                activeLevel = lvl,
                levelFlips = 0,
                activeModal = ActiveModal.NONE,
                earnedBoxOnWin = false
            )
        }
    }

    fun enterDailyLevel() {
        val lvl = LevelsCatalog.getDailyLevel()
        physics.clearEffects()
        physics.resetFoodToPan(SkinsCatalog.foodById(_uiState.value.save.equippedFood))
        syncLevelMusic(GameMode.PLAYING, lvl)
        drawTick.longValue++
        _uiState.update {
            it.copy(
                mode = GameMode.PLAYING,
                playSource = PlaySource.DAILY,
                activeLevel = lvl,
                levelFlips = 0,
                activeModal = ActiveModal.NONE,
                earnedBoxOnWin = false
            )
        }
    }

    fun enterCreatorMode() {
        physics.cancelCharge()
        musicPlayer.setTrack("diner", 0, false)
        _uiState.update { st ->
            st.copy(
                mode = GameMode.CREATOR,
                activeModal = ActiveModal.NONE,
                creatorShapes = st.creatorShapes.ifEmpty { st.save.customShapes },
                creatorEnv = st.save.customEnv
            )
        }
    }

    fun playCustomLevel() {
        val st = _uiState.value
        val customLvl = LevelsCatalog.buildCustomLevel(st.creatorShapes, st.creatorEnv, st.creatorMat)
        physics.clearEffects()
        physics.resetFoodToPan(SkinsCatalog.foodById(st.save.equippedFood))
        syncLevelMusic(GameMode.PLAYING, customLvl)
        _uiState.update {
            it.copy(
                mode = GameMode.PLAYING,
                playSource = PlaySource.CUSTOM,
                activeLevel = customLvl,
                levelFlips = 0,
                activeModal = ActiveModal.NONE,
                earnedBoxOnWin = false
            )
        }
    }

    fun returnToMainMenu() {
        physics.cancelCharge()
        musicPlayer.setTrack("diner", 0, false)
        _uiState.update {
            it.copy(
                mode = GameMode.MENU,
                activeModal = ActiveModal.NONE,
                creatorDrag = null
            )
        }
    }

    fun quickResetFood() {
        if (_uiState.value.mode == GameMode.PLAYING) {
            physics.resetFoodToPan(SkinsCatalog.foodById(_uiState.value.save.equippedFood))
        }
    }

    fun onPlayPointerDown(wx: Float, wy: Float) {
        val st = _uiState.value
        if (st.mode != GameMode.PLAYING || st.activeModal != ActiveModal.NONE) return

        // 1. Check interactive tap on the level's model (only while food rests on pan so aiming isn't disrupted mid-air)
        if (physics.foodState == FoodState.ON_PAN && physics.hitTestModel(st.activeLevel, wx, wy)) {
            val surf = LevelsCatalog.resolveSurfaceSound(st.activeLevel)
            val mKey = LevelsCatalog.resolveModelKey(st.activeLevel)
            sound.playModelInteraction(surf, mKey, physics.modelToggled)
            if (mKey == "pause_btn") {
                musicPlayer.setTrack(st.activeLevel.bgTheme, st.activeLevel.name.hashCode(), physics.modelToggled)
            }
            return
        }

        // 2. Default: start charging the frying pan throw
        physics.startCharge()
    }

    fun onPlayPointerUp() {
        if (_uiState.value.mode == GameMode.PLAYING && _uiState.value.activeModal == ActiveModal.NONE) {
            physics.releaseCharge(_uiState.value.save.opts)
        } else {
            physics.cancelCharge()
        }
    }

    fun onPlayPointerCancel() {
        physics.cancelCharge()
    }

    fun nextLevelFromWin() {
        val st = _uiState.value
        if (st.playSource == PlaySource.CAMPAIGN) {
            val next = if (st.currentLevelIdx + 1 < LevelsCatalog.LEVELS.size) st.currentLevelIdx + 1 else 0
            enterCampaignLevel(next)
        } else {
            enterCampaignLevel(min(st.save.highestUnlocked, LevelsCatalog.LEVELS.lastIndex))
        }
    }

    fun replayFromWin() {
        val st = _uiState.value
        when (st.playSource) {
            PlaySource.CAMPAIGN -> enterCampaignLevel(st.currentLevelIdx)
            PlaySource.DAILY -> enterDailyLevel()
            PlaySource.CUSTOM -> playCustomLevel()
        }
    }

    private fun handleLevelWin() {
        val st = _uiState.value
        if (st.mode == GameMode.WON) return
        sound.playWin()
        physics.spawnConfetti()

        val lvl = st.activeLevel
        var s = st.save
        var earnedBoxNow = false

        when (st.playSource) {
            PlaySource.CAMPAIGN -> {
                val cleared = s.cleared.toMutableMap()
                cleared[st.currentLevelIdx] = true
                val best = s.levelBestFlips.toMutableMap()
                val prevBest = best[st.currentLevelIdx]
                if (prevBest == null || st.levelFlips < prevBest) {
                    best[st.currentLevelIdx] = st.levelFlips
                }
                val newHigh = if (st.currentLevelIdx + 1 > s.highestUnlocked && st.currentLevelIdx + 1 < LevelsCatalog.LEVELS.size) {
                    st.currentLevelIdx + 1
                } else s.highestUnlocked

                s = s.copy(cleared = cleared, levelBestFlips = best, highestUnlocked = newHigh)
                val totalCleared = s.completedCount
                val foodMilestones = totalCleared / 5
                if (foodMilestones > s.claimedFoodMilestones) {
                    s = s.copy(
                        foodBoxes = s.foodBoxes + (foodMilestones - s.claimedFoodMilestones),
                        claimedFoodMilestones = foodMilestones
                    )
                    earnedBoxNow = true
                }
                val panMilestones = totalCleared / 10
                if (panMilestones > s.claimedPanMilestones) {
                    s = s.copy(
                        panBoxes = s.panBoxes + (panMilestones - s.claimedPanMilestones),
                        claimedPanMilestones = panMilestones
                    )
                    earnedBoxNow = true
                }
            }
            PlaySource.DAILY -> {
                val today = LevelsCatalog.getTodayKey()
                val newStreak = if (s.lastDailyDate != today) s.dailyStreak + 1 else s.dailyStreak
                s = s.copy(dailyWins = s.dailyWins + 1, dailyStreak = newStreak, lastDailyDate = today)
            }
            PlaySource.CUSTOM -> {
                s = s.copy(customWins = s.customWins + 1)
            }
        }

        if (st.levelFlips == 1) {
            val streak = s.curFirstStreak + 1
            s = s.copy(
                firstTryWins = s.firstTryWins + 1,
                curFirstStreak = streak,
                bestFirstStreak = max(s.bestFirstStreak, streak)
            )
        } else {
            s = s.copy(curFirstStreak = 0)
        }

        if (st.levelFlips >= 10) s = s.copy(stubbornWins = s.stubbornWins + 1)
        if (lvl.moving) s = s.copy(movingWins = s.movingWins + 1)
        if (lvl.material == "glass" || lvl.material == "ice") s = s.copy(slickWins = s.slickWins + 1)
        if (lvl.wind != null) s = s.copy(windWins = s.windWins + 1)
        if (lvl.gravityMul < 0.8f) s = s.copy(lowGWins = s.lowGWins + 1)
        if (lvl.blackHole != null) s = s.copy(blackHoleWins = s.blackHoleWins + 1)

        _uiState.update { it.copy(mode = GameMode.WON, save = s, earnedBoxOnWin = earnedBoxNow) }
        checkAchievements()
        persistAsync()

        val beatFinalLevel = st.playSource == PlaySource.CAMPAIGN && st.currentLevelIdx == LevelsCatalog.LEVELS.lastIndex
        viewModelScope.launch {
            delay(360)
            if (_uiState.value.mode == GameMode.WON) {
                _uiState.update {
                    it.copy(activeModal = if (beatFinalLevel) ActiveModal.CREDITS else ActiveModal.WIN)
                }
            }
        }
    }

    // ---- Achievements & Toasts ----

    private fun checkAchievements() {
        val newly = mutableListOf<AchievementDef>()
        var s = _uiState.value.save

        repeat(3) {
            for (ach in AchievementsCatalog.ACHIEVEMENTS) {
                if (ach.id in s.unlockedAchievements) continue
                val prog = ach.getProgress(s)
                if (prog.cur >= prog.max) {
                    val newAch = s.unlockedAchievements + ach.id
                    val newFoods = if (ach.rewardType == "food") s.unlockedFood + ach.rewardId else s.unlockedFood
                    val newPans = if (ach.rewardType == "pan") s.unlockedPan + ach.rewardId else s.unlockedPan
                    s = s.copy(unlockedAchievements = newAch, unlockedFood = newFoods, unlockedPan = newPans)
                    newly.add(ach)
                }
            }
        }
        if (newly.isNotEmpty()) {
            _uiState.update { it.copy(save = s) }
            newly.forEachIndexed { i, ach ->
                viewModelScope.launch {
                    delay(i * 620L)
                    sound.playAchievement()
                    val tid = toastIdCounter++
                    val item = ToastItem(tid, ach.secret, ach.title, ach.rewardName)
                    _uiState.update { it.copy(toasts = it.toasts + item) }
                    delay(3200L)
                    _uiState.update { it.copy(toasts = it.toasts.filterNot { t -> t.id == tid }) }
                }
            }
        }
    }

    // ---- Modals & Wardrobe ----

    fun openModal(modal: ActiveModal) {
        physics.cancelCharge()
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModals() {
        _uiState.update { st ->
            val nextModal = if (
                st.mode == GameMode.WON &&
                st.activeModal != ActiveModal.WIN &&
                st.activeModal != ActiveModal.CREDITS
            ) {
                ActiveModal.WIN
            } else {
                ActiveModal.NONE
            }
            st.copy(activeModal = nextModal)
        }
    }

    fun toggleUnlockAll() {
        _uiState.update { it.copy(save = it.save.copy(unlockAll = !it.save.unlockAll)) }
        persistAsync()
    }

    fun equipFood(id: String) {
        val st = _uiState.value
        if (id !in st.save.unlockedFood) return
        _uiState.update { it.copy(save = it.save.copy(equippedFood = id)) }
        if (physics.foodState == FoodState.ON_PAN) {
            physics.resetFoodToPan(SkinsCatalog.foodById(id))
        }
        persistAsync()
    }

    fun equipPan(id: String) {
        val st = _uiState.value
        if (id !in st.save.unlockedPan) return
        _uiState.update { it.copy(save = it.save.copy(equippedPan = id)) }
        persistAsync()
    }

    // ---- Spin Wheel Drop Box ----

    fun openDropBoxModal() {
        val s = _uiState.value.save
        val type = when {
            s.foodBoxes > 0 -> "food"
            s.panBoxes > 0 -> "pan"
            else -> return
        }
        val pool: List<Pair<String, String>> = if (type == "food") {
            val locked = SkinsCatalog.FOOD_SKINS.filter { it.src == "box" && it.id !in s.unlockedFood }
            (locked.ifEmpty { SkinsCatalog.FOOD_SKINS.filter { it.src == "box" } }).map { it.id to it.name }
        } else {
            val locked = SkinsCatalog.PAN_SKINS.filter { it.src == "box" && it.id !in s.unlockedPan }
            (locked.ifEmpty { SkinsCatalog.PAN_SKINS.filter { it.src == "box" } }).map { it.id to it.name }
        }
        val fallback = if (type == "food") SkinsCatalog.FOOD_SKINS.filter { it.src == "box" }.map { it.id to it.name }
        else SkinsCatalog.PAN_SKINS.filter { it.src == "box" }.map { it.id to it.name }

        val picks = pool.shuffled().take(min(8, pool.size)).toMutableList()
        while (picks.size < 6) picks.add(fallback[picks.size % fallback.size])

        physics.cancelCharge()
        wheelAngleState.floatValue = 0f
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.WHEEL,
                wheel = WheelUiState(
                    type = type,
                    itemIds = picks.map { p -> p.first },
                    itemNames = picks.map { p -> p.second },
                    spinning = false,
                    wonId = null,
                    wonName = null
                )
            )
        }
    }

    fun spinWheel() {
        val w = _uiState.value.wheel
        if (w.spinning || w.itemIds.isEmpty()) return

        _uiState.update { st ->
            val ns = if (w.type == "food") {
                st.save.copy(foodBoxes = max(0, st.save.foodBoxes - 1), wheelSpins = st.save.wheelSpins + 1)
            } else {
                st.save.copy(panBoxes = max(0, st.save.panBoxes - 1), wheelSpins = st.save.wheelSpins + 1)
            }
            st.copy(
                save = ns,
                earnedBoxOnWin = ns.totalBoxes > 0,
                wheel = st.wheel.copy(spinning = true, wonId = null, wonName = null)
            )
        }
        persistAsync()

        val n = w.itemIds.size
        val arc = (2.0 * PI / n).toFloat()
        val targetIdx = Random.nextInt(n)
        val wonId = w.itemIds[targetIdx]
        val wonName = w.itemNames[targetIdx]
        val targetCenter = targetIdx * arc + arc / 2f
        val extraSpins = (5 + Random.nextInt(3)) * (2.0 * PI).toFloat()
        val startAngle = wheelAngleState.floatValue
        val finalAngle = extraSpins + ((-PI / 2.0).toFloat() - targetCenter)
        val durationMs = 3400L

        viewModelScope.launch {
            val t0 = System.nanoTime()
            var lastWedge = -1
            while (true) {
                val elapsedMs = (System.nanoTime() - t0) / 1_000_000L
                val p = (elapsedMs.toFloat() / durationMs).coerceIn(0f, 1f)
                val ease = 1f - (1f - p).pow(4f)
                val curAngle = startAngle + (finalAngle - startAngle) * ease
                wheelAngleState.floatValue = curAngle

                val twoPi = (2.0 * PI).toFloat()
                val norm = ((((-PI / 2.0).toFloat() - curAngle) % twoPi) + twoPi) % twoPi
                val curWedge = floor(norm / arc).toInt()
                if (curWedge != lastWedge) {
                    lastWedge = curWedge
                    sound.playTick()
                }
                if (p >= 1f) break
                delay(16L)
            }
            sound.playWin()
            _uiState.update { st ->
                val ns = if (w.type == "food") {
                    st.save.copy(unlockedFood = st.save.unlockedFood + wonId)
                } else {
                    st.save.copy(unlockedPan = st.save.unlockedPan + wonId)
                }
                st.copy(
                    save = ns,
                    wheel = st.wheel.copy(spinning = false, wonId = wonId, wonName = wonName)
                )
            }
            checkAchievements()
            persistAsync()
        }
    }

    fun equipWheelRewardAndContinue() {
        val w = _uiState.value.wheel
        val id = w.wonId
        if (id != null) {
            if (w.type == "food") equipFood(id) else equipPan(id)
        }
        if (_uiState.value.save.totalBoxes > 0) {
            openDropBoxModal()
        } else {
            closeModals()
        }
    }

    // ---- Options & Audio ----

    fun toggleMute() {
        val next = !_uiState.value.save.muted
        val updatedSave = _uiState.value.save.copy(muted = next)
        syncAudioSettings(updatedSave)
        _uiState.update { it.copy(save = updatedSave) }
        persistAsync()
    }

    fun updateOptions(transform: (GameOptions) -> GameOptions) {
        val updatedSave = _uiState.value.save.copy(opts = transform(_uiState.value.save.opts))
        syncAudioSettings(updatedSave)
        _uiState.update { it.copy(save = updatedSave) }
        persistAsync()
    }

    fun previewFoodSound() {
        val f = SkinsCatalog.foodById(_uiState.value.save.equippedFood)
        sound.playImpact(0.75f, "normal", f.id, f.st, "food_soft", f.id)
    }

    fun previewModelSound() {
        val lvl = _uiState.value.activeLevel
        sound.playModelInteraction(LevelsCatalog.resolveSurfaceSound(lvl), LevelsCatalog.resolveModelKey(lvl), true)
    }

    fun previewChargeTick() {
        sound.playChargeTick(4)
    }

    fun previewUiSound() {
        sound.playTick()
    }

    fun deleteAllUserData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repo.clearAll()
            }
            val fresh = GameSaveState()
            syncAudioSettings(fresh)
            musicPlayer.setTrack("diner", 0, false)
            physics.clearEffects()
            physics.resetFoodToPan(SkinsCatalog.foodById(fresh.equippedFood))
            val tid = toastIdCounter++
            val confirmToast = ToastItem(tid, false, "All App Data Deleted", "Fresh start ready")
            _uiState.update {
                GameUiState(
                    mode = GameMode.MENU,
                    playSource = PlaySource.CAMPAIGN,
                    activeLevel = LevelsCatalog.LEVELS.first(),
                    currentLevelIdx = 0,
                    levelFlips = 0,
                    save = fresh,
                    activeModal = ActiveModal.NONE,
                    toasts = listOf(confirmToast)
                )
            }
            drawTick.longValue++
            delay(3200L)
            _uiState.update { st -> st.copy(toasts = st.toasts.filterNot { t -> t.id == tid }) }
        }
    }

    // ---- Custom Level Creator ----

    fun setCreatorTool(tool: CreatorTool) {
        _uiState.update { it.copy(creatorTool = tool) }
    }

    fun cycleCreatorMat() {
        val mats = listOf("normal", "ice", "bouncy")
        val next = mats[(mats.indexOf(_uiState.value.creatorMat) + 1) % mats.size]
        _uiState.update { it.copy(creatorMat = next) }
    }

    fun cycleCreatorEnv() {
        val envs = listOf("none", "wind", "lowg")
        val next = envs[(envs.indexOf(_uiState.value.creatorEnv) + 1) % envs.size]
        _uiState.update { it.copy(creatorEnv = next, save = it.save.copy(customEnv = next)) }
        persistAsync()
    }

    fun clearCreatorLevel() {
        _uiState.update {
            it.copy(
                creatorShapes = emptyList(),
                creatorPhoto = null,
                save = it.save.copy(customShapes = emptyList())
            )
        }
        persistAsync()
    }

    fun onCreatorPointerDown(wx: Float, wy: Float) {
        val st = _uiState.value
        if (st.mode != GameMode.CREATOR) return
        if (st.creatorTool == CreatorTool.ERASE) {
            val kept = st.creatorShapes.filterNot { s ->
                val minX = s.poly.minOf { it.x } - 10f
                val maxX = s.poly.maxOf { it.x } + 10f
                val minY = s.poly.minOf { it.y } - 10f
                val maxY = s.poly.maxOf { it.y } + 10f
                wx in minX..maxX && wy in minY..maxY
            }
            _uiState.update { it.copy(creatorShapes = kept, save = it.save.copy(customShapes = kept)) }
            persistAsync()
            return
        }
        _uiState.update { it.copy(creatorDrag = CreatorDragState(wx, wy, wx, wy)) }
    }

    fun onCreatorPointerMove(wx: Float, wy: Float) {
        val drag = _uiState.value.creatorDrag ?: return
        _uiState.update { it.copy(creatorDrag = drag.copy(x2 = wx, y2 = wy)) }
    }

    fun onCreatorPointerUp() {
        val st = _uiState.value
        val drag = st.creatorDrag ?: return
        _uiState.update { it.copy(creatorDrag = null) }
        if (hypot(drag.x2 - drag.x1, drag.y2 - drag.y1) <= 12f) return

        val shape = when (st.creatorTool) {
            CreatorTool.BLOCK -> {
                val bx = min(drag.x1, drag.x2)
                val by = min(drag.y1, drag.y2)
                val bw = max(14f, abs(drag.x2 - drag.x1))
                val bh = max(12f, abs(drag.y2 - drag.y1))
                CreatorShape("block", boxPoly(bx, by, bw, bh), st.creatorMat)
            }
            CreatorTool.LINE -> {
                val ang = atan2(drag.y2 - drag.y1, drag.x2 - drag.x1)
                val len = hypot(drag.x2 - drag.x1, drag.y2 - drag.y1)
                val mx = (drag.x1 + drag.x2) / 2f
                val my = (drag.y1 + drag.y2) / 2f
                CreatorShape("line", rotatedBoxPoly(mx - len / 2f, my - 6f, len, 12f, mx, my, ang), st.creatorMat)
            }
            CreatorTool.ERASE -> return
        }
        val updated = st.creatorShapes + shape
        _uiState.update { it.copy(creatorShapes = updated, save = it.save.copy(customShapes = updated)) }
        persistAsync()
    }

    fun loadCreatorPhoto(uri: Uri) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                try {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                } catch (_: Throwable) {
                    null
                }
            }
            if (bmp != null) {
                _uiState.update {
                    it.copy(
                        creatorPhoto = bmp,
                        save = it.save.copy(photoUploads = it.save.photoUploads + 1)
                    )
                }
                checkAchievements()
                persistAsync()
            }
        }
    }

    private fun persistAsync() {
        val snapshot = _uiState.value.save
        viewModelScope.launch(Dispatchers.IO) {
            repo.save(snapshot)
        }
    }
}
