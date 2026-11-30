package fr.mrantoine.franji.ui.screens.main.learning

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.ui.components.navigation.EaseBar
import fr.mrantoine.franji.ui.components.navigation.TopBar
import fr.mrantoine.franji.ui.screens.main.learning.types.grammar.LearningGrammarThemeScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.grammar.LearningGrammarVersionScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.kana.LearningKanaThemeScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.kana.LearningKanaVersionScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.kanji.LearningKanjiThemeScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.kanji.LearningKanjiVersionScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.vocab.LearningVocabThemeScreen
import fr.mrantoine.franji.ui.screens.main.learning.types.vocab.LearningVocabVersionScreen
import fr.mrantoine.franji.ui.theme.Dimens

enum class Mode {
    THEME,
    VERSION,
    BOTH
}

fun buildLearningList(idList: List<String>, mode: Mode): MutableList<Pair<String, Mode>> {
    val cardList = mutableListOf<Pair<String, Mode>>()
    idList.forEach { id ->
        when (mode) {
            Mode.THEME -> cardList.add(id to Mode.THEME)
            Mode.VERSION -> cardList.add(id to Mode.VERSION)
            Mode.BOTH -> {
                cardList.add(id to Mode.THEME)
                cardList.add(id to Mode.VERSION)
            }
        }
    }
    cardList.shuffle()
    return cardList
}

@Composable
fun LearningPlayingScreen(
    navController: NavController,
    title: String,
    categoryPath: String,
    mode: Mode
) {
    val context = LocalContext.current

    val isRevealed = remember { mutableStateOf(false) }
    var passed by remember { mutableStateOf(0) }
    var failed by remember { mutableStateOf(0) }
    var total by remember { mutableStateOf(0) }
    val cardsList = remember { mutableStateListOf<Pair<String, Mode>>() }

    LaunchedEffect(categoryPath, mode) {
        val ids = CategoryStorage.getCategoryByPath(context, categoryPath).toList()
        cardsList.clear()
        cardsList.addAll(buildLearningList(ids, mode))
        total = cardsList.size
    }

    fun nextCard(ok: Boolean) {
        TtsStorage.stop()
        if (cardsList.isEmpty()) return

        val first = cardsList.removeAt(0)
        isRevealed.value = false

        if (ok) {
            passed += 1
        } else {
            if ((passed + failed) < total) {
                failed += 1
            }
            cardsList.add(first)
        }

        if (cardsList.isEmpty()) {
            navController.navigate(Screen.QuizzRecap.route(categoryPath))
        }
    }

    val difficulties: Map<String, Pair<Color, () -> Unit>> = if (isRevealed.value) mapOf(
        "Revoir" to (Color(0xFFF44336) to { nextCard(false) }),
        "OK" to (Color(0xFF4CAF50) to { nextCard(true) })
    ) else mapOf(
        "Révéler" to (MaterialTheme.colorScheme.primary to { isRevealed.value = true })
    )

    Scaffold(
        topBar = {
            val backDispatcher =
                LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = title,
                showBack = true,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController,
                showMenu = false
            )
        },
        bottomBar = {
            EaseBar(
                modifier = Modifier.navigationBarsPadding(),
                items = difficulties
            )
        }
    ) { innerPadding ->

        Column(modifier = Modifier.padding(innerPadding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Dimens.s),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    passed.toString(),
                    modifier = Modifier.padding(end = Dimens.s),
                    color = Color.Green
                )
                Text(
                    failed.toString(),
                    modifier = Modifier.padding(end = Dimens.s),
                    color = Color.Red
                )
                Text(
                    cardsList.size.toString(),
                    modifier = Modifier.padding(end = Dimens.s),
                    color = Color.Blue
                )
            }

            Spacer(modifier = Modifier.height(Dimens.s))

            val current = cardsList.firstOrNull()
            if (current != null) {
                val (cardId, cardMode) = current
                val theme = cardMode == Mode.THEME

                when {
                    cardId.startsWith("kanji") ->
                        if (theme) LearningKanjiThemeScreen(cardId = cardId, isRevealed = isRevealed)
                        else LearningKanjiVersionScreen(cardId = cardId, isRevealed = isRevealed)

                    cardId.startsWith("vocab") ->
                        if (theme) LearningVocabThemeScreen(cardId = cardId, isRevealed = isRevealed)
                        else LearningVocabVersionScreen(cardId = cardId, isRevealed = isRevealed)

                    cardId.startsWith("grammar") ->
                        if (theme) LearningGrammarThemeScreen(cardId = cardId, isRevealed = isRevealed)
                        else LearningGrammarVersionScreen(cardId = cardId, isRevealed = isRevealed)

                    cardId.startsWith("kana") ->
                        if (theme) LearningKanaThemeScreen(cardId = cardId, isRevealed = isRevealed)
                        else LearningKanaVersionScreen(cardId = cardId, isRevealed = isRevealed)
                }
            }
        }
    }
}