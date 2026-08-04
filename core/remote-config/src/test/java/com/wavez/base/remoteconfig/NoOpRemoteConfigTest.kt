package com.wavez.base.remoteconfig

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class NoOpRemoteConfigTest {

    @Test
    fun `isAdsEnabled defaults to true`() {
        assertTrue(NoOpRemoteConfig().isAdsEnabled())
    }

    @Test
    fun `refresh does not throw`() = runTest {
        NoOpRemoteConfig().refresh()
    }
}
