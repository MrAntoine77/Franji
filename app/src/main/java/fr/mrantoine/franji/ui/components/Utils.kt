package fr.mrantoine.franji.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import dev.esnault.wanakana.core.Wanakana
import fr.mrantoine.franji.storage.SettingsStorage

fun String.formatKana(lowercase: Boolean = false): String =
    if(SettingsStorage.isRomaji()) Wanakana.toRomaji(this, upcaseKatakana = !lowercase) else this

fun String.lastSegment(): String =
    substringAfterLast('/').replace('_', ' ')


fun String.dropLastSegments(n: Int = 1): String =
    split('/').dropLast(n).joinToString("/")

fun String.spaced(): String =
    replace('_', ' ')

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