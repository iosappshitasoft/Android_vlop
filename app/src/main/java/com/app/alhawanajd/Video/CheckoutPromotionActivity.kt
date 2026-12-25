package com.app.alhawanajd.Video

import android.app.Activity
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.view.ViewGroup
import android.os.Bundle
import android.text.SpannableString
import android.text.TextPaint
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.MetricAffectingSpan
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.R
import com.app.utils.PromotionLinkManager

/**
 * Checkout Promotion screen shown when a non-subscribed user taps "Continue to Promotion"
 * from the "Add Your Links" sheet. Simulates local plan activation until billing API is wired.
 */
class CheckoutPromotionActivity : BaseActivity() {

    private var selectedPlanId = "1_month"
    private var selectedPrice = "$1.99"

    private lateinit var plan1Card: View
    private lateinit var plan3Card: View
    private lateinit var plan6Card: View
    private lateinit var radio1: ImageView
    private lateinit var radio3: ImageView
    private lateinit var radio6: ImageView
    private lateinit var txtSummaryPlanPill: TextView
    private lateinit var txtSummaryTotal: TextView
    private lateinit var txtSummaryBannerPrice: TextView
    private lateinit var txtPayButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout_promotion)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.btnBackCheckout).setOnClickListener { finish() }

        PromotionLinkManager.getPendingLink(this)?.url?.takeIf { it.isNotBlank() }?.let { url ->
            findViewById<TextView>(R.id.addedlink).text = url
        }

        plan1Card = findViewById(R.id.plan1MonthCard)
        plan3Card = findViewById(R.id.plan3MonthsCard)
        plan6Card = findViewById(R.id.plan6MonthsCard)
        radio1 = findViewById(R.id.radioPlan1Month)
        radio3 = findViewById(R.id.radioPlan3Months)
        radio6 = findViewById(R.id.radioPlan6Months)
        txtSummaryPlanPill = findViewById(R.id.txtSummaryPlanPill)
        txtSummaryTotal = findViewById(R.id.txtSummaryTotal)
        txtSummaryBannerPrice = findViewById(R.id.txtSummaryBannerPrice)
        txtPayButton = findViewById(R.id.txtPayButton)
        findViewById<TextView>(R.id.txtOldPrice3Months).apply {
            paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        }
        findViewById<TextView>(R.id.txtOldPrice6Months).apply {
            paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        }

        plan1Card.setOnClickListener { selectPlan("1_month", getString(R.string.plan_1_month), "$1.99") }
        plan3Card.setOnClickListener { selectPlan("3_months", getString(R.string.plan_3_months), "$5.49") }
        plan6Card.setOnClickListener { selectPlan("6_months", getString(R.string.plan_6_months), "$9.99") }

        selectPlan("1_month", getString(R.string.plan_1_month), "$1.99")
        clearBadgeOverlapOnCompactPhones()

        styleSecuredFooter()

        findViewById<LinearLayout>(R.id.btnPayActivateLink).setOnClickListener {
            PromotionLinkManager.setSubscribed(this, true, selectedPlanId)
            setResult(Activity.RESULT_OK)
            finish()
        }
    }

    /**
     * Popular / Best Value badges overlap the prices only on Vivo Y31 (1080x2408)
     * and Moto G9 (720x1600). Other phones keep the default card spacing.
     */
    private fun clearBadgeOverlapOnCompactPhones() {
        if (!isVivoY31OrMotoG9()) return
        val top = (18 * resources.displayMetrics.density).toInt()
        listOf(R.id.plan3MonthsContent, R.id.plan6MonthsContent).forEach { id ->
            val row = findViewById<android.view.View>(id) ?: return@forEach
            val lp = row.layoutParams as ViewGroup.MarginLayoutParams
            lp.topMargin = top
            row.layoutParams = lp
        }
    }

    private fun isVivoY31OrMotoG9(): Boolean {
        val metrics = resources.displayMetrics
        val width = minOf(metrics.widthPixels, metrics.heightPixels)
        val height = maxOf(metrics.widthPixels, metrics.heightPixels)
        val brand = (Build.MANUFACTURER + " " + Build.BRAND).lowercase()
        val model = Build.MODEL.lowercase()
        val vivoY31 = brand.contains("vivo") && width == 1080 && height in 2300..2450 &&
            (model.contains("y31") || model.contains("v2036") || model.contains("v2037"))
        val motoG9 = brand.contains("motorola") && width == 720 && height in 1520..1640 &&
            (model.contains("g(9)") || model.contains("g9") || model.contains("xt2083")) &&
            !model.contains("play") && !model.contains("plus") && !model.contains("power")
        return vivoY31 || motoG9
    }

    private fun styleSecuredFooter() {
        val label = getString(R.string.secured_via_partner)
        val highlight = "Stripe"
        val start = label.indexOf(highlight)
        if (start < 0) return
        val stripeTypeface = ResourcesCompat.getFont(this, R.font.outfit_semibold) ?: return
        val spannable = SpannableString(label)
        val end = start + highlight.length
        spannable.setSpan(ForegroundColorSpan(Color.parseColor("#E2E8F0")), start, end, 0)
        spannable.setSpan(AbsoluteSizeSpan(10, true), start, end, 0)
        spannable.setSpan(object : MetricAffectingSpan() {
            override fun updateDrawState(textPaint: TextPaint) {
                textPaint.typeface = stripeTypeface
            }

            override fun updateMeasureState(textPaint: TextPaint) {
                textPaint.typeface = stripeTypeface
            }
        }, start, end, 0)
        findViewById<TextView>(R.id.txtSecuredViaPartner).text = spannable
    }

    private fun selectPlan(planId: String, planLabel: String, price: String) {
        selectedPlanId = planId
        selectedPrice = price

        plan1Card.setBackgroundResource(if (planId == "1_month") R.drawable.bg_promo_card_selected else R.drawable.bg_promo_card_dark)
        plan3Card.setBackgroundResource(if (planId == "3_months") R.drawable.bg_promo_card_selected else R.drawable.bg_promo_card_dark)
        plan6Card.setBackgroundResource(if (planId == "6_months") R.drawable.bg_promo_card_selected else R.drawable.bg_promo_card_dark)

        radio1.setImageResource(if (planId == "1_month") R.drawable.ic_radio_selected else R.drawable.ic_radio_unselected)
        radio3.setImageResource(if (planId == "3_months") R.drawable.ic_radio_selected else R.drawable.ic_radio_unselected)
        radio6.setImageResource(if (planId == "6_months") R.drawable.ic_radio_selected else R.drawable.ic_radio_unselected)

        txtSummaryPlanPill.text = planLabel
        txtSummaryTotal.text = price
        txtSummaryBannerPrice.text = price
        txtPayButton.text = getString(R.string.pay_and_activate_link, price)
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // No-op
    }
}
