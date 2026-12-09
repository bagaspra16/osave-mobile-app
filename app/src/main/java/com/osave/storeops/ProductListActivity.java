package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.osave.storeops.adapter.ProductAdapter;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {
    private ProductAdapter adapter;
    private List<Product> products = new ArrayList<>();
    private String categoryFilter;
    private boolean staffMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        categoryFilter = getIntent().getStringExtra("CATEGORY");
        staffMode = getIntent().getBooleanExtra("STAFF_MODE", false);

        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderTitle.setText(categoryFilter != null && !categoryFilter.isEmpty() ? categoryFilter : "All Products");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        TextView btnCompare = findViewById(R.id.btnCompare);
        btnCompare.setVisibility(staffMode ? View.GONE : View.VISIBLE);
        btnCompare.setOnClickListener(v -> showCompareDialog());

        FloatingActionButton fab = findViewById(R.id.fabAddProduct);
        if (staffMode) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditProductActivity.class)));
        }

        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        SessionManager session = new SessionManager(this);

        adapter = new ProductAdapter(products, staffMode, new ProductAdapter.Listener() {
            @Override
            public void onProductClick(Product product) {
                if (staffMode) {
                    Intent i = new Intent(ProductListActivity.this, AddEditProductActivity.class);
                    i.putExtra("PRODUCT", product);
                    startActivity(i);
                } else {
                    Intent i = new Intent(ProductListActivity.this, ProductDetailActivity.class);
                    i.putExtra("PRODUCT", product);
                    startActivity(i);
                }
            }

            @Override
            public void onActionClick(Product product) {
                if (staffMode) {
                    onProductClick(product);
                } else if (product.isInStock()) {
                    boolean added = session.addToCartWithStockCheck(
                            new CartItem(product.id, product.name, product.unitSize, product.aisle, 1, product.price),
                            product.stock);
                    if (added) {
                        Toast.makeText(ProductListActivity.this, product.name + " added to Card", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ProductListActivity.this, "Stok " + product.name + " hanya tersisa " + product.stock, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    onProductClick(product);
                }
            }

            @Override
            public void onOpnameClick(Product product) {
                showOpnameDialog(product);
            }

            @Override
            public void onDeleteClick(Product product) {
                new AlertDialog.Builder(ProductListActivity.this)
                        .setTitle("Delete Product")
                        .setMessage("Delete " + product.name + " from inventory?")
                        .setPositiveButton("Delete", (d, w) ->
                                SupabaseClient.getInstance().deleteProduct(product.id, new SupabaseClient.Callback<Boolean>() {
                                    @Override public void onSuccess(Boolean r) { loadProducts(); }
                                    @Override public void onError(String m) { Toast.makeText(ProductListActivity.this, m, Toast.LENGTH_SHORT).show(); }
                                }))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        SupabaseClient.getInstance().getProducts(categoryFilter, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                products = result;
                adapter.updateList(products);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProductListActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCompareDialog() {
        if (products.isEmpty()) {
            Toast.makeText(this, "No products to compare", Toast.LENGTH_SHORT).show();
            return;
        }
        SessionManager session = new SessionManager(this);
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int pad = (int) (14 * getResources().getDisplayMetrics().density);
        row.setPadding(pad, pad, pad, pad);

        int count = Math.min(4, products.size());
        int cardWidth = (int) (160 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < count; i++) {
            Product p = products.get(i);
            LinearLayout card = new LinearLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    cardWidth, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = (int) (10 * getResources().getDisplayMetrics().density);
            card.setLayoutParams(lp);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_white);
            card.setPadding(pad, pad, pad, pad);

            TextView tvName = new TextView(this);
            tvName.setText(p.name);
            tvName.setTextColor(getColor(R.color.charcoal));
            tvName.setTextSize(15f);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);
            card.addView(tvName);

            TextView tvUnit = new TextView(this);
            tvUnit.setText("Size: " + p.unitSize);
            tvUnit.setTextColor(getColor(R.color.muted_gray));
            tvUnit.setTextSize(12f);
            card.addView(tvUnit);

            TextView tvPrice = new TextView(this);
            tvPrice.setText(CurrencyFormatter.formatRp(p.price));
            tvPrice.setTextColor(getColor(R.color.value_red));
            tvPrice.setTextSize(16f);
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
            tvPrice.setPadding(0, 8, 0, 4);
            card.addView(tvPrice);

            TextView tvStock = new TextView(this);
            tvStock.setText(p.isInStock() ? "✓ In stock (" + p.stock + ")" : "Out of stock");
            tvStock.setTextColor(getColor(p.isInStock() ? R.color.deep_red : R.color.muted_gray));
            tvStock.setTextSize(12f);
            tvStock.setPadding(0, 0, 0, 10);
            card.addView(tvStock);

            TextView btnAdd = new TextView(this);
            btnAdd.setGravity(Gravity.CENTER);
            btnAdd.setMinHeight((int) (40 * getResources().getDisplayMetrics().density));
            btnAdd.setTextSize(13f);
            btnAdd.setTypeface(null, android.graphics.Typeface.BOLD);
            if (p.isInStock()) {
                btnAdd.setText("Add");
                btnAdd.setBackgroundResource(R.drawable.bg_button_primary);
                btnAdd.setTextColor(getColor(R.color.white));
                btnAdd.setOnClickListener(v -> {
                    boolean added = session.addToCartWithStockCheck(
                            new CartItem(p.id, p.name, p.unitSize, p.aisle, 1, p.price),
                            p.stock);
                    if (added) {
                        Toast.makeText(this, p.name + " added to Card", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Stok " + p.name + " hanya tersisa " + p.stock, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                btnAdd.setText("Unavailable");
                btnAdd.setBackgroundResource(R.drawable.bg_badge_out_stock);
                btnAdd.setTextColor(getColor(R.color.muted_gray));
            }
            card.addView(btnAdd);
            row.addView(card);
        }

        scroll.addView(row);
        new AlertDialog.Builder(this)
                .setTitle("Compare products")
                .setView(scroll)
                .setPositiveButton("Close", null)
                .show();
    }

    private void showOpnameDialog(Product product) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Physical stock count (System: " + product.stock + ")");
        new AlertDialog.Builder(this)
                .setTitle("Quick Stock Opname: " + product.name)
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String val = input.getText().toString().trim();
                    if (val.isEmpty()) return;
                    int physical = Integer.parseInt(val);
                    int variance = physical - product.stock;
                    product.stock = physical;
                    SupabaseClient.getInstance().upsertProduct(product, new SupabaseClient.Callback<Product>() {
                        @Override
                        public void onSuccess(Product r) {
                            Toast.makeText(ProductListActivity.this,
                                    "Updated! Variance: " + (variance >= 0 ? "+" : "") + variance,
                                    Toast.LENGTH_LONG).show();
                            loadProducts();
                        }
                        @Override public void onError(String m) {}
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}