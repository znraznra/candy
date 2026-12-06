package com.znraznra.candy.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.znraznra.candy.R
import com.znraznra.candy.ui.components.BakeryStripedCard
import com.znraznra.candy.ui.components.Candy3DButton
import com.znraznra.candy.ui.components.Candy3DText
import com.znraznra.candy.ui.components.MagicalCandyKingdomBackdrop
import com.znraznra.candy.ui.theme.LocalCandyPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScoresScreen(viewModel: GameViewModel) {
    BackHandler { viewModel.navigateTo(AppScreen.MENU) }

    val palette = LocalCandyPalette.current
    val scores by viewModel.topScores.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    var showTrophies by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM dd • HH:mm", Locale.getDefault()) }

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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        .testTag("scores_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = palette.primaryAccent
                    )
                }
                Candy3DText(
                    text = if (showTrophies) "Trophy Room" else "High Scores",
                    height = 48.dp,
                    fontSizeRatio = 0.72f,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Candy3DButton(
                    text = "Leaderboard",
                    onClick = { showTrophies = false },
                    topColor = if (!showTrophies) palette.primaryAccent else Color.Gray,
                    bottomColor = if (!showTrophies) palette.secondaryAccent else Color.DarkGray,
                    height = 46.dp,
                    modifier = Modifier.weight(1f)
                )
                Candy3DButton(
                    text = "Trophies (${achievements.count { it.isUnlocked }}/${achievements.size})",
                    onClick = { showTrophies = true },
                    topColor = if (showTrophies) palette.primaryAccent else Color.Gray,
                    bottomColor = if (showTrophies) palette.secondaryAccent else Color.DarkGray,
                    height = 46.dp,
                    modifier = Modifier.weight(1f)
                )
            }

            if (!showTrophies) {
                if (scores.isEmpty()) {
                    BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No parlor scores yet! Crunch a few candies to claim the top spot.",
                                style = MaterialTheme.typography.bodyLarge.copy(color = palette.onSurfaceText)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(scores) { item ->
                            BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.mode,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                color = palette.primaryAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                        Text(
                                            text = "${item.gridSize}x${item.gridSize} • Max Cluster ${item.maxCombo} • ${dateFormat.format(Date(item.timestamp))}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = palette.onSurfaceText.copy(alpha = 0.78f)
                                            )
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Candy3DText(
                                            text = "${item.score}",
                                            height = 34.dp,
                                            fontSizeRatio = 0.75f,
                                            modifier = Modifier.width(110.dp)
                                        )
                                        Row {
                                            repeat(item.stars.coerceIn(1, 3)) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = palette.goldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(achievements) { ach ->
                        BakeryStripedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (ach.isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (ach.isUnlocked) palette.goldAccent else Color.Gray,
                                    modifier = Modifier.size(34.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ach.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = if (ach.isUnlocked) palette.primaryAccent else palette.onSurfaceText.copy(alpha = 0.6f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = ach.description,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = palette.onSurfaceText.copy(alpha = 0.8f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
