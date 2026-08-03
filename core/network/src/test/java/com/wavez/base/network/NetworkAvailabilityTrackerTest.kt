package com.wavez.base.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkAvailabilityTrackerTest {

    @Test
    fun `isConnected is false initially`() {
        assertFalse(NetworkAvailabilityTracker().isConnected.value)
    }

    @Test
    fun `isConnected becomes true when a network becomes available`() {
        val tracker = NetworkAvailabilityTracker()

        tracker.onNetworkAvailable("wifi")

        assertTrue(tracker.isConnected.value)
    }

    @Test
    fun `isConnected becomes false when the only network is lost`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")

        tracker.onNetworkLost("wifi")

        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `isConnected stays true when one of two networks is lost`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")
        tracker.onNetworkAvailable("cellular")

        tracker.onNetworkLost("wifi")

        assertTrue(tracker.isConnected.value)
    }
}
