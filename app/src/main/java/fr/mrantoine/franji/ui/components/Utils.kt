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

fun String.spaced(): String =
    replace('_', ' ')

fun loadAsset(path: String, context: Context) = context.assets.open(path).use {
    BitmapFactory.decodeStream(it).asImageBitmap()
}
