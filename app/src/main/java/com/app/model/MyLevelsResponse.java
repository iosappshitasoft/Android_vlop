package com.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class MyLevelsResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("title")
    private String title;

    @SerializedName("level")
    private int level;

    @SerializedName("my_coins")
    private long myCoins;

    @SerializedName("level_goal")
    private long levelGoal;

    @SerializedName("level_limit")
    private long levelLimit;

    @SerializedName("levels")
    private List<LevelItem> levels;

    public boolean isSuccess() {
        return "true".equalsIgnoreCase(status) || "1".equals(status);
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getTitle() {
        return title;
    }

    public int getLevel() {
        return level;
    }

    public long getMyCoins() {
        return myCoins;
    }

    public long getLevelGoal() {
        return levelGoal;
    }

    public long getLevelLimit() {
        return levelLimit;
    }

    public List<LevelItem> getLevels() {
        return levels != null ? levels : new ArrayList<>();
    }

    public static class LevelItem {
        @SerializedName("level")
        private int level;

        @SerializedName("title")
        private String title;

        @SerializedName("goal")
        private long goal;

        @SerializedName("limit")
        private long limit;

        public int getLevel() {
            return level;
        }

        public String getTitle() {
            return title;
        }

        public long getGoal() {
            return goal;
        }

        public long getLimit() {
            return limit;
        }
    }
}
