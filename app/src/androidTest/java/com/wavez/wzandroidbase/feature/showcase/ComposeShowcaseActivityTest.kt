package com.wavez.wzandroidbase.feature.showcase

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.wavez.wzandroidbase.feature.showcase.ui.ComposeShowcaseActivity
import org.junit.Rule
import org.junit.Test

class ComposeShowcaseActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComposeShowcaseActivity>()

    @Test
    fun rendersTheComposeShowcaseLabel() {
        composeRule.onNodeWithText("Jetpack Compose").assertIsDisplayed()
    }
}
