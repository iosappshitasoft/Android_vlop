package com.app.model.ranking

import com.google.gson.annotations.SerializedName

data class RankingRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("type") val type: String,
    @SerializedName("limit") val limit: Int? = 50,
    @SerializedName("days") val days: Int? = null
)

data class RankingResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("list_type") val listType: String? = null,
    @SerializedName("remaining_next_rounded_time") val remainingNextRoundedTime: Long? = null,
    @SerializedName("my_rank") val myRank: Int? = null,
    @SerializedName("my_total_coins") val myTotalCoins: Long? = null,
    @SerializedName("my_gift_count") val myGiftCount: Int? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("result") val result: List<RankingUser>? = null
)

data class RankingUser(
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("user_username") val userUsername: String? = null,
    @SerializedName("user_image") val userImage: String? = null,
    @SerializedName("user_rank") val userRank: Int? = null,
    @SerializedName("total_coins") val totalCoins: Long? = null,
    @SerializedName("gift_count") val giftCount: Int? = null,
    @SerializedName("last_gifted_at") val lastGiftedAt: String? = null
)
