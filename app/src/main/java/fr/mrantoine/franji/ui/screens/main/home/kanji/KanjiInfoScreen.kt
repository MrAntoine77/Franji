package fr.mrantoine.franji.ui.screens.main.home.kanji

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.KanjiStorage
import fr.mrantoine.franji.storage.LottieStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.HighlightedText
import fr.mrantoine.franji.ui.components.Lecture
import fr.mrantoine.franji.ui.components.Lottie
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab

@Composable
fun KanjiInfoScreen(
    navController: NavController,
    kanjiId: String
) {
    Log.v("DEBUG_tag", "KANJI INFO SCREEN - $kanjiId")

    val scrollState = rememberLazyListState()
    var kanji by remember { mutableStateOf(Kanji()) }
    var lottie by remember { mutableStateOf("{}") }
    val context = LocalContext.current


    LaunchedEffect(Unit) {
        kanji = KanjiStorage.getKanjiById(context, kanjiId)
        kanji.let {
            lottie = LottieStorage.getLottieById(context,it.id)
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
                        defaultSelectedTab = CategoryTab.KANJI
                    ))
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

        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            state = scrollState,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Lottie(
                    data = lottie,
                    speed = 2f
                )
                Box(modifier = Modifier.padding(16.dp)) {
                    FlowerDivider()
                }
            }
            item {
                Lecture(kanji.lectures)
            }

            if (kanji.vocab.isNotEmpty()) {
                item {
                    Text(
                        text = "Utilisations :",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp),
                        textAlign = TextAlign.Start
                    )
                }
                kanji.vocab.forEachIndexed { index, vocabId ->
                    item {
                        var vocab by remember { mutableStateOf(Vocab()) }
                        val context = LocalContext.current
                        LaunchedEffect(Unit) {
                            vocab = VocabStorage.getVocabById(context, vocabId)
                        }

                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navController.navigate(
                                            Screen.VocabInfo.route(vocabId)
                                        )
                                    }
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                HighlightedText(
                                    text = vocab.jp.replace(kanji.kanji, "{${kanji.kanji}}"),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = vocab.fr,
                                    fontSize = 20.sp
                                )
                            }
                            if(index != kanji.vocab.size - 1) {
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
}