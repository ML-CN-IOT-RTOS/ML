package com.marwanisawi.specpc.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class SpecPCExtraColors(
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val accentCyan: Color,
    val borderSubtle: Color,
    val accentGradient: Brush,
    val statusCantRun: Color,
    val statusMinimum: Color,
    val statusRecommended: Color
)

private val DarkExtraColors = SpecPCExtraColors(
    surfaceCard = DarkSurfaceCard,
    surfaceElevated = DarkSurfaceElevated,
    accentCyan = DarkAccentCyan,
    borderSubtle = DarkBorderSubtle,
    accentGradient = Brush.linearGradient(colors = listOf(DarkAccentPurple, DarkAccentCyan)),
    statusCantRun = StatusCantRunDark,
    statusMinimum = StatusMinimumDark,
    statusRecommended = StatusRecommendedDark
)

private val LightExtraColors = SpecPCExtraColors(
    surfaceCard = LightSurfaceCard,
    surfaceElevated = LightSurfaceElevated,
    accentCyan = LightAccentCyan,
    borderSubtle = LightBorderSubtle,
    accentGradient = Brush.linearGradient(colors = listOf(LightAccentPurple, LightAccentCyan)),
    statusCantRun = StatusCantRunLight,
    statusMinimum = StatusMinimumLight,
    statusRecommended = StatusRecommendedLight
)

val LocalSpecPCColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccentPurple,
    onPrimary = Color.White,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkAccentCyan,
    onSecondary = DarkBgDeep,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkAccentCyan,
    onTertiary = DarkBgDeep,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBgDeep,
    onBackground = DarkTextPrimary,
    surface = DarkSurfaceCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorderSubtle,
    outlineVariant = DarkBorderSubtle,
    error = StatusCantRunDark,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccentPurple,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightAccentCyan,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightAccentCyan,
    onTertiary = Color.White,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBgDeep,
    onBackground = LightTextPrimary,
    surface = LightSurfaceCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorderSubtle,
    outlineVariant = LightBorderSubtle,
    error = StatusCantRunLight,
    onError = Color.White
)

object SpecPCTheme {
    val extraColors: SpecPCExtraColors
        @Composable get() = LocalSpecPCColors.current
}

@Composable
fun SpecPCTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(value = LocalSpecPCColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}