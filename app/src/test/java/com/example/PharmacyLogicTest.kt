package com.example

import com.example.data.local.entity.MedicineBatch
import com.example.domain.model.ExpiryStatus
import com.example.util.FefoAllocator
import com.example.util.PharmacyFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PharmacyLogicTest {

    @Test
    fun fefoAllocator_skipsExpiredAndSplitsAcrossEarliestValidBatches() {
        val now = 1_700_000_000_000L
        val day = 86_400_000L
        val batches = listOf(
            MedicineBatch(id = 1, medicineId = 1, batchNumber = "EXP-1", quantity = 10, initialQuantity = 10, purchasePrice = 2.0, sellingPrice = 4.0, expiryDateMillis = now - day),
            MedicineBatch(id = 2, medicineId = 1, batchNumber = "LATER", quantity = 20, initialQuantity = 20, purchasePrice = 2.5, sellingPrice = 4.0, expiryDateMillis = now + 90 * day),
            MedicineBatch(id = 3, medicineId = 1, batchNumber = "SOON", quantity = 4, initialQuantity = 10, purchasePrice = 2.2, sellingPrice = 4.0, expiryDateMillis = now + 15 * day),
        )

        val allocations = FefoAllocator.allocate(
            batches = batches,
            requestedQuantity = 7,
            unitSellingPrice = 4.0,
            nowMillis = now,
        )

        assertEquals(2, allocations.size)
        assertEquals("SOON", allocations[0].batchNumber)
        assertEquals(4, allocations[0].quantity)
        assertEquals("LATER", allocations[1].batchNumber)
        assertEquals(3, allocations[1].quantity)
    }

    @Test
    fun fefoAllocator_returnsEmptyWhenValidStockInsufficient() {
        val now = 1_700_000_000_000L
        val day = 86_400_000L
        val batches = listOf(
            MedicineBatch(id = 1, medicineId = 1, batchNumber = "EXP", quantity = 50, initialQuantity = 50, purchasePrice = 2.0, sellingPrice = 4.0, expiryDateMillis = now - day),
            MedicineBatch(id = 2, medicineId = 1, batchNumber = "VALID", quantity = 3, initialQuantity = 10, purchasePrice = 2.0, sellingPrice = 4.0, expiryDateMillis = now + 30 * day),
        )

        val allocations = FefoAllocator.allocate(batches, requestedQuantity = 5, unitSellingPrice = 4.0, nowMillis = now)
        assertTrue(allocations.isEmpty())
    }

    @Test
    fun classifyExpiry_identifiesExpiredExpiringSoonAndValid() {
        val now = 1_700_000_000_000L
        val day = 86_400_000L
        assertEquals(ExpiryStatus.EXPIRED, PharmacyFormatters.classifyExpiry(now - 1000L, 60, now))
        assertEquals(ExpiryStatus.EXPIRING_SOON, PharmacyFormatters.classifyExpiry(now + 30 * day, 60, now))
        assertEquals(ExpiryStatus.VALID, PharmacyFormatters.classifyExpiry(now + 120 * day, 60, now))
    }
}
