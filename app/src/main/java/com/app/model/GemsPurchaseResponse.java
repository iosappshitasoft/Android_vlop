package com.app.model;

import com.google.gson.annotations.SerializedName;

public class GemsPurchaseResponse {

    /** API may return number (3221) or string — keep as Number-friendly Double. */
    @SerializedName("available_gems")
    private Double availableGems;
    @SerializedName("status")
    private String status;
    @SerializedName("user_id")
    private String userId;
    @SerializedName("message")
    private String message;

    public String getAvailableGems() {
        return availableGems != null ? String.valueOf(availableGems.longValue()) : "0";
    }

    public void setAvailableGems(Double availableGems) {
        this.availableGems = availableGems;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
