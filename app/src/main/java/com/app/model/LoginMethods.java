package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class LoginMethods implements Serializable {

    @SerializedName("email")
    @Expose
    private LoginMethodDetail email;

    @SerializedName("mobile")
    @Expose
    private LoginMethodDetail mobile;

    @SerializedName("can_unlink_email")
    @Expose
    private boolean canUnlinkEmail;

    @SerializedName("can_unlink_mobile")
    @Expose
    private boolean canUnlinkMobile;

    public LoginMethodDetail getEmail() {
        return email;
    }

    public void setEmail(LoginMethodDetail email) {
        this.email = email;
    }

    public LoginMethodDetail getMobile() {
        return mobile;
    }

    public void setMobile(LoginMethodDetail mobile) {
        this.mobile = mobile;
    }

    public boolean isCanUnlinkEmail() {
        return canUnlinkEmail;
    }

    public void setCanUnlinkEmail(boolean canUnlinkEmail) {
        this.canUnlinkEmail = canUnlinkEmail;
    }

    public boolean isCanUnlinkMobile() {
        return canUnlinkMobile;
    }

    public void setCanUnlinkMobile(boolean canUnlinkMobile) {
        this.canUnlinkMobile = canUnlinkMobile;
    }
}
