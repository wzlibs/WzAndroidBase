package com.wz.base.remoteconfig.di

import android.content.Context
import com.wz.base.remoteconfig.RemoteConfigStore
import com.wz.base.remoteconfig.SharedPreferencesRemoteConfigStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the SharedPreferences-backed [RemoteConfigStore] used by appliers and the
 * Firebase-backed [com.wz.base.remoteconfig.RemoteConfig] as its cache.
 */
@Module
@InstallIn(SingletonComponent::class)
object RemoteConfigStoreModule {
    @Provides
    @Singleton
    fun provideRemoteConfigStore(
        @ApplicationContext context: Context,
    ): RemoteConfigStore = SharedPreferencesRemoteConfigStore(context)
}
