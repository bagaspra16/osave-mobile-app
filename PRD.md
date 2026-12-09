# Product Requirements Document (PRD): O!Save StoreOps & SmartShop

**Version:** 2.0 (Figma-Aligned)  
**Platform:** Android Native (Java, XML Views, Min SDK 24)  
**Backend & Database:** Firebase Authentication & Cloud Firestore

---

## 1. Project Overview
**O!Save StoreOps** is an Android application built for **PT O!Save Indonesia** (a neighborhood discount grocery chain, using **O!Save Melati** as the main store reference). The app connects the customer shopping flow from our Figma prototype directly with daily store operations in real time.

* **Customer Side (`SmartShop`):** Helps shoppers check up-to-date Rp prices, aisle locations, and stock availability before or during a store visit. It also provides out-of-stock alternatives, quick product comparison, a QR-based Shopping Card for faster checkout at the cashier, and a post-visit rating.
* **Staff Side (`StoreOps`):** Digitizes daily store tasks so staff no longer rely on paper shift reports or manual monthly stock checks. Staff can verify customer QR orders (automatically deducting stock), manage product inventory (CRUD), run Quick Stock Opname, submit Daily Reports, request DC Reorders, and send IT/price issue tickets.

---

## 2. Course Requirements & Syllabus Coverage (Weeks 1–11)
This app implements the required Final Project criteria and topics from the 11-week *Mobile Application Development* course:
1. **UI Layouting & Material Design (Weeks 2 & 5):** `ConstraintLayout`, `LinearLayout`, `ScrollView`, `CardView`, `BottomNavigationView` (4 tabs for Customer), and custom styling (`colors.xml`, `themes.xml`) based on the O!Save Mini Design System.
2. **Intent & Activity Lifecycle (Weeks 3–4):**
   * *Explicit Intents:* Screen navigation and data passing via `Intent.putExtra` (Product Detail, Edit Product, Report Detail, QR Checkout).
   * *Implicit Intents:* Forwarding `? Ask staff` / Issue Tickets to WhatsApp (`ACTION_SEND`), Email (`ACTION_SENDTO`), and emergency IT/Store phone contact (`ACTION_DIAL`).
3. **Mandatory 5-Component Forms (Week 5):** Applied in `RegisterActivity` (Customer) and `DailyReportActivity` (Staff) using: (a) Text Input, (b) Password Input, (c) Selection (`Spinner`), (d) `RadioGroup`/`RadioButton` & `CheckBox`, and (e) `Button`.
4. **Lists, Fragments & Dialogs (Weeks 6–8):** `Fragment`-based bottom navigation, `RecyclerView` with custom adapters (Catalog, Categories, Shopping Card, Report History, Reorder, Order Queue), and `AlertDialog` (Compare Products modal, Quick Stock Opname variance dialog, delete confirmation).
5. **Local Storage & Session Management (Week 9):** `SharedPreferences` (`SessionManager`) to store login sessions, selected branch, and user roles.
6. **Cloud Database Integration (Week 10):** **Firebase Authentication** and **Cloud Firestore** are used so customer shopping cards, QR orders, and staff stock updates stay synced in real time across devices.
7. **Third-Party Library Integration (Week 11):** `ZXing Android Embedded` (`com.journeyapps:zxing-android-embedded:4.3.0`) to generate scannable QR codes from Firestore `orderId` values.

---

## 3. User Roles & Permissions

