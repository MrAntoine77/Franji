package fr.mrantoine.franji.ui.screens.main.quizz

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.ProgressStorage
import fr.mrantoine.franji.storage.SettingsStorage
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.CardTypeTag
import fr.mrantoine.franji.ui.components.navigation.TopBar
import fr.mrantoine.franji.ui.screens.main.quizz.grammar.QuizzGrammarFr3Jp
import fr.mrantoine.franji.ui.screens.main.quizz.grammar.QuizzGrammarJp4Fr
import fr.mrantoine.franji.ui.screens.main.quizz.kanji.QuizzKanjiDrawing
import fr.mrantoine.franji.ui.screens.main.quizz.kanji.QuizzKanjiFr4Kana
import fr.mrantoine.franji.ui.screens.main.quizz.kanji.QuizzKanjiFr9Jp
import fr.mrantoine.franji.ui.screens.main.quizz.kanji.QuizzKanjiJp4Fr
import fr.mrantoine.franji.ui.screens.main.quizz.kanji.QuizzKanjiJp4Kana
import fr.mrantoine.franji.ui.screens.main.quizz.vocab.QuizzVocabFr4Jp
import fr.mrantoine.franji.ui.screens.main.quizz.vocab.QuizzVocabFr4Kana
import fr.mrantoine.franji.ui.screens.main.quizz.vocab.QuizzVocabJp4Fr
import fr.mrantoine.franji.ui.screens.main.quizz.vocab.QuizzVocabJp4Kana
import fr.mrantoine.franji.ui.theme.Dimens
import kotlinx.coroutines.delay
import kotlin.math.ceil


enum class QuizzMode {
    KANJI_Fr9Jp,
    KANJI_Fr4Kana,
    KANJI_Jp4Fr,
    KANJI_Jp4Kana,
    KANJI_Drawing,
    VOCAB_Fr4Jp,
    VOCAB_Fr4Kana,
    VOCAB_Jp4Fr,
    VOCAB_Jp4Kana,
    GRAMMAR_Fr3Jp,
    GRAMMAR_Jp4Fr
}

data class QuizzElement(
    val id: String,
    val mode: QuizzMode,
    val failed: Boolean = false
)


fun buildQuizz(
    context: Context,
    listId: List<String>
): List<QuizzElement> {
    val result = mutableListOf<QuizzElement>()

    listId.forEach { id ->
        if (id.startsWith("kanji")) {
            //result.add(QuizzElement(id = id, mode = QuizzMode.KANJI_Fr9Jp))
            //result.add(QuizzElement(id = id, mode = QuizzMode.KANJI_Jp4Fr))
            //result.add(QuizzElement(id = id, mode = QuizzMode.KANJI_Fr4Kana))
            result.add(QuizzElement(id = id, mode = QuizzMode.KANJI_Jp4Kana))
            if(SettingsStorage.isDrawLessons()) {
                //result.add(QuizzElement(id = id, mode = QuizzMode.KANJI_Drawing))
            }
        }
        /*if (id.startsWith("vocab")) {
            val vocab = VocabStorage.getVocabById(context, id)
            result.add(QuizzElement(id = id, mode = QuizzMode.VOCAB_Fr4Jp))
            result.add(QuizzElement(id = id, mode = QuizzMode.VOCAB_Jp4Fr))
            if(vocab.lecture != vocab.jp) {
                result.add(QuizzElement(id = id, mode = QuizzMode.VOCAB_Fr4Kana))
                result.add(QuizzElement(id = id, mode = QuizzMode.VOCAB_Jp4Kana))
            }
        }
        if (id.startsWith("grammar")) {
            result.add(QuizzElement(id = id, mode = QuizzMode.GRAMMAR_Fr3Jp))
            result.add(QuizzElement(id = id, mode = QuizzMode.GRAMMAR_Jp4Fr))
        }*/
    }
    return result.shuffled()
}


// Imports à ajouter si besoin :
// import androidx.compose.foundation.lazy.LazyRow
// import androidx.compose.foundation.lazy.items
// import androidx.compose.foundation.lazy.rememberLazyListState
// import androidx.compose.ui.platform.LocalDensity

@Composable
fun QuizzProgressDots(
    total: Int,
    currentIndex: Int,
    results: List<Boolean?>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val dotSize = 12.dp
    val dotSizePx = with(LocalDensity.current) { dotSize.roundToPx() }

    // Centre le point courant dans la barre à chaque changement
    LaunchedEffect(currentIndex, total) {
        if (total == 0) return@LaunchedEffect
        val viewportWidth = listState.layoutInfo.viewportSize.width
        val offset = -(viewportWidth / 2 - dotSizePx / 2)
        listState.animateScrollToItem(
            index = currentIndex.coerceIn(0, total - 1),
            scrollOffset = offset
        )
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.s),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(count = total) { i ->
            val color = when {
                i == currentIndex -> colors.primary
                i < currentIndex && results.getOrNull(i) == true -> colors.secondary
                i < currentIndex -> colors.onBackground
                else -> colors.surface
            }
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, colors.outlineVariant, CircleShape)
            )
        }
    }
}

