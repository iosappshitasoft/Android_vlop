package com.app.alhawanajd.Video

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.R
import com.app.model.music.MusicCategory
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class CommercialCategoryAdapter(
    private val onClick: (MusicCategory, Int) -> Unit
) : RecyclerView.Adapter<CommercialCategoryAdapter.VH>() {

    private val items = mutableListOf<MusicCategory>()
    private var selectedId: String? = null

    fun setItems(list: List<MusicCategory>, selected: String?) {
        items.clear()
        items.addAll(list)
        selectedId = selected
        notifyDataSetChanged()
    }

    fun appendItems(list: List<MusicCategory>) {
        val start = items.size
        items.addAll(list)
        notifyItemRangeInserted(start, list.size)
    }

    fun setSelected(id: String?) {
        selectedId = id
        notifyDataSetChanged()
    }

    fun getItem(position: Int): MusicCategory? =
        if (position in items.indices) items[position] else null

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_commercial_category, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.txtName.text = item.name.orEmpty()
        val selected = item.id == selectedId
        holder.root.setBackgroundResource(
            if (selected) R.drawable.bg_commercial_category_selected
            else R.drawable.bg_commercial_category
        )
        Glide.with(holder.imgCover)
            .load(item.coverImage)
            .transform(CenterCrop(), RoundedCorners(8))
            .placeholder(R.drawable.bg_commercial_category)
            .error(R.drawable.bg_commercial_category)
            .into(holder.imgCover)
        holder.root.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onClick(items[pos], pos)
        }
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val root: LinearLayout = view.findViewById(R.id.categoryRoot)
        val imgCover: ImageView = view.findViewById(R.id.imgCover)
        val txtName: TextView = view.findViewById(R.id.txtName)
    }
}
