package com.wz.base.core.data.local.datastore.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.wz.base.core.common.RefreshAuthenticator
import com.wz.base.core.common.TokenProvider
import com.wz.base.core.data.local.datastore.AuthPreferences
import com.wz.base.core.data.local.datastore.ContentUnlockStore
import com.wz.base.core.data.local.datastore.DataStoreConfig
import com.wz.base.core.data.local.datastore.DefaultContentUnlockStore
import com.wz.base.core.data.local.datastore.DefaultPremiumCacheStore
import com.wz.base.core.data.local.datastore.PremiumCacheStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreProviderModule {
    @Provides
    @Singleton
    fun providePreferencesDataStore(config: DataStoreConfig): DataStore<Preferences> = config.dataStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataStoreModule {
    @Binds
    @Singleton
    abstract fun bindPremiumCacheStore(impl: DefaultPremiumCacheStore): PremiumCacheStore

    @Binds
    @Singleton
    abstract fun bindContentUnlockStore(impl: DefaultContentUnlockStore): ContentUnlockStore

    @Binds
    @Singleton
    abstract fun bindTokenProvider(authPreferences: AuthPreferences): TokenProvider

    @Binds
    @Singleton
    abstract fun bindRefreshAuthenticator(authPreferences: AuthPreferences): RefreshAuthenticator
}
