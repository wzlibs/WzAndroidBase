package com.wz.base.billing.di

import android.content.Context
import com.src.billing_library.BillingLibrary
import com.src.billing_library.GooglePlayBillingLibrary
import com.wz.base.billing.BillingProductConfig
import com.wz.base.billing.EntitlementRepository
import com.wz.base.billing.EntitlementRepositoryImpl
import com.wz.base.common.PremiumGate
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

    @Provides
    @Singleton
    fun provideBillingProductConfig(): BillingProductConfig = BillingProductConfig.DEFAULT
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {
    @Binds
    @Singleton
    abstract fun bindEntitlementRepository(impl: EntitlementRepositoryImpl): EntitlementRepository

    @Binds
    @Singleton
    abstract fun bindPremiumGate(impl: EntitlementRepositoryImpl): PremiumGate
}
