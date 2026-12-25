package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

/**
 * Peer profile from POST /api/dm/getmessages {@code opposite_user}.
 */
public class DmOppositeUser {

    @SerializedName("user_id")
    private String userId;
    @SerializedName("username")
    private String username;
    @SerializedName("name")
    private String name;
    @SerializedName("profile_image")
    private String profileImage;
    @SerializedName("followers_count")
    private Integer followersCount;
    @SerializedName("followings_count")
    private Integer followingsCount;

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public Integer getFollowersCount() {
        return followersCount;
    }

    public Integer getFollowingsCount() {
        return followingsCount;
    }
}
