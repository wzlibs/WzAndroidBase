package com.wz.base.core.billing

/**
 * Billing product configuration. [premiumProductIds] are the products that grant the premium
 * entitlement (used by [EntitlementRepositoryImpl]). The app overrides via Hilt.
 */
data class BillingProductConfig(
    val premiumProductIds: Set<String> = emptySet(),
) {
    companion object {
        val DEFAULT = BillingProductConfig()
    }
}
