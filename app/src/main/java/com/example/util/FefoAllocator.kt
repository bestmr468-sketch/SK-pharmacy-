package com.example.util

import com.example.data.local.entity.MedicineBatch
import com.example.domain.model.FefoAllocation

object FefoAllocator {
    /**
     * Computes a First-Expired, First-Out (FEFO) allocation plan across valid non-expired batches.
     * Returns an empty list if available stock cannot satisfy [requestedQuantity].
     */
    fun allocate(
        batches: List<MedicineBatch>,
        requestedQuantity: Int,
        unitSellingPrice: Double,
        nowMillis: Long = System.currentTimeMillis(),
    ): List<FefoAllocation> {
        if (requestedQuantity <= 0) return emptyList()

        val validBatches = batches
            .filter { it.quantity > 0 && it.expiryDateMillis > nowMillis }
            .sortedBy { it.expiryDateMillis }

        var remaining = requestedQuantity
        val allocations = mutableListOf<FefoAllocation>()

        for (batch in validBatches) {
            if (remaining <= 0) break
            val take = minOf(remaining, batch.quantity)
            allocations.add(
                FefoAllocation(
                    batchId = batch.id,
                    batchNumber = batch.batchNumber,
                    quantity = take,
                    expiryDateMillis = batch.expiryDateMillis,
                    unitCost = batch.purchasePrice,
                    unitPrice = unitSellingPrice,
                )
            )
            remaining -= take
        }

        return if (remaining == 0) allocations else emptyList()
    }
}
