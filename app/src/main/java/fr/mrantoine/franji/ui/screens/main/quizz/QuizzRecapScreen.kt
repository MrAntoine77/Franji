package fr.mrantoine.franji.ui.screens.main.quizz


import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.HighlightedText
import fr.mrantoine.franji.ui.components.ProgressBar
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.navigation.EaseBar
import fr.mrantoine.franji.ui.components.navigation.TopBar
import fr.mrantoine.franji.ui.screens.main.cards.types.grammar.CardGrammarThemeScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.grammar.CardGrammarVersionScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.kana.CardKanaThemeScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.kana.CardKanaVersionScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.kanji.CardKanjiThemeScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.kanji.CardKanjiVersionScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.vocab.CardVocabThemeScreen
import fr.mrantoine.franji.ui.screens.main.cards.types.vocab.CardVocabVersionScreen
import fr.mrantoine.franji.ui.screens.main.home.kana.KanaState
import fr.mrantoine.franji.ui.theme.Dimens


@Composable
fun QuizzRecapScreen(
    navController: NavController,
    progress: Float,
    levelPath: String,
    newScore: Boolean
) {

    BackHandler {
        navController.navigate(Screen.QuizzLevelList.route(
            worldPath = levelPath.substringBeforeLast('/'),
        ))
    }

    val context = LocalContext.current
    val flowerBitmap = remember {
        context.assets.open("conversation_flower.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }

    val stars = when {
        progress >= 1f -> 3
        progress >= .75f -> 2
        progress >= .50f -> 1
        else -> 0
    }

    val score = (progress * 100).toInt()

    Scaffold(
        topBar = {
            val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = levelPath,
                showBack = true,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController
            )
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FlowerDivider(
                flowerSize = 24.dp
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Niveau terminé !",
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))


            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { i ->
                    Image(
                        bitmap = flowerBitmap,
                        contentDescription = "Flower divider",
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(
                            if (i < stars) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .background(color = MaterialTheme.colorScheme.background)
                    .border(2.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(32.dp))
                    .padding(horizontal = 32.dp, vertical = 16.dp)
                ,

            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Votre score",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 28.sp
                    )
                    Text(
                        text = "$score %",
                        fontSize = 48.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary

                    )
                }

            }
            Spacer(modifier = Modifier.height(16.dp))

            ProgressBar(
                progress = progress,
                height = 24.dp
            )
            Spacer(modifier = Modifier.height(16.dp))

            val text = when {
                stars == 0 -> "Encore {${50 - score} %}\npour la 1ère étoile !"
                stars == 1 -> "Encore {${75 - score} %}\npour la 2ème étoile !"
                stars == 2 -> "Encore {${100 - score} %}\npour la 3ème étoile !"
                stars == 3 -> "Parfait !"
            else -> ""
        }


            HighlightedText(
                text = text,
                textAlign = TextAlign.Center,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 24.sp * 1.4
            )
            Spacer(modifier = Modifier.height(16.dp))

            ThemeButton(
                secondary = true,
                text = "Réessayer",
                onClick = {
                    navController.navigate(Screen.QuizzPlaying.route(levelPath))
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            ThemeButton(
                secondary = false,
                text = "Suivant",
                onClick = {
                    navController.navigate(Screen.QuizzLevelList.route(
                        worldPath = levelPath.substringBeforeLast('/'),
                    ))
                }
            )
            Spacer(modifier = Modifier.weight(1f))

            FlowerDivider(
                flowerSize = 24.dp
            )
        }
    }
}
