package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class VideoListResponse {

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

    public static class Result {

        @SerializedName("name")
        @Expose
        private String name;
        /** Profile videos use video_description; draftvideos uses description. */
        @SerializedName(value = "video_description", alternate = {"description"})
        @Expose
        private String videoDescription;
        @SerializedName("mode")
        @Expose
        private String mode;
        @SerializedName("location")
        @Expose
        private String location;
        @SerializedName("lat")
        @Expose
        private Double lat;
        @SerializedName("long")
        @Expose
        private Double lon;
        @SerializedName("playback_duration")
        @Expose
        private String playbackDuration;
        @SerializedName("is_draft")
        @Expose
        private Boolean isDraft;
        /** draftvideos: "true" / "false" */
        @SerializedName("use_audio")
        @Expose
        private String useAudio;
        @SerializedName("audio_category")
        @Expose
        private String audioCategory;
        @SerializedName("audio_category_name")
        @Expose
        private String audioCategoryName;
        @SerializedName("watch_count")
        @Expose
        private Integer watchCount;
        @SerializedName("streamed_on")
        @Expose
        private String streamedOn;
        @SerializedName("video_id")
        @Expose
        private String videoId;
        @SerializedName("publisher_id")
        @Expose
        private String publisherId;
        @SerializedName("publisher_image")
        @Expose
        private String publisherImage;
        @SerializedName("stream_thumbnail")
        @Expose
        private String streamThumbnail;
        @SerializedName("gif_url")
        @Expose
        private String gifUrl;


        @SerializedName("isFavorite")
        @Expose
        private String isFavorite;


        @SerializedName("posted_by")
        @Expose
        private String postedBy;
        @SerializedName("type")
        @Expose
        private String type;
        @SerializedName("likes")
        @Expose
        private String likes;
        @SerializedName("playback_ready")
        @Expose
        private String playbackReady;
        @SerializedName("playback_url")
        @Expose
        private String playbackUrl;
        @SerializedName("video_gift_counts")
        @Expose
        private String videoGiftCounts;
        @SerializedName("video_comment_counts")
        @Expose
        private String videoCommentCounts;
        @SerializedName("isLiked")
        @Expose
        private boolean isLiked;
        @SerializedName("video_status")
        @Expose
        private String videoStatus;
        @SerializedName("position")
        @Expose
        private int position;

        @SerializedName("stream_name")
        @Expose
        private String streamName;

        /** draftvideos / feed: "photo" or "video" */
        @SerializedName("playtype")
        @Expose
        private String playtype;

        @SerializedName("slide_duration")
        @Expose
        private Integer slideDuration;

        @SerializedName("sound_id")
        @Expose
        private String soundId;

        /** Photo draft gallery from draftvideos */
        @SerializedName("images")
        @Expose
        private List<DraftImage> images;

        public String getStreamId() {
            return streamId;
        }

        public void setStreamId(String streamId) {
            this.streamId = streamId;
        }

        @SerializedName("stream_id")
        @Expose
        private String streamId;

        @SerializedName("user_id")
        @Expose
        private String userId;
        @SerializedName("user_image")
        @Expose
        private String userImage;

        @SerializedName("user_name")
        @Expose
        private String userName;

        @SerializedName("created_at")
        @Expose
        private String createdAt;

        @SerializedName("viewers_count")
        @Expose
        private Integer viewersCount;

        @SerializedName(value = "pinned", alternate = {"is_pinned", "isPinned"})
        @Expose
        private Boolean pinned;

        public Integer getViewersCount() {
            return viewersCount;
        }

        public boolean isPinned() {
            return pinned != null && pinned;
        }

        public void setPinned(Boolean pinned) {
            this.pinned = pinned;
        }

        public void setViewersCount(Integer viewersCount) {
            this.viewersCount = viewersCount;
        }

        public List<RepostedData> getRepostedData() {
            return repostedData;
        }

        public void setRepostedData(List<RepostedData> repostedData) {
            this.repostedData = repostedData;
        }

        @SerializedName("repost_data")
        @Expose
        private List<RepostedData> repostedData;


        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getVideoDescription() {
            return videoDescription;
        }

        public void setVideoDescription(String videoDescription) {
            this.videoDescription = videoDescription;
        }

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public Double getLat() {
            return lat;
        }

        public void setLat(Double lat) {
            this.lat = lat;
        }

        public Double getLon() {
            return lon;
        }

        public void setLon(Double lon) {
            this.lon = lon;
        }

        public String getPlaybackDuration() {
            return playbackDuration;
        }

        public void setPlaybackDuration(String playbackDuration) {
            this.playbackDuration = playbackDuration;
        }

        public Boolean getIsDraft() {
            return isDraft;
        }

        public void setIsDraft(Boolean isDraft) {
            this.isDraft = isDraft;
        }

        public String getUseAudio() {
            return useAudio;
        }

        public void setUseAudio(String useAudio) {
            this.useAudio = useAudio;
        }

        /** true when API use_audio is "true" / "1". */
        public boolean isUseAudioEnabled() {
            if (useAudio == null) return false;
            String v = useAudio.trim();
            return "true".equalsIgnoreCase(v) || "1".equals(v);
        }

        public String getAudioCategory() {
            return audioCategory;
        }

        public void setAudioCategory(String audioCategory) {
            this.audioCategory = audioCategory;
        }

        public String getAudioCategoryName() {
            return audioCategoryName;
        }

        public void setAudioCategoryName(String audioCategoryName) {
            this.audioCategoryName = audioCategoryName;
        }

        public Integer getWatchCount() {
            return watchCount;
        }

        public void setWatchCount(Integer watchCount) {
            this.watchCount = watchCount;
        }

        public String getStreamedOn() {
            return streamedOn;
        }

        public void setStreamedOn(String streamedOn) {
            this.streamedOn = streamedOn;
        }

        public String getVideoId() {
            return videoId;
        }

        public void setVideoId(String videoId) {
            this.videoId = videoId;
        }

        public String getPublisherId() {
            return publisherId;
        }

        public void setPublisherId(String publisherId) {
            this.publisherId = publisherId;
        }

        public String getPublisherImage() {
            return publisherImage;
        }

        public void setPublisherImage(String publisherImage) {
            this.publisherImage = publisherImage;
        }

        public String getStreamThumbnail() {
            return streamThumbnail;
        }

        public void setStreamThumbnail(String streamThumbnail) {
            this.streamThumbnail = streamThumbnail;
        }

        public String getGifUrl() {
            return gifUrl;
        }

        public void setGifUrl(String gifUrl) {
            this.gifUrl = gifUrl;
        }

        public String getPostedBy() {
            return postedBy;
        }

        public void setPostedBy(String postedBy) {
            this.postedBy = postedBy;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getLikes() {
            return likes;
        }

        public void setLikes(String likes) {
            this.likes = likes;
        }

        public String getPlaybackReady() {
            return playbackReady;
        }

        public void setPlaybackReady(String playbackReady) {
            this.playbackReady = playbackReady;
        }

        public String getPlaybackUrl() {
            return playbackUrl;
        }

        public void setPlaybackUrl(String playbackUrl) {
            this.playbackUrl = playbackUrl;
        }

        public String getVideoGiftCounts() {
            return videoGiftCounts;
        }

        public void setVideoGiftCounts(String videoGiftCounts) {
            this.videoGiftCounts = videoGiftCounts;
        }

        public String getVideoCommentCounts() {
            return videoCommentCounts;
        }

        public void setVideoCommentCounts(String videoCommentCounts) {
            this.videoCommentCounts = videoCommentCounts;
        }

        public String getIsFavorite() {
            return isFavorite;
        }

        public void setIsFavorite(String isFavorite) {
            this.isFavorite = isFavorite;
        }


        public Boolean getIsLiked() {
            return isLiked;
        }

        public void setIsLiked(Boolean isLiked) {
            this.isLiked = isLiked;
        }

        public String getVideoStatus() {
            return videoStatus;
        }

        public void setVideoStatus(String videoStatus) {
            this.videoStatus = videoStatus;
        }

        public int getPosition() {
            return position;
        }

        public void setPosition(int position) {
            this.position = position;
        }

        public String getStreamName() {
            return streamName;
        }

        public void setStreamName(String streamName) {
            this.streamName = streamName;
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

        public String getPlaytype() {
            return playtype;
        }

        public void setPlaytype(String playtype) {
            this.playtype = playtype;
        }

        public Integer getSlideDuration() {
            return slideDuration;
        }

        public void setSlideDuration(Integer slideDuration) {
            this.slideDuration = slideDuration;
        }

        public String getSoundId() {
            return soundId;
        }

        public void setSoundId(String soundId) {
            this.soundId = soundId;
        }

        public List<DraftImage> getImages() {
            return images;
        }

        public void setImages(List<DraftImage> images) {
            this.images = images;
        }

        public static class DraftImage {
            @SerializedName(value = "url", alternate = {"image_url"})
            @Expose
            private String url;
            @SerializedName("sort_order")
            @Expose
            private Integer sortOrder;
            @SerializedName("width")
            @Expose
            private Integer width;
            @SerializedName("height")
            @Expose
            private Integer height;

            public String getUrl() {
                return url;
            }

            public void setUrl(String url) {
                this.url = url;
            }

            public Integer getSortOrder() {
                return sortOrder;
            }
        }

        public static class RepostedData {
            @SerializedName("repost_id")
            @Expose
            private String repostId;

            @SerializedName("user_id")
            @Expose
            private String userId;

            @SerializedName("user_image")
            @Expose
            private String userImage;

            @SerializedName("display_name")
            @Expose
            private String displayName;

            @SerializedName("description")
            @Expose
            private String description;

            public String getRepostId() { return repostId; }
            public String getUserId() { return userId; }
            public String getUserImage() { return userImage; }
            public String getDisplayName() { return displayName; }
            public String getDescription() { return description; }
        }
    }
}
