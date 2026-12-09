package com.osave.storeops;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
<<<<<<< HEAD
import androidx.activity.result.ActivityResultLauncher;
=======
import androidx.appcompat.app.AlertDialog;
>>>>>>> origin/main
import androidx.appcompat.app.AppCompatActivity;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.ProductImageHelper;
import com.osave.storeops.util.SessionManager;

public class AddEditProductActivity extends AppCompatActivity {
    private Product editingProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        TextView tvTitle = findViewById(R.id.tvTitle);
        EditText etName = findViewById(R.id.etName);
        EditText etUnit = findViewById(R.id.etUnitSize);
        Spinner spinnerCat = findViewById(R.id.spinnerCategory);
        EditText etAisle = findViewById(R.id.etAisle);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etStock = findViewById(R.id.etStock);
<<<<<<< HEAD
        EditText etBarcode = findViewById(R.id.etBarcode);

        ActivityResultLauncher<ScanOptions> scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            if (result.getContents() != null) etBarcode.setText(result.getContents());
        });
        findViewById(R.id.btnScanBarcode).setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Scan barcode produk");
            options.setBeepEnabled(true);
            options.setOrientationLocked(false);
            scanLauncher.launch(options);
        });
=======
        EditText etAlternativeId = findViewById(R.id.etAlternativeId);
        ImageView ivImagePreview = findViewById(R.id.ivImagePreview);
        Spinner spinnerImagePreset = findViewById(R.id.spinnerImagePreset);
        Button btnDelete = findViewById(R.id.btnDeleteProduct);
>>>>>>> origin/main

        String[] cats = {"Staples", "Snacks & Drinks", "Household", "Personal Care"};
        spinnerCat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cats));

        spinnerImagePreset.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, ProductImageHelper.PRESET_LABELS));

        SessionManager session = new SessionManager(this);
        editingProduct = (Product) getIntent().getSerializableExtra("PRODUCT");
        if (editingProduct != null) {
            tvTitle.setText("Edit Product");
            etName.setText(editingProduct.name);
            etUnit.setText(editingProduct.unitSize);
            etAisle.setText(editingProduct.aisle);
            etPrice.setText(String.valueOf(editingProduct.price));
            etStock.setText(String.valueOf(editingProduct.stock));
<<<<<<< HEAD
            if (editingProduct.barcode != null) etBarcode.setText(editingProduct.barcode);
=======
            if (editingProduct.alternativeProductId != null) {
                etAlternativeId.setText(editingProduct.alternativeProductId);
            }
>>>>>>> origin/main
            for (int i = 0; i < cats.length; i++) {
                if (cats[i].equals(editingProduct.category)) spinnerCat.setSelection(i);
            }
            String savedPreset = session.getProductImagePreset(editingProduct.id);
            if (savedPreset != null) {
                for (int i = 0; i < ProductImageHelper.PRESET_KEYS.length; i++) {
                    if (ProductImageHelper.PRESET_KEYS[i].equals(savedPreset)) {
                        spinnerImagePreset.setSelection(i);
                        break;
                    }
                }
            }
            ivImagePreview.setImageResource(ProductImageHelper.getProductImageRes(
                    this, editingProduct.id, editingProduct.name));
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(v -> confirmDelete());
        } else {
            tvTitle.setText("Add Product");
        }

        spinnerImagePreset.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String key = ProductImageHelper.PRESET_KEYS[position];
                if ("auto".equals(key)) {
                    String pid = editingProduct != null ? editingProduct.id : "";
                    String pname = etName.getText().toString().trim();
                    ivImagePreview.setImageResource(ProductImageHelper.getProductImageRes(
                            AddEditProductActivity.this, pid, pname));
                } else {
                    ivImagePreview.setImageResource(ProductImageHelper.getPresetRes(key));
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.btnSaveProduct).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String unit = etUnit.getText().toString().trim();
            String aisle = etAisle.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String altId = etAlternativeId.getText().toString().trim();

            if (name.isEmpty() || unit.isEmpty() || aisle.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            long price;
            int stock;
            try {
                price = Long.parseLong(priceStr);
                stock = Integer.parseInt(stockStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Price and stock must be valid numbers", Toast.LENGTH_SHORT).show();
                return;
            }
            if (price < 0 || stock < 0) {
                Toast.makeText(this, "Price and stock cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            Product p = editingProduct != null ? editingProduct : new Product();
            p.name = name;
            p.unitSize = unit;
            p.category = spinnerCat.getSelectedItem().toString();
            p.aisle = aisle;
            p.price = price;
            p.stock = stock;
<<<<<<< HEAD
            String barcode = etBarcode.getText().toString().trim();
            p.barcode = barcode.isEmpty() ? null : barcode;
=======
            p.alternativeProductId = altId.isEmpty() ? null : altId;
>>>>>>> origin/main

            String selectedPresetKey = ProductImageHelper.PRESET_KEYS[spinnerImagePreset.getSelectedItemPosition()];
            SupabaseClient.getInstance().upsertProduct(p, new SupabaseClient.Callback<Product>() {
                @Override
                public void onSuccess(Product result) {
                    session.saveProductImagePreset(result.id, selectedPresetKey);
                    Toast.makeText(AddEditProductActivity.this, "Product saved!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onError(String message) {
                    Toast.makeText(AddEditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Delete " + editingProduct.name + " from inventory?")
                .setPositiveButton("Delete", (d, w) ->
                        SupabaseClient.getInstance().deleteProduct(editingProduct.id, new SupabaseClient.Callback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean r) {
                                Toast.makeText(AddEditProductActivity.this, "Product deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                            @Override
                            public void onError(String m) {
                                Toast.makeText(AddEditProductActivity.this, m, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
