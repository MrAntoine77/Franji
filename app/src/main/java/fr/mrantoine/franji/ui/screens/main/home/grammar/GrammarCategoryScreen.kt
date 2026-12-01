package fr.mrantoine.franji.ui.screens.main.home.grammar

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.GrammarStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab

@Composable
fun GrammarCategoryItem(
    grammar: Grammar,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick()
                }
                .padding(
                    top = 8.dp,
                    bottom = 8.dp
                ),
        ) {
            Text(
                text = "${grammar.title} - ${grammar.subtitle}",
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.surface,
            thickness = 2.dp
        )
    }
}

@Composable
fun GrammarCategoryScreen(
    navController: NavController,
    categoryPath: String,
) {
    Log.v("DEBUG_tag", "GRAMMAR CATEGORY SCREEN - $categoryPath")

    val grammarList = remember { mutableStateListOf<Grammar>() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val ids = CategoryStorage.getCategoryByPrefix(context, categoryPath).filter { it.contains("grammar") }
        ids.forEach { grammarId ->
            grammarList.add(GrammarStorage.getGrammarById(context, grammarId))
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
                        defaultSelectedTab = CategoryTab.GRAMMAR
                    ))
                },
                navController = navController,
                selectedCategoryIndex = 3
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
            grammarList.forEach { grammar ->
                item {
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