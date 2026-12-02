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
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import kotlinx.coroutines.launch

/**
 * Watchlist feature module - provides watchlist screens.
 * These screens are intended to be used by the main app via Navigation Compose.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    onAddClick: () -> Unit,
    onEditClick: (WatchItem) -> Unit
) {
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading...")
                }
            } else if (items.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No titles added yet", style = MaterialTheme.typography.headlineSmall)
                    Text("Tap + to add a title to protect", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = onAddClick, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Add Your First Title")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items) { item ->
                        WatchItemCard(
                            item = item,
                            viewModel = viewModel,
                            onEdit = { onEditClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WatchItemCard(
    item: WatchItem,
    viewModel: WatchlistViewModel,
    onEdit: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.state == com.nospoilz.model.WatchItemState.Seen) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (item.state == com.nospoilz.model.WatchItemState.Seen) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    if (item.aliases.isNotEmpty()) {
                        Text("Aliases: ${item.aliases.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (item.hashtags.isNotEmpty()) {
                        Text("Hashtags: ${item.hashtags.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    IconButton(onClick = {
                        scope.launch {
                            viewModel.markSeen(item.id)
                        }
                    }) {
                        Icon(
                            imageVector = if (item.state == com.nospoilz.model.WatchItemState.Seen) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (item.state == com.nospoilz.model.WatchItemState.Seen) "Restore" else "Mark as seen"
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                    }
                }
            }
        }
    }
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

    // Load existing item if editing
    LaunchedEffect(itemId) {
        // TODO: Load item from repository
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
                    IconButton(onClick = {
                        scope.launch {
                            viewModel.addItem(
                                name = name,
                                aliases = aliasesText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                hashtags = hashtagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                entities = entitiesText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                sensitivity = sensitivity
                            )
                        }
                        onSave()
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Title Name *") },
                placeholder = { Text("Enter movie/show name") },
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Sensitivity: ", style = MaterialTheme.typography.titleMedium)
                AssistStateTabs(
                    selected = sensitivity,
                    onSelect = { sensitivity = it }
                )
            }
        }
    }
}

@Composable
fun AssistStateTabs(
    selected: Sensitivity,
    onSelect: (Sensitivity) -> Unit
) {
    val options = Sensitivity.values()
    Column {
        options.forEach { option ->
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