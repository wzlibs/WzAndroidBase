package com.wz.base.core.billing

import com.wz.base.core.common.ApplicationScope
import com.wz.base.core.common.PremiumGate
import com.wz.base.core.data.local.datastore.PremiumCacheStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

/**
 * [PremiumGate] combining the Google Play source of truth ([BillingPremiumProvider]) with the last
 * known state persisted on device ([PremiumCacheStore]).
 *
 * The gate starts from the cached value (applied immediately on app start; `false` when nothing was
 * ever saved) and then listens to [BillingPremiumProvider.premium]: every new non-`null` result
 * updates the gate and overwrites the cache, while a `null` result (no query result yet) keeps the
 * current value and does not touch the cache.
 */
class CachedPremiumGate
    @Inject
    constructor(
        private val provider: BillingPremiumProvider,
        private val cache: PremiumCacheStore,
        @param:ApplicationScope private val scope: CoroutineScope,
    ) : PremiumGate {
    private val premium = MutableStateFlow(runBlocking { cache.read() ?: false })

    init {
        scope.launch {
            provider.premium
                .filterNotNull()
                .distinctUntilChanged()
                .collect { value ->
                    premium.value = value
                    cache.write(value)
                }
        }
    }

    override fun isPremiumBlocking(): Boolean = premium.value

    override fun observePremium(): Flow<Boolean> = premium
}
