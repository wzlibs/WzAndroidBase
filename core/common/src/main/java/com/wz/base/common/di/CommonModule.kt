package com.wz.base.common.di

import android.content.Context
import com.wz.base.common.ApplicationScope
import com.wz.base.common.ConnectivityMonitor
import com.wz.base.common.ConnectivityMonitorImpl
import com.wz.base.common.DefaultDispatcherProvider
import com.wz.base.common.DispatcherProvider
import com.wz.base.common.LogcatLogger
import com.wz.base.common.Logger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/**
 * Provides common cross-cutting singletons: dispatchers, logger, and the app-scoped coroutine
 * scope. Connectivity registration happens in the Application start (see `:app`).
 */
@Module
@InstallIn(SingletonComponent::class)
object CommonModule {
    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideLogger(): Logger = LogcatLogger()

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    fun provideConnectivityMonitor(
        @ApplicationContext context: Context,
    ): ConnectivityMonitor = ConnectivityMonitorImpl(context)
}
