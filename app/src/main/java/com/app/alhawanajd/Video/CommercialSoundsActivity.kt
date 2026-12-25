package com.app.alhawanajd.Video

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.BaseFragmentActivity
import com.app.alhawanajd.R
import com.app.camera.audioimage.SimpleWaveformView
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.music.MusicCategory
import com.app.model.music.MusicCategoryResponse
import com.app.model.music.MusicLibraryRequest
import com.app.model.music.MusicLibraryResponse
import com.app.model.music.MusicPreviewRequest
import com.app.model.music.MusicPreviewResponse
import com.app.model.music.MusicSearchRequest
import com.app.model.music.MusicSelectRequest
import com.app.model.music.MusicSelectResponse
import com.app.model.music.MusicTrack
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.slider.RangeSlider
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.util.Locale
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Commercial / Epidemic music picker.
 * Categories → library/search → preview → select → trim sheet → return for existing post flow.
 */
class CommercialSoundsActivity : BaseFragmentActivity() {

    companion object {
        private const val TAG = "CommercialSounds"
        private const val CATEGORY_LIMIT = 10
        private const val TRACK_LIMIT = 20
        private const val SEARCH_DELAY_MS = 450L
    }

    private lateinit var api: ApiInterface
    private lateinit var btnBack: ImageButton
    private lateinit var edtSearch: EditText
    private lateinit var rvCategories: RecyclerView
    private lateinit var rvTracks: RecyclerView
    private lateinit var progress: ProgressBar

    private lateinit var categoryAdapter: CommercialCategoryAdapter
    private lateinit var trackAdapter: CommercialTrackAdapter

    private val categories = mutableListOf<MusicCategory>()
    private var selectedCategory: MusicCategory? = null
    private var categoryOffset = 0
    private var categoryLoading = false
    private var categoryHasMore = true

    private var trackOffset = 0
    private var trackLoading = false
    private var trackHasMore = true
    private var isSearchMode = false
    private var searchTerm = ""

    private var exoPlayer: ExoPlayer? = null
    private var playingTrackId: String? = null
    private var selectDialog: ProgressDialog? = null

