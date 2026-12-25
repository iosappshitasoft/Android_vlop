package com.app.alhawanajd.search;

import android.content.Context;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.App;
import com.app.alhawanajd.R;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.VideoListResponse;
import com.app.utils.Constants;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

/**
 * Discover video/hashtag cards using {@link R.layout#item_discover_stream}.
 * Leaves the old {@code item_streams} layout untouched.
 */
public class DiscoverStreamsAdapter extends RecyclerView.Adapter<DiscoverStreamsAdapter.ViewHolder> {

    private final Context mContext;
    private final List<VideoListResponse.Result> streamList;
    private final AdapterItemClickListener clickListener;
    private final boolean useGif;

    public DiscoverStreamsAdapter(Context mContext,
                                  List<VideoListResponse.Result> streamList,
                                  AdapterItemClickListener clickListener,
                                  boolean useGif) {
        this.mContext = mContext;
        this.streamList = streamList != null ? streamList : new ArrayList<>();
        this.clickListener = clickListener;
        this.useGif = useGif;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_discover_stream, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        if (position == RecyclerView.NO_POSITION) return;

        VideoListResponse.Result item = streamList.get(position);

        RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
        params.width = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 165, mContext.getResources().getDisplayMetrics());
        params.height = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 230, mContext.getResources().getDisplayMetrics());
        holder.itemLay.setLayoutParams(params);

        holder.likeLay.setVisibility(View.VISIBLE);
        holder.ivLike.setVisibility(View.VISIBLE);
        holder.txtLikeCount.setText(formatCount(item.getLikes()));

        String userName = item.getUserName();
        holder.txtUserName.setText(userName != null ? userName : "");

        String caption = item.getVideoDescription();
        if (TextUtils.isEmpty(caption)) {
            caption = item.getLocation();
        }
        if (TextUtils.isEmpty(caption)) {
            holder.txtCaption.setVisibility(View.GONE);
        } else {
            holder.txtCaption.setVisibility(View.VISIBLE);
            holder.txtCaption.setText(caption);
        }

        if (useGif && !TextUtils.isEmpty(item.getGifUrl())) {
            Glide.with(mContext)
                    .asGif()
                    .load(item.getGifUrl())
                    .centerCrop()
                    .placeholder(R.drawable.novideo_placeholder)
                    .error(R.drawable.novideo_placeholder)
                    .into(holder.ivThumb);
        } else {
            Glide.with(mContext)
                    .load(item.getStreamThumbnail())
                    .centerCrop()
                    .placeholder(R.drawable.bg_discover_stream_card)
                    .error(R.drawable.bg_discover_stream_card)
                    .into(holder.ivThumb);
        }

        Glide.with(mContext)
                .load(item.getUserImage())
                .centerCrop()
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.ivUser);

        holder.itemLay.setOnClickListener(view -> {
            App.preventMultipleClick(holder.itemLay);
            if (clickListener != null) {
                clickListener.onItemClicked(item, position, Constants.TAG_SINGLE_VIDEO);
            }
        });
    }

    private String formatCount(String likes) {
        if (TextUtils.isEmpty(likes)) return "0";
        try {
            long value = Long.parseLong(likes.trim().replace(",", ""));
            if (value >= 1_000_000) {
                return String.format("%.1fM", value / 1_000_000f).replace(".0", "");
            }
            if (value >= 1_000) {
                return String.format("%.0fK", value / 1_000f);
            }
            return String.valueOf(value);
        } catch (Exception e) {
            return likes;
        }
    }

    @Override
    public int getItemCount() {
        return streamList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final View itemLay;
        private final ImageView ivThumb;
        private final ImageView ivLike;
        private final ImageView ivUser;
        private final LinearLayout likeLay;
        private final TextView txtLikeCount;
        private final TextView txtUserName;
        private final TextView txtCaption;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            likeLay = itemView.findViewById(R.id.likeLay);
            ivLike = itemView.findViewById(R.id.ivLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            ivUser = itemView.findViewById(R.id.ivUser);
            txtUserName = itemView.findViewById(R.id.userName);
            txtCaption = itemView.findViewById(R.id.txtCaption);
        }
    }
}
