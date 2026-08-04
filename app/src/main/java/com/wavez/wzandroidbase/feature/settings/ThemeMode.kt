package com.wavez.wzandroidbase.feature.settings

/** User-facing theme preference. `System` (the default) follows the OS dark mode setting. */
enum class ThemeMode { System, Light, Dark }

/** Resolves a [ThemeMode] to the actual `darkTheme` flag for [com.wavez.base.designsystem.AppTheme]. */
fun ThemeMode.resolve(isSystemDark: Boolean): Boolean = when (this) {
    ThemeMode.System -> isSystemDark
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}
