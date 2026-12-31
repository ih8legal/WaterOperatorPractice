package io.github.ih8legal.waterprep

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

/** The test decides when the screen is redrawn, so it has to be asked to first. */
fun ComposeTestRule.shoot(name: String) {
    waitForIdle()
    Thread.sleep(700) // The picture is taken of the screen itself, which is a little behind.
    val tools = InstrumentationRegistry.getInstrumentation()
    val file = File(tools.targetContext.externalCacheDir, "$name.png")
    file.outputStream().use { tools.uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, it) }
    shell("mkdir -p /sdcard/Download/shots")
    shell("cp ${file.path} /sdcard/Download/shots/")
}

fun shell(command: String) {
    val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
    ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
}
