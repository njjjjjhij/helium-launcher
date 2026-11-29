package com.helium.launcher.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single source of truth for everything the launcher remembers.
 * Writes are synchronous to the in-memory flow and async to disk, so the UI
 * never waits on storage.
 */
class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.getSharedPreferences("helium_launcher", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    private val _widgetIds = MutableStateFlow(readWidgetIds())
    val widgetIds: StateFlow<List<Int>> = _widgetIds.asStateFlow()

    private fun readSettings() = LauncherSettings(
        themeId = sp.getString(KEY_THEME, "glass") ?: "glass",
        sortMode = SortMode.fromName(sp.getString(KEY_SORT, SortMode.SMART.name)),
        columns = sp.getInt(KEY_COLUMNS, 4).coerceIn(3, 6),
        homeCount = sp.getInt(KEY_HOME_COUNT, 8).coerceIn(4, 20),
        showLabels = sp.getBoolean(KEY_LABELS, true),
        wallpaperPath = sp.getString(KEY_WALLPAPER_PATH, null),
        wallpaperPreset = sp.getString(KEY_WALLPAPER_PRESET, "aurora") ?: "aurora",
        aiModel = sp.getString(KEY_AI_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL,
        onboarded = sp.getBoolean(KEY_ONBOARDED, false),
        pinned = sp.getStringSet(KEY_PINNED, emptySet())?.toSet() ?: emptySet(),
        hidden = sp.getStringSet(KEY_HIDDEN, emptySet())?.toSet() ?: emptySet(),
    )

    private fun write(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_settings.value)
        sp.edit()
            .putString(KEY_THEME, next.themeId)
            .putString(KEY_SORT, next.sortMode.name)
            .putInt(KEY_COLUMNS, next.columns)
            .putInt(KEY_HOME_COUNT, next.homeCount)
            .putBoolean(KEY_LABELS, next.showLabels)
            .putString(KEY_WALLPAPER_PATH, next.wallpaperPath)
            .putString(KEY_WALLPAPER_PRESET, next.wallpaperPreset)
            .putString(KEY_AI_MODEL, next.aiModel)
            .putBoolean(KEY_ONBOARDED, next.onboarded)
            .putStringSet(KEY_PINNED, next.pinned)
            .putStringSet(KEY_HIDDEN, next.hidden)
            .apply()
        _settings.value = next
    }

    fun setTheme(id: String) = write { it.copy(themeId = id) }
    fun setSortMode(mode: SortMode) = write { it.copy(sortMode = mode) }
    fun setColumns(columns: Int) = write { it.copy(columns = columns.coerceIn(3, 6)) }
    fun setHomeCount(count: Int) = write { it.copy(homeCount = count.coerceIn(4, 20)) }
    fun setShowLabels(show: Boolean) = write { it.copy(showLabels = show) }
    fun setWallpaperPreset(id: String) = write { it.copy(wallpaperPreset = id, wallpaperPath = null) }
    fun setWallpaperPath(path: String?) = write { it.copy(wallpaperPath = path) }
    fun setAiModel(model: String) = write { it.copy(aiModel = model.trim().ifBlank { DEFAULT_MODEL }) }
    fun setOnboarded() = write { it.copy(onboarded = true) }

    fun togglePinned(key: String) = write {
        val next = if (it.pinned.contains(key)) it.pinned - key else it.pinned + key
        it.copy(pinned = next)
    }

    fun hide(key: String) = write { it.copy(hidden = it.hidden + key, pinned = it.pinned - key) }
    fun unhide(key: String) = write { it.copy(hidden = it.hidden - key) }

    var apiKey: String
        get() = sp.getString(KEY_API_KEY, "").orEmpty()
        set(value) {
            sp.edit().putString(KEY_API_KEY, value.trim()).apply()
        }

    fun recordLaunch(packageName: String) {
        val count = sp.getInt("launch_count_$packageName", 0) + 1
        sp.edit()
            .putInt("launch_count_$packageName", count)
            .putLong("launch_last_$packageName", System.currentTimeMillis())
            .apply()
    }

    fun launchCount(packageName: String): Int = sp.getInt("launch_count_$packageName", 0)

    fun lastLaunch(packageName: String): Long = sp.getLong("launch_last_$packageName", 0L)

    /** Frequency first, then recency, so the home grid settles on what you actually use. */
    fun launchScore(packageName: String, now: Long): Float {
        val count = launchCount(packageName)
        if (count == 0) return 0f
        val last = lastLaunch(packageName)
        val days = if (last == 0L) 30f else ((now - last) / 86_400_000f).coerceAtLeast(0f)
        return count * 2f + 6f / (1f + days)
    }

    fun resetLayout() = write {
        it.copy(pinned = emptySet(), hidden = emptySet(), columns = 4, homeCount = 8)
    }

    private fun readWidgetIds(): List<Int> =
        sp.getString(KEY_WIDGET_IDS, null)
            ?.split(',')
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?: emptyList()

    private fun saveWidgetIds(ids: List<Int>) {
        sp.edit().putString(KEY_WIDGET_IDS, ids.joinToString(",")).apply()
        _widgetIds.value = ids
    }

    fun addWidgetId(id: Int) {
        if (id !in _widgetIds.value) saveWidgetIds(_widgetIds.value + id)
    }

    fun removeWidgetId(id: Int) {
        saveWidgetIds(_widgetIds.value - id)
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        private const val KEY_THEME = "theme"
        private const val KEY_SORT = "sort"
        private const val KEY_COLUMNS = "columns"
        private const val KEY_HOME_COUNT = "home_count"
        private const val KEY_LABELS = "labels"
        private const val KEY_WALLPAPER_PATH = "wallpaper_path"
        private const val KEY_WALLPAPER_PRESET = "wallpaper_preset"
        private const val KEY_AI_MODEL = "ai_model"
        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_PINNED = "pinned"
        private const val KEY_HIDDEN = "hidden"
        private const val KEY_API_KEY = "gemini_key"
        private const val KEY_WIDGET_IDS = "widget_ids"
    }
}
