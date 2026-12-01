package fr.mrantoine.franji.ui.screens.main.conversation

import android.content.Context
import android.util.Log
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.mrantoine.franji.Screen
import fr.mrantoine.franji.storage.Conversation
import fr.mrantoine.franji.storage.ConversationStorage
import fr.mrantoine.franji.ui.components.loadAsset
import fr.mrantoine.franji.ui.components.navigation.BottomBar
import fr.mrantoine.franji.ui.components.navigation.TopBar


@Composable
private fun ClickableBox(
    text: String,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    context: Context,
    convId: String,
    onClick: () -> Unit,
) {
    var conversation by remember { mutableStateOf(Conversation()) }
    LaunchedEffect(Unit) {
        conversation = ConversationStorage.getConversations(convId)
    }
    val shape = RoundedCornerShape(16.dp)
    if(conversation.icon != "") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(backgroundColor, shape = RoundedCornerShape(12.dp))
                .border(2.dp, MaterialTheme.colorScheme.surface, shape)
                .clickable { onClick() }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    bitmap = loadAsset(conversation.icon, context),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(60.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyMedium
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun ConversationListScreen(
    navController: NavController
) {
    Log.v("DEBUG_tag", "CONVERSATION LIST SCREEN")

    val context = LocalContext.current
    val idList = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        idList.clear()
        val ids = ConversationStorage.getConversationsIds()
        idList.addAll(ids)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TopBar(
                modifier = Modifier.statusBarsPadding(),
                title = "Conversations",
                showBack = true,
                showMenu = true,
                onBackClick = { backDispatcher?.onBackPressed() },
                navController = navController
            )
        },
        bottomBar = {
            BottomBar(
                selectedIndex = 2,
                navController = navController
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            idList.forEach { id ->
                val conversation = ConversationStorage.getConversations(id)
                ClickableBox(
                    text = conversation.title,
                    onClick = { navController.navigate(Screen.ConversationPlaying.route(id)) },
                    context = context,
                    convId = id
                )
            }
        }
    }
}