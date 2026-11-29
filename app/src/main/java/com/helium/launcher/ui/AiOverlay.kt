@file:OptIn(ExperimentalFoundationApi::class)

package com.helium.launcher.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helium.launcher.data.AiMessage
import com.helium.launcher.ui.components.HeliumCircleButton
import com.helium.launcher.ui.components.PillButton
import com.helium.launcher.ui.theme.Helium

private val Suggestions = listOf(
    "What can you do?",
    "Open my camera",
    "Plan my evening",
    "Switch theme to Neon",
)

@Composable
fun AiOverlay(
    messages: List<AiMessage>,
    thinking: Boolean,
    keyConfigured: Boolean,
    onSend: (String) -> Unit,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onClear: () -> Unit,
) {
    val palette = Helium.palette
    val listState = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current
    var input by rememberSaveable { mutableStateOf("") }

    val itemCount = messages.size + if (thinking) 1 else 0
    LaunchedEffect(itemCount) {
        if (itemCount > 0) {
            runCatching { listState.animateScrollToItem(itemCount - 1) }
        }
    }

    val send: () -> Unit = {
        val text = input.trim()
        if (text.isNotEmpty()) {
            onSend(text)
            input = ""
            keyboard?.hide()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(palette.background.last())
                .background(Brush.verticalGradient(listOf(palette.surfaceHigh, Color.Transparent)))
                .border(
                    width = 1.dp,
                    color = palette.border,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                )
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.border)
                    .align(Alignment.CenterHorizontally)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(palette.accent, palette.accent.copy(alpha = 0.55f))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Helium AI",
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Powered by Gemini",
                        color = palette.textDim,
                        fontSize = 10.sp,
                    )
                }
                Text(
                    text = "Clear",
                    color = palette.textDim,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onClear)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
                Spacer(Modifier.width(4.dp))
                HeliumCircleButton(
                    icon = Icons.Rounded.Close,
                    description = "Close Helium AI",
                    onClick = onClose,
                    size = 36.dp,
                )
            }

            if (!keyConfigured) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surfaceHigh)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        text = "Add your Gemini key to switch me on",
                        color = palette.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "It takes one minute and the key stays on this phone.",
                        color = palette.textDim,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(text = "Open settings", onClick = onOpenSettings)
                        PillButton(
                            text = "Get a key",
                            onClick = onOpenAiStudio,
                            filled = false,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 18.dp,
                    vertical = 8.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items = messages) { message ->
                    MessageBubble(message)
                }
                if (thinking) {
                    item(key = "thinking") {
                        ThinkingBubble()
                    }
                }
            }

            if (messages.size <= 1 && !thinking) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Suggestions.forEach { suggestion ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(palette.surfaceHigh)
                                .border(1.dp, palette.border, RoundedCornerShape(50))
                                .clickable { onSend(suggestion) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = suggestion,
                                color = palette.text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.surfaceHigh)
                        .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(max = 120.dp),
                        textStyle = TextStyle(
                            color = palette.text,
                            fontSize = 14.5.sp,
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        decorationBox = { inner ->
                            Box {
                                if (input.isEmpty()) {
                                    Text(
                                        text = "Ask Helium AI anything…",
                                        color = palette.textDim,
                                        fontSize = 14.5.sp,
                                    )
                                }
                                inner()
                            }
                        },
                    )
                    if (input.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = "Send",
                            tint = palette.accent,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable(onClick = send),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                HeliumCircleButton(
                    icon = Icons.Rounded.AutoAwesome,
                    description = "Send to Helium AI",
                    onClick = send,
                    tint = palette.onAccent,
                    background = palette.accent,
                    size = 46.dp,
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(message: AiMessage) {
    val palette = Helium.palette
    val errorColor = Color(0xFFFF7B72)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomEnd = if (message.fromUser) 6.dp else 18.dp,
                        bottomStart = if (message.fromUser) 18.dp else 6.dp,
                    )
                )
                .background(if (message.fromUser) palette.accent else palette.surfaceHigh)
                .border(
                    width = 1.dp,
                    color = if (message.fromUser) Color.Transparent else palette.border,
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
        ) {
            Text(
                text = message.text,
                color = when {
                    message.fromUser -> palette.onAccent
                    message.error -> errorColor
                    else -> palette.text
                },
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
private fun ThinkingBubble() {
    val palette = Helium.palette
    val transition = rememberInfiniteTransition(label = "thinking")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "thinking-alpha",
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceHigh)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier
                .size(14.dp)
                .alpha(alpha),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Thinking…",
            color = palette.textDim,
            fontSize = 12.5.sp,
            modifier = Modifier.alpha(alpha),
        )
    }
}
