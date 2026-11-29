package com.helium.launcher.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helium.launcher.data.LauncherSettings
import com.helium.launcher.data.SortMode
import com.helium.launcher.ui.components.GradientDot
import com.helium.launcher.ui.components.HeliumCard
import com.helium.launcher.ui.components.HeliumCircleButton
import com.helium.launcher.ui.components.HeliumDivider
import com.helium.launcher.ui.components.PillButton
import com.helium.launcher.ui.components.SectionLabel
import com.helium.launcher.ui.theme.Helium
import com.helium.launcher.ui.theme.HeliumPalette
import com.helium.launcher.ui.theme.HeliumPalettes
import com.helium.launcher.ui.theme.WallpaperPresets

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    appCount: Int,
    isDefaultHome: Boolean,
    aiKeyConfigured: Boolean,
    builtInKey: Boolean,
    onClose: () -> Unit,
    onTheme: (String) -> Unit,
    onSort: (SortMode) -> Unit,
    onColumns: (Int) -> Unit,
    onHomeCount: (Int) -> Unit,
    onLabels: (Boolean) -> Unit,
    onWallpaperPreset: (String) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onClearWallpaper: () -> Unit,
    onSaveKey: (String) -> Unit,
    onModel: (String) -> Unit,
    onSetHome: () -> Unit,
    onReloadApps: () -> Unit,
    onResetLayout: () -> Unit,
    onUnhide: (String) -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenAiStudio: () -> Unit,
) {
    val palette = Helium.palette
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.first()),
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeliumCircleButton(
                    icon = Icons.Rounded.ArrowBack,
                    description = "Back",
                    onClick = onClose,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Settings",
                    color = palette.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Helium 1.0",
                    color = palette.textDim,
                    fontSize = 10.5.sp,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp),
            ) {
                Spacer(Modifier.height(6.dp))

                SectionLabel("APPEARANCE")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeliumPalettes.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { themePalette ->
                                ThemePreview(
                                    palette = themePalette,
                                    selected = themePalette.style.id == settings.themeId,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onTheme(themePalette.style.id) },
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionLabel("WALLPAPER")
                Spacer(Modifier.height(10.dp))
                HeliumCard(
                    modifier = Modifier.fillMaxWidth(),
                    corner = 22.dp,
                    contentPadding = 16.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WallpaperPresets.forEach { preset ->
                            val selected = settings.wallpaperPath == null &&
                                settings.wallpaperPreset == preset.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onWallpaperPreset(preset.id) }
                                    .padding(2.dp),
                            ) {
                                GradientDot(
                                    colors = preset.colors,
                                    selected = selected,
                                    size = 46.dp,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = preset.name,
                                    color = if (selected) palette.accent else palette.textDim,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(
                            text = "Choose a photo",
                            filled = false,
                            onClick = {
                                picker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                        )
                        if (settings.wallpaperPath != null) {
                            PillButton(
                                text = "Remove photo",
                                filled = false,
                                onClick = onClearWallpaper,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionLabel("HOME")
                Spacer(Modifier.height(10.dp))
                HeliumCard(
                    modifier = Modifier.fillMaxWidth(),
                    corner = 22.dp,
                    contentPadding = 16.dp,
                ) {
                    Text(
                        text = "Sort apps",
                        color = palette.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SortMode.entries.forEach { mode ->
                            PillButton(
                                text = mode.label,
                                onClick = { onSort(mode) },
                                filled = settings.sortMode == mode,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Smart puts what you open most first, then fills in the rest.",
                        color = palette.textDim,
                        fontSize = 10.sp,
                    )

                    Spacer(Modifier.height(14.dp))
                    HeliumDivider()
                    Spacer(Modifier.height(14.dp))

                    StepperRow(
                        title = "Grid columns",
                        value = "${settings.columns}",
                        onMinus = { onColumns(settings.columns - 1) },
                        onPlus = { onColumns(settings.columns + 1) },
                    )
                    Spacer(Modifier.height(10.dp))
                    StepperRow(
                        title = "Apps on home",
                        value = "${settings.homeCount}",
                        onMinus = { onHomeCount(settings.homeCount - 1) },
                        onPlus = { onHomeCount(settings.homeCount + 1) },
                    )
                    Spacer(Modifier.height(10.dp))
                    ToggleRow(
                        title = "Show app names",
                        checked = settings.showLabels,
                        onChange = onLabels,
                    )
                    Spacer(Modifier.height(10.dp))
                    PillButton(
                        text = "Reset layout",
                        filled = false,
                        onClick = onResetLayout,
                    )
                }

                Spacer(Modifier.height(18.dp))
                SectionLabel("HELIUM AI")
                Spacer(Modifier.height(10.dp))
                HeliumCard(
                    modifier = Modifier.fillMaxWidth(),
                    corner = 22.dp,
                    contentPadding = 16.dp,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (aiKeyConfigured) palette.accent else palette.textDim
                                )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                builtInKey -> "Connected with this build's key"
                                aiKeyConfigured -> "Key saved on this phone"
                                else -> "No key yet"
                            },
                            color = palette.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    ApiKeyField(
                        hasKey = aiKeyConfigured,
                        onSave = { draft -> onSaveKey(draft) },
                    )

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Get a free key",
                        color = palette.accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenAiStudio)
                            .padding(vertical = 4.dp),
                    )

                    Spacer(Modifier.height(14.dp))
                    HeliumDivider()
                    Spacer(Modifier.height(14.dp))

                    var modelDraft by remember(settings.aiModel) { mutableStateOf(settings.aiModel) }
                    Text(
                        text = "Model",
                        color = palette.textDim,
                        fontSize = 10.5.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsTextField(
                            value = modelDraft,
                            onValueChange = { modelDraft = it },
                            placeholder = "gemini-3.5-flash-lite",
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        PillButton(
                            text = "Apply",
                            enabled = modelDraft.isNotBlank() && modelDraft != settings.aiModel,
                            onClick = { onModel(modelDraft) },
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Your key is stored on this phone only. If you build the APK " +
                            "yourself, you can also inject it with the GEMINI_API_KEY secret.",
                        color = palette.textDim,
                        fontSize = 10.sp,
                        lineHeight = 15.sp,
                    )
                }

                Spacer(Modifier.height(18.dp))
                SectionLabel("SYSTEM")
                Spacer(Modifier.height(10.dp))
                HeliumCard(
                    modifier = Modifier.fillMaxWidth(),
                    corner = 22.dp,
                    contentPadding = 16.dp,
                ) {
                    StatusRow(
                        title = "Home app",
                        subtitle = if (isDefaultHome) {
                            "Helium is your home app"
                        } else {
                            "Helium is not your home app yet"
                        },
                        active = isDefaultHome,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(
                            text = if (isDefaultHome) "Change home app" else "Set as home app",
                            onClick = onSetHome,
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    HeliumDivider()
                    Spacer(Modifier.height(14.dp))

                    StatusRow(
                        title = "Installed apps",
                        subtitle = "$appCount apps visible to Helium",
                        active = appCount > 0,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(text = "Reload apps", filled = false, onClick = onReloadApps)
                        PillButton(text = "App info", filled = false, onClick = onOpenAppInfo)
                    }
                }

                if (settings.hidden.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    SectionLabel("HIDDEN FROM HOME")
                    Spacer(Modifier.height(10.dp))
                    HeliumCard(
                        modifier = Modifier.fillMaxWidth(),
                        corner = 22.dp,
                        contentPadding = 16.dp,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            settings.hidden.forEach { key ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = key.substringBefore('/'),
                                        color = palette.text,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Show",
                                        color = palette.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onUnhide(key) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionLabel("ABOUT")
                Spacer(Modifier.height(10.dp))
                HeliumCard(
                    modifier = Modifier.fillMaxWidth(),
                    corner = 22.dp,
                    contentPadding = 16.dp,
                ) {
                    Text(
                        text = "Helium Launcher",
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Version 1.0.0 · built in Kotlin with Jetpack Compose. " +
                            "Helium AI is powered by Gemini.",
                        color = palette.textDim,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    )
                }

                Spacer(Modifier.height(34.dp))
            }
        }
    }
}

@Composable
private fun ThemePreview(
    palette: HeliumPalette,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(palette.background))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.accent else palette.border,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = palette.style.title,
                color = palette.text,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(palette.surfaceHigh)
                        .border(1.dp, palette.border, RoundedCornerShape(7.dp))
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = palette.style.tagline,
            color = palette.textDim,
            fontSize = 8.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StepperRow(
    title: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    val palette = Helium.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = palette.text,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f),
        )
        StepButton(icon = Icons.Rounded.Remove, description = "Decrease", onClick = onMinus)
        Text(
            text = value,
            color = palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(34.dp),
        )
        StepButton(icon = Icons.Rounded.Add, description = "Increase", onClick = onPlus)
    }
}

@Composable
private fun StepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = Helium.palette
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(palette.surfaceHigh)
            .border(1.dp, palette.border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.text,
            modifier = Modifier.size(15.dp),
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val palette = Helium.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = palette.text,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                checkedBorderColor = palette.accent,
                uncheckedThumbColor = palette.textDim,
                uncheckedTrackColor = palette.surfaceHigh,
                uncheckedBorderColor = palette.border,
            ),
        )
    }
}

@Composable
private fun StatusRow(
    title: String,
    subtitle: String,
    active: Boolean,
) {
    val palette = Helium.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) palette.accent else palette.textDim)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                color = palette.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                color = palette.textDim,
                fontSize = 10.5.sp,
            )
        }
    }
}

@Composable
private fun ApiKeyField(
    hasKey: Boolean,
    onSave: (String) -> Unit,
) {
    val palette = Helium.palette
    var draft by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        SettingsTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = if (hasKey) "Saved — paste a new key to replace" else "Paste your Gemini API key",
            password = true,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        PillButton(
            text = "Save",
            enabled = draft.isNotBlank(),
            onClick = {
                onSave(draft)
                draft = ""
            },
        )
    }
}

@Composable
private fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    password: Boolean = false,
) {
    val palette = Helium.palette
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceHigh)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = palette.text, fontSize = 12.5.sp),
            cursorBrush = SolidColor(palette.accent),
            visualTransformation = if (password) {
                PasswordVisualTransformation()
            } else {
                androidx.compose.ui.text.input.VisualTransformation.None
            },
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = palette.textDim,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
            },
        )
    }
}
