package com.wavez.base.ads.di

import com.wavez.base.common.PremiumGate
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [PremiumGate] as an *optional* binding: `:core:ads` deliberately does not bind a
 * concrete default here. Consumers that need a value (e.g. `WzBaseApplication`) inject
 * `java.util.Optional<PremiumGate>` and supply their own fallback (typically
 * `AllowAllPremiumGate` from `:core:common`) at the point of use.
 *
 * This is required so a future `:billing` module can contribute its own concrete
 * `PremiumGate` binding without a `[Dagger/DuplicateBindings]` conflict against a default
 * bound here (see design spec §13 — `:ads` and `:billing` must never depend on each other, and
 * the shared touch point lives in `:core:common`).
 *
 * Note: a single module cannot both `@BindsOptionalOf` a type *and* separately provide a
 * concrete binding for that same type by consuming its own `Optional<T>` — that is a genuine
 * Dagger dependency cycle (`PremiumGate -> Optional<PremiumGate> -> PremiumGate`),
 * not merely a style choice. Confirmed via `:app:hiltJavaCompileDebug` failing with
 * `[Dagger/DependencyCycle]` when that shape was tried. Resolving the fallback at the injection
 * site (as done in `WzBaseApplication`) is the pattern that actually works.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AdsModule {
    @BindsOptionalOf
    abstract fun bindOptionalPremiumGate(): PremiumGate
}
