package com.wavez.base.designsystem

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.wavez.base.common.UiEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

private data object TestEvent : UiEvent

/** Minimal [LifecycleOwner] whose state can be driven directly, without Robolectric/instrumentation. */
private class FakeLifecycleOwner : LifecycleOwner {
    val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry
}

/**
 * Regression coverage for the C1 fix: [EventEffect] must only consume the (single-consumer,
 * Channel-backed) events flow while the lifecycle is at least STARTED, so an event emitted while
 * the screen is backgrounded stays buffered in the channel instead of being taken off it and
 * silently dropped.
 *
 * [EventEffect] itself is a `@Composable` and can't be invoked outside a Compose host; this
 * module has no Compose UI test rule configured (no `androidx.compose.ui.test.junit4` dependency,
 * unlike `:app`'s instrumentation tests), so exercising the composable end-to-end is not
 * practical here. Instead this drives [collectEventsWhileStarted] directly — the exact
 * lifecycle-gating logic [EventEffect] delegates to — with a real [LifecycleRegistry] standing in
 * for [androidx.lifecycle.compose.LocalLifecycleOwner].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EventEffectLogicTest {

    @Test
    fun `event sent before the lifecycle reaches STARTED is delivered once it does`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val owner = FakeLifecycleOwner()
            val channel = Channel<UiEvent>(Channel.UNLIMITED)
            val received = mutableListOf<UiEvent>()
            val job = launch { collectEventsWhileStarted(owner, channel.receiveAsFlow()) { received += it } }

            channel.send(TestEvent)
            runCurrent()
            assertEquals(
                "event must not be delivered before the lifecycle is STARTED",
                emptyList<UiEvent>(),
                received,
            )

            owner.registry.currentState = Lifecycle.State.STARTED
            runCurrent()

            assertEquals(listOf(TestEvent), received)
            job.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `event sent while STOPPED is buffered in the channel and delivered once STARTED resumes`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val owner = FakeLifecycleOwner()
            val channel = Channel<UiEvent>(Channel.UNLIMITED)
            val received = mutableListOf<UiEvent>()
            val job = launch { collectEventsWhileStarted(owner, channel.receiveAsFlow()) { received += it } }

            owner.registry.currentState = Lifecycle.State.STARTED
            runCurrent()

            // Simulate the screen being backgrounded (ON_STOP): collection is cancelled, but the
            // channel is untouched, so anything sent now must not be lost.
            owner.registry.currentState = Lifecycle.State.CREATED
            runCurrent()
            channel.send(TestEvent)
            runCurrent()
            assertEquals(
                "event sent while STOPPED must stay buffered, not be dropped",
                emptyList<UiEvent>(),
                received,
            )

            // Foregrounded again (ON_START): collection resumes and drains the buffered event.
            owner.registry.currentState = Lifecycle.State.STARTED
            runCurrent()

            assertEquals(listOf(TestEvent), received)
            job.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }
}
