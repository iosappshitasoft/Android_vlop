package com.app.model.music

import com.google.gson.annotations.SerializedName

data class MusicLibraryRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("collection_id") val collectionId: String,
    @SerializedName("offset") val offset: Int = 0,
    @SerializedName("limit") val limit: Int = 20
)

data class MusicSearchRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("term") val term: String,
    @SerializedName("offset") val offset: Int = 0,
    @SerializedName("limit") val limit: Int = 20
)

data class MusicPreviewRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("track_id") val trackId: String
)

data class MusicSelectRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("track_id") val trackId: String,
    @SerializedName("int_title") val intTitle: String? = null,
    @SerializedName("int_icon") val intIcon: String? = null
)

data class MusicLibraryResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("collection_id") val collectionId: String? = null,
    @SerializedName("sounds") val sounds: List<MusicTrack>? = null
)

data class MusicTrack(
    @SerializedName("source") val source: String? = null,
    @SerializedName("track_id") val trackId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("artists") val artists: List<String>? = null,
    @SerializedName("duration") val duration: Int? = 0,
    @SerializedName("cover_image") val coverImage: String? = null
) {
    fun artistsText(): String = artists?.joinToString(", ").orEmpty()

    fun durationText(): String {
        val sec = duration ?: 0
        val m = sec / 60
        val s = sec % 60
        // Always Western digits (0-9), never Arabic-Indic ٠-٩
        return String.format(java.util.Locale.US, "%d:%02d", m, s)
    }
}

data class MusicPreviewResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("track_id") val trackId: String? = null,
    @SerializedName("preview_url") val previewUrl: String? = null
)

data class MusicSelectResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("sound_id") val soundId: String? = null,
    @SerializedName("sound_url") val soundUrl: String? = null,
    @SerializedName("track_id") val trackId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("artists") val artists: List<String>? = null,
    @SerializedName("duration") val duration: Int? = 0,
    @SerializedName("cover_image") val coverImage: String? = null,
    @SerializedName("source") val source: String? = null,
    @SerializedName("interest_id") val interestId: String? = null,
    @SerializedName("int_title") val intTitle: String? = null,
    @SerializedName("int_icon") val intIcon: String? = null
)
