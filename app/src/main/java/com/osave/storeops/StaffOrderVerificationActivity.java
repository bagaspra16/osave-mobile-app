package com.osave.storeops;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Order;
import com.osave.storeops.util.CurrencyFormatter;
import java.util.ArrayList;
import java.util.List;

public class StaffOrderVerificationActivity extends AppCompatActivity {
    private static final long POLL_INTERVAL_MS = 5000L;
    private RecyclerView rv;
    private TextView tvEmpty;
    private List<Order> pendingOrders = new ArrayList<>();
    private final Handler pollHandler = new Handler(Looper.getMainLooper());
    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            loadOrders(false);
            pollHandler.postDelayed(this, POLL_INTERVAL_MS);
        }
    };

    private final ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    handleScannedOrderId(result.getContents());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_orders);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnRefreshOrders).setOnClickListener(v -> loadOrders(true));
        findViewById(R.id.btnScanQr).setOnClickListener(v -> launchQrScanner());
        rv = findViewById(R.id.rvOrders);
        tvEmpty = findViewById(R.id.tvEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
    }

    private void launchQrScanner() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt("Scan Customer Pickup QR Code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        qrLauncher.launch(options);
    }

    private void handleScannedOrderId(String rawContent) {
        String scannedId = rawContent.trim().replace("Order #", "").replace("#", "");
        Order matched = findOrderById(pendingOrders, scannedId);
        if (matched != null) {
            showConfirmScannedOrderDialog(matched);
            return;
        }
        SupabaseClient.getInstance().getPendingOrders(new SupabaseClient.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                pendingOrders = result != null ? result : new ArrayList<>();
                tvEmpty.setVisibility(pendingOrders.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new OrderAdapter(pendingOrders));
                Order freshMatch = findOrderById(pendingOrders, scannedId);
                if (freshMatch != null) {
                    showConfirmScannedOrderDialog(freshMatch);
                } else {
                    Toast.makeText(StaffOrderVerificationActivity.this,
                            "Order #" + scannedId + " not found in pending orders", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(StaffOrderVerificationActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Order findOrderById(List<Order> orders, String orderId) {
        for (Order o : orders) {
            if (o.orderId != null && o.orderId.equalsIgnoreCase(orderId)) {
                return o;
            }
        }
        return null;
    }

    private void showVerificationRejectedDialog(String message) {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("Verifikasi Ditolak")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showConfirmScannedOrderDialog(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("Customer: ").append(order.customerName).append("\n");
        sb.append("Fulfillment: ").append(order.fulfillmentType).append("\n\n");
        sb.append("Order Items:\n");
        if (order.items == null || order.items.isEmpty()) {
            sb.append("• (No item details)\n");
        } else {
            for (CartItem item : order.items) {
                String unit = (item.unitSize != null && !item.unitSize.isEmpty()) ? " (" + item.unitSize + ")" : "";
                sb.append("• ").append(item.quantity).append("x ").append(item.productName).append(unit)
                        .append(" — ").append(CurrencyFormatter.formatRp(item.getSubtotal())).append("\n");
            }
        }
        sb.append("\nTotal: ").append(CurrencyFormatter.formatRp(order.totalAmount));

        new AlertDialog.Builder(this)
                .setTitle("QR Matched: Order #" + order.orderId)
                .setMessage(sb.toString())
                .setPositiveButton("Confirm Pickup & Complete", (d, w) ->
                        SupabaseClient.getInstance().completeOrderAndDeductStock(order, new SupabaseClient.Callback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean result) {
                                Toast.makeText(StaffOrderVerificationActivity.this,
                                        "Pickup confirmed & stock deducted!", Toast.LENGTH_SHORT).show();
                                loadOrders(false);
                            }

                            @Override
                            public void onError(String message) {
                                showVerificationRejectedDialog(message);
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders(false);
        pollHandler.removeCallbacks(pollRunnable);
        pollHandler.postDelayed(pollRunnable, POLL_INTERVAL_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        pollHandler.removeCallbacks(pollRunnable);
    }

    private void loadOrders(boolean showToastOnRefresh) {
        SupabaseClient.getInstance().getPendingOrders(new SupabaseClient.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                pendingOrders = result != null ? result : new ArrayList<>();
                tvEmpty.setVisibility(pendingOrders.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new OrderAdapter(pendingOrders));
                if (showToastOnRefresh) {
                    Toast.makeText(StaffOrderVerificationActivity.this,
                            "Refreshed (" + pendingOrders.size() + " pending)", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onError(String message) {
                if (showToastOnRefresh) {
                    Toast.makeText(StaffOrderVerificationActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
        private final List<Order> list;
        OrderAdapter(List<Order> list) { this.list = new ArrayList<>(list); }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_staff_order, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Order o = list.get(position);
            h.tvOrderId.setText("Order #" + o.orderId);
            h.tvCustomer.setText(o.customerName + " · " + o.fulfillmentType);
            h.tvTotal.setText(CurrencyFormatter.formatRp(o.totalAmount));

            h.layoutOrderItems.removeAllViews();
            if (o.items == null || o.items.isEmpty()) {
                TextView tvNone = new TextView(h.itemView.getContext());
                tvNone.setText("No item details available");
                tvNone.setTextColor(h.itemView.getContext().getColor(R.color.muted_gray));
                tvNone.setTextSize(13f);
                h.layoutOrderItems.addView(tvNone);
            } else {
                for (CartItem item : o.items) {
                    LinearLayout row = new LinearLayout(h.itemView.getContext());
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setPadding(0, 4, 0, 4);

                    TextView tvLeft = new TextView(h.itemView.getContext());
                    LinearLayout.LayoutParams lpLeft = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    tvLeft.setLayoutParams(lpLeft);
                    String unit = (item.unitSize != null && !item.unitSize.isEmpty())
                            ? " (" + item.unitSize + ")" : "";
                    tvLeft.setText(item.quantity + "x " + item.productName + unit);
                    tvLeft.setTextColor(h.itemView.getContext().getColor(R.color.charcoal));
                    tvLeft.setTextSize(13f);

                    TextView tvRight = new TextView(h.itemView.getContext());
                    tvRight.setText(CurrencyFormatter.formatRp(item.getSubtotal()));
                    tvRight.setTextColor(h.itemView.getContext().getColor(R.color.charcoal));
                    tvRight.setTextSize(13f);

                    row.addView(tvLeft);
                    row.addView(tvRight);
                    h.layoutOrderItems.addView(row);
                }
            }

            h.btnConfirm.setOnClickListener(v -> {
                h.btnConfirm.setEnabled(false);
                SupabaseClient.getInstance().completeOrderAndDeductStock(o, new SupabaseClient.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        Toast.makeText(StaffOrderVerificationActivity.this, "Pickup confirmed & stock deducted!", Toast.LENGTH_SHORT).show();
                        loadOrders(false);
                    }
                    @Override
                    public void onError(String message) {
                        h.btnConfirm.setEnabled(true);
                        showVerificationRejectedDialog(message);
                    }
                });
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvOrderId, tvCustomer, tvTotal;
            LinearLayout layoutOrderItems;
            Button btnConfirm;
            VH(View v) {
                super(v);
                tvOrderId = v.findViewById(R.id.tvOrderId);
                tvCustomer = v.findViewById(R.id.tvCustomer);
                layoutOrderItems = v.findViewById(R.id.layoutOrderItems);
                tvTotal = v.findViewById(R.id.tvTotal);
                btnConfirm = v.findViewById(R.id.btnConfirmScan);
            }
        }
    }
}