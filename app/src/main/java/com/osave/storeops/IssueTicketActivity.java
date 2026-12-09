package com.osave.storeops;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.IssueTicket;
import com.osave.storeops.util.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IssueTicketActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_ticket);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        Spinner spinner = findViewById(R.id.spinnerIssueType);
        String[] types = {"Price Guarantee Check", "Product Availability", "POS / IT Issue", "Store Feedback"};
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        EditText etDesc = findViewById(R.id.etDescription);
        SessionManager session = new SessionManager(this);

        findViewById(R.id.btnSubmitWhatsApp).setOnClickListener(v -> {
            String desc = etDesc.getText().toString().trim();
            if (desc.isEmpty()) {
                Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show();
                return;
            }
            String type = spinner.getSelectedItem().toString();
            saveTicket(session, type, desc, () -> {
                Intent sendIntent = new Intent(Intent.ACTION_SEND);
                sendIntent.setType("text/plain");
                sendIntent.putExtra(Intent.EXTRA_TEXT, "[O!Save " + type + "] " + desc + " - " + session.getName());
                startActivity(Intent.createChooser(sendIntent, "Send to O!Save Staff"));
            });
        });

        findViewById(R.id.btnSubmitEmail).setOnClickListener(v -> {
            String desc = etDesc.getText().toString().trim();
            if (desc.isEmpty()) {
                Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show();
                return;
            }
            String type = spinner.getSelectedItem().toString();
            saveTicket(session, type, desc, () -> {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@osave.id"));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "O!Save Ticket: " + type);
                emailIntent.putExtra(Intent.EXTRA_TEXT, desc);
                startActivity(Intent.createChooser(emailIntent, "Send Email"));
            });
        });
    }

    private void saveTicket(SessionManager session, String type, String desc, Runnable onDone) {
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        IssueTicket ticket = new IssueTicket("tkt_" + System.currentTimeMillis(), session.getName(), session.getRole(), type, desc, ts);
        SupabaseClient.getInstance().createIssueTicket(ticket, new SupabaseClient.Callback<IssueTicket>() {
            @Override public void onSuccess(IssueTicket result) { onDone.run(); }
            @Override public void onError(String message) { onDone.run(); }
        });
    }
}
