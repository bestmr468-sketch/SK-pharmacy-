package com.example.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExpiryBadge
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StockHealthBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PharmacyTheme
import com.example.util.PharmacyFormatters
import com.example.util.appStrings
import com.example.viewmodel.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    isOnline: Boolean,
    onToggleLanguage: () -> Unit,
    onNavigateToSales: () -> Unit,
    onNavigateToInventoryAlerts: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToMedicineDetail: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val summary = uiState.summary
    val currency = uiState.settings.currencySymbol.ifBlank { "৳" }
    val semColors = PharmacyTheme.colors
    val strings = appStrings()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.settings.storeName.ifBlank { strings.appTitle },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.offlineCounterSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(end = 4.dp)
                            .testTag("dashboard_language_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Translate,
                                contentDescription = "Switch Language",
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (uiState.settings.languageCode == "bn") "EN" else "বাংলা",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.testTag("open_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = strings.settingsTitle,
                        )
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero Banner Card (Real DB SKU + Unit counts + Network Status)
                item(key = "hero_banner", contentType = "hero") {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 196.dp)
                                .height(IntrinsicSize.Min),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_pharmacy_banner_1797424110423),
                                contentDescription = "Pharmacy shelf illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xEB064E3B),
                                                Color(0xBD0F766E),
                                                Color(0x590F766E),
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        StatusPill(
                                            text = "${summary.totalMedicines} ${strings.skusTracked}",
                                            containerColor = Color.White.copy(alpha = 0.22f),
                                            contentColor = Color.White,
                                        )
                                        StatusPill(
                                            text = "${summary.totalValidUnits} ${strings.totalUnitsTracked}",
                                            containerColor = Color.White.copy(alpha = 0.16f),
                                            contentColor = Color.White,
                                        )
                                        StatusPill(
                                            text = if (isOnline) strings.onlineLabel else strings.offlineReadyLabel,
                                            containerColor = Color.White.copy(alpha = 0.18f),
                                            contentColor = Color.White,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = strings.fefoCounterReady,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = strings.fefoHeroSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = onNavigateToSales,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Color(0xFF064E3B),
                                        ),
                                        modifier = Modifier.testTag("dashboard_new_sale_button"),
                                    ) {
                                        Icon(Icons.Filled.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.newSale, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    FilledTonalButton(
                                        onClick = onNavigateToInventoryAlerts,
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color.White.copy(alpha = 0.22f),
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier.testTag("dashboard_stock_button"),
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.stockAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2x2 Metrics Grid (equal-height cards, 100% live DB values)
                item(key = "metrics_grid", contentType = "metrics") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricCard(
                                title = strings.todaysSales,
                                value = PharmacyFormatters.formatCurrency(summary.todayRevenue, currency),
                                subtitle = "${summary.todaySalesCount} ${strings.billsTodaySuffix}",
                                icon = Icons.Outlined.AttachMoney,
                                accentColor = MaterialTheme.colorScheme.primary,
                                accentContainer = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = onNavigateToSales,
                            )
                            MetricCard(
                                title = strings.todaysProfit,
                                value = PharmacyFormatters.formatCurrency(summary.todayProfit, currency),
                                subtitle = strings.estimatedMargin,
                                icon = Icons.Outlined.TrendingUp,
                                accentColor = semColors.success,
                                accentContainer = semColors.successContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricCard(
                                title = strings.stockValuation,
                                value = PharmacyFormatters.formatCurrency(summary.totalInventoryValue, currency),
                                subtitle = "${summary.totalValidUnits} ${strings.validRetailStock}",
                                icon = Icons.Outlined.Inventory2,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = onNavigateToCatalog,
                            )
                            val totalAlerts = summary.expiringSoonCount + summary.expiredBatchCount + summary.lowStockCount + summary.outOfStockCount
                            MetricCard(
                                title = strings.activeAlerts,
                                value = totalAlerts.toString(),
                                subtitle = "${summary.outOfStockCount} ${strings.soldOutLabel} · ${summary.lowStockCount} ${strings.lowLabel}",
                                icon = Icons.Outlined.WarningAmber,
                                accentColor = if (summary.outOfStockCount > 0 || summary.expiredBatchCount > 0) semColors.danger else if (totalAlerts > 0) semColors.warning else semColors.success,
                                accentContainer = if (summary.outOfStockCount > 0 || summary.expiredBatchCount > 0) semColors.dangerContainer else if (totalAlerts > 0) semColors.warningContainer else semColors.successContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = onNavigateToInventoryAlerts,
                            )
                        }
                    }
                }

                if (summary.totalMedicines == 0) {
                    item(key = "empty_pharmacy", contentType = "empty") {
                        EmptyStatePanel(
                            title = strings.emptyPharmacyTitle,
                            description = strings.emptyPharmacyDesc,
                            actionLabel = strings.addFirstMedicine,
                            onAction = onNavigateToCatalog,
                        )
                    }
                } else {
                    // Expiry Alerts Section
                    item(key = "expiry_header", contentType = "header") {
                        SectionHeader(
                            title = strings.urgentExpiryAlerts,
                            actionLabel = strings.viewAll,
                            onAction = onNavigateToInventoryAlerts,
                        )
                    }
                    if (summary.urgentExpiryBatches.isEmpty()) {
                        item(key = "no_expiry_alerts", contentType = "info") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Text(
                                    text = strings.noExpiryAlertsDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(
                            items = summary.urgentExpiryBatches,
                            key = { "exp_${it.batch.id}" },
                            contentType = { "expiry_alert" },
                        ) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToMedicineDetail(item.batch.medicineId) },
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
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = item.medicineName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${item.batch.batchNumber} · ${PharmacyFormatters.formatStockUnit(item.batch.quantity, item.unit, strings)} · ${PharmacyFormatters.formatDate(item.batch.expiryDateMillis)}",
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
                            }
                        }
                    }

                    // Low Stock & Sold Out Watchlist
                    item(key = "low_stock_header", contentType = "header") {
                        SectionHeader(
                            title = strings.lowStockWatchlist,
                            actionLabel = strings.catalogLabel,
                            onAction = onNavigateToCatalog,
                        )
                    }
                    if (summary.lowStockMedicines.isEmpty()) {
                        item(key = "no_low_stock", contentType = "info") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Text(
                                    text = strings.noLowStockDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(
                            items = summary.lowStockMedicines,
                            key = { "low_${it.medicine.id}" },
                            contentType = { "low_stock" },
                        ) { med ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToMedicineDetail(med.medicine.id) },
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
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = med.medicine.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${strings.rackPrefix} ${med.displayRack.ifBlank { strings.noRack }} · ${med.medicine.company}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StockHealthBadge(
                                        stockHealth = med.stockHealth,
                                        validStock = med.validStock,
                                        unit = med.medicine.unit,
                                        category = med.medicine.category,
                                    )
                                }
                            }
                        }
                    }

                    // Recent Bills
                    if (summary.recentSales.isNotEmpty()) {
                        item(key = "recent_sales_header", contentType = "header") {
                            SectionHeader(
                                title = strings.recentCounterBills,
                                actionLabel = strings.openPos,
                                onAction = onNavigateToSales,
                            )
                        }
                        items(
                            items = summary.recentSales,
                            key = { "sale_${it.transaction.id}" },
                            contentType = { "recent_sale" },
                        ) { sale ->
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
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = "${sale.transaction.invoiceNumber} · ${sale.transaction.paymentMethod}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${sale.items.sumOf { it.quantity }} ${strings.unitsDispensedLabel} · ${PharmacyFormatters.formatDateTime(sale.transaction.soldAtMillis)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = PharmacyFormatters.formatCurrency(sale.transaction.totalAmount, currency),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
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

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onAction) {
            Text(actionLabel, maxLines = 1)
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
