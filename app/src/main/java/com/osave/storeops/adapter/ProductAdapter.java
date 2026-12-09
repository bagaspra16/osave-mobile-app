package com.osave.storeops.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.R;
import com.osave.storeops.model.Product;
import com.osave.storeops.util.CurrencyFormatter;
<<<<<<< HEAD
import com.osave.storeops.util.FavoritesManager;
=======
import com.osave.storeops.util.ProductImageHelper;
>>>>>>> origin/main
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
    private Runnable onFavoritesChanged;

    public ProductAdapter(List<Product> items, boolean staffMode, Listener listener) {
        this.items = items;
        this.staffMode = staffMode;
        this.listener = listener;
    }

    /** Called after the customer taps a heart, so a screen like Favorites can refresh its list. */
    public void setOnFavoritesChanged(Runnable r) {
        this.onFavoritesChanged = r;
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

        // Favorite heart (customers only)
        if (staffMode) {
            h.btnFav.setVisibility(View.GONE);
        } else {
            FavoritesManager favs = new FavoritesManager(h.itemView.getContext());
            h.btnFav.setVisibility(View.VISIBLE);
            renderHeart(h.btnFav, favs.isFavorite(p.id));
            h.btnFav.setOnClickListener(v -> {
                boolean nowFav = favs.toggle(p.id);
                renderHeart(h.btnFav, nowFav);
                Toast.makeText(v.getContext(),
                        nowFav ? p.name + " saved to Favorites" : p.name + " removed from Favorites",
                        Toast.LENGTH_SHORT).show();
                if (onFavoritesChanged != null) onFavoritesChanged.run();
            });
        }
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
        h.btnAction.setOnClickListener(v -> listener.onActionClick(p));
        h.btnOpname.setOnClickListener(v -> listener.onOpnameClick(p));
        h.btnDelete.setOnClickListener(v -> listener.onDeleteClick(p));
    }

    private static void renderHeart(TextView heart, boolean favorite) {
        heart.setText(favorite ? "♥" : "♡");
        heart.setContentDescription(favorite ? "Remove from favorites" : "Add to favorites");
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
<<<<<<< HEAD
        TextView tvProductName, tvUnitBadge, tvProductMeta, tvProductPrice, tvStockBadge, btnAction, btnOpname, btnDelete, btnFav;
=======
        ImageView ivProductImage;
        TextView tvProductName, tvProductMeta, tvProductPrice, tvStockBadge, btnAction, btnOpname, btnDelete;
>>>>>>> origin/main
        LinearLayout layoutStaffActions;

        VH(View v) {
            super(v);
            ivProductImage = v.findViewById(R.id.ivProductImage);
            tvProductName = v.findViewById(R.id.tvProductName);
            tvProductMeta = v.findViewById(R.id.tvProductMeta);
            tvProductPrice = v.findViewById(R.id.tvProductPrice);
            tvStockBadge = v.findViewById(R.id.tvStockBadge);
            btnAction = v.findViewById(R.id.btnAction);
            btnFav = v.findViewById(R.id.btnFav);
            btnOpname = v.findViewById(R.id.btnOpname);
            btnDelete = v.findViewById(R.id.btnDelete);
            layoutStaffActions = v.findViewById(R.id.layoutStaffActions);
        }
    }
}
