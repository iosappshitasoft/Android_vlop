package com.app.alhawanajd.Video;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.view.animation.Animation;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MultiAutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

//import com.arthenica.mobileffmpeg.ExecuteCallback;
//import com.arthenica.mobileffmpeg.FFmpeg;

import com.app.alhawanajd.AudioCategory;
import com.app.alhawanajd.BaseActivity;
import com.app.alhawanajd.home.PrivacyBottomSheetDialog;
import com.arthenica.ffmpegkit.FFmpegKit;
import com.arthenica.ffmpegkit.FFmpegKitConfig;
import com.arthenica.ffmpegkit.Session;
import com.arthenica.ffmpegkit.ReturnCode;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.gson.Gson;

import com.hendraanggrian.appcompat.socialview.widget.SocialArrayAdapter;
import com.hendraanggrian.appcompat.socialview.widget.SocialAutoCompleteTextView;
import com.app.alhawanajd.R;
import com.app.external.keyboard.HeightProvider;
import com.app.alhawanajd.App;
import com.app.alhawanajd.BaseFragmentActivity;
import com.app.alhawanajd.DialogAudioCategory;
import com.app.alhawanajd.MainActivity;
import com.app.alhawanajd.Utility;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.ProgressRequestBody;
import com.app.helper.StorageUtils;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.GetSet;
import com.app.model.PostHashTagRes;
import com.app.model.VideoPrivacyModel;
import com.app.model.poll.DeletePollRequest;
import com.app.model.poll.PollApiResponse;
import com.app.model.poll.PollOption;
import com.app.model.poll.PollResult;
import com.app.model.poll.PollResultsRequest;
import com.app.model.poll.PollResultsResponse;
import com.app.utils.AdminData;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import es.dmoral.toasty.Toasty;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


public class PostVideoActivity extends /*BaseFragmentActivity*/BaseActivity implements AdapterItemClickListener {

    private static final String TAG = PostVideoActivity.class.getSimpleName();
    private static final Logger log = LoggerFactory.getLogger(PostVideoActivity.class);

    private SlidrInterface slidrInterface;
    private ImageView uploadingImagePreview , btnAudioCategory , btnBack,arrowid, locationArrow;
    private TextView txtTitle, video_cmt_result, video_view_result, txtpercentage, txtPreview;
    private TextView tvSavedFilePath, txtSelectedLocation;
    private View locationLay;
    /** Video poll UI (additive — does not alter existing post/draft flow). */
    private static final int REQUEST_CREATE_VIDEO_POLL = 3101;
    private View addPollLay;
    private TextView txtAddPollLabel, txtPollPreview;
    private ImageView pollArrow;
    private View btnDeletePoll;
    private String attachedPollId;
    private String attachedPollQuestion;
    private ArrayList<String> attachedPollOptions;
    private ShapeableImageView imagePreview;
    private RecyclerView rvPhotoPreview;
    /** Photo post from mixer As photos — uses createphotoid / postphoto only. */
    private boolean isPhotoPost = false;
    private ArrayList<String> photoPaths = new ArrayList<>();
    private String photoId = null;
    private SwitchMaterial save_switch;
    private SwitchMaterial btnExtractAudio;
    private CheckBox btnAuthorize;
    private TextView txtAuthorize;
    private Button btnPost;
    private Button btnSaveDraft;
    private SocialAutoCompleteTextView edtDescription;
    private TextView txtAudioCategory;
    private LinearLayout audioCategoryLay;
    private LinearLayout extractLay;
    private LinearLayout noAudioLay;
    private String selectedLocationName = null;
    private String selectedLocationAddress = null;
    private double selectedLocationLat = 0;
    private double selectedLocationLng = 0;

    private HeightProvider heightProvider;
    private int selectedCategoryPosition = -1;
    private String getVideoId, soundId = null, soundUrl = null, gettype, getHashTag, audioCategory = null;
    private Boolean isUploading = false, hasAudio = true, useAudio = true;
    private boolean isAdsMode = false;

    public ArrayList<String> oldHashList = new ArrayList<>();
    public ArrayList<String> newHashList = new ArrayList<>();
    private final List<VideoPrivacyModel> privacyData = new ArrayList<>();
    private final List<VideoPrivacyModel> commentPrivacyData = new ArrayList<>();
    private ApiInterface apiInterface;

    private BottomSheetDialog reShootDialog, uploadingDialog;
    private ProgressBar uploadingProgress;
    private Bitmap thumbBitmap;

    List<PostHashTagRes> hashTagList = new ArrayList<>();
    String tagged_user_name = "";
    ArrayAdapter<PostHashTagRes.Result> hashTagAdapter;
    /** Bumps on each hashtag search so stale API responses cannot re-open the dropdown. */
    private int hashtagRequestSeq = 0;
    private Call<PostHashTagRes> hashtagCall;
    private int dropDownHeight = 200;
    private int displayHeight = 0;
    private String postViewMode = "public",postCmtMode = "public", inputVideoPath = null;
    private File inputVideoFile, thumbFile;
    private File outputFile;
    private Uri outputUri;
    private boolean isEdit = false;
    /** Opened from profile Draft tab — keep Save Draft visible even in edit mode. */
    private boolean isFromDraft = false;
    /** Sound selected from CommercialSoundsActivity — extract toggle cannot be turned off. */
    private boolean isCommercialAudio = false;

    ProgressDialog pdLoading;  ////
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable thumbLoadRunnable;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_video);
        findViews();
//        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        if (getIntent().hasExtra(Constants.TAG_EDIT)) {
            isEdit = getIntent().getBooleanExtra(Constants.TAG_EDIT, false);
        }
        String intentType = getIntent().getStringExtra(Constants.TAG_TYPE);
        isFromDraft = Constants.TAG_DRAFT_VIDEOS.equals(intentType);
        if (isFromDraft) {
            gettype = intentType;
        }
        // Photo-only post (mixer As photos / profile photo draft) — not video postvideo path
        isPhotoPost = getIntent().getBooleanExtra(Constants.TAG_IS_PHOTO_POST, false);
        if (isPhotoPost) {
            ArrayList<String> paths = getIntent().getStringArrayListExtra(Constants.TAG_PHOTO_PATHS);
            if (paths != null) photoPaths = paths;
            String intentPhotoId = getIntent().getStringExtra(Constants.TAG_PHOTO_ID);
            if (TextUtils.isEmpty(intentPhotoId)) {
                intentPhotoId = getIntent().getStringExtra(Constants.TAG_NAME);
            }
            if (!TextUtils.isEmpty(intentPhotoId)) {
                photoId = intentPhotoId;
            }
        }
        Log.d(TAG, "onCreate: isEdit: "+isEdit + " isPhotoPost=" + isPhotoPost
                + " photoId=" + photoId);

        initView();
        setPrivacyData(getPublishMode(getIntent().getStringExtra(Constants.TAG_PUBLISH_MODE)));
