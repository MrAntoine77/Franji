package fr.mrantoine.franji.ui.screens.main.home

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.mrantoine.franji.storage.MainPageItem
import fr.mrantoine.franji.storage.MainPageStorage
import fr.mrantoine.franji.ui.components.borderGradient
import fr.mrantoine.franji.ui.components.lastSegment
import fr.mrantoine.franji.ui.components.loadAsset
import fr.mrantoine.franji.ui.components.spaced



private fun Modifier.blockParentScroll(): Modifier = composed {
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = available
            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity = available
        }
    }
    this.nestedScroll(connection)
}


@Composable
private fun DropdownList(
    context: Context,
    page: MainPageItem,
    onClick: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(24.dp)


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(color = MaterialTheme.colorScheme.background)
            .border(2.dp, MaterialTheme.colorScheme.surface, cardShape)

    ) {
        Column {
            Box(
                modifier = Modifier.clickable { expanded = !expanded }.padding(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val imageShape = RoundedCornerShape(24.dp)
                        Image(
                            bitmap = loadAsset(page.thumbnail, context),
                            contentDescription = null,
                            modifier = Modifier
                                .height(64.dp)
                                .clip(imageShape)
                                .borderGradient(shape = imageShape),
                            contentScale = ContentScale.FillHeight
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = page.name.lastSegment().spaced(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                text = page.description.lastSegment().spaced(),
                                fontSize = 12.sp,
                                lineHeight = 12.sp * 1.4
                            )
                        }

                    }

                    Icon(
                        imageVector = if (expanded)
                            Icons.Default.KeyboardArrowUp
                        else
                            Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            }
            if (expanded) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.surfaceBright,
                    thickness = 2.dp
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 190.dp)
                        .blockParentScroll()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 8.dp)
                ) {
                    if(page.packs.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "En construction...",
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                                fontSize = 20.sp
                            )
                        }
                    } else {
                        page.packs.forEachIndexed { index, pack ->
                            if(index != 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    thickness = 2.dp
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = pack.lastSegment().spaced(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            onClick(pack)
                                        }
                                        .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                                    fontSize = 20.sp
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryList(
    modifier: Modifier,
    categories: List<String>,
    onClick: (String) -> Unit,
) {
    var maps by remember { mutableStateOf<Map<String, MainPageItem>>(emptyMap()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        maps = MainPageStorage.getAllPages()
            .filterValues { item ->
                item.categories.any { it in categories }
            }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        maps.forEach { (path, page) ->
            DropdownList(
                context = context,
                page = page,
                onClick = onClick
            )
            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}