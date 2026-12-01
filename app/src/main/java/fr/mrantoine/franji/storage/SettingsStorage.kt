package fr.mrantoine.franji.storage

import android.content.Context
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File


@Serializable
data class SettingsCache(
    var isRomaji: Boolean = false,
    var restCacheOnLaunch: Boolean = false,
    var drawLessons: Boolean = true
)

object SettingsStorage {
    private var settings = SettingsCache()

    fun isRomaji(): Boolean {
        return settings.isRomaji
    }

    fun setRomaji(isRomaji: Boolean) {
        settings.isRomaji = isRomaji
    }

    fun isRestCacheOnLaunch(): Boolean {
        return settings.restCacheOnLaunch
    }

    fun setRestCacheOnLaunch(reset: Boolean) {
        settings.restCacheOnLaunch = reset
    }

    fun isDrawLessons() : Boolean {
        return settings.drawLessons
    }

    fun setDrawLessons(drawLessons: Boolean) {
        settings.drawLessons = drawLessons
    }

    private val settings_path = "settings_cache.json"

    fun clearCache(context: Context) {
        Log.i("DEBUG_tag", "Settings clear cache")

        val cacheFile = File(context.filesDir, settings_path)
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }

    fun saveCache(context: Context) {
        Log.i("DEBUG_tag", "Settings save cache")

        val file = File(context.filesDir, settings_path)
        val jsonText = Json.encodeToString(SettingsCache.serializer(), settings)
        file.writeText(jsonText)
    }

    fun loadCache(context: Context) {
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








