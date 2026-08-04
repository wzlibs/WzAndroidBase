package com.wz.base.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-level settings persisted in Preferences DataStore: onboarding flag, theme mode, locale,
 * and rate-prompt throttling (launch count).
 */
@Singleton
class SettingsRepository
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        private val onboardingDoneKey = com.wz.base.datastore.PreferencesKeys.ONBOARDING_DONE
        private val themeModeKey = com.wz.base.datastore.PreferencesKeys.THEME_MODE
        private val localeTagKey = com.wz.base.datastore.PreferencesKeys.LOCALE_TAG
        private val launchCountKey = com.wz.base.datastore.PreferencesKeys.LAUNCH_COUNT
        private val ratePromptedKey = com.wz.base.datastore.PreferencesKeys.RATE_PROMPTED

        val onboardingDone: Flow<Boolean> =
            dataStore.data
                .map { it[onboardingDoneKey]?.toBoolean() ?: false }

        suspend fun setOnboardingDone(done: Boolean) {
            dataStore.edit { it[onboardingDoneKey] = done.toString() }
        }

        val themeMode: Flow<String> =
            dataStore.data
                .map { it[themeModeKey] ?: THEME_SYSTEM }

        suspend fun setThemeMode(mode: String) {
            dataStore.edit { it[themeModeKey] = mode }
        }

        val localeTag: Flow<String> =
            dataStore.data
                .map { it[localeTagKey] ?: LOCALE_SYSTEM }

        suspend fun setLocaleTag(tag: String) {
            dataStore.edit { it[localeTagKey] = tag }
        }

        /**
         * Increments the app launch counter on every start. Used to throttle the rate prompt.
         */
        suspend fun recordLaunch() {
            val current = launchCount.first()
            dataStore.edit { it[launchCountKey] = (current + 1).toString() }
        }

        /**
         * Whether the rate prompt should appear now: the launch threshold has been reached and
         * the user has not been asked yet. Marks the prompt as asked before returning true so it
         * only shows once.
         */
        suspend fun shouldShowRatePrompt(): Boolean {
            val launches = launchCount.first()
            val alreadyPrompted = ratePrompted.first()
            if (alreadyPrompted || launches < RATE_PROMPT_AFTER_LAUNCHES) {
                return false
            }
            dataStore.edit { it[ratePromptedKey] = "true" }
            return true
        }

        private val launchCount: Flow<Int> =
            dataStore.data
                .map { it[launchCountKey]?.toIntOrNull() ?: 0 }

        private val ratePrompted: Flow<Boolean> =
            dataStore.data
                .map { it[ratePromptedKey]?.toBoolean() ?: false }

        companion object {
            const val THEME_SYSTEM = "system"
            const val THEME_LIGHT = "light"
            const val THEME_DARK = "dark"

            const val LOCALE_SYSTEM = "system"
            const val LOCALE_EN = "en"
            const val LOCALE_VI = "vi"

            const val RATE_PROMPT_AFTER_LAUNCHES = 5
        }
    }
