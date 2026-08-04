package com.wavez.wzandroidbase.util

import java.util.Locale

/** Pure locale-tag resolution: maps a stored BCP-47 tag to a [Locale], falling back to the system. */
object LocaleResolver {

    fun resolve(tag: String?, fallback: Locale = Locale.getDefault()): Locale {
        val candidate = tag?.takeIf { it.isNotBlank() }?.let { Locale.forLanguageTag(it) }
        // forLanguageTag leniently returns an empty Locale ("") for garbage input; treat that as
        // "no locale chosen" so a corrupt stored tag cannot break the app's resources.
        val usable = candidate?.takeIf { it.language.isNotEmpty() || it.country.isNotEmpty() }
        return usable ?: fallback
    }
}
