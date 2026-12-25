package com.app.external.video_trimmer.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.akexorcist.localizationactivity.ui.LocalizationActivity;
//import com.arthenica.mobileffmpeg.Config;
//import com.arthenica.mobileffmpeg.ExecuteCallback;
//import com.arthenica.mobileffmpeg.FFmpeg;

import com.app.alhawanajd.CameraActivity;
import com.app.alhawanajd.MainActivity;
import com.app.alhawanajd.Video.PostVideoActivity;
import com.arthenica.ffmpegkit.FFmpegKit;
import com.arthenica.ffmpegkit.FFmpegKitConfig;
import com.arthenica.ffmpegkit.Session;
import com.arthenica.ffmpegkit.ReturnCode;
import com.arthenica.ffmpegkit.FFmpegSession;
import com.arthenica.ffmpegkit.FFmpegSessionCompleteCallback;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.crystal.crystalrangeseekbar.widgets.CrystalRangeSeekbar;
import com.crystal.crystalrangeseekbar.widgets.CrystalSeekbar;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.gson.Gson;
import com.app.alhawanajd.BuildConfig;
import com.app.alhawanajd.R;
import com.app.external.video_trimmer.utils.CompressOption;
import com.app.external.video_trimmer.utils.CustomProgressView;
import com.app.external.video_trimmer.utils.FileUtils;
import com.app.external.video_trimmer.utils.LogMessage;
import com.app.external.video_trimmer.utils.TrimVideo;
import com.app.external.video_trimmer.utils.TrimVideoOptions;
import com.app.external.video_trimmer.utils.TrimmerUtils;
import com.app.alhawanajd.App;
import com.app.alhawanajd.Utility;
import com.app.alhawanajd.Video.CommercialSoundsActivity;
import com.app.alhawanajd.Video.UploadSoundActivity;
import com.app.helper.LocaleManager;
import com.app.helper.PermissionsUtils;
import com.app.helper.StorageUtils;
import com.app.helper.workers.AudioVideoMergeWorker;
import com.app.helper.workers.FileDownloadWorker;
import com.app.utils.AdminData;
import com.app.utils.Constants;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.dmoral.toasty.Toasty;
import timber.log.Timber;

/**
 * Downloaded from https://github.com/a914-gowtham/android-video-trimmer
 */

public class ActVideoTrimmer extends LocalizationActivity {

    private static final String TAG = ActVideoTrimmer.class.getSimpleName();
    private static final int PER_REQ_CODE = 115;
    private Context mContext;
    private StyledPlayerView playerView;
    private ExoPlayer exoPlayer;

    private ImageView ivMusic;
    private TextView txtSound;
    private ImageView imagePlayPause;
    private ImageView[] imageViews;
    private ImageView btnBack;

    private long totalDuration;

    private Dialog dialog;

    private Uri originalUri, uri;
    private String language;
    private File originalFile, trimFile, audioFile = null;
    private boolean isFromCamera = false;
    /** Preview-only player for selected sound on trim page (does not affect merge/Next). */
    private MediaPlayer previewSoundPlayer;

    private TextView txtStartDuration, txtTrimDuration, txtEndDuration;
    private ProgressBar progressBar;
    private LinearLayout soundLay;
    /** Shown after audio is added — opens Original/Sound volume sheet. */
    private LinearLayout volumeLay;
    /**
     * Preview / merge mix levels (0–1). Defaults match previous mute-original + full sound preview.
     */
    private float originalVolume = 0f;
    private float soundVolume = 1f;
    private CrystalRangeSeekbar seekbar;
    private CrystalSeekbar seekbarController;
    private Button btnNext;

    private long lastMinValue = 0;
    private long lastMaxValue = 0;

    private String soundId = null, soundUrl = null;
    /** From CommercialSoundsActivity — forwarded to PostVideoActivity. */
    private boolean isCommercialAudio = false;
    private boolean isAdsMode = false;
    private ActivityResultLauncher<Intent> checkoutPromoLauncher;
    private MenuItem menuDone;
    private boolean isValidVideo = true, isVideoEnded;
    private Handler seekHandler;
    private Bundle bundle;


    private TrimVideoOptions trimVideoOptions;

    private long currentDuration, lastClickedTime;
    Runnable updateSeekbar = new Runnable() {
        @Override
        public void run() {
            try {
                currentDuration = exoPlayer.getCurrentPosition() / 1000;
                if (!exoPlayer.getPlayWhenReady())
                    return;
                if (currentDuration <= lastMaxValue)
                    seekbarController.setMinStartValue((int) currentDuration).apply();
                else
                    exoPlayer.setPlayWhenReady(false);
            } finally {
                seekHandler.postDelayed(updateSeekbar, 1000);
            }
        }
    };
    private String video_id = null;
    private String gethashTag = "";
    private CompressOption compressOption;
    private String outputPath;
    private String local;
    private int trimType;
    private long fixedGap, minGap, minFromGap, maxToGap;
    private boolean hidePlayerSeek, isAccurateCut, showFileLocationAlert;
    private CustomProgressView progressView;
    private ActivityResultLauncher<Intent> audioResultLauncher;
    private ProgressDialog progressDialog;
    private ExecutorService mExecutorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private boolean launchedFromShare = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_video_trimmer);
        getWindow().getDecorView().setBackgroundColor(android.graphics.Color.BLACK);
        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        androidx.core.view.WindowInsetsControllerCompat insetsController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (insetsController != null) {
            insetsController.setAppearanceLightStatusBars(false);
            insetsController.setAppearanceLightNavigationBars(false);
        }
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        FFmpegKitConfig.enableStatisticsCallback(null);
        findViews();

        bundle = getIntent().getExtras(); // Ensure bundle is available early

        Uri videoUriFromIntent = null;

        // 1. Try to get URI from ACTION_SEND
        Intent incoming = getIntent();
        if (Intent.ACTION_SEND.equals(getIntent().getAction()) && getIntent().getType() != null && getIntent().getType().startsWith("video/")) {
            launchedFromShare = true;
            videoUriFromIntent = getIntent().getParcelableExtra(Intent.EXTRA_STREAM);
            if (videoUriFromIntent != null) {
                Log.d(TAG, "Received shared video URI: " + videoUriFromIntent.toString());
            } else {
                Log.e(TAG, "Received ACTION_SEND with null video URI.");
            }
        }

        // 2. If not from ACTION_SEND or URI is null, try to get from TRIM_VIDEO_URI
        if (videoUriFromIntent == null && bundle != null) { // Add null check for bundle
            String uriString = bundle.getString(TrimVideo.TRIM_VIDEO_URI);
            if (!TextUtils.isEmpty(uriString)) {
                videoUriFromIntent = Uri.parse(uriString);
                Log.d(TAG, "Loading from TRIM_VIDEO_URI: " + videoUriFromIntent.toString());
            } else {
                Log.e(TAG, "No TRIM_VIDEO_URI found in bundle.");
            }
        }

        // 3. Assign to class members
        originalUri = videoUriFromIntent;
        uri = videoUriFromIntent;

        if (launchedFromShare && originalUri != null) {
            long fileSizeMB = getFileSizeInMB(originalUri);

            if (fileSizeMB > 50) {
                Toast.makeText(this, getString(R.string.max_file_size_allowed), Toast.LENGTH_LONG).show();
                finish(); // stop opening trimmer
                return;
            }
        }

        // Crucial: check if URI is still null at this point
        if (originalUri == null) {
            Log.e(TAG, "FATAL: Video URI is null. Cannot proceed with trimming.");
            Toast.makeText(this, "Error: No video selected for trimming.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Now initialize trimVideoOptions and other values that depend on the bundle
        initValues(); // This will now *only* read other options, not the URI.

        setUpToolBar(getSupportActionBar(), trimVideoOptions.title);
        progressView = new CustomProgressView(this);

        initPlayer(); // Initialize player after URI is determined
        initActivityResultLauncher();

        String currentLanguageCode = Locale.getDefault().getLanguage();
        if(currentLanguageCode.equals("en")) {
            btnNext.setText("Next");
            txtSound.setText("Add Sounds");
        }else{
            btnNext.setText("التالي");
            txtSound.setText("اصوات");
        }

        checkoutPromoLauncher = registerForActivityResult(
                new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        com.app.utils.PromotionLinkManager.PromotionLink pending =
                                com.app.utils.PromotionLinkManager.getPendingLink(ActVideoTrimmer.this);
                        if (pending != null) {
                            com.app.alhawanajd.Video.AddYourLinksHelper.showYourLinkReadyDialogDark(
                                    ActVideoTrimmer.this,
                                    pending.getUrl(),
                                    pending.getCtaKey(),
                                    () -> {
                                        proceedAfterNext();
                                        return kotlin.Unit.INSTANCE;
                                    }
                            );
                        }
                    }
                }
        );

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(btnNext);
                exoPlayer.setPlayWhenReady(false);
                syncPreviewSound(false);
                if (isAdsMode) {
                    com.app.alhawanajd.Video.AddYourLinksHelper.showAddLinksSheet(
                            ActVideoTrimmer.this,
                            checkoutPromoLauncher,
                            (url, ctaKey) -> {
                                proceedAfterNext();
                                return kotlin.Unit.INSTANCE;
                            }
                    );
                } else {
                    proceedAfterNext();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(btnBack);
                //onBackPressed();
                if (launchedFromShare) {
                    launchedFromShare = false;
                    Intent intent = new Intent(ActVideoTrimmer.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    onBackPressed();
                }
            }
        });
