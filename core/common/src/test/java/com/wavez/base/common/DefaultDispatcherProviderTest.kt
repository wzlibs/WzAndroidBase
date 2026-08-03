package com.wavez.base.common

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultDispatcherProviderTest {

    private val provider = DefaultDispatcherProvider()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `io returns Dispatchers IO`() {
        assertSame(Dispatchers.IO, provider.io)
    }

    @Test
    fun `default returns Dispatchers Default`() {
        assertSame(Dispatchers.Default, provider.default)
    }

    @Test
    fun `main returns the dispatcher installed via Dispatchers setMain`() {
        assertSame(Dispatchers.Main, provider.main)
    }
}
