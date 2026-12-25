package com.app.alhawanajd

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.alhawanajd.databinding.ActivityNewPaymentOptionScreenBinding
import com.app.helper.LocaleManager
import com.app.model.ConvertGiftRequest
import com.app.model.ConvertGiftResponse
import com.app.model.GetSet
import com.app.model.ProfileResponse
import com.app.utils.AdminData
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.TimeZone

class NewPaymentOptionScreen : BaseFragmentActivity() {

    companion object {
        private const val TAG = "NewPaymentOptionScreen"
    }

    private var selectedPaymentMethod = ""
    private var profileResponse: ProfileResponse? = null
    private var maxValueForMoney: Double = 0.0
    private var minValue: Double = 0.0
    private var remainingBalance: Double = 0.0
    private lateinit var bind: ActivityNewPaymentOptionScreenBinding
    private lateinit var api: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityNewPaymentOptionScreenBinding.inflate(layoutInflater)
        api = ApiClient.getClient().create(ApiInterface::class.java)
        setContentView(bind.root)

        ViewCompat.setOnApplyWindowInsetsListener(bind.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        selectedPaymentMethod = intent.getStringExtra("selectedPaymentMethod") ?: ""
        @Suppress("DEPRECATION")
        profileResponse = intent.getSerializableExtra("data") as? ProfileResponse

        when (selectedPaymentMethod) {
            "payPal" -> {
                bind.paymentImage.setImageResource(R.drawable.paypal)
                bind.paymenttext.setText(R.string.paypal)
            }
            "crypto" -> {
                bind.paymentImage.setImageResource(R.drawable.binance)
                bind.paymenttext.setText(R.string.crypto)
            }
            "payoneer" -> {
                bind.paymentImage.setImageResource(R.drawable.payoneer)
                bind.paymenttext.setText(R.string.payoneer)
            }
        }

        bind.backBtn.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        bind.backBtn.setOnClickListener { finish() }

        bind.btnWithdraw.isEnabled = true
        bind.btnWithdraw.setOnClickListener {
            App.preventMultipleClick(it)
            if (selectedPaymentMethod.isEmpty()) {
                Toast.makeText(
                    this,
                    getString(R.string.select_a_payment_method_to_proceed),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (bind.AmountET.text.isNullOrEmpty()) {
                Toast.makeText(
                    this,
                    getString(R.string.please_enter_a_amount_to_proceed),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (bind.AmountET.text.toString() == "0") {
                Toast.makeText(
                    this,
                    getString(R.string.amount_greater_than_zero),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                proceedWithdrawValidation()
            }
        }

        bind.allTV.setOnClickListener {
            App.preventMultipleClick(it)
            bind.AmountET.text.clear()
            bind.AmountET.setText("$remainingBalance")
        }

        bind.AmountET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (s?.isNotEmpty() == true) {
                    if (s.toString() == ".") {
                        bind.AmountET.setText("0.")
                        bind.AmountET.setSelection(bind.AmountET.text.length)
                    } else {
                        try {
                            val currentValue = s.toString().toDouble()
                            if (currentValue <= 0) {
                                bind.AmountET.error =
                                    getString(R.string.amount_greater_than) + " 0"
                            }
                            if (profileResponse?.min_max_withdraw == "1") {
                                if (currentValue > maxValueForMoney || currentValue < minValue) {
                                    bind.AmountET.error =
                                        getString(R.string.amount_greater_than) + " " + minValue + " " +
                                                getString(R.string.nd_less_than) + " " + maxValueForMoney
                                } else {
                                    bind.AmountET.error = null
                                }
                            } else if (currentValue > maxValueForMoney) {
                                bind.AmountET.error =
                                    getString(R.string.amount_greater_than) + " 0 " +
                                            getString(R.string.nd_less_than) + " " + maxValueForMoney
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
        })
        setValues()
    }

    private fun moneyPrice(): Double = (profileResponse?.moneyPriceValue ?: 0f).toDouble()

    private fun proceedWithdrawValidation() {
        if (profileResponse?.min_max_withdraw == "1") {
            val amount = bind.AmountET.text.toString().toDouble()
            if (amount > maxValueForMoney || amount < minValue) {
                showAlertBottomsheet(
                    "validAmount_" + getString(R.string.amount_greater_than) + " " + minValue + " " +
                            getString(R.string.nd_less_than1) + " " + maxValueForMoney
                )
            } else {
                continueAfterAmountValid()
            }
        } else {
            val enteredAmount = bind.AmountET.text.toString().toDouble()
            val myAmount = if (profileResponse?.withdraw_72hr == "1") {
                profileResponse?.available_cash ?: 0.0
            } else {
                moneyPrice()
            }
            if (enteredAmount <= 0 || enteredAmount > myAmount) {
                showAlertBottomsheet(
                    "validAmount_" + getString(R.string.amount_greater_than_zero) + " " +
                            getString(R.string.nd_less_than) + " " + myAmount
                )
            } else {
                continueAfterAmountValid()
            }
        }
    }

    private fun continueAfterAmountValid() {
        if (selectedPaymentMethod == "payoneer") {
            val amount = bind.AmountET.text.toString().toFloatOrNull()
            if (amount != null && amount < 50) {
                Toast.makeText(this, getString(R.string.payoneer_toast), Toast.LENGTH_SHORT).show()
                return
            }
        }
        if (!GetSet.isIsProfileVerified()) {
            showAlertBottomsheet("verifyProfile")
            return
        }
        // PayoutActivity not ported — always use convertGifts.
        withdrawApi()
    }

    private fun setValues() {
        minValue = try {
            AdminData.minimum_cash_withdraw_amount.toDouble()
        } catch (_: Exception) {
            0.0
        }
        profileResponse?.let { profile ->
            if (profile.min_max_withdraw == "1") {
                val maxWithdraw = profile.maximum_withdraw_amount_per_24hr?.toDoubleOrNull() ?: 0.0
                val maxLimit = try {
                    GetSet.getMaximumWithDrawlAmountFor24Hour().toDouble()
                } catch (_: Exception) {
                    0.0
                }
                val remainingAmount = maxLimit - GetSet.getDebitedAmountFor24Hour()
                val consumed = "${profile.moneyCurrencySymbol}$remainingAmount"
                val limit = "${profile.moneyCurrencySymbol}${GetSet.getMaximumWithDrawlAmountFor24Hour()}"
                bind.dailyLimitTV.text = "$consumed/$limit"

                remainingBalance = maxWithdraw - profile.debited_amount_for_24hr
                maxValueForMoney = moneyPrice()
                if (maxValueForMoney > remainingBalance) {
                    maxValueForMoney = remainingBalance
                }
                maxValueForMoney = if (maxWithdraw < maxValueForMoney) {
                    maxWithdraw
                } else {
                    moneyPrice()
                }

                if (maxValueForMoney < minValue) {
                    bind.AmountET.hint = moneyPrice().toString()
                    bind.AmountET.error = getString(R.string.not_ableto_withdraw)
                } else {
                    bind.AmountET.hint = "$minValue - $maxValueForMoney"
                }
            } else {
                if (profile.withdraw_72hr == "1") {
                    bind.dailyLimitTV.text =
                        "${profile.moneyCurrencySymbol}${profile.available_cash}"
                    maxValueForMoney = profile.available_cash
                } else {
                    bind.dailyLimitTV.text =
                        "${profile.moneyCurrencySymbol}${moneyPrice()}"
                    maxValueForMoney = moneyPrice()
                }
                remainingBalance = maxValueForMoney
                bind.AmountET.hint = "$maxValueForMoney"
            }
            bind.currencyTV.text = (profile.moneyCurrencySymbol ?: "") + ""
        }
    }

    private fun showAlertBottomsheet(from: String, msg: String = "") {
        AlertBtmsheet.getInstance(
            this,
            supportFragmentManager,
            from,
            msg,
            onNegativeBtnClicked = { },
            onPositiveBtnClicked = {
                when (from) {
                    "request sent" -> {
                        setResult(Activity.RESULT_OK, Intent())
                        finish()
                    }
                    "verifyProfile" -> {
                        val profileIntent = Intent(this, EditProfileActivity::class.java)
                        profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse)
                        @Suppress("DEPRECATION")
                        startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE)
                        overridePendingTransition(
                            R.anim.anim_rtl_right_in,
                            R.anim.anim_rtl_right_out
                        )
                    }
                }
            }
        )
    }

    private fun withdrawApi() {
        val request = ConvertGiftRequest().apply {
            userId = GetSet.getUserId()
            payment_method = selectedPaymentMethod
            type = Constants.TAG_CASH
            payPalId = when (selectedPaymentMethod) {
                "crypto" -> GetSet.getBinance_address()
                "payoneer" -> GetSet.getIban_no()
                else -> GetSet.getPaypal_id()
            }
            amount = bind.AmountET.text.toString().toDouble()
            time_zone = TimeZone.getDefault().id
            game = ""
            device_id = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        }

        api.convertGifts(request).enqueue(object : Callback<ConvertGiftResponse> {
            override fun onResponse(
                call: Call<ConvertGiftResponse>,
                response: Response<ConvertGiftResponse>
            ) {
                if (response.isSuccessful) {
                    response.body()?.let { res ->
                        Log.e(TAG, "withdraw onResponse " + Gson().toJson(res))
                        if (res.status == Constants.TAG_TRUE) {
                            showAlertBottomsheet("request sent")
                        } else {
                            showAlertBottomsheet("response", res.message ?: "")
                        }
                    }
                }
            }

            override fun onFailure(call: Call<ConvertGiftResponse>, t: Throwable) {
                Log.e(TAG, "withdraw onFailure", t)
            }
        })
    }

    override fun onNetworkChanged(isConnected: Boolean) {}
}
