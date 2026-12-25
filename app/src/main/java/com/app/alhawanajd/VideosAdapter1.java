package com.app.alhawanajd;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.Log;
import android.util.TypedValue;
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
import androidx.recyclerview.widget.LinearLayoutManager;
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

import java.util.List;

import timber.log.Timber;

public class VideosAdapter1 extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = VideosAdapter1.class.getSimpleName();
    private Context mContext;
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    List<VideoListResponse.Result> videoList;
    private AdapterItemClickListener clickListener;
    private String wayType;
    private final int itemLayoutRes;
    private final boolean musicGridStyle;
    private final boolean searchGridStyle;
    private final boolean photoGridStyle;

    public VideosAdapter1(Context mContext, List<VideoListResponse.Result> videoList, AdapterItemClickListener clickListener, String type) {
        this(mContext, videoList, clickListener, type, R.layout.live_streams1);
    }

    public VideosAdapter1(Context mContext, List<VideoListResponse.Result> videoList, AdapterItemClickListener clickListener, String type, int itemLayoutRes) {
        this.mContext = mContext;
        this.videoList = videoList;
        this.clickListener = clickListener;
        this.wayType = type;
        this.itemLayoutRes = itemLayoutRes;
        this.musicGridStyle = itemLayoutRes == R.layout.item_music_video_grid;
        this.searchGridStyle = itemLayoutRes == R.layout.item_search_video_grid;
        this.photoGridStyle = itemLayoutRes == R.layout.item_search_photo_grid;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(parent.getContext()).inflate(itemLayoutRes, parent, false);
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
            int position = viewHolder.getAbsoluteAdapterPosition();
            VideoListResponse.Result item = videoList.get(holder.getAbsoluteAdapterPosition());

            if (musicGridStyle) {
                bindMusicGridItem(holder, item, position);
                return;
            }
            if (searchGridStyle) {
                bindSearchGridItem(holder, item, position);
                return;
            }
            if (photoGridStyle) {
                bindPhotoGridItem(holder, item, position);
                return;
            }

//            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
            float startMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 0.4f, mContext.getResources().getDisplayMetrics());
//            params.width = (int) (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 3);
           /* params.height = (int) ((DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 3) * 1.4);
            if (position % 3 == 0) {
                params.setMargins(0, 0, (int) startMargin, (int) startMargin);
            } else if ((position + 1) % 3 == 0) {
                params.setMargins((int) startMargin, 0, 0, (int) startMargin);
            } else {
                params.setMargins(0, 0, 0, (int) startMargin);
            }--->previously working fine*/

//            float centerMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8f, mContext.getResources().getDisplayMetrics());
//           // params.height = 180;
//            params.height = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 180, mContext.getResources().getDisplayMetrics());
//
//            if (position % 2 == 0) { // Left column
//                params.setMargins(0, 0, (int) (centerMargin / 2), (int) centerMargin); // Add half of the center margin to the right
//            } else { // Right column
//                params.setMargins((int) (centerMargin / 2), 0, 0, (int) centerMargin); // Add half of the center margin to the left
//            }
//            holder.itemLay.setLayoutParams(params);

            int screenWidth = DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0);
            int itemWidth = (int) (screenWidth * 0.29); // 80% of screen width

            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
            params.width = itemWidth;
            int heightInDp = 250; // or whatever height you want in dp

            float itemHeightPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    heightInDp,
                    mContext.getResources().getDisplayMetrics()
            );

// Apply equal start and end padding

