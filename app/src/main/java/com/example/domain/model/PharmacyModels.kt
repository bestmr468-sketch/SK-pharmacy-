package com.example.domain.model

import androidx.compose.runtime.Immutable
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.PriceHistory
import com.example.data.local.entity.SaleWithItems
import com.example.data.local.entity.Shelf

enum class StockHealth {
    HEALTHY,
    LOW_STOCK,
    OUT_OF_STOCK,
}

enum class ExpiryStatus {
    VALID,
    EXPIRING_SOON,
    EXPIRED,
}

enum class MedicineCategory(val rawValue: String) {
    TABLET("Tablet"),
    CAPSULE("Capsule"),
    SYRUP("Syrup"),
    INJECTION("Injection"),
    OTHER("Other"),
}

enum class StockUnitType(val rawValue: String) {
    BOX("Box"),
    STRIP("Strip"),
    PIECE("Piece"),
    BOTTLE("Bottle"),
    VIAL("Vial"),
    TUBE("Tube"),
    INHALER("Inhaler"),
    PACK("Pack"),
}

@Immutable
data class BatchWithMedicine(
    val batch: MedicineBatch,
    val medicineName: String,
    val genericName: String,
    val company: String,
    val shelfCode: String?,
    val unit: String,
    val expiryStatus: ExpiryStatus,
    val daysUntilExpiry: Long,
)

@Immutable
data class MedicineWithStock(
    val medicine: Medicine,
    val shelf: Shelf?,
    val batches: List<MedicineBatch>,
    val validStock: Int,
    val expiredStock: Int,
    val nearestExpiryMillis: Long?,
    val expiryStatus: ExpiryStatus,
    val stockHealth: StockHealth,
) {
    val displayRack: String
        get() = medicine.rackNumber.ifBlank { shelf?.code ?: "" }
}

@Immutable
data class ShelfWithSummary(
    val shelf: Shelf,
    val medicineCount: Int,
    val totalUnits: Int,
)

@Immutable
data class FefoAllocation(
    val batchId: Long,
    val batchNumber: String,
    val quantity: Int,
    val expiryDateMillis: Long,
    val unitCost: Double,
    val unitPrice: Double,
)

@Immutable
data class CartItem(
    val medicineWithStock: MedicineWithStock,
    val quantity: Int,
    val allocations: List<FefoAllocation>,
) {
    val lineTotal: Double
        get() = medicineWithStock.medicine.currentSellingPrice * quantity
}

sealed class CheckoutResult {
    data class Success(val sale: SaleWithItems) : CheckoutResult()
    data class Failure(val message: String) : CheckoutResult()
}

@Immutable
data class DashboardSummary(
    val todayRevenue: Double = 0.0,
    val todayProfit: Double = 0.0,
    val todaySalesCount: Int = 0,
    val totalInventoryValue: Double = 0.0,
    val totalMedicines: Int = 0,
    val totalValidUnits: Int = 0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val expiredBatchCount: Int = 0,
    val urgentExpiryBatches: List<BatchWithMedicine> = emptyList(),
    val lowStockMedicines: List<MedicineWithStock> = emptyList(),
    val recentSales: List<SaleWithItems> = emptyList(),
)

enum class ReportPeriod(val label: String) {
    TODAY("Today"),
    SEVEN_DAYS("7 Days"),
    THIRTY_DAYS("30 Days"),
    ALL_TIME("All Time"),
}

@Immutable
data class TopSellingMedicine(
    val medicineId: Long,
    val medicineName: String,
    val unitsSold: Int,
    val revenue: Double,
    val estimatedProfit: Double,
)

@Immutable
data class DailySalesPoint(
    val label: String,
    val revenue: Double,
    val profit: Double,
)

@Immutable
data class PriceHistoryEntry(
    val history: PriceHistory,
    val medicineName: String,
)

@Immutable
data class ReportsSummary(
    val period: ReportPeriod = ReportPeriod.SEVEN_DAYS,
    val totalRevenue: Double = 0.0,
    val totalCost: Double = 0.0,
    val grossProfit: Double = 0.0,
    val marginPercent: Double = 0.0,
    val transactionCount: Int = 0,
    val unitsDispensed: Int = 0,
    val expiringAtRiskValue: Double = 0.0,
    val dailyTrend: List<DailySalesPoint> = emptyList(),
    val topMedicines: List<TopSellingMedicine> = emptyList(),
    val recentPriceChanges: List<PriceHistoryEntry> = emptyList(),
)
