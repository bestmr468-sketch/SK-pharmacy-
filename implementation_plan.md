# SK Pharmacy

An offline-first Android pharmacy management app for counter billing, FEFO (First-Expired, First-Out) batch tracking, shelf organization, price history auditing, and daily profitability reports. Designed for fast, reliable counter operations without requiring an internet connection.

### User Review & Critical Decisions

> [!IMPORTANT]
> Your confirmed storage choice and recommended defaults for skipped preferences are captured below. Review and approve to begin building, or request adjustments.

- **Confirmed Decision — Offline On-Device Storage**: All medicines, batches, shelves, price changes, sales transactions, and store settings are stored strictly on-device using Room (SQLite) with reactive Kotlin Flows.
- **Adopted Default — Full Pharmacy Workflow**: Includes fast counter billing with automatic FEFO batch deduction, expiry and low-stock reorder alerts, shelf-level stock management, and price history logs with margin analytics.
- **Adopted Default — Clinical Emerald & Crisp Slate Theme**: Uses a high-legibility clinical emerald primary (`#0F766E`), warm alabaster background (`#F8FAFC`), crisp white elevated surfaces, and semantic status badges (emerald in-stock, amber expiring/low, coral expired/out).
- **Adopted Default — Preloaded Sample Pharmacy Stock**: Ships with realistic sample shelves, medicines, multi-batch expiry dates, and starter sales so you can test billing and alerts immediately, plus a one-tap option in Settings to clear sample data for live store entry.

---

### 1. Overview & Core Concept

- **What It Does**: SK Pharmacy gives community and clinic pharmacies a single-device command center to track medicine catalogs, manage shelf locations, monitor batch expiry dates, run rapid counter sales with automatic batch deduction, audit price revisions, and review revenue/profit reports.
- **Target Audience / Persona**: Independent pharmacists, pharmacy technicians, and counter staff managing daily dispensing and stock replenishment in fast-paced retail or clinic counters.
- **Key Value**: Eliminates expired-stock write-offs and manual ledger errors by automatically selecting the earliest-expiring valid batch at checkout, surfacing urgent restock/expiry alerts on the home dashboard, and preserving an immutable price-change audit trail.

---

### 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Morning Dashboard Check**: Staff open the app to a clean Pharmacy Command Dashboard displaying today's sales summary, total inventory value, urgent **Expiring Soon** (30/60/90 days) and **Low Stock** action cards, and quick shortcuts to **New Sale** and **Add Stock**.
  2. **Catalog & Batch Management (Medicines & Inventory)**: Staff browse or search medicines by brand/generic name, category, or shelf code; inspect multi-batch quantities and expiry timelines; add new medicines, receive new stock batches assigned to specific shelves, or adjust prices (automatically logging a `PriceHistory` entry).
  3. **Counter Checkout (Sales)**: Staff tap medicines to add units to an active cart, review real-time FEFO batch allocation (showing which batch codes and expiry dates will be deducted), apply optional discounts, select payment mode (Cash / Card / UPI), and complete checkout—atomically deducting batch quantities and generating an itemized receipt summary.
  4. **Reports & Store Settings**: Staff inspect revenue, cost-of-goods, gross margin, top-moving medicines, and expiring-stock risk in Reports; configure store name, currency symbol, tax/low-stock/expiry-warning thresholds, dark/light theme, and sample-data reset or CSV export via Android's Storage Access Framework in Settings.

- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Clean, trustworthy **Clinical Apothecary**—calm, spacious, and high-contrast for rapid scanning under bright pharmacy lighting, avoiding cluttered spreadsheet density or generic gray cards.
  - *Color Palette & Mood*:
    - Light mode: Warm Alabaster canvas (`#F7FAF9`), pure crisp cards (`#FFFFFF`), Deep Clinical Emerald primary (`#0F766E`), Mint Tint containers (`#CCFBF1`), Slate Ink text (`#0F172A`), Amber alert (`#D97706`), Crimson expiry alert (`#DC2626`).
    - Dark mode: Deep Slate Navy (`#0B1315`), elevated charcoal cards (`#132024`), Bright Teal accents (`#2DD4BF`).
  - *Typography & Hierarchy*: Local bundled Google Fonts pairing **Plus Jakarta Sans** (headings, drug titles, currency metrics) with **JetBrains Mono** (batch numbers, expiry dates, shelf codes, SKUs, and receipt figures) and **Inter** (dense form labels and body copy) for crisp tabular alignment.
  - *Component Styling & Layout*: Material Design 3 with edge-to-edge system insets, generous `16.dp`–`20.dp` card padding, rounded `16.dp` containers, pill-shaped status chips, adaptive `NavigationBar` (compact phones) / `NavigationRail` (tablets/foldables), custom adaptive app launcher icon, and bespoke header/empty-state illustrations.

- **Interactive Feedback & Motion**:
  - Spring-based expand/collapse transitions for batch lists and cart sheets, haptic/snackbar confirmation on completed sales and price updates, swipe-or-tap quantity steppers (`48.dp` minimum touch targets), and friendly illustrated empty states when filters match zero items.

---

