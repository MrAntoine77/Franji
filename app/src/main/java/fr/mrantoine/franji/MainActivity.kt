package fr.mrantoine.franji

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import fr.mrantoine.franji.ui.screens.main.home.All.AllCategoryListScreen
import fr.mrantoine.franji.ui.screens.main.home.allcategories.AllCategoryScreen
import fr.mrantoine.franji.ui.screens.main.home.allcategories.AllSearchScreen
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarCategoryListScreen
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarCategoryScreen
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarInfoScreen
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaCategoryListScreen
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaCategoryScreen
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaInfoScreen
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiCategoryListScreen
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiCategoryScreen
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiInfoScreen
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabCategoryListScreen
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabCategoryScreen
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabInfoScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzLevelListScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzWorldListScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzPlayingScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzFinishScreen
import fr.mrantoine.franji.ui.screens.main.quizz.QuizzRecapScreen
import fr.mrantoine.franji.ui.screens.main.settings.AboutScreen
import fr.mrantoine.franji.ui.screens.main.settings.SettingsScreen


sealed class Screen(val route: String) {

    data object Splash : Screen("splash")
    data object Settings : Screen("settings")


    data object AllCategoryList : Screen("all_category_list")

    data object AllCategory : Screen("all_category/{categoryPath}") {
        const val ARG_CATEGORY_PATH = "categoryPath"
        fun route(categoryPath: String): String {
            return "all_category/${Uri.encode(categoryPath)}"
        }
    }

    data object AllSearch : Screen("all_search/{defaultSearchText}/{defaultSelectedTab}") {
        const val ARG_DEFAULT_SEARCH_TEXT = "defaultSearchText"
        const val ARG_DEFAULT_SELECTED_TAB = "defaultSelectedTab"
        fun route(defaultSearchText: String, defaultSelectedTab: CategoryTab): String {
            return "all_search/${Uri.encode(defaultSearchText)}/${Uri.encode(defaultSelectedTab.toString())}"
        }
    }

    data object KanjiCategoryList : Screen("kanji_category_list")

    data object KanjiCategory : Screen("kanji_category/{categoryPath}") {
        const val ARG_CATEGORY_PATH = "categoryPath"
        fun route(categoryPath: String): String {
            return "kanji_category/${Uri.encode(categoryPath)}"
        }
    }

    data object KanjiInfo : Screen("kanji_info/{kanjiId}") {
        const val ARG_KANJI_ID = "kanjiId"
        fun route(kanjiId: String): String {
            return "kanji_info/${Uri.encode(kanjiId)}"
        }
    }

    data object KanaCategoryList : Screen("kana_category_list")

    data object KanaCategory : Screen("kana_category/{categoryPath}") {
        const val ARG_CATEGORY_PATH = "categoryPath"
        fun route(categoryPath: String): String {
            return "kana_category/${Uri.encode(categoryPath)}"
        }
    }

    data object KanaInfo : Screen("kana_info/{kanaId}") {
        const val ARG_KANA_ID = "kanaId"
        fun route(kanaId: String): String {
            return "kana_info/${Uri.encode(kanaId)}"
        }
    }

    data object VocabCategoryList : Screen("vocab_category_list")

    data object VocabCategory : Screen("vocab_category/{categoryPath}") {
        const val ARG_CATEGORY_PATH = "categoryPath"
        fun route(categoryPath: String): String {
            return "vocab_category/${Uri.encode(categoryPath)}"
        }
    }
    data object VocabInfo : Screen("vocab_info/{vocabId}") {
        const val ARG_VOCAB_ID = "vocabId"
        fun route(vocabId: String): String {
            return "vocab_info/${Uri.encode(vocabId)}"
        }
    }

    data object GrammarCategoryList : Screen("grammar_category_list")

    data object GrammarCategory : Screen("grammar_category/{categoryPath}") {
        const val ARG_CATEGORY_PATH = "categoryPath"
        fun route(categoryPath: String): String {
            return "grammar_category/${Uri.encode(categoryPath)}"
        }
    }
    data object GrammarInfo : Screen("grammar_info/{grammarId}") {
        const val ARG_GRAMMAR_ID = "grammarId"
        fun route(grammarId: String): String {
            return "grammar_info/${Uri.encode(grammarId)}"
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
    data object About : Screen("about")

}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val darkTheme = isSystemInDarkTheme()
            val systemUiController = rememberSystemUiController()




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

                    composable(Screen.AllCategoryList.route) {
                        AllCategoryListScreen(navController)
                    }

