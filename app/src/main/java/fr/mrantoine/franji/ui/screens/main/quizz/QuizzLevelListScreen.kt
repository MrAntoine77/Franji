package fr.mrantoine.franji.ui.screens.main.quizz

import android.graphics.BitmapFactory
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.CategoryStorage
import fr.mrantoine.franji.storage.DispatchStorage
import fr.mrantoine.franji.storage.ProgressStorage
import fr.mrantoine.franji.storage.WorldInfo
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.ProgressBar
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.TopBar
import kotlinx.coroutines.launch


@Composable
fun QuizzLevelListScreen(
    navController: NavController,
    worldPath: String,
) {
    Log.v("DEBUG_tag", "QUIZZ LEVEL LIST SCREEN - $worldPath")

    var worldInfo by remember { mutableStateOf<WorldInfo>(WorldInfo()) }
    var levelPaths by remember { mutableStateOf<Array<String>>(emptyArray()) }
    var levelProgress by remember { mutableStateOf<Map<String, Float>>(emptyMap()) }
    var worldProgress by remember { mutableStateOf<Float>(0f) }

    val context = LocalContext.current


    BackHandler {
        navController.navigate(Screen.QuizzWorldList.route)
    }

    LaunchedEffect(Unit) {
        launch {
            DispatchStorage.loadAllById(context, listOf("kanji", "lottie", "grammar", "vocab"))
        }

        worldInfo = CategoryStorage.getWorldInfo(worldPath)?: WorldInfo()

        worldProgress = ProgressStorage.getProgressByPrefix("$worldPath/")
        levelPaths = CategoryStorage.getKeys(context, "$worldPath/")
        levelProgress = levelPaths.associateWith { path ->
            ProgressStorage.getProgressFullPath(path)
        }


    }
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding())
            {
                TopBar(
                    title = worldInfo.title,
                    showBack = true,
                    onBackClick =  { backDispatcher?.onBackPressed() },
                    navController = navController
                )
            }
        },
        bottomBar = {
            BottomBar(
                selectedIndex = 1,
                navController = navController
            )
        }
    ) { innerPadding ->
        if(worldInfo.thumbnail != "") {
            val thumbnailBitmap = remember(worldInfo.thumbnail) {
                context.assets.open(worldInfo.thumbnail).use {
                    BitmapFactory.decodeStream(it).asImageBitmap()
                }
            }
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
            ) {
                Image(
                    bitmap = thumbnailBitmap,
                    contentDescription = "world thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Column(modifier = Modifier.padding(16.dp)) {
                    val cardShape = RoundedCornerShape(24.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(color = MaterialTheme.colorScheme.background)
                            .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${(worldProgress * 100).toInt()} %",
                                fontWeight = FontWeight.SemiBold
                            )
                            ProgressBar(
                                height = 16.dp,
                                progress = worldProgress,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowerDivider(
                        text = "Niveaux"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(color = MaterialTheme.colorScheme.background)
                            .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            levelPaths.toList().withIndex().chunked(5).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { (index, path) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(cardShape)
                                                .background(color = MaterialTheme.colorScheme.background)
                                                .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)
                                                .clickable { navController.navigate(Screen.QuizzRecap.route(path)) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val progress = levelProgress[path]
                                            val flowerBitmap = remember {
                                                context.assets.open("conversation_flower.png").use {
                                                    BitmapFactory.decodeStream(it).asImageBitmap()
                                                }
                                            }
                                            if(progress != null) {
                                                val stars = when {
                                                    progress >= 1f -> 3
                                                    progress >= .75f -> 2
                                                    progress >= .50f -> 1
                                                    else -> 0
                                                }
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "${index + 1}",
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 18.sp
                                                    )
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        repeat(3) { i ->
                                                            if(i < stars) {
                                                                Image(
                                                                    bitmap = flowerBitmap,
                                                                    contentDescription = "Flower divider",
                                                                    modifier = Modifier.size(16.dp),
                                                                    contentScale = ContentScale.Fit,
                                                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.secondary)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    repeat(5 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

            }
        }
    }
}