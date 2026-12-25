package com.app.alhawanajd;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_MEDIA_IMAGES;
import static android.Manifest.permission.READ_MEDIA_VIDEO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.view.View.GONE;

//import static com.app.hiliteapp.R2.id.imageView;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.TypefaceSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.giphy.sdk.core.GiphyCore;
import com.giphy.sdk.core.models.Media;
import com.giphy.sdk.ui.GPHContentType;
import com.giphy.sdk.ui.GPHSettings;
import com.giphy.sdk.ui.themes.GPHTheme;
import com.giphy.sdk.ui.themes.GridType;
import com.giphy.sdk.ui.views.GiphyDialogFragment;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.common.io.ByteStreams;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.gson.Gson;


import com.app.Zego.internal.ZEGOLiveStreamingManager;
import com.app.addon.livestream.PlayerActivity;
import com.app.addon.livestream.external.model.StreamDetails;
import com.app.addon.livestream.external.utils.StreamConstants;
import com.app.db.DBHelper;
import com.app.external.CustomTypefaceSpan;
import com.app.external.EndlessRecyclerOnScrollListener;
import com.app.external.MediaPlayerUtils;
import com.app.external.ProgressWheel;
import com.app.alhawanajd.profile.OthersProfileActivity;
import com.app.alhawanajd.search.SearchUserActivity;
import com.app.helper.AppWebSocket;
import com.app.helper.DmWebSocketHelper;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.PermissionsUtils;
import com.app.helper.StorageUtils;
import com.app.model.dm.DmMapper;
import com.app.model.dm.DmMessage;
import com.app.model.dm.DmConversationResponse;
import com.app.model.dm.DmMessagesResponse;
import com.app.model.dm.DmSendMessageResponse;
import com.app.model.dm.DmUploadFileResponse;
import com.app.model.dm.DmUploadUrlResponse;
import com.app.helper.callback.OnOkCancelClickListener;
import com.app.helper.workers.FileDownloadWorker;
import com.app.livedata.MessageLiveModel;
import com.app.model.AdminMessageResponse;
import com.app.model.ChatResponse;
import com.app.model.GetSet;
import com.app.model.ProfileRequest;
import com.app.model.ProfileResponse;

import com.app.model.event.AdminMessageEvent;
import com.app.utils.AdminData;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.FileUtil;
import com.app.utils.Logging;
import com.app.utils.SharedPref;
import com.app.utils.Util;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.makeramen.roundedimageview.RoundedImageView;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import droidninja.filepicker.FilePickerBuilder;
import droidninja.filepicker.FilePickerConst;
import es.dmoral.toasty.Toasty;
import jp.wasabeef.glide.transformations.BlurTransformation;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class ChatActivity extends BaseFragmentActivity implements AppWebSocket.WebSocketChannelEvents, AdapterView.OnItemClickListener, GiphyDialogFragment.GifSelectionListener  /*ReplyChipAdapter.ClickListener*/, MediaPlayerUtils.Listener, View.OnClickListener {

    private static final String TAG = ChatActivity.class.getSimpleName();

    private ImageView btnBack;
    private TextView txtTitle;
    private TextView txtSubTitle;
    private Toolbar toolbar;
    private ImageView btnGallery;
    private ImageView btnCamera;
    private LinearLayout attachLay;
    private View chatAttachMenu;
    private View btnAttachCamera;
    private View btnAttachPhotos;
    private View btnAttachVideos;
    private View btnAttachGif;
    private View btnAttachStickers;
    private boolean isChatAttachMenuOpen = false;
    private ImageView btnAdd;
    private EditText edtMessage;
    private ImageView btnSend;
    private RelativeLayout edtLay;
    private RecyclerView recyclerView;
    private ImageView btnMenu;
    private TextView txtTyping;
    private LinearLayout btnContactUs;
    private LinearLayout profileLayout;
    private ProgressBar progressBar;
    private RoundedImageView toolbarUserImage;
    private ImageView toolbarOnline;
    /** Profile header row at top of reverse-layout DM thread. */
    private static final String TAG_CHAT_PROFILE_HEADER = "chat_profile_header";
    private static final String TAG_DELIVERY_FAILED = "failed";
    public String partnerId = "";
    private Call<StreamDetails> streamApiCall;
    private ApiInterface apiInterface;
    private ProfileResponse profile;
    String delete_sts;
    private String partnerImage = "";
    private String partnerName = "";
    /** DM conversation Mongo id from /api/dm/* (non-admin only). */
    private String conversationId = "";
    private String pendingClientMessageId = null;
    private int dmFollowersCount = 0;
    private int dmFollowingsCount = 0;
    private boolean dmHistoryLoading = false;
    /** Gallery picker: true = video, false = image (DM non-admin). */
    private boolean dmPickVideo = false;
    /** Unique suffix for multi-image sends (guide: one message per image). */
    private int dmMediaSendSeq = 0;
    /** Last known peer presence for DM subtitle (Active now / Offline). */
    private boolean dmPartnerOnline = false;
    /** True once presence came from intent / conversation API / socket (avoid Offline flash). */
    private boolean dmPresenceKnown = false;
    /** DM peer typing — shown in txtSubTitle (typing.start / typing.stop). */
    private boolean dmPeerTyping = false;
    private Runnable dmTypingClearRunnable;
    /** getmessages / chatdetails: peer blocked current user */
    private boolean dmBlockedByPeer = false;
    private boolean dmMuted = false;
    private boolean dmPinned = false;
    private TextView txtDmBlockBanner;
    private final DmWebSocketHelper.Listener dmSocketListener = new DmWebSocketHelper.Listener() {
        @Override
        public void onDmConnected() {
            // Re-announce open chat after (re)connect — DM only
            emitDmInboxOpen();
        }

        @Override
        public void onDmEvent(String event, org.json.JSONObject data) {
            handleDmSocketEvent(event, data);
        }

        @Override
        public void onDmClosed() {
            DmWebSocketHelper.printSocketInfo("ChatActivity onDmClosed");
        }

        @Override
        public void onDmError(String description) {
            DmWebSocketHelper.printSocket("error",
                    "{\"message\":\"" + description + "\"}");
        }
    };
    private DBHelper dbHelper;
    private MessageLiveModel liveModel;
    int currentPage = 0, limit = 30;
    private ChatAdapter adapter;
    public String chatId,shareLink;
    LinearLayoutManager mLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    StorageUtils storageUtils;
    Handler mainHandler = new Handler();
    Runnable runnable;
    private String blockStatus = Constants.TAG_FALSE;
    Handler onlineHandler = new Handler();
    int delay = 5000; //milliseconds
    private PopupMenu popupMenu;
    PopupWindow popupWindow;
    boolean btnSendShow = false;
    private static final int ALPHA_ANIMATIONS_DURATION = 200;
    public static boolean isAdminChat = false, isBackPressed = false;
    public static boolean socketmessages = false;
    private List<ChatResponse> chatList = new ArrayList<>();
    private DialogLoading dialogLoading;
    private AppUtils appUtils;
    private String currentMessageId = null;
    private Parcelable state;
    private ActivityResultLauncher<String[]> cameraPermissionResult;
    private ActivityResultLauncher<String[]> storagePermissionResult;
    private ActivityResultLauncher<Intent> cameraIntentLauncher;
    private ActivityResultLauncher<Intent> galleryIntentLauncher;
    private ActivityResultLauncher<Intent> chatSettingsLauncher;

    ImageView   videoCall,audioCall;


    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int STORAGE_PERMISSION_CODE = 101;
    private static final int MEDIA_PERMISSION_CODE = 103;
    private static final int ALLMEDIA_PERMISSION_CODE = 104;


    MediaRecorder mediaRecorder;
    String recordVoicePath = null, socketDuration, languageCode = "";

    private boolean isRecording = false;
    private boolean isPlayplaying = false;
    /** After open/getmessages: keep list pinned to latest until layout + images settle. */
    private boolean dmPendingScrollToLatest = false;
    private Runnable dmScrollToLatestRunnable;

    //   private Context context;
    private MediaPlayer player = new MediaPlayer();
    int playingPosition = -1;
    private SeekBar seekBar;
    private ExecutorService mExecutorService = Executors.newSingleThreadExecutor();

    //Addon Voice Chat
//    private RecordButton btnRecord;
//    private RecordView recordView;
    int recordAudioPermission;

    //Addon Gif
//    private ImageView btnGif;
    GiphyDialogFragment giphyDialogFragment;
    GPHSettings settings = new GPHSettings();

    //Addon Smart Replay
   /* private RecyclerView mSmartRepliesRecycler;
    ReplyChipAdapter mChipAdapter;
    private SmartReplyGenerator smartReply = SmartReply.getClient();*/

    /*Addon Chat Translation*/
//    private ImageView btnLanguage;
    boolean from = false;
    int firstcall = 0;

    private TextView txtAudioTime;
    private Handler seekHandler = new Handler();
    private Runnable moveSeekBarThread = new Runnable() {
        public void run() {
            if (player.isPlaying()) {
                long currentDuration = player.getCurrentPosition();
                if (txtAudioTime != null)
                    txtAudioTime.setText(milliSecondsToTimer(currentDuration));
                int mediaPos_new = player.getCurrentPosition();
                int mediaMax_new = player.getDuration();
                seekBar.setMax(mediaMax_new);
                seekBar.setProgress(mediaPos_new);
                seekHandler.postDelayed(this, 100);
            }
        }
    };

    Runnable onlineRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_PROFILE_LIVE);
                jsonObject.put(Constants.TAG_RECEIVER_ID, partnerId);
                Logging.i(TAG, "checkOnline: " + jsonObject);
                AppWebSocket.getInstance(ChatActivity.this).send(jsonObject.toString());
            } catch (JSONException e) {
                Logging.e(TAG, "checkOnline error: " + e.getMessage());
                e.printStackTrace();
            }
            onlineHandler.postDelayed(onlineRunnable, delay);
        }
    };
    private File currentPhotoFile;
    private Uri mCurrentPhotoUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        findViews();
        initPermission();
        initActivityResultLauncher();
        initListener();
        //this.context = getApplicationContext();

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(ChatActivity.this);
        from = false;


        // Always reset — static flag must not stick from a previous Admin chat
        isAdminChat = getIntent().hasExtra(Constants.TAG_FROM)
                && Constants.TAG_ADMIN.equals(getIntent().getStringExtra(Constants.TAG_FROM));

        partnerName = getIntent().getStringExtra(Constants.TAG_PARTNER_NAME);
        dbHelper = DBHelper.getInstance(this);
        storageUtils = StorageUtils.getInstance(this);
        liveModel = new ViewModelProvider(ChatActivity.this).get(MessageLiveModel.class);

        if (!isAdminChat) {
            NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancel(1);
            }
            partnerId = getIntent().getStringExtra(Constants.TAG_PARTNER_ID);
            partnerImage = getIntent().getStringExtra(Constants.TAG_PARTNER_IMAGE);
            shareLink = getIntent().getStringExtra("shareLink");
            if (getIntent().hasExtra(Constants.TAG_CONVERSATION_ID)) {
                conversationId = getIntent().getStringExtra(Constants.TAG_CONVERSATION_ID);
            }
            // Inbox already knows is_online — apply before first frame paints Offline
            if (getIntent().hasExtra(Constants.TAG_ONLINE_STATUS)) {
                dmPartnerOnline = getIntent().getBooleanExtra(Constants.TAG_ONLINE_STATUS, false);
                dmPresenceKnown = true;
            }
            if(shareLink!=null){
                edtMessage.setText(shareLink);
            }
            chatId = GetSet.getUserId() + partnerId;
            blockStatus = dbHelper.getBlockStatus(chatId);
            dbHelper.updateRecent(chatId, Constants.TAG_UNREAD_COUNT, "0");
            if (getIntent().hasExtra(Constants.TAG_BLOCKED_BY_ME)) {
                blockStatus = getIntent().getStringExtra(Constants.TAG_BLOCKED_BY_ME);
            }
            Log.e("checkChat","chatId "+chatId+" parter "+partnerId);

        } else {
            NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancel(0);
            }
            chatId = GetSet.getUserId();
            dbHelper.updateRecent(chatId, Constants.TAG_UNREAD_COUNT, "0");
        }

        initView();
        initAddons();

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
      //  getProfile(GetSet.getUserId() , partnerId);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            checkBluetoothPermission(this);
        } else {

        }
    }

    private void findViews() {
        btnBack = findViewById(R.id.btnBack);
        txtTitle = findViewById(R.id.txtTitle);
        txtSubTitle = findViewById(R.id.txtSubTitle);
        toolbar = findViewById(R.id.toolbar);
        btnGallery = findViewById(R.id.btnGallery);
        btnCamera = findViewById(R.id.btnCamera);
        attachLay = findViewById(R.id.attachLay);
        chatAttachMenu = findViewById(R.id.chatAttachMenu);
        btnAttachCamera = findViewById(R.id.btnAttachCamera);
        btnAttachPhotos = findViewById(R.id.btnAttachPhotos);
        btnAttachVideos = findViewById(R.id.btnAttachVideos);
        btnAttachGif = findViewById(R.id.btnAttachGif);
        btnAttachStickers = findViewById(R.id.btnAttachStickers);
        btnAdd = findViewById(R.id.btnAdd);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);
        edtLay = findViewById(R.id.edtLay);
        txtDmBlockBanner = findViewById(R.id.txtDmBlockBanner);
        recyclerView = findViewById(R.id.recyclerView);
        btnMenu = findViewById(R.id.btnMenu);
        txtTyping = findViewById(R.id.txtTyping);
        btnContactUs = findViewById(R.id.btnContactUs);
        profileLayout = findViewById(R.id.profileLayout);
        progressBar = findViewById(R.id.progressBar);
        toolbarUserImage = findViewById(R.id.toolbarUserImage);
        toolbarOnline = findViewById(R.id.toolbarOnline);
        //Addon Voice Chat
