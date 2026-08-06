package com.wz.base.core.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BundleMapperTest {
    @Test
    fun `maps strings and widened numerics`() {
        val bundle =
            toBundle(
                mapOf(
                    "str" to "abc",
                    "int" to 42,
                    "long" to 42L,
                    "float" to 1.5f,
                    "double" to 2.5,
                ),
            )

        assertEquals("abc", bundle.getString("str"))
        assertEquals(42L, bundle.getLong("int"))
        assertEquals(42L, bundle.getLong("long"))
        assertEquals(1.5, bundle.getDouble("float"), 0.0)
        assertEquals(2.5, bundle.getDouble("double"), 0.0)
    }

    @Test
    fun `maps booleans to long 1 and 0`() {
        val bundle = toBundle(mapOf("yes" to true, "no" to false))

        assertEquals(1L, bundle.getLong("yes"))
        assertEquals(0L, bundle.getLong("no"))
    }

    @Test
    fun `skips null and unsupported types without throwing`() {
        val bundle = toBundle(mapOf("null" to null, "obj" to Any()))

        assertFalse(bundle.containsKey("null"))
        assertFalse(bundle.containsKey("obj"))
    }
}
