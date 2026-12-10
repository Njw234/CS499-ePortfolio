package com.example.nickwilliamscs360project2.ui.inventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nickwilliamscs360project2.R;
import com.example.nickwilliamscs360project2.model.Item;

/**
 * Replaces the original code that built a new row of Views by hand for every item.
 * RecyclerView reuses rows, and DiffUtil only redraws the rows that actually changed.
 */
public class InventoryAdapter extends ListAdapter<Item, InventoryAdapter.ItemViewHolder> {

    /** Row actions are forwarded to the ViewModel through this listener. */
    public interface ItemActionListener {
        void onIncrement(Item item);
        void onDecrement(Item item);
        void onDelete(Item item);
    }

    private static final DiffUtil.ItemCallback<Item> DIFF = new DiffUtil.ItemCallback<Item>() {
        @Override
        public boolean areItemsTheSame(@NonNull Item oldItem, @NonNull Item newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Item oldItem, @NonNull Item newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final ItemActionListener listener;

    public InventoryAdapter(ItemActionListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = getItem(position);
        holder.tvName.setText(item.getName());
        holder.tvQty.setText(String.valueOf(item.getQuantity()));
        holder.btnMinus.setEnabled(!item.isOutOfStock());
        holder.btnMinus.setOnClickListener(v -> listener.onDecrement(item));
        holder.btnPlus.setOnClickListener(v -> listener.onIncrement(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvQty;
        final Button btnMinus;
        final Button btnPlus;
        final Button btnDelete;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvQty = itemView.findViewById(R.id.tvItemQty);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
