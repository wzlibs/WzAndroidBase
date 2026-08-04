package com.wavez.base.common

/** Whether ad-serving (or other premium-gated behavior) should be blocked for the current user. */
fun interface PremiumGate {
    fun isPremiumBlocking(): Boolean
}

class AllowAllPremiumGate : PremiumGate {
    override fun isPremiumBlocking(): Boolean = false
}
