package com.znraznra.candy.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.znraznra.candy.BuildConfig
import com.znraznra.candy.R
import com.znraznra.candy.ui.components.BakeryStripedCard
import com.znraznra.candy.ui.components.Candy3DButton
import com.znraznra.candy.ui.components.Candy3DText
import com.znraznra.candy.ui.components.MagicalCandyKingdomBackdrop
import com.znraznra.candy.ui.theme.CandyPalettes
import com.znraznra.candy.ui.theme.LocalCandyPalette
import com.znraznra.candy.ui.theme.ParlorThemeId

@Composable
fun SettingsScreen(viewModel: GameViewModel) {
    BackHandler { viewModel.navigateTo(AppScreen.MENU) }

    val palette = LocalCandyPalette.current
    val haptic = LocalHapticFeedback.current
    var showResetConfirm by remember { mutableStateOf(false) }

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
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = palette.primaryAccent
                    )
                }
                Candy3DText(
                    text = "Settings & About",
                    height = 48.dp,
                    fontSizeRatio = 0.72f,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            // Audio & Haptics Card
            BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Audio & Haptics",
                        style = MaterialTheme.typography.titleLarge.copy(color = palette.primaryAccent)
                    )
                    SettingsToggleRow(
                        title = "Cozy Background Music",
                        subtitle = "Whimsical Pastel Macaron music-box waltz",
                        checked = viewModel.bgmEnabled,
                        onCheckedChange = {
                            if (viewModel.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setBgm(it)
                        },
                        testTag = "toggle_bgm"
                    )
                    SettingsToggleRow(
                        title = "Candy Crunch Sound Effects",
                        subtitle = "Musical chimes on crunches, combos & rewards",
                        checked = viewModel.soundEnabled,
                        onCheckedChange = {
                            if (viewModel.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setSound(it)
                        },
                        testTag = "toggle_sound"
                    )
                    SettingsToggleRow(
                        title = "Tactile Haptic Feedback",
                        subtitle = "Gentle vibration on candy taps & boosters",
                        checked = viewModel.hapticsEnabled,
                        onCheckedChange = {
                            viewModel.setHaptics(it)
                            if (it) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        testTag = "toggle_haptics"
                    )
                }
            }

            // Visual & Accessibility Card
            BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Visual & Accessibility",
                        style = MaterialTheme.typography.titleLarge.copy(color = palette.primaryAccent)
                    )
                    SettingsToggleRow(
                        title = "Color-Blind Candy Symbols",
                        subtitle = "Emboss distinct geometric marks on every candy",
                        checked = viewModel.colorBlindMode,
                        onCheckedChange = {
                            if (viewModel.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setColorBlind(it)
                        },
                        testTag = "toggle_color_blind"
                    )
                    SettingsToggleRow(
                        title = "High-Contrast Candy Outlines",
                        subtitle = "Crisp white rims around every game piece",
                        checked = viewModel.highContrastOutlines,
                        onCheckedChange = {
                            if (viewModel.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setHighContrast(it)
                        },
                        testTag = "toggle_high_contrast"
                    )
                    SettingsToggleRow(
                        title = "Reduced Motion",
                        subtitle = "Calm scenery & minimal board tilt",
                        checked = viewModel.reducedMotion,
                        onCheckedChange = {
                            if (viewModel.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setReducedMotionEnabled(it)
                        },
                        testTag = "toggle_reduced_motion"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Default Tray Size",
                            style = MaterialTheme.typography.bodyLarge.copy(color = palette.onSurfaceText)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = viewModel.preferredGridSize == 10,
                                onClick = { viewModel.setGridSize(10) },
                                label = { Text("10×10") }
                            )
                            FilterChip(
                                selected = viewModel.preferredGridSize == 12,
                                onClick = { viewModel.setGridSize(12) },
                                label = { Text("12×12") }
                            )
                        }
                    }
                }
            }

            // Theme Picker Card
            BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Candy Shop Theme",
                        style = MaterialTheme.typography.titleLarge.copy(color = palette.primaryAccent)
                    )
                    ParlorThemeId.entries.forEach { themeId ->
                        val preview = CandyPalettes.byId(themeId)
                        val isSelected = viewModel.selectedThemeId == themeId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) palette.primaryAccent.copy(alpha = 0.16f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) palette.primaryAccent else palette.hudPanelBorder.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { viewModel.selectTheme(themeId) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preview.skyTop))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preview.primaryAccent))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preview.secondaryAccent))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = themeId.displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = palette.onSurfaceText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = themeId.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.onSurfaceText.copy(alpha = 0.75f)
                                    )
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = palette.primaryAccent
                                )
                            }
                        }
                    }
                }
            }

            // About Card
            BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Candy3DText(
                        text = "Candy!",
                        height = 54.dp,
                        fontSizeRatio = 0.78f,
                        arched = true
                    )
                    Text(
                        text = "A 100% offline 3D confectionery puzzle game optimized for low-memory Android devices.",
                        style = MaterialTheme.typography.bodyLarge.copy(color = palette.onSurfaceText)
                    )
                    HorizontalDivider(color = palette.hudPanelBorder.copy(alpha = 0.4f))
                    Text(
                        text = "Developer: ${BuildConfig.DEVELOPER_NAME}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = palette.primaryAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "Project Name: ${BuildConfig.PROJECT_NAME}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = palette.onSurfaceText)
                    )
                    Text(
                        text = "Application ID: ${BuildConfig.APPLICATION_ID}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = palette.onSurfaceText)
                    )
                    Text(
                        text = "Version: ${BuildConfig.VERSION_NAME} • Licensed under MIT License",
                        style = MaterialTheme.typography.bodyMedium.copy(color = palette.onSurfaceText)
                    )
                }
            }

            Candy3DButton(
                text = "Reset High Scores & Trophies",
                onClick = { showResetConfirm = true },
                topColor = Color(0xFFE53935),
                bottomColor = Color(0xFFB71C1C),
                height = 48.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_data_button")
            )
        }

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                title = { Text("Clear Parlor Ledger?") },
                text = { Text("This removes all locally saved high scores, trophies, daily login calendar streaks, and puzzle records.") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.resetAllStats()
                        showResetConfirm = false
                    }) {
                        Text("Clear")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showResetConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalCandyPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = palette.onSurfaceText,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = palette.onSurfaceText.copy(alpha = 0.75f)
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
