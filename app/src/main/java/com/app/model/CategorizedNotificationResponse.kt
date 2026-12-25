package com.app.model

import com.google.gson.annotations.SerializedName

data class CategorizeNotificationsRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("type") val type: String,
    @SerializedName("offset") val offset: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("language_code") val languageCode: String
)

data class CategorizedNotificationResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("result") val result: List<CategorizedNotification>? = null
)

data class CategorizedNotification(
    @SerializedName("type") val type: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("users") val users: List<CategorizedNotificationUser>? = null,
    @SerializedName("others_count") val othersCount: Int? = null,
    @SerializedName("total_count") val totalCount: Int? = null,
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("video_thumbnail") val videoThumbnail: String? = null,
    @SerializedName("video_description") val videoDescription: String? = null,
    @SerializedName("time") val time: String? = null,
    @SerializedName("window_start") val windowStart: String? = null
)

data class CategorizedNotificationUser(
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("user_image") val userImage: String? = null,
    @SerializedName("deleted_status") val deletedStatus: Int? = 0
)