### 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Offline Room Persistence with Transactional Checkout**
  - *Chosen Approach*: Single local Room SQLite database with foreign-key relations (`Shelf` → `Medicine` → `MedicineBatch` → `PriceHistory`, plus `SaleRecord` / `SaleLineItem` and `AppSettings`) and `@Transaction` DAO methods for FEFO stock deduction.
  - *Why*: Guarantees zero-latency counter checkout even with zero connectivity, prevents partial stock deductions on crash, and directly honors the confirmed offline Room requirement.
  - *Alternatives Considered*: Cloud Firestore sync (rejected per user's offline-only selection); plain JSON preferences (insufficient for relational batch/expiry queries and atomic transactions).

- **Decision 2 — Automatic FEFO Batch Deduction at Point of Sale**
  - *Chosen Approach*: During checkout, valid non-expired batches for a medicine are sorted ascending by expiry date (`FEFO`) and deducted sequentially, while displaying the exact batch breakdown in the cart sheet.
  - *Why*: Industry-standard pharmacy practice that minimizes expired inventory waste without slowing down counter staff.
  - *Alternatives Considered*: Manual batch picker for every item (too slow for multi-item counter sales; kept only as an optional inspection/adjustment detail in Inventory).

- **Decision 3 — Type-Safe Navigation & Modular Feature Architecture**
  - *Chosen Approach*: Jetpack Navigation Compose with `@Serializable` routes across 5 primary destinations (**Dashboard**, **Medicines**, **Sales**, **Inventory**, **Reports**) plus **Settings** accessible from the top bar and secondary detail sheets/screens, backed by dedicated ViewModels and a unified `MedicineRepository`.
  - *Why*: Cleanly separates UI state, business rules (FEFO calculator, margin math, expiry classification), and database queries while keeping the existing Gradle `com.example` namespace intact for seamless Android resource generation and a unique `applicationId`.
  - *Alternatives Considered*: Single monolithic screen state (harder to maintain backstack and adaptive tablet layouts).

---

### 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Architecture & Component Diagram**:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        Jetpack Compose UI Layer                         │
│  ┌───────────┐ ┌───────────┐ ┌─────────┐ ┌───────────┐ ┌─────────────┐  │
│  │ Dashboard │ │ Medicines │ │  Sales  │ │ Inventory │ │   Reports   │  │
│  │  Screen   │ │  Catalog  │ │  (POS)  │ │ & Shelves │ │ & Settings  │  │
│  └─────┬─────┘ └─────┬─────┘ └────┬────┘ └─────┬─────┘ └──────┬──────┘  │
└────────┼─────────────┼────────────┼────────────┼──────────────┼─────────┘
         │             │            │            │              │
         ▼             ▼            ▼            ▼              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    ViewModels & StateFlow UI State                      │
│   DashboardVM · MedicineVM · SalesVM · InventoryVM · ReportsVM · SetVM  │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    Domain Logic & MedicineRepository                    │
│   • FEFO Batch Allocator   • Expiry/Low-Stock Classifier                │
│   • Price Audit Logger     • Margin & Daily Sales Aggregator            │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                     Room Local Persistence (SQLite)                     │
│  ┌──────────────┐  ┌─────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ MedicineDao  │  │  BatchDao   │  │   ShelfDao   │  │ Sales/CfgDao │  │
│  └──────────────┘  └─────────────┘  └──────────────┘  └──────────────┘  │
│  Entities: Medicine · MedicineBatch · Shelf · PriceHistory ·            │
│            SaleTransaction · SaleLineItem · AppSettings                 │
└─────────────────────────────────────────────────────────────────────────┘
```

- **Data Model & State**:
  - **Shelf**: `id`, `code` (e.g., `A-01`), `name`, `zone` (OTC, Rx, Cold Chain), `description`.
  - **Medicine**: `id`, `name`, `genericName`, `category`, `dosageForm` (Tablet, Syrup, Capsule, etc.), `unit` (Strip, Bottle, Box), `shelfId` (FK), `currentSellingPrice`, `minStockThreshold`, `barcode`, `requiresPrescription`, `updatedAt`.
  - **MedicineBatch**: `id`, `medicineId` (FK), `batchNumber`, `quantity`, `initialQuantity`, `purchasePrice`, `sellingPrice`, `expiryDateMillis`, `receivedAtMillis`, `supplierName`.
  - **PriceHistory**: `id`, `medicineId` (FK), `oldPrice`, `newPrice`, `reason`, `changedAtMillis`.
  - **SaleTransaction & SaleLineItem**: Persisted completed bills (`invoiceNumber`, `totalAmount`, `discountAmount`, `estimatedCost`, `paymentMethod`, `soldAtMillis`) and itemized batch deductions so Reports reflect real historical revenue and profit.
  - **AppSettings**: Singleton configuration row (`storeName`, `currencySymbol`, `expiryWarningDays`, `defaultLowStockThreshold`, `darkThemeEnabled`, `sampleDataSeeded`).

- **Interactive Component & State Mapping**:
  - **Dashboard**: Reactive `combine` flows compute today's revenue, transaction count, total stock valuation, low-stock count, and expiring/expired batch alerts. Tapping an alert navigates directly to the filtered Inventory or Medicine detail view.
  - **Medicines Catalog**: Search bar + category/shelf filter chips filter reactive `Flow<List<MedicineWithStock>>`. Floating action button opens a validated Add/Edit Medicine modal sheet; editing price automatically inserts a `PriceHistory` row.
  - **Counter Sales (POS)**: Selecting medicines updates an in-memory `CartState` validated against available non-expired stock. Checkout triggers a single atomic Room transaction that deducts quantities across batches in FEFO order, inserts `SaleTransaction` + `SaleLineItem` rows, and opens a printable/shareable receipt summary dialog.
  - **Inventory & Shelves**: Segmented tabs for **Expiring / Alerts**, **All Batches**, and **Shelves**. Users can create/edit shelves, receive new batches (with date picker for expiry and purchase/selling price inputs), or adjust/write-off expired stock.
  - **Reports & Settings**: Reports aggregates persisted `SaleTransaction` + `PriceHistory` + batch valuation across selectable timeframes (Today, 7 Days, 30 Days, All Time) with custom Compose bar/spark charts. Settings persists `AppSettings` immediately to Room, supports resetting or clearing sample data, and exports an inventory/sales CSV report using Android's system document picker (`CreateDocument`, requiring zero storage permissions).
