package com.osave.storeops;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.DailyReport;
import com.osave.storeops.util.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DailyReportActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_report);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        EditText etDate = findViewById(R.id.etDate);
        etDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        Spinner spinnerShift = findViewById(R.id.spinnerShift);
        String[] shifts = {"Morning (07:00 - 15:00)", "Evening (15:00 - 22:00)"};
        spinnerShift.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, shifts));

        EditText etRevenue = findViewById(R.id.etRevenue);
        EditText etNotes = findViewById(R.id.etNotes);
        CheckBox cbSop = findViewById(R.id.cbSop);

        findViewById(R.id.btnSubmitReport).setOnClickListener(v -> {
            String revStr = etRevenue.getText().toString().trim();
            if (revStr.isEmpty()) {
                Toast.makeText(this, "Enter estimated revenue", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!cbSop.isChecked()) {
                Toast.makeText(this, "Please confirm the FIFO SOP check", Toast.LENGTH_SHORT).show();
                return;
            }
            DailyReport report = new DailyReport(
                    "rep_" + System.currentTimeMillis(),
                    new SessionManager(this).getName(),
                    etDate.getText().toString().trim(),
                    spinnerShift.getSelectedItem().toString(),
                    Long.parseLong(revStr),
                    etNotes.getText().toString().trim(),
                    true
            );
            SupabaseClient.getInstance().createDailyReport(report, new SupabaseClient.Callback<DailyReport>() {
                @Override
                public void onSuccess(DailyReport result) {
                    Toast.makeText(DailyReportActivity.this, "Daily report submitted!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onError(String message) {
                    Toast.makeText(DailyReportActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
