package com.wz.base.core.billing

import com.src.billing_library.model.product.BillingProduct

/**
 * Billing product configuration. [products] is the sellable catalog (id + type) shown on the
 * purchase screen; [premiumProductIds] are the products that grant the premium entitlement (used by
 * [EntitlementRepositoryImpl]). The app overrides via Hilt.
 */
data class BillingProductConfig(
    val products: List<BillingProduct> = emptyList(),
    val premiumProductIds: Set<String> = emptySet(),
) {
    companion object {
        val DEFAULT = BillingProductConfig()
    }
}
