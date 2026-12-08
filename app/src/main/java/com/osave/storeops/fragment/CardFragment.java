package com.osave.storeops.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.CheckoutQrActivity;
import com.osave.storeops.R;
import com.osave.storeops.adapter.CartAdapter;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Order;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.SessionManager;
import java.util.List;

public class CardFragment extends Fragment {
    private SessionManager session;
    private List<CartItem> cart;
    private CartAdapter adapter;
    private TextView tvTotal, tvEmptyCart;
    private RadioGroup rgFulfillment;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_card, container, false);
        session = new SessionManager(requireContext());
        tvTotal = v.findViewById(R.id.tvTotal);
        tvEmptyCart = v.findViewById(R.id.tvEmptyCart);
        rgFulfillment = v.findViewById(R.id.rgFulfillment);
        RecyclerView rvCart = v.findViewById(R.id.rvCart);
        Button btnCheckout = v.findViewById(R.id.btnCheckout);

        cart = session.getCart();
        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartAdapter(cart, () -> {
            session.saveCart(cart);
            updateTotal();
        });
        rvCart.setAdapter(adapter);
        updateTotal();

        btnCheckout.setOnClickListener(view -> {
            if (cart.isEmpty()) {
                Toast.makeText(requireContext(), "Your Shopping Card is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            int selectedId = rgFulfillment.getCheckedRadioButtonId();
            String fulfillment = ((RadioButton) v.findViewById(selectedId)).getText().toString();
            long total = calculateTotal();

            Order order = new Order();
            order.orderId = "OSV-" + (System.currentTimeMillis() % 1000000);
            order.customerId = session.getUid();
            order.customerName = session.getName();
            order.fulfillmentType = fulfillment;
            order.items = cart;
            order.totalAmount = total;
            order.status = "READY_TO_SCAN";
            order.visitRating = 0;

            btnCheckout.setEnabled(false);
            SupabaseClient.getInstance().createOrder(order, new SupabaseClient.Callback<Order>() {
                @Override
                public void onSuccess(Order result) {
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
                    btnCheckout.setEnabled(true);
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (session != null && adapter != null) {
            cart = session.getCart();
            adapter.updateList(cart);
            updateTotal();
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
