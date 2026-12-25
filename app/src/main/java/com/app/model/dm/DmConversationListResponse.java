package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DmConversationListResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("result")
    private List<DmConversationItem> result;

    public String getStatus() {
        return status;
    }

    public List<DmConversationItem> getResult() {
        return result;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }
}
