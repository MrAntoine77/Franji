package fr.mrantoine.franji.ui.theme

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

val DarkColorScheme = darkColorScheme(
    background = DarkColors.background,
    primary = DarkColors.primary,
    onPrimary = DarkColors.onPrimary,
    onBackground = DarkColors.onBackground,
    secondary = DarkColors.secondary,
    tertiary = DarkColors.tertiary,
    surface = DarkColors.surface,
    surfaceBright = DarkColors.surfaceBright
)

val LightColorScheme = lightColorScheme(
    background = LightColors.background,
    primary = LightColors.primary,
    onPrimary = LightColors.onPrimary,
    onBackground = LightColors.onBackground,
    secondary = LightColors.secondary,
    tertiary = LightColors.tertiary,
    surface = LightColors.surface,
    surfaceBright = LightColors.surfaceBright
)

@Composable
fun FranjiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
        typography = QuestTypography,
        content = content
    )
}