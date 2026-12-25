package com.app.alhawanajd.home;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.recyclerview.widget.SnapHelper;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.alhawanajd.home.eventbus.VideoZoomEvent;
import com.app.helper.callback.AdapterSpeedChanger;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.app.alhawanajd.BuildConfig;
import com.app.alhawanajd.R;
import com.app.db.DBHelper;
import com.app.alhawanajd.App;
import com.app.alhawanajd.LoginActivity;
import com.app.alhawanajd.MainActivity;
import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.home.eventbus.ForYouFollowFollowing;
import com.app.alhawanajd.home.eventbus.ForYouUpdateGiftMessageCount;
import com.app.alhawanajd.home.eventbus.ForYouVideoFav;
import com.app.alhawanajd.home.eventbus.ForYouVideoLike;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.OnVerticalScrollListener;
import com.app.helper.PermissionsUtils;
import com.app.helper.SpeedyLinearLayoutManager;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.helper.callback.OnOkCancelClickListener;
import com.app.helper.callback.PlayerRecyclerListener;
import com.app.helper.callback.ProfileImageClickListener;
import com.app.model.GetSet;
import com.app.model.HomeResponse;
import com.app.model.Request.HomeRequest;
import com.app.model.SingleVideoResponse;
import com.app.model.UserList;
import com.app.model.event.ForYouScrollEvent;
import com.app.model.event.HomePipModeEvent;
import com.app.model.event.HomeBottomNavRefreshDoneEvent;
import com.app.model.event.HomeTabRefreshEvent;
import com.app.model.event.VideoDeleteEvent;
import com.app.model.playlist.GetPlaylistDetailRequest;
import com.app.model.playlist.GetPlaylistDetailResponse;
import com.app.model.playlist.PlaylistDetailVideo;
import com.app.utils.Constants;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.app.utils.exoutils.ExoPlayerUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class ForYouVideoFragment extends Fragment implements AdapterItemClickListener, PlayerRecyclerListener, AdapterSpeedChanger {

    private static final String TAG = ForYouVideoFragment.class.getSimpleName();
    private Context mContext;
    public static final int LOAD_MORE_MAX_LIMIT = 20;
    public ForYouExoPlayerRecyclerView exoplayerRecyclerViewForYou;
    private Call<HomeResponse> apiCall;
    public SpeedyLinearLayoutManager customLinearLayoutManager;
    private String from_key = "";

    // Video Page
    ArrayList<HomeResponse.Result> homeApiResponse = new ArrayList<>();

    ArrayList<UserList.Result> liveUser = new ArrayList<>();

    boolean tagging = true, scrollLoadMore = false, apiLoadMore = false, hasInterest = true;
    ProfileImageClickListener profileImageClickListener;
    Handler handler = new Handler();
    ProgressBar loadMoreProgress;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ApiInterface apiInterface;
    private ImageView btnBack;
    private TextView nullText;
    private ImageView nullImage;
    private RelativeLayout nullLay;
    private HomeVideoAdapter videoAdapter;
    private Boolean isViewPagerVisible = false;
    private String from = null;
    public boolean isDeleted = false;
    public boolean isscrollcheck = false;
    private SnapHelper snapHelper;
    Boolean isShowLoadMore = false;
    Runnable playVideoOnceRunnable = new Runnable() {
        @Override
        public void run() {
            startPlaybackIfVisible();
        }
    };
    Runnable videoRunnable = new Runnable() {
        @Override
        public void run() {
            if (isHomeFeedActive() && homeApiResponse.size() > 0) {
                Timber.i("isViewPagerVisible enter");
                handler.removeCallbacks(playVideoOnceRunnable);
                handler.postDelayed(playVideoOnceRunnable, 1000);
                if (exoplayerRecyclerViewForYou != null) {
                    exoplayerRecyclerViewForYou.setPlayControl(
                            videoAdapter == null || videoAdapter.commentListDialog == null
                                    || !videoAdapter.commentListDialog.isShowing());
                }
                handler.removeCallbacks(videoRunnable);
            } else if (isViewPagerVisible && homeApiResponse.isEmpty()) {
                handler.postDelayed(videoRunnable, 1000);
            }
        }
    };

    // TODO: 23/10/21 @VishnuKumar
    public SpeedyLinearLayoutManager layoutManager;
    private String apiType = null, tagId = null, selectedVideoId = null;
    /** Playlist-only feed (chips / PlaylistsList → MultipleVideo). Null = old getAllVideos path. */
    private String playlistId = null;
    /** Places MultVideo only (SearchPlaces / PlaceDetail). Null = do not send places param. */
    private String placeName = null;
    /**
     * Notification / system-notification entry: show only {@link #selectedVideoId},
     * no vertical swipe to prev/next. Other MultipleVideo flows unchanged.
     */
    private boolean notificationSingleVideo = false;

    public static ArrayList<String> updatedVideoList = new ArrayList<>();
    //oct 3
    // private int lastVisibleItem = -1, lastOffset = -1, videoPosition = -1;

    private int lastVisibleItem = -1;
    private int lastOffset = 0;
    private int videoPosition = -1;

    private ProgressDialog progressDialog;
    private ActivityResultLauncher<String[]> storagePermissionResult;
    private ActivityResultLauncher<String[]> gallerypermissionResult;
    private ActivityResultLauncher<Intent> editResultLauncher;

    SharedPreferences watchPref;

    // 🔹 pagination variables
    private boolean isLoading = false;
    private boolean isLastPage = false;

    public static ForYouVideoFragment newInstance(ProfileImageClickListener mProfileImageClickListener) {
        ForYouVideoFragment forYouVideoFragment = new ForYouVideoFragment();
        forYouVideoFragment.profileImageClickListener = mProfileImageClickListener;
        return forYouVideoFragment;
    }

    // EventBus
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouFollowFollowing event) {
        Timber.d("ForYouFollowFollowing isFollow=>  %s", event.isFollow);

        Bundle payload = new Bundle();
        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getPublisherId().equals(event.PublisherId)) {
                if (homeApiResponse.get(i).getFollowedUser()) {
                    homeApiResponse.get(i).setFollowedUser(false);
                    payload.putString("follow", "false");
                } else {
                    homeApiResponse.get(i).setFollowedUser(true);
                    payload.putString("follow", "true");
                }
                //  EventBus.getDefault().post(new ForYouProfileUpdate(event.PublisherId));
                videoAdapter.notifyItemChanged(i, payload);
            }
        }

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouVideoLike event) {
        Timber.d("ForYouVideoLike =>  %s", event);

        Bundle payload = new Bundle();
        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getVideoId().equals(event.VideoId)) {
                if (event.LikeStatus.equals("unliked")) {
                    homeApiResponse.get(i).setIsLiked(false);
                    payload.putString("likes_status", "false");

                } else {
                    homeApiResponse.get(i).setIsLiked(true);
                    payload.putString("likes_status", "true");

                }
                payload.putString("likes_count", (event.LikeCount));
                homeApiResponse.get(i).setLikes(event.LikeCount);
                videoAdapter.notifyItemChanged(i, payload);
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouUpdateGiftMessageCount event) {
        Timber.d("onMessageEvent: %s", event);

        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getVideoId().equals(event.videoId)) {


                Bundle payload = new Bundle();
                if (event.giftOrMessage.equals("gift")) {
                    payload.putString("update_gift_count", event.Count);
                    homeApiResponse.get(i).setVideoGiftCounts(event.Count);

                } else if (event.giftOrMessage.equals("message")) {
                    payload.putString("update_video_comment_count", event.Count);
                    homeApiResponse.get(i).setVideoGiftCounts(event.Count);
                }
                videoAdapter.notifyItemChanged(i, payload);
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouVideoFav event) {
        Timber.d("onMessageEvent: %s", new Gson().toJson(event));
        if (!event.isFav.equals("Sound")) {
            for (int i = 0; i < homeApiResponse.size(); i++) {
                if (homeApiResponse.get(i).getVideoId().equals(event.videoId)) {
                    Bundle payload = new Bundle();
                    if (event.isFav.equals("Report"))
                        homeApiResponse.get(i).setIsVideoReported(event.status);
                    else
                        homeApiResponse.get(i).setVideoIsFavorite(event.status);

                    payload.putString(event.isFav, String.valueOf(event.status));
                    videoAdapter.notifyItemChanged(i, payload);
                }
            }
        } else /*if (event.isFav.equals("Sound"))*/ {
            for (int i = 0; i < homeApiResponse.size(); i++) {
                //Here videoId means soundId
                if (homeApiResponse.get(i).getSoundtracks().getSoundId().equals(event.videoId)) {
                    Bundle payload = new Bundle();
                    homeApiResponse.get(i).getSoundtracks().setIsFavorite(event.status);
                    payload.putString(event.isFav, String.valueOf(event.status));
                    videoAdapter.notifyItemChanged(i, payload);
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouScrollEvent event) {
        exoplayerRecyclerViewForYou.smoothScrollToPosition(0);
//        layoutManager.scrollToPositionWithOffset(0, 0);
        if (event.isRefresh()) {

        }
    }

    /** TikTok-style: refresh For You feed when home tab is re-tapped. */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onHomeTabRefresh(HomeTabRefreshEvent event) {
        // Only the visible home For You feed — ignore other ForYouVideoFragment instances
        if (!isAdded() || !isResumed() || !Boolean.TRUE.equals(isViewPagerVisible)) return;
        if (apiType == null || !apiType.equals(Constants.TAG_FOR_YOU)) return;

        if (exoplayerRecyclerViewForYou != null) {
            exoplayerRecyclerViewForYou.smoothScrollToPosition(0);
            exoplayerRecyclerViewForYou.onPausePlayer();
        }
        videoPosition = -1;
        if (homeApiResponse != null) {
            homeApiResponse.clear();
        }
        if (videoAdapter != null) {
            videoAdapter.notifyDataSetChanged();
        }
        if (swipeRefreshLayout != null) {
            swipeRefresh(true);
        }
    }



    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(VideoZoomEvent event) {
        Log.e(TAG,"SIVASHANKARI : 1" + event.availableHeightPx);
        if (customLinearLayoutManager == null) return;
        int pos = customLinearLayoutManager.findFirstVisibleItemPosition();
        View currentView = customLinearLayoutManager.findViewByPosition(pos);
        if (currentView == null) return;

        View mediaContainer = currentView.findViewById(R.id.mediaContainer);
        if (mediaContainer == null) return;

        ViewGroup.LayoutParams lp = mediaContainer.getLayoutParams();
        lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
        if (lp instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams clp = (ConstraintLayout.LayoutParams) lp;
            clp.verticalBias = 0.5f;
            clp.topMargin = 0;
        }
        mediaContainer.setScaleX(1f);
        mediaContainer.setScaleY(1f);
        mediaContainer.setTranslationY(0f);
        mediaContainer.setLayoutParams(lp);

        StyledPlayerView playerView = null;
        if (mediaContainer instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) mediaContainer;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c instanceof StyledPlayerView) {
                    playerView = (StyledPlayerView) c;
                    break;
                }
            }
        }

        if (playerView != null) {
            Log.e(TAG,"SIVASHANKARI : 1 playernot null" );
            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
            );
            playerView.setLayoutParams(flp);
        }
    }





    private void shrinkVideo(View mediaContainer, View mediaCover) {
        if (mediaContainer == null) return;

        mediaContainer.animate()
                .scaleX(0.55f)       // shrink to ~55%
                .scaleY(0.55f)
                .translationY(-App.dpToPx(requireContext(), 160)) // move up slightly
                .setDuration(300)
                .start();

        if (mediaCover != null) {
            mediaCover.animate()
                    .scaleX(0.55f)
                    .scaleY(0.55f)
                    .translationY(-App.dpToPx(requireContext(), 160))
                    .setDuration(300)
                    .start();
        }
    }


    private void expandVideo(View mediaContainer, View mediaCover) {
        if (mediaContainer == null) return;

        mediaContainer.animate()
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0)
                .setDuration(300)
                .start();

        if (mediaCover != null) {
            mediaCover.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0)
                    .setDuration(300)
                    .start();
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            Bundle bundle = getArguments();
            apiType = bundle.getString(Constants.TAG_TYPE);
            Timber.tag(TAG).d("onCreate apiType: %s", apiType);
            if (bundle.containsKey(Constants.TAG_FROM)) {
                from = bundle.getString(Constants.TAG_FROM);
                Timber.tag(TAG).d("onCreate from: %s", from);
            }

            if (bundle.containsKey(Constants.TAG_POSITION)) {
                videoPosition = bundle.getInt(Constants.TAG_POSITION);
                // Photo feed pages from offset 0 (do not seed lastOffset with click position)
                if (Constants.TAG_PHOTO.equals(apiType)) {
                    lastOffset = 0;
                } else {
                    lastOffset = videoPosition;
                }
                Timber.tag(TAG).d("onCreate videoPosition: %s", videoPosition);
                Timber.tag(TAG).d("onCreate lastOffset0: %s", lastOffset);
            } else {
                lastOffset = 0;
                Timber.tag(TAG).d("onCreate lastOffset1: %s", lastOffset);
            }

            if (bundle.containsKey(Constants.TAG_VIDEO_ID)) {
                tagId = bundle.getString(Constants.TAG_TAGID);
                selectedVideoId = bundle.getString(Constants.TAG_VIDEO_ID);
                Timber.tag(TAG).d("onCreate tagId: %s", tagId);
            }

            if (bundle.containsKey(Constants.TAG_PLAYLIST_ID)) {
                playlistId = bundle.getString(Constants.TAG_PLAYLIST_ID);
                Timber.tag(TAG).d("onCreate playlistId: %s", playlistId);
            }

            if (bundle.containsKey(Constants.TAG_PLACES)) {
                placeName = bundle.getString(Constants.TAG_PLACES);
                Timber.tag(TAG).d("onCreate placeName: %s", placeName);
            }

            if (bundle.containsKey("from_key")) {
                from_key = bundle.getString("from_key");
            }

            notificationSingleVideo = bundle.getBoolean(Constants.EXTRA_FROM_NOTIFICATION_VIDEO, false)
                    || Constants.TAG_NOTIFICATION_PAGE.equals(from);
        }
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        //  Toast.makeText(getActivity(),""+apiType,Toast.LENGTH_LONG).show();
        watchPref = getContext().getSharedPreferences("WatchVideo", MODE_PRIVATE);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_foryou_video, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);


        progressDialog = new ProgressDialog(requireContext());
        progressDialog.setTitle("Loading..");
        progressDialog.setIndeterminate(true);

        updateWatchVideo();
        exoplayerRecyclerViewForYou = view.findViewById(R.id.videoRecyclerview);
        exoplayerRecyclerViewForYou.setMediaObjects(homeApiResponse);
        exoplayerRecyclerViewForYou.setListener(this);

        videoAdapter = new HomeVideoAdapter(getActivity(), homeApiResponse, initGlide(), apiType, this, from, from_key,this);
        layoutManager = new SpeedyLinearLayoutManager(getContext());
        exoplayerRecyclerViewForYou.setLayoutManager(layoutManager);
        exoplayerRecyclerViewForYou.setAdapter(videoAdapter);

        customLinearLayoutManager = new SpeedyLinearLayoutManager(mContext);
        exoplayerRecyclerViewForYou.setLayoutManager(customLinearLayoutManager);
        if (notificationSingleVideo) {
            customLinearLayoutManager.setScrollEnabled(false);
            if (layoutManager != null) layoutManager.setScrollEnabled(false);
        }

        // Disable RecyclerView item change animations to prevent flicker when updating likes/comments
        // IMPORTANT: This must be AFTER setting the final LayoutManager
        RecyclerView.ItemAnimator animator = exoplayerRecyclerViewForYou.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
        }

        initPermission();
        initResultLauncher();

     /*   OnVerticalScrollListener scrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();

                if (homeApiResponse.size() < lastOffset) return;
                else lastOffset = homeApiResponse.size();
                scrollLoadMore = true;

                exoplayerRecyclerViewForYou.stopScroll();
                if (scrollLoadMore){
                    getForYouDataFromApi(lastOffset);
                }
            }

            @Override
            public void onScrolledDown(int dx, int dy) {
                super.onScrolledDown(dx, dy);
//                Timber.d("onScrolledDown: dx: %d dy: %d", dx, dy);
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                EventBus.getDefault().post(new VideoZoomEvent(0));  //to reset the hide view in activity and fragments

                int visibleIndex = customLinearLayoutManager.findFirstVisibleItemPosition();
                int visibleIndexlast = customLinearLayoutManager.findLastVisibleItemPosition();
                Timber.d("onScrollStateChanged: %s", swipeRefreshLayout.isRefreshing());
                Timber.d("onScrollStateChanged_Index: %s", visibleIndex);
                Timber.d("onScrollStateChanged_visibleIndexlast: %s", visibleIndexlast);
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                        newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                        videoAdapter.showLoader();
                        if (!swipeRefreshLayout.isRefreshing()) {
                            isscrollcheck = true;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    videoAdapter.showLoader();
                                    if (visibleIndexlast == 1){
                                        videoAdapter.hideLoader();
                                        getForYouDataFromApi(lastOffset);
                                    }
                                }
                            }, 1000);
                        }
                    }
                }

                *//*if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
\                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    Timber.d("onScrollStateChanged: %s, %s", lastVisibleItem, lastOffset);
                    if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                        if (homeApiResponse.size() >= 10) {
                            if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && scrollLoadMore) {
                                getForYouDataFromApi(lastOffset);
                            }
                        } else {
                            if (lastVisibleItem == homeApiResponse.size() - 1) {
                                getForYouDataFromApi(lastOffset);
                            }
                        }
                    } else {
                        if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && scrollLoadMore) {
                            getForYouDataFromApi(lastOffset);
                        }
                    }
                }*//*

            }
        };
        exoplayerRecyclerViewForYou.addOnScrollListener(scrollListener);
*/

        OnVerticalScrollListener scrollListener = new OnVerticalScrollListener() {

            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                Log.e(TAG,"VIDEO_DBG : onScrolledToBottom " );
                if (scrollLoadMore && !isLoading && !isLastPage
                        && !swipeRefreshLayout.isRefreshing()
                        && homeApiResponse.size() > 0) {
                    getForYouDataFromApi(lastOffset);
                }
            }

            @Override
            public void onScrolledDown(int dx, int dy) {
                super.onScrolledDown(dx, dy);
                Log.e(TAG,"VIDEO_DBG : onScrolledDown " );
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                Log.e(TAG,"VIDEO_DBG : onScrollStateChanged " );

                exoplayerRecyclerViewForYou.setPlayBackSpeed(false,1.0f);
                EventBus.getDefault().post(new VideoZoomEvent(0)); // reset hide views

                SharedPreferences prefs = mContext.getSharedPreferences("speed_prefs", Context.MODE_PRIVATE);
                prefs.edit().putFloat("speed_value", 1.0f).apply();

                int firstVisible = customLinearLayoutManager.findFirstVisibleItemPosition();
                int lastVisible = customLinearLayoutManager.findLastVisibleItemPosition();
                int totalCount = layoutManager.getItemCount();

                Timber.d("ScrollState: %s, first: %s, last: %s, total: %s",
                        newState, firstVisible, lastVisible, totalCount);

           /*     if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                        newState == RecyclerView.SCROLL_STATE_SETTLING) {

                    // Trigger load more if near end
                    if (scrollLoadMore && lastVisible >= totalCount - 2 && !swipeRefreshLayout.isRefreshing()) {
                        scrollLoadMore = false; // prevent multiple calls
                        videoAdapter.showLoader();
                        getForYouDataFromApi(lastOffset);
                    }
                }*/

                if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                        newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    Timber.d("onScrollStateChanged: %s, %s", lastVisibleItem, lastOffset);
                    if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                        if (homeApiResponse.size() >= 10) {
                            if (lastVisibleItem >= (homeApiResponse.size() - 1) - 5 && scrollLoadMore && !isLoading && !isLastPage) {
                                getForYouDataFromApi(lastOffset);
                            }
                        } else {
                            if (lastVisibleItem >= homeApiResponse.size() - 1 && !isLoading && !isLastPage) {
                                getForYouDataFromApi(lastOffset);
                            }
                        }
                    } else {
                        if (lastVisibleItem >= (homeApiResponse.size() - 1) - 5 && scrollLoadMore && !isLoading && !isLastPage) {
                            getForYouDataFromApi(lastOffset);
                        }
                    }
                }
            }
        };
        exoplayerRecyclerViewForYou.addOnScrollListener(scrollListener);


        snapHelper = new PagerSnapHelper() {

            // Increase threshold values - adjust these as needed
            private static final int FLING_THRESHOLD_MULTIPLIER = 1; // Default is usually 1
            private static final float SCROLL_THRESHOLD = 0.25f; // 60% of item height/width needed to trigger snap


            /* Override to disable the snap on loading view */
            @Nullable
            @org.jetbrains.annotations.Nullable
            @Override
            public View findSnapView(RecyclerView.LayoutManager layoutManager) {
                int position = ((LinearLayoutManager) layoutManager).findLastVisibleItemPosition();
                Timber.d("SnapHelper: findSnapView %d, %d", homeApiResponse.size(), position);
                if (position == homeApiResponse.size()/* && false*/) {
                    return null;
                } else {
                    if (profileImageClickListener != null && homeApiResponse.size() > 0) {
                        profileImageClickListener.onUserClicked(false, new FollowingProfileUpdate(homeApiResponse.get(position == -1 ? 0 : position).getPublisherId(),
                                homeApiResponse.get(position == -1 ? 0 : position).getPublisherImage(), ""));
                    }
                    return super.findSnapView(layoutManager);
                }
            }


            /*
            @Override
            public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int velocityX, int velocityY) {
                LinearLayoutManager linearLayoutManager = (LinearLayoutManager) layoutManager;

                // Get current position more reliably
                int currentPosition = getCurrentVisiblePosition(linearLayoutManager);
                int itemCount = linearLayoutManager.getItemCount();

                if (itemCount == 0 || currentPosition == RecyclerView.NO_POSITION) {
                    return RecyclerView.NO_POSITION;
                }

                // Determine orientation and velocity
                boolean isVertical = linearLayoutManager.getOrientation() == LinearLayoutManager.VERTICAL;
                int velocity = isVertical ? velocityY : velocityX;

                // Calculate minimum velocity threshold
                int minVelocity = (int) (layoutManager.getHeight() * FLING_THRESHOLD_MULTIPLIER);
                if (!isVertical) {
                    minVelocity = (int) (layoutManager.getWidth() * FLING_THRESHOLD_MULTIPLIER);
                }

                // For low velocity, check scroll distance
                if (Math.abs(velocity) < minVelocity) {
                    View currentView = linearLayoutManager.findViewByPosition(currentPosition);
                    if (currentView == null) {
                        return currentPosition;
                    }

                    // Calculate scroll ratio
                    int viewSize = isVertical ? currentView.getHeight() : currentView.getWidth();
                    int viewOffset = isVertical ? Math.abs(currentView.getTop()) : Math.abs(currentView.getLeft());
                    float scrollRatio = (float) viewOffset / viewSize;

                    if (scrollRatio < SCROLL_THRESHOLD) {
                        return currentPosition; // Stay on current item
                    }
                }

                // Determine target position - FORCE single step movement
                int targetPosition = currentPosition;

                if (velocity > minVelocity) {
                    // Forward/down - go to next video
                    targetPosition = Math.min(currentPosition + 1, itemCount - 1);
                } else if (velocity < -minVelocity) {
                    // Backward/up - go to previous video (ONLY one step back)
                    targetPosition = Math.max(currentPosition - 1, 0);
                }

                // Log for debugging
                Timber.d("SnapHelper: velocity=%d, current=%d, target=%d", velocity, currentPosition, targetPosition);

                return targetPosition;
            }

            // Helper method to get current position more reliably
            private int getCurrentVisiblePosition(LinearLayoutManager layoutManager) {
                // Try to get the most visible item
                int firstVisible = layoutManager.findFirstVisibleItemPosition();
                int lastVisible = layoutManager.findLastVisibleItemPosition();

                if (firstVisible == RecyclerView.NO_POSITION) {
                    return RecyclerView.NO_POSITION;
                }

                // For single item per page (PagerSnapHelper behavior)
                // Return the first completely visible, or first visible if none completely visible
                int firstCompletelyVisible = layoutManager.findFirstCompletelyVisibleItemPosition();
                if (firstCompletelyVisible != RecyclerView.NO_POSITION) {
                    return firstCompletelyVisible;
                }

                // If no completely visible item, find the most visible one
                View mostVisibleView = null;
                int mostVisiblePosition = firstVisible;
                int maxVisibleArea = 0;

                for (int i = firstVisible; i <= lastVisible; i++) {
                    View view = layoutManager.findViewByPosition(i);
                    if (view != null) {
                        int visibleArea = getVisibleArea(view, layoutManager);
                        if (visibleArea > maxVisibleArea) {
                            maxVisibleArea = visibleArea;
                            mostVisiblePosition = i;
                            mostVisibleView = view;
                        }
                    }
                }

                return mostVisiblePosition;
            }

            // Calculate visible area of a view
            private int getVisibleArea(View view, LinearLayoutManager layoutManager) {
                boolean isVertical = layoutManager.getOrientation() == LinearLayoutManager.VERTICAL;

                if (isVertical) {
                    int top = Math.max(0, view.getTop());
                    int bottom = Math.min(layoutManager.getHeight(), view.getBottom());
                    return Math.max(0, bottom - top);
                } else {
                    int left = Math.max(0, view.getLeft());
                    int right = Math.min(layoutManager.getWidth(), view.getRight());
                    return Math.max(0, right - left);
                }
            }
            @Override
            protected LinearSmoothScroller createScroller(RecyclerView.LayoutManager layoutManager) {
                return new LinearSmoothScroller(exoplayerRecyclerViewForYou.getContext()) {
                    @Override
                    protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
                        // Slower scrolling animation (higher value = slower)
                        return 200f / displayMetrics.densityDpi; // Default is usually 25f
                    }

                    @Override
                    protected int calculateTimeForScrolling(int dx) {
                        // Minimum time for scroll animation (in milliseconds)
                        return Math.max(100, super.calculateTimeForScrolling(dx)); //300
                    }
                };
            }    */
        };
    }

    private void initPermission() {
        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {

                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), x.getKey())) {
                                storagePermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                PermissionsUtils.openPermissionDialog(mContext, new OnOkCancelClickListener() {
                                    @Override
                                    public void onOkClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, mContext.getString(R.string.storage_error));
                            }
                            break;
                        }
                    }
                }

            }
        });

        gallerypermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {

                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), x.getKey())) {
                                gallerypermissionResult.launch(result.keySet().toArray(new String[result.size()]));

                            } else {
                                /*PermissionsUtils.openPermissionDialogg(getApplicationContext(), new OkayCancelCallback() {
                                    @Override
                                    public void onOkayClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, ChatActivity.this.getString(R.string.storage_error));*/
                            }
                            break;
                        }
                    }
                }

            }
        });
    }

    private void initResultLauncher() {
        editResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent intent = result.getData();
                    String videoId = intent.getStringExtra(Constants.TAG_VIDEO_ID);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        HomeResponse.Result item = homeApiResponse.stream().filter(result1 ->
                                result1.getVideoId().equals(videoId)).findAny().orElse(null);
                        if (item != null) {
                            int index = homeApiResponse.indexOf(item);
                            if (index != -1) {
                                Bundle payload = new Bundle();
                                item.setVideoDescription(intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                item.setMode(intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
                                item.getSoundtracks().setUseAudio(intent.getBooleanExtra(Constants.TAG_USE_AUDIO, false));
                                homeApiResponse.set(index, item);
                                payload.putString("video_description", intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                payload.putString("mode", intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
//                                payload.putBoolean(Constants.TAG_USE_AUDIO, intent.getBooleanExtra(Constants.TAG_USE_AUDIO, false));
                                videoAdapter.notifyItemChanged(index, payload);
                            }
                        }
                    } else {
                        for (int index = 0; index < homeApiResponse.size(); index++) {
                            if (videoId.equals(homeApiResponse.get(index).getVideoId())) {
                                Bundle payload = new Bundle();
                                HomeResponse.Result item = homeApiResponse.get(index);
                                item.setVideoDescription(intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                item.setMode(intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
                                homeApiResponse.set(index, item);
                                payload.putString("video_description", intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                payload.putString("mode", intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
                                videoAdapter.notifyItemChanged(index, payload);
                                break;
                            }
                        }
                    }
                }
            }
        });
    }


    private void initView(@NotNull View rootView) {
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        btnBack = rootView.findViewById(R.id.btnBack);
        loadMoreProgress = rootView.findViewById(R.id.loadMoreProgress);
        // Null Layout
        nullText = rootView.findViewById(R.id.nullText);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullLay = rootView.findViewById(R.id.nullLay);
        nullText.setTextColor(ContextCompat.getColor(mContext, R.color.colorWhite));
        nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
        // MultipleVideoActivity uses the per-item btnBack in HomeVideoAdapter (above ExoPlayer).
        // Keep fragment overlay back for TAG_VIDEO / notification when not in MultipleVideoActivity.
        boolean inMultipleVideo = getActivity() instanceof MultipleVideoActivity;
        boolean showBack = !inMultipleVideo && from != null
                && (from.equals(Constants.TAG_VIDEO)
                || from.equals(Constants.TAG_NOTIFICATION_PAGE)
                || from.equals(Constants.TAG_OTHER_PROFILE));
        if (showBack) {
            btnBack.setVisibility(View.VISIBLE);
            btnBack.bringToFront();
            if (LocaleManager.isRtlLanguage(mContext != null ? mContext : requireContext())) {
                btnBack.setRotation(180);
            } else {
                btnBack.setRotation(0);
            }
            btnBack.setOnClickListener(view -> {
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            });
        } else {
            // Hidden here when MultipleVideoActivity — item-level back is shown instead
            btnBack.setVisibility(View.GONE);
        }

        nullLay.setVisibility(View.GONE);

//        EventBus.getDefault().post(new homeForYouSwipePrevent(true, ""));

        isViewPagerVisible = true;

        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.colorBlack));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
        if (notificationSingleVideo) {
            swipeRefreshLayout.setEnabled(false);
        }
        // Caption scroll-up must not trigger pull-to-refresh on the first video.
        swipeRefreshLayout.setOnChildScrollUpCallback((parent, child) -> {
            if (exoplayerRecyclerViewForYou == null) {
                return child != null && child.canScrollVertically(-1);
            }
            for (int i = 0; i < exoplayerRecyclerViewForYou.getChildCount(); i++) {
                View item = exoplayerRecyclerViewForYou.getChildAt(i);
                View caption = item.findViewById(R.id.descriptionScroll);
                if (caption instanceof com.app.helper.MaxHeightNestedScrollView) {
                    com.app.helper.MaxHeightNestedScrollView scroll =
                            (com.app.helper.MaxHeightNestedScrollView) caption;
                    if (scroll.getScrollY() > 0 || scroll.isCaptionGestureActive()) {
                        return true;
                    }
                }
            }
            return exoplayerRecyclerViewForYou.canScrollVertically(-1);
        });

//        if (GetSet.getUserId() != null) {
        swipeRefresh(true);
//        }

        swipeRefreshLayout.setOnRefreshListener(() -> {
            // Profile / opened-from-list feeds: keep the video that was playing.
            // Home For You: always reload from the top (otherwise list stays mid-scroll).
            boolean isHomeForYou = apiType != null && apiType.equals(Constants.TAG_FOR_YOU);
            if (!isHomeForYou) {
                int currentPos = -1;
                if (exoplayerRecyclerViewForYou != null) {
                    currentPos = exoplayerRecyclerViewForYou.targetPosition;
                }
                if (currentPos < 0 && customLinearLayoutManager != null) {
                    currentPos = customLinearLayoutManager.findFirstCompletelyVisibleItemPosition();
                }
                if (currentPos < 0 && customLinearLayoutManager != null) {
                    currentPos = customLinearLayoutManager.findFirstVisibleItemPosition();
                }
                if (currentPos >= 0 && currentPos < homeApiResponse.size()
                        && homeApiResponse.get(currentPos) != null
                        && !TextUtils.isEmpty(homeApiResponse.get(currentPos).getVideoId())) {
                    selectedVideoId = homeApiResponse.get(currentPos).getVideoId();
                    videoPosition = currentPos + 1;
                }
            } else {
                videoPosition = -1;
            }

            homeApiResponse.clear();
            videoAdapter.notifyDataSetChanged();
            swipeRefresh(true);
            //  exoplayerRecyclerViewForYou.playVideo(true);
            exoplayerRecyclerViewForYou.onPausePlayer();
//            EventBus.getDefault().post(new homeForYouSwipePrevent(true, ""));
            isViewPagerVisible = true;
        });
    }


    //correct code for oct month delivery for selected video and not previovs video play
 /*
    private void getForYouDataFromApi(final int finalLastOffset) {
        if (NetworkReceiver.isConnected()) {
            nullLay.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                videoAdapter.showLoader();
            }

            HomeRequest homeRequest = new HomeRequest();
            homeRequest.setUserId(GetSet.getUserId() != null ? GetSet.getUserId() : "");
            homeRequest.setToken(GetSet.getAuthToken());
            homeRequest.setType(apiType);
            homeRequest.setLimit(String.valueOf(LOAD_MORE_MAX_LIMIT));

            if (apiCall != null) {
                apiCall.cancel();
                apiCall = null;
            }

            if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                // ✅ offset = 0,10,20...
                //homeRequest.setLimit(String.valueOf(LOAD_MORE_MAX_LIMIT));
                homeRequest.setOffset(String.valueOf(finalLastOffset));
                if (!hasInterest && lastOffset > 0) {
                    homeRequest.setRequestType("All");
                }
                Timber.d("getForYou HOME DATA: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                Timber.d("getForYou: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                apiCall = apiInterface.getHomeData(homeRequest);
            } else {
                homeRequest.setVideoId(selectedVideoId);
                homeRequest.setTagId(tagId); //tag id is userid
                homeRequest.setOffset(String.valueOf(finalLastOffset));
                //int limi = LOAD_MORE_MAX_LIMIT + videoPosition;
               // homeRequest.setLimit( limi+"");
                //homeRequest.setOffset("1");
                if (swipeRefreshLayout.isRefreshing()) {
                    Timber.tag(TAG).d("videoPosition: %s", videoPosition);
                    Timber.d("getForYou videoPosition: %s", videoPosition + "");
                    homeRequest.setPosition("" + videoPosition);
                   // homeRequest.setPosition("");
                }
                apiCall = apiInterface.getAllVideos(homeRequest);
                Timber.d("getForYou ALLVIDEO: HI params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                Timber.d("getData: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
            }

            apiCall.enqueue(new Callback<HomeResponse>() {
                @Override
                public void onResponse(@NotNull Call<HomeResponse> call, @NotNull Response<HomeResponse> response) {
                    Log.e(TAG,"Home api response : " + new Gson().toJson(response.body()));
                    if (response.isSuccessful() && response.body() != null && response.body().getStatus() != null) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            isscrollcheck = false;
                            apiLoadMore = response.body().getLoadMore();
                            int resultSize = response.body().getResult().size();
                            isShowLoadMore = resultSize > 0;
                            scrollLoadMore = true;

                            if (swipeRefreshLayout.isRefreshing()) { // Refresh
                                exoplayerRecyclerViewForYou.resetPlayingPosition();
                                homeApiResponse.clear();
                                homeApiResponse.addAll(response.body().getResult());
                                videoAdapter.notifyDataSetChanged();

                                exoplayerRecyclerViewForYou.post(() -> {
                                    customLinearLayoutManager.scrollToPositionWithOffset(0, 0);
                                    handler.removeCallbacks(playVideoOnceRunnable);
                                    handler.postDelayed(playVideoOnceRunnable, 500);
                                });
                                handler.removeCallbacks(videoRunnable);
                                if (getActivity() != null) {
                                    if (getActivity() instanceof MainActivity) {
                                        MainActivity activity = (MainActivity) getActivity();
                                        if (activity.viewPager != null && activity.viewPager.getCurrentItem() == 0) {
                                            if (activity.getHomeFragment() != null &&
                                                    activity.getHomeFragment().homeFragViewPager != null &&
                                                    activity.getHomeFragment().homeFragViewPager.getCurrentItem() == 0) {
                                                handler.postDelayed(videoRunnable, 1500);
                                            }
                                        }
                                    } else {
                                        handler.postDelayed(videoRunnable, 1000);
                                    }
                                }
                            } else {
                                hideLoader();
                                int tempPosition = homeApiResponse.size();
                                homeApiResponse.addAll(response.body().getResult());
                                videoAdapter.notifyItemRangeInserted(tempPosition, resultSize);
                                if (lastVisibleItem != -1 && lastVisibleItem == tempPosition) {
                                    exoplayerRecyclerViewForYou.scrollToPosition(tempPosition);
                                }
                            }

                            if (App.isCacheEnabled) {
                                for (HomeResponse.Result result : response.body().getResult()) {
                                    ExoPlayerUtils.cacheVideo(result.getPlaybackUrl(), mContext);
                                }
                            }

                            if (swipeRefreshLayout.isRefreshing() && homeApiResponse.size() > 0) {
                                snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou);
                            }

                            // ✅ Proper row-offset increment
                            if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                                if (resultSize > 0 && apiLoadMore) {
                                    lastOffset = finalLastOffset + LOAD_MORE_MAX_LIMIT; // 0→10→20→30
                                } else {
                                    scrollLoadMore = false;
                                    isShowLoadMore = false;
                                }
                                swipeRefresh(false);
                            } else {
                                lastOffset = finalLastOffset + LOAD_MORE_MAX_LIMIT;
                                swipeRefresh(false);
                            }

                            hideLoader();
                            setNullLay(false);

                            if (finalLastOffset == 0 && homeApiResponse.isEmpty()) {
                                nullLay.setVisibility(View.VISIBLE);
                            }
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(getContext(), LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                    } else {
                        scrollLoadMore = false;
                        hasInterest = false;
                        swipeRefresh(false);
                        hideLoader();
                        setNullLay(false);
                    }
                }

                @Override
                public void onFailure(@NotNull Call<HomeResponse> call, @NotNull Throwable t) {
                    Timber.e("onFailure: %s", t.getMessage());
                    if (!call.isCanceled()) {
                        hideLoader();
                        swipeRefresh(false);
                        // ❌ removed recursive call (it caused infinite loop)
                    }
                }
            });
        } else {
            nullLay.setVisibility(View.VISIBLE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
            swipeRefresh(false);
        }
    }
*/

    //correct code for nov month delivery for selected video and previosu video play
    private void getForYouDataFromApi(final int finalLastOffset) {
        // Notification / system-notification: load exact video_id (getallvideos type=videos
        // returns a feed and used to fall back to index 0 = wrong clip).
        if (notificationSingleVideo) {
            if (finalLastOffset > 0) {
                if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
                    swipeRefresh(false);
                }
                return;
            }
            loadNotificationSingleVideo();
            return;
        }
        if (finalLastOffset > 0 && (isLoading || isLastPage)) {
            if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
                swipeRefresh(false);
            }
            return;
        }
        if (NetworkReceiver.isConnected()) {
            nullLay.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                videoAdapter.showLoader();
            }

            HomeRequest homeRequest = new HomeRequest();
            homeRequest.setUserId(GetSet.getUserId() != null ? GetSet.getUserId() : "");
            homeRequest.setToken(GetSet.getAuthToken());
            homeRequest.setType(apiType);
           // homeRequest.setLimit(String.valueOf(LOAD_MORE_MAX_LIMIT));

            if (finalLastOffset == 0) {
                isLastPage = false;
                if (apiCall != null) {
                    apiCall.cancel();
                    apiCall = null;
                }
            }
            isLoading = true;

            if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                // ✅ offset = 0,20,40...
                homeRequest.setLimit(String.valueOf(LOAD_MORE_MAX_LIMIT));
                homeRequest.setOffset(String.valueOf(finalLastOffset));
                if (!hasInterest && lastOffset > 0) {
                    homeRequest.setRequestType("All");
                }
                Timber.d("getForYou HOME DATA: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                Timber.d("getForYou: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                apiCall = apiInterface.getHomeData(homeRequest);
            } else if (!TextUtils.isEmpty(playlistId)) {
                // Playlist MultVideo only: sheet video ids → getallvideos → filter/reorder
                loadPlaylistFeedFromGetAllVideos(finalLastOffset);
                return;
            } else {
                // Unchanged old path (myvideos / liked / hashtags / etc.)
                homeRequest.setVideoId(selectedVideoId);
                homeRequest.setTagId(tagId); //tag id is userid
                if (Constants.TAG_PHOTO.equals(apiType)) {
                    // Exact iOS params (SearchPhotos → MultVideo):
                    // type=photo, limit=20, offset=1, video_id, tag_id (can be "")
                    // Same JSON @Body as SearchVideos/most_liked (working path).
                    homeRequest.setType(Constants.TAG_PHOTO);
                    homeRequest.setLimit("20");
                    // iOS first page offset=1; load-more uses 21, 41...
                    homeRequest.setOffset(finalLastOffset <= 0 ? "1" : String.valueOf(finalLastOffset));
                    homeRequest.setVideoId(selectedVideoId != null ? selectedVideoId : "");
                    homeRequest.setTagId(tagId != null ? tagId : "");
                    apiCall = apiInterface.getAllVideos(homeRequest);
                    Timber.d("getForYou PHOTO params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                } else if (!TextUtils.isEmpty(placeName)) {
                    // Places MultVideo only (SearchPlaces / PlaceDetail) — match iOS params
                    // iOS: type=places, places=<name>, offset=0, limit=30, position="", video_id=...
                    // Android was sending offset=1 → API returned empty result[]
                    homeRequest.setType(Constants.TAG_PLACES);
                    homeRequest.setPlaces(placeName);
                    homeRequest.setLimit("30");
                    homeRequest.setOffset("0");
                    homeRequest.setPosition("");
                    apiCall = apiInterface.getAllVideos(homeRequest);
                    Timber.d("getForYou ALLVIDEO: HI params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                } else {
                    // Old myvideos / liked / hashtags / etc. — do not change
                    int limi = LOAD_MORE_MAX_LIMIT + videoPosition;
                    homeRequest.setLimit(limi + "");
                    homeRequest.setOffset("1");
                    if (swipeRefreshLayout.isRefreshing()) {
                        Timber.tag(TAG).d("videoPosition: %s", videoPosition);
                        Timber.d("getForYou videoPosition: %s", videoPosition + "");
                        homeRequest.setPosition("");
                    }
                    apiCall = apiInterface.getAllVideos(homeRequest);
                    Timber.d("getForYou ALLVIDEO: HI params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                }
                Timber.d("getData: params type=%s", apiType);
            }

            apiCall.enqueue(new Callback<HomeResponse>() {
                @Override
                public void onResponse(@NotNull Call<HomeResponse> call, @NotNull Response<HomeResponse> response) {
                    Log.e(TAG,"Home api response : " + new Gson().toJson(response.body()));
                    if (response.isSuccessful() && response.body() != null && response.body().getStatus() != null) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            isscrollcheck = false;
                            apiLoadMore = response.body().getLoadMore();
                            int resultSize = response.body().getResult().size();
                            int insertedCount = resultSize;
                            isShowLoadMore = resultSize > 0;
                            scrollLoadMore = true;

                            if (swipeRefreshLayout.isRefreshing()) { // Refresh
                                // Avoid playing 1st item briefly before jumping to clicked video (e.g. SearchVideos)
                                final boolean openSelectedVideo = apiType != null
                                        && !apiType.equals(Constants.TAG_FOR_YOU)
                                        && !TextUtils.isEmpty(selectedVideoId);
                                if (openSelectedVideo) {
                                    exoplayerRecyclerViewForYou.setPlayControl(false);
                                    // Hide until scrolled to clicked video (prevents 1st-video flash on 2nd open)
                                    exoplayerRecyclerViewForYou.setAlpha(0f);
                                }
                                exoplayerRecyclerViewForYou.resetPlayingPosition();
                                homeApiResponse.clear();
                                homeApiResponse.addAll(response.body().getResult());
                                applyNotificationSingleVideoLock();
                                videoAdapter.notifyDataSetChanged();

                                exoplayerRecyclerViewForYou.post(() -> {
                                    int targetIndex = 0;
                                    if (notificationSingleVideo) {
                                        targetIndex = 0;
                                    } else if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                                        // Home For You pull-to-refresh must land on first video
                                        targetIndex = 0;
                                    } else {
                                        // Prefer the video that was playing when refresh started
                                        targetIndex = findIndexByVideoId(homeApiResponse, selectedVideoId);
                                        if (targetIndex < 0) {
                                            if (apiType != null && (apiType.equals("myvideos") || apiType.equals("videos")
                                                    || apiType.equals("favourite") || apiType.equals("repostedvideos")
                                                    || apiType.equals("likedvideos") || apiType.equals("most_liked")
                                                    || apiType.equals(Constants.TAG_PLACES)
                                                    || apiType.equals(Constants.TAG_PHOTO))) {
                                                targetIndex = Math.max(0, videoPosition - 1);
                                            } else if (videoPosition >= 0) {
                                                targetIndex = Math.max(0, videoPosition - 1);
                                            } else {
                                                targetIndex = 0;
                                            }
                                        }
                                    }
                                    if (homeApiResponse.size() > 0) {
                                        targetIndex = Math.max(0, Math.min(targetIndex, homeApiResponse.size() - 1));
                                    } else {
                                        targetIndex = 0;
                                    }
                                    exoplayerRecyclerViewForYou.stopScroll();
                                    customLinearLayoutManager.scrollToPositionWithOffset(targetIndex, 0);
                                    handler.removeCallbacks(playVideoOnceRunnable);
                                    handler.removeCallbacks(videoRunnable);
                                    if (openSelectedVideo || notificationSingleVideo) {
                                        final int playIndex = targetIndex;
                                        exoplayerRecyclerViewForYou.post(() -> {
                                            if (exoplayerRecyclerViewForYou == null) return;
                                            customLinearLayoutManager.scrollToPositionWithOffset(playIndex, 0);
                                            exoplayerRecyclerViewForYou.setAlpha(1f);
                                            exoplayerRecyclerViewForYou.setPlayControl(true);
                                            startPlaybackIfVisible();
                                        });
                                    } else {
                                        handler.postDelayed(playVideoOnceRunnable, 500);
                                    }
                                });


                             /*   exoplayerRecyclerViewForYou.post(() -> {
                                    int targetIndex = 0;

                                    if (apiType.equals("myvideos") || apiType.equals("videos")) {
                                        // ✅ Find the exact index of the selected videoId in the refreshed data
                                        targetIndex = findIndexByVideoId(homeApiResponse, selectedVideoId);
                                        if (targetIndex < 0) {
                                            // Fallback if not found (e.g., server didn’t include it this page)
                                            targetIndex = Math.max(0, Math.min(videoPosition, homeApiResponse.size() - 1));
                                        }
                                    }

                                    // If you use a SnapHelper, temporarily detach to prevent it from snapping back
                                    // (uncomment if needed)
                                    // if (snapHelper != null) snapHelper.attachToRecyclerView(null);

                                    exoplayerRecyclerViewForYou.stopScroll();
                                    customLinearLayoutManager.scrollToPositionWithOffset(targetIndex, 0);

                                    // Reattach SnapHelper
                                    // if (snapHelper != null) exoplayerRecyclerViewForYou.post(() -> snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou));

                                    new Handler().postDelayed(() -> {
                                        exoplayerRecyclerViewForYou.setPlayControl(true);
                                        exoplayerRecyclerViewForYou.playVideo(false);
                                    }, 500);
                                });

                             */   if (!openSelectedVideo) {
                                    handler.removeCallbacks(videoRunnable);
                                    if (getActivity() != null) {
                                        if (getActivity() instanceof MainActivity) {
                                            MainActivity activity = (MainActivity) getActivity();
                                            if (activity.viewPager != null && activity.viewPager.getCurrentItem() == 0) {
                                                if (activity.getHomeFragment() != null &&
                                                        activity.getHomeFragment().homeFragViewPager != null &&
                                                        activity.getHomeFragment().homeFragViewPager.getCurrentItem() == 0) {
                                                    handler.postDelayed(videoRunnable, 1500);
                                                }
                                            }
                                        } else {
                                            handler.postDelayed(videoRunnable, 1000);
                                        }
                                    }
                                }
                            } else {
                                hideLoader();
                                if (notificationSingleVideo) {
                                    // Already have the one notification video — ignore further pages
                                    scrollLoadMore = false;
                                    isShowLoadMore = false;
                                    return;
                                }
                                int tempPosition = homeApiResponse.size();
                                java.util.ArrayList<HomeResponse.Result> toAdd = new java.util.ArrayList<>();
                                if (response.body().getResult() != null) {
                                    for (HomeResponse.Result item : response.body().getResult()) {
                                        if (item == null || TextUtils.isEmpty(item.getVideoId())) {
                                            toAdd.add(item);
                                            continue;
                                        }
                                        boolean exists = false;
                                        for (HomeResponse.Result old : homeApiResponse) {
                                            if (item.getVideoId().equals(old.getVideoId())) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) toAdd.add(item);
                                    }
                                }
                                homeApiResponse.addAll(toAdd);
                                insertedCount = toAdd.size();
                                videoAdapter.notifyItemRangeInserted(tempPosition, toAdd.size());
                                if (lastVisibleItem != -1 && lastVisibleItem == tempPosition) {
                                    exoplayerRecyclerViewForYou.scrollToPosition(tempPosition);
                                }
                            }

                            if (App.isCacheEnabled) {
                                for (HomeResponse.Result result : response.body().getResult()) {
                                    ExoPlayerUtils.cacheVideo(result.getPlaybackUrl(), mContext);
                                }
                            }

                            if (swipeRefreshLayout.isRefreshing() && homeApiResponse.size() > 0) {
                                boolean delaySnap = apiType != null
                                        && !apiType.equals(Constants.TAG_FOR_YOU)
                                        && !TextUtils.isEmpty(selectedVideoId);
                                if (delaySnap) {
                                    // Attach after layout/scroll so SnapHelper does not pull back to index 0
                                    exoplayerRecyclerViewForYou.post(() -> {
                                        if (snapHelper != null && exoplayerRecyclerViewForYou != null) {
                                            snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou);
                                        }
                                    });
                                } else {
                                    snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou);
                                }
                            }

                            // ✅ Proper row-offset increment 0 → 20 → 40 (photo: 0 → 30 → 60)
                            if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                                if (resultSize > 0) {
                                    lastOffset = finalLastOffset + LOAD_MORE_MAX_LIMIT;
                                    scrollLoadMore = resultSize >= LOAD_MORE_MAX_LIMIT || apiLoadMore;
                                    isLastPage = !scrollLoadMore;
                                } else {
                                    scrollLoadMore = false;
                                    isShowLoadMore = false;
                                    isLastPage = true;
                                }
                                swipeRefresh(false);
                            } else if (Constants.TAG_PHOTO.equals(apiType)) {
                                // iOS: offset 1,21,41... limit 20
                                int photoPage = 20;
                                int usedOffset = finalLastOffset <= 0 ? 1 : finalLastOffset;
                                lastOffset = usedOffset + photoPage;
                                scrollLoadMore = resultSize >= photoPage;
                                isLastPage = !scrollLoadMore;
                                swipeRefresh(false);
                            } else {
                                lastOffset = finalLastOffset + LOAD_MORE_MAX_LIMIT;
                                scrollLoadMore = resultSize >= LOAD_MORE_MAX_LIMIT;
                                isLastPage = !scrollLoadMore;
                                swipeRefresh(false);
                            }

                            if (insertedCount == 0 && finalLastOffset > 0) {
                                scrollLoadMore = false;
                                isShowLoadMore = false;
                                isLastPage = true;
                            }

                            isLoading = false;
                            hideLoader();
                            setNullLay(false);

                            if (finalLastOffset == 0 && homeApiResponse.isEmpty()) {
                                nullLay.setVisibility(View.VISIBLE);
                            }
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            isLoading = false;
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(getContext(), LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        } else {
                            isLoading = false;
                            swipeRefresh(false);
                            hideLoader();
                        }
                    } else {
                        isLoading = false;
                        scrollLoadMore = false;
                        hasInterest = false;
                        swipeRefresh(false);
                        hideLoader();
                        setNullLay(false);
                    }
                }

                @Override
                public void onFailure(@NotNull Call<HomeResponse> call, @NotNull Throwable t) {
                    Timber.e("onFailure: %s", t.getMessage());
                    if (!call.isCanceled()) {
                        isLoading = false;
                        hideLoader();
                        swipeRefresh(false);
                        // ❌ removed recursive call (it caused infinite loop)
                    }
                }
            });
        } else {
            isLoading = false;
            nullLay.setVisibility(View.VISIBLE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
            swipeRefresh(false);
        }
    }

    private int findIndexByVideoId(java.util.List<HomeResponse.Result> list, String videoId) {
        if (list == null || videoId == null) return -1;
        for (int i = 0; i < list.size(); i++) {
            HomeResponse.Result r = list.get(i);
            if (r != null && videoId.equals(r.getVideoId())) return i;
        }
        return -1;
    }

    /**
     * Notification / system-notification / activity-feed: fetch the tapped video by id
     * (same API as SingleVideoActivity) so MultipleVideo never shows a random feed item.
     */
    private void loadNotificationSingleVideo() {
        if (TextUtils.isEmpty(selectedVideoId)) {
            hideLoader();
            swipeRefresh(false);
            setNullLay(true);
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            if (nullLay != null) {
                nullLay.setVisibility(View.VISIBLE);
                if (nullText != null) {
                    nullText.setText(mContext.getString(R.string.no_internet_connection));
                }
            }
            swipeRefresh(false);
            return;
        }
        if (nullLay != null) nullLay.setVisibility(View.GONE);
        if (swipeRefreshLayout != null && !swipeRefreshLayout.isRefreshing() && videoAdapter != null) {
            videoAdapter.showLoader();
        }
        isLoading = true;

        HashMap<String, String> request = new HashMap<>();
        request.put("user_id", GetSet.getUserId() != null ? GetSet.getUserId() : "");
        request.put("token", GetSet.getAuthToken() != null ? GetSet.getAuthToken() : "");
        request.put("video_id", selectedVideoId);
        Timber.d("loadNotificationSingleVideo: %s", App.getGsonPrettyInstance().toJson(request));

        Call<SingleVideoResponse> call = apiInterface.getSingleVideo(request);
        call.enqueue(new Callback<SingleVideoResponse>() {
            @Override
            public void onResponse(@NotNull Call<SingleVideoResponse> call,
                                   @NotNull Response<SingleVideoResponse> response) {
                isLoading = false;
                hideLoader();
                if (!isAdded()) return;

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getResult() != null
                        && !response.body().getResult().isEmpty()) {
                    ArrayList<HomeResponse.Result> results = response.body().getResult();
                    HomeResponse.Result only = null;
                    for (HomeResponse.Result r : results) {
                        if (r != null && selectedVideoId.equals(r.getVideoId())) {
                            only = r;
                            break;
                        }
                    }
                    if (only == null) {
                        only = results.get(0);
                    }

                    if (exoplayerRecyclerViewForYou != null) {
                        exoplayerRecyclerViewForYou.setPlayControl(false);
                        exoplayerRecyclerViewForYou.setAlpha(0f);
                        exoplayerRecyclerViewForYou.resetPlayingPosition();
                    }
                    homeApiResponse.clear();
                    homeApiResponse.add(only);
                    applyNotificationSingleVideoLock();
                    if (videoAdapter != null) {
                        videoAdapter.notifyDataSetChanged();
                    }
                    setNullLay(false);
                    swipeRefresh(false);

                    if (exoplayerRecyclerViewForYou != null) {
                        exoplayerRecyclerViewForYou.post(() -> {
                            if (exoplayerRecyclerViewForYou == null || !isAdded()) return;
                            if (customLinearLayoutManager != null) {
                                customLinearLayoutManager.scrollToPositionWithOffset(0, 0);
                            }
                            exoplayerRecyclerViewForYou.setAlpha(1f);
                            exoplayerRecyclerViewForYou.setPlayControl(true);
                            startPlaybackIfVisible();
                        });
                    }
                } else {
                    homeApiResponse.clear();
                    if (videoAdapter != null) videoAdapter.notifyDataSetChanged();
                    setNullLay(true);
                    swipeRefresh(false);
                }
            }

            @Override
            public void onFailure(@NotNull Call<SingleVideoResponse> call, @NotNull Throwable t) {
                isLoading = false;
                Timber.e(t, "loadNotificationSingleVideo failed");
                if (!call.isCanceled()) {
                    hideLoader();
                    swipeRefresh(false);
                }
            }
        });
    }

    /**
     * Notification entry: keep only the tapped video and lock vertical paging.
     * No-op for profile / search / myvideos MultipleVideo flows.
     * Never falls back to index 0 when video_id is missing (that showed the wrong clip).
     */
    private void applyNotificationSingleVideoLock() {
        if (!notificationSingleVideo || homeApiResponse == null || homeApiResponse.isEmpty()) {
            return;
        }
        int idx = findIndexByVideoId(homeApiResponse, selectedVideoId);
        if (idx >= 0) {
            HomeResponse.Result only = homeApiResponse.get(idx);
            homeApiResponse.clear();
            if (only != null) {
                homeApiResponse.add(only);
            }
        } else if (homeApiResponse.size() > 1) {
            // Ambiguous feed without the tapped id — clear rather than show a random first item
            homeApiResponse.clear();
        }
        scrollLoadMore = false;
        isShowLoadMore = false;
        apiLoadMore = false;
        isLoading = false;
        isLastPage = true;
        if (customLinearLayoutManager != null) {
            customLinearLayoutManager.setScrollEnabled(false);
        }
        if (layoutManager != null) {
            layoutManager.setScrollEnabled(false);
        }
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setEnabled(false);
        }
        if (videoAdapter != null) {
            videoAdapter.notifyDataSetChanged();
        }
        if (exoplayerRecyclerViewForYou != null) {
            exoplayerRecyclerViewForYou.setMediaObjects(homeApiResponse);
            exoplayerRecyclerViewForYou.stopScroll();
            if (customLinearLayoutManager != null) {
                customLinearLayoutManager.scrollToPositionWithOffset(0, 0);
            }
        }
    }

    /** Currently visible/playing video id (playlist sheet highlight). */
    @Nullable
    public String getCurrentPlayingVideoId() {
        if (homeApiResponse == null || homeApiResponse.isEmpty()) {
            return selectedVideoId;
        }
        int pos = -1;
        if (exoplayerRecyclerViewForYou != null) {
            pos = exoplayerRecyclerViewForYou.getPlayPosition();
            if (pos < 0) pos = exoplayerRecyclerViewForYou.targetPosition;
        }
        if (pos < 0 && customLinearLayoutManager != null) {
            pos = customLinearLayoutManager.findFirstCompletelyVisibleItemPosition();
            if (pos < 0) pos = customLinearLayoutManager.findFirstVisibleItemPosition();
        }
        if (pos >= 0 && pos < homeApiResponse.size()
                && homeApiResponse.get(pos) != null
                && !TextUtils.isEmpty(homeApiResponse.get(pos).getVideoId())) {
            return homeApiResponse.get(pos).getVideoId();
        }
        return selectedVideoId;
    }

    /**
     * Playlist sheet item tap: jump to that video in the existing feed (no activity recreate).
     * @return true if scrolled to an existing item
     */
    public boolean scrollToVideoById(@Nullable String videoId) {
        if (TextUtils.isEmpty(videoId) || homeApiResponse == null || homeApiResponse.isEmpty()
                || exoplayerRecyclerViewForYou == null) {
            return false;
        }
        final int index = findIndexByVideoId(homeApiResponse, videoId);
        if (index < 0) return false;
        selectedVideoId = videoId;
        videoPosition = index + 1;
        if (customLinearLayoutManager != null) {
            customLinearLayoutManager.scrollToPositionWithOffset(index, 0);
        } else {
            exoplayerRecyclerViewForYou.scrollToPosition(index);
        }
        exoplayerRecyclerViewForYou.post(() -> {
            if (!isAdded() || exoplayerRecyclerViewForYou == null) return;
            startPlaybackIfVisible();
        });
        return true;
    }

    /**
     * Playlist MultVideo only (TAG_PLAYLIST_ID set).
     * 1) getplaylistvideos → ordered ids (same as sheet)
     * 2) getallvideos → full Result objects
     * 3) keep only sheet ids, in sheet order — no load-more beyond playlist
     * Old myvideos / ForYou paths never enter here.
     */
    private void loadPlaylistFeedFromGetAllVideos(final int finalLastOffset) {
        if (finalLastOffset > 0) {
            isLoading = false;
            isLastPage = true;
            scrollLoadMore = false;
            isShowLoadMore = false;
            hideLoader();
            swipeRefresh(false);
            return;
        }
        // NewProfile: login id (tagId). OthersProfile: profile id (tagId). Fallback login id.
        final String playlistOwnerId = !TextUtils.isEmpty(tagId) ? tagId : GetSet.getUserId();
        if (TextUtils.isEmpty(playlistId) || TextUtils.isEmpty(playlistOwnerId)) {
            isLoading = false;
            hideLoader();
            swipeRefresh(false);
            return;
        }

        apiInterface.getPlaylistDetailVideos(
                        new GetPlaylistDetailRequest(playlistOwnerId, playlistId, 0, 100))
                .enqueue(new Callback<GetPlaylistDetailResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<GetPlaylistDetailResponse> call,
                                           @NotNull Response<GetPlaylistDetailResponse> response) {
                        GetPlaylistDetailResponse body = response.body();
                        if (!(response.isSuccessful()
                                && body != null
                                && Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())
                                && body.getResult() != null
                                && !body.getResult().isEmpty())) {
                            isLoading = false;
                            hideLoader();
                            swipeRefresh(false);
                            setNullLay(false);
                            if (nullLay != null) nullLay.setVisibility(View.VISIBLE);
                            return;
                        }

                        final ArrayList<String> orderedIds = new ArrayList<>();
                        for (PlaylistDetailVideo pv : body.getResult()) {
                            if (pv != null && !TextUtils.isEmpty(pv.getVideoId())) {
                                orderedIds.add(pv.getVideoId());
                            }
                        }
                        if (orderedIds.isEmpty()) {
                            isLoading = false;
                            hideLoader();
                            swipeRefresh(false);
                            if (nullLay != null) nullLay.setVisibility(View.VISIBLE);
                            return;
                        }
                        fetchGetAllVideosForPlaylist(orderedIds);
                    }

                    @Override
                    public void onFailure(@NotNull Call<GetPlaylistDetailResponse> call,
                                          @NotNull Throwable t) {
                        if (!call.isCanceled()) {
                            isLoading = false;
                            hideLoader();
                            swipeRefresh(false);
                        }
                    }
                });
    }

    /** getallvideos (same API as myvideos), then filter to playlist sheet order. */
    private void fetchGetAllVideosForPlaylist(final ArrayList<String> orderedIds) {
        if (getActivity() == null || !isAdded()) {
            isLoading = false;
            return;
        }

        HomeRequest homeRequest = new HomeRequest();
        homeRequest.setUserId(GetSet.getUserId() != null ? GetSet.getUserId() : "");
        homeRequest.setToken(GetSet.getAuthToken());
        // Playlist MultVideo only: always myvideos (not other_profile). Old non-playlist flow untouched.
        homeRequest.setType(Constants.TAG_MYVIDEOS);
        homeRequest.setVideoId(selectedVideoId);
        homeRequest.setTagId(tagId);
        // Large enough window so sheet ids are present in getallvideos result
        homeRequest.setLimit(String.valueOf(Math.max(200, orderedIds.size() + 50)));
        homeRequest.setOffset("1");

        if (apiCall != null) {
            apiCall.cancel();
        }
        apiCall = apiInterface.getAllVideos(homeRequest);
        Timber.d("playlist getAllVideos: %s", App.getGsonPrettyInstance().toJson(homeRequest));

        apiCall.enqueue(new Callback<HomeResponse>() {
            @Override
            public void onResponse(@NotNull Call<HomeResponse> call,
                                   @NotNull Response<HomeResponse> response) {
                if (getActivity() == null || !isAdded()) {
                    isLoading = false;
                    return;
                }
                ArrayList<HomeResponse.Result> filtered = new ArrayList<>();
                if (response.isSuccessful()
                        && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().getStatus())
                        && response.body().getResult() != null) {
                    java.util.HashMap<String, HomeResponse.Result> byId = new java.util.HashMap<>();
                    for (HomeResponse.Result item : response.body().getResult()) {
                        if (item != null && !TextUtils.isEmpty(item.getVideoId())) {
                            byId.put(item.getVideoId(), item);
                        }
                    }
                    for (String id : orderedIds) {
                        HomeResponse.Result match = byId.get(id);
                        if (match != null) filtered.add(match);
                    }
                }
                applyPlaylistGetAllVideosResults(filtered);
            }

            @Override
            public void onFailure(@NotNull Call<HomeResponse> call, @NotNull Throwable t) {
                if (!call.isCanceled()) {
                    isLoading = false;
                    hideLoader();
                    swipeRefresh(false);
                }
            }
        });
    }

    private void applyPlaylistGetAllVideosResults(ArrayList<HomeResponse.Result> mapped) {
        if (getActivity() == null || !isAdded()) {
            isLoading = false;
            return;
        }
        isLoading = false;
        if (mapped == null) mapped = new ArrayList<>();

        if (exoplayerRecyclerViewForYou != null) {
            exoplayerRecyclerViewForYou.setPlayControl(false);
            exoplayerRecyclerViewForYou.onPausePlayer();
            exoplayerRecyclerViewForYou.resetPlayingPosition();
        }

        homeApiResponse.clear();
        homeApiResponse.addAll(mapped);
        if (videoAdapter != null) videoAdapter.notifyDataSetChanged();

        isLastPage = true;
        scrollLoadMore = false;
        isShowLoadMore = false;
        apiLoadMore = false;
        lastOffset = mapped.size();

        hideLoader();
        swipeRefresh(false);
        setNullLay(false);
        if (homeApiResponse.isEmpty()) {
            if (nullLay != null) nullLay.setVisibility(View.VISIBLE);
            return;
        }

        final boolean openSelectedVideo = !TextUtils.isEmpty(selectedVideoId);
        if (exoplayerRecyclerViewForYou == null) return;
        if (openSelectedVideo) {
            exoplayerRecyclerViewForYou.setAlpha(0f);
        }
        exoplayerRecyclerViewForYou.post(() -> {
            if (!isAdded() || exoplayerRecyclerViewForYou == null) return;
            int targetIndex = findIndexByVideoId(homeApiResponse, selectedVideoId);
            if (targetIndex < 0) targetIndex = 0;
            if (targetIndex >= homeApiResponse.size()) targetIndex = 0;
            if (customLinearLayoutManager != null) {
                customLinearLayoutManager.scrollToPositionWithOffset(targetIndex, 0);
            } else {
                exoplayerRecyclerViewForYou.scrollToPosition(targetIndex);
            }
            if (snapHelper != null) {
                snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou);
            }
            handler.removeCallbacks(playVideoOnceRunnable);
            handler.postDelayed(() -> {
                if (!isAdded() || exoplayerRecyclerViewForYou == null) return;
                if (openSelectedVideo) {
                    exoplayerRecyclerViewForYou.setAlpha(1f);
                }
                exoplayerRecyclerViewForYou.setPlayControl(true);
                startPlaybackIfVisible();
            }, 500);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (apiType != null && (apiType.equals("myvideos") || apiType.equals("most_liked") || apiType.equals("hashtags") || apiType.equals("videos")
                || apiType.equals("musics") || apiType.equals("related") || apiType.equals("likedvideos") || apiType.equals("favourite")
                || apiType.equals(Constants.TAG_PLACES) || apiType.equals(Constants.TAG_PHOTO))) {

            Log.e("checkIss","-");

            if (exoplayerRecyclerViewForYou != null) {
                exoplayerRecyclerViewForYou.onPausePlayer();
            }
            if (apiCall != null) {
                apiCall.cancel();
            }
        }
    }

    private void hideLoader() {
        if (videoAdapter != null) {
            videoAdapter.hideLoader();
        }
        if (loadMoreProgress != null) {
            loadMoreProgress.setVisibility(View.GONE);
        }
    }

    private void setNullLay(boolean isServerError) {
        if (!isServerError) {
            if (GetSet.getUserId() != null && homeApiResponse.size() == 0) {
                nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
                nullText.setText(mContext.getString(R.string.no_broadcast_found));
                exoplayerRecyclerViewForYou.setVisibility(View.GONE);
                nullLay.setVisibility(View.VISIBLE);
                // Item-level back is gone with the empty list — show fragment back to leave.
                showMultipleVideoEmptyBack(true);
            } else {
                nullLay.setVisibility(View.GONE);
                exoplayerRecyclerViewForYou.setVisibility(View.VISIBLE);
                showMultipleVideoEmptyBack(false);
            }
        } else {
            /*if (!NetworkStatus.isConnected()) {
            Toast.makeText(mContext, "Poor NetWork Connection..", Toast.LENGTH_SHORT).show();
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
            nullLay.setVisibility(View.VISIBLE);
            exoplayerRecyclerViewForYou.setVisibility(View.GONE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
        }*/
            if (homeApiResponse.size() == 0) {
                exoplayerRecyclerViewForYou.setVisibility(View.GONE);
                nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
                nullText.setText(mContext.getString(R.string.unable_to_reach_server));
                nullLay.setVisibility(View.VISIBLE);
                showMultipleVideoEmptyBack(true);
            } else {
                exoplayerRecyclerViewForYou.setVisibility(View.VISIBLE);
                nullLay.setVisibility(View.GONE);
                showMultipleVideoEmptyBack(false);
            }
        }
    }

    /**
     * MultipleVideoActivity hides the fragment overlay back and uses per-item btnBack.
     * When all videos are deleted, the recycler (and item back) are gone — show overlay back
     * so the user can return. No-op outside MultipleVideoActivity (existing back logic untouched).
     */
    private void showMultipleVideoEmptyBack(boolean show) {
        if (btnBack == null) return;
        if (!(getActivity() instanceof MultipleVideoActivity)) return;
        if (show) {
            btnBack.setVisibility(View.VISIBLE);
            btnBack.bringToFront();
            Context ctx = mContext != null ? mContext : getContext();
            if (ctx != null && LocaleManager.isRtlLanguage(ctx)) {
                btnBack.setRotation(180);
            } else {
                btnBack.setRotation(0);
            }
            btnBack.setOnClickListener(view -> {
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            });
        } else {
            btnBack.setVisibility(View.GONE);
        }
    }

    private RequestManager initGlide() {
        RequestOptions options = new RequestOptions();
        return Glide.with(this)
                .setDefaultRequestOptions(options);
    }


    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.mContext = context;
    }

    private boolean isInPictureInPicture() {
        if (getActivity() instanceof MainActivity) {
            return ((MainActivity) getActivity()).isEnteringOrInPip();
        }
        if (getActivity() instanceof MultipleVideoActivity) {
            return ((MultipleVideoActivity) getActivity()).isEnteringOrInPip();
        }
        return false;
    }

    private boolean isHomeFeedActive() {
        if (!isAdded() || exoplayerRecyclerViewForYou == null) {
            return false;
        }
        // PiP: activity is paused but video must keep playing
        if (isInPictureInPicture()) {
            return true;
        }
        if (!isViewPagerVisible) {
            return false;
        }
        if (!isResumed()) {
            return false;
        }
        if (getActivity() instanceof MainActivity) {
            MainActivity main = (MainActivity) getActivity();
            if (main.viewPager != null && main.viewPager.getCurrentItem() != 0) {
                return false;
            }
            if (main.getHomeFragment() != null
                    && main.getHomeFragment().homeFragViewPager != null
                    && main.getHomeFragment().homeFragViewPager.getCurrentItem() != 0) {
                return false;
            }
        }
        return true;
    }

    private void startPlaybackIfVisible() {
        if (!isHomeFeedActive()) {
            if (exoplayerRecyclerViewForYou != null) {
                exoplayerRecyclerViewForYou.setPlayControl(false);
            }
            return;
        }
        boolean allow = videoAdapter == null || videoAdapter.commentListDialog == null
                || !videoAdapter.commentListDialog.isShowing();
        exoplayerRecyclerViewForYou.setPlayControl(allow);
        if (allow) {
            if (!isscrollcheck) {
                exoplayerRecyclerViewForYou.playVideo(false);
            } else {
                exoplayerRecyclerViewForYou.playVideo(true);
            }
        }
    }

    private void swipeRefresh(final boolean refresh) {
        if (refresh) hasInterest = true;
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            // Always reload from start. Using videoPosition here made refresh
            // hit the early-return (isLoading/isLastPage) and leave the spinner stuck
            // in MultipleVideoActivity (myvideos/profile feed).
            isLoading = false;
            isLastPage = false;
            lastOffset = 0;
            getForYouDataFromApi(0);
        } else {
            // Notify MainActivity to restore home icon after items load
            EventBus.getDefault().post(new HomeBottomNavRefreshDoneEvent());
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.MUSIC_REQUEST_CODE) {
            exoplayerRecyclerViewForYou.setPlayControl(true);
        } else if (requestCode == Constants.HASHTAG_REQUEST_CODE) {
            exoplayerRecyclerViewForYou.setPlayControl(true);
        } else if (requestCode == Constants.COMMENT_MUSIC_REQUEST_CODE) {
            exoplayerRecyclerViewForYou.setPlayControl(false);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    /*@Override
    public void onResume() {
        super.onResume();
        isViewPagerVisible = true;
      //  exoplayerRecyclerViewForYou.playVideo(true);
//        exoplayerRecyclerViewForYou.setPlayControl(videoAdapter.commentListDialog == null || !videoAdapter.commentListDialog.isShowing());
        handler.post(videoRunnable);
        if (!NetworkReceiver.isConnected()) {
            if (swipeRefreshLayout.isRefreshing())
                swipeRefresh(false);
        }
    }*/

    @Override
    public void onResume() {
        super.onResume();
        Timber.d("ForYouVideoFragment onResume called");
        isViewPagerVisible = true;
        final boolean isProfileVideos = getActivity() instanceof MultipleVideoActivity;

        // Resume video playback
        if (exoplayerRecyclerViewForYou != null) {
            // Small delay to ensure views are ready
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!isHomeFeedActive()) {
                        return;
                    }
                    Timber.d("onResume: homeApiResponse size: " + homeApiResponse.size());
                    if (homeApiResponse.isEmpty() && GetSet.getUserId() != null) {
                        Timber.d("onResume: homeApiResponse is empty, refreshing data.");
                        swipeRefresh(true);
                    } else {
                        boolean allow = videoAdapter == null || videoAdapter.commentListDialog == null
                                || !videoAdapter.commentListDialog.isShowing();
                        exoplayerRecyclerViewForYou.setPlayControl(allow);
                        exoplayerRecyclerViewForYou.resumePlayer();
                        if (isProfileVideos) {
                            return;
                        }
                        if (allow) {
                            exoplayerRecyclerViewForYou.playVideo(isscrollcheck);
                        }
                        if (videoPosition != -1) {
                            exoplayerRecyclerViewForYou.smoothScrollToPosition(videoPosition);
                        }
                    }
                }
            }, 200);
        } else {
            Timber.d("onResume: exoplayerRecyclerViewForYou is null outside delayed runnable.");
        }

        // Resume the video runnable
        if (!isProfileVideos) {
            handler.post(videoRunnable);
        }

        // Handle network connectivity
        if (!NetworkReceiver.isConnected()) {
            if (swipeRefreshLayout.isRefreshing())
                swipeRefresh(false);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Timber.d("onPause called");
        if (isInPictureInPicture()) {
            // Stay "visible" for feed logic and keep ExoPlayer playing in PiP
            isViewPagerVisible = true;
            if (exoplayerRecyclerViewForYou != null) {
                exoplayerRecyclerViewForYou.setPlayControl(true);
            }
            return;
        }
        isViewPagerVisible = false;
        handler.removeCallbacksAndMessages(null);
        if (exoplayerRecyclerViewForYou != null) {
            exoplayerRecyclerViewForYou.setPlayControl(false);
        }
        updateWatchVideo();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onHomePipMode(HomePipModeEvent event) {
        if (!isAdded() || exoplayerRecyclerViewForYou == null) return;
        HomeVideoAdapter.setPipChromeHidden(event.isInPip());
        if (event.isInPip()) {
            isViewPagerVisible = true;
            exoplayerRecyclerViewForYou.setPlayControl(true);
            exoplayerRecyclerViewForYou.resumePlayer();
            setPipOverlayVisibility(View.GONE);
        } else {
            // Leaving PiP: restore chrome only.
            // Expand (fullscreen) → MainActivity resumes feed; X close → MainActivity stops + finishAndRemoveTask.
            // Do not clear media here (would black-screen expand / race with resume).
            setPipOverlayVisibility(View.VISIBLE);
            exoplayerRecyclerViewForYou.requestLayout();
            exoplayerRecyclerViewForYou.invalidate();
            if (getView() != null) {
                getView().requestLayout();
            }
        }
    }

    /** Hide side/bottom UI chrome (+ item back) inside current / visible cells while in PiP. */
    private void setPipOverlayVisibility(int visibility) {
        try {
            // Fragment-level back (used outside MultipleVideoActivity)
            if (btnBack != null && visibility == View.GONE) {
                btnBack.setVisibility(View.GONE);
            }

            if (exoplayerRecyclerViewForYou == null) return;

            int pos = exoplayerRecyclerViewForYou.getPlayPosition();
            if (pos < 0
                    && exoplayerRecyclerViewForYou.getLayoutManager()
                    instanceof androidx.recyclerview.widget.LinearLayoutManager) {
                pos = ((androidx.recyclerview.widget.LinearLayoutManager)
                        exoplayerRecyclerViewForYou.getLayoutManager())
                        .findFirstCompletelyVisibleItemPosition();
            }

            // Apply to current item + all attached holders (covers photos & nearby cells)
            for (int i = 0; i < exoplayerRecyclerViewForYou.getChildCount(); i++) {
                View child = exoplayerRecyclerViewForYou.getChildAt(i);
                if (child == null) continue;
                applyPipOverlayToItem(child, visibility);
            }
            if (pos >= 0) {
                androidx.recyclerview.widget.RecyclerView.ViewHolder vh =
                        exoplayerRecyclerViewForYou.findViewHolderForAdapterPosition(pos);
                if (vh != null) {
                    applyPipOverlayToItem(vh.itemView, visibility);
                }
            }

            // Restore fragment back only when leaving PiP and it should show
            if (btnBack != null && visibility == View.VISIBLE) {
                boolean inMultipleVideo = getActivity() instanceof MultipleVideoActivity;
                boolean emptyShowing = nullLay != null && nullLay.getVisibility() == View.VISIBLE;
                // Keep overlay back when MultipleVideo list is empty (item back is gone)
                boolean showBack = (inMultipleVideo && emptyShowing)
                        || (!inMultipleVideo && from != null
                        && (from.equals(Constants.TAG_VIDEO)
                        || from.equals(Constants.TAG_NOTIFICATION_PAGE)
                        || from.equals(Constants.TAG_OTHER_PROFILE)));
                btnBack.setVisibility(showBack ? View.VISIBLE : View.GONE);
            }
        } catch (Exception ignored) {
        }
    }

    private void applyPipOverlayToItem(View itemView, int visibility) {
        if (itemView == null) return;
        boolean show = visibility == View.VISIBLE && !HomeVideoAdapter.isPipChromeHidden();
        ImageView itemBack = itemView.findViewById(R.id.btnBack);
        if (itemBack != null) {
            if (!show) {
                itemBack.setVisibility(View.GONE);
            } else {
                // Item back is only for MultipleVideoActivity (videos + photos)
                itemBack.setVisibility(
                        getActivity() instanceof MultipleVideoActivity ? View.VISIBLE : View.GONE);
            }
        }
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.leftSideView), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.leftSideVieww), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.bottomLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.videoTextLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.moreLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.photoDotsLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.profileFollowIcon), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.teststreaming), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.heartLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.commentLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.giftLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.repostLay), show);
        HomeVideoAdapter.setSocialOverlayVisibility(itemView.findViewById(R.id.userLay), show);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    private void updateWatchVideo() {
        String watchStr = watchPref.getString(Constants.TAG_ID, "");
        ArrayList<String> videoWatchlist = new ArrayList<>();

        if (!watchStr.equals("")) {
            JsonParser jsonParser = new JsonParser();
            jsonParser.parse(watchStr);
            Gson gson = new Gson();
            // below line is to get the type of our array list.
            Type type = new TypeToken<ArrayList<String>>() {
            }.getType();
            videoWatchlist = gson.fromJson(watchStr, type);
        }
        if (NetworkReceiver.isConnected() && !watchStr.equals("") && videoWatchlist.size() > 0) {
            JSONArray jsonArray = null;
            try {
                jsonArray = new JSONArray(videoWatchlist);
            } catch (Exception e) {
            }

            HashMap<String, String> requestMap = new HashMap<>();
            if (Constants.Login_method.equals("skip")) {
                requestMap.put(Constants.TAG_USER_ID, "");
                requestMap.put(Constants.TAG_VIDEO_LIST, "");
            } else{
                requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
                requestMap.put(Constants.TAG_VIDEO_LIST, String.valueOf(jsonArray));
            }
            Call<com.app.model.UpdateWatchVideoResponse> call = apiInterface.updateWatchVideo(requestMap);
            call.enqueue(new Callback<com.app.model.UpdateWatchVideoResponse>() {
                @Override
                public void onResponse(Call<com.app.model.UpdateWatchVideoResponse> call,
                                       Response<com.app.model.UpdateWatchVideoResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String status = response.body().getStatus();
                        if (Constants.TAG_TRUE.equals(status)) {
                            SharedPreferences.Editor editor = watchPref.edit();
                            editor.putString(Constants.TAG_ID, "");
                            editor.commit();
                        } else if (Constants.TAG_ACCOUNT_BLOCKED.equals(status)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(mContext, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                    }
                }

                @Override
                public void onFailure(Call<com.app.model.UpdateWatchVideoResponse> call, Throwable t) {
                    call.cancel();
                    Log.e("onFailurewatch", "-" + t.toString());
                    t.printStackTrace();
                }
            });
        }
    }

    /*@Override
    public void onProgress(String url, File file, int progress) {

        Timber.d("onProgress: progress %s ", progress);
        Timber.d("onProgress: url %s ", url);
    }

    @Override
    public void onError(Throwable e) {

    }*/

    private boolean appInstalledOrNot(String uri) {

        PackageManager pm = getContext().getPackageManager();
        boolean app_installed;
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            app_installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            app_installed = false;
        }
        return app_installed;
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            storagePermissionResult.launch(PermissionsUtils.READ_STORAGE_PERMISSION);
        } else {
            storagePermissionResult.launch(PermissionsUtils.READ_WRITE_PERMISSIONS);
        }
    }

    private void requestStoragePermissions13() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gallerypermissionResult.launch(PermissionsUtils.DOWNLOAD_PERMISSION13);
        }
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {

        Log.d(TAG, "onItemClicked1111111: "+type);
        switch (type) {
            case "COMMENT_OPEN": {
                if (exoplayerRecyclerViewForYou != null) {
                    exoplayerRecyclerViewForYou.setCommentDialogOpen(true);
                } Log.d("VIDEO_DBG", "COMMENT_OPEN received -> isCommentDialogOpen=true");
                // Immediately prevent resume attempts
                // Optionally shrink player:
                // setVideoShrunkByPercentage(true, 0.45f, false);
                break;
            }
            case "COMMENT_CLOSE":  {
                if (exoplayerRecyclerViewForYou != null) {
                    exoplayerRecyclerViewForYou.setCommentDialogOpen(false);
                } Log.d("VIDEO_DBG", "COMMENT_CLOSE received -> isCommentDialogOpen=false");
                // Restore video if needed
                break;
            }

            case Constants.TAG_COMMENT: {
                //Oct3 I commented below line for QA told dont pause the video as per client comment
                // exoplayerRecyclerViewForYou.setPlayControl(false);
                break;
            }
            case Constants.TAG_PLAYBACK: {
                boolean playBack = (boolean) o;
                exoplayerRecyclerViewForYou.setPlayControl(playBack);
                break;
            }
            case Constants.TAG_SINGLE_TAP:
                exoplayerRecyclerViewForYou.togglePlay();
                break;
            case Constants.TAG_GIFT:
            case Constants.TAG_LIKE:
            case Constants.TAG_DOWNLOAD:
            case Constants.TAG_HASHTAGS:
            case Constants.TAG_AUDIO:
            case Constants.TAG_SHARE:
            case Constants.TAG_FOLLOW:
            case Constants.TAG_REPORT:
                break;
            case Constants.TAG_PERMISSION: {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestStoragePermissions13();
                } else {
                    requestStoragePermissions();
                }
                break;
            }
            case Constants.TAG_PROFILE: {
                if (profileImageClickListener != null) {
                    HomeResponse.Result result = (HomeResponse.Result) o;
                    if (result != null && !TextUtils.isEmpty(result.getPublisherId())) {
                        profileImageClickListener.onUserClicked(true, null);
                    }
                }
                break;
            }
            case Constants.TAG_FOLLOWFROM_OTHERS: {
                HomeResponse.Result result = ((HomeResponse.Result) o);
                if (GetSet.getUserId() != null) {
                    String userType = (result.getPublisherId()).equals(GetSet.getUserId()) ? "" : result.getPublisherId();
                    profileImageClickListener.onUserClicked(false, new FollowingProfileUpdate(result.getPublisherId(), result.getPublisherImage(), userType));
                }
                break;
            }
            case Constants.TAG_DELETE: {
                String videoId = (String) o;
                EventBus.getDefault().post(new VideoDeleteEvent(true, videoId));
                exoplayerRecyclerViewForYou.onPausePlayer();
                homeApiResponse.remove(position);
                videoAdapter.notifyItemRemoved(position);
                videoAdapter.notifyItemRangeChanged(position, homeApiResponse.size());
                isDeleted = true;
                setNullLay(false);
                handler.removeCallbacks(videoRunnable);
                if (getActivity() != null) {
                    if (getActivity() instanceof MainActivity) {
                        MainActivity activity = (MainActivity) getActivity();
                        if (activity.viewPager != null && activity.viewPager.getCurrentItem() == 0) {
                            handler.postDelayed(videoRunnable, 1000);
                        }
                    } else {
                        handler.postDelayed(videoRunnable, 1000);
                    }
                }
            }
            break;
            case Constants.TAG_EDIT: {
                Intent intent = (Intent) o;
                editResultLauncher.launch(intent);
            }
            break;
        }
    }

    @Override
    public void onItemPlaybackSpeed(Object o, int position, String videoId, float speed, String type) {
        Log.d(TAG, "onItemPlaybackSpeed22222: "+type);
        switch (type){
            case "playbackspeed":{
                Log.d(TAG, "onItemPlaybackSpeed111111111111: ");

                exoplayerRecyclerViewForYou.setPlayBackSpeed(true,speed);
            }
            break;
        }
    }

    @Override
    public void onItemPlaybackSpeed(Object o, int position, String videoId, String type, String url) {

        Log.d(TAG, "onItemPlaybackSpeed22222: "+type);
        switch (type){
            case "caption":{
                Log.d(TAG, "onItemPlaybackSpeed111111111111: ");

//                exoplayerRecyclerViewForYou.setPlayBackSpeed(true,speed);
                exoplayerRecyclerViewForYou.getCaption(url,"");
            }
            break;
        }
    }

    @Override
    public void onItemReposted(Object o, int position, String videoId, String action, String desc) {

    }


    @Override
    public void onProfileUpdate(FollowingProfileUpdate profileUpdate) {
        if (profileImageClickListener != null) {
            profileImageClickListener.onUserClicked(false, profileUpdate);
        }
    }



}