//        btnRecord = findViewById(R.id.btnRecord);
//        recordView = findViewById(R.id.recordView);
//        btnGif = findViewById(R.id.btnGif);
//        btnLanguage = findViewById(R.id.btnLanguage);
        videoCall=findViewById(R.id.video_call);
        audioCall=findViewById(R.id.audio_call);
        //mSmartRepliesRecycler = findViewById(R.id.smartRepliesRecycler);
    }

    private void initListener() {
        btnBack.setOnClickListener(this);
        btnMenu.setOnClickListener(this);
        btnGallery.setOnClickListener(this);
        btnCamera.setOnClickListener(this);
        btnAdd.setOnClickListener(this);
//        btnGif.setOnClickListener(this);
        btnSend.setOnClickListener(this);
        btnContactUs.setOnClickListener(this);
//        btnLanguage.setOnClickListener(this);
        videoCall.setOnClickListener(this);
        audioCall.setOnClickListener(this);
        if (btnAttachCamera != null) btnAttachCamera.setOnClickListener(this);
        if (btnAttachPhotos != null) btnAttachPhotos.setOnClickListener(this);
        if (btnAttachVideos != null) btnAttachVideos.setOnClickListener(this);
        if (btnAttachGif != null) btnAttachGif.setOnClickListener(this);
        if (btnAttachStickers != null) btnAttachStickers.setOnClickListener(this);
    }
    public void checkBluetoothPermission(Activity activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            // Request the permission
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                    1001); // 1001 is your request code
        }
    }
    private void initAddons() {
        if (Constants.ADDON_GIF) {
            GiphyCore.INSTANCE.configure(this, Constants.KEY_GIPHY_API, false);
            settings.setGridType(GridType.waterfall);
            settings.setTheme(GPHTheme.Automatic);
            settings.setMediaTypeConfig(new GPHContentType[]{GPHContentType.sticker, GPHContentType.emoji, GPHContentType.gif, GPHContentType.text});
        }

    /*    if (Constants.ADDON_CHAT_TRANSLATION) {
            btnLanguage.setColorFilter(Color.parseColor("#FF7B66"), PorterDuff.Mode.SRC_IN);
            btnLanguage.setVisibility(GONE);
        }*/

        /*if (Constants.ADDON_SMART_REPLY) {
            LinearLayoutManager chipManager = new LinearLayoutManager(this);
            chipManager.setOrientation(RecyclerView.HORIZONTAL);
            mChipAdapter = new ReplyChipAdapter(this);
            mSmartRepliesRecycler.setLayoutManager(chipManager);
            mSmartRepliesRecycler.setAdapter(mChipAdapter);
        }*/

        /*Addon Voice Chat*/

//        if (Constants.ADDON_VOICE_CHAT) {
//            setVoiceRecorder();
//        }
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
                            if (ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, x.getKey())) {
                                storagePermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                PermissionsUtils.openPermissionDialog(ChatActivity.this, new OnOkCancelClickListener() {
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
                                }, getString(R.string.storage_error));
                            }
                            break;
                        }
                    }
                }

            }
        });

        cameraPermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                Timber.d("cameraPermissionResult: %s", result);
                boolean granted = true;
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }
                Timber.d("granted: %s", granted);

                if (granted) {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                        if (PermissionsUtils.checkStoragePermission(ChatActivity.this)) {
                            takeCameraPictures();
                        } else {
                            requestStoragePermissions();
                        }
                    } else {
                        takeCameraPictures();
                    }
                } else {
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, x.getKey())) {
                                cameraPermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    Log.e("13", "onResume");
                                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                }else {
                                    PermissionsUtils.openPermissionDialog(ChatActivity.this, new OnOkCancelClickListener() {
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
                                    }, getString(R.string.camera_permission_error));
                                }
                            }
                            break;
                        }
                    }
                }

            }
        });
    }

    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(this).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = this.getString(R.string.permission_explain_camera);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.permission_explain_camera);
                    }
                } else {
                    message = this.getString(R.string.permission_explain_camera);
                }
            }
            scope.showRequestReasonDialog(deniedList, message, getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = this.getString(R.string.settings_camera);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.settings_camera);
                    }
                } else {
                    message = this.getString(R.string.permission_explain_camera);
                }
            }
            scope.showForwardToSettingsDialog(deniedList, message, getString(R.string.settings),
                    getString(R.string.cancel));
        }).request(new RequestCallback() {
            @Override
            public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                 @NonNull List<String> deniedList) {
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList);
                }
            }
        });
    }

    private void initActivityResultLauncher() {
        cameraIntentLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == RESULT_OK) {
//                    Uri finalImageUri = storageUtils.getUriFromFile(currentPhotoFile);
                    String fileName = getFileName(currentPhotoFile.getAbsolutePath());
                    try {
                        Bitmap compressedBitmap = compressImage(currentPhotoFile.getAbsolutePath()); // Replace deprecated logic
                        deleteFileForUri(mCurrentPhotoUri);
                        mCurrentPhotoUri = null;
                        String savedPath = storageUtils.saveImageInStorage(compressedBitmap, fileName, Constants.TAG_SENT).getAbsolutePath();
                        if (!isAdminChat) {
                            sendDmMediaFromPath(savedPath, "image", "image/jpeg", fileName);
                            return;
                        }
                        JSONObject jsonObject = updateDB(Constants.TAG_IMAGE, currentPhotoFile.getAbsolutePath(), fileName, "", Constants.TAG_SENDING);
                        byte[] imageBytes = ByteStreams.toByteArray(new FileInputStream(savedPath));
                        uploadChatImage(imageBytes, fileName, "", jsonObject);
                        compressImage(currentPhotoFile.getAbsolutePath());
                    } catch (Exception e) {
                        Timber.tag(TAG).e("Error during image compression: %s", e.getMessage());
                        Toasty.error(ChatActivity.this, R.string.something_went_wrong).show();
                    }

                }

            }
        });


        chatSettingsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                    Intent data = result.getData();
                    String action = data.getStringExtra(ChatSettingsActivity.EXTRA_ACTION);
                    // DM settings apply mute/pin/block/report via /dm/updatestatus — sync local UI
                    if (ChatSettingsActivity.ACTION_STATE_SYNC.equals(action)
                            || ChatSettingsActivity.ACTION_BLOCK.equals(action)
                            || ChatSettingsActivity.ACTION_REPORT.equals(action)
                            || TextUtils.isEmpty(action)) {
                        if (data.hasExtra(ChatSettingsActivity.EXTRA_IS_MUTED)) {
                            dmMuted = data.getBooleanExtra(ChatSettingsActivity.EXTRA_IS_MUTED, dmMuted);
                        }
                        if (data.hasExtra(ChatSettingsActivity.EXTRA_IS_PINNED)) {
                            dmPinned = data.getBooleanExtra(ChatSettingsActivity.EXTRA_IS_PINNED, dmPinned);
                        }
                        if (data.hasExtra(ChatSettingsActivity.EXTRA_IS_BLOCKED)) {
                            boolean blocked = data.getBooleanExtra(ChatSettingsActivity.EXTRA_IS_BLOCKED, false);
                            blockStatus = blocked ? Constants.TAG_TRUE : Constants.TAG_FALSE;
                            if (dbHelper != null && !TextUtils.isEmpty(chatId)) {
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME,
                                            blocked ? Constants.TAG_TRUE : Constants.TAG_FALSE);
                                } else if (blocked) {
                                    dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, Constants.TAG_TRUE);
                                }
                            }
                            applyDmBlockedComposerState();
                        }
                    }
                });

        galleryIntentLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                ArrayList<Uri> selectedPhotos = result.getData().getParcelableArrayListExtra(FilePickerConst.KEY_SELECTED_MEDIA);
                if (selectedPhotos == null || selectedPhotos.isEmpty()) return;

                if (!isAdminChat) {
                    // Photos: send every selected image. Videos: first only.
                    if (dmPickVideo) {
                        try {
                            handleDmGalleryVideo(selectedPhotos.get(0));
                        } catch (Exception e) {
                            Timber.tag(TAG).e("galleryIntentLauncher DM video: %s", e.getMessage());
                            Toasty.error(ChatActivity.this, R.string.something_went_wrong).show();
                        }
                        return;
                    }
                    sendDmGalleryImages(selectedPhotos);
                    return;
                }

                // Admin: keep single-image upload behavior
                Uri mediaUri = selectedPhotos.get(0);
                String fileName = getString(R.string.app_name) + System.currentTimeMillis() + Utility.IMAGE_FORMAT;
                Bitmap bitmap = FileUtil.decodeBitmap(ChatActivity.this, mediaUri);
                String savedPath = storageUtils.saveImageInStorage(bitmap, fileName, Constants.TAG_SENT).getAbsolutePath();
                try {
                    byte[] imageBytes = ByteStreams.toByteArray(new FileInputStream(savedPath));
                    JSONObject jsonObject = updateDB(Constants.TAG_IMAGE, fileName, fileName, "", Constants.TAG_SENDING);
                    uploadChatImage(imageBytes, fileName, "", jsonObject);
                } catch (Exception e) {
                    Timber.tag(TAG).e("galleryIntentLauncher: %s", e.getMessage());
                    Toasty.error(ChatActivity.this, R.string.something_went_wrong).show();
                }
            }
        });
    }

    /**
     * Guide: Multi-image = one message per image.
     * Flow per image: upload-url → uploadfile/presigned → message.send (type=image).
     */
    private void sendDmGalleryImages(@NonNull ArrayList<Uri> imageUris) {
        int delayMs = 0;
        for (Uri imageUri : imageUris) {
            if (imageUri == null) continue;
            final Uri uri = imageUri;
            final int stagger = delayMs;
            mainHandler.postDelayed(() -> {
                try {
                    handleDmGalleryImage(uri);
                } catch (Exception e) {
                    Timber.tag(TAG).e(e, "sendDmGalleryImages");
                    Toasty.error(ChatActivity.this, R.string.something_went_wrong).show();
                }
            }, stagger);
            // Stagger so each image gets its own upload + message.send / ack
            delayMs += 350;
        }
    }

    private void handleDmGalleryImage(Uri imageUri) throws Exception {
        int seq = ++dmMediaSendSeq;
        String fileName = getString(R.string.app_name) + System.currentTimeMillis() + "_" + seq + Utility.IMAGE_FORMAT;
        Bitmap bitmap = FileUtil.decodeBitmap(ChatActivity.this, imageUri);
        if (bitmap == null) {
            throw new IOException("decodeBitmap failed");
        }
        String savedPath = storageUtils.saveImageInStorage(bitmap, fileName, Constants.TAG_SENT).getAbsolutePath();
        // Guide message type: image (not document — DM API has no document type)
        sendDmMediaFromPath(savedPath, "image", "image/jpeg", fileName);
    }

    private void handleDmGalleryVideo(Uri videoUri) throws Exception {
        String mime = getContentResolver().getType(videoUri);
        if (TextUtils.isEmpty(mime)) mime = "video/mp4";
        String ext = mime.contains("webm") ? ".webm" : ".mp4";
        String fileName = getString(R.string.app_name) + System.currentTimeMillis() + ext;
        File outFile = new File(storageUtils.getDirectory(StorageUtils.TAG_IMAGE_SENT, true), fileName);
        try (InputStream in = getContentResolver().openInputStream(videoUri);
             FileOutputStream out = new FileOutputStream(outFile)) {
            if (in == null) throw new IOException("cannot open video");
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        }
        sendDmMediaFromPath(outFile.getAbsolutePath(), "video", mime, fileName);
    }
    private Bitmap compressImage(String imagePath) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true; // Only load image dimensions
        BitmapFactory.decodeFile(imagePath, options);

        // Calculate the sample size to resize the image
        options.inSampleSize = calculateInSampleSize(options, 1024, 1024); // Adjust target width/height as needed
        options.inJustDecodeBounds = false; // Load full image with reduced size

        Bitmap bitmap = BitmapFactory.decodeFile(imagePath, options);

        // Further compress the bitmap to reduce file size
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outStream); // Adjust quality as needed
        return bitmap;
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }
    //Addon Smart Reply
   /* @Override
    public void onChipClick(@NonNull String chipText) {
        if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
            App.makeToast(getString(R.string.unblock_description));
        } else {
            sendChat(Constants.TAG_TEXT, "", "", "", chipText);
        }
    }*/

    private void initView() {
        if (!Constants.ADDON_VOICE_CHAT) {
            SlidrConfig config = new SlidrConfig.Builder()
                    .position(SlidrPosition.LEFT)
                    .sensitivity(1f)
                    .velocityThreshold(2400)
                    .distanceThreshold(0.25f)
                    .build();
            Slidr.attach(this, config);
        }

        initLoadingDialog();
        txtTitle.setText(partnerName);
        // New mock header chrome is only for other (user) chats — Admin UI stays as before.
        View toolbarAvatarLay = findViewById(R.id.toolbarAvatarLay);
        if (!isAdminChat) {
            if (toolbarAvatarLay != null) toolbarAvatarLay.setVisibility(View.VISIBLE);
            // Use inbox/intent presence immediately; hide until known (no offline flash)
            if (dmPresenceKnown) {
                updateDmPresenceUi(dmPartnerOnline);
            } else {
                if (txtSubTitle != null) txtSubTitle.setVisibility(GONE);
              //  if (toolbarOnline != null) toolbarOnline.setVisibility(GONE);
            }
            if (toolbarUserImage != null) {
                Glide.with(this)
                        .load(partnerImage)
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(toolbarUserImage);
            }
        } else {
            if (toolbarAvatarLay != null) toolbarAvatarLay.setVisibility(GONE);
          //  if (toolbarOnline != null) toolbarOnline.setVisibility(GONE);
        }
        adapter = new ChatAdapter(ChatActivity.this);
        // reverseLayout: adapter index 0 (newest) sits at the bottom — like WhatsApp/Telegram.
        mLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, true);
        mLayoutManager.setReverseLayout(true);
        mLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setHasFixedSize(false);
        recyclerView.setItemAnimator(null); // avoid open animation jumping scroll away from latest
        recyclerView.setAdapter(adapter);

        if (isAdminChat) {
            btnContactUs.setVisibility(View.VISIBLE);
            txtSubTitle.setVisibility(GONE);
            txtTyping.setVisibility(GONE);
            edtMessage.setVisibility(GONE);
            edtLay.setVisibility(GONE);
            btnMenu.setVisibility(GONE);
//            btnLanguage.setVisibility(GONE);
            videoCall.setVisibility(GONE);
            audioCall.setVisibility(GONE);
            getMessageList(currentPage = 0);
            getAdminMessages();
        } else {
        /*    btnLanguage.setVisibility(Constants.ADDON_CHAT_TRANSLATION ? View.VISIBLE : GONE);
            btnGif.setVisibility(Constants.ADDON_GIF ? GONE : GONE);*/
            //Addon Voice Chat
//            btnRecord.setVisibility(Constants.ADDON_VOICE_CHAT ? View.VISIBLE : GONE);
            if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                txtSubTitle.setVisibility(GONE);
            } else {
              //  txtSubTitle.setVisibility(View.VISIBLE);
            }
            View.OnClickListener openPartnerProfileClick = view -> openPartnerProfile();
            profileLayout.setOnClickListener(openPartnerProfileClick);
            if (toolbarAvatarLay != null) {
                toolbarAvatarLay.setOnClickListener(openPartnerProfileClick);
            }
            if (toolbarUserImage != null) {
                toolbarUserImage.setOnClickListener(openPartnerProfileClick);
            }
            getMessageList(currentPage = 0);
        }

        edtMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(edtMessage, InputMethodManager.SHOW_FORCED);
                hideAttachment();
                if (isChatAttachMenuOpen) {
                    hideChatAttachMenu();
                }
            }
        });
        edtMessage.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && isChatAttachMenuOpen) {
                hideChatAttachMenu();
            }
        });

        applyMessageInputDirection(edtMessage.getText());

        edtMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                if (runnable != null) {
                    mainHandler.removeCallbacks(runnable);
                }

                if (charSequence.length() > 0) {
                    setTyping(true);
                } else {
                    setTyping(false);
                }
                applyMessageInputDirection(charSequence);
            }


            @Override
            public void afterTextChanged(Editable editable) {
                runnable = new Runnable() {
                    public void run() {
                        setTyping(false);
                    }
                };
                mainHandler.postDelayed(runnable, 1000);

                updateBtnSendForText(editable);
            }
        });
        // Cover prefilled text (e.g. shareLink set before watcher)
        updateBtnSendForText(edtMessage.getText());

        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(mLayoutManager) {
            @Override
            public void onLoadMore(int page, int totalItemsCount, RecyclerView view) {
                // DM: page 0 is only for opening chat — never reload history on send/scroll glitch.
                if (!isAdminChat && page <= 0) {
                    return;
                }
                getMessageList(currentPage = page);
            }
        };
        endlessRecyclerOnScrollListener.resetState();
        recyclerView.addOnScrollListener(endlessRecyclerOnScrollListener);
        // User scrolls up → stop auto re-pin to latest (keep initial open snap only)
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING && dmPendingScrollToLatest) {
                    cancelDmScrollToLatest();
                    if (endlessRecyclerOnScrollListener != null) {
                        endlessRecyclerOnScrollListener.setLoading(false);
                    }
                }
            }
        });
        recyclerView.scrollToPosition(0);

        if (!isAdminChat) {
            connectDmSocket();
            // DM read is handled after history load / message.new; skip legacy AppWebSocket read.
        }
    }

    private void connectDmSocket() {
        DmWebSocketHelper helper = DmWebSocketHelper.getInstance();
        // Always re-attach listener (critical after onResume / REORDER_TO_FRONT)
        helper.setListener(dmSocketListener);
        // After background, connect() alone can stay stuck in "connecting" — ensure recovers.
        // If already open, ensureConnectedAfterForeground is a no-op (keeps live session).
        helper.ensureConnectedAfterForeground();
    }

    /** DM only: open chat screen → {@code inbox.open} with conversation_id. */
    private void emitDmInboxOpen() {
        if (isAdminChat || TextUtils.isEmpty(conversationId)) return;
        DmWebSocketHelper.getInstance().sendInboxOpen(conversationId);
    }

    /** DM only: leave chat screen → {@code inbox.close} with conversation_id. */
    private void emitDmInboxClose() {
        if (isAdminChat || TextUtils.isEmpty(conversationId)) return;
        DmWebSocketHelper.getInstance().sendInboxClose(conversationId);
    }

    /** Open peer OthersProfile (toolbar / bubble avatar / list header). */
    private void openPartnerProfile() {
        if (isAdminChat || isRecording) return;
        if (TextUtils.isEmpty(partnerId)) return;
        Intent profile = new Intent(getApplicationContext(), OthersProfileActivity.class);
        profile.putExtra(Constants.TAG_USER_ID, partnerId);
        profile.putExtra(Constants.TAG_USER_IMAGE, partnerImage);
        profile.putExtra(Constants.TAG_FROM, Constants.TAG_MESSAGE);
        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(profile);
    }

    /** DM toolbar subtitle: Active now / Offline (never blank once presence is known). */
    private void updateDmPresenceUi(boolean online) {
        if (isAdminChat) return;
        dmPartnerOnline = online;
        dmPresenceKnown = true;
        if (toolbarOnline != null) {
          //  toolbarOnline.setVisibility(online ? View.VISIBLE : GONE);
        }
        if (txtSubTitle == null) return;
        // Keep "Typing..." in subtitle while peer is typing (DM guide typing.start)
        if (dmPeerTyping) {
            return;
        }
        // Legacy admin path may still use txtTyping
        if (txtTyping != null && txtTyping.getVisibility() == View.VISIBLE) {
            return;
        }
      //  txtSubTitle.setVisibility(View.VISIBLE);
        txtSubTitle.setText(online ? getString(R.string.active_now) : getString(R.string.offline));
    }

    /**
     * Guide Socket 6: show peer typing in {@code txtSubTitle} only (DM).
     * Does not change admin / AppWebSocket typing UI.
     */
    private void applyDmPeerTypingUi(boolean typing) {
        if (isAdminChat || txtSubTitle == null) return;
        if (dmTypingClearRunnable != null) {
            mainHandler.removeCallbacks(dmTypingClearRunnable);
            dmTypingClearRunnable = null;
        }
        dmPeerTyping = typing;
        if (typing) {
            if (txtTyping != null) {
                txtTyping.setVisibility(GONE);
            }
          //  txtSubTitle.setVisibility(View.VISIBLE);
            txtSubTitle.setText(getString(R.string.typing));
            // Auto-clear if typing.stop is missed
            dmTypingClearRunnable = () -> applyDmPeerTypingUi(false);
            mainHandler.postDelayed(dmTypingClearRunnable, 3500);
        } else {
            updateDmPresenceUi(dmPartnerOnline);
        }
    }

    /** typing.start/stop must match open conversation / peer (guide data.user_id). */
    private boolean isDmTypingEventForOpenChat(@NonNull JSONObject data) {
        String cid = data.optString("conversation_id", "");
        if (!TextUtils.isEmpty(conversationId) && !TextUtils.isEmpty(cid)
                && !conversationId.equals(cid)) {
            return false;
        }
        String typerId = data.optString("user_id", "");
        if (TextUtils.isEmpty(typerId)) {
            typerId = data.optString("sender_id", "");
        }
        if (!TextUtils.isEmpty(typerId) && !TextUtils.isEmpty(partnerId)
                && !partnerId.equals(typerId)) {
            return false;
        }
        return true;
    }

    /** Socket 7 presence: only the open chat partner's user_id updates txtSubTitle. */
    private boolean isDmPresenceEventForOpenPeer(@NonNull JSONObject data) {
        if (isAdminChat || TextUtils.isEmpty(partnerId)) return false;
        String userId = data.optString("user_id", "");
        if (TextUtils.isEmpty(userId)) {
            userId = data.optString("sender_id", "");
        }
        return partnerId.equals(userId);
    }

    /**
     * Socket 7 payload uses {@code online} (boolean). REST uses {@code is_online}.
     * Prefer {@code online}; fall back to is_online / status for older frames.
     */
    private boolean parseDmPresenceOnline(@NonNull JSONObject data) {
        if (data.has("online")) {
            Object raw = data.opt("online");
            if (raw instanceof Boolean) {
                return (Boolean) raw;
            }
            if (raw instanceof Number) {
                return ((Number) raw).intValue() != 0;
            }
            String s = String.valueOf(raw);
            if ("true".equalsIgnoreCase(s) || "1".equals(s) || "online".equalsIgnoreCase(s)) {
                return true;
            }
            if ("false".equalsIgnoreCase(s) || "0".equals(s) || "offline".equalsIgnoreCase(s)) {
                return false;
            }
        }
        if (data.has("is_online")) {
            Object raw = data.opt("is_online");
            if (raw instanceof Boolean) {
                return (Boolean) raw;
            }
            String s = String.valueOf(raw);
            if ("true".equalsIgnoreCase(s) || "1".equals(s)) return true;
            if ("false".equalsIgnoreCase(s) || "0".equals(s)) return false;
        }
        return "online".equalsIgnoreCase(data.optString("status", ""));
    }

    private boolean isRTLText(CharSequence text) {
        for (int i = 0; i < text.length(); i++) {
            byte dir = Character.getDirectionality(text.charAt(i));
            if (dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT ||
                    dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC) {
                return true;
            } else if (dir == Character.DIRECTIONALITY_LEFT_TO_RIGHT) {
                return false;
            }
        }
        return false; // fallback
    }

    /** Arabic app locale keeps hint/typing aligned to the right. */
    private void applyMessageInputDirection(CharSequence text) {
        if (edtMessage == null) return;
        boolean appRtl = LocaleManager.isRtlLanguage(this);
        if (appRtl) {
            edtMessage.setTextDirection(View.TEXT_DIRECTION_RTL);
            edtMessage.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            edtMessage.setGravity(Gravity.START | Gravity.TOP);
            return;
        }
        if (text != null && text.length() > 0 && isRTLText(text)) {
            edtMessage.setTextDirection(View.TEXT_DIRECTION_RTL);
            edtMessage.setGravity(Gravity.END | Gravity.TOP);
        } else if (text != null && text.length() > 0) {
            edtMessage.setTextDirection(View.TEXT_DIRECTION_LTR);
            edtMessage.setGravity(Gravity.START | Gravity.TOP);
        } else {
            edtMessage.setTextDirection(View.TEXT_DIRECTION_LOCALE);
            edtMessage.setGravity(Gravity.START | Gravity.TOP);
        }
    }

    /** Show send only while the composer has text; gone when empty. */
    private void updateBtnSendForText(@Nullable CharSequence text) {
        boolean hasText = text != null && text.toString().trim().length() > 0;
        if (hasText) {
            if (!btnSendShow) {
                btnSendShow = true;
                slideOutAnim();
            }
        } else if (btnSendShow) {
            btnSendShow = false;
            slideInAnim();
        } else if (btnSend != null) {
            btnSend.clearAnimation();
            btnSend.setVisibility(GONE);
        }
    }

    private void slideOutAnim() {
        //Addon Voice Chat
//        btnRecord.setVisibility(GONE);
        if (btnSend == null) return;
        btnSend.clearAnimation();
        btnSend.setVisibility(View.VISIBLE);
        // Always keep send arrow pointing up (do not flip for RTL)
        btnSend.setRotation(0);
        TranslateAnimation animate = new TranslateAnimation(-50, 0, 0, 0);
        animate.setDuration(300);
        animate.setFillAfter(true);
        btnSend.startAnimation(animate);
    }

    private void slideInAnim() {
        TranslateAnimation animate = new TranslateAnimation(
                0,
                -50,
                0,
                0);
        animate.setDuration(200);
        animate.setFillAfter(false);
        animate.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                btnSend.setVisibility(GONE);
                //Addon Voice Chat
//                btnRecord.setVisibility(Constants.ADDON_VOICE_CHAT ? View.VISIBLE : GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        btnSend.startAnimation(animate);
    }

    private void getMessageList(int offset) {
        if (isAdminChat) {
            // Admin chats unchanged — keep local DB history.
            liveModel.getAdminMessages(this, chatId, limit, offset * limit)
                    .observe(this, new Observer<List<ChatResponse>>() {
                        @Override
                        public void onChanged(List<ChatResponse> chatResponses) {
                            adapter.setData(chatResponses);
                        }
                    });
        } else {
            loadDmMessages(offset);
        }
    }

    private void loadDmMessages(int offset) {
        if (dmHistoryLoading) return;
        if (!NetworkReceiver.isConnected()) {
            hideDmHistoryProgress();
            if (offset == 0 && adapter != null && (chatList == null || chatList.isEmpty())) {
                adapter.setData(buildDmProfileHeaderOnly());
            }
            return;
        }
        if (TextUtils.isEmpty(conversationId)) {
            ensureDmConversationThenLoad(offset);
            return;
        }
        // Presence: prefer inbox intent + socket presence events.
        // Avoid extra create/get conversation here — it raced with socket/history.
        fetchDmMessages(offset);
    }

    private void showDmHistoryProgress(int offset) {
        if (offset != 0 || progressBar == null) return;
        progressBar.setVisibility(View.VISIBLE);
    }

    private void hideDmHistoryProgress() {
        if (progressBar != null) {
            progressBar.setVisibility(GONE);
        }
    }

    private void ensureDmConversationThenLoad(int offset) {
        if (TextUtils.isEmpty(partnerId) || TextUtils.isEmpty(GetSet.getUserId())) {
            return;
        }
        dmHistoryLoading = true;
        showDmHistoryProgress(offset);
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("receiver_id", partnerId);
        apiInterface.dmCreateOrGetConversation(body).enqueue(new Callback<DmConversationResponse>() {
            @Override
            public void onResponse(Call<DmConversationResponse> call, Response<DmConversationResponse> response) {
                dmHistoryLoading = false;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getConversation() != null) {
                    conversationId = response.body().getConversation().getConversationId();
                    emitDmInboxOpen();
                    if (response.body().getConversation().getFollowersCount() != null) {
                        dmFollowersCount = response.body().getConversation().getFollowersCount();
                    }
                    if (response.body().getConversation().getFollowingsCount() != null) {
                        dmFollowingsCount = response.body().getConversation().getFollowingsCount();
                    }
                    if (!TextUtils.isEmpty(response.body().getConversation().getReceiverImage())) {
                        partnerImage = response.body().getConversation().getReceiverImage();
                    }
                    if (!TextUtils.isEmpty(response.body().getConversation().getReceiverName())) {
                        partnerName = response.body().getConversation().getReceiverName();
                        txtTitle.setText(partnerName);
                    }
                    updateDmPresenceUi(response.body().getConversation().isOnline());
                    // Keep progress visible until getmessages finishes
                    dmHistoryLoading = false;
                    fetchDmMessages(offset);
                } else {
                    hideDmHistoryProgress();
                    if (offset == 0 && adapter != null) {
                        adapter.setData(buildDmProfileHeaderOnly());
                    }
                }
            }

            @Override
            public void onFailure(Call<DmConversationResponse> call, Throwable t) {
                dmHistoryLoading = false;
                hideDmHistoryProgress();
                Timber.e(t, "dmCreateOrGetConversation failed");
                if (offset == 0 && adapter != null) {
                    adapter.setData(buildDmProfileHeaderOnly());
                }
            }
        });
    }

    private void fetchDmMessages(int offset) {
        if (TextUtils.isEmpty(conversationId) || TextUtils.isEmpty(GetSet.getUserId())) {
            hideDmHistoryProgress();
            return;
        }
        dmHistoryLoading = true;
        showDmHistoryProgress(offset);
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("conversation_id", conversationId);
        body.put("offset", offset * limit);
        body.put("limit", limit);
        // History only (open chat / pagination) — NOT used for send.
        android.util.Log.e("DM_API", "getmessages history offset=" + (offset * limit));
        apiInterface.dmGetMessages(body).enqueue(new Callback<DmMessagesResponse>() {
            @Override
            public void onResponse(Call<DmMessagesResponse> call, Response<DmMessagesResponse> response) {
                dmHistoryLoading = false;
                hideDmHistoryProgress();
                List<ChatResponse> mapped = new ArrayList<>();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    // Guide: opposite_user → toolbar + in-list profile header (name/image/counts)
                    if (offset == 0) {
                        applyDmOppositeUser(response.body().getOppositeUser());
                        applyDmBlockedFlags(response.body().isBlocked(), response.body().isBlockedByPeer());
                    }
                    if (response.body().getResult() != null) {
                        for (DmMessage msg : response.body().getResult()) {
                            if (msg == null) continue;
                            mapped.add(DmMapper.toChatMessage(msg, partnerImage, partnerName));
                        }
                    }
                } else if (offset == 0 && response.isSuccessful() && response.body() != null) {
                    // Still bind peer profile / block flags even if message list status is unexpected
                    if (response.body().getOppositeUser() != null) {
                        applyDmOppositeUser(response.body().getOppositeUser());
                    }
                    applyDmBlockedFlags(response.body().isBlocked(), response.body().isBlockedByPeer());
                }
                if (offset == 0) {
                    // reverseLayout needs newest at index 0 (bottom). Sort by time desc.
                    sortDmMessagesNewestFirst(mapped);
                    List<ChatResponse> withDates = insertDmDateSeparators(mapped);
                    withDates.add(buildDmProfileHeaderItem());
                    if (adapter != null) {
                        adapter.setData(withDates);
                    }
                    if (endlessRecyclerOnScrollListener != null) {
                        endlessRecyclerOnScrollListener.resetState();
                    }
                    // Open chat → hard-pin to latest (bottom). No smooth scroll (it lands mid-list).
                    scrollDmToLatestMessage(true);
                    markDmConversationRead();
                } else if (!mapped.isEmpty() && chatList != null) {
                    // Merge older page into existing messages, then rebuild date chips
                    // so day boundaries stay correct across pages.
                    List<ChatResponse> allMsgs = collectDmMessagesOnly(chatList);
                    allMsgs.addAll(mapped);
                    sortDmMessagesNewestFirst(allMsgs);
                    List<ChatResponse> withDates = insertDmDateSeparators(allMsgs);
                    withDates.add(buildDmProfileHeaderItem());
                    if (adapter != null) {
                        adapter.setData(withDates);
                    } else {
                        chatList.clear();
                        chatList.addAll(withDates);
                    }
                }
            }

            @Override
            public void onFailure(Call<DmMessagesResponse> call, Throwable t) {
                dmHistoryLoading = false;
                hideDmHistoryProgress();
                Timber.e(t, "dmGetMessages failed");
                if (offset == 0 && adapter != null) {
                    adapter.setData(buildDmProfileHeaderOnly());
                }
            }
        });
    }

    /** On open chat: show latest message (bottom). reverseLayout → index 0. */
    private void scrollDmToLatestMessage() {
        scrollDmToLatestMessage(false);
    }

    private void cancelDmScrollToLatest() {
        dmPendingScrollToLatest = false;
        if (dmScrollToLatestRunnable != null) {
            mainHandler.removeCallbacks(dmScrollToLatestRunnable);
            if (recyclerView != null) {
                recyclerView.removeCallbacks(dmScrollToLatestRunnable);
            }
            dmScrollToLatestRunnable = null;
        }
    }

    /**
     * Pin list fully to latest message (bottom).
     * reverseLayout → adapter index 0 at bottom. Hard snaps only — smoothScroll
     * often stops mid-list while image/GIF heights change on open.
     *
     * @param initialOpen keep re-snapping longer while media layouts settle
     */
    private void scrollDmToLatestMessage(boolean initialOpen) {
        if (recyclerView == null || adapter == null || mLayoutManager == null) return;
        cancelDmScrollToLatest();
        dmPendingScrollToLatest = true;
        recyclerView.stopScroll();

        final Runnable snapLatest = () -> {
            if (!dmPendingScrollToLatest) return;
            if (recyclerView == null || adapter == null || mLayoutManager == null) return;
            if (adapter.getItemCount() <= 0) return;
            recyclerView.stopScroll();
            // reverseLayout: position 0 is the bottom (newest)
            mLayoutManager.scrollToPositionWithOffset(0, 0);
        };

        // Sync + next frames (after notifyDataSetChanged layout)
        snapLatest.run();
        recyclerView.post(snapLatest);
        recyclerView.post(() -> recyclerView.post(snapLatest));

        // Re-pin while images/GIFs/date chips measure — longer on first open
        final int[] delaysMs = initialOpen
                ? new int[]{40, 100, 200, 350, 550, 800, 1100, 1500, 2000}
                : new int[]{40, 120, 280};
        dmScrollToLatestRunnable = new Runnable() {
            int index = 0;

            @Override
            public void run() {
                if (!dmPendingScrollToLatest) {
                    dmScrollToLatestRunnable = null;
                    return;
                }
                snapLatest.run();
                if (index < delaysMs.length) {
                    int delay = delaysMs[index++];
                    mainHandler.postDelayed(this, delay);
                } else {
                    snapLatest.run();
                    dmPendingScrollToLatest = false;
                    dmScrollToLatestRunnable = null;
                    // Allow pagination again after settle
                    if (endlessRecyclerOnScrollListener != null) {
                        endlessRecyclerOnScrollListener.setLoading(false);
                    }
                }
            }
        };
        // Block load-more while we force-scroll to bottom
        if (endlessRecyclerOnScrollListener != null) {
            endlessRecyclerOnScrollListener.setLoading(true);
        }
        mainHandler.post(dmScrollToLatestRunnable);
    }

    /** Keep latest anchored while bubble heights change (e.g. image load). */
    private void maybeResnapDmLatestAfterLayout() {
        if (!dmPendingScrollToLatest || recyclerView == null || mLayoutManager == null) return;
        if (adapter == null || adapter.getItemCount() <= 0) return;
        recyclerView.stopScroll();
        mLayoutManager.scrollToPositionWithOffset(0, 0);
    }

    private void sortDmMessagesNewestFirst(List<ChatResponse> list) {
        if (list == null || list.size() < 2) return;
        java.util.Collections.sort(list, (a, b) -> {
            long ta = AppUtils.utcToMillis(a != null ? a.getChatTime() : null);
            long tb = AppUtils.utcToMillis(b != null ? b.getChatTime() : null);
            return Long.compare(tb, ta); // newest first
        });
    }

    /** Real DM bubbles only (skip date chips + profile header). */
    private List<ChatResponse> collectDmMessagesOnly(List<ChatResponse> source) {
        List<ChatResponse> out = new ArrayList<>();
        if (source == null) return out;
        for (ChatResponse c : source) {
            if (c == null || c.getMessageType() == null) continue;
            if (Constants.TAG_DATE.equals(c.getMessageType())) continue;
            if (TAG_CHAT_PROFILE_HEADER.equals(c.getMessageType())) continue;
            out.add(c);
        }
        return out;
    }

    /**
     * Insert {@link Constants#TAG_DATE} rows for {@code chat_date_layout} using each
     * message {@code created_at}. List must be newest-first (reverseLayout).
     * Date chip sits above each day group (higher adapter index).
     */
    private List<ChatResponse> insertDmDateSeparators(List<ChatResponse> messagesNewestFirst) {
        List<ChatResponse> out = new ArrayList<>();
        if (messagesNewestFirst == null || messagesNewestFirst.isEmpty()) return out;
        for (int i = 0; i < messagesNewestFirst.size(); i++) {
            ChatResponse msg = messagesNewestFirst.get(i);
            out.add(msg);
            String day1 = AppUtils.getChatDayKey(msg != null ? msg.getChatTime() : null);
            boolean insertDate;
            if (i + 1 < messagesNewestFirst.size()) {
                String day2 = AppUtils.getChatDayKey(messagesNewestFirst.get(i + 1).getChatTime());
                insertDate = !TextUtils.isEmpty(day1) && !TextUtils.equals(day1, day2);
            } else {
                insertDate = !TextUtils.isEmpty(day1); // after oldest message
            }
            if (insertDate) {
                out.add(buildDmDateItem(msg.getChatTime()));
            }
        }
        return out;
    }

    private ChatResponse buildDmDateItem(String createdAtUtc) {
        ChatResponse date = new ChatResponse();
        String dayKey = AppUtils.getChatDayKey(createdAtUtc);
        date.setMessageId("dm_date_" + (!TextUtils.isEmpty(dayKey) ? dayKey : String.valueOf(System.currentTimeMillis())));
        date.setMessageType(Constants.TAG_DATE);
        date.setMessageEnd(Constants.TAG_SEND);
        date.setChatType(Constants.TAG_USER_CHAT);
        date.setChatId(conversationId);
        // Shown in chat_date_layout — e.g. Today / Yesterday / Friday 15, 2026
        date.setChatTime(AppUtils.getChatDateSeparatorLabel(this, createdAtUtc));
        return date;
    }

    /**
     * When prepending a live/optimistic message at index 0, add a date chip if the
     * calendar day changed vs the previous newest real message.
     */
    private void prependDmMessageKeepingDates(ChatResponse mapped) {
        if (mapped == null) return;
        if (chatList == null) chatList = new ArrayList<>();
        ChatResponse previousNewest = null;
        for (ChatResponse c : chatList) {
            if (c == null || c.getMessageType() == null) continue;
            if (Constants.TAG_DATE.equals(c.getMessageType())) continue;
            if (TAG_CHAT_PROFILE_HEADER.equals(c.getMessageType())) continue;
            previousNewest = c;
            break;
        }
        chatList.add(0, mapped);
        String newDay = AppUtils.getChatDayKey(mapped.getChatTime());
        String prevDay = previousNewest != null ? AppUtils.getChatDayKey(previousNewest.getChatTime()) : "";
        if (!TextUtils.isEmpty(newDay) && !TextUtils.equals(newDay, prevDay)) {
            chatList.add(1, buildDmDateItem(mapped.getChatTime()));
        }
    }

    private List<ChatResponse> buildDmProfileHeaderOnly() {
        List<ChatResponse> list = new ArrayList<>();
        list.add(buildDmProfileHeaderItem());
        return list;
    }

    private ChatResponse buildDmProfileHeaderItem() {
        ChatResponse header = new ChatResponse();
        header.setMessageId("dm_profile_header");
        header.setMessageType(TAG_CHAT_PROFILE_HEADER);
        header.setMessageEnd(Constants.TAG_SEND);
        header.setChatType(Constants.TAG_USER_CHAT);
        header.setChatId(conversationId);
        header.setUserImage(partnerImage);
        header.setUserName(partnerName);
        return header;
    }

    /**
     * Apply getmessages {@code opposite_user} to toolbar + in-list profile header.
     * Fields: name, profile_image, followers_count, followings_count, user_id.
     */
    private void applyDmOppositeUser(com.app.model.dm.DmOppositeUser opposite) {
        if (isAdminChat || opposite == null) return;
        if (!TextUtils.isEmpty(opposite.getUserId())) {
            partnerId = opposite.getUserId();
        }
        if (!TextUtils.isEmpty(opposite.getName())) {
            partnerName = opposite.getName();
            if (txtTitle != null) txtTitle.setText(partnerName);
        } else if (!TextUtils.isEmpty(opposite.getUsername()) && TextUtils.isEmpty(partnerName)) {
            partnerName = opposite.getUsername();
            if (txtTitle != null) txtTitle.setText(partnerName);
        }
        if (!TextUtils.isEmpty(opposite.getProfileImage())) {
            partnerImage = opposite.getProfileImage();
            if (toolbarUserImage != null) {
                Glide.with(this)
                        .load(partnerImage)
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(toolbarUserImage);
            }
        }
        if (opposite.getFollowersCount() != null) {
            dmFollowersCount = opposite.getFollowersCount();
        }
        if (opposite.getFollowingsCount() != null) {
            dmFollowingsCount = opposite.getFollowingsCount();
        }
        // Refresh in-list header row if it is already bound
        refreshDmProfileHeaderItem();
    }

    /** Keep the reverse-layout profile header item in sync with opposite_user fields. */
    private void refreshDmProfileHeaderItem() {
        if (chatList == null || adapter == null) return;
        for (int i = chatList.size() - 1; i >= 0; i--) {
            ChatResponse item = chatList.get(i);
            if (item != null && TAG_CHAT_PROFILE_HEADER.equals(item.getMessageType())) {
                item.setUserName(partnerName);
                item.setUserImage(partnerImage);
                adapter.notifyItemChanged(i);
                return;
            }
        }
    }

    /** "{n} following · {m} follower(s)" for the in-list profile header.
     * Counts always use Western digits (1, 60) — never Arabic-Indic (١، ٦٠). */
    private String formatDmUserStats() {
        String following = String.valueOf(dmFollowingsCount);
        String followers = String.valueOf(dmFollowersCount);
        if (dmFollowersCount == 1) {
            return getString(R.string.chat_user_stats_one, following, followers);
        }
        return getString(R.string.chat_user_stats_many, following, followers);
    }

    private void markDmConversationRead() {
        if (TextUtils.isEmpty(conversationId) || TextUtils.isEmpty(GetSet.getUserId())) return;
        String upTo = null;
        if (chatList != null) {
            for (ChatResponse c : chatList) {
                if (c != null && Constants.TAG_RECEIVED.equals(c.getMessageEnd())
                        && !TextUtils.isEmpty(c.getMessageId())
                        && !c.getMessageId().startsWith("tmp_")) {
                    upTo = c.getMessageId();
                    break;
                }
            }
        }
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("conversation_id", conversationId);
        if (!TextUtils.isEmpty(upTo)) {
            body.put("up_to_message_id", upTo);
        }
        apiInterface.dmMarkRead(body).enqueue(new Callback<com.app.model.CommonResponse>() {
            @Override
            public void onResponse(Call<com.app.model.CommonResponse> call, Response<com.app.model.CommonResponse> response) {
            }

            @Override
            public void onFailure(Call<com.app.model.CommonResponse> call, Throwable t) {
                Timber.e(t, "dmMarkRead failed");
            }
        });
        if (!TextUtils.isEmpty(upTo)) {
            DmWebSocketHelper.getInstance().sendRead(conversationId, upTo);
        }
    }

    /** Open full-screen chat image/video viewer (other chats only). Admin keeps existing viewers. */
    private void openChatImageViewer(ChatResponse chat, String imagePathOrUrl, boolean sentByMe) {
        if (TextUtils.isEmpty(imagePathOrUrl)) return;
        Intent intent = new Intent(this, ChatImageViewerActivity.class);
        String msgType = chat != null && chat.getMessageType() != null ? chat.getMessageType() : "";
        boolean isVideo = Constants.TAG_VIDEO.equals(msgType);
        boolean isGif = Constants.TAG_GIF.equals(msgType) || "sticker".equals(msgType);
        String mediaUrl = imagePathOrUrl;
        String thumbUrl = "";
        if (isVideo) {
            // Prefer explicit message (video url) when available
            if (chat.getMessage() != null && !TextUtils.isEmpty(chat.getMessage())) {
                mediaUrl = chat.getMessage();
            }
            if (!TextUtils.isEmpty(chat.getThumbnail())) {
                thumbUrl = chat.getThumbnail();
            } else if (imagePathOrUrl != null && !imagePathOrUrl.equals(mediaUrl)) {
                thumbUrl = imagePathOrUrl;
            }
        } else if (isGif) {
            if (!TextUtils.isEmpty(chat.getMessage())) {
                mediaUrl = chat.getMessage();
            } else if (!TextUtils.isEmpty(chat.getThumbnail())) {
                mediaUrl = chat.getThumbnail();
            }
        }
        intent.putExtra(ChatImageViewerActivity.EXTRA_IMAGE_URL, mediaUrl);
        intent.putExtra(ChatImageViewerActivity.EXTRA_THUMB_URL, thumbUrl);
        intent.putExtra(ChatImageViewerActivity.EXTRA_IS_VIDEO, isVideo);
        intent.putExtra(ChatImageViewerActivity.EXTRA_IS_GIF, isGif);
        if (sentByMe) {
            intent.putExtra(ChatImageViewerActivity.EXTRA_SENDER_NAME,
                    !TextUtils.isEmpty(GetSet.getUserName()) ? GetSet.getUserName() : getString(R.string.app_name));
            intent.putExtra(ChatImageViewerActivity.EXTRA_SENDER_IMAGE, GetSet.getUserImage());
        } else {
            intent.putExtra(ChatImageViewerActivity.EXTRA_SENDER_NAME,
                    !TextUtils.isEmpty(partnerName) ? partnerName : "");
            intent.putExtra(ChatImageViewerActivity.EXTRA_SENDER_IMAGE, partnerImage);
        }
        // Pass raw created_at / chatTime — viewer formats Today/Yesterday/Fri 15, h:mm a
        String timeLabel = chat.getChatTime();
        if (TextUtils.isEmpty(timeLabel)) {
            timeLabel = chat.getCreatedAt();
        }
        intent.putExtra(ChatImageViewerActivity.EXTRA_TIME_LABEL, timeLabel);
        startActivity(intent);
    }

    /**
     * Long-press message options (like system Messages menu, without reactions).
     * Text → Forward, Copy, Delete. Image/GIF/Video → Forward, Delete.
     */
    private void showChatMessageOptions(@NonNull View anchor, @NonNull ChatResponse chat) {
        if (isRecording) return;
        String type = chat.getMessageType() != null ? chat.getMessageType() : "";
        boolean isText = Constants.TAG_TEXT.equals(type);
        boolean isMedia = Constants.TAG_IMAGE.equals(type)
                || Constants.TAG_VIDEO.equals(type)
                || Constants.TAG_GIF.equals(type)
                || "sticker".equals(type);
        if (!isText && !isMedia) return;

        View content = LayoutInflater.from(this).inflate(R.layout.layout_chat_message_options, null, false);
        View rowForward = content.findViewById(R.id.rowForward);
        View rowCopy = content.findViewById(R.id.rowCopy);
        View rowDelete = content.findViewById(R.id.rowDelete);
        View rowDeleteForMe = content.findViewById(R.id.rowDeleteForMe);
        // Media: no Copy. Text: Forward + Copy + Unsend / Delete for me.
        rowCopy.setVisibility(isText ? View.VISIBLE : GONE);
        // Unsend (everyone) only for own sent messages
        boolean sentByMe = chat.getMessageEnd() != null
                && Constants.TAG_SEND.equals(chat.getMessageEnd());
        if (rowDelete != null) {
            rowDelete.setVisibility(sentByMe ? View.VISIBLE : GONE);
        }

        final PopupWindow popup = new PopupWindow(
                content,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(12f);
        popup.setFocusable(true);

        rowForward.setOnClickListener(v -> {
            popup.dismiss();
            showChatSendToSheet(chat);
        });
        rowCopy.setOnClickListener(v -> {
            popup.dismiss();
            String text = chat.getMessage() != null ? chat.getMessage() : "";
            if (TextUtils.isEmpty(text)) return;
            android.content.ClipboardManager clipboard =
                    (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("chat", text));
                App.makeToast(getString(R.string.message_copied));
            }
        });
        if (rowDelete != null) {
            rowDelete.setOnClickListener(v -> {
                popup.dismiss();
                deleteDmMessage(chat, "everyone");
            });
        }
        if (rowDeleteForMe != null) {
            rowDeleteForMe.setOnClickListener(v -> {
                popup.dismiss();
                deleteDmMessage(chat, "me");
            });
        }

        content.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int popupW = content.getMeasuredWidth();
        int popupH = content.getMeasuredHeight();
        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        int x = loc[0] + (anchor.getWidth() - popupW) / 2;
        int y = loc[1] - popupH - (int) (8 * getResources().getDisplayMetrics().density);
        if (y < 0) {
            y = loc[1] + anchor.getHeight() + (int) (8 * getResources().getDisplayMetrics().density);
        }
        if (x < 0) x = (int) (12 * getResources().getDisplayMetrics().density);
        popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y);
    }

    private String resolveChatSharePayload(@NonNull ChatResponse chat) {
        String type = chat.getMessageType() != null ? chat.getMessageType() : "";
        if (Constants.TAG_TEXT.equals(type)) {
            return chat.getMessage();
        }
        if (!TextUtils.isEmpty(chat.getMessage()) && chat.getMessage().startsWith("http")) {
            return chat.getMessage();
        }
        if (!TextUtils.isEmpty(chat.getThumbnail()) && chat.getThumbnail().startsWith("http")) {
            return chat.getThumbnail();
        }
        return !TextUtils.isEmpty(chat.getMessage()) ? chat.getMessage() : chat.getThumbnail();
    }

    /**
     * POST /dm/deletemessage with {@code type} = {@code me} | {@code everyone},
     * then remove bubble from the open chat list.
     */
    private void deleteDmMessage(@NonNull ChatResponse chat, @NonNull String deleteType) {
        if (isAdminChat) {
            deleteChatMessageLocally(chat);
            return;
        }
        String messageId = chat.getMessageId();
        if (TextUtils.isEmpty(messageId) || messageId.startsWith("tmp_") || messageId.startsWith("share_")) {
            deleteChatMessageLocally(chat);
            return;
        }
        if (TextUtils.isEmpty(conversationId) || TextUtils.isEmpty(GetSet.getUserId())) {
            App.makeToast(getString(R.string.something_went_wrong));
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection));
            return;
        }
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        String type = "everyone".equalsIgnoreCase(deleteType) ? "everyone" : "me";
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("conversation_id", conversationId);
        body.put("message_id", messageId);
        body.put("type", type);

        apiInterface.dmDeleteMessage(body).enqueue(new Callback<com.app.model.CommonResponse>() {
            @Override
            public void onResponse(Call<com.app.model.CommonResponse> call,
                                   Response<com.app.model.CommonResponse> response) {
                if (progressBar != null) progressBar.setVisibility(GONE);
                com.app.model.CommonResponse res = response.body();
                boolean ok = response.isSuccessful() && res != null
                        && Constants.TAG_TRUE.equalsIgnoreCase(res.getStatus());
                if (ok) {
                    deleteChatMessageLocally(chat);
                } else {
                    String msg = res != null ? res.getMessage() : null;
                    App.makeToast(!TextUtils.isEmpty(msg)
                            ? msg
                            : getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(Call<com.app.model.CommonResponse> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(GONE);
                Timber.e(t, "dmDeleteMessage failed");
                App.makeToast(getString(R.string.something_went_wrong));
            }
        });
    }

    /** Remove one bubble from the open chat list (local / for me). */
    private void deleteChatMessageLocally(@NonNull ChatResponse chat) {
        if (chatList == null || adapter == null) return;
        String id = chat.getMessageId();
        int removeIndex = -1;
        for (int i = 0; i < chatList.size(); i++) {
            ChatResponse c = chatList.get(i);
            if (c == null) continue;
            if (!TextUtils.isEmpty(id) && id.equals(c.getMessageId())) {
                removeIndex = i;
                break;
            }
        }
        if (removeIndex < 0) return;
        chatList.remove(removeIndex);
        // Drop orphan date chip left alone after delete
        if (removeIndex < chatList.size()
                && chatList.get(removeIndex) != null
                && Constants.TAG_DATE.equals(chatList.get(removeIndex).getMessageType())) {
            boolean nextIsMsg = removeIndex + 1 < chatList.size()
                    && chatList.get(removeIndex + 1) != null
                    && !Constants.TAG_DATE.equals(chatList.get(removeIndex + 1).getMessageType())
                    && !TAG_CHAT_PROFILE_HEADER.equals(chatList.get(removeIndex + 1).getMessageType());
            // If date sits with no message above it in newest-first order, leave as-is;
            // if previous (toward bottom / lower index) is also date/header, remove this date.
            ChatResponse below = removeIndex > 0 ? chatList.get(removeIndex - 1) : null;
            boolean belowIsMsg = below != null
                    && !Constants.TAG_DATE.equals(below.getMessageType())
                    && !TAG_CHAT_PROFILE_HEADER.equals(below.getMessageType());
            if (!belowIsMsg && !nextIsMsg) {
                chatList.remove(removeIndex);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void bindChatMessageLongPress(@Nullable View target, @NonNull ChatResponse chat) {
        if (target == null || isAdminChat) return;
        target.setOnLongClickListener(v -> {
            showChatMessageOptions(v, chat);
            return true;
        });
    }

    /** Chat "Send to" sheet — recipients from /dm/sharerecipients; send via socket share.send only. */
    private void showChatSendToSheet(@NonNull ChatResponse chat) {
        String shareType = DmMapper.normalizeType(chat.getMessageType());
        String shareText = "";
        String shareMediaUrl = "";
        if (Constants.TAG_TEXT.equals(shareType)) {
            shareText = chat.getMessage() != null ? chat.getMessage() : "";
            if (TextUtils.isEmpty(shareText)) return;
        } else {
            shareMediaUrl = resolveChatSharePayload(chat);
            if (TextUtils.isEmpty(shareMediaUrl) || !shareMediaUrl.startsWith("http")) {
                App.makeToast(getString(R.string.something_went_wrong));
                return;
            }
        }

        View content = getLayoutInflater().inflate(R.layout.bottom_sheet_chat_send_to, findViewById(R.id.parentLay), false);
        BottomSheetDialog sheet = new BottomSheetDialog(this, R.style.VideoCommentNewDialog);
        sheet.setContentView(content);
        sheet.setCanceledOnTouchOutside(true);

        boolean isRtl = LocaleManager.isRtlLanguage(this);
        content.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        ImageView btnClose = content.findViewById(R.id.btnCloseShare);
        EditText edtSearch = content.findViewById(R.id.edtShareSearch);
        View rowFindFriends = content.findViewById(R.id.rowFindFriends);
        ImageView ivFindFriendsChevron = content.findViewById(R.id.ivFindFriendsChevron);
        RecyclerView rvUsers = content.findViewById(R.id.rvShareUsers);
        ProgressBar progressShare = content.findViewById(R.id.progressShareRecipients);
        TextView btnSend = content.findViewById(R.id.btnSendShare);

        if (ivFindFriendsChevron != null) {
            ivFindFriendsChevron.setScaleX(isRtl ? -1f : 1f);
        }
        if (edtSearch != null) {
            edtSearch.setTextDirection(isRtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
            edtSearch.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        }

        List<ChatSendToRow> visibleRows = new ArrayList<>();
        Set<String> selectedIds = new HashSet<>();
        final Call[] activeCall = new Call[1];
        final Runnable[] searchRunnable = new Runnable[1];
        final boolean[] sharing = new boolean[]{false};

        final String finalShareType = shareType;
        final String finalShareMediaUrl = shareMediaUrl;
        final String finalShareText = shareText;

        ChatSendToAdapter adapter = new ChatSendToAdapter(visibleRows, selectedIds, () -> {
            if (!sharing[0]) {
                btnSend.setVisibility(selectedIds.isEmpty() ? GONE : View.VISIBLE);
            }
        });
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(adapter);

        Runnable loadRecipients = () -> {
            if (sharing[0]) return;
            String q = edtSearch != null && edtSearch.getText() != null
                    ? edtSearch.getText().toString().trim() : "";
            fetchShareRecipients(q, visibleRows, adapter, progressShare, sheet, activeCall);
        };

        loadRecipients.run();

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable[0] != null) {
                    mainHandler.removeCallbacks(searchRunnable[0]);
                }
                searchRunnable[0] = loadRecipients;
                mainHandler.postDelayed(searchRunnable[0], 350);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        sheet.setOnDismissListener(dialog -> {
            if (searchRunnable[0] != null) {
                mainHandler.removeCallbacks(searchRunnable[0]);
            }
            if (activeCall[0] != null) {
                activeCall[0].cancel();
                activeCall[0] = null;
            }
        });

        btnClose.setOnClickListener(v -> {
            if (sharing[0]) return;
            sheet.dismiss();
        });
        rowFindFriends.setOnClickListener(v -> {
            Intent findFriends = new Intent(ChatActivity.this, SearchUserActivity.class);
            findFriends.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(findFriends);
            sheet.dismiss();
        });
        btnSend.setOnClickListener(v -> {
            if (sharing[0] || selectedIds.isEmpty()) return;
            submitDmShare(
                    new ArrayList<>(selectedIds),
                    finalShareType,
                    finalShareMediaUrl,
                    finalShareText,
                    progressShare,
                    btnSend,
                    sheet,
                    sharing,
                    activeCall
            );
        });

        // Half sheet height initially so Send stays in visible footer (not below fold).
        // Expand to full only when search keyboard opens.
        final int screenH = getResources().getDisplayMetrics().heightPixels;
        final int halfSheetHeight = (int) (screenH * 0.62f);
        if (sheet.getWindow() != null) {
            sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        final BottomSheetBehavior<?>[] sheetBehavior = new BottomSheetBehavior<?>[1];
        final View[] sheetView = new View[1];

        Runnable applyHalfHeight = () -> {
            View bottomSheet = sheetView[0];
            BottomSheetBehavior<?> behavior = sheetBehavior[0];
            if (bottomSheet == null || behavior == null) return;
            // Fixed half height = content fits visible area → Send stays pinned at bottom
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            if (lp != null) {
                lp.height = halfSheetHeight;
                bottomSheet.setLayoutParams(lp);
            }
            if (content.getLayoutParams() != null) {
                content.getLayoutParams().height = halfSheetHeight;
                content.setLayoutParams(content.getLayoutParams());
            } else {
                content.setLayoutParams(new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, halfSheetHeight));
            }
            behavior.setFitToContents(true);
            behavior.setSkipCollapsed(true);
            behavior.setPeekHeight(halfSheetHeight);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        };

        Runnable expandFullForKeyboard = () -> {
            View bottomSheet = sheetView[0];
            BottomSheetBehavior<?> behavior = sheetBehavior[0];
            if (bottomSheet == null || behavior == null) return;
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                bottomSheet.setLayoutParams(lp);
            }
            if (content.getLayoutParams() != null) {
                content.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
                content.setLayoutParams(content.getLayoutParams());
            }
            behavior.setFitToContents(false);
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        };

        sheet.setOnShowListener(dialog -> {
            View bottomSheet = sheet.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet == null) return;
            sheetView[0] = bottomSheet;
            bottomSheet.setBackgroundResource(android.R.color.transparent);
            sheetBehavior[0] = BottomSheetBehavior.from(bottomSheet);
            applyHalfHeight.run();
        });

        if (edtSearch != null) {
            edtSearch.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    expandFullForKeyboard.run();
                } else {
                    applyHalfHeight.run();
                }
            });
            edtSearch.setOnClickListener(v -> expandFullForKeyboard.run());
        }

        sheet.show();
    }

    /**
     * Socket-only {@code share.send}.
     * If current peer is selected, insert into this open chat immediately (sender often
     * gets no message.new echo for share); socket message.new / share.ack still dedupe/replace.
     */
    private void submitDmShare(List<String> receiverIds,
                               String type,
                               String mediaUrl,
                               String text,
                               ProgressBar progressShare,
                               TextView btnSend,
                               BottomSheetDialog sheet,
                               boolean[] sharing,
                               Call[] activeCall) {
        if (TextUtils.isEmpty(GetSet.getUserId()) || receiverIds == null || receiverIds.isEmpty()) return;
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection));
            return;
        }
        sharing[0] = true;
        if (btnSend != null) btnSend.setEnabled(false);
        if (progressShare != null) progressShare.setVisibility(View.VISIBLE);
        if (activeCall[0] != null) {
            activeCall[0].cancel();
            activeCall[0] = null;
        }

        boolean shareToCurrentPeer = false;
        try {
            org.json.JSONArray ids = new org.json.JSONArray();
            for (String id : receiverIds) {
                if (TextUtils.isEmpty(id)) continue;
                ids.put(id);
                if (!TextUtils.isEmpty(partnerId) && partnerId.equals(id)) {
                    shareToCurrentPeer = true;
                }
            }
            JSONObject metaJson = Constants.TAG_TEXT.equals(type) ? null : new JSONObject();
            DmWebSocketHelper.getInstance().sendShare(
                    ids,
                    type,
                    mediaUrl,
                    metaJson,
                    text != null ? text : ""
            );
            if (shareToCurrentPeer) {
                insertSharedItemIntoOpenChat(type, mediaUrl, text);
            }
           // App.makeToast(getString(R.string.send));
        } catch (Exception e) {
            Timber.e(e, "share.send socket failed");
            App.makeToast(getString(R.string.something_went_wrong));
        }

        sharing[0] = false;
        if (progressShare != null) progressShare.setVisibility(GONE);
        if (btnSend != null) btnSend.setEnabled(true);
        if (sheet != null && sheet.isShowing()) {
            sheet.dismiss();
        }
    }

    /** Show shared media/text in the open DM when current peer was a share target. */
    private void insertSharedItemIntoOpenChat(String type, String mediaUrl, String text) {
        if (isAdminChat || isFinishing()) return;
        String clientId = "share_" + System.currentTimeMillis();
        ChatResponse optimistic;
        if (Constants.TAG_TEXT.equals(type)) {
            if (TextUtils.isEmpty(text)) return;
            optimistic = DmMapper.createOptimisticText(
                    clientId, conversationId, partnerId, text, partnerImage, partnerName);
        } else {
            if (TextUtils.isEmpty(mediaUrl)) return;
            optimistic = DmMapper.createOptimisticMedia(
                    clientId, conversationId, partnerId, type,
                    mediaUrl, mediaUrl, partnerImage, partnerName);
        }
        // Share is already sent over socket — show as sent, not stuck on sending spinner
        optimistic.setDeliveryStatus(Constants.TAG_SEND);
        optimistic.setProgress(Constants.TAG_COMPLETED);
        if (chatList == null) chatList = new ArrayList<>();
        prependDmMessageKeepingDates(optimistic);
        if (adapter != null) adapter.notifyDataSetChanged();
        if (recyclerView != null) {
            recyclerView.post(() -> recyclerView.scrollToPosition(0));
        }
    }

    /**
     * POST /dm/sharerecipients — load share sheet users (search optional).
     * Response mapping will be refined when final payload is shared.
     */
    private void fetchShareRecipients(String search,
                                      List<ChatSendToRow> visibleRows,
                                      ChatSendToAdapter adapter,
                                      ProgressBar progressShare,
                                      BottomSheetDialog sheet,
                                      Call[] activeCall) {
        if (TextUtils.isEmpty(GetSet.getUserId())) return;
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection));
            return;
        }
        if (activeCall[0] != null) {
            activeCall[0].cancel();
            activeCall[0] = null;
        }
        if (progressShare != null) {
            progressShare.setVisibility(View.VISIBLE);
        }

        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("offset", 0);
        body.put("limit", 30);
        if (!TextUtils.isEmpty(search)) {
            body.put("search", search);
        }

        Call<com.app.model.dm.DmShareRecipientsResponse> call =
                apiInterface.dmShareRecipients(body);
        activeCall[0] = call;
        call.enqueue(new Callback<com.app.model.dm.DmShareRecipientsResponse>() {
            @Override
            public void onResponse(Call<com.app.model.dm.DmShareRecipientsResponse> call,
                                   Response<com.app.model.dm.DmShareRecipientsResponse> response) {
                if (sheet == null || !sheet.isShowing()) return;
                if (progressShare != null) progressShare.setVisibility(GONE);
                activeCall[0] = null;
                visibleRows.clear();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getResult() != null) {
                    for (com.app.model.dm.DmShareRecipientsResponse.Recipient r : response.body().getResult()) {
                        if (r == null || TextUtils.isEmpty(r.getUserId())) continue;
                        visibleRows.add(new ChatSendToRow(
                                false,
                                null,
                                r.getUserId(),
                                r.getName(),
                                r.getUsername(),
                                r.getProfileImage()
                        ));
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<com.app.model.dm.DmShareRecipientsResponse> call, Throwable t) {
                if (call.isCanceled()) return;
                if (sheet == null || !sheet.isShowing()) return;
                if (progressShare != null) progressShare.setVisibility(GONE);
                activeCall[0] = null;
                Timber.e(t, "dmShareRecipients failed");
            }
        });
    }

    private static class ChatSendToRow {
        final boolean isHeader;
        final String title;
        final String id;
        final String name;
        final String username;
        final String imageUrl;

        ChatSendToRow(boolean isHeader, String title, String id, String name, String username, String imageUrl) {
            this.isHeader = isHeader;
            this.title = title;
            this.id = id;
            this.name = name;
            this.username = username;
            this.imageUrl = imageUrl;
        }
    }

    private static class ChatSendToAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_USER = 1;
        private final List<ChatSendToRow> rows;
        private final Set<String> selectedIds;
        private final Runnable onSelectionChanged;

        ChatSendToAdapter(List<ChatSendToRow> rows, Set<String> selectedIds, Runnable onSelectionChanged) {
            this.rows = rows;
            this.selectedIds = selectedIds;
            this.onSelectionChanged = onSelectionChanged;
        }

        @Override
        public int getItemViewType(int position) {
            return rows.get(position).isHeader ? TYPE_HEADER : TYPE_USER;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            if (viewType == TYPE_HEADER) {
                return new HeaderVH(inflater.inflate(R.layout.item_chat_send_to_header, parent, false));
            }
            return new UserVH(inflater.inflate(R.layout.item_chat_send_to_user, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            ChatSendToRow row = rows.get(position);
            if (holder instanceof HeaderVH) {
                ((HeaderVH) holder).txtSection.setText(row.title);
                return;
            }
            UserVH vh = (UserVH) holder;
            vh.txtName.setText(row.name);
            vh.txtUsername.setText(row.username);
            vh.txtName.setGravity(Gravity.START);
            vh.txtUsername.setGravity(Gravity.START);
            vh.txtName.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            vh.txtUsername.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            boolean selected = selectedIds.contains(row.id);
            vh.ivSelect.setImageResource(selected ? R.drawable.tick_interest : R.drawable.radiobutton_unselected);

            if (TextUtils.isEmpty(row.imageUrl)) {
                vh.userImage.setVisibility(GONE);
                if (vh.txtInitials != null) {
                    vh.txtInitials.setVisibility(View.VISIBLE);
                    vh.txtInitials.setText(initialsOf(row.name));
                }
            } else {
                if (vh.txtInitials != null) vh.txtInitials.setVisibility(GONE);
                vh.userImage.setVisibility(View.VISIBLE);
                Glide.with(vh.userImage.getContext())
                        .load(row.imageUrl)
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(vh.userImage);
            }

            vh.itemView.setOnClickListener(v -> {
                if (selectedIds.contains(row.id)) {
                    selectedIds.remove(row.id);
                } else {
                    selectedIds.add(row.id);
                }
                notifyItemChanged(position);
                if (onSelectionChanged != null) onSelectionChanged.run();
            });
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        private String initialsOf(String name) {
            if (TextUtils.isEmpty(name)) return "";
            String[] parts = name.trim().split("\\s+");
            if (parts.length == 1) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.US);
            }
            String a = parts[0].substring(0, 1);
            String b = parts[parts.length - 1].substring(0, 1);
            return (a + b).toUpperCase(Locale.US);
        }

        static class HeaderVH extends RecyclerView.ViewHolder {
            final TextView txtSection;
            HeaderVH(View itemView) {
                super(itemView);
                txtSection = itemView.findViewById(R.id.txtSection);
            }
        }

        static class UserVH extends RecyclerView.ViewHolder {
            final ImageView userImage;
            final TextView txtInitials;
            final TextView txtName;
            final TextView txtUsername;
            final ImageView ivSelect;

            UserVH(View itemView) {
                super(itemView);
                userImage = itemView.findViewById(R.id.userImage);
                txtInitials = itemView.findViewById(R.id.txtInitials);
                txtName = itemView.findViewById(R.id.txtName);
                txtUsername = itemView.findViewById(R.id.txtUsername);
                ivSelect = itemView.findViewById(R.id.ivSelect);
            }
        }
    }

    /** Other-chats static image side status: not-send / loading / sended. */
    private void applyImageSideStatus(ChatResponse chat, View sideStatusLay,
                                      ImageView ivFail, ProgressBar sideLoader, ImageView ivShare) {
        if (sideStatusLay == null) return;
        // Admin chat must not use this mock chrome
        if (isAdminChat) {
            sideStatusLay.setVisibility(GONE);
            return;
        }
        sideStatusLay.setVisibility(View.VISIBLE);
        if (ivFail != null) ivFail.setVisibility(GONE);
        if (sideLoader != null) sideLoader.setVisibility(GONE);
        if (ivShare != null) ivShare.setVisibility(GONE);

        String delivery = chat.getDeliveryStatus() != null ? chat.getDeliveryStatus() : "";
        String progress = chat.getProgress() != null ? chat.getProgress() : "";
        if (TAG_DELIVERY_FAILED.equals(delivery) || TAG_DELIVERY_FAILED.equals(progress)) {
            if (ivFail != null) ivFail.setVisibility(View.VISIBLE);
        } else if (Constants.TAG_SENDING.equals(delivery) || Constants.TAG_SENDING.equals(progress)) {
            if (sideLoader != null) sideLoader.setVisibility(View.VISIBLE);
        } else {
            if (ivShare != null) ivShare.setVisibility(View.VISIBLE);
        }
    }

    private void getAdminMessages() {
        if (NetworkReceiver.isConnected()) {
            long lastTime = 0L;
            ChatResponse lastMessage;
            lastMessage = dbHelper.getLastAdminMessage();
            if (lastMessage != null && lastMessage.getCreatedAt() != null) {
                lastTime = Long.parseLong(lastMessage.getCreatedAt());
            }
            Call<AdminMessageResponse> call = apiInterface.getAdminMessages(GetSet.getUserId(), Constants.TAG_ANDROID, GetSet.getCreatedAt(), lastTime);
            Log.d(TAG, "getAdminMessages: " + GetSet.getUserId() + Constants.TAG_ANDROID + GetSet.getCreatedAt() + "     " + lastTime);
            call.enqueue(new Callback<AdminMessageResponse>() {
                @Override
                public void onResponse(Call<AdminMessageResponse> call, Response<AdminMessageResponse> response) {
                    if (response.isSuccessful() && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        for (AdminMessageResponse.MessageData messageData : response.body().getMessageData()) {
                            if (messageData.getMsgPlatform().equals(Constants.TAG_ANDROID)) {
                                dbHelper.addAdminMessage(messageData);
                                dbHelper.addAdminRecentMessage(messageData, 0);
                                ChatResponse chatResponse = new ChatResponse();
                                chatResponse.setChatId(GetSet.getUserId());
                                chatResponse.setReceiverId(GetSet.getUserId());
                                chatResponse.setMessageType(messageData.getMsgType());
                                chatResponse.setMessageEnd(Constants.TAG_RECEIVE);
                                chatResponse.setMessage(messageData.getMsgData());
                                chatResponse.setMessageId(messageData.getMsgId());
                                chatResponse.setChatTime(messageData.getCreateaAt());
                                chatResponse.setCreatedAt(messageData.getMsgAt());
                                chatResponse.setChatType(Constants.TAG_ADMIN);
                                liveModel.addAdminMessage(chatResponse);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<AdminMessageResponse> call, Throwable t) {

                }
            });
        } else {
            getMessageList(currentPage = 0);
        }
    }

    private void setTyping(boolean isTyping) {
        if (blockStatus != null && !blockStatus.equals(Constants.TAG_TRUE)) {
            if (!isAdminChat) {
                if (!TextUtils.isEmpty(conversationId) && !TextUtils.isEmpty(partnerId)) {
                    DmWebSocketHelper.getInstance().sendTyping(conversationId, partnerId, isTyping);
                }
                return;
            }
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_USER_TYPING);
                jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                jsonObject.put(Constants.TAG_RECEIVER_ID, partnerId);
                jsonObject.put(Constants.TAG_TYPING_STATUS, isTyping ? Constants.TAG_TYPING : Constants.TAG_UNTYPING);
                Logging.i(TAG, "setTyping: " + jsonObject);
                AppWebSocket.getInstance(this).send(jsonObject.toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendReadStatus() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(Constants.TAG_TYPE, Constants.TAG_UPDATE_READ);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_RECEIVER_ID, partnerId);
            Log.i(TAG, "sendReadStatus: " + jsonObject.toString());
            AppWebSocket.getInstance(this).send(jsonObject.toString());
        } catch (JSONException e) {
            Log.i(TAG, "sendReadStatus: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
        if (isConnected) {
            AppWebSocket.getInstance(this).setWebSocketClient(null);
            AppWebSocket.setNullInstance();
            AppWebSocket.getInstance(this);
            if (!isAdminChat) {
                connectDmSocket();
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        appUtils.resumeExternalAudio();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        AppWebSocket.setCallEvents(this);
        blockStatus = dbHelper.getBlockStatus(chatId);
        Log.i(TAG, "onResume: " + blockStatus);
        checkOnline();
        if (!isAdminChat) {
            connectDmSocket();
            emitDmInboxOpen();
        }
      //  getProfile(GetSet.getUserId() , partnerId);
    }

    @Override
    protected void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onPause() {
        if (!isAdminChat) {
            emitDmInboxClose();
        }
        try {
            AppWebSocket.setCallEvents(null);
        } catch (Exception e) {
            Logging.e(TAG, "onDestroy: " + e.getMessage());
        }
        onlineHandler.removeCallbacks(onlineRunnable);
        AppUtils.hideKeyboard(ChatActivity.this);
        stopAudioViewHolder();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        cancelDmScrollToLatest();
        if (dmTypingClearRunnable != null) {
            mainHandler.removeCallbacks(dmTypingClearRunnable);
            dmTypingClearRunnable = null;
        }
        dmPeerTyping = false;
        if (!isAdminChat) {
            DmWebSocketHelper.getInstance().clearListener(dmSocketListener);
        }
        super.onDestroy();
        unregisterNetworkReceiver();
    }

    private void checkOnline() {
        if (blockStatus != null && !blockStatus.equals(Constants.TAG_TRUE)) {
            onlineHandler.post(onlineRunnable);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAdminMessageEvent(AdminMessageEvent adminMessageEvent) {
        getAdminMessages();
    }

    //Addon Gif
    @Override
    public void didSearchTerm(@NotNull String s) {

    }

    @Override
    public void onDismissed(@NotNull GPHContentType gphContentType) {
        hideAttachment();
    }

    @Override
    public void onGifSelected(@NotNull Media media, @org.jetbrains.annotations.Nullable String s, @NotNull GPHContentType gphContentType) {
        hideAttachment();

        JSONObject jsonObject = updateDB(Constants.TAG_GIF, "" + media.getImages().getFixedHeightDownsampled().getGifUrl(), "", "", Constants.TAG_SENDING);
        sendFileChat(jsonObject, jsonObject.optString(Constants.TAG_MESSAGE));
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String imageFileName = getString(R.string.app_name) + System.currentTimeMillis() + Utility.IMAGE_FORMAT;
//        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File storageDir = storageUtils.getDirectory(StorageUtils.TAG_IMAGE_SENT, true);
        File image = new File(storageDir, imageFileName);
        if (!image.exists()) {
            image.createNewFile();
        }
        Timber.tag(TAG).d("createImageFile: %s", image.getName());

        // Save a file: path for use with ACTION_VIEW intents
        currentPhotoFile = image;
        return image;
    }

    private void pickImage() {

        View contentView = getLayoutInflater().inflate(R.layout.bottom_sheet_image_pick_options, findViewById(R.id.parentLay), false);
        BottomSheetDialog pickerOptionsSheet = new BottomSheetDialog(this, R.style.SimpleBottomDialog);
        pickerOptionsSheet.setCanceledOnTouchOutside(true);
        pickerOptionsSheet.setContentView(contentView);
        pickerOptionsSheet.setDismissWithAnimation(true);

        View layoutCamera = contentView.findViewById(R.id.container_camera_option);
        View layoutGallery = contentView.findViewById(R.id.container_gallery_option);

        layoutCamera.setOnClickListener(v -> {
            pickerOptionsSheet.dismiss();
            openChatCameraCapture();
        });
        layoutGallery.setOnClickListener(v -> {
            pickerOptionsSheet.dismiss();
            openChatPhotoPicker();
        });
        pickerOptionsSheet.show();
    }
    private void requestCameraPermissions() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
            Toast.makeText(this, "Camera permission is needed to capture photos and videos", Toast.LENGTH_SHORT).show();
        }
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
    }
    private void requestStoragePermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            Toast.makeText(this, "Storage permission is needed to save photos and videos", Toast.LENGTH_SHORT).show();
        }
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
    }
    private void requestMediaPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
        }, MEDIA_PERMISSION_CODE);
    }
    private void allrequestMediaPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
        }, ALLMEDIA_PERMISSION_CODE);
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case CAMERA_PERMISSION_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Camera-only path: open capture (FileProvider). No media read needed.
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                        if (PermissionsUtils.checkStoragePermission(ChatActivity.this)) {
                            takeCameraPictures();
                        } else {
                            requestStoragePermission();
                        }
                    } else {
                        takeCameraPictures();
                    }
                } else {
                    Toast.makeText(this, getString(R.string.camera_permission_denied), Toast.LENGTH_SHORT).show();
                }
                break;
            case STORAGE_PERMISSION_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    takeCameraPictures();
                } else {
                }
                break;
            case MEDIA_PERMISSION_CODE:
                // Used for gallery/media pickers — not required for camera capture.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    takeCameraPictures();
                } else {
                    Toast.makeText(this, "Media Permissions Denied", Toast.LENGTH_SHORT).show();
                }
                break;
            case ALLMEDIA_PERMISSION_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    pickGalleryPictures();
                } else {
                    Toast.makeText(this, "Media Permissions Denied", Toast.LENGTH_SHORT).show();
                }
                break;

            case 1001:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                } else {

                }
                break;
        }
    }
    private void getProfile(String getUserId, String userName) {
        if(!userName.isEmpty()){
            progressBar.setVisibility(View.VISIBLE);
            edtMessage.setEnabled(false);
            btnMenu.setEnabled(false);
            if (GetSet.getUserId() != null && apiInterface != null) {
                ProfileRequest request = new ProfileRequest();
                request.setUserId(GetSet.getUserId());
                request.setProfileId(partnerId);
                Timber.d("getProfilechat params: %s", App.getGsonPrettyInstance().toJson(request));
                Call<ProfileResponse> call = apiInterface.getProfile(request);

                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                        if (response.isSuccessful()) {
                            progressBar.setVisibility(GONE);
                            edtMessage.setEnabled(true);
                            btnMenu.setEnabled(true);
                            profile = response.body();
                            if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                               /* dbHelper.updateChat(chatId,Constants.TAG_USER_NAME,response.body().getName());
                                txtTitle.setText(response.body().getName());*/
                                if (delete_sts == null) {
                                    delete_sts = profile.getDeleted_status();
                                    Log.d(TAG, "onResponsedelete_sts: "+delete_sts);
                                    if (delete_sts.equals("1")){
                                        opendeleteDialog();
                                    }else{
                                        progressBar.setVisibility(GONE);
                                    }
                                }
                            } else if(profile.getStatus().equalsIgnoreCase(Constants.TAG_DEACTIVATED)){
                                App.showErrorDialog(ChatActivity.this,"Deactivated",getString(R.string.account_deactivated_by_admin));
                            }

                        }
                    }

                    @Override
                    public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                        call.cancel();
                        progressBar.setVisibility(GONE);
                    }
                });
            }

        }

    }

    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this);
        builder.setMessage(getString(R.string.notification_del_acc));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                finish();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setCancelable(false);
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }
    private void takeCameraPictures() {
        Intent captureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        captureIntent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

        if (captureIntent.resolveActivity(getPackageManager()) != null) {
            // Create the File where the photo should go
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                // Error occurred while creating the File
                Timber.e(ex);
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                mCurrentPhotoUri = FileProvider.getUriForFile(this,
                        getString(R.string.file_provider_authority),
                        photoFile);
                captureIntent.putExtra(MediaStore.EXTRA_OUTPUT, mCurrentPhotoUri);
                cameraIntentLauncher.launch(captureIntent);
            }
        }
    }

    private void pickGalleryPictures() {
        Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        Intent pickIntent = new Intent(Intent.ACTION_PICK);
        pickIntent.setDataAndType(collection, "image/*");
        String[] mimeTypes = {"image/jpeg", "image/png"};
        pickIntent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        Intent chooserIntent = Intent.createChooser(pickIntent, "Select a picture");

        if (chooserIntent.resolveActivity(getPackageManager()) != null) {
            galleryIntentLauncher.launch(chooserIntent);
        }
    }

    @Override
    public void onBackPressed() {
        if (!isAdminChat && isChatAttachMenuOpen) {
            hideChatAttachMenu();
            return;
        }
        isBackPressed = true;

        if (streamApiCall != null) {
            streamApiCall.cancel();
        }
        isAdminChat = false;
        if (isTaskRoot()) {

            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
//            EventBus.getDefault().post(new HideIcon(true));
            finish();
        } else {
            super.onBackPressed();
        }
    }


    private void sendEmail() {
        try {

            String reportContent = "";

            /*if (LocaleManager.isRTL()) {
                reportContent = "\n\n" +"\nيرجى كتابة ملاحظاتك فوق هذا السطر"+
                        "رمز إصدار نظام تشغيل الجهاز: " + Build.VERSION.SDK_INT + "\n" +
                        "اسم رمز إصدار الجهاز: " + Build.VERSION.CODENAME + "\n" +
                        "اسم الجهاز: " + AppUtils.getDeviceName() + "\n" +
                        "رمز الإصدار: " + BuildConfig.VERSION_CODE + "\n" +
                        "اسم الإصدار: " + BuildConfig.VERSION_NAME + "\n" +
                        "اسم العبوة: " + BuildConfig.APPLICATION_ID + "\n" +
                        "نوع المبنى: " + BuildConfig.BUILD_TYPE;
            }else {
                reportContent = "\n\n"+"Please write your feedback above this line.\n" +

                        "DEVICE OS VERSION CODE: " + Build.VERSION.SDK_INT + "\n" +
                        "DEVICE VERSION CODE NAME: " + Build.VERSION.CODENAME + "\n" +
                        "DEVICE NAME: " + AppUtils.getDeviceName() + "\n" +
                        "VERSION CODE: " + BuildConfig.VERSION_CODE + "\n" +
                        "VERSION NAME: " + BuildConfig.VERSION_NAME + "\n" +
                        "PACKAGE NAME: " + BuildConfig.APPLICATION_ID + "\n" +
                        "BUILD TYPE: " + BuildConfig.BUILD_TYPE;
            }*/


            final Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:")); // only email apps should handle this
            emailIntent.putExtra(Intent.EXTRA_EMAIL,
                    new String[]{"" + AdminData.contactEmail});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Feedback");
            emailIntent.putExtra(Intent.EXTRA_TEXT, reportContent);
            try {
                //start email intent
                startActivity(Intent.createChooser(emailIntent, "Email"));
            } catch (Exception e) {
                //if any thing goes wrong for example no email client application or any exception
                //get and show exception message
                App.makeToast(e.getMessage());
            }
        } catch (Exception e) {
            Logging.e(TAG, "sendEmail: " + e.getMessage());
        }
    }

