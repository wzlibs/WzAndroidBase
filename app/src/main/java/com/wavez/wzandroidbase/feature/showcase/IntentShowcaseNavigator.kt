package com.wavez.wzandroidbase.feature.showcase

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator
import com.wavez.wzandroidbase.feature.showcase.ui.ComposeShowcaseActivity
import com.wavez.wzandroidbase.feature.showcase.ui.ViewShowcaseActivity
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class IntentShowcaseNavigator @Inject constructor(
    @param:ActivityContext private val context: Context,
) : Navigator {
    override fun navigate(target: NavTarget) {
        val destination = when (target) {
            ShowcaseTarget.View -> ViewShowcaseActivity::class.java
            ShowcaseTarget.Compose -> ComposeShowcaseActivity::class.java
            else -> error("Unsupported navigation target: $target")
        }
        context.startActivity(Intent(context, destination))
    }

    override fun back() {
        (context as? Activity)?.finish()
    }
}