| Aspect | Role 1: Customer (`role = "customer"`) | Role 2: Store Staff (`role = "staff"`) |
| :--- | :--- | :--- |
| **Account Setup** | Self-registration via `RegisterActivity` (from `01 · Welcome` $\rightarrow$ *Get Started* $\rightarrow$ Login/Register). | Pre-registered in Firebase (`staf@osave.id` / `123456`) to keep internal store features secure. |
| **Main Navigation** | `CustomerMainActivity` with 4-tab `BottomNavigationView`: **Home**, **Categories**, **Card**, **Store** (matching Figma). | `StaffDashboardActivity` with low-stock alerts, pending QR order counter, and full StoreOps menu. |
| **Header Action** | Persistent `? Ask staff` button in the top-right header (opens `IssueTicketActivity` / WhatsApp). | Quick access to Staff Profile, Branch info, and Logout. |
| **Product & Stock Access** | **Read-Only + Cart:** View Rp price, aisle number, stock status, alternatives, Compare modal, and add items to Card. | **Full CRUD + Opname:** Add, edit price/stock/aisle, delete products, and run Quick Stock Opname. |
| **QR Checkout Flow** | Add items to Shopping Card $\rightarrow$ Choose *Store Pickup / Cashier* $\rightarrow$ Show QR Code at cashier $\rightarrow$ Submit 1–5 Visit Rating. | View incoming `READY_TO_SCAN` orders $\rightarrow$ Verify QR/Order ID $\rightarrow$ Complete order (auto-deducts Firestore stock). |

---

## 4. Core Features & App Flow

### Module A: Welcome, Auth & Design System
1. **Welcome / Splash (`WelcomeActivity` — Figma `01 · Welcome`):** Full-red (`#BE1920`) welcome screen (*"O!Save — Good prices. Right next door."*), sample price card (*White rice · 5 kg — Rp72.000*), and **"Get Started"** button. Checks `SessionManager`: active sessions go straight to `CustomerMainActivity` or `StaffDashboardActivity`; new users go to `LoginActivity`.
2. **Unified Login (`LoginActivity`):** Single Email & Password form using `FirebaseAuth`. After login, it reads `role` and `branch` from Firestore `users`, saves them to `SessionManager`, and opens the matching dashboard. Includes a link: *"Don't have an account? Register as Customer"*.
3. **Customer Registration (`RegisterActivity`):** Dedicated to `customer` sign-ups and includes all 5 required form components:
   * **Text Input:** Full Name & Email.
   * **Password Input:** Password (`textPassword`, min. 6 characters).
   * **Selection (`Spinner`):** Nearest Store (*O!Save Melati - Bandung*, *O!Save Cikarang Jababeka*, *O!Save Depok Citayam*).
   * **Radio Button (`RadioGroup`):** Customer Type (*Regular Member* / *Warung Owner*).
   * **CheckBox:** Agreement to *100% Price Guarantee Terms & Conditions*.
   * **Button:** *"Register Now"* (saves user profile with `role: "customer"` to Firestore).
4. **Main Containers:**
   * `CustomerMainActivity`: Hosts the 4-tab `BottomNavigationView` (`HomeFragment`, `CategoriesFragment`, `CardFragment`, `StoreInfoFragment`) and the `? Ask staff` button.
   * `StaffDashboardActivity`: Shows active staff details, real-time count of low-stock items (`stock < 5`), count of pending QR orders (`READY_TO_SCAN`), and Explicit Intent buttons to all Staff features.

### Module B: Customer Shopping, Catalog, CRUD & Opname
1. **Automated Seed Data (`ProductSeeder`):** Populates Firestore `products` with 15 realistic O!Save items matching the Figma examples if the collection is empty (e.g., *White rice 5 kg · Aisle 01 · Rp72.000*, *Cooking oil 1 L · Aisle 01 · Rp18.000*, *Instant noodles 85 g · Aisle 01 · Rp3.000*, *Medium eggs 6-pack · Aisle 01 · Rp16.000 [stock: 0]*, *Large eggs 10-pack · Aisle 01 · Rp28.000 [stock: 15]*).
2. **Home Tab (`HomeFragment` — Figma `02 · Home`):** Shows nearest store header (*O!Save Melati · Open until 22:00*), real-time search bar, red promo banner (*"Stock up. Spend less."*), 2x2 *Shop by category* shortcuts, and *Today's deals* product cards with an **"Add"** button.
3. **Categories Tab (`CategoriesFragment` — Figma `04 · Categories`):** Numbered category list (`01 Staples`, `02 Snacks & Drinks`, `03 Household`, `04 Personal Care`) that opens `ProductListActivity` via `Intent.putExtra("CATEGORY", ...)`.
4. **Product List & Compare (`ProductListActivity` — Figma `05 · Product list` & `Compare products`):**
   * Lists filtered products with Rp price, unit size, aisle label, stock status (`✓ In stock` / `Out of stock`), and **"Add"** (or **"View"** when out of stock).
   * **"Compare"** button in the top-right opens an `AlertDialog` (*Compare products*) showing a side-by-side table of items, prices, stock status, and quick **Add** buttons.
   * *Staff Mode:* When opened from `StaffDashboardActivity`, displays FAB **Add Product**, **Edit**, **Delete**, and **Quick Stock Opname** (`AlertDialog` calculating `variance = physicalStock - systemStock` and updating Firestore).
