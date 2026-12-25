package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/** Single emoji reaction aggregate: { "reaction": "❤️", "count": 3 } */
public class CommentReaction {

    @SerializedName("reaction")
    @Expose
    private String reaction;

    @SerializedName("count")
    @Expose
    private int count;

    public CommentReaction() {
    }

    public CommentReaction(String reaction, int count) {
        this.reaction = reaction;
        this.count = count;
    }

    public String getReaction() {
        return reaction;
    }

    public void setReaction(String reaction) {
        this.reaction = reaction;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
