package com.znraznra.candy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.znraznra.candy.ui.game.AppScreen
import com.znraznra.candy.ui.game.DailyCalendarScreen
import com.znraznra.candy.ui.game.GameScreen
import com.znraznra.candy.ui.game.GameViewModel
import com.znraznra.candy.ui.game.MainMenuScreen
import com.znraznra.candy.ui.game.ScoresScreen
import com.znraznra.candy.ui.game.SettingsScreen
import com.znraznra.candy.ui.theme.CandyTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> viewModel.audioManager.setForegroundState(true)
                        Lifecycle.Event.ON_PAUSE -> viewModel.audioManager.setForegroundState(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    viewModel.audioManager.setForegroundState(false)
                }
            }

            val toastTitle = viewModel.unlockedToastTitle
            LaunchedEffect(toastTitle) {
                if (toastTitle != null) {
                    delay(2600L)
                    viewModel.clearAchievementToast()
                }
            }

            CandyTheme(palette = viewModel.activePalette) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (viewModel.currentScreen) {
                        AppScreen.MENU -> MainMenuScreen(viewModel)
                        AppScreen.GAME -> GameScreen(viewModel)
                        AppScreen.SCORES -> ScoresScreen(viewModel)
                        AppScreen.CALENDAR -> DailyCalendarScreen(viewModel)
                        AppScreen.SETTINGS -> SettingsScreen(viewModel)
                    }

                    AnimatedVisibility(
                        visible = toastTitle != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(top = 12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = viewModel.activePalette.secondaryAccent,
                            shadowElevation = 8.dp
                        ) {
                            Text(
                                text = toastTitle ?: "",
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
