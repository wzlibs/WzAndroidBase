package com.wz.base.feature.home

import com.wz.base.app.bannerAdRule
import com.wz.base.core.ads.AdServeGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class HomeBannerLayoutTest {
    @Test
    fun `home layout contains banner view with banner placement`() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(layoutFile())
        val banner = document.getElementsByTagName("com.adflow.core.banner.AdFlowBannerView").item(0)

        assertNotNull(banner)
        assertEquals("banner", banner.attributes.getNamedItem("app:adflowPlacementId").nodeValue)
    }

    @Test
    fun `banner rule blocks disabled ads and allows enabled ads`() {
        assertFalse(bannerAdRule(AdServeGate { false }).isAllowed("banner"))
        assertTrue(bannerAdRule(AdServeGate { true }).isAllowed("banner"))
    }

    private fun layoutFile(): File =
        listOf(
            File("app/src/main/res/layout/activity_home.xml"),
            File("src/main/res/layout/activity_home.xml"),
        ).first(File::exists)
}
