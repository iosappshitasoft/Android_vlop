package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

public class DmUploadFileResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("media_url")
    private String mediaUrl;
    @SerializedName("file_key")
    private String fileKey;

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public String getFileKey() {
        return fileKey;
    }
}
