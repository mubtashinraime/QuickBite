package com.example.quickbite;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface OnQuantityChange {
        void onQtyChanged(int position, int newQty);
    }

    private Context ctx;
    private List<CartItem> items;
    private OnQuantityChange listener;

    public CartAdapter(Context ctx, List<CartItem> items, OnQuantityChange listener) {
        this.ctx = ctx;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CartItem c = items.get(position);
        holder.tvName.setText(c.name);
        holder.tvQty.setText(String.valueOf(c.qty));
        // Subtotal displayed in Taka
        holder.tvSubtotal.setText(String.format("৳ %.2f", c.getSubtotal()));

        holder.btnPlus.setOnClickListener(v -> {
            c.qty++;
            notifyItemChanged(position);
            if (listener != null) listener.onQtyChanged(position, c.qty);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (c.qty > 1) {
                c.qty--;
                notifyItemChanged(position);
                if (listener != null) listener.onQtyChanged(position, c.qty);
            } else {
                // remove item when qty becomes 0
                items.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, items.size());
                if (listener != null) listener.onQtyChanged(position, 0);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            // remove item on long press
            items.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, items.size());
            if (listener != null) listener.onQtyChanged(position, 0);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvQty, tvSubtotal;
        Button btnPlus, btnMinus;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCartName);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            tvSubtotal = itemView.findViewById(R.id.tvCartSubtotal);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}