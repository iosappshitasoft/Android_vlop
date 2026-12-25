package com.app.model;

import com.google.gson.JsonArray;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Response for activities/specificplacedata.
 * videos kept as JsonArray so MultVideo can map full fields → HomeResponse.Result.
 */
public class SpecificPlaceDataRes {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("result")
    @Expose
    private List<PlaceItem> result;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PlaceItem> getResult() {
        return result;
    }

    public void setResult(List<PlaceItem> result) {
        this.result = result;
    }

    public static class PlaceItem {
        @SerializedName("place_name")
        @Expose
        private String placeName;

        @SerializedName("video_count")
        @Expose
        private String videoCount;

        @SerializedName("videos")
        @Expose
        private JsonArray videos;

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

        public JsonArray getVideos() {
            return videos;
        }

        public void setVideos(JsonArray videos) {
            this.videos = videos;
        }
    }
}
