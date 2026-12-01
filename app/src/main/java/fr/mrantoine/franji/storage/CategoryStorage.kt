package fr.mrantoine.franji.storage

import android.content.Context
import android.util.JsonReader
import android.util.Log
import androidx.compose.runtime.key
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.collections.mutableMapOf
import java.io.InputStreamReader

@Serializable
data class CategoryCache(
    val keys:       Map<String, Array<String>>,
    val categories: Map<String, Array<String>>,
    val worldInfo: Map<String, WorldInfo>
)


@Serializable
data class WorldInfo(
    val title: String = "",
    val thumbnail: String = "",
    val sticker: String = ""
)


object CategoryStorage {
    private val categories_path = "categories.json"
    private val worldInfo_path = "worldInfo.json"

    private val keysCache = mutableMapOf<String, Array<String>>()
    // exemple : "Monde_1" => ["Monde_1/Niveau_1, Monde_1/Niveau_2"...]


    private val categoryByPathCache = mutableMapOf<String, Array<String>>()
    // exemple : "Monde_1/Niveau_1 => ["kanji1", "kanji2"...]

    private val worldInfoCache = mutableMapOf<String,WorldInfo>()



    fun getKeys(
        context: Context,
        prefix: String = "",
    ): Array<String> {
        keysCache[prefix]?.let { return it }
        val keys = mutableListOf<String>()

        Log.w("DEBUG_tag", "Memory access : categories.json (getKeys) - $prefix")
        context.assets.open(categories_path).use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    val matches = name.startsWith(prefix)
                    if (matches) keys.add(name)
                    reader.skipValue()
                }
                reader.endObject()
            }
        }

        val result = keys.toTypedArray()
        if (result.isNotEmpty()) {
            keysCache[prefix] = result
        }
        return result
    }



    fun getWorldPaths(
        context: Context,
        prefix: String = ""
    ): List<String> {

        if(keysCache.isEmpty()) {
            loadAllKeys(context)
        }
        return keysCache.keys
            .filter { it.startsWith(prefix) }
            .map { it.removeSuffix("/") }
    }


    fun getCategoryByPath(
        context: Context,
        path: String
    ): Array<String> {
        categoryByPathCache[path]?.let { return it }
        Log.w("DEBUG_tag", "Memory access : categories.json (getCategoryByPath) -> $path")
        val jsonString = context.assets.open(categories_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, List<String>> =
            Json.decodeFromString(jsonString)


        map[path]?.let {
            categoryByPathCache[path] = it.toTypedArray()
            return categoryByPathCache[path]!!
        }
        return emptyArray()
    }

    fun getCategoryByPrefix(
        context: Context,
        prefix: String
    ): Array<String> {
        categoryByPathCache[prefix]?.let { return it }

        Log.w("DEBUG_tag", "Memory access : categories.json (getCategoryByPrefix) -> $prefix")
        val jsonString = context.assets.open(categories_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, List<String>> =
            Json.decodeFromString(jsonString)

        val result = map
            .filterKeys { it.startsWith("$prefix/") }
            .values
            .flatten()
            .distinct()
            .toTypedArray()

        categoryByPathCache[prefix] = result
        return result
    }



    fun getAllWorldInfos(context: Context): List<WorldInfo> {
        if(worldInfoCache.isEmpty()) {
            loadAllWorldInfo(context)
        }
        return worldInfoCache.values.toList()
    }

    fun getWorldInfo(path: String): WorldInfo? {
        worldInfoCache[path]?.let { return it }
        return null
    }








    fun loadAllKeys(
        context: Context,
    ) {
        Log.i("DEBUG_tag", "└ LoadAll loadAllKeys")
        val prefixes = (1..20).map { "Monde_$it" } + "Kana"
        if (prefixes.all { keysCache.containsKey(it) }) return
        val missing = prefixes.filter { !keysCache.containsKey(it) }
        if (missing.isEmpty()) return

        val buckets = missing.associateWith { mutableListOf<String>() }
        Log.w("DEBUG_tag", "Memory access : categories.json (getKeysForPrefixes) - ${missing.size} prefixes")
        context.assets.open(categories_path).use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    for ((prefix, list) in buckets) {
                        if (name.startsWith(prefix)) list.add(name)
                    }
                    reader.skipValue()
                }
                reader.endObject()
            }
        }

        for ((prefix, list) in buckets) {
            if (list.isNotEmpty()) {
                keysCache[prefix] = list.toTypedArray()
            }
        }
    }




    fun loadAllCategories(context: Context) {
        Log.i("DEBUG_tag", "└ LoadAll loadAllCategories")

        if(keysCache.isEmpty()) {
            loadAllKeys(context)
        }

        Log.w("DEBUG_tag", "Memory access : categories.json (loadAllCategories)")
        val jsonString = context.assets.open(categories_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, List<String>> =
            Json.decodeFromString(jsonString)

        keysCache.values.forEach { value ->
            value.forEach { path ->
                map[path]?.let { categoryByPathCache[path] = it.toTypedArray() }
            }

        }
        keysCache.values.forEach { value ->
            value.forEach { path ->
                getCategoryByPath(context, path)
            }
        }
        keysCache.keys.forEach { prefix ->

            val result = map
                .filterKeys { it.startsWith("$prefix/") }
                .values
                .flatten()
                .distinct()
                .toTypedArray()

            categoryByPathCache[prefix] = result
        }

    }

    fun loadAllWorldInfo(context: Context) {
        Log.i("DEBUG_tag", "└ LoadAll loadAllWorldInfo")

        Log.w("DEBUG_tag", "└─ Memory access : worldInfo.json (loadAllWorldInfo)")
        val jsonString = context.assets.open(worldInfo_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, WorldInfo> = Json.decodeFromString(jsonString)

        map.forEach { key, worldInfo ->
            worldInfoCache[key] = worldInfo
        }
    }

    fun loadAll(context: Context) {
        Log.i("DEBUG_tag", "LoadAll Categories")
        loadAllKeys(context)
        loadAllCategories(context)
        loadAllWorldInfo(context)
    }


    private val cache_file_path = "categories_cache.json"

    fun clearCache(context: Context) {
        Log.i("DEBUG_tag", "Categoriy clear cache")

        keysCache.clear()
        categoryByPathCache.clear()
        worldInfoCache.clear()

        val cacheFile = File(context.filesDir, cache_file_path)
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }

    fun saveCache(context: Context) {
        Log.i("DEBUG_tag", "Category save cache")

        val cacheFile = File(context.filesDir, cache_file_path)

        val serializableCache = CategoryCache(
            keys = keysCache.toMap(),
            categories = categoryByPathCache.toMap(),
            worldInfo = worldInfoCache.toMap()
        )

        val jsonString = Json.encodeToString(serializableCache)
        cacheFile.writeText(jsonString)
    }

    fun loadCache(context: Context) {
        Log.i("DEBUG_tag", "Category load cache")

        val cacheFile = File(context.filesDir, cache_file_path)
        if (!cacheFile.exists()) return

        try {
            val jsonString = cacheFile.readText()
            val loadedCache = Json.decodeFromString<CategoryCache>(jsonString)

            keysCache.clear()
            keysCache.putAll(loadedCache.keys)

            categoryByPathCache.clear()
            categoryByPathCache.putAll(loadedCache.categories)

            worldInfoCache.clear()
            worldInfoCache.putAll(loadedCache.worldInfo)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}








