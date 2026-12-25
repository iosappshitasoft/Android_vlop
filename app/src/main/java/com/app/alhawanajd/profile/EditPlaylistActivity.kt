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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.MainActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.playlist.AddPlaylistVideosRequest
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
import java.util.Collections

/**
 * Edit playlist — list current videos (getplaylistvideos), remove / add / drag-reorder.
 */
class EditPlaylistActivity : BaseActivity() {

    companion object {
        const val EXTRA_PLAYLIST_ID = "extra_playlist_id"
        const val EXTRA_PLAYLIST_NAME = "extra_playlist_name"
        private const val PAGE_LIMIT = 30
        private const val REQ_REMOVE = 2101
        private const val REQ_ADD = 2102
    }

    private lateinit var recyclerVideos: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmpty: TextView
    private lateinit var btnRemoveVideos: MaterialButton
    private lateinit var btnAddVideos: MaterialButton

    private lateinit var apiInterface: ApiInterface
    private var playlistId: String = ""
    private var playlistName: String = ""
    private var loading = false
    private var orderDirty = false
    private var savingOrder = false
    /** True after reorder/add/remove so MultipleVideo sheet can refresh on back. */
    private var listChanged = false
    private val videos = ArrayList<PlaylistDetailVideo>()
    private lateinit var adapter: EditAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_playlist)

        playlistId = intent.getStringExtra(EXTRA_PLAYLIST_ID).orEmpty()
        playlistName = intent.getStringExtra(EXTRA_PLAYLIST_NAME).orEmpty()
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        recyclerVideos = findViewById(R.id.recyclerVideos)
        progressBar = findViewById(R.id.progressBar)
        txtEmpty = findViewById(R.id.txtEmpty)
        btnRemoveVideos = findViewById(R.id.btnRemoveVideos)
        btnAddVideos = findViewById(R.id.btnAddVideos)

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }

        adapter = EditAdapter(videos) { holder ->
            itemTouchHelper.startDrag(holder)
        }
        recyclerVideos.layoutManager = LinearLayoutManager(this)
        recyclerVideos.adapter = adapter
        setupDragReorder()

        btnBack.setOnClickListener { finishWithResult() }
        btnRemoveVideos.setOnClickListener {
            if (videos.isEmpty()) {
                Toast.makeText(this, R.string.no_videos, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, RemovePlaylistVideosActivity::class.java)
            intent.putExtra(RemovePlaylistVideosActivity.EXTRA_PLAYLIST_ID, playlistId)
            intent.putExtra(RemovePlaylistVideosActivity.EXTRA_PLAYLIST_NAME, playlistName)
            startActivityForResult(intent, REQ_REMOVE)
            overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
        }
        btnAddVideos.setOnClickListener {
            val existingIds = ArrayList(videos.mapNotNull { it.videoId }.filter { it.isNotEmpty() })
            val intent = Intent(this, SelectPlaylistVideosActivity::class.java)
            intent.putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_ID, playlistId)
            intent.putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_NAME, playlistName)
            intent.putExtra(SelectPlaylistVideosActivity.EXTRA_RETURN_ONLY, true)
            intent.putStringArrayListExtra(
                SelectPlaylistVideosActivity.EXTRA_EXISTING_VIDEO_IDS,
                existingIds
            )
            startActivityForResult(intent, REQ_ADD)
            overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
        }

        if (TextUtils.isEmpty(playlistId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        loadVideos()
    }

    private fun setupDragReorder() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun isLongPressDragEnabled(): Boolean = false

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false
                Collections.swap(videos, from, to)
                adapter.notifyItemMoved(from, to)
                orderDirty = true
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                // Finger released after drag — refresh POST numbers, then save order
                adapter.notifyDataSetChanged()
                if (orderDirty) {
                    orderDirty = false
                    savePlaylistOrder()
                }
            }
        }
        itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(recyclerVideos)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && (requestCode == REQ_REMOVE || requestCode == REQ_ADD)) {
            listChanged = true
            setResult(RESULT_OK)
            loadVideos()
        }
    }

    override fun onBackPressed() {
        finishWithResult()
    }

    private fun finishWithResult() {
        if (listChanged) setResult(RESULT_OK)
        finish()
    }

    /** No videos left in playlist → MainActivity profile tab (NewProfileFragment). */
    private fun goToProfileAndFinish() {
        videos.clear()
        adapter.notifyDataSetChanged()
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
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
                        val list = body.result.orEmpty()
                        // All videos removed → leave edit and return to profile
                        if (list.isEmpty()) {
                            goToProfileAndFinish()
                            return
                        }
                        if (!TextUtils.isEmpty(body.name)) {
                            playlistName = body.name.orEmpty()
                        }
                        videos.clear()
                        videos.addAll(list)
                        adapter.notifyDataSetChanged()
                        txtEmpty.visibility = View.GONE
                        btnRemoveVideos.isEnabled = true
                        btnRemoveVideos.alpha = 1f
                    } else {
                        // e.g. {"status":"false","message":"No videos found"} after delete-all
                        // → leave EditPlaylist (clear stack to Main) → NewProfileFragment
                        val msg = body?.message.orEmpty()
                        val noVideos = body != null
                            && !Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                            && msg.contains("No videos", ignoreCase = true)
                        if (noVideos) {
                            goToProfileAndFinish()
                        } else {
                            Toast.makeText(
                                this@EditPlaylistActivity,
                                body?.message ?: getString(R.string.something_went_wrong),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<GetPlaylistDetailResponse>, t: Throwable) {
                    loading = false
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@EditPlaylistActivity, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                }
            })
    }

    /** Persist drag order via addplaylistvideos (video_id array order matters). */
    private fun savePlaylistOrder() {
        if (savingOrder || videos.isEmpty()) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }
        val orderedIds = videos.mapNotNull { it.videoId }.filter { it.isNotEmpty() }
        if (orderedIds.isEmpty()) return

        savingOrder = true
        showLoading()
        apiInterface.addPlaylistVideos(AddPlaylistVideosRequest(userId, playlistId, orderedIds))
            .enqueue(object : Callback<PlaylistApiResponse> {
                override fun onResponse(
                    call: Call<PlaylistApiResponse>,
                    response: Response<PlaylistApiResponse>
                ) {
                    savingOrder = false
                    hideLoading()
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        listChanged = true
                        setResult(RESULT_OK)
                    } else {
                        Toast.makeText(
                            this@EditPlaylistActivity,
                            body?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                        loadVideos()
                    }
                }

                override fun onFailure(call: Call<PlaylistApiResponse>, t: Throwable) {
                    savingOrder = false
                    hideLoading()
                    Toast.makeText(this@EditPlaylistActivity, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                    loadVideos()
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
                                this@EditPlaylistActivity,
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

    private class EditAdapter(
        private val items: List<PlaylistDetailVideo>,
        private val onStartDrag: (RecyclerView.ViewHolder) -> Unit
    ) : RecyclerView.Adapter<EditAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val ivThumb: ImageView = view.findViewById(R.id.ivThumb)
            val txtTitle: TextView = view.findViewById(R.id.txtTitle)
            val txtDesc: TextView = view.findViewById(R.id.txtDesc)
            val txtMeta: TextView = view.findViewById(R.id.txtMeta)
            val ivDrag: ImageView = view.findViewById(R.id.ivDrag)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_edit_playlist_video, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context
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

            // Long-press drag handle only
            holder.ivDrag.setOnLongClickListener {
                onStartDrag(holder)
                true
            }
        }
    }
}
