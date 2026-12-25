package com.app.alhawanajd

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.TextUtils
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import com.app.helper.LocaleManager
import com.app.utils.AppUtils
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.StyledPlayerView
import com.makeramen.roundedimageview.RoundedImageView
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Executors
import kotlin.math.max

/**
 * Full-screen chat media viewer for other (non-admin) chats.
 * Image mode: selected image.
 * Video mode: play button + seek bar UI matching chat video design.
 */
class ChatImageViewerActivity : BaseActivity() {

    private lateinit var imageView: ImageView
    private lateinit var playerView: StyledPlayerView
    private lateinit var btnBack: ImageView
    private lateinit var btnDownload: ImageView
    private lateinit var btnPlay: ImageView
    private lateinit var userImage: RoundedImageView
    private lateinit var txtName: TextView
    private lateinit var txtTime: TextView
    private lateinit var txtPosition: TextView
    private lateinit var txtDuration: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var videoControlsLay: LinearLayout
    private lateinit var progressBar: ProgressBar

    private var mediaUrl: String = ""
    private var thumbUrl: String = ""
    private var senderName: String = ""
    private var senderImage: String = ""
    private var timeLabel: String = ""
    private var isVideo: Boolean = false
    private var isGif: Boolean = false

    private var exoPlayer: ExoPlayer? = null
    private var isSeeking = false
    private val uiHandler = Handler(Looper.getMainLooper())
    private val progressTicker = object : Runnable {
        override fun run() {
            updateProgressUi()
            if (isVideo) {
                uiHandler.postDelayed(this, 250)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_image_viewer)

        imageView = findViewById(R.id.imageView)
        playerView = findViewById(R.id.playerView)
        btnBack = findViewById(R.id.btnBack)
        btnDownload = findViewById(R.id.btnDownload)
        btnPlay = findViewById(R.id.btnPlay)
        userImage = findViewById(R.id.userImage)
        txtName = findViewById(R.id.txtName)
        txtTime = findViewById(R.id.txtTime)
        txtPosition = findViewById(R.id.txtPosition)
        txtDuration = findViewById(R.id.txtDuration)
        seekBar = findViewById(R.id.seekBar)
        videoControlsLay = findViewById(R.id.videoControlsLay)
        progressBar = findViewById(R.id.progressBar)

        mediaUrl = intent.getStringExtra(EXTRA_IMAGE_URL).orEmpty()
        thumbUrl = intent.getStringExtra(EXTRA_THUMB_URL).orEmpty()
        senderName = intent.getStringExtra(EXTRA_SENDER_NAME).orEmpty()
        senderImage = intent.getStringExtra(EXTRA_SENDER_IMAGE).orEmpty()
        timeLabel = intent.getStringExtra(EXTRA_TIME_LABEL).orEmpty()
        isVideo = intent.getBooleanExtra(EXTRA_IS_VIDEO, false)
        isGif = intent.getBooleanExtra(EXTRA_IS_GIF, false)
                || mediaUrl.lowercase(Locale.US).contains(".gif")

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }

        txtName.text = senderName
        txtTime.text = formatViewerTimeLabel(timeLabel)

        Glide.with(this)
            .load(senderImage)
            .placeholder(R.drawable.default_profile_image)
            .error(R.drawable.default_profile_image)
            .into(userImage)

        btnBack.setOnClickListener { finish() }
        btnDownload.setOnClickListener {
            when {
                isVideo -> downloadVideo()
                isGif -> downloadGif()
                else -> downloadImage()
            }
        }

        if (isVideo) {
            setupVideoMode()
        } else {
            setupImageMode()
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    private fun setupImageMode() {
        playerView.visibility = View.GONE
        btnPlay.visibility = View.GONE
        videoControlsLay.visibility = View.GONE
        imageView.visibility = View.VISIBLE
        loadMainImage(mediaUrl)
    }

    private fun setupVideoMode() {
        imageView.visibility = View.VISIBLE
        playerView.visibility = View.VISIBLE
        btnPlay.visibility = View.VISIBLE
        videoControlsLay.visibility = View.VISIBLE
        txtPosition.text = "0:00"
        txtDuration.text = "0:00"
        seekBar.progress = 0

        val poster = if (thumbUrl.isNotBlank()) thumbUrl else mediaUrl
        if (poster.isNotBlank()) {
            Glide.with(this)
                .load(poster)
                .placeholder(R.drawable.bg_card_curve)
                .error(R.drawable.bg_card_curve)
                .into(imageView)
        }

        if (TextUtils.isEmpty(mediaUrl)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        initPlayer(mediaUrl)

        btnPlay.setOnClickListener { togglePlayPause() }
        playerView.setOnClickListener { togglePlayPause() }
        imageView.setOnClickListener { togglePlayPause() }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                val player = exoPlayer ?: return
                val duration = max(player.duration, 0L)
                if (duration <= 0L) return
                val position = duration * progress / seekBar!!.max
                txtPosition.text = formatTime(position)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val player = exoPlayer
                val bar = seekBar
                if (player != null && bar != null) {
                    val duration = max(player.duration, 0L)
                    if (duration > 0L) {
                        player.seekTo(duration * bar.progress / bar.max)
                    }
                }
                isSeeking = false
            }
        })
    }

