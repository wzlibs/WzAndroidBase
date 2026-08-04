package com.wavez.base.ads

import android.app.Activity
import com.adflow.core.BlockReason
import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator
import com.wavez.base.testing.FakeAdGateway
import com.wavez.base.testing.FakeInterstitialAd
import org.junit.Assert.assertEquals
import org.junit.Test

class AdGatedNavigatorTest {
    @Test
    fun `continues navigation once when an ad is blocked then dismissed`() {
        val delegate = RecordingNavigator()
        val interstitial = FakeInterstitialAd()
        val gateway = FakeAdGateway().apply { interstitialResult = interstitial }
        val navigator = AdGatedNavigator(
            delegate = delegate,
            adGateway = gateway,
            activity = Activity(),
            placementId = "navigation",
        )

        navigator.navigate(TestTarget)
        interstitial.simulateBlocked(BlockReason.STILL_LOADING)
        interstitial.simulateDismissed()

        assertEquals(listOf(TestTarget), delegate.targets)
    }

    @Test
    fun `continues navigation when adGateway throws exception for unregistered placement`() {
        val delegate = RecordingNavigator()
        val throwingGateway = object : com.wavez.base.ads.AdGateway {
            override fun interstitial(placementId: String) =
                throw IllegalStateException("Placement not registered")
            override fun rewarded(placementId: String) = error("unused")
            override fun appOpen(placementId: String) = error("unused")
            override fun banner(placementId: String) = error("unused")
            override fun native(placementId: String) = error("unused")
        }
        val navigator = AdGatedNavigator(
            delegate = delegate,
            adGateway = throwingGateway,
            activity = Activity(),
            placementId = "navigation",
        )

        navigator.navigate(TestTarget)

        assertEquals(listOf(TestTarget), delegate.targets)
    }

    @Test
    fun `interstitial is requested with the configured placementId`() {
        val delegate = RecordingNavigator()
        val gateway = FakeAdGateway()
        val navigator = AdGatedNavigator(
            delegate = delegate,
            adGateway = gateway,
            activity = Activity(),
            placementId = "showcase_navigation_interstitial",
        )

        navigator.navigate(TestTarget)
        gateway.interstitialResult.simulateDismissed()

        assertEquals(listOf("showcase_navigation_interstitial"), gateway.interstitialRequests)
        assertEquals(listOf(TestTarget), delegate.targets)
    }

    @Test
    fun `delegates immediately for targets excluded by shouldGate`() {
        val delegate = RecordingNavigator()
        val gateway = FakeAdGateway()
        val navigator = AdGatedNavigator(
            delegate = delegate,
            adGateway = gateway,
            activity = Activity(),
            placementId = "navigation",
            shouldGate = { it != TestTarget },
        )

        navigator.navigate(TestTarget)

        assertEquals(listOf(TestTarget), delegate.targets)
        assertEquals(emptyList<String>(), gateway.interstitialRequests)
    }

    @Test
    fun `back delegates to the wrapped navigator`() {
        val delegate = RecordingNavigator()
        val navigator = AdGatedNavigator(
            delegate = delegate,
            adGateway = FakeAdGateway(),
            activity = Activity(),
            placementId = "navigation",
        )

        navigator.back()

        assertEquals(1, delegate.backCallCount)
    }

    private data object TestTarget : NavTarget

    private class RecordingNavigator : Navigator {
        val targets = mutableListOf<NavTarget>()
        var backCallCount: Int = 0

        override fun navigate(target: NavTarget) {
            targets += target
        }

        override fun back() {
            backCallCount += 1
        }
    }
}
