package org.yellowdramatic.pixelhem

import android.graphics.Bitmap
import android.graphics.Color
import android.os.SystemClock
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class FlowTest {
    @Test
    fun syntheticOfflineFlow() {
        val inst = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun screen(name: String, label: Int) {
                inst.waitForIdleSync()
                val ui = inst.uiAutomation
                val text = inst.targetContext.getString(label)
                val until = SystemClock.uptimeMillis() + 5000
                fun matches(node: android.view.accessibility.AccessibilityNodeInfo?): Boolean {
                    if (node == null) return false
                    return node.text?.toString() == text ||
                        (0 until node.childCount).any { matches(node.getChild(it)) }
                }
                while (true) {
                    // Compose may reuse node IDs between screens. Query a fresh tree.
                    if (android.os.Build.VERSION.SDK_INT >= 34) ui.clearCache()
                    if (matches(ui.rootInActiveWindow)) break
                    if (SystemClock.uptimeMillis() > until) {
                        if (
                            InstrumentationRegistry.getArguments().getString("captures") == "true"
                        ) {
                            inst.targetContext.openFileOutput(name + ".png", 0).use {
                                ui.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, it)
                            }
                        }
                        fail("Missing screen " + name + " in " + ui.rootInActiveWindow?.packageName)
                    }
                    SystemClock.sleep(100)
                }
                if (InstrumentationRegistry.getArguments().getString("captures") == "true") {
                    inst.waitForIdleSync()
                    SystemClock.sleep(600)
                    ui.waitForIdle(300, 4000)
                    val shot = ui.takeScreenshot()
                    inst.targetContext.openFileOutput(name + ".png", 0).use {
                        shot.compress(Bitmap.CompressFormat.PNG, 100, it)
                    }
                    shot.recycle()
                }
            }
            screen("home", R.string.home)
            scenario.onActivity {
                val s = ViewModelProvider(it)[Session::class.java]
                val photo = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888)
                val c = android.graphics.Canvas(photo)
                c.drawColor(Color.WHITE)
                val paint =
                    android.graphics.Paint().apply {
                        color = Color.BLUE
                        strokeWidth = 6f
                    }
                c.drawLine(100f, 200f, 240f, 90f, paint)
                c.drawLine(240f, 90f, 210f, 175f, paint)
                c.drawLine(210f, 175f, 320f, 115f, paint)
                s.photo = photo
                s.move(Step.Limits)
            }
            screen("limits", R.string.limits)
            scenario.onActivity {
                val s = ViewModelProvider(it)[Session::class.java]
                s.edit()
                s.dark = true
                s.adjust(Crop(1, 1.1f, .02f, 0f))
            }
            screen("crop", R.string.editor)
            val automation = inst.uiAutomation
            val actionName = inst.targetContext.getString(R.string.move_left)
            fun moveLeft(node: android.view.accessibility.AccessibilityNodeInfo?): Boolean {
                if (node == null) return false
                val action = node.actionList.firstOrNull { it.label?.toString() == actionName }
                if (action != null) return node.performAction(action.id)
                return (0 until node.childCount).any { moveLeft(node.getChild(it)) }
            }
            val deadline = SystemClock.uptimeMillis() + 5000
            while (!moveLeft(automation.rootInActiveWindow)) {
                if (SystemClock.uptimeMillis() > deadline)
                    fail("Missing move-left accessibility action")
                if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
                SystemClock.sleep(100)
            }
            inst.waitForIdleSync()
            scenario.onActivity {
                assertTrue(ViewModelProvider(it)[Session::class.java].crop.x < 0f)
            }
            scenario.onActivity { ViewModelProvider(it)[Session::class.java].preview() }
            screen("preview", R.string.check)
            scenario.onActivity {
                val s = ViewModelProvider(it)[Session::class.java]
                assertTrue(checkNotNull(s.result).jpg.bytes.size in 1..20000)
                s.move(Step.Limits)
                s.fields[3] = "0.001"
                s.edit()
                s.preview()
            }
            screen("no-fit", R.string.no_fit)
            scenario.onActivity { assertNull(ViewModelProvider(it)[Session::class.java].result) }
        }
    }
}
