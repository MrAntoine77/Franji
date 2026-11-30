package fr.mrantoine.franji.ui.screens.main.home.All

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.CategoryListScreen
import fr.mrantoine.franji.ui.screens.main.home.allcategories.AllCategoryScreen
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarState
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaState
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiState
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabState

enum class AllState {
    CategoryLsit,
    Category,
    Info,
    Search
}

private fun allInfoScreen(
    navController: NavController,
    itemId: String
) {
    when {
        itemId.startsWith("kanji", ignoreCase = true) -> navController.navigate(Screen.KanjiList.route(
            state = KanjiState.Info,
            categoryPath = "",
            kanjiId = itemId
        ))

        itemId.startsWith("vocab", ignoreCase = true) -> navController.navigate(Screen.VocabList.route(
            state = VocabState.Info,
            categoryPath = "",
            vocabId = itemId
        ))

        itemId.startsWith("grammar", ignoreCase = true) -> navController.navigate(Screen.GrammarList.route(
            state = GrammarState.Info,
            categoryPath = "",
            grammarId = itemId
        ))

        itemId.startsWith("kana", ignoreCase = true) -> navController.navigate(Screen.KanaList.route(
            state = KanaState.Info,
            categoryPath = "",
            kanaId = itemId
        ))
    }
}


@Composable
fun AllScreen(
    navController: NavController,
    state: AllState,
    categoryPath: String,
    itemId: String
) {
    var state by rememberSaveable { mutableStateOf(state) }
    var search_text by rememberSaveable { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                text = search_text,
                onSearchChanged = { text ->
                    state = AllState.Search
                    search_text = text
                },
                navController = navController,
                selectedCategoryIndex = 4
            )
        },
        bottomBar = {
            BottomBar(
                selectedIndex = 0,
                navController = navController
            )
        }
    ) { innerPadding ->
        var categoryPath by rememberSaveable { mutableStateOf(categoryPath) }
        var itemId by rememberSaveable { mutableStateOf(itemId) }

        when(state) {
            AllState.CategoryLsit -> {
                categoryPath = ""
                itemId = ""
                keyboardController?.hide()
                CategoryListScreen (
                    modifier = Modifier.padding(innerPadding),
                    categories = listOf("grammar", "kanji", "vocab"),
                    onClick = { arg ->
                        state =  AllState.Category
                        categoryPath = arg
                    },
                )
            }
            AllState.Category -> {
                itemId = ""
                keyboardController?.hide()
                BackHandler {
                    state = AllState.CategoryLsit
                }
                AllCategoryScreen(
                    modifier = Modifier.padding(innerPadding),
                    categoryPath = categoryPath,
                    onClick = { arg ->
                        state = AllState.Info
                        itemId = arg
                    },
                )
            }
            AllState.Info -> {
                keyboardController?.hide()
                BackHandler {
                    if (categoryPath != "") {
                        state = AllState.Category
                    } else {
                        state = AllState.CategoryLsit
                    }
                }
                allInfoScreen(
                    navController = navController,
                    itemId = itemId,
                )
            }
            AllState.Search -> {
                BackHandler {
                    if(itemId != "") {
                        state = AllState.Info
                    }else if (categoryPath != "") {
                        state = AllState.Category
                    } else {
                        state = AllState.CategoryLsit
                    }
                }
                /*GrammarSearchScreen(
                    modifier = Modifier.padding(innerPadding),
                    search_text = search_text,
                    onClick = { arg ->
                        state = AllState.Info
                        itemId = arg
                    }
                )*/
            }
        }
    }
}
