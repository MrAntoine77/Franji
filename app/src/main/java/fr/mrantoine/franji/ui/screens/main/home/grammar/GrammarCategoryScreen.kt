package fr.mrantoine.franji.ui.screens.main.home.grammar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import fr.mrantoine.franji.ui.theme.Dimens

@Composable
fun GrammarCategoryScreen(
    modifier: Modifier,
    categoryPath: String,
    onClick: (String) -> Unit,
) {
    var grammar_list_id by remember { mutableStateOf(emptyArray<String>()) }
    val grammar_list = remember { mutableStateListOf<Grammar>() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        grammar_list_id = CategoryStorage.getCategoryByPath(context, categoryPath)
        grammar_list_id.forEach { grammarId ->
            grammar_list.add(GrammarStorage.getGrammarById(context, grammarId))
        }
    }

    Box(
        modifier = modifier
    ) {
        val title = categoryPath.uppercase().replace("/", " ")
        LazyColumn(
            modifier = Modifier
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    textAlign = TextAlign.Center
                )
                FlowerDivider()
            }

            grammar_list.forEach { grammar ->
                item {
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
                        thickness = 1.dp
                    )
                }
            }

        }
    }
}