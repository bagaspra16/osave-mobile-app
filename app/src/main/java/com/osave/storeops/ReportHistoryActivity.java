package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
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
        TextView tvEmpty = findViewById(R.id.tvEmptyReports);
        rv.setLayoutManager(new LinearLayoutManager(this));

        SupabaseClient.getInstance().getDailyReports(new SupabaseClient.Callback<List<DailyReport>>() {
            @Override
            public void onSuccess(List<DailyReport> result) {
                tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new RecyclerView.Adapter<VH>() {
                    @NonNull @Override
                    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                        LinearLayout card = new LinearLayout(parent.getContext());
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
                        card.setLayoutParams(lp);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setBackgroundResource(R.drawable.bg_card_white);
                        int pad = (int) (16 * getResources().getDisplayMetrics().density);
                        card.setPadding(pad, pad, pad, pad);

                        TextView t1 = new TextView(parent.getContext());
                        t1.setTextSize(15f);
                        t1.setTypeface(null, android.graphics.Typeface.BOLD);
                        t1.setTextColor(getColor(R.color.charcoal));

                        TextView t2 = new TextView(parent.getContext());
                        t2.setTextSize(13f);
                        t2.setTextColor(getColor(R.color.value_red));
                        t2.setPadding(0, 4, 0, 0);

                        TextView t3 = new TextView(parent.getContext());
                        t3.setTextSize(12f);
                        t3.setTextColor(getColor(R.color.muted_gray));
                        t3.setPadding(0, 4, 0, 0);

                        card.addView(t1);
                        card.addView(t2);
                        card.addView(t3);
                        return new VH(card, t1, t2, t3);
                    }
                    @Override
                    public void onBindViewHolder(@NonNull VH h, int pos) {
                        DailyReport r = result.get(pos);
                        h.t1.setText(r.date + " · " + r.shift);
                        h.t2.setText("Revenue: " + CurrencyFormatter.formatRp(r.estimatedRevenue));
                        h.t3.setText("Staff: " + r.staffName + (r.sopChecked ? " · FIFO SOP ✓" : ""));
                        h.itemView.setOnClickListener(v -> {
                            Intent i = new Intent(ReportHistoryActivity.this, ReportDetailActivity.class);
                            i.putExtra("REPORT", r);
                            startActivity(i);
                        });
                    }
                    @Override public int getItemCount() { return result.size(); }
                });
            }
            @Override
            public void onError(String message) {
                Toast.makeText(ReportHistoryActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView t1, t2, t3;
        VH(View v, TextView t1, TextView t2, TextView t3) {
            super(v);
            this.t1 = t1;
            this.t2 = t2;
            this.t3 = t3;
        }
    }
}
