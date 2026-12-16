package com.example.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
interface AppStrings {
    val languageCode: String
    val appTitle: String
    val offlineCounterSubtitle: String
    // Bottom Navigation
    val navHome: String
    val navCatalog: String
    val navSales: String
    val navStock: String
    val navReports: String
    // Dashboard
    val skusTracked: String
    val fefoCounterReady: String
    val fefoHeroSubtitle: String
    val newSale: String
    val stockAction: String
    val todaysSales: String
    val billsTodaySuffix: String
    val todaysProfit: String
    val estimatedMargin: String
    val stockValuation: String
    val validRetailStock: String
    val activeAlerts: String
    val expiredLabel: String
    val lowLabel: String
    val soldOutLabel: String
    val urgentExpiryAlerts: String
    val viewAll: String
    val noExpiryAlertsDesc: String
    val lowStockWatchlist: String
    val catalogLabel: String
    val noLowStockDesc: String
    val recentCounterBills: String
    val openPos: String
    val emptyPharmacyTitle: String
    val emptyPharmacyDesc: String
    val addFirstMedicine: String
    val totalUnitsTracked: String
    // Stock Health & Expiry Badges
    val soldOutBadge: String
    val lowStockBadge: String
    val inStockSuffix: String
    val expiredBadge: String
    val expiringSoonBadge: String
    val validBadge: String
    val daysLeftSuffix: String
    val expInPrefix: String
    // Categories & Units
    val allLabel: String
    val catTablet: String
    val catCapsule: String
    val catSyrup: String
    val catInjection: String
    val catOther: String
    val filterLowStock: String
    val filterSoldOut: String
    val filterExpiring: String
    val filterRxOnly: String
    val unitBox: String
    val unitBoxes: String
    val unitStrip: String
    val unitStrips: String
    val unitPiece: String
    val unitPieces: String
    val unitTablet: String
    val unitTablets: String
    val unitCapsule: String
    val unitCapsules: String
    val unitBottle: String
    val unitBottles: String
    val unitVial: String
    val unitVials: String
    val unitTube: String
    val unitTubes: String
    val unitInhaler: String
    val unitInhalers: String
    val unitPack: String
    val unitPacks: String
    // Catalog
    val medicineCatalogTitle: String
    val formulationsShownSuffix: String
    val searchCatalogPlaceholder: String
    val noMatchingMedicinesTitle: String
    val noMatchingMedicinesDesc: String
    val addMedicine: String
    val editMedicine: String
    val rackPrefix: String
    val noRack: String
    val sortName: String
    val sortStockLow: String
    val sortPriceLow: String
    val sortExpiry: String
    // Forms & Detail
    val brandNameLabel: String
    val genericNameLabel: String
    val companyLabel: String
    val categoryLabel: String
    val stockUnitLabel: String
    val rackNumberLabel: String
    val sellingPriceLabel: String
    val minStockLabel: String
    val priceChangeReasonLabel: String
    val barcodeLabel: String
    val shelfLocationLabel: String
    val unassignedLabel: String
    val requiresRxLabel: String
    val saveLabel: String
    val cancelLabel: String
    val deleteLabel: String
    val backLabel: String
    val receiveBatch: String
    val batchesSectionTitle: String
    val noBatchesDesc: String
    val priceHistoryTitle: String
    val noPriceHistoryDesc: String
    val batchNumberLabel: String
    val quantityLabel: String
    val costPerUnitLabel: String
    val batchSellingPriceLabel: String
    val supplierLabel: String
    val addBatchLabel: String
    // Sales (POS)
    val counterBillingTitle: String
    val fefoEnabledSubtitle: String
    val newBillTab: String
    val billHistoryTab: String
    val searchSalesPlaceholder: String
    val noMedicinesSalesTitle: String
    val noMedicinesSalesDesc: String
    val addToBill: String
    val reviewAndBill: String
    val checkoutSummary: String
    val clearCart: String
    val discountLabel: String
    val customerNoteLabel: String
    val paymentMethodLabel: String
    val cashLabel: String
    val cardLabel: String
    val mobilePayLabel: String
    val subtotalLabel: String
    val totalPayableLabel: String
    val completeSaleBtn: String
    val processingLabel: String
    val billPrefix: String
    val totalPaidLabel: String
    val doneLabel: String
    val shareLabel: String
    val noBillsTitle: String
    val noBillsDesc: String
    // Inventory
    val stockAndShelvesTitle: String
    val tabAlerts: String
    val tabBatches: String
    val tabShelves: String
    val searchBatchPlaceholder: String
    val noAlertsTitle: String
    val noAlertsDesc: String
    val noBatchesTitle: String
    val noBatchesEmptyDesc: String
    val noShelvesTitle: String
    val noShelvesDesc: String
    val addShelf: String
    val editShelf: String
    val writeOffLabel: String
    // Reports
    val reportsTitle: String
    val reportsSubtitle: String
    val periodToday: String
    val period7Days: String
    val period30Days: String
    val periodAllTime: String
    val revenueLabel: String
    val grossProfitLabel: String
    val marginSuffix: String
    val unitsDispensedLabel: String
    val expiryAtRiskLabel: String
    val dailyChartTitle: String
    val topSellingTitle: String
    val noSalesPeriodTitle: String
    val noSalesPeriodDesc: String
    val recentPriceHistoryTitle: String
    // Settings
    val settingsTitle: String
    val storeAndAlertsTitle: String
    val pharmacyNameLabel: String
    val currencyLabel: String
    val expiryAlertDaysLabel: String
    val savePreferencesBtn: String
    val languageSectionTitle: String
    val languageBengali: String
    val languageEnglish: String
    val appearanceTitle: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val backupDataTitle: String
    val exportCsvBtn: String
    val restoreSampleBtn: String
    val clearAllDataBtn: String
    val clearConfirmTitle: String
    val clearConfirmDesc: String
    val clearAllConfirmBtn: String
    // Pack & Network & Owner Access
    val unitsPerBoxLabel: String
    val piecesPerUnitLabel: String
    val onlineLabel: String
    val offlineReadyLabel: String
    val ownerAccessTitle: String
    val ownerPinEnabledLabel: String
    val ownerPinLabel: String
    val unlockTitle: String
    val unlockBtn: String
    val wrongPinMsg: String
    // Dynamic Add / Edit Medicine Fields
    val syrupNameLabel: String
    val capsuleNameLabel: String
    val tabletNameLabel: String
    val injectionNameLabel: String
    val activeIngredientLabel: String
    val strengthLabel: String
    val strengthUnitLabel: String
    val customStrengthUnitLabel: String
    val bottleVolumeLabel: String
    val vialVolumeLabel: String
    val packageSizeLabel: String
    val customVolumeSizeLabel: String
    val dosageFormLabel: String
    val customDosageFormLabel: String
    val formCream: String
    val formOintment: String
    val formDrops: String
    val formInhaler: String
    val formCustom: String
    val capsulesPerStripLabel: String
    val tabletsPerStripLabel: String
    val stripsPerBoxLabel: String
    val totalBoxesLabel: String
    val totalBottlesLabel: String
    val totalVialsLabel: String
    val totalPackagesLabel: String
    val purchasePriceLabel: String
    val purchasePricePerBottleLabel: String
    val purchasePricePerBoxLabel: String
    val purchasePricePerVialLabel: String
    val sellingPricePerBottleLabel: String
    val sellingPricePerCapsuleLabel: String
    val sellingPricePerPieceLabel: String
    val sellingPricePerVialLabel: String
    val sellingPricePerUnitLabel: String
    val calculatedStockPrefix: String
    val currentStockPrefix: String
    val editStockNote: String
    val unitCostHintPrefix: String
    val requiredFieldsHint: String
    val customOptionLabel: String
    val sectionCategoryTitle: String
    val sectionBasicInfoTitle: String
    val sectionStrengthPackTitle: String
    val sectionPricingStockTitle: String
    val sectionShelfMetaTitle: String
    val concentrationLabel: String
    val concentrationOptionalLabel: String
    val concentrationUnitLabel: String
    val customConcentrationUnitLabel: String
    val bottleSizeLabel: String
    val totalStockLabel: String
    val specificationsTitle: String
    val plainStrengthLabel: String
    val plainConcentrationLabel: String
    val plainCapsulesPerStrip: String
    val plainTabletsPerStrip: String
    val plainStripsPerBox: String
    val plainTotalBottles: String
}

