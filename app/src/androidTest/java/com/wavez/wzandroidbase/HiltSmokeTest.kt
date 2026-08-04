package com.wavez.wzandroidbase

import com.wavez.base.ads.AdFlowGateway
import com.wavez.base.ads.AdGateway
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Proves the Hilt test harness works end-to-end: `HiltTestRunner` installs [dagger.hilt.android.
 * testing.HiltTestApplication], the test Hilt SingletonComponent aggregates the app's modules, and
 * field injection resolves a real binding from `:core:ads`.
 */
@HiltAndroidTest
class HiltSmokeTest {

    @Inject lateinit var adGateway: AdGateway

    @Test
    fun hiltResolvesAdGateway() {
        assertNotNull(adGateway)
        assertTrue(adGateway is AdFlowGateway)
    }
}
