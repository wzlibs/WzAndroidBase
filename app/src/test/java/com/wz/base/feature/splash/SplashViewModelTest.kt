package com.wz.base.feature.splash

import android.app.Activity
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.ads.AdState
import com.wz.base.core.data.local.datastore.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val settingsRepository: SettingsRepository = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        whenever(settingsRepository.onboardingDone).thenReturn(flowOf(true))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(adGateway: FakeAdGateway): SplashViewModel = SplashViewModel(settingsRepository, adGateway)

    /** Mimics SplashActivity observing requestConsent and calling the gateway. */
    private fun simulateConsentResolved(vm: SplashViewModel) = vm.onConsentResolved()

    /** Mimics SplashActivity observing showAdRequested and calling the gateway. */
    private fun simulateShowRequest(
        vm: SplashViewModel,
        ad: FakeAdGateway,
        activity: Activity,
    ) {
        if (vm.showAdRequested.value) {
            ad.showInterstitial(activity, AdPlacements.SPLASH_INTERSTITIAL) {
                vm.onAdClosed()
            }
        }
    }

    @Test
    fun `loads interstitials on start after consent`() {
        val ad = FakeAdGateway()
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        simulateConsentResolved(vm)
        dispatcher.scheduler.runCurrent()
        assertEquals(1, ad.loadCalls(AdPlacements.SPLASH_INTERSTITIAL))
        assertEquals(1, ad.loadCalls(AdPlacements.NAVIGATION_INTERSTITIAL))
        assertEquals(1, ad.loadCalls(AdPlacements.APP_OPEN))
    }

    @Test
    fun `does not load interstitials before consent resolved`() {
        val ad = FakeAdGateway()
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        assertEquals(0, ad.loadCalls(AdPlacements.SPLASH_INTERSTITIAL))
        assertEquals(0, ad.loadCalls(AdPlacements.NAVIGATION_INTERSTITIAL))
        assertEquals(0, ad.loadCalls(AdPlacements.APP_OPEN))
        assertTrue(vm.requestConsent.value)
        vm.onConsentResolved()
        dispatcher.scheduler.runCurrent()
        assertEquals(1, ad.loadCalls(AdPlacements.SPLASH_INTERSTITIAL))
        assertEquals(1, ad.loadCalls(AdPlacements.NAVIGATION_INTERSTITIAL))
        assertEquals(1, ad.loadCalls(AdPlacements.APP_OPEN))
        assertFalse(vm.requestConsent.value)
    }

    @Test
    fun `does not show ad before minimum wait even if loaded`() {
        val ad = FakeAdGateway(initialState = AdState.Loaded)
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        simulateConsentResolved(vm)
        dispatcher.scheduler.runCurrent()
        dispatcher.scheduler.advanceTimeBy(SplashViewModel.MIN_WAIT - 1.milliseconds)
        dispatcher.scheduler.runCurrent()
        assertFalse(vm.showAdRequested.value)
        assertNull(vm.startTarget.value)
    }

    @Test
    fun `requests ad as soon as loaded after minimum wait`() {
        val ad = FakeAdGateway()
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        simulateConsentResolved(vm)
        dispatcher.scheduler.runCurrent()
        ad.state.value = AdState.Loaded
        dispatcher.scheduler.advanceTimeBy(SplashViewModel.MIN_WAIT)
        dispatcher.scheduler.runCurrent()
        assertTrue(vm.showAdRequested.value)
        assertNull(vm.startTarget.value)
    }

    @Test
    fun `navigates without showing when ad never loads by max wait`() {
        val ad = FakeAdGateway(initialState = AdState.Idle)
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        simulateConsentResolved(vm)
        dispatcher.scheduler.runCurrent()
        dispatcher.scheduler.advanceTimeBy(SplashViewModel.MAX_WAIT)
        dispatcher.scheduler.runCurrent()
        assertFalse(vm.showAdRequested.value)
        assertEquals(true, vm.startTarget.value)
    }

    @Test
    fun `ad shows then navigates on close`() {
        val ad = FakeAdGateway()
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        simulateConsentResolved(vm)
        dispatcher.scheduler.runCurrent()
        ad.state.value = AdState.Loaded
        dispatcher.scheduler.advanceTimeBy(SplashViewModel.MIN_WAIT)
        dispatcher.scheduler.runCurrent()
        simulateShowRequest(vm, ad, Activity())
        assertTrue(ad.shown)
        ad.dismiss()
        dispatcher.scheduler.runCurrent()
        assertEquals(true, vm.startTarget.value)
    }

    @Test
    fun `does not navigate at max wait while ad is showing`() {
        val ad = FakeAdGateway()
        val vm = createViewModel(ad)
        dispatcher.scheduler.runCurrent()
        simulateConsentResolved(vm)
        dispatcher.scheduler.runCurrent()
        ad.state.value = AdState.Loaded
        dispatcher.scheduler.advanceTimeBy(SplashViewModel.MIN_WAIT)
        dispatcher.scheduler.runCurrent()
        simulateShowRequest(vm, ad, Activity())
        assertTrue(ad.shown)
        // Ad is showing; max wait elapses — must NOT navigate yet.
        dispatcher.scheduler.advanceTimeBy(SplashViewModel.MAX_WAIT - SplashViewModel.MIN_WAIT)
        dispatcher.scheduler.runCurrent()
        assertNull(vm.startTarget.value)
        // After dismissal — navigate.
        ad.dismiss()
        dispatcher.scheduler.runCurrent()
        assertEquals(true, vm.startTarget.value)
    }
}