object BengaliStrings : AppStrings {
    override val languageCode = "bn"
    override val appTitle = "এসকে ফার্মেসি"
    override val offlineCounterSubtitle = "অফলাইন ফার্মেসি কাউন্টার"
    override val navHome = "হোম"
    override val navCatalog = "ওষুধ"
    override val navSales = "বিক্রি"
    override val navStock = "স্টক"
    override val navReports = "রিপোর্ট"
    override val skusTracked = "টি ওষুধ তালিকাভুক্ত"
    override val fefoCounterReady = "FEFO কাউন্টার প্রস্তুত"
    override val fefoHeroSubtitle = "প্রতিটি বিলে স্বয়ংক্রিয়ভাবে নিকটতম মেয়াদের ব্যাচ থেকে স্টক কাটা হবে।"
    override val newSale = "নতুন বিক্রি"
    override val stockAction = "স্টক"
    override val todaysSales = "আজকের বিক্রি"
    override val billsTodaySuffix = "টি বিল আজ"
    override val todaysProfit = "আজকের লাভ"
    override val estimatedMargin = "আনুমানিক মুনাফা"
    override val stockValuation = "স্টক মূল্য"
    override val validRetailStock = "বৈধ খুচরা স্টক"
    override val activeAlerts = "সতর্কতা"
    override val expiredLabel = "মেয়াদোত্তীর্ণ"
    override val lowLabel = "কম স্টক"
    override val soldOutLabel = "স্টক শেষ"
    override val urgentExpiryAlerts = "জরুরি মেয়াদ সতর্কতা"
    override val viewAll = "সব দেখুন"
    override val noExpiryAlertsDesc = "সব সক্রিয় ব্যাচের মেয়াদ নিরাপদ সীমার মধ্যে রয়েছে।"
    override val lowStockWatchlist = "কম ও শেষ স্টক তালিকা"
    override val catalogLabel = "তালিকা"
    override val noLowStockDesc = "সব ওষুধ পর্যাপ্ত পরিমাণে স্টকে আছে।"
    override val recentCounterBills = "সাম্প্রতিক বিল"
    override val openPos = "কাউন্টার খুলুন"
    override val emptyPharmacyTitle = "আপনার ফার্মেসির র‍্যাক খালি"
    override val emptyPharmacyDesc = "ওষুধ যোগ করুন অথবা সেটিংস থেকে নমুনা ডেটা ফিরিয়ে আনুন।"
    override val addFirstMedicine = "প্রথম ওষুধ যোগ করুন"
    override val totalUnitsTracked = "মোট ইউনিট স্টক"
    override val soldOutBadge = "SOLD OUT"
    override val lowStockBadge = "LOW STOCK"
    override val inStockSuffix = "মজুত"
    override val expiredBadge = "মেয়াদোত্তীর্ণ"
    override val expiringSoonBadge = "মেয়াদ শেষ হচ্ছে"
    override val validBadge = "বৈধ"
    override val daysLeftSuffix = "দিন বাকি"
    override val expInPrefix = "মেয়াদ"
    override val allLabel = "সব"
    override val catTablet = "ট্যাবলেট"
    override val catCapsule = "ক্যাপসুল"
    override val catSyrup = "সিরাপ"
    override val catInjection = "ইনজেকশন"
    override val catOther = "অন্যান্য"
    override val filterLowStock = "কম স্টক"
    override val filterSoldOut = "স্টক শেষ"
    override val filterExpiring = "মেয়াদ সতর্কতা"
    override val filterRxOnly = "Rx প্রেসক্রিপশন"
    override val unitBox = "বক্স"
    override val unitBoxes = "বক্স"
    override val unitStrip = "স্ট্রিপ"
    override val unitStrips = "স্ট্রিপ"
    override val unitPiece = "পিস"
    override val unitPieces = "পিস"
    override val unitTablet = "ট্যাবলেট"
    override val unitTablets = "ট্যাবলেট"
    override val unitCapsule = "ক্যাপসুল"
    override val unitCapsules = "ক্যাপসুল"
    override val unitBottle = "বোতল"
    override val unitBottles = "বোতল"
    override val unitVial = "ভায়েল"
    override val unitVials = "ভায়েল"
    override val unitTube = "টিউব"
    override val unitTubes = "টিউব"
    override val unitInhaler = "ইনহেলার"
    override val unitInhalers = "ইনহেলার"
    override val unitPack = "প্যাক"
    override val unitPacks = "প্যাক"
    override val medicineCatalogTitle = "ওষুধের তালিকা"
    override val formulationsShownSuffix = "টি ওষুধ প্রদর্শিত"
    override val searchCatalogPlaceholder = "ওষুধ, জেনেরিক, কোম্পানি বা র‍্যাক খুঁজুন"
    override val noMatchingMedicinesTitle = "কোনো ওষুধ পাওয়া যায়নি"
    override val noMatchingMedicinesDesc = "খোঁজার শব্দ বা ক্যাটাগরি পরিবর্তন করুন, অথবা + চাপুন।"
    override val addMedicine = "নতুন ওষুধ যোগ"
    override val editMedicine = "ওষুধ সম্পাদনা"
    override val rackPrefix = "র‍্যাক"
    override val noRack = "র‍্যাক নেই"
    override val sortName = "নাম (A-Z)"
    override val sortStockLow = "কম স্টক আগে"
    override val sortPriceLow = "কম দাম আগে"
    override val sortExpiry = "নিকটতম মেয়াদ"
    override val brandNameLabel = "ওষুধের নাম *"
    override val genericNameLabel = "জেনেরিক নাম *"
    override val companyLabel = "কোম্পানি *"
    override val categoryLabel = "ক্যাটাগরি"
    override val stockUnitLabel = "স্টক ইউনিট"
    override val rackNumberLabel = "র‍্যাক নম্বর"
    override val sellingPriceLabel = "বিক্রয় মূল্য (৳) *"
    override val minStockLabel = "সর্বনিম্ন স্টক"
    override val priceChangeReasonLabel = "দাম পরিবর্তনের কারণ"
    override val barcodeLabel = "বারকোড / SKU"
    override val shelfLocationLabel = "তাক / শেলফ"
    override val unassignedLabel = "নির্ধারিত নয়"
    override val requiresRxLabel = "প্রেসক্রিপশন প্রয়োজন (Rx)"
    override val saveLabel = "সংরক্ষণ"
    override val cancelLabel = "বাতিল"
    override val deleteLabel = "মুছুন"
    override val backLabel = "ফিরে যান"
    override val receiveBatch = "ব্যাচ যোগ"
    override val batchesSectionTitle = "স্টক ব্যাচ (FEFO ক্রম)"
    override val noBatchesDesc = "এখনো কোনো ব্যাচ যোগ করা হয়নি।"
    override val priceHistoryTitle = "দাম পরিবর্তনের ইতিহাস"
    override val noPriceHistoryDesc = "দাম পরিবর্তনের কোনো তথ্য নেই।"
    override val batchNumberLabel = "ব্যাচ / লট নম্বর *"
    override val quantityLabel = "পরিমাণ *"
    override val costPerUnitLabel = "ক্রয় মূল্য (৳)"
    override val batchSellingPriceLabel = "ব্যাচ বিক্রয় মূল্য (৳)"
    override val supplierLabel = "সরবরাহকারী"
    override val addBatchLabel = "ব্যাচ যুক্ত করুন"
    override val counterBillingTitle = "কাউন্টার বিলিং"
    override val fefoEnabledSubtitle = "FEFO অটো-ডিডাকশন সক্রিয়"
    override val newBillTab = "নতুন বিল"
    override val billHistoryTab = "বিল ইতিহাস"
    override val searchSalesPlaceholder = "বিলের জন্য ওষুধ, জেনেরিক বা কোম্পানি খুঁজুন"
    override val noMedicinesSalesTitle = "কোনো ওষুধ পাওয়া যায়নি"
    override val noMedicinesSalesDesc = "ক্যাটালগ বা স্টকে ওষুধ ও ব্যাচ যোগ করুন।"
    override val addToBill = "যোগ"
    override val reviewAndBill = "বিল দেখুন"
    override val checkoutSummary = "বিল সারসংক্ষেপ"
    override val clearCart = "কার্ট খালি"
    override val discountLabel = "ছাড়"
    override val customerNoteLabel = "ক্রেতা / নোট (ঐচ্ছিক)"
    override val paymentMethodLabel = "পেমেন্ট মাধ্যম"
    override val cashLabel = "নগদ"
    override val cardLabel = "কার্ড"
    override val mobilePayLabel = "বিকাশ / নগদ / কার্ড"
    override val subtotalLabel = "মোট"
    override val totalPayableLabel = "সর্বমোট প্রদেয়"
    override val completeSaleBtn = "বিক্রি সম্পন্ন করুন ও স্টক কাটুন"
    override val processingLabel = "প্রক্রিয়া চলছে..."
    override val billPrefix = "বিল"
    override val totalPaidLabel = "পরিশোধিত"
    override val doneLabel = "সম্পন্ন"
    override val shareLabel = "শেয়ার"
    override val noBillsTitle = "এখনো কোনো বিল নেই"
    override val noBillsDesc = "সম্পন্ন হওয়া কাউন্টার বিলগুলো এখানে দেখা যাবে।"
    override val stockAndShelvesTitle = "স্টক ও র‍্যাক"
    override val tabAlerts = "সতর্কতা"
    override val tabBatches = "সব ব্যাচ"
    override val tabShelves = "র‍্যাক / তাক"
    override val searchBatchPlaceholder = "ওষুধ, ব্যাচ কোড বা র‍্যাক খুঁজুন"
    override val noAlertsTitle = "মেয়াদের কোনো সতর্কতা নেই"
    override val noAlertsDesc = "সব ব্যাচের মেয়াদ নির্ধারিত সীমার চেয়ে বেশি।"
    override val noBatchesTitle = "কোনো ব্যাচ নেই"
    override val noBatchesEmptyDesc = "+ বাটনে চাপ দিয়ে নতুন স্টক ব্যাচ যোগ করুন।"
    override val noShelvesTitle = "কোনো শেলফ/র‍্যাক নেই"
    override val noShelvesDesc = "ওষুধ সাজিয়ে রাখতে র‍্যাক তৈরি করুন।"
    override val addShelf = "নতুন র‍্যাক"
    override val editShelf = "র‍্যাক সম্পাদনা"
    override val writeOffLabel = "বাতিল করুন"
    override val reportsTitle = "রিপোর্ট ও বিশ্লেষণ"
    override val reportsSubtitle = "আয়, মুনাফা ও দাম পরিবর্তনের হিসাব"
    override val periodToday = "আজ"
    override val period7Days = "৭ দিন"
    override val period30Days = "৩০ দিন"
    override val periodAllTime = "সব সময়"
    override val revenueLabel = "মোট বিক্রি"
    override val grossProfitLabel = "মোট লাভ"
    override val marginSuffix = "মার্জিন"
    override val unitsDispensedLabel = "বিক্রিত ইউনিট"
    override val expiryAtRiskLabel = "ঝুঁকিপূর্ণ স্টক"
    override val dailyChartTitle = "দৈনিক বিক্রি ও লাভ"
    override val topSellingTitle = "সর্বাধিক বিক্রিত ওষুধ"
    override val noSalesPeriodTitle = "এই সময়ে কোনো বিক্রি নেই"
    override val noSalesPeriodDesc = "কাউন্টার বিক্রি সম্পন্ন করলে এখানে রিপোর্ট দেখা যাবে।"
    override val recentPriceHistoryTitle = "সাম্প্রতিক দাম পরিবর্তন"
    override val settingsTitle = "ফার্মেসি সেটিংস"
    override val storeAndAlertsTitle = "দোকান ও সতর্কতা সেটিংস"
    override val pharmacyNameLabel = "ফার্মেসির নাম"
    override val currencyLabel = "মুদ্রা"
    override val expiryAlertDaysLabel = "মেয়াদ সতর্কতা (দিন)"
    override val savePreferencesBtn = "সেটিংস সংরক্ষণ করুন"
    override val languageSectionTitle = "ভাষা / Language"
    override val languageBengali = "বাংলা"
    override val languageEnglish = "English"
    override val appearanceTitle = "থিম"
    override val themeSystem = "সিস্টেম"
    override val themeLight = "লাইট"
    override val themeDark = "ডার্ক"
    override val backupDataTitle = "ব্যাকআপ ও ডেটা"
    override val exportCsvBtn = "CSV রিপোর্ট এক্সপোর্ট"
    override val restoreSampleBtn = "নমুনা ডেটা ফিরিয়ে আনুন"
    override val clearAllDataBtn = "সব ডেটা মুছে ফেলুন"
    override val clearConfirmTitle = "সব ডেটা মুছে ফেলবেন?"
    override val clearConfirmDesc = "এটি ডিভাইস থেকে সব র‍্যাক, ওষুধ, ব্যাচ, দামের ইতিহাস এবং বিক্রির তথ্য মুছে ফেলবে।"
    override val clearAllConfirmBtn = "সব মুছুন"
    override val unitsPerBoxLabel = "প্রতি বক্সে স্ট্রিপ/ইউনিট"
    override val piecesPerUnitLabel = "প্রতি ইউনিটে পিস / ml"
    override val onlineLabel = "অনলাইন"
    override val offlineReadyLabel = "অফলাইন প্রস্তুত"
    override val ownerAccessTitle = "মালিকের নিরাপত্তা (Owner Access)"
    override val ownerPinEnabledLabel = "অ্যাপ খোলার সময় পিন লক চালু করুন"
    override val ownerPinLabel = "মালিকের ৪-সংখ্যার পিন"
    override val unlockTitle = "এসকে ফার্মেসি — মালিক লক"
    override val unlockBtn = "আনলক করুন"
    override val wrongPinMsg = "ভুল পিন! আবার চেষ্টা করুন।"
    override val syrupNameLabel = "সিরাপের নাম *"
    override val capsuleNameLabel = "ক্যাপসুলের নাম *"
    override val tabletNameLabel = "ট্যাবলেটের নাম *"
    override val injectionNameLabel = "ইনজেকশনের নাম *"
    override val activeIngredientLabel = "মূল উপাদান (Active Ingredient) *"
    override val strengthLabel = "শক্তি / মাত্রা (Strength) *"
    override val strengthUnitLabel = "একক (Unit) *"
    override val customStrengthUnitLabel = "কাস্টম একক *"
    override val bottleVolumeLabel = "বোতলের পরিমাণ *"
    override val vialVolumeLabel = "ভায়েল / অ্যাম্পুল পরিমাণ *"
    override val packageSizeLabel = "প্যাকেজ সাইজ *"
    override val customVolumeSizeLabel = "কাস্টম পরিমাণ / সাইজ *"
    override val dosageFormLabel = "ডোজের ধরন *"
    override val customDosageFormLabel = "কাস্টম ডোজের ধরন *"
    override val formCream = "ক্রিম"
    override val formOintment = "অয়েন্টমেন্ট"
    override val formDrops = "ড্রপস"
    override val formInhaler = "ইনহেলার"
    override val formCustom = "কাস্টম"
    override val capsulesPerStripLabel = "প্রতি স্ট্রিপে ক্যাপসুল *"
    override val tabletsPerStripLabel = "প্রতি স্ট্রিপে ট্যাবলেট *"
    override val stripsPerBoxLabel = "প্রতি বক্সে স্ট্রিপ *"
    override val totalBoxesLabel = "মোট বক্স *"
    override val totalBottlesLabel = "মোট বোতল *"
    override val totalVialsLabel = "মোট ভায়েল *"
    override val totalPackagesLabel = "মোট সংখ্যা / প্যাকেজ *"
    override val purchasePriceLabel = "ক্রয় মূল্য (৳)"
    override val purchasePricePerBottleLabel = "প্রতি বোতলের ক্রয় মূল্য (৳)"
    override val purchasePricePerBoxLabel = "প্রতি বক্সের ক্রয় মূল্য (৳)"
    override val purchasePricePerVialLabel = "প্রতি ভায়েলের ক্রয় মূল্য (৳)"
    override val sellingPricePerBottleLabel = "প্রতি বোতলের বিক্রয় মূল্য (৳) *"
    override val sellingPricePerCapsuleLabel = "প্রতি ক্যাপসুলের বিক্রয় মূল্য (৳) *"
    override val sellingPricePerPieceLabel = "প্রতি পিসের বিক্রয় মূল্য (৳) *"
    override val sellingPricePerVialLabel = "প্রতি ভায়েলের বিক্রয় মূল্য (৳) *"
    override val sellingPricePerUnitLabel = "প্রতি ইউনিট বিক্রয় মূল্য (৳) *"
    override val calculatedStockPrefix = "হিসাবকৃত মোট স্টক"
    override val currentStockPrefix = "বর্তমান ব্যাচ স্টক"
    override val editStockNote = "বিদ্যমান ব্যাচ ও বিক্রির তথ্য অপরিবর্তিত থাকবে"
    override val unitCostHintPrefix = "প্রতি ইউনিট ক্রয় খরচ"
    override val requiredFieldsHint = "তারকা (*) চিহ্নিত প্রয়োজনীয় ঘরগুলো সঠিকভাবে পূরণ করুন"
    override val customOptionLabel = "কাস্টম"
    override val sectionCategoryTitle = "১. ক্যাটাগরি ও ডোজের ধরন"
    override val sectionBasicInfoTitle = "২. ওষুধের পরিচিতি"
    override val sectionStrengthPackTitle = "৩. শক্তি, ঘনমাত্রা ও প্যাক সাইজ"
    override val sectionPricingStockTitle = "৪. মূল্য ও স্টক"
    override val sectionShelfMetaTitle = "৫. কোম্পানি, র‍্যাক ও নিরাপত্তা"
    override val concentrationLabel = "ঘনমাত্রা (Concentration) *"
    override val concentrationOptionalLabel = "ঘনমাত্রা (প্রযোজ্য ক্ষেত্রে)"
    override val concentrationUnitLabel = "ঘনমাত্রার একক"
    override val customConcentrationUnitLabel = "কাস্টম ঘনমাত্রার একক *"
    override val bottleSizeLabel = "বোতলের সাইজ"
    override val totalStockLabel = "মোট স্টক"
    override val specificationsTitle = "ওষুধের বিস্তারিত তথ্য"
    override val plainStrengthLabel = "শক্তি / মাত্রা"
    override val plainConcentrationLabel = "ঘনমাত্রা"
    override val plainCapsulesPerStrip = "প্রতি স্ট্রিপে ক্যাপসুল"
    override val plainTabletsPerStrip = "প্রতি স্ট্রিপে ট্যাবলেট"
    override val plainStripsPerBox = "প্রতি বক্সে স্ট্রিপ"
    override val plainTotalBottles = "মোট বোতল"
}

