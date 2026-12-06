package com.znraznra.candy.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.znraznra.candy.R
import com.znraznra.candy.ui.components.*
import com.znraznra.candy.ui.theme.CandyParlorPalette
import com.znraznra.candy.ui.theme.LocalCandyPalette
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val engine = viewModel.engine
    val palette = LocalCandyPalette.current
    val haptic = LocalHapticFeedback.current

    BackHandler {
        if (engine.isPaused) {
            engine.togglePause()
        } else {
            viewModel.navigateTo(AppScreen.MENU)
        }
    }

    // 60fps animation frame loop for gravity drops, column shifts, bounce & 3D particles
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    engine.stepAnimations(dt)
                }
                lastNanos = nanos
            }
        }
    }

    var showComboBanner by remember { mutableStateOf(false) }
    LaunchedEffect(engine.comboBannerToken) {
        if (engine.comboBannerToken > 0 && engine.currentComboLabel.isNotEmpty()) {
            showComboBanner = true
            delay(850L)
            showComboBanner = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MagicalCandyKingdomBackdrop(reducedMotion = viewModel.reducedMotion)

        CandyShopAwningBanner(
            stripeA = palette.caneStripeA,
            stripeB = palette.caneStripeB,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .align(Alignment.TopCenter)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            val isWide = maxWidth >= 700.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Candy3DBoardTray(
                            viewModel = viewModel,
                            engine = engine,
                            palette = palette,
                            showComboBanner = showComboBanner,
                            onHaptic = {
                                if (viewModel.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        )
                    }

                    // Classic Super Candy Cruncher fluted cupcake-liner side HUD panel
                    Column(
                        modifier = Modifier
                            .weight(0.75f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CupcakeMedallion(modifier = Modifier.size(134.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Candy3DText(
                                    text = "Candy!",
                                    height = 36.dp,
                                    fontSizeRatio = 0.72f,
                                    arched = true
                                )
                                Text(
                                    text = engine.mode.title,
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                )
                            }
                        }

                        CupcakeMedallion(modifier = Modifier.size(134.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "SCORE",
                                    style = MaterialTheme.typography.labelSmall.copy(color = palette.goldAccent)
                                )
                                Candy3DText(
                                    text = "${engine.score}",
                                    height = 32.dp,
                                    fontSizeRatio = 0.72f
                                )
                                Text(
                                    text = if (engine.mode == GameMode.TIMED) {
                                        "${engine.timeLeftSeconds}s • x${engine.feverMultiplier}"
                                    } else if (engine.mode == GameMode.ENDLESS) {
                                        "Zen Mode"
                                    } else {
                                        "Lvl ${engine.level} • ${engine.movesLeft} moves"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                )
                            }
                        }

                        StarThermometerBar(
                            score = engine.score,
                            star1Target = engine.star1Target,
                            star2Target = engine.star2Target,
                            star3Target = engine.star3Target,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        BoosterBar(viewModel = viewModel, engine = engine)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Candy3DButton(
                                text = "Pause",
                                onClick = { engine.togglePause() },
                                height = 42.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pause_button")
                            )
                            Candy3DButton(
                                text = "Exit",
                                onClick = { viewModel.navigateTo(AppScreen.MENU) },
                                topColor = palette.secondaryAccent,
                                bottomColor = palette.titleStrokeOuter,
                                height = 42.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exit_game_button")
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Striped Bakery Top HUD
                    BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.navigateTo(AppScreen.MENU) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("exit_game_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back_button),
                                        tint = palette.primaryAccent
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${engine.mode.title}${if (engine.mode == GameMode.CLASSIC) " • Lvl ${engine.level}" else ""}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = palette.secondaryAccent,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Candy3DText(
                                        text = "${engine.score}",
                                        height = 34.dp,
                                        fontSizeRatio = 0.78f,
                                        modifier = Modifier.width(160.dp)
                                    )
                                }

                                Row {
                                    IconButton(
                                        onClick = { engine.togglePause() },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("pause_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Pause,
                                            contentDescription = stringResource(R.string.cd_pause_game),
                                            tint = palette.primaryAccent
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            engine.startNewSession(engine.mode, viewModel.preferredGridSize)
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("reset_board_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = stringResource(R.string.cd_reset_board),
                                            tint = palette.primaryAccent
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val statusText = when (engine.mode) {
                                    GameMode.TIMED -> "Time: ${engine.timeLeftSeconds}s  (x${engine.feverMultiplier})"
                                    GameMode.ENDLESS -> "Relax & Crunch"
                                    else -> "Moves: ${engine.movesLeft}"
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = palette.onSurfaceText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Goal: ${engine.star1Target}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = palette.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            StarThermometerBar(
                                score = engine.score,
                                star1Target = engine.star1Target,
                                star2Target = engine.star2Target,
                                star3Target = engine.star3Target
                            )
                        }
                    }

                    // 3D Magical Fantasy Board Tray
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Candy3DBoardTray(
                            viewModel = viewModel,
                            engine = engine,
                            palette = palette,
                            showComboBanner = showComboBanner,
                            onHaptic = {
                                if (viewModel.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        )
                    }

                    // Bottom Booster Tray
                    BoosterBar(viewModel = viewModel, engine = engine)
                }
            }
        }

        // Pause Overlay
        if (engine.isPaused) {
            ParlorModalOverlay(
                title = "Parlor Paused",
                subtitle = "Take a sweet breather!",
                primaryLabel = "Resume",
                onPrimary = { engine.togglePause() },
                secondaryLabel = "Back to Menu",
                onSecondary = { viewModel.navigateTo(AppScreen.MENU) }
            )
        }

        // Stage Clear Overlay
        if (engine.isStageCleared) {
            val stars = engine.currentStars()
            ParlorModalOverlay(
                title = if (engine.mode == GameMode.CLASSIC) "Level ${engine.level} Sweet!" else "Daily Solved!",
                subtitle = "Score: ${engine.score}  •  $stars / 3 Stars",
                primaryLabel = if (engine.mode == GameMode.CLASSIC) "Next Level" else "Play Again",
                onPrimary = {
                    if (engine.mode == GameMode.CLASSIC) {
                        engine.nextClassicStage()
                    } else {
                        engine.startNewSession(engine.mode, viewModel.preferredGridSize)
                    }
                },
                secondaryLabel = "Parlor Menu",
                onSecondary = { viewModel.navigateTo(AppScreen.MENU) }
            )
        }

        // Game Over Overlay
        if (engine.isGameOver) {
            ParlorModalOverlay(
                title = if (engine.mode == GameMode.TIMED) "Time's Up!" else "No More Pairs!",
                subtitle = "Final Score: ${engine.score}  •  Best Cluster: ${engine.maxClusterCrunched}",
                primaryLabel = "Play Again",
                onPrimary = { engine.startNewSession(engine.mode, viewModel.preferredGridSize) },
                secondaryLabel = "Parlor Menu",
                onSecondary = { viewModel.navigateTo(AppScreen.MENU) }
            )
        }
    }
}

@Composable
private fun Candy3DBoardTray(
    viewModel: GameViewModel,
    engine: GameEngine,
    palette: CandyParlorPalette,
    showComboBanner: Boolean,
    onHaptic: () -> Unit
) {
    val density = LocalDensity.current.density
    val tiltX by animateFloatAsState(
        targetValue = if (viewModel.reducedMotion) 0f else engine.boardTiltX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tilt_x"
    )
    val tiltY by animateFloatAsState(
        targetValue = if (viewModel.reducedMotion) 0f else engine.boardTiltY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tilt_y"
    )

    // Observe gridVersion so frame loop updates redraw the Canvas cleanly
    val frameTick = engine.gridVersion

    BoxWithConstraints(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxSize()
            .graphicsLayer {
                cameraDistance = 16f * density
                rotationX = tiltX
                rotationY = tiltY
            },
        contentAlignment = Alignment.Center
    ) {
        val boardWidthDp = maxWidth
        val boardHeightDp = maxHeight
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(engine.rows, engine.cols, engine.mode) {
                    detectTapGestures(
                        onPress = { offset ->
                            val pad = 16.dp.toPx()
                            val innerW = (size.width - pad * 2).coerceAtLeast(1f)
                            val innerH = (size.height - pad * 2).coerceAtLeast(1f)
                            val cellW = innerW / engine.cols
                            val cellH = innerH / engine.rows
                            val c = ((offset.x - pad) / cellW).toInt().coerceIn(0, engine.cols - 1)
                            val r = ((offset.y - pad) / cellH).toInt().coerceIn(0, engine.rows - 1)
                            engine.updatePressPreview(
                                row = r,
                                col = c,
                                normX = (offset.x / size.width).coerceIn(0f, 1f),
                                normY = (offset.y / size.height).coerceIn(0f, 1f)
                            )
                            val released = tryAwaitRelease()
                            if (released) {
                                val outcome = viewModel.handleTapCandy(r, c)
                                if (outcome != null) onHaptic()
                            }
                            engine.updatePressPreview(null, null)
                        }
                    )
                }
        ) {
            // Read frameTick inside Canvas draw scope so recomposition/invalidation tracks animations
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick

            val framePad = 14.dp.toPx()
            val innerLeft = framePad
            val innerTop = framePad
            val innerW = size.width - framePad * 2f
            val innerH = size.height - framePad * 2f
            val cornerR = 24.dp.toPx()

            // 1. 3D Outer board drop shadow & scalloped fantasy frame
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(4.dp.toPx(), 10.dp.toPx()),
                size = size,
                cornerRadius = CornerRadius(cornerR, cornerR)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(palette.boardFrameOuter, palette.boardFrameInner)
                ),
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = CornerRadius(cornerR, cornerR)
            )

            // Peppermint candy-cane striped frame trim along border
            drawCandyCaneBorderTrim(
                size = size,
                cornerR = cornerR,
                stripeA = palette.caneStripeA,
                stripeB = palette.caneStripeB,
                strokeWidth = 6.dp.toPx()
            )

            // Piped pastel frosting inner frame
            drawRoundRect(
                color = palette.frostingTrim.copy(alpha = 0.85f),
                topLeft = Offset(framePad * 0.55f, framePad * 0.55f),
                size = Size(size.width - framePad * 1.1f, size.height - framePad * 1.1f),
                cornerRadius = CornerRadius(cornerR * 0.8f, cornerR * 0.8f),
                style = Stroke(width = 3.dp.toPx())
            )

            // 2. Inner recessed slate tray + checkerboard tiles
            drawRoundRect(
                color = palette.boardFrameInner,
                topLeft = Offset(innerLeft - 2f, innerTop - 2f),
                size = Size(innerW + 4f, innerH + 4f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )

            val cellW = innerW / engine.cols
            val cellH = innerH / engine.rows
            val tileGap = 1.5.dp.toPx()

            for (r in 0 until engine.rows) {
                for (c in 0 until engine.cols) {
                    val tx = innerLeft + c * cellW + tileGap
                    val ty = innerTop + r * cellH + tileGap
                    val tileColor = if ((r + c) % 2 == 0) palette.tileDark else palette.tileLight
                    drawRoundRect(
                        color = tileColor,
                        topLeft = Offset(tx, ty),
                        size = Size(cellW - tileGap * 2f, cellH - tileGap * 2f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
            }

            // 3. Painter's-algorithm 3D candies (top-to-bottom depth sorting)
            val pulsePhase = if (viewModel.reducedMotion) 0f else (System.currentTimeMillis() % 1000L) / 1000f
            for (r in 0 until engine.rows) {
                for (c in 0 until engine.cols) {
                    val item = engine.grid[r][c] ?: continue
                    val drawX = innerLeft + (c + item.offsetCol + 0.5f) * cellW
                    val drawY = innerTop + (r + item.offsetRow + 0.5f) * cellH
                    val isSelected = engine.selectedCluster.contains(r to c)
                    val zLift = if (isSelected) 1.0f else 0.0f

                    // Squash-and-stretch spring on landing
                    val bounce = if (viewModel.reducedMotion) 0f else item.bouncePhase
                    val stretchY = 1f - sin(bounce * Math.PI.toFloat()) * 0.14f
                    val stretchX = 1f + sin(bounce * Math.PI.toFloat()) * 0.12f

                    draw3DCandyPiece(
                        flavor = item.flavor,
                        power = item.power,
                        cx = drawX,
                        cy = drawY,
                        cellSize = minOf(cellW, cellH),
                        scaleX = stretchX,
                        scaleY = stretchY,
                        zLift = zLift,
                        isSelected = isSelected,
                        pulsePhase = pulsePhase,
                        colorBlindMode = viewModel.colorBlindMode,
                        highContrastOutlines = viewModel.highContrastOutlines
                    )
                }
            }

            // 4. 3D Pop-and-Arc Particle Bursts
            for (p in engine.particles) {
                val t = (p.age / p.lifetime).coerceIn(0f, 1f)
                val alpha = 1f - t
                val scale = 1f + sin(t * Math.PI.toFloat()) * 0.6f
                val px = innerLeft + p.xNorm * innerW
                val py = innerTop + p.yNorm * innerH
                if (p.isStar) {
                    drawSugarStar(
                        center = Offset(px, py),
                        radius = 7.dp.toPx() * scale,
                        color = p.color.copy(alpha = alpha)
                    )
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = 5.dp.toPx() * scale,
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Floating Score Popups
        engine.floatingPopups.forEach { popup ->
            val progress = (popup.age / popup.lifetime).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 1f - progress
                        scaleX = 0.9f + progress * 0.35f
                        scaleY = 0.9f + progress * 0.35f
                    }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = (boardWidthDp * popup.xNorm - 60.dp).coerceIn(8.dp, (boardWidthDp - 128.dp).coerceAtLeast(8.dp)),
                            y = (boardHeightDp * popup.yNorm - 16.dp).coerceIn(8.dp, (boardHeightDp - 40.dp).coerceAtLeast(8.dp))
                        )
                        .width(120.dp)
                ) {
                    Candy3DText(
                        text = popup.text,
                        height = 32.dp,
                        fontSizeRatio = 0.72f,
                        topColor = Color.White,
                        bottomColor = popup.color
                    )
                }
            }
        }

        // Bespoke 3D Combo Callout Banner (Tasty! -> Master Baker!)
        AnimatedVisibility(
            visible = showComboBanner,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Candy3DText(
                text = engine.currentComboLabel,
                height = 76.dp,
                fontSizeRatio = 0.76f,
                arched = true,
                modifier = Modifier.fillMaxWidth(0.92f)
            )
        }
    }
}

private fun DrawScope.drawCandyCaneBorderTrim(
    size: Size,
    cornerR: Float,
    stripeA: Color,
    stripeB: Color,
    strokeWidth: Float
) {
    drawRoundRect(
        color = stripeB,
        topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
        size = Size(size.width - strokeWidth, size.height - strokeWidth),
        cornerRadius = CornerRadius(cornerR, cornerR),
        style = Stroke(width = strokeWidth)
    )
    val dashLen = 14.dp.toPx()
    val count = ((size.width + size.height) / dashLen).toInt().coerceAtLeast(8)
    for (i in 0 until count step 2) {
        val x = (i * dashLen) % size.width
        drawLine(
            color = stripeA,
            start = Offset(x, 2f),
            end = Offset((x + dashLen * 0.65f).coerceAtMost(size.width), strokeWidth),
            strokeWidth = strokeWidth * 0.7f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = stripeA,
            start = Offset(x, size.height - strokeWidth),
            end = Offset((x + dashLen * 0.65f).coerceAtMost(size.width), size.height - 2f),
            strokeWidth = strokeWidth * 0.7f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun BoosterBar(
    viewModel: GameViewModel,
    engine: GameEngine
) {
    val palette = LocalCandyPalette.current
    val malletActive = engine.activeBooster == ActiveBooster.MALLET

    BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoosterPill(
                label = if (malletActive) "Tap Candy!" else "Mallet (${engine.malletCharges})",
                isActive = malletActive,
                enabled = engine.malletCharges > 0,
                onClick = { engine.toggleMalletBooster() },
                accent = palette.primaryAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("booster_mallet")
            )
            BoosterPill(
                label = "Shuffle (${engine.shuffleCharges})",
                isActive = false,
                enabled = engine.shuffleCharges > 0,
                onClick = {
                    if (engine.useShuffleBooster()) {
                        viewModel.audioManager.playPowerBlast()
                    }
                },
                accent = palette.secondaryAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("booster_shuffle")
            )
            val extraText = when (engine.mode) {
                GameMode.TIMED -> "+15s (${engine.extraCharges})"
                GameMode.ENDLESS -> "Mix (${engine.extraCharges})"
                else -> "+5 Moves (${engine.extraCharges})"
            }
            BoosterPill(
                label = extraText,
                isActive = false,
                enabled = engine.extraCharges > 0,
                onClick = {
                    if (engine.useExtraBooster()) {
                        viewModel.audioManager.playVictory()
                    }
                },
                accent = Color(0xFF00A152),
                modifier = Modifier
                    .weight(1f)
                    .testTag("booster_extra")
            )
        }
    }
}

@Composable
private fun BoosterPill(
    label: String,
    isActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(
                when {
                    isActive -> accent
                    enabled -> accent.copy(alpha = 0.85f)
                    else -> Color.Gray.copy(alpha = 0.35f)
                }
            )
            .border(
                width = if (isActive) 3.dp else 1.5.dp,
                color = if (isActive) Color.Yellow else Color.White,
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        )
    }
}

@Composable
private fun ParlorModalOverlay(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        BakeryStripedCard(modifier = Modifier.widthIn(max = 360.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Candy3DText(
                    text = title,
                    height = 50.dp,
                    fontSizeRatio = 0.72f
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = LocalCandyPalette.current.onSurfaceText,
                        fontWeight = FontWeight.Bold
                    )
                )
                Candy3DButton(
                    text = primaryLabel,
                    onClick = onPrimary,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                Candy3DButton(
                    text = secondaryLabel,
                    onClick = onSecondary,
                    topColor = LocalCandyPalette.current.secondaryAccent,
                    bottomColor = LocalCandyPalette.current.titleStrokeOuter,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
