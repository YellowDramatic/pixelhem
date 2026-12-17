package org.yellowdramatic.pixelhem

import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class RecoveryTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val resolver = context.contentResolver

    private fun Session.perform(action: Session.() -> Unit) {
        instrumentation.runOnMainSync { action() }
        val deadline = SystemClock.uptimeMillis() + 15000
        while (busy && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(25)
        assertFalse("Operation timed out", busy)
    }

    @Test
    fun unavailableProviderDoesNotAdvanceToEditor() {
        val session = Session()
        session.perform {
            load(resolver, Uri.parse("content://org.yellowdramatic.pixelhem.unavailable/sample"))
        }
        assertEquals(R.string.read_error, session.message)
        assertEquals(Step.Home, session.step)
        assertNull(session.photo)
    }

    @Test
    fun failedSecondSaveClearsConfirmationAndAllowsRetry() {
        val session = Session()
        val file = File.createTempFile("export", ".jpg", context.cacheDir)
        try {
            session.perform {
                photo = Bitmap.createBitmap(200, 230, Bitmap.Config.ARGB_8888)
                preview()
            }
            val bytes = checkNotNull(session.result).jpg.bytes
            session.perform { save(resolver, Uri.fromFile(file)) }
            assertTrue(session.saved)
            // A directory is not a writable document.
            session.perform { save(resolver, Uri.fromFile(context.cacheDir)) }
            assertEquals(R.string.save_error, session.message)
            assertFalse("Stale success after failed write", session.saved)
            assertEquals(Step.Preview, session.step)
            session.perform { save(resolver, Uri.fromFile(file)) }
            assertEquals(0, session.message)
            assertTrue(session.saved)
            assertArrayEquals(bytes, file.readBytes())
        } finally {
            file.delete()
        }
    }
}
