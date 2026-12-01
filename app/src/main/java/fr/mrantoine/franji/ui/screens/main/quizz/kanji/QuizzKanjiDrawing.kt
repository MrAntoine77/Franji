package fr.mrantoine.franji.ui.screens.main.quizz.kanji

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.KanjiStorage
import fr.mrantoine.franji.storage.LottieStorage
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.ui.components.ClickableAnimatedText
import fr.mrantoine.franji.ui.components.DrawArea
import fr.mrantoine.franji.ui.components.Lottie
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.formatKana

@Composable
fun QuizzKanjiDrawing(
    kanjiId: String,
    categoryPath: String,
    onNext: () -> Unit = {},
    passed: MutableState<Boolean>
) {
    var lottie by remember { mutableStateOf("{}") }
    var guess_list by remember { mutableStateOf<List<Kanji>>(emptyList()) }
    var kanji by remember { mutableStateOf(Kanji()) }
    var selectedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    val isRevealed = remember {
        mutableStateOf(selectedIds.contains(kanjiId))
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        guess_list = KanjiStorage.get4LinkedKanji(context, kanjiId, categoryPath)
        lottie = LottieStorage.getLottieById(context, kanjiId)
        kanji = KanjiStorage.getKanjiById(context, kanjiId)
    }


    Column(
        modifier = Modifier
            .fillMaxSize().padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(64.dp))

        Text(
            text = kanji.main_lecture.fr.replaceFirstChar { it.uppercase() },
            fontSize = 32.sp
        )
        if(isRevealed.value) {
            Lottie(
                data = lottie,
                speed = 2f
            )
            ClickableAnimatedText(
                text = kanji.main_lecture.kana.formatKana(),
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                onClick = { TtsStorage.speak(kanji.main_lecture.kana) }
            )
            Spacer(modifier = Modifier.weight(1f))
            ThemeButton(
                text = "Suivant",
                onClick = {
                    onNext()
                    selectedIds = emptyList()
                }
            )
        }
        else {
            DrawArea(
                angles = kanji.angles,
                isRevealed = isRevealed,
                lottie = lottie,
                onReveal =  { TtsStorage.speak(kanji.main_lecture.kana) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            ThemeButton(
                secondary = true,
                modifier = Modifier.padding(horizontal = 16.dp),
                text = "Passer",
                onClick = {
                    isRevealed.value = true
                    TtsStorage.speak(kanji.main_lecture.kana)
                }
            )
        }
    }
}