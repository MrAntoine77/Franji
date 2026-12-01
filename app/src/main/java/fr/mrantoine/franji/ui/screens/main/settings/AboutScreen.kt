package fr.mrantoine.franji.ui.screens.main.settings

import android.util.Log
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.ProgressStorage
import fr.mrantoine.franji.storage.SettingsStorage
import fr.mrantoine.franji.ui.components.HighlightedText
import fr.mrantoine.franji.ui.components.Lottie
import fr.mrantoine.franji.ui.components.TextDivider
import fr.mrantoine.franji.ui.components.navigation.TopBar

@Composable
fun AboutScreen(
    navController: NavController,
) {
    Log.v("DEBUG_tag", "ABOUT SCREEN")

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = "À propos de",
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

        val lottie = """{"v":"5.5.7","fr":64,"ip":0,"op":288,"w":109,"h":109,"ddd":0,"layers":[{"ddd":0,"ind":1,"ty":4,"ks":{"o":{"a":0,"k":100,"ix":11},"r":{"a":0,"k":0,"ix":10},"p":{"a":0,"k":[0,0,0],"ix":2},"a":{"a":0,"k":[0,0,0],"ix":1},"s":{"a":0,"k":[100,100,100],"ix":6}},"shapes":[{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-1.44,0.12],[-9.92,0.88],[-0.91,-0.18]],"o":[[1.97,0.4],[6.92,-0.58],[1.44,-0.13],[0,0]],"v":[[12.78,39.23],[17.46,39.46],[46.31,36.73],[49.02,36.73]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":0,"s":[0]},{"t":32,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1},{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[0.0,-2.34],[0.14,-18.94],[0.03,-0.95]],"o":[[1.13,1.13],[0.0,0.83],[-0.03,3.54],[0,0]],"v":[[34.11,13.5],[36.4,18.84],[36.18,86.75],[36.1,94.25]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":32,"s":[0]},{"t":64,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1},{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[0.34,-0.77],[7.89,-9.26]],"o":[[0.0,0.93],[-4.46,10.08],[0,0]],"v":[[35.44,39.32],[34.84,41.67],[15.11,72.76]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":64,"s":[0]},{"t":96,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1},{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-1.88,-3.98]],"o":[[2.53,1.53],[0,0]],"v":[[40.72,48.97],[49.38,60.23]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":96,"s":[0]},{"t":128,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1},{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-1.85,0.2],[-10.35,0.41],[-1.58,-0.36]],"o":[[2.29,0.48],[13.35,-1.44],[1.83,-0.07],[0,0]],"v":[[52.62,41.52],[58.63,41.92],[92.78,38.21],[98.62,38.35]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":128,"s":[0]},{"t":160,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1},{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[0.0,-2.4],[0.08,-4.96],[4.53,4.53]],"o":[[1.49,1.49],[0.0,14.56],[-0.14,8.74],[0,0]],"v":[[79.89,13.25],[82.15,18.77],[82.39,89.64],[72.68,89.89]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":160,"s":[0]},{"t":192,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1},{"ty":"gr","it":[{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-0.68,-3.23]],"o":[[2.74,2.07],[0,0]],"v":[[59.58,56.78],[67.33,68.53]]},"ix":2}},{"ty":"tm","s":{"a":1,"k":[{"i":{"x":[0.667],"y":[1]},"o":{"x":[0.333],"y":[0]},"t":192,"s":[0]},{"t":224,"s":[100]}],"ix":1},"e":{"a":0,"k":0,"ix":2},"o":{"a":0,"k":0,"ix":3},"m":1,"ix":2},{"ty":"st","c":{"a":0,"k":[0,0,0,1],"ix":3},"o":{"a":0,"k":100,"ix":4},"w":{"a":0,"k":3,"ix":5},"lc":2,"lj":2,"ml":4,"bm":0},{"ind":0,"ty":"sh","ix":1,"ks":{"a":0,"k":{"i":[[0,0],[-3.12,0.25],[-8.74,0.77],[-2.12,-0.24]],"o":[[2.5,1.19],[11.55,-0.91],[2.64,-0.23],[0,0]],"v":[[32.63,34.69],[40.08,36.04],[67.12,32.86],[75.51,32.94]]},"ix":2}},{"ty":"tr","p":{"a":0,"k":[0,0],"ix":2},"a":{"a":0,"k":[0,0],"ix":1},"s":{"a":0,"k":[100,100],"ix":3},"r":{"a":0,"k":0,"ix":6},"o":{"a":0,"k":100,"ix":7},"sk":{"a":0,"k":0,"ix":4},"sa":{"a":0,"k":0,"ix":5}}],"np":4,"cix":2,"bm":0,"ix":1}],"ip":0,"op":288,"st":0,"bm":0}]}"""



        LazyColumn (
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.36f)
                        .aspectRatio(1f)
                ) {

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .aspectRatio(1f)
                        ) {
                            Lottie(
                                data = lottie,
                                autoPlay = true,
                                color = MaterialTheme.colorScheme.background,
                                speed = 3f,
                                lineMultiplier = 2.8f,
                            )
                        }
                    }
                }
                Text(
                    text = "Franji",
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Version 26.12.1",
                    fontSize = 14.sp,
                )
            }


            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextDivider("À PROPOS DE",)

                    TextCard("Franji est une application pour apprendre le japonais facilement, à travers des quiz interactifs.\n\nProgresse à ton rythme et découvre la langue du Japon !")
                }

            }
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextDivider("FONCTIONNALITÉS")
                    ListTextCard(
                        texts = listOf(
                            "Apprentissage progressif",
                            "Quiz interactifs",
                            "Suivi de ta progression"
                        )
                    )
                }

            }
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextDivider("LIENS UTILES")
                    ClickableCard(
                        text = "Nous contacter",
                        icon = Icons.Outlined.Mail,
                        onClick = {  }
                    )

                }
            }
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextDivider("LÉGAL")
                    ClickableCard(
                        text = "Politique de confidentialité",
                        icon = Icons.Outlined.Shield,
                        onClick = {  }
                    )
                    ClickableCard(
                        text = "Conditions d'utilisation",
                        icon = Icons.Outlined.Description,
                        onClick = {  }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HighlightedText("Merci d'utiliser {Franji} !")
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}