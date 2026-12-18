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
    val current = Calendar.getInstance().apply { timeInMillis = now }

    val next = Calendar.getInstance().apply {
        clear()
        set(
            current.get(Calendar.YEAR),
            target.get(Calendar.MONTH),
            target.get(Calendar.DAY_OF_MONTH),
            target.get(Calendar.HOUR_OF_DAY),
            target.get(Calendar.MINUTE),
            target.get(Calendar.SECOND)
        )
    }
    if (next.timeInMillis < now) {
        next.set(Calendar.YEAR, current.get(Calendar.YEAR) + 1)
    }
    return next.timeInMillis
}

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
    return Calendar.getInstance().apply {
        clear()
        set(
            nextCal.get(Calendar.YEAR) - 1,
            target.get(Calendar.MONTH),
            target.get(Calendar.DAY_OF_MONTH),
            target.get(Calendar.HOUR_OF_DAY),
            target.get(Calendar.MINUTE),
            target.get(Calendar.SECOND)
        )
    }.timeInMillis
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
