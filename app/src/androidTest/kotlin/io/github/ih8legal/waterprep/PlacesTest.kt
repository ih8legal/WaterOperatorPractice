package io.github.ih8legal.waterprep

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import io.github.ih8legal.waterprep.study.Area
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource

/** The first time that the app is opened. */
class PlacesTest {
    @get:Rule(order = 0)
    val fresh =
        object : ExternalResource() {
            override fun before() {
                File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "study").deleteRecursively()
            }
        }

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    @Test fun stateIsAskedForAndCanBeChanged() {
        val model = ViewModelProvider(app.activity)[StudyModel::class.java]
        app.shoot("r-states")
        app.onNodeWithText("Search").performTextInput("oreg")
        app.onNodeWithText("Oregon").performClick()
        app.shoot("s-oregon")
        app.onNodeWithText("Done").performClick()
        app.onNodeWithText("Oregon").assertIsDisplayed()
        app.runOnUiThread { model.openExam() }
        app.waitForIdle()
        assertEquals(27, model.saved.exam!!.questions.count { it.area == Area.Quality })
        app.runOnUiThread { model.back() }

        app.onNodeWithText("Details").performClick()
        app.onNodeWithText("Choose another state").performClick()
        app.onNodeWithText("Search").performTextInput("washington")
        app.onNodeWithText("Washington").performClick()
        app.onNodeWithText("Done").performClick()
        assertEquals("WA", model.saved.state)
        app.shoot("t-home-state")
    }
}
