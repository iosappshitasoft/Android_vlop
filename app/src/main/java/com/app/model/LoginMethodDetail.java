package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class LoginMethodDetail implements Serializable {

    @SerializedName("value")
    @Expose
    private String value;

    @SerializedName("verified")
    @Expose
    private boolean verified;

    /** "add" or "change" */
    @SerializedName("action")
    @Expose
    private String action;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
