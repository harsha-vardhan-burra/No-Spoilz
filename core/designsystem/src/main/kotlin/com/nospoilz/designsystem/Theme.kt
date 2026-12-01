package com.nospoilz.designsystem

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Brand colors - Cinematic Curtain metaphor
// Primary: Deep curtain red/burgundy
// Secondary: Warm gold/amber (theatre lights)
// Surface: Dark charcoal with subtle warmth
// Semantic: Success (emerald), Warning (amber), Error (crimson)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF8B1A1A),      // Curtain Red
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDADA),
    onPrimaryContainer = Color(0xFF4A0000),
    secondary = Color(0xFFB8860B),    // Theatre Gold
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF3D4),
    onSecondaryContainer = Color(0xFF3D2E00),
    tertiary = Color(0xFF2D5A2D),     // Deep Emerald (success)
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD4F4D4),
    onTertiaryContainer = Color(0xFF003D00),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F5),   // Warm off-white
    onBackground = Color(0xFF1D1B1B),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF1D1B1B),
    surfaceVariant = Color(0xFFE7E0DD),
    onSurfaceVariant = Color(0xFF494543),
    outline = Color(0xFF7A7573),
    outlineVariant = Color(0xFFCBC4C1),
    inverseSurface = Color(0xFF312F2F),
    inverseOnSurface = Color(0xFFF4F0EF),
    inversePrimary = Color(0xFFFFB4B4)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4B4),      // Curtain Red (lighter for dark)
    onPrimary = Color(0xFF4A0000),
    primaryContainer = Color(0xFF8B1A1A),
    onPrimaryContainer = Color(0xFFFFDADA),
    secondary = Color(0xFFFFD54F),    // Theatre Gold (lighter for dark)
    onSecondary = Color(0xFF3D2E00),
    secondaryContainer = Color(0xFFB8860B),
    onSecondaryContainer = Color(0xFFFFF3D4),
    tertiary = Color(0xFFA5D6A7),     // Emerald (lighter for dark)
    onTertiary = Color(0xFF003D00),
    tertiaryContainer = Color(0xFF2D5A2D),
    onTertiaryContainer = Color(0xFFD4F4D4),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF410002),
    errorContainer = Color(0xFF8B1A1A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1D1B1B),
    onBackground = Color(0xFFF4F0EF),
    surface = Color(0xFF1D1B1B),
    onSurface = Color(0xFFF4F0EF),
    surfaceVariant = Color(0xFF494543),
    onSurfaceVariant = Color(0xFFCBC4C1),
    outline = Color(0xFF938F8D),
    outlineVariant = Color(0xFF494543),
    inverseSurface = Color(0xFFF4F0EF),
    inverseOnSurface = Color(0xFF312F2F),
    inversePrimary = Color(0xFF8B1A1A)
)

// Spacing tokens
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}

// Border radius tokens
object Radius {
    val none = 0.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val full = 9999.dp
}

// Elevation tokens
object Elevation {
    val none = 0.dp
    val level1 = 1.dp
    val level2 = 3.dp
    val level3 = 6.dp
    val level4 = 8.dp
    val level5 = 12.dp
}

// Motion tokens
object Motion {
    val fast = 150
    val medium = 250
    val slow = 400
}

// Overlay-specific tokens
object OverlayTokens {
    val scrimOpacity = 0.96f
    val checkingScrimOpacity = 0.90f
    val minCoverHeight = 48.dp
    val minCoverWidth = 48.dp
    val revealAnimationDuration = 300
    val shakeAnimationDuration = 200
    val compactPillHeight = 40.dp
    val compactPillHorizontalPadding = 16.dp
}

// Semantic colors for easy access
object SemanticColors {
    val success = Color(0xFF2D5A2D)
    val warning = Color(0xFFB8860B)
    val attention = Color(0xFF8B1A1A)
    val neutral = Color(0xFF7A7573)
}

// Use MaterialTheme's system theme directly - default to light theme
// MaterialTheme will handle system theme automatically
@Composable
fun NoSpoilzTheme(
    darkTheme: Boolean = false, // Default to light theme; MaterialTheme handles system theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}