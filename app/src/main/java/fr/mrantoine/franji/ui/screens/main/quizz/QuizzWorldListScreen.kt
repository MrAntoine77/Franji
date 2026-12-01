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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.graphics.Color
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
import fr.mrantoine.franji.ui.components.borderGradient
import fr.mrantoine.franji.ui.components.loadAsset
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.TopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Composable
fun QuizzWorldListScreen(
    navController: NavController,
) {
    Log.v("DEBUG_tag", "QUIZZ WORLD LIST SCREEN")

    var worldPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var worldInfos by remember { mutableStateOf<List<WorldInfo>>(emptyList()) }
    var worldProgress by remember { mutableStateOf<Map<String, Float>>(emptyMap()) }

    val context = LocalContext.current



    @Composable
    fun WorldCard(
        world: WorldInfo,
        path: String,
        progress: Float?,
        index: Int
    ) {
        val context = LocalContext.current

        val thumbnailBitmap = remember(world.thumbnail) {
            context.assets.open(world.thumbnail).use {
                BitmapFactory.decodeStream(it).asImageBitmap()
            }
        }

        val imageRatio = remember(thumbnailBitmap) {
            thumbnailBitmap.width.toFloat() / thumbnailBitmap.height.toFloat()
        }

        val progressPercent = ((progress ?: 0f) * 100).toInt()

        val cardShape = RoundedCornerShape(24.dp)
        val imageShape = RoundedCornerShape(24.dp)
        val badgeShape = RoundedCornerShape(12.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(color = MaterialTheme.colorScheme.background)
                .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)
                .clickable {
                    navController.navigate(Screen.QuizzLevelList.route(
                        worldPath = path
                    ))
                }
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    //.aspectRatio(imageRatio)
                    .clip(imageShape)
                    .padding(4.dp)
            ) {

                Column {
                    Text(
                        text = "$index. ${world.title}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(8.dp)
                    )

                    Image(
                        bitmap = thumbnailBitmap,
                        contentDescription = "${world.title} thumbnail",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(imageShape)
                            .borderGradient(shape = imageShape)
                    )


                }
                Text(
                    text = "$progressPercent %",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if(progressPercent < 75) FontWeight.SemiBold else FontWeight.Bold,
                    color = if(progressPercent < 75) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(MaterialTheme.colorScheme.background, badgeShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

    }

    BackHandler {
        // TODO
    }

    LaunchedEffect(Unit) {

        launch {
            DispatchStorage.loadAllById(context, listOf("kanji", "lottie", "grammar", "vocab"))
        }
        DispatchStorage.loadAllById(context, listOf("progress", "main_page"))

        worldPaths = CategoryStorage.getWorldPaths(context, "Quizz/Monde")
        worldInfos = CategoryStorage.getAllWorldInfos(context)
        worldProgress = worldPaths.associateWith { path ->
            ProgressStorage.getProgressByPrefix("$path/")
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
                    title = "Quizz",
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
        Column(
            modifier = Modifier
                .padding(innerPadding).padding(16.dp)
        ) {
            FlowerDivider(
                text = "Mondes"
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(worldInfos) { index, world ->
                    val worldPath = worldPaths[index]
                    val progress = worldProgress[worldPath]
                    WorldCard(
                        world = world,
                        path = worldPath,
                        progress = progress,
                        index = index + 1
                    )
                }
            }
        }
    }
}