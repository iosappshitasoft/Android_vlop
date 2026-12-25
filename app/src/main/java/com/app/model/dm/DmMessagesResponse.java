package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DmMessagesResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("opposite_user")
    private DmOppositeUser oppositeUser;
    @SerializedName("result")
    private List<DmMessage> result;
    /** true → current user blocked the peer */
    @SerializedName("is_blocked")
    private Boolean isBlocked;
    /** true → peer blocked the current user */
    @SerializedName("blocked_by_peer")
    private Boolean blockedByPeer;

    public String getStatus() {
        return status;
    }

    public DmOppositeUser getOppositeUser() {
        return oppositeUser;
    }

    public List<DmMessage> getResult() {
        return result;
    }

    public boolean isBlocked() {
        return isBlocked != null && isBlocked;
    }

    public boolean isBlockedByPeer() {
        return blockedByPeer != null && blockedByPeer;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }
}
