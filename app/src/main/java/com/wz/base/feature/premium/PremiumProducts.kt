package com.wz.base.feature.premium

import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.wz.base.core.billing.BillingProductConfig

/**
 * The single place to configure the purchase screen.
 *
 * To use this template in a real app, **only** replace the product ids below with your Google Play
 * Console ids — everything else (screen, prices, purchase, restore, premium entitlement) works
 * as-is. One product per entry, all three [BillingProductType]s are supported.
 *
 * [BillingProductConfig.premiumProductIds] are the products that unlock the premium entitlement
 * (turn ads off via [com.wz.base.core.common.PremiumGate]). Consumables (e.g. coins) do not.
 */
object PremiumProducts {
    val CONFIG: BillingProductConfig =
        BillingProductConfig(
            products =
                listOf(
                    BillingProduct("premium_monthly", BillingProductType.SUBS),
                    BillingProduct("premium_lifetime", BillingProductType.NON_CONSUMABLE),
                    BillingProduct("coins_pack", BillingProductType.CONSUMABLE),
                ),
            premiumProductIds = setOf("premium_monthly", "premium_lifetime"),
        )
}
