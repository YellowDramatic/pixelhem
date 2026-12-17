package org.yellowdramatic.pixelhem

import android.content.pm.PackageManager
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineTest {
    @Test
    fun noAutomaticEmojiFontRequest() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val provider =
            context.packageManager.resolveContentProvider(
                context.packageName + ".androidx-startup",
                PackageManager.GET_META_DATA,
            )
        assertEquals(
            false,
            provider?.metaData?.containsKey("androidx.emoji2.text.EmojiCompatInitializer") == true,
        )
    }

    @Test
    fun noInternetPermission() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(
            PackageManager.PERMISSION_DENIED,
            context.checkSelfPermission(android.Manifest.permission.INTERNET),
        )
    }
}
