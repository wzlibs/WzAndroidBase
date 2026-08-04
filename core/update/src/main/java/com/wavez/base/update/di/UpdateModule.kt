package com.wavez.base.update.di

import com.wavez.base.update.UpdateChecker
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [UpdateChecker] as an *optional* binding (same pattern as `PremiumGate`): no default is
 * bound here, so a consuming app can contribute its own real checker without a
 * `[Dagger/DuplicateBindings]` conflict. Consumers inject `java.util.Optional<UpdateChecker>` and
 * fall back to [com.wavez.base.update.NoOpUpdateChecker].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class UpdateModule {
    @BindsOptionalOf
    abstract fun bindOptionalUpdateChecker(): UpdateChecker
}
