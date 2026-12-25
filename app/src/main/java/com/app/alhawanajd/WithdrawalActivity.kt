package com.app.alhawanajd

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.alhawanajd.databinding.ActivityWithdrawalBinding
import com.app.helper.LocaleManager
import com.app.model.ConvertGiftRequest
import com.app.model.ConvertGiftResponse
import com.app.model.GetSet
import com.app.model.ProfileResponse
import com.app.utils.AdminData
import com.app.utils.Constants
import com.app.utils.SharedPref
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.TimeZone

class WithdrawalActivity : BaseFragmentActivity() {

    companion object {
        private const val TAG = "WithdrawalActivity"
        private const val REQ_PAYMENT_OPTION = 2101
    }

    private lateinit var bind: ActivityWithdrawalBinding
    private var profileResponse: ProfileResponse? = null
    private var maxValueForMoney: Double = 0.0
    private var minValue: Double = 0.0
    private var remainingBalance: Double = 0.0
    private var selectedPaymentMethod = ""
    private lateinit var api: ApiInterface

    override fun onResume() {
        super.onResume()
        setValues()
    }

    override fun onNetworkChanged(isConnected: Boolean) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityWithdrawalBinding.inflate(layoutInflater)
        api = ApiClient.getClient().create(ApiInterface::class.java)
        setContentView(bind.root)

        ViewCompat.setOnApplyWindowInsetsListener(bind.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        @Suppress("DEPRECATION")
        profileResponse = intent.getSerializableExtra("data") as? ProfileResponse
        bind.backBtn.scaleX = if (LocaleManager.isRTL()) -1f else 1f

        bind.backBtn.setOnClickListener { finish() }

        bind.payPalLay.setOnClickListener {
            selectedPaymentMethod = "payPal"
            updateSelectedPaymentMethodUI(selectedPaymentMethod)
            openPaymentOption("payPal")
        }

        bind.binanceLay.setOnClickListener {
            selectedPaymentMethod = "crypto"
            updateSelectedPaymentMethodUI(selectedPaymentMethod)
            openPaymentOption("crypto")
        }

        bind.payoneerLay.setOnClickListener {
            selectedPaymentMethod = "payoneer"
            updateSelectedPaymentMethodUI(selectedPaymentMethod)
            openPaymentOption("payoneer")
        }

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

        bind.addPaymentLay.setOnClickListener {
            App.preventMultipleClick(it)
            startActivity(
                Intent(this, AddPayoutMethodActivity::class.java).apply {
                    putExtra("data", profileResponse)
                    putExtra("for", "money")
                }
            )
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
    }

    @Suppress("DEPRECATION")
    private fun openPaymentOption(method: String) {
        startActivityForResult(
            Intent(this, NewPaymentOptionScreen::class.java).apply {
                putExtra("data", profileResponse)
                putExtra("selectedPaymentMethod", method)
            },
            REQ_PAYMENT_OPTION
        )
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PAYMENT_OPTION && resultCode == Activity.RESULT_OK) {
            setResult(Activity.RESULT_OK)
            finish()
        }
    }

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
                (profileResponse?.moneyPriceValue ?: 0f).toDouble()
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
        // Prefer manual convertGifts path; PayoutActivity not ported.
        if (AdminData.withDrawl == "manual" || selectedPaymentMethod != "payPal") {
            withdrawApi()
        } else {
            withdrawApi()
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

    private fun updateSelectedPaymentMethodUI(selectedPaymentMethod: String) {
        val viewList = listOf(bind.paypalTV, bind.binanceTV, bind.payoneerTV)
        val view = when (selectedPaymentMethod) {
            "payPal" -> bind.paypalTV
            "crypto" -> bind.binanceTV
            else -> bind.payoneerTV
        }
        viewList.forEach { v ->
            v.setCompoundDrawablesWithIntrinsicBounds(
                0,
                0,
                if (v == view) R.drawable.checkcircleround else R.drawable.ic_chevron_right_primary,
                0
            )
        }
    }

    private fun moneyPrice(): Double = (profileResponse?.moneyPriceValue ?: 0f).toDouble()

    private fun setValues() {
        minValue = try {
            AdminData.minimum_cash_withdraw_amount.toDouble()
        } catch (_: Exception) {
            0.0
        }
        profileResponse?.let { profile ->
            profile.paypalId?.let {
                GetSet.setPaypal_id(it)
                SharedPref.putString(SharedPref.PAYPAL_ID, it)
            }
            profile.binance_address?.let { GetSet.setBinance_address(it) }
            profile.iban_no?.let { GetSet.setIban_no(it) }
            profile.account_no?.let { GetSet.setAccount_no(it) }
            profile.bank_name?.let { GetSet.setBank_name(it) }
            profile.bank_address?.let { GetSet.setBank_address(it) }
            GetSet.setDebitedAmountFor24Hour(profile.debited_amount_for_24hr)
            profile.maximum_withdraw_amount_per_24hr?.let {
                GetSet.setMaximumWithDrawlAmountFor24Hour(it)
            }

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

            bind.payPalLay.visibility =
                if (SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id()).isNullOrEmpty())
                    View.GONE else View.VISIBLE
            bind.binanceLay.visibility =
                if (GetSet.getBinance_address().isNullOrEmpty()) View.GONE else View.VISIBLE
            bind.payoneerLay.visibility =
                if (GetSet.getIban_no().isNullOrEmpty()) View.GONE else View.VISIBLE

            bind.addPaymentLay.visibility =
                if (bind.payPalLay.visibility == View.VISIBLE &&
                    bind.binanceLay.visibility == View.VISIBLE &&
                    bind.payoneerLay.visibility == View.VISIBLE
                ) View.GONE else View.VISIBLE

            bind.paypalTV.text = ""
            bind.binanceTV.text = ""
            bind.payoneerTV.text = ""
        }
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
        Log.e(TAG, "withdrawApi request=$request")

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
}
