package com.factory.timetilescountdownwidgets.ui.home

import app.cash.turbine.test
import com.factory.timetilescountdownwidgets.data.CountdownDao
import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.data.CountdownRepository
import com.factory.timetilescountdownwidgets.testutil.MainDispatcherRule
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
    fun `deleteEvent delegates to repository`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = HomeViewModel(repository)
        val target = event(1, "ToDelete", targetDateTime = 1000)

        viewModel.deleteEvent(target)

        coVerify(exactly = 1) { repository.delete(target) }
    }

    @Test
    fun `deleteEvent followed by restoreEvent brings the event back with the same id`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val dao = InMemoryCountdownDao()
            val realRepository = CountdownRepository(dao)
            val target = event(7, "Birthday", targetDateTime = System.currentTimeMillis() + DAY, repeatsYearly = true)
            realRepository.insert(target)
            val viewModel = HomeViewModel(realRepository)

            viewModel.deleteEvent(target)
            advanceUntilIdle()
            assertNull(realRepository.getById(7))

            viewModel.restoreEvent(target)
            advanceUntilIdle()
            assertEquals(target, realRepository.getById(7))
            assertEquals(listOf(target), realRepository.getAllOnce())
        }

    private class InMemoryCountdownDao : CountdownDao {
        private val rows = MutableStateFlow<Map<Long, CountdownEvent>>(emptyMap())
        override fun observeAll(): Flow<List<CountdownEvent>> = rows.map { it.values.toList() }
        override fun observeById(id: Long): Flow<CountdownEvent?> = rows.map { it[id] }
        override suspend fun getById(id: Long): CountdownEvent? = rows.value[id]
        override suspend fun getAllOnce(): List<CountdownEvent> = rows.value.values.toList()
        override suspend fun insert(event: CountdownEvent): Long {
            check(event.id !in rows.value) { "duplicate id ${event.id}" }
            rows.value = rows.value + (event.id to event)
            return event.id
        }
        override suspend fun update(event: CountdownEvent) { rows.value = rows.value + (event.id to event) }
        override suspend fun delete(event: CountdownEvent) { rows.value = rows.value - event.id }
        override suspend fun deleteById(id: Long) { rows.value = rows.value - id }
    }
}
