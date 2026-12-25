package com.app.model

import com.google.gson.annotations.SerializedName

data class GiftConversionPreviewResponse(
    @SerializedName("status") var status: String? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("gem_count") var gemCount: Double? = null,
    @SerializedName("amount") var amount: Double? = null,
    @SerializedName("converted_gems") var convertedGems: Double? = null,
    @SerializedName("commission_percent") var commissionPercent: Double? = null,
    @SerializedName("rate_gem") var rateGem: Double? = null,
    @SerializedName("rate_cash") var rateCash: Double? = null,
    @SerializedName("currency_symbol") var currencySymbol: String? = null,
    @SerializedName("minimum_gem_count") var minimumGemCount: Double? = null,
    @SerializedName("minimum_cash_amount") var minimumCashAmount: Double? = null,
    @SerializedName("is_valid") var isValid: Boolean? = null,
    @SerializedName("valid_gem_count") var validGemCount: Double? = null,
    @SerializedName("valid_amount") var validAmount: Double? = null,
    @SerializedName("available_gift_earnings") var availableGiftEarnings: Double? = null,
    @SerializedName("coins") var coins: Double? = null,
    @SerializedName("coins_with_commission") var coinsWithCommission: Double? = null,
    @SerializedName("amount_with_commission") var amountWithCommission: Double? = null,
)
