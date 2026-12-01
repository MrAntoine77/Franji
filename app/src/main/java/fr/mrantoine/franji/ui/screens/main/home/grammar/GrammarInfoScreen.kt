package fr.mrantoine.franji.ui.screens.main.home.grammar

import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.GrammarStorage
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.ui.components.ClickableAnimatedText
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.formatKana
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab

@Composable
fun GrammarInfoScreen(
    navController: NavController,
    grammarId: String
) {
    Log.v("DEBUG_tag", "GRAMMAR INFO SCREEN - $grammarId")

    val scrollState = rememberLazyListState()
    var grammar by remember { mutableStateOf(Grammar()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        grammar = GrammarStorage.getGrammarById(context, grammarId)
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
                .fillMaxSize()
                .padding(16.dp),
            state = scrollState,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = grammar.title,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = grammar.subtitle,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                FlowerDivider()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = grammar.desc,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(16.dp))

            }

            if(grammar.examples.isNotEmpty()) {
                item {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Exemples :",
                        fontSize = 20.sp,
                        textAlign = TextAlign.Start
                    )
                }
                grammar.examples.forEachIndexed { index,  example ->
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        ClickableAnimatedText(
                            modifier = Modifier.fillMaxWidth(),
                            text = example.jp,
                            fontSize = 20.sp,
                            onClick = { TtsStorage.speak(example.lecture) }
                        )
                        ClickableAnimatedText(
                            modifier = Modifier.fillMaxWidth(),
                            text = example.lecture.formatKana(),
                            fontSize = 20.sp,
                            fontStyle = FontStyle.Italic,
                            onClick = { TtsStorage.speak(example.lecture) }
                        )
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = example.fr,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Start
                        )
                        if(index != grammar.examples.size - 1) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.surface,
                                thickness = 2.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
