package com.app.model

import com.google.gson.annotations.SerializedName

data class NewFollowersRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("offset") val offset: Int,
    @SerializedName("limit") val limit: Int
)

data class NewFollowersResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("days") val days: Int? = null,
    @SerializedName("result") val result: List<NewFollower>? = null
)

data class NewFollower(
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("user_image") val userImage: String? = null,
    @SerializedName("followed_at") val followedAt: String? = null,
    @SerializedName("is_following_back") val isFollowingBack: Boolean? = false,
    @SerializedName("mutual_follow") val mutualFollow: Int? = 0,
    @SerializedName("deleted_status") val deletedStatus: Int? = 0
)
