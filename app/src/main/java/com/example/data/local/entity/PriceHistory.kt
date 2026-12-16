package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "price_history",
    foreignKeys = [
        ForeignKey(
            entity = Medicine::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("medicineId"), Index("changedAtMillis")],
)
data class PriceHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val oldPrice: Double,
    val newPrice: Double,
    val reason: String = "Price adjustment",
    val changedAtMillis: Long = System.currentTimeMillis(),
)
