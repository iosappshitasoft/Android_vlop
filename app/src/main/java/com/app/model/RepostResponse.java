package com.app.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RepostResponse {

    private String status;
    private String message;
    @SerializedName(value = "reposted_count", alternate = {"repost_count"})
    private JsonElement repost_count;
    private List<RepostData> repost_data;

    public String getRepost_count() {
        if (repost_count == null || repost_count.isJsonNull() || !repost_count.isJsonPrimitive()) {
            return "0";
        }
        try {
            if (repost_count.getAsJsonPrimitive().isNumber()) {
                return String.valueOf(repost_count.getAsInt());
            }
            String value = repost_count.getAsString();
            return value == null || value.trim().isEmpty() ? "0" : value;
        } catch (Exception ignored) {
            return "0";
        }
    }

    public void setRepost_count(String repost_count) {
        this.repost_count = repost_count == null ? null : new JsonPrimitive(repost_count);
    }

    public String getStatus() { return status; }
    public String getMessage() { return message; }

    // existing method (your JSON maps to this)
    public List<RepostData> getRepost_data() { return repost_data; }

    // convenience camelCase getter — use this in your UI code to avoid the underscore name
    public List<RepostData> getRepostData() { return repost_data; }

    public static class RepostData {
        @SerializedName(value = "repost_id", alternate = {"repostId", "id"})
        private String repost_id;
        @SerializedName(value = "user_id", alternate = {"userId", "userid"})
        private String user_id;
        @SerializedName(value = "user_image", alternate = {"userImage", "profile_image"})
        private String user_image;
        @SerializedName(value = "display_name", alternate = {"displayName", "name"})
        private String display_name;
        private String description;

        public String getRepost_id() { return repost_id; }
        public String getUser_id() { return user_id; }
        public String getUser_image() { return user_image; }
        public String getDisplay_name() { return display_name; }
        public String getDescription() { return description; }

        // convenience camelCase getters (optional)
        public String getRepostId() { return repost_id; }
        public String getUserId() { return user_id; }
        public String getUserImage() { return user_image; }
        public String getDisplayName() { return display_name; }
    }
}
