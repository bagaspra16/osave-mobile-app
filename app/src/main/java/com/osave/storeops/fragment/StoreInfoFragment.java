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
        TextView tvStoreAddress = v.findViewById(R.id.tvStoreAddress);
        String branch = session.getBranch();
        tvStoreTitle.setText(branch.split(" - ")[0]);
        tvStoreAddress.setText(resolveAddress(branch));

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

    private String resolveAddress(String branch) {
        if (branch.contains("Cikarang")) {
            return "Jl. Niaga Raya Kav. 8, Cikarang Jababeka";
        } else if (branch.contains("Depok")) {
            return "Jl. Raya Citayam No. 45, Depok";
        }
        return "12 Melati Street, Bandung";
    }
}
