package com.wavez.base.ui

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.wavez.base.common.ConnectivityMonitor
import com.wavez.base.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Minimal [LifecycleOwner] whose state can be driven directly, without Robolectric/instrumentation. */
private class FakeLifecycleOwner : LifecycleOwner {
    val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry
}

private class FakeConnectivityMonitor : ConnectivityMonitor {
    override val isConnected = MutableStateFlow(false)
}

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectivityDelegateTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `no callbacks fire until the lifecycle reaches STARTED`() = runTest {
        val owner = FakeLifecycleOwner()
        val monitor = FakeConnectivityMonitor()
        var lost = 0
        var restored = 0
        ConnectivityDelegate(owner, monitor, onLost = { lost += 1 }, onRestored = { restored += 1 })

        monitor.isConnected.value = true
        runCurrent()

        assertEquals(0, restored)
        assertEquals(0, lost)
    }

    @Test
    fun `onRestored fires when connectivity changes from disconnected to connected`() = runTest {
        val owner = FakeLifecycleOwner()
        val monitor = FakeConnectivityMonitor()
        var lost = 0
        var restored = 0
        ConnectivityDelegate(owner, monitor, onLost = { lost += 1 }, onRestored = { restored += 1 })

        owner.registry.currentState = Lifecycle.State.STARTED
        runCurrent()

        monitor.isConnected.value = true
        runCurrent()

        assertEquals(1, restored)
        assertEquals(0, lost)
    }

    @Test
    fun `onLost fires when connectivity changes from connected to disconnected`() = runTest {
        val owner = FakeLifecycleOwner()
        val monitor = FakeConnectivityMonitor()
        var lost = 0
        var restored = 0
        ConnectivityDelegate(owner, monitor, onLost = { lost += 1 }, onRestored = { restored += 1 })

        owner.registry.currentState = Lifecycle.State.STARTED
        runCurrent()

        monitor.isConnected.value = true
        runCurrent()
        monitor.isConnected.value = false
        runCurrent()

        assertEquals(1, restored)
        assertEquals(1, lost)
    }

    @Test
    fun `initial emission does not count as a transition`() = runTest {
        val owner = FakeLifecycleOwner()
        val monitor = FakeConnectivityMonitor()
        monitor.isConnected.value = true
        var lost = 0
        var restored = 0
        ConnectivityDelegate(owner, monitor, onLost = { lost += 1 }, onRestored = { restored += 1 })

        owner.registry.currentState = Lifecycle.State.STARTED
        runCurrent()

        assertEquals(0, restored)
        assertEquals(0, lost)
    }

    @Test
    fun `callbacks stop when the lifecycle drops below STARTED`() = runTest {
        val owner = FakeLifecycleOwner()
        val monitor = FakeConnectivityMonitor()
        var lost = 0
        var restored = 0
        ConnectivityDelegate(owner, monitor, onLost = { lost += 1 }, onRestored = { restored += 1 })

        owner.registry.currentState = Lifecycle.State.STARTED
        runCurrent()
        owner.registry.currentState = Lifecycle.State.CREATED
        runCurrent()

        monitor.isConnected.value = true
        runCurrent()

        assertEquals(0, restored)
    }
}
