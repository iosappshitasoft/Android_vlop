package com.app.model.music

import com.google.gson.annotations.SerializedName

data class MusicCategoryResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("offset") val offset: Int? = 0,
    @SerializedName("limit") val limit: Int? = 0,
    @SerializedName("categories") val categories: List<MusicCategory>? = null
)

data class MusicCategory(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("cover_image") val coverImage: String? = null
)
