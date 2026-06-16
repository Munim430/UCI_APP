package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = UciSecondaryDark,
    secondary = UciSecondary,
    tertiary = UciTertiary,
    background = UciBackgroundDark,
    surface = UciSurfaceDark,
    onPrimary = UciPrimary,
    onSecondary = UciPrimary,
    onBackground = UciTextMainDark,
    onSurface = UciTextMainDark
)

private val LightColorScheme = lightColorScheme(
    primary = UciPrimary,
    secondary = UciSecondary,
    tertiary = UciTertiary,
    background = UciBackground,
    surface = UciSurface,
    onPrimary = UciSurface,
    onSecondary = UciSurface,
    onBackground = UciTextMain,
    onSurface = UciTextMain
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamic color disabled for strict UCI brand consistency
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
