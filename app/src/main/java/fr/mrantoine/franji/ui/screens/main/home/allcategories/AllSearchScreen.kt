package fr.mrantoine.franji.ui.screens.main.home.allcategories

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.GrammarStorage
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.KanjiStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarCategoryItemScreen
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiCategoryItemScreen
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabCategoryItemScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun AllSearchScreen(
    navController: NavController,
    defaultSearchText: String,
    defaultSelectedTab: CategoryTab
) {
    var selectedTab by rememberSaveable { mutableStateOf(defaultSelectedTab) }
    var kanjiList by remember { mutableStateOf<List<Kanji>>(emptyList()) }
    var vocabList by remember { mutableStateOf<List<Vocab>>(emptyList()) }
    var grammarList by remember { mutableStateOf<List<Grammar>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searchText by rememberSaveable { mutableStateOf(defaultSearchText) }

    LaunchedEffect(searchText) {
        if (searchText.isBlank()) {
            kanjiList = emptyList()
            vocabList = emptyList()
            grammarList = emptyList()
            loading = false
            return@LaunchedEffect
        }

        loading = true
        delay(500)

        val (kanjis, vocabs, grammars) = withContext(Dispatchers.IO) {
            coroutineScope {
                val k = async { KanjiStorage.search(searchText) }
                val v = async { VocabStorage.search(searchText) }
                val g = async { GrammarStorage.search(searchText) }
                Triple(k.await(), v.await(), g.await())
            }
        }

        kanjiList = kanjis
        vocabList = vocabs
        grammarList = grammars
        loading = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                text = searchText,
                onSearchChanged = { text ->
                    searchText = text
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            CategoryTabSwitch(
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )

            if (loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                AllCategorySelection(
                    navController = navController,
                    selectedTab = selectedTab,
                    kanjiList = kanjiList,
                    vocabList = vocabList,
                    grammarList = grammarList
                )
            }
        }
    }
}