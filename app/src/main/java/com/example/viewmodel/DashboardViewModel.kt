package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AppSettings
import com.example.data.repository.MedicineRepository
import com.example.domain.model.DashboardSummary
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.StockHealth
import com.example.util.PharmacyFormatters
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class DashboardUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val summary: DashboardSummary = DashboardSummary(),
)

class DashboardViewModel(
    private val repository: MedicineRepository,
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeededOnFirstRun()
        }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.settingsFlow,
        repository.medicinesWithStockFlow,
        repository.batchesWithMedicineFlow,
        repository.salesWithItemsFlow,
    ) { settings, medicines, batches, sales ->
        val now = System.currentTimeMillis()
        val startOfToday = PharmacyFormatters.startOfTodayMillis(now)
        val todaySales = sales.filter { it.transaction.soldAtMillis >= startOfToday }
        val todayRevenue = todaySales.sumOf { it.transaction.totalAmount }
        val todayCost = todaySales.sumOf { it.transaction.estimatedCost }
        val todayProfit = (todayRevenue - todayCost).coerceAtLeast(0.0)

        val inventoryValue = medicines.sumOf { med ->
            med.batches.filter { it.expiryDateMillis > now }
                .sumOf { it.quantity * med.medicine.currentSellingPrice }
        }
        val totalValidUnits = medicines.sumOf { it.validStock }

        val urgentExpiryBatches = batches
            .filter {
                it.batch.quantity > 0 &&
                    (it.expiryStatus == ExpiryStatus.EXPIRED || it.expiryStatus == ExpiryStatus.EXPIRING_SOON)
            }
            .sortedBy { it.batch.expiryDateMillis }

        val lowStockMeds = medicines
            .filter { it.stockHealth == StockHealth.LOW_STOCK || it.stockHealth == StockHealth.OUT_OF_STOCK }
            .sortedBy { it.validStock }

        DashboardUiState(
            isLoading = false,
            settings = settings,
            summary = DashboardSummary(
                todayRevenue = todayRevenue,
                todayProfit = todayProfit,
                todaySalesCount = todaySales.size,
                totalInventoryValue = inventoryValue,
                totalMedicines = medicines.size,
                totalValidUnits = totalValidUnits,
                lowStockCount = medicines.count { it.stockHealth == StockHealth.LOW_STOCK },
                outOfStockCount = medicines.count { it.stockHealth == StockHealth.OUT_OF_STOCK },
                expiringSoonCount = batches.count { it.batch.quantity > 0 && it.expiryStatus == ExpiryStatus.EXPIRING_SOON },
                expiredBatchCount = batches.count { it.batch.quantity > 0 && it.expiryStatus == ExpiryStatus.EXPIRED },
                urgentExpiryBatches = urgentExpiryBatches.take(5),
                lowStockMedicines = lowStockMeds.take(5),
                recentSales = sales.take(4),
            ),
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState(),
        )

    fun toggleLanguage() {
        viewModelScope.launch {
            repository.toggleLanguage()
        }
    }
}
