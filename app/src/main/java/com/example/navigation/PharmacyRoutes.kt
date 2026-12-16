package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.ui.graphics.vector.ImageVector

object PharmacyRoutes {
    const val DASHBOARD = "dashboard"
    const val MEDICINES = "medicines"
    const val MEDICINE_DETAIL = "medicine_detail/{medicineId}"
    const val SALES = "sales"
    const val INVENTORY = "inventory"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"

    fun medicineDetail(medicineId: Long): String = "medicine_detail/$medicineId"
}

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    DASHBOARD(
        route = PharmacyRoutes.DASHBOARD,
        label = "Home",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard",
    ),
    MEDICINES(
        route = PharmacyRoutes.MEDICINES,
        label = "Catalog",
        selectedIcon = Icons.Filled.Medication,
        unselectedIcon = Icons.Outlined.Medication,
        testTag = "nav_medicines",
    ),
    SALES(
        route = PharmacyRoutes.SALES,
        label = "Counter",
        selectedIcon = Icons.Filled.PointOfSale,
        unselectedIcon = Icons.Outlined.PointOfSale,
        testTag = "nav_sales",
    ),
    INVENTORY(
        route = PharmacyRoutes.INVENTORY,
        label = "Stock",
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_inventory",
    ),
    REPORTS(
        route = PharmacyRoutes.REPORTS,
        label = "Reports",
        selectedIcon = Icons.Filled.Assessment,
        unselectedIcon = Icons.Outlined.Assessment,
        testTag = "nav_reports",
    ),
}
