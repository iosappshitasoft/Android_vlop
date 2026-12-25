package com.app.alhawanajd.adapter;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.R;
import com.app.model.LocationPlace;

import java.util.ArrayList;
import java.util.List;

public class AddLocationAdapter extends RecyclerView.Adapter<AddLocationAdapter.VH> {

    public interface Listener {
        void onPlaceClick(LocationPlace place);
    }

    private final List<LocationPlace> items = new ArrayList<>();
    private final Listener listener;

    public AddLocationAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<LocationPlace> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_add_location, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        LocationPlace place = items.get(position);
        holder.name.setText(place.getName() != null ? place.getName() : "");
        if (TextUtils.isEmpty(place.getAddress())) {
            holder.address.setVisibility(View.GONE);
        } else {
            holder.address.setVisibility(View.VISIBLE);
            holder.address.setText(place.getAddress());
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPlaceClick(place);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, address;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtPlaceName);
            address = itemView.findViewById(R.id.txtPlaceAddress);
        }
    }
}
