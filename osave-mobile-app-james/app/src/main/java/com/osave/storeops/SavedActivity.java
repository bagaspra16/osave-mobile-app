package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import com.osave.storeops.adapter.ProductAdapter;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Order;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.DateUtil;
import com.osave.storeops.util.FavoritesManager;
import com.osave.storeops.util.SessionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Customer "Saved" screen with two tabs:
 *  - Favorites: products the customer hearted, with one-tap add to Card
 *  - History: the customer's past orders, with "Rebuy all" or pick individual items
 *
 * Rebuying always uses the CURRENT price and stock, not what was paid last time.
 */
public class SavedActivity extends AppCompatActivity {
    /** Result extra: tells CustomerMainActivity to switch to the Card tab. */
    public static final String EXTRA_OPEN_CARD = "OPEN_CARD";

    private SessionManager session;
    private FavoritesManager favs;

    private TextView tabFavorites, tabHistory, tvEmpty;
    private View btnAddAllFavorites;
    private RecyclerView rvFavorites, rvHistory;
    private ProductAdapter favAdapter;
    private HistoryAdapter historyAdapter;

    private final List<Product> favoriteProducts = new ArrayList<>();
    private List<Product> allProducts = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private boolean showingHistory = false;
    private boolean ordersLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved);

        session = new SessionManager(this);
        favs = new FavoritesManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tabFavorites = findViewById(R.id.tabFavorites);
        tabHistory = findViewById(R.id.tabHistory);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnAddAllFavorites = findViewById(R.id.btnAddAllFavorites);
        rvFavorites = findViewById(R.id.rvFavorites);
        rvHistory = findViewById(R.id.rvHistory);

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        favAdapter = new ProductAdapter(favoriteProducts, false, new ProductAdapter.Listener() {
            @Override
            public void onProductClick(Product product) {
                openDetail(product);
            }

            @Override
            public void onActionClick(Product product) {
                if (product.isInStock()) {
                    session.addToCart(new CartItem(product.id, product.name, product.unitSize, product.aisle, 1, product.price));
                    Toast.makeText(SavedActivity.this, product.name + " added to Card", Toast.LENGTH_SHORT).show();
                } else {
                    openDetail(product);
                }
            }

            @Override public void onOpnameClick(Product product) {}
            @Override public void onDeleteClick(Product product) {}
        });
        // Un-hearting a product here should drop it from the list straight away
        favAdapter.setOnFavoritesChanged(this::refreshFavorites);
        rvFavorites.setAdapter(favAdapter);

        historyAdapter = new HistoryAdapter();
        rvHistory.setAdapter(historyAdapter);

        tabFavorites.setOnClickListener(v -> selectTab(false));
        tabHistory.setOnClickListener(v -> selectTab(true));
        btnAddAllFavorites.setOnClickListener(v -> addAllFavorites());

        selectTab(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time we come back: hearts may have changed on the detail screen,
        // and stock/prices may have changed since the last visit.
        loadProducts();
        loadOrders();
    }

    // ---------------------------------------------------------------- data

    private void loadProducts() {
        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                allProducts = result;
                refreshFavorites();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(SavedActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOrders() {
        SupabaseClient.getInstance().getOrdersByCustomer(session.getUid(), new SupabaseClient.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders.clear();
                orders.addAll(result);
                ordersLoaded = true;
                historyAdapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(SavedActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Rebuilds the favorites list (most recently saved first) from the cached product list. */
    private void refreshFavorites() {
        Map<String, Product> byId = new HashMap<>();
        for (Product p : allProducts) byId.put(p.id, p);
        favoriteProducts.clear();
        for (String id : favs.getIds()) {
            Product p = byId.get(id);
            if (p != null) favoriteProducts.add(p); // silently skips products staff have deleted
        }
        favAdapter.updateList(favoriteProducts);
        updateEmptyState();
    }

    // ---------------------------------------------------------------- tabs / empty state

    private void selectTab(boolean history) {
        showingHistory = history;
        styleTab(tabFavorites, !history);
        styleTab(tabHistory, history);
        rvFavorites.setVisibility(history ? View.GONE : View.VISIBLE);
        rvHistory.setVisibility(history ? View.VISIBLE : View.GONE);
        updateEmptyState();
    }

    private void styleTab(TextView tab, boolean selected) {
        tab.setBackgroundResource(selected ? R.drawable.bg_button_primary : R.drawable.bg_button_secondary);
        tab.setTextColor(getColor(selected ? R.color.white : R.color.value_red));
    }

    private void updateEmptyState() {
        boolean empty;
        if (showingHistory) {
            empty = ordersLoaded && orders.isEmpty();
            tvEmpty.setText("No orders yet.\nThings you buy will show up here so you can rebuy them.");
        } else {
            empty = favoriteProducts.isEmpty();
            tvEmpty.setText("No favorites yet.\nTap the ♡ on any product to save it here.");
        }
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        btnAddAllFavorites.setVisibility(!showingHistory && !favoriteProducts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ---------------------------------------------------------------- actions

    private void openDetail(Product product) {
        Intent i = new Intent(this, ProductDetailActivity.class);
        i.putExtra("PRODUCT", product);
        startActivity(i);
    }

    private void addAllFavorites() {
        List<CartItem> wanted = new ArrayList<>();
        for (Product p : favoriteProducts) {
            wanted.add(new CartItem(p.id, p.name, p.unitSize, p.aisle, 1, p.price));
        }
        rebuy(wanted);
    }

    /**
     * Adds the given items to the Card using today's price and stock.
     * Out-of-stock (or deleted) products are skipped and reported to the customer.
     */
    private void rebuy(List<CartItem> wanted) {
        if (wanted.isEmpty()) return;
        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> current) {
                Map<String, Product> byId = new HashMap<>();
                for (Product p : current) byId.put(p.id, p);

                int added = 0;
                List<String> skipped = new ArrayList<>();
                for (CartItem old : wanted) {
                    Product p = byId.get(old.productId);
                    if (p == null || !p.isInStock()) {
                        skipped.add(old.productName);
                        continue;
                    }
                    int qty = Math.min(Math.max(1, old.quantity), p.stock);
                    session.addToCart(new CartItem(p.id, p.name, p.unitSize, p.aisle, qty, p.price));
                    added++;
                }
                showRebuyResult(added, skipped);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(SavedActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showRebuyResult(int added, List<String> skipped) {
        if (added == 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Nothing added")
                    .setMessage("These items are out of stock right now:\n• " + join(skipped))
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        String addedText = added == 1 ? "1 item added to Card" : added + " items added to Card";
        if (skipped.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), addedText, Snackbar.LENGTH_LONG)
                    .setAction("View Card", v -> openCard())
                    .setActionTextColor(getColor(R.color.soft_pink))
                    .show();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle(addedText)
                    .setMessage("Skipped (out of stock):\n• " + join(skipped))
                    .setPositiveButton("View Card", (d, w) -> openCard())
                    .setNegativeButton("Keep browsing", null)
                    .show();
        }
    }

    private static String join(List<String> names) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) sb.append("\n• ");
            sb.append(names.get(i));
        }
        return sb.toString();
    }

    /** Closes this screen and asks CustomerMainActivity to show the Card tab. */
    private void openCard() {
        setResult(RESULT_OK, new Intent().putExtra(EXTRA_OPEN_CARD, true));
        finish();
    }

    private void showPickItemsDialog(Order order) {
        if (order.items == null || order.items.isEmpty()) return;
        int n = order.items.size();
        String[] labels = new String[n];
        boolean[] checked = new boolean[n];
        for (int i = 0; i < n; i++) {
            CartItem it = order.items.get(i);
            labels[i] = it.productName + " · " + it.unitSize + "  ×" + it.quantity;
            checked[i] = true;
        }
        new AlertDialog.Builder(this)
                .setTitle("Choose items to rebuy")
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("Add to Card", (d, w) -> {
                    List<CartItem> selected = new ArrayList<>();
                    for (int i = 0; i < n; i++) {
                        if (checked[i]) selected.add(order.items.get(i));
                    }
                    if (selected.isEmpty()) {
                        Toast.makeText(this, "No items selected", Toast.LENGTH_SHORT).show();
                    } else {
                        rebuy(selected);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ---------------------------------------------------------------- history list

    private class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {
        private static final int MAX_LINES = 3;

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_history, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Order o = orders.get(position);
            h.tvOrderId.setText("Order #" + o.orderId);
            h.tvDate.setText(DateUtil.formatOrderDate(o.createdAt));
            h.tvTotal.setText(CurrencyFormatter.formatRp(o.totalAmount));

            boolean completed = "COMPLETED".equals(o.status);
            h.tvStatus.setText(completed ? "Completed" : "READY_TO_SCAN".equals(o.status) ? "Awaiting scan" : String.valueOf(o.status));
            h.tvStatus.setBackgroundResource(completed ? R.drawable.bg_badge_in_stock : R.drawable.bg_badge_out_stock);
            h.tvStatus.setTextColor(getColor(completed ? R.color.deep_red : R.color.out_of_stock_text));

            List<CartItem> items = o.items != null ? o.items : new ArrayList<>();
            int pieces = 0;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                CartItem it = items.get(i);
                pieces += it.quantity;
                if (i < MAX_LINES) {
                    if (i > 0) sb.append("\n");
                    sb.append(it.productName).append(" · ").append(it.unitSize).append("  ×").append(it.quantity);
                }
            }
            if (items.size() > MAX_LINES) sb.append("\n+").append(items.size() - MAX_LINES).append(" more");
            h.tvItems.setText(sb.toString());
            h.tvItemCount.setText(pieces == 1 ? "1 item" : pieces + " items");

            boolean hasItems = !items.isEmpty();
            h.btnRebuy.setEnabled(hasItems);
            h.btnPick.setEnabled(hasItems);
            h.btnRebuy.setOnClickListener(v -> rebuy(new ArrayList<>(items)));
            h.btnPick.setOnClickListener(v -> showPickItemsDialog(o));
            h.itemView.setOnClickListener(v -> showPickItemsDialog(o));
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvOrderId, tvDate, tvStatus, tvItems, tvItemCount, tvTotal, btnPick, btnRebuy;

            VH(View v) {
                super(v);
                tvOrderId = v.findViewById(R.id.tvOrderId);
                tvDate = v.findViewById(R.id.tvDate);
                tvStatus = v.findViewById(R.id.tvStatus);
                tvItems = v.findViewById(R.id.tvItems);
                tvItemCount = v.findViewById(R.id.tvItemCount);
                tvTotal = v.findViewById(R.id.tvTotal);
                btnPick = v.findViewById(R.id.btnPick);
                btnRebuy = v.findViewById(R.id.btnRebuy);
            }
        }
    }
}