@Composable
fun QuizzPlayingScreen(
    navController: NavController,
    categoryPath: String
) {
    val context = LocalContext.current

    var backPressedOnce by remember { mutableStateOf(false) }

    if (backPressedOnce) {
        LaunchedEffect(Unit) {
            delay(2000)
            backPressedOnce = false
        }
    }

    BackHandler {
        if (backPressedOnce) {
            navController.navigate(Screen.QuizzWorldList.route)
        } else {
            backPressedOnce = true
            Toast.makeText(
                context,
                "Appuyez encore pour quitter. Les données non sauvegardées seront perdues.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = categoryPath.uppercase().replace("/", " "),
                showBack = true,
                showMenu = false,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController
            )
        }
    ) { innerPadding ->
        var quizzList by remember { mutableStateOf<List<QuizzElement>>(emptyList()) }
        val results = remember { mutableStateListOf<Boolean?>() }

        var currentIndex by remember { mutableStateOf(0) }
        var loaded by remember { mutableStateOf(false) }
        val passed = remember { mutableStateOf(true) }
        val current = quizzList.getOrNull(currentIndex)
        val itemId = current?.id ?: ""
        val mode = current?.mode

        fun onNext() {
            if (passed.value) {
                results[currentIndex] = true

            } else {
                results[currentIndex] = false
            }

            passed.value = true
            currentIndex += 1
        }

        LaunchedEffect(Unit) {
            val ids = CategoryStorage.getCategoryByPath(context, categoryPath).toList().shuffled()
            val built = buildQuizz(context = context, listId = ids)
            quizzList = built
            results.clear()
            results.addAll(List(built.size) { null })
            currentIndex = 0
            loaded = true
        }

        LaunchedEffect(loaded, currentIndex, quizzList) {
            if (loaded && currentIndex >= quizzList.size) {

                fun List<Boolean?>.trueRatio(): Float {
                    if (isEmpty()) return 0f
                    val ratio = count { it?:false }.toFloat() / size
                    return ceil(ratio * 100) / 100f
                }



                val score = results.trueRatio()
                print(categoryPath)

                val currentScore = ProgressStorage.getProgressFullPath(categoryPath)
                val newScore = (score > currentScore)
                if(newScore) {
                    ProgressStorage.setProgress(context, categoryPath, score)
                }

                navController.navigate(Screen.QuizzRecap.route(score, categoryPath, newScore))
            }
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = Dimens.s)
        ) {
            QuizzProgressDots(
                total = quizzList.size,
                currentIndex = currentIndex,
                results = results
            )

            CardTypeTag(
                text = if (itemId.startsWith("kanji")) "Kanji" else if (itemId.startsWith("vocab")) "Vocabulaire" else "Grammaire",
                color = MaterialTheme.colorScheme.primary,
                textColor = MaterialTheme.colorScheme.onPrimary
            )

            if (loaded && current != null && mode != null && itemId != "") {

                key(currentIndex) {
                    when (mode) {
                        QuizzMode.KANJI_Fr9Jp -> QuizzKanjiFr9Jp(
                            kanjiId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.KANJI_Fr4Kana -> QuizzKanjiFr4Kana(
                            kanjiId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.KANJI_Jp4Fr -> QuizzKanjiJp4Fr(
                            kanjiId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.KANJI_Jp4Kana -> QuizzKanjiJp4Kana(
                            kanjiId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.KANJI_Drawing -> QuizzKanjiDrawing(
                            kanjiId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.VOCAB_Fr4Jp -> QuizzVocabFr4Jp(
                            vocabId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.VOCAB_Fr4Kana -> QuizzVocabFr4Kana(
                            vocabId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.VOCAB_Jp4Fr -> QuizzVocabJp4Fr(
                            vocabId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.VOCAB_Jp4Kana -> QuizzVocabJp4Kana(
                            vocabId = itemId,
                            categoryPath = categoryPath,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.GRAMMAR_Fr3Jp -> QuizzGrammarFr3Jp(
                            grammarId = itemId,
                            onNext = { onNext() },
                            passed = passed
                        )

                        QuizzMode.GRAMMAR_Jp4Fr -> QuizzGrammarJp4Fr(
                            grammarId = itemId,
                            onNext = { onNext() },
                            passed = passed
                        )
                    }
                }
            }
        }
    }
}
