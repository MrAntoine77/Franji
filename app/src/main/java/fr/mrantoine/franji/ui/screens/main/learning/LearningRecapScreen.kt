package fr.mrantoine.franji.ui.screens.main.learning


import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.formatDuration
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.navigation.TopBar
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.quizz.QuizCategoryStats
import fr.mrantoine.franji.ui.theme.Dimens





@Composable
fun LearningRecapScreen(
    navController: NavController,
    cardsPath: String
) {

    var cardsList by remember { mutableStateOf(emptyArray<String>()) }
    var mode by remember { mutableStateOf(Mode.THEME) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        cardsList = CategoryStorage.getCategoryByPath(context, cardsPath)
    }


    val title = cardsPath.lastSegment().spaced()
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    BackHandler() {
        navController.navigate(Screen.QuizzRecap.route(cardsPath))
    }


    Scaffold(
        topBar = {
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = "Révision",
                showBack = true,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(Dimens.l)
                .fillMaxWidth()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            val total = cardsList.size
            val total_cards = if(mode == Mode.BOTH) (total * 2) else total
            val seconds_per_cards = 5
            //val totalKana = cardsList.count { it.startsWith("kana") }
            val totalKanji = cardsList.count { it.startsWith("kanji") }
            val totalVocab = cardsList.count { it.startsWith("vocab") }
            val totalGrammar = cardsList.count { it.startsWith("grammar") }


            QuizCategoryStats(
                totalKanji, totalVocab, totalGrammar
            )
            Spacer(modifier = Modifier.height(16.dp))


            FlowerDivider()

            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text("Choisissez un mode :")
                val fr_flag = "\uD83C\uDDEB\uD83C\uDDF7"
                val jp_flag = "\uD83C\uDDEF\uD83C\uDDF5"
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = mode == Mode.THEME,
                        onClick = { mode = Mode.THEME }
                    )
                    Text("$fr_flag → $jp_flag Thème")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = mode == Mode.VERSION,
                        onClick = { mode = Mode.VERSION }
                    )
                    Text("$jp_flag → $fr_flag Version")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = mode == Mode.BOTH,
                        onClick = { mode = Mode.BOTH }
                    )
                    Text("$jp_flag ↔ $fr_flag Les deux")
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                cardsList.shuffle()
                ThemeButton(
                    secondary = true,
                    onClick = { navController.navigate(Screen.LearningPlaying.route(title, cardsPath, mode)) },
                    text = "Commencer la révision (~${formatDuration(total_cards * seconds_per_cards)})"
                )
            }
        }
    }
}