//        setCommentPrivacyData(getCommentMode(getIntent().getStringExtra(Constants.TAG_COMMENT_MODE)));

        pdLoading = new ProgressDialog(PostVideoActivity.this, R.style.CameraAlertDialog);
        pdLoading.setCancelable(false);
        ValueAnimator processingAnimator = ValueAnimator.ofInt(0, 4);
        processingAnimator.setRepeatCount(Animation.INFINITE);
        processingAnimator.setDuration(1000L);
        processingAnimator.addUpdateListener(animation -> {
            // noinspection SetTextI18n

            pdLoading.setMessage(getString(R.string.processing) + getDots((Integer) processingAnimator.getAnimatedValue(), ""));
        });
        processingAnimator.start();
        pdLoading.setMessage(getResources().getString(R.string.processing));
        pdLoading.setOnShowListener(dialog -> processingAnimator.start());
        pdLoading.setOnDismissListener(dialog -> processingAnimator.cancel());

        getVideoId = getIntent().getStringExtra(Constants.TAG_VIDEO_ID);
        if (isPhotoPost) {
            // New As photos OR profile photo draft edit/publish
            setupPhotoPostUi();
        } else if (!isEdit) {
            inputVideoPath = getIntent().getStringExtra(Constants.TAG_VIDEO_PATH);
            soundId = getIntent().getStringExtra(Constants.TAG_SOUND_ID);
            soundUrl = getIntent().getStringExtra(Constants.TAG_SOUND_URL);
            isCommercialAudio = getIntent().getBooleanExtra(Constants.TAG_COMMERCIAL_AUDIO, false);
            if (!TextUtils.isEmpty(inputVideoPath)) inputVideoFile = new File(inputVideoPath);
            gettype = getIntent().getStringExtra(Constants.TAG_TYPE);
            getHashTag = getIntent().getStringExtra(Constants.TAG_SELECT_HASH_TAG);
            StorageUtils.getInstance(PostVideoActivity.this);
            hasAudio = StorageUtils.isVideoHaveAudioTrack(inputVideoFile.getAbsolutePath());
            Log.e(TAG,"Audio Category initialuy hasAudio: " + hasAudio);
            Log.e(TAG,"Audio Category initialuy soundId: " + soundId);

            if (!TextUtils.isEmpty(soundId)) {
                // Selected sound (normal or commercial) — show extract toggle ON
                extractLay.setVisibility(View.VISIBLE);
                audioCategoryLay.setVisibility(View.VISIBLE);
                btnExtractAudio.setVisibility(View.VISIBLE);
                useAudio = true;
                btnExtractAudio.setChecked(true);
                btnExtractAudio.setEnabled(true);
                // Commercial: turning off is blocked in OnCheckedChangeListener (toast)
            } else if (!hasAudio) {
                noAudioLay.setVisibility(View.GONE);
                Log.e(TAG, "onClick: ::::::::::"+new Gson().toJson(AdminData.audioCategory) +"TEST");
                if (AdminData.audioCategory != null) {
                    for (AudioCategory category : AdminData.audioCategory) {
                        if (Constants.TAG_MUTED.equals(category.getName())) {
                            audioCategory = category.getId(); // or category.id if you want
                            Log.e(TAG, "Audio Category initially: " + audioCategory);
                            break;
                        }
                    }
                }
                Timber.d("onCreate: %s", audioCategory);
                extractLay.setVisibility(View.VISIBLE);
                btnExtractAudio.setVisibility(View.VISIBLE);
                useAudio = true;
                btnExtractAudio.setChecked(true);
                btnExtractAudio.setEnabled(true);
            } else {
                // Normal post (no preselected sound) — show extract switch, ON by default
                extractLay.setVisibility(View.VISIBLE);
                audioCategoryLay.setVisibility(View.VISIBLE);
                btnExtractAudio.setVisibility(View.VISIBLE);
                useAudio = true;
                btnExtractAudio.setChecked(true);
                btnExtractAudio.setEnabled(true);
            }
            if (getHashTag != null) {
                tagged_user_name = getHashTag;
                edtDescription.setText("#" + tagged_user_name);
            }
            if (TextUtils.isEmpty(edtDescription.getText())) {
                edtDescription.requestFocus();
            }
            pdLoading.show();
            Log.d(TAG, "onCreate: processing...");
            thumbLoadRunnable = () -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                try {
                    Log.d(TAG, "onCreate: inputVideoPath: " + inputVideoPath);
                    if (TextUtils.isEmpty(inputVideoPath)) {
                        return;
                    }
                    File f = new File(inputVideoPath);
                    Log.d(TAG, "onCreate: file lenth: " + f.length());
                    thumbBitmap = StorageUtils.getInstance(PostVideoActivity.this).getThumbnailFromVideo(f);
                    thumbFile = StorageUtils.getInstance(getApplicationContext())
                            .getTempFile(getApplicationContext(), Constants.TAG_VIDEO_THUMBNAIL + Utility.IMAGE_FORMAT);
                    StorageUtils.getInstance(PostVideoActivity.this).saveThumbBitmap(thumbBitmap, thumbFile);
                    Log.d(TAG, "onCreate: thumb: " + thumbBitmap);
                    if (thumbBitmap != null && imagePreview != null) {
                        imagePreview.setImageBitmap(thumbBitmap);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "thumb load failed", e);
                } finally {
                    // Always dismiss safely — activity may already be closed
                    dismimssProgressDialog();
                }
            };
            mainHandler.postDelayed(thumbLoadRunnable, 500);
        } else {
            extractLay.setVisibility(View.VISIBLE);
            audioCategoryLay.setVisibility(View.VISIBLE);
            btnExtractAudio.setVisibility(View.VISIBLE);
            btnExtractAudio.setEnabled(true);

            // audio_category id (draft) OR display name (getallvideos audiocategory) + location
            if (getIntent().hasExtra(Constants.TAG_AUDIOCATEGORY)) {
                audioCategory = normalizeAudioCategoryId(getIntent().getStringExtra(Constants.TAG_AUDIOCATEGORY));
            }
            String categoryName = getIntent().getStringExtra(Constants.TAG_AUDIO_CATEGORY_NAME);
            // getallvideos sends name in audiocategory — if value isn't a known id, treat as name
            if (!TextUtils.isEmpty(audioCategory) && TextUtils.isEmpty(resolveAudioCategoryName(audioCategory))) {
                if (TextUtils.isEmpty(categoryName)) {
                    categoryName = audioCategory;
                }
                String idByName = resolveAudioCategoryIdByName(audioCategory);
                audioCategory = idByName;
            }
            if (TextUtils.isEmpty(audioCategory) && !TextUtils.isEmpty(categoryName)) {
                audioCategory = resolveAudioCategoryIdByName(categoryName);
            }
            if (!TextUtils.isEmpty(categoryName)) {
                txtAudioCategory.setText(categoryName);
            } else if (!TextUtils.isEmpty(audioCategory)) {
                String resolvedName = resolveAudioCategoryName(audioCategory);
                if (!TextUtils.isEmpty(resolvedName)) {
                    txtAudioCategory.setText(resolvedName);
                } else {
                    // Don't show raw id like "0" — keep hint "Choose post category"
                    txtAudioCategory.setText("");
                    audioCategory = null;
                }
            } else {
                txtAudioCategory.setText("");
            }
            syncSelectedCategoryPosition(audioCategory);

            // use_audio from draftvideos ("true"/"false" → boolean extra)
            if (getIntent().hasExtra(Constants.TAG_USE_AUDIO)) {
                useAudio = getIntent().getBooleanExtra(Constants.TAG_USE_AUDIO, false);
            } else {
                useAudio = false;
            }
            btnExtractAudio.setChecked(useAudio);

            edtDescription.setText(getIntent().getStringExtra(Constants.TAG_DESCRIPTION));
            video_view_result.setText(getPublishMode(getIntent().getStringExtra(Constants.TAG_PUBLISH_MODE)));
//            video_cmt_result.setText(getCommentMode(getIntent().getStringExtra(Constants.TAG_COMMENT_MODE)));
            inputVideoPath = getIntent().getStringExtra(Constants.TAG_VIDEO_PATH);
            Glide.with(this)
                    .load(getIntent().getStringExtra(Constants.TAG_VIDEO_THUMBANIL))
                    .error(R.drawable.video_placeholder)
                    .into(imagePreview);
            // Draft / edit: restore location from draftvideos item
            applyLocationFromIntent(getIntent());
            String hashString = serialialize(edtDescription.getHashtags()).trim();
            if (hashString.contains(",")) {
                String[] arr = hashString.split(",");
                for (int i = 0; i < arr.length; i++) {
                    oldHashList.add(arr[i]);
                }
            } else {
                oldHashList.add(hashString);
            }
        }

        hashTagAdapter = new HashTagArrayAdapter(PostVideoActivity.this, R.layout.item_post_hashtag, R.id.hashTagName);
        edtDescription.setHashtagAdapter(hashTagAdapter);
        edtDescription.setDropDownAnchor(R.id.dropDownAnchor);
        edtDescription.setDropDownVerticalOffset(AppUtils.dpToPx(PostVideoActivity.this, 35));
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        edtDescription.setThreshold(0);
        // Keep '#' outside the replace range; adapter inserts name only → "#Attack"
        edtDescription.setTokenizer(new HashtagTokenizer());
        edtDescription.setOnItemClickListener((parent, view, position, id) -> {
            // AutoCompleteTextView.performCompletion may pass a null parent ListView.
            Object raw = null;
            if (parent != null) {
                raw = parent.getItemAtPosition(position);
            } else if (hashTagAdapter != null && position >= 0 && position < hashTagAdapter.getCount()) {
                raw = hashTagAdapter.getItem(position);
            } else if (edtDescription.getAdapter() != null
                    && position >= 0 && position < edtDescription.getAdapter().getCount()) {
                raw = edtDescription.getAdapter().getItem(position);
            }
            String selectedName = null;
            if (raw instanceof PostHashTagRes.Result) {
                selectedName = ((PostHashTagRes.Result) raw).getName();
            } else if (raw != null) {
                selectedName = raw.toString();
            }
            // Run after framework completion so we can correct "#at#Attack" → "#Attack"
            final String name = selectedName;
            edtDescription.post(() -> {
                applySelectedHashtag(name);
                dismissHashtagDropdown(true);
            });
        });


        txtTitle.setText(getResources().getString(R.string.post));

        imagePreview.setOnClickListener(v -> {
            //if (!isEdit ) {
            Intent intent = new Intent(this, VideoPreviewActivity.class);
            intent.putExtra(Constants.TAG_VIDEO_PATH, inputVideoPath);
            intent.putExtra(Constants.TAG_EDIT, isEdit);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            overridePendingTransition(R.anim.anim_zoom_out, R.anim.anim_zoom_in);
            //}
        });

        save_switch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                ValueAnimator valueAnimator = ValueAnimator.ofInt(0, 4);
                valueAnimator.setRepeatCount(Animation.INFINITE);
                valueAnimator.setDuration(1000L);
                valueAnimator.addUpdateListener(animation -> {
                    // noinspection SetTextI18n
                    tvSavedFilePath.setText("Saving" + getDots((Integer) valueAnimator.getAnimatedValue(), ""));
                });
                valueAnimator.start();

                String outFileName = new SimpleDateFormat("'Post_'yyyy-MM-dd-HH-mm'.mp4'").format(new Date());
                ContentResolver resolver = getContentResolver();
                ContentValues contentValues = new ContentValues();

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    outputUri = StorageUtils.getInstance(PostVideoActivity.this).saveFileInStorageV10(inputVideoFile, outFileName, Constants.TAG_VIDEO);
                } else {
                    outputFile = StorageUtils.getInstance(PostVideoActivity.this).saveFileInStorage(inputVideoFile, Constants.TAG_VIDEO, Constants.TAG_VIDEO);
                }
                tvSavedFilePath.setText(String.format(getString(R.string.saved_to_gallery_filename), Environment.DIRECTORY_MOVIES + File.separatorChar + StorageUtils.getInstance(this).getFolderPath(Constants.TAG_VIDEO) + outFileName));
                tvSavedFilePath.setVisibility(View.VISIBLE);
                Toasty.success(this, R.string.video_saved_to_gallery).show();
                valueAnimator.cancel();
            } else {
                tvSavedFilePath.setText(null);
                tvSavedFilePath.setVisibility(View.GONE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && outputUri != null) {
                    ContentResolver contentResolver = getContentResolver();
                    /* For Android 11 (R) and above, use this snippet */
                    PendingIntent trashPendingIntent = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        trashPendingIntent = MediaStore.createTrashRequest(contentResolver, Collections.singleton(outputUri), true);
                        try {
                            startIntentSenderForResult(trashPendingIntent.getIntentSender(), 120, null, 0, 0, 0);
                        } catch (IntentSender.SendIntentException e) {
                            e.printStackTrace();
                            Timber.e("Save to gallery: failed deleting %s", outputUri.getPath());
                        }
                    } else {
                        if (contentResolver.delete(outputUri, null, null) > 0) {
                            Timber.i("Save to gallery: deleted %s", outputUri.getPath());
                        }
                    }
                } else if (outputFile != null && outputFile.exists()) {
                    outputFile.delete();
                }
            }
        });

        btnExtractAudio.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (!b && isCommercialAudio) {
                    // Commercial audio cannot be turned off
                    Toast.makeText(PostVideoActivity.this,
                            getString(R.string.commercial_audio_cannot_off),
                            Toast.LENGTH_SHORT).show();
                    btnExtractAudio.setOnCheckedChangeListener(null);
                    btnExtractAudio.setChecked(true);
                    useAudio = true;
                    btnExtractAudio.setOnCheckedChangeListener(this);
                    return;
                }
                useAudio = b;
            }
        });
        if (!isEdit && TextUtils.isEmpty(soundId)) {
            // Default ON only when extract switch is shown (not "use this sound")
            useAudio = true;
            btnExtractAudio.setChecked(true);
            btnExtractAudio.setEnabled(true);
        }

        audioCategoryLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e(TAG, "onClick: ::::::::::"+new Gson().toJson(AdminData.audioCategory) +"TEST");
                // Published video edit: no category change. New post / draft edit still open picker.
                if (!isEdit || isFromDraft) {
                    DialogAudioCategory dialogAudioCategory = new DialogAudioCategory(PostVideoActivity.this, selectedCategoryPosition);
                    dialogAudioCategory.openDialog(audioCategory, PostVideoActivity.this);
                }
            }
        });

        btnPost.setOnClickListener(v -> {
            Log.e(TAG,"BTNPOST ");
            if (NetworkReceiver.isConnected()) {
                setPostButton(false);
                App.hideKeyboardActivity(this);
                // Photo post path only — does not touch video upload
                if (isPhotoPost) {
                    if (TextUtils.isEmpty(edtDescription.getText())) {
                        edtDescription.setError(getResources().getString(R.string.txt_warning));
                        setPostButton(true);
                        return;
                    }
                    if (photoPaths == null || photoPaths.isEmpty()) {
                        Toasty.warning(this, getResources().getString(R.string.please_pick_photos));
                        setPostButton(true);
                        return;
                    }
                    createPhotoIdAndUpload(edtDescription.getText().toString(), false);
                    return;
                }
                Log.e(TAG,"BTNPOST getVideoId :  " + getVideoId +"test");
                if (!TextUtils.isEmpty(getVideoId)) {
                    if (TextUtils.isEmpty(edtDescription.getText())) {
                        edtDescription.setError(getResources().getString(R.string.txt_warning));
                        setPostButton(true);
                    } else if (audioCategoryLay.getVisibility() == View.VISIBLE && audioCategory == null
                            && (!isEdit || isFromDraft)) {
                        // Published edit: category is display-only (not sent in updateVideo)
                        txtAudioCategory.setError(getResources().getString(R.string.select_audio_category));
                        setPostButton(true);
                    } else {
                        /*if (!btnAuthorize.isChecked()) {
                            Toast.makeText(getApplicationContext(), getResources().getString(R.string.accept_author), Toast.LENGTH_LONG).show();
                            setPostButton(true);
                        } else*/
                        Log.e(TAG,"BTNPOST getVideoId :  " + getVideoId +"first else " +isEdit );
                        if (!isEdit) {
                            if (Constants.WATERMARK_ENABLED) {
                                addWaterMark(inputVideoFile);
                            } else {
                                Log.e(TAG,"BTNPOST upload :  " + getVideoId +"second else");
                                upload(edtDescription.getText().toString());
                            }
                        } else if (isFromDraft) {
                            // Profile draft → publishdraft only (does not alter updateVideo / postvideo)
                            Log.e(TAG,"BTNPOST upload :  " + getVideoId +"publishDraft");
                            publishDraftUpload(edtDescription.getText().toString());
                        } else {
                            Log.e(TAG,"BTNPOST upload :  " + getVideoId +"updateVideo");
                            updateVideo();
                        }
                    }
                } else {
                    Log.e(TAG,"BTNPOST not got videoid :  ");

                    if (!btnAuthorize.isChecked()) {
                        Toast.makeText(getApplicationContext(), getResources().getString(R.string.accept_author), Toast.LENGTH_LONG).show();
                        setPostButton(true);
                    } else {
                        Log.e(TAG,"BTNPOST not got videoid :  ");
                        getStreamName("upload");
                    }

                }
            } else {
                Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            }
        });

        // Save & Draft — separate from Post flow (does not alter postvideo / updateVideo)
        if (btnSaveDraft != null) {
            btnSaveDraft.setEnabled(true);
            btnSaveDraft.setClickable(true);
            btnSaveDraft.setOnClickListener(v -> {
                if (!NetworkReceiver.isConnected()) {
                    Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
                    return;
                }
                setPostButton(false);
                App.hideKeyboardActivity(this);
                // Photo draft: postphoto + is_draft=true (not livestreams/savedraft)
                if (isPhotoPost) {
                    if (!btnAuthorize.isChecked()) {
                        Toast.makeText(getApplicationContext(), getResources().getString(R.string.accept_author), Toast.LENGTH_LONG).show();
                        setPostButton(true);
                        return;
                    }
                    if (TextUtils.isEmpty(edtDescription.getText())) {
                        edtDescription.setError(getResources().getString(R.string.txt_warning));
                        setPostButton(true);
                        return;
                    }
                    if (photoPaths == null || photoPaths.isEmpty()) {
                        Toasty.warning(this, getResources().getString(R.string.please_pick_photos));
                        setPostButton(true);
                        return;
                    }
                    createPhotoIdAndUpload(edtDescription.getText().toString(), true);
                    return;
                }
                if (!TextUtils.isEmpty(getVideoId)) {
                    // Existing draft / video_id: update via savedraft (category optional)
                    if (TextUtils.isEmpty(edtDescription.getText())) {
                        edtDescription.setError(getResources().getString(R.string.txt_warning));
                        setPostButton(true);
                    } else {
                        saveDraftUpload(edtDescription.getText().toString());
                    }
                } else {
                    if (!btnAuthorize.isChecked()) {
                        Toast.makeText(getApplicationContext(), getResources().getString(R.string.accept_author), Toast.LENGTH_LONG).show();
                        setPostButton(true);
                    } else {
                        getStreamName("savedraft");
                    }
                }
            });
        }

       /* findViewById(R.id.who_can).setOnClickListener(v -> {
            Intent intent = new Intent(this, DynamicPrivacyActivity.class);
            intent.putExtra("data", (Serializable) privacyData);
            intent.putExtra(Constants.TAG_TITLE, getResources().getString(R.string.who_can_view));
            startActivityForResult(intent, Constants.VIDEO_PRIVACY);
            overridePendingTransition(R.anim.anim_zoom_out, R.anim.anim_zoom_in);

        });*/
        findViewById(R.id.who_can).setOnClickListener(v -> {
            PrivacyBottomSheetDialog dialog = new PrivacyBottomSheetDialog(this, privacyData, selectedModel -> {
                // Handle selected option
//                Toast.makeText(this, "Selected: " + selectedModel.getPrivacy(), Toast.LENGTH_SHORT).show();
                video_view_result.setText(selectedModel.getPrivacy());
            });
            dialog.show();
        });
     /*   findViewById(R.id.who_can_cmt).setOnClickListener(v -> {
            Intent intent = new Intent(this, DynamicPrivacyActivity.class);
            intent.putExtra("data", (Serializable) commentPrivacyData);
            intent.putExtra(Constants.TAG_TITLE, getResources().getString(R.string.who_can_cmt));
            startActivityForResult(intent, Constants.VIDEO_CMT_PRIVACY);
            overridePendingTransition(R.anim.anim_zoom_out, R.anim.anim_zoom_in);

        });*/


        //   findViewById(R.id.btnBack).setOnClickListener(v -> openReshootDialog());


        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Only while actively typing a #token (cursor after #, no space yet).
                // Normal text → no API, no dropdown.
                String activeQuery = getActiveHashtagQuery();
                if (activeQuery != null) {
                    Timber.d("afterTextChanged hashtag query: %s", activeQuery);
                    getHashTag(activeQuery);
                } else {
                    dismissHashtagDropdown(true);
                }
            }
        };

        edtDescription.addTextChangedListener(textWatcher);

        // SocialView also notifies hashtag edits; still gate on active #token.
        edtDescription.setHashtagTextChangedListener((view, text) -> {
            Timber.d("setHashtagTextChangedListener: %s", text);
            String activeQuery = getActiveHashtagQuery();
            if (activeQuery != null) {
                getHashTag(activeQuery);
            } else {
                dismissHashtagDropdown(true);
            }
        });

        edtDescription.setOnHashtagClickListener((view, text) -> {
            Timber.d("setOnHashtagClickListener: %s", text);
        });
    }

    private void findViews() {
        txtTitle = findViewById(R.id.txtTitle);
        imagePreview = findViewById(R.id.imagePreview);
        rvPhotoPreview = findViewById(R.id.rvPhotoPreview);
        txtPreview = findViewById(R.id.txtPreview);
        save_switch = findViewById(R.id.save_switch);
        btnAuthorize = findViewById(R.id.btnAuthorize);
        txtAuthorize = findViewById(R.id.txtAuthorize);
        extractLay = findViewById(R.id.extractLay);
        btnExtractAudio = findViewById(R.id.btnExtractAudio);
        edtDescription = findViewById(R.id.inputDescriptionTxt);
        txtAudioCategory = findViewById(R.id.txtAudioCategory);
        audioCategoryLay = findViewById(R.id.audioCategoryLay);
        noAudioLay = findViewById(R.id.noAudioLay);
        video_view_result = findViewById(R.id.video_view_result);
//        video_cmt_result = findViewById(R.id.video_cmt_result);
        tvSavedFilePath = findViewById(R.id.tv_savedFilePath);
        btnPost = findViewById(R.id.btnPost);
        btnSaveDraft = findViewById(R.id.btnSaveDraft);
        btnAudioCategory = findViewById(R.id.btnAudioCategory);
        arrowid = findViewById(R.id.arrowid);
        btnBack = findViewById(R.id.btnBack);
        locationLay = findViewById(R.id.locationLay);
        txtSelectedLocation = findViewById(R.id.txtSelectedLocation);
        locationArrow = findViewById(R.id.locationArrow);
        addPollLay = findViewById(R.id.addPollLay);
        txtAddPollLabel = findViewById(R.id.txtAddPollLabel);
        txtPollPreview = findViewById(R.id.txtPollPreview);
        pollArrow = findViewById(R.id.pollArrow);
        View hashtagChipLay = findViewById(R.id.hashtagChipLay);
        if (hashtagChipLay != null) {
            hashtagChipLay.setOnClickListener(v -> insertHashtagAndFetch());
        }

        androidx.activity.result.ActivityResultLauncher<Intent> checkoutPromoLauncher =
                registerForActivityResult(
                        new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
                        result -> {
                            if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                                com.app.utils.PromotionLinkManager.PromotionLink pending =
                                        com.app.utils.PromotionLinkManager.getPendingLink(PostVideoActivity.this);
                                if (pending != null) {
                                    AddYourLinksHelper.showYourLinkReadyDialog(
                                            PostVideoActivity.this,
                                            pending.getUrl(),
                                            pending.getCtaKey(),
                                            () -> {
                                                isAdsMode = getIntent() != null && getIntent().getBooleanExtra("is_ads_mode", false);
        updatePromotionLinkUI();
                                                return kotlin.Unit.INSTANCE;
                                            }
                                    );
                                } else {
                                    isAdsMode = getIntent() != null && getIntent().getBooleanExtra("is_ads_mode", false);
        updatePromotionLinkUI();
                                }
                            }
                        }
                );

        View.OnClickListener openAddLinksSheet = v -> AddYourLinksHelper.showAddLinksSheet(
                PostVideoActivity.this,
                checkoutPromoLauncher,
                (url, ctaKey) -> {
                    isAdsMode = getIntent() != null && getIntent().getBooleanExtra("is_ads_mode", false);
        updatePromotionLinkUI();
                    return kotlin.Unit.INSTANCE;
                }
        );

        View activePromotionCardLay = findViewById(R.id.activePromotionCardLay);
        if (activePromotionCardLay != null) {
            activePromotionCardLay.setOnClickListener(openAddLinksSheet);
        }
        isAdsMode = getIntent() != null && getIntent().getBooleanExtra("is_ads_mode", false);
        updatePromotionLinkUI();
        applyAppTextDirection();
        if (LocaleManager.isRtlLanguage(this)) {
            btnAudioCategory.setRotation(180);
            btnBack.setRotation(180);
            arrowid.setRotation(180);
            if (locationArrow != null) locationArrow.setRotation(180);
            if (pollArrow != null) pollArrow.setRotation(180);
        } else {
            btnAudioCategory.setRotation(0);
            btnBack.setRotation(0);
            arrowid.setRotation(0);
            if (locationArrow != null) locationArrow.setRotation(0);
            if (pollArrow != null) pollArrow.setRotation(0);
        }

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openReshootDialog();
            }
        });

        View.OnClickListener openLocation = v -> {
            Intent intent = new Intent(PostVideoActivity.this, AddLocationActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivityForResult(intent, Constants.LOCATION_PICK_REQUEST_CODE);
        };
        if (locationLay != null) locationLay.setOnClickListener(openLocation);

        // Poll row — open CreateVideoPollActivity (does not change post/draft paths)
        if (addPollLay != null) {
            addPollLay.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                openCreateVideoPoll();
            });
        }
        if (btnDeletePoll != null) {
            btnDeletePoll.setOnClickListener(v -> deleteAttachedPoll());
        }
    }

    private void initView() {
        displayHeight = AppUtils.getScreenHeight(this);
//        setKeyBoardListener();
        if (isEdit) {
            txtPreview.setVisibility(View.GONE);
            // Draft tab edit: always show Save Draft; other edit flows hide it
            if (btnSaveDraft != null) {
                btnSaveDraft.setVisibility(isFromDraft ? View.VISIBLE : View.GONE);
            }
        } else {
            txtPreview.setVisibility(View.VISIBLE);
            if (btnSaveDraft != null) btnSaveDraft.setVisibility(View.VISIBLE);
        }
        String completeString = getString(R.string.authorize_content);
        String authorized = getString(R.string.authorized);
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(completeString);
        int[] range = findAuthorizedRange(completeString, authorized);
        if (range != null) {
            int startIndex = range[0];
            int endIndex = range[1];
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(@NonNull View view) {
                    showAuthorizeDialog();
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setColor(ContextCompat.getColor(PostVideoActivity.this, R.color.colorPrimary));
                }
            };
            spannableStringBuilder.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannableStringBuilder.setSpan(new StyleSpan(Typeface.BOLD), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        txtAuthorize.setText(spannableStringBuilder);
        txtAuthorize.setMovementMethod(LinkMovementMethod.getInstance());
        txtAuthorize.setHighlightColor(Color.TRANSPARENT);
        btnAuthorize.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                //setPostButton(b);
            }
        });
    }

    private int[] findAuthorizedRange(String haystack, String needle) {
        if (TextUtils.isEmpty(haystack) || TextUtils.isEmpty(needle)) {
            return null;
        }
        int start = haystack.indexOf(needle);
        if (start >= 0) {
            return new int[]{start, start + needle.length()};
        }
        String strippedHay = stripArabicMarks(haystack);
        String strippedNeedle = stripArabicMarks(needle);
        int strippedStart = strippedHay.indexOf(strippedNeedle);
        if (strippedStart < 0) {
            return null;
        }
        int originalStart = mapStrippedIndex(haystack, strippedStart);
        int originalEnd = mapStrippedIndex(haystack, strippedStart + strippedNeedle.length());
        if (originalStart < 0 || originalEnd <= originalStart || originalEnd > haystack.length()) {
            return null;
        }
        return new int[]{originalStart, originalEnd};
    }

    private int mapStrippedIndex(String original, int strippedIndex) {
        int originalIndex = 0;
        int seen = 0;
        while (originalIndex < original.length() && seen < strippedIndex) {
            if (!isArabicMark(original.charAt(originalIndex))) {
                seen++;
            }
            originalIndex++;
        }
        return originalIndex;
    }

    private String stripArabicMarks(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!isArabicMark(c)) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private boolean isArabicMark(char c) {
        return Character.getType(c) == Character.NON_SPACING_MARK;
    }

    private void setKeyBoardListener() {
        heightProvider = new HeightProvider(this);

        heightProvider.init().setHeightListener(new HeightProvider.HeightListener() {
            @Override
            public void onHeightChanged(int height) {
                Log.d(TAG, "onHeightChanged: " + height);
                if (height > 0) {
                    dropDownHeight = displayHeight - height;
//                    edtDescription.setDropDownHeight(dropDownHeight);
                } else {
//                    edtDescription.setDropDownHeight(WRAP_CONTENT);
                    dropDownHeight = 0;
                }
            }
        });
    }

    private void setPrivacyData(String publishMode) {
        if (TextUtils.isEmpty(publishMode)) {
            privacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), true));
            privacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), false));
            privacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), false));
        } else if (publishMode.equals(getString(R.string.every_one))) {
            privacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), true));
            privacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), false));
            privacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), false));
        } else if (publishMode.equals(getString(R.string.fans))) {
            privacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), false));
            privacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), true));
            privacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), false));
        } else {
            privacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), false));
            privacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), false));
            privacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), true));
        }
    }
    private void setCommentPrivacyData(String publishMode) {
        if (TextUtils.isEmpty(publishMode)) {
            commentPrivacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), true));
            commentPrivacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), false));
            commentPrivacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), false));
        } else if (publishMode.equals(getString(R.string.every_one))) {
            commentPrivacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), true));
            commentPrivacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), false));
            commentPrivacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), false));
        } else if (publishMode.equals(getString(R.string.fans))) {
            commentPrivacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), false));
            commentPrivacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), true));
            commentPrivacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), false));
        } else {
            commentPrivacyData.add(0, new VideoPrivacyModel(getString(R.string.every_one), false));
            commentPrivacyData.add(1, new VideoPrivacyModel(getString(R.string.fans), false));
            commentPrivacyData.add(2, new VideoPrivacyModel(getString(R.string.only_me), true));
        }
    }

    private void showAuthorizeDialog() {
        final Dialog dialog = new Dialog(PostVideoActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.default_popup);
        dialog.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels * 90 / 100, WRAP_CONTENT);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        TextView title = dialog.findViewById(R.id.title);
        TextView txtDescription = dialog.findViewById(R.id.txtDescription);
        TextView yes = dialog.findViewById(R.id.yes);
        TextView no = dialog.findViewById(R.id.no);
        yes.setText(getString(R.string.confirm));
        title.setText(getString(R.string.confirm_ownership));
        txtDescription.setVisibility(View.VISIBLE);
        no.setVisibility(View.GONE);

        if (LocaleManager.isRTL()) {
            txtDescription.setText(getString(R.string.auth_text));
        }else{
            txtDescription.setText(AdminData.postAuthorizeMessage);
        }


        yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void setPostButton(boolean enable) {
        btnPost.setEnabled(enable);
        if (btnSaveDraft != null) btnSaveDraft.setEnabled(enable);
    }

    /** Photo-only UI: mixer As photos or profile photo draft. */
    private void setupPhotoPostUi() {
        soundId = getIntent().getStringExtra(Constants.TAG_SOUND_ID);
        soundUrl = getIntent().getStringExtra(Constants.TAG_SOUND_URL);
        isCommercialAudio = getIntent().getBooleanExtra(Constants.TAG_COMMERCIAL_AUDIO, false);
        gettype = Constants.TAG_PHOTO;
        getHashTag = getIntent().getStringExtra(Constants.TAG_SELECT_HASH_TAG);
        // Draft / edit description
        String draftDesc = getIntent().getStringExtra(Constants.TAG_DESCRIPTION);
        // Photo post only — do not change video describe_your_video hint
        edtDescription.setHint(R.string.describe_your_photo);
        if (!TextUtils.isEmpty(draftDesc)) {
            edtDescription.setText(draftDesc);
        } else if (getHashTag != null) {
            tagged_user_name = getHashTag;
            edtDescription.setText("#" + tagged_user_name);
        }
        if (TextUtils.isEmpty(edtDescription.getText())) {
            edtDescription.requestFocus();
        }
        // Draft category
        if (getIntent().hasExtra(Constants.TAG_AUDIOCATEGORY)) {
            audioCategory = normalizeAudioCategoryId(getIntent().getStringExtra(Constants.TAG_AUDIOCATEGORY));
        }
        String categoryName = getIntent().getStringExtra(Constants.TAG_AUDIO_CATEGORY_NAME);
        if (!TextUtils.isEmpty(categoryName) && txtAudioCategory != null) {
            txtAudioCategory.setText(categoryName);
        } else if (!TextUtils.isEmpty(audioCategory) && txtAudioCategory != null) {
            String resolvedName = resolveAudioCategoryName(audioCategory);
            if (!TextUtils.isEmpty(resolvedName)) {
                txtAudioCategory.setText(resolvedName);
            }
        }
        syncSelectedCategoryPosition(audioCategory);
        if (getIntent().hasExtra(Constants.TAG_USE_AUDIO)) {
            useAudio = getIntent().getBooleanExtra(Constants.TAG_USE_AUDIO, false);
        }
        if (imagePreview != null) imagePreview.setVisibility(View.GONE);
        if (txtPreview != null) txtPreview.setVisibility(View.GONE);
        if (btnSaveDraft != null) btnSaveDraft.setVisibility(View.VISIBLE);
        // Always show category; hide Use audio when no sound
        if (extractLay != null) extractLay.setVisibility(View.VISIBLE);
        if (audioCategoryLay != null) audioCategoryLay.setVisibility(View.VISIBLE);
        if (!TextUtils.isEmpty(soundId)) {
            if (btnExtractAudio != null) {
                btnExtractAudio.setVisibility(View.VISIBLE);
                btnExtractAudio.setChecked(true);
            }
            useAudio = true;
        } else {
            if (btnExtractAudio != null) btnExtractAudio.setVisibility(View.GONE);
            if (!getIntent().hasExtra(Constants.TAG_USE_AUDIO)) {
                useAudio = false;
            }
        }
        if (rvPhotoPreview != null) {
            rvPhotoPreview.setVisibility(View.VISIBLE);
            rvPhotoPreview.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvPhotoPreview.setAdapter(new PhotoPreviewAdapter(photoPaths));
        }
        if (!photoPaths.isEmpty()) {
            String first = photoPaths.get(0);
            try {
                if (first.startsWith("http://") || first.startsWith("https://")) {
                    Glide.with(this).asBitmap().load(first)
                            .into(new com.bumptech.glide.request.target.CustomTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull Bitmap resource,
                                                            @Nullable com.bumptech.glide.request.transition.Transition<? super Bitmap> transition) {
                                    thumbBitmap = resource;
                                }

                                @Override
                                public void onLoadCleared(@Nullable android.graphics.drawable.Drawable placeholder) {
                                }
                            });
                } else {
                    thumbBitmap = BitmapFactory.decodeFile(first);
                }
            } catch (Exception ignored) {
            }
        }
        // Photo draft edit: restore location from draftvideos (location / lat / long)
        applyLocationFromIntent(getIntent());
        // Photo draft edit: restore poll preview (does not alter video draft / new post)
        restorePhotoDraftPollIfNeeded();
    }

    /**
     * Photo draft only — fetch saved poll via polls/pollresults and show on Add Poll row.
     * Video drafts / new posts are untouched.
     */
    private void restorePhotoDraftPollIfNeeded() {
        if (!isPhotoPost || (!isEdit && !isFromDraft)) return;
        if (!TextUtils.isEmpty(attachedPollId)) return;
        if (!NetworkReceiver.isConnected() || TextUtils.isEmpty(GetSet.getUserId())) return;

        // Draft photo poll: stream_name + user_id only (no video_id)
        final String streamName = !TextUtils.isEmpty(photoId) ? photoId : null;
        if (TextUtils.isEmpty(streamName)) return;

        PollResultsRequest body = new PollResultsRequest(
                GetSet.getUserId(),
                null,
                null,
                streamName
        );
        apiInterface.pollResults(body).enqueue(new Callback<PollResultsResponse>() {
            @Override
            public void onResponse(@NotNull Call<PollResultsResponse> call,
                                   @NotNull Response<PollResultsResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                PollResultsResponse res = response.body();
                if (!response.isSuccessful() || res == null
                        || !Constants.TAG_TRUE.equalsIgnoreCase(String.valueOf(res.getStatus()))
                        || res.getResult() == null || res.getResult().isEmpty()) {
                    return;
                }
                PollResult poll = res.getResult().get(0);
                if (poll == null || TextUtils.isEmpty(poll.getPollId())) return;
                ArrayList<String> optionTexts = new ArrayList<>();
                if (poll.getOptions() != null) {
                    for (PollOption opt : poll.getOptions()) {
                        if (opt != null && !TextUtils.isEmpty(opt.getText())) {
                            optionTexts.add(opt.getText());
                        }
                    }
                }
                applyPollAttached(poll.getPollId(), poll.getQuestion(), optionTexts);
            }

            @Override
            public void onFailure(@NotNull Call<PollResultsResponse> call, @NotNull Throwable t) {
                // Silent — draft edit still usable without poll preview
                Log.e(TAG, "restorePhotoDraftPollIfNeeded failed", t);
            }
        });
    }

    private class PhotoPreviewAdapter extends RecyclerView.Adapter<PhotoPreviewAdapter.VH> {
        private final List<String> paths;

        PhotoPreviewAdapter(List<String> paths) {
            this.paths = paths != null ? paths : new ArrayList<>();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_post_photo_preview, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            String path = paths.get(position);
            Object model = (path != null && (path.startsWith("http://") || path.startsWith("https://")))
                    ? path : new File(path);
            Glide.with(holder.iv)
                    .load(model)
                    .centerCrop()
                    .placeholder(R.drawable.bg_phone_notch)
                    .into(holder.iv);
        }

        @Override
        public int getItemCount() {
            return paths.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final ShapeableImageView iv;

            VH(@NonNull View itemView) {
                super(itemView);
                iv = itemView.findViewById(R.id.ivPhoto);
            }
        }
    }

    /** Local path or remote draft URL → JPEG file for multipart images. */
    @Nullable
    private File resolvePhotoFileForUpload(@NonNull String pathOrUrl, int index) {
        if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")) {
            File downloaded = downloadUrlToCache(pathOrUrl, index);
            if (downloaded == null) return null;
            File jpeg = prepareJpegForPhotoUpload(downloaded, index);
            if (jpeg != null && jpeg != downloaded) {
                //noinspection ResultOfMethodCallIgnored
                downloaded.delete();
            }
            return jpeg != null ? jpeg : downloaded;
        }
        return prepareJpegForPhotoUpload(new File(pathOrUrl), index);
    }

    @Nullable
    private File downloadUrlToCache(@NonNull String url, int index) {
        java.io.InputStream in = null;
        FileOutputStream out = null;
        try {
            java.net.HttpURLConnection conn =
                    (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(30000);
            conn.setInstanceFollowRedirects(true);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                Log.e(TAG, "downloadUrlToCache HTTP " + code + " for " + url);
                return null;
            }
            String ext = ".jpg";
            String lower = url.toLowerCase(Locale.US);
            if (lower.contains(".png")) ext = ".png";
            else if (lower.contains(".webp")) ext = ".webp";
            File dest = new File(getCacheDir(),
                    "draft_dl_" + index + "_" + System.currentTimeMillis() + ext);
            in = conn.getInputStream();
            out = new FileOutputStream(dest);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.flush();
            return dest.length() > 0 ? dest : null;
        } catch (Exception e) {
            Log.e(TAG, "downloadUrlToCache: " + e.getMessage(), e);
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Exception ignored) {
            }
            try {
                if (out != null) out.close();
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Re-encode gallery/cache file to JPEG so postphoto accepts it
     * (avoids "Invalid image type" for HEIC / webp / extension-less tempfile).
     */
    @Nullable
    private File prepareJpegForPhotoUpload(@NonNull File source, int index) {
        Bitmap bitmap = null;
        FileOutputStream fos = null;
        try {
            bitmap = BitmapFactory.decodeFile(source.getAbsolutePath());
            if (bitmap == null) {
                // Already a valid jpeg/png with extension — send as-is with forced .jpg name copy
                String n = source.getName().toLowerCase(Locale.US);
                if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png")) {
                    return source;
                }
                return null;
            }
            File out = new File(getCacheDir(),
                    "upload_photo_" + index + "_" + System.currentTimeMillis() + ".jpg");
            fos = new FileOutputStream(out);
            boolean ok = bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            if (!ok || out.length() <= 0) {
                //noinspection ResultOfMethodCallIgnored
                out.delete();
                return null;
            }
            return out;
        } catch (Exception e) {
            Log.e(TAG, "prepareJpegForPhotoUpload: " + e.getMessage(), e);
            return null;
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    /** createphotoid → postphoto (photo posts / photo drafts). */
    private void createPhotoIdAndUpload(String des, boolean asDraft) {
        if (!NetworkReceiver.isConnected()) {
            setPostButton(true);
            return;
        }
        // Reuse existing photo_id when updating a draft
        if (!TextUtils.isEmpty(photoId)) {
            uploadPhotoPost(des, asDraft);
            return;
        }
        HashMap<String, String> body = new HashMap<>();
        body.put(Constants.TAG_USER_ID, GetSet.getUserId() != null ? GetSet.getUserId() : "");
        apiInterface.createPhotoId(body).enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<HashMap<String, String>> call,
                                   @NotNull Response<HashMap<String, String>> response) {
                HashMap<String, String> map = response.body();
                if (!response.isSuccessful() || map == null
                        || !Constants.TAG_TRUE.equals(map.get(Constants.TAG_STATUS))) {
                    setPostButton(true);
                    Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                    return;
                }
                photoId = map.get(Constants.TAG_PHOTO_ID);
                if (TextUtils.isEmpty(photoId)) {
                    photoId = map.get("video_id");
                }
                getVideoId = photoId;
                if (TextUtils.isEmpty(photoId)) {
                    setPostButton(true);
                    Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                    return;
                }
                uploadPhotoPost(des, asDraft);
            }

            @Override
            public void onFailure(@NotNull Call<HashMap<String, String>> call, @NotNull Throwable t) {
                setPostButton(true);
                Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
            }
        });
    }

    /**
     * POST livestreams/postphoto — normal post or draft (is_draft=true, mode=private).
     * Video drafts stay on livestreams/savedraft; do not mix the two.
     */
    private void uploadPhotoPost(String des, boolean asDraft) {
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_uploading_progress, null);
        uploadingDialog = new BottomSheetDialog(this, R.style.reshootBottomDialog);
        uploadingDialog.getBehavior().setHideable(false);
        uploadingDialog.setContentView(sheetView);
        txtpercentage = sheetView.findViewById(R.id.percentage);
        uploadingProgress = sheetView.findViewById(R.id.progress_bar);
        uploadingImagePreview = sheetView.findViewById(R.id.uploadingImagePreview);
        if (thumbBitmap != null && uploadingImagePreview != null) {
            uploadingImagePreview.setImageBitmap(thumbBitmap);
        }
        uploadingProgress.setProgress(0);
        uploadingProgress.setMax(100);
        txtpercentage.setText("0");
        uploadingDialog.show();
        uploadingDialog.setOnKeyListener((v, keyCode, event) -> keyCode == KeyEvent.KEYCODE_BACK);

        // Draft: always private + is_draft=true; publish draft uses mode from UI
        if (asDraft) {
            postViewMode = "private";
        } else {
            postViewMode = getApiPublishMode(video_view_result.getText().toString());
        }
        // Toggle = other purpose only. Home feed still needs selected music (same as video post:
        // always send sound_id when present; use_audio reflects the extract toggle).
        final boolean sendUseAudio = useAudio;
        final String finalDes = des;
        final String finalMode = postViewMode;
        final String finalPhotoId = photoId;
        final String finalSoundId = soundId;
        final String finalAudioCategory = audioCategory;
        final String loc = getSelectedLocationParam();
        final String lat = getSelectedLatParam();
        final String lon = getSelectedLonParam();
        final ArrayList<String> pathsCopy = new ArrayList<>(photoPaths);

        // Download/re-encode off main thread (draft URLs can take time)
        new Thread(() -> {
            List<MultipartBody.Part> imageParts = new ArrayList<>();
            for (int i = 0; i < pathsCopy.size() && i < 20; i++) {
                String pathOrUrl = pathsCopy.get(i);
                if (TextUtils.isEmpty(pathOrUrl)) continue;
                File jpeg = resolvePhotoFileForUpload(pathOrUrl, i);
                if (jpeg == null || !jpeg.exists()) {
                    Log.e(TAG, "skip invalid image: " + pathOrUrl);
                    continue;
                }
                RequestBody fileBody = RequestBody.create(jpeg, MediaType.parse("image/jpeg"));
                imageParts.add(MultipartBody.Part.createFormData(
                        "images", "photo_" + i + ".jpg", fileBody));
                Log.e(TAG, "photo part[" + i + "]: " + jpeg.getName()
                        + " size=" + jpeg.length() + " mime=image/jpeg");
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (imageParts.isEmpty()) {
                    dismissUploadDialog();
                    setPostButton(true);
                    Toasty.warning(this, getResources().getString(R.string.please_pick_photos));
                    return;
                }
                Map<String, RequestBody> partMap = new HashMap<>();
                partMap.put("user_id", RequestBody.create(GetSet.getUserId(), MediaType.parse("text/plain")));
                partMap.put("photo_id", RequestBody.create(finalPhotoId != null ? finalPhotoId : "", MediaType.parse("text/plain")));
                partMap.put("mode", RequestBody.create(finalMode != null ? finalMode : "public", MediaType.parse("text/plain")));
                partMap.put("description", RequestBody.create(finalDes != null ? finalDes : "", MediaType.parse("text/plain")));
                partMap.put("slide_duration", RequestBody.create("3", MediaType.parse("text/plain")));
                partMap.put("use_audio", RequestBody.create(String.valueOf(sendUseAudio), MediaType.parse("text/plain")));
                if (asDraft) {
                    partMap.put("is_draft", RequestBody.create("true", MediaType.parse("text/plain")));
                } else if (isFromDraft) {
                    partMap.put("is_draft", RequestBody.create("false", MediaType.parse("text/plain")));
                }
                // Always attach selected soundtrack so homepage can play it (toggle does not gate this)
                if (!TextUtils.isEmpty(finalSoundId)) {
                    partMap.put("sound_id", RequestBody.create(finalSoundId, MediaType.parse("text/plain")));
                }
                if (!TextUtils.isEmpty(finalAudioCategory)) {
                    partMap.put("audio_category", RequestBody.create(finalAudioCategory, MediaType.parse("text/plain")));
                }
                partMap.put("location", RequestBody.create(loc, MediaType.parse("text/plain")));
                partMap.put("lat", RequestBody.create(lat, MediaType.parse("text/plain")));
                partMap.put("long", RequestBody.create(lon, MediaType.parse("text/plain")));

                HashMap<String, String> photoParamsLog = new HashMap<>();
                photoParamsLog.put("slide_duration", "3");
                photoParamsLog.put("is_draft", asDraft ? "true" : (isFromDraft ? "false" : "omit"));
                photoParamsLog.put("audio_category", finalAudioCategory != null ? finalAudioCategory : "");
                photoParamsLog.put("user_id", GetSet.getUserId());
                photoParamsLog.put("use_audio", String.valueOf(sendUseAudio));
                photoParamsLog.put("sound_id", finalSoundId != null ? finalSoundId : "");
                photoParamsLog.put("mode", finalMode);
                photoParamsLog.put("description", finalDes != null ? finalDes : "");
                photoParamsLog.put("photo_id", finalPhotoId);
                photoParamsLog.put("image_count", String.valueOf(imageParts.size()));
                Log.e(TAG, "PHOTO REQUEST : " + new Gson().toJson(photoParamsLog));

                if (uploadingProgress != null) {
                    uploadingProgress.setProgress(30);
                    txtpercentage.setText("30 %");
                }

                apiInterface.postPhoto(imageParts, partMap).enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(@NotNull Call<Map<String, String>> call,
                                           @NotNull Response<Map<String, String>> response) {
                        Log.e(TAG, "photo response status: " + response.code()
                                + " body: " + (response.body() != null
                                ? new Gson().toJson(response.body()) : "null"));
                        dismissUploadDialog();
                        if (response.isSuccessful() && response.body() != null
                                && Constants.TAG_TRUE.equals(response.body().get(Constants.TAG_STATUS))) {
                            com.app.utils.PromotionLinkManager.attachPendingLinkToVideo(PostVideoActivity.this, finalPhotoId);
                            if (uploadingProgress != null) {
                                uploadingProgress.setProgress(100);
                                txtpercentage.setText("100 %");
                            }
                            if (asDraft) {
                                uploadDraftCoverThenMain();
                            } else {
                                Toasty.success(PostVideoActivity.this,
                                        getResources().getString(R.string.posted_successfully),
                                        Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(PostVideoActivity.this, MainActivity.class);
                                intent.putExtra(Constants.TAG_FROM, Constants.TAG_HOME);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                startActivity(intent);
                                finish();
                            }
                        } else {
                            setPostButton(true);
                            Toasty.warning(PostVideoActivity.this,
                                    getResources().getString(R.string.something_went_wrong));
                        }
                    }

                    @Override
                    public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                        dismissUploadDialog();
                        setPostButton(true);
                        Toasty.warning(PostVideoActivity.this,
                                getResources().getString(R.string.something_went_wrong));
                    }
                });
            });
        }).start();
    }

    private void getStreamName(String uploading) {
        if (NetworkReceiver.isConnected()) {
            Call<HashMap<String, String>> call = apiInterface.getStreamName(GetSet.getUserId());
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<HashMap<String, String>> call, @NotNull Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        Timber.tag(TAG).d("getStreamName: %s", App.getGsonPrettyInstance().toJson(response.body()));
                        HashMap<String, String> map = response.body();
                       // if (Objects.requireNonNull(Objects.requireNonNull(map).get(Constants.TAG_STATUS)).equals(Constants.TAG_TRUE)) {
                        if (Constants.TAG_TRUE.equals(map.get(Constants.TAG_STATUS))) {
                            getVideoId = map.get("video_id");

                            // Sometimes bitmap null so implement manuval delay
                            Log.e(TAG,"uploading : " + uploading +"," +getVideoId) ;
                            if (uploading.equalsIgnoreCase("upload")) {
                                if (TextUtils.isEmpty(edtDescription.getText())) {
                                    setPostButton(true);
                                    edtDescription.setError(getResources().getString(R.string.txt_warning));
                                } else if (extractLay.getVisibility() == View.VISIBLE && audioCategoryLay.getVisibility() == View.VISIBLE && audioCategory == null) {
                                    Log.e(TAG,"uploading audioCategoryLay: " + audioCategoryLay +"") ;
                                    setPostButton(true);
                                    txtAudioCategory.setError(getResources().getString(R.string.select_audio_category));
                                } else {
                                    Log.e(TAG,"addWaterMark : " + Constants.WATERMARK_ENABLED);
                                    if (Constants.WATERMARK_ENABLED) {
                                        addWaterMark(inputVideoFile);
                                    } else {
                                        Log.e(TAG,"upload function calling : " );
                                        upload(edtDescription.getText().toString());
                                    }
                                }
                            } else if ("savedraft".equalsIgnoreCase(uploading)) {
                                // Save draft: audio category is optional
                                if (TextUtils.isEmpty(edtDescription.getText())) {
                                    setPostButton(true);
                                    edtDescription.setError(getResources().getString(R.string.txt_warning));
                                } else {
                                    saveDraftUpload(edtDescription.getText().toString());
                                }
                            } else {
                                setPostButton(true);
                                //upload(inputDescriptionTxt.getText().toString());
                                dismimssProgressDialog();
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    Timber.tag(TAG).e("getStreamName: %s", t.getMessage());
                    setPostButton(true);
                    dismimssProgressDialog();
                }
            });
        } else {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            dismimssProgressDialog();
            setPostButton(true);
        }
    }

    /*public void copyFile(File source, File destination) throws IOException {
        try {
            FileUtils.copy(new FileInputStream(source), new FileOutputStream(destination));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }*/

    /*private void copyFile(String inputPath, String inputFileName, String outputPath) {

        InputStream in;
        OutputStream out;
        try {

            //create output directory if it doesn't exist
            File dir = new File(outputPath);
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }

            in = new FileInputStream(inputPath + "/" + inputFileName);
            out = new FileOutputStream(outputPath + "/" + inputFileName);

            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            in.close();

            // write the output file (You have now copied the file)

            Timber.d("copyFile: %s", outputPath + "/" + inputFileName);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage() != null) {
                Timber.d("ex: %s", e.getMessage());
            }
        }
    }*/


    private String serialialize(List<String> hashtags) {
//        Timber.d("getHashTags: %s", new Gson().toJson(hashtags));
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < hashtags.size(); i++) {
            builder.append(hashtags.get(i));
            if (i < hashtags.size() - 1) builder.append(",");
        }
        Timber.d("serialialize: %s", builder.toString());
        return builder.toString();
    }


    /** Force description / hashtag UI to follow app language, not device system RTL. */
    private void applyAppTextDirection() {
        boolean rtl = LocaleManager.isRtlLanguage(this);
        int layoutDir = rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
        int textDir = rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR;
        View parentLay = findViewById(R.id.parentLay);
        if (parentLay != null) parentLay.setLayoutDirection(layoutDir);
        View dropDownAnchor = findViewById(R.id.dropDownAnchor);
        if (dropDownAnchor != null) {
            dropDownAnchor.setLayoutDirection(layoutDir);
            dropDownAnchor.setTextDirection(textDir);
        }
        View hashtagChip = findViewById(R.id.hashtagChipLay);
        if (hashtagChip != null) {
            hashtagChip.setLayoutDirection(layoutDir);
            hashtagChip.setTextDirection(textDir);
            if (hashtagChip instanceof TextView) {
                ((TextView) hashtagChip).setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                ((TextView) hashtagChip).setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            }
        }
        if (extractLay != null) {
            extractLay.setLayoutDirection(layoutDir);
            extractLay.setTextDirection(textDir);
        }
        if (btnExtractAudio != null) {
            // Arabic: toggle on start (left); English: toggle on end (right)
            btnExtractAudio.setLayoutDirection(layoutDir);
            btnExtractAudio.setTextDirection(textDir);
            btnExtractAudio.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        }
        if (audioCategoryLay != null) {
            audioCategoryLay.setLayoutDirection(layoutDir);
            audioCategoryLay.setTextDirection(textDir);
        }
        if (txtAudioCategory != null) {
            txtAudioCategory.setLayoutDirection(layoutDir);
            txtAudioCategory.setTextDirection(textDir);
            txtAudioCategory.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        }
        if (edtDescription != null) {
            edtDescription.setLayoutDirection(layoutDir);
            edtDescription.setTextDirection(textDir);
            edtDescription.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            edtDescription.setGravity(android.view.Gravity.START | android.view.Gravity.TOP);
        }
    }

    /**
     * Active hashtag query only when the cursor is inside a live #token
     * (e.g. "#Go|" or "#|"). Returns null for normal text / completed hashtags.
     */
    @Nullable
    private String getActiveHashtagQuery() {
        if (edtDescription == null) return null;
        Editable editable = edtDescription.getText();
        if (editable == null) return null;
        String s = editable.toString();
        int cursor = edtDescription.getSelectionStart();
        if (cursor < 0) cursor = s.length();
        if (cursor > s.length()) cursor = s.length();

        int hashIndex = -1;
        for (int i = cursor - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (c == '#') {
                hashIndex = i;
                break;
            }
            if (Character.isWhitespace(c)) {
                return null;
            }
        }
        if (hashIndex < 0) return null;
        // Require start-of-text or whitespace before '#' so "a#b" does not trigger.
        if (hashIndex > 0 && !Character.isWhitespace(s.charAt(hashIndex - 1))) {
            return null;
        }
        return s.substring(hashIndex + 1, cursor);
    }

    private boolean isTypingHashtag() {
        return getActiveHashtagQuery() != null;
    }

    private void dismissHashtagDropdown(boolean clearAdapter) {
        if (hashtagCall != null) {
            hashtagCall.cancel();
            hashtagCall = null;
        }
        hashtagRequestSeq++;
        if (edtDescription == null) return;
        if (edtDescription.isPopupShowing()) {
            edtDescription.dismissDropDown();
        }
        if (clearAdapter && hashTagAdapter != null) {
            hashTagAdapter.clear();
            hashTagAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Ensures selecting a suggestion replaces the current "#partial" with "#Name ",
     * fixing bad completions like "#at#Attack" → "#Attack".
     * Keeps all earlier text intact ("#Good haii " stays).
     */
    private void applySelectedHashtag(@Nullable String rawName) {
        if (edtDescription == null || TextUtils.isEmpty(rawName)) return;
        String name = rawName.trim();
        if (name.startsWith("#")) {
            name = name.substring(1).trim();
        }
        if (name.isEmpty()) return;

        Editable editable = edtDescription.getText();
        if (editable == null) return;
        String text = editable.toString();
        int cursor = edtDescription.getSelectionStart();
        if (cursor < 0 || cursor > text.length()) {
            cursor = text.length();
        }

        // Skip trailing space added by terminateToken
        int end = cursor;
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) {
            end--;
        }

        // Current word (may be "#at#Attack" after a bad append)
        int start = end;
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }
        if (start >= end || text.charAt(start) != '#') {
            return;
        }

        String desired = "#" + name + " ";
        String currentWord = text.substring(start, Math.min(cursor, text.length()));
        String normalized = currentWord.replaceAll("\\s+$", "");
        if (("#" + name).equalsIgnoreCase(normalized)) {
            // Already correct — just ensure trailing space / caret
            editable.replace(start, cursor, desired);
            edtDescription.setSelection(start + desired.length());
            return;
        }

        // "#at#Attack" / "#g#Good" / "#at" → "#Attack" / "#Good"
        editable.replace(start, cursor, desired);
        edtDescription.setSelection(start + desired.length());
    }

    /**
     * Tokenizer: keep '#' fixed, replace only the partial word after it.
     * "#at|" + "Attack" → "#Attack "
     */
    private static final class HashtagTokenizer implements MultiAutoCompleteTextView.Tokenizer {
        @Override
        public int findTokenStart(CharSequence text, int cursor) {
            int i = cursor;
            while (i > 0 && !Character.isWhitespace(text.charAt(i - 1))) {
                i--;
            }
            if (i < cursor && text.charAt(i) == '#') {
                return i + 1; // keep '#'
            }
            return cursor;
        }

        @Override
        public int findTokenEnd(CharSequence text, int cursor) {
            int i = cursor;
            int len = text.length();
            while (i < len && !Character.isWhitespace(text.charAt(i)) && text.charAt(i) != '#') {
                i++;
            }
            return i;
        }

        @Override
        public CharSequence terminateToken(CharSequence text) {
            if (text.length() > 0 && text.charAt(text.length() - 1) == ' ') {
                return text;
            }
            if (text instanceof Spanned) {
                SpannableString sp = new SpannableString(text + " ");
                TextUtils.copySpansFrom((Spanned) text, 0, text.length(), Object.class, sp, 0);
                return sp;
            }
            return text + " ";
        }
    }

    /** Inserts # into description (like typing) and loads hashtag suggestions. */
    private void insertHashtagAndFetch() {
        if (edtDescription == null) return;
        applyAppTextDirection();
        Editable editable = edtDescription.getText();
        String current = editable != null ? editable.toString() : "";
        int cursor = edtDescription.getSelectionStart();
        if (cursor < 0 || cursor > current.length()) {
            cursor = current.length();
        }
        String insert;
        if (current.isEmpty() || cursor == 0) {
            insert = "#";
        } else {
            char before = current.charAt(cursor - 1);
            insert = (Character.isWhitespace(before) || before == '#') ? "#" : " #";
            if (before == '#') {
                // Already have # at cursor — just refresh suggestions
                edtDescription.requestFocus();
                getHashTag("");
                return;
            }
        }
        edtDescription.getText().insert(cursor, insert);
        applyAppTextDirection();
        edtDescription.setSelection(cursor + insert.length());
        edtDescription.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(edtDescription, InputMethodManager.SHOW_IMPLICIT);
        }
        // TextWatcher will call getHashTag once # is active.
    }

    public void getHashTag(String tag) {
        // Never search / show dropdown unless a #token is currently being typed.
        if (!isTypingHashtag()) {
            dismissHashtagDropdown(true);
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        if (tag == null) tag = "";
        tag = tag.replace("#", "");

        if (hashtagCall != null) {
            hashtagCall.cancel();
        }
        final int requestId = ++hashtagRequestSeq;

        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("type", Constants.TAG_SEARCH);
        map.put("search_key", tag);

        Timber.d("getHashTag: %s", App.getGsonPrettyInstance().toJson(map));
        hashtagCall = apiInterface.getPostHashTags(map);

        hashtagCall.enqueue(new Callback<PostHashTagRes>() {
            @Override
            public void onResponse(@NotNull Call<PostHashTagRes> call, @NotNull Response<PostHashTagRes> response) {
                if (requestId != hashtagRequestSeq) return;
                if (isFinishing() || isDestroyed()) return;
                // User may have left the #token while the request was in flight.
                if (!isTypingHashtag()) {
                    dismissHashtagDropdown(true);
                    return;
                }
                try {
                    PostHashTagRes data = response.body();
                    if (data == null || !Constants.TAG_TRUE.equals(data.getStatus())) {
                        dismissHashtagDropdown(true);
                        return;
                    }

                    Timber.d("onResponse: %s", App.getGsonPrettyInstance().toJson(data.getResult()));

                    hashTagAdapter.clear();
                    if (data.getResult() != null) {
                        hashTagAdapter.addAll(data.getResult());
                    }
                    hashTagAdapter.notifyDataSetChanged();

                    if (edtDescription.getAdapter() != hashTagAdapter) {
                        edtDescription.setAdapter(hashTagAdapter);
                    }
                    int count = data.getResult() != null ? data.getResult().size() : 0;
                    if (count > 0 && isTypingHashtag()) {
                        int rowPx = AppUtils.dpToPx(PostVideoActivity.this, 48);
                        edtDescription.setDropDownHeight(Math.min(count, 5) * rowPx);
                        edtDescription.post(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            if (!isTypingHashtag()) {
                                dismissHashtagDropdown(true);
                                return;
                            }
                            if (edtDescription.isFocused() && hashTagAdapter.getCount() > 0) {
                                edtDescription.showDropDown();
                            }
                        });
                    } else {
                        dismissHashtagDropdown(false);
                    }
                } catch (Exception e) {
                    Timber.d("onResponse:error %s", e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<PostHashTagRes> call, Throwable t) {
                if (call.isCanceled()) return;
                if (requestId != hashtagRequestSeq) return;
            }
        });
    }

    private void openReshootDialog() {

        View reShoot_sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_reshoot, null);
        reShootDialog = new BottomSheetDialog(this, R.style.reshootBottomDialog); // Style here
        reShootDialog.setContentView(reShoot_sheetView);
        reShootDialog.getBehavior().setHideable(false);

        TextView textView = reShoot_sheetView.findViewById(R.id.title);
        TextView txtReshoot = reShoot_sheetView.findViewById(R.id.reshoot);

        textView.setText(R.string.alert_close_this_video);

        if (isEdit) {
            txtReshoot.setVisibility(View.GONE);
        }
        txtReshoot.setOnClickListener(v -> {
            reShootDialog.dismiss();
            Intent intent = new Intent();
            // Reshoot: do not forward prior sound — user can pick new audio on trim.
            // Old sound-selected camera/trim flows remain unchanged (only when sound is passed in).
            intent.putExtra("reshoot", true);
            intent.putExtra("clear_sound", true);
            setResult(RESULT_CANCELED, intent);
            finish();
        });

        reShoot_sheetView.findViewById(R.id.txtcancel).setOnClickListener(v -> reShootDialog.dismiss());

        // Exit always opens MainActivity (Home) — not the same as Reshoot
        reShoot_sheetView.findViewById(R.id.exit).setOnClickListener(v -> {
            reShootDialog.dismiss();
            Intent intent = new Intent(PostVideoActivity.this, MainActivity.class);
            intent.putExtra(Constants.TAG_FROM, Constants.TAG_HOME);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        if (reShootDialog != null) reShootDialog.show();
    }

    private void addWaterMark(File inputVideoFile) {
        final File outputFile = StorageUtils.getInstance(this).getTempFile(this, System.currentTimeMillis() + Utility.VIDEO_FORMAT);
        List<String> command = new ArrayList<>();
        command.add("-i");
        command.add(inputVideoFile.getAbsolutePath());
        String watermarkUrl = "https://products.hitasoft.in/fundooUpdate/public/video/convert/30_1660805034text_logo.png";
        command.add("-i");
        command.add(watermarkUrl);
        command.add("-filter_complex");
        command.add("[1][0]scale2ref=w=oh*mdar:h=ih*0.07[logo][video];[logo]format=argb,colorchannelmixer=aa=0.4[logo transparent];[video][logo transparent]overlay=main_w-overlay_w-5:main_h-overlay_h-5:format=auto,format=yuv420p");
        command.add("-async");
        command.add("1");
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        Timber.tag(TAG).d("addWatermark: %s", Arrays.toString(command.toArray()));

        String[] commandArray = command.toArray(new String[0]);
        FFmpegKit.executeAsync(String.join(" ", commandArray), session -> {
            final int returnCode = session.getReturnCode().getValue();
            Timber.tag(TAG).d("addWatermark: %s, %s", session.getSessionId(), returnCode);

            if (ReturnCode.isSuccess(session.getReturnCode())) {
                // Execution was successful
                new Handler(Looper.getMainLooper()).post(() ->
                        upload(edtDescription.getText().toString())
                );
            } else {
                // Execution failed
                Timber.tag(TAG).e("FFmpeg execution failed with state %s and returnCode %s.",
                        session.getState(), returnCode);
            }
        });
    }


    private void upload(String des) {

        if (NetworkReceiver.isConnected()) {
            Log.e(TAG,"upload function inputVideoFile  : "  +inputVideoFile +"test");
            if (inputVideoFile == null) {
                setPostButton(true);
                return;
            }

            View reShoot_sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_uploading_progress, null);
            uploadingDialog = new BottomSheetDialog(this, R.style.reshootBottomDialog); // Style here
            uploadingDialog.getBehavior().setHideable(false);
            uploadingDialog.setContentView(reShoot_sheetView);

            txtpercentage = reShoot_sheetView.findViewById(R.id.percentage);
            uploadingProgress = reShoot_sheetView.findViewById(R.id.progress_bar);
            uploadingImagePreview = reShoot_sheetView.findViewById(R.id.uploadingImagePreview);

            uploadingImagePreview.setImageBitmap(thumbBitmap);
            uploadingProgress.setProgress(0);
            uploadingProgress.setMax(100);
            txtpercentage.setText("0");

            uploadingDialog.show();

            uploadingDialog.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    return true;
                }
                return false;
            });

            ProgressRequestBody.UploadCallbacks uploadCallbacks =
                    new ProgressRequestBody.UploadCallbacks() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onProgressUpdate(int percentage) {
                            isUploading = true;
                            uploadingProgress.setProgress(percentage + 1);
                            txtpercentage.setText((percentage + 1) + " %");

                            Timber.tag(TAG).d("uploadVideoProgress: %s", percentage);
                        }

                        @Override
                        public void onError(String message) {
                            Timber.d("onError: %s", message);
                        }

                        @Override
                        public void onFinish() {


                        }
                    };

            postViewMode = getApiPublishMode(video_view_result.getText().toString());
