package com.example.ui.sales

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.SaleWithItems
import com.example.domain.model.MedicineCategory
import com.example.domain.model.MedicineWithStock
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.components.StockHealthBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PharmacyTheme
import com.example.util.PharmacyFormatters
import com.example.util.appStrings
import com.example.viewmodel.SalesUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    uiState: SalesUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onAddToCart: (MedicineWithStock) -> Unit,
    onDecrementFromCart: (Long) -> Unit,
    onRemoveFromCart: (Long) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (String) -> Unit,
    onPaymentMethodChange: (String) -> Unit,
    onCustomerNoteChange: (String) -> Unit,
    onCompleteCheckout: () -> Unit,
    onDismissError: () -> Unit,
    onDismissReceipt: () -> Unit,
) {
    val strings = appStrings()
    var selectedSegment by remember { mutableIntStateOf(0) }
    var showCartSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val currency = uiState.settings.currencySymbol.ifBlank { "৳" }
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onDismissError()
        }
    }

    if (showCartSheet && uiState.cartItems.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = sheetState,
        ) {
            CheckoutBottomSheetContent(
                uiState = uiState,
                currency = currency,
                onAddToCart = onAddToCart,
                onDecrementFromCart = onDecrementFromCart,
                onRemoveFromCart = onRemoveFromCart,
                onClearCart = {
                    onClearCart()
                    showCartSheet = false
                },
                onDiscountChange = onDiscountChange,
                onPaymentMethodChange = onPaymentMethodChange,
                onCustomerNoteChange = onCustomerNoteChange,
                onCompleteCheckout = {
                    showCartSheet = false
                    onCompleteCheckout()
                },
            )
        }
    }

    uiState.lastCompletedSale?.let { receipt ->
        SaleReceiptDialog(
            sale = receipt,
            storeName = uiState.settings.storeName,
            currency = currency,
            onShare = {
                val receiptText = buildReceiptText(receipt, uiState.settings.storeName, currency)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Invoice ${receipt.transaction.invoiceNumber}")
                    putExtra(Intent.EXTRA_TEXT, receiptText)
                }
                context.startActivity(Intent.createChooser(shareIntent, strings.shareLabel))
            },
            onDismiss = onDismissReceipt,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.counterBillingTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.fefoEnabledSubtitle,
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(
                visible = selectedSegment == 0 && uiState.cartItems.isNotEmpty(),
                enter = fadeIn(tween(150)) + expandVertically(tween(150)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(120)),
            ) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.totalCartUnits} ${strings.unitsDispensedLabel} · ${uiState.cartItems.size} items",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = PharmacyFormatters.formatCurrency(uiState.grandTotal, currency),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { showCartSheet = true },
                            modifier = Modifier.testTag("review_cart_button"),
                        ) {
                            Icon(Icons.Outlined.ReceiptLong, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.reviewAndBill, maxLines = 1)
                        }
                    }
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
                    listOf(
                        strings.newBillTab,
                        "${strings.billHistoryTab} (${uiState.recentSales.size})",
                    ).forEachIndexed { index, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                            selected = selectedSegment == index,
                            onClick = { selectedSegment = index },
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (selectedSegment == 0) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                strings.searchSalesPlaceholder,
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
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("sales_search_input"),
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "sales_cat_all") {
                            FilterChip(
                                selected = uiState.selectedCategory == null,
                                onClick = { onCategoryChange(null) },
                                label = { Text(strings.allLabel) },
                            )
                        }
                        items(MedicineCategory.entries, key = { it.rawValue }) { cat ->
                            FilterChip(
                                selected = uiState.selectedCategory.equals(cat.rawValue, ignoreCase = true),
                                onClick = {
                                    onCategoryChange(
                                        if (uiState.selectedCategory.equals(cat.rawValue, ignoreCase = true)) null else cat.rawValue
                                    )
                                },
                                label = { Text(PharmacyFormatters.formatCategory(cat.rawValue, strings)) },
                            )
                        }
                    }

                    if (uiState.medicines.isEmpty()) {
                        EmptyStatePanel(
                            title = strings.noMedicinesSalesTitle,
                            description = strings.noMedicinesSalesDesc,
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = if (uiState.cartItems.isNotEmpty()) 96.dp else 20.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = uiState.medicines,
                                key = { it.medicine.id },
                                contentType = { "sales_medicine" },
                            ) { item ->
                                val inCartQty = uiState.cartQtyById[item.medicine.id] ?: 0
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = item.medicine.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val potencyAndSize = listOf(
                                                item.medicine.formattedPotency(),
                                                item.medicine.packageSize,
                                            ).filter { it.isNotBlank() }.joinToString(" · ")
                                            if (potencyAndSize.isNotBlank()) {
                                                Text(
                                                    text = potencyAndSize,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Text(
                                                text = "${PharmacyFormatters.formatCurrency(item.medicine.currentSellingPrice, currency)} · ${item.medicine.company} · ${strings.rackPrefix} ${item.displayRack.ifBlank { "—" }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            StockHealthBadge(
                                                stockHealth = item.stockHealth,
                                                validStock = item.validStock,
                                                unit = item.medicine.unit,
                                                category = item.medicine.category,
                                            )
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        if (inCartQty == 0) {
                                            Button(
                                                onClick = { onAddToCart(item) },
                                                enabled = item.validStock > 0,
                                                modifier = Modifier.testTag("add_to_cart_${item.medicine.id}"),
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text(strings.addToBill, maxLines = 1)
                                            }
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { onDecrementFromCart(item.medicine.id) },
                                                    modifier = Modifier.testTag("dec_cart_${item.medicine.id}"),
                                                ) {
                                                    Icon(Icons.Outlined.Remove, contentDescription = "Decrease quantity")
                                                }
                                                Text(
                                                    text = "$inCartQty",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp),
                                                )
                                                IconButton(
                                                    onClick = { onAddToCart(item) },
                                                    enabled = inCartQty < item.validStock,
                                                    modifier = Modifier.testTag("inc_cart_${item.medicine.id}"),
                                                ) {
                                                    Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (uiState.recentSales.isEmpty()) {
                        EmptyStatePanel(
                            title = strings.noBillsTitle,
                            description = strings.noBillsDesc,
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = uiState.recentSales,
                                key = { "hist_${it.transaction.id}" },
                                contentType = { "sales_history" },
                            ) { sale ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = sale.transaction.invoiceNumber,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = JetBrainsMonoFamily,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = PharmacyFormatters.formatCurrency(sale.transaction.totalAmount, currency),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Text(
                                            text = "${sale.transaction.paymentMethod} · ${PharmacyFormatters.formatDateTime(sale.transaction.soldAtMillis)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        HorizontalDivider()
                                        sale.items.forEach { line ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "${line.medicineName} ×${line.quantity} (${line.batchNumber})",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = PharmacyFormatters.formatCurrency(line.unitPrice * line.quantity, currency),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontFamily = JetBrainsMonoFamily,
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckoutBottomSheetContent(
    uiState: SalesUiState,
    currency: String,
    onAddToCart: (MedicineWithStock) -> Unit,
    onDecrementFromCart: (Long) -> Unit,
    onRemoveFromCart: (Long) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (String) -> Unit,
    onPaymentMethodChange: (String) -> Unit,
    onCustomerNoteChange: (String) -> Unit,
    onCompleteCheckout: () -> Unit,
) {
    val strings = appStrings()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(strings.checkoutSummary, style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onClearCart) {
                Text(strings.clearCart)
            }
        }

        uiState.cartItems.forEach { cartItem ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cartItem.medicineWithStock.medicine.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = PharmacyFormatters.formatCurrency(cartItem.lineTotal, currency),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onDecrementFromCart(cartItem.medicineWithStock.medicine.id) }) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Decrease")
                            }
                            Text(
                                text = "${cartItem.quantity}",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFamily,
                            )
                            IconButton(
                                onClick = { onAddToCart(cartItem.medicineWithStock) },
                                enabled = cartItem.quantity < cartItem.medicineWithStock.validStock,
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase")
                            }
                            IconButton(onClick = { onRemoveFromCart(cartItem.medicineWithStock.medicine.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove item")
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        cartItem.allocations.forEach { alloc ->
                            StatusPill(
                                text = "FEFO: ${alloc.batchNumber} ×${alloc.quantity} (${PharmacyFormatters.formatDate(alloc.expiryDateMillis)})",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = uiState.discountInput,
            onValueChange = onDiscountChange,
            label = { Text("${strings.discountLabel} ($currency)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = uiState.customerNote,
            onValueChange = onCustomerNoteChange,
            label = { Text(strings.customerNoteLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(strings.paymentMethodLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "Cash" to strings.cashLabel,
                "bKash / Nagad" to "bKash / Nagad",
                "Card" to strings.cardLabel,
            ).forEach { (value, label) ->
                FilterChip(
                    selected = uiState.paymentMethod == value,
                    onClick = { onPaymentMethodChange(value) },
                    label = { Text(label) },
                )
            }
        }

        HorizontalDivider()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.subtotalLabel, style = MaterialTheme.typography.bodyMedium)
            Text(PharmacyFormatters.formatCurrency(uiState.subtotal, currency), fontFamily = JetBrainsMonoFamily)
        }
        if (uiState.parsedDiscount > 0.0) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.discountLabel, style = MaterialTheme.typography.bodyMedium)
                Text("-${PharmacyFormatters.formatCurrency(uiState.parsedDiscount, currency)}", fontFamily = JetBrainsMonoFamily)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.totalPayableLabel, style = MaterialTheme.typography.titleLarge)
            Text(
                text = PharmacyFormatters.formatCurrency(uiState.grandTotal, currency),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Button(
            onClick = onCompleteCheckout,
            enabled = !uiState.isCheckingOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("complete_sale_button"),
        ) {
            Text(if (uiState.isCheckingOut) strings.processingLabel else strings.completeSaleBtn)
        }
    }
}

@Composable
private fun SaleReceiptDialog(
    sale: SaleWithItems,
    storeName: String,
    currency: String,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = appStrings()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Sale completed",
                tint = PharmacyTheme.colors.success,
            )
        },
        title = {
            Text(
                text = "${strings.billPrefix} ${sale.transaction.invoiceNumber}",
                fontFamily = JetBrainsMonoFamily,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$storeName · ${sale.transaction.paymentMethod}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider()
                sale.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.medicineName} ×${item.quantity}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = item.batchNumber,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = PharmacyFormatters.formatCurrency(item.unitPrice * item.quantity, currency),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFamily,
                        )
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(strings.totalPaidLabel, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = PharmacyFormatters.formatCurrency(sale.transaction.totalAmount, currency),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(strings.doneLabel)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onShare) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.shareLabel)
            }
        },
    )
}

private fun buildReceiptText(sale: SaleWithItems, storeName: String, currency: String): String {
    return buildString {
        appendLine(storeName)
        appendLine("Invoice: ${sale.transaction.invoiceNumber}")
        appendLine("Date: ${PharmacyFormatters.formatDateTime(sale.transaction.soldAtMillis)}")
        appendLine("Payment: ${sale.transaction.paymentMethod}")
        appendLine("-----------------------------")
        sale.items.forEach { item ->
            appendLine("${item.medicineName} x${item.quantity} [Batch ${item.batchNumber}] - ${PharmacyFormatters.formatCurrency(item.unitPrice * item.quantity, currency)}")
        }
        appendLine("-----------------------------")
        if (sale.transaction.discountAmount > 0.0) {
            appendLine("Discount: -${PharmacyFormatters.formatCurrency(sale.transaction.discountAmount, currency)}")
        }
        appendLine("TOTAL: ${PharmacyFormatters.formatCurrency(sale.transaction.totalAmount, currency)}")
    }
}
