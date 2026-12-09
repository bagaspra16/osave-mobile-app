package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Order;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.SessionManager;
import java.util.List;

public class StaffDashboardActivity extends AppCompatActivity {
    private TextView tvPendingOrdersCount, tvLowStockCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);

        SessionManager session = new SessionManager(this);
        ((TextView) findViewById(R.id.tvStaffInfo)).setText(session.getName() + " · " + session.getBranch());
        tvPendingOrdersCount = findViewById(R.id.tvPendingOrdersCount);
        tvLowStockCount = findViewById(R.id.tvLowStockCount);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        findViewById(R.id.btnVerifyOrders).setOnClickListener(v ->
                startActivity(new Intent(this, StaffOrderVerificationActivity.class)));

        findViewById(R.id.btnManageInventory).setOnClickListener(v -> {
            Intent i = new Intent(this, ProductListActivity.class);
            i.putExtra("STAFF_MODE", true);
            startActivity(i);
        });

        findViewById(R.id.btnDailyReport).setOnClickListener(v ->
                startActivity(new Intent(this, DailyReportActivity.class)));

        findViewById(R.id.btnReportHistory).setOnClickListener(v ->
                startActivity(new Intent(this, ReportHistoryActivity.class)));

        findViewById(R.id.btnReorder).setOnClickListener(v ->
                startActivity(new Intent(this, ReorderActivity.class)));

        findViewById(R.id.btnIssueTicket).setOnClickListener(v ->
                startActivity(new Intent(this, IssueTicketActivity.class)));

        findViewById(R.id.btnStoreSop).setOnClickListener(v -> showStoreSopDialog(session.getBranch()));
    }

    private void showStoreSopDialog(String branch) {
        String address = "12 Melati Street, Bandung";
        if (branch.contains("Cikarang")) address = "Jl. Niaga Raya Kav. 8, Cikarang Jababeka";
        else if (branch.contains("Depok")) address = "Jl. Raya Citayam No. 45, Depok";

        String info = "Branch: " + branch + "\n"
                + "Address: " + address + "\n"
                + "Hours: Open daily 07:00–22:00\n\n"
                + "DC Delivery Schedule:\n"
                + "• Midnight (00:00–05:00): Main Staples & Dry Goods\n"
                + "• Same Day (11:00–14:00): Fresh Bread & Eggs\n"
                + "• Next Day (08:00–10:00): Household & Personal Care\n\n"
                + "Fresh-Item FIFO SOP:\n"
                + "1. Check expiry dates on bread & eggs every shift.\n"
                + "2. Place older stock in front (First-In, First-Out).\n"
                + "3. Log any damaged/expired items in Daily Shift Report.";

        new AlertDialog.Builder(this)
                .setTitle("Store Guidelines & FIFO SOP")
                .setMessage(info)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        SupabaseClient.getInstance().getPendingOrders(new SupabaseClient.Callback<List<Order>>() {
            @Override public void onSuccess(List<Order> result) {
                tvPendingOrdersCount.setText(String.valueOf(result.size()));
            }
            @Override public void onError(String message) {}
        });

        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override public void onSuccess(List<Product> result) {
                int low = 0;
                for (Product p : result) {
                    if (p.stock < 5) low++;
                }
                tvLowStockCount.setText(String.valueOf(low));
            }
            @Override public void onError(String message) {}
        });
    }
}
