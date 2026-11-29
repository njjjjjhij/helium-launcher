@file:OptIn(ExperimentalFoundationApi::class)

package com.helium.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helium.launcher.data.AppEntry
import com.helium.launcher.data.LauncherSettings
import com.helium.launcher.ui.components.AppTile
import com.helium.launcher.ui.components.HeliumCircleButton
import com.helium.launcher.ui.components.HeliumSearchField
import com.helium.launcher.ui.components.SectionLabel
import com.helium.launcher.ui.theme.Helium
import kotlinx.coroutines.delay

@Composable
fun AppDrawerPage(
    apps: List<AppEntry>,
    settings: LauncherSettings,
    isActive: Boolean,
    onLaunch: (AppEntry) -> Unit,
    onAppMenu: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHome: () -> Unit,
    loadIcon: suspend (AppEntry) -> ImageBitmap?,
) {
    val palette = Helium.palette
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    LaunchedEffect(isActive) {
        if (isActive) {
            delay(220)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        } else {
            keyboard?.hide()
        }
    }

    val filtered = remember(apps, query) {
        if (query.isBlank()) {
            apps
        } else {
            apps.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
    }

    val groups = remember(filtered) {
        filtered
            .groupBy { it.label.firstOrNull()?.uppercaseChar() ?: '#' }
            .toSortedMap()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "All apps",
                    color = palette.text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp,
                )
                Text(
                    text = if (query.isBlank()) {
                        "${apps.size} apps · ${settings.sortMode.label} order"
                    } else {
                        "${filtered.size} matches"
                    },
                    color = palette.textDim,
                    fontSize = 11.5.sp,
                )
            }
            HeliumCircleButton(
                icon = Icons.Rounded.Settings,
                description = "Settings",
                onClick = onOpenSettings,
            )
            Spacer(Modifier.width(8.dp))
            HeliumCircleButton(
                icon = Icons.Rounded.Close,
                description = "Back to home",
                onClick = onOpenHome,
            )
        }

        Spacer(Modifier.height(14.dp))

        HeliumSearchField(
            query = query,
            onQueryChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            focusRequester = focusRequester,
        )

        Spacer(Modifier.height(8.dp))

        if (groups.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (apps.isEmpty()) "Reading your apps…" else "No apps match “$query”",
                        color = palette.textDim,
                        fontSize = 14.sp,
                    )
                    if (apps.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Try a different name, or clear the search.",
                            color = palette.textDim,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            return@Column
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 20.dp),
        ) {
            groups.forEach { (letter, groupApps) ->
                item(key = "letter-$letter") {
                    LetterHeader(letter.toString())
                }
                val tileIcon = if (settings.columns >= 5) 44.dp else 52.dp
                val tileLabel = if (settings.columns >= 5) 10 else 11
                items(
                    items = groupApps.chunked(settings.columns),
                    key = { row -> row.first().key },
                ) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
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
    }
}

@Composable
private fun LetterHeader(letter: String) {
    val palette = Helium.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 6.dp, start = 4.dp)
    ) {
        SectionLabel(letter)
    }
}
