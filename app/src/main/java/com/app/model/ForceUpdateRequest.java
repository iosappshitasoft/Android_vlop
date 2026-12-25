package com.app.model;

import com.google.gson.annotations.SerializedName;

public class ForceUpdateRequest {

    @SerializedName("platform")
    private String platform;

    @SerializedName("version")
    private String version;

    public ForceUpdateRequest(String platform, String version) {
        this.platform = platform;
        this.version = version;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
