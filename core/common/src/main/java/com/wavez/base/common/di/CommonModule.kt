package com.wavez.base.common.di

import com.wavez.base.common.DefaultDispatcherProvider
import com.wavez.base.common.DispatcherProvider
import com.wavez.base.common.LogcatLogger
import com.wavez.base.common.Logger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppDebugLoggingEnabled

@Module
@InstallIn(SingletonComponent::class)
object CommonModule {
    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideLogger(@AppDebugLoggingEnabled debugEnabled: Boolean): Logger = LogcatLogger(debugEnabled)
}
