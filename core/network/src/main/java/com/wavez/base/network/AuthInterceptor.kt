package com.wavez.base.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: TokenProvider,
    private val headerName: String = "Authorization",
    private val tokenPrefix: String? = null,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.currentToken()
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .addHeader(headerName, listOfNotNull(tokenPrefix, token).joinToString(" "))
                .build()
        }
        return chain.proceed(request)
    }
}
