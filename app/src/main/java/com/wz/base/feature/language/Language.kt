package com.wz.base.feature.language

/**
 * A selectable language option on the first-launch picker.
 *
 * @param code BCP-47 locale tag (e.g. "en", "vi") or "system" to follow the device locale.
 * @param label Display name shown to the user.
 */
data class Language(
    val code: String,
    val label: String,
)

/**
 * The single place to configure the language list. A project inheriting this base only edits
 * [languages] — the picker screen renders it automatically, no code changes needed.
 */
object LanguageCatalog {
    val languages: List<Language> =
        listOf(
            Language(code = "system", label = "System"),
            Language(code = "vi", label = "Tiếng Việt"),
            Language(code = "en", label = "English"),
        )
}