5. **Product Detail & Alternative (`ProductDetailActivity` — Figma `06 · Product detail`):**
   * Shows product details, Rp price, size/variant chips (e.g., `6-pack` / `10-pack`), and aisle location (`Aisle 01 · Staples`).
   * **Out-of-Stock Alternative:** If `stock == 0` and `alternativeProductId` is set, shows a Soft Pink card (*"AVAILABLE ALTERNATIVE: Large eggs · 10-pack — Rp28.000 · In stock"*) with an **"Add alternative to Card"** button.
6. **Inventory CRUD (`AddEditProductActivity` — Staff Only):** Form to add, edit (price, stock, aisle, category), or delete products with validation to prevent empty or negative inputs.

### Module C: Shopping Card, QR Checkout, Staff Verification & StoreOps
1. **Shopping Card (`CardFragment` — Figma `07 · Card`):**
   * Displays the estimated total in Value Red, selected items with `- 1 +` quantity steppers, a toggle between **`Store Pickup / Cashier`** (No delivery fee) and **`Delivery`**, and a **"Checkout"** button.
2. **QR Checkout & Feedback (`CheckoutQrActivity` — Figma `08 · Checkout & feedback`):**
   * Shows Order Summary, Estimated Total, and a **ZXing QR Code** generated from the Firestore `orderId` (*"Pay with the cashier — Show your Card before you pay. Final total is confirmed in store."*).
   * Saves the order to Firestore `orders` (including the structured `items` array) with `status = "READY_TO_SCAN"`.
   * Includes a *"How was your visit?"* 1–5 rating selector and **"Finish & send feedback"** button to save `visitRating` to the order document.
3. **Staff QR Order Verification (`StaffOrderVerificationActivity`):**
   * Lists incoming customer orders (`status == "READY_TO_SCAN"`). Staff matches the customer's QR/Order ID at the cashier and taps **"Confirm Scan & Complete"**.
   * Updates `status` to `"COMPLETED"` and loops through the order's `items` array to automatically deduct purchased quantities from Firestore `products`.
4. **Digital Daily Report & History (`DailyReportActivity`, `ReportHistoryActivity`, `ReportDetailActivity`):**
   * Staff shift report form (Date, Shift `Spinner`, Estimated Revenue, Midnight DC Delivery Notes, and mandatory SOP `CheckBox` for fresh bread/egg checks).
   * Tapping an item in `ReportHistoryActivity` sends the report data via `Intent.putExtra` to `ReportDetailActivity`.
5. **Daily DC Reorder (`ReorderActivity`):** Queries products with `stock < 5` so staff can submit restock requests to Firestore `reorders` and update statuses (`Pending` $\rightarrow$ `Ordered` $\rightarrow$ `Received`).
6. **Issue & Price Guarantee Ticketing (`IssueTicketActivity`):** Opened from `? Ask staff` (Customer) or Staff Dashboard (Staff). Saves the report to `issue_tickets` and triggers an **Implicit Intent** to WhatsApp (`ACTION_SEND`) or Email (`ACTION_SENDTO`).

