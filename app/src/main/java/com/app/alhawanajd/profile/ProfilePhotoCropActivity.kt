package com.app.alhawanajd.profile

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.R
import java.io.File
import java.io.FileOutputStream

/**
 * Instagram-style Move & Scale circular crop for profile photos.
 */
class ProfilePhotoCropActivity : BaseActivity() {

    private lateinit var cropView: CircularCropImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_photo_crop)

        cropView = findViewById(R.id.cropView)
        val btnCancel = findViewById<TextView>(R.id.btnCancel)
        val btnSave = findViewById<TextView>(R.id.btnSave)

        val uriString = intent.getStringExtra(EXTRA_IMAGE_URI)
        if (uriString.isNullOrEmpty()) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadBitmap(Uri.parse(uriString))

        btnCancel.setOnClickListener { finish() }
        btnSave.setOnClickListener { saveCropped() }
    }

    private fun loadBitmap(uri: Uri) {
        try {
            contentResolver.openInputStream(uri).use { input ->
                if (input == null) {
                    Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(input, null, bounds)
            }

            contentResolver.openInputStream(uri).use { input ->
                if (input == null) {
                    Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(uri, 2048, 2048)
                }
                val bitmap = BitmapFactory.decodeStream(input, null, opts)
                if (bitmap == null) {
                    Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }
                cropView.setImageBitmap(bitmap)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun calculateInSampleSize(uri: Uri, reqWidth: Int, reqHeight: Int): Int {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }
        var inSampleSize = 1
        val height = options.outHeight
        val width = options.outWidth
        if (height > reqHeight || width > reqWidth) {
            var halfHeight = height / 2
            var halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun saveCropped() {
        val cropped: Bitmap? = cropView.getCroppedSquareBitmap(800)
        if (cropped == null) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val outFile = File(cacheDir, "profile_crop_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                cropped.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                fos.flush()
            }
            if (!cropped.isRecycled) cropped.recycle()

            val result = Intent().apply {
                putExtra(RESULT_IMAGE_URI, Uri.fromFile(outFile).toString())
                putExtra(RESULT_IMAGE_PATH, outFile.absolutePath)
            }
            setResult(Activity.RESULT_OK, result)
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    companion object {
        const val EXTRA_IMAGE_URI = "extra_image_uri"
        const val RESULT_IMAGE_URI = "result_image_uri"
        const val RESULT_IMAGE_PATH = "result_image_path"
    }
}
