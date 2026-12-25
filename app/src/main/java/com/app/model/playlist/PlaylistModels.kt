package com.app.model.playlist

import com.google.gson.annotations.SerializedName

data class CreatePlaylistRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("name") val name: String
)

data class EditPlaylistRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("playlist_id") val playlistId: String,
    @SerializedName("name") val name: String
)

data class GetPlaylistVideosRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("offset") val offset: Int = 0,
    @SerializedName("limit") val limit: Int = 30
)

data class AddPlaylistVideosRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("playlist_id") val playlistId: String,
    @SerializedName("video_id") val videoIds: List<String>
)

data class DeletePlaylistVideosRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("playlist_id") val playlistId: String,
    @SerializedName("video_id") val videoIds: List<String>
)

data class DeletePlaylistRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("playlist_id") val playlistId: String
)

data class PlaylistApiResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("result") val result: PlaylistResult? = null
)

data class PlaylistVideosResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("count") val count: Int? = null,
    @SerializedName("result") val result: List<PlaylistVideoItem>? = null
)

data class PlaylistResult(
    @SerializedName("playlist_id") val playlistId: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("video_ids") val videoIds: List<String>? = null
)

data class PlaylistVideoItem(
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("playback_url") val playbackUrl: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class GetAllPlaylistsRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("offset") val offset: Int = 0,
    @SerializedName("limit") val limit: Int = 30
)

data class GetAllPlaylistsResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("count") val count: Int? = null,
    @SerializedName("result") val result: List<PlaylistListItem>? = null
)

data class PlaylistListItem(
    @SerializedName("playlist_id") val playlistId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("video_count") val videoCount: Int? = null,
    @SerializedName("cover_image") val coverImage: String? = null
) : java.io.Serializable

/** Videos inside one playlist (getplaylistvideos). */
data class GetPlaylistDetailRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("playlist_id") val playlistId: String,
    @SerializedName("offset") val offset: Int = 0,
    @SerializedName("limit") val limit: Int = 30
)

data class GetPlaylistDetailResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("playlist_id") val playlistId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("count") val count: Int? = null,
    @SerializedName("result") val result: List<PlaylistDetailVideo>? = null
)

data class PlaylistDetailVideo(
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("playback_duration") val playbackDuration: String? = null,
    @SerializedName("playback_url") val playbackUrl: String? = null,
    @SerializedName("views") val views: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
