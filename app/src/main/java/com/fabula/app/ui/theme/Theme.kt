package com.fabula.app.ui.theme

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
    primary = SkyBlue40,
    onPrimary = Color.White,
    primaryContainer = SkyBlue80,
    onPrimaryContainer = SkyBlue10,

    secondary = Tangerine40,
    onSecondary = Color.White,
    secondaryContainer = Tangerine80,
    onSecondaryContainer = Tangerine10,

    background = WarmNeutral99,
    onBackground = WarmNeutral10,

    surface = WarmNeutral99,
    onSurface = WarmNeutral10,
    surfaceVariant = WarmNeutral90,
    onSurfaceVariant = WarmNeutral40,

    outline = WarmNeutral80,
    outlineVariant = WarmNeutral90,

    error = ErrorRed40,
    onError = Color.White,
    errorContainer = ErrorRed80,
    onErrorContainer = ErrorRed10,
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlue80,
    onPrimary = SkyBlue20,
    primaryContainer = SkyBlue40,
    onPrimaryContainer = SkyBlue90,

    secondary = Tangerine80,
    onSecondary = Tangerine20,
    secondaryContainer = Tangerine40,
    onSecondaryContainer = Tangerine90,

    background = WarmNeutral10,
    onBackground = WarmNeutral90,

    surface = WarmNeutral10,
    onSurface = WarmNeutral90,
    surfaceVariant = WarmNeutral20,
    onSurfaceVariant = WarmNeutral80,

    outline = WarmNeutral40,
    outlineVariant = WarmNeutral20,

    error = ErrorRed80,
    onError = ErrorRed10,
    errorContainer = ErrorRed40,
    onErrorContainer = ErrorRed90,
)

/**
 * Global app theme. [dynamicColor] is intentionally false so the carefully
 * chosen warm, child-friendly palette is always applied.
 */
@Composable
fun FabulaTheme(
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
        typography = FabulaTypography,
        shapes = FabulaShapes,
        content = content
    )
}
