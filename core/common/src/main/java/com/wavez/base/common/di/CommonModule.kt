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
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppDebugLoggingEnabled

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object CommonModule {
    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideLogger(@AppDebugLoggingEnabled debugEnabled: Boolean): Logger = LogcatLogger(debugEnabled)

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(dispatcherProvider: DispatcherProvider, logger: Logger): CoroutineScope {
        // SupervisorJob() only stops sibling cancellation on uncaught failures in child coroutines —
        // it does NOT swallow exceptions. A root `launch` on this scope with no handler in its own
        // context would otherwise propagate an uncaught throwable to the thread's default handler and
        // crash the process. Log instead of crashing.
        val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
            logger.e("ApplicationScope", "Uncaught exception in application-scoped coroutine", throwable)
        }
        return CoroutineScope(SupervisorJob() + dispatcherProvider.default + exceptionHandler)
    }
}
