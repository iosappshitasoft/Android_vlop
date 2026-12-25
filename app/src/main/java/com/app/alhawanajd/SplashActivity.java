package com.app.alhawanajd;


import android.annotation.SuppressLint;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.hardware.fingerprint.FingerprintManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.app.addon.livestream.external.utils.StreamConstants;
import com.app.alhawanajd.profile.OthersProfileActivity;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.ActivityResult;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.FirebaseApp;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.gson.Gson;
import com.app.alhawanajd.BuildConfig;
import com.app.alhawanajd.R;
import com.app.db.DBHelper;
import com.app.helper.AppWebSocket;
import com.app.helper.StorageUtils;
import com.app.helper.callback.FingerPrintCallBack;
import com.app.model.AddDeviceRequest;
import com.app.model.ForceUpdateRequest;
import com.app.model.ForceUpdateResponse;
import com.app.model.GetSet;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.DevicePref;
import com.app.utils.Logging;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.app.utils.api.CommonApi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;

import timber.log.Timber;

public class SplashActivity extends BaseFragmentActivity /*implements OSSubscriptionObserver*/ {

    private static final String TAG = SplashActivity.class.getSimpleName();
    private static final Logger log = LoggerFactory.getLogger(SplashActivity.class);
    private ApiInterface apiInterface;
    DBHelper dbHelper;
    ImageView splashImage;
    private BiometricPrompt.PromptInfo promptInfo;
    private ExecutorService executor;
    private BiometricPrompt biometricPrompt;
    private AppUpdateManager appUpdateManager;
    InstallStateUpdatedListener listener;
    private boolean isMandatoryUpdate = true;
    private KeyStore mKeyStore;
    private KeyGenerator mKeyGenerator;
    Cipher defaultCipher;
    SecretKey secretKey;
    Cipher cipherNotInvalidated;
    private AppUtils appUtils;
    private boolean hasStream = false;
    private boolean hasVideo = false;
    private boolean hasProfile = false;
    private String streamName = null;
    private String streamId = null;
    private String profileUserId = null;
    private static final String KEY_NAME = "hitasoft";
    private char[] KEY_PASSWORD = KEY_NAME.toCharArray();
    String oneSignalId = null;
    private boolean isDeepLinkHandled = false; // Flag to track deep link handling
    private BottomSheetDialog forceUpdateDialog;
    private boolean awaitingForceUpdateReturn = false;
    private boolean forceUpdateCheckInProgress = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(uiOptions);*/

        // Hide status bar and navigation bar
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        View decorView = window.getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(uiOptions);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary));
        }


        overridePendingTransition(0, 0);
        setContentView(R.layout.activity_splash);



//        apiInterface = ApiClient.getClient().create(ApiInterface.class);
//        OneSignal.addSubscriptionObserver(this);
//        StorageUtils.getInstance(this).clearVideoCache();
        final StorageUtils storageUtils = StorageUtils.getInstance(this);
        new Thread(storageUtils::deleteCacheDir, "splash-cache").start();
        DevicePref.getInstance(getApplicationContext());
        DevicePref.putInt(DevicePref.SCREEN_WIDTH, AppUtils.getScreenWidth(this));
        DevicePref.putInt(DevicePref.SCREEN_HEIGHT, AppUtils.getScreenHeight(this));
        Timber.d("onCreate: %d, %d", DevicePref.getInstance(this).getInt(DevicePref.SCREEN_HEIGHT, 0),
                DevicePref.getInstance(this).getInt(DevicePref.SCREEN_WIDTH, 0));
        checkIsFromLink1();
        checkIsFromLink();
//        Handler handler = new Handler();
//        handler.postDelayed(new Runnable() {
//
//            @Override
//            public void run() {
//                new GetAppDefaultTask().execute();
//            }
//
//        }, 4000);



        App.isAppOpened = false;
        appUtils = new AppUtils(this);

        executor = Executors.newSingleThreadExecutor();
        appUtils.hideKeyboard(this);

        initView();
        ImageView splashImage = findViewById(R.id.splashImage);
        splashImage.setImageResource(R.drawable.vlop_logo);


        //printHashKey(SplashActivity.this);
        // start service for observing intents
