package com.wavez.base.billing

import com.src.billing_library.model.product.BillingProduct

data class BillingProductConfig(
    val premiumProductIds: Set<String>,
    val subs: List<BillingProduct>,
    val inApp: List<BillingProduct> = emptyList(),
) {
    init {
        require(premiumProductIds.isNotEmpty()) { "premiumProductIds must not be empty." }
    }
}
