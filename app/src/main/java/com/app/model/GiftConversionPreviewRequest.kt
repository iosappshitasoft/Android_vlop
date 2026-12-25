package com.app.model

import com.google.gson.annotations.SerializedName

/** POST activities/giftconversionpreview — { user_id, gem_count } or { user_id, amount } */
data class GiftConversionPreviewRequest(
    @SerializedName("user_id") var userId: String? = null,
    @SerializedName("gem_count") var gemCount: Int? = null,
    @SerializedName("amount") var amount: Double? = null,
)
