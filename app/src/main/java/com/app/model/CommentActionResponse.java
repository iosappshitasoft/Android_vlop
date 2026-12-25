package com.app.model;

import com.google.gson.JsonElement;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CommentActionResponse {

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("commentcount")
    @Expose
    private JsonElement commentcount;
    @SerializedName("comment_id")
    @Expose
    private String commentId;
    @SerializedName("parent_id")
    @Expose
    private String parentId;
    @SerializedName("comment")
    @Expose
    private String comment;
    @SerializedName("type")
    @Expose
    private String type;
    @SerializedName("gif_url")
    @Expose
    private String gifUrl;
    @SerializedName("height")
    @Expose
    private Integer height;
    @SerializedName("width")
    @Expose
    private Integer width;
    @SerializedName("is_edited")
    @Expose
    private Boolean isEdited;
    @SerializedName("like_count")
    @Expose
    private JsonElement likeCount;
    @SerializedName("dislike_count")
    @Expose
    private JsonElement dislikeCount;
    @SerializedName("is_liked")
    @Expose
    private Boolean isLiked;
    @SerializedName("is_disliked")
    @Expose
    private Boolean isDisliked;
    @SerializedName("reply_count")
    @Expose
    private JsonElement replyCount;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getCommentId() {
        return commentId;
    }

    public String getParentId() {
        return parentId;
    }

    public String getComment() {
        return comment;
    }

    public String getType() {
        return type;
    }

    public String getGifUrl() {
        return gifUrl;
    }

    public Integer getHeight() {
        return height;
    }

    public Integer getWidth() {
        return width;
    }

    public Boolean getIsEdited() {
        return isEdited;
    }

    public Boolean getIsLiked() {
        return isLiked;
    }

    public boolean isLiked() {
        return isLiked != null && isLiked;
    }

    public Boolean getIsDisliked() {
        return isDisliked;
    }

    public boolean isDisliked() {
        return isDisliked != null && isDisliked;
    }

    public int getCommentCount() {
        return parseCount(commentcount);
    }

    public String getCommentCountText() {
        return ApiCounts.text(commentcount);
    }

    public int getLikeCount() {
        return parseCount(likeCount);
    }

    public String getLikeCountText() {
        return ApiCounts.text(likeCount);
    }

    public int getDislikeCount() {
        return parseCount(dislikeCount);
    }

    public String getDislikeCountText() {
        return ApiCounts.text(dislikeCount);
    }

    public int getReplyCount() {
        return parseCount(replyCount);
    }

    public String getReplyCountText() {
        return ApiCounts.text(replyCount);
    }

    public static int parseCount(JsonElement element) {
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) return 0;
        try {
            if (element.getAsJsonPrimitive().isNumber()) return element.getAsInt();
            return Integer.parseInt(element.getAsString());
        } catch (Exception ignored) {
            return 0;
        }
    }
}
