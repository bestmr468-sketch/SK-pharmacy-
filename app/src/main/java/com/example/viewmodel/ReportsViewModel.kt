package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AppSettings
import com.example.data.repository.MedicineRepository
import com.example.domain.model.DailySalesPoint
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.ReportPeriod
import com.example.domain.model.ReportsSummary
import com.example.domain.model.TopSellingMedicine
import com.example.util.PharmacyFormatters
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import java.util.concurrent.TimeUnit

@Immutable
data class ReportsUiState(
    val settings: AppSettings = AppSettings(),
    val summary: ReportsSummary = ReportsSummary(),
)

class ReportsViewModel(
    repository: MedicineRepository,
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(ReportPeriod.SEVEN_DAYS)

    val uiState: StateFlow<ReportsUiState> = combine(
        repository.settingsFlow,
        repository.salesWithItemsFlow,
        repository.batchesWithMedicineFlow,
        repository.priceHistoryEntriesFlow,
        selectedPeriod,
    ) { settings, sales, batches, priceHistory, period ->
        val now = System.currentTimeMillis()
        val cutoffMillis = when (period) {
            ReportPeriod.TODAY -> PharmacyFormatters.startOfTodayMillis(now)
            ReportPeriod.SEVEN_DAYS -> now - TimeUnit.DAYS.toMillis(7)
            ReportPeriod.THIRTY_DAYS -> now - TimeUnit.DAYS.toMillis(30)
            ReportPeriod.ALL_TIME -> 0L
        }

        val periodSales = sales.filter { it.transaction.soldAtMillis >= cutoffMillis }
        val totalRevenue = periodSales.sumOf { it.transaction.totalAmount }
        val totalCost = periodSales.sumOf { it.transaction.estimatedCost }
        val grossProfit = (totalRevenue - totalCost).coerceAtLeast(0.0)
        val marginPercent = if (totalRevenue > 0.0) (grossProfit / totalRevenue) * 100.0 else 0.0

        val allItems = periodSales.flatMap { it.items }
        val unitsDispensed = allItems.sumOf { it.quantity }

        val topMedicines = allItems
            .groupBy { it.medicineId to it.medicineName }
            .map { (key, items) ->
                val rev = items.sumOf { it.unitPrice * it.quantity }
                val cost = items.sumOf { it.unitCost * it.quantity }
                TopSellingMedicine(
                    medicineId = key.first,
                    medicineName = key.second,
                    unitsSold = items.sumOf { it.quantity },
                    revenue = rev,
                    estimatedProfit = (rev - cost).coerceAtLeast(0.0),
                )
            }
            .sortedByDescending { it.revenue }
            .take(6)

        val trendDays = if (period == ReportPeriod.TODAY) 1 else 7
        val dailyTrend = (trendDays - 1 downTo 0).map { daysAgo ->
            val dayStart = PharmacyFormatters.startOfTodayMillis(now - TimeUnit.DAYS.toMillis(daysAgo.toLong()))
            val dayEnd = dayStart + TimeUnit.DAYS.toMillis(1)
            val daySales = periodSales.filter {
                it.transaction.soldAtMillis in dayStart until dayEnd
            }
            val rev = daySales.sumOf { it.transaction.totalAmount }
            val cost = daySales.sumOf { it.transaction.estimatedCost }
            DailySalesPoint(
                label = PharmacyFormatters.formatShortDate(dayStart),
                revenue = rev,
                profit = (rev - cost).coerceAtLeast(0.0),
            )
        }

        val atRiskValue = batches
            .filter {
                it.batch.quantity > 0 &&
                    (it.expiryStatus == ExpiryStatus.EXPIRED || it.expiryStatus == ExpiryStatus.EXPIRING_SOON)
            }
            .sumOf { it.batch.quantity * it.batch.sellingPrice }

        ReportsUiState(
            settings = settings,
            summary = ReportsSummary(
                period = period,
                totalRevenue = totalRevenue,
                totalCost = totalCost,
                grossProfit = grossProfit,
                marginPercent = marginPercent,
                transactionCount = periodSales.size,
                unitsDispensed = unitsDispensed,
                expiringAtRiskValue = atRiskValue,
                dailyTrend = dailyTrend,
                topMedicines = topMedicines,
                recentPriceChanges = priceHistory.take(15),
            ),
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReportsUiState(),
        )

    fun selectPeriod(period: ReportPeriod) {
        selectedPeriod.value = period
    }
}
