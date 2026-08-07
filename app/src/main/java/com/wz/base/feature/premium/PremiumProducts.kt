package com.wz.base.feature.premium

import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType

/**
 * The single place to configure the purchase screen.
 *
 * To use this template in a real app, **only** replace the product ids below with your Google Play
 * Console ids — everything else (screen, prices, purchase, restore) works as-is. One product per
 * entry, all three [BillingProductType]s are supported.
 *
 * Which products grant what entitlement is each app's own business logic — the billing core only
 * reports the products on sale and which of them are owned.
 */
object PremiumProducts {
    val PRODUCTS: List<BillingProduct> =
        listOf(
            BillingProduct("premium_monthly", BillingProductType.SUBS),
            BillingProduct("premium_lifetime", BillingProductType.NON_CONSUMABLE),
            BillingProduct("coins_pack", BillingProductType.CONSUMABLE),
        )

    /**
     * Product ids that grant premium entitlement when owned. Each app configures this itself —
     * owning a product outside this set (e.g. a consumable coins pack) never makes a user premium.
     */
    val PREMIUM_PRODUCT_IDS: Set<String> = setOf("premium_monthly", "premium_lifetime")
}
