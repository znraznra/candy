package com.znraznra.candy.ui.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.znraznra.candy.ui.components.CandyFlavor
import com.znraznra.candy.ui.components.SpecialPower
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class GameMode(val title: String, val tagline: String) {
    CLASSIC("Classic Arcade", "Slide lines of 6 before the fuse burns out"),
    TIMED("Timed Sugar Rush", "75s licorice fuse blitz with multipliers"),
    ENDLESS("Endless Relaxation", "Cozy zero-timer candy sliding parlor"),
    DAILY("Daily Puzzle Challenge", "Today's curated 6x6 confection puzzle")
}

enum class ActiveBooster {
    NONE,
    MALLET
}

data class CandyItem(
    val id: Long,
    val flavor: CandyFlavor,
    val power: SpecialPower = SpecialPower.NONE,
    var offsetRow: Float = 0f,
    var offsetCol: Float = 0f,
    var bouncePhase: Float = 0f
)

data class CandyParticle(
    val xNorm: Float,
    val yNorm: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val isStar: Boolean,
    var age: Float = 0f,
    val lifetime: Float = 0.62f
)

data class FloatingScorePopup(
    val xNorm: Float,
    val yNorm: Float,
    val text: String,
    val color: Color,
    var age: Float = 0f,
    val lifetime: Float = 0.85f
)

data class CrunchOutcome(
    val didSlide: Boolean,
    val linesCleared: Int,
    val crunchedCount: Int,
    val pointsAwarded: Int,
    val comboLabel: String,
    val triggeredSpecial: Boolean,
    val stageClearedNow: Boolean,
    val gameOverNow: Boolean,
    val unlockedAchievementIds: List<String>
)

/**
 * Super Candy Cruncher core puzzle engine:
 * - 6x6 (or 7x7) board with one open empty space.
 * - Slide any candy (or segment of candies) in the same row or column toward the empty space.
 * - Complete an entire horizontal row or vertical column of matching candies to crunch it!
 * - Rainbow Sprinkle Truffles act as Wildcards matching any candy flavor.
 * - Black Licorice Coils are unmatchable obstacles that must be slid around or blasted with power-candies/Mallet.
 * - Red Licorice Fuse Timer burns down in Classic Arcade & Timed Sugar Rush.
 */
class GameEngine {
    var mode by mutableStateOf(GameMode.CLASSIC)
        private set

    var rows by mutableIntStateOf(6)
        private set
    var cols by mutableIntStateOf(6)
        private set

    var grid: Array<Array<CandyItem?>> = Array(6) { Array(6) { null } }
        private set

    var emptyRow by mutableIntStateOf(3)
        private set
    var emptyCol by mutableIntStateOf(4)
        private set

    var gridVersion by mutableIntStateOf(0)
        private set

    var score by mutableIntStateOf(0)
        private set

    var level by mutableIntStateOf(1)
        private set

    var linesToGo by mutableIntStateOf(3)
        private set

    var linesClearedSession by mutableIntStateOf(0)
        private set

    var movesLeft by mutableIntStateOf(40)
        private set

    var timeLeftSeconds by mutableIntStateOf(80)
        private set

    var maxTimeSeconds by mutableIntStateOf(80)
        private set

    var comboStreak by mutableIntStateOf(0)
        private set

    var feverMultiplier by mutableIntStateOf(1)
        private set

    var maxLinesInSingleMove by mutableIntStateOf(0)
        private set

    var currentComboLabel by mutableStateOf("")
        private set

    var comboBannerToken by mutableIntStateOf(0)
        private set

    var star1Target by mutableIntStateOf(1500)
        private set
    var star2Target by mutableIntStateOf(2800)
        private set
    var star3Target by mutableIntStateOf(4200)
        private set

    var isStageCleared by mutableStateOf(false)
        private set

    var isGameOver by mutableStateOf(false)
        private set

    var isPaused by mutableStateOf(false)
        private set

    var activeBooster by mutableStateOf(ActiveBooster.NONE)
        private set

    var malletCharges by mutableIntStateOf(3)
        private set
    var shuffleCharges by mutableIntStateOf(2)
        private set
    var extraCharges by mutableIntStateOf(1)
        private set

    var selectedCluster by mutableStateOf<Set<Pair<Int, Int>>>(emptySet())
        private set

    var emptyPulseToken by mutableIntStateOf(0)
        private set

    var boardTiltX by mutableFloatStateOf(0f)
        private set
    var boardTiltY by mutableFloatStateOf(0f)
        private set

    val particles = mutableStateListOf<CandyParticle>()
    val floatingPopups = mutableStateListOf<FloatingScorePopup>()

    var dailyDateKey by mutableStateOf("")
        private set

