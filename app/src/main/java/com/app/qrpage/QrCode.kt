package com.app.qrpage

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.app.alhawanajd.BaseFragmentActivity
import com.app.alhawanajd.R
import com.app.alhawanajd.databinding.ActivityQrCodeBinding
import com.app.helper.StorageUtils
import com.app.model.GetSet
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONObject
import kotlin.math.roundToInt

class QrCode : BaseFragmentActivity() {

    private lateinit var binding: ActivityQrCodeBinding
    private var profileLink: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyScrollBottomInsets()
        bindProfileData()
        bindClicks()
    }

    /** Keep Save QR + footer above system nav; content scrolls when tall. */
    private fun applyScrollBottomInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.scrollContent) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.updatePadding(bottom = bars.bottom + (16 * resources.displayMetrics.density).roundToInt())
            insets
        }
        ViewCompat.requestApplyInsets(binding.scrollContent)
    }

    private fun bindProfileData() {
        val name = GetSet.getName().orEmpty()
        val userName = GetSet.getUserName().orEmpty()
        profileLink = resolveProfileShareUrl()

        binding.nameText.text = name.ifBlank { userName }
        binding.handleText.text = if (userName.isNotBlank()) "@$userName" else ""
        binding.handleText.visibility =
            if (userName.isNotBlank()) View.VISIBLE else View.GONE
        binding.usernameText.text = getString(R.string.app_name)

        Glide.with(this)
            .load(GetSet.getUserImage())
            .placeholder(R.drawable.default_profile_image)
            .error(R.drawable.default_profile_image)
            .transform(CircleCrop())
            .into(binding.avatarImage)

        // Encode HTTPS profile URL so phone camera / Lens can open the app via App Links.
        // In-app scanner still accepts URL + legacy JSON.
        renderQr(buildQrPayload())
    }

    /**
     * Prefer API share link; fallback builds https://alhawanajd.com/shareprofile/{userId}
     * (used for Copy / Share link; QR uses app-intent below).
     */
    private fun resolveProfileShareUrl(): String {
        val fromIntent = intent.getStringExtra("profile_line").orEmpty().trim()
        if (fromIntent.isNotEmpty()) return fromIntent
        val fromGetSet = GetSet.getShare_profile_link().orEmpty().trim()
        if (fromGetSet.isNotEmpty()) return fromGetSet
        val userId = GetSet.getUserId().orEmpty().trim()
        return if (userId.isNotEmpty()) {
            "https://alhawanajd.com/shareprofile/$userId"
        } else {
            ""
        }
    }

    /**
     * Encode a normal HTTPS share URL so gallery / Google Lens / phone camera
     * show a tappable link (intent:// is not shown as a link by Lens).
     *
     * App installed → Android App Link opens SplashActivity → profile
     * App not installed → browser/website can send user to Play Store
     */
    private fun buildQrPayload(): String {
        val url = profileLink.trim()
        if (url.startsWith("http://", ignoreCase = true)
            || url.startsWith("https://", ignoreCase = true)
        ) {
            return url
        }
        val userId = GetSet.getUserId().orEmpty().trim()
        if (userId.isNotEmpty()) {
            return "https://alhawanajd.com/shareprofile/$userId"
        }
        // Last resort for in-app scanners only
        val json = JSONObject()
        json.put("user_id", userId)
        json.put("profile_id", userId)
        json.put("profile_url", url)
        return json.toString()
    }

    private fun bindClicks() {
        // Flip back arrow in Arabic (RTL) so it points the correct direction
        binding.btnBack.scaleX = if (com.app.helper.LocaleManager.isRTL()) -1f else 1f
        binding.btnBack.setOnClickListener { finish() }
        binding.btnScan.setOnClickListener {
            val intent = Intent(this@QrCode, QrScanActivity::class.java)
            startActivity(intent)
        }
        binding.btnCopyCard.setOnClickListener { copyLinkToClipboard(profileLink) }
        binding.btnShareCard.setOnClickListener { shareProfileLink(profileLink) }
        binding.btnSaveQr.setOnClickListener { saveQrCardToGallery() }
    }

    private fun renderQr(content: String) {
        val size = dpToPx(220f)
        val bitmap = generateQrBitmap(content, size)
        if (bitmap != null) {
            binding.qrImage.setImageBitmap(bitmap)
        } else {
            Toast.makeText(this, "Could not generate QR code", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateQrBitmap(content: String, size: Int): Bitmap? {
        return try {
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
            Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Capture the profile QR card (avatar + card) and save to gallery. */
    private fun saveQrCardToGallery() {
        val cardRoot = binding.qrShareCardRoot
        if (cardRoot.width <= 0 || cardRoot.height <= 0) {
            cardRoot.post { saveQrCardToGallery() }
            return
        }
        try {
            val bitmap = captureViewBitmap(cardRoot)
            val fileName = "AlHawaNajd_QR_${System.currentTimeMillis()}.jpg"
            val uri = StorageUtils.getInstance(this)
                .saveToSDCard(bitmap, StorageUtils.TAG_IMAGE, fileName)
            if (uri != null) {
                Toast.makeText(this, getString(R.string.qr_saved_to_gallery), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.save_failed, "gallery"), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                getString(R.string.save_failed, e.message ?: ""),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun captureViewBitmap(view: View): Bitmap {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        // Black behind transparent padding so gallery image matches screen look
        canvas.drawColor(Color.BLACK)
        view.draw(canvas)
        return bitmap
    }

    private fun dpToPx(dp: Float): Int {
        val metrics = resources.displayMetrics
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, metrics).roundToInt()
    }

    private fun copyLinkToClipboard(link: String) {
        if (link.isBlank()) return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("profile_link", link))
        Toast.makeText(this, getString(R.string.linkCopied), Toast.LENGTH_SHORT).show()
    }

    private fun shareProfileLink(link: String) {
        if (link.isBlank()) return
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, link)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.shareTo)))
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op for now
    }
}
