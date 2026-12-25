package com.app.alhawanajd;

import android.app.PictureInPictureParams;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.Rational;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentContainerView;

import com.app.alhawanajd.R;
import com.app.alhawanajd.home.HomeForYou;
import com.app.alhawanajd.home.eventbus.VideoZoomEvent;
import com.app.alhawanajd.profile.NamePlaylistActivity;
import com.app.alhawanajd.profile.PlaylistVideosBottomSheet;
import com.app.helper.NetworkReceiver;
import com.app.helper.callback.ScreenOffsetListener;
import com.app.model.event.HomePipModeEvent;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.Objects;

import timber.log.Timber;

public class MultipleVideoActivity extends BaseFragmentActivity {

    private static final String TAG = MultipleVideoActivity.class.getSimpleName();
    /** Playlist sheet item tap → recreate player without auto-reopening the full sheet. */
    public static final String EXTRA_SKIP_PLAYLIST_SHEET_AUTO = "skip_playlist_sheet_auto";
    FragmentContainerView fragmentContainer;
    private LinearLayout layPlaylistPeek;
    private TextView txtPlaylistPeekCount;
    private TextView txtPlaylistPeekName;
    private String type, videoId, tagId, comment_open = null, from = null;
    private int position = -1;
    private HomeForYou homeForYou;
    private SlidrInterface slidrInterface;
    private boolean playlistSheetShowing;
    /** True while entering Android Picture-in-Picture (race with onPause). */
    private boolean enteringPip = false;
    /** Playlist peek was visible before entering PiP — restore on exit. */
    private boolean playlistPeekWasVisible = false;
    /** System nav-bar inset so playlist peek sits above the default action bar. */
    private int playlistPeekNavInset = 0;
    private int playlistPeekBasePaddingBottom = -1;

    private final ScreenOffsetListener mScreenOffsetListener = visible -> {
        if (visible.equals("visible")) {
            slidrInterface.unlock();
        } else {
            slidrInterface.lock();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      //  applyTransparentStatusBar();

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);

        setContentView(R.layout.multiple_video_activity);
        type = getIntent().getStringExtra(Constants.TAG_TYPE);
        Log.e(TAG, "type: "+type);
        videoId = getIntent().getStringExtra(Constants.TAG_VIDEO_ID);

        Log.e(TAG, "onCreate: "+videoId);

        if (getIntent().hasExtra(Constants.TAG_TAGID)) {
            tagId = getIntent().getStringExtra(Constants.TAG_TAGID);
        }
        if (getIntent().hasExtra(Constants.TAG_FROM)) {
            from = getIntent().getStringExtra(Constants.TAG_FROM);
        }
        if (getIntent().hasExtra(Constants.TAG_POSITION)) {
            position = getIntent().getIntExtra(Constants.TAG_POSITION, -1);
        }
        if (getIntent().hasExtra(Constants.TAG_COMMENT_OPEN)) {
            comment_open = getIntent().getStringExtra(Constants.TAG_COMMENT_OPEN);
        }

        fragmentContainer = findViewById(R.id.fragmentContainer);

        SlidrConfig config = new SlidrConfig.Builder()
                .primaryColor(getResources().getColor(R.color.colorBlack))
                .secondaryColor(getResources().getColor(R.color.colorBlack))
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
//        slidrInterface = Slidr.attach(this, config);  // slide to close functionality ;

        Bundle bundle = new Bundle();
        bundle.putString(Constants.TAG_TYPE, type);
        bundle.putString(Constants.TAG_FROM, from != null ? from : Constants.TAG_VIDEO);
        if (comment_open != null) {
            bundle.putString(Constants.TAG_COMMENT_OPEN, Constants.TAG_COMMENT_OPEN);
        }
        bundle.putString(Constants.TAG_VIDEO_ID, videoId);
        bundle.putString(Constants.TAG_TAGID, tagId);
        bundle.putInt(Constants.TAG_POSITION, position);
        // Notification / system-notification: one video only (no prev/next swipe)
        if (getIntent().getBooleanExtra(Constants.EXTRA_FROM_NOTIFICATION_VIDEO, false)
                || Constants.TAG_NOTIFICATION_PAGE.equals(from)) {
            bundle.putBoolean(Constants.EXTRA_FROM_NOTIFICATION_VIDEO, true);
        }
        // Playlist-only scroll flag (chips / PlaylistsList) — ignored by old myvideos path
        String playlistIdExtra = getIntent().getStringExtra(Constants.TAG_PLAYLIST_ID);
        if (!TextUtils.isEmpty(playlistIdExtra)) {
            bundle.putString(Constants.TAG_PLAYLIST_ID, playlistIdExtra);
        }
        // Places-only (SearchPlaces / PlaceDetail): getallvideos type=places + places name
        String placeNameExtra = getIntent().getStringExtra(Constants.TAG_PLACES);
        if (!TextUtils.isEmpty(placeNameExtra)) {
            bundle.putString(Constants.TAG_PLACES, placeNameExtra);
        }
        homeForYou = HomeForYou.newInstance(mScreenOffsetListener, "multiple");
        homeForYou.setArguments(bundle);


        Log.d("BUNDLE_DATA",
                "type=" + type +
                        ", from=" + (from != null ? from : Constants.TAG_VIDEO) +
                        ", comment_open=" + comment_open +
                        ", videoId=" + videoId +
                        ", tagId=" + tagId +
                        ", position=" + position
        );


        // replace (not add+backstack) so reopening from SearchVideos never keeps a stale index-0 fragment
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(false)
                .replace(R.id.fragmentContainer, homeForYou)
                .commitAllowingStateLoss();

        setupPlaylistPeekBar();
    }

