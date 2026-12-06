package com.znraznra.candy.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.znraznra.candy.R
import com.znraznra.candy.ui.components.*
import com.znraznra.candy.ui.theme.LocalCandyPalette

@Composable
fun DailyCalendarScreen(viewModel: GameViewModel) {
    BackHandler { viewModel.navigateTo(AppScreen.MENU) }

    val palette = LocalCandyPalette.current
    val haptic = LocalHapticFeedback.current
    val loginStatus by viewModel.dailyLoginStatus.collectAsStateWithLifecycle()
    val canClaim = viewModel.canClaimTodayBonus(loginStatus)
    val nextDayToClaim = if (loginStatus.streakDay >= 7) 1 else loginStatus.streakDay + 1

    Box(modifier = Modifier.fillMaxSize()) {
        MagicalCandyKingdomBackdrop(reducedMotion = viewModel.reducedMotion)

        CandyShopAwningBanner(
            stripeA = palette.caneStripeA,
            stripeB = palette.caneStripeB,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(AppScreen.MENU) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("calendar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = palette.primaryAccent
                    )
                }
                Candy3DText(
                    text = "Sweet Calendar",
                    height = 48.dp,
                    fontSizeRatio = 0.72f,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            // Parlor Pantry Inventory Summary
            BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Parlor Pantry • ${loginStatus.totalDaysClaimed} Total Logins",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = palette.primaryAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "Boosters ready for your next game: ${loginStatus.pantryMallets} Mallets • ${loginStatus.pantryShuffles} Shuffles • ${loginStatus.pantryExtras} Extras",
                        style = MaterialTheme.typography.bodySmall.copy(color = palette.onSurfaceText)
                    )
                    Text(
                        text = "Starter Power-Candies: ${loginStatus.pantryStripedStarters} Striped • ${loginStatus.pantryWrappedStarters} Wrapped • ${loginStatus.pantryRainbowStarters} Rainbow Truffles",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = palette.secondaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // 7-Day Visual Candy Calendar Grid (Days 1-6 in 2 rows of 3, Day 7 Grand Prize)
            val rewards = viewModel.calendarRewards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (rowIdx in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (colIdx in 0..2) {
                            val reward = rewards[rowIdx * 3 + colIdx]
                            val isClaimed = if (canClaim) reward.day <= loginStatus.streakDay && loginStatus.streakDay < 7 else reward.day <= loginStatus.streakDay
                            val isTodayTarget = canClaim && reward.day == nextDayToClaim
                            CalendarDayTile(
                                reward = reward,
                                isClaimed = isClaimed,
                                isToday = isTodayTarget,
                                colorBlindMode = viewModel.colorBlindMode,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Grand Day 7 Royal Truffle Tile
                val day7 = rewards[6]
                val day7Claimed = !canClaim && loginStatus.streakDay == 7
                val day7Today = canClaim && nextDayToClaim == 7
                CalendarDayTile(
                    reward = day7,
                    isClaimed = day7Claimed,
                    isToday = day7Today,
                    colorBlindMode = viewModel.colorBlindMode,
                    isGrandPrize = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Candy3DButton(
                text = if (canClaim) "Claim Day $nextDayToClaim Treat!" else "Today's Treat Claimed!",
                icon = if (canClaim) Icons.Filled.CardGiftcard else Icons.Filled.Check,
                onClick = {
                    if (canClaim) {
                        if (viewModel.hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        viewModel.claimDailyLoginBonus()
                    }
                },
                topColor = if (canClaim) Color(0xFFFFB74D) else Color(0xFF81C784),
                bottomColor = if (canClaim) Color(0xFFF57C00) else Color(0xFF388E3C),
                height = 56.dp,
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("claim_daily_bonus_button")
            )
        }
    }
}

@Composable
private fun CalendarDayTile(
    reward: DailyCalendarReward,
    isClaimed: Boolean,
    isToday: Boolean,
    colorBlindMode: Boolean,
    modifier: Modifier = Modifier,
    isGrandPrize: Boolean = false
) {
    val palette = LocalCandyPalette.current
    val shape = RoundedCornerShape(18.dp)
    val borderColor = when {
        isToday -> palette.goldAccent
        isClaimed -> Color(0xFF66BB6A)
        else -> palette.hudPanelBorder.copy(alpha = 0.55f)
    }

    val (flavor, power) = when (reward.day) {
        1 -> CandyFlavor.CHERRY_BEAN to SpecialPower.NONE
        2 -> CandyFlavor.SWIRL_TAFFY to SpecialPower.NONE
        3 -> CandyFlavor.BLUEBERRY_BONBON to SpecialPower.STRIPED_H
        4 -> CandyFlavor.LEMON_DROP to SpecialPower.NONE
        5 -> CandyFlavor.GRAPE_CLUSTER to SpecialPower.WRAPPED_BOMB
        6 -> CandyFlavor.MINT_PILLOW to SpecialPower.NONE
        else -> CandyFlavor.PEACH_HEART to SpecialPower.RAINBOW_TRUFFLE
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    when {
                        isToday -> listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3))
                        isClaimed -> listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
                        else -> listOf(palette.hudPanelBg, palette.hudPanelStripe)
                    }
                )
            )
            .border(width = if (isToday) 3.dp else 2.dp, color = borderColor, shape = shape)
            .padding(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Day ${reward.day}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isToday) Color(0xFFE65100) else palette.primaryAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isClaimed -> Color(0xFF43A047)
                                isToday -> palette.goldAccent
                                else -> Color.Gray.copy(alpha = 0.35f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isClaimed -> Icons.Filled.Check
                            isToday -> Icons.Filled.CardGiftcard
                            else -> Icons.Filled.Lock
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .size(if (isGrandPrize) 54.dp else 44.dp)
            ) {
                draw3DCandyPiece(
                    flavor = flavor,
                    power = power,
                    cx = size.width / 2f,
                    cy = size.height / 2f,
                    cellSize = size.minDimension,
                    zLift = if (isToday) 0.4f else 0f,
                    isSelected = isToday,
                    colorBlindMode = colorBlindMode
                )
            }

            Text(
                text = reward.title,
                maxLines = 1,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = palette.onSurfaceText,
                    fontWeight = FontWeight.ExtraBold
                )
            )
            Text(
                text = reward.rewardSummary,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.onSurfaceText.copy(alpha = 0.78f),
                    fontSize = 10.sp
                )
            )
        }
    }
}
