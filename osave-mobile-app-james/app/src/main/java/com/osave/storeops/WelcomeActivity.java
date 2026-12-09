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
        setContentView(R.layout.activity_welcome);

        SessionManager session = new SessionManager(this);
        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        btnGetStarted.setOnClickListener(v -> {
            if (session.isLoggedIn()) {
                if ("staff".equals(session.getRole())) {
                    startActivity(new Intent(this, StaffDashboardActivity.class));
                } else {
                    startActivity(new Intent(this, CustomerMainActivity.class));
                }
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        });
    }
}
