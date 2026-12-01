package fr.mrantoine.franji.storage

import android.content.Context
import android.util.JsonReader
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.collections.mutableMapOf
import org.json.JSONObject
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
    private val worldInfoCache = mutableMapOf<String,WorldInfo>()



    fun getKeys(
        context: Context,
        prefix: String = "",
    ): Array<String> {
        keysCache[prefix]?.let { return it }
        val keys = mutableListOf<String>()

        Log.w("DEBUG_tag", "Memory access : categories.json (getKeys)")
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

    fun loadAllQuizzKeys(
        context: Context,
    ) {
        val tempKeys = mutableMapOf<String, MutableList<String>>()

        for (i in 1..20) {
            val prefix = "Quizz/Monde_${i}/"
            tempKeys[prefix] = mutableListOf()
        }
        Log.w("DEBUG_tag", "Memory access : categories.json (loadAllQuizzKeys)")
        context.assets.open(categories_path).use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->

                reader.beginObject()

                while (reader.hasNext()) {
                    val name = reader.nextName()

                    val prefix = tempKeys.keys.firstOrNull {
                        name.startsWith(it)
                    }

                    if (prefix != null) {
                        tempKeys[prefix]?.add(name)
                    }

                    reader.skipValue()
                }

                reader.endObject()
            }
        }

        // Remplissage du cache
        tempKeys.forEach { (prefix, keys) ->
            if (keys.isNotEmpty()) {
                keysCache[prefix] = keys.toTypedArray()
            }
        }
    }


    fun getWorldPaths(
        context: Context,
        prefix: String = ""
    ): List<String> {

        if(keysCache.isEmpty()) {
            loadAllQuizzKeys(context)
        }
        return keysCache.keys
            .filter { it.startsWith(prefix) }
            .map { it.removeSuffix("/") }
    }


    private val categoryByPathCache = mutableMapOf<String, Array<String>>()
    fun getCategoryByPath(
        context: Context,
        path: String
    ): Array<String> {
        categoryByPathCache[path]?.let { return it }
        Log.w("DEBUG_tag", "Memory access : categories.json (getCategoryByPath)")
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


    fun getCategoryByPath(
        context: Context,
        pathPrefix: String,
        filter: String = ""
    ): Array<String> {
        val cacheKey = "$pathPrefix|$filter"
        categoryByPathCache[cacheKey]?.let { return it }
        Log.w("DEBUG_tag", "Memory access : categories.json (getCategoryByPath)")
        val jsonString = context.assets.open(categories_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, List<String>> = Json.decodeFromString(jsonString)

        val result = map
            .filterKeys { it.startsWith(pathPrefix) }
            .values
            .flatten()
            .filter { it.contains(filter, ignoreCase = true) }
            .toTypedArray()

        categoryByPathCache[cacheKey] = result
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

    fun loadAllKeys(context: Context) {
        Log.w("DEBUG_tag", "└─ Memory access : categories.json (loadAllKeys)")
        val jsonString = context.assets.open(categories_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, List<String>> =
            Json.decodeFromString(jsonString)

        val result: Map<String, Array<String>> =
            map.mapValues { it.value.toTypedArray() }

        getKeys(context)
        loadAllQuizzKeys(context)



        result.forEach { (key, value) ->
            categoryByPathCache[key] = value
        }


    }



    fun loadAllWorldInfo(context: Context) {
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
        Log.i("DEBUG_tag", "└ LoadAll CategoryKeys")
        if(categoryByPathCache.isEmpty()) {
            loadAllKeys(context)
        }
        Log.i("DEBUG_tag", "└ LoadAll WorldInfo")
        if(worldInfoCache.isEmpty()) {
            loadAllWorldInfo(context)
        }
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








