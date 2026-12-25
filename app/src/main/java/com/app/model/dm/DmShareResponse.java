package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Response for POST /api/dm/share
 */
public class DmShareResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("sent")
    private List<SentItem> sent;
    @SerializedName("failed")
    private List<FailedItem> failed;
    @SerializedName("message")
    private String message;

    public String getStatus() {
        return status;
    }

    public List<SentItem> getSent() {
        return sent;
    }

    public List<FailedItem> getFailed() {
        return failed;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }

    public static class SentItem {
        @SerializedName("receiver_id")
        private String receiverId;
        @SerializedName("conversation_id")
        private String conversationId;
        @SerializedName("message_id")
        private String messageId;
        @SerializedName("ok")
        private Boolean ok;

        public String getReceiverId() {
            return receiverId;
        }

        public String getConversationId() {
            return conversationId;
        }

        public String getMessageId() {
            return messageId;
        }

        public boolean isOk() {
            return ok == null || ok;
        }
    }

    public static class FailedItem {
        @SerializedName("receiver_id")
        private String receiverId;
        @SerializedName("message")
        private String message;

        public String getReceiverId() {
            return receiverId;
        }

        public String getMessage() {
            return message;
        }
    }
}
