package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = NaturalPrimary,
    onPrimary = Color.White,
    primaryContainer = NaturalPrimaryContainer,
    onPrimaryContainer = NaturalOnPrimaryContainer,
    secondary = NaturalSecondary,
    onSecondary = Color.White,
    secondaryContainer = NaturalSecondaryContainer,
    tertiary = NaturalTertiary,
    onTertiary = Color(0xFF332A00),
    tertiaryContainer = NaturalTertiaryContainer,
    background = NaturalBackground,
    onBackground = NaturalOnSurface,
    surface = NaturalSurface,
    onSurface = NaturalOnSurface,
    surfaceVariant = NaturalSurfaceVariant,
    onSurfaceVariant = NaturalPrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),               // Emerald Mint
    onPrimary = Color(0xFF0F3818),
    primaryContainer = Color(0xFF1E3A2B),       // Deep Forest
    onPrimaryContainer = Color(0xFFA5D6A7),
    secondary = Color(0xFF80CBC4),             // Soft Turquoise Teal
    onSecondary = Color(0xFF003732),
    secondaryContainer = Color(0xFF004D40),
    tertiary = Color(0xFFFFD54F),               // Warm Amber Gold
    onTertiary = Color(0xFF3E2723),
    tertiaryContainer = Color(0xFF4A3B00),
    background = Color(0xFF12181B),             // Deep Obsidian Slate
    onBackground = Color(0xFFECEFF1),
    surface = Color(0xFF1E252B),                // Sleek Midnight Surface
    onSurface = Color(0xFFECEFF1),
    surfaceVariant = Color(0xFF283038),         // Soft Slate Card Variant
    onSurfaceVariant = Color(0xFFCFD8DC)
)

@Composable
fun KidsExpenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
