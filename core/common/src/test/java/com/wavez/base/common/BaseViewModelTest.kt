package com.wavez.base.common

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private data class TestEvent(val payload: String) : UiEvent

private class TestViewModel : BaseViewModel() {
    fun trigger(payload: String) = sendEvent(TestEvent(payload))
}

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sendEvent emits on events flow`() = runTest {
        val viewModel = TestViewModel()

        viewModel.events.test {
            viewModel.trigger("hello")
            assertEquals(TestEvent("hello"), awaitItem())
        }
    }
}
