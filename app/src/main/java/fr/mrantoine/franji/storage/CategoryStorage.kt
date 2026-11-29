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

@Serializable
data class CategoryCache(
    val keys:       Map<String, Array<String>>,
    val categories: Map<String, Array<String>>,
    val worldInfo: Map<String, WorldInfo>
)


@Serializable
data class WorldInfo(
    val title: String = "",
    val thumbnail: String = "quizz/w1_thumbnail.png",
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




    fun getWorlds(
        context: Context,
        prefix: String = ""
    ): Array<String> {
        val jsonString = context.assets
            .open(categories_path)
            .bufferedReader()
            .use { it.readText() }

        val jsonObject = JSONObject(jsonString)

        val result = jsonObject.keys()
            .asSequence()
            .filter { it.startsWith(prefix) }
            .map { key ->
                val parts = key.split("/")
                if (parts.size >= 2) "${parts[0]}/${parts[1]}" else key
            }
            .distinct()
            .toList()
            .toTypedArray()

        return result
    }


    private val categoryByPathCache = mutableMapOf<String, Array<String>>()
    fun getCategoryByPath(
        context: Context,
        path: String
    ): Array<String> {
        categoryByPathCache[path]?.let { return it }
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


    fun getWorldInfos(context: Context): List<WorldInfo> {
        val jsonString = context.assets.open(worldInfo_path)
            .bufferedReader()
            .use { it.readText() }

        val map: Map<String, WorldInfo> = Json.decodeFromString(jsonString)

        return map.values.toList()
    }

    fun getWorldInfo(path: String): WorldInfo? {

        if(path in worldInfoCache) {
            return worldInfoCache[path]
        } else {
            return null
        }
    }




    fun loadAll(context: Context) {
        if(categoryByPathCache.isEmpty()) {
            val jsonString = context.assets.open(categories_path)
                .bufferedReader()
                .use { it.readText() }

            val map: Map<String, List<String>> =
                Json.decodeFromString(jsonString)

            val result: Map<String, Array<String>> =
                map.mapValues { it.value.toTypedArray() }

            getKeys(context)
            getKeys(context, "Kanji")
            getKeys(context, "Grammar")
            getKeys(context, "Kana")
            getKeys(context, "Vocab")
            loadAllQuizzKeys(context)



            result.forEach { (key, value) ->
                categoryByPathCache[key] = value
            }
        }
        if(worldInfoCache.isEmpty()) {
            val jsonString = context.assets.open(worldInfo_path)
                .bufferedReader()
                .use { it.readText() }

            val map: Map<String, WorldInfo> = Json.decodeFromString(jsonString)

            map.forEach { key, worldInfo ->
                worldInfoCache[key] = worldInfo
            }
        }
    }

    private val cache_file_path = "categories_cache.json"

    fun clearCache(context: Context) {
        keysCache.clear()
        categoryByPathCache.clear()
        worldInfoCache.clear()

        val cacheFile = File(context.filesDir, cache_file_path)
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }

    fun saveCache(context: Context) {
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








