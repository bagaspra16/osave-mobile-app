package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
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
