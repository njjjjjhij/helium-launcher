# Helium Launcher
-keep class com.helium.launcher.MainActivity { *; }
-keep class com.helium.launcher.data.** { *; }

# Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.runtime.** { *; }

# Kotlin metadata used by reflection-free Compose runtime
-keepattributes SourceFile,LineNumberTable
