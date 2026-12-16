package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AppSettings
import com.example.data.local.entity.SaleWithItems
import com.example.data.repository.MedicineRepository
import com.example.domain.model.CartItem
import com.example.domain.model.CheckoutResult
import com.example.domain.model.MedicineWithStock
import com.example.util.FefoAllocator
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class SalesUiState(
    val medicines: List<MedicineWithStock> = emptyList(),
    val recentSales: List<SaleWithItems> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val cartQtyById: Map<Long, Int> = emptyMap(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val discountInput: String = "",
    val paymentMethod: String = "Cash",
    val customerNote: String = "",
    val settings: AppSettings = AppSettings(),
    val isCheckingOut: Boolean = false,
    val lastCompletedSale: SaleWithItems? = null,
    val errorMessage: String? = null,
) {
    val subtotal: Double
        get() = cartItems.sumOf { it.lineTotal }

    val parsedDiscount: Double
        get() = (discountInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, subtotal)

    val grandTotal: Double
        get() = (subtotal - parsedDiscount).coerceAtLeast(0.0)

    val totalCartUnits: Int
        get() = cartItems.sumOf { it.quantity }
}

class SalesViewModel(
    private val repository: MedicineRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val cartQuantities = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val discountInput = MutableStateFlow("")
    private val paymentMethod = MutableStateFlow("Cash")
    private val customerNote = MutableStateFlow("")
    private val isCheckingOut = MutableStateFlow(false)
    private val lastCompletedSale = MutableStateFlow<SaleWithItems?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SalesUiState> = combine(
        repository.medicinesWithStockFlow,
        repository.salesWithItemsFlow,
        repository.settingsFlow,
        searchQuery,
        selectedCategory,
        cartQuantities,
        discountInput,
        paymentMethod,
        customerNote,
        isCheckingOut,
        lastCompletedSale,
        errorMessage,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allMedicines = values[0] as List<MedicineWithStock>
        @Suppress("UNCHECKED_CAST")
        val sales = values[1] as List<SaleWithItems>
        val settings = values[2] as AppSettings
        val query = values[3] as String
        val category = values[4] as String?
        @Suppress("UNCHECKED_CAST")
        val quantities = values[5] as Map<Long, Int>
        val discount = values[6] as String
        val payment = values[7] as String
        val note = values[8] as String
        val checkingOut = values[9] as Boolean
        val receipt = values[10] as SaleWithItems?
        val error = values[11] as String?

        val now = System.currentTimeMillis()
        val primaryCats = setOf("tablet", "capsule", "syrup", "injection")
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        val filteredMeds = allMedicines.filter { item ->
            val searchable = "${item.medicine.name} ${item.medicine.genericName} ${item.medicine.company} ${item.medicine.dosageForm} ${item.medicine.formattedPotency()} ${item.medicine.packageSize} ${item.displayRack} ${item.medicine.barcode}".lowercase()
            val matchesQuery = tokens.isEmpty() || tokens.all { searchable.contains(it) }
            val matchesCat = category == null || if (category.equals("Other", ignoreCase = true)) {
                item.medicine.category.equals("Other", ignoreCase = true) ||
                    item.medicine.category.trim().lowercase() !in primaryCats
            } else {
                item.medicine.category.equals(category, ignoreCase = true)
            }
            matchesQuery && matchesCat
        }

        val medById = allMedicines.associateBy { it.medicine.id }
        val resolvedCart = quantities.mapNotNull { (medId, qty) ->
            val medWithStock = medById[medId] ?: return@mapNotNull null
            if (qty <= 0 || medWithStock.validStock <= 0) return@mapNotNull null
            val safeQty = minOf(qty, medWithStock.validStock)
            val allocations = FefoAllocator.allocate(
                batches = medWithStock.batches,
                requestedQuantity = safeQty,
                unitSellingPrice = medWithStock.medicine.currentSellingPrice,
                nowMillis = now,
            )
            if (allocations.isEmpty()) return@mapNotNull null
            CartItem(
                medicineWithStock = medWithStock,
                quantity = safeQty,
                allocations = allocations,
            )
        }

        SalesUiState(
            medicines = filteredMeds,
            recentSales = sales.take(20),
            cartItems = resolvedCart,
            cartQtyById = resolvedCart.associate { it.medicineWithStock.medicine.id to it.quantity },
            searchQuery = query,
            selectedCategory = category,
            discountInput = discount,
            paymentMethod = payment,
            customerNote = note,
            settings = settings,
            isCheckingOut = checkingOut,
            lastCompletedSale = receipt,
            errorMessage = error,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SalesUiState(),
        )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onCategoryChange(category: String?) {
        selectedCategory.value = category
    }

    fun addToCart(medicine: MedicineWithStock) {
        if (medicine.validStock <= 0) {
            errorMessage.value = "${medicine.medicine.name} is SOLD OUT."
            return
        }
        cartQuantities.update { current ->
            val existing = current[medicine.medicine.id] ?: 0
            if (existing >= medicine.validStock) {
                errorMessage.value = "Max valid stock reached (${medicine.validStock})."
                current
            } else {
                current + (medicine.medicine.id to (existing + 1))
            }
        }
    }

    fun decrementFromCart(medicineId: Long) {
        cartQuantities.update { current ->
            val existing = current[medicineId] ?: 0
            if (existing <= 1) {
                current - medicineId
            } else {
                current + (medicineId to (existing - 1))
            }
        }
    }

    fun removeFromCart(medicineId: Long) {
        cartQuantities.update { it - medicineId }
    }

    fun clearCart() {
        cartQuantities.value = emptyMap()
        discountInput.value = ""
        customerNote.value = ""
    }

    fun onDiscountChange(value: String) {
        discountInput.value = value.filter { it.isDigit() || it == '.' }
    }

    fun onPaymentMethodChange(method: String) {
        paymentMethod.value = method
    }

    fun onCustomerNoteChange(note: String) {
        customerNote.value = note
    }

    fun dismissError() {
        errorMessage.value = null
    }

    fun dismissReceipt() {
        lastCompletedSale.value = null
    }

    fun completeCheckout() {
        val snapshot = uiState.value
        if (snapshot.cartItems.isEmpty() || snapshot.isCheckingOut) return
        viewModelScope.launch {
            isCheckingOut.value = true
            when (val result = repository.completeSale(
                cartItems = snapshot.cartItems,
                discountAmount = snapshot.parsedDiscount,
                paymentMethod = snapshot.paymentMethod,
                customerNote = snapshot.customerNote,
            )) {
                is CheckoutResult.Success -> {
                    clearCart()
                    lastCompletedSale.value = result.sale
                }
                is CheckoutResult.Failure -> {
                    errorMessage.value = result.message
                }
            }
            isCheckingOut.value = false
        }
    }
}
