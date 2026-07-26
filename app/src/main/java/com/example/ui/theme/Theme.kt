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
    primary = NaturalPrimaryContainer,
    onPrimary = NaturalOnPrimaryContainer,
    primaryContainer = NaturalPrimary,
    secondary = NaturalSecondaryContainer,
    tertiary = NaturalTertiaryContainer,
    background = Color(0xFF23221E),
    onBackground = Color(0xFFECEADF),
    surface = Color(0xFF2D2C27),
    onSurface = Color(0xFFECEADF)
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
