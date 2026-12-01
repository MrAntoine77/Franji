package fr.mrantoine.franji.storage

import android.content.Context
import android.util.Log
import androidx.compose.runtime.remember
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.collections.mutableMapOf

@Serializable
data class Conversation(
    val title: String = "",
    val objective: String = "",
    val background: String = "",
    val delimiter: String = "",
    val icon: String = "",
    val character: String = "",
    val parts: List<ConversationPart> = emptyList(),
    val phases: List<List<List<String>>> = emptyList(),
)

@Serializable
data class ConversationPart(
    val name: String,
    val elements: List<ConversationElement>
)

@Serializable
data class ConversationElement(
    val fr: String,
    val jp: String
)


object ConversationStorage {
    private val conversations_path = "conversations.json"

    private val conversationCache = mutableMapOf<String, Conversation>()

    fun getConversations(convId: String): Conversation  {
        return conversationCache[convId] ?: Conversation()
    }

    fun getConversationsIds(): List<String> {
        return conversationCache.map { it.key }
    }


    fun loadAll(context: Context) {
        if (conversationCache.isEmpty()) {
            Log.w("DEBUG_tag", "Memory access : conversations.json")
            val jsonString = context.assets.open(conversations_path)
                .bufferedReader()
                .use { it.readText() }

            val json = Json {
                ignoreUnknownKeys = true
            }

            val map: Map<String, Conversation> =
                json.decodeFromString(jsonString)

            map.forEach { (key, conversation) ->
                conversationCache[key] = conversation
            }
        }
    }
}