    private var activeAssortment: List<CandyFlavor> = listOf(
        CandyFlavor.GRAPE_CLUSTER,
        CandyFlavor.CANDY_CORN,
        CandyFlavor.CHERRY_BEAN
    )
    private var rng: Random = Random.Default
    private var nextId = 1000L
    private var totalLinesLifetime = 0
    private var totalLicoriceCleared = 0

    private val regularFlavors = CandyFlavor.entries.filter { it != CandyFlavor.LICORICE_COIL }

    fun startNewSession(
        selectedMode: GameMode,
        preferredGridSize: Int = 6,
        startLevel: Int = 1,
        carryScore: Int = 0,
        bonusMallets: Int = 0,
        bonusShuffles: Int = 0,
        bonusExtras: Int = 0,
        stripedStarters: Int = 0,
        wrappedStarters: Int = 0,
        rainbowStarters: Int = 0
    ) {
        mode = selectedMode
        level = startLevel
        score = carryScore
        comboStreak = 0
        feverMultiplier = 1
        currentComboLabel = ""
        isStageCleared = false
        isGameOver = false
        isPaused = false
        activeBooster = ActiveBooster.NONE
        selectedCluster = emptySet()
        particles.clear()
        floatingPopups.clear()

        if (startLevel == 1) {
            malletCharges = 3 + bonusMallets
            shuffleCharges = 2 + bonusShuffles
            extraCharges = 1 + bonusExtras
            maxLinesInSingleMove = 0
            linesClearedSession = 0
        }

        val size = when (selectedMode) {
            GameMode.DAILY -> 6
            else -> preferredGridSize.coerceIn(6, 7)
        }
        rows = size
        cols = size

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        dailyDateKey = dateFormat.format(Date())

        rng = if (selectedMode == GameMode.DAILY) {
            Random(dailyDateKey.hashCode().toLong())
        } else {
            Random(System.nanoTime())
        }

        activeAssortment = pickAssortment(selectedMode, startLevel, rng)
        setupTargets(selectedMode, startLevel, carryScore)

        linesToGo = when (selectedMode) {
            GameMode.CLASSIC -> when (startLevel) {
                1 -> 3
                2 -> 4
                3 -> 4
                4 -> 5
                5 -> 5
                else -> (5 + (startLevel - 5) / 2).coerceAtMost(8)
            }
            GameMode.DAILY -> 4
            GameMode.TIMED, GameMode.ENDLESS -> 0
        }

        movesLeft = when (selectedMode) {
            GameMode.DAILY -> 45
            else -> 999
        }

        val timerSecs = when (selectedMode) {
            GameMode.CLASSIC -> (80 + (startLevel - 1) * 5).coerceAtMost(110)
            GameMode.TIMED -> 75
            else -> 0
        }
        maxTimeSeconds = timerSecs
        timeLeftSeconds = timerSecs

        populateBoard(licoriceCount = targetLicoriceCount(selectedMode, startLevel))
        if (startLevel == 1) {
            placeStarterPowerCandies(stripedStarters, wrappedStarters, rainbowStarters)
        }
        ensureSolvableBoard()
        gridVersion++
    }

    fun nextClassicStage() {
        startNewSession(
            selectedMode = GameMode.CLASSIC,
            preferredGridSize = rows,
            startLevel = level + 1,
            carryScore = score
        )
    }

    fun togglePause() {
        if (!isGameOver && !isStageCleared) {
            isPaused = !isPaused
        }
    }

    fun toggleMalletBooster() {
        if (isPaused || isGameOver || isStageCleared) return
        if (activeBooster == ActiveBooster.MALLET) {
            activeBooster = ActiveBooster.NONE
        } else if (malletCharges > 0) {
            activeBooster = ActiveBooster.MALLET
        }
    }

    fun useShuffleBooster(): Boolean {
        if (isPaused || isGameOver || isStageCleared || shuffleCharges <= 0) return false
        shuffleCharges--
        shuffleRemainingCandies()
        return true
    }

    fun useExtraBooster(): Boolean {
        if (isPaused || isGameOver || isStageCleared || extraCharges <= 0) return false
        extraCharges--
        when (mode) {
            GameMode.CLASSIC, GameMode.TIMED -> {
                timeLeftSeconds += 15
                if (timeLeftSeconds > maxTimeSeconds) maxTimeSeconds = timeLeftSeconds
            }
            GameMode.DAILY -> movesLeft += 10
            GameMode.ENDLESS -> spawnHelpfulRainbowWildcard()
        }
        gridVersion++
        return true
    }

    fun tickTimerSecond(): Boolean {
        val usesTimer = mode == GameMode.CLASSIC || mode == GameMode.TIMED
        if (!usesTimer || isPaused || isGameOver || isStageCleared) return false
        if (timeLeftSeconds > 0) {
            timeLeftSeconds--
            if (timeLeftSeconds <= 0) {
                isGameOver = true
                return true
            }
        }
        return false
    }

