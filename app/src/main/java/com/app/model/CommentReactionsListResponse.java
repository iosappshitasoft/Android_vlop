package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Response for POST /chats/commentreactions */
public class CommentReactionsListResponse {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("comment_id")
    @Expose
    private String commentId;

    @SerializedName("reactions")
    @Expose
    private List<CommentReaction> reactions;

    @SerializedName("reaction_total")
    @Expose
    private int reactionTotal;

    @SerializedName("total")
    @Expose
    private int total;

    @SerializedName("result")
    @Expose
    private List<Reactor> result;

    public String getStatus() {
        return status;
    }

    public String getCommentId() {
        return commentId;
    }

    public List<CommentReaction> getReactions() {
        return reactions;
    }

    public int getReactionTotal() {
        return reactionTotal;
    }

    public int getTotal() {
        return total;
    }

    public List<Reactor> getResult() {
        return result;
    }

    public static class Reactor {
        @SerializedName("user_id")
        @Expose
        private String userId;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("user_name")
        @Expose
        private String userName;
        @SerializedName("user_image")
        @Expose
        private String userImage;
        @SerializedName("age")
        @Expose
        private Integer age;
        @SerializedName("gender")
        @Expose
        private String gender;
        @SerializedName("reaction")
        @Expose
        private String reaction;
        @SerializedName("reacted_at")
        @Expose
        private String reactedAt;

        public String getUserId() {
            return userId;
        }

        public String getName() {
            return name;
        }

        public String getUserName() {
            return userName;
        }

        public String getUserImage() {
            return userImage;
        }

        public String getReaction() {
            return reaction;
        }

        public String getReactedAt() {
            return reactedAt;
        }
    }
}
