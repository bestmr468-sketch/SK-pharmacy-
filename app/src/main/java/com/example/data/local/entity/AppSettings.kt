package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "SK Pharmacy",
    val currencySymbol: String = "৳",
    val languageCode: String = "bn",
    val expiryWarningDays: Int = 60,
    val defaultLowStockThreshold: Int = 15,
    val darkThemeMode: String = "SYSTEM",
    val ownerPinEnabled: Boolean = false,
    val ownerPin: String = "1234",
    val sampleDataSeeded: Boolean = false,
)
