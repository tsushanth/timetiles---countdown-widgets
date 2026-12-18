package com.factory.timetilescountdownwidgets.widget

import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.util.RemainingTime
import com.factory.timetilescountdownwidgets.util.effectiveTargetMillis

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

/** "Today!" only within 24h after the event, "Happened Nd ago" afterwards, d/h/m before. */
fun widgetCountdownLabel(remaining: RemainingTime): String = when {
    !remaining.isPast -> "${remaining.days}d ${remaining.hours}h ${remaining.minutes}m"
    remaining.days < 1 -> "Today!"
    else -> "Happened ${remaining.days}d ago"
}

/** Short label for the compact (1x1) widget: "12d", "5h"/"20m" under a day, "Today!", or "3d ago". */
fun widgetCompactLabel(remaining: RemainingTime): String = when {
    !remaining.isPast && remaining.days > 0 -> "${remaining.days}d"
    !remaining.isPast && remaining.hours > 0 -> "${remaining.hours}h"
    !remaining.isPast -> "${remaining.minutes}m"
    remaining.days < 1 -> "Today!"
    else -> "${remaining.days}d ago"
}
