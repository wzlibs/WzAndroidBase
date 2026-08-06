package com.wz.base.remoteconfig.di

import com.wz.base.remoteconfig.FirebaseRemoteConfig
import com.wz.base.remoteconfig.RemoteConfig
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the Firebase-backed [RemoteConfig] used app-wide (kill-switch, show-interval gaps, etc.).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class FirebaseRemoteConfigModule {
    @Binds
    @Singleton
    abstract fun bindRemoteConfig(impl: FirebaseRemoteConfig): RemoteConfig
}
