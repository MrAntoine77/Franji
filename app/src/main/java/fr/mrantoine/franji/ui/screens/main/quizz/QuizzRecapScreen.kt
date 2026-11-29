package fr.mrantoine.franji.ui.screens.main.quizz


import android.graphics.BitmapFactory
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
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
import fr.mrantoine.franji.ui.theme.Dimens


@Composable
fun QuizzRecapScreen(
    navController: NavController,
    progress: Float,
    levelPath: String,
    newScore: Boolean
) {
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

    Scaffold(
        topBar = {
            val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = "Niveau 1",
                showBack = true,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController
            )
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            FlowerDivider(
                flowerSize = 24.dp
            )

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
    }
}
