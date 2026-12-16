package com.example.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AppSettings
import com.example.ui.components.StatusPill
import com.example.ui.theme.PharmacyTheme
import com.example.util.appStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    isOnline: Boolean,
    statusMessage: String?,
    onBack: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetOwnerPin: (Boolean, String) -> Unit,
    onClearAllData: () -> Unit,
    onRestoreSampleData: () -> Unit,
    onBuildCsvExport: suspend () -> String,
    onExportSuccess: () -> Unit,
    onClearStatusMessage: () -> Unit,
    onLockNow: () -> Unit,
) {
    val strings = appStrings()
    val semColors = PharmacyTheme.colors
    var storeName by remember(settings) { mutableStateOf(settings.storeName) }
    var currencySymbol by remember(settings) { mutableStateOf(settings.currencySymbol.ifBlank { "৳" }) }
    var expiryDays by remember(settings) { mutableStateOf(settings.expiryWarningDays.toString()) }
    var lowStockThreshold by remember(settings) { mutableStateOf(settings.defaultLowStockThreshold.toString()) }
    var ownerPin by remember(settings) { mutableStateOf(settings.ownerPin.ifBlank { "1234" }) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = onBuildCsvExport()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csv.toByteArray())
                    }
                }
                onExportSuccess()
            }
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearStatusMessage()
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.clearConfirmTitle) },
            text = { Text(strings.clearConfirmDesc) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(strings.clearAllConfirmBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(strings.cancelLabel) }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.settingsTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel)
                    }
                },
                actions = {
                    StatusPill(
                        text = if (isOnline) strings.onlineLabel else strings.offlineReadyLabel,
                        containerColor = if (isOnline) semColors.successContainer else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (isOnline) semColors.success else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Language Switching Card (Bengali Default / English)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(strings.languageSectionTitle, style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterChip(
                                selected = settings.languageCode == "bn",
                                onClick = { onSetLanguage("bn") },
                                label = { Text(strings.languageBengali) },
                                modifier = Modifier.testTag("lang_chip_bn"),
                            )
                            FilterChip(
                                selected = settings.languageCode == "en",
                                onClick = { onSetLanguage("en") },
                                label = { Text(strings.languageEnglish) },
                                modifier = Modifier.testTag("lang_chip_en"),
                            )
                        }
                    }
                }

                // Store & Alert Thresholds
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(strings.storeAndAlertsTitle, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text(strings.pharmacyNameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth < 380.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = currencySymbol,
                                        onValueChange = { if (it.length <= 4) currencySymbol = it },
                                        label = { Text(strings.currencyLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedTextField(
                                            value = expiryDays,
                                            onValueChange = { expiryDays = it.filter { c -> c.isDigit() } },
                                            label = { Text(strings.expiryAlertDaysLabel) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedTextField(
                                            value = lowStockThreshold,
                                            onValueChange = { lowStockThreshold = it.filter { c -> c.isDigit() } },
                                            label = { Text(strings.minStockLabel) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = currencySymbol,
                                        onValueChange = { if (it.length <= 4) currencySymbol = it },
                                        label = { Text(strings.currencyLabel) },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.8f),
                                    )
                                    OutlinedTextField(
                                        value = expiryDays,
                                        onValueChange = { expiryDays = it.filter { c -> c.isDigit() } },
                                        label = { Text(strings.expiryAlertDaysLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1.1f),
                                    )
                                    OutlinedTextField(
                                        value = lowStockThreshold,
                                        onValueChange = { lowStockThreshold = it.filter { c -> c.isDigit() } },
                                        label = { Text(strings.minStockLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1.1f),
                                    )
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf("৳" to "৳ BDT", "BDT " to "BDT").forEach { (symbol, label) ->
                                FilterChip(
                                    selected = currencySymbol == symbol,
                                    onClick = { currencySymbol = symbol },
                                    label = { Text(label) },
                                )
                            }
                        }
                        Button(
                            onClick = {
                                onUpdateSettings(
                                    settings.copy(
                                        storeName = storeName.trim().ifBlank { "SK Pharmacy" },
                                        currencySymbol = currencySymbol.ifBlank { "৳" },
                                        expiryWarningDays = (expiryDays.toIntOrNull() ?: 60).coerceIn(7, 365),
                                        defaultLowStockThreshold = (lowStockThreshold.toIntOrNull() ?: 15).coerceIn(1, 500),
                                        ownerPinEnabled = settings.ownerPinEnabled,
                                        ownerPin = ownerPin.filter { it.isDigit() }.ifBlank { "1234" },
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_settings_button"),
                        ) {
                            Text(strings.savePreferencesBtn)
                        }
                    }
                }

                // Owner-only Access Lock
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(strings.ownerAccessTitle, style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.ownerPinEnabledLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = settings.ownerPinEnabled,
                                onCheckedChange = { enabled ->
                                    onSetOwnerPin(enabled, ownerPin)
                                },
                                modifier = Modifier.testTag("owner_pin_switch"),
                            )
                        }
                        if (settings.ownerPinEnabled) {
                            OutlinedTextField(
                                value = ownerPin,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(6)
                                    ownerPin = digits
                                },
                                label = { Text(strings.ownerPinLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("owner_pin_input"),
                            )
                            OutlinedButton(
                                onClick = {
                                    onSetOwnerPin(true, ownerPin)
                                    onLockNow()
                                },
                                modifier = Modifier.fillMaxWidth().testTag("lock_now_button"),
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.unlockTitle)
                            }
                        }
                    }
                }

                // Theme Appearance
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(strings.appearanceTitle, style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                "SYSTEM" to strings.themeSystem,
                                "LIGHT" to strings.themeLight,
                                "DARK" to strings.themeDark,
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings.darkThemeMode == mode,
                                    onClick = { onUpdateSettings(settings.copy(darkThemeMode = mode)) },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }

                // Backup & Data
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(strings.backupDataTitle, style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(
                            onClick = { exportLauncher.launch("sk_pharmacy_report.csv") },
                            modifier = Modifier.fillMaxWidth().testTag("export_csv_button"),
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.exportCsvBtn)
                        }
                        OutlinedButton(
                            onClick = onRestoreSampleData,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.restoreSampleBtn)
                        }
                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.DeleteSweep, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.clearAllDataBtn)
                        }
                    }
                }
            }
        }
    }
}
