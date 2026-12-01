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

)
val GreenTheme = lightColorScheme(
    background = Color(0xFFFFF0E9),
    primary = Color(0xFF58AD28),
    onPrimary = White,
    onBackground = Color(0xFF59382C),
    secondary = Color(0xFF599854),
    tertiary = Color(0xFF5A8055),
    surface = Color(0xFF728A77),
)
val LightColorScheme = lightColorScheme(
    background = Color(0xFFFFF0E9),
    primary = Color(0xFFD5246B),
    onPrimary = White,
    onBackground = Color(0xFF59382C),
    secondary = Color(0xFFFDA5AC),
    tertiary = Color(0xFFFFC6BD),
    surface = Color(0xFFFFDBD7),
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

        darkTheme -> LightColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuestTypography,
        content = content
    )
}