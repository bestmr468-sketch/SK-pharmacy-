package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "medicine_batches",
    foreignKeys = [
        ForeignKey(
            entity = Medicine::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("medicineId"), Index("expiryDateMillis")],
)
data class MedicineBatch(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val batchNumber: String,
    val quantity: Int,
    val initialQuantity: Int,
    val purchasePrice: Double,
    val sellingPrice: Double,
    val expiryDateMillis: Long,
    val receivedAtMillis: Long = System.currentTimeMillis(),
    val supplierName: String = "",
)
