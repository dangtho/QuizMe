package com.dangtho.quizeme.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme

@Immutable
data class VibeSemanticColors(
    val success: Color,
    val warning: Color,
    val info: Color,
)

internal val LightSemanticColors = VibeSemanticColors(
    success = SuccessLight,
    warning = WarningLight,
    info = InfoLight,
)

internal val DarkSemanticColors = VibeSemanticColors(
    success = SuccessDark,
    warning = WarningDark,
    info = InfoDark,
)

internal val LocalVibeSemanticColors = staticCompositionLocalOf {
    LightSemanticColors
}

val MaterialTheme.vibeColors: VibeSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalVibeSemanticColors.current