//        startService(new Intent(this, LockscreenService.class));
//        printHashKey();
//        checkUser();

        handleDeepLink();
        if (!isDeepLinkHandled) {
            Handler handler = new Handler();
            handler.postDelayed(() -> new GetAppDefaultTask().execute(), 100);
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void initView() {
        splashImage = findViewById(R.id.splashImage);
        AppUtils.callerList = new ArrayList<>();
        dbHelper = DBHelper.getInstance(this);
        splashImage.setImageResource(R.drawable.vlop_logo);
    }
    private void handleDeepLink() {
        Uri data = getIntent().getData();
        if (data == null) {
            return;
        }

        String scheme = data.getScheme() != null ? data.getScheme() : "";
        String host = data.getHost() != null ? data.getHost() : "";
        String path = data.getPath() != null ? data.getPath() : "";
        Log.d(TAG, "Deep link scheme=" + scheme + " host=" + host + " path=" + path);

        String userId = null;

        // QR / camera: alhawanajd://shareprofile/{userId}
        if ("alhawanajd".equalsIgnoreCase(scheme)) {
            if ("shareprofile".equalsIgnoreCase(host)) {
                userId = data.getLastPathSegment();
            } else if (!TextUtils.isEmpty(host)
                    && !"shareprofile".equalsIgnoreCase(host)
                    && !"sharelivestream".equalsIgnoreCase(host)
                    && !"video".equalsIgnoreCase(host)
                    && !"open".equalsIgnoreCase(host)) {
                // alhawanajd://{userId}
                userId = host;
            } else if (path.startsWith("/shareprofile/")) {
                userId = data.getLastPathSegment();
            }
        } else if (path.startsWith("/shareprofile/")) {
            userId = data.getLastPathSegment();
        } else if (path.matches("^/[a-f0-9]{24}$")) {
            userId = path.substring(1);
            Log.d(TAG, "Using legacy format, extracted userId: " + userId);
        }

        if (TextUtils.isEmpty(userId) || "shareprofile".equals(userId)) {
            return;
        }

        hasProfile = true;
        profileUserId = userId;
        Log.d(TAG, "Opening profile for user: " + userId);

        if (SharedPref.getBoolean("isLogged", false)) {
            openProfileFromDeepLink(userId);
            isDeepLinkHandled = true;
        }
    }

    private void openProfileFromDeepLink(String userId) {
        String loggedUserId = GetSet.getUserId();
        if (TextUtils.isEmpty(loggedUserId)) {
            loggedUserId = SharedPref.getString(SharedPref.USER_ID, null);
            if (!TextUtils.isEmpty(loggedUserId)) {
                GetSet.setUserId(loggedUserId);
            }
        }

        if (!TextUtils.isEmpty(loggedUserId) && userId.equals(loggedUserId)) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
            intent.putExtra(Constants.TAG_USER_ID, userId);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        } else {
            Intent mainIntent = new Intent(this, MainActivity.class);
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(mainIntent);

            Intent profileIntent = new Intent(this, OthersProfileActivity.class);
            profileIntent.putExtra(Constants.TAG_USER_ID, userId);
            profileIntent.putExtra(Constants.TAG_FROM, "deeplink");
            startActivity(profileIntent);
        }
        finish();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleDeepLink();
    }

    public static void printHashKey(Context pContext) {
        try {
            PackageInfo info = pContext.getPackageManager().getPackageInfo(pContext.getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String hashKey = new String(Base64.encode(md.digest(), 0));
                Log.i("TAG", "printHashKey() Hash Key: " + hashKey);
            }
        } catch (NoSuchAlgorithmException e) {
            // Log.e(TAG, "printHashKey()", e);
        } catch (Exception e) {
            //Log.e(TAG, "printHashKey()", e);
        }
    }


    private void checkForUpdate() {
        if (Constants.INAPP_UPDATE) {
            int appUpdateType = isMandatoryUpdate ? AppUpdateType.IMMEDIATE : AppUpdateType.FLEXIBLE;
            int requestCode = isMandatoryUpdate ? Constants.REQUEST_APP_UPDATE_IMMEDIATE : Constants.REQUEST_APP_UPDATE_FLEXIBLE;
            // Creates instance of the manager.
            appUpdateManager = AppUpdateManagerFactory.create(getApplicationContext());
            listener = state -> {
                Timber.d("checkForUpdate: %s", state.installStatus());
                // (Optional) Provide a download progress bar.
                if (state.installStatus() == InstallStatus.DOWNLOADING) {
                    long bytesDownloaded = state.bytesDownloaded();
                    long totalBytesToDownload = state.totalBytesToDownload();
                    // Implement progress bar.

                } else if (state.installStatus() == InstallStatus.DOWNLOADED) {
                    // After the update is downloaded, show a notification
                    // and request user confirmation to restart the app.
                    // When status updates are no longer needed, unregister the listener.
                    appUpdateManager.completeUpdate();
                    appUpdateManager.unregisterListener(listener);
                    popupSnackbarForCompleteUpdate();
                }
            };

            // Returns an intent object that you use to check for an update.
            Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();
            // Checks that the platform will allow the specified type of update.
            appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                    if (appUpdateType == AppUpdateType.IMMEDIATE && appUpdateInfo.isUpdateTypeAllowed(appUpdateType)) {
                        // Request the update.
                        startAppUpdateImmediate(appUpdateInfo);
                    } else if (appUpdateType == AppUpdateType.FLEXIBLE && appUpdateInfo.isUpdateTypeAllowed(appUpdateType)) {
                        // Request the update.
                        appUpdateManager.registerListener(listener);
                        startAppUpdateFlexible(appUpdateInfo);
                    }
                } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_NOT_AVAILABLE) {
                    checkUser();
                } else {
                    checkUser();
                }
            }).addOnFailureListener(e -> {
                        checkUser();
                    }
            );
        } else {
            checkUser();
        }
    }

    private void startAppUpdateImmediate(AppUpdateInfo appUpdateInfo) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    this,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE)
                            .setAllowAssetPackDeletion(false)
                            .build(),
                    Constants.REQUEST_APP_UPDATE_IMMEDIATE);
        } catch (IntentSender.SendIntentException e) {
            e.printStackTrace();
        }
    }

    private void startAppUpdateFlexible(AppUpdateInfo appUpdateInfo) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    this,
                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE)
                            .setAllowAssetPackDeletion(false)
                            .build(),
                    // Include a request code to later monitor this update request.
                    Constants.REQUEST_APP_UPDATE_FLEXIBLE);
        } catch (IntentSender.SendIntentException e) {
            e.printStackTrace();
            unregisterInstallStateUpdListener();
        }
    }

    /**
     * Checks that the update is not stalled during 'onResume()'.
     * However, you should execute this check at all app entry points.
     */
    private void checkNewAppVersionState() {
        if (appUpdateManager != null) {
            appUpdateManager
                    .getAppUpdateInfo()
                    .addOnSuccessListener(
                            appUpdateInfo -> {
                                //FLEXIBLE:
                                // If the update is downloaded but not installed,
                                // notify the user to complete the update.
                                if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                                    popupSnackbarForCompleteUpdate();
                                }
                                Timber.d("checkNewAppVersionState: %s", appUpdateInfo.updateAvailability());
                                //IMMEDIATE:
                                if (appUpdateInfo.updateAvailability()
                                        == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                                    // If an in-app update is already running, resume the update.
                                    startAppUpdateImmediate(appUpdateInfo);
                                } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                                    // If an in-app update is already running, resume the update.
                                    int versionCode = BuildConfig.VERSION_CODE;
                                    Timber.d("checkNewAppVersionState: %s", versionCode);
                                } else {

                                }
                            }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Timber.e("checkNewAppVersionState: %s", e.getMessage());
                            checkUser();
                        }
                    });
        }

    }

    private void checkUser() {
        App.isAppOpened = true;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        checkUserIsLoggedIn();
                    }
                }, 100);
            }
        });
    }

    private void checkUserIsLoggedIn() {
        if (SharedPref.getBoolean("isLogged", false)) {

            if (!AppUtils.callerList.contains(GetSet.getUserId())) {
                AppUtils.callerList.add(GetSet.getUserId());
            }
            dbHelper.updateChatsOnline();
            dbHelper.updateChatsTyping();
            GetSet.setLogged(true);
            GetSet.setUserId(SharedPref.getString(SharedPref.USER_ID, null));
            GetSet.setLoginId(SharedPref.getString(SharedPref.LOGIN_ID, null));
            GetSet.setAuthToken(SharedPref.getString(SharedPref.AUTH_TOKEN, null));
            GetSet.setName(SharedPref.getString(SharedPref.NAME, null));
            GetSet.setUserImage(SharedPref.getString(SharedPref.USER_IMAGE, null));
            GetSet.setAge(SharedPref.getString(SharedPref.AGE, null));
            GetSet.setDob(SharedPref.getString(SharedPref.DOB, null));
            GetSet.setGender(SharedPref.getString(SharedPref.GENDER, null));
            /*GetSet.setLocation(SharedPref.getString(SharedPref.LOCATION, null));*/
            GetSet.setGems(SharedPref.getFloat(SharedPref.GEMS, 0));
            GetSet.setGifts(SharedPref.getLong(SharedPref.GIFTS, 0));
            Log.d(TAG, "checkUserIsLoggedIn_getGifts: "+GetSet.getGifts());
            GetSet.setVideos(SharedPref.getLong(SharedPref.VIDEOS, 0));
            GetSet.setVideosHistory(SharedPref.getLong(SharedPref.VIDEOS_HISTORY, 0));
            GetSet.setFollowersCount(SharedPref.getString(SharedPref.FOLLOWERS_COUNT, null));
            GetSet.setFollowingCount(SharedPref.getString(SharedPref.FOLLOWINGS_COUNT, null));
            GetSet.setInterestsCount(SharedPref.getInt(SharedPref.INTEREST_COUNT, 0));
            GetSet.setFriendsCount(SharedPref.getInt(SharedPref.FRIENDS_COUNT, 0));
            GetSet.setUnlocksLeft(SharedPref.getInt(SharedPref.UNLOCKS_LEFT, 0));
            View decorView = getWindow().getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
           /* Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
            AppWebSocket.mInstance = null;
            AppWebSocket.getInstance(SplashActivity.this);*/
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
                            | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    Log.d(TAG, "LiveStream1111111: "+hasStream+"   "+hasVideo);

                    if(hasStream){
                        Log.d(TAG, "LiveStream1111111 streamName: " + streamName);
                        intent.putExtra(Constants.TAG_IS_FROM_LINK, Constants.TAG_TRUE);
                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_LIVE);
                    } else if (hasProfile && !TextUtils.isEmpty(profileUserId)) {
                        String loggedUserId = GetSet.getUserId();
                        if (TextUtils.isEmpty(loggedUserId)) {
                            loggedUserId = SharedPref.getString(SharedPref.USER_ID, null);
                        }
                        if (!TextUtils.isEmpty(loggedUserId) && profileUserId.equals(loggedUserId)) {
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
                            intent.putExtra(Constants.TAG_USER_ID, profileUserId);
                        } else {
                            startActivity(intent);
                            Intent profileIntent = new Intent(getApplicationContext(), OthersProfileActivity.class);
                            profileIntent.putExtra(Constants.TAG_USER_ID, profileUserId);
                            profileIntent.putExtra(Constants.TAG_FROM, "deeplink");
                            startActivity(profileIntent);
                            finish();
                            AppWebSocket.mInstance = null;
                            AppWebSocket.getInstance(SplashActivity.this);
                            return;
                        }
                    } else if (hasVideo) {
                        // this code is start mainactivity first and start singlevideoactivity
                       /* intent.putExtra(Constants.TAG_IS_FROM_LINK, Constants.TAG_TRUE);
                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamId);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_VIDEO);*/

                        // following code start singlevideoActivity
                        intent = new Intent(getApplicationContext(), SingleVideoActivity.class);
                        intent.putExtra(Constants.TAG_VIDEO_ID, streamId);
//                intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, "");
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                    }

                    startActivity(intent);
                    finish();
                    AppWebSocket.mInstance = null;
                    AppWebSocket.getInstance(SplashActivity.this);
                }
            },1500);

        } else {
            Timber.d("splashTest: LoginActivity enter");
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            if(hasStream){
                intent.putExtra(Constants.TAG_IS_FROM_LINK, Constants.TAG_TRUE);
                intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_LIVE);
            } else if (hasVideo) {
                intent.putExtra(Constants.TAG_IS_FROM_LINK, Constants.TAG_TRUE);
                intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamId);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_VIDEO);
            } else if (hasProfile) {
                intent.putExtra(Constants.TAG_IS_FROM_LINK, Constants.TAG_TRUE);
                intent.putExtra(Constants.TAG_USER_ID, profileUserId);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            finish();
        }

        /*SplashActivity.this.finish();*/
    }

    public void checkFingerPrintEnabled() {
        if (SharedPref.getBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false) && appUtils.checkIsDeviceEnabled(this)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                secretKey = getSecretKey();
                defaultCipher = getCipher();
                generateSecretKey();
                if (defaultCipher != null && secretKey != null) {
                    try {
                        defaultCipher.init(Cipher.ENCRYPT_MODE, secretKey);
                    } catch (InvalidKeyException e) {
                        e.printStackTrace();
                    }
                }
            }

            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (BiometricManager.from(this).canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS) {
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                    generateSecretKey();
//                    createKey(Constants.DEFAULT_KEY_NAME, true);
//                    createKey(Constants.KEY_NAME_NOT_INVALIDATED, false);
//                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    openBioMetricDialog();
//                    openFingerPrintDialog();f
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    openFingerPrintDialog();
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                FingerprintManager fingerprintManager = getSystemService(FingerprintManager.class);
                if (fingerprintManager != null && fingerprintManager.hasEnrolledFingerprints()) {
                    createKey(Constants.DEFAULT_KEY_NAME, true);
                    createKey(Constants.KEY_NAME_NOT_INVALIDATED, false);
                    openFingerPrintDialog();
                } else if (km != null && km.isKeyguardSecure()) {
                    Intent i = km.createConfirmDeviceCredentialIntent(getString(R.string.authentication_required), getString(R.string.password));
                    startActivityForResult(i, Constants.DEVICE_LOCK_REQUEST_CODE);
                } else {
                    checkUser();
                }
            }
        } else {
            SharedPref.putBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false);
            checkForUpdate();
        }
    }

    private void checkIsFromLink1(){
        Intent intent = getIntent();
        Uri data = intent.getData();
        if (data != null) {
            String url = data.toString();
            Log.d(TAG, "Opened with URL: " + url);

            // Example: handle product page
            if (url.contains("/video/")) {
                String videoId = data.getLastPathSegment();
                Log.d("AppLink", "Product ID: " + videoId);
                streamId = videoId;
                hasVideo = true;
            } else if (url.contains("/shareprofile/")
                    || "alhawanajd".equalsIgnoreCase(data.getScheme())) {
                String userId = null;
                if ("alhawanajd".equalsIgnoreCase(data.getScheme())
                        && "shareprofile".equalsIgnoreCase(data.getHost())) {
                    userId = data.getLastPathSegment();
                } else if (url.contains("/shareprofile/")) {
                    userId = data.getLastPathSegment();
                }
                if (!TextUtils.isEmpty(userId) && !"shareprofile".equals(userId)) {
                    profileUserId = userId;
                    hasProfile = true;
                }
            } else if(url.contains("/sharelivestream/")){
                /*String streamName = data.getQueryParameter("stream");
                Log.d("AppLink", "Stream Name: " + streamName);
*/
               String streamIdName = data.getLastPathSegment();
               streamName = streamIdName;
               hasStream = true;

                // Fallback: check if EXTRA_TEXT has the full https link
               /* String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (sharedText != null && sharedText.contains("https://dev.alhawanajd.com/sharelivestream/")) {
                    Uri realUri = Uri.parse(sharedText.substring(sharedText.indexOf("https://dev.alhawanajd.com/sharelivestream/")));
                    streamName = realUri.getLastPathSegment();
                    Log.d(TAG, "Opened with URL1: " + streamName);
                }*/

                String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (sharedText != null && sharedText.contains("https://console.alhawanajd.com/sharelivestream/")) {
                    Uri realUri = Uri.parse(sharedText.substring(sharedText.indexOf("https://console.alhawanajd.com/sharelivestream/")));
                    streamName = realUri.getLastPathSegment();
                    Log.d(TAG, "Opened with URL1: " + streamName);
                }
            }
        }

        Log.d(TAG, "onSuccess: hasStream "+hasStream);
        Log.d(TAG, "onSuccess: hasVideo "+hasVideo);

    }

    private void checkIsFromLink() {
        Log.d(TAG, "checkIsFromLink11111111111111111: ");
        if (FirebaseApp.getApps(this).isEmpty()) {
            Log.e(TAG, "FirebaseApp not initialized, skipping dynamic link");
            return;
        }
        FirebaseDynamicLinks.getInstance()
                .getDynamicLink(getIntent())
                .addOnSuccessListener(new OnSuccessListener<PendingDynamicLinkData>() {
                    @Override
                    public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                        Uri deepLink = null;
                        if (pendingDynamicLinkData != null) {
                            deepLink = pendingDynamicLinkData.getLink();
                        }
                        Log.i(TAG, "onSuccess: " + deepLink);
                        if (deepLink != null) {
                            if (deepLink.getQueryParameter("referal_code") != null) {
                                String referalCode = deepLink.getQueryParameter("referal_code");
                                SharedPref.putString(SharedPref.REFERAL_CODE, referalCode);
                            } else if (deepLink.getQueryParameter("stream_name") != null) {
                                streamName = deepLink.getQueryParameter("stream_name");
                                hasStream = true;
                            }
                            else if (deepLink.getQueryParameter("stream_id") != null) {
                                streamId = deepLink.getQueryParameter("stream_id");
                                hasVideo = true;
                            }
                        } else {
                            SharedPref.putString(SharedPref.REFERAL_CODE, "");
                        }
                        Log.d(TAG, "onSuccess: hasStream "+hasStream);
                        Log.d(TAG, "onSuccess: hasVideo "+hasVideo);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Logging.e(TAG, "onSuccess11: " + e.getMessage());
                    }
                });
    }

    private void openBioMetricDialog() {
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Log.e(TAG, "onAuthenticationError: " + errorCode);
                Log.e(TAG, "onAuthenticationError: " + errString);
                if (errorCode == 7) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            App.makeToast(getString(R.string.too_many_attempts));
                            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
                            if (km != null && km.isKeyguardSecure()) {
                                Intent i = km.createConfirmDeviceCredentialIntent(getString(R.string.authentication_required), getString(R.string.password));
                                startActivityForResult(i, Constants.DEVICE_LOCK_REQUEST_CODE);
                            }
                        }
                    });
                } else {
                    finishAndRemoveTask();
                }
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Log.e(TAG, "onAuthenticationSucceeded: " + new Gson().toJson(result));
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        checkUserIsLoggedIn();
                    }
                });
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Log.e(TAG, "onAuthenticationFailed: ");
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.security))
                .setSubtitle("")
                .setDescription(getString(R.string.touch_fingerprint_description))
                // Cannot call setNegativeButtonText() and
                // setDeviceCredentialAllowed() at the same time.
                .setNegativeButtonText(getString(R.string.cancel_txt))
