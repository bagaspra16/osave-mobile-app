package com.osave.storeops.fragment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.osave.storeops.CheckoutQrActivity;
import com.osave.storeops.R;
import com.osave.storeops.adapter.CartAdapter;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Order;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.SessionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardFragment extends Fragment {
    private SessionManager session;
    private List<CartItem> cart;
    private CartAdapter adapter;
    private TextView tvTotal, tvEmptyCart;
    private Button btnCheckout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_card, container, false);
        session = new SessionManager(requireContext());
        tvTotal = v.findViewById(R.id.tvTotal);
        tvEmptyCart = v.findViewById(R.id.tvEmptyCart);
        RecyclerView rvCart = v.findViewById(R.id.rvCart);
        btnCheckout = v.findViewById(R.id.btnCheckout);

        cart = session.getCart();
        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartAdapter(cart, new CartAdapter.Listener() {
            @Override
            public void onQuantityChanged() {
                session.saveCart(cart);
                updateTotal();
            }

            @Override
            public void onRequestStockReload() {
                loadLatestStock();
            }
        });
        rvCart.setAdapter(adapter);
        updateTotal();
        loadLatestStock();

        btnCheckout.setOnClickListener(view -> {
            if (cart.isEmpty()) {
                Toast.makeText(requireContext(), "Your Shopping Card is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            validateStockAndProceed(this::showPaymentDialog);
        });

        return v;
    }

    private void loadLatestStock() {
        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                if (!isAdded() || adapter == null) return;
                Map<String, Integer> map = new HashMap<>();
                if (result != null) {
                    for (Product p : result) {
                        if (p.id != null) {
                            map.put(p.id, p.stock);
                        }
                    }
                }
                adapter.updateStockMap(map);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Gagal memuat stok: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void validateStockAndProceed(Runnable onValid) {
        btnCheckout.setEnabled(false);
        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                if (!isAdded()) return;
                btnCheckout.setEnabled(true);

                Map<String, Integer> stockMap = new HashMap<>();
                if (products != null) {
                    for (Product p : products) {
                        if (p.id != null) {
                            stockMap.put(p.id, p.stock);
                        }
                    }
                }
                adapter.updateStockMap(stockMap);

                Map<String, Integer> requestedQty = new HashMap<>();
                Map<String, String> itemNames = new HashMap<>();
                for (CartItem item : cart) {
                    if (item.productId == null) continue;
                    int prev = requestedQty.containsKey(item.productId) ? requestedQty.get(item.productId) : 0;
                    requestedQty.put(item.productId, prev + item.quantity);
                    itemNames.put(item.productId, item.productName);
                }

                StringBuilder errors = new StringBuilder();
                for (Map.Entry<String, Integer> entry : requestedQty.entrySet()) {
                    String pid = entry.getKey();
                    int req = entry.getValue();
                    String name = itemNames.get(pid);
                    int available = stockMap.containsKey(pid) ? stockMap.get(pid) : 0;

                    if (available <= 0) {
                        errors.append("• ").append(name).append(" sedang habis (stok: 0)\n");
                    } else if (req > available) {
                        errors.append("• ").append(name)
                                .append(" dipesan ").append(req)
                                .append(", stok tersisa ").append(available).append("\n");
                    }
                }

                if (errors.length() > 0) {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Stok Tidak Mencukupi")
                            .setMessage("Pesanan tidak dapat diproses karena jumlah melebihi stok:\n\n"
                                    + errors.toString().trim()
                                    + "\n\nSilakan kurangi atau hapus barang tersebut terlebih dahulu.")
                            .setPositiveButton("OK", null)
                            .show();
                    return;
                }

                onValid.run();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                btnCheckout.setEnabled(true);
                Toast.makeText(requireContext(), "Gagal mengecek stok: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showPaymentDialog() {
        long total = calculateTotal();
        String orderId = "OSV-" + (System.currentTimeMillis() % 1000000);

        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        TextView tvAmount = new TextView(requireContext());
        tvAmount.setText("Total: " + CurrencyFormatter.formatRp(total));
        tvAmount.setTextColor(requireContext().getColor(R.color.value_red));
        tvAmount.setTextSize(20f);
        tvAmount.setTypeface(null, android.graphics.Typeface.BOLD);
        container.addView(tvAmount);

        TextView tvMethodLabel = new TextView(requireContext());
        tvMethodLabel.setText("Select Payment Method:");
        tvMethodLabel.setTextColor(requireContext().getColor(R.color.charcoal));
        tvMethodLabel.setPadding(0, pad / 2, 0, pad / 4);
        container.addView(tvMethodLabel);

        RadioGroup rgMethod = new RadioGroup(requireContext());
        RadioButton rbQris = new RadioButton(requireContext());
        rbQris.setId(View.generateViewId());
        rbQris.setText("QRIS (Scan & Pay)");
        RadioButton rbVa = new RadioButton(requireContext());
        rbVa.setId(View.generateViewId());
        rbVa.setText("Transfer Bank / Virtual Account");
        rgMethod.addView(rbQris);
        rgMethod.addView(rbVa);
        rgMethod.check(rbQris.getId());
        container.addView(rgMethod);

        LinearLayout qrisBox = new LinearLayout(requireContext());
        qrisBox.setOrientation(LinearLayout.VERTICAL);
        qrisBox.setGravity(Gravity.CENTER_HORIZONTAL);
        qrisBox.setPadding(0, pad / 2, 0, pad / 4);

        ImageView ivQris = new ImageView(requireContext());
        int qrSize = (int) (170 * getResources().getDisplayMetrics().density);
        ivQris.setLayoutParams(new LinearLayout.LayoutParams(qrSize, qrSize));
        try {
            Bitmap bmp = new BarcodeEncoder().encodeBitmap(
                    "OSAVE-QRIS:" + orderId + ":IDR" + total,
                    BarcodeFormat.QR_CODE, 400, 400);
            ivQris.setImageBitmap(bmp);
        } catch (Exception ignored) {}
        qrisBox.addView(ivQris);

        TextView tvQrisHint = new TextView(requireContext());
        tvQrisHint.setText("Scan QRIS using GoPay, OVO, DANA, or Mobile Banking");
        tvQrisHint.setTextSize(12f);
        tvQrisHint.setGravity(Gravity.CENTER);
        tvQrisHint.setTextColor(requireContext().getColor(R.color.muted_gray));
        qrisBox.addView(tvQrisHint);
        container.addView(qrisBox);

        LinearLayout vaBox = new LinearLayout(requireContext());
        vaBox.setOrientation(LinearLayout.VERTICAL);
        vaBox.setPadding(0, pad / 2, 0, pad / 4);
        vaBox.setVisibility(View.GONE);

        TextView tvVaTitle = new TextView(requireContext());
        tvVaTitle.setText("Virtual Account Number (BCA / Mandiri / BRI):");
        tvVaTitle.setTextSize(12f);
        tvVaTitle.setTextColor(requireContext().getColor(R.color.muted_gray));
        vaBox.addView(tvVaTitle);

        TextView tvVaNumber = new TextView(requireContext());
        tvVaNumber.setText("8801081234567890");
        tvVaNumber.setTextSize(18f);
        tvVaNumber.setTypeface(null, android.graphics.Typeface.BOLD);
        tvVaNumber.setTextColor(requireContext().getColor(R.color.deep_red));
        tvVaNumber.setPadding(0, 6, 0, 6);
        vaBox.addView(tvVaNumber);
        container.addView(vaBox);

        rgMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == rbQris.getId()) {
                qrisBox.setVisibility(View.VISIBLE);
                vaBox.setVisibility(View.GONE);
            } else {
                qrisBox.setVisibility(View.GONE);
                vaBox.setVisibility(View.VISIBLE);
            }
        });

        new AlertDialog.Builder(requireContext())
                .setTitle("In-App Payment")
                .setView(container)
                .setPositiveButton("Saya Sudah Bayar (Confirm Payment)", (dialog, which) ->
                        validateStockAndProceed(() -> submitPaidOrder(orderId, total)))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void submitPaidOrder(String orderId, long total) {
        Order order = new Order();
        order.orderId = orderId;
        order.customerId = session.getUid();
        order.customerName = session.getName();
        order.fulfillmentType = "Store Pickup";
        order.items = new ArrayList<>(cart);
        order.totalAmount = total;
        order.status = "Pending";
        order.visitRating = 0;

        btnCheckout.setEnabled(false);
        SupabaseClient.getInstance().createOrder(order, new SupabaseClient.Callback<Order>() {
            @Override
            public void onSuccess(Order result) {
                if (!isAdded()) return;
                btnCheckout.setEnabled(true);
                session.clearCart();
                cart.clear();
                adapter.updateList(cart);
                updateTotal();
                Intent i = new Intent(requireContext(), CheckoutQrActivity.class);
                i.putExtra("ORDER", result);
                startActivity(i);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                btnCheckout.setEnabled(true);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (session != null && adapter != null) {
            cart = session.getCart();
            adapter.updateList(cart);
            updateTotal();
            loadLatestStock();
        }
    }

    private long calculateTotal() {
        long sum = 0;
        for (CartItem item : cart) sum += item.getSubtotal();
        return sum;
    }

    private void updateTotal() {
        tvEmptyCart.setVisibility(cart.isEmpty() ? View.VISIBLE : View.GONE);
        tvTotal.setText(CurrencyFormatter.formatRp(calculateTotal()));
    }
}