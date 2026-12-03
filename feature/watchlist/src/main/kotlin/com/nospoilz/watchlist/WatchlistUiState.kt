package com.nospoilz.watchlist

import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import com.nospoilz.model.WatchItemState

/** Tab selection on the watchlist screen. */
enum class WatchlistTab(val label: String) {
    All("All"),
    Protecting("Protecting"),
    Seen("Seen")
}

/**
 * UI state for the watchlist screen.
 *
 * A single immutable data class (not a sealed hierarchy) so the active tab,
 * sensitivity filter, and search query persist across loading and error states.
 */
data class WatchlistUiState(
    val items: List<WatchItem> = emptyList(),
    val selectedTab: WatchlistTab = WatchlistTab.All,
    val selectedSensitivity: Sensitivity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    /**
     * Items after applying the tab and sensitivity filters, in display order.
     */
    val visibleItems: List<WatchItem>
        get() = items
            .asSequence()
            .filter { item ->
                when (selectedTab) {
                    WatchlistTab.All -> true
                    WatchlistTab.Protecting -> item.state == WatchItemState.Protecting
                    WatchlistTab.Seen -> item.state == WatchItemState.Seen
                }
            }
            .filter { item ->
                selectedSensitivity == null || item.sensitivity == selectedSensitivity
            }
            .toList()

    val hasAnyItems: Boolean get() = items.isNotEmpty()
}