### Module D: Store Info, SOP & Quality Assurance
1. **Store Info Tab (`StoreInfoFragment` / `StoreInfoActivity` — Figma `03 · Store info`):**
   * Shows **O!Save Melati** (*12 Melati Street, Bandung*), Open daily `07:00–22:00 · Open now`, store map card, 3-step *"How to shop here"* guide (`01 Find your essentials`, `02 Pay at the checkout`, `03 Pack your own bags`), and an **"Ask staff at the entrance"** button (**Implicit Intent** `ACTION_DIAL` / WhatsApp).
   * When opened by Staff, also shows Distribution Center delivery schedules (*Midnight*, *Same Day*, *Next Day*) and fresh-item FIFO SOP guidelines.
2. **End-to-End QA & Verification:** Covers full flow testing across Customer and Staff roles, empty-input validation checks, and verifying Firestore data persistence before release.

### Module E: Favorites & Order History (Customer)
1. **Favorites:** A ♡ heart on every product card (Home, Product List, Saved) and on `ProductDetailActivity` toggles a product in the customer's favorites. Favorite product IDs are stored per user in `SharedPreferences` (`FavoritesManager`, file `osave_favorites`), so they survive logout and are not shared between accounts on one phone.
2. **Saved screen (`SavedActivity`):** Opened from the **♥ Saved** button in the customer header. A two-tab switch:
   * **Favorites:** Product cards with live price and stock, one-tap **Add**, and **"Add all in-stock favorites to Card"**.
   * **History:** The customer's past orders (newest first) loaded with `getOrdersByCustomer(customerId)`. Each shows order ID, date, status, items and total. **"Rebuy all"** adds every item to the Shopping Card; tapping the order (or **"Choose items"**) opens an `AlertDialog` with checkboxes to rebuy only some items.
3. **Rebuy rules:** Rebuying uses the *current* price and stock, not what was paid before. Out-of-stock or deleted products are skipped and listed in a dialog; quantities are capped at available stock. After a rebuy, **"View Card"** returns to `CustomerMainActivity` on the Card tab.

---

## 5. Firestore Database Structure
* **`users`**: `{ uid: String, name: String, email: String, role: String, branch: String, memberType: String }`
* **`products`**: `{ id: String, name: String, unitSize: String, category: String, aisle: String, price: Number, stock: Number, alternativeProductId: String }`
* **`orders`**: `{ orderId: String, customerId: String, customerName: String, fulfillmentType: String, items: Array<{ productId: String, productName: String, quantity: Number, price: Number }>, totalAmount: Number, status: String, visitRating: Number, createdAt: Timestamp }`
* **`daily_reports`**: `{ id: String, staffName: String, date: String, shift: String, estimatedRevenue: Number, notes: String, sopChecked: Boolean }`
* **`reorders`**: `{ id: String, productId: String, productName: String, quantity: Number, status: String }`
* **`issue_tickets`**: `{ id: String, reporterName: String, reporterRole: String, issueType: String, description: String, timestamp: String }`

---

## 6. UI/UX Design System (Figma Reference)
* **Color Palette (`colors.xml`):**
  * `value_red`: `#BE1920` (Primary buttons, Welcome background, active tab, price text, promo banner)
  * `deep_red`: `#691218` (Status bar, dark accents, low-price badges)
  * `soft_pink`: `#FAEBEB` (Secondary buttons, category badges, out-of-stock/alternative banners)
  * `warm_white`: `#FAF7F1` (Global screen background)
  * `charcoal`: `#262626` (Primary body text and headings)
* **Typography & Spacing:**
  * Sizes: Display `36sp`, Heading `26sp`, Price `24sp` (Bold, Rp Indonesian thousand separator), Body `14sp`, Label `12sp`.
  * Touch targets: Minimum `44dp` height; Spacing scale: `4 / 8 / 12 / 16 / 20 / 24 dp`; Card & button corner radius: `12–16dp`.