package fr.mrantoine.franji.ui.screens.main.home.vocab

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

enum class VocabState {
    CategoryLsit,
    Category,
    Info,
    Search
}

@Composable
fun VocabScreen(
    navController: NavController,
    state: VocabState,
    categoryPath: String,
    vocabId: String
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
                    state = VocabState.Search
                    search_text = text
                },
                navController = navController,
                selectedCategoryIndex = 2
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
        var vocabId by rememberSaveable { mutableStateOf(vocabId) }

        when(state) {
            VocabState.CategoryLsit -> {
                vocabId = ""
                categoryPath = ""
                keyboardController?.hide()
                CategoryListScreen (
                    modifier = Modifier.padding(innerPadding),
                    categories = listOf("vocab"),
                    onClick = { arg ->
                        state = VocabState.Category
                        categoryPath = arg
                    },
                )
            }
            VocabState.Category -> {
                vocabId = ""
                keyboardController?.hide()
                BackHandler {
                    state = VocabState.CategoryLsit
                }
                VocabCategoryScreen(
                    modifier = Modifier.padding(innerPadding),
                    categoryPath = categoryPath,
                    onClick = { arg ->
                        state = VocabState.Info
                        vocabId = arg
                    },
                )
            }
            VocabState.Info -> {
                keyboardController?.hide()
                BackHandler {
                    if (categoryPath != "") {
                        state = VocabState.Category
                    } else {
                        state = VocabState.CategoryLsit
                    }
                }
                VocabInfoScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding),
                    vocabId = vocabId
                )
            }
            VocabState.Search -> {
                BackHandler {
                    if(vocabId != "") {
                        state = VocabState.Info
                    }else if (categoryPath != "") {
                        state = VocabState.Category
                    } else {
                        state = VocabState.CategoryLsit
                    }
                }
                VocabSearchScreen(
                    modifier = Modifier.padding(innerPadding),
                    search_text = search_text,
                    onClick = { arg ->
                        state = VocabState.Info
                        vocabId = arg
                    }
                )
            }
        }
    }
}

