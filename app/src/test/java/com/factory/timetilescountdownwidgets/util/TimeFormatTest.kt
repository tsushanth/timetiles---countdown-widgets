package com.factory.timetilescountdownwidgets.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    private val evening = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 15, 18, 30, 0)
    }.time

    @Test
    fun `24-hour pattern formats evening time without AM PM`() {
        val text = SimpleDateFormat(timePattern(is24Hour = true), Locale.US).format(evening)
        assertEquals("18:30", text)
    }

    @Test
    fun `12-hour pattern keeps AM PM format`() {
        val text = SimpleDateFormat(timePattern(is24Hour = false), Locale.US).format(evening)
        assertEquals("6:30 PM", text)
    }
}
