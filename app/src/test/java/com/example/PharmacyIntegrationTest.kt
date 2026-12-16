package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PharmacyDatabase
import com.example.data.local.entity.AppSettings
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.Shelf
import com.example.data.repository.MedicineRepository
import com.example.domain.model.CartItem
import com.example.domain.model.CheckoutResult
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.StockHealth
import com.example.navigation.PharmacyAppShell
import com.example.ui.theme.SKPharmacyTheme
import com.example.util.BengaliStrings
import com.example.util.CsvExporter
import com.example.util.EnglishStrings
import com.example.util.FefoAllocator
import com.example.util.PharmacyFormatters
import com.example.viewmodel.PharmacyViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PharmacyIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: PharmacyDatabase
    private lateinit var repository: MedicineRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, PharmacyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MedicineRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun defaults_useBengaliLanguageAndBdtCurrency() {
        runBlocking {
            repository.ensureSeededOnFirstRun()
            val settings = repository.settingsFlow.first()
            assertEquals("bn", settings.languageCode)
            assertEquals("৳", settings.currencySymbol)
            assertEquals("৳150.00", PharmacyFormatters.formatCurrency(150.0, settings.currencySymbol))
        }
    }

    @Test
    fun packCalculations_handleBoxStripPieceAndSyrupBottles() {
        // Box -> strips & pieces
        assertEquals(
            "20 strips · 200 pieces",
            PharmacyFormatters.formatPackBreakdown(2, "Box", unitsPerBox = 10, piecesPerUnit = 10, EnglishStrings),
        )
        // Strip -> boxes & pieces
        assertEquals(
            "2 boxes · 250 pieces",
            PharmacyFormatters.formatPackBreakdown(25, "Strip", unitsPerBox = 10, piecesPerUnit = 10, EnglishStrings),
        )
        // Syrup bottle -> total ml
        assertEquals(
            "500 ml (100ml/Bottle)",
            PharmacyFormatters.formatPackBreakdown(5, "Bottle", unitsPerBox = 1, piecesPerUnit = 100, EnglishStrings),
        )
        // Bengali units
        assertEquals(
            "20 স্ট্রিপ · 200 পিস",
            PharmacyFormatters.formatPackBreakdown(2, "Box", unitsPerBox = 10, piecesPerUnit = 10, BengaliStrings),
        )
        // Piece breakdown (auto-calculated from boxes & strips)
        assertEquals(
            "3 boxes · 30 strips · 300 pieces",
            PharmacyFormatters.formatPackBreakdown(300, "Piece", unitsPerBox = 10, piecesPerUnit = 10, EnglishStrings),
        )
        // Vial / Tube / Inhaler formatting & non-negative guard
        assertEquals("5 vials", PharmacyFormatters.formatStockUnit(5, "Vial", EnglishStrings))
        assertEquals("0 vials", PharmacyFormatters.formatStockUnit(-4, "Vial", EnglishStrings))
        assertEquals("10 × 5 ml", PharmacyFormatters.formatPackBreakdown(10, "Vial", 1, 1, EnglishStrings, "5 ml"))
        assertEquals(300, PharmacyFormatters.calculateTotalPieces(totalBoxes = 3, stripsPerBox = 10, piecesPerStrip = 10))
        assertEquals(0, PharmacyFormatters.calculateTotalPieces(totalBoxes = -2, stripsPerBox = 10, piecesPerStrip = 10))
    }

    @Test
    fun roomMigration3To4_preservesExistingMedicinesStockAndSales() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_3_to_4.db"
        context.deleteDatabase(dbName)
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // Create a real v3 SQLite database with pre-existing shelf, medicine, batch, and sales data
        val legacyDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `shelves` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `code` TEXT NOT NULL, `name` TEXT NOT NULL, `zone` TEXT NOT NULL, `description` TEXT NOT NULL)"
            )
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `medicines` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `genericName` TEXT NOT NULL, `company` TEXT NOT NULL, `category` TEXT NOT NULL, `dosageForm` TEXT NOT NULL, `unit` TEXT NOT NULL, `unitsPerBox` INTEGER NOT NULL, `piecesPerUnit` INTEGER NOT NULL, `rackNumber` TEXT NOT NULL, `shelfId` INTEGER, `currentSellingPrice` REAL NOT NULL, `minStockThreshold` INTEGER NOT NULL, `barcode` TEXT NOT NULL, `requiresPrescription` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, FOREIGN KEY(`shelfId`) REFERENCES `shelves`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )"
            )
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_medicines_shelfId` ON `medicines` (`shelfId`)")
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_medicines_name` ON `medicines` (`name`)")
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `medicine_batches` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicineId` INTEGER NOT NULL, `batchNumber` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `initialQuantity` INTEGER NOT NULL, `purchasePrice` REAL NOT NULL, `sellingPrice` REAL NOT NULL, `expiryDateMillis` INTEGER NOT NULL, `receivedAtMillis` INTEGER NOT NULL, `supplierName` TEXT NOT NULL, FOREIGN KEY(`medicineId`) REFERENCES `medicines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_medicine_batches_medicineId` ON `medicine_batches` (`medicineId`)")
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_medicine_batches_expiryDateMillis` ON `medicine_batches` (`expiryDateMillis`)")
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `price_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicineId` INTEGER NOT NULL, `oldPrice` REAL NOT NULL, `newPrice` REAL NOT NULL, `reason` TEXT NOT NULL, `changedAtMillis` INTEGER NOT NULL, FOREIGN KEY(`medicineId`) REFERENCES `medicines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_price_history_medicineId` ON `price_history` (`medicineId`)")
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_price_history_changedAtMillis` ON `price_history` (`changedAtMillis`)")
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `sale_transactions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `invoiceNumber` TEXT NOT NULL, `subtotalAmount` REAL NOT NULL, `discountAmount` REAL NOT NULL, `totalAmount` REAL NOT NULL, `estimatedCost` REAL NOT NULL, `paymentMethod` TEXT NOT NULL, `customerNote` TEXT NOT NULL, `soldAtMillis` INTEGER NOT NULL)"
            )
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `sale_line_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `transactionId` INTEGER NOT NULL, `medicineId` INTEGER NOT NULL, `medicineName` TEXT NOT NULL, `batchId` INTEGER NOT NULL, `batchNumber` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `unitPrice` REAL NOT NULL, `unitCost` REAL NOT NULL, FOREIGN KEY(`transactionId`) REFERENCES `sale_transactions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_sale_line_items_transactionId` ON `sale_line_items` (`transactionId`)")
            legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_sale_line_items_medicineId` ON `sale_line_items` (`medicineId`)")
            legacyDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `app_settings` (`id` INTEGER NOT NULL, `storeName` TEXT NOT NULL, `currencySymbol` TEXT NOT NULL, `languageCode` TEXT NOT NULL, `expiryWarningDays` INTEGER NOT NULL, `defaultLowStockThreshold` INTEGER NOT NULL, `darkThemeMode` TEXT NOT NULL, `ownerPinEnabled` INTEGER NOT NULL, `ownerPin` TEXT NOT NULL, `sampleDataSeeded` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )

            legacyDb.execSQL("INSERT INTO shelves (id, code, name, zone, description) VALUES (1, 'R-01', 'Legacy Rack', 'OTC', 'v3 rack')")
            legacyDb.execSQL(
                "INSERT INTO medicines (id, name, genericName, company, category, dosageForm, unit, unitsPerBox, piecesPerUnit, rackNumber, shelfId, currentSellingPrice, minStockThreshold, barcode, requiresPrescription, updatedAtMillis) VALUES (10, 'Napa 500mg', 'Paracetamol', 'Beximco', 'Tablet', 'Tablet', 'Strip', 10, 10, 'R-01', 1, 12.0, 10, '880999', 0, 1700000000000)"
            )
            legacyDb.execSQL(
                "INSERT INTO medicine_batches (id, medicineId, batchNumber, quantity, initialQuantity, purchasePrice, sellingPrice, expiryDateMillis, receivedAtMillis, supplierName) VALUES (20, 10, 'LEG-01', 25, 30, 9.0, 12.0, 2900000000000, 1700000000000, 'Beximco')"
            )
            legacyDb.execSQL(
                "INSERT INTO sale_transactions (id, invoiceNumber, subtotalAmount, discountAmount, totalAmount, estimatedCost, paymentMethod, customerNote, soldAtMillis) VALUES (30, 'SK-LEGACY', 60.0, 0.0, 60.0, 45.0, 'Cash', 'Old bill', 1700000000000)"
            )
            legacyDb.execSQL(
                "INSERT INTO sale_line_items (id, transactionId, medicineId, medicineName, batchId, batchNumber, quantity, unitPrice, unitCost) VALUES (40, 30, 10, 'Napa 500mg', 20, 'LEG-01', 5, 12.0, 9.0)"
            )
            legacyDb.execSQL(
                "INSERT INTO app_settings (id, storeName, currencySymbol, languageCode, expiryWarningDays, defaultLowStockThreshold, darkThemeMode, ownerPinEnabled, ownerPin, sampleDataSeeded) VALUES (1, 'SK Pharmacy', '৳', 'bn', 60, 15, 'SYSTEM', 0, '1234', 1)"
            )
            legacyDb.version = 3
        } finally {
            legacyDb.close()
        }

        val migratedDb = Room.databaseBuilder(context, PharmacyDatabase::class.java, dbName)
            .addMigrations(PharmacyDatabase.MIGRATION_3_4, PharmacyDatabase.MIGRATION_4_5)
            .allowMainThreadQueries()
            .build()
        try {
            val migratedRepo = MedicineRepository(migratedDb)
            runBlocking {
                val meds = migratedRepo.medicinesWithStockFlow.first()
                assertEquals(1, meds.size)
                val legacyMed = meds.first()
                assertEquals("Napa 500mg", legacyMed.medicine.name)
                assertEquals(25, legacyMed.validStock)
                assertEquals("", legacyMed.medicine.strengthValue)
                assertEquals("", legacyMed.medicine.concentrationValue)
                assertEquals("", legacyMed.medicine.packageSize)
                assertEquals(0.0, legacyMed.medicine.purchasePrice, 0.001)

                val sales = migratedRepo.salesWithItemsFlow.first()
                assertEquals(1, sales.size)
                assertEquals("SK-LEGACY", sales.first().transaction.invoiceNumber)

                // Updating migrated record persists new fields while preserving stock & sales
                migratedRepo.saveMedicine(
                    legacyMed.medicine.copy(
                        strengthValue = "500",
                        strengthUnit = "mg",
                        packageSize = "10 × 10",
                        purchasePrice = 90.0,
                    )
                )
                val updated = migratedRepo.medicinesWithStockFlow.first { list ->
                    list.firstOrNull()?.medicine?.strengthValue == "500"
                }.first()
                assertEquals("500 mg", updated.medicine.formattedStrength())
                assertEquals(25, updated.validStock)
            }
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun roomMigration4To5_movesSyrupConcentrationSeparatelyFromBottleVolume() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_4_to_5.db"
        context.deleteDatabase(dbName)
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        val v4Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `shelves` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `code` TEXT NOT NULL, `name` TEXT NOT NULL, `zone` TEXT NOT NULL, `description` TEXT NOT NULL)"
            )
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `medicines` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `genericName` TEXT NOT NULL, `company` TEXT NOT NULL, `category` TEXT NOT NULL, `dosageForm` TEXT NOT NULL, `unit` TEXT NOT NULL, `unitsPerBox` INTEGER NOT NULL, `piecesPerUnit` INTEGER NOT NULL, `strengthValue` TEXT NOT NULL, `strengthUnit` TEXT NOT NULL, `packageSize` TEXT NOT NULL, `purchasePrice` REAL NOT NULL, `rackNumber` TEXT NOT NULL, `shelfId` INTEGER, `currentSellingPrice` REAL NOT NULL, `minStockThreshold` INTEGER NOT NULL, `barcode` TEXT NOT NULL, `requiresPrescription` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, FOREIGN KEY(`shelfId`) REFERENCES `shelves`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )"
            )
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_medicines_shelfId` ON `medicines` (`shelfId`)")
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_medicines_name` ON `medicines` (`name`)")
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `medicine_batches` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicineId` INTEGER NOT NULL, `batchNumber` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `initialQuantity` INTEGER NOT NULL, `purchasePrice` REAL NOT NULL, `sellingPrice` REAL NOT NULL, `expiryDateMillis` INTEGER NOT NULL, `receivedAtMillis` INTEGER NOT NULL, `supplierName` TEXT NOT NULL, FOREIGN KEY(`medicineId`) REFERENCES `medicines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_medicine_batches_medicineId` ON `medicine_batches` (`medicineId`)")
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_medicine_batches_expiryDateMillis` ON `medicine_batches` (`expiryDateMillis`)")
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `price_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicineId` INTEGER NOT NULL, `oldPrice` REAL NOT NULL, `newPrice` REAL NOT NULL, `reason` TEXT NOT NULL, `changedAtMillis` INTEGER NOT NULL, FOREIGN KEY(`medicineId`) REFERENCES `medicines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_price_history_medicineId` ON `price_history` (`medicineId`)")
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_price_history_changedAtMillis` ON `price_history` (`changedAtMillis`)")
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `sale_transactions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `invoiceNumber` TEXT NOT NULL, `subtotalAmount` REAL NOT NULL, `discountAmount` REAL NOT NULL, `totalAmount` REAL NOT NULL, `estimatedCost` REAL NOT NULL, `paymentMethod` TEXT NOT NULL, `customerNote` TEXT NOT NULL, `soldAtMillis` INTEGER NOT NULL)"
            )
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `sale_line_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `transactionId` INTEGER NOT NULL, `medicineId` INTEGER NOT NULL, `medicineName` TEXT NOT NULL, `batchId` INTEGER NOT NULL, `batchNumber` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `unitPrice` REAL NOT NULL, `unitCost` REAL NOT NULL, FOREIGN KEY(`transactionId`) REFERENCES `sale_transactions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_sale_line_items_transactionId` ON `sale_line_items` (`transactionId`)")
            v4Db.execSQL("CREATE INDEX IF NOT EXISTS `index_sale_line_items_medicineId` ON `sale_line_items` (`medicineId`)")
            v4Db.execSQL(
                "CREATE TABLE IF NOT EXISTS `app_settings` (`id` INTEGER NOT NULL, `storeName` TEXT NOT NULL, `currencySymbol` TEXT NOT NULL, `languageCode` TEXT NOT NULL, `expiryWarningDays` INTEGER NOT NULL, `defaultLowStockThreshold` INTEGER NOT NULL, `darkThemeMode` TEXT NOT NULL, `ownerPinEnabled` INTEGER NOT NULL, `ownerPin` TEXT NOT NULL, `sampleDataSeeded` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )

            v4Db.execSQL(
                "INSERT INTO medicines (id, name, genericName, company, category, dosageForm, unit, unitsPerBox, piecesPerUnit, strengthValue, strengthUnit, packageSize, purchasePrice, rackNumber, shelfId, currentSellingPrice, minStockThreshold, barcode, requiresPrescription, updatedAtMillis) VALUES (1, 'Napa Syrup 60ml', 'Paracetamol', 'Beximco', 'Syrup', 'Syrup', 'Bottle', 1, 60, '120', 'mg/5 ml', '60 ml', 26.0, 'R-01', NULL, 35.0, 10, '', 0, 1700000000000)"
            )
            v4Db.execSQL(
                "INSERT INTO medicine_batches (id, medicineId, batchNumber, quantity, initialQuantity, purchasePrice, sellingPrice, expiryDateMillis, receivedAtMillis, supplierName) VALUES (1, 1, 'SYR-01', 15, 20, 26.0, 35.0, 2900000000000, 1700000000000, 'Beximco')"
            )
            v4Db.execSQL(
                "INSERT INTO app_settings (id, storeName, currencySymbol, languageCode, expiryWarningDays, defaultLowStockThreshold, darkThemeMode, ownerPinEnabled, ownerPin, sampleDataSeeded) VALUES (1, 'SK Pharmacy', '৳', 'bn', 60, 15, 'SYSTEM', 0, '1234', 1)"
            )
            v4Db.version = 4
        } finally {
            v4Db.close()
        }

        val migratedDb = Room.databaseBuilder(context, PharmacyDatabase::class.java, dbName)
            .addMigrations(PharmacyDatabase.MIGRATION_3_4, PharmacyDatabase.MIGRATION_4_5)
            .allowMainThreadQueries()
            .build()
        try {
            val migratedRepo = MedicineRepository(migratedDb)
            runBlocking {
                val meds = migratedRepo.medicinesWithStockFlow.first()
                assertEquals(1, meds.size)
                val syrup = meds.first()
                assertEquals("120", syrup.medicine.concentrationValue)
                assertEquals("mg/5 ml", syrup.medicine.concentrationUnit)
                assertEquals("120 mg/5 ml", syrup.medicine.formattedConcentration())
                assertEquals("60 ml", syrup.medicine.packageSize)
                assertEquals("", syrup.medicine.strengthValue)
                assertEquals(15, syrup.validStock)
            }
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun crudMedicinePriceHistoryAndShelfSync_workEndToEnd() {
        runBlocking {
        val shelfId = repository.saveShelf(
            Shelf(code = "R-09", name = "Antibiotics Rack", zone = "Rx", description = "Top tier")
        )
        val newId = repository.saveMedicine(
            Medicine(
                name = "Azithrocin 500",
                genericName = "Azithromycin",
                company = "Beximco",
                category = "Tablet",
                dosageForm = "Tablet",
                unit = "Box",
                unitsPerBox = 1,
                piecesPerUnit = 6,
                rackNumber = "",
                shelfId = shelfId,
                currentSellingPrice = 210.0,
                minStockThreshold = 5,
            ),
            priceChangeReason = "Initial MRP",
        )
        assertTrue(newId > 0L)

        var list = repository.medicinesWithStockFlow.first()
        val created = list.first { it.medicine.id == newId }
        assertEquals("R-09", created.displayRack)
        assertEquals(StockHealth.OUT_OF_STOCK, created.stockHealth)

        // Update price and check PriceHistory audit log
        repository.saveMedicine(
            created.medicine.copy(currentSellingPrice = 225.0),
            priceChangeReason = "Supplier revision",
        )
        val history = repository.observePriceHistoryForMedicine(newId).first()
        assertTrue(history.any { it.oldPrice == 210.0 && it.newPrice == 225.0 && it.reason == "Supplier revision" })

        // Verify shelf summary counts
        val shelfSummary = repository.shelvesWithSummaryFlow.first().first { it.shelf.id == shelfId }
        assertEquals(1, shelfSummary.medicineCount)

        // Delete medicine
        repository.deleteMedicine(created.medicine)
        list = repository.medicinesWithStockFlow.first { meds -> meds.none { it.medicine.id == newId } }
        assertNull(list.firstOrNull { it.medicine.id == newId })
        }
    }

    @Test
    fun seededCatalog_containsAllCategoriesUnitsSoldOutLowStockAndExpiryAlerts() {
        runBlocking {
        repository.ensureSeededOnFirstRun()
        val medicines = repository.medicinesWithStockFlow.first()
        val batches = repository.batchesWithMedicineFlow.first()

        val categories = medicines.map { it.medicine.category }.toSet()
        assertTrue(categories.containsAll(listOf("Tablet", "Capsule", "Syrup", "Injection", "Other")))

        val units = medicines.map { it.medicine.unit }.toSet()
        assertTrue(units.containsAll(listOf("Box", "Strip", "Piece", "Bottle", "Tube")))

        assertTrue(medicines.any { it.stockHealth == StockHealth.OUT_OF_STOCK })
        assertTrue(medicines.any { it.stockHealth == StockHealth.LOW_STOCK })
        assertTrue(batches.any { it.expiryStatus == ExpiryStatus.EXPIRING_SOON || it.expiryStatus == ExpiryStatus.EXPIRED })
        assertTrue(medicines.all { it.medicine.company.isNotBlank() && it.displayRack.isNotBlank() })

        // CSV export contains BDT inventory header and seeded medicine names
        val csv = CsvExporter.buildInventoryAndSalesCsv(
            medicines = medicines,
            sales = repository.salesWithItemsFlow.first(),
            currencySymbol = "৳",
        )
        assertTrue(csv.contains("SK PHARMACY INVENTORY REPORT"))
        assertTrue(csv.contains("Napa Extend"))
        }
    }

    @Test
    fun fefoCheckout_deductsEarliestExpiryBatchFirstAndLogsSale() {
        runBlocking {
        val medId = repository.saveMedicine(
            Medicine(
                name = "Test Cefixime",
                genericName = "Cefixime",
                company = "Incepta",
                category = "Capsule",
                dosageForm = "Capsule",
                unit = "Strip",
                rackNumber = "R-02",
                currentSellingPrice = 350.0,
                minStockThreshold = 5,
            )
        )
        val med = repository.medicinesWithStockFlow.first().first { it.medicine.id == medId }
        // Add later-expiry batch first, then earlier-expiry batch
        repository.saveBatch(
            MedicineBatch(
                medicineId = medId,
                batchNumber = "LATE-2027",
                quantity = 10,
                initialQuantity = 10,
                purchasePrice = 280.0,
                sellingPrice = 350.0,
                expiryDateMillis = PharmacyFormatters.daysFromNowMillis(360),
            )
        )
        repository.saveBatch(
            MedicineBatch(
                medicineId = medId,
                batchNumber = "EARLY-SOON",
                quantity = 4,
                initialQuantity = 4,
                purchasePrice = 270.0,
                sellingPrice = 350.0,
                expiryDateMillis = PharmacyFormatters.daysFromNowMillis(45),
            )
        )

        val readyMed = repository.medicinesWithStockFlow.first { list ->
            list.firstOrNull { it.medicine.id == medId }?.validStock == 14
        }.first { it.medicine.id == medId }
        assertEquals(14, readyMed.validStock)

        val allocs = FefoAllocator.allocate(readyMed.batches, 6, readyMed.medicine.currentSellingPrice)
        assertEquals(2, allocs.size)
        assertEquals("EARLY-SOON", allocs[0].batchNumber)
        assertEquals(4, allocs[0].quantity)
        assertEquals("LATE-2027", allocs[1].batchNumber)
        assertEquals(2, allocs[1].quantity)

        val result = repository.completeSale(
            cartItems = listOf(CartItem(readyMed, 6, allocs)),
            discountAmount = 50.0,
            paymentMethod = "bKash / Nagad",
            customerNote = "Rx checked",
        )
        assertTrue(result is CheckoutResult.Success)
        val after = repository.medicinesWithStockFlow.first { list ->
            list.firstOrNull { it.medicine.id == medId }?.validStock == 8
        }.first { it.medicine.id == medId }
        assertEquals(8, after.validStock)
        }
    }

    @Test
    fun largeCatalogPerformance_handles250MedicinesAndScrollsSmoothly() {
        runBlocking {
            repository.updateSettings(AppSettings(languageCode = "en", sampleDataSeeded = true))
            val shelfId = repository.saveShelf(Shelf(code = "R-99", name = "Bulk Rack", zone = "OTC"))
            val startInsert = System.currentTimeMillis()
            for (i in 1..250) {
                val cat = when (i % 4) {
                    0 -> "Tablet"
                    1 -> "Capsule"
                    2 -> "Syrup"
                    else -> "Injection"
                }
                val id = repository.saveMedicine(
                    Medicine(
                        name = "BulkMed #$i",
                        genericName = "Generic-$i",
                        company = if (i % 2 == 0) "Square" else "Beximco",
                        category = cat,
                        dosageForm = cat,
                        unit = "Strip",
                        unitsPerBox = 10,
                        piecesPerUnit = 10,
                        rackNumber = "R-99",
                        shelfId = shelfId,
                        currentSellingPrice = 50.0 + i,
                        minStockThreshold = 10,
                    )
                )
                repository.saveBatch(
                    MedicineBatch(
                        medicineId = id,
                        batchNumber = "B-$i",
                        quantity = 20,
                        initialQuantity = 20,
                        purchasePrice = 40.0,
                        sellingPrice = 50.0 + i,
                        expiryDateMillis = PharmacyFormatters.daysFromNowMillis(200),
                    )
                )
            }
            val insertElapsedMs = System.currentTimeMillis() - startInsert
            val loaded = repository.medicinesWithStockFlow.first { it.size == 250 }
            assertEquals(250, loaded.size)
            assertTrue("Expected bulk insert + query < 10s, took ${insertElapsedMs}ms", insertElapsedMs < 10_000)
        }

        val factory = PharmacyViewModelFactory(repository)
        composeRule.setContent {
            SKPharmacyTheme(darkThemeMode = "LIGHT", languageCode = "en") {
                PharmacyAppShell(factory = factory, settings = AppSettings(languageCode = "en"), settingsLoaded = true)
            }
        }
        composeRule.onNodeWithTag("nav_medicines").performClick()
        composeRule.waitUntil(5000) {
            composeRule.onAllNodesWithText("250 medicines shown").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("medicine_search_input").performTextInput("BulkMed #240")
        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("1 medicines shown").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("1 medicines shown").assertIsDisplayed()
        assertEquals(2, composeRule.onAllNodesWithText("BulkMed #240").fetchSemanticsNodes().size)
    }

    @Test
    fun navigationLanguageSwitchAndOwnerPinLock_workEndToEnd() {
        runBlocking { repository.ensureSeededOnFirstRun() }
        val factory = PharmacyViewModelFactory(repository)

        composeRule.setContent {
            val loadedSettings by repository.settingsFlow.collectAsStateWithLifecycle(initialValue = null)
            val settings = loadedSettings ?: AppSettings()
            SKPharmacyTheme(
                darkThemeMode = settings.darkThemeMode,
                languageCode = settings.languageCode,
            ) {
                PharmacyAppShell(
                    factory = factory,
                    settings = settings,
                    settingsLoaded = loadedSettings != null,
                    isOnline = false,
                )
            }
        }

        // Default Bengali bottom navigation items are displayed
        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("হোম").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_dashboard").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_medicines").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_sales").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_inventory").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_reports").assertIsDisplayed()

        // Toggle language to English right from Dashboard
        composeRule.onNodeWithTag("dashboard_language_toggle").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("Home").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Home").assertIsDisplayed()

        // Navigate to Catalog & test category chips + search + Add Medicine modal
        composeRule.onNodeWithTag("nav_medicines").performClick()
        composeRule.onNodeWithTag("cat_chip_tablet").performClick()
        composeRule.onNodeWithTag("cat_chip_capsule").performClick()
        composeRule.onNodeWithTag("cat_chip_syrup").performClick()
        composeRule.onNodeWithTag("cat_chip_injection").performClick()
        composeRule.onNodeWithTag("cat_chip_all").performClick()
        composeRule.onNodeWithTag("medicine_search_input").performTextInput("Square")
        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("Ceftron 1g IV").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Ceftron 1g IV").assertIsDisplayed()

        // Add a new medicine through the UI dialog & verify validation on missing required field
        composeRule.onNodeWithTag("add_medicine_fab").performClick()
        composeRule.onNodeWithTag("medicine_name_input").performScrollTo().performTextInput("Square Fexo 120")
        composeRule.onNodeWithTag("medicine_generic_input").performScrollTo().performTextInput("Fexofenadine")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextInput("9")
        composeRule.onNodeWithTag("save_medicine_button").performClick()
        composeRule.onNodeWithTag("medicine_form_validation_error").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("medicine_strength_input").performScrollTo().performTextInput("120")
        composeRule.onNodeWithTag("medicine_company_input").performScrollTo().performTextInput("Square")
        composeRule.onNodeWithTag("save_medicine_button").performClick()
        composeRule.waitUntil(3000) {
            runBlocking { repository.medicinesWithStockFlow.first().any { it.medicine.name == "Square Fexo 120" } }
        }
        composeRule.onNodeWithTag("medicine_search_input").performTextClearance()
        composeRule.onNodeWithTag("medicine_search_input").performTextInput("Fexo")
        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("Square Fexo 120").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate through Sales, Inventory, Reports, and Settings
        composeRule.onNodeWithTag("nav_sales").performClick()
        composeRule.onNodeWithText("Counter Billing").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_inventory").performClick()
        composeRule.onNodeWithText("Stock & Racks").assertIsDisplayed()
        composeRule.onNodeWithTag("inv_tab_shelves").performClick()
        composeRule.onNodeWithText("R-01").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_reports").performClick()
        composeRule.onNodeWithText("Reports & Audit").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_dashboard").performClick()
        composeRule.onNodeWithTag("open_settings_button").performClick()
        composeRule.onNodeWithText("Pharmacy Settings").assertIsDisplayed()

        // Enable Owner PIN Lock and verify Lock/Unlock flow
        composeRule.onNodeWithTag("owner_pin_switch").performScrollTo().performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("lock_now_button")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("lock_now_button").performScrollTo().performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("owner_unlock_pin_input")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("owner_unlock_pin_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("owner_unlock_pin_input").performTextInput("1234")
        composeRule.onNodeWithTag("owner_unlock_button").performScrollTo().performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("Pharmacy Settings").fetchSemanticsNodes().isNotEmpty()
        }
        assertFalse(
            composeRule.onAllNodes(hasTestTag("owner_unlock_button")).fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun dynamicMedicineForm_syrupCapsuleInjectionOther_addEditAndReopenPersistAllFields() {
        runBlocking {
            repository.updateSettings(AppSettings(languageCode = "en", sampleDataSeeded = true))
        }
        val factory = PharmacyViewModelFactory(repository)
        composeRule.setContent {
            SKPharmacyTheme(darkThemeMode = "LIGHT", languageCode = "en") {
                PharmacyAppShell(factory = factory, settings = AppSettings(languageCode = "en"), settingsLoaded = true)
            }
        }

        composeRule.onNodeWithTag("nav_medicines").performClick()

        // 1. SYRUP: Add 125 mg/5 ml concentration & 100 ml bottle volume separately + 20 bottles
        composeRule.onNodeWithTag("add_medicine_fab").performClick()
        composeRule.onNodeWithTag("form_cat_syrup").performClick()
        composeRule.onNodeWithText("Syrup Name *").assertIsDisplayed()
        composeRule.onNodeWithTag("medicine_name_input").performScrollTo().performTextInput("Tuska Syrup")
        composeRule.onNodeWithTag("medicine_generic_input").performScrollTo().performTextInput("Dextromethorphan")
        composeRule.onNodeWithTag("medicine_concentration_input").performScrollTo().performTextInput("125")
        composeRule.onNodeWithTag("package_size_dropdown").performScrollTo().performClick()
        composeRule.onNodeWithText("100 ml").performClick()
        composeRule.onNodeWithTag("total_packages_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("total_packages_input").performTextInput("20")
        composeRule.onNodeWithTag("calculated_stock_preview").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Calculated Total Stock: 20 bottles (100 ml)").assertIsDisplayed()
        composeRule.onNodeWithTag("medicine_purchase_price_input").performScrollTo().performTextInput("55")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextInput("75")
        composeRule.onNodeWithTag("save_medicine_button").performClick()

        composeRule.waitUntil(3000) {
            runBlocking { repository.medicinesWithStockFlow.first().any { it.medicine.name == "Tuska Syrup" } }
        }
        composeRule.onNodeWithTag("cat_chip_syrup").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onNodeWithText("Tuska Syrup").isDisplayed()
        }
        composeRule.onNodeWithText("Tuska Syrup").assertIsDisplayed()
        composeRule.onNodeWithTag("cat_chip_all").performClick()

        // 2. CAPSULE: Add 250 mg, 10 capsules/strip, 10 strips/box, 10 boxes -> 1000 capsules
        composeRule.onNodeWithTag("add_medicine_fab").performClick()
        composeRule.onNodeWithTag("form_cat_capsule").performClick()
        composeRule.onNodeWithText("Capsule Name *").assertIsDisplayed()
        composeRule.onNodeWithTag("medicine_name_input").performScrollTo().performTextInput("Moxacil 250")
        composeRule.onNodeWithTag("medicine_generic_input").performScrollTo().performTextInput("Amoxicillin")
        composeRule.onNodeWithTag("medicine_strength_input").performScrollTo().performTextInput("250")
        composeRule.onNodeWithTag("total_packages_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("total_packages_input").performTextInput("10")
        composeRule.onNodeWithTag("calculated_stock_preview").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Calculated Total Stock: 1000 capsules (10 boxes · 100 strips)").assertIsDisplayed()
        composeRule.onNodeWithTag("medicine_purchase_price_input").performScrollTo().performTextInput("350")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextInput("5")
        composeRule.onNodeWithTag("save_medicine_button").performClick()

        composeRule.waitUntil(3000) {
            runBlocking { repository.medicinesWithStockFlow.first().any { it.medicine.name == "Moxacil 250" } }
        }
        composeRule.onNodeWithTag("cat_chip_capsule").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onNodeWithText("Moxacil 250").isDisplayed()
        }
        composeRule.onNodeWithText("Moxacil 250").assertIsDisplayed()
        composeRule.onNodeWithTag("cat_chip_all").performClick()

        // 3. INJECTION: Strength + Concentration + Vial volume + total vials
        composeRule.onNodeWithTag("add_medicine_fab").performClick()
        composeRule.onNodeWithTag("form_cat_injection").performClick()
        composeRule.onNodeWithText("Injection Name *").assertIsDisplayed()
        composeRule.onNodeWithTag("medicine_name_input").performScrollTo().performTextInput("Rocephin 1g")
        composeRule.onNodeWithTag("medicine_generic_input").performScrollTo().performTextInput("Ceftriaxone")
        composeRule.onNodeWithTag("medicine_strength_input").performScrollTo().performTextInput("1")
        composeRule.onNodeWithTag("medicine_concentration_input").performScrollTo().performTextInput("100")
        composeRule.onNodeWithTag("total_packages_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("total_packages_input").performTextInput("12")
        composeRule.onNodeWithTag("medicine_purchase_price_input").performScrollTo().performTextInput("140")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextInput("195")
        composeRule.onNodeWithTag("save_medicine_button").performClick()

        composeRule.waitUntil(3000) {
            runBlocking { repository.medicinesWithStockFlow.first().any { it.medicine.name == "Rocephin 1g" } }
        }
        composeRule.onNodeWithTag("cat_chip_injection").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onNodeWithText("Rocephin 1g").isDisplayed()
        }
        composeRule.onNodeWithText("Rocephin 1g").assertIsDisplayed()
        composeRule.onNodeWithTag("cat_chip_all").performClick()

        // 4. OTHER (Inhaler dosage form with Custom strength unit)
        composeRule.onNodeWithTag("add_medicine_fab").performClick()
        composeRule.onNodeWithTag("form_cat_other").performClick()
        composeRule.onNodeWithTag("other_dosage_form_dropdown").performScrollTo().performClick()
        composeRule.onNodeWithText("Inhaler").performClick()
        composeRule.onNodeWithTag("medicine_name_input").performScrollTo().performTextInput("Sultolin HFA")
        composeRule.onNodeWithTag("medicine_generic_input").performScrollTo().performTextInput("Salbutamol")
        composeRule.onNodeWithTag("medicine_strength_input").performScrollTo().performTextInput("100")
        composeRule.onNodeWithTag("strength_unit_dropdown").performScrollTo().performClick()
        composeRule.onNodeWithText("Custom").performScrollTo().performClick()
        composeRule.onNodeWithTag("custom_strength_unit_input").performScrollTo().performTextInput("mcg/puff")
        composeRule.onNodeWithTag("total_packages_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("total_packages_input").performTextInput("6")
        composeRule.onNodeWithTag("medicine_purchase_price_input").performScrollTo().performTextInput("180")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextInput("240")
        composeRule.onNodeWithTag("save_medicine_button").performClick()

        composeRule.waitUntil(3000) {
            runBlocking { repository.medicinesWithStockFlow.first().any { it.medicine.name == "Sultolin HFA" } }
        }
        composeRule.onNodeWithTag("cat_chip_other").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onNodeWithText("Sultolin HFA").isDisplayed()
        }
        composeRule.onNodeWithText("Sultolin HFA").assertIsDisplayed()
        composeRule.onNodeWithTag("cat_chip_all").performClick()

        // Verify all 4 medicines persisted in Room with separate concentration & bottle volume, exact units, and calculated stock
        val savedList = runBlocking {
            repository.medicinesWithStockFlow.first { it.size == 4 }
        }
        val syrup = savedList.first { it.medicine.name == "Tuska Syrup" }
        assertEquals("Syrup", syrup.medicine.category)
        assertEquals("Bottle", syrup.medicine.unit)
        assertEquals("125", syrup.medicine.concentrationValue)
        assertEquals("mg/5 ml", syrup.medicine.concentrationUnit)
        assertEquals("125 mg/5 ml", syrup.medicine.formattedConcentration())
        assertEquals("", syrup.medicine.strengthValue)
        assertEquals("100 ml", syrup.medicine.packageSize)
        assertEquals(20, syrup.validStock)
        assertEquals(55.0, syrup.medicine.purchasePrice, 0.01)

        val capsule = savedList.first { it.medicine.name == "Moxacil 250" }
        assertEquals("Capsule", capsule.medicine.category)
        assertEquals("Piece", capsule.medicine.unit)
        assertEquals("250 mg", capsule.medicine.formattedStrength())
        assertEquals(10, capsule.medicine.unitsPerBox)
        assertEquals(10, capsule.medicine.piecesPerUnit)
        assertEquals(1000, capsule.validStock)
        assertEquals(3.5, capsule.batches.first().purchasePrice, 0.01)

        val injection = savedList.first { it.medicine.name == "Rocephin 1g" }
        assertEquals("Vial", injection.medicine.unit)
        assertEquals("1 g", injection.medicine.formattedStrength())
        assertEquals("100 mg/ml", injection.medicine.formattedConcentration())
        assertEquals(12, injection.validStock)

        val inhaler = savedList.first { it.medicine.name == "Sultolin HFA" }
        assertEquals("Other", inhaler.medicine.category)
        assertEquals("Inhaler", inhaler.medicine.dosageForm)
        assertEquals("Inhaler", inhaler.medicine.unit)
        assertEquals("100 mcg/puff", inhaler.medicine.formattedStrength())
        assertEquals(6, inhaler.validStock)

        // 5. Open Syrup Detail & Edit -> confirm Concentration (125 mg/5 ml) & Bottle size (100 ml) remain separate
        composeRule.onNodeWithTag("cat_chip_syrup").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("medicine_card_${syrup.medicine.id}")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("medicine_card_${syrup.medicine.id}").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("medicine_specs_card")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Concentration: 125 mg/5 ml").assertIsDisplayed()
        composeRule.onNodeWithText("Bottle size: 100 ml").assertIsDisplayed()
        composeRule.onNodeWithText("Total bottles: 20").assertIsDisplayed()

        composeRule.onNodeWithTag("edit_medicine_button").performClick()
        composeRule.onNodeWithText("125").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("mg/5 ml").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("100 ml").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_medicine_button").performClick()
        composeRule.onNodeWithTag("detail_back_button").performClick()

        // 6. Open Capsule Detail -> verify 250 mg specs -> Edit strength to 500 mg -> Save -> Reopen and confirm saved
        composeRule.onNodeWithTag("cat_chip_capsule").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("medicine_card_${capsule.medicine.id}")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("medicine_card_${capsule.medicine.id}").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("medicine_specs_card")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Strength: 250 mg").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Capsules per strip: 10").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Strips per box: 10").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Total stock: 1000 capsules").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("edit_medicine_button").performClick()
        composeRule.onNodeWithTag("medicine_strength_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("medicine_strength_input").performTextInput("500")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("medicine_price_input").performTextInput("8")
        composeRule.onNodeWithTag("save_medicine_button").performClick()

        composeRule.waitUntil(3000) {
            composeRule.onAllNodesWithText("Strength: 500 mg").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Strength: 500 mg").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Total stock: 1000 capsules").performScrollTo().assertIsDisplayed()

        // Reopen Edit dialog and verify updated values & stock intact
        composeRule.onNodeWithTag("edit_medicine_button").performClick()
        composeRule.onNodeWithText("500").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("8").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Current Batch Stock: 1000 capsules").performScrollTo().assertIsDisplayed()

        val afterEdit = runBlocking {
            repository.medicinesWithStockFlow.first { list ->
                list.firstOrNull { it.medicine.id == capsule.medicine.id }?.medicine?.strengthValue == "500"
            }.first { it.medicine.id == capsule.medicine.id }
        }
        assertEquals(1000, afterEdit.validStock)
        assertEquals(8.0, afterEdit.medicine.currentSellingPrice, 0.01)
    }

    @Test
    fun bengaliDynamicFormAndDetailSpecs_displaySeparatedConcentrationAndBottleSize() {
        runBlocking {
            repository.updateSettings(AppSettings(languageCode = "bn", sampleDataSeeded = true))
        }
        val factory = PharmacyViewModelFactory(repository)
        composeRule.setContent {
            SKPharmacyTheme(darkThemeMode = "LIGHT", languageCode = "bn") {
                PharmacyAppShell(factory = factory, settings = AppSettings(languageCode = "bn"), settingsLoaded = true)
            }
        }

        composeRule.onNodeWithTag("nav_medicines").performClick()
        composeRule.onNodeWithTag("add_medicine_fab").performClick()

        // Bengali Capsule form labels
        composeRule.onNodeWithTag("form_cat_capsule").performClick()
        composeRule.onNodeWithText("ক্যাপসুলের নাম *").assertIsDisplayed()
        composeRule.onNodeWithText("শক্তি / মাত্রা (Strength) *").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("প্রতি স্ট্রিপে ক্যাপসুল *").performScrollTo().assertIsDisplayed()

        // Switch to Syrup and save a Bengali syrup record
        composeRule.onNodeWithTag("form_cat_syrup").performScrollTo().performClick()
        composeRule.onNodeWithText("সিরাপের নাম *").assertIsDisplayed()
        composeRule.onNodeWithText("ঘনমাত্রা (Concentration) *").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("বোতলের পরিমাণ *").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("medicine_name_input").performScrollTo().performTextInput("ন্যাপা সিরাপ")
        composeRule.onNodeWithTag("medicine_generic_input").performScrollTo().performTextInput("Paracetamol")
        composeRule.onNodeWithTag("medicine_concentration_input").performScrollTo().performTextInput("120")
        composeRule.onNodeWithTag("package_size_dropdown").performScrollTo().performClick()
        composeRule.onAllNodesWithText("60 ml")[1].performClick()
        composeRule.onNodeWithTag("total_packages_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("total_packages_input").performTextInput("15")
        composeRule.onNodeWithTag("medicine_price_input").performScrollTo().performTextInput("35")
        composeRule.onNodeWithTag("save_medicine_button").performClick()

        val saved = runBlocking {
            repository.medicinesWithStockFlow.first { list -> list.any { it.medicine.name == "ন্যাপা সিরাপ" } }
                .first { it.medicine.name == "ন্যাপা সিরাপ" }
        }
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("medicine_card_${saved.medicine.id}")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("medicine_card_${saved.medicine.id}").performClick()
        composeRule.waitUntil(3000) {
            composeRule.onAllNodes(hasTestTag("medicine_specs_card")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("ঘনমাত্রা: 120 mg/5 ml").assertIsDisplayed()
        composeRule.onNodeWithText("বোতলের সাইজ: 60 ml").assertIsDisplayed()
        composeRule.onNodeWithText("মোট বোতল: 15").assertIsDisplayed()
    }
}
