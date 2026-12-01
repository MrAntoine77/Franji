package fr.mrantoine.franji.ui.screens.main.settings

import android.util.Log
import android.util.MutableBoolean
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.ProgressStorage
import fr.mrantoine.franji.storage.SettingsStorage
import fr.mrantoine.franji.ui.components.CustomSwitch
import fr.mrantoine.franji.ui.components.TextDivider
import fr.mrantoine.franji.ui.components.ThemeButton
import fr.mrantoine.franji.ui.components.navigation.TopBar

@Composable
private fun ClickableCard(
    text: String,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick)
            .background(color = MaterialTheme.colorScheme.background)
            .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = text,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun ToggleCard(
    text: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = { onEnabledChange(!enabled) })
            .background(color = MaterialTheme.colorScheme.background)
            .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = text,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.weight(1f))

            CustomSwitch(
                checked = enabled,
                height = 18.dp
            )
        }
    }

}



@Composable
fun SettingsScreen(
    navController: NavController,
) {
    Log.v("DEBUG_tag", "SETTINGS SCREEN")

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = "Paramètres",
                showBack = true,
                onBackClick = {
                    navController.popBackStack()
                },
                showMenu = false,
                navController = navController
            )

        },
    ) { innerPadding ->


        var isRomajiEnabled by remember { mutableStateOf(SettingsStorage.isRomaji()) }
        var isDrawLessons by remember { mutableStateOf(SettingsStorage.isDrawLessons()) }


        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextDivider("APPARENCE",)
                    ToggleCard(
                        text = "Caractères romaji",
                        enabled = isRomajiEnabled,
                        onEnabledChange = {
                            isRomajiEnabled = !isRomajiEnabled
                            SettingsStorage.setRomaji(context, isRomajiEnabled )

                        }
                    )
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextDivider("JEU",)
                    ToggleCard(
                        text = "Quizz dessinés",
                        enabled = isDrawLessons,
                        onEnabledChange = {
                            isDrawLessons = !isDrawLessons
                            SettingsStorage.setDrawLessons(context, isDrawLessons )

                        }
                    )
                    var showConfirmDialog by remember { mutableStateOf(false) }

                    ClickableCard(
                        text = "Supprimer les données",
                        onClick = { showConfirmDialog = true }
                    )

                    if (showConfirmDialog) {
                        AlertDialog(
                            onDismissRequest = { showConfirmDialog = false },
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            textContentColor = MaterialTheme.colorScheme.onBackground,

                            title = { Text("Supprimer les données ?") },
                            text = { Text("Cette action est irréversible. Toute votre progression sera perdue.") },

                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        ProgressStorage.resetProgress(context)
                                        showConfirmDialog = false
                                    },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = Color(0xFFFF5252)
                                    )
                                ) {
                                    Text("Supprimer")
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { showConfirmDialog = false },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onBackground
                                    )
                                ) {
                                    Text("Annuler")
                                }
                            }
                        )
                    }
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextDivider("A PROPOS DE",)
                    ClickableCard(
                        text = "A propos de",
                        onClick = { navController.navigate(Screen.About.route) }
                    )
                }
            }
        }
    }
}

