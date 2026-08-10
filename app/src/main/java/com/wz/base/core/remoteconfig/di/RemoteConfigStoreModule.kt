package com.wz.base.core.remoteconfig.di

import android.content.Context
import com.wz.base.core.common.Logger
import com.wz.base.core.remoteconfig.RemoteConfigStore
import com.wz.base.core.remoteconfig.SharedPreferencesRemoteConfigStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the SharedPreferences-backed [RemoteConfigStore] used by appliers and the
 * Firebase-backed [com.wz.base.core.remoteconfig.RemoteConfig] as its cache.
 */
@Module
@InstallIn(SingletonComponent::class)
object RemoteConfigStoreModule {
    @Provides
    @Singleton
    fun provideRemoteConfigStore(
        @ApplicationContext context: Context,
        logger: Logger,
    ): RemoteConfigStore = SharedPreferencesRemoteConfigStore(context, logger)
}
