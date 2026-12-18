package com.example

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Rule
import org.junit.Test

class ReviewScreens {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun tap(tag: String) {
        ui.waitUntil(20000) { ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag(tag).performClick()
        ui.waitForIdle()
    }

    private fun capture(name: String, tag: String) {
        ui.waitUntil(20000) { ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag(tag).assertIsDisplayed()
        Thread.sleep(2200) // Allow asynchronous bitmap rendering and screen transitions.
        ui.waitForIdle()
        saveFrame(name)
    }

    private fun saveFrame(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = ui.onRoot().captureToImage().asAndroidBitmap()
        File(instrumentation.targetContext.filesDir, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }

    @Test fun review() {
        tap("onboarding_skip_btn")
        capture("01-home", "gallery_search")
        ui.onAllNodes(hasTestTagPrefix("widget_card_")).onFirst().performClick()
        capture("02-customize", "studio_pin_btn")
        tap("studio_save_btn")
        Thread.sleep(3500)
        tap("studio_back_btn")
        tap("nav_my_widgets")
        capture("03-library", "nav_my_widgets")
        ui.mainClock.autoAdvance = false
        try {
            ui.onNodeWithText("+ Create").performClick()
            ui.mainClock.advanceTimeBy(180)
            ui.onNodeWithTag("create_reveal").assertIsDisplayed()
            saveFrame("06-create")
        } finally {
            ui.mainClock.autoAdvance = true
        }
        capture("04-builder", "builder_pin_btn")
        tap("builder_slot_hit_0")
        ui.onNodeWithText("Hide preview").performClick()
        ui.onNodeWithText("Preview").performClick()
        tap("builder_back_btn")
        tap("nav_settings")
        capture("05-settings", "nav_settings")
        ui.onNodeWithText("Appearance").performClick()
        ui.onNodeWithText("Choose your theme").assertIsDisplayed()
        tap("nav_explore")
        tap("create_widget")
        ui.onNodeWithTag("builder_pin_btn").assertIsDisplayed()
    }

    private fun hasTestTagPrefix(prefix: String) = SemanticsMatcher("widget preview") {
        it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.TestTag) &&
            it.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag].startsWith(prefix)
    }
}
