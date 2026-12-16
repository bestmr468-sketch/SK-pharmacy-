package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "sale_transactions")
data class SaleTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val subtotalAmount: Double,
    val discountAmount: Double,
    val totalAmount: Double,
    val estimatedCost: Double,
    val paymentMethod: String,
    val customerNote: String = "",
    val soldAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sale_line_items",
    foreignKeys = [
        ForeignKey(
            entity = SaleTransaction::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("transactionId"), Index("medicineId")],
)
data class SaleLineItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val medicineId: Long,
    val medicineName: String,
    val batchId: Long,
    val batchNumber: String,
    val quantity: Int,
    val unitPrice: Double,
    val unitCost: Double,
)

data class SaleWithItems(
    @Embedded val transaction: SaleTransaction,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId",
    )
    val items: List<SaleLineItem>,
)
