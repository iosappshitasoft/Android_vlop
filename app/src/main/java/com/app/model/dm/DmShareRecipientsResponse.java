package com.app.model.dm;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Response for POST /api/dm/sharerecipients.
 * Field names may be refined once the final payload is confirmed.
 */
public class DmShareRecipientsResponse {

    @SerializedName("status")
    private String status;

    @SerializedName(value = "result", alternate = {"recipients", "users", "data"})
    private List<Recipient> result;

    public String getStatus() {
        return status;
    }

    public List<Recipient> getResult() {
        return result;
    }

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status);
    }

    public static class Recipient {
        @SerializedName(value = "user_id", alternate = {"receiver_id", "id", "_id"})
        private String userId;

        @SerializedName(value = "name", alternate = {"receiver_name", "user_name"})
        private String name;

        @SerializedName(value = "username", alternate = {"receiver_username", "user_name_id"})
        private String username;

        @SerializedName(value = "profile_image", alternate = {"receiver_image", "user_image", "image"})
        private String profileImage;

        @SerializedName("conversation_id")
        private String conversationId;

        public String getUserId() {
            return userId;
        }

        public String getName() {
            return name;
        }

        public String getUsername() {
            return username;
        }

        public String getProfileImage() {
            return profileImage;
        }

        public String getConversationId() {
            return conversationId;
        }
    }
}
