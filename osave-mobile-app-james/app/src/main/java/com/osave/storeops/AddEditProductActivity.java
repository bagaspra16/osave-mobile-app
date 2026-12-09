package com.osave.storeops;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Product;

public class AddEditProductActivity extends AppCompatActivity {
    private Product editingProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        EditText etName = findViewById(R.id.etName);
        EditText etUnit = findViewById(R.id.etUnitSize);
        Spinner spinnerCat = findViewById(R.id.spinnerCategory);
        EditText etAisle = findViewById(R.id.etAisle);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etStock = findViewById(R.id.etStock);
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

        String[] cats = {"Staples", "Snacks & Drinks", "Household", "Personal Care"};
        spinnerCat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cats));

        editingProduct = (Product) getIntent().getSerializableExtra("PRODUCT");
        if (editingProduct != null) {
            etName.setText(editingProduct.name);
            etUnit.setText(editingProduct.unitSize);
            etAisle.setText(editingProduct.aisle);
            etPrice.setText(String.valueOf(editingProduct.price));
            etStock.setText(String.valueOf(editingProduct.stock));
            if (editingProduct.barcode != null) etBarcode.setText(editingProduct.barcode);
            for (int i = 0; i < cats.length; i++) {
                if (cats[i].equals(editingProduct.category)) spinnerCat.setSelection(i);
            }
        }

        findViewById(R.id.btnSaveProduct).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String unit = etUnit.getText().toString().trim();
            String aisle = etAisle.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();

            if (name.isEmpty() || unit.isEmpty() || aisle.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            long price = Long.parseLong(priceStr);
            int stock = Integer.parseInt(stockStr);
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
            String barcode = etBarcode.getText().toString().trim();
            p.barcode = barcode.isEmpty() ? null : barcode;

            SupabaseClient.getInstance().upsertProduct(p, new SupabaseClient.Callback<Product>() {
                @Override
                public void onSuccess(Product result) {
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
}
