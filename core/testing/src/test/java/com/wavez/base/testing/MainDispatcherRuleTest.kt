package com.wavez.base.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRuleTest {

    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(dispatcher)

    @Test
    fun `runs Dispatchers Main work on the provided dispatcher`() {
        var ran = false

        kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
            ran = true
        }
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(ran)
    }
}
