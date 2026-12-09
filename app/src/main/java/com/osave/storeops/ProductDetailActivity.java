package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.ProductImageHelper;
import com.osave.storeops.util.SessionManager;
import java.util.List;

public class ProductDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        Product product = (Product) getIntent().getSerializableExtra("PRODUCT");
        if (product == null) {
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((ImageView) findViewById(R.id.ivProductHero)).setImageResource(
                ProductImageHelper.getProductImageRes(this, product.id, product.name));
        ((TextView) findViewById(R.id.tvUnitHero)).setText(product.unitSize);
        ((TextView) findViewById(R.id.tvName)).setText(product.name);
        ((TextView) findViewById(R.id.tvAisle)).setText(product.aisle + " · " + product.category);
        ((TextView) findViewById(R.id.tvPrice)).setText(CurrencyFormatter.formatRp(product.price));
        ((TextView) findViewById(R.id.tvVariantChip)).setText("Size / Variant: " + product.unitSize);

        TextView tvStock = findViewById(R.id.tvStock);
        Button btnAddToCard = findViewById(R.id.btnAddToCard);
        SessionManager session = new SessionManager(this);

        if (product.isInStock()) {
            tvStock.setText("✓ In stock (" + product.stock + ")");
            tvStock.setBackgroundResource(R.drawable.bg_badge_in_stock);
            btnAddToCard.setOnClickListener(v -> {
                boolean added = session.addToCartWithStockCheck(
                        new CartItem(product.id, product.name, product.unitSize, product.aisle, 1, product.price),
                        product.stock);
                if (added) {
                    Toast.makeText(this, product.name + " added to Card", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Stok " + product.name + " hanya tersisa " + product.stock, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            tvStock.setText("Out of stock");
            tvStock.setBackgroundResource(R.drawable.bg_badge_out_stock);
            btnAddToCard.setEnabled(false);
            btnAddToCard.setText("Currently Out of Stock");
        }

        if (product.alternativeProductId != null && !product.alternativeProductId.isEmpty()) {
            LinearLayout cardAlt = findViewById(R.id.cardAlternative);
            TextView tvAltInfo = findViewById(R.id.tvAltInfo);
            Button btnAddAlt = findViewById(R.id.btnAddAlt);
            Button btnViewAlt = findViewById(R.id.btnViewAlt);
            SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
                @Override
                public void onSuccess(List<Product> result) {
                    for (Product alt : result) {
                        if (alt.id.equals(product.alternativeProductId) && alt.isInStock()) {
                            cardAlt.setVisibility(View.VISIBLE);
                            tvAltInfo.setText(alt.name + " · " + alt.unitSize + " — " + CurrencyFormatter.formatRp(alt.price) + " · In stock");
                            btnAddAlt.setOnClickListener(v -> {
                                boolean added = session.addToCartWithStockCheck(
                                        new CartItem(alt.id, alt.name, alt.unitSize, alt.aisle, 1, alt.price),
                                        alt.stock);
                                if (added) {
                                    Toast.makeText(ProductDetailActivity.this, alt.name + " added to Card", Toast.LENGTH_SHORT).show();
                                    finish();
                                } else {
                                    Toast.makeText(ProductDetailActivity.this, "Stok " + alt.name + " hanya tersisa " + alt.stock, Toast.LENGTH_SHORT).show();
                                }
                            });
                            btnViewAlt.setOnClickListener(v -> {
                                Intent i = new Intent(ProductDetailActivity.this, ProductDetailActivity.class);
                                i.putExtra("PRODUCT", alt);
                                startActivity(i);
                            });
                            break;
                        }
                    }
                }
                @Override public void onError(String message) {}
            });
        }
    }
}