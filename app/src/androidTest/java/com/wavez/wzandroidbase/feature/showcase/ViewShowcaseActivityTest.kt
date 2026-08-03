package com.wavez.wzandroidbase.feature.showcase

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.wavez.wzandroidbase.R
import com.wavez.wzandroidbase.feature.showcase.ui.ViewShowcaseActivity
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId

@RunWith(AndroidJUnit4::class)
@LargeTest
class ViewShowcaseActivityTest {
    @Test
    fun rendersTheViewShowcaseAction() {
        ActivityScenario.launch(ViewShowcaseActivity::class.java).use {
            onView(withId(R.id.openCompose)).check(matches(isDisplayed()))
        }
    }
}
