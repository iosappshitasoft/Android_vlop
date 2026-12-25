
package com.app.model;

import androidx.annotation.Nullable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class ProfileResponse implements Serializable {

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @SerializedName("message")
 @Expose
 private String message;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("blocked_by_me")
    @Expose
    private String blockedByMe;
    @SerializedName("blocked_me")
    @Expose
    private String blockedMe;
    @SerializedName("user_id")
    @Expose
    private String userId;
    @SerializedName("profile_id")
    @Expose
    private String profileId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("user_name")
    @Expose
    private String userName;
    @SerializedName("age")
    @Expose
    private Integer age;
    @SerializedName("dob")
    @Expose
    private String dob;
    @SerializedName("gender")
    @Expose
    private String gender;

    @SerializedName("user_image")
    @Expose
    private String userImage;
    @SerializedName("paypal_id")
    @Expose
    private String paypalId;
    @SerializedName("followers")
    @Expose
    private String followers;
    @SerializedName("followings")
    @Expose
    private String followings;
    @SerializedName("follow")
    @Expose
    private String follow;
    @SerializedName("available_gems")
    @Expose
    private Float availableGems;
    @SerializedName("videos_count")
    @Expose
    private Integer videosCount;
    @SerializedName("available_gifts")
    @Expose
    private Integer availableGifts;
    @SerializedName("gift_earnings")
    @Expose
    private double giftEarnings;
    @SerializedName("premium_member")
    @Expose
    private String premiumMember;
    @SerializedName("premium_expiry_date")
    @Expose
    private String premiumExpiryDate;
    @SerializedName("show_notification")
    @Expose
    private Boolean showNotification;
    @SerializedName("chat_notification")
    @Expose
    private Boolean chatNotification;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("follow_notification")
    @Expose
    private Boolean followNotification;
    /** 0 = None, 1 = All, 2 = Personalised (per follower → this publisher). Accepts number or string. */
    @SerializedName("post_nottificationsettings_status")
    @Expose
    private Object postNottificationSettingsStatus;
    @SerializedName("referal_link")
    @Expose
    private String referalLink;
    @SerializedName("bio")
    @Expose
    private String bio;
    @SerializedName("likes")
    @Expose
    private String likes;

    @SerializedName("interest_name")
    @Expose
    private String interestList;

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

    public String getLoginViaNumber() {
        return loginViaNumber;
    }

    public void setLoginViaNumber(String loginViaNumber) {
        this.loginViaNumber = loginViaNumber;
    }

    @SerializedName("login_via_number")
    @Expose
    private String loginViaNumber;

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


    public String getInterestIdList() {
        return interestIdList;
    }

    public void setInterestIdList(String interestIdList) {
        this.interestIdList = interestIdList;
    }

    @SerializedName("interest_ids")
    @Expose
    private String interestIdList;

    @SerializedName("comment_privacy")
    @Expose
    private String commentPrivacy;

    @SerializedName("message_privacy")
    @Expose
    private String messagePrivacy;

    @SerializedName("phone_number")
    @Expose
    private String phone_number;

    @SerializedName("mobile_number")
    @Expose
    private String mobileNumber;

    public void setGiftEarnings(double giftEarnings) {
        this.giftEarnings = giftEarnings;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    @SerializedName("is_user_can_message")
    @Expose
    private Boolean isUserCanMessage;

    @SerializedName("money_price_value")
    @Expose
    private Float moneyPriceValue;

    @SerializedName("deleted_status")
    @Expose
    private String deleted_status;

    @SerializedName("activate_status")
    @Expose
    private String activate_status;

    @SerializedName("isreport")
    @Expose
    private Boolean isReport;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @SerializedName("email_id")
    @Expose
    private String email;

    @SerializedName("login_methods")
    @Expose
    private LoginMethods loginMethods;

    public LoginMethods getLoginMethods() {
        return loginMethods;
    }

    public void setLoginMethods(LoginMethods loginMethods) {
        this.loginMethods = loginMethods;
    }

    @SerializedName("money_currency_symbol")
    @Expose
    private String moneyCurrencySymbol;

    @SerializedName("available_cash")
    @Expose
    private double available_cash;

    @SerializedName("lockin_cash")
    @Expose
    private double lockin_cash;

    @SerializedName("withdraw_72hr")
    @Expose
    private String withdraw_72hr;

    @SerializedName("gem_restrict")
    @Expose
    private Integer gem_restrict;

    @SerializedName("coin_count_for_exchange")
    @Expose
    private String coin_count_for_exchange;

    @SerializedName("coinexchange_cashamount")
    @Expose
    private String coinexchange_cashamount;

    @SerializedName("allow_livestream")
    @Expose
    private String allow_livestream;

    @SerializedName("min_max_withdraw")
    @Expose
    private String min_max_withdraw;

    @SerializedName("debited_amount_for_24hr")
    @Expose
    private double debited_amount_for_24hr;

    @SerializedName("maximum_withdraw_amount_per_24hr")
    @Expose
    private String maximum_withdraw_amount_per_24hr;

    @SerializedName("bank_account_title")
    @Expose
    private String account_no;

    @SerializedName("iban_no")
    @Expose
    private String iban_no;

    @SerializedName("bank_name")
    @Expose
    private String bank_name;

    @SerializedName("bank_address")
    @Expose
    private String bank_address;

    @SerializedName("binance_address")
    @Expose
    private String binance_address;

    public String getShare_profile_link() {
        return share_profile_link;
    }

    public void setShare_profile_link(String share_profile_link) {
        this.share_profile_link = share_profile_link;
    }

    @SerializedName("share_profile_link")
    @Expose
    private String share_profile_link;

    /** Profile playlists strip (optional — additive). */
    @SerializedName("playlists")
    @Expose
    private java.util.List<com.app.model.playlist.PlaylistListItem> playlists;

    public java.util.List<com.app.model.playlist.PlaylistListItem> getPlaylists() {
        return playlists;
    }

    public void setPlaylists(java.util.List<com.app.model.playlist.PlaylistListItem> playlists) {
        this.playlists = playlists;
    }
    public String getAllow_livestream() {
        return allow_livestream;
    }

    public void setAllow_livestream(String allow_livestream) {
        this.allow_livestream = allow_livestream;
    }

    public String getMoneyCurrencySymbol() {
        return moneyCurrencySymbol;
    }

    public void setMoneyCurrencySymbol(String moneyCurrencySymbol) {
        this.moneyCurrencySymbol = moneyCurrencySymbol;
    }

    public Float getMoneyPriceValue() {
        return moneyPriceValue;
    }

    public void setMoneyPriceValue(Float moneyPriceValue) {
        this.moneyPriceValue = moneyPriceValue;
    }

    public double getAvailable_cash() {
        return available_cash;
    }

    public void setAvailable_cash(double available_cash) {
        this.available_cash = available_cash;
    }

    public double getLockin_cash() {
        return lockin_cash;
    }

    public void setLockin_cash(double lockin_cash) {
        this.lockin_cash = lockin_cash;
    }

    public String getWithdraw_72hr() {
        return withdraw_72hr;
    }

    public void setWithdraw_72hr(String withdraw_72hr) {
        this.withdraw_72hr = withdraw_72hr;
    }

    public Integer getGem_restrict() {
        return gem_restrict;
    }

    public void setGem_restrict(Integer gem_restrict) {
        this.gem_restrict = gem_restrict;
    }

    public String getCoin_count_for_exchange() {
        return coin_count_for_exchange;
    }

    public void setCoin_count_for_exchange(String coin_count_for_exchange) {
        this.coin_count_for_exchange = coin_count_for_exchange;
    }

    public String getCoinexchange_cashamount() {
        return coinexchange_cashamount;
    }

    public void setCoinexchange_cashamount(String coinexchange_cashamount) {
        this.coinexchange_cashamount = coinexchange_cashamount;
    }

    public Boolean getReport() {
        return isReport;
    }

    public void setReport(Boolean report) {
        isReport = report;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBlockedByMe() {
        return blockedByMe;
    }

    public void setBlockedByMe(String blockedByMe) {
        this.blockedByMe = blockedByMe;
    }

    public String getBlockedMe() {
        return blockedMe;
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

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeleted_status() {
        return deleted_status;
    }

    public void setDeleted_status(String deleted_status) {
        this.deleted_status = deleted_status;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String getPaypalId() {
        return paypalId;
    }

    public void setPaypalId(String paypalId) {
        this.paypalId = paypalId;
    }

    public String getMin_max_withdraw() {
        return min_max_withdraw;
    }

    public void setMin_max_withdraw(String min_max_withdraw) {
        this.min_max_withdraw = min_max_withdraw;
    }

    public double getDebited_amount_for_24hr() {
        return debited_amount_for_24hr;
    }

    public void setDebited_amount_for_24hr(double debited_amount_for_24hr) {
        this.debited_amount_for_24hr = debited_amount_for_24hr;
    }

    public String getMaximum_withdraw_amount_per_24hr() {
        return maximum_withdraw_amount_per_24hr;
    }

    public void setMaximum_withdraw_amount_per_24hr(String maximum_withdraw_amount_per_24hr) {
        this.maximum_withdraw_amount_per_24hr = maximum_withdraw_amount_per_24hr;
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

    public String getFollowers() {
        return ApiCounts.text(followers);
    }

    public void setFollowers(String followers) {
        this.followers = followers;
    }

    public void setFollowers(Integer followers) {
        this.followers = followers == null ? null : String.valueOf(followers);
    }

    public String getFollowings() {
        return ApiCounts.text(followings);
    }

    public void setFollowings(String followings) {
        this.followings = followings;
    }

    public void setFollowings(Integer followings) {
        this.followings = followings == null ? null : String.valueOf(followings);
    }

    public String getFollow() {
        return follow;
    }

    public void setFollow(String follow) {
        this.follow = follow;
    }

    public String getActivate_status() {
        return activate_status;
    }

    public void setActivate_status(String activate_status) {
        this.activate_status = activate_status;
    }

/*    public Integer getAvailableGems() {
        return availableGems;
    }

    public void setAvailableGems(Integer availableGems) {
        this.availableGems = availableGems;
    }*/

    public Float getAvailableGems() {
        return availableGems;
    }

    public void setAvailableGems(Float availableGems) {
        this.availableGems = availableGems;
    }

    public Integer getVideosCount() {
        return videosCount;
    }

    public void setVideosCount(Integer videosCount) {
        this.videosCount = videosCount;
    }

    public Integer getAvailableGifts() {
        return availableGifts;
    }

    public void setAvailableGifts(Integer availableGifts) {
        this.availableGifts = availableGifts;
    }

    public double getGiftEarnings() {
        return giftEarnings;
    }

    public void setGiftEarnings(Integer giftEarnings) {
        this.giftEarnings = giftEarnings;
    }

    public String getPremiumMember() {
        return premiumMember;
    }

    public void setPremiumMember(String premiumMember) {
        this.premiumMember = premiumMember;
    }

    public String getPremiumExpiryDate() {
        return premiumExpiryDate;
    }

    public void setPremiumExpiryDate(String premiumExpiryDate) {
        this.premiumExpiryDate = premiumExpiryDate;
    }

    public Boolean getShowNotification() {
        return showNotification;
    }

    public void setShowNotification(Boolean showNotification) {
        this.showNotification = showNotification;
    }

    public Boolean getChatNotification() {
        return chatNotification;
    }

    public void setChatNotification(Boolean chatNotification) {
        this.chatNotification = chatNotification;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getFollowNotification() {
        return followNotification;
    }

    public void setFollowNotification(Boolean followNotification) {
        this.followNotification = followNotification;
    }

    public Object getPostNottificationSettingsStatus() {
        return postNottificationSettingsStatus;
    }

    public void setPostNottificationSettingsStatus(Object postNottificationSettingsStatus) {
        this.postNottificationSettingsStatus = postNottificationSettingsStatus;
    }

    /** Parsed status for UI: 0 = None, 1 = All, 2 = Personalised. Defaults to 1 (All) when missing. */
    public int getPostNotificationSettingsStatusInt() {
        if (postNottificationSettingsStatus == null) return 1;
        if (postNottificationSettingsStatus instanceof Number) {
            int n = ((Number) postNottificationSettingsStatus).intValue();
            if (n == 0) return 0;
            if (n == 2) return 2;
            return 1;
        }
        String v = String.valueOf(postNottificationSettingsStatus).trim();
        if ("0".equals(v) || "0.0".equals(v) || "false".equalsIgnoreCase(v)) return 0;
        if ("2".equals(v) || "2.0".equals(v)) return 2;
        return 1;
    }

    public String getReferalLink() {
        return referalLink;
    }

    public void setReferalLink(String referalLink) {
        this.referalLink = referalLink;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getLikes() {
        return ApiCounts.text(likes);
    }

    public void setLikes(String likes) {
        this.likes = likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes == null ? null : String.valueOf(likes);
    }

    public String getInterestList() {
        return interestList;
    }

    public void setInterestList(String interestList) {
        this.interestList = interestList;
    }

    public String getCommentPrivacy() {
        return commentPrivacy;
    }

    public void setCommentPrivacy(String commentPrivacy) {
        this.commentPrivacy = commentPrivacy;
    }

    public String getMessagePrivacy() {
        return messagePrivacy;
    }

    public void setMessagePrivacy(String messagePrivacy) {
        this.messagePrivacy = messagePrivacy;
    }

    public Boolean getUserCanMessage() {
        return isUserCanMessage;
    }

    public void setUserCanMessage(Boolean userCanMessage) {
        isUserCanMessage = userCanMessage;
    }

    @Override
    public boolean equals(@Nullable Object object) {
        boolean result = false;
        if (object != null && object.getClass() == getClass()) {
            ProfileResponse method = (ProfileResponse) object;
            if (this.getUserId() != null &&
                    this.userId.equals(method.getUserId())) {
                result = true;
            }
        }
        return result;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 7 * hash + this.userId.hashCode();
        return hash;
    }
}
