package fr.mrantoine.franji.ui.screens.main.quizz.vocab

import androidx.compose.foundation.layout.Arrangement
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
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.storage.VocabStorage
import fr.mrantoine.franji.ui.components.ClickableAnimatedText
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.VocabGrid4Kana
import fr.mrantoine.franji.ui.components.formatKana
import fr.mrantoine.franji.ui.components.navigation.ThemedButton
import fr.mrantoine.franji.ui.theme.Dimens

@Composable
fun QuizzVocabJp4Kana(
    vocabId: String,
    categoryPath: String,
    onNext: () -> Unit = {},
    passed: MutableState<Boolean>
) {
    var guess_list by remember { mutableStateOf<List<Vocab>>(emptyList()) }
    var vocab by remember { mutableStateOf(Vocab()) }
    var selectedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    val isRevealed = selectedIds.contains(vocabId)

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        guess_list = VocabStorage.get4LinkedVocab(context, vocabId, categoryPath)
        vocab = VocabStorage.getVocabById(context, vocabId)
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(64.dp))


        if(isRevealed) {
            ClickableAnimatedText(
                text = vocab.jp,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                onClick = { TtsStorage.speak(vocab.lecture) }
            )
            ClickableAnimatedText(
                text = vocab.lecture.formatKana().replaceFirstChar { it.uppercase() },
                fontSize = 24.sp,
                onClick = { TtsStorage.speak(vocab.lecture) }
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = vocab.fr,
                fontSize = 38.sp,
                lineHeight = 42.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.weight(1f))
            ThemedButton(
                text = "Suivant",
                onClick = {
                    onNext()
                    selectedIds = emptyList()
                }
            )
        }
        else {
            Text(
                text = vocab.jp,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlowerDivider()
                Spacer(modifier = Modifier.height(8.dp))
                VocabGrid4Kana(
                    items = guess_list,
                    selectedIds = selectedIds,
                    vocabId = vocabId,
                    onClick = { vocab ->
                        selectedIds = selectedIds + vocab.id
                        if(vocab.id == vocabId) {
                            TtsStorage.speak(vocab.lecture)
                        } else {
                            passed.value = false
                        }
                    }
                )
            }
        }
    }
}