//            postCmtMode = getApiPublishMode(video_cmt_result.getText().toString());
            ProgressRequestBody fileBody = new ProgressRequestBody(inputVideoFile, "video.mp4",
                    uploadCallbacks);

            MultipartBody.Part filePart =
                    MultipartBody.Part.createFormData("videodata", Constants.TAG_MIX_VIDEO + ".mp4", fileBody);

            RequestBody userId = RequestBody.create(GetSet.getUserId(), MediaType.parse("text/plain"));
            RequestBody devicetype = RequestBody.create("1", MediaType.parse("text/plain"));
            RequestBody video_id = RequestBody.create(getVideoId, MediaType.parse("text/plain"));
            RequestBody description = RequestBody.create(des, MediaType.parse("text/plain"));
            RequestBody type = RequestBody.create(gettype, MediaType.parse("text/plain"));
            RequestBody mode = RequestBody.create(postViewMode, MediaType.parse("text/plain"));
//            RequestBody cmt_mode = RequestBody.create(postCmtMode, MediaType.parse("text/plain"));
            RequestBody useAudioBody = RequestBody.create("" + useAudio, MediaType.parse("text/plain"));
            RequestBody audioCategoryBody = null;
            if (audioCategory != null && !TextUtils.isEmpty(audioCategory)) {
                audioCategoryBody = RequestBody.create(audioCategory, MediaType.parse("text/plain"));
            }

            Map<String, RequestBody> partMap = new HashMap<String, RequestBody>();
            partMap.put("description", description);
            partMap.put("user_id", userId);
            partMap.put("video_id", video_id);
            partMap.put("devicetype", devicetype);
            partMap.put("type", type);
            partMap.put("mode", mode);
