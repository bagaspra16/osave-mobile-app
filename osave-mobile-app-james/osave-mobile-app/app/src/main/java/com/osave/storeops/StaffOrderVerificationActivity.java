package com.osave.storeops;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Order;
import com.osave.storeops.util.CurrencyFormatter;
import java.util.ArrayList;
import java.util.List;

public class StaffOrderVerificationActivity extends AppCompatActivity {
    private RecyclerView rv;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_orders);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        rv = findViewById(R.id.rvOrders);
        tvEmpty = findViewById(R.id.tvEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        loadOrders();
    }

    private void loadOrders() {
        SupabaseClient.getInstance().getPendingOrders(new SupabaseClient.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new OrderAdapter(result));
            }
            @Override
            public void onError(String message) {
                Toast.makeText(StaffOrderVerificationActivity.this, message, Toast.LENGTH_SHORT).show();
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
            h.btnConfirm.setOnClickListener(v -> {
                h.btnConfirm.setEnabled(false);
                SupabaseClient.getInstance().completeOrderAndDeductStock(o, new SupabaseClient.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        Toast.makeText(StaffOrderVerificationActivity.this, "Order completed & stock deducted!", Toast.LENGTH_SHORT).show();
                        loadOrders();
                    }
                    @Override
                    public void onError(String message) {
                        h.btnConfirm.setEnabled(true);
                        Toast.makeText(StaffOrderVerificationActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvOrderId, tvCustomer, tvTotal;
            Button btnConfirm;
            VH(View v) {
                super(v);
                tvOrderId = v.findViewById(R.id.tvOrderId);
                tvCustomer = v.findViewById(R.id.tvCustomer);
                tvTotal = v.findViewById(R.id.tvTotal);
                btnConfirm = v.findViewById(R.id.btnConfirmScan);
            }
        }
    }
}