//    private void openMenu(View view) {
//        popupMenu = new PopupMenu(ChatActivity.this, btnMenu, R.style.CustomPopupMenu);
//        popupMenu.getMenuInflater().inflate(R.menu.chat_menu, popupMenu.getMenu());
////        PopupMenu popupMenu = new PopupMenu(this, btnMenu);
////        popupMenu.getMenuInflater().inflate(R.menu.chat_menu, popupMenu.getMenu());
//
    //// Show popup first
//        popupMenu.setGravity(Gravity.START);
//        if (blockStatus.equals(Constants.TAG_TRUE))
//            popupMenu.getMenu().getItem(1).setTitle(getString(R.string.unblock));
//        else popupMenu.getMenu().getItem(1).setTitle(getString(R.string.block));
//
//        Typeface typeface;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            typeface = getResources().getFont(R.font.font_light);
//        } else {
//            typeface = ResourcesCompat.getFont(this, R.font.font_light);
//        }
//        for (int i = 0; i < popupMenu.getMenu().size(); i++) {
//            MenuItem menuItem = popupMenu.getMenu().getItem(i);
//            SpannableString mNewTitle = new SpannableString(menuItem.getTitle());
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                mNewTitle.setSpan(new TypefaceSpan(typeface), 0, mNewTitle.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE);
//            } else {
//                mNewTitle.setSpan(new CustomTypefaceSpan("", typeface), 0, mNewTitle.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE);
//            }
//            menuItem.setTitle(mNewTitle);
//        }
//
//        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
//            public boolean onMenuItemClick(MenuItem item) {
//                if (item.getTitle().toString().equals(getString(R.string.clear_chat))) {
//                    openClearChatDialog();
//                } else if (item.getTitle().toString().equals(getString(R.string.block))) {
//                    JSONObject json = new JSONObject();
//                    try {
//                        json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
//                        json.put(Constants.TAG_RECEIVER_ID, partnerId);
//                        json.put(Constants.TAG_BLOCKED, true);
//                        Logging.i(TAG, "blockUser: " + json);
//                        AppWebSocket.getInstance(ChatActivity.this).send(json.toString());
//                        blockUnBlockUser(partnerId);
//                        if (dbHelper.isChatIdExists(chatId)) {
//                            dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_TRUE);
//                            dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
//                            dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
//                        } else {
//                            dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, Constants.TAG_TRUE);
//                            if (dbHelper.isChatIdExists(chatId)) {
//                                dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
//                                dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
//                            }
//                        }
//                        EventBus.getDefault().postSticky(partnerId);
//                        blockStatus = Constants.TAG_TRUE;
//                        onlineHandler.removeCallbacks(onlineRunnable);
//                        txtSubTitle.setVisibility(GONE);
//                        txtTyping.setVisibility(GONE);
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
//                    popupMenu.dismiss();
//                    App.makeToast(getString(R.string.user_blocked_successfully));
//                } else if (item.getTitle().toString().equals(getString(R.string.unblock))) {
//                    JSONObject json = new JSONObject();
//                    try {
//                        json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
//                        json.put(Constants.TAG_RECEIVER_ID, partnerId);
//                        json.put(Constants.TAG_BLOCKED, false);
//                        Logging.i(TAG, "UnBlockUser: " + json);
//                        AppWebSocket.getInstance(ChatActivity.this).send(json.toString());
//                        blockUnBlockUser(partnerId);
//                        if (dbHelper.isChatIdExists(chatId)) {
//                            dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_FALSE);
//                        } else {
//                            dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, Constants.TAG_FALSE);
//                        }
//                        EventBus.getDefault().postSticky(partnerId);
//                        blockStatus = Constants.TAG_FALSE;
//                        txtSubTitle.setVisibility(View.VISIBLE);
//                        checkOnline();
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
//                    popupMenu.dismiss();
//                    App.makeToast(getString(R.string.unblocked_successfully));
//                }
//                return true;
//            }
//        });
//        popupMenu.show();
//
//        try {
//            Field mPopup = popupMenu.getClass().getDeclaredField("mPopup");
//            mPopup.setAccessible(true);
//            Object menuPopupHelper = mPopup.get(popupMenu);
//            Class<?> classPopupHelper = Class.forName(menuPopupHelper.getClass().getName());
//
//            Method getPopupWindow = classPopupHelper.getDeclaredMethod("getPopup");
//            getPopupWindow.setAccessible(true);
//            Object popupWindow = getPopupWindow.invoke(menuPopupHelper);
//
//            if (popupWindow instanceof PopupWindow) {
//                ((PopupWindow) popupWindow).setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.bg_card_curve));
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }


    private void openChatSettings() {
        Intent intent = new Intent(this, ChatSettingsActivity.class);
        intent.putExtra(ChatSettingsActivity.EXTRA_PARTNER_ID, partnerId);
        intent.putExtra(ChatSettingsActivity.EXTRA_PARTNER_NAME, partnerName);
        intent.putExtra(ChatSettingsActivity.EXTRA_PARTNER_IMAGE, partnerImage);
        intent.putExtra(ChatSettingsActivity.EXTRA_CONVERSATION_ID, conversationId);
        intent.putExtra(ChatSettingsActivity.EXTRA_IS_BLOCKED,
                blockStatus != null && blockStatus.equals(Constants.TAG_TRUE));
        intent.putExtra(ChatSettingsActivity.EXTRA_IS_MUTED, dmMuted);
        intent.putExtra(ChatSettingsActivity.EXTRA_IS_PINNED, dmPinned);
        chatSettingsLauncher.launch(intent);
    }

    /**
     * Apply getmessages {@code is_blocked} / {@code blocked_by_peer} to composer.
     * is_blocked → you blocked them; blocked_by_peer → they blocked you.
     */
    private void applyDmBlockedFlags(boolean isBlocked, boolean blockedByPeer) {
        if (isAdminChat) return;
        dmBlockedByPeer = blockedByPeer;
        if (isBlocked) {
            blockStatus = Constants.TAG_TRUE;
        } else if (!blockedByPeer) {
            // Only clear local block when API says we did not block
            blockStatus = Constants.TAG_FALSE;
        }
        applyDmBlockedComposerState();
    }

    private void applyDmBlockedComposerState() {
        if (isAdminChat) return;
        boolean youBlocked = blockStatus != null && blockStatus.equals(Constants.TAG_TRUE);
        boolean peerBlocked = dmBlockedByPeer;
        boolean locked = youBlocked || peerBlocked;

        if (txtDmBlockBanner != null) {
            if (peerBlocked) {
                String name = !TextUtils.isEmpty(partnerName) ? partnerName : getString(R.string.app_name);
                txtDmBlockBanner.setText(getString(R.string.dm_blocked_by_peer, name));
                txtDmBlockBanner.setVisibility(View.VISIBLE);
            } else if (youBlocked) {
                txtDmBlockBanner.setText(R.string.dm_you_blocked_user);
                txtDmBlockBanner.setVisibility(View.VISIBLE);
            } else {
                txtDmBlockBanner.setVisibility(GONE);
            }
        }
        if (edtLay != null) {
            edtLay.setVisibility(locked ? GONE : View.VISIBLE);
        }
        if (chatAttachMenu != null && locked) {
            chatAttachMenu.setVisibility(GONE);
        }
        if (locked) {
            AppUtils.hideKeyboard(this);
        }
    }

    private void toggleBlockFromSettings() {
        boolean isBlocking = blockStatus == null || !blockStatus.equals(Constants.TAG_TRUE);
        JSONObject json = new JSONObject();
        try {
            json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_BLOCKED, isBlocking);
            Logging.i(TAG, (isBlocking ? "blockUser: " : "unBlockUser: ") + json);
            AppWebSocket.getInstance(ChatActivity.this).send(json.toString());
            blockUnBlockUser(partnerId);

            if (dbHelper.isChatIdExists(chatId)) {
                dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, isBlocking ? Constants.TAG_TRUE : Constants.TAG_FALSE);
                dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
            } else {
                dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, isBlocking ? Constants.TAG_TRUE : Constants.TAG_FALSE);
            }

            EventBus.getDefault().postSticky(partnerId);
            blockStatus = isBlocking ? Constants.TAG_TRUE : Constants.TAG_FALSE;

            if (isBlocking) {
                onlineHandler.removeCallbacks(onlineRunnable);
                txtSubTitle.setVisibility(GONE);
                txtTyping.setVisibility(GONE);
                App.makeToast(getString(R.string.user_blocked_successfully));
            } else {
             //   txtSubTitle.setVisibility(View.VISIBLE);
                checkOnline();
                App.makeToast(getString(R.string.unblocked_successfully));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void openMenu(View anchorView) {
        View view = LayoutInflater.from(this).inflate(R.layout.layout_custom_popup, null);
        final PopupWindow popupWindow = new PopupWindow(view, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);

        TextView clearChat = view.findViewById(R.id.menu_clear_chat);
        TextView block = view.findViewById(R.id.menu_block);

        // Set font if needed
        Typeface typeface = ResourcesCompat.getFont(this, R.font.font_light);
        clearChat.setTypeface(typeface);
        block.setTypeface(typeface);

        // Dynamic block/unblock text
        block.setText(blockStatus.equals(Constants.TAG_TRUE) ? getString(R.string.unblock) : getString(R.string.block));

        clearChat.setOnClickListener(v -> {
            popupWindow.dismiss();
            openClearChatDialog();
        });

        block.setOnClickListener(v -> {
            popupWindow.dismiss();
            boolean isBlocking = block.getText().toString().equals(getString(R.string.block));
            JSONObject json = new JSONObject();
            try {
                json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
                json.put(Constants.TAG_RECEIVER_ID, partnerId);
                json.put(Constants.TAG_BLOCKED, isBlocking);
                Logging.i(TAG, (isBlocking ? "blockUser: " : "unBlockUser: ") + json);
                AppWebSocket.getInstance(ChatActivity.this).send(json.toString());
                blockUnBlockUser(partnerId);

                if (dbHelper.isChatIdExists(chatId)) {
                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, isBlocking ? Constants.TAG_TRUE : Constants.TAG_FALSE);
                    dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                    dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                } else {
                    dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, isBlocking ? Constants.TAG_TRUE : Constants.TAG_FALSE);
                }

                EventBus.getDefault().postSticky(partnerId);
                blockStatus = isBlocking ? Constants.TAG_TRUE : Constants.TAG_FALSE;

                if (isBlocking) {
                    onlineHandler.removeCallbacks(onlineRunnable);
                    txtSubTitle.setVisibility(GONE);
                    txtTyping.setVisibility(GONE);
                    App.makeToast(getString(R.string.user_blocked_successfully));
                } else {
                  //  txtSubTitle.setVisibility(View.VISIBLE);
                    checkOnline();
                    App.makeToast(getString(R.string.unblocked_successfully));
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        });

        // Apply rounded background and show
        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popupWindow.setOutsideTouchable(true);
        popupWindow.setElevation(10f);

        int[] location = new int[2];
        anchorView.getLocationOnScreen(location);
        popupWindow.showAtLocation(anchorView, Gravity.NO_GRAVITY, location[0], location[1] + anchorView.getHeight());
    }


    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

    }

    private void openClearChatDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this);
        builder.setMessage(getString(R.string.really_want_clear));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if(isRecording)
                    return;
                dialog.cancel();
                hideKeyboard(ChatActivity.this);
                dbHelper.deleteMessages(chatId);
                if (MessageLiveModel.msgLiveData != null) {
                    MessageLiveModel.msgLiveData.setValue(new ArrayList<>());
                }
                AppUtils.hideKeyboard(ChatActivity.this);
                // popupMenu.dismiss();
            }
        });
        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    private void blockUnBlockUser(String partnerId) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put(Constants.TAG_BLOCK_USER_ID, partnerId);
            Call<HashMap<String, String>> call = apiInterface.blockUser(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                            Log.i(TAG, "onResponse: " + responseMap);
                        }
                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    call.cancel();
                    t.printStackTrace();
                }
            });
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.LANGUAGE_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                Log.d(TAG, "onActivityResult: " + data.getStringExtra("languagecode"));
                if(data.hasExtra("languagecode"))
                    languageCode = data.getStringExtra("languagecode");
                adapter.notifyDataSetChanged();
            }
        }
    }

    private void deleteFileForUri(Uri uri) {
        if (uri != null) {
            ContentResolver contentResolver = getContentResolver();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                if (contentResolver.delete(uri, null, null) > 0) {
                    Timber.i("Save to gallery: deleted %s", uri.getPath());
                } else {
                    Timber.i("Save to gallery: failed deleting %s", uri.getPath());
                }
            } else {
                /* For Android 11 (R) and above, use this snippet */
                        /*PendingIntent trashPendingIntent = MediaStore.createTrashRequest(contentResolver, Collections.singleton(mTempSavedFileUri), true);
                        try {
                            startIntentSenderForResult(trashPendingIntent.getIntentSender(), 120, null, 0, 0, 0);
                        } catch (IntentSender.SendIntentException e) {
                            e.printStackTrace();
                            Timber.e("Save to gallery: failed deleting %s", mTempSavedFileUri.getPath());
                        }*/
            }
        }
    }

    private void uploadChatImage(byte[] imageBytes, String fileName, String thumbnail, JSONObject jsonObject) {

        RequestBody requestFile = RequestBody.create(imageBytes, MediaType.parse("image/*"));
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_CHAT_IMAGE, "image.jpg", requestFile);
        RequestBody userId = RequestBody.create(GetSet.getUserId(), MediaType.parse("multipart/form-data"));
        ApiInterface uploadInterface = ApiClient.getUploadClient().create(ApiInterface.class);
        Call<Map<String, String>> call3 = uploadInterface.uploadChatImage(body, userId);

        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Map<String, String> data = response.body();
                Timber.d("uploadChatImage: %s", data);
                if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                    liveModel.updateImageUpload(jsonObject);
                    sendImageChat(jsonObject, data.get(Constants.TAG_USER_IMAGE), fileName);
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }

    ////// Addon voice message ///////////

