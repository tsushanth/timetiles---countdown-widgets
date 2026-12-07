package com.factory.timetilescountdownwidgets.widget

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals

class WidgetRefreshTest {

    @Test
    fun `initial emission does not trigger a refresh`() = runTest {
        assertEquals(emptyList<List<String>>(), flowOf(listOf("a")).widgetRefreshTriggers().toList())
    }

    @Test
    fun `only real changes after the first emission trigger refreshes`() = runTest {
        val source = flowOf(listOf("a"), listOf("a"), listOf("b"), listOf("b"), emptyList())

        assertEquals(listOf(listOf("b"), emptyList()), source.widgetRefreshTriggers().toList())
    }
}
