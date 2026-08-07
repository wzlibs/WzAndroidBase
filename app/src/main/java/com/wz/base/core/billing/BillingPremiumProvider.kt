package com.wz.base.core.billing

import com.wz.base.core.billing.di.PremiumProductIds
import com.wz.base.core.common.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Source of truth for the user's premium state, derived from [BillingRepository.products].
 *
 * `premium` is `null` while no query result has arrived (before `connect` populates the catalog,
 * `products` is empty), and `true`/`false` once Google Play reports which products are owned. The
 * user is premium when they own at least one product whose id is in [premiumProductIds]; a product
 * outside that set (e.g. a consumable coins pack) never grants premium. Because `products` updates
 * on every transaction change (purchase, restore, expiry reported by billing), this flow reacts to
 * those changes immediately.
 */
@Singleton
class BillingPremiumProvider
    @Inject
    constructor(
        private val repository: BillingRepository,
        @param:PremiumProductIds private val premiumProductIds: Set<String>,
        @param:ApplicationScope private val scope: CoroutineScope,
    ) {
        val premium: StateFlow<Boolean?> =
            repository.products
                .map { products ->
                    if (products.isEmpty()) {
                        null
                    } else {
                        products.any { it.owned && it.product.productId in premiumProductIds }
                    }
                }.stateIn(scope, SharingStarted.Eagerly, null)
    }
