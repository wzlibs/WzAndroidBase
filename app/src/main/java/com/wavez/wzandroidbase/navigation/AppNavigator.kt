package com.wavez.wzandroidbase.navigation

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator
import com.wavez.wzandroidbase.feature.home.ui.HomeActivity
import com.wavez.wzandroidbase.feature.onboarding.ui.OnboardingActivity
import com.wavez.wzandroidbase.feature.paywall.ui.PaywallActivity
import com.wavez.wzandroidbase.feature.settings.ui.SettingsActivity
import com.wavez.wzandroidbase.feature.showcase.ui.ComposeShowcaseActivity
import com.wavez.wzandroidbase.feature.showcase.ui.ViewShowcaseActivity
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/** Intent-based [Navigator] for every [AppTarget] destination of the base app. */
class AppNavigator @Inject constructor(
    @param:ActivityContext private val context: Context,
) : Navigator {

    override fun navigate(target: NavTarget) {
        val destination = when (target) {
            AppTarget.Home -> HomeActivity::class.java
            AppTarget.Settings -> SettingsActivity::class.java
            AppTarget.Onboarding -> OnboardingActivity::class.java
            AppTarget.Paywall -> PaywallActivity::class.java
            AppTarget.ViewShowcase -> ViewShowcaseActivity::class.java
            AppTarget.ComposeShowcase -> ComposeShowcaseActivity::class.java
            else -> error("Unsupported navigation target: $target")
        }
        context.startActivity(Intent(context, destination))
    }

    override fun back() {
        (context as? Activity)?.finish()
    }
}
