package com.helium.launcher

import android.app.AlarmManager
import android.app.Application
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.BatteryManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.helium.launcher.data.AiMessage
import com.helium.launcher.data.AppEntry
import com.helium.launcher.data.AppRepository
import com.helium.launcher.data.BatteryState
import com.helium.launcher.data.ChatTurn
import com.helium.launcher.data.GeminiClient
import com.helium.launcher.data.LauncherSettings
import com.helium.launcher.data.Prefs
import com.helium.launcher.data.SortMode
import com.helium.launcher.util.HeliumSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LauncherViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = Prefs(app)
    private val repository = AppRepository(app, prefs)
    private val gemini = GeminiClient()

    val settings: StateFlow<LauncherSettings> = prefs.settings
    val widgetIds: StateFlow<List<Int>> = prefs.widgetIds

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _battery = MutableStateFlow(BatteryState())
    val battery: StateFlow<BatteryState> = _battery.asStateFlow()

    private val _nextAlarm = MutableStateFlow<String?>(null)
    val nextAlarm: StateFlow<String?> = _nextAlarm.asStateFlow()

    private val _wallpaper = MutableStateFlow<ImageBitmap?>(null)
    val wallpaper: StateFlow<ImageBitmap?> = _wallpaper.asStateFlow()

    private val _messages = MutableStateFlow(listOf(AiMessage.assistant(GREETING)))
    val messages: StateFlow<List<AiMessage>> = _messages.asStateFlow()

    private val _thinking = MutableStateFlow(false)
    val thinking: StateFlow<Boolean> = _thinking.asStateFlow()

    private val _apiKey = MutableStateFlow(prefs.apiKey)
    val typedApiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _resumeTick = MutableStateFlow(0)
    val resumeTick: StateFlow<Int> = _resumeTick.asStateFlow()

    private val _homeRequests = MutableStateFlow(0)
    val homeRequests: StateFlow<Int> = _homeRequests.asStateFlow()

    private var lastLoadAt = 0L
    private var batteryRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let { applyBattery(it) }
        }
    }

    init {
        refreshBattery()
        refreshAlarm()
        loadWallpaper()
        refreshApps(force = true)
        registerBatteryReceiver()
    }

    // ---------------------------------------------------------------- lifecycle

    fun onResume() {
        refreshBattery()
        refreshAlarm()
        refreshApps()
        _resumeTick.value = _resumeTick.value + 1
    }

    /** Pressing the system Home button while Helium is open returns to the home page. */
    fun requestHome() {
        _homeRequests.value = _homeRequests.value + 1
    }

    override fun onCleared() {
        if (batteryRegistered) {
            runCatching { getApplication<Application>().unregisterReceiver(batteryReceiver) }
        }
        super.onCleared()
    }

    // ------------------------------------------------------------------- system

    private fun registerBatteryReceiver() {
        val context = getApplication<Application>()
        runCatching {
            ContextCompat.registerReceiver(
                context,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            batteryRegistered = true
        }
    }

    fun refreshBattery() {
        val context = getApplication<Application>()
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull() ?: return
        applyBattery(intent)
    }

    private fun applyBattery(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        if (level >= 0 && scale > 0) {
            _battery.value = BatteryState(
                percent = (level * 100 / scale).coerceIn(0, 100),
                charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL,
            )
        }
    }

    fun refreshAlarm() {
        val alarmManager = getApplication<Application>()
            .getSystemService(AlarmManager::class.java)
        val next = runCatching { alarmManager?.nextAlarmClock }.getOrNull()
        _nextAlarm.value = next?.let {
            runCatching {
                SimpleDateFormat("EEE h:mm a", Locale.getDefault()).format(Date(it.triggerTime))
            }.getOrNull()
        }
    }

    // --------------------------------------------------------------------- apps

    fun refreshApps(force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!force && now - lastLoadAt < 4_000L) return
        lastLoadAt = now
        viewModelScope.launch {
            val loaded = repository.loadApps()
            _apps.value = repository.sort(loaded, settings.value.sortMode)
            _loading.value = false
        }
    }

    fun resortApps() {
        _apps.value = repository.sort(_apps.value, settings.value.sortMode)
    }

    fun homeApps(settings: LauncherSettings): List<AppEntry> =
        repository.homeApps(_apps.value, settings)

    fun dockApps(): List<AppEntry> = repository.dockApps(_apps.value)

    suspend fun iconFor(entry: AppEntry): ImageBitmap? = repository.loadIcon(entry)

    fun launchApp(entry: AppEntry) {
        val context = getApplication<Application>()
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(entry.packageName, entry.className)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        runCatching { context.startActivity(intent) }
        prefs.recordLaunch(entry.packageName)
    }

    fun openAppInfo(entry: AppEntry) =
        HeliumSystem.openAppInfo(getApplication(), entry.packageName)

    fun uninstall(entry: AppEntry) =
        HeliumSystem.uninstall(getApplication(), entry.packageName)

    // ----------------------------------------------------------------- settings

    fun setTheme(id: String) {
        prefs.setTheme(id)
        // Keep the built-in wallpaper readable: light themes get Daylight, dark themes leave it.
        val isLight = com.helium.launcher.ui.theme.paletteFor(id).light
        if (prefs.settings.value.wallpaperPath == null) {
            val preset = prefs.settings.value.wallpaperPreset
            when {
                isLight && preset != "daylight" -> prefs.setWallpaperPreset("daylight")
                !isLight && preset == "daylight" -> prefs.setWallpaperPreset("aurora")
            }
            _wallpaper.value = null
        }
    }

    fun setColumns(count: Int) = prefs.setColumns(count)
    fun setHomeCount(count: Int) = prefs.setHomeCount(count)
    fun setShowLabels(show: Boolean) = prefs.setShowLabels(show)
    fun setWallpaperPreset(id: String) {
        prefs.setWallpaperPreset(id)
        _wallpaper.value = null
    }

    fun setSortMode(mode: SortMode) {
        prefs.setSortMode(mode)
        resortApps()
    }

    fun togglePinned(entry: AppEntry) = prefs.togglePinned(entry.key)
    fun hideApp(entry: AppEntry) = prefs.hide(entry.key)
    fun unhideApp(key: String) = prefs.unhide(key)
    fun resetLayout() = prefs.resetLayout()
    fun completeOnboarding() = prefs.setOnboarded()
    fun setAiModel(model: String) = prefs.setAiModel(model)

    fun saveApiKey(value: String) {
        prefs.apiKey = value
        _apiKey.value = value.trim()
    }

    fun effectiveApiKey(): String =
        _apiKey.value.trim().ifBlank { BuildConfig.GEMINI_API_KEY.trim() }

    fun hasApiKey(): Boolean = effectiveApiKey().isNotBlank()

    fun addWidget(id: Int) = prefs.addWidgetId(id)
    fun removeWidget(id: Int) = prefs.removeWidgetId(id)

    // ---------------------------------------------------------------- wallpaper

    private fun loadWallpaper() {
        val path = prefs.settings.value.wallpaperPath
        if (path.isNullOrBlank()) {
            _wallpaper.value = null
            return
        }
        viewModelScope.launch {
            _wallpaper.value = withContext(Dispatchers.IO) { decodeWallpaper(File(path)) }
        }
    }

    private fun decodeWallpaper(file: File): ImageBitmap? = runCatching {
        if (!file.exists()) return@runCatching null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)

        val metrics = getApplication<Application>().resources.displayMetrics
        var sample = 1
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            while (
                bounds.outWidth / (sample * 2) >= metrics.widthPixels &&
                bounds.outHeight / (sample * 2) >= metrics.heightPixels
            ) {
                sample *= 2
            }
        }
        val bitmap = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample },
        )
        bitmap?.asImageBitmap()
    }.getOrNull()

    fun setWallpaperFromUri(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(getApplication<Application>().filesDir, "wallpapers")
                        .apply { mkdirs() }
                    val destination = File(dir, "wallpaper_${System.currentTimeMillis()}.jpg")
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        destination.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Could not read that image")
                    dir.listFiles()?.forEach { if (it != destination) it.delete() }
                    destination.absolutePath
                }.getOrNull()
            }
            if (path != null) {
                prefs.setWallpaperPath(path)
                _wallpaper.value = withContext(Dispatchers.IO) { decodeWallpaper(File(path)) }
            }
        }
    }

    fun clearCustomWallpaper() {
        prefs.setWallpaperPath(null)
        _wallpaper.value = null
    }

    // ----------------------------------------------------------------- Helium AI

    fun askHelium(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _thinking.value) return

        _messages.value = _messages.value + AiMessage.user(clean)

        localAction(clean)?.let { reply ->
            _messages.value = _messages.value + AiMessage.assistant(reply)
            return
        }

        val key = effectiveApiKey()
        if (key.isBlank()) {
            _messages.value = _messages.value + AiMessage.assistant(
                "I need a Gemini API key before I can think. Add one in Settings → Helium AI, " +
                    "or set the GEMINI_API_KEY secret when you build the APK.",
                error = true,
            )
            return
        }

        val history = _messages.value
            .dropLast(1)
            .filterNot { it.error }
            .map { ChatTurn(if (it.fromUser) "user" else "model", it.text) }

        _thinking.value = true
        viewModelScope.launch {
            val result = gemini.generate(
                apiKey = key,
                model = settings.value.aiModel,
                system = systemPrompt(),
                history = history,
                prompt = clean,
            )
            _thinking.value = false
            result
                .onSuccess { _messages.value = _messages.value + AiMessage.assistant(it) }
                .onFailure {
                    _messages.value = _messages.value + AiMessage.assistant(
                        it.message ?: "Helium AI hit an unexpected error.",
                        error = true,
                    )
                }
        }
    }

    fun clearChat() {
        _messages.value = listOf(AiMessage.assistant(GREETING))
    }

    /** Small set of instant actions so common requests never wait on the network. */
    private fun localAction(input: String): String? {
        val lower = input.lowercase(Locale.getDefault())
        for (prefix in listOf("open ", "launch ", "start ", "run ")) {
            if (lower.startsWith(prefix)) {
                val query = input.substring(prefix.length).trim().trim('"', '\'')
                val match = repository.findApp(_apps.value, query)
                return if (match != null) {
                    launchApp(match)
                    "Opening ${match.label}."
                } else {
                    "I couldn't find an app called \"$query\" on this phone."
                }
            }
        }

        val themePattern = Regex("^(?:switch|set|change)(?: the)? theme(?: to)? (.+)$")
        themePattern.find(lower)?.let { match ->
            val wanted = match.groupValues[1].trim()
            val theme = com.helium.launcher.ui.theme.HeliumStyle.entries.firstOrNull {
                it.id == wanted || it.title.lowercase().contains(wanted)
            }
            if (theme != null) {
                setTheme(theme.id)
                return "Theme switched to ${theme.title}."
            }
            val options = com.helium.launcher.ui.theme.HeliumStyle.entries.joinToString(", ") { it.title }
            return "I know these themes: $options."
        }
        return null
    }

    private fun systemPrompt(): String {
        val names = _apps.value.take(40).joinToString(", ") { it.label }
        val theme = settings.value.themeId
        return buildString {
            append("You are Helium AI, the assistant built into the Helium Android launcher.\n")
            append("Be warm, short and practical: two or three sentences unless asked for more.\n")
            append("You can answer questions, plan things, explain phone settings and help the user find apps.\n")
            append("The user's current theme is \"$theme\".\n")
            if (names.isNotBlank()) {
                append("Apps installed on this phone: $names.\n")
            }
            append("If the user asks to do something this chat cannot do, tell them exactly where in Helium to tap.")
        }
    }

    companion object {
        private const val GREETING =
            "Hey, I'm Helium AI. Ask me anything, plan your day, or say \"open Spotify\" — " +
                "I can also switch themes for you."
    }
}