//            partMap.put("comment_mode", cmt_mode);
            partMap.put("use_audio", useAudioBody);
            if (audioCategoryBody != null) {
                partMap.put("audio_category", audioCategoryBody);
            }

            String hashString = serialialize(edtDescription.getHashtags()).trim();
            if (!TextUtils.isEmpty(hashString)) {
                RequestBody hashtags = RequestBody.create(hashString, MediaType.parse("text/plain"));
                partMap.put("hashtags", hashtags);
            }
            if (!TextUtils.isEmpty(soundId)) {
                RequestBody sound_id = RequestBody.create(soundId, MediaType.parse("text/plain"));
                partMap.put("sound_id", sound_id);
                Timber.tag(TAG).d("soundId: %s ", soundId);
            }
            // location / lat / lon — optional; send "" when not selected
            partMap.put("location", RequestBody.create(getSelectedLocationParam(), MediaType.parse("text/plain")));
            partMap.put("lat", RequestBody.create(getSelectedLatParam(), MediaType.parse("text/plain")));
            partMap.put("long", RequestBody.create(getSelectedLonParam(), MediaType.parse("text/plain")));
            Timber.tag(TAG).d("location: %s lat: %s lon: %s", getSelectedLocationParam(), getSelectedLatParam(), getSelectedLonParam());
            Timber.tag(TAG).d("description: %s ", des);
            Timber.tag(TAG).d("userId %s ", GetSet.getUserId());
            Timber.tag(TAG).d("videoId: %s ", getVideoId);
            Timber.tag(TAG).d("deviceType: %s ", "1");
            Timber.tag(TAG).d("type: %s ", gettype);
            Timber.tag(TAG).d("mode: %s ", postViewMode);
            Timber.tag(TAG).d("useAudio: %s ", useAudio);
            Timber.tag(TAG).d("hashString: %s", hashString);
            Timber.tag(TAG).d("audioCategory: %s", audioCategory);

