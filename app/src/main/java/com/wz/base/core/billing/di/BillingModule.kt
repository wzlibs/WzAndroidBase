package com.wz.base.core.billing.di

import android.content.Context
import com.src.billing_library.BillingLibrary
import com.src.billing_library.GooglePlayBillingLibrary
import com.src.billing_library.model.product.BillingProduct
import com.wz.base.core.billing.BillingRepository
import com.wz.base.core.billing.BillingRepositoryImpl
import com.wz.base.feature.premium.PremiumProducts
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BillingLibraryModule {
    @Provides
    @Singleton
    fun provideBillingLibrary(
        @ApplicationContext context: Context,
    ): BillingLibrary = GooglePlayBillingLibrary(context.applicationContext)

    /** Products the purchase screen sells. Edit [PremiumProducts] to configure the app. */
    @Provides
    @Singleton
    fun provideBillingProducts(): List<BillingProduct> = PremiumProducts.PRODUCTS
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {
    @Binds
    @Singleton
    abstract fun bindBillingRepository(impl: BillingRepositoryImpl): BillingRepository
}
