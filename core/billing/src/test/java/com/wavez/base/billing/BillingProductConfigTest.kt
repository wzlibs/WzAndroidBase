package com.wavez.base.billing

import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import org.junit.Test

class BillingProductConfigTest {

    @Test(expected = IllegalArgumentException::class)
    fun `init throws when premiumProductIds is empty`() {
        BillingProductConfig(
            premiumProductIds = emptySet(),
            subs = listOf(
                BillingProduct("sub1", BillingProductType.SUBS)
            )
        )
    }
}