//            ApiInterface apiInterface = ApiClient.INSTANCE.getUploadClient().create(ApiInterface.class);
            apiInterface = ApiClient.getClient().create(ApiInterface.class);

            Call<Map<String, String>> call = apiInterface.postVideo(filePart, partMap);
            Timber.tag(TAG).d("postUpload1: %s1", new Gson().toJson(partMap));
            Timber.tag(TAG).d("postUpload: %s", call.request().url());

            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Timber.tag(TAG).d("postUpload: %s", App.getGsonPrettyInstance().toJson(response.body()));
                        if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            com.app.utils.PromotionLinkManager.attachPendingLinkToVideo(PostVideoActivity.this, getVideoId);
                            uploadCoverPhoto();
                        } else
                            Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                    } else {
                        setPostButton(true);
                        Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                    }
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    Timber.tag(TAG).e("uploadError: %s", t.getMessage());
                    dismissUploadDialog();
                    setPostButton(true);
                }
            });
        } else {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            setPostButton(true);
        }
    }

    /**
     * Publish draft via livestreams/publishdraft — only when opened from profile Draft tab.
     * Does not alter postVideo / updateVideo / saveDraft paths.
     */
    private void publishDraftUpload(String des) {
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            setPostButton(true);
            return;
        }
        if (TextUtils.isEmpty(getVideoId)) {
            setPostButton(true);
            Toasty.warning(this, getResources().getString(R.string.something_went_wrong));
            return;
        }
        // audio_category required when use_audio=true and no sound_id
        if (useAudio && TextUtils.isEmpty(soundId) && TextUtils.isEmpty(audioCategory)) {
            txtAudioCategory.setError(getResources().getString(R.string.select_audio_category));
            setPostButton(true);
            return;
        }

        boolean hasLocalVideo = inputVideoFile != null && inputVideoFile.exists();

        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_uploading_progress, null);
        uploadingDialog = new BottomSheetDialog(this, R.style.reshootBottomDialog);
        uploadingDialog.getBehavior().setHideable(false);
        uploadingDialog.setContentView(sheetView);

        txtpercentage = sheetView.findViewById(R.id.percentage);
        uploadingProgress = sheetView.findViewById(R.id.progress_bar);
        uploadingImagePreview = sheetView.findViewById(R.id.uploadingImagePreview);
        if (uploadingImagePreview != null && thumbBitmap != null) {
            uploadingImagePreview.setImageBitmap(thumbBitmap);
        } else if (uploadingImagePreview != null) {
            Glide.with(this)
                    .load(getIntent().getStringExtra(Constants.TAG_VIDEO_THUMBANIL))
                    .error(R.drawable.video_placeholder)
                    .into(uploadingImagePreview);
        }
        uploadingProgress.setProgress(hasLocalVideo ? 0 : 100);
        uploadingProgress.setMax(100);
        txtpercentage.setText(hasLocalVideo ? "0" : "100");
        uploadingDialog.show();
        uploadingDialog.setOnKeyListener((v, keyCode, event) -> keyCode == KeyEvent.KEYCODE_BACK);

        ProgressRequestBody.UploadCallbacks uploadCallbacks = new ProgressRequestBody.UploadCallbacks() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onProgressUpdate(int percentage) {
                isUploading = true;
                uploadingProgress.setProgress(percentage + 1);
                txtpercentage.setText((percentage + 1) + " %");
            }

            @Override
            public void onError(String message) {
                Timber.d("publishDraft onError: %s", message);
            }

            @Override
            public void onFinish() {
            }
        };

        String viewText = video_view_result.getText() != null ? video_view_result.getText().toString() : "";
        postViewMode = TextUtils.isEmpty(viewText) ? "public" : getApiPublishMode(viewText);
        if (TextUtils.isEmpty(postViewMode)) {
            postViewMode = "public";
        }
        // type for API is camera/upload — not "draftvideos"
        String publishType = (gettype != null && !Constants.TAG_DRAFT_VIDEOS.equals(gettype))
                ? gettype : "camera";

        MultipartBody.Part filePart = null;
        if (hasLocalVideo) {
            ProgressRequestBody fileBody = new ProgressRequestBody(inputVideoFile, "video.mp4", uploadCallbacks);
            filePart = MultipartBody.Part.createFormData("videodata", Constants.TAG_MIX_VIDEO + ".mp4", fileBody);
        }

        RequestBody userId = RequestBody.create(GetSet.getUserId(), MediaType.parse("text/plain"));
        RequestBody devicetype = RequestBody.create("1", MediaType.parse("text/plain"));
        RequestBody video_id = RequestBody.create(getVideoId, MediaType.parse("text/plain"));
        RequestBody description = RequestBody.create(des != null ? des : "", MediaType.parse("text/plain"));
        RequestBody type = RequestBody.create(publishType, MediaType.parse("text/plain"));
        RequestBody mode = RequestBody.create(postViewMode, MediaType.parse("text/plain"));
        RequestBody useAudioBody = RequestBody.create("" + useAudio, MediaType.parse("text/plain"));

        Map<String, RequestBody> partMap = new HashMap<>();
        partMap.put("user_id", userId);
        partMap.put("video_id", video_id);
        partMap.put("mode", mode);
        partMap.put("type", type);
        partMap.put("description", description);
        partMap.put("use_audio", useAudioBody);
        partMap.put("devicetype", devicetype);
        if (useAudio && TextUtils.isEmpty(soundId) && !TextUtils.isEmpty(audioCategory)) {
            partMap.put("audio_category", RequestBody.create(audioCategory, MediaType.parse("text/plain")));
        } else if (!TextUtils.isEmpty(audioCategory)) {
            partMap.put("audio_category", RequestBody.create(audioCategory, MediaType.parse("text/plain")));
        }
        if (!TextUtils.isEmpty(soundId)) {
            partMap.put("sound_id", RequestBody.create(soundId, MediaType.parse("text/plain")));
        }
        String hashString = serialialize(edtDescription.getHashtags()).trim();
        if (!TextUtils.isEmpty(hashString)) {
            partMap.put("hashtags", RequestBody.create(hashString, MediaType.parse("text/plain")));
        }
        partMap.put("location", RequestBody.create(getSelectedLocationParam(), MediaType.parse("text/plain")));
        partMap.put("lat", RequestBody.create(getSelectedLatParam(), MediaType.parse("text/plain")));
        partMap.put("long", RequestBody.create(getSelectedLonParam(), MediaType.parse("text/plain")));

        HashMap<String, String> publishDraftParamsLog = new HashMap<>();
        publishDraftParamsLog.put("user_id", GetSet.getUserId());
        publishDraftParamsLog.put("video_id", getVideoId);
        publishDraftParamsLog.put("mode", postViewMode);
        publishDraftParamsLog.put("type", publishType);
        publishDraftParamsLog.put("description", des != null ? des : "");
        publishDraftParamsLog.put("use_audio", "" + useAudio);
        publishDraftParamsLog.put("audio_category", audioCategory != null ? audioCategory : "");
        publishDraftParamsLog.put("sound_id", soundId != null ? soundId : "");
        publishDraftParamsLog.put("devicetype", "1");
        publishDraftParamsLog.put("hashtags", hashString);
        publishDraftParamsLog.put("location", getSelectedLocationParam());
        publishDraftParamsLog.put("lat", getSelectedLatParam());
        publishDraftParamsLog.put("long", getSelectedLonParam());
        publishDraftParamsLog.put("videodata", hasLocalVideo ? inputVideoFile.getAbsolutePath() : "skipped_existing_draft");
        Log.e(TAG, "publishDraft params: " + new Gson().toJson(publishDraftParamsLog));
        Timber.tag(TAG).d("publishDraft params: %s", new Gson().toJson(publishDraftParamsLog));

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<Map<String, String>> call = apiInterface.publishDraft(filePart, partMap);
        Log.e(TAG, "publishDraft url: " + call.request().url());
        Timber.tag(TAG).d("publishDraft url: %s", call.request().url());

        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().get(Constants.TAG_STATUS))) {
                    com.app.utils.PromotionLinkManager.attachPendingLinkToVideo(PostVideoActivity.this, getVideoId);
                    Timber.tag(TAG).d("publishDraft success: %s", App.getGsonPrettyInstance().toJson(response.body()));
                    // Same exit path as draft save success (cover optional → Main)
                    uploadDraftCoverThenMain();
                } else {
                    dismissUploadDialog();
                    setPostButton(true);
                    Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                Timber.tag(TAG).e("publishDraft error: %s", t.getMessage());
                dismissUploadDialog();
                setPostButton(true);
                Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
            }
        });
    }

    /**
     * Save draft via livestreams/savedraft — same multipart as postvideo.
     * mode defaults to private. Does not use / alter postVideo path.
     */
    private void saveDraftUpload(String des) {
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            setPostButton(true);
            return;
        }
        // Video drafts only — photo drafts use postphoto + is_draft=true
        boolean hasLocalVideo = inputVideoFile != null && inputVideoFile.exists();
        boolean existingDraft = isFromDraft && !TextUtils.isEmpty(getVideoId);
        if (!hasLocalVideo && !existingDraft) {
            setPostButton(true);
            Toasty.warning(this, getResources().getString(R.string.something_went_wrong));
            return;
        }

        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_uploading_progress, null);
        uploadingDialog = new BottomSheetDialog(this, R.style.reshootBottomDialog);
        uploadingDialog.getBehavior().setHideable(false);
        uploadingDialog.setContentView(sheetView);

        txtpercentage = sheetView.findViewById(R.id.percentage);
        uploadingProgress = sheetView.findViewById(R.id.progress_bar);
        uploadingImagePreview = sheetView.findViewById(R.id.uploadingImagePreview);
        if (uploadingImagePreview != null && thumbBitmap != null) {
            uploadingImagePreview.setImageBitmap(thumbBitmap);
        } else if (uploadingImagePreview != null) {
            Glide.with(this)
                    .load(getIntent().getStringExtra(Constants.TAG_VIDEO_THUMBANIL))
                    .error(R.drawable.video_placeholder)
                    .into(uploadingImagePreview);
        }
        uploadingProgress.setProgress(hasLocalVideo ? 0 : 100);
        uploadingProgress.setMax(100);
        txtpercentage.setText(hasLocalVideo ? "0" : "100");
        uploadingDialog.show();
        uploadingDialog.setOnKeyListener((v, keyCode, event) -> keyCode == KeyEvent.KEYCODE_BACK);

        ProgressRequestBody.UploadCallbacks uploadCallbacks = new ProgressRequestBody.UploadCallbacks() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onProgressUpdate(int percentage) {
                isUploading = true;
                uploadingProgress.setProgress(percentage + 1);
                txtpercentage.setText((percentage + 1) + " %");
            }

            @Override
            public void onError(String message) {
                Timber.d("saveDraft onError: %s", message);
            }

            @Override
            public void onFinish() {
            }
        };

        // Draft: mode defaults to private
        String viewText = video_view_result.getText() != null ? video_view_result.getText().toString() : "";
        postViewMode = TextUtils.isEmpty(viewText) ? "private" : getApiPublishMode(viewText);
        if (TextUtils.isEmpty(postViewMode)) {
            postViewMode = "private";
        }

        MultipartBody.Part filePart = null;
        if (hasLocalVideo) {
            ProgressRequestBody fileBody = new ProgressRequestBody(inputVideoFile, "video.mp4", uploadCallbacks);
            filePart = MultipartBody.Part.createFormData("videodata", Constants.TAG_MIX_VIDEO + ".mp4", fileBody);
        }

        RequestBody userId = RequestBody.create(GetSet.getUserId(), MediaType.parse("text/plain"));
        RequestBody devicetype = RequestBody.create("1", MediaType.parse("text/plain"));
        RequestBody video_id = RequestBody.create(getVideoId != null ? getVideoId : "", MediaType.parse("text/plain"));
        RequestBody description = RequestBody.create(des, MediaType.parse("text/plain"));
        RequestBody type = RequestBody.create(gettype != null ? gettype : "", MediaType.parse("text/plain"));
        RequestBody mode = RequestBody.create(postViewMode, MediaType.parse("text/plain"));
        RequestBody useAudioBody = RequestBody.create("" + useAudio, MediaType.parse("text/plain"));
        RequestBody audioCategoryBody = null;
        if (audioCategory != null && !TextUtils.isEmpty(audioCategory)) {
            audioCategoryBody = RequestBody.create(audioCategory, MediaType.parse("text/plain"));
        }

        Map<String, RequestBody> partMap = new HashMap<>();
        partMap.put("description", description);
        partMap.put("user_id", userId);
        partMap.put("video_id", video_id);
        partMap.put("devicetype", devicetype);
        partMap.put("type", type);
        partMap.put("mode", mode);
        partMap.put("use_audio", useAudioBody);
        if (audioCategoryBody != null) {
            partMap.put("audio_category", audioCategoryBody);
        }

        String hashString = serialialize(edtDescription.getHashtags()).trim();
        if (!TextUtils.isEmpty(hashString)) {
            RequestBody hashtags = RequestBody.create(hashString, MediaType.parse("text/plain"));
            partMap.put("hashtags", hashtags);
        }
        if (!TextUtils.isEmpty(soundId)) {
            RequestBody sound_id = RequestBody.create(soundId, MediaType.parse("text/plain"));
            partMap.put("sound_id", sound_id);
        }
        partMap.put("location", RequestBody.create(getSelectedLocationParam(), MediaType.parse("text/plain")));
        partMap.put("lat", RequestBody.create(getSelectedLatParam(), MediaType.parse("text/plain")));
        partMap.put("long", RequestBody.create(getSelectedLonParam(), MediaType.parse("text/plain")));

        // Print saveDraft params (readable values — RequestBody doesn't Gson well)
        HashMap<String, String> saveDraftParamsLog = new HashMap<>();
        saveDraftParamsLog.put("description", des);
        saveDraftParamsLog.put("user_id", GetSet.getUserId());
        saveDraftParamsLog.put("video_id", getVideoId);
        saveDraftParamsLog.put("devicetype", "1");
        saveDraftParamsLog.put("type", gettype != null ? gettype : "");
        saveDraftParamsLog.put("mode", postViewMode);
        saveDraftParamsLog.put("use_audio", "" + useAudio);
        saveDraftParamsLog.put("audio_category", audioCategory != null ? audioCategory : "");
        saveDraftParamsLog.put("hashtags", hashString);
        saveDraftParamsLog.put("sound_id", soundId != null ? soundId : "");
        saveDraftParamsLog.put("location", getSelectedLocationParam());
        saveDraftParamsLog.put("lat", getSelectedLatParam());
        saveDraftParamsLog.put("long", getSelectedLonParam());
        saveDraftParamsLog.put("videodata", hasLocalVideo ? inputVideoFile.getAbsolutePath() : "skipped_existing_draft");
        Log.e(TAG, "saveDraft params: " + new Gson().toJson(saveDraftParamsLog));
        Timber.tag(TAG).d("saveDraft params: %s", new Gson().toJson(saveDraftParamsLog));

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<Map<String, String>> call = apiInterface.saveDraft(filePart, partMap);
        Log.e(TAG, "saveDraft url: " + call.request().url());
        Timber.tag(TAG).d("saveDraft url: %s", call.request().url());

        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().get(Constants.TAG_STATUS))) {
                    Timber.tag(TAG).d("saveDraft success: %s", App.getGsonPrettyInstance().toJson(response.body()));
                    // Optional thumbnail upload, then always go MainActivity
                    uploadDraftCoverThenMain();
                } else {
                    dismissUploadDialog();
                    setPostButton(true);
                    Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                Timber.tag(TAG).e("saveDraft error: %s", t.getMessage());
                dismissUploadDialog();
                setPostButton(true);
                Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
            }
        });
    }

    /** Draft-only: upload cover if available, then MainActivity. Does not alter post cover flow. */
    private void uploadDraftCoverThenMain() {
        if (NetworkReceiver.isConnected() && thumbFile != null && thumbFile.exists()) {
            RequestBody requestFile = RequestBody.create(thumbFile, MediaType.parse("image/*"));
            MultipartBody.Part body = MultipartBody.Part.createFormData("stream_image", "video_thumbnail" + ".jpeg", requestFile);
            RequestBody videoId = RequestBody.create(getVideoId, MediaType.parse("multipart/form-data"));
            apiInterface = ApiClient.getClient().create(ApiInterface.class);
            apiInterface.uploadCoverPhoto(body, videoId).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    goMainAfterDraft();
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    goMainAfterDraft();
                }
            });
        } else {
            goMainAfterDraft();
        }
    }

    private void goMainAfterDraft() {
        dismissUploadDialog();
        Intent intent = new Intent(PostVideoActivity.this, MainActivity.class);
        intent.putExtra(Constants.TAG_FROM, Constants.TAG_HOME);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    /** Prefill location UI from draft/edit intent extras. */
    private void applyLocationFromIntent(Intent intent) {
        if (intent == null) return;
        String locName = intent.getStringExtra(Constants.TAG_LOCATION_NAME);
        if (TextUtils.isEmpty(locName)) {
            locName = intent.getStringExtra(Constants.TAG_LOCATION);
        }
        if (TextUtils.isEmpty(locName)) return;

        selectedLocationName = locName;
        selectedLocationAddress = intent.getStringExtra(Constants.TAG_LOCATION_ADDRESS);
        selectedLocationLat = intent.getDoubleExtra(Constants.TAG_LOCATION_LAT, 0);
        selectedLocationLng = intent.getDoubleExtra(Constants.TAG_LOCATION_LNG, 0);
        if (txtSelectedLocation != null) {
            txtSelectedLocation.setVisibility(View.VISIBLE);
            txtSelectedLocation.setText(selectedLocationName);
        }
    }

    /** Treat API placeholder "0" / blank as unset. */
    @Nullable
    private static String normalizeAudioCategoryId(@Nullable String categoryId) {
        if (TextUtils.isEmpty(categoryId)) return null;
        String id = categoryId.trim();
        if ("0".equals(id) || "null".equalsIgnoreCase(id)) return null;
        return id;
    }

    /** Resolve category display name from AdminData by id. */
    private String resolveAudioCategoryName(String categoryId) {
        categoryId = normalizeAudioCategoryId(categoryId);
        if (TextUtils.isEmpty(categoryId) || AdminData.audioCategory == null) return null;
        boolean rtl = LocaleManager.isRtlLanguage(this);
        for (AudioCategory category : AdminData.audioCategory) {
            if (categoryId.equals(category.getId())) {
                if (rtl && !TextUtils.isEmpty(category.getArabicName())) {
                    return category.getArabicName();
                }
                return category.getName();
            }
        }
        return null;
    }

    /** Resolve category id from AdminData by EN/AR display name (getallvideos audiocategory). */
    @Nullable
    private String resolveAudioCategoryIdByName(@Nullable String name) {
        if (TextUtils.isEmpty(name) || AdminData.audioCategory == null) return null;
        String needle = name.trim();
        for (AudioCategory category : AdminData.audioCategory) {
            if (category == null) continue;
            if (needle.equalsIgnoreCase(category.getName())
                    || (!TextUtils.isEmpty(category.getArabicName())
                    && needle.equalsIgnoreCase(category.getArabicName()))) {
                return category.getId();
            }
        }
        return null;
    }

    /** Keep dialog selection index in sync with restored draft category id. */
    private void syncSelectedCategoryPosition(String categoryId) {
        selectedCategoryPosition = -1;
        categoryId = normalizeAudioCategoryId(categoryId);
        if (TextUtils.isEmpty(categoryId) || AdminData.audioCategory == null) return;
        for (int i = 0; i < AdminData.audioCategory.size(); i++) {
            AudioCategory category = AdminData.audioCategory.get(i);
            if (category != null && categoryId.equals(category.getId())) {
                selectedCategoryPosition = i;
                break;
            }
        }
    }

    /** Empty string when location was not selected. */
    private String getSelectedLocationParam() {
        return TextUtils.isEmpty(selectedLocationName) ? "" : selectedLocationName;
    }

    private String getSelectedLatParam() {
        return TextUtils.isEmpty(selectedLocationName) ? "" : String.valueOf(selectedLocationLat);
    }

    private String getSelectedLonParam() {
        return TextUtils.isEmpty(selectedLocationName) ? "" : String.valueOf(selectedLocationLng);
    }

    private String getApiPublishMode(String publishMode) {
        Timber.d("getApiPublishMode: %s", publishMode);
        if (publishMode.equalsIgnoreCase(getString(R.string.every_one))) return "public";
        else if (publishMode.equalsIgnoreCase(getString(R.string.fans))) return "fans";
        else return "private";
    }

    private String getPublishMode(String publishMode) {
        Timber.d("getPublishMode: %s", publishMode);
        if (TextUtils.isEmpty(publishMode)) return null;
        else if (publishMode.equals("public")) return getString(R.string.every_one);
        else if (publishMode.equals("fans")) return getString(R.string.fans);
        else return getString(R.string.only_me);
    }
    private String getCommentMode(String publishMode) {
        Timber.d("getCommentMode: %s", publishMode);
        if (TextUtils.isEmpty(publishMode)) return null;
        else if (publishMode.equals("public")) return getString(R.string.every_one);
        else if (publishMode.equals("fans")) return getString(R.string.fans);
        else return getString(R.string.only_me);
    }

    public void getUpdateList(String hashStr) {
        if (hashStr.equals("")) {
        } else if (hashStr.contains(",")) {
            String arr[] = hashStr.split(",");
            for (int i = 0; i < arr.length; i++) {
                newHashList.add(arr[i]);
            }
        } else newHashList.add(hashStr);
    }

    private String paramDeleted(List<String> hashtags) {
//        Timber.d("getHashTags: %s", new Gson().toJson(hashtags));
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < hashtags.size(); i++) {
            builder.append(hashtags.get(i));
            if (i < hashtags.size() - 1) builder.append(",");
        }
        Timber.d("paramdelete: %s", builder.toString());
        return builder.toString();
    }

    private void updateVideo() {
        if (NetworkReceiver.isConnected()) {
            setPostButton(false);
            showProgressDialog();
            Log.d(TAG, "updateVideo: processing... 3");
            postViewMode = getApiPublishMode(video_view_result.getText().toString());
//            postCmtMode = getApiPublishMode(video_cmt_result.getText().toString());

            String deletedParam = "";
            String hashString = serialialize(edtDescription.getHashtags()).trim();
            getUpdateList(hashString);

            ArrayList<String> deletedList = new ArrayList<>();

            for (int i = 0; i < oldHashList.size(); i++) {
                int count = 0;
                for (int y = 0; y < newHashList.size(); y++) {
                    if (!oldHashList.get(i).contains(newHashList.get(y))) {
                        count++;
                    }
                }
                if (count > 0)
                    deletedList.add(oldHashList.get(i));
            }

            if (newHashList.size() == 0 && oldHashList.size() > 0)
                deletedList.addAll(oldHashList);

            if (deletedList.size() > 0)
                deletedParam = paramDeleted(deletedList);

            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("user_id", GetSet.getUserId());
            requestMap.put("video_id", getVideoId);
            requestMap.put("description", edtDescription.getText().toString());
            requestMap.put("devicetype", "1");
            requestMap.put("mode", postViewMode);
//            requestMap.put("comment_mode", postCmtMode);
            requestMap.put("deleted_hashtags", deletedParam);
            requestMap.put("use_audio", useAudio.toString());
            // location / lat / lon — optional; send "" when not selected
            requestMap.put("location", getSelectedLocationParam());
            requestMap.put("lat", getSelectedLatParam());
            requestMap.put("long", getSelectedLonParam());
            ///String hashString = serialialize(inputDescriptionTxt.getHashtags()).trim();
            if (!TextUtils.isEmpty(hashString)) {
                requestMap.put("hashtags", hashString);
            }
            Timber.tag(TAG).d("updateVideo: %s", new Gson().toJson(requestMap));

//            Timber.tag(TAG).d("updateVideo: %s", call.request().url());

            Call<Map<String, String>> call = apiInterface.updateVideo(requestMap);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    Log.e(TAG , "updateVideo: %s" + new Gson().toJson(response.body()) +"test");
                    if (response.isSuccessful()) {
//                        Timber.tag(TAG).d("updateVideo: %s", App.getGsonPrettyInstance().toJson(response.body()));
                        if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            App.makeToast(getString(R.string.video_updated_successfully));
                            Intent intent = new Intent();
                            intent.putExtra(Constants.TAG_VIDEO_ID, getVideoId);
                            intent.putExtra(Constants.TAG_DESCRIPTION, edtDescription.getText().toString());
                            intent.putExtra(Constants.TAG_PUBLISH_MODE, postViewMode);
//                            intent.putExtra(Constants.TAG_COMMENT_MODE, postCmtMode);
                            intent.putExtra(Constants.TAG_USE_AUDIO, useAudio);
                            setResult(RESULT_OK, intent);
                            finish();
                        } else
                            Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                    } else {
                        setPostButton(true);
                        Toasty.warning(PostVideoActivity.this, getResources().getString(R.string.something_went_wrong));
                    }
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    Timber.tag(TAG).e("uploadError: %s", t.getMessage());
                    dismissUploadDialog();
                    setPostButton(true);
                }
            });
        } else {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            setPostButton(true);
        }
    }

    private void showProgressDialog() {
        try {
            if (isFinishing() || isDestroyed()) return;
            if (pdLoading != null && !pdLoading.isShowing()) pdLoading.show();
        } catch (Exception ignored) {
        }
    }

    private void dismimssProgressDialog() {
        try {
            if (pdLoading != null && pdLoading.isShowing()) {
                pdLoading.dismiss();
            }
        } catch (IllegalArgumentException | WindowManager.BadTokenException e) {
            // Activity already detached from window — ignore
            Log.w(TAG, "pdLoading dismiss skipped: " + e.getMessage());
        } catch (Exception e) {
            Log.w(TAG, "pdLoading dismiss failed", e);
        }
    }

    private void dismissUploadDialog() {
        try {
            if (uploadingDialog != null && uploadingDialog.isShowing()) {
                uploadingDialog.dismiss();
            }
        } catch (Exception e) {
            Log.w(TAG, "uploadingDialog dismiss skipped", e);
        }
    }

    private void uploadCoverPhoto() {
        if (NetworkReceiver.isConnected()) {
            if (thumbFile == null || !thumbFile.exists()) {
                Timber.tag(TAG).d("uploadCoverPhoto: Thumb not found");
                dismissUploadDialog();
                setPostButton(true);
                return;
            }

            RequestBody requestFile = RequestBody.create(thumbFile, MediaType.parse("image/*"));
            MultipartBody.Part body = MultipartBody.Part.createFormData("stream_image", "video_thumbnail" + ".jpeg", requestFile);
            RequestBody videoId = RequestBody.create(getVideoId, MediaType.parse("multipart/form-data"));
//            ApiInterface apiInterface = ApiClient.INSTANCE.getUploadClient().create(ApiInterface.class);
            apiInterface = ApiClient.getClient().create(ApiInterface.class);
            Call<Map<String, String>> call = apiInterface.uploadCoverPhoto(body, videoId);

            Timber.tag(TAG).d("uploadCoverPhoto1: %s", call.request().url());
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Timber.tag(TAG).d("uploadCoverPhoto2: %s", App.getGsonPrettyInstance().toJson(response.body()));
                        Map<String, String> getRes = response.body();
                        if (getRes.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            mainHandler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    dismissUploadDialog();
//                                    setResult(RESULT_OK);
                                    Intent intent = new Intent(PostVideoActivity.this, MainActivity.class);
                                    intent.putExtra(Constants.TAG_FROM, Constants.TAG_HOME);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                    startActivity(intent);
                                    finish();
                                }
                            }, 1000);
                        }
                    }
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    Timber.tag(TAG).e("uploadCoverPhoto3: %s", t.getMessage());
                    call.cancel();
                }
            });

        } else {
            dismissUploadDialog();
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private Bitmap getAlbumImage(String path) {
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        mmr.setDataSource(path);
        byte[] data = mmr.getEmbeddedPicture();
        if (data != null) return BitmapFactory.decodeByteArray(data, 0, data.length);
        return null;
    }

    public void animation() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        slidrInterface = Slidr.attach(this, config);
    }


    @Override
    public void onBackPressed() {
        /*super.onBackPressed();*/
        openReshootDialog();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

        Timber.i("onNetworkChanged isConnected %s", isConnected);
        Timber.i("onNetworkChanged isUploading %s", isUploading);

        if (!isConnected && !isUploading) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
            isUploading = false;
        } else if (!isConnected && isUploading) {
            Toasty.error(this, getResources().getString(R.string.internet_disturb), Toasty.LENGTH_SHORT).show();
            dismissUploadDialog();
            isUploading = false;
        } else {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), true);
        }
    }

    @Override
    protected void onDestroy() {
        if (thumbLoadRunnable != null) {
            mainHandler.removeCallbacks(thumbLoadRunnable);
            thumbLoadRunnable = null;
        }
        mainHandler.removeCallbacksAndMessages(null);
        dismimssProgressDialog();
        dismissUploadDialog();
        super.onDestroy();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.VIDEO_PRIVACY) {

            if (resultCode != RESULT_CANCELED) {

                privacyData.clear();

                String getData = Objects.requireNonNull(data).getStringExtra("privacyName");

                video_view_result.setText(getData);
                setPrivacyData(getData);
            }

        }
