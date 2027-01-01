package com.factory.timetilescountdownwidgets.util

import com.factory.timetilescountdownwidgets.data.CountdownEvent
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareTextTest {

    private val day = 24L * 60 * 60 * 1000
    private val now = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 24, 12, 0, 0)
    }.timeInMillis

    private fun event(target: Long, repeatsYearly: Boolean = false) = CountdownEvent(
        title = "Trip",
        emoji = "✈️",
        colorHex = "#000000",
        targetDateTime = target,
        repeatsYearly = repeatsYearly,
        createdAt = 0L
    )

    @Test
    fun `future event shows days to go`() {
        val target = now + 12 * day + 1000
        assertEquals("✈️ Trip\nDATE\n12 days to go", shareText(event(target), target, now, "DATE"))
    }

    @Test
    fun `future event under a day`() {
        val target = now + 1000
        assertEquals("✈️ Trip\nDATE\nLess than a day to go", shareText(event(target), target, now, "DATE"))
    }

    @Test
    fun `past event shows days ago`() {
        val target = now - 3 * day - 1000
        assertEquals("✈️ Trip\nDATE\nHappened 3 days ago", shareText(event(target), target, now, "DATE"))
    }

    @Test
    fun `past event uses singular day`() {
        val target = now - day - 1000
        assertEquals("✈️ Trip\nDATE\nHappened 1 day ago", shareText(event(target), target, now, "DATE"))
    }

    @Test
    fun `yearly event counts down to next occurrence`() {
        val original = Calendar.getInstance().apply {
            clear()
            set(2020, Calendar.DECEMBER, 20, 12, 0, 0)
        }.timeInMillis
        val e = event(original, repeatsYearly = true)
        val effective = effectiveTargetMillis(e, now)
        // Dec 20, 2026 has passed, so the next occurrence is Dec 20, 2027.
        assertEquals("✈️ Trip\nDATE\n361 days to go", shareText(e, effective, now, "DATE"))
    }
}
