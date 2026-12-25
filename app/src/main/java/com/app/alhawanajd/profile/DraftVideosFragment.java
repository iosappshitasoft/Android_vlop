package com.app.alhawanajd.profile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import android.text.TextUtils;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.alhawanajd.R;
import com.app.alhawanajd.SpacesItemDecoration;
import com.app.alhawanajd.Video.PostVideoActivity;
import com.app.alhawanajd.VideosAdapter2;
import com.app.helper.NetworkReceiver;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.GetSet;
import com.app.model.VideoListResponse;
import com.app.model.event.VideoDeleteEvent;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

/**
 * Profile Draft tab — loads livestreams/draftvideos.
 * Item click opens PostVideoActivity in the existing Edit flow.
 */
public class DraftVideosFragment extends Fragment implements AdapterItemClickListener {

    private static final String TAG = DraftVideosFragment.class.getSimpleName();

    private ApiInterface apiInterface;
    private Context mContext;
    private RecyclerView recyclerView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private NestedScrollView nested_scroll;
    private SwipeRefreshLayout mSwipeRefreshLayout;
    private ProgressBar loadMoreProgress;

    private final ArrayList<VideoListResponse.Result> videoList = new ArrayList<>();
    private VideosAdapter2 videosAdapter;
    private GridLayoutManager layoutManager;
    private int offset = 0;
    private boolean isLoading;
    private boolean isScroll;
    private ActivityResultLauncher<Intent> editResultLauncher;

    public DraftVideosFragment() {
    }

