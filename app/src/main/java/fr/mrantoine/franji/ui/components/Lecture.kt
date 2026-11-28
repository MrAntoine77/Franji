package fr.mrantoine.franji.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.mrantoine.franji.storage.Lecture
import fr.mrantoine.franji.storage.SettingsStorage
import fr.mrantoine.franji.storage.TtsStorage
import fr.mrantoine.franji.ui.components.navigation.ThemedButton
import fr.mrantoine.franji.ui.theme.Dimens

@Composable
fun Lecture(
    lecture: Lecture,
) {
    val french = lecture.fr
    val kun: List<String> = lecture.kun.map { it }

    val ON: List<String> =  lecture.ON.map { it }


    Box(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = french.joinToString("\n"),
                modifier = Modifier.weight(1f),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if(ON.isNotEmpty()){
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ON:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Column {
                            ON.forEach { lecture ->
                                ClickableAnimatedText(
                                    text = lecture.formatKana(),
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Right,
                                    onClick = { TtsStorage.speak(lecture) }
                                )
                            }
                        }
                    }
                }
                if(ON.isNotEmpty() and kun.isNotEmpty()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onBackground,
                        thickness = 2.dp
                    )
                }
                if(kun.isNotEmpty()){
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "kun:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Column {
                            kun.forEach { lecture->
                                ClickableAnimatedText(
                                    text = lecture.formatKana(),
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Right,
                                    onClick = { TtsStorage.speak(lecture) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}