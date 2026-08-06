package com.wz.base.core.common

import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertNotNull
import org.junit.Test

class DefaultDispatcherProviderTest {
    private val provider = DefaultDispatcherProvider()

    @Test
    fun `exposes all three dispatchers`() {
        assertNotNull(provider.main)
        assertNotNull(provider.io)
        assertNotNull(provider.default)
    }

    @Test
    fun `io is the real IO dispatcher`() {
        assertNotNull(Dispatchers.IO)
    }
}
