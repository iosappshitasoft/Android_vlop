package com.app.alhawanajd.profile

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.content.res.ColorStateList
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
import com.app.alhawanajd.MultipleVideoActivity
import com.app.alhawanajd.R
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.playlist.DeletePlaylistRequest
import com.app.model.playlist.GetPlaylistDetailRequest
import com.app.model.playlist.GetPlaylistDetailResponse
import com.app.model.playlist.PlaylistApiResponse
import com.app.model.playlist.PlaylistDetailVideo
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Playlist videos sheet — shown only when MultipleVideoActivity is opened from a playlist.
 * Does not alter the normal myvideos / ForYou flow.
 */
object PlaylistVideosBottomSheet {

    const val REQ_EDIT_PLAYLIST = 2201

    fun interface OnDismissed {
        fun onDismissed()
    }

    fun interface OnPeekInfo {
        fun onInfo(name: String, count: Int)
    }

    /** Active open sheet — used to refresh order after EditPlaylist returns. */
    private var activeSession: ActiveSession? = null

    private class ActiveSession(
        val activity: Activity,
        val playlistId: String,
        val txtName: TextView,
        val txtCount: TextView,
        val progress: ProgressBar,
        val items: ArrayList<PlaylistDetailVideo>,
        val adapter: SheetAdapter,
        val currentVideoId: String?,
        val onPeekInfo: OnPeekInfo?
    ) {
        fun refresh() {
            loadVideos(
                activity,
                playlistId,
                txtName,
                txtCount,
                progress,
                items,
                adapter,
                currentVideoId,
                onPeekInfo
            )
        }
    }

    /** Re-fetch getplaylistvideos for the currently open playlist sheet (order/count). */
    @JvmStatic
    fun refreshActiveSheet() {
        activeSession?.refresh()
    }

    @JvmStatic
    @JvmOverloads
    fun showIfPlaylist(
        activity: Activity,
        onDismissed: OnDismissed? = null,
        onPeekInfo: OnPeekInfo? = null
    ) {
        val playlistId = activity.intent?.getStringExtra(Constants.TAG_PLAYLIST_ID)
        if (TextUtils.isEmpty(playlistId)) return

        val playlistName = activity.intent?.getStringExtra(Constants.TAG_PLAYLIST_NAME).orEmpty()
        // Prefer live player position after user scrolls (not stale open intent)
        val currentVideoId = if (activity is MultipleVideoActivity) {
            activity.getCurrentPlayingVideoId()
                ?: activity.intent?.getStringExtra(Constants.TAG_VIDEO_ID)
        } else {
            activity.intent?.getStringExtra(Constants.TAG_VIDEO_ID)
        }

        // Use transparent sheet frame (AddSoundsBottomDialog) so rounded black layout
        // is not backed by the default white BottomSheet container corners.
        val dialog = BottomSheetDialog(activity, R.style.AddSoundsBottomDialog)
        val view = LayoutInflater.from(activity).inflate(R.layout.bottom_sheet_playlist_videos, null)
        dialog.setContentView(view)
        dialog.setCanceledOnTouchOutside(true)
        dialog.setOnShowListener {
            // Kill default white sheet frame so rounded black layout has no white corners
            val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.setBackgroundResource(android.R.color.transparent)
            (sheet?.parent as? View)?.setBackgroundResource(android.R.color.transparent)
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            dialog.window?.navigationBarColor = android.graphics.Color.TRANSPARENT
        }
        dialog.setOnDismissListener {
            activeSession = null
            onDismissed?.onDismissed()
        }

        val txtName = view.findViewById<TextView>(R.id.txtPlaylistName)
        val txtCount = view.findViewById<TextView>(R.id.txtPostCount)
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerSheetVideos)
        val progress = view.findViewById<ProgressBar>(R.id.sheetProgress)
        val btnClose = view.findViewById<ImageView>(R.id.btnClose)
        val btnMore = view.findViewById<ImageView>(R.id.btnMore)

        txtName.text = playlistName
        val initialCount = activity.intent?.getIntExtra(Constants.TAG_PLAYLIST_COUNT, 0) ?: 0
        txtCount.text = activity.getString(R.string.music_posts_count, initialCount.toString())
        btnClose.setOnClickListener { dialog.dismiss() }
        // OthersProfile playlist → hide Edit/more. Own profile (NewProfile) keeps btnMore.
        val playlistOwnerId = activity.intent?.getStringExtra(Constants.TAG_TAGID)
        val isOwnPlaylist = TextUtils.isEmpty(playlistOwnerId)
            || TextUtils.equals(playlistOwnerId, GetSet.getUserId())
        btnMore.visibility = if (isOwnPlaylist) View.VISIBLE else View.GONE
        btnMore.setOnClickListener {
            if (!isOwnPlaylist) return@setOnClickListener
            showPlaylistMoreSheet(
                activity,
                playlistId!!,
                txtName.text?.toString().orEmpty().ifEmpty { playlistName }
            )
        }

