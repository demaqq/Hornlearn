package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A second tap while a screen fades out must not also close the screen below it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w392dp-h850dp-xhdpi")
class DoubleTapTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun waitFor(tag: String) {
        repeat(300) { rule.waitForIdle(); if (rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) return; Thread.sleep(50) }
        throw AssertionError("Timed out waiting for $tag")
    }
    private fun tap(tag: String) { rule.onNodeWithTag(tag).performClick(); rule.waitForIdle() }
    private fun route() = rule.runOnUiThread { rule.activity.nav!!.currentDestination?.route }

    /** Two taps before the next frame, as a quick double tap lands while the old screen is still on top. */
    private fun doubleTap(tag: String) {
        rule.mainClock.autoAdvance = false
        val node = rule.onNodeWithTag(tag)
        node.performClick()
        node.performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
    }

    @Test fun `double tap on back or close goes back one screen only`() {
        waitFor("setup_done"); tap("setup_done"); waitFor("learn_list")

        tap("tab_practice"); waitFor("open_letters")
        tap("open_letters"); waitFor("letters_1")
        doubleTap("back")
        assertEquals("practice", route())

        rule.runOnUiThread { rule.activity.nav!!.navigate("lesson/amharic_greet_w0") }
        waitFor("close_lesson")
        // Nothing answered yet, so closing needs no confirmation.
        doubleTap("close_lesson")
        assertEquals("practice", route())
        waitFor("open_letters")
    }
}