/*    private void uploadAudioChat(byte[] audioBytes, String fileName, JSONObject jsonObject){
        RequestBody requestFile = RequestBody.create(MediaType.parse("audio/*"), audioBytes);
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_CHAT_AUDIO, fileName, requestFile);
        RequestBody userId = RequestBody.create(MediaType.parse("multipart/form-data"), GetSet.getUserId());
        Call<Map<String, String>> call3 = apiInterface.uploadChatImage(body, userId);

        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Map<String, String> data = response.body();
                Log.d(TAG, "onResponse: "+data);
                if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                    liveModel.updateImageUpload(jsonObject);
                    sendAudioChat(jsonObject, data.get(Constants.TAG_USER_IMAGE), fileName,data.get("audio_duration"));
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }*/

    private void uploadAudio(byte[] audioBytes, String fileName, JSONObject jsonObject) {
        RequestBody requestFile = RequestBody.create(audioBytes, MediaType.parse("audio/*"));
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_CHAT_IMAGE, "audio.mp3", requestFile);
        RequestBody userId = RequestBody.create(GetSet.getUserId(), MediaType.parse("multipart/form-data"));
        Log.d(TAG, "uploadAudio: "+new Gson().toJson(body));
        Call<Map<String, String>> call3 = apiInterface.uploadAudio(body, userId);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Map<String, String> data = response.body();
                    if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                        liveModel.updateImageUpload(jsonObject);
                        sendFileChat(jsonObject, data.get(Constants.TAG_USER_IMAGE));
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }


    private void sendChat(String type, String chatImage, String filePath, String thumbnail, String txt) {
        // Non-admin text uses new DM APIs/socket; Admin and other types keep legacy path.
        if (!isAdminChat && Constants.TAG_TEXT.equals(type)) {
            sendDmTextMessage(txt);
            return;
        }
        try {
            long unixStamp = System.currentTimeMillis() / 1000L;
            String utcTime = AppUtils.getCurrentUTCTime(this);
            String messageId = GetSet.getUserId() + unixStamp;
            String msg = "";
            switch (type) {
                case Constants.TAG_TEXT:
                    //msg = edtMessage.getText().toString();
                    msg = txt;
                    break;
                case Constants.TAG_IMAGE:
                    msg = chatImage;
                    break;
                case Constants.TAG_GIF:
                    msg = chatImage;
                    break;
                case Constants.TAG_AUDIO:
                    msg = getFileName(filePath);
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, GetSet.getName());
            json.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE_END, Constants.TAG_SEND);
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(msg));
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            Logging.i(TAG, "sendChat1: " + json);
            AppWebSocket.getInstance(this).send(json.toString());

            /*Add receiver info in DB*/
            json.put(Constants.TAG_USER_ID, partnerId);
            json.put(Constants.TAG_USER_NAME, partnerName);
            json.put(Constants.TAG_USER_IMAGE, partnerImage);
            /*Add original message to DB*/
            json.put(Constants.TAG_MESSAGE, msg);
            json.put(Constants.TAG_THUMBNAIL, thumbnail);
            json.put(Constants.TAG_DELIVERY_STATUS, Constants.TAG_SEND);
            json.put(Constants.TAG_PROGRESS, "");
            liveModel.addMessage(getApplicationContext(), json);
            liveModel.addRecentChat(json);
            recyclerView.smoothScrollToPosition(0);
            edtMessage.setText("");
        } catch (JSONException e) {
            Logging.e(TAG, "sendChat: " + e.getMessage());
        }
    }

    private void sendDmTextMessage(String text) {
        if (TextUtils.isEmpty(text) || TextUtils.isEmpty(partnerId)) {
            return;
        }
        if (TextUtils.isEmpty(conversationId)) {
            // Ensure conversation first, then send.
            HashMap<String, Object> body = new HashMap<>();
            body.put("user_id", GetSet.getUserId());
            body.put("receiver_id", partnerId);
            apiInterface.dmCreateOrGetConversation(body).enqueue(new Callback<DmConversationResponse>() {
                @Override
                public void onResponse(Call<DmConversationResponse> call, Response<DmConversationResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                            && response.body().getConversation() != null) {
                        conversationId = response.body().getConversation().getConversationId();
                    emitDmInboxOpen();
                        sendDmTextMessage(text);
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                }

                @Override
                public void onFailure(Call<DmConversationResponse> call, Throwable t) {
                    Timber.e(t, "dm conversation before send failed");
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            });
            return;
        }

        String clientId = "tmp_" + System.currentTimeMillis();
        pendingClientMessageId = clientId;
        ChatResponse optimistic = DmMapper.createOptimisticText(
                clientId, conversationId, partnerId, text, partnerImage, partnerName);
        if (chatList == null) {
            chatList = new ArrayList<>();
        }
        // Insert newest at index 0 (reverse layout). Keep profile header at end.
        prependDmMessageKeepingDates(optimistic);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        // Prevent EndlessRecycler from treating insert as "load more" → getmessages.
        if (endlessRecyclerOnScrollListener != null) {
            endlessRecyclerOnScrollListener.setLoading(true);
        }
        if (recyclerView != null) {
            recyclerView.smoothScrollToPosition(0);
        }
        edtMessage.setText("");

        // Guide: preferred WS message.send; REST /api/dm/sendmessage only if socket down.
        // Never call getmessages for send.
        boolean sentViaWs = DmWebSocketHelper.getInstance()
                .sendTextMessage(conversationId, partnerId, text);
        android.util.Log.e("DM_API", "send text via " + (sentViaWs ? "socket message.send" : "REST sendmessage"));
        if (!sentViaWs) {
            sendDmTextViaRest(text, clientId);
        } else {
            // If ack never arrives, REST fallback after short delay.
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (clientId.equals(pendingClientMessageId)) {
                    android.util.Log.e("DM_API", "send text REST fallback sendmessage (no ack)");
                    sendDmTextViaRest(text, clientId);
                }
            }, 4000);
        }
    }

    private void sendDmTextViaRest(String text, String clientId) {
        if (TextUtils.isEmpty(conversationId)) return;
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("receiver_id", partnerId);
        body.put("conversation_id", conversationId);
        body.put("type", "text");
        body.put("text", text);
        android.util.Log.e("DM_API", "POST /api/dm/sendmessage body=" + body);
        apiInterface.dmSendMessage(body).enqueue(new Callback<DmSendMessageResponse>() {
            @Override
            public void onResponse(Call<DmSendMessageResponse> call, Response<DmSendMessageResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getMessage() != null) {
                    applyDmAck(response.body().getMessage(), clientId);
                } else {
                    markDmSendFailed(clientId);
                }
            }

            @Override
            public void onFailure(Call<DmSendMessageResponse> call, Throwable t) {
                Timber.e(t, "dmSendMessage failed");
                markDmSendFailed(clientId);
            }
        });
    }

    /**
     * DM media: camera / gallery image or video.
     * Guide: upload-url → upload (presigned PUT or direct multipart) → message.send.
     */
    private void sendDmMediaFromPath(String localPath, String type, String mime, String fileName) {
        if (TextUtils.isEmpty(localPath) || TextUtils.isEmpty(partnerId)) return;
        if (TextUtils.isEmpty(conversationId)) {
            HashMap<String, Object> body = new HashMap<>();
            body.put("user_id", GetSet.getUserId());
            body.put("receiver_id", partnerId);
            apiInterface.dmCreateOrGetConversation(body).enqueue(new Callback<DmConversationResponse>() {
                @Override
                public void onResponse(Call<DmConversationResponse> call, Response<DmConversationResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                            && response.body().getConversation() != null) {
                        conversationId = response.body().getConversation().getConversationId();
                    emitDmInboxOpen();
                        sendDmMediaFromPath(localPath, type, mime, fileName);
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                }

                @Override
                public void onFailure(Call<DmConversationResponse> call, Throwable t) {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            });
            return;
        }

        File file = new File(localPath);
        if (!file.exists()) {
            App.makeToast(getString(R.string.something_went_wrong));
            return;
        }

        String clientId = "tmp_" + System.currentTimeMillis() + "_" + (++dmMediaSendSeq);
        pendingClientMessageId = clientId;
        // Video: extract a JPEG frame so the bubble never Glide-loads the .mp4 (wrong/stale flash).
        String thumb = localPath;
        if ("video".equals(type)) {
            String frameThumb = createLocalVideoThumbnail(localPath);
            if (!TextUtils.isEmpty(frameThumb)) {
                thumb = frameThumb;
            }
        }
        ChatResponse optimistic = DmMapper.createOptimisticMedia(
                clientId, conversationId, partnerId, type, localPath, thumb, partnerImage, partnerName);
        if (chatList == null) chatList = new ArrayList<>();
        prependDmMessageKeepingDates(optimistic);
        if (adapter != null) adapter.notifyDataSetChanged();
        if (endlessRecyclerOnScrollListener != null) {
            endlessRecyclerOnScrollListener.setLoading(true);
        }
        if (recyclerView != null) recyclerView.smoothScrollToPosition(0);

        long size = file.length();
        int[] wh = peekImageSize(localPath, type);
        HashMap<String, Object> urlBody = new HashMap<>();
        urlBody.put("user_id", GetSet.getUserId());
        urlBody.put("conversation_id", conversationId);
        urlBody.put("type", type);
        urlBody.put("mime", mime);
        urlBody.put("size", size);
        urlBody.put("file_name", fileName);

        apiInterface.dmUploadUrl(urlBody).enqueue(new Callback<DmUploadUrlResponse>() {
            @Override
            public void onResponse(Call<DmUploadUrlResponse> call, Response<DmUploadUrlResponse> response) {
                if (!response.isSuccessful() || response.body() == null || !response.body().isSuccess()) {
                    markDmSendFailed(clientId);
                    return;
                }
                DmUploadUrlResponse up = response.body();
                new Thread(() -> {
                    try {
                        String mediaUrl = uploadDmFileBytes(file, mime, up);
                        if (TextUtils.isEmpty(mediaUrl)) {
                            runOnUiThread(() -> markDmSendFailed(clientId));
                            return;
                        }
                        runOnUiThread(() -> finishDmMediaSend(clientId, type, mediaUrl, mime, size, wh[0], wh[1], fileName));
                    } catch (Exception e) {
                        Timber.e(e, "dm media upload failed");
                        runOnUiThread(() -> markDmSendFailed(clientId));
                    }
                }, "dm-media-upload").start();
            }

            @Override
            public void onFailure(Call<DmUploadUrlResponse> call, Throwable t) {
                Timber.e(t, "dmUploadUrl failed");
                markDmSendFailed(clientId);
            }
        });
    }

    private int[] peekImageSize(String path, String type) {
        int w = 0, h = 0;
        if ("image".equals(type)) {
            try {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(path, o);
                w = o.outWidth;
                h = o.outHeight;
            } catch (Exception ignored) {
            }
        }
        return new int[]{w, h};
    }

    /** JPEG frame from local video for chat bubble preview (not the .mp4 itself). */
    @Nullable
    private String createLocalVideoThumbnail(String videoPath) {
        if (TextUtils.isEmpty(videoPath)) return null;
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(videoPath);
            Bitmap frame = mmr.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) return null;
            String name = "vthumb_" + System.currentTimeMillis() + Utility.IMAGE_FORMAT;
            File out = storageUtils.saveImageInStorage(frame, name, Constants.TAG_SENT);
            if (!frame.isRecycled()) {
                frame.recycle();
            }
            return out != null ? out.getAbsolutePath() : null;
        } catch (Exception e) {
            Timber.e(e, "createLocalVideoThumbnail");
            return null;
        } finally {
            try {
                mmr.release();
            } catch (Exception ignored) {
            }
        }
    }

    private static boolean isLikelyVideoSource(@Nullable String pathOrUrl) {
        if (TextUtils.isEmpty(pathOrUrl)) return false;
        String p = pathOrUrl.toLowerCase();
        int q = p.indexOf('?');
        if (q > 0) p = p.substring(0, q);
        return p.endsWith(".mp4") || p.endsWith(".mov") || p.endsWith(".webm")
                || p.endsWith(".mkv") || p.endsWith(".3gp") || p.endsWith(".m4v")
                || p.contains("/video") || p.contains("video/");
    }

    private String uploadDmFileBytes(File file, String mime, DmUploadUrlResponse up) throws Exception {
        byte[] bytes = ByteStreams.toByteArray(new FileInputStream(file));
        if (up.isPresigned() && !TextUtils.isEmpty(up.getUploadUrl())) {
            okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
            okhttp3.Request put = new okhttp3.Request.Builder()
                    .url(up.getUploadUrl())
                    .put(RequestBody.create(bytes, MediaType.parse(mime)))
                    .build();
            try (okhttp3.Response resp = client.newCall(put).execute()) {
                if (!resp.isSuccessful()) {
                    throw new IOException("presigned upload failed " + resp.code());
                }
            }
            return up.getMediaUrl();
        }
        // direct multipart /api/dm/uploadfile
        RequestBody fileBody = RequestBody.create(bytes, MediaType.parse(mime));
        MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), fileBody);
        RequestBody userId = RequestBody.create(GetSet.getUserId(), MediaType.parse("text/plain"));
        RequestBody convId = RequestBody.create(conversationId, MediaType.parse("text/plain"));
        RequestBody fileKey = RequestBody.create(
                up.getFileKey() != null ? up.getFileKey() : "", MediaType.parse("text/plain"));
        Response<DmUploadFileResponse> resp = apiInterface.dmUploadFile(userId, convId, fileKey, part).execute();
        if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()
                && !TextUtils.isEmpty(resp.body().getMediaUrl())) {
            return resp.body().getMediaUrl();
        }
        // fallback to media_url from upload-url response
        return up.getMediaUrl();
    }

    private void finishDmMediaSend(String clientId, String type, String mediaUrl,
                                   String mime, long size, int width, int height, String fileName) {
        try {
            JSONObject meta = new JSONObject();
            meta.put("mime", mime);
            meta.put("size", size);
            if (width > 0) meta.put("width", width);
            if (height > 0) meta.put("height", height);
            meta.put("file_name", fileName);

            boolean sentViaWs = DmWebSocketHelper.getInstance()
                    .sendMediaMessage(conversationId, partnerId, type, mediaUrl, meta);
            if (!sentViaWs) {
                sendDmMediaViaRest(clientId, type, mediaUrl, meta);
            } else {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (clientId.equals(pendingClientMessageId)) {
                        sendDmMediaViaRest(clientId, type, mediaUrl, meta);
                    }
                }, 4000);
            }
        } catch (Exception e) {
            Timber.e(e, "finishDmMediaSend");
            markDmSendFailed(clientId);
        }
    }

    private void sendDmMediaViaRest(String clientId, String type, String mediaUrl, JSONObject meta) {
        if (TextUtils.isEmpty(conversationId)) return;
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("receiver_id", partnerId);
        body.put("conversation_id", conversationId);
        body.put("type", type);
        body.put("text", "");
        body.put("media_url", mediaUrl);
        if (meta != null) {
            try {
                HashMap<String, Object> metaMap = new HashMap<>();
                if (meta.has("mime")) metaMap.put("mime", meta.optString("mime"));
                if (meta.has("size")) metaMap.put("size", meta.optLong("size"));
                if (meta.has("width")) metaMap.put("width", meta.optInt("width"));
                if (meta.has("height")) metaMap.put("height", meta.optInt("height"));
                if (meta.has("file_name")) metaMap.put("file_name", meta.optString("file_name"));
                body.put("media_meta", metaMap);
            } catch (Exception ignored) {
            }
        }
        apiInterface.dmSendMessage(body).enqueue(new Callback<DmSendMessageResponse>() {
            @Override
            public void onResponse(Call<DmSendMessageResponse> call, Response<DmSendMessageResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getMessage() != null) {
                    applyDmAck(response.body().getMessage(), clientId);
                } else {
                    markDmSendFailed(clientId);
                }
            }

            @Override
            public void onFailure(Call<DmSendMessageResponse> call, Throwable t) {
                Timber.e(t, "dmSendMessage media failed");
                markDmSendFailed(clientId);
            }
        });
    }

    private void keepOptimisticBubbleTime(@Nullable ChatResponse previous, @NonNull ChatResponse mapped) {
        if (previous == null || mapped == null) return;
        if (TextUtils.isEmpty(previous.getChatTime())) return;
        String id = previous.getMessageId();
        boolean optimisticId = !TextUtils.isEmpty(id)
                && (id.startsWith("tmp_") || id.startsWith("share_"));
        boolean sending = Constants.TAG_SENDING.equals(previous.getDeliveryStatus());
        if (!optimisticId && !sending) return;
        mapped.setChatTime(previous.getChatTime());
        mapped.setCreatedAt(previous.getChatTime());
    }

    private void applyDmAck(DmMessage message, String preferredClientId) {
        if (message == null || chatList == null) return;
        ChatResponse mapped = DmMapper.toChatMessage(message, partnerImage, partnerName);
        int replaceIndex = -1;
        if (!TextUtils.isEmpty(preferredClientId)) {
            for (int i = 0; i < chatList.size(); i++) {
                if (preferredClientId.equals(chatList.get(i).getMessageId())) {
                    replaceIndex = i;
                    break;
                }
            }
        }
        if (replaceIndex < 0) {
            for (int i = 0; i < chatList.size(); i++) {
                ChatResponse c = chatList.get(i);
                if (c != null && Constants.TAG_SENDING.equals(c.getDeliveryStatus())
                        && Constants.TAG_TEXT.equals(c.getMessageType())
                        && TextUtils.equals(c.getMessage(), message.getText())) {
                    replaceIndex = i;
                    break;
                }
            }
        }
        // Multi media send: match oldest optimistic media of same type when client id raced
        if (replaceIndex < 0 && mapped.getMessageType() != null
                && (Constants.TAG_IMAGE.equals(mapped.getMessageType())
                || Constants.TAG_VIDEO.equals(mapped.getMessageType())
                || Constants.TAG_GIF.equals(mapped.getMessageType())
                || "sticker".equals(mapped.getMessageType()))) {
            for (int i = chatList.size() - 1; i >= 0; i--) {
                ChatResponse c = chatList.get(i);
                if (c == null) continue;
                if (Constants.TAG_SENDING.equals(c.getDeliveryStatus())
                        && mapped.getMessageType().equals(c.getMessageType())
                        && !TextUtils.isEmpty(c.getMessageId())
                        && c.getMessageId().startsWith("tmp_")) {
                    replaceIndex = i;
                    break;
                }
            }
        }
        // Deduplicate if ack arrives after REST already applied.
        for (int i = 0; i < chatList.size(); i++) {
            if (mapped.getMessageId() != null && mapped.getMessageId().equals(chatList.get(i).getMessageId())) {
                ChatResponse previous = chatList.get(i);
                if (previous != null && Constants.TAG_VIDEO.equals(mapped.getMessageType())
                        && !TextUtils.isEmpty(previous.getThumbnail())
                        && !isLikelyVideoSource(previous.getThumbnail())
                        && (TextUtils.isEmpty(mapped.getThumbnail())
                        || isLikelyVideoSource(mapped.getThumbnail()))) {
                    mapped.setThumbnail(previous.getThumbnail());
                }
                keepOptimisticBubbleTime(previous, mapped);
                chatList.set(i, mapped);
                if (adapter != null) adapter.notifyItemChanged(i);
                if (preferredClientId != null && preferredClientId.equals(pendingClientMessageId)) {
                    pendingClientMessageId = null;
                }
                return;
            }
        }
        if (replaceIndex >= 0) {
            ChatResponse previous = chatList.get(replaceIndex);
            // Keep local video frame thumb while socket/API only returns .mp4 media_url
            if (previous != null && Constants.TAG_VIDEO.equals(mapped.getMessageType())
                    && !TextUtils.isEmpty(previous.getThumbnail())
                    && !isLikelyVideoSource(previous.getThumbnail())
                    && (TextUtils.isEmpty(mapped.getThumbnail())
                    || isLikelyVideoSource(mapped.getThumbnail()))) {
                mapped.setThumbnail(previous.getThumbnail());
            }
            keepOptimisticBubbleTime(previous, mapped);
            chatList.set(replaceIndex, mapped);
        } else {
            prependDmMessageKeepingDates(mapped);
        }
        if (preferredClientId != null && preferredClientId.equals(pendingClientMessageId)) {
            pendingClientMessageId = null;
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void markDmSendFailed(String clientId) {
        if (chatList == null || TextUtils.isEmpty(clientId)) return;
        for (int i = 0; i < chatList.size(); i++) {
            ChatResponse c = chatList.get(i);
            if (c != null && clientId.equals(c.getMessageId())) {
                c.setDeliveryStatus(TAG_DELIVERY_FAILED);
                c.setProgress(TAG_DELIVERY_FAILED);
                if (adapter != null) adapter.notifyItemChanged(i);
                break;
            }
        }
        if (clientId.equals(pendingClientMessageId)) {
            pendingClientMessageId = null;
        }
    }

    private void handleDmSocketEvent(String event, JSONObject data) {
        if (isAdminChat || data == null || TextUtils.isEmpty(event)) return;
        String eventConversationId = data.optString("conversation_id", "");
        if (!TextUtils.isEmpty(conversationId) && !TextUtils.isEmpty(eventConversationId)
                && !conversationId.equals(eventConversationId)) {
            // share.ack may wrap multiple conversations — still parse below for matching peer
            if (!Constants.DM_EVENT_SHARE_ACK.equals(event)
                    && !"share.result".equals(event)
                    && !"share.sent".equals(event)) {
                return;
            }
        }
        try {
            switch (event) {
                case Constants.DM_EVENT_MESSAGE_ACK: {
                    DmMessage msg = parseDmMessageFromSocketData(data);
                    applyDmAck(msg, pendingClientMessageId);
                    break;
                }
                case Constants.DM_EVENT_SHARE_ACK:
                case "share.result":
                case "share.sent": {
                    applyDmShareAck(data);
                    break;
                }
                case Constants.DM_EVENT_MESSAGE_NEW: {
                    DmMessage msg = parseDmMessageFromSocketData(data);
                    if (msg == null || TextUtils.isEmpty(msg.getMessageId())) return;
                    if (!isDmMessageForOpenChat(msg, eventConversationId)) return;
                    if (chatList != null) {
                        for (ChatResponse existing : chatList) {
                            if (msg.getMessageId().equals(existing.getMessageId())) {
                                return;
                            }
                        }
                    }
                    // Replace optimistic share_* bubble if same media/text
                    if (replaceOptimisticShareBubble(msg)) {
                        break;
                    }
                    ChatResponse mapped = DmMapper.toChatMessage(msg, partnerImage, partnerName);
                    if (chatList == null) chatList = new ArrayList<>();
                    prependDmMessageKeepingDates(mapped);
                    if (adapter != null) adapter.notifyDataSetChanged();
                    if (recyclerView != null) recyclerView.smoothScrollToPosition(0);
                    boolean mine = mapped != null && (Constants.TAG_SEND.equals(mapped.getMessageEnd())
                            || TextUtils.equals(GetSet.getUserId(), mapped.getSender_id()));
                    if (!mine && !TextUtils.isEmpty(conversationId)) {
                        DmWebSocketHelper.getInstance().sendDelivered(conversationId, msg.getMessageId());
                        DmWebSocketHelper.getInstance().sendRead(conversationId, msg.getMessageId());
                    }
                    break;
                }
                case Constants.DM_EVENT_MESSAGE_DELIVERED: {
                    String messageId = data.optString("message_id", "");
                    updateDmDeliveryStatus(messageId, Constants.TAG_SEND);
                    break;
                }
                case Constants.DM_EVENT_MESSAGE_READ: {
                    // Guide: Receiver → Server → Sender (up_to_message_id)
                    String upTo = data.optString("up_to_message_id", "");
                    applyDmReadUpTo(upTo);
                    break;
                }
                case Constants.DM_EVENT_TYPING_START: {
                    // Guide: show Typing... in txtSubTitle (not legacy txtTyping)
                    if (isDmTypingEventForOpenChat(data)) {
                        applyDmPeerTypingUi(true);
                    }
                    break;
                }
                case Constants.DM_EVENT_TYPING_STOP: {
                    if (isDmTypingEventForOpenChat(data)) {
                        applyDmPeerTypingUi(false);
                    }
                    break;
                }
                case Constants.DM_EVENT_PRESENCE: {
                    // Socket 7 (server → client): { user_id, online } — only update open peer
                    DmWebSocketHelper.printSocket("presence (listen)", data);
                    if (!isDmPresenceEventForOpenPeer(data)) {
                        break;
                    }
                    boolean online = parseDmPresenceOnline(data);
                    updateDmPresenceUi(online);
                    break;
                }
                default:
                    break;
            }
        } catch (Exception e) {
            DmWebSocketHelper.printSocket(event,
                    "{\"error\":\"" + e.getMessage() + "\",\"data\":" + data + "}");
        }
    }

    private void updateDmDeliveryStatus(String messageId, String status) {
        if (TextUtils.isEmpty(messageId) || chatList == null) return;
        for (int i = 0; i < chatList.size(); i++) {
            ChatResponse c = chatList.get(i);
            if (c != null && messageId.equals(c.getMessageId())) {
                c.setDeliveryStatus(status);
                if (adapter != null) adapter.notifyItemChanged(i);
                break;
            }
        }
    }

    /** Parse message from flat data or nested {@code message}/{@code result} objects. */
    @Nullable
    private DmMessage parseDmMessageFromSocketData(@NonNull JSONObject data) {
        try {
            JSONObject msgObj = data.optJSONObject("message");
            if (msgObj == null) msgObj = data.optJSONObject("result");
            if (msgObj != null) {
                return new Gson().fromJson(msgObj.toString(), DmMessage.class);
            }
            return new Gson().fromJson(data.toString(), DmMessage.class);
        } catch (Exception e) {
            Timber.e(e, "parseDmMessageFromSocketData");
            return null;
        }
    }

    private boolean isDmMessageForOpenChat(@NonNull DmMessage msg, String eventConversationId) {
        String cid = !TextUtils.isEmpty(eventConversationId)
                ? eventConversationId
                : msg.getConversationId();
        if (!TextUtils.isEmpty(conversationId) && !TextUtils.isEmpty(cid)) {
            return conversationId.equals(cid);
        }
        if (TextUtils.isEmpty(partnerId)) return false;
        String sid = msg.getSenderId();
        String rid = msg.getReceiverId();
        return (TextUtils.equals(sid, GetSet.getUserId()) && TextUtils.equals(rid, partnerId))
                || (TextUtils.equals(sid, partnerId) && TextUtils.equals(rid, GetSet.getUserId()));
    }

    /** Replace local share_* optimistic row when real message.new/ack arrives. */
    private boolean replaceOptimisticShareBubble(@NonNull DmMessage msg) {
        if (chatList == null) return false;
        ChatResponse mapped = DmMapper.toChatMessage(msg, partnerImage, partnerName);
        String mediaOrText = Constants.TAG_TEXT.equals(mapped.getMessageType())
                ? mapped.getMessage()
                : (!TextUtils.isEmpty(mapped.getMessage()) ? mapped.getMessage() : mapped.getThumbnail());
        for (int i = 0; i < chatList.size(); i++) {
            ChatResponse c = chatList.get(i);
            if (c == null || TextUtils.isEmpty(c.getMessageId()) || !c.getMessageId().startsWith("share_")) {
                continue;
            }
            boolean sameType = TextUtils.equals(c.getMessageType(), mapped.getMessageType());
            boolean sameBody = TextUtils.equals(c.getMessage(), mediaOrText)
                    || TextUtils.equals(c.getThumbnail(), mediaOrText)
                    || TextUtils.equals(c.getMessage(), mapped.getMessage());
            if (sameType && sameBody) {
                keepOptimisticBubbleTime(c, mapped);
                chatList.set(i, mapped);
                if (adapter != null) adapter.notifyItemChanged(i);
                return true;
            }
        }
        return false;
    }

    /**
     * share.ack / share.result may return {@code sent:[{receiver_id,conversation_id,message_id,...}]}.
     * Apply rows that belong to the open chat.
     */
    private void applyDmShareAck(@NonNull JSONObject data) {
        try {
            // Single message payload
            DmMessage single = parseDmMessageFromSocketData(data);
            if (single != null && !TextUtils.isEmpty(single.getMessageId())
                    && isDmMessageForOpenChat(single, data.optString("conversation_id", ""))) {
                if (!replaceOptimisticShareBubble(single)) {
                    if (chatList != null) {
                        for (ChatResponse existing : chatList) {
                            if (single.getMessageId().equals(existing.getMessageId())) return;
                        }
                    }
                    ChatResponse mapped = DmMapper.toChatMessage(single, partnerImage, partnerName);
                    if (chatList == null) chatList = new ArrayList<>();
                    prependDmMessageKeepingDates(mapped);
                    if (adapter != null) adapter.notifyDataSetChanged();
                    if (recyclerView != null) recyclerView.smoothScrollToPosition(0);
                }
                return;
            }

            org.json.JSONArray sent = data.optJSONArray("sent");
            if (sent == null) return;
            for (int i = 0; i < sent.length(); i++) {
                JSONObject item = sent.optJSONObject(i);
                if (item == null || !item.optBoolean("ok", true)) continue;
                String rid = item.optString("receiver_id", "");
                String cid = item.optString("conversation_id", "");
                String mid = item.optString("message_id", "");
                if (TextUtils.isEmpty(mid)) continue;
                boolean forThis = (!TextUtils.isEmpty(conversationId) && conversationId.equals(cid))
                        || (!TextUtils.isEmpty(partnerId) && partnerId.equals(rid));
                if (!forThis) continue;
                if (chatList != null) {
                    boolean exists = false;
                    for (ChatResponse existing : chatList) {
                        if (mid.equals(existing.getMessageId())) {
                            exists = true;
                            break;
                        }
                    }
                    if (exists) continue;
                }
                // Upgrade matching share_* optimistic id if present
                if (chatList != null) {
                    for (int j = 0; j < chatList.size(); j++) {
                        ChatResponse c = chatList.get(j);
                        if (c != null && !TextUtils.isEmpty(c.getMessageId())
                                && c.getMessageId().startsWith("share_")) {
                            c.setMessageId(mid);
                            if (!TextUtils.isEmpty(cid)) c.setChatId(cid);
                            c.setDeliveryStatus(Constants.TAG_SEND);
                            c.setProgress(Constants.TAG_COMPLETED);
                            if (adapter != null) adapter.notifyItemChanged(j);
                            return;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Timber.e(e, "applyDmShareAck");
        }
    }

    /**
     * Guide message.read: mark our sent messages as read up to {@code upToMessageId}
     * (newest-first list: that item and all older sent items).
     */
    private void applyDmReadUpTo(String upToMessageId) {
        if (isAdminChat || TextUtils.isEmpty(upToMessageId) || chatList == null) return;
        int upToIndex = -1;
        for (int i = 0; i < chatList.size(); i++) {
            ChatResponse c = chatList.get(i);
            if (c != null && upToMessageId.equals(c.getMessageId())) {
                upToIndex = i;
                break;
            }
        }
        if (upToIndex < 0) return;
        boolean changed = false;
        for (int i = upToIndex; i < chatList.size(); i++) {
            ChatResponse c = chatList.get(i);
            if (c == null) continue;
            String type = c.getMessageType();
            if (TAG_CHAT_PROFILE_HEADER.equals(type) || Constants.TAG_DATE.equals(type)) continue;
            boolean mine = Constants.TAG_SEND.equals(c.getMessageEnd())
                    || TextUtils.equals(GetSet.getUserId(), c.getSender_id());
            if (!mine) continue;
            if (!Constants.TAG_READ.equals(c.getDeliveryStatus())) {
                c.setDeliveryStatus(Constants.TAG_READ);
                changed = true;
            }
        }
        if (changed && adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void sendImageChat(JSONObject jsonObject, String chatImage, String fileName) {
        try {
            String utcTime = jsonObject.getString(Constants.TAG_CHAT_TIME);
            String messageId = jsonObject.getString(Constants.TAG_MSG_ID);
            String msg = "";
            String type = jsonObject.getString(Constants.TAG_MSG_TYPE);
            switch (type) {
                case Constants.TAG_TEXT:
                    msg = edtMessage.getText().toString();
                    break;
                case Constants.TAG_IMAGE:
                    msg = chatImage;
                    break;
                case Constants.TAG_GIF:
                    msg = chatImage;
                    break;
                case Constants.TAG_AUDIO:
                    msg = fileName;
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, GetSet.getName());
            json.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(msg));
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            Logging.i(TAG, "sendImageChat: " + json);
            AppWebSocket.getInstance(this).send(json.toString());
            dbHelper.updateMessage(messageId, Constants.TAG_PROGRESS, Constants.TAG_COMPLETED);
            recyclerView.smoothScrollToPosition(0);
        } catch (JSONException e) {
            Logging.e(TAG, "sendImageChat: " + e.getMessage());
        }
    }

    //////Addon voice message ///////////

    private void sendFileChat(JSONObject jsonObject, String file) {
        try {
            String utcTime = jsonObject.getString(Constants.TAG_CHAT_TIME);
            String messageId = jsonObject.getString(Constants.TAG_MSG_ID);
            String msg = "";
            String type = jsonObject.getString(Constants.TAG_MSG_TYPE);
            switch (type) {
                case Constants.TAG_TEXT:
                    msg = edtMessage.getText().toString();
                    break;
                case Constants.TAG_IMAGE:
                    msg = file;
                    break;
                case Constants.TAG_GIF:
                    msg = file;
                    break;
                case Constants.TAG_AUDIO:
                    msg = file;
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            json.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(msg));
            json.put(Constants.TAG_CHAT_TIME, utcTime);

            if (type.equals("audio"))
                json.put(Constants.TAG_SOUND_DURATION, Float.valueOf(socketDuration));

            Logging.i(TAG, "sendFileChat: " + json);
            AppWebSocket.getInstance(this).send(json.toString());
            dbHelper.updateMessage(messageId, Constants.TAG_PROGRESS, Constants.TAG_COMPLETED);
            recyclerView.smoothScrollToPosition(0);
        } catch (JSONException e) {
            Logging.e(TAG, "sendFileChat: " + e.getMessage());
        }
    }

    private JSONObject updateDB(String type, String chatImage, String filePath,
                                String thumbnail, String progress) {
        JSONObject json = new JSONObject();
        try {
            long unixStamp = System.currentTimeMillis() / 1000L;
            String utcTime = AppUtils.getCurrentUTCTime(this);
            String messageId = GetSet.getUserId() + unixStamp;
            String msg = "";
            switch (type) {
                case Constants.TAG_TEXT:
                    msg = edtMessage.getText().toString();
                    break;
                case Constants.TAG_IMAGE:
                    msg = chatImage;
                    break;
                case Constants.TAG_GIF:
                    msg = chatImage;
                    break;
                case Constants.TAG_AUDIO:
                    msg = getFileName(filePath);
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE_END, Constants.TAG_SEND);
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            json.put(Constants.TAG_USER_ID, partnerId);
            json.put(Constants.TAG_USER_NAME, partnerName);
            json.put(Constants.TAG_USER_IMAGE, partnerImage);
            /*Add original message to DB*/
            json.put(Constants.TAG_MESSAGE, msg);
            json.put(Constants.TAG_THUMBNAIL, thumbnail);
            json.put(Constants.TAG_DELIVERY_STATUS, Constants.TAG_UNREAD);
            json.put(Constants.TAG_PROGRESS, progress);
            liveModel.addMessage(getApplicationContext(), json);
            liveModel.addRecentChat(json);
            recyclerView.smoothScrollToPosition(0);
        } catch (JSONException e) {
            Logging.e(TAG, "updateDB: " + e.getMessage());
        }
        return json;
    }

    private String getFileName(String url) {
        String imgSplit = url;
        int endIndex = imgSplit.lastIndexOf("/");
        if (endIndex != -1) {
            imgSplit = imgSplit.substring(endIndex + 1);
        }
        return imgSplit;
    }

    private void showAttachment() {
        // Prepare the View for the animation
        attachLay.setVisibility(View.VISIBLE);
        // Start the animation
        attachLay.animate()
                .translationX(0)
                .alpha(1.0f)
                .setDuration(100)
                .setListener(null);
    }

    private void hideAttachment() {
        attachLay.animate()
                .translationX(-100)
                .setDuration(100)
                .alpha(1.0f)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        attachLay.setVisibility(GONE);
                    }
                });
    }

    private void toggleChatAttachMenu() {
        if (isChatAttachMenuOpen) {
            hideChatAttachMenu();
        } else {
            showChatAttachMenu();
        }
    }

    private void showChatAttachMenu() {
        if (chatAttachMenu == null) return;
        hideKeyboard(ChatActivity.this);
        isChatAttachMenuOpen = true;
        // Override bottomLay's forced LTR so Camera→GIF / Stickers mirror in Arabic
        chatAttachMenu.setLayoutDirection(
                LocaleManager.isRtlLanguage(this)
                        ? View.LAYOUT_DIRECTION_RTL
                        : View.LAYOUT_DIRECTION_LTR);
        chatAttachMenu.setVisibility(View.VISIBLE);
        chatAttachMenu.setAlpha(0f);
        chatAttachMenu.animate().alpha(1f).setDuration(150).start();
        if (btnAdd != null) {
            btnAdd.setImageResource(R.drawable.ic_close);
        }
    }

    private void hideChatAttachMenu() {
        if (chatAttachMenu == null) return;
        isChatAttachMenuOpen = false;
        if (btnAdd != null) {
            btnAdd.setImageResource(R.drawable.ic_add_white);
        }
        chatAttachMenu.animate()
                .alpha(0f)
                .setDuration(120)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        if (!isChatAttachMenuOpen && chatAttachMenu != null) {
                            chatAttachMenu.setVisibility(GONE);
                            chatAttachMenu.setAlpha(1f);
                        }
                    }
                })
                .start();
    }

    private void openChatCameraCapture() {
        // Camera capture writes to app FileProvider storage — only CAMERA is required.
        // Do not require READ_MEDIA_* here (that caused "Media Permissions Denied").
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                if (PermissionsUtils.checkStoragePermission(ChatActivity.this)) {
                    takeCameraPictures();
                } else {
                    requestStoragePermissions();
                }
            } else {
                takeCameraPictures();
            }
        } else {
            requestCameraPermission();
        }
    }

    private void openChatPhotoPicker() {
        dmPickVideo = false;
        if (PermissionsUtils.checkStoragePermission(ChatActivity.this)) {
            // Local images by folder + multi-select, then send all chosen photos
            FilePickerBuilder.getInstance()
                    .setMaxCount(10)
                    .setActivityTheme(R.style.MainTheme)
                    .setActivityTitle(getString(R.string.please_select_media))
                    .enableVideoPicker(false)
                    .enableImagePicker(true)
                    .enableCameraSupport(false)
                    .showGifs(false)
                    .showFolderView(true)
                    .enableSelectAll(true)
                    .withOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
                    .pickPhoto(this, galleryIntentLauncher);
        } else {
            allrequestMediaPermissions();
        }
    }

    private void openChatVideoPicker() {
        dmPickVideo = true;
        if (PermissionsUtils.checkStoragePermission(ChatActivity.this)) {
            FilePickerBuilder.getInstance()
                    .setMaxCount(1)
                    .setActivityTheme(R.style.MainTheme)
                    .setActivityTitle(getString(R.string.please_select_media))
                    .enableVideoPicker(true)
                    .enableImagePicker(false)
                    .enableCameraSupport(false)
                    .showGifs(false)
                    .showFolderView(false)
                    .enableSelectAll(false)
                    .withOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
                    .pickPhoto(this, galleryIntentLauncher);
        } else {
            allrequestMediaPermissions();
        }
    }

    /**
     * Chat-only GIPHY/Stickers sheet (does not touch home comment picker).
     * @param openStickersTab true → Stickers tab first; false → GIPHY tab first
     */
    private void openChatGiphyPicker(boolean openStickersTab) {
        if (isAdminChat) {
            // Admin keeps legacy Giphy SDK dialog
            giphyDialogFragment = GiphyDialogFragment.Companion.newInstance(settings, Constants.KEY_GIPHY_API, false);
            giphyDialogFragment.show(getSupportFragmentManager(), "giphy_dialog");
            giphyDialogFragment.setGifSelectionListener(this);
            return;
        }
        ChatGiphyPickerHelper.show(this, openStickersTab,
                (originalUrl, width, height, isSticker) -> {
                    String type = isSticker ? "sticker" : "gif";
                    sendDmGifOrSticker(originalUrl, type, width, height);
                });
    }

    /**
     * Guide: type gif|sticker + media_url via WS message.send (REST fallback).
     * Giphy CDN URL is used directly as media_url (already hosted).
     */
    private void sendDmGifOrSticker(String mediaUrl, String type, int width, int height) {
        if (TextUtils.isEmpty(mediaUrl) || TextUtils.isEmpty(partnerId)) return;
        if (TextUtils.isEmpty(conversationId)) {
            HashMap<String, Object> body = new HashMap<>();
            body.put("user_id", GetSet.getUserId());
            body.put("receiver_id", partnerId);
            apiInterface.dmCreateOrGetConversation(body).enqueue(new Callback<DmConversationResponse>() {
                @Override
                public void onResponse(Call<DmConversationResponse> call, Response<DmConversationResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                            && response.body().getConversation() != null) {
                        conversationId = response.body().getConversation().getConversationId();
                    emitDmInboxOpen();
                        sendDmGifOrSticker(mediaUrl, type, width, height);
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                }

                @Override
                public void onFailure(Call<DmConversationResponse> call, Throwable t) {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            });
            return;
        }

        String clientId = "tmp_" + System.currentTimeMillis() + "_" + (++dmMediaSendSeq);
        pendingClientMessageId = clientId;
        ChatResponse optimistic = DmMapper.createOptimisticMedia(
                clientId, conversationId, partnerId, type, mediaUrl, mediaUrl, partnerImage, partnerName);
        if (chatList == null) chatList = new ArrayList<>();
        prependDmMessageKeepingDates(optimistic);
        if (adapter != null) adapter.notifyDataSetChanged();
        if (endlessRecyclerOnScrollListener != null) {
            endlessRecyclerOnScrollListener.setLoading(true);
        }
        if (recyclerView != null) recyclerView.smoothScrollToPosition(0);

        try {
            JSONObject meta = new JSONObject();
            meta.put("mime", "image/gif");
            if (width > 0) meta.put("width", width);
            if (height > 0) meta.put("height", height);
            meta.put("file_name", type + "_" + System.currentTimeMillis() + ".gif");

            boolean sentViaWs = DmWebSocketHelper.getInstance()
                    .sendMediaMessage(conversationId, partnerId, type, mediaUrl, meta);
            if (!sentViaWs) {
                sendDmMediaViaRest(clientId, type, mediaUrl, meta);
            } else {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (clientId.equals(pendingClientMessageId)) {
                        sendDmMediaViaRest(clientId, type, mediaUrl, meta);
                    }
                }, 4000);
            }
        } catch (Exception e) {
            Timber.e(e, "sendDmGifOrSticker");
            markDmSendFailed(clientId);
        }
    }

    public void showLoading() {
        /*Disable touch options*/
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public void hideLoading() {
        /*Enable touch options*/
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    @Override
    public void onWebSocketConnected() {

    }

    @Override
    public void onWebSocketMessage(String message) {
        Log.e("checkisReceive","-"+message);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                socketmessages = true;
                JSONObject jsonObject = null;
                try {
                    jsonObject = new JSONObject(message);
                    String type = jsonObject.getString(Constants.TAG_TYPE);
                    if (!isAdminChat) {
                        firstcall = 0;
                        switch (type) {
                            case Constants.TAG_RECEIVE_CHAT:
                                recyclerView.smoothScrollToPosition(0);
                                if (blockStatus != null && blockStatus.equals(Constants.TAG_FALSE)) {
                                    sendReadStatus();
                                }
                                break;
                            case Constants.TAG_lISTEN_TYPING:
                                if (jsonObject.getString(Constants.TAG_RECEIVER_ID).equals(GetSet.getUserId())) {
                                    if (blockStatus.equals(Constants.TAG_FALSE)) {
                                        if (jsonObject.getString(Constants.TAG_TYPING_STATUS).equals(Constants.TAG_TYPING)) {
                                            txtSubTitle.setVisibility(GONE);
                                            txtTyping.setVisibility(View.VISIBLE);
                                        } else {
                                            new Handler().postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    txtTyping.setVisibility(GONE);
                                                 //   txtSubTitle.setVisibility(View.VISIBLE);
                                                }
                                            }, 1000);
                                        }
                                    } else {
                                        txtTyping.setVisibility(GONE);
                                    }
                                }
                                break;
                            case Constants.TAG_PROFILE_STATUS:
                                if (jsonObject.optString(Constants.TAG_ONLINE_STATUS).equals(Constants.TAG_TRUE)) {

                                    /*chat translation*/
                                    from = true;

                                    if (txtTyping.getVisibility() != View.VISIBLE) {
                                      //  txtSubTitle.setVisibility(View.VISIBLE);
                                        txtSubTitle.setText(getString(R.string.online));
                                    } else {
                                        txtSubTitle.setVisibility(GONE);
                                    }
                                } else if (jsonObject.getString(Constants.TAG_ONLINE_STATUS).equals(Constants.TAG_FALSE)) {
                                    txtSubTitle.setVisibility(GONE);
                                } else {
                                    if (txtTyping.getVisibility() != View.VISIBLE) {
                                      //  txtSubTitle.setVisibility(View.VISIBLE);
                                        txtSubTitle.setText(getString(R.string.last_seen_at) + " " + AppUtils.getRecentDate(getApplicationContext(),
                                                AppUtils.getTimeFromUTC(getApplicationContext(), jsonObject.optString(Constants.TAG_ONLINE_STATUS))).toLowerCase());
                                    }
                                }
                                break;
                            case Constants.TAG_RECEIVE_READ_STATUS:
                                liveModel.changeSentStatus();
                                break;
                            case Constants.TAG_OFFLINE_READ_STATUS:
                                liveModel.changeSentStatus();
                                break;
                        }
                    }
                } catch (
                        JSONException e) {
                    Log.e(TAG, "onWebSocketMessage: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    public void onWebSocketClose() {

    }

    @Override
    public void onWebSocketError(String description) {

    }

    private void requestCameraPermission() {
        // Chat camera capture only needs CAMERA (photo saved via FileProvider).
        cameraPermissionResult.launch(PermissionsUtils.CAMERA_PERMISSION);
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            storagePermissionResult.launch(PermissionsUtils.READ_STORAGE_PERMISSION);
        } else {
            storagePermissionResult.launch(PermissionsUtils.READ_WRITE_PERMISSIONS);
        }
    }

    public void requestAudioPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ActivityCompat.requestPermissions(this, PermissionsUtils.AUDIO_RECORD_V11_PERMISSION, PermissionsUtils.RECORD_PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this, PermissionsUtils.AUDIO_RECORD_PERMISSION, PermissionsUtils.RECORD_PERMISSION_REQUEST_CODE);
        }
    }

