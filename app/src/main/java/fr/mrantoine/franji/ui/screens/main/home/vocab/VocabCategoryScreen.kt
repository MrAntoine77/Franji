package fr.mrantoine.franji.ui.screens.main.home.vocab

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab

@Composable
fun VocabCategoryItem (
    vocab: Vocab,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick()
                }
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = vocab.jp,
                fontSize = 20.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = vocab.fr,
                fontSize = 20.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.surface,
            thickness = 2.dp
        )
    }
}



@Composable
fun VocabCategoryScreen(
    navController: NavController,
    categoryPath: String,
) {
    Log.v("DEBUG_tag", "VOCAB CATEGORY SCREEN - $categoryPath")

    val vocabList = remember { mutableStateListOf<Vocab>() }
    val context = LocalContext.current

    LaunchedEffect(categoryPath) {
        val ids = CategoryStorage.getCategoryByPrefix(context, categoryPath).filter { it.contains("vocab") }
        ids.forEach { vocabId ->
            vocabList.add(VocabStorage.getVocabById(context, vocabId))
        }
    }
    var searchText by rememberSaveable { mutableStateOf("") }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                text = searchText,
                onSearchChanged = { text ->
                    navController.navigate(Screen.AllSearch.route(
                        defaultSearchText = text,
                        defaultSelectedTab = CategoryTab.VOCAB
                    ))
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
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            item {
                FlowerDivider(
                    text = categoryPath.lastSegment().spaced(),
                )
            }
            vocabList.forEach { vocab ->
                item {
                    VocabCategoryItem(
                        vocab = vocab,
                        onClick = {
                            navController.navigate(Screen.VocabInfo.route(vocab.id))
                        }
                    )
                }
            }
        }
    }
}