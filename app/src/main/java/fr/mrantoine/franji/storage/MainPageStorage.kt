package fr.mrantoine.franji.storage

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File


@Serializable
data class MainPageItem(
    val name: String = "",
    val description: String = "",
    val categories: List<String> = emptyList(),
    val thumbnail: String = "",
    val packs: List<String> = emptyList(),
)

@Serializable
data class MainPageCache(
    val mainPage: Map<String, MainPageItem>,
)

object MainPageStorage {
    private val main_page_path = "main_page.json"
    private var mainPageCache = mutableMapOf<String, MainPageItem>()

    fun getAllPages(): Map<String, MainPageItem> {
        return mainPageCache
    }

    fun loadAll(context: Context) {
        if (mainPageCache.isEmpty()) {

            val jsonString = context.assets.open(main_page_path)
                .bufferedReader()
                .use { it.readText() }

            val json = Json {
                ignoreUnknownKeys = true
            }

            val map: Map<String, MainPageItem> =
                json.decodeFromString(jsonString)

            map.forEach { (key, page) ->
                mainPageCache[key] = page
            }
        }
    }


    private val cache_file_path = "main_page_cache.json"

    fun clearCache(context: Context) {
        mainPageCache.clear()

        val cacheFile = File(context.filesDir, cache_file_path)
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }


    fun saveCache(context: Context) {
        val cacheFile = File(context.filesDir, cache_file_path)

        val serializableCache = MainPageCache(
            mainPage = mainPageCache.toMap()
        )

        val jsonString = Json.encodeToString(serializableCache)
        cacheFile.writeText(jsonString)
    }

    fun loadCache(context: Context) {
        val cacheFile = File(context.filesDir, cache_file_path)
        if (!cacheFile.exists()) return

        try {
            val jsonString = cacheFile.readText()
            val loadedCache = Json.decodeFromString<MainPageCache>(jsonString)

            mainPageCache.clear()
            mainPageCache.putAll(loadedCache.mainPage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

