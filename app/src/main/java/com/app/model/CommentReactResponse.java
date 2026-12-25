package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Response for POST /chats/reactcomment */
public class CommentReactResponse {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("comment_id")
    @Expose
    private String commentId;

    @SerializedName("action")
    @Expose
    private String action;

    @SerializedName("my_reaction")
    @Expose
    private String myReaction;

    @SerializedName("reactions")
    @Expose
    private List<CommentReaction> reactions;

    @SerializedName("reaction_total")
    @Expose
    private int reactionTotal;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getCommentId() {
        return commentId;
    }

    public String getAction() {
        return action;
    }

    public String getMyReaction() {
        return myReaction;
    }

    public List<CommentReaction> getReactions() {
        return reactions;
    }

    public int getReactionTotal() {
        return reactionTotal;
    }
}
