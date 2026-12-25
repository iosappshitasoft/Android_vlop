package com.app.alhawanajd.home

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

/**
 * Optional single-item header for the video poll inside the comments RecyclerView.
 * Keeps poll + comments on one scroller without changing CommentAdapter.
 */
class CommentPollHeaderAdapter : RecyclerView.Adapter<CommentPollHeaderAdapter.Holder>() {

    private var pollRoot: View? = null
    private var showing = false

    fun attach(pollView: View) {
        pollRoot = pollView
    }

    fun setShowing(show: Boolean) {
        if (showing == show) return
        showing = show
        if (show) notifyItemInserted(0) else notifyItemRemoved(0)
    }

    fun isShowing(): Boolean = showing

    override fun getItemCount(): Int = if (showing && pollRoot != null) 1 else 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = pollRoot ?: error("Poll root not attached")
        (v.parent as? ViewGroup)?.removeView(v)
        if (v.layoutParams !is RecyclerView.LayoutParams) {
            v.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        v.visibility = View.VISIBLE
        return Holder(v)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        // Content updated by VideoCommentPollBinder on the same view.
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView)
}
