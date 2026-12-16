package com.example.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.entity.AppSettings
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.inventory.InventoryScreen
import com.example.ui.medicine.MedicineCatalogScreen
import com.example.ui.medicine.MedicineDetailScreen
import com.example.ui.reports.ReportsScreen
import com.example.ui.sales.SalesScreen
import com.example.ui.settings.SettingsScreen
import com.example.util.appStrings
import com.example.viewmodel.DashboardViewModel
import com.example.viewmodel.InventoryTab
import com.example.viewmodel.InventoryViewModel
import com.example.viewmodel.MedicineViewModel
import com.example.viewmodel.PharmacyViewModelFactory
import com.example.viewmodel.ReportsViewModel
import com.example.viewmodel.SalesViewModel
import com.example.viewmodel.SettingsViewModel

@Composable
fun PharmacyAppShell(
    factory: PharmacyViewModelFactory,
    settings: AppSettings = AppSettings(),
    settingsLoaded: Boolean = true,
    isOnline: Boolean = false,
) {
    val strings = appStrings()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val topRoutes = remember { TopLevelDestination.entries.map { it.route }.toSet() }
    val currentBaseRoute = currentDestination?.route?.substringBefore("?")
    val showTopLevelNav = currentBaseRoute in topRoutes

    // Owner access lock: waits for persisted settings to avoid false unlock on initial frame
    var unlockedInSession by rememberSaveable { mutableStateOf(false) }
    var initializedPinCheck by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(settingsLoaded, settings.ownerPinEnabled) {
        if (settingsLoaded && !initializedPinCheck) {
            initializedPinCheck = true
            unlockedInSession = !settings.ownerPinEnabled
        } else if (settingsLoaded && !settings.ownerPinEnabled) {
            unlockedInSession = true
        }
    }

    if (!settingsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
        return
    }

    fun destinationLabel(dest: TopLevelDestination): String = when (dest) {
        TopLevelDestination.DASHBOARD -> strings.navHome
        TopLevelDestination.MEDICINES -> strings.navCatalog
        TopLevelDestination.SALES -> strings.navSales
        TopLevelDestination.INVENTORY -> strings.navStock
        TopLevelDestination.REPORTS -> strings.navReports
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showTopLevelNav && !useRail) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            TopLevelDestination.entries.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route?.substringBefore("?") == dest.route
                                } == true
                                val label = destinationLabel(dest)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (showTopLevelNav && useRail) {
                        NavigationRail {
                            TopLevelDestination.entries.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route?.substringBefore("?") == dest.route
                                } == true
                                val label = destinationLabel(dest)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = PharmacyRoutes.DASHBOARD,
                        ) {
                            composable(PharmacyRoutes.DASHBOARD) {
                                val dashboardVm: DashboardViewModel = viewModel(factory = factory)
                                val state by dashboardVm.uiState.collectAsStateWithLifecycle()
                                DashboardScreen(
                                    uiState = state,
                                    isOnline = isOnline,
                                    onToggleLanguage = dashboardVm::toggleLanguage,
                                    onNavigateToSales = { navigateTopLevel(PharmacyRoutes.SALES) },
                                    onNavigateToInventoryAlerts = {
                                        navController.navigate("${PharmacyRoutes.INVENTORY}?tab=ALERTS") {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                        }
                                    },
                                    onNavigateToCatalog = { navigateTopLevel(PharmacyRoutes.MEDICINES) },
                                    onNavigateToMedicineDetail = { id ->
                                        navController.navigate(PharmacyRoutes.medicineDetail(id))
                                    },
                                    onNavigateToSettings = {
                                        navController.navigate(PharmacyRoutes.SETTINGS)
                                    },
                                )
                            }

                            composable(PharmacyRoutes.MEDICINES) {
                                val medicineVm: MedicineViewModel = viewModel(factory = factory)
                                val state by medicineVm.uiState.collectAsStateWithLifecycle()
                                MedicineCatalogScreen(
                                    uiState = state,
                                    onSearchQueryChange = medicineVm::onSearchQueryChange,
                                    onFilterChange = medicineVm::onFilterChange,
                                    onCategoryChange = medicineVm::onCategoryChange,
                                    onSortChange = medicineVm::onSortChange,
                                    onSaveMedicine = { med, reason, initQty, initUnitCost ->
                                        medicineVm.saveMedicine(med, reason, initQty, initUnitCost)
                                    },
                                    onMedicineClick = { id ->
                                        navController.navigate(PharmacyRoutes.medicineDetail(id))
                                    },
                                )
                            }

                            composable(
                                route = PharmacyRoutes.MEDICINE_DETAIL,
                                arguments = listOf(navArgument("medicineId") { type = NavType.LongType }),
                            ) { entry ->
                                val medId = entry.arguments?.getLong("medicineId") ?: 0L
                                val medicineVm: MedicineViewModel = viewModel(factory = factory)
                                val detail by medicineVm.observeMedicineDetail(medId).collectAsStateWithLifecycle()
                                val priceHistory by medicineVm.observePriceHistory(medId).collectAsStateWithLifecycle()
                                val catalogState by medicineVm.uiState.collectAsStateWithLifecycle()
                                MedicineDetailScreen(
                                    medicineWithStock = detail,
                                    priceHistory = priceHistory,
                                    shelves = catalogState.shelves,
                                    currencySymbol = catalogState.settings.currencySymbol,
                                    expiryWarningDays = catalogState.settings.expiryWarningDays,
                                    defaultLowStockThreshold = catalogState.settings.defaultLowStockThreshold,
                                    onBack = { navController.popBackStack() },
                                    onSaveMedicine = { med, reason, initQty, initUnitCost ->
                                        medicineVm.saveMedicine(med, reason, initQty, initUnitCost)
                                    },
                                    onDeleteMedicine = { med ->
                                        medicineVm.deleteMedicine(med) { navController.popBackStack() }
                                    },
                                    onAddBatch = medicineVm::addBatch,
                                )
                            }

                            composable(PharmacyRoutes.SALES) {
                                val salesVm: SalesViewModel = viewModel(factory = factory)
                                val state by salesVm.uiState.collectAsStateWithLifecycle()
                                SalesScreen(
                                    uiState = state,
                                    onSearchQueryChange = salesVm::onSearchQueryChange,
                                    onCategoryChange = salesVm::onCategoryChange,
                                    onAddToCart = salesVm::addToCart,
                                    onDecrementFromCart = salesVm::decrementFromCart,
                                    onRemoveFromCart = salesVm::removeFromCart,
                                    onClearCart = salesVm::clearCart,
                                    onDiscountChange = salesVm::onDiscountChange,
                                    onPaymentMethodChange = salesVm::onPaymentMethodChange,
                                    onCustomerNoteChange = salesVm::onCustomerNoteChange,
                                    onCompleteCheckout = salesVm::completeCheckout,
                                    onDismissError = salesVm::dismissError,
                                    onDismissReceipt = salesVm::dismissReceipt,
                                )
                            }

                            composable(
                                route = "${PharmacyRoutes.INVENTORY}?tab={tab}",
                                arguments = listOf(
                                    navArgument("tab") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                ),
                            ) { entry ->
                                val inventoryVm: InventoryViewModel = viewModel(factory = factory)
                                val tabArg = entry.arguments?.getString("tab")
                                LaunchedEffect(tabArg) {
                                    if (tabArg == "ALERTS") {
                                        inventoryVm.selectTab(InventoryTab.ALERTS)
                                    }
                                }
                                val state by inventoryVm.uiState.collectAsStateWithLifecycle()
                                InventoryScreen(
                                    uiState = state,
                                    onSelectTab = inventoryVm::selectTab,
                                    onSearchQueryChange = inventoryVm::onSearchQueryChange,
                                    onSaveBatch = inventoryVm::saveBatch,
                                    onAdjustBatchQty = inventoryVm::adjustBatchQuantity,
                                    onWriteOffExpired = inventoryVm::writeOffExpiredBatch,
                                    onSaveShelf = inventoryVm::saveShelf,
                                    onDeleteShelf = inventoryVm::deleteShelf,
                                )
                            }

                            composable(PharmacyRoutes.REPORTS) {
                                val reportsVm: ReportsViewModel = viewModel(factory = factory)
                                val state by reportsVm.uiState.collectAsStateWithLifecycle()
                                ReportsScreen(
                                    uiState = state,
                                    onSelectPeriod = reportsVm::selectPeriod,
                                )
                            }

                            composable(PharmacyRoutes.SETTINGS) {
                                val settingsVm: SettingsViewModel = viewModel(factory = factory)
                                val currentSettings by settingsVm.settingsState.collectAsStateWithLifecycle()
                                val statusMessage by settingsVm.statusMessage.collectAsStateWithLifecycle()
                                SettingsScreen(
                                    settings = currentSettings,
                                    isOnline = isOnline,
                                    statusMessage = statusMessage,
                                    onBack = { navController.popBackStack() },
                                    onUpdateSettings = settingsVm::updateSettings,
                                    onSetLanguage = settingsVm::setLanguage,
                                    onSetOwnerPin = settingsVm::setOwnerPin,
                                    onClearAllData = settingsVm::clearAllData,
                                    onRestoreSampleData = settingsVm::restoreSampleData,
                                    onBuildCsvExport = settingsVm::buildCsvExportContent,
                                    onExportSuccess = settingsVm::notifyExportSuccess,
                                    onClearStatusMessage = settingsVm::clearStatusMessage,
                                    onLockNow = { unlockedInSession = false },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (settings.ownerPinEnabled && !unlockedInSession) {
            OwnerLockScreen(
                expectedPin = settings.ownerPin.ifBlank { "1234" },
                storeName = settings.storeName.ifBlank { strings.appTitle },
                onUnlocked = { unlockedInSession = true },
            )
        }
    }
}

@Composable
private fun OwnerLockScreen(
    expectedPin: String,
    storeName: String,
    onUnlocked: () -> Unit,
) {
    val strings = appStrings()
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = strings.unlockTitle,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Text(
                    text = storeName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = strings.unlockTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { input ->
                        pinInput = input.filter { it.isDigit() }.take(6)
                        errorMsg = null
                    },
                    label = { Text(strings.ownerPinLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("owner_unlock_pin_input"),
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        if (pinInput == expectedPin) {
                            onUnlocked()
                        } else {
                            errorMsg = strings.wrongPinMsg
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("owner_unlock_button"),
                ) {
                    Text(strings.unlockBtn)
                }
            }
        }
    }
}
