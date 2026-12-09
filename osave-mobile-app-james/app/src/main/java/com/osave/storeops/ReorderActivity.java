package com.osave.storeops;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.Product;
import com.osave.storeops.model.ReorderRequest;
import java.util.ArrayList;
import java.util.List;

public class ReorderActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reorder);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        RecyclerView rv = findViewById(R.id.rvReorders);
        rv.setLayoutManager(new LinearLayoutManager(this));

        SupabaseClient.getInstance().getProducts(null, new SupabaseClient.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                List<Product> lowStock = new ArrayList<>();
                for (Product p : result) {
                    if (p.stock < 5) lowStock.add(p);
                }
                rv.setAdapter(new RecyclerView.Adapter<VH>() {
                    @NonNull @Override
                    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
                        return new VH(v);
                    }
                    @Override
                    public void onBindViewHolder(@NonNull VH h, int pos) {
                        Product p = lowStock.get(pos);
                        h.t1.setText(p.name + " (" + p.unitSize + ")");
                        h.t2.setText("Current stock: " + p.stock + " · Tap to request +20 from DC");
                        h.itemView.setOnClickListener(v -> {
                            ReorderRequest req = new ReorderRequest("reo_" + System.currentTimeMillis(), p.id, p.name, 20, "Ordered");
                            SupabaseClient.getInstance().createReorder(req, new SupabaseClient.Callback<ReorderRequest>() {
                                @Override
                                public void onSuccess(ReorderRequest r) {
                                    Toast.makeText(ReorderActivity.this, "DC Reorder sent for " + p.name, Toast.LENGTH_SHORT).show();
                                }
                                @Override public void onError(String m) {}
                            });
                        });
                    }
                    @Override public int getItemCount() { return lowStock.size(); }
                });
            }
            @Override public void onError(String message) {}
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView t1, t2;
        VH(View v) {
            super(v);
            t1 = v.findViewById(android.R.id.text1);
            t2 = v.findViewById(android.R.id.text2);
        }
    }
}
