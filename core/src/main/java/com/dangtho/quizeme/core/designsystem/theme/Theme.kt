package com.dangtho.quizeme.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Violet40,
    onPrimary = Color.White,
    primaryContainer = Violet90,
    onPrimaryContainer = Violet20,
    secondary = Coral40,
    onSecondary = Color.White,
    secondaryContainer = Coral90,
    onSecondaryContainer = Coral20,
    background = Cream98,
    onBackground = Ink10,
    surface = Color.White,
    onSurface = Ink10,
    surfaceVariant = Lavender95,
    onSurfaceVariant = Slate30,
    outline = Color(0xFF7C747D),
    error = Error40,
    onError = Color.White,
    errorContainer = Error90,
    onErrorContainer = Error20,
)

private val DarkColors = darkColorScheme(
    primary = Violet80,
    onPrimary = Violet20,
    primaryContainer = Color(0xFF4B349E),
    onPrimaryContainer = Violet90,
    secondary = Coral80,
    onSecondary = Coral20,
    secondaryContainer = Color(0xFF862840),
    onSecondaryContainer = Coral90,
    background = Night06,
    onBackground = Cream90,
    surface = Night10,
    onSurface = Cream90,
    surfaceVariant = Night16,
    onSurfaceVariant = Lavender90,
    outline = Color(0xFF968E97),
    error = Error80,
    onError = Error20,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Error90,
)

@Composable
fun VibeCheckTheme(
    themeMode: ThemeMode = ThemeMode.System,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    CompositionLocalProvider(
        LocalVibeSemanticColors provides if (useDarkTheme) {
            DarkSemanticColors
        } else {
            LightSemanticColors
        },
    ) {
        MaterialTheme(
            colorScheme = if (useDarkTheme) DarkColors else LightColors,
            typography = VibeCheckTypography,
            shapes = VibeCheckShapes,
            content = content,
        )
    }
}
