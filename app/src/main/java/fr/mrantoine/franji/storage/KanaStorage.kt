package fr.mrantoine.franji.storage

import android.content.Context
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class Kana(
    val main_id: String = "",
    val lectures: List<KanaElement> = emptyList(),
)

@Serializable
data class KanaElement(
    val id: String = "",
    val fr: String = "",
    val jp: String = "",
    val angles: List<Float> = emptyList(),
)

object KanaStorage {
    private val kana_path = "kana.json"

    private var kanaByIdCache = mutableMapOf<String, Kana>()

    fun getKanaById(
        context: Context,
        kanaId: String
    ): Kana {
        kanaByIdCache[kanaId]?.let { return it }

        Log.w("DEBUG_tag", "Memory access : kana.json")
        val jsonString = context.assets.open(kana_path)
            .bufferedReader()
            .use { it.readText() }

        val json = Json {
            ignoreUnknownKeys = true
        }

        val list: List<Kana> =
            json.decodeFromString(jsonString)

        val kana = list.firstOrNull { it.main_id == kanaId } ?: Kana()

        if (kana != Kana()) {
            kanaByIdCache[kanaId] = kana
        }

        return kana
    }


    fun loadAll(context: Context) {
        if (kanaByIdCache.isEmpty()) {

            Log.w("DEBUG_tag", "Memory access : kana.json")
            val jsonString = context.assets.open(kana_path)
                .bufferedReader()
                .use { it.readText() }

            val json = Json {
                ignoreUnknownKeys = true
            }

            val kanaList: List<Kana> =
                json.decodeFromString(jsonString)

            kanaList.forEach { kana ->
                kanaByIdCache[kana.main_id] = kana
            }
        }
    }
}