package fr.mrantoine.franji

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import fr.mrantoine.franji.ui.screens.auth.SplashScreen
import fr.mrantoine.franji.ui.theme.FranjiTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import fr.mrantoine.franji.ui.screens.main.learning.LearningPlayingScreen
import fr.mrantoine.franji.ui.screens.main.learning.LearningRecapScreen
import fr.mrantoine.franji.ui.screens.main.learning.Mode
import fr.mrantoine.franji.ui.screens.main.conversation.ConversationListScreen
import fr.mrantoine.franji.ui.screens.main.conversation.ConversationPlayingScreen
import fr.mrantoine.franji.ui.screens.main.home.All.AllScreen
import fr.mrantoine.franji.ui.screens.main.home.All.AllState
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarScreen
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarState
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaScreen
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaState
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiScreen
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiState
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabScreen
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabState
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzLevelListScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzWorldListScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzPlayingScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzFinishScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzRecapScreen
import fr.mrantoine.franji.ui.screens.main.settings.SettingsScreen


sealed class Screen(val route: String) {

    data object Splash : Screen("splash")
    data object Settings : Screen("settings")



    data object KanjiList : Screen("kanji_list/{state}/{categoryPath}/{kanjiId}") {
        const val ARG_STATE = "state"
        const val ARG_CATEGORY_PATH = "categoryPath"
        const val ARG_KANJI_ID = "kanjiId"

        fun route(state: KanjiState, categoryPath: String, kanjiId: String): String {
            val encodedState = Uri.encode(state.toString())
            val encodedCategoryPath = Uri.encode(categoryPath)
            val encodedKanjiId = Uri.encode(kanjiId)
            return "kanji_list/$encodedState/$encodedCategoryPath/$encodedKanjiId"
        }
    }
    data object KanaList : Screen("kana_list/{state}/{categoryPath}/{kanaId}") {
        const val ARG_STATE = "state"
        const val ARG_CATEGORY_PATH = "categoryPath"
        const val ARG_KANA_ID = "kanaId"

        fun route(state: KanaState, categoryPath: String, kanaId: String): String {
            val encodedState = Uri.encode(state.toString())
            val encodedCategoryPath = Uri.encode(categoryPath)
            val encodeKanaId = Uri.encode(kanaId)
            return "kana_list/$encodedState/$encodedCategoryPath/$encodeKanaId"
        }
    }

    data object VocabList : Screen("vocab_list/{state}/{categoryPath}/{vocabId}") {
        const val ARG_STATE = "state"
        const val ARG_CATEGORY_PATH = "categoryPath"
        const val ARG_VOCAB_ID = "vocabId"

        fun route(state: VocabState, categoryPath: String, vocabId: String): String {
            val encodedState = Uri.encode(state.toString())
            val encodedCategoryPath = Uri.encode(categoryPath)
            val encodedVocabId = Uri.encode(vocabId)
            return "vocab_list/$encodedState/$encodedCategoryPath/$encodedVocabId"
        }
    }
    data object GrammarList : Screen("grammar_list/{state}/{categoryPath}/{grammarId}") {
        const val ARG_STATE = "state"
        const val ARG_CATEGORY_PATH = "categoryPath"
        const val ARG_GRAMMAR_ID = "grammarId"

        fun route(state: GrammarState, categoryPath: String, grammarId: String): String {
            val encodedState = Uri.encode(state.toString())
            val encodedCategoryPath = Uri.encode(categoryPath)
            val encodedGrammarId = Uri.encode(grammarId)
            return "grammar_list/$encodedState/$encodedCategoryPath/$encodedGrammarId"
        }
    }

    data object AllList : Screen("all_list/{state}/{categoryPath}/{itemId}") {
        const val ARG_STATE = "state"
        const val ARG_CATEGORY_PATH = "categoryPath"
        const val ARG_ITEM_ID = "itemId"

