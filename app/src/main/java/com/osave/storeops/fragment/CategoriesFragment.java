package com.osave.storeops.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.osave.storeops.ProductListActivity;
import com.osave.storeops.R;

public class CategoriesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_categories, container, false);
        v.findViewById(R.id.rowStaples).setOnClickListener(view -> openCategory("Staples"));
        v.findViewById(R.id.rowSnacks).setOnClickListener(view -> openCategory("Snacks & Drinks"));
        v.findViewById(R.id.rowHousehold).setOnClickListener(view -> openCategory("Household"));
        v.findViewById(R.id.rowPersonal).setOnClickListener(view -> openCategory("Personal Care"));
        return v;
    }

    private void openCategory(String category) {
        Intent i = new Intent(requireContext(), ProductListActivity.class);
        i.putExtra("CATEGORY", category);
        startActivity(i);
    }
}
