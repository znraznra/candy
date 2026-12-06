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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class GameMode(val title: String, val tagline: String) {
    CLASSIC("Classic Arcade", "Clear clusters & climb parlor levels"),
    TIMED("Timed Sugar Rush", "75s sprint with fever multipliers"),
    ENDLESS("Endless Relaxation", "Cozy zero-pressure candy shop"),
    DAILY("Daily Puzzle Challenge", "Today's curated 3-star confection")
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
    val crunchedCount: Int,
    val pointsAwarded: Int,
    val comboLabel: String,
    val triggeredSpecial: Boolean,
    val stageClearedNow: Boolean,
    val gameOverNow: Boolean,
    val unlockedAchievementIds: List<String>
)

class GameEngine {
    var mode by mutableStateOf(GameMode.CLASSIC)
        private set

    var rows by mutableIntStateOf(10)
        private set
    var cols by mutableIntStateOf(10)
        private set

    var grid: Array<Array<CandyItem?>> = Array(10) { Array(10) { null } }
        private set

    var gridVersion by mutableIntStateOf(0)
        private set

    var score by mutableIntStateOf(0)
        private set

    var level by mutableIntStateOf(1)
        private set

    var movesLeft by mutableIntStateOf(25)
        private set

    var timeLeftSeconds by mutableIntStateOf(75)
        private set

    var comboStreak by mutableIntStateOf(0)
        private set

    var feverMultiplier by mutableIntStateOf(1)
        private set

    var maxClusterCrunched by mutableIntStateOf(0)
        private set

    var currentComboLabel by mutableStateOf("")
        private set

    var comboBannerToken by mutableIntStateOf(0)
        private set

    var star1Target by mutableIntStateOf(1200)
        private set
    var star2Target by mutableIntStateOf(2400)
        private set
    var star3Target by mutableIntStateOf(3800)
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

    var boardTiltX by mutableFloatStateOf(0f)
        private set
    var boardTiltY by mutableFloatStateOf(0f)
        private set

    val particles = mutableStateListOf<CandyParticle>()
    val floatingPopups = mutableStateListOf<FloatingScorePopup>()

    var dailyDateKey by mutableStateOf("")
        private set

    private var activeAssortment: List<CandyFlavor> = CandyFlavor.entries.take(6)
    private var rng: Random = Random.Default
    private var nextId = 1000L
    private var totalCrunchedLifetime = 0

    fun startNewSession(
        selectedMode: GameMode,
        preferredGridSize: Int = 10,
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
            maxClusterCrunched = 0
        }

        val size = when (selectedMode) {
            GameMode.CLASSIC -> if (startLevel >= 4) 12 else preferredGridSize.coerceIn(10, 12)
            GameMode.DAILY -> 10
            else -> preferredGridSize.coerceIn(10, 12)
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

        movesLeft = when (selectedMode) {
            GameMode.CLASSIC -> (24 + (startLevel - 1) * 2).coerceAtMost(34)
            GameMode.DAILY -> 28
            else -> 999
        }
        timeLeftSeconds = 75

        populateBoard()
        if (startLevel == 1) {
            placeStarterPowerCandies(stripedStarters, wrappedStarters, rainbowStarters)
        }
        ensurePlayableBoard()
        gridVersion++
    }