    public DraftVideosFragment(String profileId) {
        Bundle args = new Bundle();
        args.putString(Constants.TAG_PROFILE_ID, profileId);
        setArguments(args);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (mContext == null) mContext = getActivity();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        editResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        swipeRefresh(true);
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_videos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);
        loadMoreProgress = rootView.findViewById(R.id.loadMoreProgress);
        nested_scroll = rootView.findViewById(R.id.nested_scroll);

        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(mContext, R.color.colorPrimary));
        recyclerView.setHasFixedSize(true);
        layoutManager = new GridLayoutManager(mContext, 3);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setNestedScrollingEnabled(false);

        videosAdapter = new VideosAdapter2(getActivity(), videoList, this, Constants.TAG_DRAFT_VIDEOS);
        recyclerView.setAdapter(videosAdapter);

        int spacingInPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 1, mContext.getResources().getDisplayMetrics());
        recyclerView.addItemDecoration(new SpacesItemDecoration(spacingInPx));
        videosAdapter.notifyDataSetChanged();
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return videosAdapter.isFooter(position) ? layoutManager.getSpanCount() : 1;
            }
        });

        mSwipeRefreshLayout.setOnRefreshListener(() -> swipeRefresh(true));
        nested_scroll.setOnScrollChangeListener((NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) -> {
            if (scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {
                if (!isLoading) {
                    isLoading = true;
                    isScroll = true;
                    getDraftVideos();
                }
            }
        });

        swipeRefresh(true);
    }

    private void getDraftVideos() {
        if (!NetworkReceiver.isConnected()) {
            swipeRefresh(false);
            nullLay.setVisibility(View.VISIBLE);
            nullImage.setVisibility(View.GONE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
            if (loadMoreProgress != null) loadMoreProgress.setVisibility(View.GONE);
            return;
        }

        // Use swipe-refresh only — no center ProgressBar
        if (loadMoreProgress != null) loadMoreProgress.setVisibility(View.GONE);
        if (offset == 0 && mSwipeRefreshLayout != null && !mSwipeRefreshLayout.isRefreshing()) {
            mSwipeRefreshLayout.setRefreshing(true);
        }

        Map<String, String> params = new HashMap<>();
        params.put(Constants.TAG_USER_ID, GetSet.getUserId() == null ? "" : GetSet.getUserId());
        params.put(Constants.TAG_OFFSET, String.valueOf(offset));
        params.put(Constants.TAG_LIMIT, String.valueOf(Constants.MAX_LIMIT));
        Timber.d("getDraftVideos params: %s", new Gson().toJson(params));

        apiInterface.getDraftVideos(params).enqueue(new Callback<VideoListResponse>() {
            @Override
            public void onResponse(@NotNull Call<VideoListResponse> call, @NotNull Response<VideoListResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().getStatus())) {
                    if (isScroll) removeLoadMore();
                    if (offset == 0) videoList.clear();

                    List<VideoListResponse.Result> resultList = response.body().getResult();
                    if (resultList != null && !resultList.isEmpty()) {
                        videoList.addAll(resultList);
                        recyclerView.setVisibility(View.VISIBLE);
                        videosAdapter.notifyDataSetChanged();
                        offset += Constants.MAX_LIMIT;
                        isLoading = false;
                    } else {
                        videosAdapter.notifyDataSetChanged();
                        isLoading = true;
                    }
                    setNullLay();
                } else {
                    if (isScroll) removeLoadMore();
                    isLoading = true;
                    setNullLay();
                }

                if (mSwipeRefreshLayout.isRefreshing()) {
                    swipeRefresh(false);
                }
                loadMoreProgress.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(@NotNull Call<VideoListResponse> call, @NotNull Throwable t) {
                t.printStackTrace();
                swipeRefresh(false);
                if (offset >= Constants.MAX_LIMIT) offset -= Constants.MAX_LIMIT;
                removeLoadMore();
                call.cancel();
                isLoading = false;
                loadMoreProgress.setVisibility(View.GONE);
            }
        });
    }

    private void swipeRefresh(boolean refresh) {
        if (mSwipeRefreshLayout == null) return;
        mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            offset = 0;
            isScroll = false;
            isLoading = false;
            getDraftVideos();
        }
    }

    /** Call whenever Draft tab is shown (swipe / tap / profile reopen). */
    public void refreshDrafts() {
        if (!isAdded() || mSwipeRefreshLayout == null) return;
        swipeRefresh(true);
    }

    private void setNullLay() {
        if (videoList.isEmpty()) {
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
            nullImage.setVisibility(View.VISIBLE);
            nullText.setText(mContext.getString(R.string.no_drafts_found));
            nullLay.setVisibility(View.VISIBLE);
        } else {
            nullLay.setVisibility(View.GONE);
        }
    }

    private void removeLoadMore() {
        if (!videoList.isEmpty() && videoList.get(videoList.size() - 1) == null) {
            videoList.remove(videoList.size() - 1);
            videosAdapter.notifyItemRemoved(videoList.size());
        }
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {
        if (!(o instanceof VideoListResponse.Result)) return;
        VideoListResponse.Result item = (VideoListResponse.Result) o;
        // Pass full draftvideos item → PostVideoActivity
        Intent intent = new Intent(mContext, PostVideoActivity.class);
        intent.putExtra(Constants.TAG_VIDEO_ID, item.getVideoId());
        intent.putExtra(Constants.TAG_NAME, item.getName());
        intent.putExtra(Constants.TAG_DESCRIPTION, item.getVideoDescription());
        intent.putExtra(Constants.TAG_PUBLISH_MODE, item.getMode());
        intent.putExtra(Constants.TAG_LOCATION_NAME, item.getLocation());
        if (item.getLat() != null) {
            intent.putExtra(Constants.TAG_LOCATION_LAT, item.getLat());
        }
        if (item.getLon() != null) {
            intent.putExtra(Constants.TAG_LOCATION_LNG, item.getLon());
        }
        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getStreamThumbnail());
        intent.putExtra(Constants.TAG_VIDEO_PATH, item.getPlaybackUrl());
        intent.putExtra(Constants.TAG_GIF, item.getGifUrl());
        intent.putExtra(Constants.TAG_USER_ID, item.getUserId());
        intent.putExtra(Constants.TAG_USER_NAME, item.getUserName());
        intent.putExtra(Constants.TAG_USER_IMAGE, item.getUserImage());
        intent.putExtra(Constants.TAG_VIDEO_STATUS, item.getVideoStatus());
        intent.putExtra(Constants.TAG_POSITION, item.getPosition());
        intent.putExtra("is_draft", item.getIsDraft() != null && item.getIsDraft());
        intent.putExtra("playback_duration", item.getPlaybackDuration());
        // use_audio + audio category from draftvideos ("0"/empty = no category)
        intent.putExtra(Constants.TAG_USE_AUDIO, item.isUseAudioEnabled());
        String draftCategoryId = item.getAudioCategory();
        if (!TextUtils.isEmpty(draftCategoryId)
                && !"0".equals(draftCategoryId.trim())
                && !"null".equalsIgnoreCase(draftCategoryId.trim())) {
            intent.putExtra(Constants.TAG_AUDIOCATEGORY, draftCategoryId.trim());
        }
        String draftCategoryName = item.getAudioCategoryName();
        if (!TextUtils.isEmpty(draftCategoryName)) {
            intent.putExtra(Constants.TAG_AUDIO_CATEGORY_NAME, draftCategoryName.trim());
        }
        intent.putExtra(Constants.TAG_EDIT, true);
        intent.putExtra(Constants.TAG_TYPE, Constants.TAG_DRAFT_VIDEOS);
        // Photo draft → PostVideo photo UI + postphoto publish (is_draft=false)
        if (Constants.TAG_PHOTO.equals(item.getPlaytype())) {
            intent.putExtra(Constants.TAG_IS_PHOTO_POST, true);
            // photo_id is draft name (photo_xxx), not mongo video_id
            if (!TextUtils.isEmpty(item.getName())) {
                intent.putExtra(Constants.TAG_PHOTO_ID, item.getName());
            }
            ArrayList<String> imageUrls = new ArrayList<>();
            if (item.getImages() != null) {
                for (VideoListResponse.Result.DraftImage img : item.getImages()) {
                    if (img != null && !TextUtils.isEmpty(img.getUrl())) {
                        imageUrls.add(img.getUrl());
                    }
                }
            }
            if (imageUrls.isEmpty() && !TextUtils.isEmpty(item.getStreamThumbnail())) {
                imageUrls.add(item.getStreamThumbnail());
            }
            intent.putStringArrayListExtra(Constants.TAG_PHOTO_PATHS, imageUrls);
            if (!TextUtils.isEmpty(item.getSoundId())) {
                intent.putExtra(Constants.TAG_SOUND_ID, item.getSoundId());
            }
            if (item.getSlideDuration() != null && item.getSlideDuration() > 0) {
                intent.putExtra("slide_duration", item.getSlideDuration());
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        if (editResultLauncher != null) {
            editResultLauncher.launch(intent);
        } else {
            startActivity(intent);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(VideoDeleteEvent event) {
        swipeRefresh(true);
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }
}
