package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

/**
 * One inbox row from POST /api/dm/conversationlist.
 */
public class DmConversationItem {

    @SerializedName("conversation_id")
    private String conversationId;
    @SerializedName("receiver_id")
    private String receiverId;
    @SerializedName("receiver_name")
    private String receiverName;
    @SerializedName("receiver_username")
    private String receiverUsername;
    @SerializedName("receiver_image")
    private String receiverImage;
    @SerializedName("is_online")
    private Boolean isOnline;
    @SerializedName("unread_count")
    private Integer unreadCount;
    @SerializedName("is_muted")
    private Boolean isMuted;
    @SerializedName("is_pinned")
    private Boolean isPinned;
    @SerializedName("is_blocked")
    private Boolean isBlocked;
    @SerializedName("is_reported")
    private Boolean isReported;
    @SerializedName("last_message")
    private DmMessage lastMessage;
    @SerializedName("last_message_at")
    private String lastMessageAt;
    @SerializedName("followers_count")
    private Integer followersCount;
    @SerializedName("followings_count")
    private Integer followingsCount;

    public String getConversationId() {
        return conversationId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public String getReceiverImage() {
        return receiverImage;
    }

    public boolean isOnline() {
        return isOnline != null && isOnline;
    }

    public int getUnreadCount() {
        return unreadCount != null ? unreadCount : 0;
    }

    public boolean isMuted() {
        return isMuted != null && isMuted;
    }

    public boolean isPinned() {
        return isPinned != null && isPinned;
    }

    public boolean isBlocked() {
        return isBlocked != null && isBlocked;
    }

    public boolean isReported() {
        return isReported != null && isReported;
    }

    public DmMessage getLastMessage() {
        return lastMessage;
    }

    public String getLastMessageAt() {
        return lastMessageAt;
    }

    public Integer getFollowersCount() {
        return followersCount;
    }

    public Integer getFollowingsCount() {
        return followingsCount;
    }
}