    fun canSlideCell(row: Int, col: Int): Boolean {
        if (row !in 0 until rows || col !in 0 until cols) return false
        if (row == emptyRow && col == emptyCol) return false
        return row == emptyRow || col == emptyCol
    }

    fun updatePressPreview(row: Int?, col: Int?, normX: Float = 0.5f, normY: Float = 0.5f) {
        if (row == null || col == null || isPaused || isGameOver || isStageCleared) {
            selectedCluster = emptySet()
            boardTiltX = 0f
            boardTiltY = 0f
            return
        }
        boardTiltY = (normX - 0.5f) * 5.0f
        boardTiltX = -(normY - 0.5f) * 5.0f

        val tapped = grid.getOrNull(row)?.getOrNull(col)
        if (tapped == null) {
            selectedCluster = emptySet()
            return
        }
        if (activeBooster == ActiveBooster.MALLET) {
            selectedCluster = setOf(row to col)
            return
        }
        selectedCluster = slideSegmentCells(row, col)
    }

    private fun slideSegmentCells(row: Int, col: Int): Set<Pair<Int, Int>> {
        if (!canSlideCell(row, col)) return emptySet()
        val cells = mutableSetOf<Pair<Int, Int>>()
        if (row == emptyRow) {
            val step = if (col > emptyCol) 1 else -1
            var c = emptyCol + step
            while (true) {
                cells.add(row to c)
                if (c == col) break
                c += step
            }
        } else if (col == emptyCol) {
            val step = if (row > emptyRow) 1 else -1
            var r = emptyRow + step
            while (true) {
                cells.add(r to col)
                if (r == row) break
                r += step
            }
        }
        return cells
    }

    /**
     * Handles either a Mallet booster tap OR sliding the candy/segment at (row, col)
     * into the board's empty slot, then evaluates completed horizontal/vertical lines.
     */
    fun tapCandy(row: Int, col: Int): CrunchOutcome? {
        if (isPaused || isGameOver || isStageCleared) return null
        if (row !in 0 until rows || col !in 0 until cols) return null

        val useMallet = activeBooster == ActiveBooster.MALLET && malletCharges > 0
        if (useMallet) {
            val target = grid[row][col] ?: return null
            malletCharges--
            activeBooster = ActiveBooster.NONE
            if (target.flavor == CandyFlavor.LICORICE_COIL) {
                totalLicoriceCleared++
            }
            val bestFlavor = mostAbundantFlavor()
            grid[row][col] = CandyItem(
                id = nextId++,
                flavor = bestFlavor,
                power = SpecialPower.RAINBOW_TRUFFLE,
                bouncePhase = 1f
            )
            spawnBurstEffects(setOf(row to col), row, col, 150)
            score += 150

            val malletOutcome = resolveMatchedLinesAfterMove(didSlide = false, isMalletTurn = true)
            gridVersion++
            return malletOutcome
        }

        if (!canSlideCell(row, col)) {
            selectedCluster = emptySet()
            emptyPulseToken++
            gridVersion++
            return null
        }

        // Slide candies along the row or column toward (emptyRow, emptyCol)
        if (row == emptyRow) {
            val step = if (col > emptyCol) 1 else -1
            var c = emptyCol
            while (c != col) {
                val srcC = c + step
                val item = grid[row][srcC]
                if (item != null) {
                    item.offsetCol += step.toFloat()
                    item.bouncePhase = 0.7f
                }
                grid[row][c] = item
                c = srcC
            }
            grid[row][col] = null
            emptyCol = col
        } else {
            val step = if (row > emptyRow) 1 else -1
            var r = emptyRow
            while (r != row) {
                val srcR = r + step
                val item = grid[srcR][col]
                if (item != null) {
                    item.offsetRow += step.toFloat()
                    item.bouncePhase = 0.7f
                }
                grid[r][col] = item
                r = srcR
            }
            grid[row][col] = null
            emptyRow = row
        }

        if (mode == GameMode.DAILY) {
            movesLeft = (movesLeft - 1).coerceAtLeast(0)
        }

        val outcome = resolveMatchedLinesAfterMove(didSlide = true, isMalletTurn = false)

        selectedCluster = emptySet()
        boardTiltX = 0f
        boardTiltY = 0f
        gridVersion++
        return outcome
    }

