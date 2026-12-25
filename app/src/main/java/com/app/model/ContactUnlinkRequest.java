package com.app.model;

import com.google.gson.annotations.SerializedName;

public class ContactUnlinkRequest {

    @SerializedName("user_id")
    private String userId;

    /** "email" or "mobile" */
    @SerializedName("type")
    private String type;

    @SerializedName("verify_id")
    private String verifyId;

    @SerializedName("otp")
    private String otp;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getVerifyId() {
        return verifyId;
    }

    public void setVerifyId(String verifyId) {
        this.verifyId = verifyId;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}
