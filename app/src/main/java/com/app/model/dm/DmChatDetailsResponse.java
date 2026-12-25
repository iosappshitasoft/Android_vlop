package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

/**
 * Response for POST /api/dm/chatdetails
 * <pre>
 * {
 *   "status": "true",
 *   "opposite_user": { ... },
 *   "is_muted": true,
 *   "is_pinned": true,
 *   "is_blocked": false,
 *   "blocked_by_peer": false,
 *   "is_reported": false
 * }
 * </pre>
 */
public class DmChatDetailsResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("opposite_user")
    private DmOppositeUser oppositeUser;

    @SerializedName("is_muted")
    private Boolean isMuted;

    @SerializedName("is_pinned")
    private Boolean isPinned;

    @SerializedName("is_blocked")
    private Boolean isBlocked;

    @SerializedName("blocked_by_peer")
    private Boolean blockedByPeer;

    @SerializedName("is_reported")
    private Boolean isReported;

    public String getStatus() {
        return status;
    }

    public DmOppositeUser getOppositeUser() {
        return oppositeUser;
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

    public boolean isBlockedByPeer() {
        return blockedByPeer != null && blockedByPeer;
    }

    public boolean isReported() {
        return isReported != null && isReported;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }
}
