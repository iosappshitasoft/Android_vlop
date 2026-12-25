package com.app.alhawanajd;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.app.Zego.activity.StartLiveActivity;
import com.app.alhawanajd.adapters.PurchaseHistoryAdapter;
import com.app.alhawanajd.databinding.ActivityRewardsBinding;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.model.GetSet;
import com.app.model.ProfileRequest;
import com.app.model.ProfileResponse;
import com.app.model.purchase_history.PurchaseHistory;
import com.app.model.purchase_history.Results;
import com.app.utils.Constants;
import com.app.utils.Util;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.google.gson.Gson;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RewardsActivity extends BaseFragmentActivity implements PurchaseHistoryAdapter.OnTransactionItemClick {

    private static final String TAG = "RewardsActivity";
    private static final int REQUEST_CODE_EXCHANGE = 1001;

    private ActivityRewardsBinding bind;
    private ApiInterface api;
    private ProfileResponse profileResponse;
    private PurchaseHistoryAdapter historyAdapter;
    private List<Results> purchaseHistoryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityRewardsBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());
        api = ApiClient.getClient().create(ApiInterface.class);

        ViewCompat.setOnApplyWindowInsetsListener(bind.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bind.backBtn.setScaleX(LocaleManager.isRTL() ? -1f : 1f);
        applyVerticalGradient(
                bind.totalliverewards,
                0xFFFFF176,   // #FFF176
                0xFFFFD52A,   // #FFD52A
                0xFFFFA000    // #FFA000
        );
        setValues();
        initClickListener();
        setPurchaseHistoryAdapter();
    }

    /** Profile + transaction history fire together; each updates its own UI independently. */
    private void loadRewardsData() {
        getProfile();
        getPurchaseHistory("all");
    }

    @SuppressLint("SetTextI18n")
    private void setValues() {
        if (profileResponse == null) {
            return;
        }

        String currencySymbol = !TextUtils.isEmpty(profileResponse.getMoneyCurrencySymbol())
                ? profileResponse.getMoneyCurrencySymbol()
                : "$";

        Float moneyPriceValue = profileResponse.getMoneyPriceValue() != null
                ? profileResponse.getMoneyPriceValue()
                : 0f;

        bind.amountTV.setText(currencySymbol + " " + moneyPriceValue);

        String coinCount = profileResponse.getCoin_count_for_exchange();
        bind.coinsTV.setText("= " + (coinCount != null ? coinCount : "0"));

        float gemsValue = profileResponse.getAvailableGems() != null
                ? profileResponse.getAvailableGems()
                : 0f;
        bind.gemsTV.setText(getString(R.string.available_gems) + " "
                + Util.formatNumberToAbbreviation((long) gemsValue));

        Integer gemRestrict = profileResponse.getGem_restrict() != null
                ? profileResponse.getGem_restrict()
                : 0;
        bind.withdrawLimitTV.setText(getString(R.string.winning_message, gemRestrict));

        String totalPrice;
        if (moneyPriceValue >= 1000) {
            totalPrice = Util.formatNumberToAbbreviation(moneyPriceValue.longValue());
        } else {
            totalPrice = String.format(java.util.Locale.US, "%.2f", moneyPriceValue);
        }

        double giftEarnings = profileResponse.getGiftEarnings();
        String redeemPrice;
        if (giftEarnings >= 1000) {
            redeemPrice = Util.formatNumberToAbbreviation((long) giftEarnings);
        } else {
            redeemPrice = String.format(java.util.Locale.US, "%.2f", giftEarnings);
        }

        bind.totalliverewards.setText(currencySymbol + totalPrice);
        bind.txtamounttoredeem.setText(redeemPrice);

        if ("1".equals(profileResponse.getWithdraw_72hr())) {
            bind.txtCraftedrewards.setVisibility(View.VISIBLE);
        } else {
            bind.txtCraftedrewards.setVisibility(View.GONE);
        }
        bind.txtCraftedrewards.setText(getString(R.string.reward_crafted,
                currencySymbol + " " + profileResponse.getLockin_cash()));
    }

    private void setPurchaseHistoryAdapter() {
        historyAdapter = new PurchaseHistoryAdapter(this, false);
        historyAdapter.setOnItemClickListener(this);
        bind.recyclerView.setAdapter(historyAdapter);
        purchaseHistoryList = new ArrayList<>();
        historyAdapter.setItems(purchaseHistoryList);
        // Don't show empty lay before transaction_history API responds
        bind.recyclerView.setVisibility(View.GONE);
        bind.emptyTransactionsLay.setVisibility(View.GONE);
        bind.transactionsCountTV.setVisibility(View.GONE);
        bind.transactionsProgress.setVisibility(View.GONE);
    }

    private void setTransactionsLoading(boolean loading) {
        if (bind == null) {
            return;
        }
        bind.transactionsProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            bind.recyclerView.setVisibility(View.GONE);
            bind.emptyTransactionsLay.setVisibility(View.GONE);
        }
    }

    private void updateTransactionsUi() {
        if (bind == null) {
            return;
        }
        setTransactionsLoading(false);
        int count = purchaseHistoryList != null ? purchaseHistoryList.size() : 0;
        boolean hasItems = count > 0;
        bind.recyclerView.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        bind.emptyTransactionsLay.setVisibility(hasItems ? View.GONE : View.VISIBLE);
        if (hasItems) {
            bind.transactionsCountTV.setVisibility(View.VISIBLE);
            bind.transactionsCountTV.setText(String.valueOf(count));
        } else {
            bind.transactionsCountTV.setVisibility(View.GONE);
        }
    }

    private void clearPurchaseHistoryUi() {
        purchaseHistoryList = new ArrayList<>();
        if (historyAdapter != null) {
            historyAdapter.setItems(purchaseHistoryList);
        }
        updateTransactionsUi();
    }

    private void getPurchaseHistory(String type) {
        if (!NetworkReceiver.isConnected() || GetSet.getUserId() == null || api == null) {
            clearPurchaseHistoryUi();
            return;
        }
        setTransactionsLoading(true);
        api.getPurchaseHistory(GetSet.getUserId(), type, TimeZone.getDefault().getID())
                .enqueue(new Callback<PurchaseHistory>() {
                    @Override
                    public void onResponse(@NonNull Call<PurchaseHistory> call,
                                           @NonNull Response<PurchaseHistory> response) {
                        // Backend may return 502 HTML; never touch profile fields from this callback.
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        try {
                            if (!response.isSuccessful()) {
                                Log.e(TAG, "getPurchaseHistory HTTP " + response.code()
                                        + " — profile UI left unchanged");
                                clearPurchaseHistoryUi();
                                return;
                            }
                            PurchaseHistory body = response.body();
                            Log.e(TAG, "onResponse:getPurchaseHistory " + new Gson().toJson(body));
                            if (body == null
                                    || !Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())
                                    || body.getResults() == null
                                    || body.getResults().isEmpty()) {
                                // Empty / false — show null lay only after API response
                                clearPurchaseHistoryUi();
                                return;
                            }
                            purchaseHistoryList = new ArrayList<>(body.getResults());
                            if (historyAdapter != null) {
                                historyAdapter.setItems(purchaseHistoryList);
                            }
                            updateTransactionsUi();
                        } catch (Exception e) {
                            Log.e(TAG, "getPurchaseHistory parse/update ignored", e);
                            clearPurchaseHistoryUi();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<PurchaseHistory> call, @NonNull Throwable t) {
                        // Profile values must keep working even if history API is down.
                        Log.e(TAG, "onFailure: getPurchaseHistory::", t);
                        if (!isFinishing() && !isDestroyed()) {
                            clearPurchaseHistoryUi();
                        }
                    }
                });
    }

    private void initClickListener() {
        bind.backBtn.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            onBackPressed();
        });

        bind.btnExchange.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Intent intent = new Intent(RewardsActivity.this, ExchangeCoinsActivity.class);
            intent.putExtra("data", profileResponse);
            intent.putExtra("for", "coins");
            startActivityForResult(intent, REQUEST_CODE_EXCHANGE);
        });

        bind.btnWithdraw.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Toast.makeText(this , getString(R.string.come_soon) , Toast.LENGTH_SHORT).show();
           /* Intent intent = new Intent(RewardsActivity.this, WithdrawalActivity.class);
            intent.putExtra("data", profileResponse);
            intent.putExtra("for", "money");
            startActivityForResult(intent, REQUEST_CODE_EXCHANGE);*/
        });

        bind.publishLiveTV.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            List<String> permissions = new ArrayList<>();
            permissions.add(Manifest.permission.CAMERA);
            permissions.add(Manifest.permission.RECORD_AUDIO);
            requestPermissionIfNeeded(permissions, (allGranted, grantedList, deniedList) -> {
                if (allGranted) {
                    startActivity(new Intent(RewardsActivity.this, StartLiveActivity.class));
                }
            });
        });
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
    }

    @Override
    public void onItemClick(Results results) {
        if (results == null) {
            return;
        }
        if (!TextUtils.isEmpty(results.getInvoice_url())) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(results.getInvoice_url())));
            } catch (Exception e) {
                Log.e(TAG, "onItemClick: ", e);
            }
        }
    }

    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean permissionsGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsGranted = false;
                break;
            }
        }
        if (permissionsGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(this).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message;
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = getString(R.string.permission_explain_camera);
                } else {
                    message = getString(R.string.permission_explain_mic);
                }
            } else if (deniedList.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = getString(R.string.permission_explain_camera);
                } else {
                    message = getString(R.string.permission_explain_mic);
                }
            } else {
                message = getString(R.string.permission_explain_camera_mic);
            }
            scope.showRequestReasonDialog(deniedList, message, getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message;
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = getString(R.string.settings_camera);
                } else {
                    message = getString(R.string.settings_mic);
                }
            } else if (deniedList.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = getString(R.string.settings_camera);
                } else {
                    message = getString(R.string.settings_mic);
                }
            } else {
                message = getString(R.string.settings_camera_mic);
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

    private void setProfileLoading(boolean loading) {
        if (bind == null) {
            return;
        }
        bind.profileProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void getProfile() {
        if (!NetworkReceiver.isConnected() || GetSet.getUserId() == null || api == null) {
            return;
        }
        setProfileLoading(true);
        ProfileRequest request = new ProfileRequest();
        request.setUserId(GetSet.getUserId());
        request.setProfileId(GetSet.getUserId());
        Log.e(TAG, "getProfile: ::::Params:::" + new Gson().toJson(request));
        api.getProfile(request).enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProfileResponse> call,
                                   @NonNull Response<ProfileResponse> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setProfileLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    Log.e(TAG, "getProfile onResponse: " + new Gson().toJson(response.body()));
                    profileResponse = response.body();
                    if (Constants.TAG_TRUE.equalsIgnoreCase(profileResponse.getStatus())) {
                        setValues();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProfileResponse> call, @NonNull Throwable t) {
                if (!isFinishing() && !isDestroyed()) {
                    setProfileLoading(false);
                }
                Log.e(TAG, "getProfile onFailure: ", t);
            }
        });
    }

    private void applyVerticalGradient(android.widget.TextView tv, int... colors) {
        tv.post(() -> {
            android.graphics.Paint.FontMetrics fm = tv.getPaint().getFontMetrics();
            float textHeight = fm.descent - fm.ascent;
            android.graphics.Shader shader = new android.graphics.LinearGradient(
                    0f, 0f, 0f, textHeight,
                    colors,
                    null,
                    android.graphics.Shader.TileMode.CLAMP);
            tv.getPaint().setShader(shader);
            tv.invalidate();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRewardsData();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_EXCHANGE && resultCode == Activity.RESULT_OK) {
            finish();
        }
    }
}
