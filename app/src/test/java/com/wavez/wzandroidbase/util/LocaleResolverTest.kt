package com.wavez.wzandroidbase.util

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class LocaleResolverTest {

    @Test
    fun `null tag falls back to the system locale`() {
        val fallback = Locale("en", "US")
        assertEquals(fallback, LocaleResolver.resolve(tag = null, fallback = fallback))
    }

    @Test
    fun `blank tag falls back to the system locale`() {
        val fallback = Locale("en", "US")
        assertEquals(fallback, LocaleResolver.resolve(tag = "  ", fallback = fallback))
    }

    @Test
    fun `valid language tag resolves to the matching locale`() {
        assertEquals(Locale("vi"), LocaleResolver.resolve("vi"))
        assertEquals(Locale("en"), LocaleResolver.resolve("en"))
    }

    @Test
    fun `language-region tag resolves correctly`() {
        val resolved = LocaleResolver.resolve("pt-BR", fallback = Locale("en", "US"))
        assertEquals(Locale("pt", "BR"), resolved)
    }

    @Test
    fun `malformed tag falls back to the system locale`() {
        val fallback = Locale("en", "US")
        assertEquals(fallback, LocaleResolver.resolve("not a valid tag!!!", fallback = fallback))
    }
}