//    @Override
//    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//        switch (requestCode) {
//            case Constants.STORAGE_REQUEST_CODE:
//                if (checkPermissions(permissions)) {
//                    pickImage();
//                } else {
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                        if (shouldShowRequestPermissionRationale(CAMERA) &&
//                                shouldShowRequestPermissionRationale(WRITE_EXTERNAL_STORAGE)) {
//                            requestPermissions(permissions, Constants.STORAGE_REQUEST_CODE);
//                        } else {
//                            App.makeToast(getString(R.string.camera_storage_error));
//                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
//                            startActivity(i);
//                        }
//                    }
//                }
//                break;
//            case PermissionsUtils.RECORD_PERMISSION_REQUEST_CODE: {
//                int permissionAudio = ContextCompat.checkSelfPermission(ChatActivity.this,
//                        RECORD_AUDIO);
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                    int permissionStorage = ContextCompat.checkSelfPermission(ChatActivity.this,
//                            READ_EXTERNAL_STORAGE);
//                    if (permissionAudio != PackageManager.PERMISSION_GRANTED ||
//                            permissionStorage != PackageManager.PERMISSION_GRANTED) {
//                        if (shouldShowRequestPermissionRationale(RECORD_AUDIO) || shouldShowRequestPermissionRationale(READ_EXTERNAL_STORAGE)) {
//                            requestAudioPermission();
//                        } else {
//                            App.makeToast(getString(R.string.audio_record_permission_error));
//                        }
//                    }
//                } else {
//                    int permissionStorage = ContextCompat.checkSelfPermission(ChatActivity.this,
//                            WRITE_EXTERNAL_STORAGE);
//                    if (permissionAudio != PackageManager.PERMISSION_GRANTED ||
//                            permissionStorage != PackageManager.PERMISSION_GRANTED) {
//                        if (ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, RECORD_AUDIO) ||
//                                ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, WRITE_EXTERNAL_STORAGE)) {
//                            requestAudioPermission();
//                        } else {
//                            App.makeToast(getString(R.string.audio_record_permission_error));
//                        }
//                    }
//                }
    ////                setVoiceRecorder();
//            }
//            break;
//        }
//    }

    public boolean checkPermissions(String[] permissions) {
        boolean permissionGranted = true;
        for (String permission : permissions) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), permission) != PackageManager.PERMISSION_GRANTED) {
                permissionGranted = false;
                break;
            }
        }
        return permissionGranted;
    }

    public String getPartnerId() {
        return partnerId;
    }

    /** Open DM conversation id (for FCM suppress when already in this chat). */
    public String getConversationId() {
        return conversationId;
    }

    @Override
    public void onAudioComplete() {
        state = recyclerView.getLayoutManager().onSaveInstanceState();
        // Main position of RecyclerView when loaded again
        if (state != null) {
            recyclerView.getLayoutManager().onRestoreInstanceState(state);
        }
        if (currentMessageId != null) {
            ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
            int tempPosition = -1;
            if (chatList.contains(tempMsgData)) {
                tempPosition = chatList.indexOf(tempMsgData);
            }
            if (tempPosition != -1) {
                RecyclerView.ViewHolder tempViewHolder = recyclerView.findViewHolderForAdapterPosition(tempPosition);
                if (tempViewHolder instanceof ChatAdapter.SentAudioHolder) {
                    ChatAdapter.SentAudioHolder holder = (ChatAdapter.SentAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(0);
                    File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO_SENT, getFileName(AppUtils.decryptMessage(tempMsgData.getMessage())), StorageUtils.TAG_AUDIO);
                    if (file != null) {
                        holder.txtDuration.setVisibility(View.VISIBLE);
                        holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(file)));
                    } else {
                        holder.txtDuration.setVisibility(View.INVISIBLE);
                    }
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
                } else if (tempViewHolder instanceof ChatAdapter.ReceiveAudioHolder) {
                    ChatAdapter.ReceiveAudioHolder holder = (ChatAdapter.ReceiveAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(0);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Uri fileUri = storageUtils.getFileUri(StorageUtils.TAG_AUDIO, AppUtils.decryptMessage(tempMsgData.getMessage()), StorageUtils.TAG_AUDIO);
                        if (fileUri != null) {
                            holder.txtDuration.setVisibility(View.VISIBLE);
                            holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(ChatActivity.this, fileUri)));
                        } else {
                            holder.txtDuration.setVisibility(View.INVISIBLE);
                        }
                    } else {
                        File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO, getFileName(AppUtils.decryptMessage(tempMsgData.getMessage())), StorageUtils.TAG_AUDIO);
                        if (file != null) {
                            holder.txtDuration.setVisibility(View.VISIBLE);
                            holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(file)));
                        } else {
                            holder.txtDuration.setVisibility(View.INVISIBLE);
                        }
                    }
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
                }
            }
        }
        appUtils.resumeExternalAudio();
    }

    @Override
    public void onAudioUpdate(int currentPosition) {
        if (currentMessageId != null) {
            ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
            int tempPosition = -1;

            if (chatList.contains(tempMsgData)) {
                tempPosition = chatList.indexOf(tempMsgData);
            }
            if (tempPosition != -1) {
                RecyclerView.ViewHolder tempViewHolder = recyclerView.findViewHolderForAdapterPosition(tempPosition);
                if (tempViewHolder instanceof ChatAdapter.SentAudioHolder) {
                    ChatAdapter.SentAudioHolder holder = (ChatAdapter.SentAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(currentPosition);
                    holder.txtDuration.setText(milliSecondsToTimer(currentPosition));
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(ChatActivity.this, R.drawable.ic_pause_white));
                } else if (tempViewHolder instanceof ChatAdapter.ReceiveAudioHolder) {
                    ChatAdapter.ReceiveAudioHolder holder = (ChatAdapter.ReceiveAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(currentPosition);
                    holder.txtDuration.setText(milliSecondsToTimer(currentPosition));
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(ChatActivity.this, R.drawable.ic_pause_white));
                }
            }
        }
    }

    @Override
    public void setMediaDuration(int duration) {

    }

    public void stopAudioViewHolder() {
        MediaPlayerUtils.pauseMediaPlayer();
        if (currentMessageId != null) {
            ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
            int tempPosition = -1;
            if (chatList.contains(tempMsgData)) {
                tempPosition = chatList.indexOf(tempMsgData);
            }
            if (tempPosition != -1) {
                adapter.notifyItemChanged(tempPosition);
            }
        }
    }

    @Override
    public void onClick(View view) {
        if(isRecording)
            return;
        switch (view.getId()) {
            case R.id.btnBack:
                App.preventMultipleClick(btnBack);
                hideKeyboard(ChatActivity.this);

                onBackPressed();
                break;
            case R.id.btnMenu:
                Log.d(TAG, "onnnn: ");
                App.preventMultipleClick(btnMenu);
                if (!isAdminChat) {
                    openChatSettings();
                } else {
                    openMenu(view);
                }
                break;
            case R.id.btnGallery:
                App.preventMultipleClick(btnGallery);
                if (ActivityCompat.checkSelfPermission(getApplicationContext(), WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE, CAMERA},
                            Constants.STORAGE_REQUEST_CODE);
                } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    App.preventMultipleClick(btnGallery);
                    pickImage();
                }
                break;
            case R.id.btnCamera:
                App.preventMultipleClick(btnCamera);
                if (ActivityCompat.checkSelfPermission(getApplicationContext(), WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE, CAMERA},
                            Constants.STORAGE_REQUEST_CODE);
                } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    App.preventMultipleClick(btnCamera);
                    pickImage();
                }
                break;
            case R.id.btnAdd:
                App.preventMultipleClick(btnAdd);
                if (!isAdminChat) {
                    if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                        App.makeToast(getString(R.string.unblock_description));
                    } else {
                        toggleChatAttachMenu();
                    }
                    break;
                }
                if (!NetworkReceiver.isConnected()) {
                    App.makeToast(getString(R.string.no_internet_connection));
                } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {



                        // Android 14 or higher
                        if (ContextCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {
                            Log.d( "onViewClicked1234", "else");
                            storagePermissionResult.launch(new String[]{READ_MEDIA_IMAGES,READ_MEDIA_VIDEO,CAMERA});

//                            ActivityCompat.requestPermissions(MessageActivity.this, new String[]{CAMERA, READ_MEDIA_IMAGES}, 104);

                        } else {
                            Log.d(TAG, "onViewClicked: else");
                            if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                                App.makeToast(getString(R.string.unblock_description));
                            } else {
                                Log.d(TAG, "onViewClicked: ?????");
                                App.preventMultipleClick(btnCamera);
                                pickImage();
                            }
                        }
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (ContextCompat.checkSelfPermission(ChatActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED
                                || ContextCompat.checkSelfPermission(ChatActivity.this, WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{CAMERA, WRITE_EXTERNAL_STORAGE}, 104);
                        } else {
                            if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                                App.makeToast(getString(R.string.unblock_description));
                            } else {
                                App.preventMultipleClick(btnCamera);
                                pickImage();
                            }
                        }
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (ContextCompat.checkSelfPermission(ChatActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED
                                || ContextCompat.checkSelfPermission(ChatActivity.this, WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{CAMERA, WRITE_EXTERNAL_STORAGE}, 104);
                        } else {
                            if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                                App.makeToast(getString(R.string.unblock_description));
                            } else {
                                App.preventMultipleClick(btnCamera);
                                pickImage();
                            }
                        }
                    } else {
                        if (ContextCompat.checkSelfPermission(ChatActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED
                                || ContextCompat.checkSelfPermission(ChatActivity.this, WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{CAMERA, WRITE_EXTERNAL_STORAGE}, 104);
                        } else {
                            if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                                App.makeToast(getString(R.string.unblock_description));
                            } else {
                                App.preventMultipleClick(btnCamera);
                                pickImage();
                            }
                        }
                    }

                }
                break;
            case R.id.btnAttachCamera:
                App.preventMultipleClick(btnAttachCamera);
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    hideChatAttachMenu();
                    openChatCameraCapture();
                }
                break;
            case R.id.btnAttachPhotos:
                App.preventMultipleClick(btnAttachPhotos);
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    hideChatAttachMenu();
                    openChatPhotoPicker();
                }
                break;
            case R.id.btnAttachVideos:
                App.preventMultipleClick(btnAttachVideos);
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    hideChatAttachMenu();
                    openChatVideoPicker();
                }
                break;
            case R.id.btnAttachGif:
                App.preventMultipleClick(btnAttachGif);
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    hideChatAttachMenu();
                    openChatGiphyPicker(false);
                }
                break;
            case R.id.btnAttachStickers:
                App.preventMultipleClick(btnAttachStickers);
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    hideChatAttachMenu();
                    openChatGiphyPicker(true);
                }
                break;
           /* case R.id.btnGif:
                App.preventMultipleClick(btnGif);
                //Addon Gif
                giphyDialogFragment = GiphyDialogFragment.Companion.newInstance(settings, Constants.KEY_GIPHY_API, false);
                giphyDialogFragment.show(getSupportFragmentManager(), "giphy_dialog");
                giphyDialogFragment.setGifSelectionListener(this);
                break;*/
            case R.id.btnSend:
                App.preventMultipleClick(btnSend);
                if (TextUtils.isEmpty("" + edtMessage.getText().toString().trim())) {
                    edtMessage.setError(getString(R.string.enter_your_message));
                } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else if (!NetworkReceiver.isConnected()) {
                    App.makeToast(getString(R.string.no_internet_connection));
                } else {
                    //sendChat(Constants.TAG_TEXT, "", "", "");
                    String textsend = edtMessage.getText().toString();
                    sendChat(Constants.TAG_TEXT, "", "", "", textsend);
                    edtMessage.setText("");
                }
                break;
            case R.id.btnContactUs:
                App.preventMultipleClick(btnContactUs);
                Intent helpSupport = new Intent(getApplicationContext(), HelpSupportActivity.class);
                startActivity(helpSupport);
                /*if (NetworkReceiver.isConnected()) {
                    sendEmail();
                } else {
                    App.makeToast(getString(R.string.no_internet_connection));
                }*/
                break;
          /*  case R.id.btnLanguage:
                //Addon Chat Translate
                App.preventMultipleClick(btnLanguage);
                Intent language = new Intent(getApplicationContext(), LanguageTranslationAct.class);
                language.putExtra(Constants.TAG_FROM, Constants.TAG_CHAT);
                *//*language.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                language.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);*//*
                startActivityForResult(language, Constants.LANGUAGE_REQUEST_CODE);
                break;*/
            case R.id.video_call:
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_call_description));
                } else {
                    if (GetSet.getGems() >= AdminData.videoCallsGems) {
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            messageCheck(true);
                        }, 1000);
                    }
                    else {
                        App.makeToast(getString(R.string.not_enough_gems));
                    }
                }
                break;
            case R.id.audio_call:
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_call_description));
                } else {
                    Log.d(TAG, "onClick: "+GetSet.getGems() +" _ "+ AdminData.videoCallsGems);
                    if (GetSet.getGems() >= AdminData.videoCallsGems) {
                        messageCheck(false);
                    }
                    else {
                        App.makeToast(getString(R.string.not_enough_gems));
                    }
                }
                break;
        }
    }


    private void messageCheck(boolean state) {

        if(state){
            if (NetworkReceiver.isConnected()) {
                AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());

                Log.d(TAG, "messageCheck: "+partnerName);
                Log.d(TAG, "messageCheck: "+partnerImage);
                Log.d(TAG, "messageCheck: "+GetSet.getUserId());
                Intent callIntent = appRTCUtils.connectToRoom(partnerId, Constants.TAG_SEND, Constants.TAG_VIDEO);
                callIntent.putExtra(Constants.TAG_USER_NAME, partnerName);
                callIntent.putExtra(Constants.TAG_USER_IMAGE, partnerImage);
                callIntent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                callIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(callIntent);
            } else {
                App.makeToast(getString(R.string.no_internet_connection));
            }

        }
        else {
            if (NetworkReceiver.isConnected()) {
                AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());
                Intent callIntent = appRTCUtils.connectToRoom(partnerId, Constants.TAG_SEND, Constants.TAG_AUDIO);
                callIntent.putExtra(Constants.TAG_USER_NAME, partnerName);
                callIntent.putExtra(Constants.TAG_USER_IMAGE, partnerImage);
                callIntent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                callIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(callIntent);
            } else {
                App.makeToast(getString(R.string.no_internet_connection));
            }

        }

    }

    public class ChatAdapter extends RecyclerView.Adapter {

        public static final int VIEW_TYPE_SENT_TEXT = 0;
        public static final int VIEW_TYPE_RECEIVE_TEXT = 1;
        public static final int VIEW_TYPE_SENT_IMAGE = 2;
        public static final int VIEW_TYPE_RECEIVE_IMAGE = 3;
        public static final int VIEW_TYPE_SENT_STREAM = 4;
        public static final int VIEW_TYPE_RECEIVE_STREAM = 5;
        public static final int VIEW_TYPE_FOOTER = 7;
        public static final int VIEW_TYPE_CALL = 8;
        public static final int VIEW_TYPE_DATE = 9;
        public static final int VIEW_TYPE_SENT_AUDIO = 10;
        public static final int VIEW_TYPE_RECEIVE_AUDIO = 11;

        /*Emoji and Gif in chat*/
        public static final int VIEW_TYPE_SENT_GIF = 12;
        public static final int VIEW_TYPE_RECEIVE_GIF = 13;
        public static final int VIEW_TYPE_PROFILE_HEADER = 14;

        private final Context mContext;
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        RequestOptions requestOptions;


        public ChatAdapter(Context con) {
            mContext = con;
            requestOptions = new RequestOptions().error(R.drawable.rounded_square_semi_transparent)
                    .dontAnimate().diskCacheStrategy(DiskCacheStrategy.ALL)
                    .transform(new BlurTransformation(15, 1));
        }

        /**
         * Partner avatar only on the last message in a consecutive received group
         * (TikTok/Instagram style). Older messages in the same streak keep
         * {@link View#INVISIBLE} so left alignment stays the same.
         */
        private boolean shouldShowReceiveAvatar(int position) {
            if (isAdminChat || chatList == null || position < 0 || position >= chatList.size()) {
                return false;
            }
            // reverseLayout: index 0 = newest (bottom). Show avatar when the
            // newer neighbor is not another received bubble.
            if (position == 0) {
                return true;
            }
            return !isReceivedBubble(chatList.get(position - 1));
        }

        private boolean isReceivedBubble(ChatResponse chat) {
            if (chat == null || chat.getMessageType() == null) return false;
            if (TAG_CHAT_PROFILE_HEADER.equals(chat.getMessageType())) return false;
            if (Constants.TAG_DATE.equals(chat.getMessageType())) return false;
            return chat.getMessageEnd() != null
                    && chat.getMessageEnd().equals(Constants.TAG_RECEIVED);
        }

        private void bindReceiveAvatar(RoundedImageView userImage, int position) {
            if (userImage == null) return;
            if (isAdminChat) {
                userImage.setVisibility(GONE);
                userImage.setOnClickListener(null);
                return;
            }
            boolean show = shouldShowReceiveAvatar(position);
            userImage.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
            if (!show) {
                userImage.setOnClickListener(null);
                return;
            }
            String imageUrl = !TextUtils.isEmpty(partnerImage) ? partnerImage : "";
            Glide.with(mContext)
                    .load(imageUrl)
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.default_profile_image)
                            .error(R.drawable.default_profile_image))
                    .into(userImage);
            userImage.setOnClickListener(v -> openPartnerProfile());
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_RECEIVE_TEXT) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_text_bubble_receive, parent, false);
                viewHolder = new ReceiveMessageHolder(itemView);
            } else if (viewType == VIEW_TYPE_RECEIVE_IMAGE) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_image_bubble_receive, parent, false);
                viewHolder = new ReceiveImageHolder(itemView);
            } else if (viewType == VIEW_TYPE_RECEIVE_GIF) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_gif_receive, parent, false);
                viewHolder = new ReceiveGifHolder(itemView);
            } else if (viewType == VIEW_TYPE_RECEIVE_STREAM) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_stream_bubble_receive, parent, false);
                viewHolder = new ReceiveStreamHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_TEXT) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_text_bubble_sent, parent, false);
                viewHolder = new SentMessageHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_IMAGE) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_image_bubble_sent, parent, false);
                viewHolder = new SentImageHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_GIF) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_gif_sent, parent, false);
                viewHolder = new SentGifHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_STREAM) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_stream_bubble_sent, parent, false);
                viewHolder = new SentStreamHolder(itemView);
            } else if (viewType == VIEW_TYPE_PROFILE_HEADER) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_profile_header, parent, false);
                viewHolder = new ProfileHeaderHolder(itemView);
            } else if (viewType == VIEW_TYPE_DATE) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_date_layout, parent, false);
                viewHolder = new DateHolder(itemView);
            } else if (viewType == VIEW_TYPE_CALL) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_call_layout, parent, false);
                viewHolder = new CallHolder(itemView);
            } else if (viewType == VIEW_TYPE_RECEIVE_AUDIO) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_voice_receive, parent, false);
                viewHolder = new ReceiveAudioHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_AUDIO) {
                View itemView = LayoutInflater.from(mContext)
                        .inflate(R.layout.chat_voice_sent, parent, false);
                viewHolder = new SentAudioHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(mContext).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.@NotNull ViewHolder holder, int pos) {
            int position = holder.getAbsoluteAdapterPosition();
            if (holder instanceof ReceiveMessageHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveMessageHolder) holder).bind(chat, position);
            } else if (holder instanceof ReceiveImageHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveImageHolder) holder).bind(chat, position);
            } else if (holder instanceof ReceiveGifHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveGifHolder) holder).bind(chat, position);
            } else if (holder instanceof ReceiveStreamHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveStreamHolder) holder).bind(chat, position);
            } else if (holder instanceof SentMessageHolder) {
                ChatResponse chat = chatList.get(position);
                ((SentMessageHolder) holder).bind(chat, position);
            } else if (holder instanceof SentImageHolder) {
                ((SentImageHolder) holder).bind(chatList.get(position), position);
            } else if (holder instanceof SentGifHolder) {
                ((SentGifHolder) holder).bind(chatList.get(position), position);
            } else if (holder instanceof SentStreamHolder) {
                ((SentStreamHolder) holder).bind(chatList.get(position));
            } else if (holder instanceof ProfileHeaderHolder) {
                ((ProfileHeaderHolder) holder).bind(chatList.get(position));
            } else if (holder instanceof DateHolder) {
                ChatResponse chat = chatList.get(position);
                ((DateHolder) holder).bind(chat);
            } else if (holder instanceof CallHolder) {
                ChatResponse chat = chatList.get(position);
                ((CallHolder) holder).bind(chat);
            } else if (holder instanceof ReceiveAudioHolder) {
                ((ReceiveAudioHolder) holder).bind(chatList.get(position), position);
            } else if (holder instanceof SentAudioHolder) {
                ((SentAudioHolder) holder).bind(chatList.get(position));
            } else if (holder instanceof ChatFragment.ChatAdapter.FooterViewHolder) {
                ChatFragment.ChatAdapter.FooterViewHolder footerHolder = (ChatFragment.ChatAdapter.FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            ChatResponse chat = chatList.get(position);
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            else if (chat.getMessageType() != null && chat.getMessageType().equals(TAG_CHAT_PROFILE_HEADER)) {
                return VIEW_TYPE_PROFILE_HEADER;
            } else if (chat.getMessageType().equals(Constants.TAG_DATE)) {
                return VIEW_TYPE_DATE;
            } else if (chat.getMessageType().equals(Constants.TAG_MISSED)) {
                return VIEW_TYPE_CALL;
            } else if ((chat.getChatType() != null && chat.getChatType().equals(Constants.TAG_ADMIN))
                    || (chat.getMessageEnd() != null && chat.getMessageEnd().equals(Constants.TAG_RECEIVED))) {
                switch (chat.getMessageType()) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_RECEIVE_TEXT;
                    case Constants.TAG_IMAGE:
                    case Constants.TAG_VIDEO:
                        // Video uses image bubble + play overlay (other-chat static UI)
                        return VIEW_TYPE_RECEIVE_IMAGE;
                    case Constants.TAG_GIF:
                    case "sticker":
                        // Stickers reuse gif bubble layouts
                        return VIEW_TYPE_RECEIVE_GIF;
                    case Constants.TAG_LIVE:
                    case Constants.TAG_RECORDED:
                        return VIEW_TYPE_RECEIVE_STREAM;
                    case Constants.TAG_AUDIO:
                        return VIEW_TYPE_RECEIVE_AUDIO;
                    default:
                        return VIEW_TYPE_RECEIVE_TEXT;
                }
            } else {
                switch (chat.getMessageType()) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_SENT_TEXT;
                    case Constants.TAG_IMAGE:
                    case Constants.TAG_VIDEO:
                        // Video uses image bubble + play overlay (other-chat static UI)
                        return VIEW_TYPE_SENT_IMAGE;
                    case Constants.TAG_GIF:
                    case "sticker":
                        return VIEW_TYPE_SENT_GIF;
                    case Constants.TAG_LIVE:
                    case Constants.TAG_RECORDED:
                        return VIEW_TYPE_SENT_STREAM;
                    case Constants.TAG_AUDIO:
                        return VIEW_TYPE_SENT_AUDIO;
                    default:
                        return VIEW_TYPE_SENT_TEXT;
                }
            }
        }

        @Override
        public int getItemCount() {
            int itemCount = chatList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
        }

        public void setData(List<ChatResponse> newData) {
            chatList = newData;
            adapter.notifyDataSetChanged();
        }

        /*public void setData(List<ChatResponse> newData) {
            if (chatList == null) {
                chatList = newData;
                notifyItemRangeInserted(0, newData.size());
            } else {
                DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
                    @Override
                    public int getOldListSize() {
                        return chatList.size();
                    }

                    @Override
                    public int getNewListSize() {
                        return newData.size();
                    }

                    @Override
                    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                        if ((chatList.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                                newData.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                            return true;
                        } else
                            return (chatList.get(oldItemPosition).getMessageId() != null && newData.get(newItemPosition).getMessageId() != null) &&
                                    (chatList.get(oldItemPosition).getMessageId().equals(newData.get(newItemPosition).getMessageId()));
                    }

                    @Override
                    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                        if ((chatList.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                                newData.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                            return true;
                        } else {
                            return Objects.equals(chatList.get(oldItemPosition).getDeliveryStatus(), newData.get(newItemPosition).getDeliveryStatus());
                        }
                    }
                });
                chatList.clear();
                chatList.addAll(newData);
                result.dispatchUpdatesTo(adapter);
            }
        }*/

        public class ProfileHeaderHolder extends RecyclerView.ViewHolder {
            RoundedImageView headerUserImage;
            TextView headerUserName;
            TextView headerUserStats;

            public ProfileHeaderHolder(View itemView) {
                super(itemView);
                headerUserImage = itemView.findViewById(R.id.headerUserImage);
                headerUserName = itemView.findViewById(R.id.headerUserName);
                headerUserStats = itemView.findViewById(R.id.headerUserStats);
            }

            public void bind(ChatResponse chat) {
                // Prefer getmessages opposite_user fields (activity) then header item extras
                String name = !TextUtils.isEmpty(partnerName)
                        ? partnerName
                        : (chat != null && !TextUtils.isEmpty(chat.getUserName()) ? chat.getUserName() : "");
                String image = !TextUtils.isEmpty(partnerImage)
                        ? partnerImage
                        : (chat != null ? chat.getUserImage() : null);
                headerUserName.setText(name);
                headerUserStats.setText(formatDmUserStats());
                Glide.with(mContext)
                        .load(image)
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(headerUserImage);
                View.OnClickListener openProfile = v -> openPartnerProfile();
                itemView.setOnClickListener(openProfile);
                if (headerUserImage != null) {
                    headerUserImage.setOnClickListener(openProfile);
                }
            }
        }

        public class DateHolder extends RecyclerView.ViewHolder {
            TextView txtMsgTime;

            public DateHolder(View itemView) {
                super(itemView);
                txtMsgTime = itemView.findViewById(R.id.txtMsgTime);
            }

            public void bind(ChatResponse chat) {
                txtMsgTime.setText(chat.getChatTime());
            }
        }

        public class CallHolder extends RecyclerView.ViewHolder {
            TextView txtMsg;

            public CallHolder(View itemView) {
                super(itemView);
                txtMsg = itemView.findViewById(R.id.txtMsg);
            }

            public void bind(ChatResponse chat) {
                txtMsg.setText(mContext.getString(R.string.missed_call_at) + " " +
                        AppUtils.getChatTime(mContext, chat.getChatTime()));
            }
        }

        /**
         * Show message clock time under every bubble from {@code created_at} / chatTime.
         */
        private void bindDmChatTime(@Nullable TextView txtChatTime, @Nullable ChatResponse chat) {
            if (txtChatTime == null) return;
            String raw = chat != null ? chat.getChatTime() : null;
            if (TextUtils.isEmpty(raw)) {
                raw = chat != null ? chat.getCreatedAt() : null;
            }
            // Only AM/PM text is localized (AM→ص, PM→م); position unchanged
            AppUtils.setChatClockText(txtChatTime, mContext, raw);
        }

        /**
         * Show "Seen" only under the newest read outgoing text/image/video/gif
         * (reverseLayout: smallest index among read sent items).
         */
        private void bindDmSeenLabel(TextView txtSeen, ChatResponse chat, int position) {
            if (txtSeen == null) return;
            if (isAdminChat || chat == null || position < 0) {
                txtSeen.setVisibility(GONE);
                return;
            }
            boolean isRead = Constants.TAG_READ.equals(chat.getDeliveryStatus());
            if (!isRead) {
                txtSeen.setVisibility(GONE);
                return;
            }
            String type = chat.getMessageType();
            boolean supported = Constants.TAG_TEXT.equals(type)
                    || Constants.TAG_IMAGE.equals(type)
                    || Constants.TAG_VIDEO.equals(type)
                    || Constants.TAG_GIF.equals(type)
                    || "sticker".equals(type);
            if (!supported) {
                txtSeen.setVisibility(GONE);
                return;
            }
            // Newest-first: first read sent bubble from top is the one that shows Seen
            int newestReadIndex = findNewestReadSentIndex();
            txtSeen.setVisibility(newestReadIndex == position ? View.VISIBLE : GONE);
        }

        private int findNewestReadSentIndex() {
            if (chatList == null) return -1;
            for (int i = 0; i < chatList.size(); i++) {
                ChatResponse c = chatList.get(i);
                if (c == null) continue;
                boolean mine = Constants.TAG_SEND.equals(c.getMessageEnd())
                        || TextUtils.equals(GetSet.getUserId(), c.getSender_id());
                if (!mine) continue;
                String type = c.getMessageType();
                if (!(Constants.TAG_TEXT.equals(type)
                        || Constants.TAG_IMAGE.equals(type)
                        || Constants.TAG_VIDEO.equals(type)
                        || Constants.TAG_GIF.equals(type)
                        || "sticker".equals(type))) {
                    continue;
                }
                if (Constants.TAG_READ.equals(c.getDeliveryStatus())) {
                    return i;
                }
            }
            return -1;
        }

        public class SentMessageHolder extends RecyclerView.ViewHolder {
            TextView txtMessage;
            TextView txtChatTime;
            TextView txtSeen;
            RoundedImageView userImage;
            int start = 0;

            public SentMessageHolder(View view) {
                super(view);
                txtMessage = view.findViewById(R.id.txtMessage);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                txtSeen = view.findViewById(R.id.txtSeen);
                userImage = view.findViewById(R.id.userImage);
            }

            public void bind(ChatResponse chat, int position) {
                Spanned spannedText;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    spannedText = Html.fromHtml(chat.getMessage(), Html.FROM_HTML_MODE_LEGACY);
                } else {
                    spannedText = Html.fromHtml(chat.getMessage());
                }
                txtMessage.setText(spannedText);
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
                bindChatMessageLongPress(txtMessage, chat);

                bindDmChatTime(txtChatTime, chat);
                if (userImage != null) userImage.setVisibility(GONE);
                bindDmSeenLabel(txtSeen, chat, position);
            }
        }

        public class SentImageHolder extends RecyclerView.ViewHolder {
            RoundedImageView chatImage;
            RoundedImageView userImage;
            ImageView btnUpload;
            ImageView ivSendFail;
            ImageView ivShare;
            ImageView ivPlay;
            ProgressBar sideLoader;
            View sideStatusLay;
            ProgressWheel uploadProgress;
            RelativeLayout uploadLay;
            TextView txtChatTime;
            TextView txtSeen;
            ConstraintLayout itemLay;

            public SentImageHolder(View view) {
                super(view);
                chatImage = view.findViewById(R.id.chatImage);
                userImage = view.findViewById(R.id.userImage);
                btnUpload = view.findViewById(R.id.btnUpload);
                ivSendFail = view.findViewById(R.id.ivSendFail);
                ivShare = view.findViewById(R.id.ivShare);
                ivPlay = view.findViewById(R.id.ivPlay);
                sideLoader = view.findViewById(R.id.sideLoader);
                sideStatusLay = view.findViewById(R.id.sideStatusLay);
                uploadProgress = view.findViewById(R.id.uploadProgress);
                uploadLay = view.findViewById(R.id.uploadLay);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                txtSeen = view.findViewById(R.id.txtSeen);
                itemLay = view.findViewById(R.id.itemLay);
            }

            public void bind(ChatResponse chat, int position) {
                Log.d(TAG, "SentImageHolder: bind: " + new Gson().toJson(chat));

                bindDmChatTime(txtChatTime, chat);
                bindDmSeenLabel(txtSeen, chat, position);
                // Always hide center overlay loader for static/remote; use side status instead
                if (uploadLay != null) uploadLay.setVisibility(GONE);
                if (uploadProgress != null) {
                    uploadProgress.stopSpinning();
                    uploadProgress.setVisibility(GONE);
                }
                if (ivPlay != null) {
                    boolean isVideo = chat.getMessageType() != null
                            && chat.getMessageType().equals(Constants.TAG_VIDEO);
                    ivPlay.setVisibility((!isAdminChat && isVideo) ? View.VISIBLE : GONE);
                }
                applyImageSideStatus(chat, sideStatusLay, ivSendFail, sideLoader, ivShare);

                final boolean isVideoMsg = chat.getMessageType() != null
                        && chat.getMessageType().equals(Constants.TAG_VIDEO);
                View imageContainer = itemView.findViewById(R.id.imageContainer);
                bindSentMediaPreview(chat, isVideoMsg, chatImage, imageContainer);

                if (!isAdminChat || isVideoMsg) {
                    // DM / video: side status only — never show center overlay loader
                    if (uploadLay != null) uploadLay.setVisibility(GONE);
                    if (uploadProgress != null) {
                        uploadProgress.stopSpinning();
                        uploadProgress.setVisibility(GONE);
                    }
                } else {
                    // Admin image: keep original center upload overlay for local uploads
                    final boolean isRemoteUrl = chat.getMessage() != null && chat.getMessage().startsWith("http");
                    if (!isRemoteUrl) {
                        if (chat.getProgress() != null && chat.getProgress().equals(Constants.TAG_COMPLETED)) {
                            uploadProgress.stopSpinning();
                            uploadLay.setVisibility(GONE);
                        } else {
                            btnUpload.setVisibility(View.VISIBLE);
                            uploadProgress.setVisibility(View.VISIBLE);
                        }
                    }
                }

                userImage.setVisibility(GONE);
                ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                    if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                        userImage.setVisibility(GONE);
                        Glide.with(mContext)
                                .load(partnerImage)
                                .apply(new RequestOptions().placeholder(R.drawable.alhawana).error(R.drawable.alhawana))
                                .into(userImage);
                    }
                }

                btnUpload.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (!NetworkReceiver.isConnected()) {
                            App.makeToast(getString(R.string.no_internet_connection));
                            return;
                        }
                        File uploadedFile = null;
                        if (!TextUtils.isEmpty(chat.getMessage()) && !chat.getMessage().startsWith("http")) {
                            File local = new File(chat.getMessage());
                            if (local.exists()) {
                                uploadedFile = local;
                            } else {
                                uploadedFile = storageUtils.getSrcFile(Constants.TAG_SENT, getFileName(chat.getMessage()));
                            }
                        }
                        if (uploadedFile == null || !uploadedFile.exists()) return;
                        try {
                            int size = (int) uploadedFile.length();
                            byte[] bytes = new byte[size];
                            BufferedInputStream buf = new BufferedInputStream(new FileInputStream(uploadedFile));
                            buf.read(bytes, 0, bytes.length);
                            buf.close();
                            uploadProgress.spin();
                            uploadChatImage(bytes, uploadedFile.getAbsolutePath(), "", new JSONObject());
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });

                chatImage.setOnClickListener(view -> {
                    if (isRecording) return;
                    String preview = !TextUtils.isEmpty(chat.getMessage())
                            ? chat.getMessage()
                            : (!TextUtils.isEmpty(chat.getThumbnail()) ? chat.getThumbnail() : "");
                    if (!isAdminChat) {
                        openChatImageViewer(chat, preview, true);
                        return;
                    }
                    Intent imageIntent = new Intent(getApplicationContext(), ImageViewActivity.class);
                    imageIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    imageIntent.putExtra(Constants.TAG_USER_IMAGE, preview);
                    imageIntent.putExtra(Constants.TAG_FROM, Constants.TAG_SENT);
                    startActivity(imageIntent);
                });
                bindChatMessageLongPress(chatImage, chat);

                if (ivShare != null) {
                    ivShare.setOnClickListener(v -> {
                        if (isRecording || isAdminChat) return;
                        showChatSendToSheet(chat);
                    });
                }

            }
        }

        /*Emoji and Gif in chat*/
        public class SentGifHolder extends RecyclerView.ViewHolder {

            RoundedImageView userImage;
            ImageView btnUpload;
            ProgressWheel uploadProgress;
            RelativeLayout uploadLay;
            TextView txtChatTime;
            TextView txtSeen;
            ImageView gifImage;
            View sideStatusLay;
            ImageView ivSendFail;
            ProgressBar sideLoader;
            ImageView ivShare;

            public SentGifHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                btnUpload = view.findViewById(R.id.btnUpload);
                uploadProgress = view.findViewById(R.id.uploadProgress);
                uploadLay = view.findViewById(R.id.uploadLay);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                txtSeen = view.findViewById(R.id.txtSeen);
                gifImage = view.findViewById(R.id.gifImage);
                sideStatusLay = view.findViewById(R.id.sideStatusLay);
                ivSendFail = view.findViewById(R.id.ivSendFail);
                sideLoader = view.findViewById(R.id.sideLoader);
                ivShare = view.findViewById(R.id.ivShare);
            }

            public void bind(ChatResponse chat, int position) {
                if (uploadLay != null) uploadLay.setVisibility(GONE);
                if (btnUpload != null) btnUpload.setVisibility(GONE);
                if (uploadProgress != null) {
                    uploadProgress.stopSpinning();
                    uploadProgress.setVisibility(GONE);
                }
                if (userImage != null) userImage.setVisibility(GONE);
                bindDmChatTime(txtChatTime, chat);
                // Round corners on container only — keeps GIF animating (no RoundedImageView)
                applyGifRoundedCorners(itemView.findViewById(R.id.imageLay));
                String gifUrl = !TextUtils.isEmpty(chat.getMessage())
                        ? chat.getMessage()
                        : chat.getThumbnail();
                loadAnimatedGif(gifImage, gifUrl);
                bindDmSeenLabel(txtSeen, chat, position);
                bindChatMessageLongPress(gifImage, chat);
                applyImageSideStatus(chat, sideStatusLay, ivSendFail, sideLoader, ivShare);
                if (gifImage != null) {
                    gifImage.setOnClickListener(v -> {
                        if (isRecording || isAdminChat) return;
                        String url = !TextUtils.isEmpty(chat.getMessage())
                                ? chat.getMessage()
                                : chat.getThumbnail();
                        openChatImageViewer(chat, url, true);
                    });
                }
                if (ivShare != null) {
                    ivShare.setOnClickListener(v -> {
                        if (isRecording || isAdminChat) return;
                        showChatSendToSheet(chat);
                    });
                }
            }
        }

        public class SentStreamHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView txtMessage;
            TextView txtChatTime;

            public SentStreamHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                txtMessage = view.findViewById(R.id.txtMessage);
                txtChatTime = view.findViewById(R.id.txtChatTime);
            }

            public void bind(ChatResponse chat) {
                AppUtils.setChatClockText(txtChatTime, mContext, chat.getChatTime());
                userImage.setVisibility(GONE);
                String[] link = chat.getMessage().split(Constants.TAG_HTTP);
                String message = null;
                if (link.length > 1) {
                    message = Constants.TAG_HTTP + link[1];

                    SpannableStringBuilder str = new SpannableStringBuilder(link[0] + message);
                    int startIndex = link[0].length();
                    int endIndex;
                    if (message.charAt(message.length() - 1) == '\"') {
                        endIndex = link[0].length() + message.length() - 1;
                    } else {
                        endIndex = link[0].length() + message.length();
                    }
//                    str.setSpan(new UnderlineSpan(), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    String finalMessage = message.trim();
                    ClickableSpan clickableSpan = new ClickableSpan() {
                        @Override
                        public void onClick(@NonNull View view) {
                            if (NetworkReceiver.isConnected()) {
                                showLoadingDialog();
                                Log.i(TAG, "onClick: " + finalMessage);
                                FirebaseDynamicLinks.getInstance()
                                        .getDynamicLink(Uri.parse(finalMessage))
                                        .addOnSuccessListener(new OnSuccessListener<PendingDynamicLinkData>() {
                                            @Override
                                            public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                                                Uri deepLink = null;
                                                if (pendingDynamicLinkData != null) {
                                                    deepLink = pendingDynamicLinkData.getLink();

                                                    if (deepLink.getQueryParameter("stream_name") != null) {
                                                        String streamName = deepLink.getQueryParameter("stream_name");
                                                        getStreamDetails(streamName);
                                                    }
                                                }
                                                Log.i(TAG, "onSuccess: " + deepLink);
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                hideLoading();
                                                Logging.e(TAG, "onSuccess: " + e.getMessage());
                                            }
                                        });
                            }
                        }
                    };
                    str.setSpan(clickableSpan, startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    txtMessage.setText(str);
                } else {
                    message = link[0];
                    txtMessage.setText(message);
                }
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
//                txtMessage.setText(chat.getMessage());
                ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                    if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                        userImage.setVisibility(GONE);
                        Glide.with(mContext)
                                .load(partnerImage)
                                .apply(new RequestOptions().placeholder(R.drawable.alhawana).error(R.drawable.alhawana))
                                .into(userImage);
                    }
                }
            }
        }

        public class ReceiveMessageHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView txtMessage;
            TextView txtChatTime;
