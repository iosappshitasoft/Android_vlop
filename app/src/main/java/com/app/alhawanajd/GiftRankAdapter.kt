package com.app.alhawanajd

import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

data class GiftRankItem(
    val rank: Int,
    val name: String,
    val status: String,
    val coins: String,
    val imageUrl: String? = null,
    val avatarRes: Int = R.drawable.default_profile_image
)

class GiftRankAdapter(
    private val items: MutableList<GiftRankItem> = mutableListOf()
) : RecyclerView.Adapter<GiftRankAdapter.Holder>() {

    fun submit(list: List<GiftRankItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gift_rank, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtRank: TextView = itemView.findViewById(R.id.txtRank)
        private val imgAvatar: ImageView = itemView.findViewById(R.id.imgAvatar)
        private val txtName: TextView = itemView.findViewById(R.id.txtName)
        private val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        private val txtCoins: TextView = itemView.findViewById(R.id.txtCoins)

        fun bind(item: GiftRankItem) {
            txtRank.text = item.rank.toString()
            txtName.text = item.name
            if (TextUtils.isEmpty(item.status)) {
                txtStatus.visibility = View.GONE
            } else {
                txtStatus.visibility = View.VISIBLE
                txtStatus.text = item.status
            }
            txtCoins.text = item.coins
            if (!TextUtils.isEmpty(item.imageUrl)) {
                Glide.with(imgAvatar)
                    .load(item.imageUrl)
                    .placeholder(item.avatarRes)
                    .error(item.avatarRes)
                    .into(imgAvatar)
            } else {
                imgAvatar.setImageResource(item.avatarRes)
            }
        }
    }
}
