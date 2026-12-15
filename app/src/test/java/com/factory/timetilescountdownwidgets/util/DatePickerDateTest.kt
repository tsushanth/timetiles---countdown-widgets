package com.factory.timetilescountdownwidgets.util

import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import kotlin.test.assertEquals

class DatePickerDateTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun millis(tz: TimeZone, y: Int, m: Int, d: Int, h: Int, min: Int): Long =
        Calendar.getInstance(tz).apply { clear(); set(y, m, d, h, min) }.timeInMillis

    @Test
    fun earlyMorningAheadOfUtcKeepsLocalDate() {
        val india = TimeZone.getTimeZone("Asia/Kolkata")
        val local = millis(india, 2026, Calendar.MARCH, 10, 1, 0)
        assertEquals(millis(utc, 2026, Calendar.MARCH, 10, 0, 0), localDateToUtcMidnightMillis(local, india))
    }

    @Test
    fun lateEveningBehindUtcKeepsLocalDate() {
        val ny = TimeZone.getTimeZone("America/New_York")
        val local = millis(ny, 2026, Calendar.DECEMBER, 31, 23, 30)
        assertEquals(millis(utc, 2026, Calendar.DECEMBER, 31, 0, 0), localDateToUtcMidnightMillis(local, ny))
    }

    @Test
    fun confirmingUnchangedSelectionKeepsStoredDateTime() {
        val india = TimeZone.getTimeZone("Asia/Kolkata")
        val stored = millis(india, 2026, Calendar.MARCH, 10, 1, 0)
        val picked = Calendar.getInstance(utc).apply { timeInMillis = localDateToUtcMidnightMillis(stored, india) }
        // Mirrors the AddEditScreen confirm handler.
        val result = Calendar.getInstance(india).apply {
            timeInMillis = stored
            set(Calendar.YEAR, picked.get(Calendar.YEAR))
            set(Calendar.MONTH, picked.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, picked.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
        assertEquals(stored, result)
    }
}
