package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AppSettings
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.PriceHistory
import com.example.data.local.entity.Shelf
import com.example.data.repository.MedicineRepository
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.MedicineCategory
import com.example.domain.model.MedicineWithStock
import com.example.domain.model.StockHealth
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MedicineFilter {
    ALL,
    LOW_STOCK,
    SOLD_OUT,
    EXPIRING,
    RX_ONLY,
}

enum class MedicineSort {
    NAME_ASC,
    STOCK_LOW_FIRST,
    PRICE_LOW_FIRST,
    NEAREST_EXPIRY,
}

@Immutable
data class MedicineCatalogUiState(
    val medicines: List<MedicineWithStock> = emptyList(),
    val totalCatalogCount: Int = 0,
    val shelves: List<Shelf> = emptyList(),
    val categoryCounts: Map<String, Int> = emptyMap(),
    val searchQuery: String = "",
    val selectedFilter: MedicineFilter = MedicineFilter.ALL,
    val selectedCategory: String? = null,
    val sortOption: MedicineSort = MedicineSort.NAME_ASC,
    val settings: AppSettings = AppSettings(),
)

class MedicineViewModel(
    private val repository: MedicineRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(MedicineFilter.ALL)
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val sortOption = MutableStateFlow(MedicineSort.NAME_ASC)

    val uiState: StateFlow<MedicineCatalogUiState> = combine(
        repository.medicinesWithStockFlow,
        repository.shelvesFlow,
        repository.settingsFlow,
        searchQuery,
        selectedFilter,
        selectedCategory,
        sortOption,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allMedicines = values[0] as List<MedicineWithStock>
        @Suppress("UNCHECKED_CAST")
        val shelves = values[1] as List<Shelf>
        val settings = values[2] as AppSettings
        val query = values[3] as String
        val filter = values[4] as MedicineFilter
        val category = values[5] as String?
        val sort = values[6] as MedicineSort

        val primaryCats = setOf("tablet", "capsule", "syrup", "injection")
        val counts = MedicineCategory.entries.associate { cat ->
            cat.rawValue to allMedicines.count { item ->
                if (cat == MedicineCategory.OTHER) {
                    item.medicine.category.equals("Other", ignoreCase = true) ||
                        item.medicine.category.trim().lowercase() !in primaryCats
                } else {
                    item.medicine.category.equals(cat.rawValue, ignoreCase = true) ||
                        item.medicine.dosageForm.equals(cat.rawValue, ignoreCase = true)
                }
            }
        }

        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }

        val filtered = allMedicines.filter { item ->
            val searchable = buildString {
                append(item.medicine.name).append(' ')
                append(item.medicine.genericName).append(' ')
                append(item.medicine.company).append(' ')
                append(item.medicine.category).append(' ')
                append(item.medicine.dosageForm).append(' ')
                append(item.medicine.formattedPotency()).append(' ')
                append(item.medicine.packageSize).append(' ')
                append(item.displayRack).append(' ')
                append(item.shelf?.name.orEmpty()).append(' ')
                append(item.medicine.barcode)
            }.lowercase()

            val matchesQuery = tokens.isEmpty() || tokens.all { token -> searchable.contains(token) }

            val matchesCategory = category == null || if (category.equals("Other", ignoreCase = true)) {
                item.medicine.category.equals("Other", ignoreCase = true) ||
                    item.medicine.category.trim().lowercase() !in primaryCats
            } else {
                item.medicine.category.equals(category, ignoreCase = true) ||
                    item.medicine.dosageForm.equals(category, ignoreCase = true)
            }

            val matchesFilter = when (filter) {
                MedicineFilter.ALL -> true
                MedicineFilter.LOW_STOCK -> item.stockHealth == StockHealth.LOW_STOCK
                MedicineFilter.SOLD_OUT -> item.stockHealth == StockHealth.OUT_OF_STOCK
                MedicineFilter.EXPIRING -> item.expiryStatus != ExpiryStatus.VALID
                MedicineFilter.RX_ONLY -> item.medicine.requiresPrescription
            }

            matchesQuery && matchesCategory && matchesFilter
        }

        val sorted = when (sort) {
            MedicineSort.NAME_ASC -> filtered.sortedBy { it.medicine.name.lowercase() }
            MedicineSort.STOCK_LOW_FIRST -> filtered.sortedBy { it.validStock }
            MedicineSort.PRICE_LOW_FIRST -> filtered.sortedBy { it.medicine.currentSellingPrice }
            MedicineSort.NEAREST_EXPIRY -> filtered.sortedBy { it.nearestExpiryMillis ?: Long.MAX_VALUE }
        }

        MedicineCatalogUiState(
            medicines = sorted,
            totalCatalogCount = allMedicines.size,
            shelves = shelves,
            categoryCounts = counts,
            searchQuery = query,
            selectedFilter = filter,
            selectedCategory = category,
            sortOption = sort,
            settings = settings,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MedicineCatalogUiState(),
        )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterChange(filter: MedicineFilter) {
        selectedFilter.value = filter
    }

    fun onCategoryChange(category: String?) {
        selectedCategory.value = category
    }

    fun onSortChange(sort: MedicineSort) {
        sortOption.value = sort
    }

    fun observeMedicineDetail(medicineId: Long): StateFlow<MedicineWithStock?> =
        repository.observeMedicineDetail(medicineId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    fun observePriceHistory(medicineId: Long): StateFlow<List<PriceHistory>> =
        repository.observePriceHistoryForMedicine(medicineId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun saveMedicine(
        medicine: Medicine,
        priceChangeReason: String = "Manual price update",
        initialStockQuantity: Int = 0,
        initialBatchPurchasePrice: Double = 0.0,
        onSaved: (Long) -> Unit = {},
    ) {
        viewModelScope.launch {
            val id = repository.saveMedicine(
                medicine = medicine,
                priceChangeReason = priceChangeReason,
                initialStockQuantity = initialStockQuantity,
                initialBatchPurchasePrice = initialBatchPurchasePrice,
            )
            onSaved(id)
        }
    }

    fun deleteMedicine(medicine: Medicine, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
            onDeleted()
        }
    }

    fun addBatch(batch: MedicineBatch) {
        viewModelScope.launch {
            repository.saveBatch(batch)
        }
    }
}