    private fun initPlayer(url: String) {
        progressBar.visibility = View.VISIBLE
        releasePlayer()
        val player = ExoPlayer.Builder(this).build().also { exoPlayer = it }
        playerView.player = player
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> progressBar.visibility = View.VISIBLE
                    Player.STATE_READY -> {
                        progressBar.visibility = View.GONE
                        imageView.visibility = View.GONE
                        updateProgressUi()
                    }
                    Player.STATE_ENDED -> {
                        progressBar.visibility = View.GONE
                        btnPlay.visibility = View.VISIBLE
                        player.seekTo(0)
                        player.playWhenReady = false
                        updateProgressUi()
                    }
                    else -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                btnPlay.visibility = if (isPlaying) View.GONE else View.VISIBLE
                if (isPlaying) {
                    imageView.visibility = View.GONE
                }
            }
        })
        player.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
        player.prepare()
        player.playWhenReady = false
        uiHandler.removeCallbacks(progressTicker)
        uiHandler.post(progressTicker)
    }

    private fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0)
            }
            player.play()
        }
    }

    private fun updateProgressUi() {
        val player = exoPlayer ?: return
        val duration = max(player.duration, 0L)
        val position = max(player.currentPosition, 0L)
        if (duration > 0L) {
            txtDuration.text = formatTime(duration)
            if (!isSeeking) {
                seekBar.progress = ((position * seekBar.max) / duration).toInt()
                txtPosition.text = formatTime(position)
            }
        } else {
            txtDuration.text = "0:00"
            if (!isSeeking) {
                txtPosition.text = formatTime(position)
                seekBar.progress = 0
            }
        }
    }

    private fun formatTime(ms: Long): String {
        val totalSec = (ms / 1000L).toInt()
        val min = totalSec / 60
        val sec = totalSec % 60
        return String.format(Locale.US, "%d:%02d", min, sec)
    }

    private fun loadMainImage(url: String) {
        if (TextUtils.isEmpty(url)) {
            Toast.makeText(this, R.string.image_not_support, Toast.LENGTH_SHORT).show()
            return
        }
        progressBar.visibility = View.VISIBLE
        // GIFs must use asGif() into ImageView — asBitmap/CustomTarget freezes animation
        if (isGif) {
            progressBar.visibility = View.GONE
            Glide.with(this)
                .asGif()
                .load(url)
                .placeholder(R.drawable.bg_card_curve)
                .error(R.drawable.bg_card_curve)
                .into(imageView)
            return
        }
        Glide.with(this)
            .load(url)
            .placeholder(R.drawable.bg_card_curve)
            .error(R.drawable.bg_card_curve)
            .into(object : CustomTarget<Drawable>() {
                override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                    progressBar.visibility = View.GONE
                    imageView.setImageDrawable(resource)
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    progressBar.visibility = View.GONE
                }

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    progressBar.visibility = View.GONE
                    imageView.setImageDrawable(errorDrawable)
                }
            })
    }

    private fun downloadGif() {
        if (TextUtils.isEmpty(mediaUrl)) return
        progressBar.visibility = View.VISIBLE
        Executors.newSingleThreadExecutor().execute {
            var ok = false
            try {
                val connection = URL(mediaUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 20000
                connection.readTimeout = 30000
                connection.connect()
                if (connection.responseCode in 200..299) {
                    connection.inputStream.use { input ->
                        ok = saveGifBytesToGallery(input)
                    }
                }
                connection.disconnect()
            } catch (_: Exception) {
                ok = false
            }
            runOnUiThread {
                progressBar.visibility = View.GONE
                Toast.makeText(
                    this,
                    if (ok) R.string.download_successfully else R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveGifBytesToGallery(input: InputStream): Boolean {
        return try {
            val fileName = "alhawa_gif_${System.currentTimeMillis()}.gif"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/gif")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AlHawaNajd")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    input.copyTo(out)
                } ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "AlHawaNajd"
                )
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out -> input.copyTo(out) }
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun downloadImage() {
        if (TextUtils.isEmpty(mediaUrl)) return
        progressBar.visibility = View.VISIBLE
        Glide.with(this)
            .asBitmap()
            .load(mediaUrl)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    val ok = saveBitmapToGallery(resource)
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@ChatImageViewerActivity,
                        if (ok) R.string.download_successfully else R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    progressBar.visibility = View.GONE
                }

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@ChatImageViewerActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun downloadVideo() {
        if (TextUtils.isEmpty(mediaUrl)) return
        progressBar.visibility = View.VISIBLE
        Executors.newSingleThreadExecutor().execute {
            val ok = saveVideoToGallery(mediaUrl)
            runOnUiThread {
                progressBar.visibility = View.GONE
                Toast.makeText(
                    this,
                    if (ok) R.string.download_successfully else R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveBitmapToGallery(bitmap: Bitmap): Boolean {
        val fileName = "AlHawaNajd_${System.currentTimeMillis()}.jpg"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AlHawaNajd")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                } ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
                true
            } else {
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "AlHawaNajd"
                )
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun saveVideoToGallery(source: String): Boolean {
        return try {
            val fileName = "AlHawaNajd_${System.currentTimeMillis()}.mp4"
            if (source.startsWith("http")) {
                val connection = (URL(source).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    connect()
                }
                connection.inputStream.use { input ->
                    writeVideoStream(input, fileName)
                }
            } else {
                val file = File(source)
                if (!file.exists()) return false
                file.inputStream().use { input ->
                    writeVideoStream(input, fileName)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun writeVideoStream(input: InputStream, fileName: String): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/AlHawaNajd")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            contentResolver.openOutputStream(uri)?.use { out ->
                input.copyTo(out)
            } ?: return false
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            contentResolver.update(uri, values, null, null)
            true
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                "AlHawaNajd"
            )
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                input.copyTo(out)
            }
            true
        }
    }

    /**
     * Formats ISO / UTC chat time as:
     * Today 12:10 PM · Yesterday 12:10 PM · Fri 15, 12:10 PM
     */
    private fun formatViewerTimeLabel(raw: String?): String {
        if (raw.isNullOrBlank()) return defaultTimeLabel()

        val ms = AppUtils.utcToMillis(raw)
        if (ms <= 0L) {
            // Already a human label (e.g. "12:10 PM") — wrap as Today if needed
            val trimmed = raw.trim()
            if (trimmed.contains("Today", ignoreCase = true)
                || trimmed.contains("Yesterday", ignoreCase = true)
            ) {
                return trimmed
            }
            return "${getString(R.string.today)} $trimmed"
        }

        val timePart = AppUtils.getChatTime(this, raw).orEmpty().ifBlank {
            SimpleDateFormat("h:mm a", Locale.US).apply {
                timeZone = TimeZone.getDefault()
            }.format(Date(ms))
        }

        val msgCal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = ms }
        val today = Calendar.getInstance(TimeZone.getDefault())
        if (isSameDay(msgCal, today)) {
            return "${getString(R.string.today)} $timePart"
        }
        val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        if (isSameDay(msgCal, yesterday)) {
            return "${getString(R.string.yesterday)} $timePart"
        }

        val dayPart = SimpleDateFormat("EEE d", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }.format(Date(ms))
        return "$dayPart , $timePart"
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun defaultTimeLabel(): String {
        val time = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        return "${getString(R.string.today)} $time"
    }

    private fun releasePlayer() {
        uiHandler.removeCallbacks(progressTicker)
        playerView.player = null
        exoPlayer?.release()
        exoPlayer = null
    }

    override fun onStop() {
        super.onStop()
        exoPlayer?.playWhenReady = false
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_IMAGE_URL = "chat_image_url"
        const val EXTRA_THUMB_URL = "chat_thumb_url"
        const val EXTRA_SENDER_NAME = "chat_sender_name"
        const val EXTRA_SENDER_IMAGE = "chat_sender_image"
        const val EXTRA_TIME_LABEL = "chat_time_label"
        const val EXTRA_IS_VIDEO = "chat_is_video"
        const val EXTRA_IS_GIF = "chat_is_gif"
    }
}
