package com.osave.storeops.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.CheckoutQrActivity;
import com.osave.storeops.CustomerMainActivity;
import com.osave.storeops.ProductDetailActivity;
import com.osave.storeops.ProductListActivity;
import com.osave.storeops.R;
import com.osave.storeops.adapter.ProductAdapter;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Order;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private View cardActivePickup;
    private TextView tvActivePickupInfo;
    private EditText etSearch;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        session = new SessionManager(requireContext());
        cardActivePickup = v.findViewById(R.id.cardActivePickup);
        tvActivePickupInfo = v.findViewById(R.id.tvActivePickupInfo);
        TextView tvStoreName = v.findViewById(R.id.tvStoreName);
        tvStoreName.setText(session.getBranch().split(" - ")[0]);

        v.findViewById(R.id.cardNearestStore).setOnClickListener(view -> {
            if (getActivity() instanceof CustomerMainActivity) {
                ((CustomerMainActivity) getActivity()).switchToTab(R.id.nav_store);
            }
        });

        v.findViewById(R.id.tvBrowseStaples).setOnClickListener(view -> openCategory("Staples"));
        v.findViewById(R.id.catStaples).setOnClickListener(view -> openCategory("Staples"));
        v.findViewById(R.id.catSnacks).setOnClickListener(view -> openCategory("Snacks & Drinks"));
        v.findViewById(R.id.catHousehold).setOnClickListener(view -> openCategory("Household"));
        v.findViewById(R.id.catPersonal).setOnClickListener(view -> openCategory("Personal Care"));
        v.findViewById(R.id.tvViewAll).setOnClickListener(view -> openCategory(""));

        RecyclerView rvDeals = v.findViewById(R.id.rvDeals);
        rvDeals.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(new ArrayList<>(), false, new ProductAdapter.Listener() {
            @Override
            public void onProductClick(Product product) {
                Intent i = new Intent(requireContext(), ProductDetailActivity.class);
                i.putExtra("PRODUCT", product);
                startActivity(i);
            }

            @Override
            public void onActionClick(Product product) {
                if (product.isInStock()) {
                    boolean added = session.addToCartWithStockCheck(
                            new CartItem(product.id, product.name, product.unitSize, product.aisle, 1, product.price),
                            product.stock);
                    if (added) {
                        Toast.makeText(requireContext(), product.name + " added to Card", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Stok " + product.name + " hanya tersisa " + product.stock, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    onProductClick(product);
                }
            }

            @Override public void onOpnameClick(Product product) {}
            @Override public void onDeleteClick(Product product) {}
        });
        rvDeals.setAdapter(adapter);

        etSearch = v.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadDeals();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadActivePickupOrder();
        loadDeals();
    }

    private void loadActivePickupOrder() {
        if (session == null || cardActivePickup == null) return;
        SupabaseClient.getInstance().getActiveCustomerOrders(session.getUid(), new SupabaseClient.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                if (!isAdded()) return;
                if (result != null && !result.isEmpty()) {
                    Order active = result.get(0);
                    cardActivePickup.setVisibility(View.VISIBLE);
                    tvActivePickupInfo.setText("Order #" + active.orderId + " · "
                            + CurrencyFormatter.formatRp(active.totalAmount) + " · Tap to show QR");
                    cardActivePickup.setOnClickListener(view -> {
                        Intent i = new Intent(requireContext(), CheckoutQrActivity.class);
                        i.putExtra("ORDER", active);
                        startActivity(i);
                    });
                } else {
                    cardActivePickup.setVisibility(View.GONE);
                }
            }
            @Override public void onError(String message) {}
        });
    }

    private void loadDeals() {
        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                if (!isAdded()) return;
                allProducts = result;
                String currentQuery = etSearch != null ? etSearch.getText().toString() : "";
                filter(currentQuery);
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void filter(String query) {
        if (query.trim().isEmpty()) {
            int limit = Math.min(5, allProducts.size());
            adapter.updateList(allProducts.subList(0, limit));
            return;
        }
        List<Product> filtered = new ArrayList<>();
        String q = query.toLowerCase();
        for (Product p : allProducts) {
            if (p.name.toLowerCase().contains(q) || p.category.toLowerCase().contains(q)) {
                filtered.add(p);
            }
        }
        adapter.updateList(filtered);
    }

    private void openCategory(String category) {
        Intent i = new Intent(requireContext(), ProductListActivity.class);
        i.putExtra("CATEGORY", category);
        startActivity(i);
    }
}