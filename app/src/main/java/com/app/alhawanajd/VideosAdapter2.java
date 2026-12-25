package com.app.alhawanajd;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.app.external.avloading.AVLoadingIndicatorView;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.VideoListResponse;
import com.app.utils.DevicePref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.load.resource.gif.GifOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;

import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import timber.log.Timber;

public class VideosAdapter2 extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = VideosAdapter2.class.getSimpleName();
    private Context mContext;
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    List<VideoListResponse.Result> videoList;
    private AdapterItemClickListener clickListener;
    private String wayType;

    public VideosAdapter2(Context mContext, List<VideoListResponse.Result> videoList, AdapterItemClickListener clickListener, String type) {
        this.mContext = mContext;
        this.videoList = videoList;
        this.clickListener = clickListener;
        this.wayType = type;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_streams2, parent, false);
            return new MyViewHolder(view);
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
            return new LoadingViewHolder(view);
        }
        return null;
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    public void onBindViewHolder(RecyclerView.@NotNull ViewHolder viewHolder, int pos) {
        if (viewHolder instanceof MyViewHolder) {
            MyViewHolder holder = (MyViewHolder) viewHolder;
           // int position = viewHolder.getAbsoluteAdapterPosition();
            // VideoListResponse.Result item = videoList.get(holder.getAbsoluteAdapterPosition());
            int position = holder.getBindingAdapterPosition();
            //Log.e("MyVideosFragment","CLICKED POSITION: "+ position);

            VideoListResponse.Result item = videoList.get(holder.getBindingAdapterPosition());
            // Same cell size for every thumbnail (3-column TikTok grid, 3:4).
            int screenWidth = DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0);
            if (screenWidth <= 0) {
                screenWidth = mContext.getResources().getDisplayMetrics().widthPixels;
            }
            int gutter = (int) (1f * mContext.getResources().getDisplayMetrics().density);
            int itemWidth = Math.max(1, (screenWidth - gutter * 2) / 3);
            int itemHeight = (int) (itemWidth * 4f / 3f);
            ViewGroup.LayoutParams params = holder.itemView.getLayoutParams();
            if (params == null) {
                params = new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, itemHeight);
            } else {
                params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                params.height = itemHeight;
            }
            holder.itemView.setLayoutParams(params);
            holder.itemView.setMinimumHeight(itemHeight);
            if (holder.itemLay != null) {
                holder.itemLay.setMinimumHeight(itemHeight);
            }
            holder.ivThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            holder.ivThumb.setAdjustViewBounds(false);

            Timber.tag(TAG).d("item.getGifUrl: %s", item.getGifUrl());

            String thumb_nall = item.getStreamThumbnail();
            Log.d(TAG, "onBindViewHolder_thumb_nall: "+thumb_nall);
            Log.d(TAG, "onBindViewHolder_thumb_nall name: "+ item.getName() +"," + item.getPostedBy() +"," +item.getStreamName() +"," );

            holder.ivUser.setVisibility(View.GONE);
            if (holder.ivLike != null) holder.ivLike.setVisibility(View.GONE);
            if (holder.txtLikeCount != null) {
                holder.txtLikeCount.setText("" + item.getLikes());
            }
            if (holder.ivPin != null) {
                holder.ivPin.setVisibility(item.isPinned() ? View.VISIBLE : View.GONE);
            }
            int views = item.getViewersCount() != null ? item.getViewersCount() : 0;
            holder.userName.setText(formatViewCount(views));
            if (item.getVideoStatus() == null || item.getVideoStatus().equals("Done")) {
                holder.headerLinearLay.setVisibility(View.GONE);
                // TikTok grid: no likes badge on thumbnails.
                holder.likeLay.setVisibility(View.GONE);
                holder.ivUser.setVisibility(View.GONE);
                Glide.with(mContext)
                        .load(item.getStreamThumbnail())
                        .override(itemWidth, itemHeight)
                        .centerCrop()
                        .placeholder(R.drawable.bg_card_curve)
                        .error(R.drawable.bg_card_curve)
                        .into(holder.ivThumb);
            } else {
                holder.headerLinearLay.setVisibility(View.VISIBLE);
                holder.likeLay.setVisibility(View.GONE);
                holder.ivUser.setVisibility(View.GONE);
                Glide.with(mContext)
                        .load(item.getStreamThumbnail())
                        .override(itemWidth, itemHeight)
                        .centerCrop()
                        .placeholder(R.drawable.novideo_placeholder)
                        .error(R.drawable.novideo_placeholder)
                        .into(holder.ivThumb);
            }
            holder.itemLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "sssssss: ");
                    //clickListener.onItemClicked(item, position, Constants.TAG_VIDEO);
                    if (item.getVideoStatus() == null || item.getVideoStatus().equals("Done")) {
                        clickListener.onItemClicked(item, position, wayType);
                    } else {
                        clickListener.onItemClicked(item, position, wayType);
                        //  Toasty.error(mContext, mContext.getString(R.string.video_not_uploaded), Toasty.LENGTH_SHORT).show();
                    }
                }
            });

        } else if (viewHolder instanceof LoadingViewHolder) {
            LoadingViewHolder loadingViewHolder = (LoadingViewHolder) viewHolder;
            loadingViewHolder.progressBar.setVisibility(View.VISIBLE);
        }
    }

    /** TikTok-style short view count (1.2K / 1.2M), always Western digits. */
    private String formatViewCount(int views) {
        if (views < 1000) {
            return NumberFormat.getIntegerInstance(Locale.US).format(views);
        }
        if (views < 1_000_000) {
            double value = views / 1000.0;
            return (value >= 100 || Math.abs(value - Math.rint(value)) < 0.05)
                    ? ((long) Math.rint(value)) + "K"
                    : String.format(Locale.US, "%.1fK", value);
        }
        double value = views / 1_000_000.0;
        return (value >= 100 || Math.abs(value - Math.rint(value)) < 0.05)
                ? ((long) Math.rint(value)) + "M"
                : String.format(Locale.US, "%.1fM", value);
    }

    private Bitmap captureView(View view) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);
        return bitmap;
    }

    @Override
    public int getItemViewType(int position) {
        return videoList.get(position) == null ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        return videoList == null ? 0 : videoList.size();
    }

    public boolean isFooter(int position) {
        return videoList.size() > 0 && videoList.size() - 1 <= position && videoList.get(position) == null;
    }

    public static class LoadingViewHolder extends RecyclerView.ViewHolder {
        public AVLoadingIndicatorView progressBar;
        FrameLayout progressLay;

        public LoadingViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressBarNew);
            progressLay = view.findViewById(R.id.progressLay);
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        private ConstraintLayout itemLay, overLay;
        private ImageView ivThumb, ivLike, ivUser, ivPin;
        private LinearLayout likeLay,userLay;
        private RelativeLayout headerLinearLay;
        private TextView txtLikeCount , textview_layout,userName;

        public MyViewHolder(View view) {
            super(view);

            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            likeLay = itemView.findViewById(R.id.likeLay);
            userLay = itemView.findViewById(R.id.userLay);
            ivLike = itemView.findViewById(R.id.ivLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            ivUser = itemView.findViewById(R.id.ivUser);
            ivPin = itemView.findViewById(R.id.ivPin);
            overLay = itemView.findViewById(R.id.overLay);
            headerLinearLay = itemView.findViewById(R.id.headerLinearLay);
            userName = itemLay.findViewById(R.id.userName);
            // textview_layout = itemLay.findViewById(R.id.textview_layout);

        }
    }
}