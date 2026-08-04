package com.wavez.base.ads

import android.app.Activity
import com.adflow.core.AdFlow
import com.adflow.core.AdFlowError
import com.adflow.core.BlockReason
import com.adflow.core.fullscreen.FullScreenCallback
import com.adflow.core.fullscreen.InterstitialAd
import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator
import java.util.concurrent.atomic.AtomicBoolean

class AdGatedNavigator(
    private val delegate: Navigator,
    private val activity: Activity,
    private val placementId: String,
    private val shouldGate: (NavTarget) -> Boolean = { true },
    private val interstitialForPlacement: (String) -> InterstitialAd = AdFlow::interstitial,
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
        val interstitial = runCatching { interstitialForPlacement(placementId) }.getOrNull()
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
