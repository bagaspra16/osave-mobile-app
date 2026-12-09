package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.UserProfile;
import com.osave.storeops.util.SessionManager;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        EditText etFullName = findViewById(R.id.etFullName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Spinner spinnerBranch = findViewById(R.id.spinnerBranch);
        RadioGroup rgMemberType = findViewById(R.id.rgMemberType);
        CheckBox cbTerms = findViewById(R.id.cbTerms);
        Button btnRegister = findViewById(R.id.btnRegister);

        String[] branches = {
                "O!Save Melati - Bandung",
                "O!Save Cikarang Jababeka",
                "O!Save Depok Citayam"
        };
        spinnerBranch.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, branches));

        btnRegister.setOnClickListener(v -> {
            String name = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String branch = spinnerBranch.getSelectedItem().toString();
            int checkedId = rgMemberType.getCheckedRadioButtonId();
            if (checkedId == -1) {
                Toast.makeText(this, "Please select customer type", Toast.LENGTH_SHORT).show();
                return;
            }
            String memberType = ((RadioButton) findViewById(checkedId)).getText().toString();

            if (name.isEmpty()) {
                etFullName.setError("Full name is required");
                etFullName.requestFocus();
                return;
            }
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
            if (!cbTerms.isChecked()) {
                Toast.makeText(this, "Please agree to the 100% Price Guarantee T&C", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegister.setEnabled(false);
            SupabaseClient.getInstance().registerCustomer(name, email, password, branch, memberType,
                    new SupabaseClient.Callback<UserProfile>() {
                        @Override
                        public void onSuccess(UserProfile user) {
                            btnRegister.setEnabled(true);
                            new SessionManager(RegisterActivity.this).saveSession(
                                    user.uid, user.name, user.email, user.role, user.branch);
                            startActivity(new Intent(RegisterActivity.this, CustomerMainActivity.class));
                            finishAffinity();
                        }

                        @Override
                        public void onError(String message) {
                            btnRegister.setEnabled(true);
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}