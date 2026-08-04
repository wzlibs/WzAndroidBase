package com.wavez.base.ads

import android.app.Activity
import com.adflow.core.AdFlowError
import com.adflow.core.BlockReason
import com.adflow.core.fullscreen.FullScreenCallback
import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Navigator decorator that shows an interstitial (from [AdGateway]) before delegating navigation.
 *
 * [shouldGate] lets callers skip the ad entirely for specific targets. If the placement is not
 * registered in `AdFlow.initialize{}` (so [AdGateway.interstitial] throws), navigation still
 * continues — the gate must never block the user.
 */
class AdGatedNavigator(
    private val delegate: Navigator,
    private val adGateway: AdGateway,
    private val activity: Activity,
    private val placementId: String,
    private val shouldGate: (NavTarget) -> Boolean = { true },
) : Navigator {
    override fun navigate(target: NavTarget) {
        if (!shouldGate(target)) {
            delegate.navigate(target)
            return
        }

        val hasNavigated = AtomicBoolean(false)
        fun continueNavigation() {
            if (hasNavigated.compareAndSet(false, true)) delegate.navigate(target)
        }
        val interstitial = runCatching { adGateway.interstitial(placementId) }.getOrNull()
        if (interstitial == null) {
            continueNavigation()
            return
        }
        interstitial.show(activity, object : FullScreenCallback {
            override fun onAdDismissed() = continueNavigation()
            override fun onAdFailedToShow(error: AdFlowError) = continueNavigation()
            override fun onAdBlocked(reason: BlockReason) = continueNavigation()
        })
    }

    override fun back() = delegate.back()
}
