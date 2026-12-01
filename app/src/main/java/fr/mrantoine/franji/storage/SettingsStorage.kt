package fr.mrantoine.franji.storage

import android.content.Context
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SettingsCache(
    var isRomaji: Boolean = false,
    var drawLessons: Boolean = true
)

object SettingsStorage {
    private var settings = SettingsCache()

    fun isRomaji(): Boolean {
        return settings.isRomaji
    }

    fun setRomaji(context: Context, isRomaji: Boolean) {
        settings.isRomaji = isRomaji
        saveData(context)
    }

    fun isDrawLessons() : Boolean {
        return settings.drawLessons
    }

    fun setDrawLessons(context: Context, drawLessons: Boolean) {
        settings.drawLessons = drawLessons
        saveData(context)
    }

    private val settings_path = "settings_cache.json"

    fun saveData(context: Context) {
        Log.i("DEBUG_tag", "Settings save cache")

        val file = File(context.filesDir, settings_path)
        val jsonText = Json.encodeToString(SettingsCache.serializer(), settings)
        file.writeText(jsonText)
    }

    fun loadData(context: Context) {
        Log.i("DEBUG_tag", "Settings load cache")

        val file = File(context.filesDir, settings_path)
        if (!file.exists()) {
            settings = SettingsCache()
            return
        }
        val jsonText = file.readText()

        try {
            settings = Json.decodeFromString(SettingsCache.serializer(), jsonText)
        } catch (e: Exception) {
            settings = SettingsCache()
        }
    }
}