    private fun resolveMatchedLinesAfterMove(didSlide: Boolean, isMalletTurn: Boolean): CrunchOutcome {
        var totalLinesThisTurn = 0
        var totalCandiesThisTurn = 0
        var totalPointsThisTurn = 0
        var anySpecialTriggered = false
        var wildcardUsed = false
        var lastCenterR = rows / 2
        var lastCenterC = cols / 2

        var wave = 0
        while (wave < 4) {
            val matchedRows = mutableListOf<Int>()
            val matchedCols = mutableListOf<Int>()

            for (r in 0 until rows) {
                if (isLineMatching((0 until cols).map { c -> grid[r][c] })) {
                    matchedRows.add(r)
                }
            }
            for (c in 0 until cols) {
                if (isLineMatching((0 until rows).map { r -> grid[r][c] })) {
                    matchedCols.add(c)
                }
            }

            val lineCount = matchedRows.size + matchedCols.size
            if (lineCount == 0) break

            wave++
            totalLinesThisTurn += lineCount

            val baseLineCells = mutableSetOf<Pair<Int, Int>>()
            matchedRows.forEach { r ->
                for (c in 0 until cols) baseLineCells.add(r to c)
            }
            matchedCols.forEach { c ->
                for (r in 0 until rows) baseLineCells.add(r to c)
            }

            if (baseLineCells.any { (r, c) -> grid[r][c]?.power == SpecialPower.RAINBOW_TRUFFLE }) {
                wildcardUsed = true
            }

            val expandedCells = expandLineSpecialPowers(baseLineCells)
            if (expandedCells.size > baseLineCells.size ||
                baseLineCells.any { (r, c) ->
                    val p = grid[r][c]?.power ?: SpecialPower.NONE
                    p != SpecialPower.NONE && p != SpecialPower.RAINBOW_TRUFFLE
                }
            ) {
                anySpecialTriggered = true
            }

            lastCenterR = matchedRows.firstOrNull() ?: (rows / 2)
            lastCenterC = matchedCols.firstOrNull() ?: (cols / 2)

            comboStreak++
            if (mode == GameMode.TIMED) {
                feverMultiplier = when {
                    comboStreak >= 5 -> 4
                    comboStreak >= 3 -> 3
                    comboStreak >= 2 -> 2
                    else -> 1
                }
                val bonusSecs = lineCount * 6
                timeLeftSeconds += bonusSecs
                if (timeLeftSeconds > maxTimeSeconds) maxTimeSeconds = timeLeftSeconds
            } else {
                feverMultiplier = 1
            }

            val wavePoints = (lineCount * 350 * lineCount +
                (expandedCells.size - baseLineCells.size) * 40 +
                (if (wildcardUsed) 120 else 0) +
                (wave - 1) * 200) * feverMultiplier
            score += wavePoints
            totalPointsThisTurn += wavePoints
            totalCandiesThisTurn += expandedCells.size

            spawnBurstEffects(expandedCells, lastCenterR, lastCenterC, wavePoints)

            // Replace cleared cells with new candies (preserving the 1 empty space)
            for ((r, c) in expandedCells) {
                val existing = grid[r][c]
                if (existing?.flavor == CandyFlavor.LICORICE_COIL) {
                    totalLicoriceCleared++
                }
                grid[r][c] = null
            }

            // Pick special gift candy when clearing 2+ lines simultaneously!
            val giftCell = if (lineCount >= 2) expandedCells.firstOrNull() else null
            for ((r, c) in expandedCells) {
                if (r == emptyRow && c == emptyCol) continue
                val spawnPower = when {
                    giftCell != null && r == giftCell.first && c == giftCell.second ->
                        if (rng.nextBoolean()) SpecialPower.WRAPPED_BOMB else SpecialPower.RAINBOW_TRUFFLE
                    else -> rollRefillPower()
                }
                val flavor = pickRefillFlavorAvoidingInstantLicorice(r, c)
                grid[r][c] = CandyItem(
                    id = nextId++,
                    flavor = flavor,
                    power = spawnPower,
                    offsetRow = -0.85f,
                    bouncePhase = 1f
                )
            }
        }

        if (totalLinesThisTurn > 0) {
            linesClearedSession += totalLinesThisTurn
            totalLinesLifetime += totalLinesThisTurn
            if (totalLinesThisTurn > maxLinesInSingleMove) {
                maxLinesInSingleMove = totalLinesThisTurn
            }
            if (mode == GameMode.CLASSIC || mode == GameMode.DAILY) {
                linesToGo = (linesToGo - totalLinesThisTurn).coerceAtLeast(0)
            }

            val label = when {
                totalLinesThisTurn >= 3 || wave >= 3 -> "Master Baker!"
                totalLinesThisTurn == 2 || anySpecialTriggered -> "Bonbon Blast!"
                comboStreak >= 4 -> "Sugar Rush!"
                comboStreak == 3 -> "Yummy!"
                comboStreak == 2 -> "Sweet!"
                else -> "Tasty!"
            }
            currentComboLabel = label
            comboBannerToken++
        } else if (didSlide && !isMalletTurn) {
            // Sliding without completing a line resets timed fever streak only gradually; keep gentle
            if (comboStreak > 0 && mode == GameMode.TIMED) {
                comboStreak = (comboStreak - 1).coerceAtLeast(0)
                feverMultiplier = when {
                    comboStreak >= 5 -> 4
                    comboStreak >= 3 -> 3
                    comboStreak >= 2 -> 2
                    else -> 1
                }
            }
        }

        ensureSolvableBoard()
        evaluateBoardCompletion()

        val achievements = collectAchievements(
            linesThisMove = totalLinesThisTurn,
            wildcardUsed = wildcardUsed,
            licoriceCleared = totalLicoriceCleared > 0
        )

        return CrunchOutcome(
            didSlide = didSlide,
            linesCleared = totalLinesThisTurn,
            crunchedCount = totalCandiesThisTurn,
            pointsAwarded = totalPointsThisTurn,
            comboLabel = if (totalLinesThisTurn > 0) currentComboLabel else "",
            triggeredSpecial = anySpecialTriggered,
            stageClearedNow = isStageCleared,
            gameOverNow = isGameOver,
            unlockedAchievementIds = achievements
        )
    }

