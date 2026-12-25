package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

/**
 * Response for POST /api/dm/updatestatus
 */
public class DmUpdateStatusResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("message")
    private String message;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }
}
