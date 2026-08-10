package com.wz.base.core.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

/** Shows App Open only after the process has genuinely left and re-entered foreground. */
class AppOpenForegroundController(
    private val adGateway: AdGateway,
) {
    private var hasBackgroundedOnce = false
    private var pendingShow = false
    private var started = false
    private var currentActivity: Activity? = null

    internal val activityCallbacks =
        object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                this@AppOpenForegroundController.onActivityResumed(activity)
            }

            override fun onActivityPaused(activity: Activity) {
                if (currentActivity === activity) currentActivity = null
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

            override fun onActivityStarted(activity: Activity) = Unit

            override fun onActivityStopped(activity: Activity) = Unit

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

            override fun onActivityDestroyed(activity: Activity) = Unit
        }

    private val processObserver =
        object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                onProcessStarted()
            }

            override fun onStop(owner: LifecycleOwner) {
                onProcessStopped()
            }
        }

    fun register(application: Application) {
        if (started) return
        started = true
        application.registerActivityLifecycleCallbacks(activityCallbacks)
        ProcessLifecycleOwner.get().lifecycle.addObserver(processObserver)
    }

    internal fun onProcessStarted() {
        if (!hasBackgroundedOnce) return
        if (currentActivity == null) {
            pendingShow = true
        } else {
            showIfPossible()
        }
    }

    internal fun onProcessStopped() {
        hasBackgroundedOnce = true
        pendingShow = false
        currentActivity = null
    }

    internal fun onActivityResumed(activity: Activity) {
        currentActivity = activity
        if (!pendingShow) return
        pendingShow = false
        showIfPossible()
    }

    private fun showIfPossible() {
        currentActivity?.let { activity ->
            adGateway.showAppOpen(activity, AdPlacements.APP_OPEN) {}
        }
    }
}
