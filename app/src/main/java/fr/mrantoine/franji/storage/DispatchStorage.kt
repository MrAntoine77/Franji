package fr.mrantoine.franji.storage

import android.content.Context
import kotlinx.coroutines.*

object DispatchStorage {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO.limitedParallelism(1)
    )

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

    private val clearers: Map<String, (Context) -> Unit> = mapOf(
        "kanji" to KanjiStorage::clearCache,
        "vocab" to VocabStorage::clearCache,
        "grammar" to GrammarStorage::clearCache,
        "lottie" to LottieStorage::clearCache,
        "progress" to ProgressStorage::clearCache,
        "main_page" to MainPageStorage::clearCache,
        "category" to CategoryStorage::clearCache,
        "conversation" to ConversationStorage::clearCache,
        "kana" to KanaStorage::clearCache,
    )

    private val lock = Any()
    private val loadJobs = HashMap<String, Deferred<Unit>>()
    private val clearJobs = HashMap<String, Deferred<Unit>>()

    suspend fun loadAllById(context: Context, categoryIds: List<String>) {
        val appContext = context.applicationContext

        val deferreds = synchronized(lock) {
            categoryIds.distinct().mapNotNull { id ->
                val loader = loaders[id] ?: return@mapNotNull null
                loadJobs.getOrPut(id) {
                    scope.async { loader(appContext) }.also { d ->
                        d.invokeOnCompletion { error ->
                            if (error != null) synchronized(lock) { loadJobs.remove(id, d) }
                        }
                    }
                }
            }
        }

        deferreds.awaitAll()
    }

    suspend fun clearAllById(context: Context, categoryIds: List<String>) {
        val appContext = context.applicationContext

        val deferreds = synchronized(lock) {
            categoryIds.distinct().mapNotNull { id ->
                val clearer = clearers[id] ?: return@mapNotNull null

                // On réutilise une suppression en cours seulement si aucun
                // chargement n'a été demandé depuis (sinon ses données seraient à vider)
                val running = clearJobs[id]
                if (running != null && running.isActive && !loadJobs.containsKey(id)) {
                    return@mapNotNull running
                }

                // Le cache va être vidé : le résultat du chargement n'est plus valable,
                // le prochain loadAllById relancera un vrai chargement
                loadJobs.remove(id)

                scope.async { clearer(appContext) }.also { d ->
                    clearJobs[id] = d
                    d.invokeOnCompletion {
                        synchronized(lock) { clearJobs.remove(id, d) }
                    }
                }
            }
        }

        deferreds.awaitAll()
    }
}