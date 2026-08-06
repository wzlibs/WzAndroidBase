package com.wz.base.core.data.local.datastore

import com.wz.base.core.common.RefreshAuthenticator
import com.wz.base.core.common.TokenProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * High-level auth session: persists access/refresh tokens in [EncryptedStore] and implements
 * both [TokenProvider] and [RefreshAuthenticator] for the network layer.
 */
@Singleton
class AuthPreferences
    @Inject
    constructor(
        private val encryptedStore: EncryptedStore,
    ) : TokenProvider,
        RefreshAuthenticator {
        private val accessTokenState = MutableStateFlow<String?>(encryptedStore.getString(KEY_ACCESS))
        val accessToken: Flow<String?> = accessTokenState.asStateFlow()

        override suspend fun accessToken(): String? = accessTokenState.value

        override suspend fun refreshToken(): String? = encryptedStore.getString(KEY_REFRESH)

        override fun observeAccessToken(): Flow<String?> = accessTokenState.asStateFlow()

        fun saveSession(
            accessToken: String,
            refreshToken: String,
        ) {
            encryptedStore.putString(KEY_ACCESS, accessToken)
            encryptedStore.putString(KEY_REFRESH, refreshToken)
            accessTokenState.value = accessToken
        }

        fun updateAccessToken(accessToken: String) {
            encryptedStore.putString(KEY_ACCESS, accessToken)
            accessTokenState.value = accessToken
        }

        fun clearSession() {
            encryptedStore.clear()
            accessTokenState.value = null
        }

        val isAuthenticated: Flow<Boolean> = accessTokenState.asStateFlow().map { !it.isNullOrEmpty() }

        override suspend fun refresh(): Boolean {
            // Base provides the plumbing only; real refresh logic is app-specific (calls a
            // refresh endpoint). Default: report whether a refresh token exists.
            return encryptedStore.getString(KEY_REFRESH) != null
        }

        private companion object {
            const val KEY_ACCESS = "auth_access_token"
            const val KEY_REFRESH = "auth_refresh_token"
        }
    }
