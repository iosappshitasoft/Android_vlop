package com.app.alhawanajd.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.R
import com.app.model.playlist.PlaylistListItem

/**
 * Horizontal profile playlists + trailing "View All" chip.
 * Java-friendly listeners (NewProfileFragment is Java).
 */
class ProfilePlaylistsChipAdapter(
    private val items: List<PlaylistListItem>,
    private val onPlaylistClick: OnPlaylistClickListener?,
    private val onViewAllClick: OnViewAllClickListener?
) : RecyclerView.Adapter<ProfilePlaylistsChipAdapter.VH>() {

    fun interface OnPlaylistClickListener {
        fun onPlaylistClick(item: PlaylistListItem)
    }

    fun interface OnViewAllClickListener {
        fun onViewAllClick()
    }

    companion object {
        private const val TYPE_PLAYLIST = 0
        private const val TYPE_VIEW_ALL = 1
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivPlay: ImageView = view.findViewById(R.id.ivPlay)
        val txtName: TextView = view.findViewById(R.id.txtName)
    }

    override fun getItemCount(): Int {
        // Always append "View All" when there is at least one playlist
        return if (items.isEmpty()) 0 else items.size + 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position >= items.size) TYPE_VIEW_ALL else TYPE_PLAYLIST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profile_playlist_chip, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val ctx = holder.itemView.context
        if (getItemViewType(position) == TYPE_VIEW_ALL) {
            holder.ivPlay.visibility = View.GONE
            holder.txtName.text = ctx.getString(R.string.view_all_playlists)
            holder.txtName.setTextColor(ContextCompat.getColor(ctx, R.color.colorPrimary))
            holder.itemView.setOnClickListener { onViewAllClick?.onViewAllClick() }
        } else {
            val item = items[position]
            holder.ivPlay.visibility = View.VISIBLE
            holder.txtName.text = item.name.orEmpty()
            holder.txtName.setTextColor(ContextCompat.getColor(ctx, R.color.white))
            holder.itemView.setOnClickListener { onPlaylistClick?.onPlaylistClick(item) }
        }
    }
}
