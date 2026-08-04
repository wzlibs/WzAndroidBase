package com.wavez.base.billing.di

import android.content.Context
import com.src.billing_library.AdjustIapTracker
import com.src.billing_library.BillingLibrary
import com.src.billing_library.GooglePlayBillingLibrary
import com.wavez.base.billing.EntitlementRepository
import com.wavez.base.billing.EntitlementRepositoryImpl
import com.wavez.base.common.PremiumGate
import dagger.Binds
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Optional
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingBindings {
    @Binds
    @Singleton
    abstract fun bindEntitlementRepository(impl: EntitlementRepositoryImpl): EntitlementRepository

    @Binds
    @Singleton
    abstract fun bindPremiumGate(impl: EntitlementRepositoryImpl): PremiumGate

    @BindsOptionalOf
    abstract fun bindOptionalAdjustIapTracker(): AdjustIapTracker
}

@Module
@InstallIn(SingletonComponent::class)
object BillingModule {
    @Provides
    @Singleton
    fun provideBillingLibrary(
        @ApplicationContext context: Context,
        adjustTracker: Optional<AdjustIapTracker>,
    ): BillingLibrary = GooglePlayBillingLibrary(context, adjustTracker.orElse(null))
}
