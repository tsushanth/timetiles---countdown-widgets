package com.factory.timetilescountdownwidgets.util

import com.factory.timetilescountdownwidgets.data.CountdownEvent
import org.junit.Test
import java.util.Calendar
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CountdownTimeTest {

    private val hour = 3_600_000L
    private val day = 24 * hour

    private fun at(year: Int, month: Int, dayOfMonth: Int, hourOfDay: Int = 12): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, dayOfMonth, hourOfDay, 0, 0)
        }.timeInMillis

    private fun event(target: Long, yearly: Boolean, lastNotified: Long = 0L) = CountdownEvent(
        id = 1, title = "E", emoji = "*", colorHex = "#000000",
        targetDateTime = target, repeatsYearly = yearly,
        lastNotifiedInstant = lastNotified, createdAt = 0L
    )

    @Test
    fun `yearsAndDays splits only a year or more`() {
        assertNull(yearsAndDays(364))
        assertEquals(1L to 0L, yearsAndDays(365))
        assertEquals(1L to 35L, yearsAndDays(400))
        assertEquals(2L to 70L, yearsAndDays(800))
    }

    @Test
    fun `card label uses years and days for long durations`() {
        val now = 1_800_000_000_000L
        assertEquals("Happened 2y 70d ago", cardCountdownLabel(remainingTime(now - 800 * day - 4 * hour, now)))
        assertEquals("1y 35d 4h", cardCountdownLabel(remainingTime(now + 400 * day + 4 * hour + 60_000L, now)))
        assertEquals("Happened 3d 4h ago", cardCountdownLabel(remainingTime(now - 3 * day - 4 * hour, now)))
        assertEquals("3d 4h 1m 0s", cardCountdownLabel(remainingTime(now + 3 * day + 4 * hour + 60_000L, now)))
    }

    @Test
    fun `detail past label swaps minutes for years past a year`() {
        val now = 1_800_000_000_000L
        assertEquals("Happened 2y 70d 4h ago", detailPastLabel(remainingTime(now - 800 * day - 4 * hour, now)))
        assertEquals("Happened 3d 4h 1m ago", detailPastLabel(remainingTime(now - 3 * day - 4 * hour - 60_000L, now)))
    }

    @Test
    fun `most recent occurrence of yearly event is this year once passed`() {
        val birthday = event(at(1990, Calendar.JUNE, 10), yearly = true)
        val now = at(2026, Calendar.JUNE, 10, 13)
        assertEquals(at(2026, Calendar.JUNE, 10), mostRecentOccurrenceMillis(birthday, now))
    }

    @Test
    fun `most recent occurrence of yearly event is last year before this year's date`() {
        val birthday = event(at(1990, Calendar.JUNE, 10), yearly = true)
        val now = at(2026, Calendar.MARCH, 1)
        assertEquals(at(2025, Calendar.JUNE, 10), mostRecentOccurrenceMillis(birthday, now))
    }

    @Test
    fun `leap day yearly event targets February 28 in a non-leap year`() {
        val leapBirthday = event(at(2000, Calendar.FEBRUARY, 29), yearly = true)
        val now = at(2027, Calendar.JANUARY, 15)
        assertEquals(at(2027, Calendar.FEBRUARY, 28), effectiveTargetMillis(leapBirthday, now))
    }

    @Test
    fun `leap day yearly event targets February 29 of the next leap year`() {
        val leapBirthday = event(at(2000, Calendar.FEBRUARY, 29), yearly = true)
        val now = at(2027, Calendar.MARCH, 1)
        assertEquals(at(2028, Calendar.FEBRUARY, 29), effectiveTargetMillis(leapBirthday, now))
    }

    @Test
    fun `leap day yearly event targets February 29 in a leap year`() {
        val leapBirthday = event(at(2000, Calendar.FEBRUARY, 29), yearly = true)
        val now = at(2028, Calendar.JANUARY, 15)
        assertEquals(at(2028, Calendar.FEBRUARY, 29), effectiveTargetMillis(leapBirthday, now))
    }

    @Test
    fun `most recent occurrence of leap day event in a non-leap year is February 28`() {
        val leapBirthday = event(at(2000, Calendar.FEBRUARY, 29), yearly = true)
        val now = at(2027, Calendar.FEBRUARY, 28, 13)
        assertEquals(at(2027, Calendar.FEBRUARY, 28), mostRecentOccurrenceMillis(leapBirthday, now))
    }

    @Test
    fun `most recent occurrence of one-off event is its target`() {
        val target = at(2027, Calendar.JANUARY, 1)
        assertEquals(target, mostRecentOccurrenceMillis(event(target, yearly = false), at(2026, Calendar.MARCH, 1)))
    }

    @Test
    fun `yearly event passed one hour ago notifies once`() {
        val occurrence = at(2026, Calendar.JUNE, 10)
        val now = occurrence + hour
        val birthday = event(at(1990, Calendar.JUNE, 10), yearly = true)

        val notified = arrivedOccurrenceToNotify(birthday, now)
        assertEquals(occurrence, notified)

        val afterUpdate = birthday.copy(lastNotifiedInstant = notified!!)
        assertNull(arrivedOccurrenceToNotify(afterUpdate, now + 15 * 60_000L))
    }

    @Test
    fun `yearly event that occurred three days ago does not notify`() {
        val now = at(2026, Calendar.JUNE, 10) + 3 * day
        assertNull(arrivedOccurrenceToNotify(event(at(1990, Calendar.JUNE, 10), yearly = true), now))
    }

    @Test
    fun `yearly event does not notify before its first date`() {
        val firstDate = at(2027, Calendar.JUNE, 10)
        val now = at(2026, Calendar.JUNE, 10) + hour
        assertNull(arrivedOccurrenceToNotify(event(firstDate, yearly = true), now))
    }

    @Test
    fun `one-off event notifies when past and not yet notified`() {
        val target = at(2026, Calendar.JUNE, 10)
        assertEquals(target, arrivedOccurrenceToNotify(event(target, yearly = false), target + 10 * day))
    }

    @Test
    fun `one-off event does not notify when already notified or upcoming`() {
        val target = at(2026, Calendar.JUNE, 10)
        assertNull(arrivedOccurrenceToNotify(event(target, yearly = false, lastNotified = target), target + hour))
        assertNull(arrivedOccurrenceToNotify(event(target, yearly = false), target - hour))
    }

    @Test
    fun `occurrence number counts years from the original date to the next occurrence`() {
        val yearly = event(at(2020, Calendar.JUNE, 1), yearly = true)
        assertEquals(6, occurrenceNumber(yearly, at(2026, Calendar.MARCH, 1)))
        assertEquals(7, occurrenceNumber(yearly, at(2026, Calendar.JUNE, 2)))
    }

    @Test
    fun `occurrence number is null for one-off events`() {
        assertNull(occurrenceNumber(event(at(2020, Calendar.JUNE, 1), yearly = false), at(2026, Calendar.MARCH, 1)))
    }

    @Test
    fun `occurrence number is 0 for a yearly event first dated later this year`() {
        val yearly = event(at(2026, Calendar.JUNE, 1), yearly = true)
        assertEquals(0, occurrenceNumber(yearly, at(2026, Calendar.MARCH, 1)))
    }

    @Test
    fun `occurrence number for a leap day event in leap and non-leap years`() {
        val leapBirthday = event(at(2000, Calendar.FEBRUARY, 29), yearly = true)
        assertEquals(27, occurrenceNumber(leapBirthday, at(2027, Calendar.JANUARY, 15)))
        assertEquals(28, occurrenceNumber(leapBirthday, at(2027, Calendar.MARCH, 1)))
        assertEquals(28, occurrenceNumber(leapBirthday, at(2028, Calendar.JANUARY, 15)))
    }

    @Test
    fun `ordinal uses the right suffixes`() {
        val expected = mapOf(
            1 to "1st", 2 to "2nd", 3 to "3rd", 4 to "4th", 11 to "11th", 12 to "12th",
            13 to "13th", 21 to "21st", 22 to "22nd", 23 to "23rd", 101 to "101st", 111 to "111th"
        )
        expected.forEach { (n, label) -> assertEquals(label, ordinal(n)) }
    }

    @Test
    fun `occurrence label uses neutral wording for birthdays and anniversaries`() {
        assertEquals("6th time", occurrenceLabel(6))
        assertEquals("1st time", occurrenceLabel(1))
    }
}
