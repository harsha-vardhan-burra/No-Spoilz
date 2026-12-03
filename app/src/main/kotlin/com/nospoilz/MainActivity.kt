package com.nospoilz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nospoilz.navigation.NoSpoilzAppNavHost
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme

@Composable
fun NoSpoilzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF8B1A1A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDADA),
    onPrimaryContainer = Color(0xFF4A0000),
    secondary = Color(0xFFB8860B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF3D4),
    onSecondaryContainer = Color(0xFF3D2E00),
    tertiary = Color(0xFF2D5A2D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD4F4D4),
    onTertiaryContainer = Color(0xFF003D00),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F5),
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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoSpoilzTheme {
                NoSpoilzAppNavHost()
            }
        }
    }
}