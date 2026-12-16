package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "medicines",
    foreignKeys = [
        ForeignKey(
            entity = Shelf::class,
            parentColumns = ["id"],
            childColumns = ["shelfId"],
            onDelete = ForeignKey.SET_NULL,
        )
    ],
    indices = [Index("shelfId"), Index("name")],
)
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val genericName: String,
    val company: String = "",
    val category: String,
    val dosageForm: String,
    val unit: String,
    val unitsPerBox: Int = 1,
    val piecesPerUnit: Int = 1,
    val strengthValue: String = "",
    val strengthUnit: String = "",
    val concentrationValue: String = "",
    val concentrationUnit: String = "",
    val packageSize: String = "",
    val purchasePrice: Double = 0.0,
    val rackNumber: String = "",
    val shelfId: Long? = null,
    val currentSellingPrice: Double,
    val minStockThreshold: Int = 15,
    val barcode: String = "",
    val requiresPrescription: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun formattedStrength(): String = listOf(strengthValue.trim(), strengthUnit.trim())
        .filter { it.isNotEmpty() }
        .joinToString(" ")

    fun formattedConcentration(): String = listOf(concentrationValue.trim(), concentrationUnit.trim())
        .filter { it.isNotEmpty() }
        .joinToString(" ")

    fun formattedPotency(): String {
        val strength = formattedStrength()
        val concentration = formattedConcentration()
        return when {
            category.equals("Syrup", ignoreCase = true) -> concentration.ifBlank { strength }
            concentration.isNotBlank() && strength.isNotBlank() -> "$strength · $concentration"
            strength.isNotBlank() -> strength
            else -> concentration
        }
    }
}