        val items = ArrayList<PlaylistDetailVideo>()
        val adapter = SheetAdapter(items, currentVideoId) { video, index ->
            dialog.dismiss()
            openVideoFromPlaylist(
                activity,
                playlistId!!,
                playlistName.ifEmpty { txtName.text.toString() },
                video,
                index
            )
        }
        recycler.layoutManager = LinearLayoutManager(activity)
        recycler.adapter = adapter

        activeSession = ActiveSession(
            activity,
            playlistId!!,
            txtName,
            txtCount,
            progress,
            items,
            adapter,
            currentVideoId,
            onPeekInfo
        )

        loadVideos(
            activity,
            playlistId,
            txtName,
            txtCount,
            progress,
            items,
            adapter,
            currentVideoId,
            onPeekInfo,
            recycler
        )
        dialog.show()
    }

    /** White more-menu sheet (Edit / Change name / Delete) — matches playlist more reference. */
    private fun showPlaylistMoreSheet(activity: Activity, playlistId: String, playlistName: String) {
        val moreDialog = BottomSheetDialog(activity, R.style.SecondaryBottomSheet)
        val moreView = LayoutInflater.from(activity).inflate(R.layout.bottom_sheet_playlist_more, null)
        moreDialog.setContentView(moreView)
        moreDialog.setCanceledOnTouchOutside(true)
        moreDialog.setOnShowListener {
            val sheet = moreDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.setBackgroundResource(android.R.color.transparent)
        }

        moreView.findViewById<View>(R.id.rowEditPlaylist).setOnClickListener {
            moreDialog.dismiss()
            val intent = Intent(activity, EditPlaylistActivity::class.java)
            intent.putExtra(EditPlaylistActivity.EXTRA_PLAYLIST_ID, playlistId)
            intent.putExtra(EditPlaylistActivity.EXTRA_PLAYLIST_NAME, playlistName)
            activity.startActivityForResult(intent, REQ_EDIT_PLAYLIST)
            activity.overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
        }
        moreView.findViewById<View>(R.id.rowChangePlaylistName).setOnClickListener {
            moreDialog.dismiss()
            val intent = Intent(activity, NamePlaylistActivity::class.java)
            intent.putExtra(NamePlaylistActivity.EXTRA_IS_EDIT, true)
            intent.putExtra(NamePlaylistActivity.EXTRA_PLAYLIST_ID, playlistId)
            intent.putExtra(NamePlaylistActivity.EXTRA_PLAYLIST_NAME, playlistName)
            activity.startActivityForResult(intent, REQ_EDIT_PLAYLIST)
            activity.overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
        }
        moreView.findViewById<View>(R.id.rowDeletePlaylist).setOnClickListener {
            moreDialog.dismiss()
            deletePlaylist(activity, playlistId)
        }

        moreDialog.show()
    }

    /** POST playlist/deleteplaylist → on success open PlaylistsListActivity. */
    private fun deletePlaylist(activity: Activity, playlistId: String) {
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(activity, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(playlistId)) {
            Toast.makeText(activity, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        val progress = ProgressDialog(activity).apply {
            setMessage(activity.getString(R.string.msg_please_wait))
            setCancelable(false)

            setOnShowListener {
                val progressBar = findViewById<ProgressBar>(android.R.id.progress)

                progressBar?.indeterminateTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(activity, R.color.colorPrimary)
                )
            }

            show()
        }

        val api = ApiClient.getClient().create(ApiInterface::class.java)
        api.deletePlaylist(DeletePlaylistRequest(userId, playlistId))
            .enqueue(object : Callback<PlaylistApiResponse> {
                override fun onResponse(
                    call: Call<PlaylistApiResponse>,
                    response: Response<PlaylistApiResponse>
                ) {
                    if (!activity.isFinishing) progress.dismiss()
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        Toast.makeText(
                            activity,
                            body.message ?: activity.getString(R.string.playlist_deleted),
                            Toast.LENGTH_SHORT
                        ).show()
                        activeSession = null
                        val intent = Intent(activity, PlaylistsListActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        activity.startActivity(intent)
                        activity.overridePendingTransition(
                            R.anim.anim_rtl_right_in,
                            R.anim.anim_rtl_right_out
                        )
                        if (activity is MultipleVideoActivity) {
                            activity.finish()
                        }
                    } else {
                        Toast.makeText(
                            activity,
                            body?.message ?: activity.getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<PlaylistApiResponse>, t: Throwable) {
                    if (!activity.isFinishing) progress.dismiss()
                    Toast.makeText(activity, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun loadVideos(
        activity: Activity,
        playlistId: String,
        txtName: TextView,
        txtCount: TextView,
        progress: ProgressBar,
        items: ArrayList<PlaylistDetailVideo>,
        adapter: SheetAdapter,
        currentVideoId: String?,
        onPeekInfo: OnPeekInfo?,
        recycler: RecyclerView? = null
    ) {
        // Shared by initial open + refresh after EditPlaylist reorder
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(activity, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        // NewProfile → login id; OthersProfile → profile id via TAG_TAGID (same as MultVideo).
        val userId = activity.intent?.getStringExtra(Constants.TAG_TAGID)
            ?.takeIf { !TextUtils.isEmpty(it) }
            ?: GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) return

        progress.visibility = View.VISIBLE
        val api = ApiClient.getClient().create(ApiInterface::class.java)
        api.getPlaylistDetailVideos(GetPlaylistDetailRequest(userId, playlistId, 0, 30))
            .enqueue(object : Callback<GetPlaylistDetailResponse> {
                override fun onResponse(
                    call: Call<GetPlaylistDetailResponse>,
                    response: Response<GetPlaylistDetailResponse>
                ) {
                    progress.visibility = View.GONE
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        if (!TextUtils.isEmpty(body.name)) {
                            txtName.text = body.name
                        }
                        val count = body.count ?: body.result?.size ?: 0
                        txtCount.text = activity.getString(R.string.music_posts_count, count.toString())
                        onPeekInfo?.onInfo(body.name ?: txtName.text.toString(), count)
                        items.clear()
                        items.addAll(body.result.orEmpty())
                        // Re-read live playing id in case user scrolled while sheet was loading
                        val playingId = if (activity is MultipleVideoActivity) {
                            activity.getCurrentPlayingVideoId() ?: currentVideoId
                        } else {
                            currentVideoId
                        }
                        adapter.selectedVideoId = playingId
                        adapter.notifyDataSetChanged()
                        // Scroll sheet so current playing row is visible/selected
                        if (recycler != null && !TextUtils.isEmpty(playingId)) {
                            val sel = items.indexOfFirst { it.videoId == playingId }
                            if (sel >= 0) {
                                recycler.post {
                                    recycler.scrollToPosition(sel)
                                }
                            }
                        }
                    } else {
                        Toast.makeText(
                            activity,
                            body?.message ?: activity.getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<GetPlaylistDetailResponse>, t: Throwable) {
                    progress.visibility = View.GONE
                    Toast.makeText(activity, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun openVideoFromPlaylist(
        activity: Activity,
        playlistId: String,
        playlistName: String,
        video: PlaylistDetailVideo,
        index: Int
    ) {
        val videoId = video.videoId ?: return

        if (activity is MultipleVideoActivity) {
            // Switch video only in the existing feed — no recreate / no profile pop
            activity.playPlaylistVideo(videoId, video.thumbnail, index + 1)
            return
        }

        val count = activity.intent?.getIntExtra(Constants.TAG_PLAYLIST_COUNT, 0) ?: 0
        val tagId = activity.intent?.getStringExtra(Constants.TAG_TAGID) ?: GetSet.getUserId()
        val type = activity.intent?.getStringExtra(Constants.TAG_TYPE) ?: Constants.TAG_MYVIDEOS
        val intent = Intent(activity, MultipleVideoActivity::class.java)
        intent.putExtra(Constants.TAG_TYPE, type)
        intent.putExtra(Constants.TAG_TAGID, tagId)
        intent.putExtra(Constants.TAG_VIDEO_ID, videoId)
        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, video.thumbnail)
        intent.putExtra(Constants.TAG_POSITION, index + 1)
        intent.putExtra(Constants.TAG_PLAYLIST_ID, playlistId)
        intent.putExtra(Constants.TAG_PLAYLIST_NAME, playlistName)
        intent.putExtra(Constants.TAG_PLAYLIST_COUNT, count)
        activity.startActivity(intent)
    }

    private class SheetAdapter(
        private val items: List<PlaylistDetailVideo>,
        var selectedVideoId: String?,
        private val onClick: (PlaylistDetailVideo, Int) -> Unit
    ) : RecyclerView.Adapter<SheetAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val rowRoot: View = view.findViewById(R.id.rowRoot)
            val ivThumb: ImageView = view.findViewById(R.id.ivThumb)
            val txtTitle: TextView = view.findViewById(R.id.txtTitle)
            val txtDesc: TextView = view.findViewById(R.id.txtDesc)
            val txtMeta: TextView = view.findViewById(R.id.txtMeta)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_playlist_sheet_video, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context
            val selected = !TextUtils.isEmpty(selectedVideoId) && selectedVideoId == item.videoId
            holder.rowRoot.setBackgroundColor(if (selected) 0xFF2B1830.toInt() else 0x00000000)

            holder.txtTitle.text = ctx.getString(R.string.playlist_post_number, position + 1)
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

            holder.itemView.setOnClickListener { onClick(item, position) }
        }
    }
}
