package com.factory.timetilescountdownwidgets.widget

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

/**
 * Emits only when the observed data actually changes after the initial value.
 * The first emission is the state at subscription time, which the widget already shows.
 */
fun <T> Flow<T>.widgetRefreshTriggers(): Flow<T> = distinctUntilChanged().drop(1)
