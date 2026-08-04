package com.wavez.base.billing

sealed interface EntitlementState {
    data object Unknown : EntitlementState
    data object Free : EntitlementState
    data class Premium(val expiresAtMs: Long? = null) : EntitlementState
}
