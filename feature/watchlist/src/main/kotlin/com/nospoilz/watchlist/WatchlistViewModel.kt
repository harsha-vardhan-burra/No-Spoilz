package com.nospoilz.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val repository: WatchlistRepository
) : ViewModel() {

    /**
     * Emits whenever the user changes tab or sensitivity filter.
     */
    private val filterState = MutableStateFlow(WatchlistFilter())

    private val itemsFlow = repository.getAll()
        .catch { throwable ->
            emitError("Failed to load watchlist: ${throwable.message}")
            emit(emptyList())
        }

    /**
     * Single source of UI truth. Combines the repository stream with filter
     * state so the list updates reactively on inserts, updates, deletes and
     * state transitions without any manual reload calls.
     */
    val uiState: StateFlow<WatchlistUiState> =
        combine(itemsFlow, filterState) { items, filters ->
            WatchlistUiState(
                items = items,
                selectedTab = filters.tab,
                selectedSensitivity = filters.sensitivity,
                isLoading = false,
                errorMessage = null
            )
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = WatchlistUiState(isLoading = true)
            )

    /**
     * One-shot side channel for events the list state can't express
     * (e.g. "item saved with id X" for navigation).
     */
    private val _events = MutableStateFlow<WatchlistEvent?>(null)
    val events: StateFlow<WatchlistEvent?> = _events.asStateFlow()

    /**
     * One-shot lookup for pre-filling the edit form. The reactive list state
     * is filtered by the active tab, so the edit screen reads from the
     * repository directly instead of the UI state.
     */
    suspend fun getItemById(id: Long): WatchItem? = repository.getById(id)

    fun selectTab(tab: WatchlistTab) {
        filterState.value = filterState.value.copy(tab = tab)
    }

    fun selectSensitivity(sensitivity: Sensitivity?) {
        filterState.value = filterState.value.copy(sensitivity = sensitivity)
    }

    fun addItem(
        name: String,
        aliases: List<String> = emptyList(),
        hashtags: List<String> = emptyList(),
        entities: List<String> = emptyList(),
        releaseDate: Long? = null,
        sensitivity: Sensitivity = Sensitivity.Balanced
    ) {
        viewModelScope.launch {
            try {
                val item = WatchItem(
                    name = name,
                    aliases = aliases,
                    hashtags = hashtags,
                    entities = entities,
                    releaseDate = releaseDate,
                    sensitivity = sensitivity
                )
                val id = repository.insert(item)
                _events.value = WatchlistEvent.ItemSaved(id)
            } catch (e: Exception) {
                _events.value = WatchlistEvent.Error("Failed to add title: ${e.message}")
            }
        }
    }

    fun updateItem(item: WatchItem) {
        viewModelScope.launch {
            try {
                repository.update(item)
                _events.value = WatchlistEvent.ItemSaved(item.id)
            } catch (e: Exception) {
                _events.value = WatchlistEvent.Error("Failed to update title: ${e.message}")
            }
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            try {
                repository.delete(id)
            } catch (e: Exception) {
                _events.value = WatchlistEvent.Error("Failed to delete title: ${e.message}")
            }
        }
    }

    fun markSeen(id: Long) {
        viewModelScope.launch {
            try {
                repository.markSeen(id)
            } catch (e: Exception) {
                _events.value = WatchlistEvent.Error("Failed to mark as seen: ${e.message}")
            }
        }
    }

    fun restore(id: Long) {
        viewModelScope.launch {
            try {
                repository.restore(id)
            } catch (e: Exception) {
                _events.value = WatchlistEvent.Error("Failed to restore: ${e.message}")
            }
        }
    }

    fun consumeEvent() {
        _events.value = null
    }

    private fun emitError(message: String) {
        // Surface the failure through the event channel as well as a last-writer
        // error holder, since combine() can't emit an error state directly here.
        _events.value = WatchlistEvent.Error(message)
    }
}

/**
 * User-selected filters, kept separate from the immutable UI state snapshot.
 */
private data class WatchlistFilter(
    val tab: WatchlistTab = WatchlistTab.All,
    val sensitivity: Sensitivity? = null
)

/** One-shot UI events. */
sealed class WatchlistEvent {
    data class ItemSaved(val id: Long) : WatchlistEvent()
    data class Error(val message: String) : WatchlistEvent()
}
