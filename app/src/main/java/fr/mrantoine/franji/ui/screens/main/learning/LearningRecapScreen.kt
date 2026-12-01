package fr.mrantoine.franji.ui.screens.main.learning


import android.content.Context
import android.graphics.drawable.Icon
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowRightAlt
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowRightAlt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import fr.mrantoine.franji.ui.components.loadAsset
import fr.mrantoine.franji.ui.components.navigation.TopBar
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.quizz.QuizCategoryStats


@Composable
private fun ImagesWithArrowRow(
    context: Context,
    modifier: Modifier = Modifier,
    rightImagePath: String,
    leftImagePath: String,
    middleIcon: ImageVector,
    text: String
) {
    Row(
        modifier = modifier
            .height(64.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            bitmap = loadAsset(leftImagePath, context),
            contentDescription = null,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier.height(24.dp).clip(RoundedCornerShape(5.dp))
        )

        Icon(
            imageVector = middleIcon,
            contentDescription = null,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Image(
            bitmap = loadAsset(rightImagePath, context),
            contentDescription = null,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier.height(24.dp).clip(RoundedCornerShape(5.dp))
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


@Composable
fun LearningRecapScreen(
    navController: NavController,
    cardsPath: String
) {
    Log.v("DEBUG_tag", "LEARNING RECAP SCREEN - $cardsPath")

    var cardsList by remember { mutableStateOf(emptyArray<String>()) }
    var mode by remember { mutableStateOf(Mode.THEME) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        cardsList = CategoryStorage.getCategoryByPath(context, cardsPath)
    }


    val title = cardsPath.lastSegment().spaced()
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    BackHandler{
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
                .padding(24.dp)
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
                Text(
                    text = "Choisissez un mode :",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = mode == Mode.THEME,
                        onClick = { mode = Mode.THEME }
                    )
                    ImagesWithArrowRow(
                        context = context,
                        rightImagePath = "flag_fr.png",
                        leftImagePath = "flag_jp.png",
                        middleIcon = Icons.AutoMirrored.Filled.ArrowRightAlt,
                        text = "Thème"
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = mode == Mode.VERSION,
                        onClick = { mode = Mode.VERSION }
                    )
                    ImagesWithArrowRow(
                        context = context,
                        rightImagePath = "flag_jp.png",
                        leftImagePath = "flag_fr.png",
                        middleIcon = Icons.AutoMirrored.Filled.ArrowRightAlt,
                        text = "Version"
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = mode == Mode.BOTH,
                        onClick = { mode = Mode.BOTH }
                    )
                    ImagesWithArrowRow(
                        context = context,
                        rightImagePath = "flag_jp.png",
                        leftImagePath = "flag_fr.png",
                        middleIcon = Icons.Default.SwapHoriz,
                        text = "Les deux"
                    )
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