//                .setDeviceCredentialAllowed(true)
                .setConfirmationRequired(false)
                .build();

        if (defaultCipher != null) {
            biometricPrompt.authenticate(promptInfo);
        }
    }

    private void generateSecretKey() {
        // The enrolling flow for fingerprint. This is where you ask the user to set up fingerprint
        // for your flow. Use of keys is necessary if you need to know if the set of
        // enrolled fingerprints has changed.
        try {
            mKeyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            KeyGenParameterSpec keyGenParameterSpec = null;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                keyGenParameterSpec = new KeyGenParameterSpec.Builder(
                        KEY_NAME,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                        .setUserAuthenticationRequired(false)
                        .setUserAuthenticationValidityDurationSeconds(120)
                        .build();
                mKeyGenerator.init(keyGenParameterSpec);
                mKeyGenerator.generateKey();
            }
        } catch (NoSuchAlgorithmException | NoSuchProviderException | InvalidAlgorithmParameterException e) {
            e.printStackTrace();
        }
    }

    private SecretKey getSecretKey() {
        try {
            mKeyStore = KeyStore.getInstance("AndroidKeyStore");
            // Before the keystore can be accessed, it must be loaded.
            mKeyStore.load(null);
            return ((SecretKey) mKeyStore.getKey(KEY_NAME, KEY_PASSWORD));
        } catch (KeyStoreException | CertificateException | UnrecoverableKeyException |
                 NoSuchAlgorithmException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Cipher getCipher() {
        try {
            return Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                    + KeyProperties.BLOCK_MODE_CBC + "/"
                    + KeyProperties.ENCRYPTION_PADDING_PKCS7);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            e.printStackTrace();
        }
        return null;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void openFingerPrintDialog() {
        FingerprintManager fingerprintManager = getSystemService(FingerprintManager.class);
        if (fingerprintManager != null && !fingerprintManager.hasEnrolledFingerprints()) {
            checkUser();
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                initCipher(defaultCipher, Constants.DEFAULT_KEY_NAME);
            }
            DialogFingerPrint dialogFingerPrint = new DialogFingerPrint();
            dialogFingerPrint.setContext(this);
            dialogFingerPrint.setCallBack(new FingerPrintCallBack() {
                @Override
                public void onPurchased(boolean withFingerprint, @Nullable FingerprintManager.CryptoObject cryptoObject) {
                    if (withFingerprint) {
                        // If the user has authenticated with fingerprint, verify that using cryptography and
                        // then show the confirmation message.
                        assert cryptoObject != null;
                        tryEncrypt(cryptoObject.getCipher());
                    } else {
                        // Authentication happened with backup password. Just show the confirmation message.

                    }
                }

                @Override
                public void onError(String errorMsg) {
                    App.makeToast(errorMsg);
                    Timber.i("openFingerPrintDialog=> %s", errorMsg);

                }
            });
            dialogFingerPrint.setCryptoObject(new FingerprintManager.CryptoObject(defaultCipher));
            dialogFingerPrint.show(getSupportFragmentManager(), TAG);
        }
    }

    /**
     * Initialize the {@link Cipher} instance with the created key in the
     * {@link #createKey(String, boolean)} method.
     *
     * @param keyName the key name to init the cipher
     * @return {@code true} if initialization is successful, {@code false} if the lock screen has
     * been disabled or reset after the key was generated, or if a fingerprint got enrolled after
     * the key was generated.
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean initCipher(Cipher cipher, String keyName) {
        try {
            mKeyStore.load(null);
            SecretKey key = (SecretKey) mKeyStore.getKey(keyName, null);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return true;
        } catch (KeyPermanentlyInvalidatedException e) {
            return false;
        } catch (KeyStoreException | CertificateException | UnrecoverableKeyException | IOException
                 | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to init Cipher", e);
        }
    }

    /**
     * Creates a symmetric key in the Android Key Store which can only be used after the user has
     * authenticated with fingerprint.
     *
     * @param keyName                          the name of the key to be created
     * @param invalidatedByBiometricEnrollment if {@code false} is passed, the created key will not
     *                                         be invalidated even if a new fingerprint is enrolled.
     *                                         The default value is {@code true}, so passing
     *                                         {@code true} doesn't change the behavior
     *                                         (the key will be invalidated if a new fingerprint is
     *                                         enrolled.). Note that this parameter is only valid if
     *                                         the app works on Android N developer preview.
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void createKey(String keyName, boolean invalidatedByBiometricEnrollment) {
        // The enrolling flow for fingerprint. This is where you ask the user to set up fingerprint
        // for your flow. Use of keys is necessary if you need to know if the set of
        // enrolled fingerprints has changed.
        try {
            mKeyStore.load(null);
            // Set the alias of the entry in Android KeyStore where the key will appear
            // and the constrains (purposes) in the constructor of the Builder

            KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(keyName,
                    KeyProperties.PURPOSE_ENCRYPT |
                            KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                    // Require the user to authenticate with a fingerprint to authorize every use
                    // of the key
                    .setUserAuthenticationRequired(true)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7);

            // This is a workaround to avoid crashes on devices whose API level is < 24
            // because KeyGenParameterSpec.Builder#setInvalidatedByBiometricEnrollment is only
            // visible on API level +24.
            // Ideally there should be a compat library for KeyGenParameterSpec.Builder but
            // which isn't available yet.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                builder.setInvalidatedByBiometricEnrollment(invalidatedByBiometricEnrollment);
            }
            mKeyGenerator.init(builder.build());
            mKeyGenerator.generateKey();
        } catch (NoSuchAlgorithmException | InvalidAlgorithmParameterException
                 | CertificateException | IOException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Tries to encrypt some data with the generated key in {@link #createKey} which is
     * only works if the user has just authenticated via fingerprint.
     */
    private void tryEncrypt(Cipher cipher) {
        try {
            byte[] encrypted = cipher.doFinal(Constants.SECRET_MESSAGE.getBytes());
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    checkUserIsLoggedIn();
                }
            });
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            App.makeToast("Failed to encrypt the data with the generated key. " + "Retry the purchase");
            Log.e(TAG, "Failed to encrypt the data with the generated key." + e.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

       /* getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(uiOptions);*/

        checkNewAppVersionState();

        // After Play Store return: re-check forceupdate; if no longer required, close sheet and continue
        if (awaitingForceUpdateReturn) {
            awaitingForceUpdateReturn = false;
            checkServerForceUpdate();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterInstallStateUpdListener();
    }

    private void popupSnackbarForCompleteUpdate() {
        Snackbar snackbar =
                Snackbar.make(
                        findViewById(R.id.splashLay),
                        getString(R.string.update_message),  // ✅ "يجب عليك تحديث التطبيق."
                        Snackbar.LENGTH_INDEFINITE);

        snackbar.setAction(getString(R.string.update_now),
                view -> appUpdateManager.completeUpdate()); // ✅ "حدث الآن"
        snackbar.setActionTextColor(getResources().getColor(R.color.colorPrimary));
        snackbar.show();
        unregisterInstallStateUpdListener();
    }

    /* Displays the snackbar notification and call to action. */
  /*  private void popupSnackbarForCompleteUpdate() {
        Snackbar snackbar =
                Snackbar.make(
                        findViewById(R.id.splashLay),
                        "An update has just been downloaded.",
                        Snackbar.LENGTH_INDEFINITE);
        snackbar.setAction("RESTART", view -> appUpdateManager.completeUpdate());
        snackbar.setActionTextColor(
                getResources().getColor(R.color.colorPrimary));
        snackbar.show();
        unregisterInstallStateUpdListener();
    }*/

    private void addDeviceID() {
        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());
        /*request.setOneSignalId(oneSignalId);*/

//        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
//        call3.enqueue(new Callback<Map<String, String>>() {
//            @Override
//            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
//
//            }
//
//            @Override
//            public void onFailure(Call<Map<String, String>> call, Throwable t) {
//                call.cancel();
//            }
//        });
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public void printHashKey() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                Logging.d(TAG, "printHashKey: " + Base64.encodeToString(md.digest(), Base64.DEFAULT));
            }
        } catch (Exception e) {
            Logging.e(TAG, "printHashKey" + e.getMessage());
        }
    }

    /*@Override
    public void onOSSubscriptionChanged(OSSubscriptionStateChanges osSubscriptionStateChanges) {
        if (!osSubscriptionStateChanges.getFrom().isSubscribed() &&
                osSubscriptionStateChanges.getTo().isSubscribed()) {
            // get player ID
            if (osSubscriptionStateChanges.getTo().getUserId() != null) {
                oneSignalId = osSubscriptionStateChanges.getTo().getUserId();
            }
        }
    }*/

    @SuppressLint("StaticFieldLeak")
    private class GetAppDefaultTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            CommonApi.getAppDefaultData(SplashActivity.this);
            if (SharedPref.getBoolean("isLogged", false)) {
                addDeviceID();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // Force-update gate: blocks only when API says force_update=true.
            // On failure / no update, continue existing splash flow unchanged.
            checkServerForceUpdate();
        }
    }

    private static final String PLAY_STORE_URL =
            "https://play.google.com/store/apps/details?id=com.app.alhawanajd";

    /**
     * Calls GET /forceupdate. If force_update is true, shows a non-dismissible
     * bottomsheet and opens Play Store on button click. Otherwise continues
     * the existing splash flow via {@link #checkFingerPrintEnabled()}.
     */
    private void checkServerForceUpdate() {
        if (isFinishing() || forceUpdateCheckInProgress) {
            return;
        }
        forceUpdateCheckInProgress = true;
        try {
            ApiInterface api = ApiClient.getClient().create(ApiInterface.class);
            Call<ForceUpdateResponse> call = api.checkForceUpdate(
                    new ForceUpdateRequest("android", BuildConfig.VERSION_NAME)
            );
            call.enqueue(new Callback<ForceUpdateResponse>() {
                @Override
                public void onResponse(@NonNull Call<ForceUpdateResponse> call,
                                       @NonNull Response<ForceUpdateResponse> response) {
                    forceUpdateCheckInProgress = false;
                    if (isFinishing()) return;
                    ForceUpdateResponse body = response.body();
                    if (response.isSuccessful()
                            && body != null
                            && Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())
                            && body.isForceUpdate()) {
                        showForceUpdateBottomSheet(body.getMessage());
                    } else {
                        dismissForceUpdateSheetIfNeeded();
                        checkFingerPrintEnabled();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ForceUpdateResponse> call, @NonNull Throwable t) {
                    forceUpdateCheckInProgress = false;
                    Timber.e(t, "checkServerForceUpdate failed");
                    if (!isFinishing()) {
                        // Keep existing sheet if still shown; otherwise continue splash
                        if (forceUpdateDialog == null || !forceUpdateDialog.isShowing()) {
                            checkFingerPrintEnabled();
                        }
                    }
                }
            });
        } catch (Exception e) {
            forceUpdateCheckInProgress = false;
            Timber.e(e, "checkServerForceUpdate error");
            if (forceUpdateDialog == null || !forceUpdateDialog.isShowing()) {
                checkFingerPrintEnabled();
            }
        }
    }

    private void showForceUpdateBottomSheet(@Nullable String apiMessage) {
        if (isFinishing()) return;

        // Already showing — just refresh message
        if (forceUpdateDialog != null && forceUpdateDialog.isShowing()) {
            TextView messageView = forceUpdateDialog.findViewById(R.id.tvForceUpdateMessage);
            if (messageView != null) {
                messageView.setText(!TextUtils.isEmpty(apiMessage)
                        ? apiMessage
                        : getString(R.string.force_update_continue_message));
            }
            return;
        }

        forceUpdateDialog = new BottomSheetDialog(this, R.style.ForceUpdateBottomDialog);
        View sheet = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_force_update, null);
        forceUpdateDialog.setContentView(sheet);
        forceUpdateDialog.setCancelable(false);
        forceUpdateDialog.setCanceledOnTouchOutside(false);

        TextView messageView = sheet.findViewById(R.id.tvForceUpdateMessage);
        TextView updateBtn = sheet.findViewById(R.id.btnForceUpdate);

        if (!TextUtils.isEmpty(apiMessage)) {
            messageView.setText(apiMessage);
        } else {
            messageView.setText(getString(R.string.force_update_continue_message));
        }

        updateBtn.setOnClickListener(v -> openPlayStoreForUpdate());

        // Prevent back dismiss for force update
        forceUpdateDialog.setOnKeyListener((d, keyCode, event) ->
                keyCode == android.view.KeyEvent.KEYCODE_BACK);

        forceUpdateDialog.setOnShowListener(d -> {
            if (forceUpdateDialog.getWindow() != null) {
                forceUpdateDialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                // Full-screen sheet so the card layout can center vertically
                forceUpdateDialog.getWindow().setLayout(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
            }
            View bottomSheet = forceUpdateDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                bottomSheet.setPadding(0, 0, 0, 0);
                ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
                lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                bottomSheet.setLayoutParams(lp);
                try {
                    com.google.android.material.bottomsheet.BottomSheetBehavior<?> behavior =
                            com.google.android.material.bottomsheet.BottomSheetBehavior.from(bottomSheet);
                    behavior.setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
                    behavior.setSkipCollapsed(true);
                    behavior.setDraggable(false);
                } catch (Exception ignored) {
                }
                if (bottomSheet.getParent() instanceof View) {
                    ((View) bottomSheet.getParent()).setBackgroundColor(android.graphics.Color.TRANSPARENT);
                }
            }
        });

        try {
            forceUpdateDialog.show();
        } catch (Exception e) {
            Timber.e(e, "showForceUpdateBottomSheet");
            openPlayStoreForUpdate();
        }
    }

    private void dismissForceUpdateSheetIfNeeded() {
        if (forceUpdateDialog != null) {
            try {
                if (forceUpdateDialog.isShowing()) {
                    forceUpdateDialog.dismiss();
                }
            } catch (Exception ignored) {
            }
            forceUpdateDialog = null;
        }
    }

    private void openPlayStoreForUpdate() {
        awaitingForceUpdateReturn = true;
        try {
            Intent market = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + getPackageName()));
            startActivity(market);
        } catch (Exception e) {
            try {
                Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_STORE_URL));
                startActivity(web);
            } catch (Exception ignored) {
                awaitingForceUpdateReturn = false;
                Timber.e(ignored, "openPlayStoreForUpdate");
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.DEVICE_LOCK_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                checkForUpdate();
            } else {
                App.makeToast(getString(R.string.unable_to_verify));
                finish();
            }
        } else if (requestCode == Constants.REQUEST_APP_UPDATE_IMMEDIATE || requestCode == Constants.REQUEST_APP_UPDATE_FLEXIBLE) {
            Timber.e("onActivityResult: %s, %s", requestCode, resultCode);
            if (resultCode == ActivityResult.RESULT_IN_APP_UPDATE_FAILED) {
            } else if (resultCode != RESULT_OK) {
                // If the update is cancelled or fails,
                // you can request to start the update again.
                unregisterInstallStateUpdListener();
                if (requestCode == Constants.REQUEST_APP_UPDATE_FLEXIBLE && resultCode == RESULT_CANCELED) {
                    checkUserIsLoggedIn();
                }
            }
        }
    }

    /**
     * Needed only for FLEXIBLE update
     */
    private void unregisterInstallStateUpdListener() {
        if (appUpdateManager != null && listener != null)
            appUpdateManager.unregisterListener(listener);
    }
}
