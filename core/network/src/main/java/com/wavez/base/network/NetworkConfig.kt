package com.wavez.base.network

data class NetworkConfig(
    val baseUrl: String,
    val debugLoggingEnabled: Boolean,
    val authHeaderName: String = "Authorization",
    val tokenPrefix: String? = null,
) {
    init {
        require(baseUrl.endsWith('/')) { "baseUrl must end with '/'." }
    }
}
