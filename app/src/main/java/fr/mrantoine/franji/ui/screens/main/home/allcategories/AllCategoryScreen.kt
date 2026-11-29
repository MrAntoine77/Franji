package fr.mrantoine.franji.ui.screens.main.home.allcategories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.GrammarStorage
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.KanjiStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.home.grammar.GrammarCategoryItemScreen
import fr.mrantoine.franji.ui.screens.main.home.kanji.KanjiCategoryContentScreen
import fr.mrantoine.franji.ui.screens.main.home.vocab.VocabCategoryItemScreen


private enum class CategoryTab(val label: String) {
    KANJI("Kanji"),
    GRAMMAR("Grammaire"),
    VOCAB("Vocabulaire"),
}


@Composable
private fun CategoryTabSwitch(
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
            val padding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)

            if (tab == selected) {
                Button(
                    onClick = { onSelect(tab) },
                    modifier = buttonModifier,
                    contentPadding = padding
                ) {
                    Text(text = tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else {
                OutlinedButton(
                    onClick = { onSelect(tab) },
                    modifier = buttonModifier,
                    contentPadding = padding
                ) {
                    Text(text = tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}


@Composable
fun AllCategoryScreen(
    modifier: Modifier,
    categoryPath: String,
    onClick: (String) -> Unit,
) {
    val context = LocalContext.current

    var selectedTab by rememberSaveable { mutableStateOf(CategoryTab.KANJI) }

    var kanjiList by remember { mutableStateOf<List<Kanji>>(emptyList()) }
    var grammarList by remember { mutableStateOf<List<Grammar>>(emptyList()) }
    var vocabList by remember { mutableStateOf<List<Vocab>>(emptyList()) }

    LaunchedEffect(categoryPath) {
        val kanjiIds = CategoryStorage.getCategoryByPath(context, "$categoryPath/", "kanji")
        kanjiList = kanjiIds.map { id ->
            KanjiStorage.getKanjiById(context, id)
        }

        val grammarIds = CategoryStorage.getCategoryByPath(context, "$categoryPath/", "grammar")
        grammarList = grammarIds.map { id ->
            GrammarStorage.getGrammarById(context, id)
        }

        val vocabIds = CategoryStorage.getCategoryByPath(context, "$categoryPath/", "vocab")
        vocabList = vocabIds.map { id ->
            VocabStorage.getVocabById(context, id)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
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

        when (selectedTab) {
            CategoryTab.KANJI -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(kanjiList, key = { "kanji_${it.id}" }) { kanji ->
                        KanjiCategoryContentScreen(
                            kanji = kanji,
                            onClick = onClick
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
                        GrammarCategoryItemScreen(
                            grammar = grammar,
                            onClick = onClick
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
                        VocabCategoryItemScreen(
                            vocab = vocab,
                            onClick = onClick
                        )
                    }
                }
            }
        }
    }
}