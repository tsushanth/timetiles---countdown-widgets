package com.factory.timetilescountdownwidgets.util

import com.factory.timetilescountdownwidgets.data.CountdownEvent

/**
 * Plain-text message for sharing [event], e.g. "🎂 Mom's birthday\nSaturday, ... at 3:00 PM\n12 days to go".
 * [formattedDate] is [effectiveTarget] already formatted for display.
 */
fun shareText(event: CountdownEvent, effectiveTarget: Long, now: Long, formattedDate: String): String {
    val remaining = remainingTime(effectiveTarget, now)
    val days = remaining.days
    val dayWord = if (days == 1L) "day" else "days"
    val phrase = when {
        remaining.isPast && days == 0L -> "Happened today"
        remaining.isPast -> "Happened $days $dayWord ago"
        days == 0L -> "Less than a day to go"
        else -> "$days $dayWord to go"
    }
    return "${event.emoji} ${event.title}\n$formattedDate\n$phrase"
}
