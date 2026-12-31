package io.github.ih8legal.waterprep

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import io.github.ih8legal.waterprep.data.Library
import io.github.ih8legal.waterprep.data.Saved
import io.github.ih8legal.waterprep.study.Problem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Rule
import org.junit.rules.ExternalResource

/** Walks through the app like a person would, and leaves pictures of it. */
class ScreensTest {
    /** Each test starts without progress, in Washington. This has to happen before the app opens. */
    @get:Rule(order = 0)
    val fresh =
        object : ExternalResource() {
            override fun before() {
                val store = Library.store(InstrumentationRegistry.getInstrumentation().targetContext)
                store.save(Saved(state = "WA"))
                store.save(Saved(state = "WA")) // Twice, to replace the spare file too.
            }
        }

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    private val model get() = androidx.lifecycle.ViewModelProvider(app.activity)[StudyModel::class.java]

    private fun tap(text: String) = app.onNodeWithText(text).performClick()

    /** Sets a reminder for the next minute or two and waits for the real alarm. */
    @Test fun reminder() {
        app.runOnUiThread { model.setReminder(null) }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        shell("pm grant ${context.packageName} android.permission.POST_NOTIFICATIONS")
        val notifications = context.getSystemService(android.app.NotificationManager::class.java)
        notifications.cancelAll()
        app.onNodeWithContentDescription("Daily reminder").performClick()
        app.shoot("h-time")
        tap("Save time")
        app.onNodeWithText("Every day at 7:00 PM").assertIsDisplayed()
        app.shoot("i-reminder")
        val soon = java.time.LocalTime.now().plusSeconds(70)
        app.runOnUiThread { model.setReminder(soon.hour * 60 + soon.minute) }
        val end = System.currentTimeMillis() + 90_000
        while (notifications.activeNotifications.isEmpty() && System.currentTimeMillis() < end) Thread.sleep(500)
        val shown = notifications.activeNotifications.single()
        assertEquals(Reminders.NOTIFICATION, shown.id)
        assertEquals("${model.plan.size} questions are waiting for today", shown.notification.extras.getString("android.text"))
        assertEquals(soon.minute, java.time.LocalTime.now().minute)
        shell("cmd statusbar expand-notifications")
        Thread.sleep(1500)
        app.shoot("j-notification")
        shell("cmd statusbar collapse")
        app.runOnUiThread { model.setReminder(null) }
        shell("cmd uimode night no")
    }

    @Test fun choicesOnly() {
        app.onNodeWithText("Multiple choice only").performScrollTo().performClick()
        assertTrue(model.saved.choicesOnly)
        app.shoot("k-choices-only")
        app.runOnUiThread { model.startArea(io.github.ih8legal.waterprep.study.Area.Safety) }
        app.waitForIdle()
        while (model.showing !is Showing.Ask) {
            app.runOnUiThread {
                model.solve(null)
                model.next()
            }
            app.waitForIdle()
        }
        app.onNodeWithText("I have an answer").assertDoesNotExist()
        val ask = model.showing as Showing.Ask
        app.onNodeWithText(ask.choices.first { it.right }.text).performScrollTo().performClick()
        app.waitForIdle()
        tap("Next")
        app.runOnUiThread {
            model.back()
            model.startMath()
        }
        app.waitForIdle()
        app.runOnUiThread { model.back() }

        // Not knowing is a miss, and isn't one of the choices.
        app.runOnUiThread { model.startArea(io.github.ih8legal.waterprep.study.Area.Quality) }
        app.waitForIdle()
        while (model.showing !is Showing.Ask) {
            app.runOnUiThread {
                model.solve(null)
                model.next()
            }
            app.waitForIdle()
        }
        val unknown = model.showing as Showing.Ask
        assertEquals(4, unknown.choices.size)
        app.shoot("n-dont-know")
        tap("I don't know")
        app.shoot("o-dont-know-after")
        assertEquals(1, model.saved.memories.getValue(unknown.item.id).misses)
        app.onNodeWithText("Right answer").performScrollTo().assertIsDisplayed()
        tap("Next")
        assertTrue(model.showing!!.item.id != unknown.item.id)
        app.runOnUiThread { model.back() }
        app.onNodeWithText("About").performScrollTo().performClick()
        app.shoot("p-about")
        app.runOnUiThread {
            model.back()
            model.startMath()
        }
        app.waitForIdle()
        val work = model.showing as Showing.Work
        app.shoot("l-math-choices")
        app.onNodeWithText(work.choices!!.first { !it.right }.text).performScrollTo().performClick()
        app.shoot("m-math-picked")
        assertEquals(1, model.saved.memories.getValue(work.item.id).misses)
        app.runOnUiThread { model.next() }
        app.waitForIdle()
        val second = model.showing as Showing.Work
        app.onNodeWithText(second.choices!!.first { it.right }.text).performScrollTo().performClick()
        assertEquals(0, model.saved.memories.getValue(second.item.id).misses)
    }

