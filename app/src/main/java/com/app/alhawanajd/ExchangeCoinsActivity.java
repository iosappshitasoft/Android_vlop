package com.app.alhawanajd;

import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.app.alhawanajd.adapters.CoinsExchangeAdapter;
import com.app.alhawanajd.databinding.ActivityExchangeCoinsBinding;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.callback.OnOkCancelClickListener;
import com.app.model.ConvertGiftRequest;
import com.app.model.ConvertGiftResponse;
import com.app.model.GetSet;
import com.app.model.ProfileResponse;
import com.app.model.coin_exchange.CoinExchange;
import com.app.model.coin_exchange.ExchangesList;
import com.app.utils.Constants;
import com.app.utils.SharedPref;
import com.app.utils.Util;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExchangeCoinsActivity extends BaseFragmentActivity implements CoinsExchangeAdapter.CoinExchangeClick {

    private static final String TAG = "ExchangeCoinsActivity";

    private ActivityExchangeCoinsBinding bind;
    private ApiInterface api;
    private ProfileResponse profileResponse;
    private CoinsExchangeAdapter adapter;
    private List<ExchangesList> exchangeList = new ArrayList<>();
    private ExchangesList selectedExchangeValue;
    private String from = "coins";
    private AlertDialog dialog;
    /** From coinexchange — amountTV / availableCoinsTV */
    private Double amountWithCommission;
    private Double coinsWithCommission;
    private String currencySymbol = "$";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityExchangeCoinsBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());
        api = ApiClient.getClient().create(ApiInterface.class);

        if (getIntent() != null && getIntent().hasExtra("for")) {
            from = getIntent().getStringExtra("for");
        }
        if (getIntent() != null && getIntent().hasExtra("data")) {
            profileResponse = (ProfileResponse) getIntent().getSerializableExtra("data");
        }

        ViewCompat.setOnApplyWindowInsetsListener(bind.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bind.backBtn.setScaleX(LocaleManager.isRTL() ? -1f : 1f);
        bind.backBtn.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            finish();
        });

        bind.btnCustom.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            selectedExchangeValue = null;
            if (adapter != null) {
                adapter.clearSelection();
            }
            String amountLabel = amountWithCommission != null
                    ? currencySymbol + String.format(java.util.Locale.US, "%.2f", amountWithCommission)
                    : bind.amountTV.getText().toString();
            String coinsLabel = coinsWithCommission != null
                    ? String.valueOf(coinsWithCommission.intValue())
                    : "0";
            BtmsheetCustomExchange.getInstance(
                    this,
                    getSupportFragmentManager(),
                    from,
                    profileResponse,
                    amountLabel,
                    coinsLabel,
                    (coins, amount) -> {
                        String cleanedAmount = amount.replace("$", "").trim();
                        if (!TextUtils.isEmpty(currencySymbol)) {
                            cleanedAmount = amount.replace(currencySymbol, "").trim();
                        } else if (profileResponse != null
                                && !TextUtils.isEmpty(profileResponse.getMoneyCurrencySymbol())) {
                            cleanedAmount = amount.replace(profileResponse.getMoneyCurrencySymbol(), "").trim();
                        }
                        showConfirmDialog(cleanedAmount, coins);
                    }
            );
        });

        bind.btnExchange.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            if (selectedExchangeValue == null) {
                v.setEnabled(true);
                Toast.makeText(this, getString(R.string.kindly_select_any_one_of_package_forexchange),
                        Toast.LENGTH_SHORT).show();
            } else {
                // gifttogems uses package gem_count
                Double gemCount = selectedExchangeValue.getGemCount();
                int gems = gemCount != null ? gemCount.intValue() : 0;
                showConfirmDialog(selectedExchangeValue.displayAmount(), String.valueOf(gems));
            }
        });

        setAdapter();
        // Defaults until profile / API bind
        bind.amountTV.setText("$0.00");
        bind.availableCoinsTV.setText(getString(R.string.exchange_coins_paren, "0"));
        setValues();
        getCoinExchangeList("", "", "");
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
    }

    private void setLoading(boolean loading) {
        if (bind.progressBar != null) {
            bind.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        if (loading) {
            bind.recyclerView.setVisibility(View.GONE);
            if (bind.nullLay != null) {
                bind.nullLay.getRoot().setVisibility(View.GONE);
            }
        }
    }

    private void getCoinExchangeList(String type, String coins, String amount) {
        if (!NetworkReceiver.isConnected() || GetSet.getUserId() == null) {
            return;
        }
        final boolean isPackageList = TextUtils.isEmpty(type);
        if (isPackageList) {
            setLoading(true);
        }
        api.coinExchange(GetSet.getUserId(), type, coins, amount, "")
                .enqueue(new Callback<CoinExchange>() {
                    @Override
                    public void onResponse(@NonNull Call<CoinExchange> call,
                                           @NonNull Response<CoinExchange> response) {
                        if (isPackageList) {
                            setLoading(false);
                        }
                        if (!response.isSuccessful() || response.body() == null) {
                            if (isPackageList) {
                                updateEmptyState(true, getString(R.string.something_went_wrong));
                            }
                            return;
                        }
                        Log.e(TAG, "onResponse: getCoinExchangeList  " + new Gson().toJson(response.body()));
                        CoinExchange res = response.body();
                        // Listing packages (type empty) — always refresh from API
                        if (!isPackageList) {
                            return;
                        }
                        // Only show packages with is_valid == true (ignore false)
                        List<ExchangesList> packages = res.resolvedPackages();
                        exchangeList = new ArrayList<>();
                        selectedExchangeValue = null;
                        for (ExchangesList item : packages) {
                            if (item != null && item.isPackageValid()) {
                                item.setSelected(false);
                                exchangeList.add(item);
                            }
                        }
                        if (adapter != null) {
                            adapter.setItems(exchangeList);
                        }
                        currencySymbol = !TextUtils.isEmpty(res.getCurrencySymbol())
                                ? res.getCurrencySymbol()
                                : (profileResponse != null
                                && !TextUtils.isEmpty(profileResponse.getMoneyCurrencySymbol())
                                ? profileResponse.getMoneyCurrencySymbol()
                                : "$");
                        // amount_with_commission → amountTV  |  coins_with_commission → availableCoinsTV
                        amountWithCommission = res.getAmountWithCommission();
                        if (amountWithCommission == null && res.getAvailableGiftEarnings() != null) {
                            amountWithCommission = res.getAvailableGiftEarnings();
                        }
                        if (amountWithCommission != null) {
                            bind.amountTV.setText(currencySymbol + String.format(
                                    java.util.Locale.US, "%.2f", amountWithCommission));
                        }
                        coinsWithCommission = res.getCoinsWithCommission();
                        if (coinsWithCommission != null) {
                            String coins = Util.formatArToNumberForCrash(
                                    String.valueOf(coinsWithCommission.intValue()));
                            bind.availableCoinsTV.setText(
                                    getString(R.string.exchange_coins_paren, coins));
                        }
                        boolean empty = exchangeList.isEmpty()
                                || !Constants.TAG_TRUE.equalsIgnoreCase(res.getStatus());
                        String emptyMsg = !TextUtils.isEmpty(res.getMessage())
                                ? res.getMessage()
                                : getString(R.string.something_went_wrong);
                        updateEmptyState(empty, emptyMsg);
                    }

                    @Override
                    public void onFailure(@NonNull Call<CoinExchange> call, @NonNull Throwable t) {
                        Log.e(TAG, "onFailure: getCoinExchangeList ", t);
                        if (isPackageList) {
                            setLoading(false);
                            exchangeList = new ArrayList<>();
                            selectedExchangeValue = null;
                            if (adapter != null) {
                                adapter.setItems(exchangeList);
                            }
                            updateEmptyState(true, getString(R.string.something_went_wrong));
                        }
                    }
                });
    }

    private void setAdapter() {
        String currency = "$";
        if (profileResponse != null && !TextUtils.isEmpty(profileResponse.getMoneyCurrencySymbol())) {
            currency = profileResponse.getMoneyCurrencySymbol();
        }
        adapter = new CoinsExchangeAdapter(this, "", currency);
        adapter.setItems(exchangeList);
        adapter.setOnItemClickListener(this);
        bind.recyclerView.setAdapter(adapter);
        updateEmptyState(false, null);
    }

    private void updateEmptyState(boolean empty, String message) {
        if (bind.nullLay == null) return;
        View nullRoot = bind.nullLay.getRoot();
        ImageView nullImage = bind.nullLay.nullImage;
        TextView nullText = bind.nullLay.nullText;
        if (empty) {
            bind.recyclerView.setVisibility(View.GONE);
            nullRoot.setVisibility(View.VISIBLE);
            if (nullImage != null) {
                nullImage.setVisibility(View.VISIBLE);
                nullImage.setImageResource(R.drawable.no_notification);
            }
            if (nullText != null) {
                nullText.setText(!TextUtils.isEmpty(message) ? message : getString(R.string.something_went_wrong));
                nullText.setTextColor(0xE6FFFFFF);
            }
            bind.btnCustom.setEnabled(false);
            bind.btnExchange.setEnabled(false);
        } else {
            bind.recyclerView.setVisibility(View.VISIBLE);
            nullRoot.setVisibility(View.GONE);
            bind.btnCustom.setEnabled(true);
            bind.btnExchange.setEnabled(true);
        }
    }

    private void setValues() {
        if (profileResponse == null) {
            return;
        }
        String symbol = !TextUtils.isEmpty(profileResponse.getMoneyCurrencySymbol())
                ? profileResponse.getMoneyCurrencySymbol()
                : "$";
        float moneyPrice = profileResponse.getMoneyPriceValue() != null
                ? profileResponse.getMoneyPriceValue()
                : 0f;
        String moneyValue = String.format(java.util.Locale.US, "%.2f", moneyPrice);
        bind.amountTV.setText(symbol + moneyValue);

        String coinCount = profileResponse.getCoin_count_for_exchange() != null
                ? Util.formatArToNumberForCrash(profileResponse.getCoin_count_for_exchange())
                : "0";
        bind.availableCoinsTV.setText(getString(R.string.exchange_coins_paren, coinCount));
        // availableCoinsSubTV keeps the static design subtitle from XML
    }

    @Override
    public void onCoinExchangeClick(ExchangesList exchangesList) {
        selectedExchangeValue = exchangesList;
    }

    private void showConfirmDialog(String exchangeAmount, String exchangeCoin) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getString(R.string.convert_gifts_to_gems_desc));
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), (d, which) -> {
            convertGems(exchangeCoin);
            d.dismiss();
        });
        builder.setNegativeButton(getString(R.string.no), (d, which) -> {
            bind.btnExchange.setEnabled(true);
            d.cancel();
        });
        dialog = builder.create();
        dialog.show();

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
        Button btn2 = dialog.findViewById(android.R.id.button2);
        if (btn2 != null) {
            btn2.setTypeface(typeface);
        }
    }

    /** POST activities/gifttogems — only { type, gem_count, user_id } */
    private void convertGems(String gemCountStr) {
        if (!NetworkReceiver.isConnected()) {
            return;
        }
        int gemCount = 0;
        try {
            gemCount = (int) Double.parseDouble(gemCountStr);
        } catch (Exception ignored) {
        }
        if (gemCount <= 0 && selectedExchangeValue != null
                && selectedExchangeValue.getGemCount() != null) {
            gemCount = selectedExchangeValue.getGemCount().intValue();
        }
        ConvertGiftRequest request = new ConvertGiftRequest();
        request.setUserId(GetSet.getUserId());
        request.setType(Constants.TAG_GEMS); // "gems"
        request.setGemCount(gemCount);

        Log.e(TAG, "convertGems params " + new Gson().toJson(request));
        if (bind.progressBar != null) {
            bind.progressBar.setVisibility(View.VISIBLE);
        }
        api.convertGifts(request).enqueue(new Callback<ConvertGiftResponse>() {
            @Override
            public void onResponse(@NonNull Call<ConvertGiftResponse> call,
                                   @NonNull Response<ConvertGiftResponse> response) {
                if (bind.progressBar != null) {
                    bind.progressBar.setVisibility(View.GONE);
                }
                bind.btnExchange.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    Log.e(TAG, "onResponse:convertGems " + new Gson().toJson(response.body()));
                    ConvertGiftResponse res = response.body();
                    if (Constants.TAG_TRUE.equalsIgnoreCase(res.getStatus())) {
                        if (res.getTotalGems() != null) {
                            GetSet.setGems(res.getTotalGems());
                            SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                        }
                        String msg = !TextUtils.isEmpty(res.getMessage())
                                ? res.getMessage()
                                : getString(R.string.gems_purchase_response);
                        showAlertDialog(msg);
                    } else {
                        String msg = !TextUtils.isEmpty(res.getMessage())
                                ? res.getMessage()
                                : getString(R.string.recent_logged_in_device_only_allowed_for_coin_exchange);
                        Toast.makeText(ExchangeCoinsActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ConvertGiftResponse> call, @NonNull Throwable t) {
                if (bind.progressBar != null) {
                    bind.progressBar.setVisibility(View.GONE);
                }
                bind.btnExchange.setEnabled(true);
                Log.e(TAG, "onFailure: convertGems::::", t);
            }
        });
    }

    /** Success popup — dismiss only, then refresh coinexchange packages / balance. */
    private void showAlertDialog(String message) {
        DialogCreditGems alertDialog = new DialogCreditGems();
        alertDialog.setContext(this);
        alertDialog.setCancelable(false);
        alertDialog.setMessage(message);
        alertDialog.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
                refreshAfterExchange();
            }

            @Override
            public void onCancelClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
                refreshAfterExchange();
            }
        });
        if (!isFinishing() && !isDestroyed()) {
            alertDialog.show(getSupportFragmentManager(), TAG);
        }
    }

    private void refreshAfterExchange() {
        selectedExchangeValue = null;
        if (adapter != null) {
            adapter.clearSelection();
        }
        getCoinExchangeList("", "", "");
    }
}