        fun route(state: AllState, categoryPath: String, itemId: String): String {
            val encodedState = Uri.encode(state.toString())
            val encodedCategoryPath = Uri.encode(categoryPath)
            val encodedItemId = Uri.encode(itemId)
            return "all_list/$encodedState/$encodedCategoryPath/$encodedItemId"
        }
    }

    data object LearningRecap : Screen("learning_recap/{learningPath}") {
        const val ARG = "learningPath"
        fun route(learningPath: String) = "learning_recap/${Uri.encode(learningPath)}"
    }
    data object LearningPlaying : Screen("learning_playing/{title}/{categoryPath}/{mode}") {
        const val ARG_TITLE = "title"
        const val ARG_PATH = "categoryPath"
        const val ARG_MODE = "mode"

        fun route(title: String, categoryPath: String, mode: Mode): String {
            val encodedTitle = Uri.encode(title)
            val encodedPath = Uri.encode(categoryPath)
            val encodedMode = Uri.encode(mode.toString())
            return "learning_playing/$encodedTitle/$encodedPath/$encodedMode"
        }
    }
    data object QuizzPlaying : Screen("quizz_playing/{categoryPath}") {
        const val ARG = "categoryPath"
        fun route(categoryPath: String) = "quizz_playing/${Uri.encode(categoryPath)}"
    }

    data object QuizzWorldList : Screen("quizz_world_list")

    data object QuizzLevelList : Screen("quizz_level_list/{worldPath}") {
        const val ARG_PATH = "worldPath"
        fun route(worldPath: String) =
            "quizz_level_list/${Uri.encode(worldPath)}"
    }

    data object QuizzRecap : Screen("quizz_recap/{levelPath}") {
        const val ARG_PATH = "levelPath"
        fun route(levelPath: String) =
            "quizz_recap/${Uri.encode(levelPath)}"
    }

    data object QuizzFinish : Screen("quizz_finish/{progress}/{levelPath}/{newScore}") {
        const val ARG_PROGRESS = "progress"
        const val ARG_PATH = "levelPath"
        const val ARG_NEWSCORE = "newScore"
        fun route(progress: Float, levelPath: String, newScore: Boolean) =
            "quizz_finish/$progress/${Uri.encode(levelPath)}/$newScore"
    }


    data object ConversationPlaying : Screen("conversation_playing/{convId}") {
        const val ARG = "convId"
        fun route(convId: String) = "conversation_playing/${Uri.encode(convId)}"
    }

