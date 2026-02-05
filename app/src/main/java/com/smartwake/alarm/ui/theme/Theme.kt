package com.smartwake.alarm.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = PremiumPrimary,
    secondary = PremiumSecondary,
    background = PremiumDarkBackground,
    surface = PremiumDarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = PremiumSecondary, // For less prominent text
    primaryContainer = PremiumPrimary.copy(alpha = 0.1f), // Subtle primary container
    secondaryContainer = PremiumSecondary.copy(alpha = 0.1f),
    outline = PremiumSecondary.copy(alpha = 0.3f), // Borders and dividers
    outlineVariant = PremiumSecondary.copy(alpha = 0.15f) // Softer borders
)

private val LightColorScheme = lightColorScheme(
    primary = PremiumLightPrimary,
    secondary = PremiumLightSecondary,
    background = PremiumLightBackground,
    surface = PremiumLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
    onSurfaceVariant = PremiumLightSecondary, // For less prominent text
    primaryContainer = PremiumLightPrimary.copy(alpha = 0.1f), // Subtle primary container
    secondaryContainer = PremiumLightSecondary.copy(alpha = 0.1f),
    outline = PremiumLightSecondary.copy(alpha = 0.3f), // Borders and dividers
    outlineVariant = PremiumLightSecondary.copy(alpha = 0.15f) // Softer borders
)

@Composable
fun SmartWakeAlarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Changed to false to enforce the premium theme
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