//        else if (requestCode == Constants.VIDEO_CMT_PRIVACY) {
//
//            if (resultCode != RESULT_CANCELED) {
//
//                commentPrivacyData.clear();
//
//                String getData = Objects.requireNonNull(data).getStringExtra("privacyName");
//
//                video_cmt_result.setText(getData);
//                setCommentPrivacyData(getData);
//            }
//
//        }
        else if (requestCode == 101) {
            if (resultCode == RESULT_OK) {

            }
        } else if (requestCode == Constants.LOCATION_PICK_REQUEST_CODE) {
            if (resultCode == RESULT_OK && data != null) {
                selectedLocationName = data.getStringExtra(Constants.TAG_LOCATION_NAME);
                selectedLocationAddress = data.getStringExtra(Constants.TAG_LOCATION_ADDRESS);
                selectedLocationLat = data.getDoubleExtra(Constants.TAG_LOCATION_LAT, 0);
                selectedLocationLng = data.getDoubleExtra(Constants.TAG_LOCATION_LNG, 0);
                if (txtSelectedLocation != null) {
                    if (!TextUtils.isEmpty(selectedLocationName)) {
                        txtSelectedLocation.setVisibility(View.VISIBLE);
                        txtSelectedLocation.setText(selectedLocationName);
                    } else {
                        txtSelectedLocation.setVisibility(View.GONE);
                        txtSelectedLocation.setText("");
                    }
                }
            }
        } else if (requestCode == REQUEST_CREATE_VIDEO_POLL) {
            if (resultCode == RESULT_OK && data != null) {
                if (data.getBooleanExtra(CreateVideoPollActivity.EXTRA_POLL_DELETED, false)) {
                    clearPollAttachedUi();
                    return;
                }
                String pollId = data.getStringExtra(CreateVideoPollActivity.EXTRA_POLL_ID);
                String question = data.getStringExtra(CreateVideoPollActivity.EXTRA_POLL_QUESTION);
                ArrayList<String> options = data.getStringArrayListExtra(CreateVideoPollActivity.EXTRA_POLL_OPTIONS);
                applyPollAttached(pollId, question, options);
            }
        }
    }

    /** Opens Create New Poll page. Ensures stream_name (video_id) first without changing post flow. */
    private void openCreateVideoPoll() {
        // Photo posts/drafts: bind poll to photo_id so draft edit can restore it
        if (isPhotoPost) {
            openCreatePhotoPoll();
            return;
        }
        if (!TextUtils.isEmpty(getVideoId)) {
            launchCreateVideoPoll(getVideoId);
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
            return;
        }
        Call<HashMap<String, String>> call = apiInterface.getStreamName(GetSet.getUserId());
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<HashMap<String, String>> call, @NotNull Response<HashMap<String, String>> response) {
                if (response.isSuccessful() && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().get(Constants.TAG_STATUS))) {
                    getVideoId = response.body().get("video_id");
                    if (!TextUtils.isEmpty(getVideoId)) {
                        launchCreateVideoPoll(getVideoId);
                    } else {
                        Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NotNull Call<HashMap<String, String>> call, @NotNull Throwable t) {
                Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Photo-only: create/reuse photo_id as stream_name for poll (video getStreamName path unchanged). */
    private void openCreatePhotoPoll() {
        if (!TextUtils.isEmpty(photoId)) {
            if (TextUtils.isEmpty(getVideoId)) getVideoId = photoId;
            launchCreateVideoPoll(photoId);
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
            return;
        }
        HashMap<String, String> body = new HashMap<>();
        body.put(Constants.TAG_USER_ID, GetSet.getUserId() != null ? GetSet.getUserId() : "");
        apiInterface.createPhotoId(body).enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<HashMap<String, String>> call,
                                   @NotNull Response<HashMap<String, String>> response) {
                HashMap<String, String> map = response.body();
                if (!response.isSuccessful() || map == null
                        || !Constants.TAG_TRUE.equals(map.get(Constants.TAG_STATUS))) {
                    Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                    return;
                }
                photoId = map.get(Constants.TAG_PHOTO_ID);
                if (TextUtils.isEmpty(photoId)) {
                    photoId = map.get("video_id");
                }
                getVideoId = photoId;
                if (TextUtils.isEmpty(photoId)) {
                    Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                    return;
                }
                launchCreateVideoPoll(photoId);
            }

            @Override
            public void onFailure(@NotNull Call<HashMap<String, String>> call, @NotNull Throwable t) {
                Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void launchCreateVideoPoll(String streamName) {
        Intent intent = new Intent(PostVideoActivity.this, CreateVideoPollActivity.class);
        intent.putExtra(CreateVideoPollActivity.EXTRA_STREAM_NAME, streamName);
        if (!TextUtils.isEmpty(attachedPollId)) {
            intent.putExtra(CreateVideoPollActivity.EXTRA_POLL_ID, attachedPollId);
            intent.putExtra(CreateVideoPollActivity.EXTRA_POLL_QUESTION, attachedPollQuestion);
            if (attachedPollOptions != null) {
                intent.putStringArrayListExtra(CreateVideoPollActivity.EXTRA_POLL_OPTIONS, attachedPollOptions);
            }
        }
        startActivityForResult(intent, REQUEST_CREATE_VIDEO_POLL);
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    private void applyPollAttached(String pollId, String question, ArrayList<String> options) {
        attachedPollId = pollId;
        attachedPollQuestion = question;
        attachedPollOptions = options;
        if (txtAddPollLabel != null) {
            txtAddPollLabel.setText(R.string.title_poll);
        }
        if (txtPollPreview != null) {
            if (!TextUtils.isEmpty(question)) {
                txtPollPreview.setVisibility(View.VISIBLE);
                txtPollPreview.setText(question);
            } else {
                txtPollPreview.setVisibility(View.GONE);
            }
        }
    }

    private void clearPollAttachedUi() {
        attachedPollId = null;
        attachedPollQuestion = null;
        attachedPollOptions = null;
        if (txtAddPollLabel != null) {
            txtAddPollLabel.setText(R.string.add_poll);
        }
        if (txtPollPreview != null) {
            txtPollPreview.setVisibility(View.GONE);
            txtPollPreview.setText("");
        }
    }

    private void updatePromotionLinkUI() {
        com.app.utils.PromotionLinkManager.PromotionLink pending =
                com.app.utils.PromotionLinkManager.getPendingLink(this);
        View activePromotionCardLay = findViewById(R.id.activePromotionCardLay);
        TextView txtActivePromotionUrl = findViewById(R.id.txtActivePromotionUrl);
        if (activePromotionCardLay != null) {
            boolean showPromo = isAdsMode && pending != null;
            activePromotionCardLay.setVisibility(showPromo ? View.VISIBLE : View.GONE);
            if (showPromo && txtActivePromotionUrl != null) {
                txtActivePromotionUrl.setText(pending.getUrl());
            }
        }
    }

    private void deleteAttachedPoll() {
        if (TextUtils.isEmpty(attachedPollId)) {
            clearPollAttachedUi();
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
            return;
        }
        DeletePollRequest body = new DeletePollRequest(GetSet.getUserId(), attachedPollId);
        apiInterface.deletePoll(body).enqueue(new Callback<PollApiResponse>() {
            @Override
            public void onResponse(@NotNull Call<PollApiResponse> call, @NotNull Response<PollApiResponse> response) {
                PollApiResponse res = response.body();
                if (response.isSuccessful() && res != null
                        && Constants.TAG_TRUE.equalsIgnoreCase(String.valueOf(res.getStatus()))) {
                    Toast.makeText(PostVideoActivity.this,
                            !TextUtils.isEmpty(res.getMessage()) ? res.getMessage() : getString(R.string.poll_deleted_success),
                            Toast.LENGTH_SHORT).show();
                    clearPollAttachedUi();
                } else {
                    Toast.makeText(PostVideoActivity.this,
                            res != null && !TextUtils.isEmpty(res.getMessage()) ? res.getMessage() : getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NotNull Call<PollApiResponse> call, @NotNull Throwable t) {
                Toast.makeText(PostVideoActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            }
        });
    }

  /*  @Override
    public void onItemClicked(Object o, int position, String type) {
      *//*  audioCategory = ((AudioCategory) o).getId();*//* //web team asking name instead of id
        audioCategory = ((AudioCategory) o).getName();
    //    audioCategory = (String) o;
        selectedCategoryPosition = position;
        txtAudioCategory.setError(null);
       // txtAudioCategory.setText(audioCategory); //original
        String categoryName = "";
        if (position >= 0 && position < AdminData.audioCategory.size()) {
          //  categoryName = AdminData.audioCategory.get(position);   // ← YES this gives the exact name at that position
           // categoryName = AdminData.audioCategory.get(position).getName();   // ← YES this gives the exact name at that position
        }

        txtAudioCategory.setText(categoryName);
    }*/

    @Override
    public void onItemClicked(Object o, int position, String type) {
        if (!(o instanceof AudioCategory)) return; // safety check
        AudioCategory category = (AudioCategory) o;

        // Send the English/Default name to API (since backend wants name, not ID)
       // audioCategory = category.getName();
        audioCategory = category.getId();

        // Remember the selected position
        selectedCategoryPosition = position;
        txtAudioCategory.setError(null);

        boolean rtl = LocaleManager.isRtlLanguage(PostVideoActivity.this);
        Log.e("AudioCategoryAdapter111", LocaleManager.getLanguageCode(PostVideoActivity.this) +"test");

        if (!rtl) {
            txtAudioCategory.setText(category.getName());
        } else {
            String arabic = category.getArabicName();
            txtAudioCategory.setText(!TextUtils.isEmpty(arabic) ? arabic : category.getName());
        }
        applyAppTextDirection();
    }


    /*public class HashtagArrayAdapter<T extends Hashtagable> extends SocialArrayAdapter<T> {
        private final int countPluralRes;

        public HashtagArrayAdapter(@NonNull Context context) {
            this(context, com.hendraanggrian.appcompat.socialview.commons.R.plurals.posts);
        }

        public HashtagArrayAdapter(@NonNull Context context, @PluralsRes int countPluralRes) {
            super(context, com.hendraanggrian.appcompat.socialview.commons.R.layout.socialview_layout_hashtag, com.hendraanggrian.appcompat.socialview.commons.R.id.socialview_hashtag);
            this.countPluralRes = countPluralRes;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            final ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(com.hendraanggrian.appcompat.socialview.commons.R.layout.socialview_layout_hashtag, parent, false);
                holder = new ViewHolder(convertView);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            final T item = getItem(position);
            if (item != null) {
                holder.hashtagView.setText(item.getId());

                if (item.getCount() > 0) {
                    holder.countView.setVisibility(View.VISIBLE);
                    final int count = item.getCount();
                    holder.countView.setText(getContext().getResources().getQuantityString(countPluralRes, count, count));
                } else {
                    holder.countView.setVisibility(View.GONE);
                }
            }
            return convertView;
        }

        private  class ViewHolder {
            private final TextView hashtagView;
            private final TextView countView;

            ViewHolder(View itemView) {
                hashtagView = itemView.findViewById(com.hendraanggrian.appcompat.socialview.commons.R.id.socialview_hashtag);
                countView = itemView.findViewById(com.hendraanggrian.appcompat.socialview.commons.R.id.socialview_hashtag_count);
            }
        }
    }*/


    public static class HashTagArrayAdapter extends SocialArrayAdapter<PostHashTagRes.Result> {

        public HashTagArrayAdapter(@NonNull Context context, int resource, int textViewResourceId) {
            super(context, resource, textViewResourceId);
        }

        private void applyAppDirection(View view) {
            if (view == null) return;
            boolean rtl = LocaleManager.isRtlLanguage(getContext());
            int layoutDir = rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
            int textDir = rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR;
            view.setLayoutDirection(layoutDir);
            view.setTextDirection(textDir);
            TextView name = view.findViewById(R.id.hashTagName);
            if (name != null) {
                name.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                name.setLayoutDirection(layoutDir);
                name.setTextDirection(textDir);
            }
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View view = super.getView(position, convertView, parent);
            applyAppDirection(view);
            return view;
        }

        @NonNull
        @Override
        public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View view = super.getDropDownView(position, convertView, parent);
            applyAppDirection(view);
            return view;
        }

        @NonNull
        @Override
        public CharSequence convertToString(PostHashTagRes.Result object) {
            // Name only — tokenizer keeps the existing '#' and replaces the partial word.
            // "#at" + "Attack" → "#Attack" (never "#at#Attack")
            String name = object != null && object.getName() != null ? object.getName().trim() : "";
            if (name.startsWith("#")) {
                name = name.substring(1).trim();
            }
            return name;
        }

        @Override
        public void add(@Nullable PostHashTagRes.Result object) {
            Timber.d("add: %s", object);
            super.add(object);
        }

        @Override
        public void addAll(@NonNull Collection<? extends PostHashTagRes.Result> collection) {
            super.addAll(collection);
            Timber.d("addAll: %s", collection);
        }

        @Override
        public void remove(@Nullable PostHashTagRes.Result object) {
            super.remove(object);
        }

        @Override
        public void clear() {
            super.clear();
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return super.getFilter();
        }

    }

    public static String getDots(int count, String outDots) {
        if (count <= 0) return outDots;
        return getDots(--count, outDots) + ".";
    }

    @Override
    protected void onResume() {
        super.onResume();

  /*      if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
        }*/
    }
}