    data object ConversationList : Screen("conversation_list")

}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val darkTheme = isSystemInDarkTheme()
            val systemUiController = rememberSystemUiController()

            SideEffect {
                systemUiController.setStatusBarColor(
                    color = Color.Transparent,
                    darkIcons = !darkTheme
                )
                systemUiController.setNavigationBarColor(
                    color = Color.Transparent,
                    darkIcons = !darkTheme
                )
            }




            FranjiTheme(dynamicColor = false) {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    enterTransition = { fadeIn(animationSpec = tween(0)) },
                    exitTransition = { fadeOut(animationSpec = tween(0)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(0)) },
                    popExitTransition = { fadeOut(animationSpec = tween(0)) }
                ) {
                    composable(Screen.Splash.route) {
                        SplashScreen(navController)
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(navController)
                    }

                    composable(
                        route = Screen.KanjiList.route,
                        arguments = listOf(
                            navArgument(Screen.KanjiList.ARG_CATEGORY_PATH) { type = NavType.StringType },
                            navArgument(Screen.KanjiList.ARG_KANJI_ID) { type = NavType.StringType },
                            navArgument(Screen.KanjiList.ARG_STATE) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.KanjiList.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val kanjiId = backStackEntry.arguments
                            ?.getString(Screen.KanjiList.ARG_KANJI_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val state: KanjiState = backStackEntry.arguments
                            ?.getString(Screen.KanjiList.ARG_STATE)
                            ?.let { Uri.decode(it) }
                            ?.let { KanjiState.valueOf(it) }
                            ?: KanjiState.CategoryLsit

                        KanjiScreen(
                            navController = navController,
                            categoryPath = categoryPath,
                            state = state,
                            kanjiId = kanjiId
                        )
                    }
                    composable(
                        route = Screen.KanaList.route,
                        arguments = listOf(
                            navArgument(Screen.KanaList.ARG_CATEGORY_PATH) { type = NavType.StringType },
                            navArgument(Screen.KanaList.ARG_KANA_ID) { type = NavType.StringType },
                            navArgument(Screen.KanaList.ARG_STATE) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.KanaList.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val kanaId = backStackEntry.arguments
                            ?.getString(Screen.KanaList.ARG_KANA_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val state: KanaState = backStackEntry.arguments
                            ?.getString(Screen.KanaList.ARG_STATE)
                            ?.let { Uri.decode(it) }
                            ?.let { KanaState.valueOf(it) }
                            ?: KanaState.CategoryLsit

                        KanaScreen(
                            navController = navController,
                            categoryPath = categoryPath,
                            state = state,
                            kanaId = kanaId
                        )
                    }
                    composable(
                        route = Screen.VocabList.route,
                        arguments = listOf(
                            navArgument(Screen.VocabList.ARG_CATEGORY_PATH) { type = NavType.StringType },
                            navArgument(Screen.VocabList.ARG_VOCAB_ID) { type = NavType.StringType },
                            navArgument(Screen.VocabList.ARG_STATE) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.VocabList.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val vocabId = backStackEntry.arguments
                            ?.getString(Screen.VocabList.ARG_VOCAB_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val state: VocabState = backStackEntry.arguments
                            ?.getString(Screen.VocabList.ARG_STATE)
                            ?.let { Uri.decode(it) }
                            ?.let { VocabState.valueOf(it) }
                            ?: VocabState.CategoryLsit

                        VocabScreen(
                            navController = navController,
                            categoryPath = categoryPath,
                            state = state,
                            vocabId = vocabId
                        )
                    }
                    composable(
                        route = Screen.GrammarList.route,
                        arguments = listOf(
                            navArgument(Screen.GrammarList.ARG_CATEGORY_PATH) { type = NavType.StringType },
                            navArgument(Screen.GrammarList.ARG_GRAMMAR_ID) { type = NavType.StringType },
                            navArgument(Screen.GrammarList.ARG_STATE) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.GrammarList.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val grammarId = backStackEntry.arguments
                            ?.getString(Screen.GrammarList.ARG_GRAMMAR_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val state: GrammarState = backStackEntry.arguments
                            ?.getString(Screen.GrammarList.ARG_STATE)
                            ?.let { Uri.decode(it) }
                            ?.let { GrammarState.valueOf(it) }
                            ?: GrammarState.CategoryLsit

                        GrammarScreen(
                            navController = navController,
                            categoryPath = categoryPath,
                            state = state,
                            grammarId = grammarId
                        )
                    }

                    composable(
                        route = Screen.AllList.route,
                        arguments = listOf(
                            navArgument(Screen.AllList.ARG_CATEGORY_PATH) { type = NavType.StringType },
                            navArgument(Screen.AllList.ARG_ITEM_ID) { type = NavType.StringType },
                            navArgument(Screen.AllList.ARG_STATE) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.AllList.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val itemId = backStackEntry.arguments
                            ?.getString(Screen.AllList.ARG_ITEM_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val state: AllState = backStackEntry.arguments
                            ?.getString(Screen.AllList.ARG_STATE)
                            ?.let { Uri.decode(it) }
                            ?.let { AllState.valueOf(it) }
                            ?: AllState.CategoryLsit

                        AllScreen(
                            navController = navController,
                            categoryPath = categoryPath,
                            state = state,
                            itemId = itemId
                        )
                    }

                    composable(
                        route = Screen.LearningRecap.route,
                        arguments = listOf(navArgument(Screen.LearningRecap.ARG) {
                            type = NavType.StringType
                        })
                    ) { backStackEntry ->

                        val learningPath = backStackEntry.arguments
                            ?.getString(Screen.LearningRecap.ARG)
                            ?.let { Uri.decode(it) } ?: ""

                        LearningRecapScreen(navController, learningPath)
                    }

                    composable(
                        route = Screen.LearningPlaying.route,
                        arguments = listOf(
                            navArgument(Screen.LearningPlaying.ARG_TITLE) { type = NavType.StringType },
                            navArgument(Screen.LearningPlaying.ARG_PATH) { type = NavType.StringType },
                            navArgument(Screen.LearningPlaying.ARG_MODE) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->


                        val title = backStackEntry.arguments
                            ?.getString(Screen.LearningPlaying.ARG_TITLE)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.LearningPlaying.ARG_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""


                        val mode: Mode = backStackEntry.arguments
                            ?.getString(Screen.LearningPlaying.ARG_MODE)
                            ?.let { Uri.decode(it) }
                            ?.let { Mode.valueOf(it) }
                            ?: Mode.VERSION


                        LearningPlayingScreen(
                            navController = navController,
                            title = title,
                            categoryPath = categoryPath,
                            mode = mode
                        )
                    }
                    composable(Screen.QuizzWorldList.route) {
                        QuizzWorldListScreen(navController)
                    }

                    composable(
                        route = Screen.QuizzLevelList.route,
                        arguments = listOf(
                            navArgument(Screen.QuizzLevelList.ARG_PATH) { type = NavType.StringType },
                        )
                    ) { backStackEntry ->

                        val worldPath = backStackEntry.arguments
                            ?.getString(Screen.QuizzLevelList.ARG_PATH)
                            ?.let { Uri.decode(it) } ?: ""

                        QuizzLevelListScreen(navController, worldPath)
                    }

                    composable(
                        route = Screen.QuizzRecap.route,
                        arguments = listOf(
                            navArgument(Screen.QuizzRecap.ARG_PATH) { type = NavType.StringType },
                        )
                    ) { backStackEntry ->

                        val levelPath = backStackEntry.arguments
                            ?.getString(Screen.QuizzRecap.ARG_PATH)
                            ?.let { Uri.decode(it) } ?: ""

                        QuizzRecapScreen(navController, levelPath)
                    }

                    composable(
                        route = Screen.QuizzFinish.route,
                        arguments = listOf(
                            navArgument(Screen.QuizzFinish.ARG_PROGRESS) { type = NavType.FloatType },
                            navArgument(Screen.QuizzFinish.ARG_PATH) { type = NavType.StringType },
                            navArgument(Screen.QuizzFinish.ARG_NEWSCORE) { type = NavType.BoolType },
                        )
                    ) { backStackEntry ->
                        val progress = backStackEntry.arguments
                            ?.getFloat(Screen.QuizzFinish.ARG_PROGRESS) ?: 0f


                        val levelPath = backStackEntry.arguments
                            ?.getString(Screen.QuizzFinish.ARG_PATH)
                            ?.let { Uri.decode(it) } ?: ""

                        val newScore = backStackEntry.arguments
                            ?.getBoolean(Screen.QuizzFinish.ARG_NEWSCORE) ?: false

                        QuizzFinishScreen(navController, progress, levelPath, newScore)
                    }





                    composable(
                        route = Screen.QuizzPlaying.route,
                        arguments = listOf(navArgument(Screen.QuizzPlaying.ARG) {
                            type = NavType.StringType
                        })
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.QuizzPlaying.ARG)
                            ?.let { Uri.decode(it) } ?: ""

                        QuizzPlayingScreen(navController, categoryPath)
                    }

                    composable(
                        route = Screen.ConversationPlaying.route,
                        arguments = listOf(navArgument(Screen.ConversationPlaying.ARG) {
                            type = NavType.StringType
                        })
                    ) { backStackEntry ->

                        val convId = backStackEntry.arguments
                            ?.getString(Screen.ConversationPlaying.ARG)
                            ?.let { Uri.decode(it) } ?: ""

                        ConversationPlayingScreen(navController, convId)
                    }

                    composable(Screen.ConversationList.route) {
                        ConversationListScreen(navController)
                    }
                }
            }
        }
    }
}