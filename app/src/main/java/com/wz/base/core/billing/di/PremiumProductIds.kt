package com.wz.base.core.billing.di

import javax.inject.Qualifier

/**
 * Qualifier for the set of product ids that grant premium entitlement when owned. Configured by
 * the app (see [com.wz.base.feature.premium.PremiumProducts]) and injected into
 * [com.wz.base.core.billing.BillingPremiumGate] so `core/billing` never depends on `feature/premium`.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PremiumProductIds
