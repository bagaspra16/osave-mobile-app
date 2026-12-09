package com.osave.storeops;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.model.DailyReport;
import com.osave.storeops.util.CurrencyFormatter;

public class ReportDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_detail);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        DailyReport r = (DailyReport) getIntent().getSerializableExtra("REPORT");
        if (r == null) { finish(); return; }

        String body = "Staff: " + r.staffName + "\n"
                + "Date: " + r.date + "\n"
                + "Shift: " + r.shift + "\n"
                + "Estimated Revenue: " + CurrencyFormatter.formatRp(r.estimatedRevenue) + "\n"
                + "FIFO SOP Checked: " + (r.sopChecked ? "Yes ✓" : "No") + "\n\n"
                + "Notes:\n" + (r.notes != null && !r.notes.isEmpty() ? r.notes : "-");
        ((TextView) findViewById(R.id.tvReportBody)).setText(body);
    }
}
