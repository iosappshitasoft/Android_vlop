package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PinVideoResponse {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("is_pinned")
    @Expose
    private Boolean isPinned;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public boolean isPinned() {
        return isPinned != null && isPinned;
    }

    public void setPinned(Boolean pinned) {
        isPinned = pinned;
    }
}
