package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.Shelf
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.StockHealth
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PharmacyTheme
import com.example.util.PharmacyFormatters
import com.example.util.appStrings

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun StockHealthBadge(
    stockHealth: StockHealth,
    validStock: Int,
    unit: String,
    category: String = "",
) {
    val colors = PharmacyTheme.colors
    val strings = appStrings()
    val formattedQty = PharmacyFormatters.formatStockUnit(validStock, unit, strings, category)
    when (stockHealth) {
        StockHealth.HEALTHY -> StatusPill(
            text = "$formattedQty · ${strings.inStockSuffix}",
            containerColor = colors.successContainer,
            contentColor = colors.success,
        )
        StockHealth.LOW_STOCK -> StatusPill(
            text = "${strings.lowStockBadge} ($formattedQty)",
            containerColor = colors.warningContainer,
            contentColor = colors.warning,
        )
        StockHealth.OUT_OF_STOCK -> StatusPill(
            text = strings.soldOutBadge,
            containerColor = colors.dangerContainer,
            contentColor = colors.danger,
        )
    }
}

@Composable
fun ExpiryBadge(expiryStatus: ExpiryStatus, daysUntilExpiry: Long? = null) {
    val colors = PharmacyTheme.colors
    val strings = appStrings()
    when (expiryStatus) {
        ExpiryStatus.VALID -> StatusPill(
            text = if (daysUntilExpiry != null) "$daysUntilExpiry ${strings.daysLeftSuffix}" else strings.validBadge,
            containerColor = colors.successContainer,
            contentColor = colors.success,
        )
        ExpiryStatus.EXPIRING_SOON -> StatusPill(
            text = if (daysUntilExpiry != null) "${strings.expInPrefix} $daysUntilExpiry ${strings.daysLeftSuffix}" else strings.expiringSoonBadge,
            containerColor = colors.warningContainer,
            contentColor = colors.warning,
        )
        ExpiryStatus.EXPIRED -> StatusPill(
            text = strings.expiredBadge,
            containerColor = colors.dangerContainer,
            contentColor = colors.danger,
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    accentContainer: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            MetricCardContent(title, value, subtitle, icon, accentColor, accentContainer)
        }
    } else {
        Card(
            modifier = modifier,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            MetricCardContent(title, value, subtitle, icon, accentColor, accentContainer)
        }
    }
}

@Composable
private fun MetricCardContent(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    accentContainer: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_shelf_1797424109222),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(160.dp, 120.dp)
                .clip(RoundedCornerShape(16.dp)),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchFormDialog(
    medicineId: Long? = null,
    medicines: List<Medicine> = emptyList(),
    defaultSellingPrice: Double? = null,
    onDismiss: () -> Unit,
    onSave: (MedicineBatch) -> Unit,
) {
    val strings = appStrings()
    var selectedMedId by remember(medicineId) {
        mutableStateOf(medicineId ?: medicines.firstOrNull()?.id ?: 0L)
    }
    var medMenuExpanded by remember { mutableStateOf(false) }
    var batchNumber by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("20") }
    var purchasePriceText by remember { mutableStateOf("") }
    var sellingPriceText by remember(defaultSellingPrice) {
        mutableStateOf(defaultSellingPrice?.toString() ?: "")
    }
    var supplierName by remember { mutableStateOf("") }
    var expiryMillis by remember {
        mutableStateOf(PharmacyFormatters.daysFromNowMillis(180))
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedMed = medicines.firstOrNull { it.id == selectedMedId }
    LaunchedEffect(selectedMedId, medicines) {
        if (sellingPriceText.isBlank() && selectedMed != null) {
            sellingPriceText = selectedMed.currentSellingPrice.toString()
        }
    }

    val qty = quantityText.toIntOrNull()
    val cost = purchasePriceText.toDoubleOrNull() ?: 0.0
    val sell = sellingPriceText.toDoubleOrNull() ?: (selectedMed?.currentSellingPrice ?: 0.0)
    val canSave = selectedMedId > 0L && batchNumber.isNotBlank() && qty != null && qty > 0 && sell > 0.0

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = expiryMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { expiryMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancelLabel)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp)
                .heightIn(max = 680.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.receiveBatch,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (medicineId == null && medicines.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = medMenuExpanded,
                            onExpandedChange = { medMenuExpanded = !medMenuExpanded },
                        ) {
                            OutlinedTextField(
                                value = selectedMed?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(strings.brandNameLabel) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = medMenuExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            )
                            ExposedDropdownMenu(
                                expanded = medMenuExpanded,
                                onDismissRequest = { medMenuExpanded = false },
                            ) {
                                medicines.forEach { med ->
                                    DropdownMenuItem(
                                        text = { Text(med.name) },
                                        onClick = {
                                            selectedMedId = med.id
                                            sellingPriceText = med.currentSellingPrice.toString()
                                            medMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = batchNumber,
                        onValueChange = { batchNumber = it.uppercase() },
                        label = { Text(strings.batchNumberLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("batch_number_input"),
                    )
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth < 340.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = quantityText,
                                    onValueChange = { quantityText = it.filter { c -> c.isDigit() } },
                                    label = { Text(strings.quantityLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = purchasePriceText,
                                    onValueChange = { purchasePriceText = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text(strings.costPerUnitLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = quantityText,
                                    onValueChange = { quantityText = it.filter { c -> c.isDigit() } },
                                    label = { Text(strings.quantityLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = purchasePriceText,
                                    onValueChange = { purchasePriceText = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text(strings.costPerUnitLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = sellingPriceText,
                        onValueChange = { sellingPriceText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(strings.batchSellingPriceLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = PharmacyFormatters.formatDate(expiryMillis),
                            fontFamily = JetBrainsMonoFamily,
                        )
                    }
                    OutlinedTextField(
                        value = supplierName,
                        onValueChange = { supplierName = it },
                        label = { Text(strings.supplierLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(strings.cancelLabel, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            val safeQty = qty ?: return@Button
                            onSave(
                                MedicineBatch(
                                    medicineId = selectedMedId,
                                    batchNumber = batchNumber.trim(),
                                    quantity = safeQty,
                                    initialQuantity = safeQty,
                                    purchasePrice = cost,
                                    sellingPrice = sell,
                                    expiryDateMillis = expiryMillis,
                                    supplierName = supplierName.trim(),
                                )
                            )
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_batch_button"),
                    ) {
                        Text(strings.addBatchLabel, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun ShelfFormDialog(
    initial: Shelf? = null,
    onDismiss: () -> Unit,
    onSave: (Shelf) -> Unit,
) {
    val strings = appStrings()
    var code by remember(initial) { mutableStateOf(initial?.code ?: "") }
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var zone by remember(initial) { mutableStateOf(initial?.zone ?: "OTC") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    val isValid = code.isNotBlank() && name.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp)
                .heightIn(max = 640.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (initial == null) strings.addShelf else strings.editShelf,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase() },
                        label = { Text("${strings.rackNumberLabel} (R-01) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("shelf_code_input"),
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.brandNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("shelf_name_input"),
                    )
                    OutlinedTextField(
                        value = zone,
                        onValueChange = { zone = it },
                        label = { Text("Zone (OTC, Rx, Cold)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(strings.cancelLabel, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onSave(
                                Shelf(
                                    id = initial?.id ?: 0L,
                                    code = code.trim(),
                                    name = name.trim(),
                                    zone = zone.trim().ifBlank { "General" },
                                    description = description.trim(),
                                )
                            )
                        },
                        enabled = isValid,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_shelf_button"),
                    ) {
                        Text(strings.saveLabel, maxLines = 1)
                    }
                }
            }
        }
    }
}
