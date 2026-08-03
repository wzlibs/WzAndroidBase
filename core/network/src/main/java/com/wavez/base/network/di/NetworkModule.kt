package com.wavez.base.network.di

import android.content.Context
import android.net.ConnectivityManager
import com.wavez.base.common.ConnectivityMonitor
import com.wavez.base.common.Logger
import com.wavez.base.network.NetworkConfig
import com.wavez.base.network.NetworkMonitor
import com.wavez.base.network.TokenProvider
import com.wavez.base.network.createJson
import com.wavez.base.network.createOkHttpClient
import com.wavez.base.network.createRetrofit
import dagger.Binds
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Optional
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindings {
    @Binds
    @Singleton
    abstract fun bindConnectivityMonitor(implementation: NetworkMonitor): ConnectivityMonitor

    @BindsOptionalOf
    abstract fun bindOptionalTokenProvider(): TokenProvider
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideConnectivityManager(@ApplicationContext context: Context): ConnectivityManager =
        context.getSystemService(ConnectivityManager::class.java)

    @Provides
    @Singleton
    fun provideNetworkMonitor(connectivityManager: ConnectivityManager): NetworkMonitor =
        NetworkMonitor(connectivityManager)

    @Provides
    @Singleton
    fun provideJson(): Json = createJson()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        config: NetworkConfig,
        logger: Logger,
        tokenProvider: Optional<TokenProvider>,
    ): OkHttpClient = createOkHttpClient(
        debugEnabled = config.debugLoggingEnabled,
        tokenProvider = tokenProvider.orElse(null),
        authHeaderName = config.authHeaderName,
        tokenPrefix = config.tokenPrefix,
        logger = logger,
    )

    @Provides
    @Singleton
    fun provideRetrofit(config: NetworkConfig, client: OkHttpClient, json: Json): Retrofit =
        createRetrofit(config.baseUrl, client, json)
}
