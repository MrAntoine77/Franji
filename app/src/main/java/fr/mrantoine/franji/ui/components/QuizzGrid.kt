package fr.mrantoine.franji.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.Kanji
import fr.mrantoine.franji.storage.SettingsStorage
import fr.mrantoine.franji.storage.Vocab
import fr.mrantoine.franji.ui.theme.Dimens

@Composable
fun KanjiGrid9Jp(
    items: List<Kanji>,
    onClick: (Kanji) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    kanjiId: String
) {
    val safeItems = (items + List((9 - items.size).coerceAtLeast(0)) { Kanji("") }).take(9)
    val canSelect =  !selectedIds.contains(kanjiId)
    Column(modifier = Modifier.fillMaxWidth()) {
        for (row in 0 until 3) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    val kanji = safeItems[index]

                    ChoiceGridButton(
                        text = kanji.kanji,
                        disabled =  !canSelect || selectedIds.contains(kanji.id),
                        onClick = {
                            if (!selectedIds.contains(kanji.id)) {
                                onClick(kanji) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun KanjiGrid4Kana(
    items: List<Kanji>,
    onClick: (Kanji) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    kanjiId: String
) {
    val safeItems = items.take(4)
    val canSelect = !selectedIds.contains(kanjiId)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        safeItems.forEach { kanji ->
            val isSelected = selectedIds.contains(kanji.id)
            Spacer(modifier = Modifier.height(8.dp))
            ChoiceButton(
                text =  kanji.main_lecture.kana.formatKana(),
                onClick = { onClick(kanji) },
                disabled = !canSelect || isSelected,
                fontSize = 18.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun KanjiGrid4Fr(
    items: List<Kanji>,
    onClick: (Kanji) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    kanjiId: String
) {
    val safeItems = items.take(4)
    val canSelect = !selectedIds.contains(kanjiId)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        safeItems.forEach { kanji ->
            val isSelected = selectedIds.contains(kanji.id)
            Spacer(modifier = Modifier.height(8.dp))
            ChoiceButton(
                text = kanji.main_lecture.fr,
                onClick = { onClick(kanji) },
                disabled = !canSelect || isSelected,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun VocabGrid4Jp(
    items: List<Vocab>,
    onClick: (Vocab) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    vocabId: String
) {
    val safeItems = items.take(4)
    val canSelect = !selectedIds.contains(vocabId)


    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        safeItems.forEach { vocab ->
            val isSelected = selectedIds.contains(vocab.id)
            Spacer(modifier = Modifier.height(8.dp))
            ChoiceButton(
                text =  vocab.jp,
                onClick = { onClick(vocab) },
                disabled = !canSelect || isSelected,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun VocabGrid4Fr(
    items: List<Vocab>,
    onClick: (Vocab) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    vocabId: String
) {
    val safeItems = items.take(4)
    val canSelect = !selectedIds.contains(vocabId)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        safeItems.forEach { vocab ->
            val isSelected = selectedIds.contains(vocab.id)
            Spacer(modifier = Modifier.height(8.dp))
            ChoiceButton(
                text =  vocab.fr.replaceFirstChar { it.uppercase() },
                onClick = { onClick(vocab) },
                disabled = !canSelect || isSelected,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}


@Composable
fun VocabGrid4Kana(
    items: List<Vocab>,
    onClick: (Vocab) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    vocabId: String
) {
    val safeItems = items.take(4)
    val canSelect = !selectedIds.contains(vocabId)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        safeItems.forEach { vocab ->
            val isSelected = selectedIds.contains(vocab.id)
            Spacer(modifier = Modifier.height(8.dp))
            ChoiceButton(
                text = vocab.lecture.formatKana(),
                onClick = { onClick(vocab) },
                disabled = !canSelect || isSelected,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun GrammarGrid4Fr(
    items: List<Grammar>,
    onClick: (Grammar) -> Unit = {},
    selectedIds: List<String> = emptyList(),
    grammarId: String
) {
    val safeItems = items.take(4)
    val canSelect = !selectedIds.contains(grammarId)


    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        safeItems.forEach { grammar ->
            val isSelected = selectedIds.contains(grammar.id)
            Spacer(modifier = Modifier.height(8.dp))
            ChoiceButton(
                text =  grammar.subtitle.replaceFirstChar { it.uppercase() },
                onClick = { onClick(grammar) },
                disabled = !canSelect || isSelected,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}