    /** Currently playing video id for playlist sheet selection highlight. */
    @Nullable
    public String getCurrentPlayingVideoId() {
        if (homeForYou != null && homeForYou.getForYouVideoFragment() != null) {
            String id = homeForYou.getForYouVideoFragment().getCurrentPlayingVideoId();
            if (!TextUtils.isEmpty(id)) return id;
        }
        return getIntent() != null ? getIntent().getStringExtra(Constants.TAG_VIDEO_ID) : null;
    }

    /**
     * Playlist sheet item tap — switch video in the existing player (no page recreate).
     * Playlist-only; other MultVideo entry points untouched.
     */
    public void playPlaylistVideo(@Nullable String videoId, @Nullable String thumbnail, int position1Based) {
        if (TextUtils.isEmpty(videoId)) return;
        if (getIntent() != null) {
            getIntent().putExtra(Constants.TAG_VIDEO_ID, videoId);
            if (thumbnail != null) {
                getIntent().putExtra(Constants.TAG_VIDEO_THUMBANIL, thumbnail);
            }
            getIntent().putExtra(Constants.TAG_POSITION, position1Based);
        }
        this.videoId = videoId;
        this.position = position1Based;
        if (homeForYou != null && homeForYou.getForYouVideoFragment() != null) {
            homeForYou.getForYouVideoFragment().scrollToVideoById(videoId);
        }
    }

    /** Playlist path: open full sheet first; after close show collapsed peek bar (tap reopens sheet). */
    private void setupPlaylistPeekBar() {
        layPlaylistPeek = findViewById(R.id.layPlaylistPeek);
        txtPlaylistPeekCount = findViewById(R.id.txtPlaylistPeekCount);
        txtPlaylistPeekName = findViewById(R.id.txtPlaylistPeekName);
        if (layPlaylistPeek == null) return;

        String playlistId = getIntent().getStringExtra(Constants.TAG_PLAYLIST_ID);
        if (TextUtils.isEmpty(playlistId)) {
            layPlaylistPeek.setVisibility(View.GONE);
            return;
        }

        String name = getIntent().getStringExtra(Constants.TAG_PLAYLIST_NAME);
        int count = getIntent().getIntExtra(Constants.TAG_PLAYLIST_COUNT, 0);
        if (txtPlaylistPeekName != null) {
            txtPlaylistPeekName.setText(!TextUtils.isEmpty(name) ? name : "");
        }
        updatePlaylistPeekCount(count);

        View.OnClickListener openSheet = v -> openPlaylistSheet();
        layPlaylistPeek.setOnClickListener(openSheet);
        View up = findViewById(R.id.ivPlaylistPeekUp);
        if (up != null) up.setOnClickListener(openSheet);

        // Keep peek above the phone system navigation / gesture bar on all devices
        applyPlaylistPeekNavInsets();

        // Keep peek hidden until sheet is dismissed; open full sheet on first entry
        layPlaylistPeek.setVisibility(View.GONE);
        boolean skipAutoSheet = getIntent().getBooleanExtra(EXTRA_SKIP_PLAYLIST_SHEET_AUTO, false);
        if (skipAutoSheet) {
            getIntent().removeExtra(EXTRA_SKIP_PLAYLIST_SHEET_AUTO);
            // Switching video from sheet — show peek only so playback stays visible
            showPlaylistPeekBar();
        } else {
            fragmentContainer.post(this::openPlaylistSheet);
        }
    }

