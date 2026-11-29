package fr.mrantoine.franji.ui.screens.main.home.grammar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.Grammar
import fr.mrantoine.franji.storage.GrammarStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.theme.Dimens



@Composable
fun GrammarCategoryItemScreen(
    grammar: Grammar,
    onClick: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick(grammar.id)
                }
                .padding(
                    top = Dimens.s,
                    bottom = Dimens.s
                ),
        ) {
            Text(
                text = "${grammar.title} - ${grammar.subtitle}",
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
fun GrammarCategoryScreen(
    modifier: Modifier,
    categoryPath: String,
    onClick: (String) -> Unit,
) {
    val grammarList = remember { mutableStateListOf<Grammar>() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val ids = CategoryStorage.getCategoryByPath(context, "$categoryPath/", "grammar")
        ids.forEach { grammarId ->
            grammarList.add(GrammarStorage.getGrammarById(context, grammarId))
        }
    }

    LazyColumn(
        modifier = Modifier
            .padding(16.dp)
    ) {
        item {
            FlowerDivider(
                text = categoryPath.lastSegment().spaced(),
            )
        }
        grammarList.forEach { grammar ->
            item {
                GrammarCategoryItemScreen(
                    grammar = grammar,
                    onClick = onClick
                )
            }
        }
    }
}