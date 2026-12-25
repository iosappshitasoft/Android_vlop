package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Response for activities/search type=places. */
public class SearchPlacesRes {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("result")
    @Expose
    private List<Result> result;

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
        @SerializedName("place_name")
        @Expose
        private String placeName;

        @SerializedName("video_count")
        @Expose
        private String videoCount;

        @SerializedName("videos")
        @Expose
        private List<PlaceVideo> videos;

        public String getPlaceName() {
            return placeName;
        }

        public void setPlaceName(String placeName) {
            this.placeName = placeName;
        }

        public String getVideoCount() {
            return videoCount;
        }

        public void setVideoCount(String videoCount) {
            this.videoCount = videoCount;
        }

        public List<PlaceVideo> getVideos() {
            return videos;
        }

        public void setVideos(List<PlaceVideo> videos) {
            this.videos = videos;
        }
    }

    public static class PlaceVideo {
        @SerializedName("video_id")
        @Expose
        private String videoId;

        @SerializedName("stream_thumbnail")
        @Expose
        private String streamThumbnail;

        @SerializedName("viewers")
        @Expose
        private int viewers;

        @SerializedName("location")
        @Expose
        private String location;

        @SerializedName("lat")
        @Expose
        private double lat;

        @SerializedName("long")
        @Expose
        private double lng;

        public String getVideoId() {
            return videoId;
        }

        public void setVideoId(String videoId) {
            this.videoId = videoId;
        }

        public String getStreamThumbnail() {
            return streamThumbnail;
        }

        public void setStreamThumbnail(String streamThumbnail) {
            this.streamThumbnail = streamThumbnail;
        }

        public int getViewers() {
            return viewers;
        }

        public void setViewers(int viewers) {
            this.viewers = viewers;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public double getLat() {
            return lat;
        }

        public void setLat(double lat) {
            this.lat = lat;
        }

        public double getLng() {
            return lng;
        }

        public void setLng(double lng) {
            this.lng = lng;
        }
    }
}
