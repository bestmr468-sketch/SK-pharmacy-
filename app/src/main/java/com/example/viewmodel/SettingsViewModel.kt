package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AppSettings
import com.example.data.repository.MedicineRepository
import com.example.util.CsvExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: MedicineRepository,
) : ViewModel() {

    val settingsState: StateFlow<AppSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings(),
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    fun updateSettings(updated: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(updated)
            _statusMessage.value = if (updated.languageCode == "bn") "সেটিংস সংরক্ষিত হয়েছে" else "Settings saved"
        }
    }

    fun setLanguage(languageCode: String) {
        viewModelScope.launch {
            repository.setLanguage(languageCode)
        }
    }

    fun setOwnerPin(enabled: Boolean, pin: String) {
        viewModelScope.launch {
            val current = repository.settingsFlow.first()
            repository.updateSettings(
                current.copy(
                    ownerPinEnabled = enabled,
                    ownerPin = pin.filter { it.isDigit() }.ifBlank { "1234" },
                )
            )
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllInventoryAndSales()
            _statusMessage.value = "All inventory and sales cleared"
        }
    }

    fun restoreSampleData() {
        viewModelScope.launch {
            repository.resetAndSeedSampleData()
            _statusMessage.value = "Sample pharmacy catalog restored"
        }
    }

    suspend fun buildCsvExportContent(): String {
        val settings = repository.settingsFlow.first()
        val medicines = repository.medicinesWithStockFlow.first()
        val sales = repository.salesWithItemsFlow.first()
        return CsvExporter.buildInventoryAndSalesCsv(
            medicines = medicines,
            sales = sales,
            currencySymbol = settings.currencySymbol,
        )
    }

    fun notifyExportSuccess() {
        _statusMessage.value = "CSV report exported successfully"
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