    /**
     * Pad playlist peek with system navigation-bar inset so it never sits
     * behind the default Android action/gesture bar (device-specific).
     */
    private void applyPlaylistPeekNavInsets() {
        if (layPlaylistPeek == null) return;
        if (playlistPeekBasePaddingBottom < 0) {
            playlistPeekBasePaddingBottom = layPlaylistPeek.getPaddingBottom();
        }
        ViewCompat.setOnApplyWindowInsetsListener(layPlaylistPeek, (v, insets) -> {
            Insets nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            playlistPeekNavInset = Math.max(nav.bottom, 0);
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    playlistPeekBasePaddingBottom + playlistPeekNavInset
            );
            if (v.getVisibility() == View.VISIBLE) {
                v.post(() -> applyPlaylistPeekInset(true));
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(layPlaylistPeek);
    }

    private void openPlaylistSheet() {
        if (playlistSheetShowing) return;
        playlistSheetShowing = true;
        if (layPlaylistPeek != null) layPlaylistPeek.setVisibility(View.GONE);
        applyPlaylistPeekInset(false); // full video UI while sheet is open
        PlaylistVideosBottomSheet.showIfPlaylist(this, this::onPlaylistSheetClosed, this::updatePlaylistPeekInfo);
    }

    private void onPlaylistSheetClosed() {
        playlistSheetShowing = false;
        showPlaylistPeekBar();
    }

    private void showPlaylistPeekBar() {
        if (layPlaylistPeek == null) return;
        String playlistId = getIntent().getStringExtra(Constants.TAG_PLAYLIST_ID);
        if (TextUtils.isEmpty(playlistId) || playlistSheetShowing) {
            layPlaylistPeek.setVisibility(View.GONE);
            applyPlaylistPeekInset(false);
            return;
        }
        layPlaylistPeek.setVisibility(View.VISIBLE);
        // Lift description / side actions above the peek bar (no overlay)
        layPlaylistPeek.post(() -> applyPlaylistPeekInset(true));
    }

    /** Bottom-pad video content so username/description sit above playlist peek bar (+ nav inset). */
    private void applyPlaylistPeekInset(boolean show) {
        if (fragmentContainer == null) return;
        if (!show) {
            fragmentContainer.setPadding(
                    fragmentContainer.getPaddingLeft(),
                    fragmentContainer.getPaddingTop(),
                    fragmentContainer.getPaddingRight(),
                    0);
            return;
        }
        int h = layPlaylistPeek != null ? layPlaylistPeek.getHeight() : 0;
        if (h <= 0) {
            h = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 56, getResources().getDisplayMetrics());
            h += playlistPeekNavInset;
        }
        fragmentContainer.setPadding(
                fragmentContainer.getPaddingLeft(),
                fragmentContainer.getPaddingTop(),
                fragmentContainer.getPaddingRight(),
                h);
    }

    /** Called from sheet when detail API returns name/count. */
    public void updatePlaylistPeekInfo(String name, int count) {
        if (!TextUtils.isEmpty(name) && txtPlaylistPeekName != null) {
            txtPlaylistPeekName.setText(name);
            getIntent().putExtra(Constants.TAG_PLAYLIST_NAME, name);
        }
        if (count >= 0) {
            getIntent().putExtra(Constants.TAG_PLAYLIST_COUNT, count);
            updatePlaylistPeekCount(count);
        }
    }

    private void updatePlaylistPeekCount(int count) {
        if (txtPlaylistPeekCount == null) return;
        txtPlaylistPeekCount.setText(getString(R.string.music_posts_count, String.valueOf(Math.max(count, 0))));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Edit / rename playlist back → refresh open sheet (order + name)
        if (requestCode == PlaylistVideosBottomSheet.REQ_EDIT_PLAYLIST
                && resultCode == RESULT_OK) {
            if (data != null) {
                String newName = data.getStringExtra(NamePlaylistActivity.EXTRA_PLAYLIST_NAME);
                if (!TextUtils.isEmpty(newName)) {
                    getIntent().putExtra(Constants.TAG_PLAYLIST_NAME, newName);
                    updatePlaylistPeekInfo(newName, getIntent().getIntExtra(Constants.TAG_PLAYLIST_COUNT, 0));
                }
            }
            PlaylistVideosBottomSheet.refreshActiveSheet();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        updatePipParams(true);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Keep For You-style feed playing while entering / already in PiP
        if (isEnteringOrInPip()) {
            return;
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        tryEnterPictureInPicture();
    }

    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode);
        handlePipModeChanged(isInPictureInPictureMode);
    }

    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode,
                                              @NonNull Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
        handlePipModeChanged(isInPictureInPictureMode);
    }

