package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AppSettings
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.Shelf
import com.example.data.repository.MedicineRepository
import com.example.domain.model.BatchWithMedicine
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.MedicineWithStock
import com.example.domain.model.ShelfWithSummary
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class InventoryTab(val label: String) {
    ALERTS("Expiry Alerts"),
    BATCHES("All Batches"),
    SHELVES("Shelves"),
}

@Immutable
data class InventoryUiState(
    val selectedTab: InventoryTab = InventoryTab.ALERTS,
    val alertBatches: List<BatchWithMedicine> = emptyList(),
    val allBatches: List<BatchWithMedicine> = emptyList(),
    val shelves: List<ShelfWithSummary> = emptyList(),
    val medicines: List<MedicineWithStock> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val searchQuery: String = "",
)

class InventoryViewModel(
    private val repository: MedicineRepository,
) : ViewModel() {

    private val selectedTab = MutableStateFlow(InventoryTab.ALERTS)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<InventoryUiState> = combine(
        repository.batchesWithMedicineFlow,
        repository.shelvesWithSummaryFlow,
        repository.medicinesWithStockFlow,
        repository.settingsFlow,
        selectedTab,
        searchQuery,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allBatches = values[0] as List<BatchWithMedicine>
        @Suppress("UNCHECKED_CAST")
        val shelves = values[1] as List<ShelfWithSummary>
        @Suppress("UNCHECKED_CAST")
        val medicines = values[2] as List<MedicineWithStock>
        val settings = values[3] as AppSettings
        val tab = values[4] as InventoryTab
        val query = values[5] as String

        val filteredBatches = allBatches.filter { b ->
            query.isBlank() ||
                b.medicineName.contains(query, ignoreCase = true) ||
                b.genericName.contains(query, ignoreCase = true) ||
                b.company.contains(query, ignoreCase = true) ||
                b.batch.batchNumber.contains(query, ignoreCase = true) ||
                (b.shelfCode?.contains(query, ignoreCase = true) == true)
        }

        val alertBatches = filteredBatches.filter {
            it.batch.quantity > 0 &&
                (it.expiryStatus == ExpiryStatus.EXPIRED || it.expiryStatus == ExpiryStatus.EXPIRING_SOON)
        }

        InventoryUiState(
            selectedTab = tab,
            alertBatches = alertBatches,
            allBatches = filteredBatches,
            shelves = shelves,
            medicines = medicines,
            settings = settings,
            searchQuery = query,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InventoryUiState(),
        )

    fun selectTab(tab: InventoryTab) {
        selectedTab.value = tab
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun saveBatch(batch: MedicineBatch) {
        viewModelScope.launch {
            repository.saveBatch(batch)
        }
    }

    fun adjustBatchQuantity(batchId: Long, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateBatchQuantity(batchId, newQuantity)
        }
    }

    fun writeOffExpiredBatch(batchId: Long) {
        viewModelScope.launch {
            repository.updateBatchQuantity(batchId, 0)
        }
    }

    fun deleteBatch(batch: MedicineBatch) {
        viewModelScope.launch {
            repository.deleteBatch(batch)
        }
    }

    fun saveShelf(shelf: Shelf) {
        viewModelScope.launch {
            repository.saveShelf(shelf)
        }
    }

    fun deleteShelf(shelf: Shelf) {
        viewModelScope.launch {
            repository.deleteShelf(shelf)
        }
    }
}
