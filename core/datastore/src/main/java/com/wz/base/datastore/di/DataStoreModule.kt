package com.wz.base.datastore.di

import com.wz.base.common.RefreshAuthenticator
import com.wz.base.common.TokenProvider
import com.wz.base.datastore.AuthPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataStoreModule {
    @Binds
    @Singleton
    abstract fun bindTokenProvider(authPreferences: AuthPreferences): TokenProvider

    @Binds
    @Singleton
    abstract fun bindRefreshAuthenticator(authPreferences: AuthPreferences): RefreshAuthenticator
}
