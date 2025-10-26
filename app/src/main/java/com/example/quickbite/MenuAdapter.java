package com.example.quickbite;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.VH> {

    public interface OnAddToCartListener {
        void onAddToCart(MenuItem item);
    }

    private Context ctx;
    private List<MenuItem> items;
    private OnAddToCartListener listener;

    public MenuAdapter(Context ctx, List<MenuItem> items, OnAddToCartListener listener) {
        this.ctx = ctx;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_menu, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        MenuItem m = items.get(position);
        holder.tvName.setText(m.name != null ? m.name : "Unnamed");
        holder.tvDesc.setText(m.description != null ? m.description : "");
        // Display price in Bangladeshi Taka
        holder.tvPrice.setText(String.format("৳ %.2f", m.price));
        holder.tvQtyAvailable.setText("Qty: " + m.quantity);
        if (m.imageUrl != null && !m.imageUrl.isEmpty()) {
            Glide.with(ctx).load(m.imageUrl).into(holder.imgMenu);
        } else {
            holder.imgMenu.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAddToCart(m);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgMenu;
        TextView tvName, tvDesc, tvPrice, tvQtyAvailable;
        Button btnAdd;

        VH(@NonNull View itemView) {
            super(itemView);
            imgMenu = itemView.findViewById(R.id.imgMenu);
            tvName = itemView.findViewById(R.id.tvName);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQtyAvailable = itemView.findViewById(R.id.tvQtyAvailable);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }
}