package com.app.alhawanajd

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.app.alhawanajd.databinding.BtmsheetCustomExchangeBinding
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.GiftConversionPreviewRequest
import com.app.model.GiftConversionPreviewResponse
import com.app.model.ProfileResponse
import com.app.utils.Constants
import com.app.utils.Util
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

fun interface OnExchangeClickListener {
    fun onExchange(coins: String, amount: String)
}

class BtmsheetCustomExchange(
    @get:JvmName("getAdapterContext") val appContext: Context,
    val from: String,
    val profile: ProfileResponse?,
    /** amount_with_commission display e.g. "$7.20" → rewardsTV %1$s */
    private val rewardsAmountLabel: String,
    /** coins_with_commission e.g. "600" → rewardsTV %2$s */
    private val rewardsCoinsLabel: String,
    val onBtnExchangeClicked: OnExchangeClickListener
) : BottomSheetDialogFragment() {

    private lateinit var api: ApiInterface
    private var conversionJob: Job? = null
    private var previewCall: Call<GiftConversionPreviewResponse>? = null
    private var inputText: StringBuilder = StringBuilder()
    private lateinit var bind: BtmsheetCustomExchangeBinding

    companion object {
        private const val TAG = "BtmsheetCustomExchange"
        private const val PREVIEW_DEBOUNCE_MS = 400L
        lateinit var dialog: BtmsheetCustomExchange

        @JvmStatic
        @JvmOverloads
        fun getInstance(
            context: Context,
            fm: FragmentManager,
            from: String,
            profile: ProfileResponse?,
            rewardsAmountLabel: String = "",
            rewardsCoinsLabel: String = "0",
            onBtnExchangeClicked: OnExchangeClickListener
        ): BtmsheetCustomExchange {
            dialog = BtmsheetCustomExchange(
                context,
                from,
                profile,
                rewardsAmountLabel,
                rewardsCoinsLabel,
                onBtnExchangeClicked
            )
            if (!dialog.isVisible) {
                dialog.show(fm, TAG)
            }
            return dialog
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AddSoundsBottomDialog)
    }

    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            it.setBackgroundResource(android.R.color.transparent)
            if (it is ViewGroup) {
                it.clipChildren = false
                it.clipToPadding = false
            }
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = BtmsheetCustomExchangeBinding.inflate(layoutInflater)
        api = ApiClient.getClient().create(ApiInterface::class.java)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.e(TAG, "onViewCreated: ::::" + Gson().toJson(profile))
        bind.btnExchange.backgroundTintList =
            android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#40591F5B"))
        bind.btnExchange.isEnabled = false
        bind.totalPriceTV.text = "0"
        bind.inputTV.hint = "0"

        bind.numPad.btnClear.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        // From ExchangeCoins: amount_with_commission + coins_with_commission
        val amountText = rewardsAmountLabel.ifBlank {
            val symbol = profile?.moneyCurrencySymbol ?: "$"
            "$symbol${profile?.moneyPriceValue ?: 0}"
        }
        val coinsText = rewardsCoinsLabel.ifBlank {
            profile?.coin_count_for_exchange ?: "0"
        }
        bind.rewardsTV.text = getString(
            R.string.from_live_rewards_s_s_coins,
            amountText,
            coinsText
        )

        bind.closeBtn.setOnClickListener {
            App.preventMultipleClick(it)
            dismiss()
        }

        val numberButtons = mutableListOf(
            bind.numPad.btn0,
            bind.numPad.btn1,
            bind.numPad.btn2,
            bind.numPad.btn3,
            bind.numPad.btn4,
            bind.numPad.btn5,
            bind.numPad.btn6,
            bind.numPad.btn7,
            bind.numPad.btn8,
            bind.numPad.btn9,
        )
        if (from == "money") {
            bind.numPad.btnDot.visibility = View.VISIBLE
            numberButtons.add(bind.numPad.btnDot)
        } else {
            bind.numPad.btnDot.visibility = View.INVISIBLE
        }

        // No min/max restriction — accept any entered digits
        for (button in numberButtons) {
            button.setOnClickListener {
                val digit = button.text?.toString().orEmpty()
                if (digit == "." && inputText.contains(".")) {
                    return@setOnClickListener
                }
                if (digit == "." && inputText.isEmpty()) {
                    inputText.append("0.")
                } else {
                    inputText.append(digit)
                }
                bind.inputTV.text = inputText.toString()
                bind.inputTV.error = null
            }
        }

        bind.numPad.btnClear.setOnClickListener {
            if (inputText.isNotEmpty()) {
                cancelPreview()
                inputText.clear()
                bind.totalPriceTV.text = "0"
                bind.inputTV.text = inputText.toString()
                bind.inputTV.error = null
            }
        }

        bind.inputTV.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                try {
                    val inputStr = s.toString()
                    if (inputStr == ".") {
                        inputText.clear()
                        inputText.append("0.")
                        bind.inputTV.text = "0."
                        return
                    }
                    bind.inputTV.error = null
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) {
                    cancelPreview()
                    bind.btnExchange.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#40591F5B"))
                    bind.btnExchange.isEnabled = false
                    bind.totalPriceTV.text = "0"
                    bind.loadingOverlay.visibility = View.GONE
                } else {
                    bind.btnExchange.isEnabled = true
                    bind.btnExchange.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#73591F5B"))
                    schedulePreview()
                }
            }
        })

        bind.allTV.setOnClickListener {
            inputText.clear()
            if (from == "coins") {
                val coins = rewardsCoinsLabel.ifBlank {
                    Util.formatArToNumberForCrash(profile?.coin_count_for_exchange ?: "0")
                }
                inputText.append(Util.formatArToNumberForCrash(coins))
            } else {
                // Strip currency symbol from amount label for input
                val raw = rewardsAmountLabel.ifBlank {
                    profile?.coinexchange_cashamount ?: "0"
                }.replace(Regex("[^0-9.]"), "")
                inputText.append(raw.ifBlank { "0" })
            }
            bind.inputTV.text = inputText.toString()
        }

        bind.btnExchange.setOnClickListener {
            App.preventMultipleClick(it)
            onBtnExchangeClicked.onExchange(inputText.toString(), bind.totalPriceTV.text.toString())
            dismiss()
        }
    }

    private fun schedulePreview() {
        conversionJob?.cancel()
        conversionJob = lifecycleScope.launch {
            delay(PREVIEW_DEBOUNCE_MS)
            if (!isAdded) return@launch
            bind.loadingOverlay.visibility = View.VISIBLE
            hitGiftConversionPreview()
        }
    }

    private fun cancelPreview() {
        conversionJob?.cancel()
        conversionJob = null
        previewCall?.cancel()
        previewCall = null
        if (::bind.isInitialized) {
            bind.loadingOverlay.visibility = View.GONE
        }
    }

    /** POST /activities/giftconversionpreview — user_id + gem_count or amount */
    private fun hitGiftConversionPreview() {
        if (!NetworkReceiver.isConnected() || GetSet.getUserId().isNullOrEmpty()) {
            bind.loadingOverlay.visibility = View.GONE
            return
        }
        val raw = inputText.toString().trim()
        if (raw.isEmpty() || raw == ".") {
            bind.loadingOverlay.visibility = View.GONE
            return
        }

        val request = GiftConversionPreviewRequest(userId = GetSet.getUserId())
        if (from == "money") {
            val amount = raw.toDoubleOrNull()
            if (amount == null) {
                bind.loadingOverlay.visibility = View.GONE
                return
            }
            request.amount = amount
        } else {
            val gems = raw.toDoubleOrNull()?.toInt()
            if (gems == null) {
                bind.loadingOverlay.visibility = View.GONE
                return
            }
            request.gemCount = gems
        }

        previewCall?.cancel()
        Log.e(TAG, "giftconversionpreview params " + Gson().toJson(request))
        previewCall = api.giftConversionPreview(request)
        previewCall?.enqueue(object : Callback<GiftConversionPreviewResponse> {
            override fun onResponse(
                call: Call<GiftConversionPreviewResponse>,
                response: Response<GiftConversionPreviewResponse>
            ) {
                if (!isAdded || call.isCanceled) return
                bind.loadingOverlay.visibility = View.GONE
                if (!response.isSuccessful) return
                val res = response.body() ?: return
                Log.e(TAG, "onResponse: giftconversionpreview " + Gson().toJson(res))
                // Show converted_gems on totalPriceTV whenever present
                if (res.convertedGems != null
                    || Constants.TAG_TRUE.equals(res.status, ignoreCase = true)
                ) {
                    bind.totalPriceTV.text = resolvePreviewTotal(res)
                }
            }

            override fun onFailure(call: Call<GiftConversionPreviewResponse>, t: Throwable) {
                if (call.isCanceled || !isAdded) return
                Log.e(TAG, "onFailure: giftconversionpreview", t)
                bind.loadingOverlay.visibility = View.GONE
            }
        })
    }

    /** totalPriceTV → converted_gems (e.g. 6) */
    private fun resolvePreviewTotal(res: GiftConversionPreviewResponse): String {
        val gems = res.convertedGems
        if (gems != null) {
            return if (gems % 1.0 == 0.0) {
                gems.toInt().toString()
            } else {
                String.format(Locale.US, "%.2f", gems)
            }
        }
        val coins = res.coinsWithCommission ?: res.coins
        if (coins != null) {
            return if (coins % 1.0 == 0.0) {
                coins.toInt().toString()
            } else {
                String.format(Locale.US, "%.2f", coins)
            }
        }
        return "0"
    }

    override fun onDestroyView() {
        cancelPreview()
        super.onDestroyView()
    }
}
