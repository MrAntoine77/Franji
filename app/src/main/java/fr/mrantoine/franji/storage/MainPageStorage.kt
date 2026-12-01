package fr.mrantoine.franji.storage

import android.content.Context
import android.util.Log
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

object MainPageStorage {
    private val main_page_path = "main_page.json"
    private var mainPageCache = mutableMapOf<String, MainPageItem>()

    fun getAllPages(): Map<String, MainPageItem> {
        return mainPageCache
    }

    fun loadAll(context: Context) {
        Log.i("DEBUG_tag", "LoadAll MainPage")
        if (mainPageCache.isEmpty()) {
            Log.w("DEBUG_tag", "└ Memory access : main_page.json")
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
}

