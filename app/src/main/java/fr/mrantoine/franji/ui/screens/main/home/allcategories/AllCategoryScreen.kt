package fr.mrantoine.franji.ui.screens.main.home.allcategories

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.GrammarStorage
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.KanjiStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarCategoryItem
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiCategoryItem
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabCategoryItem


enum class CategoryTab(val label: String) {
    KANJI("Kanji"),
    VOCAB("Vocabulaire"),
    GRAMMAR("Grammaire")
}


@Composable
fun CategoryTabSwitch(
    selected: CategoryTab,
    onSelect: (CategoryTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CategoryTab.entries.forEach { tab ->
            val buttonModifier = Modifier.weight(1f)
            if (tab == selected) {

                ThemeButton(
                    padding = 10.dp,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    secondary = true,
                    text = tab.label,
                    onClick = { onSelect(tab) },
                    modifier = buttonModifier
                )
            } else {
                ThemeButton(
                    padding = 10.dp,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    text = tab.label,
                    onClick = { onSelect(tab) },
                    modifier = buttonModifier
                )
            }
        }
    }
}

@Composable
fun AllCategoryDispatch(
    navController: NavController,
    selectedTab: CategoryTab,
    kanjiList: List<Kanji>,
    vocabList: List<Vocab>,
    grammarList: List<Grammar>
) {
    when (selectedTab) {
        CategoryTab.KANJI -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.fillMaxSize()
            ) {
                items(kanjiList, key = { "kanji_${it.id}" }) { kanji ->
                    KanjiCategoryItem(
                        kanji = kanji,
                        onClick = {
                            navController.navigate(Screen.KanjiInfo.route(kanji.id))
                        }
                    )
                }
            }
        }

        CategoryTab.VOCAB -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.fillMaxSize()
            ) {
                items(vocabList, key = { "vocab_${it.id}" }) { vocab ->
                    VocabCategoryItem(
                        vocab = vocab,
                        onClick = {
                            navController.navigate(Screen.VocabInfo.route(vocab.id))
                        }
                    )
                }
            }
        }

        CategoryTab.GRAMMAR -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.fillMaxSize()
            ) {
                items(grammarList, key = { "grammar_${it.id}" }) { grammar ->
                    GrammarCategoryItem(
                        grammar = grammar,
                        onClick = {
                            navController.navigate(Screen.GrammarInfo.route(grammar.id))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AllCategoryScreen(
    navController: NavController,
    categoryPath: String,
) {
    Log.v("DEBUG_tag", "ALL CATEGORY SCREEN - $categoryPath")

    val context = LocalContext.current

    var selectedTab by rememberSaveable { mutableStateOf(CategoryTab.KANJI) }

    var kanjiList by remember { mutableStateOf<List<Kanji>>(emptyList()) }
    var grammarList by remember { mutableStateOf<List<Grammar>>(emptyList()) }
    var vocabList by remember { mutableStateOf<List<Vocab>>(emptyList()) }

    LaunchedEffect(categoryPath) {
        val kanjiIds = CategoryStorage.getCategoryByPrefix(context, categoryPath).filter { it.contains("kanji") }
        kanjiList = kanjiIds.map { id ->
            KanjiStorage.getKanjiById(context, id)
        }

        val grammarIds = CategoryStorage.getCategoryByPrefix(context, categoryPath).filter { it.contains("grammar") }
        grammarList = grammarIds.map { id ->
            GrammarStorage.getGrammarById(context, id)
        }

        val vocabIds = CategoryStorage.getCategoryByPrefix(context, categoryPath).filter { it.contains("vocab") }
        vocabList = vocabIds.map { id ->
            VocabStorage.getVocabById(context, id)
        }
    }


    var searchText by rememberSaveable { mutableStateOf("") }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                text = searchText,
                onSearchChanged = { text ->
                    searchText = text
                    navController.navigate(Screen.AllSearch.route(
                        defaultSearchText = text,
                        defaultSelectedTab = selectedTab
                    ))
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
            FlowerDivider(
                text = categoryPath.lastSegment().spaced(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            CategoryTabSwitch(
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            AllCategoryDispatch(
                navController = navController,
                selectedTab = selectedTab,
                kanjiList = kanjiList,
                vocabList = vocabList,
                grammarList = grammarList
            )
        }
    }
}