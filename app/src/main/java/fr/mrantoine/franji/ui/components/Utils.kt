package fr.mrantoine.franji.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import dev.esnault.wanakana.core.Wanakana
import fr.mrantoine.franji.storage.SettingsStorage
import java.io.InputStream

fun String.formatKana(lowercase: Boolean = false): String =
    if(SettingsStorage.isRomaji()) Wanakana.toRomaji(this, upcaseKatakana = !lowercase) else this

fun String.lastSegment(): String =
    substringAfterLast('/')


fun String.dropLastSegments(n: Int = 1): String =
    split('/').dropLast(n).joinToString("/")

fun String.spaced(): String =
    replace('_', ' ')



@Composable
fun Modifier.borderGradient(color: Color = MaterialTheme.colorScheme.background, shape: Shape = RectangleShape) = this
    .border(3.dp, color.copy(alpha = 0.15f), shape)
    .border(2.dp, color.copy(alpha = 0.30f), shape)
    .border(1.dp, color.copy(alpha = 0.50f), shape)

fun loadAsset(path: String, context: Context) = context.assets.open(path).use {
    BitmapFactory.decodeStream(it).asImageBitmap()
}

fun formatDuration(seconds: Int): String {
    return when {
        seconds < 60 -> {
            "${seconds}s"
        }
        seconds < 3600 -> {
            val minutes = seconds / 60
            val remainingSeconds = seconds % 60
            if (remainingSeconds == 0) {
                "${minutes}min"
            } else {
                "${minutes}min ${remainingSeconds}s"
            }
        }
        else -> {
            val hours = seconds / 3600
            val minutes = (seconds % 3600) / 60

            if (minutes == 0) {
                "${hours}h"
            } else {
                "${hours}h ${minutes}min"
            }
        }
    }
}

