package com.helium.launcher.ui

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Parcelable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.helium.launcher.data.AppEntry
import com.helium.launcher.data.BatteryState
import com.helium.launcher.ui.components.AppTile
import com.helium.launcher.ui.components.BatteryRing
import com.helium.launcher.ui.components.HeliumCard
import com.helium.launcher.ui.components.HeliumCircleButton
import com.helium.launcher.ui.components.PillButton
import com.helium.launcher.ui.components.SectionLabel
import com.helium.launcher.ui.theme.Helium
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private const val WIDGET_HOST_ID = 0x48656C69

private val BoardTimeFormat = DateTimeFormatter.ofPattern("h:mm")
private val BoardDateFormat = DateTimeFormatter.ofPattern("EEEE, MMMM d")

@Composable
fun WidgetBoardPage(
    autoApps: List<AppEntry>,
    battery: BatteryState,
    nextAlarm: String?,
    widgetIds: List<Int>,
    onAddWidget: (Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onOpenHome: () -> Unit,
    loadIcon: suspend (AppEntry) -> ImageBitmap?,
) {
    val palette = Helium.palette
    val context = androidx.compose.ui.platform.LocalContext.current
    val host = remember(context) { AppWidgetHost(context, WIDGET_HOST_ID) }

    DisposableEffect(host) {
        runCatching { host.startListening() }
        onDispose { runCatching { host.stopListening() } }
    }

    val addLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = result.data?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (result.resultCode == Activity.RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            onAddWidget(id)
        } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            runCatching { host.deleteAppWidgetId(id) }
        }
    }

    val launchPicker: () -> Unit = {
        val id = host.allocateAppWidgetId()
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            putParcelableArrayListExtra(AppWidgetManager.EXTRA_CUSTOM_INFO, ArrayList<Parcelable>())
            putParcelableArrayListExtra(AppWidgetManager.EXTRA_CUSTOM_EXTRAS, ArrayList<Parcelable>())
        }
        runCatching { addLauncher.launch(intent) }
            .onFailure { runCatching { host.deleteAppWidgetId(id) } }
    }

    val now by produceState(initialValue = LocalTime.now()) {
        while (true) {
            value = LocalTime.now()
            val millis = System.currentTimeMillis()
            delay(60_000L - (millis % 60_000L) + 40L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Widgets",
                    color = palette.text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp,
                )
                Text(
                    text = "Live cards, always up to date",
                    color = palette.textDim,
                    fontSize = 11.5.sp,
                )
            }
            Spacer(Modifier.weight(1f))
            HeliumCircleButton(
                icon = Icons.Rounded.Home,
                description = "Back to home",
                onClick = onOpenHome,
            )
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "clock") {
                HeliumCard(corner = 26.dp, contentPadding = 20.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = now.format(BoardTimeFormat),
                                color = palette.text,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-2).sp,
                                lineHeight = 50.sp,
                            )
                            Text(
                                text = LocalDate.now().format(BoardDateFormat),
                                color = palette.textDim,
                                fontSize = 12.sp,
                            )
                        }
                        BatteryRing(percent = battery.percent, charging = battery.charging, diameter = 62.dp)
                    }
                }
            }

            item(key = "live") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeliumCard(
                        modifier = Modifier.weight(1f),
                        corner = 20.dp,
                        contentPadding = 14.dp,
                    ) {
                        SectionLabel("NEXT ALARM")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = nextAlarm ?: "Nothing scheduled",
                            color = palette.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    HeliumCard(
                        modifier = Modifier.weight(1f),
                        corner = 20.dp,
                        contentPadding = 14.dp,
                    ) {
                        SectionLabel("BATTERY")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (battery.charging) {
                                "${battery.percent}% · charging"
                            } else {
                                "${battery.percent}% · on battery"
                            },
                            color = palette.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            if (autoApps.isNotEmpty()) {
                item(key = "quick") {
                    HeliumCard(corner = 22.dp, contentPadding = 16.dp) {
                        SectionLabel("QUICK LAUNCH")
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            autoApps.take(4).forEach { app ->
                                AppTile(
                                    entry = app,
                                    showLabel = true,
                                    iconSize = 46.dp,
                                    modifier = Modifier.weight(1f),
                                    loadIcon = loadIcon,
                                    onClick = { onLaunch(app) },
                                    onLongClick = {},
                                )
                            }
                        }
                    }
                }
            }

            item(key = "widgets-label") {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel("YOUR WIDGETS")
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${widgetIds.size} added",
                        color = palette.textDim,
                        fontSize = 10.sp,
                    )
                }
            }

            if (widgetIds.isEmpty()) {
                item(key = "empty") {
                    HeliumCard(corner = 22.dp, contentPadding = 18.dp) {
                        Text(
                            text = "No widgets yet",
                            color = palette.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Add a calendar, weather or music widget from any app on your phone. " +
                                "Helium keeps the built-in cards above fresh on its own.",
                            color = palette.textDim,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        PillButton(text = "Add widget", onClick = launchPicker)
                    }
                }
            } else {
                items(items = widgetIds, key = { "widget-$it" }) { id ->
                    HostedWidgetCard(
                        host = host,
                        widgetId = id,
                        onRemove = {
                            runCatching { host.deleteAppWidgetId(id) }
                            onRemoveWidget(id)
                        },
                    )
                }
                item(key = "add") {
                    PillButton(text = "Add another widget", onClick = launchPicker, filled = false)
                }
            }

            item(key = "hint") {
                Text(
                    text = "Widgets bind instantly while Helium is your home app. " +
                        "If nothing appears, set Helium as home first.",
                    color = palette.textDim,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(vertical = 14.dp),
                )
            }

            item(key = "swipehint") {
                Text(
                    text = "Swipe up for all apps",
                    color = palette.textDim,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(bottom = 20.dp),
                )
            }
        }
    }
}

@Composable
private fun HostedWidgetCard(
    host: AppWidgetHost,
    widgetId: Int,
    onRemove: () -> Unit,
) {
    val palette = Helium.palette
    val context = androidx.compose.ui.platform.LocalContext.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    val info = remember(widgetId) { manager.getAppWidgetInfo(widgetId) }

    if (info == null) {
        LaunchedEffect(widgetId) { onRemove() }
        return
    }

    val providerLabel = remember(info) {
        runCatching {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(info.provider.packageName, 0)).toString()
        }.getOrDefault("Widget")
    }
    val height = with(LocalDensity.current) {
        info.minHeight.coerceIn(90, 340).dp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = providerLabel,
                color = palette.textDim,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceHigh)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove widget",
                    tint = palette.textDim,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(14.dp)),
        ) {
            AndroidView(
                factory = { ctx: Context -> host.createView(ctx, widgetId, info) },
                modifier = Modifier.fillMaxSize(),
                update = { view -> view.setAppWidget(widgetId, info) },
            )
        }
    }
}
