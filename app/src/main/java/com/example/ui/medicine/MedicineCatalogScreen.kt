package com.example.ui.medicine

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.local.entity.Medicine
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.MedicineCategory
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExpiryBadge
import com.example.ui.components.MedicineFormDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.StockHealthBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.PharmacyFormatters
import com.example.util.appStrings
import com.example.viewmodel.MedicineCatalogUiState
import com.example.viewmodel.MedicineFilter
import com.example.viewmodel.MedicineSort

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicineCatalogScreen(
    uiState: MedicineCatalogUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (MedicineFilter) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onSortChange: (MedicineSort) -> Unit,
    onSaveMedicine: (Medicine, String, Int, Double) -> Unit,
    onMedicineClick: (Long) -> Unit,
) {
    val strings = appStrings()
    var showAddDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    val currency = uiState.settings.currencySymbol.ifBlank { "৳" }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.selectedCategory, uiState.selectedFilter, uiState.sortOption, uiState.searchQuery) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    if (showAddDialog) {
        MedicineFormDialog(
            shelves = uiState.shelves,
            defaultThreshold = uiState.settings.defaultLowStockThreshold,
            onDismiss = { showAddDialog = false },
            onSave = { med, reason, initQty, initUnitCost ->
                onSaveMedicine(med, reason, initQty, initUnitCost)
                showAddDialog = false
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.medicineCatalogTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${uiState.medicines.size} ${strings.formulationsShownSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier.testTag("catalog_sort_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = "Sort medicines")
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            val options = listOf(
                                MedicineSort.NAME_ASC to strings.sortName,
                                MedicineSort.STOCK_LOW_FIRST to strings.sortStockLow,
                                MedicineSort.PRICE_LOW_FIRST to strings.sortPriceLow,
                                MedicineSort.NEAREST_EXPIRY to strings.sortExpiry,
                            )
                            options.forEach { (option, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        onSortChange(option)
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_medicine_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.addMedicine)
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
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            strings.searchCatalogPlaceholder,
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
                        .padding(horizontal = 16.dp)
                        .testTag("medicine_search_input"),
                )

                // Separate Tablet, Capsule, Syrup, Injection Category Tabs via LazyRow
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "cat_all") {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { onCategoryChange(null) },
                            label = { Text("${strings.allLabel} (${uiState.totalCatalogCount})") },
                            modifier = Modifier.testTag("cat_chip_all"),
                        )
                    }
                    items(MedicineCategory.entries, key = { it.rawValue }) { cat ->
                        val count = uiState.categoryCounts[cat.rawValue] ?: 0
                        FilterChip(
                            selected = uiState.selectedCategory.equals(cat.rawValue, ignoreCase = true),
                            onClick = {
                                onCategoryChange(
                                    if (uiState.selectedCategory.equals(cat.rawValue, ignoreCase = true)) null else cat.rawValue
                                )
                            },
                            label = { Text("${PharmacyFormatters.formatCategory(cat.rawValue, strings)} ($count)") },
                            modifier = Modifier.testTag("cat_chip_${cat.rawValue.lowercase()}"),
                        )
                    }
                }

                // Stock & Status Filters via LazyRow
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(MedicineFilter.entries, key = { it.name }) { filter ->
                        val label = when (filter) {
                            MedicineFilter.ALL -> strings.allLabel
                            MedicineFilter.LOW_STOCK -> strings.filterLowStock
                            MedicineFilter.SOLD_OUT -> strings.filterSoldOut
                            MedicineFilter.EXPIRING -> strings.filterExpiring
                            MedicineFilter.RX_ONLY -> strings.filterRxOnly
                        }
                        FilterChip(
                            selected = uiState.selectedFilter == filter,
                            onClick = { onFilterChange(filter) },
                            label = { Text(label) },
                        )
                    }
                }

                if (uiState.medicines.isEmpty()) {
                    EmptyStatePanel(
                        title = strings.noMatchingMedicinesTitle,
                        description = strings.noMatchingMedicinesDesc,
                        actionLabel = strings.addMedicine,
                        onAction = { showAddDialog = true },
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = uiState.medicines,
                            key = { it.medicine.id },
                            contentType = { "medicine_card" },
                        ) { item ->
                            val packBreakdown = PharmacyFormatters.formatPackBreakdown(
                                quantity = item.validStock,
                                rawUnit = item.medicine.unit,
                                unitsPerBox = item.medicine.unitsPerBox,
                                piecesPerUnit = item.medicine.piecesPerUnit,
                                strings = strings,
                                packageSize = item.medicine.packageSize,
                                category = item.medicine.category,
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMedicineClick(item.medicine.id) }
                                    .testTag("medicine_card_${item.medicine.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    // Row 1: Medicine Name + Strength/Concentration + Bottle/Vial Size + Price (BDT ৳)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = item.medicine.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val strengthAndPackage = listOf(
                                                item.medicine.genericName,
                                                item.medicine.formattedPotency(),
                                                item.medicine.packageSize,
                                            ).filter { it.isNotBlank() }.joinToString(" · ")
                                            Text(
                                                text = strengthAndPackage,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = PharmacyFormatters.formatCurrency(item.medicine.currentSellingPrice, currency),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = "/ ${PharmacyFormatters.formatStockUnit(1, item.medicine.unit, strings, item.medicine.category).substringAfter(" ")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    // Row 2: Company & Rack Number
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Business,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = item.medicine.company.ifBlank { "—" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ViewModule,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = "${strings.rackPrefix}: ${item.displayRack.ifBlank { strings.noRack }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                            )
                                        }
                                    }

                                    if (packBreakdown.isNotEmpty()) {
                                        Text(
                                            text = packBreakdown,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    // Row 3: FlowRow eliminates nested horizontalScroll inside LazyColumn cards
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        StockHealthBadge(
                                            stockHealth = item.stockHealth,
                                            validStock = item.validStock,
                                            unit = item.medicine.unit,
                                            category = item.medicine.category,
                                        )
                                        val categoryBadgeText = if (item.medicine.category.equals("Other", true) &&
                                            item.medicine.dosageForm.isNotBlank() &&
                                            !item.medicine.dosageForm.equals("Other", true)
                                        ) {
                                            "${PharmacyFormatters.formatCategory(item.medicine.category, strings)} · ${item.medicine.dosageForm}"
                                        } else {
                                            PharmacyFormatters.formatCategory(item.medicine.category, strings)
                                        }
                                        StatusPill(
                                            text = categoryBadgeText,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (item.expiryStatus != ExpiryStatus.VALID) {
                                            ExpiryBadge(item.expiryStatus)
                                        }
                                        if (item.medicine.requiresPrescription) {
                                            StatusPill(
                                                text = "Rx",
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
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
