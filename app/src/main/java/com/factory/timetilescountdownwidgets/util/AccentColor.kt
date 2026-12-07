package com.factory.timetilescountdownwidgets.util

import androidx.compose.ui.graphics.Color

/** Parses a countdown's accent hex (e.g. "#6750A4"), or returns null if it is invalid. */
fun parseAccentColor(colorHex: String): Color? =
    runCatching { Color(android.graphics.Color.parseColor(colorHex)) }.getOrNull()
