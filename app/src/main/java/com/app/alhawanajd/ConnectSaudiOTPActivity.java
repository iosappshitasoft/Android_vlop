package com.app.alhawanajd;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.WindowCompat;

import com.app.Zego.internal.sdk.ZEGOSDKManager;
import com.app.Zego.internal.sdk.basic.ZEGOSDKCallBack;
import com.app.addon.livestream.external.helper.NetworkReceiver;
import com.app.addon.livestream.external.utils.Constants;
import com.app.helper.AppWebSocket;
import com.app.model.AddDeviceRequest;
import com.app.model.AdminMessageResponse;
import com.app.model.GetSet;
import com.app.model.SignInRequest;
import com.app.model.SignInResponse;
import com.app.utils.AdminData;
import com.app.utils.AppUtils;
import com.app.utils.DevicePref;
import com.app.utils.InfoUtils;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.chaos.view.PinView;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Saudi phone OTP login — Welcome + Code Verification on one screen (hide/show lays).
 * Flag / country picker lay is hidden; default country code is SA (+966).
 */
public class ConnectSaudiOTPActivity extends BaseActivity {

    private static final String DEFAULT_CC = "966";
    private static final long MAX_TIME_MS = 60000L;

    private ApiInterface apiInterface;
    private LinearLayout phoneLay;
    private LinearLayout otpLay;
    private LinearLayout flagLay;
    private EditText phone;
    private PinView pinview;
    private TextView mobilenum;
    private TextView txttimer;
    private TextView resend;
    private TextView btnContinue;
    private FrameLayout btnVerify;
    private ImageButton btnBack;
    private ProgressBar progressBar;