// Overall margin (left, top, right, bottom)
//            int marginInDp = 8;
//            int marginPx = (int) TypedValue.applyDimension(
//                    TypedValue.COMPLEX_UNIT_DIP,
//                    marginInDp,
//                    mContext.getResources().getDisplayMetrics()
//            );
//            params.setMargins(marginPx, marginPx, marginPx, marginPx);

            holder.itemLay.setLayoutParams(params);



            holder.txtLikeCount.setText("" + item.getLikes());

            Timber.tag(TAG).d("item.getGifUrl: %s", item.getGifUrl());
            RequestOptions requestOptions = new RequestOptions();
            requestOptions.set(GifOptions.DISABLE_ANIMATION, false);


            String thumb_nall = item.getStreamThumbnail();
            Log.d(TAG, "onBindViewHolder_thumb_nall: "+thumb_nall);
            Log.d(TAG, "onBindViewHolder_thumb_nall name: "+ item.getName() +"," + item.getPostedBy() +"," +item.getStreamName() +"," );




            /*Glide.with(mContext)
                    .asGif()
                    .apply(requestOptions)
                    .load(item.getGifUrl())
                    .centerCrop()
                    .placeholder(R.drawable.video_placeholder)
                    .error(R.drawable.video_placeholder)
//                    .override(params.width, params.height)
                    .into(holder.ivThumb);*/
            Glide.with(mContext)
                    .load(item.getUserImage())
                    .centerCrop()
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .into(holder.ivUser);
            holder.ivLike.setVisibility(View.VISIBLE);
            holder.txtLikeCount.setText("" + item.getLikes());

