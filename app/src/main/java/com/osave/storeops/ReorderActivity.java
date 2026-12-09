package com.osave.storeops;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Product;
import com.osave.storeops.model.ReorderRequest;
import java.util.ArrayList;
import java.util.List;

public class ReorderActivity extends AppCompatActivity {
    private RecyclerView rvLowStock, rvReorders;
    private TextView tvEmptyLowStock, tvEmptyReorders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reorder);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        rvLowStock = findViewById(R.id.rvLowStock);
        rvReorders = findViewById(R.id.rvReorders);
        tvEmptyLowStock = findViewById(R.id.tvEmptyLowStock);
        tvEmptyReorders = findViewById(R.id.tvEmptyReorders);

        rvLowStock.setLayoutManager(new LinearLayoutManager(this));
        rvReorders.setLayoutManager(new LinearLayoutManager(this));

        loadData();
    }

    private void loadData() {
        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                List<Product> lowStock = new ArrayList<>();
                for (Product p : result) {
                    if (p.stock < 5) lowStock.add(p);
                }
                tvEmptyLowStock.setVisibility(lowStock.isEmpty() ? View.VISIBLE : View.GONE);
                rvLowStock.setAdapter(new LowStockAdapter(lowStock));
            }
            @Override
            public void onError(String message) {
                Toast.makeText(ReorderActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        loadReorders();
    }

    private void loadReorders() {
        SupabaseClient.getInstance().getReorders(new SupabaseClient.Callback<List<ReorderRequest>>() {
            @Override
            public void onSuccess(List<ReorderRequest> result) {
                tvEmptyReorders.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
                rvReorders.setAdapter(new ReorderHistoryAdapter(result));
            }
            @Override
            public void onError(String message) {
                Toast.makeText(ReorderActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private LinearLayout createCardRow(ViewGroup parent) {
        LinearLayout card = new LinearLayout(parent.getContext());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        card.setLayoutParams(lp);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card_white);
        int pad = (int) (14 * getResources().getDisplayMetrics().density);
        card.setPadding(pad, pad, pad, pad);
        return card;
    }

    class LowStockAdapter extends RecyclerView.Adapter<LowStockAdapter.VH> {
        private final List<Product> items;
        LowStockAdapter(List<Product> items) { this.items = items; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout card = createCardRow(parent);
            LinearLayout left = new LinearLayout(parent.getContext());
            left.setOrientation(LinearLayout.VERTICAL);
            left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView t1 = new TextView(parent.getContext());
            t1.setTextSize(15f);
            t1.setTypeface(null, android.graphics.Typeface.BOLD);
            t1.setTextColor(getColor(R.color.charcoal));
            TextView t2 = new TextView(parent.getContext());
            t2.setTextSize(12f);
            t2.setTextColor(getColor(R.color.muted_gray));
            left.addView(t1);
            left.addView(t2);

            TextView btn = new TextView(parent.getContext());
            btn.setBackgroundResource(R.drawable.bg_button_primary);
            btn.setTextColor(getColor(R.color.white));
            btn.setTextSize(12f);
            btn.setTypeface(null, android.graphics.Typeface.BOLD);
            btn.setGravity(Gravity.CENTER);
            int minH = (int) (44 * getResources().getDisplayMetrics().density);
            btn.setMinHeight(minH);
            int hPad = (int) (12 * getResources().getDisplayMetrics().density);
            btn.setPadding(hPad, 0, hPad, 0);
            btn.setText("Request +20");

            card.addView(left);
            card.addView(btn);
            return new VH(card, t1, t2, btn);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Product p = items.get(pos);
            h.t1.setText(p.name + " (" + p.unitSize + ")");
            h.t2.setText("Current stock: " + p.stock + " · " + p.aisle);
            h.btn.setOnClickListener(v -> {
                h.btn.setEnabled(false);
                ReorderRequest req = new ReorderRequest("reo_" + System.currentTimeMillis(), p.id, p.name, 20, "Pending");
                SupabaseClient.getInstance().createReorder(req, new SupabaseClient.Callback<ReorderRequest>() {
                    @Override
                    public void onSuccess(ReorderRequest r) {
                        h.btn.setEnabled(true);
                        Toast.makeText(ReorderActivity.this, "Reorder requested (Pending) for " + p.name, Toast.LENGTH_SHORT).show();
                        loadReorders();
                    }
                    @Override
                    public void onError(String m) {
                        h.btn.setEnabled(true);
                        Toast.makeText(ReorderActivity.this, m, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }

        @Override public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView t1, t2, btn;
            VH(View v, TextView t1, TextView t2, TextView btn) {
                super(v); this.t1 = t1; this.t2 = t2; this.btn = btn;
            }
        }
    }

    class ReorderHistoryAdapter extends RecyclerView.Adapter<ReorderHistoryAdapter.VH> {
        private final List<ReorderRequest> items;
        ReorderHistoryAdapter(List<ReorderRequest> items) { this.items = items; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout card = createCardRow(parent);
            LinearLayout left = new LinearLayout(parent.getContext());
            left.setOrientation(LinearLayout.VERTICAL);
            left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView t1 = new TextView(parent.getContext());
            t1.setTextSize(15f);
            t1.setTypeface(null, android.graphics.Typeface.BOLD);
            t1.setTextColor(getColor(R.color.charcoal));
            TextView t2 = new TextView(parent.getContext());
            t2.setTextSize(12f);
            t2.setTextColor(getColor(R.color.deep_red));
            left.addView(t1);
            left.addView(t2);

            TextView btn = new TextView(parent.getContext());
            btn.setTextSize(12f);
            btn.setTypeface(null, android.graphics.Typeface.BOLD);
            btn.setGravity(Gravity.CENTER);
            int minH = (int) (44 * getResources().getDisplayMetrics().density);
            btn.setMinHeight(minH);
            int hPad = (int) (12 * getResources().getDisplayMetrics().density);
            btn.setPadding(hPad, 0, hPad, 0);

            card.addView(left);
            card.addView(btn);
            return new VH(card, t1, t2, btn);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            ReorderRequest r = items.get(pos);
            h.t1.setText(r.productName + " (+" + r.quantity + ")");
            h.t2.setText("Status: " + r.status);

            String nextStatus = null;
            if ("Pending".equalsIgnoreCase(r.status)) {
                nextStatus = "Ordered";
                h.btn.setText("Mark Ordered");
                h.btn.setBackgroundResource(R.drawable.bg_button_secondary);
                h.btn.setTextColor(getColor(R.color.value_red));
                h.btn.setVisibility(View.VISIBLE);
            } else if ("Ordered".equalsIgnoreCase(r.status)) {
                nextStatus = "Received";
                h.btn.setText("Mark Received");
                h.btn.setBackgroundResource(R.drawable.bg_button_primary);
                h.btn.setTextColor(getColor(R.color.white));
                h.btn.setVisibility(View.VISIBLE);
            } else {
                h.btn.setText("Received ✓");
                h.btn.setBackgroundResource(R.drawable.bg_badge_in_stock);
                h.btn.setTextColor(getColor(R.color.success_green));
                h.btn.setVisibility(View.VISIBLE);
            }

            final String targetStatus = nextStatus;
            if (targetStatus != null) {
                h.btn.setOnClickListener(v -> {
                    h.btn.setEnabled(false);
                    SupabaseClient.getInstance().updateReorderStatus(r.id, targetStatus, new SupabaseClient.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean ok) {
                            h.btn.setEnabled(true);
                            Toast.makeText(ReorderActivity.this, "Updated to " + targetStatus, Toast.LENGTH_SHORT).show();
                            loadReorders();
                        }
                        @Override
                        public void onError(String m) {
                            h.btn.setEnabled(true);
                            Toast.makeText(ReorderActivity.this, m, Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            } else {
                h.btn.setOnClickListener(null);
            }
        }

        @Override public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView t1, t2, btn;
            VH(View v, TextView t1, TextView t2, TextView btn) {
                super(v); this.t1 = t1; this.t2 = t2; this.btn = btn;
            }
        }
    }
}
