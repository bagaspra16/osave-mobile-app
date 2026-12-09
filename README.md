# O!Save StoreOps & SmartShop

A native Android application (Java, XML Views, Min SDK 24) built for **PT O!Save Indonesia** (using **O!Save Melati** as the reference store). The app bridges the in-store customer shopping experience (**SmartShop**) with daily store operations (**StoreOps**) in real time, powered by **Supabase (PostgreSQL)**.

---

## 1. Overview & Business Context

### Problem Statement
Neighborhood discount grocery stores like **PT O!Save Indonesia** face two everyday operational challenges:
1. **Customers:** Shoppers often do not know up-to-date Rp prices, aisle locations, or real-time stock availability before or during a store visit, and face slow checkout queues.
2. **Store Staff:** Staff still rely on paper-based shift reports, manual monthly stock checks, and ad-hoc restock requests to the Distribution Center (DC).

### Proposed Solution
O!Save StoreOps & SmartShop unifies both sides into a single Android application:
* **Customer Side (`SmartShop`):** Enables shoppers to browse real-time Rp prices, aisle numbers, and stock status, discover automatic alternatives when an item is out of stock, compare products side-by-side, build a **Shopping Card** with a scannable **QR Code** for faster cashier checkout, and submit a post-visit rating.
* **Staff Side (`StoreOps`):** Digitizes daily store workflows—verifying customer QR orders (which automatically deducts product stock), managing inventory (CRUD), running Quick Stock Opname, submitting Daily Shift Reports, requesting DC Reorders for low-stock items, and logging IT/price issue tickets.

---

## 2. Key Features

### Customer (`SmartShop`)
* **Welcome & Unified Auth:** Branded welcome screen (`#BE1920` Value Red), unified login, and a 5-component customer registration form with branch selection and customer type (*Regular Member* / *Warung Owner*).
* **Home & Categories:** Real-time product search, daily promo banner, 2x2 category shortcuts, and numbered category browsing (`01 Staples`, `02 Snacks & Drinks`, `03 Household`, `04 Personal Care`).
* **Product Detail & Out-of-Stock Alternative:** Displays Rp price, unit size, aisle location, and an automatic Soft Pink alternative recommendation card when `stock == 0`.
* **Compare Products:** Side-by-side `AlertDialog` comparing prices and stock availability across items.
* **Shopping Card & QR Checkout:** Quantity steppers (`- 1 +`), fulfillment toggle (`Store Pickup / Cashier` vs `Delivery`), ZXing QR Code generation from `order_id`, and a 1–5 visit rating bar.
* **Store Info & Ask Staff:** Store hours, address, 3-step shopping guide, direct store call (`ACTION_DIAL`), and `? Ask staff` issue ticketing via WhatsApp/Share or Email.

### Staff (`StoreOps`)
* **Staff Dashboard:** Live counters for pending QR orders (`READY_TO_SCAN`) and low-stock items (`stock < 5`).
* **QR Order Verification:** Lists incoming customer orders and completes them at the cashier while automatically deducting purchased quantities from Supabase `products`.
* **Inventory CRUD & Quick Stock Opname:** Add, edit, or delete products, and run stock opname (`variance = physicalStock - systemStock`).
* **Daily Shift Report & History:** Submit shift reports with date, shift selection, estimated revenue, DC delivery notes, and FIFO SOP confirmation, plus view historical report details.
* **DC Reorder & Issue Tickets:** Request restocks for low-stock items and submit IT/price discrepancy tickets.

---

## 3. Technical Architecture

* **Platform & Language:** Android Native (Java 17, XML Views, `minSdk 24`, `targetSdk 34`).
* **UI/UX Design System:** Built around the **O!Save Mini Design System** (`#BE1920` Value Red, `#691218` Deep Red, `#FAEBEB` Soft Pink, `#FAF7F1` Warm White, `#262626` Charcoal) with 12–16dp rounded cards and 44dp+ touch targets.
* **Backend & Database (Supabase):**
  * Uses **Supabase PostgreSQL** with 6 core tables (`users`, `products`, `orders`, `daily_reports`, `reorders`, `issue_tickets`) defined in `supabase_schema.sql`.
  * Accessed via REST API using `OkHttp` and `Gson` in `SupabaseClient.java`, with an automatic local demo fallback if Supabase credentials are not yet configured.
* **Local Storage:** `SharedPreferences` (`SessionManager.java`) persists login sessions, user roles (`customer` / `staff`), selected branch, and the active Shopping Card.
* **Third-Party Library:** `ZXing Android Embedded` (`com.journeyapps:zxing-android-embedded:4.3.0`) for generating QR codes.

---

## 4. Getting Started

1. **Set Up Supabase Database:**
   * Open the **SQL Editor** in your Supabase project.
   * Run the contents of `supabase_schema.sql` to create all tables, RLS policies, 15 seeded O!Save products, and the pre-registered staff account (`staf@osave.id`).
2. **Configure Environment:**
   * Ensure `SUPABASE_URL` and `SUPABASE_ANON_KEY` are set in `app/build.gradle`.
3. **Run in Android Studio:**
   * Open the project folder in **Android Studio**.
   * Click **Sync Project with Gradle Files**, select an Android emulator or physical device, and click **Run**.
