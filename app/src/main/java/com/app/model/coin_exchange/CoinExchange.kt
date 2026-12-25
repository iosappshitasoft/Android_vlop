package com.app.model.coin_exchange

import com.google.gson.annotations.SerializedName

data class CoinExchange(
    @SerializedName("status") var status: String? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("available_gift_earnings") var availableGiftEarnings: Double? = null,
    @SerializedName("coins_with_commission") var coinsWithCommission: Double? = null,
    @SerializedName("amount_with_commission") var amountWithCommission: Double? = null,
    @SerializedName("commission_percent") var commissionPercent: Double? = null,
    @SerializedName("rate_gem") var rateGem: Double? = null,
    @SerializedName("rate_cash") var rateCash: Double? = null,
    @SerializedName("currency_symbol") var currencySymbol: String? = null,
    @SerializedName("minimum_cash_amount") var minimumCashAmount: Double? = null,
    @SerializedName("package_count") var packageCount: Int? = null,
    @SerializedName("exchanges_list") var exchangesList: ArrayList<ExchangesList> = arrayListOf(),
    @SerializedName("packages") var packages: ArrayList<ExchangesList> = arrayListOf(),
    @SerializedName("coins") var coinCount: String? = null,
    @SerializedName("amount") var amount: String? = null,
) {
    /** Prefer new `packages` field; fall back to legacy `exchanges_list`. */
    fun resolvedPackages(): List<ExchangesList> {
        return when {
            packages.isNotEmpty() -> packages
            exchangesList.isNotEmpty() -> exchangesList
            else -> emptyList()
        }
    }
}
