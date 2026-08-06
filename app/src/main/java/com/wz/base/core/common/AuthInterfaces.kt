package com.wz.base.core.common

import kotlinx.coroutines.flow.Flow

/**
 * Provides auth tokens to the network layer. Implemented by the datastore layer (encrypted
 * store). Returns null when not logged in.
 */
interface TokenProvider {
    suspend fun accessToken(): String?

    suspend fun refreshToken(): String?

    /**
     * Emits the current access token whenever it changes (login/logout/refresh).
     */
    fun observeAccessToken(): Flow<String?>
}

/**
 * Single-flight refresh used by the auth interceptor. Implemented by the app/datastore layer.
 */
interface RefreshAuthenticator {
    suspend fun refresh(): Boolean
}
