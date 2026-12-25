package com.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class RepostListResponse {

    private String status;
    private String message;
    @SerializedName(value = "count", alternate = {"repost_count", "reposted_count"})
    private String count;
    @SerializedName(value = "publisher_following_repost_count",
            alternate = {"follow_count", "following_count", "followed_count"})
    private String publisherFollowingRepostCount;
    @SerializedName(value = "result", alternate = {"repost_data"})
    private List<Result> result;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getCountText() {
        return ApiCounts.text(count);
    }

    public int getCount() {
        return ApiCounts.number(count);
    }

    public String getFollowCountText() {
        return ApiCounts.text(publisherFollowingRepostCount);
    }

    public int getFollowCount() {
        return ApiCounts.number(publisherFollowingRepostCount);
    }

    public int getPublisherFollowingRepostCount() {
        return ApiCounts.number(publisherFollowingRepostCount);
    }

    public List<Result> getResult() {
        return result;
    }

    public static class Result {
        @SerializedName("repost_id")
        private String repostId;
        @SerializedName("user_id")
        private String userId;
        @SerializedName("user_name")
        private String userName;
        @SerializedName("name")
        private String name;
        @SerializedName(value = "profile_image", alternate = {"user_image"})
        private String profileImage;
        @SerializedName(value = "display_name", alternate = {"displayname"})
        private String displayName;
        private String description;
        @SerializedName(value = "comment_count", alternate = {"comments_count"})
        private String commentCount;
        @SerializedName("comments")
        private List<VideoCommentResponse.Result> comments;
        @SerializedName(value = "created_at", alternate = {"posted_time", "repost_time", "timestamp"})
        private String createdAt;
        @SerializedName(value = "is_liked", alternate = {"liked"})
        private Boolean liked;
        @SerializedName(value = "like_count", alternate = {"likes_count", "likes"})
        private String likeCount;
        @SerializedName(value = "comment_id", alternate = {"root_comment_id"})
        private String commentId;

        public String getRepostId() {
            return repostId;
        }

        public String getUserId() {
            return userId;
        }

        public String getUserName() {
            return userName;
        }

        public String getName() {
            return name;
        }

        public String getProfileImage() {
            return profileImage;
        }

        public String getDescription() {
            return description;
        }

        public String getCommentCountText() {
            return ApiCounts.text(commentCount);
        }

        public int getCommentCount() {
            return ApiCounts.number(commentCount);
        }

        public List<VideoCommentResponse.Result> getComments() {
            return comments != null ? comments : new ArrayList<>();
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public boolean isLiked() {
            return liked != null && liked;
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

        public String getCommentId() {
            return commentId;
        }

        public String getDisplayName() {
            if (displayName != null && !displayName.trim().isEmpty()) {
                return displayName;
            }
            if (name != null && !name.trim().isEmpty()) {
                return name;
            }
            return userName;
        }
    }
}