    private fun evaluateBoardCompletion() {
        when (mode) {
            GameMode.CLASSIC -> {
                if (linesToGo <= 0) {
                    val timeBonus = timeLeftSeconds * 25
                    if (timeBonus > 0) {
                        score += timeBonus
                        floatingPopups.add(
                            FloatingScorePopup(
                                xNorm = 0.5f,
                                yNorm = 0.45f,
                                text = "Time +$timeBonus!",
                                color = Color(0xFFFFD54F)
                            )
                        )
                    }
                    isStageCleared = true
                } else if (timeLeftSeconds <= 0) {
                    isGameOver = true
                }
            }
            GameMode.DAILY -> {
                if (linesToGo <= 0) {
                    val moveBonus = movesLeft * 40
                    if (moveBonus > 0) {
                        score += moveBonus
                        floatingPopups.add(
                            FloatingScorePopup(
                                xNorm = 0.5f,
                                yNorm = 0.45f,
                                text = "Moves +$moveBonus!",
                                color = Color(0xFFFFD54F)
                            )
                        )
                    }
                    isStageCleared = true
                } else if (movesLeft <= 0) {
                    isGameOver = true
                }
            }
            GameMode.TIMED -> {
                if (timeLeftSeconds <= 0) {
                    isGameOver = true
                }
            }
            GameMode.ENDLESS -> Unit
        }
    }

    private fun isLineMatching(line: List<CandyItem?>): Boolean {
        if (line.any { it == null }) return false
        if (line.any { it!!.flavor == CandyFlavor.LICORICE_COIL }) return false
        val distinctFlavors = line
            .filter { it!!.power != SpecialPower.RAINBOW_TRUFFLE }
            .map { it!!.flavor }
            .distinct()
        return distinctFlavors.size <= 1
    }

