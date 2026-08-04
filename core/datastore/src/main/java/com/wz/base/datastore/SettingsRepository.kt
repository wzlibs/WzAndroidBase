package com.wz.base.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-level settings persisted in Preferences DataStore: onboarding flag, theme mode, locale.
 */
@Singleton
class SettingsRepository
    @Inject
    constructor(
        private val dataStoreConfig: DataStoreConfig,
    ) {
        private val onboardingDoneKey = com.wz.base.datastore.PreferencesKeys.ONBOARDING_DONE
        private val themeModeKey = com.wz.base.datastore.PreferencesKeys.THEME_MODE
        private val localeTagKey = com.wz.base.datastore.PreferencesKeys.LOCALE_TAG

        val onboardingDone: Flow<Boolean> =
            dataStoreConfig.dataStore.data
                .map { it[onboardingDoneKey]?.toBoolean() ?: false }

        suspend fun setOnboardingDone(done: Boolean) {
            dataStoreConfig.update { it[onboardingDoneKey] = done.toString() }
        }

        val themeMode: Flow<String> =
            dataStoreConfig.dataStore.data
                .map { it[themeModeKey] ?: THEME_SYSTEM }

        suspend fun setThemeMode(mode: String) {
            dataStoreConfig.update { it[themeModeKey] = mode }
        }

        val localeTag: Flow<String> =
            dataStoreConfig.dataStore.data
                .map { it[localeTagKey] ?: LOCALE_SYSTEM }

        suspend fun setLocaleTag(tag: String) {
            dataStoreConfig.update { it[localeTagKey] = tag }
        }

        companion object {
            const val THEME_SYSTEM = "system"
            const val THEME_LIGHT = "light"
            const val THEME_DARK = "dark"

            const val LOCALE_SYSTEM = "system"
            const val LOCALE_EN = "en"
            const val LOCALE_VI = "vi"
        }
    }
