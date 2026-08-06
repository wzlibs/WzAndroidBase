package com.wz.base.core.common

import kotlinx.coroutines.flow.Flow

/**
 * Gate controlling premium entitlement. Implemented by billing (real) or a default free gate.
 * Used by ads to decide whether to load/show.
 */
interface PremiumGate {
    /**
     * True when the user has a paid entitlement (no ads should be shown).
     */
    fun isPremiumBlocking(): Boolean

    /**
     * Emits premium state changes so ads can react immediately.
     */
    fun observePremium(): Flow<Boolean>
}

/**
 * Default gate for apps without billing: never premium.
 */
class AllowAllPremiumGate : PremiumGate {
    override fun isPremiumBlocking(): Boolean = false

    override fun observePremium(): Flow<Boolean> = kotlinx.coroutines.flow.flowOf(false)
}
