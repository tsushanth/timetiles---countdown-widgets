package com.factory.timetilescountdownwidgets.util

import com.factory.timetilescountdownwidgets.data.CountdownEvent
import java.util.Calendar
import java.util.TimeZone

data class RemainingTime(
    val totalSeconds: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isPast: Boolean
)

fun effectiveTargetMillis(event: CountdownEvent, now: Long): Long {
    if (!event.repeatsYearly) return event.targetDateTime

    val target = Calendar.getInstance().apply { timeInMillis = event.targetDateTime }
    val currentYear = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.YEAR)

    val next = yearlyOccurrenceMillis(target, currentYear)
    if (next < now) return yearlyOccurrenceMillis(target, currentYear + 1)
    return next
}

/**
 * The occurrence of [target]'s month, day and time in [year]. The day is clamped to the
 * month's length, so a February 29 date falls on February 28 in non-leap years (rather
 * than rolling over to March 1).
 */
private fun yearlyOccurrenceMillis(target: Calendar, year: Int): Long =
    Calendar.getInstance().apply {
        clear()
        set(year, target.get(Calendar.MONTH), 1)
        set(
            Calendar.DAY_OF_MONTH,
            minOf(target.get(Calendar.DAY_OF_MONTH), getActualMaximum(Calendar.DAY_OF_MONTH))
        )
        set(Calendar.HOUR_OF_DAY, target.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, target.get(Calendar.MINUTE))
        set(Calendar.SECOND, target.get(Calendar.SECOND))
    }.timeInMillis

/**
 * Which occurrence the next yearly date of [event] is, counting the original date as 0
 * (e.g. 6 for a 2020 date whose next occurrence is in 2026). Null for one-off events.
 */
fun occurrenceNumber(event: CountdownEvent, now: Long): Int? {
    if (!event.repeatsYearly) return null
    val originalYear = Calendar.getInstance().apply { timeInMillis = event.targetDateTime }
        .get(Calendar.YEAR)
    val nextYear = Calendar.getInstance().apply { timeInMillis = effectiveTargetMillis(event, now) }
        .get(Calendar.YEAR)
    return nextYear - originalYear
}

/** English ordinal for [n]: 1st, 2nd, 3rd, 4th, 11th, 12th, 13th, 21st, ... */
fun ordinal(n: Int): String {
    val suffix = when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}

/** Neutral occurrence label (e.g. "6th time") that suits both birthdays and anniversaries. */
fun occurrenceLabel(n: Int): String = "${ordinal(n)} time"

/**
 * Material3 DatePicker treats selected dates as UTC midnight. Returns UTC midnight of the
 * calendar date that [localMillis] falls on in [timeZone].
 */
fun localDateToUtcMidnightMillis(
    localMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): Long {
    val local = Calendar.getInstance(timeZone).apply { timeInMillis = localMillis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

/**
 * The latest occurrence of [event] at or before [now]. One-off events return their target
 * (which may be in the future); yearly events return this year's date if it has passed,
 * otherwise last year's.
 */
fun mostRecentOccurrenceMillis(event: CountdownEvent, now: Long): Long {
    if (!event.repeatsYearly) return event.targetDateTime
    val next = effectiveTargetMillis(event, now)
    if (next <= now) return next
    val target = Calendar.getInstance().apply { timeInMillis = event.targetDateTime }
    val nextCal = Calendar.getInstance().apply { timeInMillis = next }
    return yearlyOccurrenceMillis(target, nextCal.get(Calendar.YEAR) - 1)
}

const val ARRIVED_NOTIFICATION_WINDOW_MILLIS = 24L * 60 * 60 * 1000

/**
 * Returns the occurrence instant to send an "event arrived" notification for, or null if
 * none is due. Yearly occurrences older than 24 hours (or before the event's first date)
 * are skipped so a first run doesn't alert for long-past anniversaries.
 */
fun arrivedOccurrenceToNotify(event: CountdownEvent, now: Long): Long? {
    val occurrence = mostRecentOccurrenceMillis(event, now)
    if (occurrence > now || occurrence == event.lastNotifiedInstant) return null
    if (event.repeatsYearly) {
        if (now - occurrence >= ARRIVED_NOTIFICATION_WINDOW_MILLIS) return null
        if (occurrence < event.targetDateTime) return null
    }
    return occurrence
}

fun remainingTime(targetMillis: Long, now: Long): RemainingTime {
    val diff = targetMillis - now
    val isPast = diff <= 0
    val absDiff = kotlin.math.abs(diff)
    val totalSeconds = absDiff / 1000
    val days = totalSeconds / 86400
    val hours = (totalSeconds % 86400) / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return RemainingTime(totalSeconds, days, hours, minutes, seconds, isPast)
}

/**
 * Splits [days] into whole 365-day years and leftover days, or returns null when [days] is
 * under a year. Leap days are ignored, so this is for display only.
 */
fun yearsAndDays(days: Long): Pair<Long, Long>? =
    if (days < 365) null else (days / 365) to (days % 365)

/** Card text: "1y 35d 4h" / "Happened 2y 70d ago" for a year or more, d/h/m/s otherwise. */
fun cardCountdownLabel(remaining: RemainingTime): String {
    val yd = yearsAndDays(remaining.days)
    return when {
        remaining.isPast && yd != null -> "Happened ${yd.first}y ${yd.second}d ago"
        remaining.isPast -> "Happened ${remaining.days}d ${remaining.hours}h ago"
        yd != null -> "${yd.first}y ${yd.second}d ${remaining.hours}h"
        else -> "${remaining.days}d ${remaining.hours}h ${remaining.minutes}m ${remaining.seconds}s"
    }
}

/** Detail screen past text: years, days and hours for a year or more, d/h/m otherwise. */
fun detailPastLabel(remaining: RemainingTime): String {
    val yd = yearsAndDays(remaining.days)
        ?: return "Happened ${remaining.days}d ${remaining.hours}h ${remaining.minutes}m ago"
    return "Happened ${yd.first}y ${yd.second}d ${remaining.hours}h ago"
}
