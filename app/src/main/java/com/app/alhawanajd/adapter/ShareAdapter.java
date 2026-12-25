package com.app.alhawanajd.adapter;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.R;
import com.app.audiotrimmer.views.CircleImageView;
import com.app.audiotrimmer.views.CustomTextView;
import com.app.model.ShareItem;
import com.bumptech.glide.Glide;

import java.util.List;

public class ShareAdapter extends RecyclerView.Adapter<ShareAdapter.ViewHolder> {

    public List<ShareItem> list;
    OnShareClick listener;

    public interface OnShareClick {
        void onClick(ShareItem item);
    }

    public ShareAdapter(List<ShareItem> list, OnShareClick listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.share_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShareItem item = list.get(position);

        // Reset tint/fill so recycled views don't keep pin styling
        holder.icon.clearColorFilter();
        holder.icon.setFillColor(Color.TRANSPARENT);

        // Default 10dp; assets PNG uses higher padding so glyph matches Download/GIF size
        int padDp = item.getIconPaddingDp() > 0 ? item.getIconPaddingDp() : 10;
        int pad = dp(holder, padDp);
        holder.icon.setPadding(pad, pad, pad, pad);

        if (item.hasImageUrl()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.default_profile_image)
                    .into(holder.icon);
        } else {
            holder.icon.setImageResource(item.getIconRes());
        }

        if (item.hasCircleFill()) {
            // Match Download/GIF/etc vector circle: #80591F5B
            holder.icon.setFillColor(0x80591F5B);
        }
        if (item.getIconTint() != 0) {
            holder.icon.setColorFilter(item.getIconTint(), PorterDuff.Mode.SRC_IN);
        } else {
            holder.icon.clearColorFilter();
        }

        holder.name.setText(item.getName());

        View.OnClickListener click = v -> {
            if (listener != null) listener.onClick(item);
        };
        holder.itemView.setOnClickListener(click);
        holder.icon.setOnClickListener(click);
        holder.name.setOnClickListener(click);
        holder.itemView.setClickable(true);
        holder.itemView.setFocusable(true);
    }


    @Override
    public int getItemCount() { return list.size(); }

    private static int dp(ViewHolder holder, int value) {
        float density = holder.itemView.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView icon;
        CustomTextView name;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.itemIcon);
            name = itemView.findViewById(R.id.itemName);
        }
    }
}
