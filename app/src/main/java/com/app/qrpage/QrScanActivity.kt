package com.app.qrpage

import android.Manifest
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.app.alhawanajd.BaseFragmentActivity
import com.app.alhawanajd.R
import com.app.alhawanajd.profile.MyProfileActivity
import com.app.alhawanajd.profile.OthersProfileActivity
import com.app.helper.LocaleManager
import com.app.model.GetSet
import com.app.utils.Constants
import com.dlazaro66.qrcodereaderview.QRCodeReaderView
import com.google.android.gms.common.util.CollectionUtils.listOf
import com.google.android.gms.common.util.CollectionUtils.mapOf
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.HashMap

class QrScanActivity : BaseFragmentActivity(), QRCodeReaderView.OnQRCodeReadListener {

    private lateinit var qrReaderView: QRCodeReaderView
    private var scannedOnce = false
    private var scanBoxRect: RectF? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                decodeImageQr(uri)
            }
        }

    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startScanner()
            } else {
                Toast.makeText(this, getString(R.string.camera_permission_denied), Toast.LENGTH_SHORT).show()
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_scan)

        qrReaderView = findViewById(R.id.qrReaderView)
        qrReaderView.setOnQRCodeReadListener(this)
        qrReaderView.setBackCamera()
        qrReaderView.setAutofocusInterval(1500L)

        val scanBox = findViewById<View>(R.id.scanBox)
        scanBox.post {
            scanBoxRect = RectF(
                scanBox.left.toFloat(),
                scanBox.top.toFloat(),
                scanBox.right.toFloat(),
                scanBox.bottom.toFloat()
            )
        }

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        // Flip back arrow in Arabic (RTL)
        btnBack.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        btnBack.setOnClickListener { finish() }

        findViewById<LinearLayout>(R.id.btnMyQr).setOnClickListener {
            startActivity(Intent(this, QrCode::class.java))
        }

        findViewById<LinearLayout>(R.id.btnGallery).setOnClickListener {
            pickImage.launch("image/*")
        }

        startScanAnimation()
    }

    override fun onResume() {
        super.onResume()
        ensurePermissionAndStart()
    }

    override fun onPause() {
        super.onPause()
        qrReaderView.stopCamera()
    }

    override fun onQRCodeRead(text: String?, points: Array<out android.graphics.PointF>?) {
        if (scannedOnce || text.isNullOrBlank()) return

        if (!isInsideScanBox(points)) return

        handleScanResult(text)
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    private fun ensurePermissionAndStart() {
        val hasCamera = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCamera) {
            startScanner()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startScanner() {
        scannedOnce = false
        qrReaderView.startCamera()
    }

    private fun isInsideScanBox(points: Array<out android.graphics.PointF>?): Boolean {
        val box = scanBoxRect ?: return true
        if (points == null || points.isEmpty()) return false
        for (p in points) {
            if (!box.contains(p.x, p.y)) return false
        }
        return true
    }

    private fun handleScanResult(text: String?) {
        if (text.isNullOrBlank()) {
            Toast.makeText(this, getString(R.string.invalid_qr_code), Toast.LENGTH_SHORT).show()
            return
        }

        // Accept both iOS JSON QR and Android plain user-id QR (same as iOS scanner)
        val parsed = parseQrPayload(text.trim())
        if (parsed == null || parsed.userId.isEmpty()) {
            Toast.makeText(this, getString(R.string.invalid_qr_code), Toast.LENGTH_SHORT).show()
            return
        }

        scannedOnce = true
        Log.d("QrScan", "handleScanResult raw=$text userId=${parsed.userId} profileId=${parsed.profileId}")

        val myId = GetSet.getUserId().orEmpty()
        if (parsed.userId == myId || parsed.profileId == myId) {
            val profile = Intent(this, MyProfileActivity::class.java)
            profile.putExtra(Constants.TAG_EDIT, true)
            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(profile)
        } else {
            val profile = Intent(this, OthersProfileActivity::class.java)
            profile.putExtra(Constants.TAG_USER_ID, parsed.userId)
            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(profile)
        }
        finish()
    }

    /**
     * Accepts:
     * - intent://shareprofile/{id}#Intent;scheme=alhawanajd;… (new phone-camera QR)
     * - alhawanajd://shareprofile/{id}
     * - HTTPS share URL: .../shareprofile/{userId}
     * - JSON: { "user_id", "profile_id", "profile_url" } (legacy / iOS)
     * - Plain user id string
     */
    private fun parseQrPayload(trimmed: String): QrPayload? {
        if (trimmed.isEmpty()) return null

        val lower = trimmed.lowercase()

        // New QR: intent://… or alhawanajd://…
        if (lower.startsWith("intent://") || lower.startsWith("alhawanajd://")) {
            val fromAppLink = userIdFromAppDeepLink(trimmed)
            if (!fromAppLink.isNullOrEmpty()) {
                return QrPayload(userId = fromAppLink, profileId = fromAppLink, profileURL = trimmed)
            }
        }

        val looksLikeUrl = lower.startsWith("http://") || lower.startsWith("https://")

        // https://alhawanajd.com/shareprofile/{userId}
        if (looksLikeUrl) {
            val fromUrl = userIdFromShareProfileUrl(trimmed)
            if (!fromUrl.isNullOrEmpty()) {
                return QrPayload(userId = fromUrl, profileId = fromUrl, profileURL = trimmed)
            }
            return null
        }

        // Try JSON (legacy iOS / older Android QR)
        try {
            val json = org.json.JSONObject(trimmed)
            var userId = json.optString("user_id", "").trim()
            var profileId = json.optString("profile_id", "").trim()
            val profileURL = json.optString("profile_url", "").trim()
            if (userId.isEmpty()) userId = profileId
            if (profileId.isEmpty()) profileId = userId
            if (userId.isEmpty() && profileURL.isNotEmpty()) {
                userId = userIdFromShareProfileUrl(profileURL).orEmpty()
                if (userId.isEmpty()) {
                    userId = userIdFromAppDeepLink(profileURL).orEmpty()
                }
                profileId = userId
            }
            if (userId.isEmpty()) return null
            return QrPayload(userId, profileId, profileURL)
        } catch (_: Exception) {
            // not JSON — fall through
        }

        if (trimmed.startsWith("{")) return null

        // Fallback: plain user id
        return QrPayload(userId = trimmed, profileId = trimmed, profileURL = "")
    }

    /** intent://shareprofile/ID#Intent;scheme=alhawanajd;… or alhawanajd://shareprofile/ID */
    private fun userIdFromAppDeepLink(raw: String): String? {
        return try {
            var text = raw.trim()
            if (text.lowercase().startsWith("intent://")) {
                // intent://shareprofile/USER#Intent;scheme=alhawanajd;…;end
                val pathPart = text.substringAfter("intent://").substringBefore("#Intent")
                val uri = Uri.parse("alhawanajd://$pathPart")
                return extractShareProfileUserId(uri)
            }
            extractShareProfileUserId(Uri.parse(text))
        } catch (_: Exception) {
            null
        }
    }

    private fun extractShareProfileUserId(uri: Uri): String? {
        val host = uri.host.orEmpty()
        if (host.equals("shareprofile", ignoreCase = true)) {
            val id = uri.lastPathSegment?.trim().orEmpty()
            return if (id.isEmpty() || id.equals("shareprofile", true)) null else id
        }
        val path = uri.path.orEmpty()
        if (path.contains("/shareprofile/")) {
            val id = uri.lastPathSegment?.trim().orEmpty()
            return if (id.isEmpty() || id.equals("shareprofile", true)) null else id
        }
        return null
    }

    private fun userIdFromShareProfileUrl(url: String): String? {
        return try {
            val uri = Uri.parse(url.trim())
            val path = uri.path.orEmpty()
            when {
                path.contains("/shareprofile/") -> {
                    val id = uri.lastPathSegment?.trim().orEmpty()
                    if (id.isEmpty() || id.equals("shareprofile", ignoreCase = true)) null else id
                }
                // legacy: https://host/{24-char-hex}
                path.matches(Regex("^/[a-fA-F0-9]{24}$")) -> path.substring(1)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private data class QrPayload(
        val userId: String,
        val profileId: String,
        val profileURL: String
    )

    private fun decodeImageQr(uri: Uri) {
        val bitmap = loadBitmap(uri)
        if (bitmap == null) {
            Toast.makeText(this, getString(R.string.could_not_read_image), Toast.LENGTH_SHORT).show()
            return
        }
         decodeQrFromImage(bitmap){
            if (it != null) {
                handleScanResult(it)
            } else {
                Toast.makeText(this, getString(R.string.invalid_qr_code), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadBitmap(uri: Uri): android.graphics.Bitmap? {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun decodeQrFromImage(bitmap: Bitmap, onResult: (String?) -> Unit) {

        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )

        val input = InputImage.fromBitmap(bitmap, 0)

        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                if (barcodes.isNotEmpty()) {
                    val value = barcodes[0].rawValue
                    onResult(value)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    private fun startScanAnimation() {
        val scanLine = findViewById<View>(R.id.scanLine)

        val scanBox = findViewById<View>(R.id.scanBox)

        scanBox.post {
            val height = scanBox.height.toFloat()

            val animator = ValueAnimator.ofFloat(0f, height)
            animator.duration = 1800
            animator.repeatCount = ValueAnimator.INFINITE
            animator.repeatMode = ValueAnimator.REVERSE

            animator.addUpdateListener {
                val value = it.animatedValue as Float
                scanLine.translationY = value
            }

            animator.start()
        }
    }
}

