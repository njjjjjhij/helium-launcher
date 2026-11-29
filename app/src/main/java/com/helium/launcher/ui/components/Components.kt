@file:OptIn(ExperimentalFoundationApi::class)

package com.helium.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helium.launcher.data.AppEntry
import com.helium.launcher.ui.theme.Helium
import com.helium.launcher.ui.theme.WallpaperPresets

@Composable
fun HeliumCard(
    modifier: Modifier = Modifier,
    corner: Dp = 26.dp,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = Helium.palette
    val shape = RoundedCornerShape(corner)
    val interaction = remember { MutableInteractionSource() }

    val base = modifier
        .clip(shape)
        .background(Brush.verticalGradient(listOf(palette.surfaceHigh, palette.surface)))
        .border(1.dp, palette.border, shape)
        .let { m ->
            when {
                onLongClick != null -> m.combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = { onClick?.invoke() },
                    onLongClick = onLongClick,
                )
                onClick != null -> m.clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                )
                else -> m
            }
        }

    Column(modifier = base.padding(contentPadding), content = content)
}

@Composable
fun HeliumCircleButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    size: Dp = 42.dp,
    tint: Color = Helium.palette.text,
    background: Color = Helium.palette.surfaceHigh,
) {
    val palette = Helium.palette
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .border(1.dp, palette.border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

@Composable
fun AppTile(
    entry: AppEntry,
    showLabel: Boolean,
    iconSize: Dp = 54.dp,
    labelSize: Int = 11,
    loadIcon: suspend (AppEntry) -> ImageBitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = Helium.palette
    val interaction = remember { MutableInteractionSource() }
    val icon by produceState<ImageBitmap?>(initialValue = null, entry.key) {
        value = loadIcon(entry)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) {
            if (icon != null) {
                Image(
                    bitmap = icon!!,
                    contentDescription = entry.label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(iconSize * 0.3f))
                        .background(palette.surfaceHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = entry.label.take(1).uppercase(),
                        color = palette.text,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                    )
                }
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.label,
                color = palette.text,
                fontSize = labelSize.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun HeliumSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onDone: () -> Unit = {},
) {
    val palette = Helium.palette
    val keyboard = LocalSoftwareKeyboardController.current
    val shape = RoundedCornerShape(22.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceHigh)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = palette.textDim,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .then(
                    if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
                ),
            singleLine = true,
            textStyle = TextStyle(
                color = palette.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
            cursorBrush = SolidColor(palette.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                keyboard?.hide()
                onDone()
            }),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("Search apps", color = palette.textDim, fontSize = 16.sp)
                    }
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search",
                tint = palette.textDim,
                modifier = Modifier
                    .size(20.dp)
                    .clickable {
                        onQueryChange("")
                        keyboard?.hide()
                    },
            )
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = Helium.palette
    Text(
        text = text.uppercase(),
        color = palette.textDim,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.6.sp,
        modifier = modifier,
    )
}

@Composable
fun HeliumWallpaper(
    presetId: String,
    custom: ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    val palette = Helium.palette
    Box(modifier = modifier) {
        if (custom != null) {
            Image(
                bitmap = custom,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            val scrim = if (palette.light) Color.White else Color.Black
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                scrim.copy(alpha = if (palette.light) 0.30f else 0.18f),
                                scrim.copy(alpha = if (palette.light) 0.55f else 0.42f),
                            )
                        )
                    )
            )
        } else {
            val preset = WallpaperPresets.firstOrNull { it.id == presetId } ?: WallpaperPresets.first()
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(preset.colors))
            )
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val wide = size.minDimension * 0.8f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.glowA, Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.12f),
                        radius = wide,
                    ),
                    radius = wide,
                    center = Offset(size.width * 0.18f, size.height * 0.12f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.glowB, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.62f),
                        radius = wide,
                    ),
                    radius = wide,
                    center = Offset(size.width * 0.88f, size.height * 0.62f),
                )
            }
        }
    }
}

@Composable
fun BatteryRing(
    percent: Int,
    charging: Boolean,
    modifier: Modifier = Modifier,
    diameter: Dp = 58.dp,
) {
    val palette = Helium.palette
    Box(modifier = modifier.size(diameter), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val inset = stroke / 2f
            drawArc(
                color = palette.border,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(
                    size.width - stroke,
                    size.height - stroke,
                ),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
            drawArc(
                color = palette.accent,
                startAngle = -90f,
                sweepAngle = 360f * (percent / 100f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(
                    size.width - stroke,
                    size.height - stroke,
                ),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent",
                color = palette.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (charging) {
                Text(
                    text = "CHG",
                    color = palette.accent,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                )
            }
        }
    }
}

@Composable
fun GradientDot(
    colors: List<Color>,
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
) {
    val palette = Helium.palette
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(colors))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.accent else palette.border,
                shape = CircleShape,
            )
    )
}

@Composable
fun DotStatus(active: Boolean, modifier: Modifier = Modifier) {
    val palette = Helium.palette
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(if (active) Color(0xFF4ADE80) else palette.textDim)
    )
}

@Composable
fun RowSpacer(width: Dp) = Spacer(Modifier.width(width))

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
) {
    val palette = Helium.palette
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (filled) {
                    if (enabled) palette.accent else palette.surfaceHigh
                } else {
                    palette.surfaceHigh
                }
            )
            .border(1.dp, if (filled) Color.Transparent else palette.border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (filled) palette.onAccent else palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun HeliumDivider(modifier: Modifier = Modifier) {
    val palette = Helium.palette
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(palette.border)
    )
}

@Composable
fun FadeRow(content: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { content() }
}
