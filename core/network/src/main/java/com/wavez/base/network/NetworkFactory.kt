package com.wavez.base.network

import kotlinx.serialization.json.Json
import com.wavez.base.common.Logger
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun createJson(): Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

fun createOkHttpClient(
    debugEnabled: Boolean,
    tokenProvider: TokenProvider? = null,
    authHeaderName: String = "Authorization",
    tokenPrefix: String? = null,
    logger: Logger? = null,
): OkHttpClient = OkHttpClient.Builder()
    .apply {
        tokenProvider?.let { addInterceptor(AuthInterceptor(it, authHeaderName, tokenPrefix)) }
        if (debugEnabled) {
            addInterceptor(HttpLoggingInterceptor { message -> logger?.d("OkHttp", message) }.apply {
                level = HttpLoggingInterceptor.Level.BODY
                redactHeader("Authorization")
                redactHeader("Cookie")
            })
        }
    }
    .build()

fun createRetrofit(baseUrl: String, okHttpClient: OkHttpClient, json: Json): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
