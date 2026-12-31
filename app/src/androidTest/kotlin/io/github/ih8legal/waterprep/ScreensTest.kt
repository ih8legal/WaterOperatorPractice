package io.github.ih8legal.waterprep

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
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
import io.github.ih8legal.waterprep.study.Problem
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Rule
import org.junit.rules.ExternalResource

/** Walks through the app like a person would, and leaves pictures of it. */
class ScreensTest {
    /** Each test starts without progress. This has to happen before the app opens. */
    @get:Rule(order = 0)
    val fresh =
        object : ExternalResource() {
            override fun before() {
                File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "study").deleteRecursively()
            }
        }

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    private val model get() = androidx.lifecycle.ViewModelProvider(app.activity)[StudyModel::class.java]

    private fun tap(text: String) = app.onNodeWithText(text).performClick()

    private fun shoot(name: String) {
        app.waitForIdle()
        Thread.sleep(700) // The picture is taken of the screen itself, which is a little behind.
        val tools = InstrumentationRegistry.getInstrumentation()
        val file = File(tools.targetContext.externalCacheDir, "$name.png")
        file.outputStream().use { tools.uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, it) }
        shell("mkdir -p /sdcard/Download/shots")
        shell("cp ${file.path} /sdcard/Download/shots/")
    }

    private fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    /** Sets a reminder for the next minute or two and waits for the real alarm. */
    @Test fun reminder() {
        app.runOnUiThread { model.setReminder(null) }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        shell("pm grant ${context.packageName} android.permission.POST_NOTIFICATIONS")
        val notifications = context.getSystemService(android.app.NotificationManager::class.java)
        notifications.cancelAll()
        app.onNodeWithContentDescription("Daily reminder").performClick()
        shoot("h-time")
        tap("Save time")
        app.onNodeWithText("Every day at 7:00 PM").assertIsDisplayed()
        shoot("i-reminder")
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
        shoot("j-notification")
        shell("cmd statusbar collapse")
        app.runOnUiThread { model.setReminder(null) }
        shell("cmd uimode night no")
    }

    @Test fun choicesOnly() {
        app.onNodeWithText("Multiple choice only").performScrollTo().performClick()
        assertTrue(model.saved.choicesOnly)
        shoot("k-choices-only")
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
        shoot("n-dont-know")
        tap("I don't know")
        shoot("o-dont-know-after")
        assertEquals(1, model.saved.memories.getValue(unknown.item.id).misses)
        app.onNodeWithText("Right answer").performScrollTo().assertIsDisplayed()
        tap("Next")
        assertTrue(model.showing!!.item.id != unknown.item.id)
        app.runOnUiThread { model.back() }
        app.onNodeWithText("About").performScrollTo().performClick()
        shoot("p-about")
        app.runOnUiThread {
            model.back()
            model.startMath()
        }
        app.waitForIdle()
        val work = model.showing as Showing.Work
        shoot("l-math-choices")
        app.onNodeWithText(work.choices!!.first { !it.right }.text).performScrollTo().performClick()
        shoot("m-math-picked")
        assertEquals(1, model.saved.memories.getValue(work.item.id).misses)
        app.runOnUiThread { model.next() }
        app.waitForIdle()
        val second = model.showing as Showing.Work
        app.onNodeWithText(second.choices!!.first { it.right }.text).performScrollTo().performClick()
        assertEquals(0, model.saved.memories.getValue(second.item.id).misses)
    }

    @Test fun walkThrough() {
        shoot("1-home")
        tap("Set date")
        shoot("2-date")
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
        shoot("3-ask")
        tap("I have an answer")
        shoot("4-choices")
        val ask = model.showing as Showing.Ask
        app.onNodeWithText(ask.choices.first { !it.right }.text).performScrollTo().performClick()
        shoot("5-wrong")
        assertEquals(1, model.saved.memories.getValue(ask.item.id).misses)
        tap("Flag as wrong")
        tap("Next")
        app.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        app.waitForIdle()
        assertTrue(model.plan.size < before)
        shoot("6-home-after")

        // Math
        app.onNodeWithText("Math").performScrollTo().performClick()
        val work = model.showing as Showing.Work
        app.onNode(hasText("Your answer")).performTextInput("1")
        shoot("7-math")
        tap("Check")
        shoot("8-math-solved")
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
        shoot("9-card")
        tap("Save")
        app.onNodeWithText("What is a pig?").assertIsDisplayed()
        app.runOnUiThread { model.back() }

        app.onNodeWithText("Flagged questions").performScrollTo().performClick()
        shoot("a-flagged")
        app.runOnUiThread { model.back() }

        // The mock exam is kept when the app is left, and then finished.
        app.onNodeWithText("Mock exam").performScrollTo().performClick()
        val exam = model.saved.exam!!
        app.onNodeWithText(exam.questions[0].choices[0].text).performScrollTo().performClick()
        shoot("b-exam")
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
        shoot("c-exam-end")
        tap("See my score")
        app.onAllNodesWithText("Your weakest area is first.").onFirst().assertIsDisplayed()
        shoot("d-score")
        tap("Back to start")
        app.onNodeWithText("Links").performScrollTo().performClick()
        shoot("e-links")
        app.runOnUiThread { model.back() }

        shell("cmd uimode night yes")
        Thread.sleep(1500)
        shoot("f-home-dark")
        app.runOnUiThread { model.startMath() }
        app.waitForIdle()
        app.runOnUiThread { model.solve(Problem.show((model.showing as Showing.Work).problem.answer)) }
        shoot("g-math-dark")
    }
}