    private void handlePipModeChanged(boolean isInPictureInPictureMode) {
        enteringPip = false;
        // Set before EventBus so photo slideshow cannot re-show like/comment/profile chrome
        com.app.alhawanajd.home.HomeVideoAdapter.setPipChromeHidden(isInPictureInPictureMode);
        applyPipChrome(isInPictureInPictureMode);
        EventBus.getDefault().post(new HomePipModeEvent(isInPictureInPictureMode));
        if (isInPictureInPictureMode) {
            keepVideoPlayingForPip();
        } else {
            View parent = findViewById(R.id.parentLay);
            if (parent != null) {
                parent.requestLayout();
                parent.invalidate();
            }
            new Handler(Looper.getMainLooper()).post(this::keepVideoPlayingForPip);
        }
    }

    private void updatePipParams(boolean enableAutoEnter) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return;
        try {
            PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(9, 16));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setAutoEnterEnabled(enableAutoEnter && shouldEnterPip());
                builder.setSeamlessResizeEnabled(true);
            }
            setPictureInPictureParams(builder.build());
        } catch (Exception e) {
            Timber.e(e, "updatePipParams failed");
        }
    }

    private void tryEnterPictureInPicture() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return;
        if (isInPipMode()) return;
        if (!shouldEnterPip()) return;

        enteringPip = true;
        com.app.alhawanajd.home.HomeVideoAdapter.setPipChromeHidden(true);
        keepVideoPlayingForPip();
        try {
            PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(9, 16));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setAutoEnterEnabled(true);
                builder.setSeamlessResizeEnabled(true);
            }
            boolean entered = enterPictureInPictureMode(builder.build());
            if (!entered) {
                enteringPip = false;
                com.app.alhawanajd.home.HomeVideoAdapter.setPipChromeHidden(false);
            }
        } catch (Exception e) {
            enteringPip = false;
            com.app.alhawanajd.home.HomeVideoAdapter.setPipChromeHidden(false);
            Timber.e(e, "enterPictureInPictureMode failed");
        }
    }

    private boolean shouldEnterPip() {
        return homeForYou != null
                && homeForYou.getForYouVideoFragment() != null
                && homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou != null;
    }

    private void keepVideoPlayingForPip() {
        try {
            if (homeForYou != null
                    && homeForYou.getForYouVideoFragment() != null
                    && homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou != null) {
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(true);
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.resumePlayer();
            }
        } catch (Exception e) {
            Timber.e(e, "keepVideoPlayingForPip");
        }
    }

    private void applyPipChrome(boolean inPip) {
        if (layPlaylistPeek == null) return;
        if (inPip) {
            playlistPeekWasVisible = layPlaylistPeek.getVisibility() == View.VISIBLE;
            layPlaylistPeek.setVisibility(View.GONE);
        } else if (playlistPeekWasVisible) {
            showPlaylistPeekBar();
            playlistPeekWasVisible = false;
        }
    }

    public boolean isInPipMode() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode();
    }

    public boolean isEnteringOrInPip() {
        return enteringPip || isInPipMode();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(VideoZoomEvent event) {
        Timber.d("onMessageEvent zoomscale: %s", (event.currentZoomScale));
       // applyTransparentStatusBar();

        /*if (event.getCurrentZoomScale() >1){

        }*/

    }

    private void applyTransparentStatusBar() {

            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
            getWindow().setStatusBarColor(Color.TRANSPARENT);

    }

    @Override
    public void onBackPressed() {
        if (homeForYou != null && homeForYou.viewPager != null && homeForYou.viewPager.getCurrentItem() != 0) {
            Log.d("MultipleVideoActivity", "onBackPressed: Setting ViewPager current item to 0.");
            homeForYou.viewPager.setCurrentItem(0);
            return;
        }
        // After PiP, this activity can become task root → finishing closes the app
        // and leaves a blank duplicate in Recents. Return to Main (previous page) instead.
        if (isTaskRoot()) {
            Log.d(TAG, "onBackPressed: task root after PiP — open MainActivity");
            Intent main = new Intent(this, MainActivity.class);
            main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(main);
            finish();
            return;
        }
        Log.d("MultipleVideoActivity", "onBackPressed: finish to previous page");
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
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

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
    }

}
