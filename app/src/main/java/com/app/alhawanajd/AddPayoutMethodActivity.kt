package com.app.alhawanajd

import android.app.ProgressDialog
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.alhawanajd.databinding.ActivityAddPayoutMethodBinding
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.ProfileRequest
import com.app.model.ProfileResponse
import com.app.utils.Constants
import com.app.utils.SharedPref
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddPayoutMethodActivity : BaseFragmentActivity(),
    PayoutMethodBottomSheet.PayoutBottomSheetListener {

    private lateinit var bind: ActivityAddPayoutMethodBinding
    private var profileResponse: ProfileResponse? = null
    private lateinit var apiInterface: ApiInterface
    private var progressDialog: ProgressDialog? = null

    enum class PayoutType {
        PAYPAL, BINANCE, BANK
    }

    override fun onNetworkChanged(isConnected: Boolean) {}

    private fun setValues() {
        @Suppress("DEPRECATION")
        profileResponse = intent.getSerializableExtra("data") as? ProfileResponse
        updatePayoutTexts()
    }

    private fun fetchProfileForDisplay() {
        val userId = GetSet.getUserId() ?: return
        val request = ProfileRequest().apply {
            this.userId = userId
            profileId = userId
        }
        apiInterface.getProfile(request).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                response.body()?.let { profile ->
                    if (profile.status != null &&
                        profile.status.equals(Constants.TAG_TRUE, ignoreCase = true)
                    ) {
                        updateLocalPayout(profile)
                    }
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {}
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityAddPayoutMethodBinding.inflate(layoutInflater)
        setContentView(bind.root)
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        ViewCompat.setOnApplyWindowInsetsListener(bind.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setValues()
        fetchProfileForDisplay()

        val rtlScale = if (LocaleManager.isRTL()) -1f else 1f
        bind.backBtn.scaleX = rtlScale
        bind.payPalChevron.scaleX = rtlScale
        bind.binanceChevron.scaleX = rtlScale
        bind.payoneerChevron.scaleX = rtlScale
        bind.backBtn.setOnClickListener { finish() }

        bind.payPalLay.setOnClickListener {
            App.preventMultipleClick(it)
            showPayoutSheet(PayoutType.PAYPAL)
        }
        bind.binanceLay.setOnClickListener {
            App.preventMultipleClick(it)
            showPayoutSheet(PayoutType.BINANCE)
        }
        bind.payoneerLay.setOnClickListener {
            App.preventMultipleClick(it)
            showPayoutSheet(PayoutType.BANK)
        }
    }

    private fun showPayoutSheet(type: PayoutType) {
        val sheet = PayoutMethodBottomSheet.newInstance(
            type,
            GetSet.getPaypal_id(),
            GetSet.getBinance_address(),
            GetSet.getAccount_no(),
            GetSet.getIban_no(),
            GetSet.getBank_name(),
            GetSet.getBank_address()
        )
        sheet.setListener(this)
        sheet.show(supportFragmentManager, "payout_sheet")
    }

    private fun handleSave(
        type: PayoutType,
        paypalId: String?,
        binance: String?,
        accountName: String?,
        ibanNumber: String?,
        bankName: String?,
        bankAddress: String?
    ) {
        when (type) {
            PayoutType.PAYPAL -> {
                val id = paypalId?.trim().orEmpty()
                if (id.isEmpty()) {
                    App.makeToast(getString(R.string.invalid_paypal_id))
                    return
                }
                val request = buildBaseProfileRequest().apply {
                    payPalId = id
                    binance_address = GetSet.getBinance_address()
                    account_no = GetSet.getAccount_no()
                    iban_no = GetSet.getIban_no()
                    bank_name = GetSet.getBank_name()
                    bank_address = GetSet.getBank_address()
                }
                submitPayoutUpdate(request) { profile ->
                    App.makeToast(getString(R.string.profile_updated_successfully))
                    updateLocalPayout(profile)
                }
            }
            PayoutType.BINANCE -> {
                val address = binance?.trim().orEmpty()
                if (address.isEmpty()) {
                    App.makeToast(getString(R.string.enter_your_binance_address))
                    return
                }
                val request = buildBaseProfileRequest().apply {
                    binance_address = address
                    payPalId = GetSet.getPaypal_id()
                    account_no = GetSet.getAccount_no()
                    iban_no = GetSet.getIban_no()
                    bank_name = GetSet.getBank_name()
                    bank_address = GetSet.getBank_address()
                }
                submitPayoutUpdate(request) { profile ->
                    App.makeToast(getString(R.string.profile_updated_successfully))
                    updateLocalPayout(profile)
                }
            }
            PayoutType.BANK -> {
                val acct = accountName?.trim().orEmpty()
                val iban = ibanNumber?.trim().orEmpty()
                val bank = bankName?.trim().orEmpty()
                val address = bankAddress?.trim().orEmpty()
                when {
                    acct.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_account_name))
                        return
                    }
                    iban.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_iban_number))
                        return
                    }
                    bank.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_bank_name))
                        return
                    }
                    address.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_bank_address))
                        return
                    }
                }
                val request = buildBaseProfileRequest().apply {
                    account_no = acct
                    iban_no = iban
                    bank_name = bank
                    bank_address = address
                    payPalId = GetSet.getPaypal_id()
                    binance_address = GetSet.getBinance_address()
                }
                submitPayoutUpdate(request) { profile ->
                    App.makeToast(getString(R.string.profile_updated_successfully))
                    updateLocalPayout(profile)
                }
            }
        }
    }

    private fun buildBaseProfileRequest(): ProfileRequest {
        return ProfileRequest().apply {
            userId = GetSet.getUserId() ?: ""
            profileId = GetSet.getUserId() ?: ""
            name = GetSet.getName() ?: ""
            user_name = GetSet.getUserName()
            email_id = GetSet.getEmail()
            bio = GetSet.getBio()
            instagramLink = GetSet.getInstagram_link()
            youtubeLink = GetSet.getYoutube_link()
            phone_number = GetSet.getGetPhonenumber()
        }
    }

    override fun onPayoutSubmitted(
        type: PayoutType,
        paypalId: String?,
        binance: String?,
        accountName: String?,
        ibanNumber: String?,
        bankName: String?,
        bankAddress: String?
    ) {
        handleSave(type, paypalId, binance, accountName, ibanNumber, bankName, bankAddress)
    }

    override fun onPayPalRequested(setEmail: PayoutMethodBottomSheet.OnPayPalEmailSetter) {
        // JoyGameWebFragment / PayPal web connect not ported — manual entry in sheet.
    }

    private fun submitPayoutUpdate(request: ProfileRequest, onSuccess: (ProfileResponse) -> Unit) {
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection))
            return
        }
        showProgress()
        apiInterface.getProfile(request).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                hideProgress()
                val profile = response.body()
                if (profile != null && profile.status != null &&
                    profile.status.equals(Constants.TAG_TRUE, ignoreCase = true)
                ) {
                    onSuccess(profile)
                } else {
                    fetchProfileForDisplay()
                    App.makeToast(getString(R.string.profile_updated_successfully))
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                hideProgress()
                App.makeToast(getString(R.string.something_wrong))
            }
        })
    }

    private fun updateLocalPayout(profile: ProfileResponse) {
        profileResponse = profile
        profile.paypalId?.let { GetSet.setPaypal_id(it) }
        profile.account_no?.let { GetSet.setAccount_no(it) }
        profile.iban_no?.let { GetSet.setIban_no(it) }
        profile.bank_name?.let { GetSet.setBank_name(it) }
        profile.bank_address?.let { GetSet.setBank_address(it) }
        profile.binance_address?.let { GetSet.setBinance_address(it) }
        SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id())
        GetSet.setDebitedAmountFor24Hour(profile.debited_amount_for_24hr)
        profile.maximum_withdraw_amount_per_24hr?.let {
            GetSet.setMaximumWithDrawlAmountFor24Hour(it)
        }
        updatePayoutTexts()
    }

    private fun updatePayoutTexts() {
        // Subtitle under method name — show USD (design) or linked account when present
        bind.payPalTV.text = GetSet.getPaypal_id().takeIf { !it.isNullOrEmpty() } ?: "USD"
        bind.binanceTV.text = GetSet.getBinance_address().takeIf { !it.isNullOrEmpty() } ?: "USD"
        bind.payoneerTV.text = GetSet.getIban_no().takeIf { !it.isNullOrEmpty() } ?: "USD"
    }

    @Suppress("DEPRECATION")
    private fun showProgress() {
        if (progressDialog == null) {
            progressDialog = ProgressDialog(this).apply {
                setMessage(getString(R.string.loading))
                setCancelable(false)
            }
        }
        progressDialog?.show()
    }

    private fun hideProgress() {
        try {
            progressDialog?.dismiss()
        } catch (_: Exception) {
        }
    }
}
