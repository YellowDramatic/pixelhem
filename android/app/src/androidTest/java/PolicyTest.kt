package org.yellowdramatic.pixelhem

import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class PolicyTest {
    @Test
    fun offlineNoticesAndContactDetails() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val contacts = context.getString(R.string.policy_contact)
        for (alias in listOf("support", "privacy")) {
            assertTrue(contacts.contains("$alias@yellowdramatic.org"))
        }
        for (path in listOf("notices/GPL-3.0.txt", "notices/Apache-2.0.txt", "OFL.txt")) {
            context.assets.open(path).use { assertTrue(it.readBytes().size > 1000) }
        }
    }

    @Test
    fun minimumErrorAndSaveExposeAccessibleFeedback() {
        val inst = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun expect(label: String, predicate: (AccessibilityNodeInfo) -> Boolean) {
                fun find(node: AccessibilityNodeInfo?): Boolean =
                    node != null &&
                        (predicate(node) ||
                            (0 until node.childCount).any { find(node.getChild(it)) })
                val ui = inst.uiAutomation
                val deadline = SystemClock.uptimeMillis() + 5000
                do {
                    if (Build.VERSION.SDK_INT >= 34) ui.clearCache()
                    if (find(ui.rootInActiveWindow)) return
                    SystemClock.sleep(100)
                } while (SystemClock.uptimeMillis() < deadline)
                fail(label)
            }
            scenario.onActivity {
                val s = ViewModelProvider(it)[Session::class.java]
                s.photo = Bitmap.createBitmap(200, 230, Bitmap.Config.ARGB_8888)
                s.move(Step.Limits)
                s.fields[2] = "99"
                s.edit()
                assertEquals(Step.Limits, s.step)
            }
            val hint = inst.targetContext.getString(R.string.range_error, "20")
            expect("Minimum error") { it.error?.toString() == hint && it.isEditable }
            scenario.onActivity {
                val s = ViewModelProvider(it)[Session::class.java]
                s.fields[2] = "1"
                s.edit()
                assertNull(s.issue)
                assertEquals(Step.Crop, s.step)
                s.preview()
            }
            val save = inst.targetContext.getString(R.string.save)
            expect("Preview") { it.text?.toString() == save }
            scenario.onActivity { ViewModelProvider(it)[Session::class.java].saved = true }
            val saved = inst.targetContext.getString(R.string.saved)
            expect("Saved announcement") {
                it.text?.toString() == saved &&
                    it.liveRegion == View.ACCESSIBILITY_LIVE_REGION_POLITE
            }
        }
    }
}
