package com.app.model;

import com.google.gson.annotations.SerializedName;

public class NotificationSettingsRequest {

    @SerializedName("user_id")
    private String userId;

    @SerializedName("follower_id")
    private String followerId;

    @SerializedName("type")
    private String type;

    /** 0 = None, 1 = All, 2 = Personalised */
    @SerializedName("status")
    private int status;

    public NotificationSettingsRequest(String userId, String followerId, String type, int status) {
        this.userId = userId;
        this.followerId = followerId;
        this.type = type;
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFollowerId() {
        return followerId;
    }

    public void setFollowerId(String followerId) {
        this.followerId = followerId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
