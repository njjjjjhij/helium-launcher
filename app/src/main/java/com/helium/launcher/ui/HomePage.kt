@file:OptIn(ExperimentalFoundationApi::class)

package com.helium.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helium.launcher.data.AppEntry
import com.helium.launcher.data.BatteryState
import com.helium.launcher.data.LauncherSettings
import com.helium.launcher.ui.components.AppTile
import com.helium.launcher.ui.components.BatteryRing
import com.helium.launcher.ui.components.HeliumCard
import com.helium.launcher.ui.components.HeliumCircleButton
import com.helium.launcher.ui.theme.Helium
import com.helium.launcher.ui.theme.HeliumStyle
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val TimeFormat = DateTimeFormatter.ofPattern("h:mm")
private val MeridiemFormat = DateTimeFormatter.ofPattern("a")
private val DateFormat = DateTimeFormatter.ofPattern("EEEE, MMMM d")

@Composable
fun HomePage(
    apps: List<AppEntry>,
    dock: List<AppEntry>,
    settings: LauncherSettings,
    battery: BatteryState,
    nextAlarm: String?,
    appCount: Int,
    isDefaultHome: Boolean,
    onLaunch: (AppEntry) -> Unit,
    onAppMenu: (AppEntry) -> Unit,
    onHoldEmpty: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenWidgets: () -> Unit,
    onSetHome: () -> Unit,
    loadIcon: suspend (AppEntry) -> ImageBitmap?,
) {
    val palette = Helium.palette
    val now by produceState(initialValue = LocalTime.now()) {
        while (true) {
            value = LocalTime.now()
            val millis = System.currentTimeMillis()
            delay(60_000L - (millis % 60_000L) + 40L)
        }
    }
    val timeText = remember(now.hour, now.minute) { now.format(TimeFormat) }
    val meridiem = remember(now.hour) { now.format(MeridiemFormat) }
    val dateText = remember { LocalDate.now().format(DateFormat) }

    Box(Modifier.fillMaxSize()) {
        // Long-press target for the empty parts of the home screen.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onLongPress = { onHoldEmpty() })
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "HELIUM",
                    color = palette.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                )
                Spacer(Modifier.weight(1f))
                HeliumCircleButton(
                    icon = Icons.Rounded.AutoAwesome,
                    description = "Helium AI",
                    onClick = onOpenAi,
                    tint = palette.onAccent,
                    background = palette.accent,
                )
                Spacer(Modifier.width(8.dp))
                HeliumCircleButton(
                    icon = Icons.Rounded.Widgets,
                    description = "Widgets",
                    onClick = onOpenWidgets,
                )
                Spacer(Modifier.width(8.dp))
                HeliumCircleButton(
                    icon = Icons.Rounded.Settings,
                    description = "Settings",
                    onClick = onOpenSettings,
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = timeText,
                            color = palette.text,
                            fontSize = 62.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-3).sp,
                            lineHeight = 62.sp,
                        )
                        Text(
                            text = meridiem,
                            color = palette.textDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 10.dp, start = 5.dp),
                        )
                    }
                    Text(
                        text = dateText,
                        color = palette.textDim,
                        fontSize = 13.sp,
                        letterSpacing = 0.3.sp,
                    )
                }
                BatteryRing(percent = battery.percent, charging = battery.charging)
            }

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeliumCard(
                    modifier = Modifier.weight(1f),
                    corner = 18.dp,
                    contentPadding = 12.dp,
                ) {
                    Text(
                        "NEXT ALARM",
                        color = palette.textDim,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = nextAlarm ?: "None set",
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HeliumCard(
                    modifier = Modifier.weight(1f),
                    corner = 18.dp,
                    contentPadding = 12.dp,
                    onClick = onOpenDrawer,
                ) {
                    Text(
                        "APPS",
                        color = palette.textDim,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$appCount installed",
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                HeliumCard(
                    modifier = Modifier.weight(1f),
                    corner = 18.dp,
                    contentPadding = 12.dp,
                    onClick = onOpenSettings,
                ) {
                    Text(
                        "THEME",
                        color = palette.textDim,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = HeliumStyle.fromId(settings.themeId).title,
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            if (apps.isEmpty()) {
                Text(
                    text = "Reading your apps…",
                    color = palette.textDim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                val tileIcon = if (settings.columns >= 5) 44.dp else 52.dp
                val tileLabel = if (settings.columns >= 5) 10 else 11
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    apps.chunked(settings.columns).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            row.forEach { app ->
                                AppTile(
                                    entry = app,
                                    showLabel = settings.showLabels,
                                    iconSize = tileIcon,
                                    labelSize = tileLabel,
                                    modifier = Modifier.weight(1f),
                                    loadIcon = loadIcon,
                                    onClick = { onLaunch(app) },
                                    onLongClick = { onAppMenu(app) },
                                )
                            }
                            repeat(settings.columns - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (!isDefaultHome) {
                HomeRolePrompt(onSetHome = onSetHome, modifier = Modifier.padding(bottom = 10.dp))
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(50))
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenDrawer,
                        onLongClick = onOpenAi,
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = null,
                    tint = palette.textDim,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Swipe up for all apps",
                    color = palette.textDim,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "  ·  ",
                    color = palette.border,
                    fontSize = 10.5.sp,
                )
                Text(
                    text = "hold for Helium AI",
                    color = palette.accent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(palette.surfaceHigh)
                    .border(1.dp, palette.border, RoundedCornerShape(30.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dock.forEach { app ->
                    AppTile(
                        entry = app,
                        showLabel = false,
                        iconSize = 46.dp,
                        modifier = Modifier.width(54.dp),
                        loadIcon = loadIcon,
                        onClick = { onLaunch(app) },
                        onLongClick = { onAppMenu(app) },
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(palette.accent, palette.accent.copy(alpha = 0.7f))))
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenAi,
                            onLongClick = onOpenWidgets,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Helium AI",
                        tint = palette.onAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HomeRolePrompt(onSetHome: () -> Unit, modifier: Modifier = Modifier) {
    val palette = Helium.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceHigh)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSetHome,
                onLongClick = {},
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Make Helium your home app",
            color = palette.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "Set up →",
            color = palette.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
    }
}
