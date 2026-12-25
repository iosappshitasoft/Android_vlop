package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

public class DmSendMessageResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("message")
    private DmMessage message;

    public String getStatus() {
        return status;
    }

    public DmMessage getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }
}