    private val searchHandler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable {
        val term = edtSearch.text?.toString()?.trim().orEmpty()
        if (term.isEmpty()) {
            isSearchMode = false
            selectedCategory?.let { loadLibrary(it, reset = true) }
        } else {
            isSearchMode = true
            searchTerm = term
            searchTracks(term, reset = true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_commercial_sounds)
        api = ApiClient.getClient().create(ApiInterface::class.java)

        btnBack = findViewById(R.id.btnBack)
        edtSearch = findViewById(R.id.edtSearch)
        rvCategories = findViewById(R.id.rvCategories)
        rvTracks = findViewById(R.id.rvTracks)
        progress = findViewById(R.id.progress)

        btnBack.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        btnBack.setOnClickListener { finish() }

        // Arabic: typing starts at the search icon (start/right), not the far left
        if (LocaleManager.isRTL()) {
            edtSearch.textDirection = View.TEXT_DIRECTION_RTL
            edtSearch.textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            edtSearch.gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
        } else {
            edtSearch.textDirection = View.TEXT_DIRECTION_LTR
            edtSearch.textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            edtSearch.gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
        }

        categoryAdapter = CommercialCategoryAdapter { cat, _ ->
            if (isSearchMode) {
                edtSearch.setText("")
                isSearchMode = false
            }
            selectedCategory = cat
            categoryAdapter.setSelected(cat.id)
            loadLibrary(cat, reset = true)
        }
        rvCategories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCategories.adapter = categoryAdapter
        rvCategories.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
                val last = lm.findLastVisibleItemPosition()
                if (last >= categories.size - 2) {
                    loadCategories(false)
                }
            }
        })

        trackAdapter = CommercialTrackAdapter(
            onPlay = { track, _ -> togglePreview(track) },
            onUse = { track, _ -> selectTrack(track) }
        )
        rvTracks.layoutManager = LinearLayoutManager(this)
        rvTracks.adapter = trackAdapter
        rvTracks.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
                val last = lm.findLastVisibleItemPosition()
                val total = trackAdapter.itemCount
                if (last >= total - 3) {
                    if (isSearchMode) searchTracks(searchTerm, reset = false)
                    else selectedCategory?.let { loadLibrary(it, reset = false) }
                }
            }
        })

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchHandler.removeCallbacks(searchRunnable)
                searchHandler.postDelayed(searchRunnable, SEARCH_DELAY_MS)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        exoPlayer = ExoPlayer.Builder(this).build().also { player ->
            player.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    trackAdapter.setPlaybackState(playingTrackId, isPlaying)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        playingTrackId = null
                        trackAdapter.setPlaybackState(null, false)
                    }
                }
            })
        }

        loadCategories(true)
    }

    private fun showLoading(show: Boolean) {
        progress.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun loadCategories(reset: Boolean) {
        if (categoryLoading) return
        if (!reset && !categoryHasMore) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        if (reset) {
            categoryOffset = 0
            categoryHasMore = true
            categories.clear()
        }
        categoryLoading = true
        if (reset) showLoading(true)

        api.getMusicCategories(CATEGORY_LIMIT, categoryOffset)
            .enqueue(object : Callback<MusicCategoryResponse> {
                override fun onResponse(
                    call: Call<MusicCategoryResponse>,
                    response: Response<MusicCategoryResponse>
                ) {
                    categoryLoading = false
                    showLoading(false)
                    val body = response.body()
                    val list = body?.categories.orEmpty()
                    if (response.isSuccessful && Constants.TAG_TRUE.equals(body?.status, true)) {
                        if (reset) {
                            categories.clear()
                            categories.addAll(list)
                            categoryAdapter.setItems(categories, null)
                            if (categories.isNotEmpty()) {
                                selectedCategory = categories[0]
                                categoryAdapter.setSelected(selectedCategory?.id)
                                loadLibrary(selectedCategory!!, reset = true)
                            }
                        } else {
                            categories.addAll(list)
                            categoryAdapter.appendItems(list)
                        }
                        categoryOffset += list.size
                        categoryHasMore = list.size >= CATEGORY_LIMIT
                    } else if (reset) {
                        Toast.makeText(
                            this@CommercialSoundsActivity,
                            R.string.something_went_wrong,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<MusicCategoryResponse>, t: Throwable) {
                    categoryLoading = false
                    showLoading(false)
                    Log.e(TAG, "getMusicCategories", t)
                    Toast.makeText(
                        this@CommercialSoundsActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadLibrary(category: MusicCategory, reset: Boolean) {
        if (trackLoading) return
        if (!reset && !trackHasMore) return
        val userId = GetSet.getUserId()
        val collectionId = category.id
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(collectionId)) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        if (reset) {
            trackOffset = 0
            trackHasMore = true
            stopPreview()
        }
        trackLoading = true
        if (reset) {
            showLoading(true)
            trackAdapter.setFooterLoading(false)
        } else {
            trackAdapter.setFooterLoading(true)
        }

        val req = MusicLibraryRequest(
            userId = userId,
            collectionId = collectionId!!,
            offset = trackOffset,
            limit = TRACK_LIMIT
        )
        api.getMusicLibrary(req).enqueue(object : Callback<MusicLibraryResponse> {
            override fun onResponse(
                call: Call<MusicLibraryResponse>,
                response: Response<MusicLibraryResponse>
            ) {
                trackLoading = false
                showLoading(false)
                trackAdapter.setFooterLoading(false)
                val body = response.body()
                val list = body?.sounds.orEmpty()
                if (response.isSuccessful && Constants.TAG_TRUE.equals(body?.status, true)) {
                    if (reset) trackAdapter.setItems(list) else trackAdapter.appendItems(list)
                    trackOffset += list.size
                    trackHasMore = list.size >= TRACK_LIMIT
                } else if (reset) {
                    trackAdapter.setItems(emptyList())
                }
            }

            override fun onFailure(call: Call<MusicLibraryResponse>, t: Throwable) {
                trackLoading = false
                showLoading(false)
                trackAdapter.setFooterLoading(false)
                Log.e(TAG, "getMusicLibrary", t)
            }
        })
    }

    private fun searchTracks(term: String, reset: Boolean) {
        if (trackLoading) return
        if (!reset && !trackHasMore) return
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || term.isEmpty()) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        if (reset) {
            trackOffset = 0
            trackHasMore = true
            stopPreview()
        }
        trackLoading = true
        if (reset) {
            showLoading(true)
            trackAdapter.setFooterLoading(false)
        } else {
            trackAdapter.setFooterLoading(true)
        }

        val req = MusicSearchRequest(
            userId = userId,
            term = term,
            offset = trackOffset,
            limit = TRACK_LIMIT
        )
        api.searchMusic(req).enqueue(object : Callback<MusicLibraryResponse> {
            override fun onResponse(
                call: Call<MusicLibraryResponse>,
                response: Response<MusicLibraryResponse>
            ) {
                trackLoading = false
                showLoading(false)
                trackAdapter.setFooterLoading(false)
                val body = response.body()
                val list = body?.sounds.orEmpty()
                if (response.isSuccessful && Constants.TAG_TRUE.equals(body?.status, true)) {
                    if (reset) trackAdapter.setItems(list) else trackAdapter.appendItems(list)
                    trackOffset += list.size
                    trackHasMore = list.size >= TRACK_LIMIT
                } else if (reset) {
                    trackAdapter.setItems(emptyList())
                }
            }

            override fun onFailure(call: Call<MusicLibraryResponse>, t: Throwable) {
                trackLoading = false
                showLoading(false)
                trackAdapter.setFooterLoading(false)
                Log.e(TAG, "searchMusic", t)
            }
        })
    }

    private fun togglePreview(track: MusicTrack) {
        val trackId = track.trackId ?: return
        val player = exoPlayer ?: return

        // Same track → pause/resume
        if (playingTrackId == trackId) {
            if (player.isPlaying) {
                player.pause()
                trackAdapter.setPlaybackState(trackId, false)
            } else {
                player.play()
                trackAdapter.setPlaybackState(trackId, true)
            }
            return
        }

        // Different track → fetch preview URL then play
        val userId = GetSet.getUserId() ?: return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        showLoading(true)
        api.previewMusic(MusicPreviewRequest(userId, trackId))
            .enqueue(object : Callback<MusicPreviewResponse> {
                override fun onResponse(
                    call: Call<MusicPreviewResponse>,
                    response: Response<MusicPreviewResponse>
                ) {
                    showLoading(false)
                    val body = response.body()
                    val url = body?.previewUrl
                    if (response.isSuccessful
                        && Constants.TAG_TRUE.equals(body?.status, true)
                        && !url.isNullOrEmpty()
                    ) {
                        playingTrackId = trackId
                        player.stop()
                        player.clearMediaItems()
                        player.setMediaItem(MediaItem.fromUri(url))
                        player.prepare()
                        player.play()
                        trackAdapter.setPlaybackState(trackId, true)
                    } else {
                        Toast.makeText(
                            this@CommercialSoundsActivity,
                            R.string.something_went_wrong,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<MusicPreviewResponse>, t: Throwable) {
                    showLoading(false)
                    Log.e(TAG, "previewMusic", t)
                    Toast.makeText(
                        this@CommercialSoundsActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun selectTrack(track: MusicTrack) {
        val trackId = track.trackId ?: return
        val userId = GetSet.getUserId() ?: return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        stopPreview()
        selectDialog = ProgressDialog(this).apply {
            setMessage(getString(R.string.msg_please_wait))
            setCancelable(false)
            show()
        }
        val req = MusicSelectRequest(
            userId = userId,
            trackId = trackId,
            intTitle = selectedCategory?.name,
            intIcon = selectedCategory?.coverImage
        )
        api.selectMusic(req).enqueue(object : Callback<MusicSelectResponse> {
            override fun onResponse(
                call: Call<MusicSelectResponse>,
                response: Response<MusicSelectResponse>
            ) {
                dismissSelectDialog()
                val body = response.body()
                if (response.isSuccessful
                    && Constants.TAG_TRUE.equals(body?.status, true)
                    && !body?.soundId.isNullOrEmpty()
                    && !body?.soundUrl.isNullOrEmpty()
                ) {
                    // Open trim sheet — Done returns to caller with sound_id + trimmed path
                    showTrimAudioSheet(
                        soundId = body!!.soundId!!,
                        soundUrl = body.soundUrl!!,
                        title = body.title ?: track.title,
                        coverImage = body.coverImage ?: track.coverImage,
                        durationSec = body.duration ?: track.duration
                    )
                } else {
                    Toast.makeText(
                        this@CommercialSoundsActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<MusicSelectResponse>, t: Throwable) {
                dismissSelectDialog()
                Log.e(TAG, "selectMusic", t)
                Toast.makeText(
                    this@CommercialSoundsActivity,
                    R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    /**
     * Trim selected commercial sound (same layout as mixer).
     * Does not alter ImageAndAudioMixer / UploadSound trim code.
     */
    private fun showTrimAudioSheet(
        soundId: String,
        soundUrl: String,
        title: String?,
        coverImage: String?,
        durationSec: Int?
    ) {
        val dialog = BottomSheetDialog(this, R.style.AddSoundsBottomDialog)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_trim_audio, null)
        dialog.setContentView(view)
        dialog.setOnShowListener {
            val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.setBackgroundResource(android.R.color.transparent)
            (view.parent as? View)?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)

        val btnCloseTrim = view.findViewById<ImageButton>(R.id.btnCloseTrim)
        val btnDelete = view.findViewById<ImageButton>(R.id.btnDeleteAudio)
        val btnDone = view.findViewById<TextView>(R.id.btnDone)
        val imgArt = view.findViewById<ImageView>(R.id.imgArt)
        val txtTitle = view.findViewById<TextView>(R.id.txtTitle)
        val volumeSeek = view.findViewById<SeekBar>(R.id.volumeSeek)
        val trimSlider = view.findViewById<RangeSlider>(R.id.trimSlider)
        val btnPlay = view.findViewById<ImageButton>(R.id.btnPlay)
        val trimContainer = view.findViewById<FrameLayout>(R.id.trimContainer)
        val handleLeft = view.findViewById<ImageView>(R.id.handleLeft)
        val handleRight = view.findViewById<ImageView>(R.id.handleRight)
        val waveformView = view.findViewById<SimpleWaveformView>(R.id.waveformView)
        val txtStartTime = view.findViewById<TextView>(R.id.txtStartTime)
        val txtEndTime = view.findViewById<TextView>(R.id.txtEndTime)
        val txtDuration = view.findViewById<TextView>(R.id.txtDuration)

        txtTitle.text = title ?: getString(R.string.audio_name)
        if (!coverImage.isNullOrEmpty()) {
            Glide.with(imgArt).load(coverImage).into(imgArt)
        } else {
            imgArt.setImageResource(R.drawable.ic_music_note_white)
        }

        Thread {
            val inputFile = copyUrlToCache(soundUrl)
            runOnUiThread {
                if (inputFile == null || !inputFile.exists()) {
                    Toast.makeText(this, R.string.unable_to_open_audio, Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }
                setupTrimPlayer(
                    dialog, view, inputFile, soundId, title, coverImage, durationSec,
                    btnCloseTrim, btnDelete, btnDone, volumeSeek, trimSlider, btnPlay,
                    trimContainer, handleLeft, handleRight, waveformView,
                    txtStartTime, txtEndTime, txtDuration
                )
            }
        }.start()

        dialog.show()
    }

    private fun copyUrlToCache(url: String): File? {
        return try {
            val out = File(cacheDir, "commercial_${System.currentTimeMillis()}.m4a")
            URL(url).openStream().use { input ->
                FileOutputStream(out).use { output -> input.copyTo(output) }
            }
            out
        } catch (e: Exception) {
            Log.e(TAG, "copyUrlToCache", e)
            null
        }
    }

    private fun setupTrimPlayer(
        dialog: BottomSheetDialog,
        view: View,
        inputFile: File,
        soundId: String,
        title: String?,
        coverImage: String?,
        durationSec: Int?,
        btnCloseTrim: ImageButton?,
        btnDelete: ImageButton,
        btnDone: TextView,
        volumeSeek: SeekBar,
        trimSlider: RangeSlider,
        btnPlay: ImageButton,
        trimContainer: FrameLayout,
        handleLeft: ImageView,
        handleRight: ImageView,
        waveformView: SimpleWaveformView,
        txtStartTime: TextView?,
        txtEndTime: TextView?,
        txtDuration: TextView?
    ) {
        var mediaPlayer: MediaPlayer? = null
        var startSec = 0f
        var endSec = 0f
        var isPlaying = false
        var isFinished = false
        var pollingRunnable: Runnable? = null

        fun formatTime(seconds: Float): String {
            val total = seconds.toInt()
            return String.format(Locale.US, "%d:%02d", total / 60, total % 60)
        }

        fun updateTimeDisplay() {
            txtStartTime?.text = formatTime(startSec)
            txtEndTime?.text = formatTime(endSec)
            txtDuration?.text = formatTime(endSec - startSec)
        }

        fun updateHandlePositions() {
            val values = trimSlider.values
            if (values.size < 2) return
            val vf = trimSlider.valueFrom
            val vt = trimSlider.valueTo
            if (vt <= vf) return
            val width = trimContainer.width.takeIf { it > 0 } ?: return
            val leftW = handleLeft.width.takeIf { it > 0 } ?: 0
            val rightW = handleRight.width.takeIf { it > 0 } ?: 0
            val padding = trimContainer.paddingLeft + trimContainer.paddingRight
            val available = width - padding - leftW
            val leftFrac = ((values[0] - vf) / (vt - vf)).coerceIn(0f, 1f)
            val rightFrac = ((values[1] - vf) / (vt - vf)).coerceIn(0f, 1f)
            handleLeft.x = padding + (leftFrac * available)
            handleRight.x = padding + (rightFrac * available) - rightW
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(inputFile.absolutePath)
                setOnPreparedListener { mp ->
                    val durationMs = mp.duration.coerceAtLeast(1)
                    val durationS = durationMs / 1000f
                    trimSlider.valueFrom = 0f
                    trimSlider.valueTo = durationS
                    trimSlider.stepSize = 0f
                    trimSlider.setLabelFormatter { v ->
                        val t = v.toInt()
                        String.format(Locale.US, "%d:%02d", t / 60, t % 60)
                    }
                    val defaultEnd = min(15f, durationS)
                    trimSlider.values = listOf(0f, defaultEnd)
                    startSec = 0f
                    endSec = defaultEnd
                    trimContainer.post {
                        updateHandlePositions()
                        updateTimeDisplay()
                    }
                }
                setOnCompletionListener {
                    isPlaying = false
                    isFinished = true
                    btnPlay.setImageResource(android.R.drawable.ic_media_play)
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e(TAG, "preparePlayer", e)
            Toast.makeText(this, R.string.preview_failed, Toast.LENGTH_SHORT).show()
            return
        }

        volumeSeek.max = 100
        volumeSeek.progress = 50
        volumeSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val vol = progress / 100f
                mediaPlayer?.setVolume(vol, vol)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        trimSlider.addOnChangeListener { _, _, _ ->
            val values = trimSlider.values
            if (values.size >= 2) {
                startSec = values[0]
                endSec = values[1]
                updateHandlePositions()
                updateTimeDisplay()
            }
        }

        btnPlay.setOnClickListener {
            val mp = mediaPlayer ?: return@setOnClickListener
            if (isFinished) {
                try {
                    mp.seekTo((startSec * 1000).toInt())
                    isFinished = false
                } catch (_: Exception) {
                }
            }
            if (!isPlaying) {
                try {
                    mp.seekTo((startSec * 1000).toInt())
                    mp.start()
                    isPlaying = true
                    btnPlay.setImageResource(android.R.drawable.ic_media_pause)
                    waveformView.visibility = View.VISIBLE
                    trimSlider.visibility = View.GONE
                    val barCount = (trimContainer.width / 6).coerceAtLeast(50).coerceAtMost(200)
                    waveformView.initializeWaveform(barCount)
                    pollingRunnable = object : Runnable {
                        override fun run() {
                            if (!isPlaying || mediaPlayer == null) return
                            try {
                                if (mediaPlayer!!.isPlaying
                                    && mediaPlayer!!.currentPosition >= (endSec * 1000).toInt()
                                ) {
                                    mediaPlayer!!.pause()
                                    isPlaying = false
                                    isFinished = true
                                    btnPlay.setImageResource(android.R.drawable.ic_media_play)
                                    waveformView.visibility = View.GONE
                                    trimSlider.visibility = View.VISIBLE
                                } else if (isPlaying) {
                                    val t = System.currentTimeMillis() / 100.0
                                    val amp = (0.3f + (sin(t) * 0.3f + Random.nextFloat() * 0.2f))
                                        .coerceIn(0.1, 1.0)
                                    waveformView.updateAmplitude(amp)
                                    btnPlay.postDelayed(this, 50)
                                }
                            } catch (_: Exception) {
                                isPlaying = false
                                isFinished = true
                                btnPlay.setImageResource(android.R.drawable.ic_media_play)
                            }
                        }
                    }
                    btnPlay.postDelayed(pollingRunnable!!, 50)
                } catch (_: Exception) {
                }
            } else {
                mp.pause()
                isPlaying = false
                pollingRunnable?.let { btnPlay.removeCallbacks(it) }
                btnPlay.setImageResource(android.R.drawable.ic_media_play)
                waveformView.visibility = View.GONE
                trimSlider.visibility = View.VISIBLE
            }
        }

        btnCloseTrim?.setOnClickListener { dialog.dismiss() }
        btnDelete.setOnClickListener { dialog.dismiss() }

        btnDone.setOnClickListener {
            btnDone.isEnabled = false
            btnPlay.isEnabled = false
            btnDelete.isEnabled = false
            view.findViewById<ProgressBar>(R.id.progressTrim)?.visibility = View.VISIBLE
            btnDone.text = getString(R.string.trimming)
            try { mediaPlayer?.pause() } catch (_: Exception) {}

            val out = File(cacheDir, "trim_${System.currentTimeMillis()}.m4a")
            val cmd = arrayOf(
                "-y", "-ss", startSec.toString(), "-to", endSec.toString(),
                "-i", inputFile.absolutePath, "-c:a", "aac", "-b:a", "192k", out.absolutePath
            ).joinToString(" ")

            FFmpegKit.executeAsync(cmd) { session ->
                val ok = ReturnCode.isSuccess(session.returnCode)
                runOnUiThread {
                    btnDone.isEnabled = true
                    btnPlay.isEnabled = true
                    btnDelete.isEnabled = true
                    view.findViewById<ProgressBar>(R.id.progressTrim)?.visibility = View.GONE
                    btnDone.text = getString(R.string.done)
                    if (ok && out.exists()) {
                        // Usual return for trimmer/mixer post flow
                        val intent = Intent().apply {
                            putExtra(Constants.TAG_SOUND_ID, soundId)
                            putExtra(Constants.TAG_SOUND_URL, out.absolutePath)
                            putExtra(Constants.TAG_SONG_TITLE, title)
                            putExtra(
                                Constants.TAG_SOUND_DURATION,
                                (endSec - startSec).toInt().toString()
                            )
                            putExtra(Constants.TAG_SONG_ALBUM, coverImage)
                            putExtra("already_trimmed", true)
                            putExtra(Constants.TAG_COMMERCIAL_AUDIO, true)
                        }
                        setResult(Activity.RESULT_OK, intent)
                        dialog.dismiss()
                        finish()
                    } else {
                        Toast.makeText(this, R.string.trim_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        dialog.setOnDismissListener {
            isPlaying = false
            pollingRunnable?.let { btnPlay.removeCallbacks(it) }
            try { mediaPlayer?.stop() } catch (_: Exception) {}
            try { mediaPlayer?.release() } catch (_: Exception) {}
            mediaPlayer = null
        }
    }

    private fun dismissSelectDialog() {
        try {
            if (selectDialog?.isShowing == true) selectDialog?.dismiss()
        } catch (_: Exception) {
        }
        selectDialog = null
    }

    private fun stopPreview() {
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        playingTrackId = null
        trackAdapter.setPlaybackState(null, false)
    }

    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }

    override fun onDestroy() {
        searchHandler.removeCallbacks(searchRunnable)
        dismissSelectDialog()
        exoPlayer?.release()
        exoPlayer = null
        super.onDestroy()
    }

    override fun onNetworkChanged(isConnected: Boolean) {}
}
