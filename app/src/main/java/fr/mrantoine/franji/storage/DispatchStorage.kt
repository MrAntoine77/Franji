package fr.mrantoine.franji.storage

import android.content.Context
object DispatchStorage {
    private val loaders: Map<String, (Context) -> Unit> = mapOf(
        "kanji" to KanjiStorage::loadAll,
        "vocab" to VocabStorage::loadAll,
        "grammar" to GrammarStorage::loadAll,
        "lottie" to LottieStorage::loadAll,
        "progress" to ProgressStorage::loadAll,
        "main_page" to MainPageStorage::loadAll,
        "category" to CategoryStorage::loadAll,
        "conversation" to ConversationStorage::loadAll,
        "kana" to KanaStorage::loadAll,
    )

    fun loadAllById(context: Context, categoryIds: List<String>) {
        categoryIds.forEach { id ->
            val loader = loaders[id]
            if (loader != null) {
                loader(context)
            }
        }
    }
}
