package com.app.alhawanajd.profile

import android.app.ProgressDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.playlist.AddPlaylistVideosRequest
import com.app.model.playlist.GetPlaylistVideosRequest
import com.app.model.playlist.PlaylistVideoItem
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Select public videos to add to a newly created playlist.
 */
class SelectPlaylistVideosActivity : BaseActivity() {

    companion object {
        const val EXTRA_PLAYLIST_ID = "extra_playlist_id"
        const val EXTRA_PLAYLIST_NAME = "extra_playlist_name"
        /** When true, after add finish back to caller (Edit playlist) instead of playlists list. */
        const val EXTRA_RETURN_ONLY = "extra_return_only"
        /** Existing playlist video ids — sent together with newly selected on Done (edit add flow). */
        const val EXTRA_EXISTING_VIDEO_IDS = "extra_existing_video_ids"
        private const val PAGE_LIMIT = 30
    }

    private lateinit var recyclerVideos: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var btnDone: MaterialButton

    private lateinit var apiInterface: ApiInterface
    private var playlistId: String = ""
    private var offset = 0
    private var loading = false
    private var hasMore = true

    private val videos = ArrayList<PlaylistVideoItem>()
    private val selectedIds = LinkedHashSet<String>()
    private val existingVideoIds = ArrayList<String>()
    private lateinit var adapter: VideoSelectAdapter
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_playlist_videos)

        playlistId = intent.getStringExtra(EXTRA_PLAYLIST_ID).orEmpty()
        existingVideoIds.clear()
        intent.getStringArrayListExtra(EXTRA_EXISTING_VIDEO_IDS)?.let { existingVideoIds.addAll(it) }
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        recyclerVideos = findViewById(R.id.recyclerVideos)
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)
        btnDone = findViewById(R.id.btnDone)

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }

        adapter = VideoSelectAdapter(videos, selectedIds) { item ->
            val id = item.videoId ?: return@VideoSelectAdapter
            if (selectedIds.contains(id)) selectedIds.remove(id) else selectedIds.add(id)
            adapter.notifyDataSetChanged()
            updateDoneButton()
        }

        val layoutManager = GridLayoutManager(this, 3)
        recyclerVideos.layoutManager = layoutManager
        recyclerVideos.adapter = adapter
        recyclerVideos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || loading || !hasMore) return
                val last = layoutManager.findLastVisibleItemPosition()
                if (last >= videos.size - 6) {
                    loadVideos()
                }
            }
        })

        btnBack.setOnClickListener { finish() }
        btnDone.setOnClickListener { submitSelectedVideos() }
        updateDoneButton()

        if (TextUtils.isEmpty(playlistId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        loadVideos()
    }

    private fun updateDoneButton() {
        val count = selectedIds.size
        // Keep Western digits (0,1,2) even when app language is Arabic
        btnDone.text = String.format(java.util.Locale.US, getString(R.string.done_count), count)
        btnDone.isEnabled = count > 0
        btnDone.alpha = if (count > 0) 1f else 0.5f
    }

    private fun loadVideos() {
        if (loading) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }
        loading = true
        if (offset == 0) progressBar.visibility = View.VISIBLE

        apiInterface.getPlaylistVideos(GetPlaylistVideosRequest(userId, offset, PAGE_LIMIT))
            .enqueue(object : Callback<com.app.model.playlist.PlaylistVideosResponse> {
                override fun onResponse(
                    call: Call<com.app.model.playlist.PlaylistVideosResponse>,
                    response: Response<com.app.model.playlist.PlaylistVideosResponse>
                ) {
                    loading = false
                    progressBar.visibility = View.GONE
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        val list = body.result.orEmpty()
                        if (offset == 0) videos.clear()
                        videos.addAll(list)
                        offset = videos.size
                        hasMore = list.size >= PAGE_LIMIT
                        adapter.notifyDataSetChanged()
                        txtEmpty.visibility = if (videos.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        if (videos.isEmpty()) {
                            /*Toast.makeText(
                                this@SelectPlaylistVideosActivity,
                                body?.message ?: getString(R.string.something_went_wrong),
                                Toast.LENGTH_SHORT
                            ).show()*/
                            txtEmpty.visibility = View.VISIBLE
                        }
                    }
                }

                override fun onFailure(
                    call: Call<com.app.model.playlist.PlaylistVideosResponse>,
                    t: Throwable
                ) {
                    loading = false
                    progressBar.visibility = View.GONE
                    if (videos.isEmpty()) {
                        txtEmpty.visibility = View.VISIBLE
                        Toast.makeText(
                            this@SelectPlaylistVideosActivity,
                            R.string.something_went_wrong,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })
    }

    private fun submitSelectedVideos() {
        if (selectedIds.isEmpty()) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(playlistId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        // Edit-add: keep previous playlist videos + newly selected (order: existing then new)
        val allIds = LinkedHashSet<String>()
        allIds.addAll(existingVideoIds)
        allIds.addAll(selectedIds)

        showLoading()
        apiInterface.addPlaylistVideos(
            AddPlaylistVideosRequest(userId, playlistId, ArrayList(allIds))
        ).enqueue(object : Callback<com.app.model.playlist.PlaylistApiResponse> {
            override fun onResponse(
                call: Call<com.app.model.playlist.PlaylistApiResponse>,
                response: Response<com.app.model.playlist.PlaylistApiResponse>
            ) {
                hideLoading()
                val body = response.body()
                if (response.isSuccessful
                    && body != null
                    && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                ) {
                    Toast.makeText(
                        this@SelectPlaylistVideosActivity,
                        body.message ?: getString(R.string.playlist_videos_added),
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    if (!intent.getBooleanExtra(EXTRA_RETURN_ONLY, false)) {
                        // Create-playlist flow → open all playlists list
                        startActivity(
                            Intent(this@SelectPlaylistVideosActivity, PlaylistsListActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        )
                        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
                    }
                    finish()
                } else {
                    Toast.makeText(
                        this@SelectPlaylistVideosActivity,
                        body?.message ?: getString(R.string.something_went_wrong),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<com.app.model.playlist.PlaylistApiResponse>,
                t: Throwable
            ) {
                hideLoading()
                Toast.makeText(
                    this@SelectPlaylistVideosActivity,
                    R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun showLoading() {
        if (progressDialog == null) {
            progressDialog = ProgressDialog(this).apply {
                setMessage(getString(R.string.msg_please_wait))
                setCancelable(false)

                setOnShowListener {
                    val progressBar = findViewById<ProgressBar>(
                        android.R.id.progress
                    )

                    progressBar?.indeterminateTintList =
                        ColorStateList.valueOf(
                            ContextCompat.getColor(
                                this@SelectPlaylistVideosActivity,
                                R.color.colorPrimary
                            )
                        )
                }
            }
        }
        progressDialog?.show()
    }

    private fun hideLoading() {
        progressDialog?.dismiss()
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    private class VideoSelectAdapter(
        private val items: List<PlaylistVideoItem>,
        private val selectedIds: Set<String>,
        private val onToggle: (PlaylistVideoItem) -> Unit
    ) : RecyclerView.Adapter<VideoSelectAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val ivThumb: ImageView = view.findViewById(R.id.ivThumb)
            val selectionBg: View = view.findViewById(R.id.selectionBg)
            val ivCheck: ImageView = view.findViewById(R.id.ivCheck)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_playlist_select_video, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val selected = selectedIds.contains(item.videoId)
            Glide.with(holder.ivThumb)
                .load(item.thumbnail)
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .centerCrop()
                .into(holder.ivThumb)

            if (selected) {
                holder.selectionBg.setBackgroundResource(R.drawable.bg_circle_primary_color)
                holder.ivCheck.visibility = View.VISIBLE
            } else {
                holder.selectionBg.setBackgroundResource(R.drawable.bg_radio_unselected)
                holder.ivCheck.visibility = View.GONE
            }
            holder.itemView.setOnClickListener { onToggle(item) }
        }
    }
}
