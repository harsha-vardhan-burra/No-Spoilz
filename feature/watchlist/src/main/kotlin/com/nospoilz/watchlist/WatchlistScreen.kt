package com.nospoilz.watchlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import com.nospoilz.model.WatchItemState

/**
 * Watchlist feature module - provides watchlist screens.
 * These screens are intended to be used by the main app via Navigation Compose.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    state: WatchlistUiState,
    onTabSelected: (WatchlistTab) -> Unit,
    onSensitivityFilterSelected: (Sensitivity?) -> Unit,
    onMarkSeen: (Long) -> Unit,
    onRestore: (Long) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (WatchItem) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Watchlist") },
                actions = {
                    IconButton(onClick = onAddClick) {
                        Icon(Icons.Filled.Add, contentDescription = "Add title")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab row: All / Protecting / Seen
            val tabIndex = WatchlistTab.entries.indexOf(state.selectedTab)
            TabRow(selectedTabIndex = tabIndex) {
                WatchlistTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == state.selectedTab,
                        onClick = { onTabSelected(tab) },
                        text = { Text(tab.label) }
                    )
                }
            }

            // Sensitivity filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedSensitivity == null,
                    onClick = { onSensitivityFilterSelected(null) },
                    label = { Text("Any") }
                )
                Sensitivity.entries.forEach { level ->
                    FilterChip(
                        selected = state.selectedSensitivity == level,
                        onClick = { onSensitivityFilterSelected(level) },
                        label = { Text(level.name) }
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.visibleItems.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (state.hasAnyItems) {
                            // Items exist but the current filters hide them all.
                            Text(
                                "No titles match the current filters",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Button(
                                onClick = {
                                    onTabSelected(WatchlistTab.All)
                                    onSensitivityFilterSelected(null)
                                },
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text("Clear Filters")
                            }
                        } else {
                            Text(
                                "No titles added yet",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                "Tap + to add a title to protect",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onAddClick, modifier = Modifier.padding(top = 16.dp)) {
                                Text("Add Your First Title")
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.visibleItems, key = { it.id }) { item ->
                            WatchItemCard(
                                item = item,
                                onMarkSeen = { onMarkSeen(item.id) },
                                onRestore = { onRestore(item.id) },
                                onEdit = { onEditClick(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WatchItemCard(
    item: WatchItem,
    onMarkSeen: () -> Unit,
    onRestore: () -> Unit,
    onEdit: () -> Unit
) {
    val isSeen = item.state == WatchItemState.Seen

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSeen) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSeen) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                if (item.aliases.isNotEmpty()) {
                    Text(
                        "Aliases: ${item.aliases.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.hashtags.isNotEmpty()) {
                    Text(
                        "Hashtags: ${item.hashtags.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "Sensitivity: ${item.sensitivity.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (isSeen) onRestore() else onMarkSeen() }) {
                    Icon(
                        imageVector = if (isSeen) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (isSeen) "Restore" else "Mark as seen"
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit")
                }
            }
        }
    }
}

/**
 * Convenience overload that binds the screen to a [WatchlistViewModel].
 */
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    onAddClick: () -> Unit,
    onEditClick: (WatchItem) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Surface one-shot errors through the snackbar.
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is WatchlistEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                    viewModel.consumeEvent()
                }
                is WatchlistEvent.ItemSaved -> viewModel.consumeEvent()
                null -> Unit
            }
        }
    }

    WatchlistScreen(
        state = state,
        onTabSelected = viewModel::selectTab,
        onSensitivityFilterSelected = viewModel::selectSensitivity,
        onMarkSeen = viewModel::markSeen,
        onRestore = viewModel::restore,
        onAddClick = onAddClick,
        onEditClick = onEditClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWatchItemScreen(
    itemId: Long? = null,
    viewModel: WatchlistViewModel,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var aliasesText by remember { mutableStateOf("") }
    var hashtagsText by remember { mutableStateOf("") }
    var entitiesText by remember { mutableStateOf("") }
    var sensitivity by remember { mutableStateOf(Sensitivity.Balanced) }
    var isExistingItem by remember { mutableStateOf<WatchItem?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }

    // Edit-mode load state: null = still loading, false = loaded (or not found),
    // true = loaded successfully. Guards against saving before load completes
    // and against flashing an empty form.
    var loadComplete by remember { mutableStateOf(itemId == null) }
    var loadFailed by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Load existing item when editing.
    LaunchedEffect(itemId) {
        if (itemId != null) {
            val item = viewModel.getItemById(itemId)
            if (item != null) {
                isExistingItem = item
                name = item.name
                aliasesText = item.aliases.joinToString(", ")
                hashtagsText = item.hashtags.joinToString(", ")
                entitiesText = item.entities.joinToString(", ")
                sensitivity = item.sensitivity
            } else {
                // Missing/deleted item: don't allow an empty-form save.
                loadFailed = true
            }
            loadComplete = true
        }
    }

    // One-shot events: navigate back only on ItemSaved; surface errors via snackbar.
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is WatchlistEvent.ItemSaved -> {
                    viewModel.consumeEvent()
                    onSave()
                }
                is WatchlistEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                    viewModel.consumeEvent()
                }
                null -> Unit
            }
        }
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (itemId != null) "Edit Title" else "Add Title") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Filled.Visibility, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        enabled = loadComplete && !loadFailed,
                        onClick = {
                            if (name.isBlank()) {
                                nameError = "Title name is required"
                                return@IconButton
                            }
                            val existing = isExistingItem
                            scope.launch {
                                if (existing != null) {
                                    viewModel.updateItem(
                                        existing.copy(
                                            name = name.trim(),
                                            aliases = splitCsv(aliasesText),
                                            hashtags = splitCsv(hashtagsText),
                                            entities = splitCsv(entitiesText),
                                            sensitivity = sensitivity
                                        )
                                    )
                                } else {
                                    viewModel.addItem(
                                        name = name.trim(),
                                        aliases = splitCsv(aliasesText),
                                        hashtags = splitCsv(hashtagsText),
                                        entities = splitCsv(entitiesText),
                                        sensitivity = sensitivity
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Save")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            // Edit mode, item still loading: show a spinner, not an empty form.
            !loadComplete -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Edit mode, item not found (deleted or bad id).
            loadFailed -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "This title no longer exists",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Button(onClick = onCancel, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Go Back")
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) nameError = null
                        },
                        label = { Text("Title Name *") },
                        placeholder = { Text("Enter movie/show name") },
                        isError = nameError != null,
                        supportingText = { nameError?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = aliasesText,
                        onValueChange = { aliasesText = it },
                        label = { Text("Aliases (comma separated)") },
                        placeholder = { Text("Alternative names") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hashtagsText,
                        onValueChange = { hashtagsText = it },
                        label = { Text("Hashtags (comma separated)") },
                        placeholder = { Text("#tag1, #tag2") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = entitiesText,
                        onValueChange = { entitiesText = it },
                        label = { Text("Entities (comma separated)") },
                        placeholder = { Text("Characters, actors, places") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column {
                        Text("Sensitivity", style = MaterialTheme.typography.titleMedium)
                        AssistStateTabs(
                            selected = sensitivity,
                            onSelect = { sensitivity = it }
                        )
                    }
                }
            }
        }
    }
}

private fun splitCsv(text: String): List<String> =
    text.split(",").map { it.trim() }.filter { it.isNotEmpty() }

@Composable
fun AssistStateTabs(
    selected: Sensitivity,
    onSelect: (Sensitivity) -> Unit
) {
    val options = Sensitivity.entries
    Column {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.RadioButton(
                    selected = option == selected,
                    onClick = { onSelect(option) }
                )
                Text(
                    text = when (option) {
                        Sensitivity.Strict -> "Strict - Most thorough detection"
                        Sensitivity.Balanced -> "Balanced - Default sensitivity"
                        Sensitivity.Light -> "Light - Minimal warnings"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (option == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
