package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.PharmacyDatabase
import com.example.data.local.entity.AppSettings
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.PriceHistory
import com.example.data.local.entity.SaleLineItem
import com.example.data.local.entity.SaleTransaction
import com.example.data.local.entity.SaleWithItems
import com.example.data.local.entity.Shelf
import com.example.domain.model.BatchWithMedicine
import com.example.domain.model.CartItem
import com.example.domain.model.CheckoutResult
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.MedicineWithStock
import com.example.domain.model.PriceHistoryEntry
import com.example.domain.model.ShelfWithSummary
import com.example.domain.model.StockHealth
import com.example.util.FefoAllocator
import com.example.util.PharmacyFormatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MedicineRepository(
    private val database: PharmacyDatabase,
) {
    private val medicineDao = database.medicineDao()
    private val shelfDao = database.shelfDao()
    private val batchDao = database.batchDao()
    private val salesDao = database.salesDao()
    private val settingsDao = database.settingsDao()
    private val seedMutex = Mutex()
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settingsFlow: Flow<AppSettings> = settingsDao.observeSettings()
        .map { it ?: AppSettings() }
        .distinctUntilChanged()
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val shelvesFlow: Flow<List<Shelf>> = shelfDao.observeAllShelves()
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val medicinesWithStockFlow: Flow<List<MedicineWithStock>> = combine(
        medicineDao.observeAllMedicines(),
        shelvesFlow,
        batchDao.observeAllBatches(),
        settingsFlow,
    ) { medicines, shelves, batches, settings ->
        val now = System.currentTimeMillis()
        val shelfMap = shelves.associateBy { it.id }
        val batchesByMedicine = batches.groupBy { it.medicineId }

        medicines.map { med ->
            val medBatches = batchesByMedicine[med.id].orEmpty().sortedBy { it.expiryDateMillis }
            val validStock = medBatches.filter { it.expiryDateMillis > now }.sumOf { it.quantity }
            val expiredStock = medBatches.filter { it.expiryDateMillis <= now }.sumOf { it.quantity }
            val activeBatches = medBatches.filter { it.quantity > 0 }
            val nearestExpiry = activeBatches.firstOrNull { it.expiryDateMillis > now }?.expiryDateMillis
                ?: activeBatches.firstOrNull()?.expiryDateMillis

            val expiryStatus = when {
                activeBatches.any { it.expiryDateMillis <= now } -> ExpiryStatus.EXPIRED
                activeBatches.any {
                    PharmacyFormatters.classifyExpiry(it.expiryDateMillis, settings.expiryWarningDays, now) == ExpiryStatus.EXPIRING_SOON
                } -> ExpiryStatus.EXPIRING_SOON
                else -> ExpiryStatus.VALID
            }

            val stockHealth = when {
                validStock <= 0 -> StockHealth.OUT_OF_STOCK
                validStock <= med.minStockThreshold -> StockHealth.LOW_STOCK
                else -> StockHealth.HEALTHY
            }

            MedicineWithStock(
                medicine = med,
                shelf = med.shelfId?.let { shelfMap[it] },
                batches = medBatches,
                validStock = validStock,
                expiredStock = expiredStock,
                nearestExpiryMillis = nearestExpiry,
                expiryStatus = expiryStatus,
                stockHealth = stockHealth,
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val batchesWithMedicineFlow: Flow<List<BatchWithMedicine>> = combine(
        batchDao.observeAllBatches(),
        medicineDao.observeAllMedicines(),
        shelvesFlow,
        settingsFlow,
    ) { batches, medicines, shelves, settings ->
        val now = System.currentTimeMillis()
        val medMap = medicines.associateBy { it.id }
        val shelfMap = shelves.associateBy { it.id }
        batches.mapNotNull { batch ->
            val med = medMap[batch.medicineId] ?: return@mapNotNull null
            val shelfCode = med.rackNumber.ifBlank { med.shelfId?.let { shelfMap[it]?.code } }
            BatchWithMedicine(
                batch = batch,
                medicineName = med.name,
                genericName = med.genericName,
                company = med.company,
                shelfCode = shelfCode,
                unit = med.unit,
                expiryStatus = PharmacyFormatters.classifyExpiry(
                    batch.expiryDateMillis,
                    settings.expiryWarningDays,
                    now,
                ),
                daysUntilExpiry = PharmacyFormatters.daysUntil(batch.expiryDateMillis, now),
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val shelvesWithSummaryFlow: Flow<List<ShelfWithSummary>> = combine(
        shelvesFlow,
        medicinesWithStockFlow,
    ) { shelves, medicines ->
        val grouped = medicines.groupBy { it.medicine.shelfId }
        shelves.map { shelf ->
            val assigned = grouped[shelf.id].orEmpty()
            ShelfWithSummary(
                shelf = shelf,
                medicineCount = assigned.size,
                totalUnits = assigned.sumOf { it.validStock },
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val salesWithItemsFlow: Flow<List<SaleWithItems>> = salesDao.observeAllSalesWithItems()
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val priceHistoryEntriesFlow: Flow<List<PriceHistoryEntry>> = combine(
        medicineDao.observeAllPriceHistory(),
        medicineDao.observeAllMedicines(),
    ) { historyList, medicines ->
        val medNames = medicines.associate { it.id to it.name }
        historyList.map { history ->
            PriceHistoryEntry(
                history = history,
                medicineName = medNames[history.medicineId] ?: "Removed Medicine",
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .shareIn(repoScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    fun observeMedicineDetail(medicineId: Long): Flow<MedicineWithStock?> =
        medicinesWithStockFlow.map { list -> list.firstOrNull { it.medicine.id == medicineId } }

    fun observePriceHistoryForMedicine(medicineId: Long): Flow<List<PriceHistory>> =
        medicineDao.observePriceHistoryForMedicine(medicineId)

    suspend fun ensureSeededOnFirstRun() = seedMutex.withLock {
        val existing = settingsDao.getSettingsOnce()
        if (existing == null) {
            seedSamplePharmacyData()
        }
    }

    suspend fun toggleLanguage() {
        val current = settingsDao.getSettingsOnce() ?: AppSettings()
        val nextLang = if (current.languageCode == "bn") "en" else "bn"
        settingsDao.upsertSettings(current.copy(id = 1, languageCode = nextLang))
    }

    suspend fun setLanguage(languageCode: String) {
        val current = settingsDao.getSettingsOnce() ?: AppSettings()
        settingsDao.upsertSettings(current.copy(id = 1, languageCode = languageCode))
    }

    suspend fun saveMedicine(
        medicine: Medicine,
        priceChangeReason: String = "Manual price update",
        initialStockQuantity: Int = 0,
        initialBatchPurchasePrice: Double = 0.0,
        initialBatchNumber: String = "",
        initialExpiryMillis: Long = PharmacyFormatters.daysFromNowMillis(365),
    ): Long {
        return database.withTransaction {
            val resolvedShelfCode = medicine.shelfId?.let { shelfDao.getShelfById(it)?.code }
            val normalizedRack = medicine.rackNumber.ifBlank { resolvedShelfCode.orEmpty() }
            val prepared = medicine.copy(
                unitsPerBox = medicine.unitsPerBox.coerceAtLeast(1),
                piecesPerUnit = medicine.piecesPerUnit.coerceAtLeast(1),
                purchasePrice = medicine.purchasePrice.coerceAtLeast(0.0),
                currentSellingPrice = medicine.currentSellingPrice.coerceAtLeast(0.0),
                minStockThreshold = medicine.minStockThreshold.coerceAtLeast(0),
                rackNumber = normalizedRack,
                updatedAtMillis = System.currentTimeMillis(),
            )
            if (prepared.id == 0L) {
                val newId = medicineDao.insertMedicine(prepared)
                medicineDao.insertPriceHistory(
                    PriceHistory(
                        medicineId = newId,
                        oldPrice = prepared.currentSellingPrice,
                        newPrice = prepared.currentSellingPrice,
                        reason = "Initial catalog price",
                    )
                )
                val safeInitialQty = initialStockQuantity.coerceAtLeast(0)
                if (safeInitialQty > 0) {
                    batchDao.insertBatch(
                        MedicineBatch(
                            medicineId = newId,
                            batchNumber = initialBatchNumber.ifBlank { "INIT-$newId" },
                            quantity = safeInitialQty,
                            initialQuantity = safeInitialQty,
                            purchasePrice = initialBatchPurchasePrice.coerceAtLeast(0.0),
                            sellingPrice = prepared.currentSellingPrice,
                            expiryDateMillis = initialExpiryMillis,
                            supplierName = prepared.company,
                        )
                    )
                }
                newId
            } else {
                val existing = medicineDao.getMedicineById(prepared.id)
                medicineDao.updateMedicine(prepared)
                if (existing != null && existing.currentSellingPrice != prepared.currentSellingPrice) {
                    medicineDao.insertPriceHistory(
                        PriceHistory(
                            medicineId = prepared.id,
                            oldPrice = existing.currentSellingPrice,
                            newPrice = prepared.currentSellingPrice,
                            reason = priceChangeReason.ifBlank { "Manual price update" },
                        )
                    )
                }
                prepared.id
            }
        }
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        medicineDao.deleteMedicine(medicine)
    }

    suspend fun saveBatch(batch: MedicineBatch): Long {
        return batchDao.insertBatch(batch)
    }

    suspend fun updateBatchQuantity(batchId: Long, newQuantity: Int) {
        val batch = batchDao.getBatchById(batchId) ?: return
        batchDao.updateBatch(batch.copy(quantity = newQuantity.coerceAtLeast(0)))
    }

    suspend fun deleteBatch(batch: MedicineBatch) {
        batchDao.deleteBatch(batch)
    }

    suspend fun saveShelf(shelf: Shelf): Long {
        return shelfDao.insertShelf(shelf)
    }

    suspend fun deleteShelf(shelf: Shelf) {
        shelfDao.deleteShelf(shelf)
    }

    suspend fun updateSettings(settings: AppSettings) {
        settingsDao.upsertSettings(settings.copy(id = 1))
    }

    suspend fun completeSale(
        cartItems: List<CartItem>,
        discountAmount: Double,
        paymentMethod: String,
        customerNote: String,
    ): CheckoutResult {
        if (cartItems.isEmpty()) {
            return CheckoutResult.Failure("Cart is empty")
        }

        return database.withTransaction {
            val now = System.currentTimeMillis()
            val resolvedLineItems = mutableListOf<SaleLineItem>()
            var subtotal = 0.0
            var totalCost = 0.0

            for (item in cartItems) {
                val med = medicineDao.getMedicineById(item.medicineWithStock.medicine.id)
                    ?: return@withTransaction CheckoutResult.Failure("${item.medicineWithStock.medicine.name} is no longer in catalog")
                val freshBatches = batchDao.getAvailableFefoBatches(med.id, now)
                val allocations = FefoAllocator.allocate(
                    batches = freshBatches,
                    requestedQuantity = item.quantity,
                    unitSellingPrice = med.currentSellingPrice,
                    nowMillis = now,
                )
                if (allocations.isEmpty()) {
                    return@withTransaction CheckoutResult.Failure("Insufficient valid non-expired stock for ${med.name}")
                }

                for (alloc in allocations) {
                    val batch = batchDao.getBatchById(alloc.batchId)
                        ?: return@withTransaction CheckoutResult.Failure("Batch ${alloc.batchNumber} missing")
                    if (batch.quantity < alloc.quantity) {
                        return@withTransaction CheckoutResult.Failure("Stock changed for ${med.name}; please retry")
                    }
                    batchDao.updateBatch(batch.copy(quantity = batch.quantity - alloc.quantity))
                    subtotal += alloc.unitPrice * alloc.quantity
                    totalCost += alloc.unitCost * alloc.quantity
                    resolvedLineItems.add(
                        SaleLineItem(
                            transactionId = 0,
                            medicineId = med.id,
                            medicineName = med.name,
                            batchId = alloc.batchId,
                            batchNumber = alloc.batchNumber,
                            quantity = alloc.quantity,
                            unitPrice = alloc.unitPrice,
                            unitCost = alloc.unitCost,
                        )
                    )
                }
            }

            val safeDiscount = discountAmount.coerceIn(0.0, subtotal)
            val total = (subtotal - safeDiscount).coerceAtLeast(0.0)
            val invoiceNumber = "SK-${(now % 1000000).toString().padStart(6, '0')}"

            val transaction = SaleTransaction(
                invoiceNumber = invoiceNumber,
                subtotalAmount = subtotal,
                discountAmount = safeDiscount,
                totalAmount = total,
                estimatedCost = totalCost,
                paymentMethod = paymentMethod,
                customerNote = customerNote.trim(),
                soldAtMillis = now,
            )
            val txId = salesDao.insertTransaction(transaction)
            val itemsWithTx = resolvedLineItems.map { it.copy(transactionId = txId) }
            salesDao.insertLineItems(itemsWithTx)

            CheckoutResult.Success(
                SaleWithItems(
                    transaction = transaction.copy(id = txId),
                    items = itemsWithTx,
                )
            )
        }
    }

    suspend fun clearAllInventoryAndSales() {
        database.withTransaction {
            salesDao.deleteAllLineItems()
            salesDao.deleteAllTransactions()
            medicineDao.deleteAllPriceHistory()
            batchDao.deleteAllBatches()
            medicineDao.deleteAllMedicines()
            shelfDao.deleteAllShelves()
            val current = settingsDao.getSettingsOnce() ?: AppSettings()
            settingsDao.upsertSettings(current.copy(id = 1, sampleDataSeeded = false))
        }
    }

    suspend fun resetAndSeedSampleData() {
        clearAllInventoryAndSales()
        seedSamplePharmacyData()
    }

    private suspend fun seedSamplePharmacyData() {
        val now = System.currentTimeMillis()
        val startOfToday = PharmacyFormatters.startOfTodayMillis(now)
        val todaySampleTime = maxOf(startOfToday + 60_000L, now - 1_800_000L)

        database.withTransaction {
            val existingSettings = settingsDao.getSettingsOnce()
            settingsDao.upsertSettings(
                (existingSettings ?: AppSettings()).copy(
                    id = 1,
                    currencySymbol = existingSettings?.currencySymbol ?: "৳",
                    languageCode = existingSettings?.languageCode ?: "bn",
                    sampleDataSeeded = true,
                )
            )

            val rackR1 = shelfDao.insertShelf(Shelf(code = "R-01", name = "Pain & Fever", zone = "OTC", description = "Analgesics, antipyretics, and gastric tablets"))
            val rackR2 = shelfDao.insertShelf(Shelf(code = "R-02", name = "Antibiotics", zone = "Rx", description = "Prescription tablets & capsules"))
            val rackR3 = shelfDao.insertShelf(Shelf(code = "R-03", name = "Syrups & Pediatric", zone = "OTC", description = "Liquid syrups and oral suspensions"))
            val rackR4 = shelfDao.insertShelf(Shelf(code = "R-04", name = "Cardio & Diabetes", zone = "Rx", description = "Chronic care strips and boxes"))
            val rackR5 = shelfDao.insertShelf(Shelf(code = "R-05", name = "Cold Chain & Injection", zone = "2°C–8°C", description = "Insulins, vials, and sterile injections"))

            val napaId = medicineDao.insertMedicine(
                Medicine(
                    name = "Napa Extend 665mg",
                    genericName = "Paracetamol",
                    company = "Beximco Pharma",
                    category = "Tablet",
                    dosageForm = "Tablet",
                    unit = "Strip",
                    unitsPerBox = 10,
                    piecesPerUnit = 10,
                    strengthValue = "665",
                    strengthUnit = "mg",
                    packageSize = "10 strips × 10",
                    purchasePrice = 150.00,
                    rackNumber = "R-01",
                    shelfId = rackR1,
                    currentSellingPrice = 20.00,
                    minStockThreshold = 20,
                    barcode = "880100100101",
                    requiresPrescription = false,
                )
            )
            val secloId = medicineDao.insertMedicine(
                Medicine(
                    name = "Seclo 20mg",
                    genericName = "Omeprazole",
                    company = "Square Pharma",
                    category = "Capsule",
                    dosageForm = "Capsule",
                    unit = "Box",
                    unitsPerBox = 10,
                    piecesPerUnit = 10,
                    strengthValue = "20",
                    strengthUnit = "mg",
                    packageSize = "10 strips × 10",
                    purchasePrice = 395.00,
                    rackNumber = "R-01",
                    shelfId = rackR1,
                    currentSellingPrice = 480.00,
                    minStockThreshold = 10,
                    barcode = "880100100102",
                    requiresPrescription = false,
                )
            )
            val moxacilId = medicineDao.insertMedicine(
                Medicine(
                    name = "Moxacil 500mg",
                    genericName = "Amoxicillin Trihydrate",
                    company = "Square Pharma",
                    category = "Capsule",
                    dosageForm = "Capsule",
                    unit = "Strip",
                    unitsPerBox = 10,
                    piecesPerUnit = 10,
                    strengthValue = "500",
                    strengthUnit = "mg",
                    packageSize = "10 strips × 10",
                    purchasePrice = 540.00,
                    rackNumber = "R-02",
                    shelfId = rackR2,
                    currentSellingPrice = 72.00,
                    minStockThreshold = 15,
                    barcode = "880100100103",
                    requiresPrescription = true,
                )
            )
            val adrylId = medicineDao.insertMedicine(
                Medicine(
                    name = "Adryl 100ml",
                    genericName = "Diphenhydramine HCl",
                    company = "Incepta Pharma",
                    category = "Syrup",
                    dosageForm = "Syrup",
                    unit = "Bottle",
                    unitsPerBox = 1,
                    piecesPerUnit = 100,
                    concentrationValue = "12.5",
                    concentrationUnit = "mg/5 ml",
                    packageSize = "100 ml",
                    purchasePrice = 33.00,
                    rackNumber = "R-03",
                    shelfId = rackR3,
                    currentSellingPrice = 45.00,
                    minStockThreshold = 12,
                    barcode = "880100100104",
                    requiresPrescription = false,
                )
            )
            val napaSyrupId = medicineDao.insertMedicine(
                Medicine(
                    name = "Napa Syrup 60ml",
                    genericName = "Paracetamol",
                    company = "Beximco Pharma",
                    category = "Syrup",
                    dosageForm = "Syrup",
                    unit = "Bottle",
                    unitsPerBox = 1,
                    piecesPerUnit = 60,
                    concentrationValue = "120",
                    concentrationUnit = "mg/5 ml",
                    packageSize = "60 ml",
                    purchasePrice = 25.00,
                    rackNumber = "R-03",
                    shelfId = rackR3,
                    currentSellingPrice = 35.00,
                    minStockThreshold = 10,
                    barcode = "880100100105",
                    requiresPrescription = false,
                )
            )
            val cometId = medicineDao.insertMedicine(
                Medicine(
                    name = "Comet 500mg",
                    genericName = "Metformin Hydrochloride",
                    company = "Square Pharma",
                    category = "Tablet",
                    dosageForm = "Tablet",
                    unit = "Strip",
                    unitsPerBox = 10,
                    piecesPerUnit = 10,
                    strengthValue = "500",
                    strengthUnit = "mg",
                    packageSize = "10 strips × 10",
                    purchasePrice = 280.00,
                    rackNumber = "R-04",
                    shelfId = rackR4,
                    currentSellingPrice = 40.00,
                    minStockThreshold = 15,
                    barcode = "880100100106",
                    requiresPrescription = true,
                )
            )
            val lantusId = medicineDao.insertMedicine(
                Medicine(
                    name = "Lantus SoloStar",
                    genericName = "Insulin Glargine",
                    company = "Sanofi Bangladesh",
                    category = "Injection",
                    dosageForm = "Injection",
                    unit = "Piece",
                    unitsPerBox = 1,
                    piecesPerUnit = 1,
                    strengthValue = "100",
                    strengthUnit = "IU/ml",
                    packageSize = "3 ml",
                    purchasePrice = 940.00,
                    rackNumber = "R-05",
                    shelfId = rackR5,
                    currentSellingPrice = 1150.00,
                    minStockThreshold = 8,
                    barcode = "880100100107",
                    requiresPrescription = true,
                )
            )
            val ceftriaxoneId = medicineDao.insertMedicine(
                Medicine(
                    name = "Ceftron 1g IV",
                    genericName = "Ceftriaxone Sodium",
                    company = "Square Pharma",
                    category = "Injection",
                    dosageForm = "Injection",
                    unit = "Piece",
                    unitsPerBox = 1,
                    piecesPerUnit = 1,
                    strengthValue = "1",
                    strengthUnit = "g",
                    packageSize = "10 ml",
                    purchasePrice = 140.00,
                    rackNumber = "R-05",
                    shelfId = rackR5,
                    currentSellingPrice = 190.00,
                    minStockThreshold = 10,
                    barcode = "880100100108",
                    requiresPrescription = true,
                )
            )
            val zimaxId = medicineDao.insertMedicine(
                Medicine(
                    name = "Zimax 500mg",
                    genericName = "Azithromycin",
                    company = "Square Pharma",
                    category = "Tablet",
                    dosageForm = "Tablet",
                    unit = "Box",
                    unitsPerBox = 5,
                    piecesPerUnit = 6,
                    strengthValue = "500",
                    strengthUnit = "mg",
                    packageSize = "5 strips × 6",
                    purchasePrice = 285.00,
                    rackNumber = "R-02",
                    shelfId = rackR2,
                    currentSellingPrice = 350.00,
                    minStockThreshold = 5,
                    barcode = "880100100109",
                    requiresPrescription = true,
                )
            )
            val creamId = medicineDao.insertMedicine(
                Medicine(
                    name = "Dermasol Cream",
                    genericName = "Clobetasol Propionate",
                    company = "Incepta Pharma",
                    category = "Other",
                    dosageForm = "Cream",
                    unit = "Tube",
                    unitsPerBox = 1,
                    piecesPerUnit = 1,
                    strengthValue = "0.05",
                    strengthUnit = "%",
                    packageSize = "15 g",
                    purchasePrice = 42.00,
                    rackNumber = "R-01",
                    shelfId = rackR1,
                    currentSellingPrice = 60.00,
                    minStockThreshold = 8,
                    barcode = "880100100110",
                    requiresPrescription = false,
                )
            )

            val bNapa1 = batchDao.insertBatch(MedicineBatch(medicineId = napaId, batchNumber = "NP-2409A", quantity = 14, initialQuantity = 40, purchasePrice = 14.50, sellingPrice = 20.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(28, now), supplierName = "Beximco Depot"))
            batchDao.insertBatch(MedicineBatch(medicineId = napaId, batchNumber = "NP-2502B", quantity = 42, initialQuantity = 50, purchasePrice = 15.00, sellingPrice = 20.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(290, now), supplierName = "Beximco Depot"))

            batchDao.insertBatch(MedicineBatch(medicineId = secloId, batchNumber = "SC-1102", quantity = 16, initialQuantity = 20, purchasePrice = 395.00, sellingPrice = 480.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(240, now), supplierName = "Square Distribution"))
            val bMox1 = batchDao.insertBatch(MedicineBatch(medicineId = moxacilId, batchNumber = "MX-8812", quantity = 9, initialQuantity = 25, purchasePrice = 54.00, sellingPrice = 72.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(44, now), supplierName = "Square Distribution"))

            batchDao.insertBatch(MedicineBatch(medicineId = adrylId, batchNumber = "AD-4031", quantity = 4, initialQuantity = 20, purchasePrice = 32.00, sellingPrice = 45.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(-10, now), supplierName = "Incepta Pharma"))
            batchDao.insertBatch(MedicineBatch(medicineId = adrylId, batchNumber = "AD-4190", quantity = 18, initialQuantity = 24, purchasePrice = 33.00, sellingPrice = 45.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(185, now), supplierName = "Incepta Pharma"))

            batchDao.insertBatch(MedicineBatch(medicineId = napaSyrupId, batchNumber = "NS-3301", quantity = 8, initialQuantity = 20, purchasePrice = 25.00, sellingPrice = 35.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(140, now), supplierName = "Beximco Depot"))
            val bComet = batchDao.insertBatch(MedicineBatch(medicineId = cometId, batchNumber = "CM-7721", quantity = 11, initialQuantity = 30, purchasePrice = 28.00, sellingPrice = 40.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(150, now), supplierName = "Square Distribution"))
            val bLantus = batchDao.insertBatch(MedicineBatch(medicineId = lantusId, batchNumber = "LN-902C", quantity = 6, initialQuantity = 10, purchasePrice = 940.00, sellingPrice = 1150.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(36, now), supplierName = "ColdChain BD"))
            batchDao.insertBatch(MedicineBatch(medicineId = ceftriaxoneId, batchNumber = "CF-5040", quantity = 22, initialQuantity = 30, purchasePrice = 140.00, sellingPrice = 190.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(210, now), supplierName = "Square Distribution"))
            batchDao.insertBatch(MedicineBatch(medicineId = zimaxId, batchNumber = "ZM-5188", quantity = 0, initialQuantity = 15, purchasePrice = 285.00, sellingPrice = 350.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(120, now), supplierName = "Square Distribution"))
            batchDao.insertBatch(MedicineBatch(medicineId = creamId, batchNumber = "CR-2201", quantity = 14, initialQuantity = 20, purchasePrice = 42.00, sellingPrice = 60.00, expiryDateMillis = PharmacyFormatters.daysFromNowMillis(260, now), supplierName = "Incepta Pharma"))

            medicineDao.insertPriceHistory(PriceHistory(medicineId = napaId, oldPrice = 18.00, newPrice = 20.00, reason = "DGDA MRP revision", changedAtMillis = now - 86_400_000L * 9))
            medicineDao.insertPriceHistory(PriceHistory(medicineId = secloId, oldPrice = 460.00, newPrice = 480.00, reason = "Box pack cost update", changedAtMillis = now - 86_400_000L * 4))
            medicineDao.insertPriceHistory(PriceHistory(medicineId = lantusId, oldPrice = 1100.00, newPrice = 1150.00, reason = "Cold chain logistics adjustment", changedAtMillis = now - 86_400_000L * 2))

            val tx1Id = salesDao.insertTransaction(
                SaleTransaction(
                    invoiceNumber = "SK-104211",
                    subtotalAmount = 112.00,
                    discountAmount = 0.0,
                    totalAmount = 112.00,
                    estimatedCost = 83.00,
                    paymentMethod = "Cash",
                    customerNote = "Walk-in Rx",
                    soldAtMillis = todaySampleTime,
                )
            )
            salesDao.insertLineItems(
                listOf(
                    SaleLineItem(transactionId = tx1Id, medicineId = napaId, medicineName = "Napa Extend 665mg", batchId = bNapa1, batchNumber = "NP-2409A", quantity = 2, unitPrice = 20.00, unitCost = 14.50),
                    SaleLineItem(transactionId = tx1Id, medicineId = moxacilId, medicineName = "Moxacil 500mg", batchId = bMox1, batchNumber = "MX-8812", quantity = 1, unitPrice = 72.00, unitCost = 54.00),
                )
            )

            val tx2Id = salesDao.insertTransaction(
                SaleTransaction(
                    invoiceNumber = "SK-104198",
                    subtotalAmount = 1230.00,
                    discountAmount = 30.00,
                    totalAmount = 1200.00,
                    estimatedCost = 996.00,
                    paymentMethod = "bKash / Nagad",
                    customerNote = "Monthly insulin refill",
                    soldAtMillis = now - 86_400_000L * 1,
                )
            )
            salesDao.insertLineItems(
                listOf(
                    SaleLineItem(transactionId = tx2Id, medicineId = lantusId, medicineName = "Lantus SoloStar", batchId = bLantus, batchNumber = "LN-902C", quantity = 1, unitPrice = 1150.00, unitCost = 940.00),
                    SaleLineItem(transactionId = tx2Id, medicineId = cometId, medicineName = "Comet 500mg", batchId = bComet, batchNumber = "CM-7721", quantity = 2, unitPrice = 40.00, unitCost = 28.00),
                )
            )
        }
    }
}
