package fr.mrantoine.franji.ui.screens.main.quizz


import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.DispatchStorage
import fr.mrantoine.franji.storage.ProgressStorage
import fr.mrantoine.franji.storage.WorldInfo
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.HighlightedText
import fr.mrantoine.franji.ui.components.ProgressBar
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.dropLastSegments
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.loadAsset
import fr.mrantoine.franji.ui.components.navigation.TopBar
import fr.mrantoine.franji.ui.components.spaced
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Composable
fun QuizCategoryStats(
    kanjiCount: Int,
    vocabCount: Int,
    grammarCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                2.dp,
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(16.dp)
            )
            .padding(8.dp)
    ) {

        val stats = listOfNotNull(
            kanjiCount.takeIf { it > 0 }?.let { it to "Kanji" },
            vocabCount.takeIf { it > 0 }?.let { it to "Vocabulaire" },
            grammarCount.takeIf { it > 0 }?.let { it to "Grammaire" }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            stats.forEachIndexed { index, (count, label) ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surface)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = count.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(label)
                }
            }
        }
    }
}



@Composable
fun QuizzRecapScreen(
    navController: NavController,
    levelPath: String,
) {
    Log.v("DEBUG_tag", "QUIZZ RECAP SCREEN - $levelPath")

    var worldInfo by remember { mutableStateOf<WorldInfo?>(null) }
    var levelProgress by remember { mutableStateOf(0f) }
    var kanjiCount by remember { mutableStateOf(0) }
    var vocabCount by remember { mutableStateOf(0) }
    var grammarCount by remember { mutableStateOf(0) }

    val context = LocalContext.current

    BackHandler {
        navController.navigate(Screen.QuizzLevelList.route(
            worldPath = levelPath.substringBeforeLast('/'),
        ))
    }


    var dataLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        launch {
            DispatchStorage.loadAllById(context, listOf("kanji", "lottie", "grammar", "vocab"))
            dataLoaded = true
        }

        val ids = CategoryStorage.getCategoryByPath(context, levelPath).toList()
        kanjiCount = ids.count { it.startsWith("kanji") }
        vocabCount = ids.count { it.startsWith("vocab") }
        grammarCount = ids.count { it.startsWith("grammar") }

        worldInfo = CategoryStorage.getWorldInfo(levelPath.dropLastSegments()) ?: WorldInfo()
        levelProgress = ProgressStorage.getProgressFullPath(levelPath)
    }


    Scaffold(
        topBar = {
            val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = worldInfo?.title ?: "",
                showBack = true,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController
            )
        },
    ) { innerPadding ->
        val stars = when {
            levelProgress >= 1f -> 3
            levelProgress >= .75f -> 2
            levelProgress >= .50f -> 1
            else -> 0
        }
        val score = (levelProgress * 100).toInt()
        if(worldInfo != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    bitmap = loadAsset(worldInfo!! .sticker, context),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(150.dp)
                )
                Spacer(modifier = Modifier.weight(1f))

                FlowerDivider(
                    flowerSize = 24.dp
                )
                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = levelPath.lastSegment().spaced(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.weight(1f))

                val progressShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.surface, shape = progressShape)
                        .border(2.dp, MaterialTheme.colorScheme.tertiary, progressShape)
                        .padding(horizontal = 32.dp, vertical = 4.dp)
                ) {
                    Column {
                        Text(
                            text = "Progression actuelle",
                            fontSize = 16.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$score %",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.width(16.dp))

                            ProgressBar(
                                modifier = Modifier.weight(1f),
                                progress = levelProgress,
                                height = 20.dp,
                            )
                        }
                    }
                }

                val missingStars = when {
                    stars == 0 -> "Encore {${50 - score} %}\npour la 1ère étoile !"
                    stars == 1 -> "Encore {${75 - score} %}\npour la 2ème étoile !"
                    stars == 2 -> "Encore {${100 - score} %}\npour la 3ème étoile !"
                    stars == 3 -> "Parfait !"
                    else -> ""
                }
                Spacer(modifier = Modifier.weight(1f))

                HighlightedText(
                    text = missingStars,
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp,
                    lineHeight = 20.sp * 1.4,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(1f))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuizCategoryStats(
                        kanjiCount = kanjiCount,
                        vocabCount = vocabCount,
                        grammarCount = grammarCount
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                ThemeButton(
                    secondary = true,
                    text = "Commencer",
                    onClick = {
                        navController.navigate(Screen.QuizzPlaying.route(levelPath))
                    },
                    loading = !dataLoaded
                )
                Spacer(modifier = Modifier.height(16.dp))

                ThemeButton(
                    secondary = false,
                    text = "Révision",
                    onClick = {
                        navController.navigate(Screen.LearningRecap.route(levelPath))
                    },
                    loading = !dataLoaded
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
