package fr.mrantoine.franji.storage

import android.content.Context
import android.util.JsonReader
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.collections.mutableMapOf
import org.json.JSONObject
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.ZoneId


@Serializable
data class ProgressCache(
    val progress: Map<String, Float>,
)

object ProgressStorage {
    private val progressCache = mutableMapOf<String, Float>()

    fun getProgressFullPath(
        path: String
    ): Float {
        return progressCache[path] ?: 0f
    }

    fun getProgressByPrefix(prefix: String): Float {
        val matching = progressCache.filterKeys { it.startsWith(prefix) }.values

        if (matching.isEmpty()) return 0f

        return matching.average().toFloat()
    }

    fun setProgress(
        context: Context,
        path: String,
        progress: Float
    ) {
        if (path in progressCache) {
            progressCache[path] = progress
        }
        saveCache(context)

    }


    fun loadAll(context: Context
    ) {
        val levels = CategoryStorage.getKeys(context, "Quizz")
        print(levels)
        levels.forEachIndexed { index, path ->
            val debugValue = when (index) {
                0 -> 0.78f
                1 -> 1.0f
                else -> 0f
            }
            progressCache.putIfAbsent(path, debugValue)
        }
        saveCache(context)
    }





    private val cache_file_path = "progress_cache.json"

    fun clearCache(context: Context) {
        progressCache.clear()

        val cacheFile = File(context.filesDir, cache_file_path)
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }

    fun saveCache(context: Context) {
        val cacheFile = File(context.filesDir, cache_file_path)

        val serializableCache = ProgressCache(
            progress = progressCache.toMap(),
        )

        val jsonString = Json.encodeToString(serializableCache)
        cacheFile.writeText(jsonString)
    }

    fun loadCache(context: Context) {
        val cacheFile = File(context.filesDir, cache_file_path)
        if (!cacheFile.exists()) return

        try {
            val jsonString = cacheFile.readText()
            val loadedCache = Json.decodeFromString<ProgressCache>(jsonString)

            progressCache.clear()
            progressCache.putAll(loadedCache.progress)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}








