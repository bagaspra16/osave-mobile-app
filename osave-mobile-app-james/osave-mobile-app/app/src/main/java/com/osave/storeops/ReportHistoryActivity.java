package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.DailyReport;
import com.osave.storeops.util.CurrencyFormatter;
import java.util.List;

public class ReportHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_history);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        RecyclerView rv = findViewById(R.id.rvReports);
        rv.setLayoutManager(new LinearLayoutManager(this));

        SupabaseClient.getInstance().getDailyReports(new SupabaseClient.Callback<List<DailyReport>>() {
            @Override
            public void onSuccess(List<DailyReport> result) {
                rv.setAdapter(new RecyclerView.Adapter<VH>() {
                    @NonNull @Override
                    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
                        return new VH(v);
                    }
                    @Override
                    public void onBindViewHolder(@NonNull VH h, int pos) {
                        DailyReport r = result.get(pos);
                        h.t1.setText(r.date + " · " + r.shift);
                        h.t2.setText("Revenue: " + CurrencyFormatter.formatRp(r.estimatedRevenue) + " · " + r.staffName);
                        h.itemView.setOnClickListener(v -> {
                            Intent i = new Intent(ReportHistoryActivity.this, ReportDetailActivity.class);
                            i.putExtra("REPORT", r);
                            startActivity(i);
                        });
                    }
                    @Override public int getItemCount() { return result.size(); }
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
