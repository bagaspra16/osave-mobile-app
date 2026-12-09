package com.osave.storeops.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.osave.storeops.R;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.util.CurrencyFormatter;
import com.osave.storeops.util.ProductImageHelper;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    public interface Listener {
        void onQuantityChanged();
    }

    private List<CartItem> items;
    private final Listener listener;

    public CartAdapter(List<CartItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void updateList(List<CartItem> newItems) {
        this.items = newItems;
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
        h.tvCartMeta.setText(item.unitSize + " · " + item.aisle);
        h.tvCartPrice.setText(CurrencyFormatter.formatRp(item.getSubtotal()));
        h.tvQty.setText(String.valueOf(item.quantity));

        h.btnPlus.setOnClickListener(v -> {
            item.quantity++;
            notifyItemChanged(h.getAdapterPosition());
            listener.onQuantityChanged();
        });

        h.btnMinus.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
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
