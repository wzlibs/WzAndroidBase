package com.wavez.wzandroidbase.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `System follows the system dark theme`() {
        assertTrue(ThemeMode.System.resolve(isSystemDark = true))
        assertFalse(ThemeMode.System.resolve(isSystemDark = false))
    }

    @Test
    fun `Light is always light`() {
        assertFalse(ThemeMode.Light.resolve(isSystemDark = true))
        assertFalse(ThemeMode.Light.resolve(isSystemDark = false))
    }

    @Test
    fun `Dark is always dark`() {
        assertTrue(ThemeMode.Dark.resolve(isSystemDark = true))
        assertTrue(ThemeMode.Dark.resolve(isSystemDark = false))
    }

    @Test
    fun `values exposes exactly System Light Dark`() {
        assertEquals(listOf(ThemeMode.System, ThemeMode.Light, ThemeMode.Dark), ThemeMode.entries)
    }
}
