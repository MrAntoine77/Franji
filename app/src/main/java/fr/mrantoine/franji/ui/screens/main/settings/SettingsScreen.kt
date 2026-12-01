package fr.mrantoine.franji.ui.screens.main.settings

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import fr.mrantoine.franji.storage.SettingsStorage
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.navigation.TopBar


private data class SettingItem(
    val title: String,
    val checked: Boolean,
    val onToggle: (Boolean) -> Unit
)

@Composable
fun SettingsScreen(
    navController: NavController,
) {
    Log.v("DEBUG_tag", "SETTINGS SCREEN")

    val context = LocalContext.current

    var isEdited by remember { mutableStateOf(false) }

    var isRomajiEnabled by remember { mutableStateOf(SettingsStorage.isRomaji()) }
    var isRestCacheOnLaunch by remember { mutableStateOf(SettingsStorage.isRestCacheOnLaunch()) }
    var isDrawLessons by remember { mutableStateOf(SettingsStorage.isDrawLessons()) }

    val settings = remember(isRomajiEnabled, isRestCacheOnLaunch, isDrawLessons) {
        listOf(
            SettingItem(
                title = "Caractères romaji",
                checked = isRomajiEnabled,
                onToggle = { value ->
                    SettingsStorage.setRomaji(value)
                    isRomajiEnabled = value
                    isEdited = true
                }
            ),
            SettingItem(
                title = "Reset du cache au lancement",
                checked = isRestCacheOnLaunch,
                onToggle = { value ->
                    SettingsStorage.setRestCacheOnLaunch(value)
                    isRestCacheOnLaunch = value
                    isEdited = true
                }
            ),
            SettingItem(
                title = "Dessin de kanji dans les Quizz",
                checked = isDrawLessons,
                onToggle = { value ->
                    SettingsStorage.setDrawLessons(value)
                    isDrawLessons = value
                    isEdited = true
                }
            )

        )
    }

    BackHandler(enabled = isEdited) {
        Toast.makeText(
            context,
            "Vous devez sauvegarder vos modifications avant de quitter",
            Toast.LENGTH_SHORT
        ).show()
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                TopBar(
                    title = "Paramètres",
                    showBack = true,
                    onBackClick = {
                        if (isEdited) {
                            Toast.makeText(
                                context,
                                "Vous devez sauvegarder vos modifications avant de quitter",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            navController.popBackStack()
                        }
                    },
                    showMenu = false,
                    navController = navController
                )
            }
        },
        bottomBar = {
            if (isEdited) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ThemeButton(
                        secondary = true,
                        text = "Sauvegarder",
                        onClick = {
                            SettingsStorage.saveCache(context)
                            isEdited = false
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(settings.size) { index ->
                val item = settings[index]

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.onToggle(!item.checked) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Switch(
                            checked = item.checked,
                            onCheckedChange = null,
                            colors = SwitchColors(
                                checkedThumbColor = MaterialTheme.colorScheme.background,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                checkedBorderColor = MaterialTheme.colorScheme.primary,
                                checkedIconColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.tertiary,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surface,
                                uncheckedBorderColor = MaterialTheme.colorScheme.tertiary,
                                uncheckedIconColor = MaterialTheme.colorScheme.tertiary,
                                disabledCheckedThumbColor = MaterialTheme.colorScheme.background,
                                disabledCheckedTrackColor = MaterialTheme.colorScheme.primary,
                                disabledCheckedBorderColor = MaterialTheme.colorScheme.primary,
                                disabledCheckedIconColor =  MaterialTheme.colorScheme.primary,
                                disabledUncheckedThumbColor = MaterialTheme.colorScheme.tertiary,
                                disabledUncheckedTrackColor = MaterialTheme.colorScheme.surface,
                                disabledUncheckedBorderColor = MaterialTheme.colorScheme.tertiary,
                                disabledUncheckedIconColor = MaterialTheme.colorScheme.tertiary
                            )
                        )
                    }
                }
            }
        }
    }
}

