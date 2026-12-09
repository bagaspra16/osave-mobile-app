package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.UserProfile;
import com.osave.storeops.util.SessionManager;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvQuickDemo = findViewById(R.id.tvQuickDemo);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        tvQuickDemo.setOnClickListener(v -> {
            etEmail.setText("staf@osave.id");
            etPassword.setText("123456");
            etEmail.setError(null);
            etPassword.setError(null);
        });

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email address");
                etEmail.requestFocus();
                return;
            }
            if (password.length() < 6) {
                etPassword.setError("Password must be at least 6 characters");
                etPassword.requestFocus();
                return;
            }

            btnLogin.setEnabled(false);
            SupabaseClient.getInstance().login(email, password, new SupabaseClient.Callback<UserProfile>() {
                @Override
                public void onSuccess(UserProfile user) {
                    btnLogin.setEnabled(true);
                    new SessionManager(LoginActivity.this).saveSession(
                            user.uid, user.name, user.email, user.role, user.branch);
                    if ("staff".equals(user.role)) {
                        startActivity(new Intent(LoginActivity.this, StaffDashboardActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, CustomerMainActivity.class));
                    }
                    finish();
                }

                @Override
                public void onError(String message) {
                    btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}