    private fun expandLineSpecialPowers(initial: Set<Pair<Int, Int>>): Set<Pair<Int, Int>> {
        val result = initial.toMutableSet()
        val queue = ArrayDeque<Pair<Int, Int>>(initial)
        val processed = mutableSetOf<Pair<Int, Int>>()

        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            if (!processed.add(cell)) continue
            val item = grid[cell.first][cell.second] ?: continue
            when (item.power) {
                SpecialPower.STRIPED_H -> {
                    for (c in 0 until cols) {
                        if (grid[cell.first][c] != null && result.add(cell.first to c)) {
                            queue.add(cell.first to c)
                        }
                    }
                }
                SpecialPower.STRIPED_V -> {
                    for (r in 0 until rows) {
                        if (grid[r][cell.second] != null && result.add(r to cell.second)) {
                            queue.add(r to cell.second)
                        }
                    }
                }
                SpecialPower.WRAPPED_BOMB -> {
                    for (dr in -1..1) {
                        for (dc in -1..1) {
                            val nr = cell.first + dr
                            val nc = cell.second + dc
                            if (nr in 0 until rows && nc in 0 until cols && grid[nr][nc] != null) {
                                if (result.add(nr to nc)) queue.add(nr to nc)
                            }
                        }
                    }
                }
                SpecialPower.RAINBOW_TRUFFLE, SpecialPower.NONE -> Unit
            }
        }
        return result
    }

    fun stepAnimations(dt: Float) {
        val step = (dt * 14f).coerceIn(0.08f, 0.55f)
        var changed = false

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c] ?: continue
                if (item.offsetRow != 0f) {
                    item.offsetRow *= (1f - step)
                    if (abs(item.offsetRow) < 0.015f) {
                        item.offsetRow = 0f
                        item.bouncePhase = 0.8f
                    }
                    changed = true
                }
                if (item.offsetCol != 0f) {
                    item.offsetCol *= (1f - step)
                    if (abs(item.offsetCol) < 0.015f) {
                        item.offsetCol = 0f
                    }
                    changed = true
                }
                if (item.bouncePhase > 0f) {
                    item.bouncePhase = (item.bouncePhase - dt * 4.5f).coerceAtLeast(0f)
                    changed = true
                }
            }
        }

        val pIter = particles.listIterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.age += dt
            if (p.age >= p.lifetime) {
                pIter.remove()
            } else {
                pIter.set(
                    p.copy(
                        xNorm = p.xNorm + p.vx * dt,
                        yNorm = p.yNorm + p.vy * dt,
                        vy = p.vy + 0.55f * dt
                    )
                )
            }
            changed = true
        }

        val fIter = floatingPopups.listIterator()
        while (fIter.hasNext()) {
            val f = fIter.next()
            f.age += dt
            if (f.age >= f.lifetime) {
                fIter.remove()
            } else {
                fIter.set(f.copy(yNorm = f.yNorm - 0.12f * dt))
            }
            changed = true
        }

        if (changed) {
            gridVersion++
        }
    }

    fun currentStars(): Int = when {
        score >= star3Target -> 3
        score >= star2Target -> 2
        score >= star1Target -> 1
        else -> 0
    }

    private fun targetLicoriceCount(mode: GameMode, level: Int): Int = when (mode) {
        GameMode.CLASSIC -> when {
            level < 3 -> 0
            level <= 4 -> 1
            else -> 2
        }
        GameMode.DAILY -> 1
        GameMode.TIMED -> 1
        GameMode.ENDLESS -> 0
    }

    private fun pickAssortment(mode: GameMode, level: Int, random: Random): List<CandyFlavor> {
        return when (mode) {
            GameMode.CLASSIC -> when (level) {
                1 -> listOf(
                    CandyFlavor.GRAPE_CLUSTER,
                    CandyFlavor.CANDY_CORN,
                    CandyFlavor.CHERRY_BEAN
                )
                2 -> listOf(
                    CandyFlavor.BLUEBERRY_BONBON,
                    CandyFlavor.LEMON_DROP,
                    CandyFlavor.MINT_PILLOW
                )
                3 -> listOf(
                    CandyFlavor.GRAPE_CLUSTER,
                    CandyFlavor.CANDY_CORN,
                    CandyFlavor.PEACH_HEART
                )
                4 -> listOf(
                    CandyFlavor.CHERRY_BEAN,
                    CandyFlavor.TANGERINE_DROP,
                    CandyFlavor.BLUEBERRY_BONBON,
                    CandyFlavor.MINT_PILLOW
                )
                5 -> listOf(
                    CandyFlavor.SWIRL_TAFFY,
                    CandyFlavor.LEMON_DROP,
                    CandyFlavor.GRAPE_CLUSTER,
                    CandyFlavor.CANDY_CORN
                )
                else -> regularFlavors.shuffled(random).take(if (level >= 7) 5 else 4)
            }
            GameMode.DAILY -> regularFlavors.shuffled(random).take(4)
            GameMode.TIMED -> listOf(
                CandyFlavor.CHERRY_BEAN,
                CandyFlavor.LEMON_DROP,
                CandyFlavor.MINT_PILLOW,
                CandyFlavor.BLUEBERRY_BONBON
            )
            GameMode.ENDLESS -> regularFlavors.shuffled(random).take(4)
        }
    }

    private fun setupTargets(mode: GameMode, level: Int, carryScore: Int) {
        val delta1 = when (mode) {
            GameMode.CLASSIC -> 1000 + (level - 1) * 500
            GameMode.DAILY -> 1400
            GameMode.TIMED -> 1800
            GameMode.ENDLESS -> 2000
        }
        star1Target = carryScore + delta1
        star2Target = carryScore + (delta1 * 1.8f).toInt()
        star3Target = carryScore + (delta1 * 2.6f).toInt()
    }

    private fun populateBoard(licoriceCount: Int) {
        emptyRow = rng.nextInt(rows)
        emptyCol = rng.nextInt(cols)

        grid = Array(rows) { r ->
            Array(cols) { c ->
                if (r == emptyRow && c == emptyCol) {
                    null
                } else {
                    val flavor = activeAssortment[rng.nextInt(activeAssortment.size)]
                    val power = if (rng.nextFloat() < 0.08f) SpecialPower.RAINBOW_TRUFFLE else SpecialPower.NONE
                    CandyItem(
                        id = nextId++,
                        flavor = flavor,
                        power = power,
                        offsetRow = -(rows - r) * 0.35f,
                        bouncePhase = 0.6f
                    )
                }
            }
        }

        // Place Black Licorice blockers away from the empty slot
        if (licoriceCount > 0) {
            val candidates = mutableListOf<Pair<Int, Int>>()
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (r != emptyRow || c != emptyCol) candidates.add(r to c)
                }
            }
            candidates.shuffle(rng)
            var placed = 0
            for ((r, c) in candidates) {
                if (placed >= licoriceCount) break
                grid[r][c] = CandyItem(
                    id = nextId++,
                    flavor = CandyFlavor.LICORICE_COIL,
                    power = SpecialPower.NONE,
                    bouncePhase = 0.6f
                )
                placed++
            }
        }

        // Ensure the opening deal does NOT start with an already-completed line
        breakPreMatchedLines()
    }

    private fun breakPreMatchedLines() {
        for (pass in 0 until 8) {
            var brokeAny = false
            for (r in 0 until rows) {
                if (isLineMatching((0 until cols).map { c -> grid[r][c] })) {
                    val idx = rng.nextInt(cols)
                    val cur = grid[r][idx]
                    if (cur != null && cur.flavor != CandyFlavor.LICORICE_COIL) {
                        val alt = activeAssortment.firstOrNull { it != cur.flavor } ?: activeAssortment.first()
                        grid[r][idx] = cur.copy(flavor = alt, power = SpecialPower.NONE)
                        brokeAny = true
                    }
                }
            }
            for (c in 0 until cols) {
                if (isLineMatching((0 until rows).map { r -> grid[r][c] })) {
                    val idx = rng.nextInt(rows)
                    val cur = grid[idx][c]
                    if (cur != null && cur.flavor != CandyFlavor.LICORICE_COIL) {
                        val alt = activeAssortment.firstOrNull { it != cur.flavor } ?: activeAssortment.first()
                        grid[idx][c] = cur.copy(flavor = alt, power = SpecialPower.NONE)
                        brokeAny = true
                    }
                }
            }
            if (!brokeAny) break
        }
    }

    private fun placeStarterPowerCandies(striped: Int, wrapped: Int, rainbow: Int) {
        val powersToPlace = mutableListOf<SpecialPower>()
        repeat(striped.coerceAtMost(2)) {
            powersToPlace.add(if (rng.nextBoolean()) SpecialPower.STRIPED_H else SpecialPower.STRIPED_V)
        }
        repeat(wrapped.coerceAtMost(2)) {
            powersToPlace.add(SpecialPower.WRAPPED_BOMB)
        }
        repeat(rainbow.coerceAtMost(2)) {
            powersToPlace.add(SpecialPower.RAINBOW_TRUFFLE)
        }
        if (powersToPlace.isEmpty()) return

        val coords = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c]
                if (item != null && item.flavor != CandyFlavor.LICORICE_COIL) {
                    coords.add(r to c)
                }
            }
        }
        coords.shuffle(rng)
        powersToPlace.forEachIndexed { idx, power ->
            if (idx < coords.size) {
                val (r, c) = coords[idx]
                val existing = grid[r][c] ?: return@forEachIndexed
                grid[r][c] = existing.copy(power = power, bouncePhase = 1f)
            }
        }
    }

    private fun rollRefillPower(): SpecialPower {
        val roll = rng.nextFloat()
        return when {
            roll < 0.08f -> SpecialPower.RAINBOW_TRUFFLE
            roll < 0.11f -> if (rng.nextBoolean()) SpecialPower.STRIPED_H else SpecialPower.STRIPED_V
            roll < 0.13f -> SpecialPower.WRAPPED_BOMB
            else -> SpecialPower.NONE
        }
    }

    private fun pickRefillFlavorAvoidingInstantLicorice(r: Int, c: Int): CandyFlavor {
        // Keep Black Licorice rare and bounded by level cap
        val maxLicorice = targetLicoriceCount(mode, level)
        if (maxLicorice > 0 && countLicoriceOnBoard() < maxLicorice && rng.nextFloat() < 0.06f) {
            return CandyFlavor.LICORICE_COIL
        }
        return activeAssortment[rng.nextInt(activeAssortment.size)]
    }

    private fun countLicoriceOnBoard(): Int {
        var count = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c]?.flavor == CandyFlavor.LICORICE_COIL) count++
            }
        }
        return count
    }

    /**
     * Ensures at least one regular flavor + Rainbow Wildcards sums to >= cols (6 or 7)
     * so a full matching row or column is always mathematically solvable.
     */
    private fun ensureSolvableBoard() {
        val needed = maxOf(rows, cols)
        val counts = mutableMapOf<CandyFlavor, Int>()
        var wildcards = 0
        val convertibleCoords = mutableListOf<Pair<Int, Int>>()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c] ?: continue
                if (item.power == SpecialPower.RAINBOW_TRUFFLE) {
                    wildcards++
                } else if (item.flavor != CandyFlavor.LICORICE_COIL) {
                    counts[item.flavor] = (counts[item.flavor] ?: 0) + 1
                    convertibleCoords.add(r to c)
                }
            }
        }

        val bestFlavor = counts.maxByOrNull { it.value }?.key ?: activeAssortment.first()
        val bestCount = (counts[bestFlavor] ?: 0) + wildcards
        if (bestCount < needed) {
            var deficit = needed - bestCount
            convertibleCoords.shuffle(rng)
            for ((r, c) in convertibleCoords) {
                if (deficit <= 0) break
                val item = grid[r][c] ?: continue
                if (item.flavor != bestFlavor) {
                    grid[r][c] = item.copy(flavor = bestFlavor)
                    deficit--
                }
            }
        }
    }

    private fun mostAbundantFlavor(): CandyFlavor {
        val counts = mutableMapOf<CandyFlavor, Int>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c] ?: continue
                if (item.flavor != CandyFlavor.LICORICE_COIL && item.power != SpecialPower.RAINBOW_TRUFFLE) {
                    counts[item.flavor] = (counts[item.flavor] ?: 0) + 1
                }
            }
        }
        return counts.maxByOrNull { it.value }?.key ?: activeAssortment.first()
    }

    private fun spawnHelpfulRainbowWildcard() {
        val coords = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c]
                if (item != null && item.power == SpecialPower.NONE && item.flavor != CandyFlavor.LICORICE_COIL) {
                    coords.add(r to c)
                }
            }
        }
        if (coords.isNotEmpty()) {
            val (r, c) = coords[rng.nextInt(coords.size)]
            val existing = grid[r][c] ?: return
            grid[r][c] = existing.copy(power = SpecialPower.RAINBOW_TRUFFLE, bouncePhase = 1f)
        }
    }

    private fun shuffleRemainingCandies() {
        val items = mutableListOf<CandyItem>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                grid[r][c]?.let { items.add(it) }
            }
        }
        if (items.size < 2) return
        items.shuffle(rng)
        var idx = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] != null && idx < items.size) {
                    val moved = items[idx++]
                    moved.bouncePhase = 1f
                    grid[r][c] = moved
                }
            }
        }
        breakPreMatchedLines()
        gridVersion++
    }

    private fun spawnBurstEffects(cells: Set<Pair<Int, Int>>, centerR: Int, centerC: Int, points: Int) {
        val maxToEmit = (cells.size * 2).coerceAtMost(24)
        val cellList = cells.toList()
        var emitted = 0
        for (i in cellList.indices) {
            if (emitted >= maxToEmit || particles.size >= 48) break
            val (r, c) = cellList[i]
            val item = grid[r][c] ?: continue
            val angle = (i * 47f) * (PI / 180f).toFloat()
            val speed = 0.25f + (i % 3) * 0.12f
            particles.add(
                CandyParticle(
                    xNorm = (c + 0.5f) / cols,
                    yNorm = (r + 0.5f) / rows,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.35f,
                    color = item.flavor.primaryColor,
                    isStar = i % 2 == 0
                )
            )
            emitted++
        }

        if (floatingPopups.size >= 8) {
            floatingPopups.removeAt(0)
        }
        floatingPopups.add(
            FloatingScorePopup(
                xNorm = ((centerC + 0.5f) / cols).coerceIn(0.18f, 0.82f),
                yNorm = ((centerR + 0.5f) / rows).coerceIn(0.15f, 0.85f),
                text = "+$points",
                color = Color(0xFFFFF59D)
            )
        )
    }

    private fun collectAchievements(
        linesThisMove: Int,
        wildcardUsed: Boolean,
        licoriceCleared: Boolean
    ): List<String> {
        val unlocked = mutableListOf<String>()
        if (totalLinesLifetime >= 1) unlocked.add("first_crunch")
        if (linesThisMove >= 2) unlocked.add("yummy_cluster")
        if (totalLinesLifetime >= 10) unlocked.add("bonbon_master")
        if (wildcardUsed && linesThisMove >= 1) unlocked.add("rainbow_truffle")
        if (score >= 5000) unlocked.add("high_roller")
        if (licoriceCleared) unlocked.add("clean_tray")
        if (mode == GameMode.DAILY && isStageCleared) unlocked.add("daily_baker")
        if (mode == GameMode.TIMED && feverMultiplier >= 3) unlocked.add("sugar_fever")
        return unlocked
    }
}
