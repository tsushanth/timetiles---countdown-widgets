package com.factory.timetilescountdownwidgets.ui.home

import app.cash.turbine.test
import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.data.CountdownRepository
import com.factory.timetilescountdownwidgets.testutil.MainDispatcherRule
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: CountdownRepository
    private lateinit var eventsFlow: MutableStateFlow<List<CountdownEvent>>

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        eventsFlow = MutableStateFlow(emptyList())
        every { repository.observeAll() } returns eventsFlow
    }

    private fun event(id: Long, title: String, targetDateTime: Long, repeatsYearly: Boolean = false) =
        CountdownEvent(
            id = id,
            title = title,
            emoji = "🎉",
            colorHex = "#6750A4",
            targetDateTime = targetDateTime,
            repeatsYearly = repeatsYearly,
            createdAt = 0L
        )

    @Test
    fun `uiState starts empty when repository has no events`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = HomeViewModel(repository)
        viewModel.uiState.test {
            assertEquals(emptyList(), awaitItem())
        }
    }

    @Test
    fun `uiState reflects repository events sorted by effective target time`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = HomeViewModel(repository)
            viewModel.uiState.test {
                assertEquals(emptyList(), awaitItem())

                val base = System.currentTimeMillis() + DAY
                eventsFlow.value = listOf(
                    event(1, "Later", targetDateTime = base + 3 * DAY),
                    event(2, "Sooner", targetDateTime = base + DAY),
                    event(3, "Middle", targetDateTime = base + 2 * DAY)
                )

                val updated = awaitItem()
                assertEquals(listOf("Sooner", "Middle", "Later"), updated.map { it.event.title })
            }
        }

    @Test
    fun `uiState lists upcoming events first and past events after, most recent first`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = HomeViewModel(repository)
            viewModel.uiState.test {
                assertEquals(emptyList(), awaitItem())

                val now = System.currentTimeMillis()
                eventsFlow.value = listOf(
                    event(1, "Old past", targetDateTime = now - 40 * DAY),
                    event(2, "Upcoming later", targetDateTime = now + 10 * DAY),
                    event(3, "Recent past", targetDateTime = now - 2 * DAY),
                    event(4, "Upcoming soon", targetDateTime = now + 1 * DAY)
                )

                val updated = awaitItem()
                assertEquals(
                    listOf("Upcoming soon", "Upcoming later", "Recent past", "Old past"),
                    updated.map { it.event.title }
                )
            }
        }

    private companion object {
        const val DAY = 24L * 60 * 60 * 1000
    }

    @Test
    fun `uiState updates again when repository emits a new list`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = HomeViewModel(repository)
        viewModel.uiState.test {
            assertEquals(emptyList(), awaitItem())

            eventsFlow.value = listOf(event(1, "First", targetDateTime = 1000))
            assertEquals(listOf("First"), awaitItem().map { it.event.title })

            eventsFlow.value = emptyList()
            assertEquals(emptyList(), awaitItem())
        }
    }

    @Test
    fun `uiState emits a new value each tick when events are unchanged`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val start = System.currentTimeMillis()
            var fakeNow = start
            val viewModel = HomeViewModel(repository, clock = { fakeNow })
            viewModel.uiState.test {
                assertEquals(emptyList(), awaitItem())

                eventsFlow.value = listOf(event(1, "Trip", targetDateTime = start + DAY))
                assertEquals(start, awaitItem().single().now)

                fakeNow += 1000
                testScheduler.advanceTimeBy(1000)
                testScheduler.runCurrent()

                val ticked = awaitItem().single()
                assertEquals(start + 1000, ticked.now)
                assertEquals(start + DAY, ticked.effectiveTargetMillis)
            }
        }

    @Test
    fun `deleteEvent delegates to repository`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = HomeViewModel(repository)
        val target = event(1, "ToDelete", targetDateTime = 1000)

        viewModel.deleteEvent(target)

        coVerify(exactly = 1) { repository.delete(target) }
    }
}
