package com.osave.storeops;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.osave.storeops.fragment.CardFragment;
import com.osave.storeops.fragment.CategoriesFragment;
import com.osave.storeops.fragment.HomeFragment;
import com.osave.storeops.fragment.StoreInfoFragment;

public class CustomerMainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_main);

        TextView btnAskStaff = findViewById(R.id.btnAskStaff);
        btnAskStaff.setOnClickListener(v ->
                startActivity(new Intent(this, IssueTicketActivity.class)));

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) selected = new HomeFragment();
            else if (id == R.id.nav_categories) selected = new CategoriesFragment();
            else if (id == R.id.nav_card) selected = new CardFragment();
            else if (id == R.id.nav_store) selected = new StoreInfoFragment();

            if (selected != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selected)
                        .commit();
            }
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void switchToTab(int menuItemId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }
}
