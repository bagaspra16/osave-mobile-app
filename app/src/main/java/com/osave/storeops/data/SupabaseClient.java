package com.osave.storeops.data;

import android.os.Handler;
import android.os.Looper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.osave.storeops.BuildConfig;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.DailyReport;
import com.osave.storeops.model.IssueTicket;
import com.osave.storeops.model.Order;
import com.osave.storeops.model.Product;
import com.osave.storeops.model.ReorderRequest;
import com.osave.storeops.model.UserProfile;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static SupabaseClient instance;

    private final OkHttpClient http = new OkHttpClient();
    private final Gson gson = new Gson();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Local demo fallback store when SUPABASE_URL is not yet configured
    private final List<Product> demoProducts = new ArrayList<>();
    private final List<UserProfile> demoUsers = new ArrayList<>();
    private final List<Order> demoOrders = new ArrayList<>();
    private final List<DailyReport> demoReports = new ArrayList<>();
    private final List<ReorderRequest> demoReorders = new ArrayList<>();
    private final List<IssueTicket> demoTickets = new ArrayList<>();

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private SupabaseClient() {
        seedDemoData();
    }

    public static synchronized SupabaseClient getInstance() {
        if (instance == null) {
            instance = new SupabaseClient();
        }
        return instance;
    }

    public boolean isDemoMode() {
        return BuildConfig.SUPABASE_URL == null
                || BuildConfig.SUPABASE_URL.contains("YOUR_PROJECT_ID")
                || BuildConfig.SUPABASE_ANON_KEY.contains("YOUR_SUPABASE_ANON_KEY");
    }

    private void seedDemoData() {
        demoUsers.add(new UserProfile("staff_001", "Budi Santoso (Staff)", "staf@osave.id", "staff", "O!Save Melati - Bandung", "Store Staff"));
        demoUsers.add(new UserProfile("cust_001", "Siti Rahma", "siti@gmail.com", "customer", "O!Save Melati - Bandung", "Regular Member"));

        demoProducts.add(new Product("prod_01", "White rice", "5 kg", "Staples", "Aisle 01", 72000, 24, null));
        demoProducts.add(new Product("prod_02", "Cooking oil", "1 L", "Staples", "Aisle 01", 18000, 30, null));
        demoProducts.add(new Product("prod_03", "Instant noodles", "85 g", "Staples", "Aisle 01", 3000, 120, null));
        demoProducts.add(new Product("prod_04", "Medium eggs", "6-pack", "Staples", "Aisle 01", 16000, 0, "prod_05"));
        demoProducts.add(new Product("prod_05", "Large eggs", "10-pack", "Staples", "Aisle 01", 28000, 15, null));
        demoProducts.add(new Product("prod_06", "Granulated sugar", "1 kg", "Staples", "Aisle 01", 17500, 18, null));
        demoProducts.add(new Product("prod_07", "Mineral water", "1.5 L", "Snacks & Drinks", "Aisle 02", 5000, 45, null));
        demoProducts.add(new Product("prod_08", "Sweetened tea", "350 ml", "Snacks & Drinks", "Aisle 02", 4000, 36, null));
        demoProducts.add(new Product("prod_09", "Potato chips", "68 g", "Snacks & Drinks", "Aisle 02", 9500, 22, null));
        demoProducts.add(new Product("prod_10", "Marie biscuits", "200 g", "Snacks & Drinks", "Aisle 02", 11000, 3, null));
        demoProducts.add(new Product("prod_11", "Dishwashing liquid", "650 ml", "Household", "Aisle 03", 14000, 19, null));
        demoProducts.add(new Product("prod_12", "Laundry detergent", "800 g", "Household", "Aisle 03", 19500, 4, null));
        demoProducts.add(new Product("prod_13", "Floor cleaner", "780 ml", "Household", "Aisle 03", 15000, 14, null));
        demoProducts.add(new Product("prod_14", "Bath soap", "4-pack", "Personal Care", "Aisle 04", 16500, 25, null));
        demoProducts.add(new Product("prod_15", "Toothpaste", "190 g", "Personal Care", "Aisle 04", 13000, 2, null));

        demoReports.add(new DailyReport("rep_01", "Budi Santoso (Staff)", "2026-12-07", "Morning (07:00 - 15:00)", 14500000, "Midnight DC delivery arrived on time. Fresh eggs checked.", true));
        demoReorders.add(new ReorderRequest("reo_01", "prod_15", "Toothpaste", 20, "Pending"));
    }

    private <T> void postSuccess(Callback<T> cb, T data) {
        mainHandler.post(() -> cb.onSuccess(data));
    }

    private <T> void postError(Callback<T> cb, String msg) {
        mainHandler.post(() -> cb.onError(msg));
    }

    private Request.Builder baseRequest(String path) {
        return new Request.Builder()
                .url(BuildConfig.SUPABASE_URL + path)
                .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + BuildConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json");
    }

    // --- AUTH ---
    public void login(String email, String password, Callback<UserProfile> cb) {
        if (isDemoMode()) {
            if ("staf@osave.id".equalsIgnoreCase(email.trim()) && "123456".equals(password)) {
                postSuccess(cb, demoUsers.get(0));
                return;
            }
            for (UserProfile u : demoUsers) {
                if (u.email.equalsIgnoreCase(email.trim())) {
                    postSuccess(cb, u);
                    return;
                }
            }
            if (password.length() >= 6) {
                UserProfile guest = new UserProfile(UUID.randomUUID().toString(), email.split("@")[0], email.trim(), "customer", "O!Save Melati - Bandung", "Regular Member");
                demoUsers.add(guest);
                postSuccess(cb, guest);
            } else {
                postError(cb, "Invalid email or password (min 6 chars).");
            }
            return;
        }

        // Real Supabase: query users table by email (and optionally verify via GoTrue)
        try {
            String encoded = URLEncoder.encode(email.trim(), "UTF-8");
            Request req = baseRequest("/rest/v1/users?email=eq." + encoded + "&select=*").get().build();
            http.newCall(req).enqueue(new okhttp3.Callback() {
                @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
                @Override public void onResponse(Call call, Response response) throws IOException {
                    String body = response.body() != null ? response.body().string() : "[]";
                    Type listType = new TypeToken<List<UserProfile>>() {}.getType();
                    List<UserProfile> users = gson.fromJson(body, listType);
                    if (users != null && !users.isEmpty()) {
                        postSuccess(cb, users.get(0));
                    } else {
                        postError(cb, "Account not found. Please register as Customer.");
                    }
                }
            });
        } catch (Exception e) {
            postError(cb, e.getMessage());
        }
    }

    public void registerCustomer(String name, String email, String password, String branch, String memberType, Callback<UserProfile> cb) {
        UserProfile profile = new UserProfile(UUID.randomUUID().toString(), name, email.trim(), "customer", branch, memberType);
        if (isDemoMode()) {
            demoUsers.add(profile);
            postSuccess(cb, profile);
            return;
        }

        RequestBody body = RequestBody.create(gson.toJson(profile), JSON);
        Request req = baseRequest("/rest/v1/users")
                .addHeader("Prefer", "return=representation")
                .post(body)
                .build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    postSuccess(cb, profile);
                } else {
                    postError(cb, "Registration failed: " + response.code());
                }
            }
        });
    }

    // --- PRODUCTS ---
    public void getProducts(String categoryFilter, Callback<List<Product>> cb) {
        if (isDemoMode()) {
            List<Product> result = new ArrayList<>();
            for (Product p : demoProducts) {
                if (categoryFilter == null || categoryFilter.isEmpty() || p.category.equalsIgnoreCase(categoryFilter)) {
                    result.add(p);
                }
            }
            postSuccess(cb, result);
            return;
        }

        String path = "/rest/v1/products?select=*&order=name.asc";
        if (categoryFilter != null && !categoryFilter.isEmpty()) {
            try {
                path = "/rest/v1/products?category=eq." + URLEncoder.encode(categoryFilter, "UTF-8") + "&select=*&order=name.asc";
            } catch (Exception ignored) {}
        }
        Request req = baseRequest(path).get().build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "[]";
                Type listType = new TypeToken<List<Product>>() {}.getType();
                List<Product> list = gson.fromJson(body, listType);
                postSuccess(cb, list != null ? list : Collections.emptyList());
            }
        });
    }

    public void upsertProduct(Product product, Callback<Product> cb) {
        if (product.id == null || product.id.isEmpty()) {
            product.id = "prod_" + System.currentTimeMillis();
        }
        if (isDemoMode()) {
            boolean updated = false;
            for (int i = 0; i < demoProducts.size(); i++) {
                if (demoProducts.get(i).id.equals(product.id)) {
                    demoProducts.set(i, product);
                    updated = true;
                    break;
                }
            }
            if (!updated) demoProducts.add(product);
            postSuccess(cb, product);
            return;
        }

        RequestBody body = RequestBody.create(gson.toJson(product), JSON);
        Request req = baseRequest("/rest/v1/products")
                .addHeader("Prefer", "resolution=merge-duplicates,return=representation")
                .post(body)
                .build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) postSuccess(cb, product);
                else postError(cb, "Failed to save product: " + response.code());
            }
        });
    }

    public void deleteProduct(String productId, Callback<Boolean> cb) {
        if (isDemoMode()) {
            demoProducts.removeIf(p -> p.id.equals(productId));
            postSuccess(cb, true);
            return;
        }
        Request req = baseRequest("/rest/v1/products?id=eq." + productId).delete().build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) postSuccess(cb, true);
                else postError(cb, "Delete failed: " + response.code());
            }
        });
    }

    // --- ORDERS ---
    public void createOrder(Order order, Callback<Order> cb) {
        if (isDemoMode()) {
            demoOrders.add(0, order);
            postSuccess(cb, order);
            return;
        }
        RequestBody body = RequestBody.create(gson.toJson(order), JSON);
        Request req = baseRequest("/rest/v1/orders")
                .addHeader("Prefer", "return=representation")
                .post(body)
                .build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) postSuccess(cb, order);
                else postError(cb, "Order failed: " + response.code());
            }
        });
    }

    public void updateOrderRating(String orderId, int rating, Callback<Boolean> cb) {
        if (isDemoMode()) {
            for (Order o : demoOrders) {
                if (o.orderId.equals(orderId)) o.visitRating = rating;
            }
            postSuccess(cb, true);
            return;
        }
        Map<String, Object> patch = new HashMap<>();
        patch.put("visit_rating", rating);
        RequestBody body = RequestBody.create(gson.toJson(patch), JSON);
        Request req = baseRequest("/rest/v1/orders?order_id=eq." + orderId).patch(body).build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                postSuccess(cb, response.isSuccessful());
            }
        });
    }

    public void getPendingOrders(Callback<List<Order>> cb) {
        if (isDemoMode()) {
            List<Order> pending = new ArrayList<>();
            for (Order o : demoOrders) {
                if ("Pending".equalsIgnoreCase(o.status) || "READY_TO_SCAN".equalsIgnoreCase(o.status)) {
                    pending.add(o);
                }
            }
            postSuccess(cb, pending);
            return;
        }
        Request req = baseRequest("/rest/v1/orders?status=in.(Pending,READY_TO_SCAN)&select=*&order=created_at.desc").get().build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "[]";
                Type listType = new TypeToken<List<Order>>() {}.getType();
                List<Order> list = gson.fromJson(body, listType);
                postSuccess(cb, list != null ? list : Collections.emptyList());
            }
        });
    }

    public void getActiveCustomerOrders(String userId, Callback<List<Order>> cb) {
        if (isDemoMode()) {
            List<Order> active = new ArrayList<>();
            for (Order o : demoOrders) {
                if (userId != null && userId.equals(o.customerId)
                        && ("Pending".equalsIgnoreCase(o.status) || "READY_TO_SCAN".equalsIgnoreCase(o.status))) {
                    active.add(o);
                }
            }
            postSuccess(cb, active);
            return;
        }
        try {
            String encodedUid = URLEncoder.encode(userId != null ? userId : "", "UTF-8");
            String path = "/rest/v1/orders?customer_id=eq." + encodedUid
                    + "&status=in.(Pending,READY_TO_SCAN)&select=*&order=created_at.desc";
            Request req = baseRequest(path).get().build();
            http.newCall(req).enqueue(new okhttp3.Callback() {
                @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
                @Override public void onResponse(Call call, Response response) throws IOException {
                    String body = response.body() != null ? response.body().string() : "[]";
                    Type listType = new TypeToken<List<Order>>() {}.getType();
                    List<Order> list = gson.fromJson(body, listType);
                    postSuccess(cb, list != null ? list : Collections.emptyList());
                }
            });
        } catch (Exception e) {
            postError(cb, e.getMessage());
        }
    }

    public void completeOrderAndDeductStock(Order order, Callback<Boolean> cb) {
        if (isDemoMode()) {
            order.status = "COMPLETED";
            if (order.items != null) {
                for (CartItem item : order.items) {
                    for (Product p : demoProducts) {
                        if (p.id.equals(item.productId)) {
                            p.stock = Math.max(0, p.stock - item.quantity);
                        }
                    }
                }
            }
            postSuccess(cb, true);
            return;
        }
        Map<String, Object> patch = new HashMap<>();
        patch.put("status", "COMPLETED");
        RequestBody body = RequestBody.create(gson.toJson(patch), JSON);
        Request req = baseRequest("/rest/v1/orders?order_id=eq." + order.orderId).patch(body).build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) {
                    // Deduct stock for each item with a single product fetch
                    if (order.items != null && !order.items.isEmpty()) {
                        deductOrderItemsStock(order.items);
                    }
                    postSuccess(cb, true);
                } else {
                    postError(cb, "Failed to complete order: " + response.code());
                }
            }
        });
    }

    private void deductOrderItemsStock(List<CartItem> items) {
        getProducts(null, new Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                Map<String, Product> byId = new HashMap<>();
                for (Product p : products) {
                    byId.put(p.id, p);
                }
                for (CartItem item : items) {
                    Product p = byId.get(item.productId);
                    if (p != null) {
                        p.stock = Math.max(0, p.stock - item.quantity);
                        upsertProduct(p, new Callback<Product>() {
                            @Override public void onSuccess(Product r) {}
                            @Override public void onError(String m) {}
                        });
                    }
                }
            }
            @Override public void onError(String message) {}
        });
    }

    // --- DAILY REPORTS ---
    public void getDailyReports(Callback<List<DailyReport>> cb) {
        if (isDemoMode()) {
            postSuccess(cb, new ArrayList<>(demoReports));
            return;
        }
        Request req = baseRequest("/rest/v1/daily_reports?select=*&order=created_at.desc").get().build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "[]";
                Type listType = new TypeToken<List<DailyReport>>() {}.getType();
                List<DailyReport> list = gson.fromJson(body, listType);
                postSuccess(cb, list != null ? list : Collections.emptyList());
            }
        });
    }

    public void createDailyReport(DailyReport report, Callback<DailyReport> cb) {
        if (isDemoMode()) {
            demoReports.add(0, report);
            postSuccess(cb, report);
            return;
        }
        RequestBody body = RequestBody.create(gson.toJson(report), JSON);
        Request req = baseRequest("/rest/v1/daily_reports").post(body).build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) postSuccess(cb, report);
                else postError(cb, "Failed to save report: " + response.code());
            }
        });
    }

    // --- REORDERS ---
    public void getReorders(Callback<List<ReorderRequest>> cb) {
        if (isDemoMode()) {
            postSuccess(cb, new ArrayList<>(demoReorders));
            return;
        }
        Request req = baseRequest("/rest/v1/reorders?select=*&order=created_at.desc").get().build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "[]";
                Type listType = new TypeToken<List<ReorderRequest>>() {}.getType();
                List<ReorderRequest> list = gson.fromJson(body, listType);
                postSuccess(cb, list != null ? list : Collections.emptyList());
            }
        });
    }

    public void createReorder(ReorderRequest reorder, Callback<ReorderRequest> cb) {
        if (isDemoMode()) {
            demoReorders.add(0, reorder);
            postSuccess(cb, reorder);
            return;
        }
        RequestBody body = RequestBody.create(gson.toJson(reorder), JSON);
        Request req = baseRequest("/rest/v1/reorders").post(body).build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) postSuccess(cb, reorder);
                else postError(cb, "Failed to create reorder");
            }
        });
    }

    public void updateReorderStatus(String reorderId, String newStatus, Callback<Boolean> cb) {
        if (isDemoMode()) {
            for (ReorderRequest r : demoReorders) {
                if (r.id.equals(reorderId)) r.status = newStatus;
            }
            postSuccess(cb, true);
            return;
        }
        Map<String, Object> patch = new HashMap<>();
        patch.put("status", newStatus);
        RequestBody body = RequestBody.create(gson.toJson(patch), JSON);
        Request req = baseRequest("/rest/v1/reorders?id=eq." + reorderId).patch(body).build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                postSuccess(cb, response.isSuccessful());
            }
        });
    }

    // --- ISSUE TICKETS ---
    public void createIssueTicket(IssueTicket ticket, Callback<IssueTicket> cb) {
        if (isDemoMode()) {
            demoTickets.add(0, ticket);
            postSuccess(cb, ticket);
            return;
        }
        RequestBody body = RequestBody.create(gson.toJson(ticket), JSON);
        Request req = baseRequest("/rest/v1/issue_tickets").post(body).build();
        http.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { postError(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) postSuccess(cb, ticket);
                else postError(cb, "Failed to submit ticket");
            }
        });
    }
}
