package com.app.model;

import android.text.TextUtils;

import com.google.gson.JsonElement;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class VideoCommentResponse {

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("commentcount")
    @Expose
    private JsonElement commentcount;
    @SerializedName("reply_count")
    @Expose
    private JsonElement replyCount;
    @SerializedName("is_user_can_comment")
    @Expose
    private Boolean isUserCanComment;
    @SerializedName("result")
    @Expose
    private List<Result> result = null;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCommentcount() {
        return CommentActionResponse.parseCount(commentcount);
    }

    public String getCommentCountText() {
        return ApiCounts.text(commentcount);
    }

    public int getReplyCount() {
        return CommentActionResponse.parseCount(replyCount);
    }

    public String getReplyCountText() {
        return ApiCounts.text(replyCount);
    }

    public void setCommentcount(Integer commentcount) {
        this.commentcount = commentcount == null ? null : new com.google.gson.JsonPrimitive(commentcount);
    }

    public Boolean getIsUserCanComment() {
        return isUserCanComment;
    }

    public void setIsUserCanComment(Boolean isUserCanComment) {
        this.isUserCanComment = isUserCanComment;
    }

    public List<Result> getResult() {
        return result;
    }

    public void setResult(List<Result> result) {
        this.result = result;
    }

    public static class Result {

        @SerializedName("comment")
        @Expose
        private String comment;
        @SerializedName("comment_id")
        @Expose
        private String commentId;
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
        @SerializedName("tagged_user")
        @Expose
        private List<String> taggedUser = null;
        @SerializedName("user_id")
        @Expose
        private String userId;
        @SerializedName("user_image")
        @Expose
        private String userImage;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("age")
        @Expose
        private Integer age;
        @SerializedName("gender")
        @Expose
        private String gender;
        @SerializedName(value = "comment_posted_time", alternate = {"created_at", "posted_time", "timestamp"})
        @Expose
        private String commentPostedTime;
        @SerializedName("like_count")
        @Expose
        private String likeCount;
        @SerializedName("dislike_count")
        @Expose
        private String dislikeCount;
        @SerializedName("reply_count")
        @Expose
        private String replyCount;
        @SerializedName("is_liked")
        @Expose
        private boolean liked;
        @SerializedName("is_disliked")
        @Expose
        private boolean disliked;
        @SerializedName("is_edited")
        @Expose
        private boolean edited;
        @SerializedName("parent_id")
        @Expose
        private String parentId;
        @SerializedName("reply_to_id")
        @Expose
        private String replyToId;
        @SerializedName("reply_to_user_id")
        @Expose
        private String replyToUserId;
        @SerializedName("reply_to_name")
        @Expose
        private String replyToName;
        @SerializedName("creator")
        @Expose
        private boolean creator;
        @SerializedName(value = "is_pinned", alternate = {"pinned"})
        @Expose
        private boolean pinned;
        /** getcomment: whether current user already reported this comment */
        @SerializedName(value = "is_reported", alternate = {"isReported", "reported"})
        @Expose
        private boolean reported;
        @SerializedName("reactions")
        @Expose
        private List<CommentReaction> reactions;
        @SerializedName("reaction_total")
        @Expose
        private int reactionTotal;
        @SerializedName("my_reaction")
        @Expose
        private String myReaction;
        private transient boolean repliesExpanded;
        private transient boolean repliesLoading;
        private transient boolean previewLoaded;

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }

        public String getCommentId() {
            return commentId;
        }

        public void setCommentId(String commentId) {
            this.commentId = commentId;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public boolean isGif() {
            return type != null && type.equalsIgnoreCase("gif");
        }

        public String getGifUrl() {
            return gifUrl;
        }

        public void setGifUrl(String gifUrl) {
            this.gifUrl = gifUrl;
        }

        public Integer getHeight() {
            return height;
        }

        public void setHeight(Integer height) {
            this.height = height;
        }

        public Integer getWidth() {
            return width;
        }

        public void setWidth(Integer width) {
            this.width = width;
        }

        public List<String> getTaggedUser() {
            return taggedUser;
        }

        public void setTaggedUser(List<String> taggedUser) {
            this.taggedUser = taggedUser;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUserImage() {
            return userImage;
        }

        public void setUserImage(String userImage) {
            this.userImage = userImage;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public String getCommentPostedTime() {
            return commentPostedTime;
        }

        public void setCommentPostedTime(String commentPostedTime) {
            this.commentPostedTime = commentPostedTime;
        }

        public boolean isLiked() {
            return liked;
        }

        public void setLiked(boolean liked) {
            this.liked = liked;
        }

        public boolean isDisliked() {
            return disliked;
        }

        public void setDisliked(boolean disliked) {
            this.disliked = disliked;
        }

        public String getLikeCountText() {
            return ApiCounts.text(likeCount);
        }

        public int getLikeCount() {
            return ApiCounts.number(likeCount);
        }

        public void setLikeCount(int likeCount) {
            this.likeCount = String.valueOf(likeCount);
        }

        public void setLikeCount(String likeCount) {
            this.likeCount = likeCount;
        }

        public String getDislikeCountText() {
            return ApiCounts.text(dislikeCount);
        }

        public int getDislikeCount() {
            return ApiCounts.number(dislikeCount);
        }

        public void setDislikeCount(int dislikeCount) {
            this.dislikeCount = String.valueOf(dislikeCount);
        }

        public void setDislikeCount(String dislikeCount) {
            this.dislikeCount = dislikeCount;
        }

        public String getReplyCountText() {
            return ApiCounts.text(replyCount);
        }

        public int getReplyCount() {
            return ApiCounts.number(replyCount);
        }

        public void setReplyCount(int replyCount) {
            this.replyCount = String.valueOf(replyCount);
        }

        public void setReplyCount(String replyCount) {
            this.replyCount = replyCount;
        }

        public boolean isEdited() {
            return edited;
        }

        public void setEdited(boolean edited) {
            this.edited = edited;
        }

        public String getParentId() {
            return parentId;
        }

        public void setParentId(String parentId) {
            this.parentId = parentId;
        }

        public String getReplyToId() {
            return replyToId;
        }

        public void setReplyToId(String replyToId) {
            this.replyToId = replyToId;
        }

        public String getReplyToUserId() {
            return replyToUserId;
        }

        public void setReplyToUserId(String replyToUserId) {
            this.replyToUserId = replyToUserId;
        }

        public String getReplyToName() {
            return replyToName;
        }

        public void setReplyToName(String replyToName) {
            this.replyToName = replyToName;
        }

        public boolean isCreator() {
            return creator;
        }

        public void setCreator(boolean creator) {
            this.creator = creator;
        }

        public boolean isPinned() {
            return pinned;
        }

        public void setPinned(boolean pinned) {
            this.pinned = pinned;
        }

        public boolean isReported() {
            return reported;
        }

        public void setReported(boolean reported) {
            this.reported = reported;
        }

        public List<CommentReaction> getReactions() {
            return reactions;
        }

        public void setReactions(List<CommentReaction> reactions) {
            this.reactions = reactions;
        }

        public int getReactionTotal() {
            return reactionTotal;
        }

        public void setReactionTotal(int reactionTotal) {
            this.reactionTotal = reactionTotal;
        }

        public String getMyReaction() {
            return myReaction;
        }

        public void setMyReaction(String myReaction) {
            this.myReaction = myReaction;
        }

        public boolean isReply() {
            return !TextUtils.isEmpty(parentId);
        }

        public boolean isRepliesExpanded() {
            return repliesExpanded;
        }

        public void setRepliesExpanded(boolean repliesExpanded) {
            this.repliesExpanded = repliesExpanded;
        }

        public boolean isRepliesLoading() {
            return repliesLoading;
        }

        public void setRepliesLoading(boolean repliesLoading) {
            this.repliesLoading = repliesLoading;
        }

        public boolean isPreviewLoaded() {
            return previewLoaded;
        }

        public void setPreviewLoaded(boolean previewLoaded) {
            this.previewLoaded = previewLoaded;
        }

    }

}
