package com.app.alhawanajd;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.app.alhawanajd.R;
import com.app.addon.livestream.external.helper.LocaleManager;
import com.app.external.MediaPlayerUtils;
import com.app.external.avloading.AVLoadingIndicatorView;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.MusicListResponse;
import com.app.utils.Constants;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import timber.log.Timber;

public class MusicListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = MusicListAdapter.class.getSimpleName();
    private Context mContext;
    private List<MusicListResponse.Result> soundsList = new ArrayList<>();
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    private AdapterItemClickListener clickListener;
    private int selectedPosition = -1;// no selection by default
    private int lastItemSelectedPos = -1;// no selection by default
    private int bookmarkVisibility = View.VISIBLE;
    /** SearchSounds-only UI (item_search_sound). Fav / MusicList keep false. */
    private final boolean searchStyle;

    public enum PlayState {PLAY, PAUSE}

    public MusicListAdapter(Context mContext, List<MusicListResponse.Result> streamList, AdapterItemClickListener clickListener) {
        this(mContext, streamList, clickListener, false);
    }

    public MusicListAdapter(Context mContext, List<MusicListResponse.Result> streamList,
                            AdapterItemClickListener clickListener, boolean searchStyle) {
        this.mContext = mContext;
        this.soundsList = streamList;
        this.clickListener = clickListener;
        this.searchStyle = searchStyle;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = null;
        if (viewType == VIEW_TYPE_ITEM) {
            int layout = searchStyle ? R.layout.item_search_sound : R.layout.item_music_list;
            v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            return new MyViewHolder(v);
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
            return new LoadingViewHolder(view);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int pos) {
        if (viewHolder instanceof MyViewHolder) {
            MyViewHolder holder = (MyViewHolder) viewHolder;
            int position = holder.getAbsoluteAdapterPosition();
            MusicListResponse.Result item = soundsList.get(holder.getAbsoluteAdapterPosition());
//            Timber.tag(TAG).d("MyViewHolder: %s", new Gson().toJson(item));
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
//        params.width = (int) (DevicePref.getInt(DevicePref.SCREEN_WIDTH, 0) / 4.2);
//        params.height = (int) (params.width * 1.3);
            if (!searchStyle) {
                int margin = (int) mContext.getResources().getDimension(R.dimen.activity_horizontal_margin);
                int startMargin = (int) mContext.getResources().getDimension(R.dimen.margin_small);
                if (position == (soundsList.size() - 1)) {
                    params.setMargins(margin, (int) startMargin, margin, (int) startMargin);
                } else {
                    params.setMargins(margin, (int) startMargin, margin, 0);
                }
                holder.itemLay.setLayoutParams(params);
            }

            if (holder.ivThumb != null && holder.ivThumb.getVisibility() != View.GONE) {
                Glide.with(mContext)
                        .load(item.getCoverImage())
                        .centerCrop()
                        .placeholder(R.drawable.novideo_placeholder)
                        .error(R.drawable.novideo_placeholder)
                        .into(holder.ivThumb);
            }
            if (holder.txtLanguage != null) {
                holder.txtLanguage.setVisibility(View.GONE);
            }

            if (holder.btnBookMark != null) {
                holder.btnBookMark.setSelected(item.getIsFavorite());
            }
            /*if (item.getIsFavorite()) {
                holder.btnBookMark.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.book_active));
            } else {
                holder.btnBookMark.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.book_inactive));
            }*/
            // custom_name if set, else original_title; else "Original sound by" / title
            String soundName;
            if (!TextUtils.isEmpty(item.getCustomName())) {
                soundName = item.getCustomName().trim();
            } else if (!TextUtils.isEmpty(item.getOriginalTitle())) {
                soundName = item.getOriginalTitle().trim();
            } else if (!TextUtils.isEmpty(item.getSoundBy()) && !searchStyle) {
                soundName = mContext.getResources().getString(R.string.original_audio_by) + " " +
                        item.getSoundBy();
            } else if (!TextUtils.isEmpty(item.getTitle())) {
                soundName = item.getTitle();
            } else {
                soundName = mContext.getString(R.string.sound_fallback);
            }
            holder.txtTitle.setText(soundName);

            if (searchStyle) {
                if (holder.txtArthurName != null) {
                    holder.txtArthurName.setVisibility(View.VISIBLE);
                    if (!TextUtils.isEmpty(item.getSoundBy())) {
                        holder.txtArthurName.setText(
                                mContext.getString(R.string.original_audio_by) + " " + item.getSoundBy());
                    } else {
                        holder.txtArthurName.setText(R.string.original_audio_by);
                    }
                }
                String duration = !TextUtils.isEmpty(item.getDuration()) ? item.getDuration() : "0:00";
                String videos = !TextUtils.isEmpty(item.getVideosCount())
                        ? item.getVideosCount()
                        : (!TextUtils.isEmpty(item.getUsedCount()) ? item.getUsedCount() : "0");
                holder.txtDuration.setText(mContext.getString(R.string.search_sound_meta, duration, videos));
                if (holder.btnBookMark != null) {
                    holder.btnBookMark.setVisibility(View.GONE);
                }
            } else {
                if (holder.txtArthurName != null) {
                    holder.txtArthurName.setVisibility(View.GONE);
                }
                holder.txtDuration.setText(item.getDuration());
            }
            holder.btnPlay.setVisibility(View.VISIBLE);
            holder.circularProgress.setVisibility(View.GONE);
            if (MediaPlayerUtils.getUrl() != null && MediaPlayerUtils.getUrl().equals(item.getSoundUrl())) {
                if (MediaPlayerUtils.isPlaying()) {
                    holder.btnPlay.setImageResource(R.drawable.video_pause);
                } else {
                    holder.btnPlay.setImageResource(searchStyle ? R.drawable.ic_play_white : R.drawable.video_play);
                }
            } else {
                holder.btnPlay.setImageResource(searchStyle ? R.drawable.ic_play_white : R.drawable.video_play);
            }
            if (!searchStyle && holder.btnBookMark != null) {
                if (Constants.Login_method.equals("skip")) {
                    holder.btnBookMark.setVisibility(View.GONE);
                } else {
                    holder.btnBookMark.setVisibility(bookmarkVisibility);
                }
            }


            holder.btnPlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    selectedPosition = position;
                    if (lastItemSelectedPos == selectedPosition) {
                        if (MediaPlayerUtils.isPlaying()) {
                            MediaPlayerUtils.pauseMediaPlayer();
                        } else {
                            MediaPlayerUtils.playMediaPlayer(MediaPlayerUtils.getCurrentPosition());
                        }
                        notifyItemChanged(selectedPosition);
                        /*if (MediaPlayerUtils.isPlaying()) {
                            MediaPlayerUtils.pauseMediaPlayer();
                            holder.btnPlay.setImageResource(R.drawable.video_play);
                        } else {
                            MediaPlayerUtils.playMediaPlayer(MediaPlayerUtils.getCurrentPosition());
                            holder.btnPlay.setImageResource(R.drawable.video_pause);
                        }*/
                    } else {
                        holder.circularProgress.setVisibility(View.VISIBLE);
                        holder.btnPlay.setVisibility(View.GONE);
                        App.pauseExternalAudio(mContext);
                        if (lastItemSelectedPos != -1) {
                            notifyItemChanged(lastItemSelectedPos);
                        }
                        try {
                            MediaPlayerUtils.startAndPlayMediaPlayer(mContext, Uri.parse(soundsList.get(selectedPosition).getSoundUrl()), new MediaPlayerUtils.Listener() {
                                @Override
                                public void onAudioComplete() {
                                    Timber.tag(TAG).d("onAudioComplete:");
                                    notifyItemChanged(selectedPosition);
                                    notifyItemChanged(lastItemSelectedPos);
                                    lastItemSelectedPos = -1;
                                }

                                @Override
                                public void onAudioUpdate(int currentPosition) {
                                    if (lastItemSelectedPos != selectedPosition)
                                        lastItemSelectedPos = selectedPosition;
                                    holder.circularProgress.setVisibility(View.GONE);
                                    holder.btnPlay.setImageResource(R.drawable.video_pause);
                                    holder.btnPlay.setVisibility(View.VISIBLE);
                                }

                                @Override
                                public void setMediaDuration(int duration) {

                                }
                            }, 0);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
            if (holder.btnBookMark != null) {
                holder.btnBookMark.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        item.setIsFavorite(!item.getIsFavorite());
                        holder.btnBookMark.setSelected(item.getIsFavorite());
                        clickListener.onItemClicked(item, position, Constants.TAG_FAV);
                    }
                });
            }
            View.OnClickListener openSound = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    clickListener.onItemClicked(item, position, Constants.TAG_VIEW);
                }
            };
            holder.itemLay.setOnClickListener(openSound);
            // Search style: purple camera pill uses btnNext id
            if (holder.btnNext != null) {
                holder.btnNext.setOnClickListener(openSound);
            }
        }
    }

    public void setBookMarkVisible(int visibility) {
        bookmarkVisibility = visibility;
    }

    @Override
    public int getItemViewType(int position) {
        return soundsList.get(position) == null ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        return soundsList == null ? 0 : soundsList.size();
    }

    public boolean isFooter(int position) {
        return soundsList.get(position) == null;
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        private ConstraintLayout itemLay;
        ImageView ivThumb, ivMusic, ivLike, ivUser, btnBookMark, btnNext, btnPlay;
        private LinearLayout likeLay, nameLay;
        TextView txtLikeCount, txtTitle, txtArthurName, txtDuration, txtLanguage;
        private ProgressBar circularProgress;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            ivMusic = itemView.findViewById(R.id.ivMusic);
            likeLay = itemView.findViewById(R.id.likeLay);
            nameLay = itemView.findViewById(R.id.nameLay);
            btnBookMark = itemView.findViewById(R.id.btnBookMark);
            btnNext = itemView.findViewById(R.id.btnNext);
            ivLike = itemView.findViewById(R.id.ivLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            ivUser = itemView.findViewById(R.id.ivUser);
            btnPlay = itemView.findViewById(R.id.btnPlay);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtArthurName = itemView.findViewById(R.id.txtArthurName);
            txtDuration = itemView.findViewById(R.id.txtDuration);
            txtLanguage = itemView.findViewById(R.id.txtLanguage);
            circularProgress = itemView.findViewById(R.id.circularProgress);

            // Search camera pill should not flip; old arrow next does.
            if (btnNext != null && btnNext.getBackground() == null) {
                if (LocaleManager.isRTL()) {
                    btnNext.setRotation(180);
                } else {
                    btnNext.setRotation(0);
                }
            }
        }
    }

    public class LoadingViewHolder extends RecyclerView.ViewHolder {
        AVLoadingIndicatorView progressBar;
        FrameLayout progressLay;

        public LoadingViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressBarNew);
            progressLay = view.findViewById(R.id.progressLay);
        }
    }
}
