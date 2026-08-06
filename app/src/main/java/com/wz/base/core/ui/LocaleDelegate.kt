package com.wz.base.core.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Applies runtime locale switching via [AppCompatDelegate]. Storing the chosen tag is the
 * caller's responsibility; [apply] recreates activities with the new locale.
 */
object LocaleDelegate {
    /**
     * @param localeTag BCP-47 tag (e.g. "vi", "en") or empty/"system" to follow the device locale.
     */
    fun apply(localeTag: String) {
        val tags =
            if (localeTag.isNullOrBlank() || localeTag == "system") {
                ""
            } else {
                localeTag
            }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags))
    }
}
