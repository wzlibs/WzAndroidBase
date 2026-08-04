package com.wz.base.network.di

import com.wz.base.common.Logger
import com.wz.base.network.AuthInterceptor
import com.wz.base.network.ErrorMapper
import com.wz.base.network.NetworkConfig
import com.wz.base.network.RefreshAuthenticator
import com.wz.base.network.SafeApiCaller
import com.wz.base.network.TokenProvider
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Provides the serialization [Json], [OkHttpClient], and [Retrofit] instances for the app.
 * Override `NetworkConfig` in the app module to set the real base URL and timeouts.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkOptionalModule {
    @BindsOptionalOf
    abstract fun bindOptionalTokenProvider(): TokenProvider

    @BindsOptionalOf
    abstract fun bindOptionalRefreshAuthenticator(): RefreshAuthenticator
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig(NetworkConfig.DEFAULT_BASE_URL)

    @Provides
    @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        config: NetworkConfig,
        authInterceptor: AuthInterceptor,
        logger: Logger,
    ): OkHttpClient {
        val builder =
            OkHttpClient
                .Builder()
                .connectTimeout(config.connectTimeoutSeconds, TimeUnit.SECONDS)
                .readTimeout(config.readTimeoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(config.writeTimeoutSeconds, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)

        if (config.loggingEnabled) {
            val logging = HttpLoggingInterceptor { message -> logger.d(TAG, message) }
            logging.level = HttpLoggingInterceptor.Level.BASIC
            builder.addInterceptor(logging)
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        config: NetworkConfig,
        client: OkHttpClient,
        json: Json,
    ): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(config.baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
            .build()

    @Provides
    @Singleton
    fun provideSafeApiCaller(
        errorMapper: ErrorMapper,
        logger: Logger,
    ): SafeApiCaller = SafeApiCaller(errorMapper, logger)

    private const val TAG = "OkHttp"
    private val JSON_MEDIA_TYPE = "application/json".toMediaType()
}
