package com.wz.base.navigation

import android.content.Context
import android.content.Intent
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.feature.home.HomeActivity
import com.wz.base.feature.onboarding.OnboardingActivity
import com.wz.base.feature.settings.SettingsActivity
import com.wz.base.language.LanguageSelectionActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Real [Navigator]: maps [NavTarget] to Activities with intent flags that clear the back stack
 * so Back never returns to splash after navigating forward.
 */
@Singleton
class AppNavigator
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : Navigator {
        override fun navigate(target: NavTarget) {
            val intent =
                when (target) {
                    NavTarget.LanguageSelection -> Intent(context, LanguageSelectionActivity::class.java)
                    NavTarget.Onboarding -> Intent(context, OnboardingActivity::class.java)
                    NavTarget.Home -> Intent(context, HomeActivity::class.java)
                    NavTarget.Settings -> Intent(context, SettingsActivity::class.java)
                }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            if (target != NavTarget.Settings) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            context.startActivity(intent)
        }
    }
