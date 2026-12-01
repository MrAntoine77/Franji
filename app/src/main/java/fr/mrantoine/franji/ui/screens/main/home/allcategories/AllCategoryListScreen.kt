package fr.mrantoine.franji.ui.screens.main.home.All

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.HomeTopBar
import fr.mrantoine.franji.ui.screens.main.home.CategoryList
import fr.mrantoine.franji.ui.screens.main.home.allcategories.CategoryTab

@Composable
fun AllCategoryListScreen(
    navController: NavController,
) {
    Log.v("DEBUG_tag", "ALL CATEGORY LIST SCREEN")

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
                    searchText = text
                },
                navController = navController,
                selectedCategoryIndex = 4
            )
        },
        bottomBar = {
            BottomBar(
                selectedIndex = 0,
                navController = navController
            )
        }
    ) { innerPadding ->


        CategoryList (
            modifier = Modifier.padding(innerPadding),
            categories = listOf("grammar", "kanji", "vocab"),
            onClick = { categoryPath ->
                navController.navigate(Screen.AllCategory.route(categoryPath))
            },
        )
    }
}