    @Test fun walkThrough() {
        app.shoot("1-home")
        tap("Set date")
        app.shoot("2-date")
        tap("Set")
        app.onNodeWithText("30 days to your test").assertIsDisplayed()

        // A question from the plan, wrong on purpose.
        val before = model.plan.size
        tap("Start")
        while (model.showing !is Showing.Ask) {
            app.runOnUiThread {
                model.solve(null)
                model.next()
            }
            app.waitForIdle()
        }
        app.shoot("3-ask")
        tap("I have an answer")
        app.shoot("4-choices")
        val ask = model.showing as Showing.Ask
        app.onNodeWithText(ask.choices.first { !it.right }.text).performScrollTo().performClick()
        app.shoot("5-wrong")
        assertEquals(1, model.saved.memories.getValue(ask.item.id).misses)
        tap("Flag as wrong")
        tap("Next")
        app.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        app.waitForIdle()
        assertTrue(model.plan.size < before)
        app.shoot("6-home-after")

        // Math
        app.onNodeWithText("Math").performScrollTo().performClick()
        val work = model.showing as Showing.Work
        app.onNode(hasText("Your answer")).performTextInput("1")
        app.shoot("7-math")
        tap("Formulas")
        app.shoot("q-formulas")
        tap("Close")
        tap("Check")
        app.shoot("8-math-solved")
        tap("Next")
        val second = model.showing as Showing.Work
        assertTrue(second.item.id != work.item.id)
        app.onNode(hasText("Your answer")).performTextInput(Problem.show(second.problem.answer))
        tap("Check")
        assertTrue((model.showing as Showing.Work).right)
        app.runOnUiThread { model.back() }

        // My cards
        app.onNodeWithText("My cards").performScrollTo().performClick()
        tap("Add a card")
        app.onNodeWithText("Question").performTextInput("What is a pig?")
        app.onNodeWithText("Answer").performTextInput("A plug that cleans mains")
        app.shoot("9-card")
        tap("Save")
        app.onNodeWithText("What is a pig?").assertIsDisplayed()
        app.runOnUiThread { model.back() }

        app.onNodeWithText("Flagged questions").performScrollTo().performClick()
        app.shoot("a-flagged")
        app.runOnUiThread { model.back() }

        // The mock exam is kept when the app is left, and then finished.
        app.onNodeWithText("Mock exam").performScrollTo().performClick()
        val exam = model.saved.exam!!
        app.onNodeWithText(exam.questions[0].choices[0].text).performScrollTo().performClick()
        app.shoot("b-exam")
        app.activityRule.scenario.recreate()
        app.waitForIdle()
        assertEquals(0, model.saved.exam!!.questions[0].picked)
        app.runOnUiThread {
            for (i in 1 until 100) {
                model.goInExam(i)
                val choices = exam.questions[i].choices
                model.answerExam(choices.indexOfFirst { it.right == (i % 5 != 0) })
            }
        }
        app.waitForIdle()
        tap("Finish")
        app.shoot("c-exam-end")
        tap("See my score")
        app.onAllNodesWithText("Your weakest area is first.").onFirst().assertIsDisplayed()
        app.shoot("d-score")
        tap("Back to start")
        app.onNodeWithText("Links").performScrollTo().performClick()
        app.shoot("e-links")
        app.runOnUiThread { model.back() }

        shell("cmd uimode night yes")
        Thread.sleep(1500)
        app.shoot("f-home-dark")
        app.runOnUiThread { model.startMath() }
        app.waitForIdle()
        app.runOnUiThread { model.solve(Problem.show((model.showing as Showing.Work).problem.answer)) }
        app.shoot("g-math-dark")
    }
}
