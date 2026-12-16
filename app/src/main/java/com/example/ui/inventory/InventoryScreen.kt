package com.example.ui.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.Shelf
import com.example.domain.model.BatchWithMedicine
import com.example.domain.model.ExpiryStatus
import com.example.ui.components.BatchFormDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExpiryBadge
import com.example.ui.components.ShelfFormDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.PharmacyFormatters
import com.example.util.appStrings
import com.example.viewmodel.InventoryTab
import com.example.viewmodel.InventoryUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    uiState: InventoryUiState,
    onSelectTab: (InventoryTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSaveBatch: (MedicineBatch) -> Unit,
    onAdjustBatchQty: (Long, Int) -> Unit,
    onWriteOffExpired: (Long) -> Unit,
    onSaveShelf: (Shelf) -> Unit,
    onDeleteShelf: (Shelf) -> Unit,
) {
    val strings = appStrings()
    var showAddBatch by remember { mutableStateOf(false) }
    var editingShelf by remember { mutableStateOf<Shelf?>(null) }
    var showShelfDialog by remember { mutableStateOf(false) }
    val currency = uiState.settings.currencySymbol.ifBlank { "৳" }

    if (showAddBatch) {
        BatchFormDialog(
            medicines = uiState.medicines.map { it.medicine },
            onDismiss = { showAddBatch = false },
            onSave = { batch ->
                onSaveBatch(batch)
                showAddBatch = false
            },
        )
    }

    if (showShelfDialog) {
        ShelfFormDialog(
            initial = editingShelf,
            onDismiss = {
                showShelfDialog = false
                editingShelf = null
            },
            onSave = { shelf ->
                onSaveShelf(shelf)
                showShelfDialog = false
                editingShelf = null
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.stockAndShelvesTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${uiState.alertBatches.size} ${strings.tabAlerts} · ${uiState.shelves.size} ${strings.tabShelves}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            if (uiState.selectedTab == InventoryTab.SHELVES) {
                FloatingActionButton(
                    onClick = {
                        editingShelf = null
                        showShelfDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_shelf_fab"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.addShelf)
                }
            } else if (uiState.medicines.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showAddBatch = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_batch_fab"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.receiveBatch)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
            ) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    InventoryTab.entries.forEachIndexed { index, tab ->
                        val label = when (tab) {
                            InventoryTab.ALERTS -> strings.tabAlerts
                            InventoryTab.BATCHES -> strings.tabBatches
                            InventoryTab.SHELVES -> strings.tabShelves
                        }
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = InventoryTab.entries.size,
                            ),
                            selected = uiState.selectedTab == tab,
                            onClick = { onSelectTab(tab) },
                            modifier = Modifier.testTag("inv_tab_${tab.name.lowercase()}"),
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (uiState.selectedTab != InventoryTab.SHELVES) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                strings.searchBatchPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }

                when (uiState.selectedTab) {
                    InventoryTab.ALERTS -> {
                        if (uiState.alertBatches.isEmpty()) {
                            EmptyStatePanel(
                                title = strings.noAlertsTitle,
                                description = strings.noAlertsDesc,
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp, top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(
                                    items = uiState.alertBatches,
                                    key = { "alert_${it.batch.id}" },
                                    contentType = { "alert_batch" },
                                ) { item ->
                                    BatchCard(
                                        item = item,
                                        currency = currency,
                                        onAdjustQty = onAdjustBatchQty,
                                        onWriteOffExpired = onWriteOffExpired,
                                    )
                                }
                            }
                        }
                    }

                    InventoryTab.BATCHES -> {
                        if (uiState.allBatches.isEmpty()) {
                            EmptyStatePanel(
                                title = strings.noBatchesTitle,
                                description = strings.noBatchesEmptyDesc,
                                actionLabel = if (uiState.medicines.isNotEmpty()) strings.receiveBatch else null,
                                onAction = if (uiState.medicines.isNotEmpty()) { { showAddBatch = true } } else null,
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp, top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(
                                    items = uiState.allBatches,
                                    key = { "batch_${it.batch.id}" },
                                    contentType = { "batch" },
                                ) { item ->
                                    BatchCard(
                                        item = item,
                                        currency = currency,
                                        onAdjustQty = onAdjustBatchQty,
                                        onWriteOffExpired = onWriteOffExpired,
                                    )
                                }
                            }
                        }
                    }

                    InventoryTab.SHELVES -> {
                        if (uiState.shelves.isEmpty()) {
                            EmptyStatePanel(
                                title = strings.noShelvesTitle,
                                description = strings.noShelvesDesc,
                                actionLabel = strings.addShelf,
                                onAction = {
                                    editingShelf = null
                                    showShelfDialog = true
                                },
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp, top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(
                                    items = uiState.shelves,
                                    key = { "shelf_${it.shelf.id}" },
                                    contentType = { "shelf" },
                                ) { summary ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    StatusPill(
                                                        text = summary.shelf.code,
                                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    )
                                                    Text(
                                                        text = summary.shelf.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                Text(
                                                    text = "${summary.shelf.zone} · ${summary.medicineCount} ${strings.navCatalog} · ${summary.totalUnits} ${strings.totalUnitsTracked}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (summary.shelf.description.isNotBlank()) {
                                                    Text(
                                                        text = summary.shelf.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        editingShelf = summary.shelf
                                                        showShelfDialog = true
                                                    }
                                                ) {
                                                    Icon(Icons.Outlined.Edit, contentDescription = strings.editShelf)
                                                }
                                                IconButton(onClick = { onDeleteShelf(summary.shelf) }) {
                                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteLabel)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchCard(
    item: BatchWithMedicine,
    currency: String,
    onAdjustQty: (Long, Int) -> Unit,
    onWriteOffExpired: (Long) -> Unit,
) {
    val strings = appStrings()
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.medicineName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.batch.batchNumber} · ${strings.rackPrefix} ${item.shelfCode ?: "—"} · ${PharmacyFormatters.formatDate(item.batch.expiryDateMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                ExpiryBadge(item.expiryStatus, item.daysUntilExpiry)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${PharmacyFormatters.formatCurrency(item.batch.purchasePrice, currency)} → ${PharmacyFormatters.formatCurrency(item.batch.sellingPrice, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.expiryStatus == ExpiryStatus.EXPIRED && item.batch.quantity > 0) {
                        OutlinedButton(
                            onClick = { onWriteOffExpired(item.batch.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) {
                            Text(strings.writeOffLabel, maxLines = 1)
                        }
                    } else {
                        IconButton(
                            onClick = { onAdjustQty(item.batch.id, item.batch.quantity - 1) },
                            enabled = item.batch.quantity > 0,
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease batch quantity")
                        }
                        Text(
                            text = PharmacyFormatters.formatStockUnit(item.batch.quantity, item.unit, strings),
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        IconButton(onClick = { onAdjustQty(item.batch.id, item.batch.quantity + 1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase batch quantity")
                        }
                    }
                }
            }
        }
    }
}