object EnglishStrings : AppStrings {
    override val languageCode = "en"
    override val appTitle = "SK Pharmacy"
    override val offlineCounterSubtitle = "Offline Pharmacy Counter"
    override val navHome = "Home"
    override val navCatalog = "Catalog"
    override val navSales = "Sales"
    override val navStock = "Stock"
    override val navReports = "Reports"
    override val skusTracked = "Medicines Tracked"
    override val fefoCounterReady = "FEFO Counter Ready"
    override val fefoHeroSubtitle = "Automatic earliest-expiry batch deduction on every counter bill."
    override val newSale = "New Sale"
    override val stockAction = "Stock"
    override val todaysSales = "Today's Sales"
    override val billsTodaySuffix = "bills today"
    override val todaysProfit = "Today's Profit"
    override val estimatedMargin = "Estimated margin"
    override val stockValuation = "Stock Value"
    override val validRetailStock = "Valid retail stock"
    override val activeAlerts = "Active Alerts"
    override val expiredLabel = "expired"
    override val lowLabel = "low"
    override val soldOutLabel = "sold out"
    override val urgentExpiryAlerts = "Urgent Expiry Alerts"
    override val viewAll = "View All"
    override val noExpiryAlertsDesc = "All active batches are comfortably within shelf life."
    override val lowStockWatchlist = "Low & Sold-Out Stock"
    override val catalogLabel = "Catalog"
    override val noLowStockDesc = "Every medicine is above its minimum reorder threshold."
    override val recentCounterBills = "Recent Counter Bills"
    override val openPos = "Open POS"
    override val emptyPharmacyTitle = "Your pharmacy shelves are empty"
    override val emptyPharmacyDesc = "Add medicines to your catalog or restore sample pharmacy data in Settings."
    override val addFirstMedicine = "Add First Medicine"
    override val totalUnitsTracked = "Total Stock Units"
    override val soldOutBadge = "SOLD OUT"
    override val lowStockBadge = "LOW STOCK"
    override val inStockSuffix = "in stock"
    override val expiredBadge = "Expired"
    override val expiringSoonBadge = "Expiring Soon"
    override val validBadge = "Valid"
    override val daysLeftSuffix = "d left"
    override val expInPrefix = "Exp in"
    override val allLabel = "All"
    override val catTablet = "Tablet"
    override val catCapsule = "Capsule"
    override val catSyrup = "Syrup"
    override val catInjection = "Injection"
    override val catOther = "Other"
    override val filterLowStock = "Low Stock"
    override val filterSoldOut = "Sold Out"
    override val filterExpiring = "Expiring"
    override val filterRxOnly = "Rx Only"
    override val unitBox = "Box"
    override val unitBoxes = "boxes"
    override val unitStrip = "Strip"
    override val unitStrips = "strips"
    override val unitPiece = "Piece"
    override val unitPieces = "pieces"
    override val unitTablet = "tablet"
    override val unitTablets = "tablets"
    override val unitCapsule = "capsule"
    override val unitCapsules = "capsules"
    override val unitBottle = "Bottle"
    override val unitBottles = "bottles"
    override val unitVial = "Vial"
    override val unitVials = "vials"
    override val unitTube = "Tube"
    override val unitTubes = "tubes"
    override val unitInhaler = "Inhaler"
    override val unitInhalers = "inhalers"
    override val unitPack = "Pack"
    override val unitPacks = "packs"
    override val medicineCatalogTitle = "Medicine Catalog"
    override val formulationsShownSuffix = "medicines shown"
    override val searchCatalogPlaceholder = "Search name, generic, company, or rack"
    override val noMatchingMedicinesTitle = "No matching medicines"
    override val noMatchingMedicinesDesc = "Adjust your search or category chips, or tap + to add a medicine."
    override val addMedicine = "Add Medicine"
    override val editMedicine = "Edit Medicine"
    override val rackPrefix = "Rack"
    override val noRack = "No Rack"
    override val sortName = "Name A–Z"
    override val sortStockLow = "Low Stock First"
    override val sortPriceLow = "Lowest Price"
    override val sortExpiry = "Nearest Expiry"
    override val brandNameLabel = "Medicine Name *"
    override val genericNameLabel = "Generic Name *"
    override val companyLabel = "Company *"
    override val categoryLabel = "Category"
    override val stockUnitLabel = "Stock Unit"
    override val rackNumberLabel = "Rack Number"
    override val sellingPriceLabel = "Selling Price (৳) *"
    override val minStockLabel = "Min Stock"
    override val priceChangeReasonLabel = "Price Change Reason"
    override val barcodeLabel = "Barcode / SKU"
    override val shelfLocationLabel = "Shelf / Rack"
    override val unassignedLabel = "Unassigned"
    override val requiresRxLabel = "Requires Prescription (Rx)"
    override val saveLabel = "Save"
    override val cancelLabel = "Cancel"
    override val deleteLabel = "Delete"
    override val backLabel = "Back"
    override val receiveBatch = "Receive Batch"
    override val batchesSectionTitle = "Stock Batches (FEFO Order)"
    override val noBatchesDesc = "No stock batches recorded yet."
    override val priceHistoryTitle = "Price History Audit"
    override val noPriceHistoryDesc = "No price revisions logged."
    override val batchNumberLabel = "Batch / Lot Code *"
    override val quantityLabel = "Quantity *"
    override val costPerUnitLabel = "Cost / Unit (৳)"
    override val batchSellingPriceLabel = "Batch Selling Price (৳)"
    override val supplierLabel = "Supplier / Distributor"
    override val addBatchLabel = "Add Batch"
    override val counterBillingTitle = "Counter Billing"
    override val fefoEnabledSubtitle = "FEFO auto-deduction enabled"
    override val newBillTab = "New Bill"
    override val billHistoryTab = "Bill History"
    override val searchSalesPlaceholder = "Search medicine, generic, company, or rack"
    override val noMedicinesSalesTitle = "No medicines available"
    override val noMedicinesSalesDesc = "Add medicines and valid batches in Catalog or Stock to bill customers."
    override val addToBill = "Add"
    override val reviewAndBill = "Review & Bill"
    override val checkoutSummary = "Checkout Summary"
    override val clearCart = "Clear Cart"
    override val discountLabel = "Discount"
    override val customerNoteLabel = "Customer / Rx Note (optional)"
    override val paymentMethodLabel = "Payment Method"
    override val cashLabel = "Cash"
    override val cardLabel = "Card"
    override val mobilePayLabel = "bKash / Nagad / Card"
    override val subtotalLabel = "Subtotal"
    override val totalPayableLabel = "Total Payable"
    override val completeSaleBtn = "Complete Sale & Deduct Stock"
    override val processingLabel = "Processing..."
    override val billPrefix = "Bill"
    override val totalPaidLabel = "Total Paid"
    override val doneLabel = "Done"
    override val shareLabel = "Share"
    override val noBillsTitle = "No bills recorded yet"
    override val noBillsDesc = "Completed counter bills will appear here."
    override val stockAndShelvesTitle = "Stock & Racks"
    override val tabAlerts = "Alerts"
    override val tabBatches = "Batches"
    override val tabShelves = "Racks"
    override val searchBatchPlaceholder = "Search medicine, batch, or rack"
    override val noAlertsTitle = "No expiry alerts"
    override val noAlertsDesc = "No expired or soon-to-expire batches match your threshold."
    override val noBatchesTitle = "No batches logged"
    override val noBatchesEmptyDesc = "Receive a new stock batch using the + button."
    override val noShelvesTitle = "No racks configured"
    override val noShelvesDesc = "Create racks like R-01 or Cold Chain to organize medicines."
    override val addShelf = "Add Rack"
    override val editShelf = "Edit Rack"
    override val writeOffLabel = "Write Off"
    override val reportsTitle = "Reports & Audit"
    override val reportsSubtitle = "Revenue, margins & price revisions"
    override val periodToday = "Today"
    override val period7Days = "7 Days"
    override val period30Days = "30 Days"
    override val periodAllTime = "All Time"
    override val revenueLabel = "Revenue"
    override val grossProfitLabel = "Gross Profit"
    override val marginSuffix = "margin"
    override val unitsDispensedLabel = "Units Dispensed"
    override val expiryAtRiskLabel = "Expiry At-Risk"
    override val dailyChartTitle = "Daily Revenue vs Profit"
    override val topSellingTitle = "Top Selling Medicines"
    override val noSalesPeriodTitle = "No sales in this period"
    override val noSalesPeriodDesc = "Complete counter sales to view top-performing medicines."
    override val recentPriceHistoryTitle = "Recent Price History"
    override val settingsTitle = "Pharmacy Settings"
    override val storeAndAlertsTitle = "Store & Alert Thresholds"
    override val pharmacyNameLabel = "Pharmacy Name"
    override val currencyLabel = "Currency"
    override val expiryAlertDaysLabel = "Expiry Alert (days)"
    override val savePreferencesBtn = "Save Store Preferences"
    override val languageSectionTitle = "Language / ভাষা"
    override val languageBengali = "বাংলা"
    override val languageEnglish = "English"
    override val appearanceTitle = "Appearance"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val backupDataTitle = "Backup & Data"
    override val exportCsvBtn = "Export Inventory & Sales CSV"
    override val restoreSampleBtn = "Restore Sample Pharmacy Catalog"
    override val clearAllDataBtn = "Clear All Data for Live Store Entry"
    override val clearConfirmTitle = "Clear all pharmacy data?"
    override val clearConfirmDesc = "This deletes all racks, medicines, batches, price history, and sales records from this device."
    override val clearAllConfirmBtn = "Clear All"
    override val unitsPerBoxLabel = "Units / Box"
    override val piecesPerUnitLabel = "Pieces / Unit (or ml)"
    override val onlineLabel = "Online"
    override val offlineReadyLabel = "Offline Ready"
    override val ownerAccessTitle = "Owner Access Lock"
    override val ownerPinEnabledLabel = "Require Owner PIN on launch"
    override val ownerPinLabel = "Owner 4-Digit PIN"
    override val unlockTitle = "SK Pharmacy — Owner Lock"
    override val unlockBtn = "Unlock"
    override val wrongPinMsg = "Incorrect PIN. Try again."
    override val syrupNameLabel = "Syrup Name *"
    override val capsuleNameLabel = "Capsule Name *"
    override val tabletNameLabel = "Tablet Name *"
    override val injectionNameLabel = "Injection Name *"
    override val activeIngredientLabel = "Active Ingredient *"
    override val strengthLabel = "Strength *"
    override val strengthUnitLabel = "Unit *"
    override val customStrengthUnitLabel = "Custom Unit *"
    override val bottleVolumeLabel = "Bottle Volume *"
    override val vialVolumeLabel = "Vial / Ampoule Volume *"
    override val packageSizeLabel = "Package Size *"
    override val customVolumeSizeLabel = "Custom Volume / Size *"
    override val dosageFormLabel = "Dosage Form *"
    override val customDosageFormLabel = "Custom Dosage Form *"
    override val formCream = "Cream"
    override val formOintment = "Ointment"
    override val formDrops = "Drops"
    override val formInhaler = "Inhaler"
    override val formCustom = "Custom"
    override val capsulesPerStripLabel = "Capsules / Strip *"
    override val tabletsPerStripLabel = "Tablets / Strip *"
    override val stripsPerBoxLabel = "Strips / Box *"
    override val totalBoxesLabel = "Total Boxes *"
    override val totalBottlesLabel = "Total Bottles *"
    override val totalVialsLabel = "Total Vials *"
    override val totalPackagesLabel = "Total Units / Packages *"
    override val purchasePriceLabel = "Purchase Price (৳)"
    override val purchasePricePerBottleLabel = "Purchase Price / Bottle (৳)"
    override val purchasePricePerBoxLabel = "Purchase Price / Box (৳)"
    override val purchasePricePerVialLabel = "Purchase Price / Vial (৳)"
    override val sellingPricePerBottleLabel = "Selling Price / Bottle (৳) *"
    override val sellingPricePerCapsuleLabel = "Selling Price / Capsule (৳) *"
    override val sellingPricePerPieceLabel = "Selling Price / Piece (৳) *"
    override val sellingPricePerVialLabel = "Selling Price / Vial (৳) *"
    override val sellingPricePerUnitLabel = "Selling Price / Unit (৳) *"
    override val calculatedStockPrefix = "Calculated Total Stock"
    override val currentStockPrefix = "Current Batch Stock"
    override val editStockNote = "Existing batches & sales records stay intact"
    override val unitCostHintPrefix = "Est. Cost / Unit"
    override val requiredFieldsHint = "Please complete all required (*) fields with valid values"
    override val customOptionLabel = "Custom"
    override val sectionCategoryTitle = "1. Category & Dosage Form"
    override val sectionBasicInfoTitle = "2. Medicine Information"
    override val sectionStrengthPackTitle = "3. Strength, Concentration & Pack Size"
    override val sectionPricingStockTitle = "4. Pricing & Stock"
    override val sectionShelfMetaTitle = "5. Manufacturer, Rack & Safety"
    override val concentrationLabel = "Concentration *"
    override val concentrationOptionalLabel = "Concentration (if applicable)"
    override val concentrationUnitLabel = "Concentration Unit"
    override val customConcentrationUnitLabel = "Custom Concentration Unit *"
    override val bottleSizeLabel = "Bottle size"
    override val totalStockLabel = "Total stock"
    override val specificationsTitle = "Medicine Specifications"
    override val plainStrengthLabel = "Strength"
    override val plainConcentrationLabel = "Concentration"
    override val plainCapsulesPerStrip = "Capsules per strip"
    override val plainTabletsPerStrip = "Tablets per strip"
    override val plainStripsPerBox = "Strips per box"
    override val plainTotalBottles = "Total bottles"
}

fun stringsForLanguage(languageCode: String): AppStrings =
    if (languageCode == "en") EnglishStrings else BengaliStrings

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { BengaliStrings }

@Composable
fun appStrings(): AppStrings = LocalAppStrings.current
