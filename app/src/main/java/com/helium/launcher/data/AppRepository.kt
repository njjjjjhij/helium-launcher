package com.helium.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads installed apps and decodes icons off the main thread.
 * Icons live in a tiny LRU cache so scrolling never re-decodes the same icon.
 */
class AppRepository(
    private val context: Context,
    private val prefs: Prefs,
) {

    private val iconCache = object : LruCache<String, ImageBitmap>(96) {}

    suspend fun loadApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())

        resolved.asSequence()
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                val pkg = activity.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val flags = activity.applicationInfo?.flags ?: 0
                AppEntry(
                    label = info.loadLabel(pm).toString().ifBlank { pkg },
                    packageName = pkg,
                    className = activity.name ?: "",
                    isSystem = flags and ApplicationInfo.FLAG_SYSTEM != 0,
                )
            }
            .distinctBy { it.key }
            .sortedWith(compareBy<AppEntry, String>(String.CASE_INSENSITIVE_ORDER) { it.label })
            .toList()
    }

    suspend fun loadIcon(entry: AppEntry): ImageBitmap? = withContext(Dispatchers.IO) {
        iconCache.get(entry.key)?.let { return@withContext it }

        val pm = context.packageManager
        val drawable: Drawable? = runCatching {
            pm.getActivityIcon(ComponentName(entry.packageName, entry.className))
        }.getOrNull() ?: runCatching {
            pm.getApplicationIcon(entry.packageName)
        }.getOrNull()

        val bitmap = runCatching {
            drawable?.toBitmap(width = 144, height = 144)?.asImageBitmap()
        }.getOrNull()

        if (bitmap != null) iconCache.put(entry.key, bitmap)
        bitmap
    }

    fun sort(apps: List<AppEntry>, mode: SortMode): List<AppEntry> {
        val now = System.currentTimeMillis()
        return when (mode) {
            SortMode.ALPHABETICAL -> apps.sortedBy { it.label.lowercase() }
            SortMode.RECENT -> apps.sortedWith(
                compareByDescending<AppEntry> { prefs.lastLaunch(it.packageName) }
                    .thenBy { it.label.lowercase() }
            )
            SortMode.SMART -> apps.sortedWith(
                compareByDescending<AppEntry> { prefs.launchScore(it.packageName, now) }
                    .thenBy { it.label.lowercase() }
            )
        }
    }

    /** Home screen apps: pinned first, then whatever the sort mode puts on top. */
    fun homeApps(
        apps: List<AppEntry>,
        settings: LauncherSettings,
    ): List<AppEntry> {
        val visible = apps.filter { it.key !in settings.hidden }
        val pinned = settings.pinned.mapNotNull { key -> visible.firstOrNull { it.key == key } }
        return (pinned + visible.filter { it.key !in settings.pinned }).take(settings.homeCount)
    }

    /** Fills the dock with the phone, messages, browser and camera if they exist. */
    fun dockApps(apps: List<AppEntry>, size: Int = 4): List<AppEntry> {
        val used = HashSet<String>()
        val result = ArrayList<AppEntry>(size)
        for (slot in DOCK_SLOTS) {
            val match = apps.firstOrNull { it.packageName in slot && it.key !in used }
            if (match != null) {
                result.add(match)
                used.add(match.key)
            }
            if (result.size >= size) break
        }
        for (app in apps) {
            if (result.size >= size) break
            if (used.add(app.key)) result.add(app)
        }
        return result
    }

    fun findApp(apps: List<AppEntry>, query: String): AppEntry? {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return null
        return apps.firstOrNull { it.label.lowercase() == q }
            ?: apps.firstOrNull { it.label.lowercase().startsWith(q) }
            ?: apps.firstOrNull { it.label.lowercase().contains(q) }
            ?: apps.firstOrNull { it.packageName.lowercase().contains(q) }
    }

    private companion object {
        val DOCK_SLOTS = listOf(
            listOf(
                "com.google.android.dialer",
                "com.android.dialer",
                "com.samsung.android.dialer",
                "com.oneplus.dialer",
                "com.android.contacts",
            ),
            listOf(
                "com.google.android.apps.messaging",
                "com.android.mms",
                "com.samsung.android.messaging",
                "com.google.android.apps.messages",
                "com.textra",
            ),
            listOf(
                "com.android.chrome",
                "org.mozilla.firefox",
                "com.sec.android.app.sbrowser",
                "com.brave.browser",
                "com.microsoft.emmx",
            ),
            listOf(
                "com.google.android.GoogleCamera",
                "com.android.camera",
                "com.sec.android.app.camera",
                "com.oneplus.camera",
                "com.android.camera2",
            ),
        )
    }
}
