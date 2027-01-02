package io.github.ih8legal.waterprep

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.Cert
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
        app.shoot("u-exams-oregon")
        app.onNodeWithText("Distribution Class I").assertIsDisplayed()
        app.onNodeWithText("Done").performClick()
        app.onNodeWithText("Oregon").assertIsDisplayed()
        app.runOnUiThread { model.openExam() }
        app.waitForIdle()
        assertEquals(27, model.saved.exam!!.questions.count { it.area == Area.Quality })
        app.runOnUiThread { model.back() }

        app.onNodeWithText("Details").performClick()
        app.onNodeWithText("Choose another place").performClick()
        app.onNodeWithText("Search").performTextInput("colum")
        app.shoot("s-search-canada")
        app.onNodeWithText("British Columbia").performClick()
        app.shoot("s-british-columbia")
        app.onNodeWithText("Choose another place").performClick()
        app.onNodeWithText("Search").performTextInput("washington")
        app.onNodeWithText("Washington").performClick()
        app.onNodeWithText("Done").performClick()
        assertEquals("WA", model.saved.state)
        app.shoot("t-home-state")

        // Another exam has other areas, its own questions and its own mock exam. The one under way is kept.
        app.onNodeWithText("Change exam").performClick()
        app.onNodeWithText("WTPO 2, Treatment Class II").performScrollTo().performClick()
        app.shoot("v-exams-washington")
        app.onNodeWithText("Done").performClick()
        assertEquals(Cert.WTPO2, model.saved.cert)
        app.onNodeWithText("Treatment process").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Mock exam, WDM 1").performScrollTo().assertIsDisplayed()
        app.runOnUiThread { model.startMath() }
        app.waitForIdle()
        app.shoot("w-treatment-math")
        app.runOnUiThread { model.back() }

        app.onNodeWithText("Change exam").performScrollTo().performClick()
        app.onNodeWithText("CCS, Cross-Connection Specialist").performScrollTo().performClick()
        app.onNodeWithText("Done").performClick()
        app.onNodeWithText("Math").assertDoesNotExist()
        app.shoot("x-home-specialist")
        app.runOnUiThread {
            model.openExam()
            model.dropExam()
            model.openExam()
        }
        app.waitForIdle()
        assertEquals(60, model.saved.exam!!.questions.size)
        assertEquals(Cert.CCS, model.saved.exam!!.cert)
        app.shoot("y-specialist-exam")
        app.runOnUiThread {
            for (i in 0 until 60) {
                model.goInExam(i)
                model.answerExam(model.saved.exam!!.questions[i].choices.indexOfFirst { it.right == (i % 4 != 0) })
            }
            model.finishExam()
        }
        app.waitForIdle()
        app.onNodeWithText("75%").assertIsDisplayed()
        app.shoot("z-specialist-score")
    }
}
