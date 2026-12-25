package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

public class DmConversationResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("conversation")
    private DmConversationItem conversation;

    public String getStatus() {
        return status;
    }

    public DmConversationItem getConversation() {
        return conversation;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }
}
