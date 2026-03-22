package com.oms.call.ui.theme

import android.app.Activity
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
    primary = PrimaryBlueLight,
    onPrimary = Color.Black,

    secondary = PrimaryBlue,
    onSecondary = Color.Black,

    background = Color(0xFF0F1115),
    onBackground = Color(0xFFE6E6E6),

    surface = Color(0xFF1A1C1E),
    onSurface = Color(0xFFE6E6E6),

    error = EndCallRed,
    onError = Color.Black,

    outline = Color(0xFF2C2C2E),

    surfaceVariant = Color(0xFF2A2D31),
    onSurfaceVariant = Color(0xFFB0B0B5)
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,

    secondary = PrimaryBlueLight,
    onSecondary = Color.White,

    background = BackgroundLight,
    onBackground = TextPrimary,

    surface = SurfaceLight,
    onSurface = TextPrimary,

    error = EndCallRed,
    onError = Color.White,

    outline = DividerColor,

    surfaceVariant = IconBackground,
    onSurfaceVariant = TextSecondary
)

@Composable
fun CallTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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