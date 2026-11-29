package com.helium.launcher.data

data class AppEntry(
    val label: String,
    val packageName: String,
    val className: String,
    val isSystem: Boolean = false,
) {
    val key: String get() = "$packageName/$className"
}

enum class SortMode(val label: String) {
    SMART("Smart"),
    ALPHABETICAL("A–Z"),
    RECENT("Recent");

    companion object {
        fun fromName(name: String?): SortMode = entries.firstOrNull { it.name == name } ?: SMART
    }
}

data class LauncherSettings(
    val themeId: String = "glass",
    val sortMode: SortMode = SortMode.SMART,
    val columns: Int = 4,
    val homeCount: Int = 8,
    val showLabels: Boolean = true,
    val wallpaperPath: String? = null,
    val wallpaperPreset: String = "aurora",
    val aiModel: String = "gemini-3.5-flash-lite",
    val onboarded: Boolean = false,
    val pinned: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
)

data class BatteryState(
    val percent: Int = 100,
    val charging: Boolean = false,
)

data class AiMessage(
    val text: String,
    val fromUser: Boolean,
    val error: Boolean = false,
) {
    companion object {
        fun user(text: String) = AiMessage(text = text, fromUser = true)
        fun assistant(text: String, error: Boolean = false) =
            AiMessage(text = text, fromUser = false, error = error)
    }
}

data class ChatTurn(val role: String, val text: String)
