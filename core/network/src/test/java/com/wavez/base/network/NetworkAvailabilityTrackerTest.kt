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

    @Test
    fun `reset clears isConnected after having been true`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")
        assertTrue(tracker.isConnected.value)

        tracker.reset()

        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `reset clears multiple tracked networks so a later single loss does not resurrect isConnected`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")
        tracker.onNetworkAvailable("cellular")

        tracker.reset()
        assertFalse(tracker.isConnected.value)

        // If reset had failed to clear the internal set, losing a network that was never
        // re-registered after reset could still leave stale entries behind.
        tracker.onNetworkLost("cellular")

        assertFalse(tracker.isConnected.value)
    }
}