//            TextView translatebtn;

            public ReceiveMessageHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                txtMessage = view.findViewById(R.id.txtMessage);
                txtChatTime = view.findViewById(R.id.txtChatTime);
//                translatebtn = view.findViewById(R.id.translatebtn);
            }

            public void bind(ChatResponse chat, int position) {
                Timber.tag(TAG).d("ReceiveMessageHolder: bind: %s", new Gson().toJson(chat));

                String messageText = chat.getMessage();
                if (isAdminChat) {
                    messageText = AdminData.resolveAdminMessage(chat.getMessageId(), messageText);
                }
                txtMessage.setText(messageText);
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
                bindDmChatTime(txtChatTime, chat);
                bindChatMessageLongPress(txtMessage, chat);

                // Avatar only on last received in consecutive group
                bindReceiveAvatar(userImage, position);

                /* Chat Translation*/
//                translatebtn.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        String translatedMsg = null;
//                        new TranslateLanguageTasks(ChatActivity.this, chat.getMessage(), true) {
//
//                            @Override
//                            protected void onPostExecute(String translatedMsg) {
//                                chat.setMessage(translatedMsg);
//                                notifyItemChanged(getAdapterPosition());
//
//                            }
//                        }.execute();
//                        Log.i(TAG, "translatedMsgonClick2: " + translatedMsg);
//                    }
//                });
            }
        }

        public class ReceiveImageHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            RoundedImageView chatImage;
            ImageView btnDownload;
            ImageView ivSendFail;
            ImageView ivShare;
            ImageView ivPlay;
            ProgressBar sideLoader;
            View sideStatusLay;
            ProgressWheel downloadProgress;
            RelativeLayout downloadLay;
            TextView txtChatTime;

            public ReceiveImageHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                chatImage = view.findViewById(R.id.chatImage);
                btnDownload = view.findViewById(R.id.btnDownload);
                ivSendFail = view.findViewById(R.id.ivSendFail);
                ivShare = view.findViewById(R.id.ivShare);
                ivPlay = view.findViewById(R.id.ivPlay);
                sideLoader = view.findViewById(R.id.sideLoader);
                sideStatusLay = view.findViewById(R.id.sideStatusLay);
                downloadProgress = view.findViewById(R.id.downloadProgress);
                downloadLay = view.findViewById(R.id.downloadLay);
                txtChatTime = view.findViewById(R.id.txtChatTime);
            }

            public void bind(ChatResponse chat, int position) {
                Timber.tag(TAG).d("ReceiveImageHolder: %d, %s", getAbsoluteAdapterPosition(), new Gson().toJson(chat));
//                downloadLay.setAlpha(1f);
                downloadLay.setVisibility(GONE);
                downloadProgress.setVisibility(GONE);
                downloadProgress.stopSpinning();
                if (ivPlay != null) {
                    boolean isVideo = chat.getMessageType() != null
                            && chat.getMessageType().equals(Constants.TAG_VIDEO);
                    ivPlay.setVisibility((!isAdminChat && isVideo) ? View.VISIBLE : GONE);
                }
                applyImageSideStatus(chat, sideStatusLay, ivSendFail, sideLoader, ivShare);

                // Avatar only on last received in consecutive group
                bindReceiveAvatar(userImage, position);

                bindDmChatTime(txtChatTime, chat);
                final boolean isVideoMsg = chat.getMessageType() != null
                        && chat.getMessageType().equals(Constants.TAG_VIDEO);
                final String previewUrl = resolveMediaPreviewUrl(chat, isVideoMsg);
                if (previewUrl != null && previewUrl.startsWith("http")) {
                    downloadLay.setVisibility(GONE);
                    if (downloadProgress != null) {
                        downloadProgress.stopSpinning();
                        downloadProgress.setVisibility(GONE);
                    }
                    // Prefer image thumb; for bare video URLs show placeholder until frame is ready
                    loadChatImageKeepRatio(previewUrl, chatImage, itemView.findViewById(R.id.imageLay1));
                } else if (isVideoMsg && !TextUtils.isEmpty(previewUrl) && !previewUrl.startsWith("http")) {
                    downloadLay.setVisibility(GONE);
                    File localThumb = new File(previewUrl);
                    if (localThumb.exists()) {
                        loadChatImageKeepRatio(localThumb, chatImage, itemView.findViewById(R.id.imageLay1));
                    } else {
                        showChatMediaPlaceholder(chatImage, itemView.findViewById(R.id.imageLay1));
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Uri fileUri = storageUtils.getFileUri(Constants.TAG_IMAGE, getFileName(chat.getMessage()), Constants.TAG_IMAGE);
                    if (fileUri != null) {
                        setMediaImage(mContext, fileUri, null, chatImage);
                    } else {
                        downloadLay.setVisibility(View.VISIBLE);
                        loadBlurImage(chat, chatImage);
                    }
                } else {
                    File file = storageUtils.getSrcFile(Constants.TAG_IMAGE, getFileName(chat.getMessage()), Constants.TAG_IMAGE);
                    if (file != null && !TextUtils.isEmpty(file.getAbsolutePath()) && file.exists()) {
                        setMediaImage(mContext, null, file, chatImage);
                    } else {
                        downloadLay.setVisibility(View.VISIBLE);
                        loadBlurImage(chat, chatImage);
                    }
                }

                btnDownload.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(isRecording)
                            return;
                        if (!PermissionsUtils.checkStoragePermission(mContext)) {
                            requestStoragePermissions();
                        } else {
                            if (NetworkReceiver.isConnected()) {
                                downloadImageFile(chat, StorageUtils.TAG_IMAGE, StorageUtils.TAG_IMAGE);
                            } else {
                                App.makeToast(getString(R.string.no_internet_connection));
                            }
                        }
                    }
                });

                chatImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(isRecording)
                            return;
                        // Other chats: open new Kotlin viewer (supports http static + local image/video)
                        if (!isAdminChat) {
                            String preview = chat.getMessage();
                            if (preview != null && preview.startsWith("http")) {
                                openChatImageViewer(chat, preview, false);
                                return;
                            }
                            String mediaTag = isVideoMsg ? StorageUtils.TAG_VIDEO : StorageUtils.TAG_IMAGE;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                Uri fileUri = storageUtils.getFileUri(mediaTag, getFileName(chat.getMessage()), mediaTag);
                                if (fileUri != null) {
                                    openChatImageViewer(chat, fileUri.toString(), false);
                                    return;
                                }
                            } else {
                                File file = storageUtils.getSrcFile(mediaTag, getFileName(chat.getMessage()), mediaTag);
                                if (file != null) {
                                    openChatImageViewer(chat, file.getAbsolutePath(), false);
                                    return;
                                }
                            }
                        }
                        boolean validFile = false;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            Uri fileUri = storageUtils.getFileUri(Constants.TAG_IMAGE, getFileName(chat.getMessage()), StorageUtils.TAG_IMAGE);
                            if (fileUri != null) {
                                validFile = true;
                                stopAudioViewHolder();
                                App.openImage(mContext, fileUri, Constants.TAG_MESSAGE, chatImage);
                            }
                        } else {
                            File file = storageUtils.getSrcFile(StorageUtils.TAG_IMAGE, getFileName(chat.getMessage()), StorageUtils.TAG_IMAGE);
                            if (file != null) {
                                validFile = true;
                                stopAudioViewHolder();
                                App.openImage(mContext, file.getAbsolutePath(), Constants.TAG_MESSAGE, chatImage);
                            }
                        }
                        if (!validFile) {
                            btnDownload.performClick();
                        }
                    }
                });
                bindChatMessageLongPress(chatImage, chat);

                if (ivShare != null) {
                    ivShare.setOnClickListener(v -> {
                        if (isRecording || isAdminChat) return;
                        showChatSendToSheet(chat);
                    });
                }
            }

            private void downloadImageFile(ChatResponse chat, String from, String fileType) {
                downloadLay.setVisibility(View.VISIBLE);
                downloadProgress.setVisibility(View.VISIBLE);
                downloadProgress.spin();
                btnDownload.setVisibility(GONE);
                File tempFile = new File(StorageUtils.getInstance(mContext).getExtCacheDir(), getFileName(chat.getMessage()));
                Data.Builder builder = new Data.Builder();
                builder.putString(Constants.TAG_URL, chat.getMessage());
                builder.putString(Constants.TAG_FILE_NAME, tempFile.getName());
                builder.putString(Constants.TAG_OUTPUT_PATH, tempFile.getAbsolutePath());
                builder.putString(Constants.TAG_FROM, from);

                OneTimeWorkRequest downloadWorkRequest = new OneTimeWorkRequest.Builder(FileDownloadWorker.class)
                        .setConstraints(new Constraints.Builder()
                                .setRequiredNetworkType(NetworkType.CONNECTED)
                                .build())
                        .setInputData(builder.build())
                        .build();
                WorkManager workManager = WorkManager.getInstance(getApplicationContext());
                workManager.enqueue(downloadWorkRequest);
                workManager.getWorkInfoByIdLiveData(downloadWorkRequest.getId()).observe(ChatActivity.this, workInfo -> {
                    if (workInfo.getState().isFinished()) {
                        if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                            String downloadPath = workInfo.getOutputData().getString(Constants.TAG_OUTPUT_PATH);
                            Timber.tag(TAG).d("downloadImageFile: %s", downloadPath);
                            File inputFile = new File(downloadPath);
                            Uri outputUri;
                            File outputFile;
                            String durationStr;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                outputUri = StorageUtils.getInstance(ChatActivity.this).saveFileInStorageV10(inputFile, inputFile.getName(), fileType);
                                setMediaImage(mContext, outputUri, null, chatImage);
                            } else {
                                outputFile = StorageUtils.getInstance(ChatActivity.this).saveFileInStorage(inputFile, from, fileType);
                                setMediaImage(mContext, null, outputFile, chatImage);
                            }
                            downloadLay.setVisibility(GONE);
                            downloadProgress.setVisibility(GONE);
                            downloadProgress.stopSpinning();
                        } else {
                            downloadLay.setVisibility(View.VISIBLE);
                            btnDownload.setVisibility(View.VISIBLE);
                            downloadProgress.setVisibility(GONE);
                            downloadProgress.stopSpinning();
                            loadBlurImage(chat, chatImage);
                        }
                    }
                });
            }
        }

        private void setMediaImage(Context mContext, Uri imageUri, File imageFile, ImageView chatImage) {
            View container = null;
            if (chatImage.getParent() instanceof View
                    && ((View) chatImage.getParent()).getParent() instanceof View) {
                container = (View) ((View) chatImage.getParent()).getParent();
            }
            loadChatImageKeepRatio(imageUri != null ? imageUri : imageFile, chatImage, container);
        }

        /** Prefer JPEG thumb for video; avoid binding a local .mp4 as the ImageView source. */
        @Nullable
        private String resolveMediaPreviewUrl(ChatResponse chat, boolean isVideoMsg) {
            if (chat == null) return null;
            if (isVideoMsg) {
                if (!TextUtils.isEmpty(chat.getThumbnail()) && !isLikelyVideoSource(chat.getThumbnail())) {
                    return chat.getThumbnail();
                }
                // Remote media_url: Glide can extract a frame (placeholder shows until ready)
                if (!TextUtils.isEmpty(chat.getMessage()) && chat.getMessage().startsWith("http")) {
                    return chat.getMessage();
                }
                if (!TextUtils.isEmpty(chat.getThumbnail()) && chat.getThumbnail().startsWith("http")) {
                    return chat.getThumbnail();
                }
                // Local video file without JPEG thumb — placeholder only
                return null;
            }
            return !TextUtils.isEmpty(chat.getMessage()) ? chat.getMessage() : chat.getThumbnail();
        }

        private void bindSentMediaPreview(ChatResponse chat, boolean isVideoMsg,
                                          ImageView chatImage, View sizeContainer) {
            String previewUrl = resolveMediaPreviewUrl(chat, isVideoMsg);
            if (TextUtils.isEmpty(previewUrl)) {
                // Video ack/socket lag: keep placeholder, never flash a recycled previous image
                showChatMediaPlaceholder(chatImage, sizeContainer);
                return;
            }
            if (previewUrl.startsWith("http")) {
                loadChatImageKeepRatio(previewUrl, chatImage, sizeContainer);
                return;
            }
            File local = new File(previewUrl);
            if (local.exists()) {
                loadChatImageKeepRatio(local, chatImage, sizeContainer);
                return;
            }
            File srcFile = storageUtils.getSrcFile(Constants.TAG_SENT, getFileName(previewUrl));
            if (srcFile != null && srcFile.exists() && !isLikelyVideoSource(srcFile.getAbsolutePath())) {
                loadChatImageKeepRatio(srcFile, chatImage, sizeContainer);
            } else {
                showChatMediaPlaceholder(chatImage, sizeContainer);
            }
        }

        private void showChatMediaPlaceholder(ImageView chatImage, View sizeContainer) {
            if (chatImage == null) return;
            final int phW = (int) (140 * mContext.getResources().getDisplayMetrics().density);
            final int phH = (int) (160 * mContext.getResources().getDisplayMetrics().density);
            chatImage.setTag(R.id.chatImage, "placeholder");
            try {
                Glide.with(mContext).clear(chatImage);
            } catch (Exception ignored) {
            }
            applyChatImageSize(chatImage, sizeContainer, phW, phH);
            chatImage.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            chatImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            chatImage.setImageResource(R.drawable.bg_card_curve);
        }

        /**
         * Size chat image to original aspect ratio inside max ~180x200dp.
         * Container width/height always match the image — no grey letterbox bars.
         */
        private void loadChatImageKeepRatio(Object model, ImageView chatImage, View sizeContainer) {
            if (chatImage == null) return;
            final int maxW = (int) (180 * mContext.getResources().getDisplayMetrics().density);
            final int maxH = (int) (200 * mContext.getResources().getDisplayMetrics().density);

            // Guard against recycled ViewHolder showing a previous bubble's bitmap
            final String loadKey = String.valueOf(model);
            chatImage.setTag(R.id.chatImage, loadKey);
            chatImage.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            chatImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            // Keep previous bubble size while loading (avoid square minW flash that looks like grey pads)
            if (chatImage.getDrawable() == null) {
                chatImage.setImageResource(R.drawable.bg_card_curve);
            }

            if (model == null || (model instanceof String && TextUtils.isEmpty((String) model))) {
                showChatMediaPlaceholder(chatImage, sizeContainer);
                return;
            }
            // Local video files must not go through ImageView (causes stale/wrong recycled bitmaps).
            // Remote http video is OK — Glide extracts a frame; placeholder stays until ready.
            if (model instanceof String) {
                String s = (String) model;
                if (isLikelyVideoSource(s) && !s.startsWith("http")) {
                    showChatMediaPlaceholder(chatImage, sizeContainer);
                    return;
                }
            }
            if (model instanceof File && isLikelyVideoSource(((File) model).getAbsolutePath())) {
                showChatMediaPlaceholder(chatImage, sizeContainer);
                return;
            }

            Glide.with(mContext)
                    .asBitmap()
                    .load(model)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .into(new com.bumptech.glide.request.target.CustomTarget<Bitmap>() {
                        @Override
                        public void onLoadStarted(@Nullable android.graphics.drawable.Drawable placeholder) {
                            if (!loadKey.equals(String.valueOf(chatImage.getTag(R.id.chatImage)))) return;
                        }

                        @Override
                        public void onResourceReady(@NonNull Bitmap resource,
                                                    @Nullable com.bumptech.glide.request.transition.Transition<? super Bitmap> transition) {
                            if (!loadKey.equals(String.valueOf(chatImage.getTag(R.id.chatImage)))) {
                                return; // stale bind after recycle / rebind
                            }
                            int bw = resource.getWidth();
                            int bh = resource.getHeight();
                            if (bw <= 0 || bh <= 0) {
                                chatImage.setImageBitmap(resource);
                                return;
                            }
                            // Fit inside max bounds while keeping exact aspect ratio (no minW stretch)
                            float scale = Math.min((float) maxW / bw, (float) maxH / bh);
                            int tw = Math.max(1, Math.round(bw * scale));
                            int th = Math.max(1, Math.round(bh * scale));
                            applyChatImageSize(chatImage, sizeContainer, tw, th);
                            chatImage.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                            // CENTER_CROP fills rounded rect edge-to-edge (no side gaps)
                            chatImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            chatImage.setImageBitmap(resource);
                            // Image size change can push scroll away from latest on open
                            maybeResnapDmLatestAfterLayout();
                        }

                        @Override
                        public void onLoadCleared(@Nullable android.graphics.drawable.Drawable placeholder) {
                            if (!loadKey.equals(String.valueOf(chatImage.getTag(R.id.chatImage)))) return;
                        }

                        @Override
                        public void onLoadFailed(@Nullable android.graphics.drawable.Drawable errorDrawable) {
                            if (!loadKey.equals(String.valueOf(chatImage.getTag(R.id.chatImage)))) return;
                            showChatMediaPlaceholder(chatImage, sizeContainer);
                        }
                    });
        }

        /** Apply the same pixel size to image + outer container so no bg peeks around the media. */
        private void applyChatImageSize(ImageView chatImage, View sizeContainer, int widthPx, int heightPx) {
            if (chatImage != null) {
                ViewGroup.LayoutParams lp = chatImage.getLayoutParams();
                if (lp != null) {
                    lp.width = widthPx;
                    lp.height = heightPx;
                    chatImage.setLayoutParams(lp);
                }
            }
            if (sizeContainer != null) {
                ViewGroup.LayoutParams clp = sizeContainer.getLayoutParams();
                if (clp != null) {
                    clp.width = widthPx;
                    clp.height = heightPx;
                    sizeContainer.setLayoutParams(clp);
                }
            }
        }

        private void setErrorImage(Context mContext, String imageUrl, ImageView chatImage) {
            if (TextUtils.isEmpty(imageUrl)) {
                Glide.with(mContext).load(R.color.colorGrey).sizeMultiplier(0.5f)
                        .into(chatImage);
            } else {
                Glide.with(mContext).load(imageUrl).error(R.color.colorGrey).sizeMultiplier(0.5f)
                        .transform(new BlurTransformation(30))
                        .into(chatImage);
            }
        }

        private void loadBlurImage(ChatResponse chat, ImageView chatImage) {
            Glide.with(mContext).load(chat.getMessage()).sizeMultiplier(0.5f)
                    .transform(new BlurTransformation(30))
                    .into(chatImage);
        }

        /*Emoji and Gif in chat*/
        public class ReceiveGifHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            ImageView btnDownload;
            ProgressWheel downloadProgress;
            RelativeLayout downloadLay;
            TextView txtChatTime;
            ImageView gifImage;
            View sideStatusLay;
            ImageView ivSendFail;
            ProgressBar sideLoader;
            ImageView ivShare;

            public ReceiveGifHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                btnDownload = view.findViewById(R.id.btnDownload);
                downloadProgress = view.findViewById(R.id.downloadProgress);
                downloadLay = view.findViewById(R.id.downloadLay);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                gifImage = view.findViewById(R.id.gifImage);
                sideStatusLay = view.findViewById(R.id.sideStatusLay);
                ivSendFail = view.findViewById(R.id.ivSendFail);
                sideLoader = view.findViewById(R.id.sideLoader);
                ivShare = view.findViewById(R.id.ivShare);
            }

            public void bind(ChatResponse chat, int position) {
                if (downloadLay != null) downloadLay.setVisibility(GONE);
                if (downloadProgress != null) {
                    downloadProgress.stopSpinning();
                    downloadProgress.setVisibility(GONE);
                }
                bindReceiveAvatar(userImage, position);
                bindDmChatTime(txtChatTime, chat);
                // Round corners on container only — keeps GIF animating (no RoundedImageView)
                applyGifRoundedCorners(itemView.findViewById(R.id.imageLay1));
                String gifUrl = !TextUtils.isEmpty(chat.getMessage())
                        ? chat.getMessage()
                        : chat.getThumbnail();
                loadAnimatedGif(gifImage, gifUrl);
                bindChatMessageLongPress(gifImage, chat);
                applyImageSideStatus(chat, sideStatusLay, ivSendFail, sideLoader, ivShare);
                if (gifImage != null) {
                    gifImage.setOnClickListener(v -> {
                        if (isRecording || isAdminChat) return;
                        String url = !TextUtils.isEmpty(chat.getMessage())
                                ? chat.getMessage()
                                : chat.getThumbnail();
                        openChatImageViewer(chat, url, false);
                    });
                }
                if (ivShare != null) {
                    ivShare.setOnClickListener(v -> {
                        if (isRecording || isAdminChat) return;
                        showChatSendToSheet(chat);
                    });
                }
            }
        }

        /**
         * Clip GIF bubble to 18dp corners via container outline.
         * Must not use RoundedImageView / Glide bitmap transforms — those freeze GIF playback.
         */
        private void applyGifRoundedCorners(@Nullable View gifContainer) {
            if (gifContainer == null) return;
            final float radius = 18f * mContext.getResources().getDisplayMetrics().density;
            gifContainer.setBackgroundResource(R.drawable.bg_chat_gif_round);
            gifContainer.setClipToOutline(true);
            gifContainer.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            // Outline needs real size — re-apply after layout if first bind is 0x0
            if (gifContainer.getWidth() == 0 || gifContainer.getHeight() == 0) {
                gifContainer.post(() -> {
                    gifContainer.invalidateOutline();
                    gifContainer.setClipToOutline(true);
                });
            } else {
                gifContainer.invalidateOutline();
            }
        }

        /**
         * Load animated GIF into a plain ImageView.
         * Do not use RoundedImageView / bitmap transforms — they freeze GIF playback.
         */
        private void loadAnimatedGif(ImageView gifImage, String gifUrl) {
            if (gifImage == null) return;
            if (TextUtils.isEmpty(gifUrl)) {
                gifImage.setImageResource(R.drawable.bg_card_curve);
                return;
            }
            Glide.with(mContext)
                    .asGif()
                    .load(gifUrl)
                    .diskCacheStrategy(DiskCacheStrategy.DATA)
                    .placeholder(R.drawable.bg_card_curve)
                    .error(R.drawable.bg_card_curve)
                    .into(gifImage);
        }

        private void setGifImage(Context mContext, String attachment, ImageView gifImage) {
            loadAnimatedGif(gifImage, attachment);
        }

        public class ReceiveStreamHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView txtMessage;
            TextView txtChatTime;
            RelativeLayout itemLay;

            public ReceiveStreamHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                txtMessage = view.findViewById(R.id.txtMessage);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                itemLay = view.findViewById(R.id.itemLay);
            }

            public void bind(ChatResponse chat, int position) {
                bindReceiveAvatar(userImage, position);
                String[] link = chat.getMessage().split(Constants.TAG_HTTP);
                String message = null;
                if (link.length > 1) {
                    message = Constants.TAG_HTTP + link[1];
                    SpannableStringBuilder str = new SpannableStringBuilder(link[0] + message);
                    int startIndex = link[0].length();
                    int endIndex;
                    if (message.charAt(message.length() - 1) == '\"') {
                        endIndex = link[0].length() + message.length() - 1;
                    } else {
                        endIndex = link[0].length() + message.length();
                    }
//                    str.setSpan(new UnderlineSpan(), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    String finalMessage = message.trim();
                    str.setSpan(new ClickableSpan() {
                        @Override
                        public void onClick(@NonNull View view) {
                            if (NetworkReceiver.isConnected()) {
                                showLoadingDialog();
                                Log.i(TAG, "onClick: " + finalMessage);
                                FirebaseDynamicLinks.getInstance()
                                        .getDynamicLink(Uri.parse(finalMessage))
                                        .addOnSuccessListener(new OnSuccessListener<PendingDynamicLinkData>() {
                                            @Override
                                            public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                                                Uri deepLink = null;
                                                if (pendingDynamicLinkData != null) {
                                                    deepLink = pendingDynamicLinkData.getLink();
                                                    if (deepLink.getQueryParameter("stream_name") != null) {
                                                        String streamName = deepLink.getQueryParameter("stream_name");
                                                        getStreamDetails(streamName);
                                                    }
                                                }
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Logging.e(TAG, "onSuccess: " + e.getMessage());
                                            }
                                        });
                            }
                        }
                    }, startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    txtMessage.setText(str);
                } else {
                    message = link[0];
                    txtMessage.setText(message);
                }
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
//                txtMessage.setText(chat.getMessage());
                AppUtils.setChatClockText(txtChatTime, mContext, chat.getChatTime());
            }
        }

        public class SentAudioHolder extends RecyclerView.ViewHolder {
            ImageView btnUpload;
            SeekBar songSeekbar;
            TextView txtFileName;
            TextView txtDuration;
            ProgressWheel uploadProgress;
            ImageView btnPlay;
            RelativeLayout contentLay;
            FrameLayout uploadLay;
            RoundedImageView userImage;
            RelativeLayout itemLay;
            TextView txtChatTime;

            public SentAudioHolder(View view) {
                super(view);
                btnUpload = view.findViewById(R.id.btnUpload);
                songSeekbar = view.findViewById(R.id.song_seekbar);
                txtFileName = view.findViewById(R.id.txtFileName);
                txtDuration = view.findViewById(R.id.txtDuration);
                uploadProgress = view.findViewById(R.id.uploadProgress);
                btnPlay = view.findViewById(R.id.btnPlay);
                contentLay = view.findViewById(R.id.contentLay);
                uploadLay = view.findViewById(R.id.uploadLay);
                userImage = view.findViewById(R.id.userImage);
                itemLay = view.findViewById(R.id.itemLay);
                txtChatTime = view.findViewById(R.id.txtChatTime);
            }

            public void bind(ChatResponse chat) {
                Timber.tag(TAG).d("SentAudioHolder: %d, %s", getAbsoluteAdapterPosition(), new Gson().toJson(chat));
                txtDuration.setVisibility(GONE);
                if (currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                    if (MediaPlayerUtils.isPlaying()) {
                        btnPlay.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_play_white));
                        songSeekbar.setMax(MediaPlayerUtils.getTotalDuration());
                        songSeekbar.setProgress(MediaPlayerUtils.getCurrentDuration());
                    } else {
                        btnPlay.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_play_white));
                        File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO_SENT, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                        if (file != null) {
                            long totalDuration = storageUtils.getMediaDuration(file);
                            txtDuration.setText(milliSecondsToTimer(totalDuration));
                        }
                    }
                    songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                            if (fromUser && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                                MediaPlayerUtils.applySeekBarValue(progress);
                            }
                        }

                        @Override
                        public void onStartTrackingTouch(SeekBar seekBar) {

                        }

                        @Override
                        public void onStopTrackingTouch(SeekBar seekBar) {
                            if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                            }
                        }
                    });
                } else {
                    btnPlay.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_play_white));
                    songSeekbar.setProgress(0);
                    File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO_SENT, getFileName(chat.getMessage()), Constants.TAG_AUDIO);
                    if (file != null) {
                        long totalDuration = storageUtils.getMediaDuration(file);
                        songSeekbar.setMax((int) totalDuration);
                        txtDuration.setText(milliSecondsToTimer(totalDuration));
                        txtDuration.setVisibility(View.VISIBLE);
                        songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                            @Override
                            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                                if(isRecording)
                                    return;
                                if (fromUser && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                                    MediaPlayerUtils.applySeekBarValue(progress);
                                }
                            }

                            @Override
                            public void onStartTrackingTouch(SeekBar seekBar) {

                            }

                            @Override
                            public void onStopTrackingTouch(SeekBar seekBar) {
                                if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                                }
                            }
                        });
                    } else {
                        songSeekbar.setMax(0);
                        txtDuration.setVisibility(GONE);
                    }
                }
                AppUtils.setChatClockText(txtChatTime, mContext, chat.getChatTime());
                btnUpload.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.upload));

                switch (chat.getProgress()) {
                    case "":
                        uploadProgress.setVisibility(View.VISIBLE);
                        uploadProgress.spin();
                        btnUpload.setVisibility(View.VISIBLE);
                        songSeekbar.setVisibility(View.INVISIBLE);
                        txtFileName.setText(R.string.uploading);
                        txtFileName.setVisibility(View.VISIBLE);
                        break;
                    case Constants.TAG_COMPLETED:
                        uploadProgress.setVisibility(GONE);
                        uploadProgress.stopSpinning();
                        btnUpload.setVisibility(GONE);
                        songSeekbar.setVisibility(View.VISIBLE);
                        btnPlay.setVisibility(View.VISIBLE);
                        txtFileName.setVisibility(GONE);
                        txtDuration.setVisibility(View.VISIBLE);
                        File tempFile = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO_SENT, getFileName((chat.getMessage())), StorageUtils.TAG_AUDIO);
                        if (tempFile == null || !tempFile.exists()) {
                            txtDuration.setVisibility(GONE);
                            songSeekbar.setMax(0);
//                            btnUpload.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.download));
                        }
                        break;
                    case "error":
                        uploadProgress.setVisibility(View.VISIBLE);
                        uploadProgress.stopSpinning();
                        btnUpload.setVisibility(View.VISIBLE);
                        songSeekbar.setVisibility(View.INVISIBLE);
                        btnPlay.setVisibility(GONE);
                        txtFileName.setText(R.string.retry);
                        txtFileName.setVisibility(View.VISIBLE);
                        break;
                }

                userImage.setVisibility(GONE);
                ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                    if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                        userImage.setVisibility(GONE);
                        Glide.with(mContext)
                                .load(Constants.USER_IMAGE_URL + partnerImage)
                                .apply(new RequestOptions().placeholder(R.drawable.alhawana).error(R.drawable.alhawana))
                                .into(userImage);
                    }
                }

                btnUpload.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (NetworkReceiver.isConnected()) {
                            File savedFile = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO_SENT, getFileName((chat.getMessage())), StorageUtils.TAG_AUDIO);
                            if (savedFile != null) {
                                File uploadedFile = storageUtils.getImage(StorageUtils.TAG_AUDIO_SENT, chat.getMessage());
                                uploadProgress.spin();
                                uploadAudio(storageUtils.getFileBytes(uploadedFile.getAbsolutePath()), getFileName(uploadedFile.getAbsolutePath()), new JSONObject());
                            }
                        } else {
                            App.makeToast(getString(R.string.no_internet_connection));
                        }
                    }
                });

                btnPlay.setOnClickListener(view -> {
                    if(isRecording)
                        return;
                    File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO_SENT, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                    Uri voiceURI = storageUtils.getUriFromFile(file);
                    Log.d(TAG, "bind: "+file);
                    Log.d(TAG, "bind1: "+voiceURI);
                    if (file != null) {
                        txtDuration.setVisibility(View.VISIBLE);
                        if (currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            if (MediaPlayerUtils.isPlaying()) {
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                                MediaPlayerUtils.pauseMediaPlayer();
                            } else {
                                songSeekbar.setMax(storageUtils.getMediaDuration(file));
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                                startPlayer(voiceURI, songSeekbar.getProgress(), mContext);
                            }
                        } else {
                            stopAudioViewHolder();
                            currentMessageId = chat.getMessageId();
                            songSeekbar.setMax(storageUtils.getMediaDuration(file));
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                            startPlayer(voiceURI, songSeekbar.getProgress(), mContext);
                        }
                    } else {
                        /*downloadFile(Constants.CHAT_IMG_PATH + message.attachment,
                                TAG_AUDIO_SENT, downloadLay, progressbar);*/
                        Toast.makeText(mContext, getString(R.string.file_not_found), Toast.LENGTH_SHORT).show();
                    }
                });
                songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if(isRecording)
                            return;
                        if (fromUser && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                            MediaPlayerUtils.applySeekBarValue(progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                        }
                    }
                });
            }
        }

        public class ReceiveAudioHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            ImageView btnDownload;
            SeekBar songSeekbar;
            TextView txtFileName;
            TextView txtDuration;
            ProgressWheel downloadProgress;
            ImageView btnPlay;
            RelativeLayout contentLay;
            FrameLayout downloadLay;
            TextView txtChatTime;
            RelativeLayout itemLay;

            public ReceiveAudioHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                btnDownload = view.findViewById(R.id.btnDownload);
                songSeekbar = view.findViewById(R.id.song_seekbar);
                txtFileName = view.findViewById(R.id.txtFileName);
                txtDuration = view.findViewById(R.id.txtDuration);
                downloadProgress = view.findViewById(R.id.downloadProgress);
                btnPlay = view.findViewById(R.id.btnPlay);
                contentLay = view.findViewById(R.id.contentLay);
                downloadLay = view.findViewById(R.id.downloadLay);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                itemLay = view.findViewById(R.id.itemLay);
            }

            public void bind(ChatResponse chat, int position) {
                Timber.tag(TAG).d("ReceiveAudioHolder: %d, %s", getAbsoluteAdapterPosition(), new Gson().toJson(chat));
                bindReceiveAvatar(userImage, position);
                AppUtils.setChatClockText(txtChatTime, mContext, chat.getChatTime());
                if (currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                    if (MediaPlayerUtils.isPlaying()) {
                        btnPlay.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_pause_white));
                        songSeekbar.setMax(MediaPlayerUtils.getTotalDuration());
                        songSeekbar.setProgress(MediaPlayerUtils.getCurrentDuration());
                    } else {
                        btnPlay.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_play_white));
                        Uri voiceURI = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            voiceURI = storageUtils.getFileUri(StorageUtils.TAG_AUDIO, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                        } else {
                            File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                            voiceURI = storageUtils.getUriFromFile(file);
                        }
                        if (voiceURI != null) {
                            setAudioUri(chat, voiceURI);
                        }
                    }
                    songSeekbar.setEnabled(true);
                    songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                            if(isRecording)
                                return;
                            if (fromUser && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                                MediaPlayerUtils.applySeekBarValue(progress);
                            }
                        }

                        @Override
                        public void onStartTrackingTouch(SeekBar seekBar) {

                        }

                        @Override
                        public void onStopTrackingTouch(SeekBar seekBar) {
                            if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                            }
                        }
                    });
                } else {
                    btnPlay.setImageResource(R.drawable.ic_play_white);
                    Uri voiceURI = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        voiceURI = storageUtils.getFileUri(StorageUtils.TAG_AUDIO, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                    } else {
                        File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                        voiceURI = storageUtils.getUriFromFile(file);
                    }
                    if (voiceURI != null) {
                        setAudioUri(chat, voiceURI);
                    } else {
                        setError();
                    }
                    songSeekbar.setProgress(0);
                }

                btnDownload.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(isRecording)
                            return;
                        if (!PermissionsUtils.checkStoragePermission(mContext)) {
                            requestStoragePermissions();
                        } else {
                            if (NetworkReceiver.isConnected()) {
                                downloadAudioFile(chat, StorageUtils.TAG_AUDIO, StorageUtils.TAG_AUDIO);
                            } else {
                                App.makeToast(getString(R.string.no_internet_connection));
                            }
                        }
                    }
                });

                btnPlay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(isRecording)
                            return;
                        Uri voiceURI = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            voiceURI = storageUtils.getFileUri(StorageUtils.TAG_AUDIO, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                            Log.d(TAG, "onClick: "+ voiceURI);
                        } else {
                            File file = storageUtils.getSrcFile(StorageUtils.TAG_AUDIO, getFileName(chat.getMessage()), StorageUtils.TAG_AUDIO);
                            voiceURI = storageUtils.getUriFromFile(file);
                        }

                        if (voiceURI != null) {
                            txtDuration.setVisibility(View.VISIBLE);
                            if (currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                if (MediaPlayerUtils.isPlaying()) {
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                                    MediaPlayerUtils.pauseMediaPlayer();
                                } else {
                                    songSeekbar.setMax(storageUtils.getMediaDuration(mContext, voiceURI));
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                                    startPlayer(voiceURI, songSeekbar.getProgress(), mContext);
                                }
                            } else {
                                stopAudioViewHolder();
                                currentMessageId = chat.getMessageId();
                                songSeekbar.setMax(storageUtils.getMediaDuration(mContext, voiceURI));
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                                startPlayer(voiceURI, songSeekbar.getProgress(), mContext);
                            }
                        } else {
                            Toast.makeText(mContext, getString(R.string.file_not_found), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }

            private void downloadAudioFile(ChatResponse chat, String from, String fileType) {
                downloadProgress.spin();
                btnDownload.setVisibility(GONE);
                File tempFile = new File(StorageUtils.getInstance(mContext).getExtCacheDir(), getFileName(chat.getMessage()));
                Data.Builder builder = new Data.Builder();
                builder.putString(Constants.TAG_URL, chat.getMessage());
                builder.putString(Constants.TAG_FILE_NAME, tempFile.getName());
                builder.putString(Constants.TAG_OUTPUT_PATH, tempFile.getAbsolutePath());
                builder.putString(Constants.TAG_FROM, from);

                OneTimeWorkRequest downloadWorkRequest = new OneTimeWorkRequest.Builder(FileDownloadWorker.class)
                        .setConstraints(new Constraints.Builder()
                                .setRequiredNetworkType(NetworkType.CONNECTED)
                                .build())
                        .setInputData(builder.build())
                        .build();
                WorkManager workManager = WorkManager.getInstance(getApplicationContext());
                workManager.enqueue(downloadWorkRequest);
                workManager.getWorkInfoByIdLiveData(downloadWorkRequest.getId()).observe(ChatActivity.this, workInfo -> {
                    if (workInfo.getState().isFinished()) {
                        if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                            String downloadPath = workInfo.getOutputData().getString(Constants.TAG_OUTPUT_PATH);
                            Timber.tag(TAG).d("downloadAudioFile: %s", downloadPath);
                            File inputFile = new File(downloadPath);
                            Uri outputUri;
                            File outputFile;
                            String durationStr;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                outputUri = StorageUtils.getInstance(ChatActivity.this).saveFileInStorageV10(inputFile, inputFile.getName(), fileType);
//                                long duration = storageUtils.getAudioDuration(ChatActivity.this, outputUri, StorageUtils.TAG_AUDIO);
//                                durationStr = AppUtils.formateMilliSeccond(duration);

                                setAudioUri(chat, outputUri);
                            } else {
                                outputFile = StorageUtils.getInstance(ChatActivity.this).saveFileInStorage(inputFile, from, fileType);
//                                int duration = storageUtils.getMediaDuration(outputFile);
//                                durationStr = AppUtils.formateMilliSeccond(duration);
                                outputUri = storageUtils.getUriFromFile(outputFile);
                                setAudioUri(chat, outputUri);
                            }
                        } else {
                            setError();
                        }
                    }
                });
            }

            private void setAudioUri(ChatResponse chat, Uri voiceURI) {
                downloadLay.setVisibility(GONE);
                btnDownload.setVisibility(GONE);
                downloadProgress.setVisibility(GONE);
                downloadProgress.stopSpinning();
                txtDuration.setVisibility(View.VISIBLE);
                long totalDuration = storageUtils.getAudioDuration(mContext, voiceURI, StorageUtils.TAG_AUDIO);
                txtDuration.setText(milliSecondsToTimer(totalDuration));
                songSeekbar.setEnabled(true);
                songSeekbar.setProgress(0);
                songSeekbar.setMax((int) totalDuration);
                btnPlay.setVisibility(View.VISIBLE);
                songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if(isRecording)
                            return;
                        if (fromUser && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_play_white));
                            MediaPlayerUtils.applySeekBarValue(progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                        }
                    }
                });
            }

            public void setError() {
                downloadLay.setVisibility(View.VISIBLE);
                btnDownload.setVisibility(View.VISIBLE);
                downloadProgress.setVisibility(View.VISIBLE);
                downloadProgress.stopSpinning();
                songSeekbar.setEnabled(false);
                btnPlay.setVisibility(GONE);
                txtDuration.setVisibility(View.INVISIBLE);
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                progressBar = parent.findViewById(R.id.progressBar);
            }
        }
    }

    private void startPlayer(Uri voiceURI, int progress, Context mContext) {
        try {
            isPlayplaying = true;
            App.pauseExternalAudio(mContext);
            MediaPlayerUtils.startAndPlayMediaPlayer(mContext, voiceURI, ChatActivity.this, progress);
        } catch (IOException e) {
            Log.e(TAG, "startPlayer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void getStreamDetails(String streamName) {
        Log.d(TAG, "getStreamDetails: "+streamName);
        ApiInterface apiInterfacelive;
        apiInterfacelive= ApiClient.getClient().create(ApiInterface.class);
        Call<StreamDetails> call3 = apiInterfacelive.getStreamDetails(SharedPref.getString(SharedPref.AUTH_TOKEN,""), SharedPref.getString(SharedPref.USER_ID,""), streamName);
        call3.enqueue(new Callback<StreamDetails>() {
            @Override
            public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                if (response.isSuccessful()) {

                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        hideLoadingDialog();
                        StreamDetails streamData = response.body();


                        Log.d(TAG, "onResponse: "+new Gson().toJson(streamData));

                        if (!streamData.getType().equals(Constants.TAG_LIVE)) {
                            Intent intent = new Intent(ChatActivity.this, PlayerActivity.class);
                            intent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                            intent.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                            intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                            intent.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                            intent.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                            intent.putExtra(Constants.TAG_FROM, "MainActivity");
                            intent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                            intent.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                            intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                            intent.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                            intent.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                            intent.putExtra("stream_data",streamData);
                            startActivity(intent);
                        } else {
                            /*ZEGOLiveStreamingManager.getInstance().init();
                            Intent intent = new Intent(ChatActivity.this, PkLiveStreamingActivity.class);
                            intent.putExtra("from", "viewer"); //from this page
                            intent.putExtra("type", streamData.getStreamType());
                            intent.putExtra("publisherName",streamData.getPostedBy());
                            intent.putExtra(StreamConstants.TAG_TITLE, streamData.getTitle());
                            intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamData.getName());
                            intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamData.getInviteLink());
                            intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                            intent.putExtra("hostId", streamData.getPublisherId());
                            intent.putExtra("hostName",streamData.getPostedBy());
                            intent.putExtra("hostImage",streamData.getPublisherImage());
                            intent.putExtra("host", false );
                            intent.putExtra("liveID", streamData.getName());
                            intent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                            intent.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                            intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                            intent.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                            intent.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                            Bundle arguments = new Bundle();
                            arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, streamData);
                            intent.putExtras(arguments);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_SUBSCRIBE);
                            startActivity(intent);*/
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<StreamDetails> call, Throwable t) {
                call.cancel();
                Log.e(TAG, "onFailure: " + t.getMessage());
                hideLoadingDialog();
            }
        });
    }

    private void initLoadingDialog() {
        dialogLoading = new DialogLoading();
        dialogLoading.setContext(this);
        dialogLoading.setCancelable(false);
    }

    private void showLoadingDialog() {
        if (!dialogLoading.isAdded())
            dialogLoading.show(getSupportFragmentManager(), TAG);
    }

    private void hideLoadingDialog() {
        dialogLoading.dismissAllowingStateLoss();
    }

    class PostDiffCallback extends DiffUtil.Callback {

        private final List<ChatResponse> oldPosts, newPosts;
        private ChatResponse temp;

        public PostDiffCallback(List<ChatResponse> oldPosts, List<ChatResponse> newPosts) {
            this.oldPosts = oldPosts;
            this.newPosts = newPosts;
        }

        @Override
        public int getOldListSize() {
            return oldPosts.size();
        }

        @Override
        public int getNewListSize() {
            return newPosts.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            if ((oldPosts.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                    newPosts.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                return true;
            } else {
                return oldPosts.get(oldItemPosition).getMessageId().equals(newPosts.get(newItemPosition).getMessageId());
            }
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            if ((oldPosts.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                    newPosts.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                return true;
            } else {
                ChatResponse newProduct = newPosts.get(newItemPosition);
                ChatResponse oldProduct = oldPosts.get(oldItemPosition);
                return newProduct.getMessageId().equals(oldProduct.getMessageId()) &&
                        newProduct.getDeliveryStatus().equals(oldProduct.getDeliveryStatus());


            }
        }

        @Nullable
        @Override
        public Object getChangePayload(int oldItemPosition, int newItemPosition) {
            newPosts.get(newItemPosition).setDeliveryStatus(Constants.TAG_READ);
            return super.getChangePayload(oldItemPosition, newItemPosition);
        }
    }


    /*private ListUpdateCallback listUpdateCallback = new ListUpdateCallback() {
        @Override
        public void onInserted(int position, int count) {
            // custom observer methods
            adapter.notifyItemRangeInserted(position, count);
        }

        @Override
        public void onRemoved(int position, int count) {
            // custom observer methods
            adapter.notifyItemRangeRemoved(position, count);
        }

        @Override
        public void onMoved(int fromPosition, int toPosition) {
            // custom observer methods
            adapter.notifyItemMoved(fromPosition, toPosition);
        }

        @Override
        public void onChanged(int position, int count, Object payload) {
            // custom observer methods
            adapter.notifyItemRangeChanged(position, count);
        }
    };*/

    @SuppressLint("StaticFieldLeak")
    private class DownloadImage extends AsyncTask<String, Integer, Bitmap> {
        String imagePath;
        private Bitmap rotatedBitmap;
        int orientation = 0;
        String fileName;
        int fileLength;
        DownloadListener downloadListener;

        public DownloadImage(String imagePath, DownloadListener downloadListener) {
            this.imagePath = imagePath;
            this.downloadListener = downloadListener;
        }

        protected Bitmap doInBackground(String... urls) {
            String imageURL = /*Constants.CHAT_IMAGE_URL +*/ imagePath;
            Bitmap bitmap = null;
            fileName = getFileName(imageURL);
            rotatedBitmap = null;
            try {
                try {
                    InputStream inputStream = new URL(imageURL).openStream();
                    /*ExifInterface exif = null;     //Since API Level 5
                    try {
                        exif = new ExifInterface(inputStream);
                        orientation = exif.getRotationDegrees();
                        Logging.e(TAG, " orientation " + orientation);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }*/
                    bitmap = BitmapFactory.decodeStream(inputStream);
                    if (bitmap == null) {
                        return null;
                    } else {
//                        rotatedBitmap = rotateImage(bitmap, orientation);
                        rotatedBitmap = bitmap;
                        storageUtils.saveToSDCard(rotatedBitmap, StorageUtils.TAG_IMAGE, fileName + Constants.IMAGE_EXTENSION);
                    }

                } catch (Exception e) {
                    Logging.e("Error Message", e.getMessage());
                    e.printStackTrace();
                }
            } catch (Exception e) {
                Log.e("Error Message", e.getMessage());
                e.printStackTrace();
            }
            return rotatedBitmap;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);
            Log.e(TAG, "onProgressUpdate: " + values[0]);
        }

        protected void onPostExecute(Bitmap result) {
            super.onPostExecute(result);
            downloadListener.onDownloaded(result);
        }
    }

    public static Bitmap rotateImage(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(),
                matrix, true);
    }

    public interface DownloadListener {
        void onDownloading();

        void onDownloaded(Bitmap bitmap);

        void onAudioDownloaded(String filePath);
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
    }

    //Addon Voice Chat
//    OnRecordListener listener = new OnRecordListener() {
//        @Override
//        public void onStart() {
//            MediaPlayerUtils.pauseMediaPlayer();
//            if (currentMessageId != null) {
//                ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
//                int tempPosition = -1;
//                if (chatList.contains(tempMsgData)) {
//                    tempPosition = chatList.indexOf(tempMsgData);
//                }
//                if (tempPosition != -1) {
//                    RecyclerView.ViewHolder tempViewHolder = recyclerView.findViewHolderForAdapterPosition(tempPosition);
//                    if (tempViewHolder instanceof ChatAdapter.SentAudioHolder) {
//                        ChatAdapter.SentAudioHolder holder = (ChatAdapter.SentAudioHolder) tempViewHolder;
//
//                        holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
//                    }
//                }
//            }
//            isRecording = true;
//            edtMessage.setVisibility(View.VISIBLE);
//            attachLay.setVisibility(GONE);
//            btnAdd.setVisibility(GONE);
//            btnGif.setVisibility(GONE);
//            if (!PermissionsUtils.checkRecordPermission(ChatActivity.this)) {
//                recordView.setOnRecordListener(null);
//                btnAdd.setVisibility(View.VISIBLE);
//                btnGif.setVisibility(View.VISIBLE);
//                requestAudioPermission();
//            } else {
//                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
//                    App.makeToast(getString(R.string.unblock_description));
//                } else {
//                    startVoice();
//                }
//            }
//        }
//
//        @Override
//        public void onCancel() {
//            isRecording = false;
//            edtMessage.requestFocus();
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    AppUtils.hideKeyboard(ChatActivity.this);
//                    edtMessage.requestFocus();
//                    edtMessage.setVisibility(View.VISIBLE);
//                    btnAdd.setVisibility(View.VISIBLE);
///*
//                    btnGif.setVisibility(View.VISIBLE);
//*/
//                    recordView.setVisibility(GONE);
//                }
//            }, 1000);
//
//        }
//
//        @Override
//        public void onFinish(long recordTime) {
//            isRecording = false;
//
//            if (recordTime >= 2000) {
//
//                socketDuration = AppUtils.formateMilliSecconds(recordTime);
//
//                edtMessage.requestFocus();
//                if (!NetworkReceiver.isConnected()) {
//                    AppUtils.showSnack(ChatActivity.this, findViewById(R.id.parentLay), false);
//                } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
//                    Log.i(TAG, "onFinish: ");
//                    if (null != mediaRecorder) {
//                        try {
//                            mediaRecorder.stop();
//                        } catch (RuntimeException ignored) {
//                        }
//                    }
//                    edtMessage.setVisibility(View.VISIBLE);
//                    btnAdd.setVisibility(GONE);
//                    btnGif.setVisibility(GONE);
//                    recordView.setVisibility(GONE);
//                } else {
//                    if (null != mediaRecorder) {
//                        try {
//                            mediaRecorder.stop();
//                        } catch (RuntimeException ignored) {
//                        }
//                    }
//
//                    edtMessage.setVisibility(View.VISIBLE);
//                    btnAdd.setVisibility(View.VISIBLE);
///*
//                    btnGif.setVisibility(View.VISIBLE);
//*/
//                    recordView.setVisibility(GONE);
//                    String fileName = getFileName(recordVoicePath);
//                    JSONObject jsonObject = updateDB(Constants.TAG_AUDIO, fileName, recordVoicePath, "", Constants.TAG_SENDING);
//                    Log.e("checkpath", "-" + recordVoicePath);
//                    uploadAudio(storageUtils.getFileBytes(recordVoicePath), fileName, jsonObject);
//                }
//            } else if (!PermissionsUtils.checkRecordPermission(ChatActivity.this)) {
//                stopAudioViewHolder();
//                App.makeToast(getString(R.string.audio_record_permission_error));
//            } else {
//                stopAudioViewHolder();
//                edtMessage.setVisibility(View.VISIBLE);
//                btnAdd.setVisibility(View.VISIBLE);
///*
//                btnGif.setVisibility(View.VISIBLE);
//*/
//                recordView.setVisibility(GONE);
//                AppUtils.hideKeyboard(ChatActivity.this);
//                App.makeToast(getString(R.string.audio_length_error));
//            }
//
//
//        }
//
//        @Override
//        public void onLessThanSecond() {
//            stopAudioViewHolder();
//            edtMessage.setVisibility(View.VISIBLE);
//            btnAdd.setVisibility(View.VISIBLE);
    ///*
//            btnGif.setVisibility(View.VISIBLE);
//*/
//            recordView.setVisibility(GONE);
//            AppUtils.hideKeyboard(ChatActivity.this);
//            if (recordAudioPermission == 0) {
//                App.makeToast(getString(R.string.hold_audio));
//            }
//
//        }
//    };

    //Addon Voice Chat
//    private void setVoiceRecorder() {
//        recordView.setCounterTimeColor(Color.parseColor("#000000"));
//        recordView.setSmallMicColor(ContextCompat.getColor(ChatActivity.this, R.color.colorPrimary));
//        recordView.setSlideToCancelTextColor(Color.parseColor("#000000"));
//        recordView.setLessThanSecondAllowed(false);
//        recordView.setSlideToCancelText(getString(R.string.slide_to_cancel));
//
//        recordView.setSmallMicIcon(R.drawable.recv_ic_mic_white);
//
//        recordView.setCustomSounds(0, 0, 0);
//
//        recordView.setCancelBounds(80);
//
//        btnRecord.setOnRecordClickListener(new OnRecordClickListener() {
//            @Override
//            public void onClick(View v) {
//
//            }
//        });
//
//        recordView.setOnBasketAnimationEndListener(new OnBasketAnimationEnd() {
//            @Override
//            public void onAnimationEnd() {
//
//            }
//        });
//
//        btnRecord.setRecordView(recordView);
//        recordView.setOnRecordListener(listener);
//    }

    public void resumeExternalAudio(Context context) {
        if (AppUtils.isExternalPlay) {
            AppUtils.isExternalPlay = false;
            Intent i = new Intent("com.android.music.musicservicecommand");
            i.putExtra("command", "play");
            context.sendBroadcast(i);
        }
    }

    private String milliSecondsToTimer(long milliseconds) {
        String finalTimerString = "";
        String secondsString = "";

        // Convert total duration into time
        int hours = (int) (milliseconds / (1000 * 60 * 60));
        int minutes = (int) (milliseconds % (1000 * 60 * 60)) / (1000 * 60);
        int seconds = (int) ((milliseconds % (1000 * 60 * 60)) % (1000 * 60) / 1000);
        // Add hours if there
        if (hours > 0) {
            finalTimerString = hours + ":";
        }

        // Prepending 0 to seconds if it is one digit
        if (seconds < 10) {
            secondsString = "0" + seconds;
        } else {
            secondsString = "" + seconds;
        }

        finalTimerString = finalTimerString + minutes + ":" + secondsString;

        // return timer string
        return finalTimerString;
    }

    public void MediaRecorderReady() {
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mediaRecorder.setOutputFile(recordVoicePath);
    }

    //Addon Voice Record
/*    private void startVoice() {
        btnAdd.setVisibility(GONE);
        btnGif.setVisibility(GONE);

//        recordView.setVisibility(View.VISIBLE);
        edtMessage.setVisibility(GONE);
        if (PermissionsUtils.checkRecordPermission(ChatActivity.this)) {
            if (!NetworkReceiver.isConnected()) {
                AppUtils.showSnack(ChatActivity.this, findViewById(R.id.parentLay), false);
            } else {
                String fileName = (getString(R.string.app_name) + "_" + System.currentTimeMillis() + Constants.AUDIO_EXTENSION).replaceAll(" ", "");
                File mDir = storageUtils.getDirectory(StorageUtils.TAG_AUDIO_SENT, true);
                recordVoicePath = new File(mDir, fileName).getAbsolutePath();
                MediaRecorderReady();
                try {
                    mediaRecorder.prepare();
                    mediaRecorder.start();

                } catch (Exception e) {
                    Log.e(TAG, "startVoice: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            requestAudioPermission();
        }
    }*/

    public void pauseExternalAudio(Context context) {
        AudioManager manager = (AudioManager) context.getSystemService(AUDIO_SERVICE);
        if (manager.isMusicActive()) {
            AppUtils.isExternalPlay = true;
            Intent i = new Intent("com.android.music.musicservicecommand");
            i.putExtra("command", "pause");
            context.sendBroadcast(i);
        }
    }

    private void playMedia(final Context context, final int position, final String from) {
        try {
            ImageView play;
            TextView time;
            SeekBar seek;
            View itemView;
            boolean isAudioPlay = false;
            if (playingPosition != position) {
                if (player.isPlaying() || playingPosition != -1) {
                    itemView = mLayoutManager.findViewByPosition(playingPosition);
                    assert itemView != null;
                    play = itemView.findViewById(R.id.btnPlay);
                    time = itemView.findViewById(R.id.txtDuration);
                    seek = itemView.findViewById(R.id.song_seekbar);
                    time.setText(milliSecondsToTimer(player.getDuration()));
                    play.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                    player.pause();
                    if (seekBar != null)
                        seekBar.setProgress(0);
                    seekBar = null;
                }
                playingPosition = position;
                itemView = mLayoutManager.findViewByPosition(playingPosition);
                play = itemView.findViewById(R.id.btnPlay);
                time = itemView.findViewById(R.id.txtDuration);
                seek = itemView.findViewById(R.id.song_seekbar);
                play.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                isAudioPlay = true;
                if (player != null) {
                    player.stop();
                    player.reset();
                }
                if (seekBar != null) {
                    seekBar.setProgress(0);
                    seekBar = null;
                }

                Log.d(TAG, "getmessage res: " + chatList.get(position).getMessage());

                File file = storageUtils.getImage(from, getFileName(chatList.get(position).getMessage()));

                /*Log.d(TAG, "playMedia: "+file.getAbsolutePath());*/

                //Uri voiceURI = FileProvider.getUriForFile(getApplicationContext(), BuildConfig.APPLICATION_ID + ".provider", file);
                seek.setTag(playingPosition);
                seekBar = seek;
                txtAudioTime = time;

                player.setAudioStreamType(AudioManager.STREAM_MUSIC);
                try {
                    player.setDataSource(getApplicationContext(), Uri.fromFile(file.getAbsoluteFile()));
                    pauseExternalAudio(context);
                    player.prepareAsync();
                    player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                        @Override
                        public void onPrepared(MediaPlayer mediaPlayer) {
                            mediaPlayer.start();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }

                seekHandler.removeCallbacks(moveSeekBarThread);
            } else {
                itemView = mLayoutManager.findViewByPosition(playingPosition);
                play = itemView.findViewById(R.id.btnPlay);
                time = itemView.findViewById(R.id.txtDuration);
                seek = itemView.findViewById(R.id.song_seekbar);
                seekBar = seek;
                txtAudioTime = time;
                if (player.isPlaying()) {
                    isAudioPlay = false;
                    play.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                    player.pause();
                    resumeExternalAudio(context);
                } else {
                    isAudioPlay = true;
                    pauseExternalAudio(context);
                    play.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                    player.start();
                }
            }

            boolean finalIsAudioPlay = isAudioPlay;


            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {

                        if (seekBar.getTag().toString().equals("" + playingPosition)) {
                            player.seekTo(progress);
                            seekBar.setProgress(progress);
                            long currentDuration = player.getCurrentPosition();
                            txtAudioTime.setText(milliSecondsToTimer(currentDuration));
                        }
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    if (seekBar.getTag().toString().equals("" + playingPosition)) {
                        if (!player.isPlaying() && finalIsAudioPlay) {
                            player.start();
                        }
                        player.seekTo(seekBar.getProgress());
                    }
                }
            });

            seekHandler.postDelayed(moveSeekBarThread, 100);

            ImageView finalPlay = play;
            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    finalPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                    seekBar.setProgress(0);
                }
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }

    }

    //Addon Smart Reply
    /*private void generateReplies(ChatResponse lastMessage) {
        // If the last message in the chat thread is not sent by the "other" user, don't generate
        // smart replies.
        Log.d(TAG, "generateReplies: txt" + lastMessage.getMessageType());
        Log.d(TAG, "generateReplies: received" + lastMessage.getMessageEnd());
        Log.d(TAG, "generateReplies: user id" + lastMessage.getUserId());
        Log.d(TAG, "generateReplies: chat id" + chatId);

        if (lastMessage.getMessageType().equals(Constants.TAG_TEXT) && lastMessage.getMessageEnd().equals(Constants.TAG_RECEIVED) && !lastMessage.getUserId().equals(chatId)) {
            mSmartRepliesRecycler.setVisibility(View.VISIBLE);
            List<TextMessage> chatHistory = new ArrayList<>();
            chatHistory.add(TextMessage.createForRemoteUser(lastMessage.getMessage(),
                    System.currentTimeMillis(), GetSet.getUserId()));

            smartReply.suggestReplies(chatHistory)
                    .addOnSuccessListener(smartReplySuggestionResult -> {
                        if (smartReplySuggestionResult.getStatus() == SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE) {
                            // The conversation's language isn't supported, so
                            // the result doesn't contain any suggestions.
                            Log.e(TAG, "generateReplies: " + SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE);

                        } else if (smartReplySuggestionResult.getStatus() == SmartReplySuggestionResult.STATUS_SUCCESS) {
                            // Task completed successfully
                            // ...
                            List<SmartReplySuggestion> suggestion = smartReplySuggestionResult.getSuggestions();
                            Log.i(TAG, "generateRepliess: " + new Gson().toJson(suggestion));
                            mChipAdapter.setSuggestions(suggestion);
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "generateRepliesfa: " + e.getMessage());
                        }
                    });
        } else {
            mSmartRepliesRecycler.setVisibility(View.GONE);
        }
    }*/

}