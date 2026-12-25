package com.app.alhawanajd.profile

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.playlist.DeletePlaylistVideosRequest
import com.app.model.playlist.GetPlaylistDetailRequest
import com.app.model.playlist.GetPlaylistDetailResponse
import com.app.model.playlist.PlaylistApiResponse
import com.app.model.playlist.PlaylistDetailVideo
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Multi-select playlist videos and remove via deleteplaylistvideos.
 */
class RemovePlaylistVideosActivity : BaseActivity() {

    companion object {
        const val EXTRA_PLAYLIST_ID = "extra_playlist_id"
        const val EXTRA_PLAYLIST_NAME = "extra_playlist_name"
        private const val PAGE_LIMIT = 30
    }

    private lateinit var recyclerVideos: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnRemove: MaterialButton

    private lateinit var apiInterface: ApiInterface
    private var playlistId: String = ""
    private var loading = false
    private val videos = ArrayList<PlaylistDetailVideo>()
    private val selectedIds = LinkedHashSet<String>()
    private lateinit var adapter: RemoveAdapter
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_remove_playlist_videos)

        playlistId = intent.getStringExtra(EXTRA_PLAYLIST_ID).orEmpty()
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        recyclerVideos = findViewById(R.id.recyclerVideos)
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)
        btnCancel = findViewById(R.id.btnCancel)
        btnRemove = findViewById(R.id.btnRemove)

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }

        adapter = RemoveAdapter(videos, selectedIds) { item ->
            val id = item.videoId ?: return@RemoveAdapter
            if (selectedIds.contains(id)) selectedIds.remove(id) else selectedIds.add(id)
            adapter.notifyDataSetChanged()
            updateRemoveButton()
        }
        recyclerVideos.layoutManager = LinearLayoutManager(this)
        recyclerVideos.adapter = adapter

        btnBack.setOnClickListener { finish() }
        btnCancel.setOnClickListener { finish() }
        btnRemove.setOnClickListener { deleteSelected() }
        updateRemoveButton()

        if (TextUtils.isEmpty(playlistId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        loadVideos()
    }

    private fun updateRemoveButton() {
        val count = selectedIds.size
        // Locale.US → always 0,1,2… (not Arabic-Indic ٠١٢) — same as SelectPlaylistVideos
        btnRemove.text = String.format(java.util.Locale.US, getString(R.string.remove_count), count)
        btnRemove.isEnabled = count > 0
        btnRemove.alpha = if (count > 0) 1f else 0.5f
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
        progressBar.visibility = View.VISIBLE
        apiInterface.getPlaylistDetailVideos(GetPlaylistDetailRequest(userId, playlistId, 0, PAGE_LIMIT))
            .enqueue(object : Callback<GetPlaylistDetailResponse> {
                override fun onResponse(
                    call: Call<GetPlaylistDetailResponse>,
                    response: Response<GetPlaylistDetailResponse>
                ) {
                    loading = false
                    progressBar.visibility = View.GONE
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        videos.clear()
                        videos.addAll(body.result.orEmpty())
                        selectedIds.clear()
                        adapter.notifyDataSetChanged()
                        updateRemoveButton()
                        txtEmpty.visibility = if (videos.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        Toast.makeText(
                            this@RemovePlaylistVideosActivity,
                            body?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<GetPlaylistDetailResponse>, t: Throwable) {
                    loading = false
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@RemovePlaylistVideosActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun deleteSelected() {
        if (selectedIds.isEmpty()) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        showLoading()
        apiInterface.deletePlaylistVideos(
            DeletePlaylistVideosRequest(userId, playlistId, ArrayList(selectedIds))
        ).enqueue(object : Callback<PlaylistApiResponse> {
            override fun onResponse(
                call: Call<PlaylistApiResponse>,
                response: Response<PlaylistApiResponse>
            ) {
                hideLoading()
                val body = response.body()
                if (response.isSuccessful
                    && body != null
                    && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                ) {
                    Toast.makeText(
                        this@RemovePlaylistVideosActivity,
                        body.message ?: getString(R.string.playlist_videos_removed),
                        Toast.LENGTH_SHORT
                    ).show()
                    // After remove → open all playlists list
                    startActivity(
                        Intent(this@RemovePlaylistVideosActivity, PlaylistsListActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    )
                    overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@RemovePlaylistVideosActivity,
                        body?.message ?: getString(R.string.something_went_wrong),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<PlaylistApiResponse>, t: Throwable) {
                hideLoading()
                Toast.makeText(
                    this@RemovePlaylistVideosActivity,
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

    private class RemoveAdapter(
        private val items: List<PlaylistDetailVideo>,
        private val selectedIds: Set<String>,
        private val onClick: (PlaylistDetailVideo) -> Unit
    ) : RecyclerView.Adapter<RemoveAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val selectionBg: View = view.findViewById(R.id.selectionBg)
            val ivCheck: ImageView = view.findViewById(R.id.ivCheck)
            val ivThumb: ImageView = view.findViewById(R.id.ivThumb)
            val txtTitle: TextView = view.findViewById(R.id.txtTitle)
            val txtDesc: TextView = view.findViewById(R.id.txtDesc)
            val txtMeta: TextView = view.findViewById(R.id.txtMeta)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_remove_playlist_video, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context
            val selected = !TextUtils.isEmpty(item.videoId) && selectedIds.contains(item.videoId)

            holder.selectionBg.setBackgroundResource(
                if (selected) R.drawable.circle_primary_bg_new else R.drawable.bg_playlist_unselect
            )
            holder.ivCheck.visibility = if (selected) View.VISIBLE else View.GONE

            holder.txtTitle.text = String.format(
                java.util.Locale.US,
                ctx.getString(R.string.playlist_post_number),
                position + 1
            )
            holder.txtDesc.text = item.description.orEmpty()
            val duration = item.playbackDuration.orEmpty()
            val views = item.views.orEmpty()
            holder.txtMeta.text = when {
                duration.isNotEmpty() && views.isNotEmpty() ->
                    ctx.getString(R.string.playlist_video_meta, duration, views)
                duration.isNotEmpty() -> duration
                views.isNotEmpty() -> ctx.getString(R.string.playlist_views_only, views)
                else -> ""
            }

            Glide.with(holder.ivThumb)
                .load(item.thumbnail)
                .placeholder(R.drawable.bg_rounded_card)
                .error(R.drawable.bg_rounded_card)
                .centerCrop()
                .into(holder.ivThumb)

            holder.itemView.setOnClickListener { onClick(item) }
        }
    }
}