//        if (checkStoragePermission())
        setDataInView(false);
    }

    private void proceedAfterNext() {
        Timber.d("btnNext: %s", audioFile);
        if (audioFile != null) {
            mergeAudioVideo(audioFile.getPath());
        } else {
            trimVideo();
        }
    }

    private long getFileSizeInMB(Uri fileUri) {
        try {
            Cursor cursor = getContentResolver().query(fileUri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                long sizeBytes = cursor.getLong(sizeIndex);
                cursor.close();
                return sizeBytes / (1024 * 1024); // convert to MB
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void initValues() {
        mContext = this;
        Gson gson = new Gson();
        String videoOption = bundle.getString(TrimVideo.TRIM_VIDEO_OPTION);
        trimVideoOptions = gson.fromJson(videoOption, TrimVideoOptions.class);

        // If trimVideoOptions is null (e.g., from ACTION_SEND intent without custom options),
        // initialize it to a default instance.
        if (trimVideoOptions == null) {
            trimVideoOptions = new TrimVideoOptions();
            trimVideoOptions.mediaFrom = ""; // Ensure mediaFrom is not null
            Log.d(TAG, "initValues: trimVideoOptions was null, initialized to default.");
        }

        language = bundle != null ? bundle.getString("lan") : null; // Add null check for bundle
        if (TextUtils.isEmpty(language)) {
            language = "en"; // Default language if not provided
            Log.d(TAG, "initValues: language was null or empty, defaulted to 'en'.");
        }
        Log.d(TAG, "initValues_language: "+language);
        Log.d(TAG, "initValues_originalUri: "+originalUri);
        File destDir = StorageUtils.getInstance(this).getExtCacheDir();
        // Safely check mediaFrom, assuming default is not from camera if not specified
        isFromCamera = (trimVideoOptions.mediaFrom != null && trimVideoOptions.mediaFrom.equals("camera"));
        isAdsMode = trimVideoOptions.isAdsMode;
        soundId = trimVideoOptions.soundId;
        soundUrl = trimVideoOptions.soundUrl;
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getString(R.string.msg_please_wait));
        progressDialog.setCanceledOnTouchOutside(false);

        if (!TextUtils.isEmpty(soundId)) {
            setSoundSelected(true);
            if (!TextUtils.isEmpty(soundUrl)) {
                if (URLUtil.isValidUrl(soundUrl) && Patterns.WEB_URL.matcher(soundUrl).matches()) {
                    downloadFile();
                } else {
                    audioFile = new File(soundUrl);
                    // Local sound already available — preview when player is ready
                }
            }
            soundLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.makeToast(getString(R.string.sound_already_selected));
                }
            });
        } else {
            setSoundSelected(false);
            soundLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    App.preventMultipleClick(soundLay);
                    showAddSoundsSheet();
                }
            });
        }
        if (isFromCamera) {
            String fileName = System.currentTimeMillis() + "." + StorageUtils.getInstance(this).getExtension(new File("" + originalUri));
            originalFile = StorageUtils.getInstance(this).saveFile(new File("" + originalUri), destDir, fileName);
        } else {
            String fileName = System.currentTimeMillis() + "." + StorageUtils.getInstance(this).getExtension(originalUri);
            originalFile = StorageUtils.getInstance(this).saveUri(originalUri, destDir, fileName);
        }
        trimFile = originalFile;
        seekHandler = new Handler();
    }

    private void setSoundSelected(boolean selected) {
        /*if (selected) {
            txtSound.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary));
            ivMusic.setColorFilter(ContextCompat.getColor(mContext, R.color.colorPrimary));
        } else {
            txtSound.setTextColor(ContextCompat.getColor(mContext, R.color.colorWhite));
            ivMusic.setColorFilter(ContextCompat.getColor(mContext, R.color.colorWhite));
        }*/
    }

    /** Same Add Sounds sheet as ImageAndAudioMixer — Sounds → UploadSoundActivity. */
    private void showAddSoundsSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.AddSoundsBottomDialog);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_add_sounds, null);
        dialog.setContentView(view);
        dialog.setOnShowListener(d -> {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundResource(android.R.color.transparent);
            }
            if (view.getParent() instanceof View) {
                ((View) view.getParent()).setBackgroundColor(android.graphics.Color.TRANSPARENT);
            }
        });
        view.findViewById(R.id.optionSounds).setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(ActVideoTrimmer.this, UploadSoundActivity.class);
            intent.putExtra(Constants.TAG_SOUND_ID, soundId);
            audioResultLauncher.launch(intent);
        });
        view.findViewById(R.id.optionCommercialSounds).setOnClickListener(v -> {
            dialog.dismiss();
            Toast.makeText(this , getString(R.string.come_soon) , Toast.LENGTH_SHORT).show();
           /* Intent intent = new Intent(ActVideoTrimmer.this, CommercialSoundsActivity.class);
            audioResultLauncher.launch(intent);*/
        });
        view.findViewById(R.id.btnCancelAddSounds).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void initActivityResultLauncher() {
        audioResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    if (result.getData() != null) {
//                        showProgressDialog();
                        Intent data = result.getData();
//                        releasePlayer();
//                        initPlayer();
                        if (!TextUtils.isEmpty(data.getStringExtra(Constants.TAG_SOUND_ID))) {
                            soundId = data.getStringExtra(Constants.TAG_SOUND_ID);
                            setSoundSelected(true);
                        }
                        soundUrl = data.getStringExtra(Constants.TAG_SOUND_URL);
                        isCommercialAudio = data.getBooleanExtra(Constants.TAG_COMMERCIAL_AUDIO, false);
//                        String duration = data.getStringExtra(Constants.TAG_SOUND_DURATION);
//                        String audioThumbnail = data.getStringExtra(Constants.TAG_SONG_ALBUM);
//                        String title = data.getStringExtra(Constants.TAG_SONG_TITLE);
                        if (!TextUtils.isEmpty(soundUrl)) {
                            // New sound selected — reset Adjust Volume to defaults
                            originalVolume = 0f;
                            soundVolume = 1f;
                            if (URLUtil.isValidUrl(soundUrl) && Patterns.WEB_URL.matcher(soundUrl).matches()) {
                                // Remote URL — download for preview only (no merge)
                                downloadSoundForPreview(soundUrl);
                            } else {
                                audioFile = new File(soundUrl);
                                startPreviewSound();
                            }
                        }
//                        mergeAudioVideo(soundPath);
                    }
                }
            }
        });
    }

    /** Download remote sound for trim-page preview only — does not call merge. */
    private void downloadSoundForPreview(String url) {
        showProgressDialog();
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String fileName = getString(R.string.app_name) + "AUD_PREVIEW_" + timeStamp + Utility.AUDIO_FORMAT;
        File tempFile = new File(StorageUtils.getInstance(mContext).getExtCacheDir(), fileName);

        Data.Builder builder = new Data.Builder();
        builder.putString(Constants.TAG_URL, url);
        builder.putString(Constants.TAG_FILE_NAME, fileName);
        builder.putString(Constants.TAG_OUTPUT_PATH, tempFile.getAbsolutePath());
        builder.putString(Constants.TAG_FROM, Constants.TAG_AUDIO);

        OneTimeWorkRequest downloadWorkRequest = new OneTimeWorkRequest.Builder(FileDownloadWorker.class)
                .setConstraints(new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build())
                .setInputData(builder.build())
                .build();
        WorkManager workManager = WorkManager.getInstance(getApplicationContext());
        workManager.enqueue(downloadWorkRequest);
        workManager.getWorkInfoByIdLiveData(downloadWorkRequest.getId()).observe(this, workInfo -> {
            if (workInfo == null || !workInfo.getState().isFinished()) {
                return;
            }
            dismissProgressDialog();
            if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                String downloadPath = workInfo.getOutputData().getString(Constants.TAG_OUTPUT_PATH);
                if (!TextUtils.isEmpty(downloadPath)) {
                    audioFile = new File(downloadPath);
                    soundUrl = downloadPath;
                    startPreviewSound();
                }
            }
        });
    }

    /** Play selected sound with video preview on trim page. */
    private void startPreviewSound() {
        String path = null;
        if (audioFile != null && audioFile.exists()) {
            path = audioFile.getAbsolutePath();
        } else if (!TextUtils.isEmpty(soundUrl)
                && !(URLUtil.isValidUrl(soundUrl) && Patterns.WEB_URL.matcher(soundUrl).matches())) {
            path = soundUrl;
        }
        if (TextUtils.isEmpty(path)) {
            return;
        }
        releasePreviewSound();
        try {
            previewSoundPlayer = new MediaPlayer();
            previewSoundPlayer.setDataSource(path);
            previewSoundPlayer.setLooping(true);
            previewSoundPlayer.setOnPreparedListener(mp -> {
                try {
                    applyPreviewVolumes();
                    setVolumeAdjustVisible(true);
                    if (exoPlayer != null && exoPlayer.getPlayWhenReady()) {
                        mp.seekTo(0);
                        mp.start();
                    }
                } catch (Exception e) {
                    Timber.e(e, "preview sound onPrepared");
                }
            });
            previewSoundPlayer.setOnErrorListener((mp, what, extra) -> {
                Timber.e("preview sound error what=%s extra=%s", what, extra);
                return true;
            });
            previewSoundPlayer.prepareAsync();
            setVolumeAdjustVisible(true);
        } catch (Exception e) {
            Timber.e(e, "startPreviewSound");
            releasePreviewSound();
        }
    }

    private void setVolumeAdjustVisible(boolean visible) {
        if (volumeLay == null) return;
        volumeLay.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    /** Apply Original (video) + Sound (added audio) levels to trim preview players. */
    private void applyPreviewVolumes() {
        try {
            boolean hasAddedSound = previewSoundPlayer != null
                    || (audioFile != null && audioFile.exists());
            if (exoPlayer != null) {
                exoPlayer.setVolume(hasAddedSound ? originalVolume : 1f);
            }
            if (previewSoundPlayer != null) {
                previewSoundPlayer.setVolume(soundVolume, soundVolume);
            }
        } catch (Exception e) {
            Timber.e(e, "applyPreviewVolumes");
        }
    }

    /** Bottom sheet: Original + Sound seek bars; Done applies mix to trim preview. */
    private void showAdjustVolumeSheet() {
        if (audioFile == null || !audioFile.exists()) {
            Toasty.info(this, getString(R.string.sounds), Toasty.LENGTH_SHORT).show();
            return;
        }
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.AddSoundsBottomDialog);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_adjust_volume, null);
        dialog.setContentView(view);
        dialog.setOnShowListener(d -> {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundResource(android.R.color.transparent);
            }
            if (view.getParent() instanceof View) {
                ((View) view.getParent()).setBackgroundColor(android.graphics.Color.TRANSPARENT);
            }
        });

        SeekBar seekOriginal = view.findViewById(R.id.seekOriginalVolume);
        SeekBar seekSound = view.findViewById(R.id.seekSoundVolume);
        TextView btnDone = view.findViewById(R.id.btnDoneAdjustVolume);

        final float[] draftOriginal = {originalVolume};
        final float[] draftSound = {soundVolume};
        seekOriginal.setMax(100);
        seekSound.setMax(100);
        seekOriginal.setProgress(Math.round(originalVolume * 100f));
        seekSound.setProgress(Math.round(soundVolume * 100f));

        SeekBar.OnSeekBarChangeListener livePreview = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                if (seekBar.getId() == R.id.seekOriginalVolume) {
                    draftOriginal[0] = progress / 100f;
                } else {
                    draftSound[0] = progress / 100f;
                }
                // Live preview while dragging
                try {
                    if (exoPlayer != null) exoPlayer.setVolume(draftOriginal[0]);
                    if (previewSoundPlayer != null) {
                        previewSoundPlayer.setVolume(draftSound[0], draftSound[0]);
                    }
                } catch (Exception ignored) {
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };
        seekOriginal.setOnSeekBarChangeListener(livePreview);
        seekSound.setOnSeekBarChangeListener(livePreview);

        btnDone.setOnClickListener(v -> {
            originalVolume = draftOriginal[0];
            soundVolume = draftSound[0];
            applyPreviewVolumes();
            dialog.dismiss();
        });

        dialog.setOnCancelListener(d -> {
            // Revert live preview if dismissed without Done
            applyPreviewVolumes();
        });
        dialog.show();
    }

    private void syncPreviewSound(boolean playWhenReady) {
        if (previewSoundPlayer == null) {
            return;
        }
        try {
            if (playWhenReady) {
                if (isVideoEnded) {
                    previewSoundPlayer.seekTo(0);
                }
                if (!previewSoundPlayer.isPlaying()) {
                    previewSoundPlayer.start();
                }
            } else if (previewSoundPlayer.isPlaying()) {
                previewSoundPlayer.pause();
            }
        } catch (Exception e) {
            Timber.e(e, "syncPreviewSound");
        }
    }

    private void seekPreviewSoundToStart() {
        if (previewSoundPlayer == null) {
            return;
        }
        try {
            previewSoundPlayer.seekTo(0);
        } catch (Exception e) {
            Timber.e(e, "seekPreviewSoundToStart");
        }
    }

    private void releasePreviewSound() {
        if (previewSoundPlayer == null) {
            return;
        }
        try {
            if (previewSoundPlayer.isPlaying()) {
                previewSoundPlayer.stop();
            }
        } catch (Exception ignored) {
        }
        try {
            previewSoundPlayer.release();
        } catch (Exception ignored) {
        }
        previewSoundPlayer = null;
        // Keep Adjust Volume levels if audio is still selected (player may restart)
        boolean hasAudio = audioFile != null && audioFile.exists();
        setVolumeAdjustVisible(hasAudio);
        if (!hasAudio) {
            originalVolume = 0f;
            soundVolume = 1f;
            try {
                if (exoPlayer != null) {
                    exoPlayer.setVolume(1f);
                }
            } catch (Exception ignored) {
            }
        }
    }

    /** Attach sound extras for PostVideo / result — commercial flag only when set. */
    private void putSoundExtras(Intent intent) {
        if (soundId != null) {
            intent.putExtra(Constants.TAG_SOUND_ID, soundId);
        }
        if (soundUrl != null) {
            intent.putExtra(Constants.TAG_SOUND_URL, soundUrl);
        }
        if (isCommercialAudio) {
            intent.putExtra(Constants.TAG_COMMERCIAL_AUDIO, true);
        }
        intent.putExtra("is_ads_mode", isAdsMode);
    }

    private void showProgressDialog() {
        mainHandler.post(new Runnable() {
            public void run() {
                if (progressDialog != null && !progressDialog.isShowing()) {
                    progressDialog.show();
                }
            }
        });
    }

    private void dismissProgressDialog() {
        mainHandler.post(new Runnable() {
            public void run() {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }
        });
    }

    /*@Override
    protected void attachBaseContext(@NotNull Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base, "en"));
    }*/

    private void findViews() {
        btnBack = findViewById(R.id.btnBack);
        playerView = findViewById(R.id.player_view_lib);
        imagePlayPause = findViewById(R.id.image_play_pause);
        seekbar = findViewById(R.id.range_seek_bar);
        txtStartDuration = findViewById(R.id.txt_start_duration);
        txtTrimDuration = findViewById(R.id.txt_trim_duration);
        txtEndDuration = findViewById(R.id.txt_end_duration);
        seekbarController = findViewById(R.id.seekbar_controller);
        progressBar = findViewById(R.id.progress_circular);
        txtSound = findViewById(R.id.txtSound);
        ivMusic = findViewById(R.id.ivMusic);
        soundLay = findViewById(R.id.soundLay);
        volumeLay = findViewById(R.id.volumeLay);
        if (volumeLay != null) {
            // Arabic/RTL: mirror speaker so it faces the correct direction
            ImageView ivVolume = findViewById(R.id.ivVolume);
            if (ivVolume != null && LocaleManager.isRtlLanguage(this)) {
                ivVolume.setScaleX(-1f);
            }
            volumeLay.setOnClickListener(v -> {
                App.preventMultipleClick(volumeLay);
                showAdjustVolumeSheet();
            });
        }
        btnNext = findViewById(R.id.btnNext);
        ImageView imageOne = findViewById(R.id.image_one);
        ImageView imageTwo = findViewById(R.id.image_two);
        ImageView imageThree = findViewById(R.id.image_three);
        ImageView imageFour = findViewById(R.id.image_four);
        ImageView imageFive = findViewById(R.id.image_five);
        ImageView imageSix = findViewById(R.id.image_six);
        ImageView imageSeven = findViewById(R.id.image_seven);
        ImageView imageEight = findViewById(R.id.image_eight);
        imageViews = new ImageView[]{imageOne, imageTwo, imageThree,
                imageFour,imageFive,imageSix,imageSeven,imageEight};
    }

    private void downloadFile() {
        showProgressDialog();
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = mContext.getString(R.string.app_name) + "AUD_" + timeStamp + Utility.AUDIO_FORMAT;
        File tempFile = new File(StorageUtils.getInstance(mContext).getExtCacheDir(), fileName);

        Data.Builder builder = new Data.Builder();
        builder.putString(Constants.TAG_URL, soundUrl);
        builder.putString(Constants.TAG_FILE_NAME, fileName);
        builder.putString(Constants.TAG_OUTPUT_PATH, tempFile.getAbsolutePath());
        builder.putString(Constants.TAG_FROM, Constants.TAG_AUDIO);

        OneTimeWorkRequest downloadWorkRequest = new OneTimeWorkRequest.Builder(FileDownloadWorker.class)
                .setConstraints(new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build())
                .setInputData(builder.build())
                .build();
        WorkManager workManager = WorkManager.getInstance(getApplicationContext());
        workManager.enqueue(downloadWorkRequest);
        workManager.getWorkInfoByIdLiveData(downloadWorkRequest.getId()).observe(ActVideoTrimmer.this, workInfo -> {
            if (workInfo.getState().isFinished()) {
                if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                    String downloadPath = workInfo.getOutputData().getString(Constants.TAG_OUTPUT_PATH);
//                                    String duration = workInfo.getOutputData().getString(Constants.TAG_AUDIO_DURATION);
                    Timber.tag(TAG).d("downloadFile: %s", downloadPath);
                    audioFile = new File(downloadPath);
                    soundUrl = downloadPath;
                    mergeAudioVideo(downloadPath);
                    dismissProgressDialog();
                } else {
                    dismissProgressDialog();
                }
            }
        });
    }

    private void mergeAudioVideo(String soundPath) {
        showProcessingDialog();
        Data.Builder builder = new Data.Builder();
        builder.putString(Constants.TAG_VIDEO, originalFile.getAbsolutePath());
        builder.putString(Constants.TAG_AUDIO, soundPath);
        builder.putLong(Constants.TAG_VIDEO_START, lastMinValue);
        builder.putLong(Constants.TAG_VIDEO_END, lastMaxValue);
        // Additive: apply Adjust Volume mix when merging (legacy path if worker ignores)
        builder.putFloat(Constants.TAG_ORIGINAL_VOLUME, originalVolume);
        builder.putFloat(Constants.TAG_SOUND_VOLUME, soundVolume);

        OneTimeWorkRequest mergeWorkRequest = new OneTimeWorkRequest.Builder(AudioVideoMergeWorker.class)
                .setConstraints(new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build())
                .setInputData(builder.build())
                .build();
        WorkManager workManager = WorkManager.getInstance(getApplicationContext());
        workManager.enqueue(mergeWorkRequest);
        workManager.getWorkInfoByIdLiveData(mergeWorkRequest.getId()).observe(ActVideoTrimmer.this, workInfo -> {
            if (workInfo.getState().isFinished()) {
                if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                    String mixVideoPath = workInfo.getOutputData().getString(Constants.TAG_VIDEO);
//                                    String duration = workInfo.getOutputData().getString(Constants.TAG_AUDIO_DURATION);
                    Timber.tag(TAG).d("mergeAudioVideo: %s", mixVideoPath);
                    trimFile = new File(mixVideoPath);
                    uri = Uri.parse(mixVideoPath);
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            setDataInView(true);
                            dismissProgressDialog();
                        }
                    }, 1000);

                    if (Constants.WATERMARK_ENABLED) {
                        addWatermark(mixVideoPath);
                    } else {
                        dismissProcessingDialog();
                        if (showFileLocationAlert)
                            showLocationAlert();
                        else {
                            if(launchedFromShare){
                                launchedFromShare = false;
                                Intent intent = new Intent(ActVideoTrimmer.this, PostVideoActivity.class);
                                putSoundExtras(intent);
                                if (soundId != null) {
                                    Log.d(TAG, "gotoPostVideoPage: soundid "+soundId);
                                }
                                if (soundUrl != null) {
                                    Log.d(TAG, "gotoPostVideoPage: soundurl "+soundUrl);
                                }
                                intent.putExtra(Constants.TAG_VIDEO_ID, video_id);
                                intent.putExtra(Constants.TAG_VIDEO_PATH, mixVideoPath);
                                intent.putExtra(Constants.TAG_SELECT_HASH_TAG, gethashTag);
                                intent.putExtra(Constants.TAG_TYPE, "gallery");
                                startActivity(intent);
                                finish();
                            }else {
                                Intent intent = new Intent();
                                intent.putExtra(TrimVideo.TRIMMED_VIDEO_PATH, mixVideoPath);
                                putSoundExtras(intent);
                                setResult(RESULT_OK, intent);
                                finish();
                            }
                        }
                    }
                } else {
                    dismissProcessingDialog();
                }
            }
        });
    }

    private void addWatermark(String mixVideoPath) {
        final File outputFile = StorageUtils.getInstance(mContext).getTempFile(mContext, System.currentTimeMillis() + Utility.VIDEO_FORMAT);
        String watermarkUrl = "https://products.hitasoft.in/fundooUpdate/public/video/convert/30_1660805034text_logo.png";
        List<String> command = new ArrayList<>();
        command.add("-i");
        command.add(mixVideoPath);
        command.add("-i");
        command.add(watermarkUrl);
        command.add("-filter_complex");
        command.add("[1][0]scale2ref=w=oh*mdar:h=ih*0.07[logo][video];[logo]format=argb,colorchannelmixer=aa=0.4[logo transparent];[video][logo transparent]overlay=main_w-overlay_w-5:main_h-overlay_h-5:format=auto,format=yuv420p");
//        command.add("[1]lut=a=val*0.3[a];[0][a]overlay=main_w-overlay_w-5:main_h-overlay_h-5");
        command.add("-c:v");
        command.add("mpeg4");
        command.add("-preset");
        command.add("veryfast");
        command.add("-crf");
        command.add("23");
        command.add("-async");
        command.add("1");
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        Timber.tag(TAG).d("addWatermark: %s", Arrays.toString(command.toArray()));
        FFmpegKit.executeAsync(String.join(" ", command), new FFmpegSessionCompleteCallback() {
            @Override
            public void apply(FFmpegSession session) {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        dismissProcessingDialog();
                        if (session.equals(0)) {
                            if (showFileLocationAlert)
                                showLocationAlert();
                            else {
                                if(launchedFromShare){
                                    launchedFromShare = false;
                                    Intent intent = new Intent(ActVideoTrimmer.this, PostVideoActivity.class);
                                    putSoundExtras(intent);
                                    if (soundId != null) {
                                        Log.d(TAG, "gotoPostVideoPage: soundid "+soundId);
                                    }
                                    if (soundUrl != null) {
                                        Log.d(TAG, "gotoPostVideoPage: soundurl "+soundUrl);
                                    }
                                    intent.putExtra(Constants.TAG_VIDEO_ID, video_id);
                                    intent.putExtra(Constants.TAG_VIDEO_PATH, outputFile.getAbsolutePath());
                                    intent.putExtra(Constants.TAG_SELECT_HASH_TAG, gethashTag);
                                    intent.putExtra(Constants.TAG_TYPE, "gallery");
                                    startActivity(intent);
                                    finish();
                                } else {
                                    Intent intent = new Intent();
                                    intent.putExtra(TrimVideo.TRIMMED_VIDEO_PATH, outputFile.getAbsolutePath());
                                    putSoundExtras(intent);
                                    setResult(RESULT_OK, intent);
                                    finish();
                                }
                            }
                        } else {
                            LogMessage.v("Command cancelled");
                            if (dialog.isShowing())
                                dialog.dismiss();
                        }
                    }
                });
            }

           /* @Override
            public void apply(long executionId, int returnCode) {
                Timber.tag(TAG).d("addWatermark: %s, %s", executionId, returnCode);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        dismissProcessingDialog();
                        if (returnCode == 0) {
                            if (showFileLocationAlert)
                                showLocationAlert();
                            else {
                                Intent intent = new Intent();
                                intent.putExtra(TrimVideo.TRIMMED_VIDEO_PATH, outputFile.getAbsolutePath());
                                putSoundExtras(intent);
                                setResult(RESULT_OK, intent);
                                finish();
                            }
                        } else {
                            LogMessage.v("Command cancelled");
                            if (dialog.isShowing())
                                dialog.dismiss();
                        }
                    }
                });
            }*/
        });
    }

    private void setUpToolBar(ActionBar actionBar, String title) {
        try {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(title != null ? title : getString(R.string.txt_edt_video));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * SettingUp exoplayer
     **/

    private void initPlayer() {
        try {
            // 1. Create a TrackSelector and set it to prefer highest quality
            DefaultTrackSelector trackSelector = new DefaultTrackSelector(this);
            trackSelector.setParameters(
                    trackSelector.buildUponParameters()
                            .setMaxVideoSize(Integer.MAX_VALUE, Integer.MAX_VALUE) // allow highest resolution
                            .setForceHighestSupportedBitrate(true) // prefer high bitrate
            );

            // 2. Initialize the player with the trackSelector
            exoPlayer = new ExoPlayer.Builder(this)
                    .setTrackSelector(trackSelector)
                    .build();

            // 3. Attach player to view and set resize mode
            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
            playerView.setPlayer(exoPlayer);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    private void initPlayer() {
//        try {
//            exoPlayer = new ExoPlayer.Builder(this).build();
//            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
//            playerView.setPlayer(exoPlayer);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    private void setDataInView(boolean mixVideo) {
        try {
            Runnable fileUriRunnable = () -> {
                try {
                    String path;
                    if (!mixVideo && !isFromCamera && uri != null) {
                        path = FileUtils.getRealPath(ActVideoTrimmer.this, uri);
                        if (!TextUtils.isEmpty(path)) {
                            uri = Uri.parse(path);
                        }
                    }
                    runOnUiThread(() -> {
                        if (progressBar != null) {
                            progressBar.setVisibility(View.GONE);
                        }
                        totalDuration = TrimmerUtils.getMediaDuration(originalFile);
                        imagePlayPause.setOnClickListener(v ->
                                onVideoClicked());
                        Objects.requireNonNull(playerView.getVideoSurfaceView()).setOnClickListener(v ->
                                onVideoClicked());
                        initTrimData();
                        loadThumbnails();
                        buildMediaSource();
                        setUpSeekBar();

                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        if (progressBar != null) {
                            progressBar.setVisibility(View.GONE);
                        }
                    });
                }
            };
            Executors.newSingleThreadExecutor().execute(fileUriRunnable);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initTrimData() {
        try {
            assert trimVideoOptions != null;
            trimType = TrimmerUtils.getTrimType(trimVideoOptions.trimType);
            hidePlayerSeek = trimVideoOptions.hideSeekBar;
            isAccurateCut = trimVideoOptions.accurateCut;
            local = trimVideoOptions.local;
            compressOption = trimVideoOptions.compressOption;
            showFileLocationAlert = trimVideoOptions.showFileLocationAlert;
            fixedGap = trimVideoOptions.fixedDuration;
            fixedGap = fixedGap != 0 ? fixedGap : totalDuration;
            minGap = trimVideoOptions.minDuration;
            minGap = minGap != 0 ? minGap : totalDuration;
            if (trimType == 3) {
                minFromGap = trimVideoOptions.minToMax[0];
                maxToGap = trimVideoOptions.minToMax[1];
                minFromGap = minFromGap != 0 ? minFromGap : totalDuration;
                maxToGap = maxToGap != 0 ? maxToGap : totalDuration;
            }
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }

        if (language.equals("ar")){
            setLanguage(new Locale(local != null ? local : "ar"));
        }else{
            setLanguage(new Locale(local != null ? local : "en"));
        }

    }

    private void onVideoClicked() {
        try {
            if (isVideoEnded) {
                seekTo(lastMinValue);
                exoPlayer.setPlayWhenReady(true);
                syncPreviewSound(true);
                return;
            }
            if ((currentDuration - lastMaxValue) > 0)
                seekTo(lastMinValue);
            boolean play = !exoPlayer.getPlayWhenReady();
            exoPlayer.setPlayWhenReady(play);
            syncPreviewSound(play);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void seekTo(long sec) {
        if (exoPlayer != null)
            exoPlayer.seekTo(sec * 1000);
        seekPreviewSoundToStart();
    }

    private void buildMediaSource() {
        try {
//            DataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
            exoPlayer.setMediaItem(MediaItem.fromUri(Uri.fromFile(originalFile)));
            exoPlayer.prepare();
            exoPlayer.setPlayWhenReady(true);
            // If sound was already selected (e.g. from camera), start preview
            if (audioFile != null && audioFile.exists()) {
                startPreviewSound();
            }
            exoPlayer.addListener(new Player.Listener() {
                @Override
                public void onPlayWhenReadyChanged(boolean playWhenReady, int reason) {
                    Timber.tag(TAG).d("onPlayerStateChanged: %b, %d", playWhenReady, reason);
                    imagePlayPause.setVisibility(playWhenReady ? View.GONE :
                            View.VISIBLE);
                    syncPreviewSound(playWhenReady);
                }

                @Override
                public void onPlaybackStateChanged(int state) {
                    switch (state) {
                        case Player.STATE_ENDED:
                            Timber.tag(TAG).d("onPlayerStateChanged: Video ended.");
                            imagePlayPause.setVisibility(View.VISIBLE);
                            isVideoEnded = true;
                            syncPreviewSound(false);
                            seekPreviewSoundToStart();
                            break;
                        case Player.STATE_READY:
                            isVideoEnded = false;
                            imagePlayPause.setVisibility(View.GONE);
                            startProgress();
                            Timber.tag(TAG).d("onPlayerStateChanged: Ready to play.");
                            break;
                        default:
                            break;
                        case Player.STATE_BUFFERING:
                            Timber.tag(TAG).d("onPlayerStateChanged: STATE_BUFFERING.");
                            break;
                        case Player.STATE_IDLE:
                            Timber.tag(TAG).d("onPlayerStateChanged: STATE_IDLE.");
                            break;
                    }
                }

            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*
     *  loading thumbnails
     * */
    private void loadThumbnails() {
        mExecutorService.execute(new Runnable() {
            @Override
            public void run() {
                long diff = totalDuration / 8;
                final int[] sec = {1};
                for (ImageView img : imageViews) {
                    long interval = (diff * sec[0]) * 1000000;
                    Bitmap thumb = StorageUtils.getInstance(mContext).getFrameAtTime(originalFile, interval, 100, 110);
                    if (thumb != null) {
                        if (sec[0] < totalDuration)
                            sec[0]++;
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Glide.with(getApplicationContext())
                                        .load(thumb)
                                        .centerCrop()
                                        .transition(DrawableTransitionOptions.withCrossFade(300))
                                        .into(img);
                            }
                        });
                    }
                }
            }
        });
    }

    private void setUpSeekBar() {
        seekbar.setVisibility(View.VISIBLE);
        txtStartDuration.setVisibility(View.VISIBLE);
        txtEndDuration.setVisibility(View.VISIBLE);

        seekbarController.setMaxValue(totalDuration).apply();
        seekbar.setMaxValue(totalDuration).apply();
        seekbar.setMaxStartValue((float) totalDuration).apply();
        if (trimType == 1) {
            seekbar.setFixGap(fixedGap).apply();
            lastMaxValue = totalDuration;
        } else if (trimType == 2) {
            seekbar.setMaxStartValue((float) minGap);
            seekbar.setGap(minGap).apply();
            lastMaxValue = totalDuration;
        } else if (trimType == 3) {
            seekbar.setMaxStartValue((float) maxToGap);
            seekbar.setGap(minFromGap).apply();
            lastMaxValue = maxToGap;
        } else {
            seekbar.setGap(2).apply();
            lastMaxValue = totalDuration;
        }
        if (hidePlayerSeek)
            seekbarController.setVisibility(View.GONE);

        seekbar.setOnRangeSeekbarFinalValueListener((minValue, maxValue) -> {
            if (!hidePlayerSeek)
                seekbarController.setVisibility(View.GONE);
        });

        seekbar.setOnRangeSeekbarChangeListener((minValue, maxValue) -> {
            long minVal = (long) minValue;
            long maxVal = (long) maxValue;
            if (lastMinValue != minVal) {
                seekTo((long) minValue);
                if (!hidePlayerSeek)
                    seekbarController.setVisibility(View.GONE);
            }
            lastMinValue = minVal;
            lastMaxValue = maxVal;
            txtStartDuration.setText(TrimmerUtils.formatSeconds(minVal));
            txtEndDuration.setText(TrimmerUtils.formatSeconds(maxVal));
            txtTrimDuration.setText(TrimmerUtils.formatSeconds(maxVal - minVal));
            if (trimType == 3)
                setDoneColor(minVal, maxVal);
        });

        seekbarController.setOnSeekbarFinalValueListener(value -> {
            long value1 = (long) value;
            if (value1 < lastMaxValue && value1 > lastMinValue) {
                seekTo(value1);
                return;
            }
            if (value1 > lastMaxValue)
                seekbarController.setMinStartValue((int) lastMaxValue).apply();
            else if (value1 < lastMinValue) {
                seekbarController.setMinStartValue((int) lastMinValue).apply();
                if (exoPlayer.getPlayWhenReady())
                    seekTo(lastMinValue);
            }
        });
    }

    /**
     * will be called whenever seekBar range changes
     * it checks max duration is exceed or not.
     * and disabling and enabling done menuItem
     *
     * @param minVal left thumb value of seekBar
     * @param maxVal right thumb value of seekBar
     */
    private void setDoneColor(long minVal, long maxVal) {
        try {
            if (menuDone == null)
                return;
            //changed value is less than maxDuration
            if ((maxVal - minVal) <= maxToGap) {
                menuDone.getIcon().setColorFilter(
                        new PorterDuffColorFilter(ContextCompat.getColor(this, R.color.colorWhite)
                                , PorterDuff.Mode.SRC_IN)
                );
                isValidVideo = true;
            } else {
                menuDone.getIcon().setColorFilter(
                        new PorterDuffColorFilter(ContextCompat.getColor(this, R.color.colorWhiteLt)
                                , PorterDuff.Mode.SRC_IN)
                );
                isValidVideo = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PER_REQ_CODE) {
            if (isPermissionOk(grantResults))
                setDataInView(false);
            else {
                Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (exoPlayer != null) {
            exoPlayer.setPlayWhenReady(false);
        }
        syncPreviewSound(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePreviewSound();
        releasePlayer();
        if (progressView != null && progressView.isShowing())
            progressView.dismiss();
        deleteFile("temp_file");
        stopRepeatingTask();
    }

    private void releasePlayer() {
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_done, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        menuDone = menu.findItem(R.id.action_done);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_done) {
            //prevent multiple clicks
            if (SystemClock.elapsedRealtime() - lastClickedTime < 800)
                return true;
            lastClickedTime = SystemClock.elapsedRealtime();
            trimVideo();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void trimVideo() {
        Log.d(TAG, "uriiii: "+uri);
        String watermark = "android.resource://" + BuildConfig.APPLICATION_ID + "/" + R.drawable.alhawana;
//        Config.ignoreSignal(Signal.SIGXCPU);
        if (isValidVideo) {
            File outputFile = StorageUtils.getInstance(mContext).getTempFile(mContext, Constants.TAG_VIDEO_AUDIO_TRIM + Utility.VIDEO_FORMAT);
//            Timber.tag(TAG).d("trimVideo: %s", outputFile.exists());
//            Timber.tag(TAG).d("trimVideo: %s", uri);
//            if (outputFile.exists())
            outputPath = outputFile.getAbsolutePath();

            exoPlayer.setPlayWhenReady(false);
            syncPreviewSound(false);
            showProcessingDialog();
            String[] complexCommand;
            if (compressOption != null) {
                Log.d(TAG, "trimVideo1111: ");
                complexCommand = getCompressionCmd();
            }
            else if (isAccurateCut) {
                Log.d(TAG, "trimVideo2222: ");
                //no changes in video quality
                //faster trimming command and given duration will be accurate
                complexCommand = getAccurateCmd();
            } else {
                Log.d(TAG, "trimVideo3333: ");
                //no changes in video quality
                //fastest trimming command however, result duration
                //will be low accurate(2-3 secs)
                complexCommand = new String[]{"-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                        "-i", String.valueOf(uri),
                        "-i", watermark,
                        "-filter_complex",
                        "[0:v]pad=iw:if(lte(ih\\,iw)\\,ih\\,2*trunc(iw*16/9/2)):(ow-iw)/2:(oh-ih)/2[v0];[1:v][v0]scale2ref[v1][v0];[v0][v1]overlay=x=(W-w)/2:y=(H-h)/2[v]",
                        "-t",
                        TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue),
                        "-async", "1", "-strict", "-2", "-c", "copy", "-y", outputPath};


                Timber.tag(TAG).d("complexCommand: %s", complexCommand.toString());
                Log.d(TAG, "uriiii: "+uri);
            }
            Log.d(TAG, "trimVideo4444: ");
            execFFmpegBinary(complexCommand, true);
        } else
            Toast.makeText(this, getString(R.string.txt_smaller) + " " + TrimmerUtils.getLimitedTimeFormatted(maxToGap), Toast.LENGTH_SHORT).show();
    }
    private String getRealPathFromURI(Context context, Uri contentUri) {
        String result = null;
        String[] proj = {MediaStore.Video.Media.DATA};
        Cursor cursor = context.getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
                result = cursor.getString(columnIndex);
            }
            cursor.close();
        }
        return result;
    }

   /* private String[] getCompressionCmd() {
        MediaMetadataRetriever metaRetriever = new MediaMetadataRetriever();
        metaRetriever.setDataSource(trimFile.getAbsolutePath());
        String height = metaRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
        String width = metaRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
        int w = TrimmerUtils.clearNull(width).isEmpty() ? 0 : Integer.parseInt(width);
        int h = Integer.parseInt(height);
        int rotation = TrimmerUtils.getVideoRotation(this, trimFile);
        if (rotation == 90 || rotation == 270) {
            int temp = w;
            w = h;
            h = temp;
        }
        //Default compression option
        if (compressOption.getWidth() != 0 || compressOption.getHeight() != 0
                || !compressOption.getBitRate().equals("0k")) {
            return new String[]{"-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-i", String.valueOf(uri), "-s", compressOption.getWidth() + "x" +
                    compressOption.getHeight(),
                    "-r", String.valueOf(compressOption.getFrameRate()),
                    "-vcodec", "mpeg4", "-b:v",
                    compressOption.getBitRate(), "-b:a", "48000", "-ac", "2", "-ar",
                    "22050", "-t",
                    TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue), "-y", outputPath};
        }
        //Dividing high resolution video by 2(ex: taken with camera)
        else if (w >= 800) {
            w = w / 2;
            h = Integer.parseInt(height) / 2;
            return new String[]{"-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-i", String.valueOf(uri),
                    "-s", w + "x" + h, "-r", "30",
                    "-vcodec", "mpeg4", "-b:v",
                    "1M", "-b:a", "48000", "-ac", "2", "-ar", "22050",
                    "-t",
                    TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue), "-y", outputPath};
        } else {
            return new String[]{"-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-i", String.valueOf(uri), "-s", w + "x" + h, "-r",
                    "30", "-vcodec", "mpeg4", "-b:v",
                    "400K", "-b:a", "48000", "-ac", "2", "-ar", "22050",
                    "-t",
                    TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue), "-y", outputPath};
        }
    }
*/

    /*private String[] getCompressionCmd() {
        MediaMetadataRetriever metaRetriever = new MediaMetadataRetriever();
        metaRetriever.setDataSource(trimFile.getAbsolutePath());
        String height = metaRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
        String width = metaRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
        int w = TrimmerUtils.clearNull(width).isEmpty() ? 0 : Integer.parseInt(width);
        int h = Integer.parseInt(height);
        int rotation = TrimmerUtils.getVideoRotation(this, trimFile);

        if (rotation == 90 || rotation == 270) {
            int temp = w;
            w = h;
            h = temp;
        }

        // Trimming time values
        String startTime = TrimmerUtils.formatCSeconds(lastMinValue);
        String duration = TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue);

        // ✅ Updated command
        return new String[]{
                "-y",
                "-ss", startTime,            // trim start
                "-i", String.valueOf(uri),
                "-t", duration,              // trim duration
                "-c:v", "libx264",           // modern high-quality encoder
                "-preset", "slow",           // quality preset
                "-crf", "18",                // visually lossless
                "-pix_fmt", "yuv420p",       // ensures wide compatibility & good color
                "-vf", "scale=" + w + ":" + h, // keep exact original resolution
                "-c:a", "aac",               // safe audio codec
                "-b:a", "192k",              // good audio bitrate
                "-movflags", "+faststart",
                outputPath
        };
    }
*/

    private String[] getCompressionCmd() {
        MediaMetadataRetriever metaRetriever = new MediaMetadataRetriever();
        metaRetriever.setDataSource(trimFile.getAbsolutePath());
        String height = metaRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
        String width = metaRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
        int w = TrimmerUtils.clearNull(width).isEmpty() ? 0 : Integer.parseInt(width);
        int h = Integer.parseInt(height);
        int rotation = TrimmerUtils.getVideoRotation(this, trimFile);
        if (rotation == 90 || rotation == 270) {
            int temp = w;
            w = h;
            h = temp;
        }

        // If custom compression options provided
        if (compressOption.getWidth() != 0 || compressOption.getHeight() != 0
                || !compressOption.getBitRate().equals("0k")) {
            return new String[]{
                    "-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-i", String.valueOf(uri),
                    "-s", compressOption.getWidth() + "x" + compressOption.getHeight(),
                    "-r", String.valueOf(compressOption.getFrameRate()),
                    "-vcodec", "mpeg4",
                    "-b:v", compressOption.getBitRate(),
                    "-b:a", "48000", "-ac", "2", "-ar", "22050",
                    "-t", TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue),
                    "-y", outputPath
            };
        }
        // High-resolution (>=800px)
        else if (w >= 800) {
            w = w / 2;
            h = Integer.parseInt(height) / 2;
            return new String[]{
                    "-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-i", String.valueOf(uri),
                    "-s", w + "x" + h,
                    "-r", "30",
                    "-vcodec", "mpeg4",
                    "-b:v", "1M",
                    "-b:a", "48000", "-ac", "2", "-ar", "22050",
                    "-t", TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue),
                    "-y", outputPath
            };
        }
        // Low-resolution fallback (your case)
        else {
          /*  return new String[]{
                    "-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-to", TrimmerUtils.formatCSeconds(lastMaxValue),
                    "-i", String.valueOf(uri),
                    "-c", "copy",
                    "-avoid_negative_ts", "1",
                    "-y", outputPath
            };*/

          /*  return new String[]{
                    "-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-to", TrimmerUtils.formatCSeconds(lastMaxValue),
                    "-i", String.valueOf(uri),
                    "-vf", "scale=trunc(iw/2)*2:trunc(ih/2)*2",
                    "-r", "30",
                    "-c:v", "libx264",
                    "-preset", "medium",
                    "-crf", "20",
                    "-pix_fmt", "yuv420p",
                    "-c:a", "aac",
                    "-b:a", "128k",
                    "-movflags", "+faststart",
                    "-y", outputPath
            };*/

           /* return new String[]{
                    "-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-to", TrimmerUtils.formatCSeconds(lastMaxValue),
                    "-i", String.valueOf(uri),
                    "-avoid_negative_ts", "make_zero",
                    "-c:v", "mpeg4",
                    "-qscale:v", "2",
                    "-pix_fmt", "yuv420p",
                    "-c:a", "aac",
                    "-b:a", "128k",
                    "-movflags", "+faststart",
                    "-y", outputPath
            };*/
            return new String[]{
                    "-ss", TrimmerUtils.formatCSeconds(lastMinValue),
                    "-i", String.valueOf(uri),
                    "-s", w + "x" + h,
                    "-r", "30",
                    "-vcodec", "mpeg4",
                    "-b:v", "400K",
                    "-b:a", "48000", "-ac", "2", "-ar", "22050",
                    "-t", TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue),
                    "-y", outputPath
            };
        }
    }


    private void execFFmpegBinary(final String[] command, boolean retry) {
        FFmpegKit.executeAsync(String.join(" ", command), new FFmpegSessionCompleteCallback() {
            @Override
            public void apply(FFmpegSession session) {
                String logs = session.getAllLogsAsString();
                String errorLogs = session.getFailStackTrace();
                int returnCode = session.getReturnCode().getValue();
                Log.d(TAG, "FFmpeg Output: " + logs);
                Log.d(TAG, "FFmpeg Error: " + errorLogs);
                Log.d(TAG, "Return Code: " + returnCode);
                Log.d(TAG, "Command: " + Arrays.toString(command));
                Log.d(TAG, "outputPathhhh: " + outputPath);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (ReturnCode.isSuccess(session.getReturnCode())) {
                            if (dialog.isShowing())
                                dialog.dismiss();
                            if (showFileLocationAlert)
                                showLocationAlert();
                            else {
                                if(launchedFromShare){
                                    launchedFromShare = false;
                                    Intent intent = new Intent(ActVideoTrimmer.this, PostVideoActivity.class);
                                    putSoundExtras(intent);
                                    if (soundId != null) {
                                        Log.d(TAG, "gotoPostVideoPage: soundid "+soundId);
                                    }
                                    if (soundUrl != null) {
                                        Log.d(TAG, "gotoPostVideoPage: soundurl "+soundUrl);
                                    }
                                    intent.putExtra(Constants.TAG_VIDEO_ID, video_id);
                                    intent.putExtra(Constants.TAG_VIDEO_PATH, outputPath);
                                    intent.putExtra(Constants.TAG_SELECT_HASH_TAG, gethashTag);
                                    intent.putExtra(Constants.TAG_TYPE, "gallery");
                                    startActivity(intent);
                                    finish();
                                } else {
                                    Intent intent = new Intent();
                                    intent.putExtra(TrimVideo.TRIMMED_VIDEO_PATH, outputPath);
                                    putSoundExtras(intent);
                                    setResult(RESULT_OK, intent);
                                    finish();
                                }
                            }
                        } else if (ReturnCode.isCancel(session.getReturnCode())) {
                            LogMessage.v("Command cancelled");
                            if (dialog.isShowing())
                                dialog.dismiss();
                        } else {
                            // Failed case:
                            // line 489 command fails on some devices in
                            // that case retrying with accurateCmt as alternative command
                            if (retry && !isAccurateCut && compressOption == null) {
//                        File newFile = new File(outputPath);
//                        if (newFile.exists())
//                            newFile.delete();
                                execFFmpegBinary(getAccurateCmd(), false);
                            } else {
                             /*   FFmpegKit.executeAsync(Arrays.toString(new String[]{"-encoders"}), new FFmpegSessionCompleteCallback() {
                                    @Override
                                    public void apply(FFmpegSession session) {
                                        Log.d("FFmpeg111111111", session.getOutput());
                                    }
                                });*/
                                File newFile = new File(outputPath);
                                if (newFile.exists())
                                    newFile.delete();
                                if (dialog.isShowing())
                                    dialog.dismiss();
                                Toast.makeText(ActVideoTrimmer.this, mContext.getString(R.string.txt_failed_to_trim), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
            }

           /* @Override
            public void apply(long executionId, int returnCode) {
                Timber.tag(TAG).d("executeAsync: %s, %s", executionId, returnCode);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (returnCode == 0) {
                            if (dialog.isShowing())
                                dialog.dismiss();
                            if (showFileLocationAlert)
                                showLocationAlert();
                            else {
                                Intent intent = new Intent();
                                intent.putExtra(TrimVideo.TRIMMED_VIDEO_PATH, outputPath);
                                putSoundExtras(intent);
                                setResult(RESULT_OK, intent);
                                finish();
                            }
                        } else if (returnCode == 255) {
                            LogMessage.v("Command cancelled");
                            if (dialog.isShowing())
                                dialog.dismiss();
                        } else {
                            // Failed case:
                            // line 489 command fails on some devices in
                            // that case retrying with accurateCmt as alternative command
                            if (retry && !isAccurateCut && compressOption == null) {
//                        File newFile = new File(outputPath);
//                        if (newFile.exists())
//                            newFile.delete();
                                execFFmpegBinary(getAccurateCmd(), false);
                            } else {
                                File newFile = new File(outputPath);
                                if (newFile.exists())
                                    newFile.delete();
                                if (dialog.isShowing())
                                    dialog.dismiss();
                                Toast.makeText(ActVideoTrimmer.this, mContext.getString(R.string.txt_failed_to_trim), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
            }*/
        });
       /* mExecutorService.execute(new Runnable() {
            @Override
            public void run() {

            }
        });*/
    }

    private void showLocationAlert() {
        // dialog to ask user to open file location in file manager or not
        AlertDialog openFileLocationDialog = new AlertDialog.Builder(ActVideoTrimmer.this).create();
        openFileLocationDialog.setTitle(getString(R.string.open_file_location));
        openFileLocationDialog.setCancelable(true);

        // when user click yes
        openFileLocationDialog.setButton(DialogInterface.BUTTON_POSITIVE, getString(R.string.yes_txt), (dialogInterface, i) -> {
            // open file location
            Intent chooser = new Intent(Intent.ACTION_GET_CONTENT);
            Uri uriFile = Uri.parse(outputPath);
            chooser.addCategory(Intent.CATEGORY_OPENABLE);
            chooser.setDataAndType(uriFile, "*/*");
            startActivity(chooser);
        });

        // when user click no and finish current activity
        openFileLocationDialog.setButton(DialogInterface.BUTTON_NEGATIVE, getString(R.string.no_txt), (dialogInterface, i) -> openFileLocationDialog.dismiss());

        // when user click no and finish current activity
        openFileLocationDialog.setOnDismissListener(dialogInterface -> {
            if(launchedFromShare){
                launchedFromShare = false;
                Intent intent = new Intent(ActVideoTrimmer.this, PostVideoActivity.class);
                putSoundExtras(intent);
                if (soundId != null) {
                    Log.d(TAG, "gotoPostVideoPage: soundid "+soundId);
                }
                if (soundUrl != null) {
                    Log.d(TAG, "gotoPostVideoPage: soundurl "+soundUrl);
                }
                intent.putExtra(Constants.TAG_VIDEO_ID, video_id);
                intent.putExtra(Constants.TAG_VIDEO_PATH, outputPath);
                intent.putExtra(Constants.TAG_SELECT_HASH_TAG, gethashTag);
                intent.putExtra(Constants.TAG_TYPE, "gallery");
                startActivity(intent);
                finish();
            }  else {
                Intent intent = new Intent();
                intent.putExtra(TrimVideo.TRIMMED_VIDEO_PATH, outputPath);
                putSoundExtras(intent);
                setResult(RESULT_OK, intent);
                finish();
            }
        });
        openFileLocationDialog.show();
    }

//    private String[] getAccurateCmd() {
//        /*String[] command = new String[]{"-ss", TrimmerUtils.formatCSeconds(lastMinValue),
//                "-i", String.valueOf(uri), "-t",
//                TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue),
//                "-async", "1", "-y", outputPath};*/
//        /*Drawable drawable = ContextCompat.getDrawable(this, R.drawable.app_logo_white);
//        Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
//        *//*ByteArrayOutputStream baos = new ByteArrayOutputStream();
//        bitmap.setHasAlpha(true);
//        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);*//*
//        File watermark = StorageUtils.getInstance(this).saveToCacheDir(bitmap, "Watermark.png");*/
//        List<String> command = new ArrayList<>();
//        command.add("-ss");
//        command.add(TrimmerUtils.formatCSeconds(lastMinValue));
//        command.add("-i");
////        command.add(String.valueOf(uri));
//                command.add("\"" + uri.toString().trim() + "\""); // Wrap input video path
//
//        command.add(uri.toString().trim());
//        if (Constants.WATERMARK_ENABLED) {
//            String watermarkUrl = "https://products.hitasoft.in/fundooUpdate/public/video/convert/30_1660805034text_logo.png";
//            command.add("-i");
//            command.add(watermarkUrl);
//            command.add("-filter_complex");
//            command.add("[1][0]scale2ref=w=oh*mdar:h=ih*0.07[logo][video];[logo]format=argb,colorchannelmixer=aa=0.4[logo transparent];[video][logo transparent]overlay=main_w-overlay_w-5:main_h-overlay_h-5:format=auto,format=yuv420p");
//        }
//        command.add("-t");
//        command.add(TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue));
//        command.add("-c:v");
//        command.add("mpeg4");
//        command.add("-preset");
//        command.add("veryfast");
//        command.add("-crf");
//        command.add("23");
//        command.add("-async");
//        command.add("1");
//        command.add("-y");
////        command.add(outputPath);
//                command.add("\"" + outputPath + "\""); // Wrap output path
//
//
    ////        Timber.tag(TAG).d("getAccurateCmd: %s", Arrays.toString(command));
//        Timber.tag(TAG).d("getAccurateCmd: %s", Arrays.toString(command.toArray()));
//        return command.toArray(new String[command.size()]);
//    }
    private String[] getAccurateCmd() {
        List<String> command = new ArrayList<>();

        if (uri == null || uri.toString().isEmpty()) {
            Timber.e("Video URI is null or empty!");
            return null;
        }

        command.add("-ss");
        command.add(TrimmerUtils.formatCSeconds(lastMinValue));
        command.add("-i");
        command.add(trimFile != null ? trimFile.getAbsolutePath() : uri.toString().trim());
        if (Constants.WATERMARK_ENABLED) {
            String watermarkUrl = "https://products.hitasoft.in/fundooUpdate/public/video/convert/30_1660805034text_logo.png";
            command.add("-i");
            command.add(watermarkUrl);
            command.add("-filter_complex");
            command.add("[1][0]scale2ref=w=oh*mdar:h=ih*0.07[logo][video];[logo]format=argb,colorchannelmixer=aa=0.4[logo transparent];[video][logo transparent]overlay=main_w-overlay_w-5:main_h-overlay_h-5:format=auto,format=yuv420p");
        }

        command.add("-t");
        command.add(TrimmerUtils.formatCSeconds(lastMaxValue - lastMinValue));
        command.add("-c");
        command.add("copy");
        command.add("-y");
        command.add(outputPath);
        if (command.isEmpty()) {
            Timber.e("Generated FFmpeg command is empty!");
            return null;
        }

        Timber.tag(TAG).d("getAccurateCmd: %s", Arrays.toString(command.toArray()));
        return command.toArray(new String[0]);
    }

    private void showProcessingDialog() {
        try {
            dialog = new Dialog(this);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.alert_convert);
            TextView txtCancel = dialog.findViewById(R.id.txt_cancel);
            dialog.setCancelable(false);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            txtCancel.setOnClickListener(v -> {
                dialog.dismiss();
                FFmpegKit.cancel();
            });
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void dismissProcessingDialog() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

//    private boolean checkStoragePermission() {
//        return PermissionsUtils.checkStoragePermission(mContext);
//    }

    private boolean checkPermission(String... permissions) {
        boolean allPermitted = false;
        for (String permission : permissions) {
            allPermitted = (ContextCompat.checkSelfPermission(this, permission)
                    == PackageManager.PERMISSION_GRANTED);
            if (!allPermitted)
                break;
        }
        if (allPermitted)
            return true;
        ActivityCompat.requestPermissions(this, permissions,
                PER_REQ_CODE);
        return false;
    }

    private boolean isPermissionOk(int... results) {
        boolean isAllGranted = true;
        for (int result : results) {
            if (PackageManager.PERMISSION_GRANTED != result) {
                isAllGranted = false;
                break;
            }
        }
        return isAllGranted;
    }

    void startProgress() {
        updateSeekbar.run();
    }

    /*void stopRepeatingTask() {
        seekHandler.removeCallbacks(updateSeekbar);
    }*/
    void stopRepeatingTask() {
      if (seekHandler != null && updateSeekbar != null) {
          seekHandler.removeCallbacks(updateSeekbar);
       }
    }
}
