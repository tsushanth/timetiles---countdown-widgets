package com.factory.timetilescountdownwidgets.util

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class AccentColorTest {

    @Test
    fun validHexIsParsed() {
        assertEquals(Color(0xFF6750A4), parseAccentColor("#6750A4"))
    }

    @Test
    fun differentHexesGiveDifferentColors() {
        assertNotEquals(parseAccentColor("#6750A4"), parseAccentColor("#B3261E"))
    }

    @Test
    fun invalidHexReturnsNullForFallback() {
        assertNull(parseAccentColor("not-a-color"))
        assertNull(parseAccentColor(""))
        assertNull(parseAccentColor("#12"))
    }
}
