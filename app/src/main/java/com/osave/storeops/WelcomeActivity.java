package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.util.SessionManager;

public class WelcomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) {
            navigateToDashboard(session);
            return;
        }

        setContentView(R.layout.activity_welcome);

        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void navigateToDashboard(SessionManager session) {
        if ("staff".equals(session.getRole())) {
            startActivity(new Intent(this, StaffDashboardActivity.class));
        } else {
            startActivity(new Intent(this, CustomerMainActivity.class));
        }
        finish();
    }
}
