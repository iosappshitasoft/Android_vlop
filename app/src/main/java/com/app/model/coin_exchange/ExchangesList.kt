package com.app.model.coin_exchange

import com.google.gson.annotations.SerializedName

data class ExchangesList(
    @SerializedName("package_id") var packageId: Int? = null,
    @SerializedName("gem_count") var gemCount: Double? = null,
    @SerializedName("commission_gems") var commissionGems: Double? = null,
    /** Primary field from coinexchange packages */
    @SerializedName("coins") var coins: Double? = null,
    /** Legacy field */
    @SerializedName("coin_count") var coinCount: Double? = null,
    @SerializedName("amount") var amount: Double? = null,
    @SerializedName("is_valid") var isValid: Boolean? = true,
    var isSelected: Boolean = false
) {
    /** Prefer `coins`, fall back to legacy `coin_count`. */
    fun displayCoins(): Double = coins ?: coinCount ?: 0.0

    fun displayAmount(): String {
        val value = amount ?: return "0"
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", value)
        }
    }

    /** null/true = selectable; false = disabled (greyed). */
    fun isPackageValid(): Boolean = isValid != false
}
