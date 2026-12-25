package com.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** activities/updatewatchvideo — skipped_ids is an array (not a string). */
public class UpdateWatchVideoResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("requested")
    private Integer requested;

    @SerializedName("marked")
    private Integer marked;

    @SerializedName("created")
    private Integer created;

    @SerializedName("already")
    private Integer already;

    @SerializedName("skipped")
    private Integer skipped;

    @SerializedName("skipped_ids")
    private List<String> skippedIds;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getSkippedIds() {
        return skippedIds;
    }
}
