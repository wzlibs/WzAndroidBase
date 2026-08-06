package com.wz.base.core.common

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {
    private class TestViewModel : BaseViewModel<String>() {
        fun load() {
            setState(UiState.Loading)
        }

        fun succeed(value: String) {
            setState(UiState.Success(value))
        }

        fun fail() {
            setState(UiState.Error("boom"))
        }

        fun postMessage() {
            sendEvent(UiEvent.ShowMessage("hi"))
        }
    }

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `starts in Idle`() {
        assertEquals(UiState.Idle, TestViewModel().uiState.value)
    }

    @Test
    fun `setState updates uiState`() {
        runTest {
            val vm = TestViewModel()
            vm.load()
            assertTrue(vm.uiState.value.isLoading)
            vm.succeed("data")
            assertEquals(UiState.Success("data"), vm.uiState.value)
        }
    }

    @Test
    fun `error state not loading`() {
        val vm = TestViewModel()
        vm.fail()
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `sendEvent emits to events flow`() {
        runTest {
            val vm = TestViewModel()
            vm.postMessage()
            val event = vm.events.first()
            assertEquals(UiEvent.ShowMessage("hi"), event)
        }
    }
}
