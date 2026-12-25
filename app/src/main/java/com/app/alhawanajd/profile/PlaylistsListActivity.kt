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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.MultipleVideoActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.playlist.DeletePlaylistRequest
import com.app.model.playlist.GetAllPlaylistsRequest
import com.app.model.playlist.GetAllPlaylistsResponse
import com.app.model.playlist.GetPlaylistDetailRequest
import com.app.model.playlist.GetPlaylistDetailResponse
import com.app.model.playlist.PlaylistApiResponse
import com.app.model.playlist.PlaylistListItem
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * All playlists for a user.
 * Own profile: current user (add videos when empty).
 * Others profile: EXTRA_PROFILE_USER_ID (view-only).
 */
class PlaylistsListActivity : BaseActivity() {

    companion object {
        private const val PAGE_LIMIT = 30
        const val EXTRA_PROFILE_USER_ID = "extra_profile_user_id"
    }

    private lateinit var recyclerPlaylists: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var apiInterface: ApiInterface

    private val items = ArrayList<PlaylistListItem>()
    private lateinit var adapter: PlaylistAdapter
    private var offset = 0
    private var loading = false
    private var hasMore = true
    private var progressDialog: ProgressDialog? = null
    private var opening = false
    /** Playlist owner (self or other profile). */
    private var targetUserId: String = ""
    private var isOtherProfile: Boolean = false
    /** Refresh only when list may have changed (create/edit/delete), not after just watching. */
    private var needsRefresh = true
    private var playlistsCall: Call<GetAllPlaylistsResponse>? = null
    private var loadGeneration = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlists_list)

        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        val extraUserId = intent.getStringExtra(EXTRA_PROFILE_USER_ID)
        targetUserId = if (!TextUtils.isEmpty(extraUserId)) {
            isOtherProfile = true
            extraUserId!!
        } else {
            isOtherProfile = false
            GetSet.getUserId().orEmpty()
        }

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        recyclerPlaylists = findViewById(R.id.recyclerPlaylists)
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }

        adapter = PlaylistAdapter(
            items = items,
            showMore = !isOtherProfile,
            onClick = { item -> onPlaylistClicked(item) },
            onMoreClick = { item -> showPlaylistMoreSheet(item) }
        )
        val layoutManager = LinearLayoutManager(this)
        recyclerPlaylists.layoutManager = layoutManager
        recyclerPlaylists.adapter = adapter
        recyclerPlaylists.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || loading || !hasMore) return
                val last = layoutManager.findLastVisibleItemPosition()
                if (last >= items.size - 4) loadPlaylists()
            }
        })

        btnBack.setOnClickListener { finish() }
    }

    /** Same white more sheet as playlist video peek (Edit / Change name / Delete). */
    private fun showPlaylistMoreSheet(item: PlaylistListItem) {
        val playlistId = item.playlistId
        if (TextUtils.isEmpty(playlistId)) return
        val playlistName = item.name.orEmpty()

        val moreDialog = BottomSheetDialog(this, R.style.SecondaryBottomSheet)
        val moreView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_playlist_more, null)
        moreDialog.setContentView(moreView)
        moreDialog.setCanceledOnTouchOutside(true)
        moreDialog.setOnShowListener {
            val sheet = moreDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.setBackgroundResource(android.R.color.transparent)
        }

        moreView.findViewById<View>(R.id.rowEditPlaylist).setOnClickListener {
            moreDialog.dismiss()
            needsRefresh = true
            startActivity(
                Intent(this, EditPlaylistActivity::class.java)
                    .putExtra(EditPlaylistActivity.EXTRA_PLAYLIST_ID, playlistId)
                    .putExtra(EditPlaylistActivity.EXTRA_PLAYLIST_NAME, playlistName)
            )
            overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
        }
        moreView.findViewById<View>(R.id.rowChangePlaylistName).setOnClickListener {
            moreDialog.dismiss()
            needsRefresh = true
            startActivity(
                Intent(this, NamePlaylistActivity::class.java)
                    .putExtra(NamePlaylistActivity.EXTRA_IS_EDIT, true)
                    .putExtra(NamePlaylistActivity.EXTRA_PLAYLIST_ID, playlistId)
                    .putExtra(NamePlaylistActivity.EXTRA_PLAYLIST_NAME, playlistName)
            )
            overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
        }
        moreView.findViewById<View>(R.id.rowDeletePlaylist).setOnClickListener {
            moreDialog.dismiss()
            deletePlaylist(playlistId!!)
        }

        moreDialog.show()
    }

    private fun deletePlaylist(playlistId: String) {
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(playlistId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        showLoading()
        apiInterface.deletePlaylist(DeletePlaylistRequest(userId, playlistId))
            .enqueue(object : Callback<PlaylistApiResponse> {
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
                            this@PlaylistsListActivity,
                            body.message ?: getString(R.string.playlist_deleted),
                            Toast.LENGTH_SHORT
                        ).show()
                        val index = items.indexOfFirst { it.playlistId == playlistId }
                        if (index >= 0) {
                            items.removeAt(index)
                            adapter.notifyItemRemoved(index)
                            adapter.notifyItemRangeChanged(index, items.size - index)
                        }
                        txtEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                        needsRefresh = true
                    } else {
                        Toast.makeText(
                            this@PlaylistsListActivity,
                            body?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<PlaylistApiResponse>, t: Throwable) {
                    hideLoading()
                    Toast.makeText(
                        this@PlaylistsListActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    override fun onResume() {
        super.onResume()
        // Keep cached list when returning from watching a playlist; only refetch when dirty/empty
        if (needsRefresh || items.isEmpty()) {
            needsRefresh = false
            refreshPlaylists()
        }
    }

    private fun refreshPlaylists() {
        offset = 0
        hasMore = true
        loading = false
        playlistsCall?.cancel()
        loadPlaylists()
    }

    private fun onPlaylistClicked(item: PlaylistListItem) {
        val playlistId = item.playlistId
        if (TextUtils.isEmpty(playlistId)) return

        val count = item.videoCount ?: 0
        if (count <= 0) {
            if (isOtherProfile) {
                Toast.makeText(this, R.string.no_videos_found, Toast.LENGTH_SHORT).show()
                return
            }
            // Own empty playlist → add videos (list may change)
            needsRefresh = true
            startActivity(
                Intent(this, SelectPlaylistVideosActivity::class.java)
                    .putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_ID, playlistId)
                    .putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_NAME, item.name)
            )
            overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
            return
        }

        // Has videos → open MultipleVideoActivity (same as myvideos) + playlist sheet
        // Viewing only — keep list cached on back
        openPlaylistInMultipleVideo(playlistId!!, item.name.orEmpty())
    }

    private fun openPlaylistInMultipleVideo(playlistId: String, playlistName: String) {
        if (opening) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        if (TextUtils.isEmpty(targetUserId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        opening = true
        showLoading()
        apiInterface.getPlaylistDetailVideos(GetPlaylistDetailRequest(targetUserId, playlistId, 0, 30))
            .enqueue(object : Callback<GetPlaylistDetailResponse> {
                override fun onResponse(
                    call: Call<GetPlaylistDetailResponse>,
                    response: Response<GetPlaylistDetailResponse>
                ) {
                    opening = false
                    hideLoading()
                    val body = response.body()
                    val first = body?.result?.firstOrNull()
                    val videoId = first?.videoId
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                        && !TextUtils.isEmpty(videoId)
                    ) {
                        val name = body.name ?: playlistName
                        val count = body.count ?: body.result?.size ?: 0
                        // Same extras pattern as MyVideosFragment → MultipleVideoActivity
                        val intent = Intent(this@PlaylistsListActivity, MultipleVideoActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        // Playlist MultVideo → always myvideos for getallvideos (even other profile)
                        intent.putExtra(Constants.TAG_TYPE, Constants.TAG_MYVIDEOS)
                        intent.putExtra(Constants.TAG_TAGID, targetUserId)
                        intent.putExtra(Constants.TAG_VIDEO_ID, videoId)
                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, first?.thumbnail)
                        intent.putExtra(Constants.TAG_POSITION, 1)
                        // Playlist-only extras (peek bar + sheet). Old myvideos path never sets these.
                        intent.putExtra(Constants.TAG_PLAYLIST_ID, playlistId)
                        intent.putExtra(Constants.TAG_PLAYLIST_NAME, name)
                        intent.putExtra(Constants.TAG_PLAYLIST_COUNT, count)
                        startActivity(intent)
                        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
                    } else {
                        Toast.makeText(
                            this@PlaylistsListActivity,
                            body?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<GetPlaylistDetailResponse>, t: Throwable) {
                    opening = false
                    hideLoading()
                    Toast.makeText(
                        this@PlaylistsListActivity,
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
                                this@PlaylistsListActivity,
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

    private fun loadPlaylists() {
        if (loading) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        if (TextUtils.isEmpty(targetUserId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        loading = true
        // Only show spinner when we have nothing to display yet — keep cached list visible otherwise
        if (offset == 0 && items.isEmpty()) {
            progressBar.visibility = View.VISIBLE
            txtEmpty.visibility = View.GONE
        }

        val generation = ++loadGeneration
        val requestOffset = offset
        playlistsCall = apiInterface.getAllPlaylists(
            GetAllPlaylistsRequest(targetUserId, requestOffset, PAGE_LIMIT)
        )
        playlistsCall?.enqueue(object : Callback<GetAllPlaylistsResponse> {
                override fun onResponse(
                    call: Call<GetAllPlaylistsResponse>,
                    response: Response<GetAllPlaylistsResponse>
                ) {
                    if (generation != loadGeneration) return
                    loading = false
                    progressBar.visibility = View.GONE
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        val list = body.result.orEmpty()
                        if (requestOffset == 0) items.clear()
                        items.addAll(list)
                        offset = items.size
                        hasMore = list.size >= PAGE_LIMIT
                        adapter.notifyDataSetChanged()
                        txtEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                    } else if (requestOffset == 0 && items.isEmpty()) {
                        // Only show empty when we truly have no cached rows
                        hasMore = false
                        txtEmpty.visibility = View.VISIBLE
                    } else if (requestOffset == 0
                        && body != null
                        && !Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                        && body.message.orEmpty().contains("No playlist", ignoreCase = true)
                    ) {
                        // Confirmed empty after delete
                        items.clear()
                        offset = 0
                        hasMore = false
                        adapter.notifyDataSetChanged()
                        txtEmpty.visibility = View.VISIBLE
                    }
                    // Else: keep cached items on transient/false responses
                }

                override fun onFailure(call: Call<GetAllPlaylistsResponse>, t: Throwable) {
                    if (call.isCanceled || generation != loadGeneration) return
                    loading = false
                    progressBar.visibility = View.GONE
                    if (items.isEmpty()) {
                        txtEmpty.visibility = View.VISIBLE
                        Toast.makeText(
                            this@PlaylistsListActivity,
                            R.string.something_went_wrong,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    // Keep cached list visible on network failure
                }
            })
    }

    private class PlaylistAdapter(
        private val items: List<PlaylistListItem>,
        private val showMore: Boolean,
        private val onClick: (PlaylistListItem) -> Unit,
        private val onMoreClick: (PlaylistListItem) -> Unit
    ) : RecyclerView.Adapter<PlaylistAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val ivCover: ImageView = view.findViewById(R.id.ivCover)
            val txtName: TextView = view.findViewById(R.id.txtName)
            val txtCount: TextView = view.findViewById(R.id.txtCount)
            val btnMore: ImageView = view.findViewById(R.id.btnMore)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_playlist_list, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context
            holder.txtName.text = item.name.orEmpty()
            val count = item.videoCount ?: 0
            holder.txtCount.text = ctx.getString(R.string.music_posts_count, count.toString())

            val cover = item.coverImage
            holder.ivCover.setPadding(0, 0, 0, 0)
            if (!TextUtils.isEmpty(cover)) {
                holder.ivCover.scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(holder.ivCover)
                    .load(cover)
                    .placeholder(R.mipmap.app_icon_new_foreground)
                    .error(R.mipmap.app_icon_new_foreground)
                    .centerCrop()
                    .into(holder.ivCover)
            } else {
                // Empty: fill full ivCover with app icon (no bg / no padding)
                Glide.with(holder.ivCover).clear(holder.ivCover)
                holder.ivCover.scaleType = ImageView.ScaleType.FIT_XY
                holder.ivCover.setImageResource(R.mipmap.app_icon_new_foreground)
            }
            holder.itemView.setOnClickListener { onClick(item) }
            if (showMore) {
                holder.btnMore.visibility = View.VISIBLE
                holder.btnMore.setOnClickListener { onMoreClick(item) }
            } else {
                holder.btnMore.visibility = View.GONE
                holder.btnMore.setOnClickListener(null)
            }
        }
    }
}
