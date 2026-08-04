package com.wavez.wzandroidbase.feature.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wavez.base.common.di.ApplicationScope
import com.wavez.base.datastore.PreferencesStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** App-level user settings, persisted via [PreferencesStore] (DataStore). Keys are app-specific. */
interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val localeTag: StateFlow<String?>
    val onboardingSeen: StateFlow<Boolean>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLocale(tag: String?)
    suspend fun setOnboardingSeen()
}

class DefaultSettingsRepository @Inject constructor(
    private val preferencesStore: PreferencesStore,
    @ApplicationScope private val scope: CoroutineScope,
) : SettingsRepository {

    override val themeMode: StateFlow<ThemeMode> = preferencesStore
        .observe(THEME_MODE_KEY, ThemeMode.System.name)
        .map { value -> runCatching { ThemeMode.valueOf(value) }.getOrDefault(ThemeMode.System) }
        .stateIn(scope, SharingStarted.Eagerly, ThemeMode.System)

    override val localeTag: StateFlow<String?> = preferencesStore
        .observe(LOCALE_TAG_KEY, SYSTEM_LOCALE)
        .map { tag -> tag.takeUnless { it == SYSTEM_LOCALE } }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override val onboardingSeen: StateFlow<Boolean> = preferencesStore
        .observe(ONBOARDING_SEEN_KEY, false)
        .stateIn(scope, SharingStarted.Eagerly, false)

    override suspend fun setThemeMode(mode: ThemeMode) = preferencesStore.set(THEME_MODE_KEY, mode.name)

    override suspend fun setLocale(tag: String?) = preferencesStore.set(LOCALE_TAG_KEY, tag ?: SYSTEM_LOCALE)

    override suspend fun setOnboardingSeen() = preferencesStore.set(ONBOARDING_SEEN_KEY, true)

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
