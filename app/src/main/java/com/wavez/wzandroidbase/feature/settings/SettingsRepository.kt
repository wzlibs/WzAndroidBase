package com.wavez.wzandroidbase.feature.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wavez.base.datastore.PreferencesStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow

/** App-level user settings, persisted via [PreferencesStore] (DataStore). Keys are app-specific. */
interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val localeTag: StateFlow<String?>
    val onboardingSeen: StateFlow<Boolean>

    /**
     * Blocks until the persisted values are loaded into the exposed [StateFlow]s, so synchronous
     * reads (e.g. `LocaleProvider` in `attachBaseContext`) see the real value, not the default seed.
     * Called once at application start.
     */
    suspend fun awaitLoaded()

    /** Reads the persisted flag directly (avoids the pre-load default seed). */
    suspend fun isOnboardingSeen(): Boolean

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLocale(tag: String?)
    suspend fun setOnboardingSeen()
}

class DefaultSettingsRepository @Inject constructor(
    private val preferencesStore: PreferencesStore,
) : SettingsRepository {

    private val _themeMode = MutableStateFlow(ThemeMode.System)
    override val themeMode: StateFlow<ThemeMode> = _themeMode

    private val _localeTag = MutableStateFlow<String?>(null)
    override val localeTag: StateFlow<String?> = _localeTag

    private val _onboardingSeen = MutableStateFlow(false)
    override val onboardingSeen: StateFlow<Boolean> = _onboardingSeen

    override suspend fun awaitLoaded() {
        _themeMode.value = readThemeMode()
        _localeTag.value = readLocaleTag()
        _onboardingSeen.value = readOnboardingSeen()
    }

    override suspend fun isOnboardingSeen(): Boolean = readOnboardingSeen()

    override suspend fun setThemeMode(mode: ThemeMode) {
        preferencesStore.set(THEME_MODE_KEY, mode.name)
        _themeMode.value = mode
    }

    override suspend fun setLocale(tag: String?) {
        preferencesStore.set(LOCALE_TAG_KEY, tag ?: SYSTEM_LOCALE)
        _localeTag.value = tag
    }

    override suspend fun setOnboardingSeen() {
        preferencesStore.set(ONBOARDING_SEEN_KEY, true)
        _onboardingSeen.value = true
    }

    private suspend fun readThemeMode(): ThemeMode =
        runCatching {
            ThemeMode.valueOf(preferencesStore.observe(THEME_MODE_KEY, ThemeMode.System.name).first())
        }.getOrDefault(ThemeMode.System)

    private suspend fun readLocaleTag(): String? =
        preferencesStore.observe(LOCALE_TAG_KEY, SYSTEM_LOCALE).first().takeUnless { it == SYSTEM_LOCALE }

    private suspend fun readOnboardingSeen(): Boolean =
        preferencesStore.observe(ONBOARDING_SEEN_KEY, false).first()

    private companion object {
        // PreferencesStore keys are non-nullable; the empty string stands for "follow the system
        // locale" so `localeTag` can surface a nullable value to callers.
        const val SYSTEM_LOCALE = ""

        val THEME_MODE_KEY = stringPreferencesKey("settings_theme_mode")
        val LOCALE_TAG_KEY = stringPreferencesKey("settings_locale_tag")
        val ONBOARDING_SEEN_KEY = booleanPreferencesKey("settings_onboarding_seen")
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(implementation: DefaultSettingsRepository): SettingsRepository
}
