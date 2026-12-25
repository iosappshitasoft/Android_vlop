package com.app.alhawanajd.search;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.R;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.MusicListResponse;
import com.app.utils.Constants;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

/**
 * Discover trending music cards using {@link R.layout#item_discover_music}.
 * Leaves the old {@code item_search_music} layout untouched.
 */
public class DiscoverMusicAdapter extends RecyclerView.Adapter<DiscoverMusicAdapter.ViewHolder> {

    private final Context mContext;
    private final List<MusicListResponse.Result> musicList;
    private final AdapterItemClickListener clickListener;

    public DiscoverMusicAdapter(Context mContext,
                                List<MusicListResponse.Result> musicList,
                                AdapterItemClickListener clickListener) {
        this.mContext = mContext;
        this.musicList = musicList != null ? musicList : new ArrayList<>();
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_discover_music, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        if (position == RecyclerView.NO_POSITION) return;

        MusicListResponse.Result item = musicList.get(position);

        RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
        params.width = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 165, mContext.getResources().getDisplayMetrics());
        params.height = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 230, mContext.getResources().getDisplayMetrics());
        holder.itemLay.setLayoutParams(params);

        Glide.with(mContext)
                .load(item.getCoverImage())
                .centerCrop()
                .placeholder(R.drawable.novideo_placeholder)
                .error(R.drawable.novideo_placeholder)
                .into(holder.ivThumb);

        holder.itemLay.setOnClickListener(view -> {
            if (clickListener != null) {
                clickListener.onItemClicked(item, position, Constants.TAG_VIDEO);
            }
        });
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final View itemLay;
        private final ImageView ivThumb;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
        }
    }
}