    private fun placeStarterPowerCandies(striped: Int, wrapped: Int, rainbow: Int) {
        val powersToPlace = mutableListOf<SpecialPower>()
        repeat(striped.coerceAtMost(3)) {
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
        for (r in 1 until rows - 1) {
            for (c in 1 until cols - 1) {
                coords.add(r to c)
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
            GameMode.TIMED -> timeLeftSeconds += 15
            GameMode.CLASSIC, GameMode.DAILY -> movesLeft += 5
            GameMode.ENDLESS -> shuffleRemainingCandies()
        }
        return true
    }

    fun tickTimerSecond(): Boolean {
        if (mode != GameMode.TIMED || isPaused || isGameOver || isStageCleared) return false
        if (timeLeftSeconds > 0) {
            timeLeftSeconds--
            if (timeLeftSeconds <= 0) {
                isGameOver = true
                return true
            }
        }
        return false
    }

    fun updatePressPreview(row: Int?, col: Int?, normX: Float = 0.5f, normY: Float = 0.5f) {
        if (row == null || col == null || isPaused || isGameOver || isStageCleared) {
            selectedCluster = emptySet()
            boardTiltX = 0f
            boardTiltY = 0f
            return
        }
        boardTiltY = (normX - 0.5f) * 5.5f
        boardTiltX = -(normY - 0.5f) * 5.5f

        val tapped = grid.getOrNull(row)?.getOrNull(col)
        if (tapped == null) {
            selectedCluster = emptySet()
            return
        }
        if (activeBooster == ActiveBooster.MALLET || tapped.power != SpecialPower.NONE) {
            selectedCluster = setOf(row to col)
            return
        }
        val cluster = findCluster(row, col, tapped.flavor)
        selectedCluster = if (cluster.size >= 2) cluster else emptySet()
    }

    fun tapCandy(row: Int, col: Int): CrunchOutcome? {
        if (isPaused || isGameOver || isStageCleared) return null
        val clicked = grid.getOrNull(row)?.getOrNull(col) ?: return null

        val useMallet = activeBooster == ActiveBooster.MALLET && malletCharges > 0
        val cluster = if (useMallet) {
            setOf(row to col)
        } else if (clicked.power != SpecialPower.NONE) {
            findCluster(row, col, clicked.flavor)
        } else {
            findCluster(row, col, clicked.flavor)
        }

        if (!useMallet && cluster.size < 2 && clicked.power == SpecialPower.NONE) {
            selectedCluster = emptySet()
            return null
        }

        if (useMallet) {
            malletCharges--
            activeBooster = ActiveBooster.NONE
        } else if (mode == GameMode.CLASSIC || mode == GameMode.DAILY) {
            movesLeft = (movesLeft - 1).coerceAtLeast(0)
        }

        // Expand cluster with any triggered special candies (chain reactions!)
        val toRemove = expandSpecialChain(cluster, clicked.flavor)
        val triggeredSpecial = toRemove.size > cluster.size ||
            toRemove.any { (r, c) -> grid[r][c]?.power != SpecialPower.NONE }

        val count = toRemove.size
        if (count > maxClusterCrunched) maxClusterCrunched = count
        totalCrunchedLifetime += count

        // Determine if this tap spawns a new special power-candy (only on regular multi-candy clusters)
        val spawnedPower = if (!useMallet && clicked.power == SpecialPower.NONE) {
            when {
                cluster.size >= 9 -> SpecialPower.RAINBOW_TRUFFLE
                cluster.size >= 7 -> SpecialPower.WRAPPED_BOMB
                cluster.size >= 5 -> if (rng.nextBoolean()) SpecialPower.STRIPED_H else SpecialPower.STRIPED_V
                else -> SpecialPower.NONE
            }
        } else {
            SpecialPower.NONE
        }

        // Combo & Score Calculation
        comboStreak++
        if (mode == GameMode.TIMED) {
            feverMultiplier = when {
                comboStreak >= 6 -> 4
                comboStreak >= 4 -> 3
                comboStreak >= 2 -> 2
                else -> 1
            }
            if (cluster.size >= 6) {
                timeLeftSeconds += if (cluster.size >= 9) 5 else 3
            }
        } else {
            feverMultiplier = 1
        }

        val bonusSpecialPts = if (triggeredSpecial) 150 else 0
        val points = (count * (count - 1).coerceAtLeast(1) * 10 + bonusSpecialPts) * feverMultiplier
        score += points

        val label = when {
            count <= 3 -> "Tasty!"
            count <= 5 -> "Sweet!"
            count <= 7 -> "Yummy!"
            count <= 9 -> "Sugar Rush!"
            count <= 11 -> "Bonbon Blast!"
            else -> "Master Baker!"
        }
        currentComboLabel = label
        comboBannerToken++

        // Spawn particles & floating score popup
        spawnBurstEffects(toRemove, row, col, points)

        // Remove crunched candies (preserving tapped cell if spawning a special power-candy!)
        for ((r, c) in toRemove) {
            if (spawnedPower != SpecialPower.NONE && r == row && c == col) {
                grid[r][c] = CandyItem(
                    id = nextId++,
                    flavor = clicked.flavor,
                    power = spawnedPower,
                    bouncePhase = 1f
                )
            } else {
                grid[r][c] = null
            }
        }

        // Apply physics per mode
        val refillFromTop = (mode == GameMode.TIMED || mode == GameMode.ENDLESS)
        applyGravityAndCollapse(refillFromTop = refillFromTop)

        if (refillFromTop) {
            ensurePlayableBoard()
        } else {
            evaluateFiniteBoardState()
        }

        selectedCluster = emptySet()
        boardTiltX = 0f
        boardTiltY = 0f
        gridVersion++

        val achievements = collectAchievements(
            clusterCount = count,
            spawnedPower = spawnedPower,
            boardEmpty = countRemainingCandies() == 0
        )

        return CrunchOutcome(
            crunchedCount = count,
            pointsAwarded = points,
            comboLabel = label,
            triggeredSpecial = triggeredSpecial,
            stageClearedNow = isStageCleared,
            gameOverNow = isGameOver,
            unlockedAchievementIds = achievements
        )
    }

    fun stepAnimations(dt: Float) {
        val step = (dt * 10f).coerceIn(0.05f, 0.45f)
        var changed = false

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c] ?: continue
                if (item.offsetRow != 0f) {
                    item.offsetRow *= (1f - step)
                    if (kotlin.math.abs(item.offsetRow) < 0.015f) {
                        item.offsetRow = 0f
                        item.bouncePhase = 1f
                    }
                    changed = true
                }
                if (item.offsetCol != 0f) {
                    item.offsetCol *= (1f - step)
                    if (kotlin.math.abs(item.offsetCol) < 0.015f) {
                        item.offsetCol = 0f
                    }
                    changed = true
                }
                if (item.bouncePhase > 0f) {
                    item.bouncePhase = (item.bouncePhase - dt * 4.2f).coerceAtLeast(0f)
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

    private fun pickAssortment(mode: GameMode, level: Int, random: Random): List<CandyFlavor> {
        val all = CandyFlavor.entries
        return when (mode) {
            GameMode.CLASSIC -> when {
                level == 1 -> listOf(
                    CandyFlavor.CHERRY_BEAN,
                    CandyFlavor.TANGERINE_DROP,
                    CandyFlavor.LEMON_DROP,
                    CandyFlavor.MINT_PILLOW,
                    CandyFlavor.GRAPE_CLUSTER
                )
                level == 2 -> listOf(
                    CandyFlavor.CHERRY_BEAN,
                    CandyFlavor.TANGERINE_DROP,
                    CandyFlavor.LEMON_DROP,
                    CandyFlavor.MINT_PILLOW,
                    CandyFlavor.GRAPE_CLUSTER,
                    CandyFlavor.BLUEBERRY_BONBON
                )
                level == 3 -> listOf(
                    CandyFlavor.CANDY_CORN,
                    CandyFlavor.PEACH_HEART,
                    CandyFlavor.BLUEBERRY_BONBON,
                    CandyFlavor.MINT_PILLOW,
                    CandyFlavor.GRAPE_CLUSTER,
                    CandyFlavor.SWIRL_TAFFY
                )
                else -> all.shuffled(random).take(7)
            }
            GameMode.DAILY -> all.shuffled(random).take(6)
            GameMode.TIMED -> listOf(
                CandyFlavor.CHERRY_BEAN,
                CandyFlavor.LEMON_DROP,
                CandyFlavor.MINT_PILLOW,
                CandyFlavor.GRAPE_CLUSTER,
                CandyFlavor.BLUEBERRY_BONBON,
                CandyFlavor.PEACH_HEART
            )
            GameMode.ENDLESS -> all.shuffled(random).take(6)
        }
    }

    private fun setupTargets(mode: GameMode, level: Int, carryScore: Int) {
        val delta1 = when (mode) {
            GameMode.CLASSIC -> 1200 + (level - 1) * 900
            GameMode.DAILY -> 2200
            GameMode.TIMED -> 3500
            GameMode.ENDLESS -> 3000
        }
        star1Target = carryScore + delta1
        star2Target = carryScore + (delta1 * 1.85f).toInt()
        star3Target = carryScore + (delta1 * 2.85f).toInt()
    }

    private fun populateBoard() {
        grid = Array(rows) { r ->
            Array(cols) { c ->
                val flavor = activeAssortment[rng.nextInt(activeAssortment.size)]
                CandyItem(
                    id = nextId++,
                    flavor = flavor,
                    offsetRow = -(rows - r) * 0.45f,
                    bouncePhase = 0.6f
                )
            }
        }
    }

    private fun findCluster(startR: Int, startC: Int, flavor: CandyFlavor): Set<Pair<Int, Int>> {
        val visited = Array(rows) { BooleanArray(cols) }
        val result = mutableSetOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(startR to startC)
        visited[startR][startC] = true

        while (queue.isNotEmpty()) {
            val (r, c) = queue.removeFirst()
            result.add(r to c)
            val neighbors = arrayOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
            for ((nr, nc) in neighbors) {
                if (nr in 0 until rows && nc in 0 until cols && !visited[nr][nc]) {
                    val neighbor = grid[nr][nc]
                    if (neighbor != null && neighbor.flavor == flavor) {
                        visited[nr][nc] = true
                        queue.add(nr to nc)
                    }
                }
            }
        }
        return result
    }

    private fun expandSpecialChain(initial: Set<Pair<Int, Int>>, primaryFlavor: CandyFlavor): Set<Pair<Int, Int>> {
        val result = initial.toMutableSet()
        val queue = ArrayDeque<Pair<Int, Int>>(initial)
        val processedSpecials = mutableSetOf<Pair<Int, Int>>()

        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            if (!processedSpecials.add(cell)) continue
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
                SpecialPower.RAINBOW_TRUFFLE -> {
                    val targetFlavor = if (item.flavor == primaryFlavor) mostAbundantFlavor() else item.flavor
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val candidate = grid[r][c]
                            if (candidate != null && candidate.flavor == targetFlavor) {
                                if (result.add(r to c)) queue.add(r to c)
                            }
                        }
                    }
                }
                SpecialPower.NONE -> Unit
            }
        }
        return result
    }

    private fun mostAbundantFlavor(): CandyFlavor {
        val counts = mutableMapOf<CandyFlavor, Int>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val f = grid[r][c]?.flavor ?: continue
                counts[f] = (counts[f] ?: 0) + 1
            }
        }
        return counts.maxByOrNull { it.value }?.key ?: activeAssortment.first()
    }

    private fun applyGravityAndCollapse(refillFromTop: Boolean) {
        // 1. Vertical gravity
        for (c in 0 until cols) {
            var writeR = rows - 1
            for (r in rows - 1 downTo 0) {
                val item = grid[r][c]
                if (item != null) {
                    if (r != writeR) {
                        item.offsetRow += (r - writeR).toFloat()
                        grid[writeR][c] = item
                        grid[r][c] = null
                    }
                    writeR--
                }
            }
            if (refillFromTop) {
                var dropDepth = 1
                for (r in writeR downTo 0) {
                    val flavor = activeAssortment[rng.nextInt(activeAssortment.size)]
                    grid[r][c] = CandyItem(
                        id = nextId++,
                        flavor = flavor,
                        offsetRow = -(writeR + 1 + dropDepth * 0.25f)
                    )
                    dropDepth++
                }
            }
        }

        // 2. Classic leftward column shift when not continuously refilling from top
        if (!refillFromTop) {
            var writeC = 0
            for (c in 0 until cols) {
                var hasAny = false
                for (r in 0 until rows) {
                    if (grid[r][c] != null) {
                        hasAny = true
                        break
                    }
                }
                if (hasAny) {
                    if (c != writeC) {
                        for (r in 0 until rows) {
                            val item = grid[r][c]
                            if (item != null) {
                                item.offsetCol += (c - writeC).toFloat()
                            }
                            grid[r][writeC] = item
                            grid[r][c] = null
                        }
                    }
                    writeC++
                }
            }
        }
    }

    private fun evaluateFiniteBoardState() {
        val remaining = countRemainingCandies()
        val hasMoves = hasAnyValidCluster()

        if (remaining == 0 || !hasMoves || movesLeft <= 0) {
            // Award Clean Tray Bonus if <= 5 candies left
            if (remaining <= 5) {
                val bonus = (6 - remaining) * 180
                score += bonus
                floatingPopups.add(
                    FloatingScorePopup(
                        xNorm = 0.5f,
                        yNorm = 0.45f,
                        text = "Clean Tray +$bonus!",
                        color = Color(0xFFFFD54F)
                    )
                )
            }
            if (mode == GameMode.CLASSIC && score >= star1Target) {
                isStageCleared = true
            } else if (mode == GameMode.DAILY && score >= star1Target) {
                isStageCleared = true
            } else {
                isGameOver = true
            }
        }
    }

    private fun countRemainingCandies(): Int {
        var total = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] != null) total++
            }
        }
        return total
    }

    private fun hasAnyValidCluster(): Boolean {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val item = grid[r][c] ?: continue
                if (item.power != SpecialPower.NONE) return true
                if (r + 1 < rows && grid[r + 1][c]?.flavor == item.flavor) return true
                if (c + 1 < cols && grid[r][c + 1]?.flavor == item.flavor) return true
            }
        }
        return false
    }

    private fun ensurePlayableBoard() {
        if (!hasAnyValidCluster()) {
            shuffleRemainingCandies()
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
        // Guarantee at least one adjacent pair
        if (!hasAnyValidCluster()) {
            val first = grid[0][0]
            val second = grid[0][1]
            if (first != null && second != null) {
                grid[0][1] = second.copy(flavor = first.flavor, bouncePhase = 1f)
            }
        }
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
        clusterCount: Int,
        spawnedPower: SpecialPower,
        boardEmpty: Boolean
    ): List<String> {
        val unlocked = mutableListOf<String>()
        if (totalCrunchedLifetime >= 10) unlocked.add("first_crunch")
        if (clusterCount >= 6) unlocked.add("yummy_cluster")
        if (clusterCount >= 10) unlocked.add("bonbon_master")
        if (spawnedPower == SpecialPower.RAINBOW_TRUFFLE) unlocked.add("rainbow_truffle")
        if (score >= 5000) unlocked.add("high_roller")
        if (boardEmpty) unlocked.add("clean_tray")
        if (mode == GameMode.DAILY && isStageCleared) unlocked.add("daily_baker")
        if (mode == GameMode.TIMED && feverMultiplier >= 3) unlocked.add("sugar_fever")
        return unlocked
    }
}