//            holder.userName.setText("User");
            holder.userName.setText(item.getUserName());
            if (item.getVideoStatus() == null || item.getVideoStatus().equals("Done")) {

                //  holder.overLay.setVisibility(View.GONE);
                holder.headerLinearLay.setVisibility(View.GONE);
                holder.likeLay.setVisibility(View.VISIBLE);
                holder.ivUser.setVisibility(View.VISIBLE);
                Glide.with(mContext)
                        .asGif()
                        .load(item.getGifUrl()) // Local uri present in the device
                        .apply(requestOptions)
                        .sizeMultiplier(0.5f)
                        .placeholder(R.drawable.bg_card_curve)
                        .error(R.drawable.bg_card_curve)
                        .addListener(new RequestListener<GifDrawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<GifDrawable> target, boolean isFirstResource) {
                                Timber.e("onLoadFailed: %s", e.getMessage());
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(GifDrawable resource, Object model, Target<GifDrawable> target, DataSource dataSource, boolean isFirstResource) {
                                Timber.d("onResourceReady: ");
                                return false;
                            }
                        })
                        .centerCrop()
                        .into(holder.ivThumb);
            } else {
                //  holder.overLay.setVisibility(View.VISIBLE);
                holder.headerLinearLay.setVisibility(View.VISIBLE);
                holder.likeLay.setVisibility(View.GONE);
                holder.ivUser.setVisibility(View.GONE);
                Glide.with(mContext)
                        .load(item.getStreamThumbnail())
                        .error(R.drawable.novideo_placeholder)
                        .centerCrop()
                        .into(holder.ivThumb);
            }
            holder.itemLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //clickListener.onItemClicked(item, position, Constants.TAG_VIDEO);
                    if (item.getVideoStatus() == null || item.getVideoStatus().equals("Done")) {
                        clickListener.onItemClicked(item, position, wayType);
                    } else {
                        clickListener.onItemClicked(item, position, wayType);
                        //  Toasty.error(mContext, mContext.getString(R.string.video_not_uploaded), Toasty.LENGTH_SHORT).show();
                    }
                }
            });


            // Capture the background of userLay
          /*  Glide.with(mContext)
                    .asBitmap() // Load the image as a Bitmap
                    .load(item.getGifUrl()) // Background image URL
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            holder.itemLay.post(() -> {
                                // Get the position of userLay relative to ivThumb
                                int[] userLayLocation = new int[2];
                                holder.userLay.getLocationOnScreen(userLayLocation);

                                int[] ivThumbLocation = new int[2];
                                holder.ivThumb.getLocationOnScreen(ivThumbLocation);

                                int left = userLayLocation[0] - ivThumbLocation[0];
                                int top = userLayLocation[1] - ivThumbLocation[1];
                                int width = holder.userLay.getWidth();
                                int height = holder.userLay.getHeight();

                                // Safeguard against invalid dimensions
                                left = Math.max(0, left);
                                top = Math.max(0, top);

                                if (left + width > resource.getWidth()) {
                                    width = resource.getWidth() - left;
                                }

                                if (top + height > resource.getHeight()) {
                                    height = resource.getHeight() - top;
                                }

                                // Ensure width and height are valid
                                if (width > 0 && height > 0) {
                                    // Crop the specific portion of the image for userLay
                                    Bitmap croppedBitmap = Bitmap.createBitmap(resource, left, top, width, height);

                                    // Apply blur to the cropped portion
                                    Bitmap blurredBitmap = BlurUtil.blur(mContext, croppedBitmap, 15f);

                                    // Create a rounded drawable from the blurred bitmap
                                    RoundedBitmapDrawable roundedDrawable = RoundedBitmapDrawableFactory.create(mContext.getResources(), blurredBitmap);
                                    roundedDrawable.setCornerRadius(20f); // Set the desired corner radius
                                    roundedDrawable.setAntiAlias(true);

                                    // Set the rounded drawable as the background of userLay
                                    holder.userLay.setBackground(roundedDrawable);
                                } else {
                                    // Handle the case where width or height is invalid (e.g., fallback or log)
                                    Log.e(TAG, "Invalid crop dimensions: width=" + width + ", height=" + height);
                                }
                            });
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Clear resources if needed
                        }
                    });*/

          /*  Glide.with(mContext)
                    .asBitmap() // Load the image as a Bitmap
                    .load(item.getGifUrl()) // Background image URL
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            holder.itemLay.post(() -> {
                                // Get the position of userLay relative to ivThumb
                                int[] userLayLocation = new int[2];
                                holder.likeLay.getLocationOnScreen(userLayLocation);

                                int[] ivThumbLocation = new int[2];
                                holder.ivThumb.getLocationOnScreen(ivThumbLocation);

                                int left = userLayLocation[0] - ivThumbLocation[0];
                                int top = userLayLocation[1] - ivThumbLocation[1];
                                int width = holder.likeLay.getWidth();
                                int height = holder.likeLay.getHeight();

                                // Safeguard against invalid dimensions
                                left = Math.max(0, left);
                                top = Math.max(0, top);

                                if (left + width > resource.getWidth()) {
                                    width = resource.getWidth() - left;
                                }

                                if (top + height > resource.getHeight()) {
                                    height = resource.getHeight() - top;
                                }

                                // Ensure width and height are valid
                                if (width > 0 && height > 0) {
                                    // Crop the specific portion of the image for userLay
                                    Bitmap croppedBitmap = Bitmap.createBitmap(resource, left, top, width, height);

                                    // Apply blur to the cropped portion
                                    Bitmap blurredBitmap = BlurUtil.blur(mContext, croppedBitmap, 15f);

                                    // Create a rounded drawable from the blurred bitmap
                                    RoundedBitmapDrawable roundedDrawable = RoundedBitmapDrawableFactory.create(mContext.getResources(), blurredBitmap);
                                    roundedDrawable.setCornerRadius(20f); // Set the desired corner radius
                                    roundedDrawable.setAntiAlias(true);

                                    // Set the rounded drawable as the background of userLay
                                    holder.likeLay.setBackground(roundedDrawable);
                                } else {
                                    // Handle the case where width or height is invalid (e.g., fallback or log)
                                    Log.e(TAG, "Invalid crop dimensions: width=" + width + ", height=" + height);
                                }
                            });
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Clear resources if needed
                        }
                    });*/

        }
    }

    private void bindMusicGridItem(MyViewHolder holder, VideoListResponse.Result item, int position) {
        if (holder.headerLinearLay != null) holder.headerLinearLay.setVisibility(View.GONE);
        if (holder.likeLay != null) holder.likeLay.setVisibility(View.GONE);
        if (holder.userLay != null) holder.userLay.setVisibility(View.GONE);
        if (holder.ivUser != null) holder.ivUser.setVisibility(View.GONE);
        if (holder.overLay != null) holder.overLay.setVisibility(View.GONE);

        String thumb = item.getStreamThumbnail();
        if (thumb == null || thumb.isEmpty()) {
            thumb = item.getGifUrl();
        }
        Glide.with(mContext)
                .load(thumb)
                .centerCrop()
                .placeholder(R.drawable.novideo_placeholder)
                .error(R.drawable.novideo_placeholder)
                .into(holder.ivThumb);

        holder.itemLay.setOnClickListener(v -> clickListener.onItemClicked(item, position, wayType));
    }

    /** SearchVideos-only: 2-col grid UI (thumb + duration, avatar/name, likes). */
    private void bindSearchGridItem(MyViewHolder holder, VideoListResponse.Result item, int position) {
        if (holder.headerLinearLay != null) holder.headerLinearLay.setVisibility(View.GONE);
        if (holder.overLay != null) holder.overLay.setVisibility(View.GONE);
        if (holder.likeLay != null) holder.likeLay.setVisibility(View.VISIBLE);
        if (holder.userLay != null) holder.userLay.setVisibility(View.VISIBLE);
        if (holder.ivUser != null) holder.ivUser.setVisibility(View.VISIBLE);
        if (holder.ivLike != null) holder.ivLike.setVisibility(View.VISIBLE);

        String thumb = item.getStreamThumbnail();
        if (thumb == null || thumb.isEmpty()) {
            thumb = item.getGifUrl();
        }
        Glide.with(mContext)
                .load(thumb)
                .centerCrop()
                .placeholder(R.drawable.novideo_placeholder)
                .error(R.drawable.novideo_placeholder)
                .into(holder.ivThumb);

        Glide.with(mContext)
                .load(item.getUserImage())
                .centerCrop()
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.ivUser);

        if (holder.userName != null) {
            holder.userName.setText(item.getUserName() != null ? item.getUserName() : "");
        }
        if (holder.txtLikeCount != null) {
            holder.txtLikeCount.setText(item.getLikes() != null ? item.getLikes() : "0");
        }
        if (holder.txtDuration != null) {
            String duration = formatSearchDuration(item.getPlaybackDuration());
            if (duration.isEmpty()) {
                holder.txtDuration.setVisibility(View.GONE);
            } else {
                holder.txtDuration.setVisibility(View.VISIBLE);
                holder.txtDuration.setText(duration);
            }
        }
        if (holder.txtDescription != null) {
            String desc = item.getVideoDescription();
            if (desc == null || desc.trim().isEmpty()) {
                holder.txtDescription.setVisibility(View.GONE);
                holder.txtDescription.setText("");
            } else {
                // Compact 2-line caption below thumb (like reference)
                String preview = desc.trim().replaceAll("\\s+", " ");
                holder.txtDescription.setVisibility(View.VISIBLE);
                holder.txtDescription.setText(preview);
            }
        }
        if (holder.txtCreatedAt != null) {
            String dateLabel = formatSearchCreatedAt(item.getCreatedAt());
            if (dateLabel.isEmpty()) {
                holder.txtCreatedAt.setVisibility(View.GONE);
                holder.txtCreatedAt.setText("");
            } else {
                holder.txtCreatedAt.setVisibility(View.VISIBLE);
                holder.txtCreatedAt.setText(dateLabel);
            }
        }

        holder.itemLay.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClicked(item, position, wayType);
            }
        });
    }

    /** SearchPhotos-only: thumb + date overlay, caption, avatar/name, likes. */
    private void bindPhotoGridItem(MyViewHolder holder, VideoListResponse.Result item, int position) {
        if (holder.headerLinearLay != null) holder.headerLinearLay.setVisibility(View.GONE);
        if (holder.overLay != null) holder.overLay.setVisibility(View.GONE);
        if (holder.txtDuration != null) holder.txtDuration.setVisibility(View.GONE);
        if (holder.likeLay != null) holder.likeLay.setVisibility(View.VISIBLE);
        if (holder.userLay != null) holder.userLay.setVisibility(View.VISIBLE);
        if (holder.ivUser != null) holder.ivUser.setVisibility(View.VISIBLE);
        if (holder.ivLike != null) holder.ivLike.setVisibility(View.VISIBLE);

        String thumb = item.getStreamThumbnail();
        if (thumb == null || thumb.isEmpty()) {
            // Fallback to first image url if present in gallery payload
            thumb = item.getGifUrl();
        }
        Glide.with(mContext)
                .load(thumb)
                .centerCrop()
                .placeholder(R.drawable.novideo_placeholder)
                .error(R.drawable.novideo_placeholder)
                .into(holder.ivThumb);

        Glide.with(mContext)
                .load(item.getUserImage())
                .centerCrop()
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.ivUser);

        if (holder.userName != null) {
            holder.userName.setText(item.getUserName() != null ? item.getUserName() : "");
        }
        if (holder.txtLikeCount != null) {
            holder.txtLikeCount.setText(item.getLikes() != null ? item.getLikes() : "0");
        }
        if (holder.txtDescription != null) {
            String desc = item.getVideoDescription();
            if (desc == null || desc.trim().isEmpty()) {
                holder.txtDescription.setVisibility(View.GONE);
                holder.txtDescription.setText("");
            } else {
                String preview = desc.trim().replaceAll("\\s+", " ");
                holder.txtDescription.setVisibility(View.VISIBLE);
                holder.txtDescription.setText(preview);
            }
        }
        if (holder.txtCreatedAt != null) {
            // Photo reference uses "Nov 28" (MMM d)
            String dateLabel = formatSearchCreatedAt(item.getCreatedAt(), "MMM d");
            if (dateLabel.isEmpty()) {
                holder.txtCreatedAt.setVisibility(View.GONE);
                holder.txtCreatedAt.setText("");
            } else {
                holder.txtCreatedAt.setVisibility(View.VISIBLE);
                holder.txtCreatedAt.setText(dateLabel);
            }
        }

        holder.itemLay.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClicked(item, position, wayType);
            }
        });
    }

    /** Formats API created_at (ISO) for search grids. */
    private String formatSearchCreatedAt(String raw) {
        return formatSearchCreatedAt(raw, "d MMM");
    }

    private String formatSearchCreatedAt(String raw, String pattern) {
        if (raw == null || raw.trim().isEmpty()) return "";
        try {
            String value = raw.trim();
            // "2026-10-17T10:09:01.522Z"
            java.text.SimpleDateFormat in = new java.text.SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US);
            in.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            if (value.contains(".")) {
                value = value.substring(0, value.indexOf('.'));
            } else if (value.endsWith("Z")) {
                value = value.substring(0, value.length() - 1);
            }
            java.util.Date date = in.parse(value);
            if (date == null) return "";
            return new java.text.SimpleDateFormat(pattern, java.util.Locale.US).format(date);
        } catch (Exception ignored) {
            return "";
        }
    }

    private String formatSearchDuration(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String value = raw.trim();
        if (value.contains(":")) return value;
        try {
            long totalSec = Math.max(0, (long) Double.parseDouble(value));
            long min = totalSec / 60;
            long sec = totalSec % 60;
            return String.format(java.util.Locale.US, "%02d:%02d", min, sec);
        } catch (Exception ignored) {
            return value;
        }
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
        private ImageView ivThumb, ivLike, ivUser;
        private LinearLayout likeLay,userLay;
        private RelativeLayout headerLinearLay;
        private TextView txtLikeCount , textview_layout,userName, txtDuration, txtDescription, txtCreatedAt;

        public MyViewHolder(View view) {
            super(view);

            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            likeLay = itemView.findViewById(R.id.likeLay);
            userLay = itemView.findViewById(R.id.userLay);
            ivLike = itemView.findViewById(R.id.ivLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            ivUser = itemView.findViewById(R.id.ivUser);
            overLay = itemView.findViewById(R.id.overLay);
            headerLinearLay = itemView.findViewById(R.id.headerLinearLay);
            userName = itemView.findViewById(R.id.userName);
            txtDuration = itemView.findViewById(R.id.txtDuration); // only in item_search_video_grid
            txtDescription = itemView.findViewById(R.id.txtDescription); // only in item_search_video_grid
            txtCreatedAt = itemView.findViewById(R.id.txtCreatedAt); // only in item_search_video_grid
        }
    }
}

