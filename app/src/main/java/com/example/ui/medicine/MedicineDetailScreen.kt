package com.example.ui.medicine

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Surface
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.PriceHistory
import com.example.data.local.entity.Shelf
import com.example.domain.model.MedicineWithStock
import com.example.ui.components.BatchFormDialog
import com.example.ui.components.ExpiryBadge
import com.example.ui.components.MedicineFormDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.StockHealthBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PharmacyTheme
import com.example.util.PharmacyFormatters
import com.example.util.appStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicineDetailScreen(
    medicineWithStock: MedicineWithStock?,
    priceHistory: List<PriceHistory>,
    shelves: List<Shelf>,
    currencySymbol: String,
    expiryWarningDays: Int,
    defaultLowStockThreshold: Int,
    onBack: () -> Unit,
    onSaveMedicine: (Medicine, String, Int, Double) -> Unit,
    onDeleteMedicine: (Medicine) -> Unit,
    onAddBatch: (MedicineBatch) -> Unit,
) {
    val strings = appStrings()
    val currency = currencySymbol.ifBlank { "৳" }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddBatchDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val med = medicineWithStock?.medicine

    if (showEditDialog && med != null) {
        MedicineFormDialog(
            initial = med,
            currentStockUnits = medicineWithStock.validStock,
            shelves = shelves,
            defaultThreshold = defaultLowStockThreshold,
            onDismiss = { showEditDialog = false },
            onSave = { updated, reason, initQty, initUnitCost ->
                onSaveMedicine(updated, reason, initQty, initUnitCost)
                showEditDialog = false
            },
        )
    }

    if (showAddBatchDialog && med != null) {
        BatchFormDialog(
            medicineId = med.id,
            defaultSellingPrice = med.currentSellingPrice,
            onDismiss = { showAddBatchDialog = false },
            onSave = { batch ->
                onAddBatch(batch)
                showAddBatchDialog = false
            },
        )
    }

    if (showDeleteConfirm && med != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("${strings.deleteLabel}: ${med.name}?") },
            text = { Text("${strings.batchesSectionTitle} & ${strings.priceHistoryTitle}") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMedicine(med)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_medicine_button"),
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancelLabel) }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = med?.name ?: strings.medicineCatalogTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel)
                    }
                },
                actions = {
                    if (med != null) {
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("edit_medicine_button"),
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = strings.editMedicine)
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_medicine_button"),
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteLabel)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (medicineWithStock == null || med == null) {
                Text(
                    text = strings.noMatchingMedicinesTitle,
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                val packBreakdown = PharmacyFormatters.formatPackBreakdown(
                    quantity = medicineWithStock.validStock,
                    rawUnit = med.unit,
                    unitsPerBox = med.unitsPerBox,
                    piecesPerUnit = med.piecesPerUnit,
                    strings = strings,
                    packageSize = med.packageSize,
                    category = med.category,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "med_summary", contentType = "med_summary") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(med.name, style = MaterialTheme.typography.headlineSmall)
                                        val activeAndStrength = listOf(
                                            med.genericName,
                                            med.formattedPotency(),
                                            med.packageSize,
                                        ).filter { it.isNotBlank() }.joinToString(" · ")
                                        Text(
                                            text = activeAndStrength,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (med.company.isNotBlank()) {
                                            Text(
                                                text = med.company,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = PharmacyFormatters.formatCurrency(med.currentSellingPrice, currency),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "/ ${PharmacyFormatters.formatStockUnit(1, med.unit, strings, med.category).substringAfter(" ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (med.purchasePrice > 0.0) {
                                            Text(
                                                text = "${strings.purchasePriceLabel}: ${PharmacyFormatters.formatCurrency(med.purchasePrice, currency)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    StockHealthBadge(
                                        stockHealth = medicineWithStock.stockHealth,
                                        validStock = medicineWithStock.validStock,
                                        unit = med.unit,
                                        category = med.category,
                                    )
                                    val formLabel = if (med.category.equals("Other", true) && med.dosageForm.isNotBlank()) {
                                        "${PharmacyFormatters.formatCategory(med.category, strings)} · ${med.dosageForm}"
                                    } else {
                                        PharmacyFormatters.formatCategory(med.category, strings)
                                    }
                                    StatusPill(
                                        text = formLabel,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (med.requiresPrescription) {
                                        StatusPill(
                                            text = "Rx",
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                }

                                // Clear labeled Medicine Specifications block
                                val specRows = buildList {
                                    if (med.genericName.isNotBlank()) {
                                        add(strings.activeIngredientLabel.removeSuffix(" *") to med.genericName)
                                    }
                                    when (med.category.trim().lowercase()) {
                                        "tablet" -> {
                                            if (med.formattedStrength().isNotBlank()) {
                                                add(strings.plainStrengthLabel to med.formattedStrength())
                                            }
                                            add(strings.plainTabletsPerStrip to med.piecesPerUnit.coerceAtLeast(1).toString())
                                            add(strings.plainStripsPerBox to med.unitsPerBox.coerceAtLeast(1).toString())
                                            add(
                                                strings.totalStockLabel to PharmacyFormatters.formatStockUnit(
                                                    quantity = medicineWithStock.validStock,
                                                    rawUnit = med.unit,
                                                    strings = strings,
                                                    category = med.category,
                                                )
                                            )
                                        }
                                        "capsule" -> {
                                            if (med.formattedStrength().isNotBlank()) {
                                                add(strings.plainStrengthLabel to med.formattedStrength())
                                            }
                                            add(strings.plainCapsulesPerStrip to med.piecesPerUnit.coerceAtLeast(1).toString())
                                            add(strings.plainStripsPerBox to med.unitsPerBox.coerceAtLeast(1).toString())
                                            add(
                                                strings.totalStockLabel to PharmacyFormatters.formatStockUnit(
                                                    quantity = medicineWithStock.validStock,
                                                    rawUnit = med.unit,
                                                    strings = strings,
                                                    category = med.category,
                                                )
                                            )
                                        }
                                        "syrup" -> {
                                            val conc = med.formattedConcentration().ifBlank { med.formattedStrength() }
                                            if (conc.isNotBlank()) {
                                                add(strings.plainConcentrationLabel to conc)
                                            }
                                            if (med.packageSize.isNotBlank()) {
                                                add(strings.bottleSizeLabel to med.packageSize)
                                            }
                                            add(strings.plainTotalBottles to medicineWithStock.validStock.toString())
                                        }
                                        "injection" -> {
                                            if (med.formattedStrength().isNotBlank()) {
                                                add(strings.plainStrengthLabel to med.formattedStrength())
                                            }
                                            if (med.formattedConcentration().isNotBlank()) {
                                                add(strings.plainConcentrationLabel to med.formattedConcentration())
                                            }
                                            if (med.packageSize.isNotBlank()) {
                                                add(strings.vialVolumeLabel.removeSuffix(" *") to med.packageSize)
                                            }
                                            add(
                                                strings.totalStockLabel to PharmacyFormatters.formatStockUnit(
                                                    quantity = medicineWithStock.validStock,
                                                    rawUnit = med.unit,
                                                    strings = strings,
                                                    category = med.category,
                                                )
                                            )
                                        }
                                        else -> {
                                            if (med.dosageForm.isNotBlank()) {
                                                add(strings.dosageFormLabel.removeSuffix(" *") to med.dosageForm)
                                            }
                                            if (med.formattedStrength().isNotBlank()) {
                                                add(strings.plainStrengthLabel to med.formattedStrength())
                                            }
                                            if (med.packageSize.isNotBlank()) {
                                                add(strings.packageSizeLabel.removeSuffix(" *") to med.packageSize)
                                            }
                                            add(
                                                strings.totalStockLabel to PharmacyFormatters.formatStockUnit(
                                                    quantity = medicineWithStock.validStock,
                                                    rawUnit = med.unit,
                                                    strings = strings,
                                                    category = med.category,
                                                )
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("medicine_specs_card"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = strings.specificationsTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        specRows.forEach { (label, value) ->
                                            Text(
                                                text = buildAnnotatedString {
                                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                                        append("$label: ")
                                                    }
                                                    withStyle(
                                                        SpanStyle(
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = FontWeight.SemiBold,
                                                        )
                                                    ) {
                                                        append(value)
                                                    }
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                    }
                                }

                                if (packBreakdown.isNotEmpty()) {
                                    Text(
                                        text = packBreakdown,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = "${strings.rackPrefix}: ${medicineWithStock.displayRack.ifBlank { strings.unassignedLabel }} · ${strings.minStockLabel}: ${med.minStockThreshold}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (med.barcode.isNotBlank()) {
                                    Text(
                                        text = "${strings.barcodeLabel}: ${med.barcode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "batches_header", contentType = "header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.batchesSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(8.dp))
                            FilledTonalButton(
                                onClick = { showAddBatchDialog = true },
                                modifier = Modifier.testTag("detail_receive_batch_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.receiveBatch, maxLines = 1)
                            }
                        }
                    }

                    if (medicineWithStock.batches.isEmpty()) {
                        item(key = "no_batches", contentType = "empty") {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Text(
                                    text = strings.noBatchesDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(
                            items = medicineWithStock.batches,
                            key = { "b_${it.id}" },
                            contentType = { "batch" },
                        ) { batch ->
                            val status = PharmacyFormatters.classifyExpiry(batch.expiryDateMillis, expiryWarningDays)
                            val daysLeft = PharmacyFormatters.daysUntil(batch.expiryDateMillis)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = batch.batchNumber,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                        )
                                        Text(
                                            text = "${PharmacyFormatters.formatStockUnit(batch.quantity, med.unit, strings, med.category)} / ${batch.initialQuantity} · ${PharmacyFormatters.formatDate(batch.expiryDateMillis)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${PharmacyFormatters.formatCurrency(batch.purchasePrice, currency)} · ${batch.supplierName.ifBlank { "—" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    ExpiryBadge(status, daysLeft)
                                }
                            }
                        }
                    }

                    item(key = "price_history_header", contentType = "header") {
                        Text(
                            text = strings.priceHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    if (priceHistory.isEmpty()) {
                        item(key = "no_price_history", contentType = "empty") {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Text(
                                    text = strings.noPriceHistoryDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(
                            items = priceHistory,
                            key = { "ph_${it.id}" },
                            contentType = { "price_history" },
                        ) { entry ->
                            val increased = entry.newPrice >= entry.oldPrice
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = "${PharmacyFormatters.formatCurrency(entry.oldPrice, currency)} → ${PharmacyFormatters.formatCurrency(entry.newPrice, currency)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                        )
                                        Text(
                                            text = "${entry.reason} · ${PharmacyFormatters.formatDateTime(entry.changedAtMillis)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(
                                        text = if (entry.newPrice == entry.oldPrice) "Init" else if (increased) "↑" else "↓",
                                        containerColor = if (increased) PharmacyTheme.colors.warningContainer else PharmacyTheme.colors.successContainer,
                                        contentColor = if (increased) PharmacyTheme.colors.warning else PharmacyTheme.colors.success,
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
