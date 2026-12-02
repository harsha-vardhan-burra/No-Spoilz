package com.nospoilz.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val repository: WatchlistRepository
) : ViewModel() {

    private val _items = MutableStateFlow<List<WatchItem>>(emptyList())
    val items = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _items.value = repository.getAllList()
            } catch (e: Exception) {
                _error.value = "Failed to load watchlist: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun addItem(name: String, aliases: List<String> = emptyList(), hashtags: List<String> = emptyList(), entities: List<String> = emptyList(), releaseDate: Long? = null, sensitivity: Sensitivity = Sensitivity.Balanced): Long {
        val item = WatchItem(
            name = name,
            aliases = aliases,
            hashtags = hashtags,
            entities = entities,
            releaseDate = releaseDate,
            sensitivity = sensitivity
        )
        val id = repository.insert(item)
        loadItems()
        return id
    }

    suspend fun updateItem(item: WatchItem) {
        repository.update(item)
        loadItems()
    }

    suspend fun deleteItem(id: Long) {
        repository.delete(id)
        loadItems()
    }

    suspend fun markSeen(id: Long) {
        repository.markSeen(id)
        loadItems()
    }

    suspend fun restore(id: Long) {
        repository.restore(id)
        loadItems()
    }

    suspend fun exportWatchlist(): String {
        val items = repository.getAllList()
        // TODO: Export to JSON
        return ""
    }

    suspend fun importWatchlist(json: String) {
        // TODO: Import from JSON
        loadItems()
    }
}