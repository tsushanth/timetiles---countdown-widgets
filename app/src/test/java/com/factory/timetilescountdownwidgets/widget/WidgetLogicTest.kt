package com.factory.timetilescountdownwidgets.widget

import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.util.remainingTime
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WidgetLogicTest {

    private val now = 1_800_000_000_000L
    private val hour = 3_600_000L
    private val day = 24 * hour

    private fun event(id: Long, target: Long) = CountdownEvent(
        id = id, title = "E$id", emoji = "*", colorHex = "#000000",
        targetDateTime = target, repeatsYearly = false, createdAt = 0L
    )

    @Test
    fun `returns selected event when it exists`() {
        val events = listOf(event(1, now - 10 * day), event(2, now + day))
        assertEquals(1L, pickWidgetEvent(events, 1L, now)?.id)
    }

    @Test
    fun `prefers soonest upcoming event over past events when nothing selected`() {
        val events = listOf(event(1, now - 30 * day), event(2, now + 5 * day), event(3, now + day))
        assertEquals(3L, pickWidgetEvent(events, null, now)?.id)
    }

    @Test
    fun `falls back to upcoming event when selected event was deleted`() {
        val events = listOf(event(1, now - 30 * day), event(2, now + 5 * day))
        assertEquals(2L, pickWidgetEvent(events, 99L, now)?.id)
    }

    @Test
    fun `falls back to most recent past event when none are upcoming`() {
        val events = listOf(event(1, now - 30 * day), event(2, now - 2 * day))
        assertEquals(2L, pickWidgetEvent(events, null, now)?.id)
    }

    @Test
    fun `returns null for no events`() {
        assertNull(pickWidgetEvent(emptyList(), null, now))
    }

    @Test
    fun `label shows Today within 24h after the event`() {
        assertEquals("Today!", widgetCountdownLabel(remainingTime(now - 2 * hour, now)))
    }

    @Test
    fun `label shows days ago for older past events`() {
        assertEquals("Happened 3d ago", widgetCountdownLabel(remainingTime(now - 3 * day, now)))
    }

    @Test
    fun `label shows countdown for future events`() {
        val target = now + 2 * day + 3 * hour + 4 * 60_000L
        assertEquals("2d 3h 4m", widgetCountdownLabel(remainingTime(target, now)))
    }

    @Test
    fun `compact label shows only days for future events`() {
        val target = now + 12 * day + 3 * hour
        assertEquals("12d", widgetCompactLabel(remainingTime(target, now)))
    }

    @Test
    fun `compact label shows hours when less than a day remains`() {
        assertEquals("5h", widgetCompactLabel(remainingTime(now + 5 * hour + 60_000L, now)))
        assertEquals("20m", widgetCompactLabel(remainingTime(now + 20 * 60_000L, now)))
    }

    @Test
    fun `compact label shows Today within 24h after the event`() {
        assertEquals("Today!", widgetCompactLabel(remainingTime(now - 2 * hour, now)))
    }

    @Test
    fun `compact label shows days ago for older past events`() {
        assertEquals("3d ago", widgetCompactLabel(remainingTime(now - 3 * day, now)))
    }

    @Test
    fun `labels show years and days for events a year or more away`() {
        val target = now + 400 * day + 3 * hour
        assertEquals("1y 35d", widgetCountdownLabel(remainingTime(target, now)))
        assertEquals("1y", widgetCompactLabel(remainingTime(target, now)))
    }

    @Test
    fun `labels show years and days for events a year or more ago`() {
        val target = now - 800 * day - 3 * hour
        assertEquals("Happened 2y 70d ago", widgetCountdownLabel(remainingTime(target, now)))
        assertEquals("2y ago", widgetCompactLabel(remainingTime(target, now)))
    }

    @Test
    fun `labels keep days just under a year`() {
        val target = now + 364 * day + 3 * hour
        assertEquals("364d 3h 0m", widgetCountdownLabel(remainingTime(target, now)))
        assertEquals("364d", widgetCompactLabel(remainingTime(target, now)))
    }
}
