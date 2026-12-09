package com.osave.storeops.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.osave.storeops.LoginActivity;
import com.osave.storeops.R;
import com.osave.storeops.util.SessionManager;

public class StoreInfoFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_store_info, container, false);
        SessionManager session = new SessionManager(requireContext());

        TextView tvStoreTitle = v.findViewById(R.id.tvStoreTitle);
        tvStoreTitle.setText(session.getBranch().split(" - ")[0]);

        v.findViewById(R.id.btnCallEntrance).setOnClickListener(view -> {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+62228001234"));
            startActivity(dial);
        });

        v.findViewById(R.id.btnLogout).setOnClickListener(view -> {
            session.logout();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finishAffinity();
        });

        return v;
    }
}
