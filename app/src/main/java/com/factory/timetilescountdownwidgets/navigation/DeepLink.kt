package com.factory.timetilescountdownwidgets.navigation

import android.content.Intent

/** Intent extra carrying the id of the countdown to open (widget and notification taps). */
const val EXTRA_EVENT_ID = "com.factory.timetilescountdownwidgets.EXTRA_EVENT_ID"

/** Returns the countdown id requested by [intent], or null when missing or invalid. */
fun deepLinkEventId(intent: Intent?): Long? {
    val id = intent?.getLongExtra(EXTRA_EVENT_ID, 0L) ?: return null
    return id.takeIf { it > 0L }
}
