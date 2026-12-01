package fr.mrantoine.franji.ui.screens.main.home.vocab

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.KanjiStorage
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.ClickableAnimatedText
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.formatKana
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab


@Composable
fun VocabInfoScreen(
    navController: NavController,
    vocabId: String
) {
    Log.v("DEBUG_tag", "VOCAB INFO SCREEN - $vocabId")

    val scrollState = rememberLazyListState()
    var vocab by remember { mutableStateOf(Vocab()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vocab = VocabStorage.getVocabById(context, vocabId)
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
                .fillMaxSize(),
            state = scrollState,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ClickableAnimatedText(
                    text = vocab.jp,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    onClick = { TtsStorage.speak(vocab.lecture) }

                )
                Spacer(modifier = Modifier.height(16.dp))
                ClickableAnimatedText(
                    text = vocab.lecture.formatKana(),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    onClick = { TtsStorage.speak(vocab.lecture) },
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = vocab.fr,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

            }
            if(vocab.kanji.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.padding(16.dp)) {
                        FlowerDivider()
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Kanjis :",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp),
                        textAlign = TextAlign.Start

                    )
                }
                vocab.kanji.forEachIndexed { index, kanjiId ->
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            var kanji by remember { mutableStateOf(Kanji()) }

                            LaunchedEffect(Unit) {
                                kanji = KanjiStorage.getKanjiById(context, kanjiId)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navController.navigate(Screen.KanjiInfo.route(kanji.id))
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = kanji.kanji,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = kanji.lectures.fr.firstOrNull() ?: "",
                                    fontSize = 20.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                            if(index != vocab.kanji.size - 1) {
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