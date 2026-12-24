package com.factory.timetilescountdownwidgets.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.data.CountdownRepository
import com.factory.timetilescountdownwidgets.util.effectiveTargetMillis
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CountdownUiModel(
    val event: CountdownEvent,
    val effectiveTargetMillis: Long
)

class HomeViewModel(private val repository: CountdownRepository) : ViewModel() {

    private val ticker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            kotlinx.coroutines.delay(1000)
        }
    }

    val uiState: StateFlow<List<CountdownUiModel>> =
        combine(repository.observeAll(), ticker) { events, now ->
            val (upcoming, past) = events.map { event ->
                CountdownUiModel(event, effectiveTargetMillis(event, now))
            }.partition { it.effectiveTargetMillis >= now }
            // Upcoming first (soonest at top), then past events (most recent first).
            upcoming.sortedBy { it.effectiveTargetMillis } +
                past.sortedByDescending { it.effectiveTargetMillis }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var lastDelete: Job? = null

    fun deleteEvent(event: CountdownEvent) {
        lastDelete = viewModelScope.launch { repository.delete(event) }
    }

    /** Re-inserts a just-deleted event with its original id so widget selections keep pointing at it. */
    fun restoreEvent(event: CountdownEvent) {
        val pendingDelete = lastDelete
        viewModelScope.launch {
            pendingDelete?.join()
            if (repository.getById(event.id) == null) repository.insert(event)
        }
    }

    class Factory(private val repository: CountdownRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