// Capture the background of userLay
          /*  Glide.with(mContext)
                    .asBitmap() // Load the image as a Bitmap
                    .load(item.getGifUrl()) // Background image URL
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            holder.itemLay.post(() -> {
                                // Get the position of userLay relative to ivThumb
                                int[] userLayLocation = new int[2];
                                holder.userLay.getLocationOnScreen(userLayLocation);

                                int[] ivThumbLocation = new int[2];
                                holder.ivThumb.getLocationOnScreen(ivThumbLocation);

                                int left = userLayLocation[0] - ivThumbLocation[0];
                                int top = userLayLocation[1] - ivThumbLocation[1];
                                int width = holder.userLay.getWidth();
                                int height = holder.userLay.getHeight();

                                // Safeguard against invalid dimensions
                                left = Math.max(0, left);
                                top = Math.max(0, top);

                                if (left + width > resource.getWidth()) {
                                    width = resource.getWidth() - left;
                                }

                                if (top + height > resource.getHeight()) {
                                    height = resource.getHeight() - top;
                                }

                                // Ensure width and height are valid
                                if (width > 0 && height > 0) {
                                    // Crop the specific portion of the image for userLay
                                    Bitmap croppedBitmap = Bitmap.createBitmap(resource, left, top, width, height);

                                    // Apply blur to the cropped portion
                                    Bitmap blurredBitmap = BlurUtil.blur(mContext, croppedBitmap, 15f);

                                    // Create a rounded drawable from the blurred bitmap
                                    RoundedBitmapDrawable roundedDrawable = RoundedBitmapDrawableFactory.create(mContext.getResources(), blurredBitmap);
                                    roundedDrawable.setCornerRadius(20f); // Set the desired corner radius
                                    roundedDrawable.setAntiAlias(true);

                                    // Set the rounded drawable as the background of userLay
                                    holder.userLay.setBackground(roundedDrawable);
                                } else {
                                    // Handle the case where width or height is invalid (e.g., fallback or log)
                                    Log.e(TAG, "Invalid crop dimensions: width=" + width + ", height=" + height);
                                }
                            });
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Clear resources if needed
                        }
                    });*/

          /*  Glide.with(mContext)
                    .asBitmap() // Load the image as a Bitmap
                    .load(item.getGifUrl()) // Background image URL
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            holder.itemLay.post(() -> {
                                // Get the position of userLay relative to ivThumb
                                int[] userLayLocation = new int[2];
                                holder.likeLay.getLocationOnScreen(userLayLocation);

                                int[] ivThumbLocation = new int[2];
                                holder.ivThumb.getLocationOnScreen(ivThumbLocation);

                                int left = userLayLocation[0] - ivThumbLocation[0];
                                int top = userLayLocation[1] - ivThumbLocation[1];
                                int width = holder.likeLay.getWidth();
                                int height = holder.likeLay.getHeight();

                                // Safeguard against invalid dimensions
                                left = Math.max(0, left);
                                top = Math.max(0, top);

                                if (left + width > resource.getWidth()) {
                                    width = resource.getWidth() - left;
                                }

                                if (top + height > resource.getHeight()) {
                                    height = resource.getHeight() - top;
                                }

                                // Ensure width and height are valid
                                if (width > 0 && height > 0) {
                                    // Crop the specific portion of the image for userLay
                                    Bitmap croppedBitmap = Bitmap.createBitmap(resource, left, top, width, height);

                                    // Apply blur to the cropped portion
                                    Bitmap blurredBitmap = BlurUtil.blur(mContext, croppedBitmap, 15f);

                                    // Create a rounded drawable from the blurred bitmap
                                    RoundedBitmapDrawable roundedDrawable = RoundedBitmapDrawableFactory.create(mContext.getResources(), blurredBitmap);
                                    roundedDrawable.setCornerRadius(20f); // Set the desired corner radius
                                    roundedDrawable.setAntiAlias(true);

                                    // Set the rounded drawable as the background of userLay
                                    holder.likeLay.setBackground(roundedDrawable);
                                } else {
                                    // Handle the case where width or height is invalid (e.g., fallback or log)
                                    Log.e(TAG, "Invalid crop dimensions: width=" + width + ", height=" + height);
                                }
                            });
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Clear resources if needed
                        }
                    });*/