package com.app.model.purchase_history

import com.google.gson.annotations.SerializedName

data class PurchaseHistory(
    @SerializedName("status") var status: String? = null,
    @SerializedName("results") var results: ArrayList<Results> = arrayListOf()
)
