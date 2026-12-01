package fr.mrantoine.franji.ui.screens.main.home.kana

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import fr.mrantoine.franji.storage.Kana
import fr.mrantoine.franji.storage.KanaStorage
import fr.mrantoine.franji.ui.components.FlowerDivider
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.components.spaced
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab

@Composable
fun KanaCategoryScreen(
    navController: NavController,
    categoryPath: String,
) {
    Log.v("DEBUG_tag", "KANA CATEGORY SCREEN - $categoryPath")

    var kana_list_id by remember { mutableStateOf(emptyArray<String>()) }
    val kana_list = remember { mutableStateListOf<Kana>() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        kana_list_id = CategoryStorage
            .getCategoryByPath(context, categoryPath).filter { it.contains("kana") }.toTypedArray()
        kana_list_id.forEach { kanaId ->
            kana_list.add(KanaStorage.getKanaById(context, kanaId))
        }
        val emptySlots = setOf(36, 38, 46, 47, 48)

        emptySlots
            .forEach { slot ->
                if(kana_list.size > slot) {
                    kana_list.add(slot, Kana())
                }
            }
    }
    var searchText by rememberSaveable { mutableStateOf("") }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                text = searchText,
                onSearchChanged = { text ->
                    navController.navigate(Screen.AllSearch.route(
                        defaultSearchText = text,
                        defaultSelectedTab = CategoryTab.KANJI
                    ))
                },
                navController = navController,
                selectedCategoryIndex = 1
            )
        },
        bottomBar = {
            BottomBar(
                selectedIndex = 0,
                navController = navController
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            LazyColumn {
                item {
                    FlowerDivider(
                        text = categoryPath.lastSegment().spaced(),
                    )
                }

                val columns = 5
                val rows = (kana_list.size + columns - 1) / columns
                for (rowIndex in 0 until rows) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (colIndex in 0 until columns) {
                                val index = rowIndex * columns + colIndex
                                if (index < kana_list.size) {
                                    if (kana_list[index].lectures.isNotEmpty()) {
                                        val kanaId = kana_list[index].main_id
                                        val kanaChar = kana_list[index].lectures[0].jp

                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(1f)
                                                .weight(1f)
                                                .padding(8.dp)
                                                .clickable {
                                                    navController.navigate(Screen.KanaInfo.route(kanaId))
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = kanaChar,
                                                fontSize = 32.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(1f)
                                                .weight(1f)
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {}
                                    }

                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}