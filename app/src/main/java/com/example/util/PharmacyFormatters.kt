package com.example.util

import com.example.domain.model.ExpiryStatus
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object PharmacyFormatters {
    // ThreadLocal prevents race conditions when ViewModels transform Flows on Dispatchers.Default
    private val dateFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    }
    private val shortDateFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM", Locale.ENGLISH)
    }
    private val dateTimeFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    }
    private val currencyNumberFormatter = ThreadLocal.withInitial {
        NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    fun formatCurrency(amount: Double, symbol: String = "৳"): String {
        val formatter = currencyNumberFormatter.get()!!
        val cleanSymbol = symbol.ifBlank { "৳" }
        return "$cleanSymbol${formatter.format(amount)}"
    }

    fun formatStockUnit(
        quantity: Int,
        rawUnit: String,
        strings: AppStrings,
        category: String = "",
    ): String {
        val safeQty = quantity.coerceAtLeast(0)
        val normalized = rawUnit.trim().lowercase(Locale.ENGLISH)
        val catLower = category.trim().lowercase(Locale.ENGLISH)
        val unitLabel = when {
            normalized.startsWith("box") -> if (safeQty == 1) strings.unitBox else strings.unitBoxes
            normalized.startsWith("strip") -> if (safeQty == 1) strings.unitStrip else strings.unitStrips
            normalized.startsWith("piece") || normalized.startsWith("pc") || normalized.startsWith("tab") || normalized.startsWith("cap") || normalized.startsWith("pen") ->
                when (catLower) {
                    "capsule" -> if (safeQty == 1) strings.unitCapsule else strings.unitCapsules
                    "tablet" -> if (safeQty == 1) strings.unitTablet else strings.unitTablets
                    else -> if (safeQty == 1) strings.unitPiece else strings.unitPieces
                }
            normalized.startsWith("bottle") || normalized.startsWith("syr") || normalized.startsWith("ml") ->
                if (safeQty == 1) strings.unitBottle else strings.unitBottles
            normalized.startsWith("vial") || normalized.startsWith("amp") ->
                if (safeQty == 1) strings.unitVial else strings.unitVials
            normalized.startsWith("tube") ->
                if (safeQty == 1) strings.unitTube else strings.unitTubes
            normalized.startsWith("inhaler") ->
                if (safeQty == 1) strings.unitInhaler else strings.unitInhalers
            normalized.startsWith("pack") ->
                if (safeQty == 1) strings.unitPack else strings.unitPacks
            else -> rawUnit
        }
        return "$safeQty $unitLabel"
    }

    /**
     * Computes human-readable breakdown across Boxes, Strips, Pieces/Capsules/Tablets, Bottles, or Vials/Packages
     * without mixing incompatible category unit systems.
     */
    fun formatPackBreakdown(
        quantity: Int,
        rawUnit: String,
        unitsPerBox: Int,
        piecesPerUnit: Int,
        strings: AppStrings,
        packageSize: String = "",
        category: String = "",
    ): String {
        if (quantity <= 0) return ""
        val normalized = rawUnit.trim().lowercase(Locale.ENGLISH)
        val piecePlural = when (category.trim().lowercase(Locale.ENGLISH)) {
            "capsule" -> strings.unitCapsules
            "tablet" -> strings.unitTablets
            else -> strings.unitPieces
        }
        return when {
            normalized.startsWith("box") && unitsPerBox > 1 -> {
                val totalSubUnits = quantity * unitsPerBox
                val totalPieces = totalSubUnits * piecesPerUnit.coerceAtLeast(1)
                if (piecesPerUnit > 1) {
                    "$totalSubUnits ${strings.unitStrips} · $totalPieces $piecePlural"
                } else {
                    "$totalSubUnits $piecePlural"
                }
            }
            normalized.startsWith("strip") && piecesPerUnit > 1 -> {
                val totalPieces = quantity * piecesPerUnit
                val fullBoxes = if (unitsPerBox > 1) quantity / unitsPerBox else 0
                if (fullBoxes > 0) {
                    "$fullBoxes ${strings.unitBoxes} · $totalPieces $piecePlural"
                } else {
                    "$totalPieces $piecePlural"
                }
            }
            (normalized.startsWith("piece") || normalized.startsWith("pc") || normalized.startsWith("tab") || normalized.startsWith("cap")) && piecesPerUnit > 1 -> {
                val totalStrips = quantity / piecesPerUnit
                val piecesPerBox = unitsPerBox.coerceAtLeast(1) * piecesPerUnit
                val fullBoxes = if (unitsPerBox > 1) quantity / piecesPerBox else 0
                when {
                    fullBoxes > 0 -> "$fullBoxes ${strings.unitBoxes} · $totalStrips ${strings.unitStrips} · $quantity $piecePlural"
                    totalStrips > 0 -> "$totalStrips ${strings.unitStrips} · $quantity $piecePlural"
                    else -> ""
                }
            }
            normalized.startsWith("bottle") && piecesPerUnit > 1 -> {
                val totalMl = quantity * piecesPerUnit
                "$totalMl ml (${piecesPerUnit}ml/${strings.unitBottle})"
            }
            packageSize.isNotBlank() -> "$quantity × $packageSize"
            else -> ""
        }
    }

    fun calculateTotalPieces(totalBoxes: Int, stripsPerBox: Int, piecesPerStrip: Int): Int {
        return (totalBoxes.coerceAtLeast(0) * stripsPerBox.coerceAtLeast(1) * piecesPerStrip.coerceAtLeast(1)).coerceAtLeast(0)
    }

    fun formatCategory(category: String, strings: AppStrings): String {
        return when (category.trim().lowercase(Locale.ENGLISH)) {
            "tablet" -> strings.catTablet
            "capsule" -> strings.catCapsule
            "syrup" -> strings.catSyrup
            "injection" -> strings.catInjection
            "other" -> strings.catOther
            else -> category
        }
    }

    fun formatDate(millis: Long): String = dateFormatter.get()!!.format(Date(millis))

    fun formatShortDate(millis: Long): String = shortDateFormatter.get()!!.format(Date(millis))

    fun formatDateTime(millis: Long): String = dateTimeFormatter.get()!!.format(Date(millis))

    fun daysUntil(expiryMillis: Long, nowMillis: Long = System.currentTimeMillis()): Long {
        val diff = expiryMillis - nowMillis
        return TimeUnit.MILLISECONDS.toDays(diff)
    }

    fun classifyExpiry(
        expiryMillis: Long,
        warningDays: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): ExpiryStatus {
        val days = daysUntil(expiryMillis, nowMillis)
        return when {
            expiryMillis <= nowMillis -> ExpiryStatus.EXPIRED
            days <= warningDays -> ExpiryStatus.EXPIRING_SOON
            else -> ExpiryStatus.VALID
        }
    }

    fun startOfTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun daysFromNowMillis(days: Int, baseMillis: Long = System.currentTimeMillis()): Long {
        return baseMillis + TimeUnit.DAYS.toMillis(days.toLong())
    }
}
