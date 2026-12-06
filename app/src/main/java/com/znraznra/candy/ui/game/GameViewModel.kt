package com.znraznra.candy.ui.game

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.znraznra.candy.data.database.AppDatabase
import com.znraznra.candy.data.entity.AchievementEntity
import com.znraznra.candy.data.entity.DailyLoginEntity
import com.znraznra.candy.data.entity.DailyPuzzleEntity
import com.znraznra.candy.data.entity.GameScoreEntity
import com.znraznra.candy.data.repository.CandyRepository
import com.znraznra.candy.ui.theme.CandyPalettes
import com.znraznra.candy.ui.theme.CandyParlorPalette
import com.znraznra.candy.ui.theme.ParlorThemeId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppScreen {
    MENU,
    GAME,
    SCORES,
    CALENDAR,
    SETTINGS
}

data class DailyCalendarReward(
    val day: Int,
    val title: String,
    val rewardSummary: String,
    val mallets: Int = 0,
    val shuffles: Int = 0,
    val extras: Int = 0,
    val striped: Int = 0,
    val wrapped: Int = 0,
    val rainbow: Int = 0
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("candy_parlor_prefs", Context.MODE_PRIVATE)
    private val repository = CandyRepository(AppDatabase.getDatabase(application).candyDao())
    val audioManager = CandyAudioManager()

    val topScores: StateFlow<List<GameScoreEntity>> = repository.topScores.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recentDailyPuzzles: StateFlow<List<DailyPuzzleEntity>> = repository.recentDailyPuzzles.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val dailyLoginStatus: StateFlow<DailyLoginEntity> = repository.dailyLoginStatus
        .map { it ?: DailyLoginEntity() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyLoginEntity()
        )

    var currentScreen by mutableStateOf(AppScreen.MENU)
        private set

    var selectedThemeId by mutableStateOf(loadInitialTheme())
        private set

    val activePalette: CandyParlorPalette
        get() = CandyPalettes.byId(selectedThemeId)

    var bgmEnabled by mutableStateOf(prefs.getBoolean("bgm_enabled", true))
        private set

    var soundEnabled by mutableStateOf(prefs.getBoolean("sound_enabled", true))
        private set

    var hapticsEnabled by mutableStateOf(prefs.getBoolean("haptics_enabled", true))
        private set

    var colorBlindMode by mutableStateOf(prefs.getBoolean("color_blind_mode", false))
        private set

    var reducedMotion by mutableStateOf(prefs.getBoolean("reduced_motion", false))
        private set

    var highContrastOutlines by mutableStateOf(prefs.getBoolean("high_contrast_outlines", false))
        private set

    var preferredGridSize by mutableIntStateOf(prefs.getInt("cruncher_grid_size", 6).coerceIn(6, 7))
        private set

    var unlockedToastTitle by mutableStateOf<String?>(null)
        private set

    val engine = GameEngine()

    val calendarRewards = listOf(
        DailyCalendarReward(1, "Mallet Kit", "+2 Mallets", mallets = 2),
        DailyCalendarReward(2, "Sugar Swirl", "+2 Shuffles", shuffles = 2),
        DailyCalendarReward(3, "Striped Treat", "+1 Striped Candy", striped = 1),
        DailyCalendarReward(4, "Time & Moves", "+2 Extra Boosts", extras = 2),
        DailyCalendarReward(5, "Bonbon Box", "+1 Wrapped Bonbon", wrapped = 1, mallets = 1),
        DailyCalendarReward(6, "Baker's Pack", "+2 Mallets & +2 Shuffles", mallets = 2, shuffles = 2),
        DailyCalendarReward(7, "Royal Truffle", "+1 Rainbow Truffle & Bundle", mallets = 2, shuffles = 1, striped = 1, rainbow = 1)
    )

    private val defaultAchievements = listOf(
        AchievementEntity("first_crunch", "Sweet Beginning", "Crunch your first full line of matching candies"),
        AchievementEntity("yummy_cluster", "Double Line Chef", "Crunch 2 lines in a single slide"),
        AchievementEntity("bonbon_master", "Master Cruncher", "Crunch 10 total lines in a session"),
        AchievementEntity("rainbow_truffle", "Wildcard Magic", "Complete a line using a Rainbow Truffle wildcard"),
        AchievementEntity("high_roller", "Parlor VIP", "Reach 5,000 points in one session"),
        AchievementEntity("clean_tray", "Licorice Buster", "Blast away a Black Licorice blocker"),
        AchievementEntity("daily_baker", "Daily Confectioner", "Complete a Daily Puzzle Challenge"),
        AchievementEntity("sugar_fever", "Sugar Rush Fever", "Hit a 3x multiplier in Timed Sugar Rush")
    )

    init {
        audioManager.sfxEnabled = soundEnabled
        audioManager.updateBgmEnabled(bgmEnabled)
        seedAchievementsIfNeeded()
        startGameLoops()
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }

    private fun loadInitialTheme(): ParlorThemeId {
        val saved = prefs.getString("theme_id", ParlorThemeId.PASTEL_MACARON.name)
        return ParlorThemeId.entries.firstOrNull { it.name == saved } ?: ParlorThemeId.PASTEL_MACARON
    }

    private fun seedAchievementsIfNeeded() {
        viewModelScope.launch {
            val existing = repository.achievements.first()
            val existingIds = existing.map { it.id }.toSet()
            defaultAchievements.forEach { def ->
                if (def.id !in existingIds) {
                    repository.upsertAchievement(def)
                }
            }
        }
    }

    private fun startGameLoops() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (currentScreen == AppScreen.GAME) {
                    val ended = engine.tickTimerSecond()
                    if (ended) {
                        recordFinishedSession()
                    }
                }
            }
        }
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun canClaimTodayBonus(status: DailyLoginEntity): Boolean =
        status.lastClaimDateKey != todayDateKey()

    fun claimDailyLoginBonus() {
        val today = todayDateKey()
        viewModelScope.launch {
            val current = repository.getDailyLoginStatus()
            if (current.lastClaimDateKey == today) return@launch

            val nextDay = if (current.streakDay >= 7) 1 else current.streakDay + 1
            val reward = calendarRewards[(nextDay - 1).coerceIn(0, 6)]

            val updated = current.copy(
                streakDay = nextDay,
                lastClaimDateKey = today,
                totalDaysClaimed = current.totalDaysClaimed + 1,
                pantryMallets = current.pantryMallets + reward.mallets,
                pantryShuffles = current.pantryShuffles + reward.shuffles,
                pantryExtras = current.pantryExtras + reward.extras,
                pantryStripedStarters = current.pantryStripedStarters + reward.striped,
                pantryWrappedStarters = current.pantryWrappedStarters + reward.wrapped,
                pantryRainbowStarters = current.pantryRainbowStarters + reward.rainbow
            )
            repository.upsertDailyLoginStatus(updated)
            audioManager.playRewardClaim()
            unlockedToastTitle = "Day $nextDay Claimed: ${reward.rewardSummary}!"
        }
    }

    fun selectTheme(themeId: ParlorThemeId) {
        selectedThemeId = themeId
        prefs.edit().putString("theme_id", themeId.name).apply()
        audioManager.playButtonTap()
    }

    fun randomizeTheme() {
        val others = ParlorThemeId.entries.filter { it != selectedThemeId }
        selectTheme(others.random())
    }

    fun setBgm(enabled: Boolean) {
        bgmEnabled = enabled
        audioManager.updateBgmEnabled(enabled)
        prefs.edit().putBoolean("bgm_enabled", enabled).apply()
    }

    fun setSound(enabled: Boolean) {
        soundEnabled = enabled
        audioManager.sfxEnabled = enabled
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
        if (enabled) audioManager.playButtonTap()
    }

    fun setHaptics(enabled: Boolean) {
        hapticsEnabled = enabled
        prefs.edit().putBoolean("haptics_enabled", enabled).apply()
    }

    fun setColorBlind(enabled: Boolean) {
        colorBlindMode = enabled
        prefs.edit().putBoolean("color_blind_mode", enabled).apply()
    }

    fun setReducedMotionEnabled(enabled: Boolean) {
        reducedMotion = enabled
        prefs.edit().putBoolean("reduced_motion", enabled).apply()
    }

    fun setHighContrast(enabled: Boolean) {
        highContrastOutlines = enabled
        prefs.edit().putBoolean("high_contrast_outlines", enabled).apply()
    }

    fun setGridSize(size: Int) {
        preferredGridSize = size.coerceIn(6, 7)
        prefs.edit().putInt("cruncher_grid_size", preferredGridSize).apply()
    }

    fun startGame(mode: GameMode) {
        audioManager.playButtonTap()
        viewModelScope.launch {
            val pantry = repository.getDailyLoginStatus()
            val takeMallets = pantry.pantryMallets.coerceAtMost(2)
            val takeShuffles = pantry.pantryShuffles.coerceAtMost(1)
            val takeExtras = pantry.pantryExtras.coerceAtMost(1)
            val takeStriped = pantry.pantryStripedStarters.coerceAtMost(1)
            val takeWrapped = pantry.pantryWrappedStarters.coerceAtMost(1)
            val takeRainbow = pantry.pantryRainbowStarters.coerceAtMost(1)

            if (takeMallets + takeShuffles + takeExtras + takeStriped + takeWrapped + takeRainbow > 0) {
                repository.upsertDailyLoginStatus(
                    pantry.copy(
                        pantryMallets = (pantry.pantryMallets - takeMallets).coerceAtLeast(0),
                        pantryShuffles = (pantry.pantryShuffles - takeShuffles).coerceAtLeast(0),
                        pantryExtras = (pantry.pantryExtras - takeExtras).coerceAtLeast(0),
                        pantryStripedStarters = (pantry.pantryStripedStarters - takeStriped).coerceAtLeast(0),
                        pantryWrappedStarters = (pantry.pantryWrappedStarters - takeWrapped).coerceAtLeast(0),
                        pantryRainbowStarters = (pantry.pantryRainbowStarters - takeRainbow).coerceAtLeast(0)
                    )
                )
            }

            engine.startNewSession(
                selectedMode = mode,
                preferredGridSize = preferredGridSize,
                bonusMallets = takeMallets,
                bonusShuffles = takeShuffles,
                bonusExtras = takeExtras,
                stripedStarters = takeStriped,
                wrappedStarters = takeWrapped,
                rainbowStarters = takeRainbow
            )
            currentScreen = AppScreen.GAME
        }
    }

    fun navigateTo(screen: AppScreen) {
        audioManager.playButtonTap()
        if (currentScreen == AppScreen.GAME && screen != AppScreen.GAME && engine.score > 0) {
            recordFinishedSession()
        }
        currentScreen = screen
    }

    fun handleTapCandy(row: Int, col: Int): CrunchOutcome? {
        val outcome = engine.tapCandy(row, col) ?: return null
        if (outcome.linesCleared > 0) {
            if (outcome.triggeredSpecial || outcome.linesCleared >= 2) {
                audioManager.playPowerBlast()
            } else {
                audioManager.playCrunch(outcome.crunchedCount, engine.comboStreak)
            }
        } else if (outcome.didSlide) {
            audioManager.playSlide()
        }
        if (outcome.stageClearedNow) {
            audioManager.playVictory()
            recordFinishedSession()
        } else if (outcome.gameOverNow) {
            recordFinishedSession()
        }
        if (outcome.unlockedAchievementIds.isNotEmpty()) {
            unlockAchievements(outcome.unlockedAchievementIds)
        }
        return outcome
    }

    fun recordFinishedSession() {
        if (engine.score <= 0) return
        val modeTitle = engine.mode.title
        val finalScore = engine.score
        val maxCombo = engine.linesClearedSession.coerceAtLeast(engine.maxLinesInSingleMove)
        val stars = engine.currentStars().coerceAtLeast(1)
        val gridSize = engine.rows
        val levelReached = engine.level
        val dateKey = engine.dailyDateKey
        val solvedDaily = engine.mode == GameMode.DAILY && engine.isStageCleared

        viewModelScope.launch {
            repository.insertScore(
                GameScoreEntity(
                    mode = modeTitle,
                    score = finalScore,
                    maxCombo = maxCombo,
                    stars = stars,
                    gridSize = gridSize,
                    levelReached = levelReached
                )
            )
            if (engine.mode == GameMode.DAILY) {
                val prev = repository.getDailyPuzzle(dateKey)
                val best = maxOf(prev?.bestScore ?: 0, finalScore)
                val bestStars = maxOf(prev?.stars ?: 0, if (solvedDaily) stars else 0)
                repository.upsertDailyPuzzle(
                    DailyPuzzleEntity(
                        dateKey = dateKey,
                        isSolved = (prev?.isSolved == true) || solvedDaily,
                        stars = bestStars,
                        bestScore = best
                    )
                )
            }
        }
    }

    private fun unlockAchievements(ids: List<String>) {
        viewModelScope.launch {
            val current = repository.achievements.first()
            val byId = current.associateBy { it.id }
            ids.forEach { id ->
                val existing = byId[id] ?: defaultAchievements.firstOrNull { it.id == id }
                if (existing != null && !existing.isUnlocked) {
                    repository.upsertAchievement(
                        existing.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis())
                    )
                    unlockedToastTitle = "Trophy Unlocked: ${existing.title}"
                }
            }
        }
    }

    fun clearAchievementToast() {
        unlockedToastTitle = null
    }

    fun resetAllStats() {
        viewModelScope.launch {
            repository.resetAllData()
        }
    }
}
