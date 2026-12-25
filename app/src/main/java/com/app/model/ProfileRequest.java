package com.app.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ProfileRequest {

    @SerializedName("user_id")
    private String userId;
    @SerializedName("name")
    private String name;
    @SerializedName("call_type")
    private String callType;
    @SerializedName("paypal_id")
    private String payPalId;
    @SerializedName("profile_id")
    private String profileId;
    @SerializedName("privacy_age")
    private String privacyAge;
    @SerializedName("privacy_contactme")
    private String privacyContactMe;
    @SerializedName("show_notification")
    private String showNotification;
    @SerializedName("chat_notification")
    private String chatNotification;
    @SerializedName("follow_notification")
    private String followNotification;
    @SerializedName("interest_notification")
    private String interestNotification;
    @SerializedName("bio")
    private String bio;

    @SerializedName("user_name")
    private String user_name;

    @SerializedName("message_privacy")
    private String message_privacy;

    @SerializedName("phone_number")
    private String phone_number;

    /** Profile update param for mobile add/change (Edit Profile OTP flow) */
    @SerializedName("phone")
    private String phone;

    /** Country code for mobile update, e.g. "966" */
    @SerializedName("cc")
    private String cc;

    /** OTP verify_id from sms verifyotp (Edit Profile mobile flow) */
    @SerializedName("verify_id")
    private String verify_id;

    @SerializedName("email_id")
    private String email_id;

    /** Profile update param for email add/change */
    @SerializedName("email")
    private String email;

    @SerializedName("gender")
    private String gender;

    @SerializedName("date_of_birth")
    private String date_of_birth;

    @SerializedName("insta_link")
    @Expose
    private String instagramLink;

    @SerializedName("youtube_link")
    @Expose
    private String youtubeLink;

    /** API spelling: externel_link */
    @SerializedName("externel_link")
    @Expose
    private String externalLink;

    @SerializedName("bank_account_title")
    private String account_no;

    @SerializedName("iban_no")
    private String iban_no;

    @SerializedName("bank_name")
    private String bank_name;

    @SerializedName("bank_address")
    private String bank_address;

    @SerializedName("binance_address")
    private String binance_address;

    public String getInstagramLink() {
        return instagramLink;
    }

    public void setInstagramLink(String instagramLink) {
        this.instagramLink = instagramLink;
    }

    public String getYoutubeLink() {
        return youtubeLink;
    }

    public void setYoutubeLink(String youtubeLink) {
        this.youtubeLink = youtubeLink;
    }

    public String getExternalLink() {
        return externalLink;
    }

    public void setExternalLink(String externalLink) {
        this.externalLink = externalLink;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }

    public String getVerify_id() {
        return verify_id;
    }

    public void setVerify_id(String verify_id) {
        this.verify_id = verify_id;
    }

    public String getEmail_id() {
        return email_id;
    }

    public void setEmail_id(String email_id) {
        this.email_id = email_id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDate_of_birth() {
        return date_of_birth;
    }

    public void setDate_of_birth(String date_of_birth) {
        this.date_of_birth = date_of_birth;
    }

    @SerializedName("comment_privacy")
    private String comment_privacy;


    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getComment_privacy() {
        return comment_privacy;
    }

    public void setComment_privacy(String comment_privacy) {
        this.comment_privacy = comment_privacy;
    }

    public String getMessage_privacy() {
        return message_privacy;
    }

    public void setMessage_privacy(String message_privacy) {
        this.message_privacy = message_privacy;
    }

    @SerializedName("message_privacy")


    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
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

    public String getPayPalId() {
        return payPalId;
    }

    public void setPayPalId(String payPalId) {
        this.payPalId = payPalId;
    }

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public String getPrivacyAge() {
        return privacyAge;
    }

    public void setPrivacyAge(String privacyAge) {
        this.privacyAge = privacyAge;
    }

    public String getPrivacyContactMe() {
        return privacyContactMe;
    }

    public void setPrivacyContactMe(String privacyContactMe) {
        this.privacyContactMe = privacyContactMe;
    }

    public String getShowNotification() {
        return showNotification;
    }

    public void setShowNotification(String showNotification) {
        this.showNotification = showNotification;
    }

    public String getChatNotification() {
        return chatNotification;
    }

    public void setChatNotification(String chatNotification) {
        this.chatNotification = chatNotification;
    }

    public String getFollowNotification() {
        return followNotification;
    }

    public void setFollowNotification(String followNotification) {
        this.followNotification = followNotification;
    }

    public String getCallType() {
        return callType;
    }

    public void setCallType(String callType) {
        this.callType = callType;
    }


    public String getInterestNotification() {
        return interestNotification;
    }

    public void setInterestNotification(String interestNotification) {
        this.interestNotification = interestNotification;
    }

    public String getAccount_no() {
        return account_no;
    }

    public void setAccount_no(String account_no) {
        this.account_no = account_no;
    }

    public String getIban_no() {
        return iban_no;
    }

    public void setIban_no(String iban_no) {
        this.iban_no = iban_no;
    }

    public String getBank_name() {
        return bank_name;
    }

    public void setBank_name(String bank_name) {
        this.bank_name = bank_name;
    }

    public String getBank_address() {
        return bank_address;
    }

    public void setBank_address(String bank_address) {
        this.bank_address = bank_address;
    }

    public String getBinance_address() {
        return binance_address;
    }

    public void setBinance_address(String binance_address) {
        this.binance_address = binance_address;
    }
}
