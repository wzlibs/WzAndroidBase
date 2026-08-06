package com.wz.base.core.update.di

import com.wz.base.core.update.UpdateChecker
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [UpdateChecker] as an optional binding. Real impls bind
 * `@Binds UpdateChecker` with `@Singleton`.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class UpdateOptionalModule {
    @BindsOptionalOf
    abstract fun bindOptionalUpdateChecker(): UpdateChecker
}
