package com.app.model;

import com.google.gson.annotations.SerializedName;

public class ForceUpdateResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("force_update")
    private Boolean forceUpdate;

    @SerializedName("platform")
    private String platform;

    @SerializedName("app_version")
    private String appVersion;

    @SerializedName("required_version")
    private String requiredVersion;

    @SerializedName("message")
    private String message;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getForceUpdate() {
        return forceUpdate;
    }

    public boolean isForceUpdate() {
        return forceUpdate != null && forceUpdate;
    }

    public void setForceUpdate(Boolean forceUpdate) {
        this.forceUpdate = forceUpdate;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getRequiredVersion() {
        return requiredVersion;
    }

    public void setRequiredVersion(String requiredVersion) {
        this.requiredVersion = requiredVersion;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
