package com.factory.timetilescountdownwidgets.util

/** Time-of-day pattern that follows the device 12/24-hour setting. */
fun timePattern(is24Hour: Boolean): String = if (is24Hour) "H:mm" else "h:mm a"
