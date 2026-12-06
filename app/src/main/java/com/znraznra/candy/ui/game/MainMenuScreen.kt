package com.znraznra.candy.ui.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.znraznra.candy.R
import com.znraznra.candy.ui.components.*
import com.znraznra.candy.ui.theme.LocalCandyPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainMenuScreen(viewModel: GameViewModel) {
    val palette = LocalCandyPalette.current
    val haptic = LocalHapticFeedback.current
    val dailyHistory by viewModel.recentDailyPuzzles.collectAsState()
    val dailyLogin by viewModel.dailyLoginStatus.collectAsState()
    val canClaimBonus = viewModel.canClaimTodayBonus(dailyLogin)

    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val todayRecord = dailyHistory.firstOrNull { it.dateKey == todayKey }

    val titleScale = if (viewModel.reducedMotion) {
        1f
    } else {
        val bobTransition = rememberInfiniteTransition(label = "title_bob")
        val animated by bobTransition.animateFloat(
            initialValue = 0.98f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "title_scale"
        )
        animated
    }

    val performTapHaptic = {
        if (viewModel.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MagicalCandyKingdomBackdrop(reducedMotion = viewModel.reducedMotion)

        // Scalloped striped candy parlor awning across top edge
        CandyShopAwningBanner(
            stripeA = palette.caneStripeA,
            stripeB = palette.caneStripeB,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .align(Alignment.TopCenter)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            val isWide = maxWidth >= 700.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ParlorTitleBlock(
                            titleScale = titleScale,
                            themeName = palette.id.displayName,
                            colorBlindMode = viewModel.colorBlindMode
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ParlorModeButtons(
                            viewModel = viewModel,
                            todayStars = todayRecord?.stars ?: 0,
                            canClaimBonus = canClaimBonus,
                            onTapHaptic = performTapHaptic
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(18.dp))
                    ParlorTitleBlock(
                        titleScale = titleScale,
                        themeName = palette.id.displayName,
                        colorBlindMode = viewModel.colorBlindMode
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.widthIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ParlorModeButtons(
                            viewModel = viewModel,
                            todayStars = todayRecord?.stars ?: 0,
                            canClaimBonus = canClaimBonus,
                            onTapHaptic = performTapHaptic
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Top-right quick-access 3D Settings gear button (always visible above the fold)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 14.dp, end = 14.dp)
                .size(48.dp)
                .background(palette.primaryAccent, CircleShape)
                .border(2.5.dp, Color.White, CircleShape)
                .clickable {
                    performTapHaptic()
                    viewModel.navigateTo(AppScreen.SETTINGS)
                }
                .testTag("top_settings_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun ParlorTitleBlock(
    titleScale: Float,
    themeName: String,
    colorBlindMode: Boolean
) {
    val palette = LocalCandyPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = titleScale
                scaleY = titleScale
            }
        ) {
            Candy3DText(
                text = "Candy!",
                height = 88.dp,
                fontSizeRatio = 0.78f,
                arched = true
            )
        }

        Candy3DText(
            text = stringResource(R.string.parlor_subtitle),
            height = 28.dp,
            fontSizeRatio = 0.62f,
            topColor = Color.White,
            bottomColor = palette.goldAccent,
            outerStrokeColor = palette.titleStrokeOuter
        )

        // Showcase row of 6 sculpted 3D confections under the title
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 8.dp)
        ) {
            val sampleFlavors = listOf(
                CandyFlavor.CHERRY_BEAN,
                CandyFlavor.CANDY_CORN,
                CandyFlavor.GRAPE_CLUSTER,
                CandyFlavor.MINT_PILLOW,
                CandyFlavor.BLUEBERRY_BONBON,
                CandyFlavor.SWIRL_TAFFY
            )
            val slotW = size.width / sampleFlavors.size
            val candySize = minOf(slotW, size.height) * 0.92f
            sampleFlavors.forEachIndexed { idx, flavor ->
                draw3DCandyPiece(
                    flavor = flavor,
                    power = SpecialPower.NONE,
                    cx = slotW * idx + slotW / 2f,
                    cy = size.height / 2f,
                    cellSize = candySize,
                    zLift = 0.1f,
                    colorBlindMode = colorBlindMode
                )
            }
        }

        Text(
            text = "Theme: $themeName",
            style = MaterialTheme.typography.labelMedium.copy(
                color = palette.onSurfaceText.copy(alpha = 0.85f),
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun ParlorModeButtons(
    viewModel: GameViewModel,
    todayStars: Int,
    canClaimBonus: Boolean,
    onTapHaptic: () -> Unit
) {
    val palette = LocalCandyPalette.current

    Candy3DButton(
        text = GameMode.CLASSIC.title,
        icon = Icons.Filled.SportsEsports,
        onClick = {
            onTapHaptic()
            viewModel.startGame(GameMode.CLASSIC)
        },
        topColor = Color(0xFFFF6E9C),
        bottomColor = Color(0xFFD81B60),
        height = 50.dp,
        fontSize = 17.sp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mode_classic_button")
    )

    Candy3DButton(
        text = GameMode.TIMED.title,
        icon = Icons.Filled.Bolt,
        onClick = {
            onTapHaptic()
            viewModel.startGame(GameMode.TIMED)
        },
        topColor = Color(0xFFFFB74D),
        bottomColor = Color(0xFFF57C00),
        height = 50.dp,
        fontSize = 17.sp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mode_timed_button")
    )

    Candy3DButton(
        text = GameMode.ENDLESS.title,
        icon = Icons.Filled.AllInclusive,
        onClick = {
            onTapHaptic()
            viewModel.startGame(GameMode.ENDLESS)
        },
        topColor = Color(0xFF69F0AE),
        bottomColor = Color(0xFF00A152),
        height = 50.dp,
        fontSize = 17.sp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mode_endless_button")
    )

    Candy3DButton(
        text = GameMode.DAILY.title,
        icon = Icons.Filled.CalendarMonth,
        trailingBadge = if (todayStars > 0) "★ $todayStars/3" else null,
        onClick = {
            onTapHaptic()
            viewModel.startGame(GameMode.DAILY)
        },
        topColor = Color(0xFFBA68C8),
        bottomColor = Color(0xFF7B1FA2),
        height = 50.dp,
        fontSize = 17.sp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mode_daily_button")
    )

    Candy3DButton(
        text = "Daily Login Calendar",
        icon = Icons.Filled.CardGiftcard,
        trailingBadge = if (canClaimBonus) "Gift!" else "Claimed",
        onClick = {
            onTapHaptic()
            viewModel.navigateTo(AppScreen.CALENDAR)
        },
        topColor = Color(0xFFFFCA28),
        bottomColor = Color(0xFFE65100),
        height = 48.dp,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_calendar_button")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Candy3DButton(
            text = "Scores",
            icon = Icons.Filled.EmojiEvents,
            onClick = {
                onTapHaptic()
                viewModel.navigateTo(AppScreen.SCORES)
            },
            topColor = palette.secondaryAccent,
            bottomColor = palette.titleStrokeOuter,
            height = 48.dp,
            fontSize = 15.sp,
            modifier = Modifier
                .weight(1f)
                .testTag("scores_button")
        )
        Candy3DButton(
            text = "Settings",
            icon = Icons.Filled.Settings,
            onClick = {
                onTapHaptic()
                viewModel.navigateTo(AppScreen.SETTINGS)
            },
            topColor = palette.primaryAccent,
            bottomColor = palette.titleStrokeOuter,
            height = 48.dp,
            fontSize = 15.sp,
            modifier = Modifier
                .weight(1f)
                .testTag("settings_button")
        )
    }

    Candy3DButton(
        text = "Switch Parlor Theme",
        icon = Icons.Filled.Palette,
        onClick = {
            onTapHaptic()
            viewModel.randomizeTheme()
        },
        topColor = Color(0xFF4DD0E1),
        bottomColor = Color(0xFF0097A7),
        height = 46.dp,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("randomize_theme_button")
    )
}

@Composable
fun CandyShopAwningBanner(
    stripeA: Color,
    stripeB: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = 12
        val stripeW = size.width / count
        val bodyH = size.height * 0.72f

        for (i in 0 until count) {
            val color = if (i % 2 == 0) stripeA else stripeB
            drawRect(
                color = color,
                topLeft = Offset(i * stripeW, 0f),
                size = Size(stripeW + 1f, bodyH)
            )
            // Scalloped lobe shadow + fill
            drawCircle(
                color = Color.Black.copy(alpha = 0.16f),
                radius = stripeW * 0.50f,
                center = Offset(i * stripeW + stripeW * 0.5f, bodyH + 4f)
            )
            drawCircle(
                color = color,
                radius = stripeW * 0.50f,
                center = Offset(i * stripeW + stripeW * 0.5f, bodyH)
            )
        }

        // Top gloss bar
        val gloss = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, bodyH * 0.25f)
            lineTo(0f, bodyH * 0.25f)
            close()
        }
        drawPath(gloss, color = Color.White.copy(alpha = 0.22f))
    }
}
