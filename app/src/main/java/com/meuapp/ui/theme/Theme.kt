package com.meuapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// ==========================================
// ColorSchemes
// ==========================================
private val DarkColorScheme = darkColorScheme(
    primary = SynapsePrimary,
    onPrimary = SynapseOnPrimary,
    primaryContainer = SynapsePrimaryContainer,
    onPrimaryContainer = SynapseOnPrimaryContainer,
    background = SynapseBackground,
    onBackground = SynapseOnBackground,
    surface = SynapseSurface,
    onSurface = SynapseOnSurface,
    surfaceVariant = SynapseSurfaceVariant,
    onSurfaceVariant = SynapseOnSurfaceVariant,
    surfaceContainer = SynapseSurfaceContainer,
    outline = SynapseOutline,
    outlineVariant = SynapseOutlineVariant,
    error = SynapseError,
    onError = SynapseOnError,
    errorContainer = SynapseErrorContainer,
    onErrorContainer = SynapseOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = SynapseLightPrimary,
    onPrimary = SynapseLightOnPrimary,
    primaryContainer = SynapseLightPrimaryContainer,
    onPrimaryContainer = SynapseLightOnPrimaryContainer,
    background = SynapseLightBackground,
    onBackground = SynapseLightOnBackground,
    surface = SynapseLightSurface,
    onSurface = SynapseLightOnSurface,
    surfaceVariant = SynapseLightSurfaceVariant,
    onSurfaceVariant = SynapseLightOnSurfaceVariant,
    surfaceContainer = SynapseLightSurfaceContainer,
    outline = SynapseLightOutline,
    outlineVariant = SynapseLightOutlineVariant,
    error = SynapseLightError,
    onError = SynapseLightOnError,
    errorContainer = SynapseLightErrorContainer,
    onErrorContainer = SynapseLightOnErrorContainer
)

// ==========================================
// Shapes
// ==========================================
val SynapseShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// ==========================================
// SynapseTheme
// ==========================================
@Composable
fun SynapseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Ajusta a barra de status para combinar com o fundo
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SynapseTypography,
        shapes = SynapseShapes,
        content = content
    )
}
