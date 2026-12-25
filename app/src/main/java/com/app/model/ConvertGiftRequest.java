
package com.app.model;

import com.google.gson.annotations.SerializedName;

public class ConvertGiftRequest {

    @SerializedName("user_id")
    private String userId;
    @SerializedName("type")
    private String type;

    /** Used by ExchangeCoinsActivity gifttogems: { type, gem_count, user_id } */
    @SerializedName("gem_count")
    private Integer gemCount;

    @SerializedName("gems_requested")
    private String gemsRequested;

    @SerializedName("earnings_type")
    private String game;

    @SerializedName("paypalid")
    private String payPalId;

    @SerializedName("amount")
    private Double amount;

    @SerializedName("username")
    private String userName;

    @SerializedName("exchange_amount")
    private String exchange_amount;

    @SerializedName("exchange_coin")
    private String exchange_coin;

    @SerializedName("time_zone")
    private String time_zone;

    @SerializedName("payment_method")
    private String payment_method;

    @SerializedName("device_id")
    private String device_id;

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public String getPayment_method() {
        return payment_method;
    }

    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }

    public String getTime_zone() {
        return time_zone;
    }

    public void setTime_zone(String time_zone) {
        this.time_zone = time_zone;
    }

    public String getExchange_amount() {
        return exchange_amount;
    }

    public void setExchange_amount(String exchange_amount) {
        this.exchange_amount = exchange_amount;
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public String getExchange_coin() {
        return exchange_coin;
    }

    public void setExchange_coin(String exchange_coin) {
        this.exchange_coin = exchange_coin;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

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

    public Integer getGemCount() {
        return gemCount;
    }

    public void setGemCount(Integer gemCount) {
        this.gemCount = gemCount;
    }

    public String getGemsRequested() {
        return gemsRequested;
    }

    public void setGemsRequested(String gemsRequested) {
        this.gemsRequested = gemsRequested;
    }

    public String getPayPalId() {
        return payPalId;
    }

    public void setPayPalId(String payPalId) {
        this.payPalId = payPalId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
