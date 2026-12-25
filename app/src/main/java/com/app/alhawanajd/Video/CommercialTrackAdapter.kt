package com.app.alhawanajd.Video

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.R
import com.app.model.music.MusicTrack
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class CommercialTrackAdapter(
    private val onPlay: (MusicTrack, Int) -> Unit,
    private val onUse: (MusicTrack, Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_TRACK = 0
        private const val TYPE_FOOTER = 1
    }

    private val items = mutableListOf<MusicTrack>()
    private var playingTrackId: String? = null
    private var isPlaying: Boolean = false
    private var showFooterLoading: Boolean = false

    fun setItems(list: List<MusicTrack>) {
        val hadFooter = showFooterLoading
        items.clear()
        items.addAll(list)
        showFooterLoading = false
        notifyDataSetChanged()
        if (hadFooter) {
            // already cleared via notifyDataSetChanged
        }
    }

    fun appendItems(list: List<MusicTrack>) {
        val start = items.size
        items.addAll(list)
        notifyItemRangeInserted(start, list.size)
    }

    /** Bottom ProgressBar while load-more is in flight. */
    fun setFooterLoading(loading: Boolean) {
        if (showFooterLoading == loading) return
        val footerPos = items.size
        showFooterLoading = loading
        if (loading) {
            notifyItemInserted(footerPos)
        } else {
            notifyItemRemoved(footerPos)
        }
    }

    fun setPlaybackState(trackId: String?, playing: Boolean) {
        playingTrackId = trackId
        isPlaying = playing
        notifyItemRangeChanged(0, items.size)
    }

    override fun getItemCount(): Int = items.size + if (showFooterLoading) 1 else 0

    override fun getItemViewType(position: Int): Int {
        return if (showFooterLoading && position == items.size) TYPE_FOOTER else TYPE_TRACK
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_FOOTER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_loading, parent, false)
            FooterVH(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_commercial_track, parent, false)
            TrackVH(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is FooterVH) {
            holder.progress.visibility = View.VISIBLE
            return
        }
        if (holder !is TrackVH) return
        val item = items[position]
        holder.txtTitle.text = item.title.orEmpty()
        holder.txtArtist.text = item.artistsText()
        holder.txtDuration.text = item.durationText()
        // Keep 0-9 digits even in Arabic locale
        holder.txtDuration.textLocale = java.util.Locale.US
        Glide.with(holder.imgCover)
            .load(item.coverImage)
            .transform(CenterCrop(), RoundedCorners(12))
            .placeholder(R.drawable.bg_commercial_track_card)
            .error(R.drawable.bg_commercial_track_card)
            .into(holder.imgCover)

        val thisPlaying = item.trackId == playingTrackId && isPlaying
        holder.btnPlay.setImageResource(
            if (thisPlaying) R.drawable.ic_commercial_pause else R.drawable.ic_commercial_play
        )
        holder.btnPlay.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < items.size) onPlay(items[pos], pos)
        }
        holder.btnUse.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < items.size) onUse(items[pos], pos)
        }
    }

    class TrackVH(view: View) : RecyclerView.ViewHolder(view) {
        val imgCover: ImageView = view.findViewById(R.id.imgCover)
        val txtTitle: TextView = view.findViewById(R.id.txtTitle)
        val txtArtist: TextView = view.findViewById(R.id.txtArtist)
        val txtDuration: TextView = view.findViewById(R.id.txtDuration)
        val btnPlay: ImageView = view.findViewById(R.id.btnPlay)
        val btnUse: TextView = view.findViewById(R.id.btnUse)
    }

    class FooterVH(view: View) : RecyclerView.ViewHolder(view) {
        val progress: ProgressBar = view.findViewById(R.id.progressBar)
    }
}
