package com.osave.storeops.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.R;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.ProductImageHelper;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {
    public interface Listener {
        void onProductClick(Product product);
        void onActionClick(Product product);
        void onOpnameClick(Product product);
        void onDeleteClick(Product product);
    }

    private List<Product> items;
    private final boolean staffMode;
    private final Listener listener;

    public ProductAdapter(List<Product> items, boolean staffMode, Listener listener) {
        this.items = items;
        this.staffMode = staffMode;
        this.listener = listener;
    }

    public void updateList(List<Product> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = items.get(position);
        h.tvProductName.setText(p.name);
        h.ivProductImage.setImageResource(ProductImageHelper.getProductImageRes(
                h.itemView.getContext(), p.id, p.name));
        h.tvProductMeta.setText(p.unitSize + " · " + p.aisle);
        h.tvProductPrice.setText(CurrencyFormatter.formatRp(p.price));

        if (p.isInStock()) {
            h.tvStockBadge.setText(staffMode ? "✓ Stock: " + p.stock : "✓ In stock");
            h.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_in_stock);
            h.tvStockBadge.setTextColor(h.itemView.getContext().getColor(R.color.deep_red));
            h.btnAction.setText(staffMode ? "Edit" : "Add");
            h.btnAction.setBackgroundResource(R.drawable.bg_button_primary);
            h.btnAction.setTextColor(h.itemView.getContext().getColor(R.color.white));
        } else {
            h.tvStockBadge.setText(staffMode ? "Out of stock (0)" : "Out of stock");
            h.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_out_stock);
            h.tvStockBadge.setTextColor(h.itemView.getContext().getColor(R.color.out_of_stock_text));
            h.btnAction.setText(staffMode ? "Edit" : "View");
            h.btnAction.setBackgroundResource(R.drawable.bg_button_secondary);
            h.btnAction.setTextColor(h.itemView.getContext().getColor(R.color.value_red));
        }

        h.layoutStaffActions.setVisibility(staffMode ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
        h.btnAction.setOnClickListener(v -> listener.onActionClick(p));
        h.btnOpname.setOnClickListener(v -> listener.onOpnameClick(p));
        h.btnDelete.setOnClickListener(v -> listener.onDeleteClick(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName, tvProductMeta, tvProductPrice, tvStockBadge, btnAction, btnOpname, btnDelete;
        LinearLayout layoutStaffActions;

        VH(View v) {
            super(v);
            ivProductImage = v.findViewById(R.id.ivProductImage);
            tvProductName = v.findViewById(R.id.tvProductName);
            tvProductMeta = v.findViewById(R.id.tvProductMeta);
            tvProductPrice = v.findViewById(R.id.tvProductPrice);
            tvStockBadge = v.findViewById(R.id.tvStockBadge);
            btnAction = v.findViewById(R.id.btnAction);
            btnOpname = v.findViewById(R.id.btnOpname);
            btnDelete = v.findViewById(R.id.btnDelete);
            layoutStaffActions = v.findViewById(R.id.layoutStaffActions);
        }
    }
}