                    composable(
                        route = Screen.AllCategory.route,
                        arguments = listOf(
                            navArgument(Screen.AllCategory.ARG_CATEGORY_PATH) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.AllCategory.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        AllCategoryScreen(
                            navController = navController,
                            categoryPath = categoryPath
                        )
                    }

                    composable(
                        route = Screen.AllSearch.route,
                        arguments = listOf(
                            navArgument(Screen.AllSearch.ARG_DEFAULT_SEARCH_TEXT) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val defaultSearchText = backStackEntry.arguments
                            ?.getString(Screen.AllSearch.ARG_DEFAULT_SEARCH_TEXT)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        val defaultSelectedTab: CategoryTab = backStackEntry.arguments
                            ?.getString(Screen.AllSearch.ARG_DEFAULT_SELECTED_TAB)
                            ?.let { Uri.decode(it) }
                            ?.let { CategoryTab.valueOf(it) }
                            ?: CategoryTab.KANJI

                        AllSearchScreen(
                            navController = navController,
                            defaultSearchText = defaultSearchText,
                            defaultSelectedTab = defaultSelectedTab
                        )
                    }


                    composable(Screen.KanjiCategoryList.route) {
                        KanjiCategoryListScreen(navController)
                    }

                    composable(
                        route = Screen.KanjiCategory.route,
                        arguments = listOf(
                            navArgument(Screen.KanjiCategory.ARG_CATEGORY_PATH) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.KanjiCategory.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        KanjiCategoryScreen(
                            navController = navController,
                            categoryPath = categoryPath
                        )
                    }

                    composable(
                        route = Screen.KanjiInfo.route,
                        arguments = listOf(
                            navArgument(Screen.KanjiInfo.ARG_KANJI_ID) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val kanjiId = backStackEntry.arguments
                            ?.getString(Screen.KanjiInfo.ARG_KANJI_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        KanjiInfoScreen(
                            navController = navController,
                            kanjiId = kanjiId
                        )
                    }


                    composable(Screen.KanaCategoryList.route) {
                        KanaCategoryListScreen(navController)
                    }

                    composable(
                        route = Screen.KanaCategory.route,
                        arguments = listOf(
                            navArgument(Screen.KanaCategory.ARG_CATEGORY_PATH) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.KanaCategory.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        KanaCategoryScreen(
                            navController = navController,
                            categoryPath = categoryPath
                        )
                    }

                    composable(
                        route = Screen.KanaInfo.route,
                        arguments = listOf(
                            navArgument(Screen.KanaInfo.ARG_KANA_ID) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val kanaId = backStackEntry.arguments
                            ?.getString(Screen.KanaInfo.ARG_KANA_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        KanaInfoScreen(
                            navController = navController,
                            kanaId = kanaId
                        )
                    }

                    composable(Screen.VocabCategoryList.route) {
                        VocabCategoryListScreen(navController)
                    }

                    composable(
                        route = Screen.VocabCategory.route,
                        arguments = listOf(
                            navArgument(Screen.VocabCategory.ARG_CATEGORY_PATH) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.VocabCategory.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        VocabCategoryScreen(
                            navController = navController,
                            categoryPath = categoryPath
                        )
                    }

                    composable(
                        route = Screen.VocabInfo.route,
                        arguments = listOf(
                            navArgument(Screen.VocabInfo.ARG_VOCAB_ID) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val vocabId = backStackEntry.arguments
                            ?.getString(Screen.VocabInfo.ARG_VOCAB_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        VocabInfoScreen(
                            navController = navController,
                            vocabId = vocabId
                        )
                    }

                    composable(Screen.GrammarCategoryList.route) {
                        GrammarCategoryListScreen(navController)
                    }

                    composable(
                        route = Screen.GrammarCategory.route,
                        arguments = listOf(
                            navArgument(Screen.GrammarCategory.ARG_CATEGORY_PATH) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val categoryPath = backStackEntry.arguments
                            ?.getString(Screen.GrammarCategory.ARG_CATEGORY_PATH)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        GrammarCategoryScreen(
                            navController = navController,
                            categoryPath = categoryPath
                        )
                    }

                    composable(
                        route = Screen.GrammarInfo.route,
                        arguments = listOf(
                            navArgument(Screen.GrammarInfo.ARG_GRAMMAR_ID) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val grammarId = backStackEntry.arguments
                            ?.getString(Screen.GrammarInfo.ARG_GRAMMAR_ID)
                            ?.let { Uri.decode(it) }
                            ?: ""

                        GrammarInfoScreen(
                            navController = navController,
                            grammarId = grammarId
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

                    composable(Screen.About.route) {
                        AboutScreen(navController)
                    }
                }
            }
        }
    }
}