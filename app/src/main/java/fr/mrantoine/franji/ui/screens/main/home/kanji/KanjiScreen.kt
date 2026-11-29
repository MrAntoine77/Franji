package fr.mrantoine.franji.ui.screens.main.home.kanji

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
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.CategoryListScreen

enum class KanjiState {
    CategoryLsit,
    Category,
    Info,
    Search
}


@Composable
fun KanjiScreen(
    navController: NavController,
    state: KanjiState,
    categoryPath: String,
    kanjiId: String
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
                    state = KanjiState.Search
                    search_text = text
                },
                navController = navController,
                selectedCategoryIndex = 0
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
        var kanjiId by rememberSaveable { mutableStateOf(kanjiId) }


        when(state) {
            KanjiState.CategoryLsit -> {
                categoryPath = ""
                kanjiId = ""
                keyboardController?.hide()
                CategoryListScreen(
                    modifier = Modifier.padding(innerPadding),
                    categories = listOf("kanji"),
                    onClick = { arg ->
                        state = KanjiState.Category
                        categoryPath = arg
                    },

                    )
            }
            KanjiState.Category -> {
                kanjiId = ""
                keyboardController?.hide()
                BackHandler {
                    state = KanjiState.CategoryLsit
                }
                KanjiCategoryScreen(
                    modifier = Modifier.padding(innerPadding),
                    categoryPath = categoryPath,
                    onClick = { arg ->
                        state = KanjiState.Info
                        kanjiId = arg
                    },
                )
            }
            KanjiState.Info -> {
                keyboardController?.hide()
                BackHandler {
                    if (categoryPath != "") {
                        state = KanjiState.Category
                    } else {
                        state = KanjiState.CategoryLsit
                    }
                }
                KanjiInfoScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding),
                    kanjiId = kanjiId
                )
            }
            KanjiState.Search -> {
                BackHandler {
                    if(kanjiId != "") {
                        state = KanjiState.Info
                    }else if (categoryPath != "") {
                        state = KanjiState.Category
                    } else {
                        state = KanjiState.CategoryLsit
                    }
                }
                KanjiSearchScreen(
                    modifier = Modifier.padding(innerPadding),
                    search_text = search_text,
                    onClick = { arg ->
                        state = KanjiState.Info
                        kanjiId = arg
                    }
                )
            }
        }
    }
}

