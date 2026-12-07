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
