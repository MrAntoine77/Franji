package fr.mrantoine.franji.ui.screens.main.quizz

import android.graphics.BitmapFactory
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
import fr.mrantoine.franji.storage.ProgressStorage
import fr.mrantoine.franji.storage.WorldInfo
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.TopBar
import kotlin.math.roundToInt


@Composable
fun QuizzWorldListScreen(
    navController: NavController,
) {
    var worldPaths by remember { mutableStateOf<Array<String>>(emptyArray()) }
    var worldFirsts by remember { mutableStateOf<List<WorldInfo>>(emptyList()) }
    var worldProgress by remember { mutableStateOf<Map<String, Float>>(emptyMap()) }

    val context = LocalContext.current



    @Composable
    fun WorldCard(
        world: WorldInfo,
        path: String,
        progress: Float?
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
        val textShape = RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomEnd = 12.dp,
            bottomStart = 0.dp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(color = MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.colorScheme.surface, cardShape)
                .clickable {
                    navController.navigate(Screen.QuizzLevelList.route(
                        worldPath = path,
                        worldName = world.title,
                        worldProgress = progress?: 0f,
                        worldImage = world.thumbnail
                    ))
                }
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageRatio)
                    .clip(imageShape)
                    //.border(2.dp, Color.White.copy(alpha = 0.7f), imageShape)
                    .padding(4.dp)
            ) {

                Image(
                    bitmap = thumbnailBitmap,
                    contentDescription = "${world.title} thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(imageShape).border(2.dp, Color.White.copy(alpha = 0.7f), imageShape)
                )

                Text(
                    text = world.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(MaterialTheme.colorScheme.background, textShape)
                        .padding(horizontal = 10.dp)
                )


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
        worldPaths = CategoryStorage.getWorlds(context, "Quizz")
        worldFirsts = CategoryStorage.getWorldfirsts(context)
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
                .padding(innerPadding).padding(8.dp)
        ) {
            FlowerDivider(
                text = "Mondes"
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(worldFirsts) { index, world ->
                    val worldPath = worldPaths[index]
                    val progress = worldProgress[worldPath]
                    WorldCard(
                        world = world,
                        path = worldPath,
                        progress = progress
                    )
                }
            }
        }
    }
}