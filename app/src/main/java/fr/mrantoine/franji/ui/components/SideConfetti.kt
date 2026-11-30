package fr.mrantoine.franji.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Size
import java.util.concurrent.TimeUnit

@Composable
fun SideConfetti(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary.toArgb()
    val secondary = MaterialTheme.colorScheme.secondary.toArgb()
    val tertiary = MaterialTheme.colorScheme.tertiary.toArgb()

    val parties = remember(primary, secondary, tertiary) {
        val colors = listOf(primary, secondary, tertiary)
        val emitter = Emitter(duration = 300, TimeUnit.MILLISECONDS).max(80)
        val sizes = listOf(Size.MEDIUM, Size.LARGE, Size(sizeInDp = 14))

        listOf(
            Party(
                angle = 295,
                spread = 40,
                speed = 15f,
                maxSpeed = 35f,
                damping = 0.975f,
                colors = colors,
                size = sizes,
                emitter = emitter,
                position = Position.Relative(0.0, 1.0)
            ),
            Party(
                angle = 245,
                spread = 40,
                speed = 15f,
                maxSpeed = 35f,
                damping = 0.975f,
                colors = colors,
                size = sizes,
                emitter = emitter,
                position = Position.Relative(1.0, 1.0)
            )
        )
    }

    KonfettiView(
        modifier = modifier.fillMaxSize(),
        parties = parties
    )
}