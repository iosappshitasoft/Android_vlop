package com.app.model.poll

import com.google.gson.annotations.SerializedName

data class CreatePollRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("stream_name") val streamName: String,
    @SerializedName("question") val question: String,
    @SerializedName("options") val options: List<String>,
    @SerializedName("ends_at") val endsAt: String? = null
)

data class DeletePollRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("poll_id") val pollId: String
)

data class EditPollRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("poll_id") val pollId: String,
    @SerializedName("question") val question: String? = null,
    @SerializedName("options") val options: List<String>? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("ends_at") val endsAt: String? = null
)

data class PollApiResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("result") val result: PollResult? = null,
    @SerializedName("action") val action: String? = null
)

/** pollresults returns result as an array */
data class PollResultsResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("result") val result: List<PollResult>? = null
)

data class PollResultsRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("poll_id") val pollId: String? = null,
    @SerializedName("stream_name") val streamName: String? = null
)

data class VotePollRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("poll_id") val pollId: String,
    /** Required to cast / change vote. Omitted when [action] is "cancel". */
    @SerializedName("option_id") val optionId: String? = null,
    /** Pass "cancel" to remove the user's vote. Null for normal vote. */
    @SerializedName("action") val action: String? = null
)

data class PollResult(
    @SerializedName("poll_id") val pollId: String? = null,
    @SerializedName("stream_name") val streamName: String? = null,
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("question") val question: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("ends_at") val endsAt: String? = null,
    @SerializedName("is_ended") val isEnded: Boolean? = null,
    @SerializedName("total_votes") val totalVotes: Int? = null,
    @SerializedName("has_voted") val hasVoted: Boolean? = null,
    @SerializedName("my_option_id") val myOptionId: String? = null,
    @SerializedName("options") val options: List<PollOption>? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class PollOption(
    @SerializedName("option_id") val optionId: String? = null,
    @SerializedName("text") val text: String? = null,
    @SerializedName("votes") val votes: Int? = null,
    @SerializedName("percent") val percent: Int? = null
)
