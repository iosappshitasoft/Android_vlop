package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

public class DmUploadUrlResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("upload_mode")
    private String uploadMode;
    @SerializedName("upload_url")
    private String uploadUrl;
    @SerializedName("file_key")
    private String fileKey;
    @SerializedName("media_url")
    private String mediaUrl;
    @SerializedName("type")
    private String type;
    @SerializedName("mime")
    private String mime;

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }

    public String getUploadMode() {
        return uploadMode;
    }

    public String getUploadUrl() {
        return uploadUrl;
    }

    public String getFileKey() {
        return fileKey;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public String getType() {
        return type;
    }

    public String getMime() {
        return mime;
    }

    public boolean isPresigned() {
        return "presigned".equalsIgnoreCase(uploadMode);
    }

    public boolean isDirect() {
        return "direct".equalsIgnoreCase(uploadMode);
    }
}
