package fr.mrantoine.franji.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min








@Composable
fun SpeechBubble(
    modifier: Modifier = Modifier,
    tailWidth: Dp = 18.dp,
    borderWidth: Dp = 2.dp,

    content: @Composable () -> Unit
) {
    class SpeechBubbleShape(
        private val tailWidth: Dp = 18.dp,
        private val tailHeight: Dp = 26.dp,
        private val cornerRadius: Dp = 40.dp,
        private val tailPosition: Float = 0.58f
    ) : Shape {

        override fun createOutline(
            size: Size,
            layoutDirection: LayoutDirection,
            density: Density
        ): Outline {
            val tw = with(density) { tailWidth.toPx() }
            val th = with(density) { tailHeight.toPx() }
            val r = min(with(density) { cornerRadius.toPx() }, size.height / 2f)

            val body = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = tw,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        cornerRadius = CornerRadius(r)
                    )
                )
            }

            val tipY = size.height * tailPosition
            val baseX = tw + r * 0.3f

            val tail = Path().apply {
                moveTo(baseX, tipY - th / 2f)
                quadraticTo(tw * 0.5f, tipY - th * 0.35f, 0f, tipY)
                quadraticTo(tw * 0.6f, tipY + th * 0.1f, baseX, tipY + th / 2f)
                close()
            }

            return Outline.Generic(Path.combine(PathOperation.Union, body, tail))
        }
    }

    val shape = SpeechBubbleShape(tailWidth = tailWidth)
    val contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background, shape)
            .border(borderWidth, MaterialTheme.colorScheme.onBackground, shape)
            .padding(
                start = tailWidth + contentPadding.calculateLeftPadding(LayoutDirection.Ltr),
                end = contentPadding.calculateRightPadding(LayoutDirection.Ltr),
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun FlowerDivider(
    modifier: Modifier = Modifier,
    text: String? = null,
    flowerSize: Dp = 16.dp,
    lineThickness: Dp = 2.dp,
    color: Color = MaterialTheme.colorScheme.secondary,
    textColor: Color = MaterialTheme.colorScheme.onBackground,
    spacing: Dp = 8.dp,
    imagePath: String = "quizz/world1/icon.png"
) {
    val context = LocalContext.current

    val flowerBitmap = remember {
        context.assets.open(imagePath).use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }

    @Composable
    fun Flower() {
        Image(
            bitmap = flowerBitmap,
            contentDescription = if (text == null) "Flower divider" else null,
            modifier = Modifier.size(flowerSize),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(color)
        )
    }

    @Composable
    fun Line(modifier: Modifier) {
        Box(
            modifier = modifier
                .height(lineThickness)
                .background(color, CircleShape)
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Line(Modifier.weight(1f))

        Flower()

        if (text != null) {
            Text(
                text = text,
                color = textColor,
                maxLines = 1,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Flower()
        }

        Line(Modifier.weight(1f))
    }
}



@Composable
fun TextDivider(
    text: String,
    modifier: Modifier = Modifier,
    lineThickness: Dp = 2.dp,
    color: Color = MaterialTheme.colorScheme.surfaceBright,
    textColor: Color = MaterialTheme.colorScheme.surfaceBright,
    spacing: Dp = 8.dp,
) {
    val context = LocalContext.current

    @Composable
    fun Line(modifier: Modifier) {
        Box(
            modifier = modifier
                .height(lineThickness)
                .background(color, CircleShape)
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Line(Modifier.weight(1f))

            Text(
                text = text,
                color = textColor,
                maxLines = 1,
                fontSize = 14.sp
            )

        Line(Modifier.weight(1f))
    }
}



@Composable
fun CustomSwitch(
    checked: Boolean,
    height: Dp = 18.dp
) {
    Switch(
        checked = checked,
        onCheckedChange = null,
        modifier = Modifier.height(height),
        colors = SwitchColors(
            checkedThumbColor = MaterialTheme.colorScheme.background,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedBorderColor = MaterialTheme.colorScheme.primary,
            checkedIconColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.surfaceBright,
            uncheckedTrackColor = MaterialTheme.colorScheme.surface,
            uncheckedBorderColor = MaterialTheme.colorScheme.surfaceBright,
            uncheckedIconColor = MaterialTheme.colorScheme.surfaceBright,
            disabledCheckedThumbColor = MaterialTheme.colorScheme.background,
            disabledCheckedTrackColor = MaterialTheme.colorScheme.primary,
            disabledCheckedBorderColor = MaterialTheme.colorScheme.primary,
            disabledCheckedIconColor =  MaterialTheme.colorScheme.primary,
            disabledUncheckedThumbColor = MaterialTheme.colorScheme.surfaceBright,
            disabledUncheckedTrackColor = MaterialTheme.colorScheme.surface,
            disabledUncheckedBorderColor = MaterialTheme.colorScheme.surfaceBright,
            disabledUncheckedIconColor = MaterialTheme.colorScheme.surfaceBright
        )
    )
}


@Composable
fun ChoiceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    fontSize: TextUnit = 22.sp
) {
    val shape = RoundedCornerShape(100.dp)
    val bgColor = MaterialTheme.colorScheme.surface
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(2.dp)
            .background(bgColor, shape)
            .clip(shape)
            .clickable(
                enabled = !disabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(PaddingValues(horizontal = 16.dp, vertical = 2.dp)),
        contentAlignment = Alignment.Center
    ) {
        HighlightedText(
            text = text,
            color = if (disabled) MaterialTheme.colorScheme.surfaceBright.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onBackground,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            lineHeight = fontSize * 1.4f
        )
    }
}


@Composable
fun ThemeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondary: Boolean = false,
    fontSize: TextUnit = 24.sp,
    enabled: Boolean = true,
    loading: Boolean = false,
    fontWeight: FontWeight = FontWeight.SemiBold,
    padding: Dp = 12.dp
) {
    val shape = RoundedCornerShape(100.dp)
    val clickable = enabled && !loading

    val bgColor = if (!enabled) MaterialTheme.colorScheme.surface else if (secondary) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary
    val textColor = if (!enabled) MaterialTheme.colorScheme.surfaceBright else if (secondary) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(2.dp)
            .background(bgColor, shape)
            .clip(shape)
            .clickable(
                enabled = clickable,
                role = Role.Button,
                onClick = onClick
            )
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        HighlightedText(
            text = text,
            fontWeight = fontWeight,
            color = textColor,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            lineHeight = fontSize * 1.4f,
            modifier = Modifier.alpha(if (loading) 0f else 1f)
        )

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(with(LocalDensity.current) { fontSize.toDp() }),
                color = textColor,
                strokeWidth = 3.dp
            )
        }
    }
}



