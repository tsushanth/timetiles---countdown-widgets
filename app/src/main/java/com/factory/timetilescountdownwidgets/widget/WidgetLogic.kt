package com.factory.timetilescountdownwidgets.widget

import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.util.RemainingTime
import com.factory.timetilescountdownwidgets.util.effectiveTargetMillis
import com.factory.timetilescountdownwidgets.util.yearsAndDays

/**
 * Picks the event a widget should show: the selected event if it still exists,
 * otherwise the soonest upcoming event, falling back to the most recent past one.
 */
fun pickWidgetEvent(events: List<CountdownEvent>, selectedId: Long?, now: Long): CountdownEvent? {
    events.firstOrNull { it.id == selectedId }?.let { return it }
    val withTargets = events.map { it to effectiveTargetMillis(it, now) }
    return withTargets.filter { it.second >= now }.minByOrNull { it.second }?.first
        ?: withTargets.maxByOrNull { it.second }?.first
}

/**
 * "Today!" only within 24h after the event, "Happened Nd ago" afterwards, d/h/m before.
 * A year or more shows as years and days, e.g. "1y 35d" or "Happened 2y 70d ago".
 */
fun widgetCountdownLabel(remaining: RemainingTime): String {
    val yd = yearsAndDays(remaining.days)
    return when {
        yd != null && !remaining.isPast -> "${yd.first}y ${yd.second}d"
        yd != null -> "Happened ${yd.first}y ${yd.second}d ago"
        !remaining.isPast -> "${remaining.days}d ${remaining.hours}h ${remaining.minutes}m"
        remaining.days < 1 -> "Today!"
        else -> "Happened ${remaining.days}d ago"
    }
}

/**
 * Short label for the compact (1x1) widget: "1y" or "2y ago" for a year or more, "12d",
 * "5h"/"20m" under a day, "Today!", or "3d ago".
 */
fun widgetCompactLabel(remaining: RemainingTime): String {
    val years = yearsAndDays(remaining.days)?.first
    return when {
        years != null && !remaining.isPast -> "${years}y"
        years != null -> "${years}y ago"
        !remaining.isPast && remaining.days > 0 -> "${remaining.days}d"
        !remaining.isPast && remaining.hours > 0 -> "${remaining.hours}h"
        !remaining.isPast -> "${remaining.minutes}m"
        remaining.days < 1 -> "Today!"
        else -> "${remaining.days}d ago"
    }
}
