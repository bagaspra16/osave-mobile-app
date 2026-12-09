-- O!Save StoreOps & SmartShop - Supabase PostgreSQL Schema
-- Run this in your Supabase SQL Editor

-- 1. Users profile table (linked to auth.users or standalone)
CREATE TABLE IF NOT EXISTS public.users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    uid TEXT UNIQUE NOT NULL,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL DEFAULT 'OsaveDefault#26',
    role TEXT NOT NULL DEFAULT 'customer' CHECK (role IN ('customer', 'staff')),
    branch TEXT NOT NULL DEFAULT 'O!Save Melati - Bandung',
    member_type TEXT NOT NULL DEFAULT 'Regular Member',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. Products table
CREATE TABLE IF NOT EXISTS public.products (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    unit_size TEXT NOT NULL,
    category TEXT NOT NULL,
    aisle TEXT NOT NULL,
    price BIGINT NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    alternative_product_id TEXT,
    barcode TEXT UNIQUE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- (Existing project? Run this once to add the barcode column)
ALTER TABLE public.products ADD COLUMN IF NOT EXISTS barcode TEXT UNIQUE;

-- 3. Orders table
CREATE TABLE IF NOT EXISTS public.orders (
    order_id TEXT PRIMARY KEY,
    customer_id TEXT NOT NULL,
    customer_name TEXT NOT NULL,
    fulfillment_type TEXT NOT NULL DEFAULT 'Store Pickup / Cashier',
    items JSONB NOT NULL DEFAULT '[]'::jsonb,
    total_amount BIGINT NOT NULL DEFAULT 0,
    status TEXT NOT NULL DEFAULT 'READY_TO_SCAN',
    visit_rating INTEGER DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Daily Reports table
CREATE TABLE IF NOT EXISTS public.daily_reports (
    id TEXT PRIMARY KEY,
    staff_name TEXT NOT NULL,
    date TEXT NOT NULL,
    shift TEXT NOT NULL,
    estimated_revenue BIGINT NOT NULL DEFAULT 0,
    notes TEXT,
    sop_checked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Reorders table
CREATE TABLE IF NOT EXISTS public.reorders (
    id TEXT PRIMARY KEY,
    product_id TEXT NOT NULL,
    product_name TEXT NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,
    status TEXT NOT NULL DEFAULT 'Pending',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Issue Tickets table
CREATE TABLE IF NOT EXISTS public.issue_tickets (
    id TEXT PRIMARY KEY,
    reporter_name TEXT NOT NULL,
    reporter_role TEXT NOT NULL,
    issue_type TEXT NOT NULL,
    description TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable Row Level Security (permissive for demo; tighten for production)
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.daily_reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reorders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.issue_tickets ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow all access to users" ON public.users FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow all access to products" ON public.products FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow all access to orders" ON public.orders FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow all access to daily_reports" ON public.daily_reports FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow all access to reorders" ON public.reorders FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow all access to issue_tickets" ON public.issue_tickets FOR ALL USING (true) WITH CHECK (true);

-- Seed 15 realistic O!Save products matching the Figma prototype
INSERT INTO public.products (id, name, unit_size, category, aisle, price, stock, alternative_product_id) VALUES
('prod_01', 'White rice', '5 kg', 'Staples', 'Aisle 01', 72000, 24, NULL),
('prod_02', 'Cooking oil', '1 L', 'Staples', 'Aisle 01', 18000, 30, NULL),
('prod_03', 'Instant noodles', '85 g', 'Staples', 'Aisle 01', 3000, 120, NULL),
('prod_04', 'Medium eggs', '6-pack', 'Staples', 'Aisle 01', 16000, 0, 'prod_05'),
('prod_05', 'Large eggs', '10-pack', 'Staples', 'Aisle 01', 28000, 15, NULL),
('prod_06', 'Granulated sugar', '1 kg', 'Staples', 'Aisle 01', 17500, 18, NULL),
('prod_07', 'Mineral water', '1.5 L', 'Snacks & Drinks', 'Aisle 02', 5000, 45, NULL),
('prod_08', 'Sweetened tea', '350 ml', 'Snacks & Drinks', 'Aisle 02', 4000, 36, NULL),
('prod_09', 'Potato chips', '68 g', 'Snacks & Drinks', 'Aisle 02', 9500, 22, NULL),
('prod_10', 'Marie biscuits', '200 g', 'Snacks & Drinks', 'Aisle 02', 11000, 3, NULL),
('prod_11', 'Dishwashing liquid', '650 ml', 'Household', 'Aisle 03', 14000, 19, NULL),
('prod_12', 'Laundry detergent', '800 g', 'Household', 'Aisle 03', 19500, 4, NULL),
('prod_13', 'Floor cleaner', '780 ml', 'Household', 'Aisle 03', 15000, 14, NULL),
('prod_14', 'Bath soap', '4-pack', 'Personal Care', 'Aisle 04', 16500, 25, NULL),
('prod_15', 'Toothpaste', '190 g', 'Personal Care', 'Aisle 04', 13000, 2, NULL)
ON CONFLICT (id) DO NOTHING;

-- Pre-registered Staff account profile
INSERT INTO public.users (uid, name, email, password, role, branch, member_type) VALUES
('staff_001', 'Budi Santoso (Staff)', 'staf@osave.id', 'OsaveStaff2026!', 'staff', 'O!Save Melati - Bandung', 'Store Staff')
ON CONFLICT (email) DO NOTHING;

-- Demo barcodes (EAN-13) so the scanner can be tested. Replace with real product barcodes.
UPDATE public.products SET barcode = '8999000000016' WHERE id = 'prod_01' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000023' WHERE id = 'prod_02' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000030' WHERE id = 'prod_03' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000047' WHERE id = 'prod_04' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000054' WHERE id = 'prod_05' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000061' WHERE id = 'prod_06' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000078' WHERE id = 'prod_07' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000085' WHERE id = 'prod_08' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000092' WHERE id = 'prod_09' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000108' WHERE id = 'prod_10' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000115' WHERE id = 'prod_11' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000122' WHERE id = 'prod_12' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000139' WHERE id = 'prod_13' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000146' WHERE id = 'prod_14' AND barcode IS NULL;
UPDATE public.products SET barcode = '8999000000153' WHERE id = 'prod_15' AND barcode IS NULL;