@Composable
fun ChoiceGridButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    fontSize: TextUnit = 64.sp,
) {
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surface)
            .clip(shape)
            .clickable(
                enabled = !disabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (disabled) MaterialTheme.colorScheme.surfaceBright else MaterialTheme.colorScheme.onBackground,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}


@Composable
fun PickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = false,
    fontSize: TextUnit = 18.sp,
    color: Color = MaterialTheme.colorScheme.background,
    secondColor: Color = MaterialTheme.colorScheme.secondary
) {
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.onBackground, shape)
            .padding(3.dp)
            .background(if (enabled) secondColor else color, shape)
            .clip(shape)
            .clickable(
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}


@Composable
fun DisplayTextBox(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
) {
    val shape = RoundedCornerShape(100.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, MaterialTheme.colorScheme.surface, shape)
            .padding(2.dp)
            .background(MaterialTheme.colorScheme.background, shape)
            .clip(shape)
            .padding(PaddingValues(horizontal = 16.dp, vertical = 16.dp)),
        contentAlignment = Alignment.Center
    ) {
        HighlightedText(
            text = text,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            lineHeight = fontSize * 1.4f
        )
    }
}


@Composable
fun InfoBox(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    textColor: Color = MaterialTheme.colorScheme.onBackground,
    fontSize: TextUnit = 16.sp,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, MaterialTheme.colorScheme.surface, shape)
            .clip(shape)
            .background(backgroundColor)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        HighlightedText(
            text = text,
            color = textColor,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            lineHeight = fontSize * 1.4f
        )
    }
}
