package com.app.utils

import android.content.Context
import android.content.SharedPreferences
import com.app.alhawanajd.R
import com.app.model.GetSet
import org.json.JSONObject

/**
 * Local manager for VLOP Promotion Links ("Add Your Link", "Checkout Promotion",
 * "Your Link Is Ready", and video feed CTA overlays) until backend APIs are wired.
 */
object PromotionLinkManager {

    private const val PREF_NAME = "vlop_promotion_prefs"
    private const val KEY_SUBSCRIBED = "promotion_subscribed"
    private const val KEY_PLAN_ID = "promotion_plan_id"
    private const val KEY_PENDING_URL = "pending_promotion_url"
    private const val KEY_PENDING_CTA = "pending_promotion_cta"
    private const val KEY_VIDEO_LINKS_JSON = "video_promotion_links_json"

    const val CTA_LEARN_MORE = "learn_more"
    const val CTA_SHOP_NOW = "shop_now"
    const val CTA_DOWNLOAD_NOW = "download_now"
    const val CTA_BOOK_NOW = "book_now"
    const val CTA_CLAIM_DISCOUNT = "claim_discount"
    const val CTA_JOIN_NOW = "join_now"
    const val CTA_SIGN_UP = "sign_up"
    const val CTA_LISTEN_NOW = "listen_now"

    data class PromotionLink(
        val url: String,
        val ctaKey: String
    )

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    @JvmStatic
    fun isSubscribed(context: Context): Boolean {
        val premium = GetSet.getPremiumMember()
        if (!premium.isNullOrEmpty() && (premium.equals("true", true) || premium == "1")) {
            return true
        }
        return prefs(context).getBoolean(KEY_SUBSCRIBED, false)
    }

    @JvmStatic
    fun setSubscribed(context: Context, subscribed: Boolean, planId: String = "1_month") {
        prefs(context).edit()
            .putBoolean(KEY_SUBSCRIBED, subscribed)
            .putString(KEY_PLAN_ID, planId)
            .apply()
    }

    @JvmStatic
    fun savePendingLink(context: Context, url: String, ctaKey: String) {
        prefs(context).edit()
            .putString(KEY_PENDING_URL, url.trim())
            .putString(KEY_PENDING_CTA, ctaKey)
            .apply()
    }

    @JvmStatic
    fun getPendingLink(context: Context): PromotionLink? {
        val p = prefs(context)
        val url = p.getString(KEY_PENDING_URL, null)?.trim().orEmpty()
        if (url.isEmpty()) return null
        val cta = p.getString(KEY_PENDING_CTA, CTA_SHOP_NOW) ?: CTA_SHOP_NOW
        return PromotionLink(url, cta)
    }

    @JvmStatic
    fun clearPendingLink(context: Context) {
        prefs(context).edit()
            .remove(KEY_PENDING_URL)
            .remove(KEY_PENDING_CTA)
            .apply()
    }

    @JvmStatic
    fun attachPendingLinkToVideo(context: Context, videoId: String?) {
        val pending = getPendingLink(context) ?: return
        if (!videoId.isNullOrEmpty()) {
            saveLinkForVideo(context, videoId, pending.url, pending.ctaKey)
        }
        clearPendingLink(context)
    }

    @JvmStatic
    fun saveLinkForVideo(context: Context, videoId: String, url: String, ctaKey: String) {
        if (videoId.isEmpty() || url.isEmpty()) return
        val p = prefs(context)
        val raw = p.getString(KEY_VIDEO_LINKS_JSON, "{}") ?: "{}"
        val root = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
        val entry = JSONObject().apply {
            put("url", url.trim())
            put("cta", ctaKey)
        }
        root.put(videoId, entry)
        p.edit().putString(KEY_VIDEO_LINKS_JSON, root.toString()).apply()
    }

    @JvmStatic
    fun getLinkForVideo(context: Context, videoId: String?): PromotionLink? {
        if (videoId.isNullOrEmpty()) return null
        val raw = prefs(context).getString(KEY_VIDEO_LINKS_JSON, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val entry = root.optJSONObject(videoId) ?: return null
            val url = entry.optString("url", "").trim()
            if (url.isEmpty()) null else PromotionLink(url, entry.optString("cta", CTA_SHOP_NOW))
        } catch (_: Exception) {
            null
        }
    }

    @JvmStatic
    fun getCtaDisplayText(context: Context, ctaKey: String?): String {
        return when (ctaKey) {
            CTA_LEARN_MORE -> context.getString(R.string.cta_learn_more)
            CTA_SHOP_NOW -> context.getString(R.string.cta_shop_now)
            CTA_DOWNLOAD_NOW -> context.getString(R.string.cta_download_now)
            CTA_BOOK_NOW -> context.getString(R.string.cta_book_now)
            CTA_CLAIM_DISCOUNT -> context.getString(R.string.cta_claim_discount)
            CTA_JOIN_NOW -> context.getString(R.string.cta_join_now)
            CTA_SIGN_UP -> context.getString(R.string.cta_sign_up)
            CTA_LISTEN_NOW -> context.getString(R.string.cta_listen_now)
            else -> if (!ctaKey.isNullOrBlank()) ctaKey else context.getString(R.string.cta_shop_now)
        }
    }

    @JvmStatic
    fun normalizeUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }
}
