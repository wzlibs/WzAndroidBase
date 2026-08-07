package com.wz.base.core.billing

import com.wz.base.core.billing.di.PremiumProductIds
import com.wz.base.core.common.PremiumGate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * [PremiumGate] derived from [BillingRepository.products]: the user is premium while they own at
 * least one product whose id is in [premiumProductIds] and that product is still owned (Google Play
 * is the source of truth). A consumable product outside the premium set never grants premium.
 * Because `products` updates on every transaction change (purchase, restore, expiry reported by
 * billing), [observePremium] reacts to those changes immediately; before any query result arrives
 * the user is treated as not premium.
 */
class BillingPremiumGate
    @Inject
    constructor(
        private val repository: BillingRepository,
        @param:PremiumProductIds private val premiumProductIds: Set<String>,
    ) : PremiumGate {
        private val premiumFlow =
            repository.products
                .map { products -> products.any { it.owned && it.product.productId in premiumProductIds } }
                .distinctUntilChanged()

        override fun isPremiumBlocking(): Boolean = repository.products.value.any { it.owned && it.product.productId in premiumProductIds }

        override fun observePremium(): Flow<Boolean> = premiumFlow
    }
