package com.wz.base.core.remoteconfig

import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteConfigApplierDispatcherTest {
    @Test
    fun `applies every registered applier with the store`() {
        val store = FakeRemoteConfigStore()
        val applied = mutableListOf<RemoteConfigStore>()

        val dispatcher =
            RemoteConfigApplierDispatcher(
                setOf(
                    RemoteConfigApplier { applied += it },
                    RemoteConfigApplier { applied += it },
                ),
            )

        dispatcher.applyAll(store)

        assertEquals(listOf(store, store), applied)
    }
}
