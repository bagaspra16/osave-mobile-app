package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Product;
import com.osave.storeops.fragment.CardFragment;
import com.osave.storeops.fragment.CategoriesFragment;
import com.osave.storeops.fragment.HomeFragment;
import com.osave.storeops.fragment.StoreInfoFragment;

public class CustomerMainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;

    // Barcode scanner (ZXing). Result comes back here after the camera screen closes.
    private final ActivityResultLauncher<ScanOptions> scanLauncher =
            registerForActivityResult(new ScanContract(), this::onScanResult);

    // Saved screen (Favorites / History). If the customer rebuys and taps "View Card", jump to the Card tab.
    private final ActivityResultLauncher<Intent> savedLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data != null && data.getBooleanExtra(SavedActivity.EXTRA_OPEN_CARD, false)) {
                    switchToTab(R.id.nav_card);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_main);

        TextView btnAskStaff = findViewById(R.id.btnAskStaff);
        btnAskStaff.setOnClickListener(v ->
                startActivity(new Intent(this, IssueTicketActivity.class)));

        findViewById(R.id.btnSaved).setOnClickListener(v ->
                savedLauncher.launch(new Intent(this, SavedActivity.class)));

        findViewById(R.id.fabScan).setOnClickListener(v -> startScan());

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) selected = new HomeFragment();
            else if (id == R.id.nav_categories) selected = new CategoriesFragment();
            else if (id == R.id.nav_card) selected = new CardFragment();
            else if (id == R.id.nav_store) selected = new StoreInfoFragment();

            if (selected != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selected)
                        .commit();
            }
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void switchToTab(int menuItemId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }

    private void startScan() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(
                ScanOptions.EAN_13, ScanOptions.EAN_8,
                ScanOptions.UPC_A, ScanOptions.UPC_E,
                ScanOptions.CODE_128, ScanOptions.CODE_39);
        options.setPrompt("Arahkan kamera ke barcode produk");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        scanLauncher.launch(options);
    }

    private void onScanResult(ScanIntentResult result) {
        String code = result.getContents();
        if (code == null) return; // user cancelled

        SupabaseClient.getInstance().getProductByBarcode(code, new SupabaseClient.Callback<Product>() {
            @Override
            public void onSuccess(Product product) {
                if (product == null) {
                    Toast.makeText(CustomerMainActivity.this,
                            "Produk dengan barcode " + code + " belum terdaftar",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                Intent i = new Intent(CustomerMainActivity.this, ProductDetailActivity.class);
                i.putExtra("PRODUCT", product);
                startActivity(i);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(CustomerMainActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
