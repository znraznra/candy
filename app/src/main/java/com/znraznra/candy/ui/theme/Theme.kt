package com.znraznra.candy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalCandyPalette = staticCompositionLocalOf { CandyPalettes.PastelMacaron }

@Composable
fun CandyTheme(
    palette: CandyParlorPalette = CandyPalettes.PastelMacaron,
    content: @Composable () -> Unit
) {
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primaryAccent,
            secondary = palette.secondaryAccent,
            tertiary = palette.goldAccent,
            background = palette.skyTop,
            surface = palette.cardSurface,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.onSurfaceText,
            onSurface = palette.onSurfaceText
        )
    } else {
        lightColorScheme(
            primary = palette.primaryAccent,
            secondary = palette.secondaryAccent,
            tertiary = palette.goldAccent,
            background = palette.skyBottom,
            surface = palette.cardSurface,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.onSurfaceText,
            onSurface = palette.onSurfaceText
        )
    }

    CompositionLocalProvider(LocalCandyPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CandyTypography,
            content = content
        )
    }
}