    private String verifyId;
    private String verificationSid;
    private String isEdit;
    private CountDownTimer countDownTimer;
    private boolean showingOtp;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connect_saudi_otp);
        applyPrimaryStatusBar();

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        isEdit = getIntent().getStringExtra("Edit");

        phoneLay = findViewById(R.id.phoneLay);
        otpLay = findViewById(R.id.otpLay);
        flagLay = findViewById(R.id.flagLay);
        phone = findViewById(R.id.phone);
        pinview = findViewById(R.id.pinview);
        mobilenum = findViewById(R.id.mobilenum);
        txttimer = findViewById(R.id.txttimer);
        resend = findViewById(R.id.resend);
        btnContinue = findViewById(R.id.btnContinue);
        btnVerify = findViewById(R.id.btnVerify);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        // Design: no flag field — keep hidden.
        if (flagLay != null) {
            flagLay.setVisibility(View.GONE);
        }

        showPhoneStep();

        btnBack.setOnClickListener(v -> onBackPressed());
        btnContinue.setOnClickListener(v -> requestOtp());
        btnVerify.setOnClickListener(v -> {
            if (pinview.getText() != null && pinview.getText().length() == 6) {
                showLoading();
                verifyOtp(phone.getText().toString().trim(), DEFAULT_CC);
            } else {
                Toast.makeText(this, R.string.saudi_otp_enter_code, Toast.LENGTH_SHORT).show();
            }
        });
        resend.setOnClickListener(v -> {
            if (isValidPhone()) {
                requestOtp();
            } else {
                Toast.makeText(this, R.string.saudi_otp_invalid_phone, Toast.LENGTH_SHORT).show();
            }
        });
        pinview.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() == 6) {
                    showLoading();
                    verifyOtp(phone.getText().toString().trim(), DEFAULT_CC);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
    }

    @Override
    public void onBackPressed() {
        if (showingOtp) {
            showPhoneStep();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }

    private void applyPrimaryStatusBar() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary));
        WindowCompat.getInsetsController(window, window.getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    private void showPhoneStep() {
        showingOtp = false;
        phoneLay.setVisibility(View.VISIBLE);
        otpLay.setVisibility(View.GONE);
        if (pinview.getText() != null) {
            pinview.setText("");
        }
    }

    private void showOtpStep() {
        showingOtp = true;
        phoneLay.setVisibility(View.GONE);
        otpLay.setVisibility(View.VISIBLE);
        mobilenum.setText("+" + DEFAULT_CC + phone.getText().toString().trim());
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(phone.getWindowToken(), 0);
        }
        pinview.requestFocus();
        startTimer(MAX_TIME_MS, 1000L);
    }

    private boolean isValidPhone() {
        String value = phone.getText() != null ? phone.getText().toString().trim() : "";
        return value.length() > 6 && value.length() < 12;
    }

    private void requestOtp() {
        if (!isValidPhone()) {
            Toast.makeText(this, R.string.saudi_otp_invalid_phone, Toast.LENGTH_SHORT).show();
            return;
        }
        showLoading();
        getOtp(phone.getText().toString().trim(), DEFAULT_CC);
    }

    private void startTimer(final long finish, long tick) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        txttimer.setVisibility(View.VISIBLE);
        resend.setVisibility(View.GONE);
        countDownTimer = new CountDownTimer(finish, tick) {
            @Override
            public void onTick(long millisUntilFinished) {
                long remainedSecs = millisUntilFinished / 1000;
                txttimer.setText("Resend code in " + (remainedSecs / 60) + ":" + (remainedSecs % 60));
            }

            @Override
            public void onFinish() {
                txttimer.setVisibility(View.GONE);
                resend.setVisibility(View.VISIBLE);
                cancel();
            }
        }.start();
    }

    private void getOtp(String phoneNumber, String cc) {
        SignInRequest request = new SignInRequest();
        request.setPhone(phoneNumber);
        request.setCc(cc);
        Call<SignInResponse> call = apiInterface.callSignOtp(request);
        call.enqueue(new Callback<SignInResponse>() {
            @Override
            public void onResponse(Call<SignInResponse> call, Response<SignInResponse> response) {
                hideLoading();
                if (response.isSuccessful() && response.body() != null) {
                    SignInResponse signin = response.body();
                    if (Constants.TAG_TRUE.equals(signin.getStatus())) {
                        verifyId = signin.getVerify_id();
                        verificationSid = signin.getVerification_sid();
                        showOtpStep();
                    } else if (Constants.TAG_ACCOUNT_BLOCKED.equals(signin.getStatus())) {
                        App.makeToast(getString(R.string.contact_admin_desc));
                    } else if ("accountdeleted".equals(signin.getStatus())) {
                        openDeleteDialog();
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                } else {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(Call<SignInResponse> call, Throwable t) {
                hideLoading();
                call.cancel();
            }
        });
    }

    private void verifyOtp(String phoneNumber, String cc) {
        SignInRequest request = new SignInRequest();
        request.setPhone(phoneNumber);
        request.setCc(cc);
        request.setOtp(pinview.getText() != null ? pinview.getText().toString() : "");
        request.setVerify_id(verifyId);
        request.setVerification_sid(verificationSid);
        Call<SignInResponse> call = apiInterface.verifyOtp(request);
        call.enqueue(new Callback<SignInResponse>() {
            @Override
            public void onResponse(Call<SignInResponse> call, Response<SignInResponse> response) {
                hideLoading();
                if (response.isSuccessful() && response.body() != null) {
                    SignInResponse signin = response.body();
                    if (Constants.TAG_TRUE.equals(signin.getStatus())) {
                        String fullPhone = "+" + DEFAULT_CC + phone.getText().toString().trim();
                        if (isEdit != null && isEdit.equalsIgnoreCase("true")) {
                            Intent intent = new Intent();
                            intent.putExtra("phone", fullPhone);
                            setResult(101, intent);
                            finish();
                        } else {
                            signIn(fullPhone, Constants.TAG_PHONENUMBER, null, null, null);
                        }
                    } else if (Constants.TAG_ACCOUNT_BLOCKED.equals(signin.getStatus())) {
                        App.makeToast(getString(R.string.contact_admin_desc));
                    } else if ("accountdeleted".equals(signin.getStatus())) {
                        openDeleteDialog();
                    } else {
                        App.makeToast(signin.getMessage());
                        pinview.setText("");
                    }
                } else {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(Call<SignInResponse> call, Throwable t) {
                hideLoading();
                call.cancel();
            }
        });
    }

    private void signIn(String loginId, String type, String email, String name, String image) {
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection));
            return;
        }
        showLoading();
        final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(),
                Settings.Secure.ANDROID_ID);
        SignInRequest request = new SignInRequest();
        request.setLoginId(loginId);
        request.setType(type);
        request.setLocation(GetSet.getLocation() + "");
        request.setDevice_id(deviceId);
        Call<SignInResponse> call = apiInterface.callSignIn(request);
        call.enqueue(new Callback<SignInResponse>() {
            @Override
            public void onResponse(Call<SignInResponse> call, Response<SignInResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SignInResponse signin = response.body();
                    if (Constants.TAG_TRUE.equals(signin.getStatus())) {
                        GetSet.setLogged(true);
                        SharedPref.putBoolean(SharedPref.IS_LOGGED, true);
                        SharedPref.putString(SharedPref.LOGIN_ID, loginId);
                        SharedPref.putString(SharedPref.LOGIN_TYPE, type);
                        GetSet.setLoginId(loginId);
                        GetSet.setLoginType(type);
                        if (!signin.isAccountExists()) {
                            hideLoading();
                            goToMain();
                        } else {
                            GetSet.setUserId(signin.getUserId());
                            GetSet.setLoginId(signin.getLoginId());
                            GetSet.setName(signin.getName());
                            GetSet.setDob(signin.getDob());
                            GetSet.setAge(signin.getAge());
                            GetSet.setGender(signin.getGender());
                            GetSet.setAuthToken(signin.getAuthToken());
                            GetSet.setUserImage(signin.getUserImage());
                            GetSet.setFollowersCount("0");
                            GetSet.setFollowingCount("0");
                            GetSet.setInterestsCount(0);
                            GetSet.setFriendsCount(0);
                            GetSet.setUnlocksLeft(0);
                            GetSet.setGems(0F);
                            GetSet.setGifts(0L);
                            GetSet.setPremiumMember(Constants.TAG_TRUE);
                            GetSet.setPremiumExpiry("");
                            GetSet.setPrivacyAge(signin.getPrivacyAge());
                            GetSet.setPrivacyContactMe(signin.getPrivacyContactMe());
                            GetSet.setFollowNotification(signin.getFollowNotification());
                            GetSet.setChatNotification(signin.getChatNotification());
                            GetSet.setShowNotification(signin.getShowNotification());
                            GetSet.setInterestNotification(signin.getInterestNotification());
                            GetSet.setPremiumMember(signin.getPremiumMember());

                            AppUtils.callerList.clear();
                            AppUtils.callerList.add(GetSet.getUserId());

                            SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                            SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                            SharedPref.putString(SharedPref.NAME, GetSet.getName());
                            SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                            SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                            SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                            SharedPref.putString(SharedPref.AUTH_TOKEN, GetSet.getAuthToken());
                            SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                            SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                            SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                            SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                            SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                            SharedPref.putInt(SharedPref.UNLOCKS_LEFT, GetSet.getUnlocksLeft());
                            SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                            SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                            SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                            SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                            SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                            SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                            SharedPref.putString(SharedPref.TAG_ACCESS_TOKENS, signin.getAuthToken());

                            addDeviceId();
                        }
                    } else if (Constants.TAG_ACCOUNT_BLOCKED.equals(signin.getStatus())) {
                        App.makeToast(getString(R.string.contact_admin_desc));
                        hideLoading();
                    } else if ("accountdeleted".equals(signin.getStatus())) {
                        hideLoading();
                        openDeleteDialog();
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                        hideLoading();
                    }
                } else {
                    App.makeToast(getString(R.string.something_went_wrong));
                    hideLoading();
                }
            }

            @Override
            public void onFailure(Call<SignInResponse> call, Throwable t) {
                hideLoading();
                call.cancel();
            }
        });
    }

    private void showLoading() {
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        progressBar.setIndeterminate(false);
        progressBar.setVisibility(View.GONE);
    }

    private void openDeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ConnectSaudiOTPActivity.this);
        builder.setMessage(getString(R.string.response_del_acc));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setCancelable(false);
        Typeface typeface;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        if (textView != null) {
            textView.setTypeface(typeface);
        }
        Button btn1 = dialog.findViewById(android.R.id.button1);
        if (btn1 != null) {
            btn1.setTypeface(typeface);
        }
    }

    private void addDeviceId() {
        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(),
                Settings.Secure.ANDROID_ID);
        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());
        request.setAppVersion(InfoUtils.INSTANCE.getVersionName(this));
        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                addAdminMessages();
                goToMain();
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }

    private void addAdminMessages() {
        String msgAt = "" + (System.currentTimeMillis() / 1000);
        String createdAt = AppUtils.getCurrentUTCTime(getApplicationContext());
        AdminMessageResponse.MessageData messageData = new AdminMessageResponse().new MessageData();
        messageData.setMsgFrom(Constants.TAG_ADMIN);
        messageData.setMsgId(GetSet.getUserId() + (System.currentTimeMillis() / 1000));
        messageData.setMsgType(Constants.TAG_TEXT);
        messageData.setMsgData(AdminData.getDisplayWelcomeMessage());
        messageData.setMsgAt(msgAt);
        messageData.setCreateaAt(createdAt);
        messageData.setMsgAt(createdAt);
        messageData.setCreateaAt(msgAt);
    }

    private void goToMain() {
        if (GetSet.getUserId() != null) {
            AppWebSocket.mInstance = null;
            AppWebSocket.getInstance(this);
        }
        hideLoading();
        if (GetSet.getName() == null) {
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
            finish();
        } else {
            signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                finish();
            });
        }
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (userID != null && !userID.trim().isEmpty()) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        }
    }
}
