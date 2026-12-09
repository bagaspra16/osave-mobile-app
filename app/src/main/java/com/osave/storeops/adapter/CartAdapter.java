package com.osave.storeops.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.R;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.ProductImageHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    public interface Listener {
        void onQuantityChanged();
        void onRequestStockReload();
    }

    private List<CartItem> items;
    private Map<String, Integer> stockMap = new HashMap<>();
    private boolean stockLoaded = false;
    private final Listener listener;

    public CartAdapter(List<CartItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void updateList(List<CartItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    public void updateStockMap(Map<String, Integer> newStockMap) {
        this.stockMap = newStockMap != null ? newStockMap : new HashMap<>();
        this.stockLoaded = true;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem item = items.get(position);
        h.ivCartImage.setImageResource(ProductImageHelper.getProductImageRes(
                h.itemView.getContext(), item.productId, item.productName));
        h.tvCartName.setText(item.productName);
        h.tvCartPrice.setText(CurrencyFormatter.formatRp(item.getSubtotal()));
        h.tvQty.setText(String.valueOf(item.quantity));

        if (!stockLoaded) {
            h.tvCartMeta.setText(item.unitSize + " · " + item.aisle + " · Checking stock...");
            h.tvCartMeta.setTextColor(h.itemView.getContext().getColor(R.color.muted_gray));
            h.btnPlus.setAlpha(0.4f);
        } else {
            int available = stockMap.containsKey(item.productId) ? stockMap.get(item.productId) : 0;
            if (available <= 0) {
                h.tvCartMeta.setText(item.unitSize + " · " + item.aisle + " · Stok habis (0)");
                h.tvCartMeta.setTextColor(h.itemView.getContext().getColor(R.color.value_red));
            } else if (item.quantity > available) {
                h.tvCartMeta.setText(item.unitSize + " · " + item.aisle + " · Melebihi stok (sisa " + available + ")");
                h.tvCartMeta.setTextColor(h.itemView.getContext().getColor(R.color.value_red));
            } else {
                h.tvCartMeta.setText(item.unitSize + " · " + item.aisle + " · Stok: " + available);
                h.tvCartMeta.setTextColor(h.itemView.getContext().getColor(R.color.muted_gray));
            }
            h.btnPlus.setAlpha(item.quantity >= available ? 0.35f : 1.0f);
        }

        h.btnPlus.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            if (!stockLoaded) {
                Toast.makeText(v.getContext(), "Sedang memuat stok terbaru, coba sebentar lagi...", Toast.LENGTH_SHORT).show();
                listener.onRequestStockReload();
                return;
            }

            int available = stockMap.containsKey(item.productId) ? stockMap.get(item.productId) : 0;
            if (available <= 0) {
                Toast.makeText(v.getContext(),
                        "Stok " + item.productName + " sedang habis (0)",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (item.quantity >= available) {
                Toast.makeText(v.getContext(),
                        "Maksimal pembelian " + item.productName + " hanya " + available + " (sesuai stok)",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            item.quantity++;
            notifyItemChanged(pos);
            listener.onQuantityChanged();
        });

        h.btnMinus.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            if (item.quantity > 1) {
                item.quantity--;
                notifyItemChanged(pos);
            } else {
                items.remove(pos);
                notifyItemRemoved(pos);
            }
            listener.onQuantityChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivCartImage;
        TextView tvCartName, tvCartMeta, tvCartPrice, tvQty, btnMinus, btnPlus;

        VH(View v) {
            super(v);
            ivCartImage = v.findViewById(R.id.ivCartImage);
            tvCartName = v.findViewById(R.id.tvCartName);
            tvCartMeta = v.findViewById(R.id.tvCartMeta);
            tvCartPrice = v.findViewById(R.id.tvCartPrice);
            tvQty = v.findViewById(R.id.tvQty);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnPlus = v.findViewById(R.id.btnPlus);
        }
    }
}