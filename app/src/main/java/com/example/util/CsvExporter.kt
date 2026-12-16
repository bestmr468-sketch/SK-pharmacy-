package com.example.util

import com.example.data.local.entity.SaleWithItems
import com.example.domain.model.MedicineWithStock

object CsvExporter {
    fun buildInventoryAndSalesCsv(
        medicines: List<MedicineWithStock>,
        sales: List<SaleWithItems>,
        currencySymbol: String,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("=== SK PHARMACY INVENTORY REPORT ===")
        sb.appendLine("Medicine,Generic,Strength,Category,Dosage Form,Package Size,Shelf,Valid Stock,Expired Stock,Selling Price ($currencySymbol),Nearest Expiry,Status")
        medicines.forEach { item ->
            val shelfCode = item.shelf?.code ?: "Unassigned"
            val nearestExpiry = item.nearestExpiryMillis?.let { PharmacyFormatters.formatDate(it) } ?: "N/A"
            sb.appendLine(
                listOf(
                    escape(item.medicine.name),
                    escape(item.medicine.genericName),
                    escape(item.medicine.formattedPotency()),
                    escape(item.medicine.category),
                    escape(item.medicine.dosageForm),
                    escape(item.medicine.packageSize),
                    escape(shelfCode),
                    item.validStock.toString(),
                    item.expiredStock.toString(),
                    String.format("%.2f", item.medicine.currentSellingPrice),
                    escape(nearestExpiry),
                    item.stockHealth.name,
                ).joinToString(",")
            )
        }
        sb.appendLine()
        sb.appendLine("=== SALES TRANSACTIONS ===")
        sb.appendLine("Invoice,Date,Payment Method,Subtotal ($currencySymbol),Discount ($currencySymbol),Total ($currencySymbol),Estimated Cost ($currencySymbol)")
        sales.forEach { sale ->
            val tx = sale.transaction
            sb.appendLine(
                listOf(
                    escape(tx.invoiceNumber),
                    escape(PharmacyFormatters.formatDateTime(tx.soldAtMillis)),
                    escape(tx.paymentMethod),
                    String.format("%.2f", tx.subtotalAmount),
                    String.format("%.2f", tx.discountAmount),
                    String.format("%.2f", tx.totalAmount),
                    String.format("%.2f", tx.estimatedCost),
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun escape(value: String): String {
        val cleaned = value.replace("\"", "\"\"")
        return "\"$cleaned\""
    }
}
