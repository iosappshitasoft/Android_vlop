package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

/**
 * Single DM message object from /api/dm/getmessages, sendmessage, and socket payloads.
 */
public class DmMessage {

    @SerializedName("message_id")
    private String messageId;
    @SerializedName("conversation_id")
    private String conversationId;
    @SerializedName("sender_id")
    private String senderId;
    @SerializedName("receiver_id")
    private String receiverId;
    @SerializedName("is_sender")
    private Boolean isSender;
    @SerializedName("type")
    private String type;
    @SerializedName("text")
    private String text;
    @SerializedName("media_url")
    private String mediaUrl;
    @SerializedName("status")
    private String status;
    @SerializedName("created_at")
    private String createdAt;

    public String getMessageId() {
        return messageId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public Boolean getIsSender() {
        return isSender;
    }

    public boolean isSender() {
        return isSender != null && isSender;
    }

    public String getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public void setIsSender(Boolean isSender) {
        this.isSender = isSender;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
