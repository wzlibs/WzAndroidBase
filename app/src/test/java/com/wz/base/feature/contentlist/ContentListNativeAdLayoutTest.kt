package com.wz.base.feature.contentlist

import com.wz.base.app.nativeAdRule
import com.wz.base.core.ads.AdServeGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ContentListNativeAdLayoutTest {
    @Test
    fun `native ad item layout contains native ad view with native placement`() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(layoutFile())
        val nativeAd = document.documentElement

        assertNotNull(nativeAd)
        assertEquals("com.adflow.core.nativead.AdFlowNativeAdView", nativeAd.tagName)
        assertEquals("native", nativeAd.attributes.getNamedItem("app:adflowPlacementId").nodeValue)
    }

    @Test
    fun `native ad rule blocks disabled ads and allows enabled ads`() {
        assertFalse(nativeAdRule(AdServeGate { false }).isAllowed("native"))
        assertTrue(nativeAdRule(AdServeGate { true }).isAllowed("native"))
    }

    private fun layoutFile(): File =
        listOf(
            File("app/src/main/res/layout/item_content_native_ad.xml"),
            File("src/main/res/layout/item_content_native_ad.xml"),
        ).first(File::exists)
}
