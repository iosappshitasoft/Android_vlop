package com.app.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.hendraanggrian.appcompat.socialview.autocomplete.Mentionable;
//import com.hendraanggrian.appcompat.widget.Mentionable;


import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Created by hitasoft on 25/2/18.
 */

public class UserList {
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("result")
    @Expose
    private List<Result> result = null;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Result> getResult() {
        return result;
    }

    public void setResult(List<Result> result) {
        this.result = result;
    }

    public static class Result implements Mentionable {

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
        @SerializedName("followers")
        @Expose
        private String followers;
        @SerializedName("followers_count")
        @Expose
        private String followersCount;
        /** API may send number or abbreviated string e.g. "1k", "1.2M". */
        @SerializedName("likes_count")
        @Expose
        private String likesCount;
        @SerializedName("followings")
        @Expose
        private String followings;
        @SerializedName("follow")
        @Expose
        private boolean follow;
        @SerializedName("premium_member")
        @Expose
        private boolean primeMember;
        @SerializedName("blocked_by_me")
        @Expose
        private String blockedByMe;
        @SerializedName("blocked_me")
        @Expose
        private String blockedMe;

        @SerializedName("recent_post")
        @Expose
        private List<Post> recentPost;

        @SerializedName("posts")
        @Expose
        private List<Post> posts;

        @SerializedName("isnewacct")
        @Expose
        private Boolean isNewAcct;

        public List<Post> getRecentPost() {
            if (posts != null && !posts.isEmpty()) {
                return posts;
            }
            return recentPost;
        }

        public void setRecentPost(List<Post> recentPost) {
            this.recentPost = recentPost;
        }

        public List<Post> getPosts() {
            return posts;
        }

        public void setPosts(List<Post> posts) {
            this.posts = posts;
        }

        public boolean isNewAcct() {
            return isNewAcct != null && isNewAcct;
        }

        public void setNewAcct(Boolean newAcct) {
            isNewAcct = newAcct;
        }

        public boolean isBlockedByMe() {
            return "true".equalsIgnoreCase(blockedByMe);
        }

        public void setBlockedByMe(boolean blockedByMe) {
            this.blockedByMe = blockedByMe ? "true" : "false";
        }

        public void setBlockedByMe(String blockedByMe) {
            this.blockedByMe = blockedByMe;
        }

        public boolean isBlockedMe() {
            return "true".equalsIgnoreCase(blockedMe);
        }

        public void setBlockedMe(boolean blockedMe) {
            this.blockedMe = blockedMe ? "true" : "false";
        }

        public void setBlockedMe(String blockedMe) {
            this.blockedMe = blockedMe;
        }


        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getUserImage() {
            return userImage;
        }

        public void setUserImage(String userImage) {
            this.userImage = userImage;
        }

        public String getFollowers() {
            return ApiCounts.text(followers);
        }

        public void setFollowers(Integer followers) {
            this.followers = followers == null ? null : String.valueOf(followers);
        }

        public void setFollowers(String followers) {
            this.followers = followers;
        }

        public String getFollowersCountText() {
            if (followersCount != null && !followersCount.trim().isEmpty()) {
                return ApiCounts.text(followersCount);
            }
            return ApiCounts.text(followers);
        }

        public int getFollowersCount() {
            Integer parsed = ApiCounts.numberOrNull(followersCount);
            if (parsed != null) return parsed;
            return ApiCounts.number(followers);
        }

        public void setFollowersCount(Integer followersCount) {
            this.followersCount = followersCount == null ? null : String.valueOf(followersCount);
        }

        public void setFollowersCount(String followersCount) {
            this.followersCount = followersCount;
        }

        /** Raw likes text from API ("0", "102", "1k", …). */
        public String getLikesCountText() {
            return likesCount != null ? likesCount.trim() : "0";
        }

        /** Best-effort numeric value; abbreviated values like "1k" return 0. */
        public int getLikesCount() {
            if (likesCount == null || likesCount.trim().isEmpty()) return 0;
            try {
                return Integer.parseInt(likesCount.trim().replace(",", ""));
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        public void setLikesCount(String likesCount) {
            this.likesCount = likesCount;
        }

        public void setLikesCount(Integer likesCount) {
            this.likesCount = likesCount != null ? String.valueOf(likesCount) : null;
        }

        public String getFollowings() {
            return ApiCounts.text(followings);
        }

        public void setFollowings(Integer followings) {
            this.followings = followings == null ? null : String.valueOf(followings);
        }

        public void setFollowings(String followings) {
            this.followings = followings;
        }

        public boolean isFollow() {
            return follow;
        }

        public void setFollow(boolean follow) {
            this.follow = follow;
        }

        public boolean isPrimeMember() {
            return primeMember;
        }

        public void setPrimeMember(boolean primeMember) {
            this.primeMember = primeMember;
        }

        @NonNull
        @NotNull
        public CharSequence getUsername() {
            return userName;
        }

        @Nullable
        @org.jetbrains.annotations.Nullable
        public CharSequence getDisplayname() {
            return name;
        }

        @NonNull
        @Override
        public String toString() {
            return userName;
        }

        @Nullable
        @org.jetbrains.annotations.Nullable
        public Object getAvatar() {
            return userImage;
        }
    }

    public static class Post {

        @SerializedName("_id")
        private String id;

        @SerializedName("video_id")
        private String videoId;

        @SerializedName("description")
        private String description;

        @SerializedName("publisher_id")
        private String publisher_id;

        @SerializedName("thumbnail")
        private String thumbnail;

        @SerializedName("thumbnail_image")
        private String thumbnailImage;

        @SerializedName("posted_time")
        private String postedTime;

        @SerializedName("playback_url")
        private String playbackUrl;

        @SerializedName("viewers")
        private int viewers;

        @SerializedName("likes")
        private String likes;

        public void setId(String id) {
            this.id = id;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getPublisher_id() {
            return publisher_id;
        }

        public void setPublisher_id(String publisher_id) {
            this.publisher_id = publisher_id;
        }

        public void setThumbnail(String thumbnail) {
            this.thumbnail = thumbnail;
        }

        public void setPlaybackUrl(String playbackUrl) {
            this.playbackUrl = playbackUrl;
        }

        public void setViewers(int viewers) {
            this.viewers = viewers;
        }

        public void setLikes(int likes) {
            this.likes = String.valueOf(likes);
        }

        public void setLikes(String likes) {
            this.likes = likes;
        }

        public String getId() {
            if (videoId != null && !videoId.trim().isEmpty()) {
                return videoId;
            }
            return id;
        }

        public String getVideoId() {
            return videoId;
        }

        public void setVideoId(String videoId) {
            this.videoId = videoId;
        }

        public String getDescription() {
            return description;
        }

        public String getThumbnail() {
            if (thumbnailImage != null && !thumbnailImage.trim().isEmpty()) {
                return thumbnailImage.trim();
            }
            return thumbnail;
        }

        public String getThumbnailImage() {
            return thumbnailImage;
        }

        public void setThumbnailImage(String thumbnailImage) {
            this.thumbnailImage = thumbnailImage;
        }

        public String getPostedTime() {
            return postedTime;
        }

        public void setPostedTime(String postedTime) {
            this.postedTime = postedTime;
        }

        public String getPlaybackUrl() {
            return playbackUrl;
        }

        public int getViewers() {
            return viewers;
        }

        public String getLikesText() {
            return ApiCounts.text(likes);
        }

        public int getLikes() {
            return ApiCounts.number(likes);
        }
    }
}
