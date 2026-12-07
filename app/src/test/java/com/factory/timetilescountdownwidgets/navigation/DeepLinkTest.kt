package com.factory.timetilescountdownwidgets.navigation

import android.app.Application
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class DeepLinkTest {

    @Test
    fun returnsEventIdFromExtra() {
        val intent = Intent().putExtra(EXTRA_EVENT_ID, 42L)
        assertEquals(42L, deepLinkEventId(intent))
    }

    @Test
    fun returnsNullForLauncherIntentWithoutExtra() {
        assertNull(deepLinkEventId(Intent(Intent.ACTION_MAIN)))
        assertNull(deepLinkEventId(null))
    }

    @Test
    fun returnsNullForInvalidIds() {
        assertNull(deepLinkEventId(Intent().putExtra(EXTRA_EVENT_ID, 0L)))
        assertNull(deepLinkEventId(Intent().putExtra(EXTRA_EVENT_ID, -5L)))
        assertNull(deepLinkEventId(Intent().putExtra(EXTRA_EVENT_ID, "7")))
    }
}
