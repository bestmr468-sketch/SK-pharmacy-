package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.Shelf
import com.example.domain.model.MedicineCategory
import com.example.domain.model.StockUnitType
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.PharmacyFormatters
import com.example.util.appStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicineFormDialog(
    initial: Medicine? = null,
    currentStockUnits: Int = 0,
    shelves: List<Shelf>,
    defaultThreshold: Int,
    onDismiss: () -> Unit,
    onSave: (medicine: Medicine, priceChangeReason: String, initialStockQuantity: Int, initialBatchPurchasePrice: Double) -> Unit,
) {
    val strings = appStrings()
    val isEditMode = initial != null

    fun defaultStrengthUnitFor(cat: String): String = when (cat.lowercase()) {
        "injection" -> "g"
        "other" -> "%"
        else -> "mg"
    }

    fun strengthUnitPresetsFor(cat: String): List<String> = when (cat.lowercase()) {
        "injection" -> listOf("g", "mg", "IU")
        "other" -> listOf("%", "mg/g", "mg/ml", "mcg/puff", "mg")
        else -> listOf("mg", "mcg", "g", "IU")
    }

    fun defaultConcentrationUnitFor(cat: String): String = when (cat.lowercase()) {
        "injection" -> "mg/ml"
        else -> "mg/5 ml"
    }

    fun concentrationUnitPresetsFor(cat: String): List<String> = when (cat.lowercase()) {
        "syrup" -> listOf("mg/5 ml", "mg/ml", "g/5 ml", "mcg/5 ml", "%", "IU/5 ml")
        "injection" -> listOf("mg/ml", "mcg/ml", "IU/ml", "mg/5 ml", "%")
        else -> listOf("mg/5 ml", "mg/ml", "g/5 ml")
    }

    fun volumePresetsFor(cat: String, otherForm: String): List<String> = when (cat.lowercase()) {
        "syrup" -> listOf("60 ml", "100 ml", "200 ml")
        "injection" -> listOf("1 ml", "2 ml", "5 ml", "10 ml")
        "other" -> when (otherForm.lowercase()) {
            "drops" -> listOf("5 ml", "10 ml", "15 ml")
            "inhaler" -> listOf("120 doses", "200 doses", "60 caps")
            else -> listOf("10 g", "15 g", "30 g", "50 g")
        }
        else -> emptyList()
    }

    fun unitForCategory(cat: String, otherForm: String): String = when (cat.lowercase()) {
        "syrup" -> StockUnitType.BOTTLE.rawValue
        "injection" -> StockUnitType.VIAL.rawValue
        "other" -> when (otherForm.lowercase()) {
            "cream", "ointment" -> StockUnitType.TUBE.rawValue
            "drops" -> StockUnitType.BOTTLE.rawValue
            "inhaler" -> StockUnitType.INHALER.rawValue
            else -> StockUnitType.PACK.rawValue
        }
        else -> StockUnitType.PIECE.rawValue
    }

    fun normalizeCat(raw: String?): String = when (raw?.trim()?.lowercase()) {
        "tablet" -> MedicineCategory.TABLET.rawValue
        "capsule" -> MedicineCategory.CAPSULE.rawValue
        "syrup" -> MedicineCategory.SYRUP.rawValue
        "injection" -> MedicineCategory.INJECTION.rawValue
        null -> MedicineCategory.TABLET.rawValue
        else -> MedicineCategory.OTHER.rawValue
    }

    fun formatNumInput(value: Double): String {
        if (value <= 0.0) return ""
        return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
    }

    val initialCategory = remember(initial) { normalizeCat(initial?.category) }
    val otherPresetKeys = remember { listOf("Cream", "Ointment", "Drops", "Inhaler") }

    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var genericName by remember(initial) { mutableStateOf(initial?.genericName ?: "") }
    var company by remember(initial) { mutableStateOf(initial?.company ?: "") }
    var category by remember(initial) { mutableStateOf(initialCategory) }

    // Other dosage form state
    val initialOtherSelection = remember(initial) {
        val rawForm = initial?.dosageForm?.takeIf { it.isNotBlank() } ?: "Cream"
        if (otherPresetKeys.any { it.equals(rawForm, ignoreCase = true) }) {
            otherPresetKeys.first { it.equals(rawForm, ignoreCase = true) }
        } else if (initialCategory == MedicineCategory.OTHER.rawValue) {
            "Custom"
        } else {
            "Cream"
        }
    }
    var selectedOtherForm by remember(initial) { mutableStateOf(initialOtherSelection) }
    var customOtherForm by remember(initial) {
        mutableStateOf(
            if (initialOtherSelection == "Custom") initial?.dosageForm.orEmpty() else ""
        )
    }

    // Strength state (Tablet, Capsule, Injection, Other — never mixed with Syrup bottle volume)
    val initialStrengthVal = remember(initial) {
        if (initialCategory == MedicineCategory.SYRUP.rawValue) "" else initial?.strengthValue.orEmpty()
    }
    var strengthValue by remember(initial) { mutableStateOf(initialStrengthVal) }
    val initialUnitPresets = strengthUnitPresetsFor(initialCategory)
    val initialRawStrengthUnit = if (initialCategory == MedicineCategory.SYRUP.rawValue) {
        defaultStrengthUnitFor(initialCategory)
    } else {
        initial?.strengthUnit?.takeIf { it.isNotBlank() } ?: defaultStrengthUnitFor(initialCategory)
    }
    val initialIsCustomStrengthUnit = initialRawStrengthUnit !in initialUnitPresets
    var selectedStrengthUnit by remember(initial) {
        mutableStateOf(if (initialIsCustomStrengthUnit) "Custom" else initialRawStrengthUnit)
    }
    var customStrengthUnit by remember(initial) {
        mutableStateOf(if (initialIsCustomStrengthUnit) initialRawStrengthUnit else "")
    }

    // Concentration state (Syrup required; Injection optional when applicable — strictly separate from bottle volume)
    val initialConcVal = remember(initial) {
        when {
            initial == null -> ""
            initial.concentrationValue.isNotBlank() -> initial.concentrationValue
            initialCategory == MedicineCategory.SYRUP.rawValue -> initial.strengthValue
            else -> ""
        }
    }
    var concentrationValue by remember(initial) { mutableStateOf(initialConcVal) }
    val initialConcPresets = concentrationUnitPresetsFor(initialCategory)
    val initialRawConcUnit = remember(initial) {
        when {
            initial == null -> defaultConcentrationUnitFor(initialCategory)
            initial.concentrationUnit.isNotBlank() -> initial.concentrationUnit
            initialCategory == MedicineCategory.SYRUP.rawValue && initial.strengthUnit.isNotBlank() -> initial.strengthUnit
            else -> defaultConcentrationUnitFor(initialCategory)
        }
    }
    val initialIsCustomConcUnit = initialRawConcUnit !in initialConcPresets
    var selectedConcUnit by remember(initial) {
        mutableStateOf(if (initialIsCustomConcUnit) "Custom" else initialRawConcUnit)
    }
    var customConcUnit by remember(initial) {
        mutableStateOf(if (initialIsCustomConcUnit) initialRawConcUnit else "")
    }

    // Volume / Package Size state (Syrup bottle volume, Injection vial volume, Other package size)
    val initialEffectiveForm = if (selectedOtherForm == "Custom") customOtherForm else selectedOtherForm
    val initialVolPresets = volumePresetsFor(initialCategory, initialEffectiveForm)
    val initialRawPackageSize = initial?.packageSize?.takeIf { it.isNotBlank() } ?: initialVolPresets.firstOrNull().orEmpty()
    val initialIsCustomPackageSize = initialVolPresets.isNotEmpty() && initialRawPackageSize !in initialVolPresets
    var selectedPackageSize by remember(initial) {
        mutableStateOf(if (initialIsCustomPackageSize) "Custom" else initialRawPackageSize)
    }
    var customPackageSize by remember(initial) {
        mutableStateOf(if (initialIsCustomPackageSize) initialRawPackageSize else "")
    }

    // Strip/Box & Stock counts
    var piecesPerStripText by remember(initial) {
        mutableStateOf((initial?.piecesPerUnit?.coerceAtLeast(1) ?: 10).toString())
    }
    var stripsPerBoxText by remember(initial) {
        mutableStateOf((initial?.unitsPerBox?.coerceAtLeast(1) ?: 10).toString())
    }
    var totalPackagesText by remember(initial, currentStockUnits) {
        val defaultCount = if (initial == null) {
            "1"
        } else if (initialCategory == MedicineCategory.TABLET.rawValue || initialCategory == MedicineCategory.CAPSULE.rawValue) {
            val perBox = (initial.unitsPerBox.coerceAtLeast(1) * initial.piecesPerUnit.coerceAtLeast(1)).coerceAtLeast(1)
            val boxes = if (initial.unit.equals("Box", true)) currentStockUnits
            else if (initial.unit.equals("Strip", true)) currentStockUnits / initial.unitsPerBox.coerceAtLeast(1)
            else currentStockUnits / perBox
            boxes.coerceAtLeast(0).toString()
        } else {
            currentStockUnits.coerceAtLeast(0).toString()
        }
        mutableStateOf(defaultCount)
    }

    // Pricing & metadata
    var purchasePriceText by remember(initial) { mutableStateOf(initial?.let { formatNumInput(it.purchasePrice) } ?: "") }
    var sellingPriceText by remember(initial) { mutableStateOf(initial?.let { formatNumInput(it.currentSellingPrice) } ?: "") }
    var rackNumber by remember(initial) { mutableStateOf(initial?.rackNumber ?: shelves.firstOrNull()?.code ?: "R-01") }
    var thresholdText by remember(initial) { mutableStateOf((initial?.minStockThreshold ?: defaultThreshold).toString()) }
    var barcode by remember(initial) { mutableStateOf(initial?.barcode ?: "") }
    var selectedShelfId by remember(initial) { mutableStateOf(initial?.shelfId ?: shelves.firstOrNull()?.id) }
    var requiresRx by remember(initial) { mutableStateOf(initial?.requiresPrescription ?: false) }
    var priceReason by remember { mutableStateOf("MRP update") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    var strengthMenuExpanded by remember { mutableStateOf(false) }
    var concMenuExpanded by remember { mutableStateOf(false) }
    var volumeMenuExpanded by remember { mutableStateOf(false) }
    var otherFormMenuExpanded by remember { mutableStateOf(false) }
    var shelfMenuExpanded by remember { mutableStateOf(false) }

    val isTabletOrCapsule = category == MedicineCategory.TABLET.rawValue || category == MedicineCategory.CAPSULE.rawValue
    val isSyrup = category == MedicineCategory.SYRUP.rawValue
    val isInjection = category == MedicineCategory.INJECTION.rawValue
    val isOther = category == MedicineCategory.OTHER.rawValue

    val strengthUnitPresets = strengthUnitPresetsFor(category)
    val effectiveStrengthUnit = if (selectedStrengthUnit == "Custom") customStrengthUnit.trim() else selectedStrengthUnit

    val concUnitPresets = concentrationUnitPresetsFor(category)
    val effectiveConcUnit = if (selectedConcUnit == "Custom") customConcUnit.trim() else selectedConcUnit

    val effectiveOtherForm = if (selectedOtherForm == "Custom") customOtherForm.trim() else selectedOtherForm
    val volumePresets = volumePresetsFor(category, effectiveOtherForm)
    val effectivePackageSize = if (isTabletOrCapsule) {
        val strips = (stripsPerBoxText.toIntOrNull() ?: 1).coerceAtLeast(1)
        val pcs = (piecesPerStripText.toIntOrNull() ?: 1).coerceAtLeast(1)
        "$strips × $pcs"
    } else if (selectedPackageSize == "Custom") {
        customPackageSize.trim()
    } else {
        selectedPackageSize.trim()
    }

    val stripsPerBox = stripsPerBoxText.toIntOrNull()
    val piecesPerStrip = piecesPerStripText.toIntOrNull()
    val totalPackages = totalPackagesText.toIntOrNull()
    val parsedPurchasePrice = purchasePriceText.toDoubleOrNull()
    val parsedSellingPrice = sellingPriceText.toDoubleOrNull()

    val calculatedTotalStock = if (isTabletOrCapsule) {
        PharmacyFormatters.calculateTotalPieces(
            totalBoxes = totalPackages ?: 0,
            stripsPerBox = stripsPerBox ?: 1,
            piecesPerStrip = piecesPerStrip ?: 1,
        )
    } else {
        // Syrups track bottles; Injections track vials; Other tracks packages (never tablets/capsules)
        (totalPackages ?: 0).coerceAtLeast(0)
    }

    val targetUnit = if (initial != null && initial.category.equals(category, ignoreCase = true)) {
        initial.unit
    } else {
        unitForCategory(category, effectiveOtherForm)
    }

    val estimatedUnitPurchaseCost = remember(parsedPurchasePrice, isTabletOrCapsule, stripsPerBox, piecesPerStrip) {
        val p = parsedPurchasePrice ?: 0.0
        if (p <= 0.0) 0.0
        else if (isTabletOrCapsule) {
            val perBoxPieces = ((stripsPerBox ?: 1).coerceAtLeast(1) * (piecesPerStrip ?: 1).coerceAtLeast(1)).coerceAtLeast(1)
            p / perBoxPieces
        } else {
            p
        }
    }

    val priceChanged = initial != null && parsedSellingPrice != null && parsedSellingPrice != initial.currentSellingPrice

    val nameValid = name.isNotBlank()
    val genericValid = genericName.isNotBlank()
    val strengthValueValid = isSyrup || strengthValue.isNotBlank()
    val strengthUnitValid = isSyrup || effectiveStrengthUnit.isNotBlank()
    val concentrationValueValid = !isSyrup || concentrationValue.isNotBlank()
    val concentrationUnitValid = if (isSyrup || (isInjection && concentrationValue.isNotBlank())) {
        effectiveConcUnit.isNotBlank()
    } else {
        true
    }
    val otherFormValid = !isOther || effectiveOtherForm.isNotBlank()
    val packageSizeValid = isTabletOrCapsule || effectivePackageSize.isNotBlank()
    val stripsValid = !isTabletOrCapsule || (stripsPerBox != null && stripsPerBox > 0)
    val piecesPerStripValid = !isTabletOrCapsule || (piecesPerStrip != null && piecesPerStrip > 0)
    val totalPackagesValid = isEditMode || (totalPackages != null && totalPackages >= 0)
    val purchaseValid = purchasePriceText.isBlank() || (parsedPurchasePrice != null && parsedPurchasePrice >= 0.0)
    val sellingValid = parsedSellingPrice != null && parsedSellingPrice > 0.0

    val isFormValid = nameValid && genericValid && strengthValueValid && strengthUnitValid &&
        concentrationValueValid && concentrationUnitValid && otherFormValid &&
        packageSizeValid && stripsValid && piecesPerStripValid &&
        totalPackagesValid && purchaseValid && sellingValid

    val dynamicNameLabel = when (category) {
        MedicineCategory.SYRUP.rawValue -> strings.syrupNameLabel
        MedicineCategory.CAPSULE.rawValue -> strings.capsuleNameLabel
        MedicineCategory.TABLET.rawValue -> strings.tabletNameLabel
        MedicineCategory.INJECTION.rawValue -> strings.injectionNameLabel
        else -> strings.brandNameLabel
    }

    val dynamicPurchaseLabel = when (category) {
        MedicineCategory.SYRUP.rawValue -> strings.purchasePricePerBottleLabel
        MedicineCategory.CAPSULE.rawValue, MedicineCategory.TABLET.rawValue -> strings.purchasePricePerBoxLabel
        MedicineCategory.INJECTION.rawValue -> strings.purchasePricePerVialLabel
        else -> strings.purchasePriceLabel
    }

    val dynamicSellingLabel = when (category) {
        MedicineCategory.SYRUP.rawValue -> strings.sellingPricePerBottleLabel
        MedicineCategory.CAPSULE.rawValue -> strings.sellingPricePerCapsuleLabel
        MedicineCategory.TABLET.rawValue -> strings.sellingPricePerPieceLabel
        MedicineCategory.INJECTION.rawValue -> strings.sellingPricePerVialLabel
        else -> strings.sellingPricePerUnitLabel
    }

    fun localizedOtherForm(raw: String): String = when (raw.lowercase()) {
        "cream" -> strings.formCream
        "ointment" -> strings.formOintment
        "drops" -> strings.formDrops
        "inhaler" -> strings.formInhaler
        "custom" -> strings.formCustom
        else -> raw
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp)
                .widthIn(max = 580.dp)
                .heightIn(max = 760.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Pinned Dialog Header
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isEditMode) strings.editMedicine else strings.addMedicine,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusPill(
                            text = PharmacyFormatters.formatCategory(category, strings),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable Form Body
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                ) {
                    val isCompactWidth = maxWidth < 360.dp

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FormSectionHeading(strings.sectionCategoryTitle)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MedicineCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = category.equals(cat.rawValue, ignoreCase = true),
                                    onClick = {
                                        if (!category.equals(cat.rawValue, ignoreCase = true)) {
                                            category = cat.rawValue
                                            val newStrengthPresets = strengthUnitPresetsFor(cat.rawValue)
                                            val defStrengthUnit = defaultStrengthUnitFor(cat.rawValue)
                                            if (selectedStrengthUnit != "Custom") {
                                                selectedStrengthUnit = if (defStrengthUnit in newStrengthPresets) defStrengthUnit else newStrengthPresets.first()
                                            }
                                            val newConcPresets = concentrationUnitPresetsFor(cat.rawValue)
                                            val defConcUnit = defaultConcentrationUnitFor(cat.rawValue)
                                            if (selectedConcUnit != "Custom") {
                                                selectedConcUnit = if (defConcUnit in newConcPresets) defConcUnit else newConcPresets.first()
                                            }
                                            val newVolPresets = volumePresetsFor(cat.rawValue, effectiveOtherForm)
                                            if (newVolPresets.isNotEmpty()) {
                                                selectedPackageSize = newVolPresets.first()
                                                customPackageSize = ""
                                            }
                                            if (cat == MedicineCategory.TABLET || cat == MedicineCategory.CAPSULE) {
                                                if (piecesPerStripText.isBlank() || piecesPerStripText == "1" || piecesPerStripText == "60" || piecesPerStripText == "100") {
                                                    piecesPerStripText = "10"
                                                }
                                                if (stripsPerBoxText.isBlank() || stripsPerBoxText == "1") {
                                                    stripsPerBoxText = "10"
                                                }
                                            }
                                        }
                                    },
                                    label = { Text(PharmacyFormatters.formatCategory(cat.rawValue, strings)) },
                                    modifier = Modifier.testTag("form_cat_${cat.rawValue.lowercase()}"),
                                )
                            }
                        }

                        if (isOther) {
                            ExposedDropdownMenuBox(
                                expanded = otherFormMenuExpanded,
                                onExpandedChange = { otherFormMenuExpanded = !otherFormMenuExpanded },
                            ) {
                                OutlinedTextField(
                                    value = localizedOtherForm(selectedOtherForm),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(strings.dosageFormLabel) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = otherFormMenuExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .testTag("other_dosage_form_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = otherFormMenuExpanded,
                                    onDismissRequest = { otherFormMenuExpanded = false },
                                ) {
                                    (otherPresetKeys + "Custom").forEach { formOption ->
                                        DropdownMenuItem(
                                            text = { Text(localizedOtherForm(formOption)) },
                                            onClick = {
                                                selectedOtherForm = formOption
                                                otherFormMenuExpanded = false
                                                val updatedVols = volumePresetsFor(MedicineCategory.OTHER.rawValue, formOption)
                                                if (updatedVols.isNotEmpty() && selectedPackageSize != "Custom") {
                                                    selectedPackageSize = updatedVols.first()
                                                }
                                            },
                                        )
                                    }
                                }
                            }

                            if (selectedOtherForm == "Custom") {
                                OutlinedTextField(
                                    value = customOtherForm,
                                    onValueChange = { customOtherForm = it },
                                    label = { Text(strings.customDosageFormLabel) },
                                    isError = attemptedSubmit && !otherFormValid,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("custom_dosage_form_input"),
                                )
                            }
                        }

                        FormSectionHeading(strings.sectionBasicInfoTitle)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(dynamicNameLabel) },
                            isError = attemptedSubmit && !nameValid,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("medicine_name_input"),
                        )

                        OutlinedTextField(
                            value = genericName,
                            onValueChange = { genericName = it },
                            label = { Text(strings.activeIngredientLabel) },
                            isError = attemptedSubmit && !genericValid,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("medicine_generic_input"),
                        )

                        FormSectionHeading(strings.sectionStrengthPackTitle)

                        // Strength fields (Tablet, Capsule, Injection, Other — Syrup uses dedicated Concentration below)
                        if (!isSyrup) {
                            ResponsivePairRow(
                                isCompact = isCompactWidth,
                                first = { mod ->
                                    OutlinedTextField(
                                        value = strengthValue,
                                        onValueChange = { strengthValue = it },
                                        label = { Text(strings.strengthLabel) },
                                        placeholder = {
                                            Text(
                                                when {
                                                    category == MedicineCategory.CAPSULE.rawValue -> "250"
                                                    isInjection -> "1"
                                                    isOther -> "0.5"
                                                    else -> "500"
                                                }
                                            )
                                        },
                                        isError = attemptedSubmit && !strengthValueValid,
                                        singleLine = true,
                                        modifier = mod.testTag("medicine_strength_input"),
                                    )
                                },
                                second = { mod ->
                                    ExposedDropdownMenuBox(
                                        expanded = strengthMenuExpanded,
                                        onExpandedChange = { strengthMenuExpanded = !strengthMenuExpanded },
                                        modifier = mod,
                                    ) {
                                        OutlinedTextField(
                                            value = if (selectedStrengthUnit == "Custom") strings.customOptionLabel else selectedStrengthUnit,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(strings.strengthUnitLabel) },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = strengthMenuExpanded) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                .testTag("strength_unit_dropdown"),
                                        )
                                        ExposedDropdownMenu(
                                            expanded = strengthMenuExpanded,
                                            onDismissRequest = { strengthMenuExpanded = false },
                                        ) {
                                            (strengthUnitPresets + "Custom").forEach { unitOpt ->
                                                DropdownMenuItem(
                                                    text = { Text(if (unitOpt == "Custom") strings.customOptionLabel else unitOpt) },
                                                    onClick = {
                                                        selectedStrengthUnit = unitOpt
                                                        strengthMenuExpanded = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                },
                            )

                            if (selectedStrengthUnit == "Custom") {
                                OutlinedTextField(
                                    value = customStrengthUnit,
                                    onValueChange = { customStrengthUnit = it },
                                    label = { Text(strings.customStrengthUnitLabel) },
                                    isError = attemptedSubmit && !strengthUnitValid,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("custom_strength_unit_input"),
                                )
                            }
                        }

                        // Concentration fields (Required for Syrup; optional where applicable for Injection — independent of Bottle/Vial volume)
                        if (isSyrup || isInjection) {
                            ResponsivePairRow(
                                isCompact = isCompactWidth,
                                first = { mod ->
                                    OutlinedTextField(
                                        value = concentrationValue,
                                        onValueChange = { concentrationValue = it },
                                        label = {
                                            Text(
                                                if (isSyrup) strings.concentrationLabel else strings.concentrationOptionalLabel
                                            )
                                        },
                                        placeholder = { Text(if (isSyrup) "125" else "100") },
                                        isError = attemptedSubmit && !concentrationValueValid,
                                        singleLine = true,
                                        modifier = mod.testTag("medicine_concentration_input"),
                                    )
                                },
                                second = { mod ->
                                    ExposedDropdownMenuBox(
                                        expanded = concMenuExpanded,
                                        onExpandedChange = { concMenuExpanded = !concMenuExpanded },
                                        modifier = mod,
                                    ) {
                                        OutlinedTextField(
                                            value = if (selectedConcUnit == "Custom") strings.customOptionLabel else selectedConcUnit,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(strings.concentrationUnitLabel) },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = concMenuExpanded) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                .testTag("concentration_unit_dropdown"),
                                        )
                                        ExposedDropdownMenu(
                                            expanded = concMenuExpanded,
                                            onDismissRequest = { concMenuExpanded = false },
                                        ) {
                                            (concUnitPresets + "Custom").forEach { unitOpt ->
                                                DropdownMenuItem(
                                                    text = { Text(if (unitOpt == "Custom") strings.customOptionLabel else unitOpt) },
                                                    onClick = {
                                                        selectedConcUnit = unitOpt
                                                        concMenuExpanded = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                },
                            )

                            if (selectedConcUnit == "Custom") {
                                OutlinedTextField(
                                    value = customConcUnit,
                                    onValueChange = { customConcUnit = it },
                                    label = { Text(strings.customConcentrationUnitLabel) },
                                    isError = attemptedSubmit && !concentrationUnitValid,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("custom_concentration_unit_input"),
                                )
                            }
                        }

                        // Category-Specific Package Size / Volume & Strip/Box Fields
                        if (isTabletOrCapsule) {
                            ResponsivePairRow(
                                isCompact = isCompactWidth,
                                first = { mod ->
                                    OutlinedTextField(
                                        value = piecesPerStripText,
                                        onValueChange = { piecesPerStripText = it.filter { c -> c.isDigit() } },
                                        label = {
                                            Text(
                                                if (category == MedicineCategory.CAPSULE.rawValue) {
                                                    strings.capsulesPerStripLabel
                                                } else {
                                                    strings.tabletsPerStripLabel
                                                }
                                            )
                                        },
                                        isError = attemptedSubmit && !piecesPerStripValid,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = mod.testTag("pieces_per_strip_input"),
                                    )
                                },
                                second = { mod ->
                                    OutlinedTextField(
                                        value = stripsPerBoxText,
                                        onValueChange = { stripsPerBoxText = it.filter { c -> c.isDigit() } },
                                        label = { Text(strings.stripsPerBoxLabel) },
                                        isError = attemptedSubmit && !stripsValid,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = mod.testTag("strips_per_box_input"),
                                    )
                                },
                            )
                        } else {
                            val volLabel = when {
                                isSyrup -> strings.bottleVolumeLabel
                                isInjection -> strings.vialVolumeLabel
                                else -> strings.packageSizeLabel
                            }
                            ExposedDropdownMenuBox(
                                expanded = volumeMenuExpanded,
                                onExpandedChange = { volumeMenuExpanded = !volumeMenuExpanded },
                            ) {
                                OutlinedTextField(
                                    value = if (selectedPackageSize == "Custom") strings.customOptionLabel else selectedPackageSize,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(volLabel) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = volumeMenuExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .testTag("package_size_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = volumeMenuExpanded,
                                    onDismissRequest = { volumeMenuExpanded = false },
                                ) {
                                    (volumePresets + "Custom").forEach { sizeOption ->
                                        DropdownMenuItem(
                                            text = { Text(if (sizeOption == "Custom") strings.customOptionLabel else sizeOption) },
                                            onClick = {
                                                selectedPackageSize = sizeOption
                                                volumeMenuExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            if (selectedPackageSize == "Custom") {
                                OutlinedTextField(
                                    value = customPackageSize,
                                    onValueChange = { customPackageSize = it },
                                    label = { Text(strings.customVolumeSizeLabel) },
                                    isError = attemptedSubmit && !packageSizeValid,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("custom_package_size_input"),
                                )
                            }
                        }

                        // Total Boxes / Bottles / Vials / Packages (Add mode creates initial batch)
                        val totalCountLabel = when {
                            isTabletOrCapsule -> strings.totalBoxesLabel
                            isSyrup -> strings.totalBottlesLabel
                            isInjection -> strings.totalVialsLabel
                            else -> strings.totalPackagesLabel
                        }

                        if (!isEditMode) {
                            OutlinedTextField(
                                value = totalPackagesText,
                                onValueChange = { totalPackagesText = it.filter { c -> c.isDigit() } },
                                label = { Text(totalCountLabel) },
                                isError = attemptedSubmit && !totalPackagesValid,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("total_packages_input"),
                            )
                        }

                        // Live Auto-Calculated Stock Preview / Current Batch Summary Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isEditMode) {
                                    val currentBreakdown = PharmacyFormatters.formatPackBreakdown(
                                        quantity = currentStockUnits,
                                        rawUnit = targetUnit,
                                        unitsPerBox = stripsPerBox ?: 1,
                                        piecesPerUnit = piecesPerStrip ?: 1,
                                        strings = strings,
                                        packageSize = effectivePackageSize,
                                        category = category,
                                    )
                                    Text(
                                        text = "${strings.currentStockPrefix}: ${PharmacyFormatters.formatStockUnit(currentStockUnits, targetUnit, strings, category)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    if (currentBreakdown.isNotEmpty()) {
                                        Text(
                                            text = currentBreakdown,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                    Text(
                                        text = strings.editStockNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    val previewBreakdown = if (isTabletOrCapsule) {
                                        val boxes = (totalPackages ?: 0).coerceAtLeast(0)
                                        val totalStrips = boxes * (stripsPerBox ?: 1).coerceAtLeast(1)
                                        val pieceWord = if (category == MedicineCategory.CAPSULE.rawValue) {
                                            if (calculatedTotalStock == 1) strings.unitCapsule else strings.unitCapsules
                                        } else {
                                            if (calculatedTotalStock == 1) strings.unitTablet else strings.unitTablets
                                        }
                                        "$calculatedTotalStock $pieceWord ($boxes ${strings.unitBoxes} · $totalStrips ${strings.unitStrips})"
                                    } else {
                                        val baseUnitText = PharmacyFormatters.formatStockUnit(calculatedTotalStock, targetUnit, strings, category)
                                        if (effectivePackageSize.isNotBlank()) "$baseUnitText ($effectivePackageSize)" else baseUnitText
                                    }
                                    Text(
                                        text = "${strings.calculatedStockPrefix}: $previewBreakdown",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.testTag("calculated_stock_preview"),
                                    )
                                    if (estimatedUnitPurchaseCost > 0.0 && isTabletOrCapsule) {
                                        Text(
                                            text = "${strings.unitCostHintPrefix}: ${PharmacyFormatters.formatCurrency(estimatedUnitPurchaseCost)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                        }

                        FormSectionHeading(strings.sectionPricingStockTitle)
                        ResponsivePairRow(
                            isCompact = isCompactWidth,
                            first = { mod ->
                                OutlinedTextField(
                                    value = purchasePriceText,
                                    onValueChange = { purchasePriceText = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text(dynamicPurchaseLabel) },
                                    isError = attemptedSubmit && !purchaseValid,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = mod.testTag("medicine_purchase_price_input"),
                                )
                            },
                            second = { mod ->
                                OutlinedTextField(
                                    value = sellingPriceText,
                                    onValueChange = { sellingPriceText = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text(dynamicSellingLabel) },
                                    isError = attemptedSubmit && !sellingValid,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = mod.testTag("medicine_price_input"),
                                )
                            },
                        )

                        if (priceChanged) {
                            OutlinedTextField(
                                value = priceReason,
                                onValueChange = { priceReason = it },
                                label = { Text(strings.priceChangeReasonLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("price_reason_input"),
                            )
                        }

                        FormSectionHeading(strings.sectionShelfMetaTitle)
                        OutlinedTextField(
                            value = company,
                            onValueChange = { company = it },
                            label = { Text(strings.companyLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("medicine_company_input"),
                        )

                        ResponsivePairRow(
                            isCompact = isCompactWidth,
                            first = { mod ->
                                OutlinedTextField(
                                    value = rackNumber,
                                    onValueChange = { rackNumber = it.uppercase() },
                                    label = { Text(strings.rackNumberLabel) },
                                    singleLine = true,
                                    modifier = mod.testTag("medicine_rack_input"),
                                )
                            },
                            second = { mod ->
                                OutlinedTextField(
                                    value = thresholdText,
                                    onValueChange = { thresholdText = it.filter { c -> c.isDigit() } },
                                    label = { Text(strings.minStockLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = mod,
                                )
                            },
                        )

                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text(strings.barcodeLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        ExposedDropdownMenuBox(
                            expanded = shelfMenuExpanded,
                            onExpandedChange = { shelfMenuExpanded = !shelfMenuExpanded },
                        ) {
                            val selectedShelfLabel = shelves.firstOrNull { it.id == selectedShelfId }
                                ?.let { "${it.code} • ${it.name}" }
                                ?: strings.unassignedLabel
                            OutlinedTextField(
                                value = selectedShelfLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(strings.shelfLocationLabel) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = shelfMenuExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            )
                            ExposedDropdownMenu(
                                expanded = shelfMenuExpanded,
                                onDismissRequest = { shelfMenuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.unassignedLabel) },
                                    onClick = {
                                        selectedShelfId = null
                                        shelfMenuExpanded = false
                                    },
                                )
                                shelves.forEach { shelf ->
                                    DropdownMenuItem(
                                        text = { Text("${shelf.code} • ${shelf.name}") },
                                        onClick = {
                                            selectedShelfId = shelf.id
                                            rackNumber = shelf.code
                                            shelfMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.requiresRxLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = requiresRx,
                                onCheckedChange = { requiresRx = it },
                            )
                        }

                        if (attemptedSubmit && !isFormValid) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = strings.requiredFieldsHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .testTag("medicine_form_validation_error"),
                                )
                            }
                        }
                    }
                }

                // Pinned Bottom Action Bar (Always Accessible)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_medicine_button"),
                    ) {
                        Text(strings.cancelLabel)
                    }
                    Button(
                        onClick = {
                            attemptedSubmit = true
                            if (!isFormValid) return@Button
                            val sellingPrice = parsedSellingPrice
                            val purchasePrice = (parsedPurchasePrice ?: 0.0).coerceAtLeast(0.0)
                            val resolvedDosageForm = if (isOther) effectiveOtherForm else category

                            val (resolvedUnitsPerBox, resolvedPiecesPerUnit) = if (isTabletOrCapsule) {
                                (stripsPerBox ?: 1).coerceAtLeast(1) to (piecesPerStrip ?: 1).coerceAtLeast(1)
                            } else if (isSyrup) {
                                val mlDigits = effectivePackageSize.filter { it.isDigit() }.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                1 to mlDigits
                            } else {
                                1 to 1
                            }

                            val savedStrengthVal = if (isSyrup) "" else strengthValue.trim()
                            val savedStrengthUnit = if (isSyrup) "" else effectiveStrengthUnit
                            val savedConcVal = when {
                                isSyrup -> concentrationValue.trim()
                                isInjection && concentrationValue.isNotBlank() -> concentrationValue.trim()
                                else -> ""
                            }
                            val savedConcUnit = if (savedConcVal.isNotBlank()) effectiveConcUnit else ""

                            val med = Medicine(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                genericName = genericName.trim(),
                                company = company.trim().ifBlank { "General Pharma" },
                                category = category,
                                dosageForm = resolvedDosageForm,
                                unit = targetUnit,
                                unitsPerBox = resolvedUnitsPerBox,
                                piecesPerUnit = resolvedPiecesPerUnit,
                                strengthValue = savedStrengthVal,
                                strengthUnit = savedStrengthUnit,
                                concentrationValue = savedConcVal,
                                concentrationUnit = savedConcUnit,
                                packageSize = effectivePackageSize,
                                purchasePrice = purchasePrice,
                                rackNumber = rackNumber.trim(),
                                shelfId = selectedShelfId,
                                currentSellingPrice = sellingPrice,
                                minStockThreshold = (thresholdText.toIntOrNull() ?: defaultThreshold).coerceAtLeast(0),
                                barcode = barcode.trim(),
                                requiresPrescription = requiresRx,
                            )

                            val initQty = if (isEditMode) 0 else calculatedTotalStock.coerceAtLeast(0)
                            val initUnitCost = if (isEditMode) 0.0 else estimatedUnitPurchaseCost.coerceAtLeast(0.0)

                            onSave(med, priceReason, initQty, initUnitCost)
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("save_medicine_button"),
                    ) {
                        Text(strings.saveLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSectionHeading(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.primaryContainer)
    }
}

@Composable
private fun ResponsivePairRow(
    isCompact: Boolean,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
) {
    if (isCompact) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            first(Modifier.weight(1f))
            second(Modifier.weight(1f))
        }
    }
}
