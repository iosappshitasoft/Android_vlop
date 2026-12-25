package com.app.alhawanajd.Video

import android.app.Activity
import android.app.Dialog
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.AttributeSet
import android.util.Patterns
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import com.app.alhawanajd.R
import com.app.utils.PromotionLinkManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import es.dmoral.toasty.Toasty

/**
 * Helper for showing "Add Your Links" bottom sheet and "Your Link Is Ready!" confirmation dialog.
 */
object AddYourLinksHelper {

    @JvmStatic
    fun showAddLinksSheet(
        activity: Activity,
        checkoutLauncher: ActivityResultLauncher<Intent>,
        onLinkReady: (url: String, ctaKey: String) -> Unit
    ) {
        val dialog = BottomSheetDialog(activity, R.style.BottomHashTagDialogNew)
        val view = LayoutInflater.from(activity).inflate(R.layout.bottom_sheet_add_your_links, null)
        dialog.setContentView(view)

        val edtUrl = view.findViewById<EditText>(R.id.edtPromoUrl)
        val btnPaste = view.findViewById<TextView>(R.id.btnPasteUrl)
        val btnClose = view.findViewById<ImageView>(R.id.btnCloseAddLink)
        val btnContinue = view.findViewById<LinearLayout>(R.id.btnContinueToPromotion)
        val priceBadge = view.findViewById<TextView>(R.id.txtPromoPriceBadge)

        val existing = PromotionLinkManager.getPendingLink(activity)
        if (existing != null) {
            edtUrl.setText(existing.url)
        }

        val isSubscribed = PromotionLinkManager.isSubscribed(activity)
       // priceBadge.visibility = if (isSubscribed) View.GONE else View.VISIBLE --Future plz refer


        var selectedCta = existing?.ctaKey ?: PromotionLinkManager.CTA_SHOP_NOW

        val ctaItems = listOf(
            Triple(view.findViewById<LinearLayout>(R.id.ctaLearnMore), view.findViewById<ImageView>(R.id.radioLearnMore), PromotionLinkManager.CTA_LEARN_MORE),
            Triple(view.findViewById<LinearLayout>(R.id.ctaShopNow), view.findViewById<ImageView>(R.id.radioShopNow), PromotionLinkManager.CTA_SHOP_NOW),
            Triple(view.findViewById<LinearLayout>(R.id.ctaDownloadNow), view.findViewById<ImageView>(R.id.radioDownloadNow), PromotionLinkManager.CTA_DOWNLOAD_NOW),
            Triple(view.findViewById<LinearLayout>(R.id.ctaBookNow), view.findViewById<ImageView>(R.id.radioBookNow), PromotionLinkManager.CTA_BOOK_NOW),
            Triple(view.findViewById<LinearLayout>(R.id.ctaClaimDiscount), view.findViewById<ImageView>(R.id.radioClaimDiscount), PromotionLinkManager.CTA_CLAIM_DISCOUNT),
            Triple(view.findViewById<LinearLayout>(R.id.ctaJoinNow), view.findViewById<ImageView>(R.id.radioJoinNow), PromotionLinkManager.CTA_JOIN_NOW),
            Triple(view.findViewById<LinearLayout>(R.id.ctaSignUp), view.findViewById<ImageView>(R.id.radioSignUp), PromotionLinkManager.CTA_SIGN_UP),
            Triple(view.findViewById<LinearLayout>(R.id.ctaListenNow), view.findViewById<ImageView>(R.id.radioListenNow), PromotionLinkManager.CTA_LISTEN_NOW)
        )

        fun updateCtaSelection(key: String) {
            selectedCta = key
            ctaItems.forEach { (card, radio, itemKey) ->
                val active = itemKey == key
                card.setBackgroundResource(if (active) R.drawable.bg_promo_card_selected else R.drawable.bg_promo_card_dark)
                radio.setImageResource(if (active) R.drawable.ic_radio_selected else R.drawable.ic_radio_unselected)
            }
        }

        updateCtaSelection(selectedCta)
        ctaItems.forEach { (card, _, itemKey) ->
            card.setOnClickListener { updateCtaSelection(itemKey) }
        }

        btnPaste.setOnClickListener {
            val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(activity)?.toString()?.trim()
            if (!clipText.isNullOrEmpty()) {
                edtUrl.setText(clipText)
                edtUrl.setSelection(clipText.length)
                Toasty.info(activity, activity.getString(R.string.pasted_from_clipboard), Toasty.LENGTH_SHORT).show()
            }
        }

        btnClose.setOnClickListener { dialog.dismiss() }

        btnContinue.setOnClickListener {
            val normalizedUrl = PromotionLinkManager.normalizeUrl(edtUrl.text?.toString().orEmpty())
            if (normalizedUrl.isEmpty() || !Patterns.WEB_URL.matcher(normalizedUrl).matches()) {
                Toasty.warning(activity, activity.getString(R.string.enter_valid_url), Toasty.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            PromotionLinkManager.savePendingLink(activity, normalizedUrl, selectedCta)
            dialog.dismiss()

            checkoutLauncher.launch(Intent(activity, CheckoutPromotionActivity::class.java))
        }

        dialog.show()
    }

    @JvmStatic
    fun showYourLinkReadyDialog(
        context: Context,
        url: String,
        ctaKey: String,
        onDone: (() -> Unit)? = null
    ) {
        showYourLinkReadyDialog(context, url, ctaKey, onDone, R.style.LinkReadyCenterDialog)
    }

    /** Same dialog as [showYourLinkReadyDialog], with a darker scrim. Used on ActVideoTrimmer. */
    @JvmStatic
    fun showYourLinkReadyDialogDark(
        context: Context,
        url: String,
        ctaKey: String,
        onDone: (() -> Unit)? = null
    ) {
        showYourLinkReadyDialog(context, url, ctaKey, onDone, R.style.LinkReadyCenterDialogDark)
    }

    private fun showYourLinkReadyDialog(
        context: Context,
        url: String,
        ctaKey: String,
        onDone: (() -> Unit)?,
        theme: Int
    ) {
        val dialog = Dialog(context, theme)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_your_link_ready, null)
        dialog.setContentView(view)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setGravity(Gravity.CENTER)
            val dialogWidth = (context.resources.displayMetrics.widthPixels * 0.88f).toInt()
            setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        view.findViewById<TextView>(R.id.txtReadyTargetUrl).text = url
        view.findViewById<ImageView>(R.id.btnShareReadyLink).setOnClickListener {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, url)
            }
            context.startActivity(Intent.createChooser(share, url))
        }
        view.findViewById<TextView>(R.id.txtReadyButtonCta).text =
            PromotionLinkManager.getCtaDisplayText(context, ctaKey)

        val dismissAction = View.OnClickListener {
            dialog.dismiss()
            onDone?.invoke()
        }
        view.findViewById<ImageView>(R.id.btnCloseReadyDialog).setOnClickListener(dismissAction)
        view.findViewById<LinearLayout>(R.id.btnReadyDone).setOnClickListener(dismissAction)

        dialog.show()
    }
}

/** Keeps vlop_link_ready_bg as the dialog background without stretching to the PNG size. */
class LinkReadyDialogRoot @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    override fun getSuggestedMinimumWidth(): Int = minimumWidth
    override fun getSuggestedMinimumHeight(): Int = minimumHeight
}
