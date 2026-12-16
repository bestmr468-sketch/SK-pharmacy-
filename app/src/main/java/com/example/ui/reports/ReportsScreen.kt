package com.example.ui.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.DailySalesPoint
import com.example.domain.model.ReportPeriod
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PharmacyTheme
import com.example.util.PharmacyFormatters
import com.example.util.appStrings
import com.example.viewmodel.ReportsUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    uiState: ReportsUiState,
    onSelectPeriod: (ReportPeriod) -> Unit,
) {
    val strings = appStrings()
    val summary = uiState.summary
    val currency = uiState.settings.currencySymbol.ifBlank { "৳" }
    val semColors = PharmacyTheme.colors

    fun periodLabel(period: ReportPeriod): String = when (period) {
        ReportPeriod.TODAY -> strings.periodToday
        ReportPeriod.SEVEN_DAYS -> strings.period7Days
        ReportPeriod.THIRTY_DAYS -> strings.period30Days
        ReportPeriod.ALL_TIME -> strings.periodAllTime
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.reportsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.reportsSubtitle,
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "period_selector", contentType = "filter_row") {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(ReportPeriod.entries, key = { it.name }) { period ->
                            FilterChip(
                                selected = summary.period == period,
                                onClick = { onSelectPeriod(period) },
                                label = { Text(periodLabel(period)) },
                            )
                        }
                    }
                }

                item(key = "report_metrics", contentType = "metrics") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricCard(
                                title = strings.revenueLabel,
                                value = PharmacyFormatters.formatCurrency(summary.totalRevenue, currency),
                                subtitle = "${summary.transactionCount} ${strings.billHistoryTab}",
                                icon = Icons.Outlined.AttachMoney,
                                accentColor = MaterialTheme.colorScheme.primary,
                                accentContainer = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            MetricCard(
                                title = strings.grossProfitLabel,
                                value = PharmacyFormatters.formatCurrency(summary.grossProfit, currency),
                                subtitle = String.format(Locale.US, "%.1f%% %s", summary.marginPercent, strings.marginSuffix),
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
                                title = strings.unitsDispensedLabel,
                                value = summary.unitsDispensed.toString(),
                                subtitle = PharmacyFormatters.formatCurrency(summary.totalCost, currency),
                                icon = Icons.Outlined.Inventory2,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            MetricCard(
                                title = strings.expiryAtRiskLabel,
                                value = PharmacyFormatters.formatCurrency(summary.expiringAtRiskValue, currency),
                                subtitle = strings.urgentExpiryAlerts,
                                icon = Icons.Outlined.WarningAmber,
                                accentColor = if (summary.expiringAtRiskValue > 0.0) semColors.warning else semColors.success,
                                accentContainer = if (summary.expiringAtRiskValue > 0.0) semColors.warningContainer else semColors.successContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }

                item(key = "revenue_chart", contentType = "chart") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.dailyChartTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusPill(
                                    text = periodLabel(summary.period),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            RevenueBarChart(points = summary.dailyTrend)
                        }
                    }
                }

                item(key = "top_selling_header", contentType = "header") {
                    Text(strings.topSellingTitle, style = MaterialTheme.typography.titleMedium)
                }
                if (summary.topMedicines.isEmpty()) {
                    item(key = "no_sales_period", contentType = "empty") {
                        EmptyStatePanel(
                            title = strings.noSalesPeriodTitle,
                            description = strings.noSalesPeriodDesc,
                        )
                    }
                } else {
                    items(
                        items = summary.topMedicines,
                        key = { "top_${it.medicineId}" },
                        contentType = { "top_medicine" },
                    ) { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.medicineName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${item.unitsSold} ${strings.unitsDispensedLabel} · ${strings.grossProfitLabel}: ${PharmacyFormatters.formatCurrency(item.estimatedProfit, currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = PharmacyFormatters.formatCurrency(item.revenue, currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                item(key = "price_history_header", contentType = "header") {
                    Text(strings.recentPriceHistoryTitle, style = MaterialTheme.typography.titleMedium)
                }
                if (summary.recentPriceChanges.isEmpty()) {
                    item(key = "no_price_changes", contentType = "empty") {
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
                        items = summary.recentPriceChanges,
                        key = { "pr_${it.history.id}" },
                        contentType = { "price_change" },
                    ) { entry ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.medicineName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${entry.history.reason} · ${PharmacyFormatters.formatDate(entry.history.changedAtMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${PharmacyFormatters.formatCurrency(entry.history.oldPrice, currency)} → ${PharmacyFormatters.formatCurrency(entry.history.newPrice, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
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

@Composable
private fun RevenueBarChart(points: List<DailySalesPoint>) {
    val revenueColor = MaterialTheme.colorScheme.primary
    val profitColor = PharmacyTheme.colors.success
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val density = LocalDensity.current
    val cornerRadius = remember(density) {
        val px = with(density) { 6.dp.toPx() }
        CornerRadius(px, px)
    }
    val maxVal = remember(points) {
        (points.maxOfOrNull { it.revenue } ?: 0.0).coerceAtLeast(10.0)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val groupWidth = size.width / points.size
            val barWidth = (groupWidth * 0.28f).coerceAtMost(28.dp.toPx())
            val gap = 4.dp.toPx()
            val minBar = 4.dp.toPx()
            val minProfit = 2.dp.toPx()

            points.forEachIndexed { index, point ->
                val centerX = groupWidth * index + groupWidth / 2f
                val revHeight = ((point.revenue / maxVal).toFloat() * size.height).coerceAtLeast(minBar)
                val profHeight = ((point.profit / maxVal).toFloat() * size.height).coerceAtLeast(minProfit)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(centerX - barWidth - gap / 2f, 0f),
                    size = Size(barWidth * 2f + gap, size.height),
                    cornerRadius = cornerRadius,
                )

                drawRoundRect(
                    color = revenueColor,
                    topLeft = Offset(centerX - barWidth - gap / 2f, size.height - revHeight),
                    size = Size(barWidth, revHeight),
                    cornerRadius = cornerRadius,
                )

                drawRoundRect(
                    color = profitColor,
                    topLeft = Offset(centerX + gap / 2f, size.height - profHeight),
                    size = Size(barWidth, profHeight),
                    cornerRadius = cornerRadius,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
