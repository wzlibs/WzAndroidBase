package com.wavez.wzandroidbase.di

import com.wavez.base.common.LocaleProvider
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.util.LocaleResolver
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * App-level [LocaleProvider] whose current locale reflects the snapshot of `SettingsRepository.
 * localeTag` (System when null). Consumers that need the locale before Hilt field injection is
 * available (e.g. `attachBaseContext`) resolve it through [LocaleProviderEntryPoint].
 */
@Module
@InstallIn(SingletonComponent::class)
object LocaleProviderModule {

    @Provides
    @Singleton
    fun provideLocaleProvider(settingsRepository: SettingsRepository): LocaleProvider =
        LocaleProvider { LocaleResolver.resolve(settingsRepository.localeTag.value) }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface LocaleProviderEntryPoint {
    fun localeProvider(): LocaleProvider
}
