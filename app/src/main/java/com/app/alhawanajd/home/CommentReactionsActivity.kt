package com.app.alhawanajd.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.App
import com.app.alhawanajd.BaseFragmentActivity
import com.app.alhawanajd.R
import com.app.alhawanajd.databinding.ActivityCommentReactionsBinding
import com.app.alhawanajd.profile.OthersProfileActivity
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.CommentReaction
import com.app.model.CommentReactionsListResponse
import com.app.model.GetSet
import com.app.utils.AppUtils
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView
import com.r0adkll.slidr.Slidr
import com.r0adkll.slidr.model.SlidrConfig
import com.r0adkll.slidr.model.SlidrPosition
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class CommentReactionsActivity : BaseFragmentActivity() {

    companion object {
        private const val EXTRA_COMMENT_ID = "comment_id"
        private const val EXTRA_VIDEO_ID = "video_id"
        private const val EXTRA_SELECTED = "selected_reaction"
        private const val EXTRA_TOTAL = "reaction_total"
        private const val EXTRA_EMOJIS = "reaction_emojis"
        private const val EXTRA_COUNTS = "reaction_counts"
        private const val PAGE_LIMIT = 20

        @JvmStatic
        fun start(
            context: Context,
            commentId: String,
            videoId: String?,
            selectedReaction: String?,
            reactionTotal: Int,
            reactions: List<CommentReaction>?
        ) {
            val emojis = ArrayList<String>()
            val counts = ArrayList<Int>()
            reactions?.forEach { r ->
                if (!r.reaction.isNullOrBlank() && r.count > 0) {
                    emojis.add(r.reaction)
                    counts.add(r.count)
                }
            }
            context.startActivity(
                Intent(context, CommentReactionsActivity::class.java).apply {
                    putExtra(EXTRA_COMMENT_ID, commentId)
                    putExtra(EXTRA_VIDEO_ID, videoId)
                    putExtra(EXTRA_SELECTED, selectedReaction)
                    putExtra(EXTRA_TOTAL, reactionTotal)
                    putStringArrayListExtra(EXTRA_EMOJIS, emojis)
                    putIntegerArrayListExtra(EXTRA_COUNTS, counts)
                }
            )
        }
    }

    private lateinit var binding: ActivityCommentReactionsBinding
    private lateinit var api: ApiInterface
    private lateinit var filterAdapter: FilterAdapter
    private lateinit var reactorAdapter: ReactorAdapter

    private var commentId: String = ""
    private var selectedReaction: String = ""
    private var reactionTotal: Int = 0
    private val filters = mutableListOf<CommentReaction>()
    private val reactors = mutableListOf<CommentReactionsListResponse.Reactor>()

    private var offset = 0
    private var isLoading = false
    private var hasMore = true
    private var requestSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommentReactionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Slidr.attach(
            this,
            SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400f)
                .distanceThreshold(0.25f)
                .build()
        )

        api = ApiClient.getClient().create(ApiInterface::class.java)
        commentId = intent.getStringExtra(EXTRA_COMMENT_ID).orEmpty()
        selectedReaction = intent.getStringExtra(EXTRA_SELECTED).orEmpty()
        reactionTotal = intent.getIntExtra(EXTRA_TOTAL, 0)

        val emojis = intent.getStringArrayListExtra(EXTRA_EMOJIS).orEmpty()
        val counts = intent.getIntegerArrayListExtra(EXTRA_COUNTS).orEmpty()
        filters.clear()
        for (i in emojis.indices) {
            val count = counts.getOrNull(i) ?: 0
            if (count > 0) {
                filters.add(CommentReaction(emojis[i], count))
            }
        }
        if (selectedReaction.isEmpty()) {
            selectedReaction = filters.firstOrNull()?.reaction.orEmpty()
        }
        if (reactionTotal <= 0) {
            reactionTotal = filters.sumOf { it.count }
        }

        binding.btnBack.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        binding.btnBack.setOnClickListener {
            App.preventMultipleClick(it)
            finish()
        }
        updateTitle()

        filterAdapter = FilterAdapter(filters) { reaction ->
            if (selectedReaction == reaction) return@FilterAdapter
            selectedReaction = reaction
            filterAdapter.setSelected(selectedReaction)
            loadReactors(reset = true, showSwipe = true)
        }
        binding.rvFilters.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvFilters.adapter = filterAdapter
        filterAdapter.setSelected(selectedReaction)

        reactorAdapter = ReactorAdapter(reactors) { reactor ->
            openProfile(reactor)
        }
        binding.rvReactors.layoutManager = LinearLayoutManager(this)
        binding.rvReactors.adapter = reactorAdapter
        binding.rvReactors.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || isLoading || !hasMore) return
                val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
                if (lm.findLastVisibleItemPosition() >= reactors.size - 3) {
                    loadReactors(reset = false)
                }
            }
        })

        binding.swipeRefresh.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.colorPrimary)
        )
        binding.swipeRefresh.setOnRefreshListener {
            loadReactors(reset = true, showSwipe = true)
        }

        if (commentId.isEmpty() || selectedReaction.isEmpty()) {
            updateEmptyState()
            return
        }
        loadReactors(reset = true, showSwipe = true)
    }

    private fun updateTitle() {
        // Always Western digits (0-9), not Arabic-Indic ٠-٩
        val count = String.format(Locale.US, "%d", reactionTotal)
        binding.txtTitle.text = getString(R.string.comment_reactions_title, count)
        binding.txtTitle.textLocale = Locale.US
    }

    private fun loadReactors(reset: Boolean, showSwipe: Boolean = false) {
        if (isLoading && !reset) return
        if (commentId.isEmpty() || selectedReaction.isEmpty()) return

        if (!NetworkReceiver.isConnected()) {
            binding.swipeRefresh.isRefreshing = false
            binding.progressBar.visibility = View.GONE
            if (reset) {
                reactors.clear()
                reactorAdapter.notifyDataSetChanged()
            }
            updateEmptyState()
            return
        }

        if (reset) {
            offset = 0
            hasMore = true
            if (showSwipe) {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = true
            } else if (reactors.isEmpty()) {
                binding.progressBar.visibility = View.VISIBLE
            }
        } else if (!hasMore) {
            return
        }

        isLoading = true
        val seq = ++requestSeq
        val map = HashMap<String, String>()
        map["user_id"] = GetSet.getUserId().orEmpty()
        map["comment_id"] = commentId
        map["reaction"] = selectedReaction
        map["offset"] = offset.toString()
        map["limit"] = PAGE_LIMIT.toString()

        api.getCommentReactions(map).enqueue(object : Callback<CommentReactionsListResponse> {
            override fun onResponse(
                call: Call<CommentReactionsListResponse>,
                response: Response<CommentReactionsListResponse>
            ) {
                if (seq != requestSeq) return
                isLoading = false
                binding.swipeRefresh.isRefreshing = false
                binding.progressBar.visibility = View.GONE

                val body = response.body()
                if (response.isSuccessful &&
                    body?.status.equals(Constants.TAG_TRUE, ignoreCase = true)
                ) {
                    if (body!!.reactionTotal > 0) {
                        reactionTotal = body!!.reactionTotal
                        updateTitle()
                    }
                    body!!.reactions?.takeIf { it.isNotEmpty() }?.let { list ->
                        filters.clear()
                        filters.addAll(list.filter { !it.reaction.isNullOrBlank() && it.count > 0 })
                        filterAdapter.notifyDataSetChanged()
                        filterAdapter.setSelected(selectedReaction)
                    }
                    val page = body!!.result.orEmpty()
                    if (reset) reactors.clear()
                    reactors.addAll(page)
                    offset = reactors.size
                    hasMore = page.size >= PAGE_LIMIT
                    reactorAdapter.notifyDataSetChanged()
                } else if (reset) {
                    reactors.clear()
                    reactorAdapter.notifyDataSetChanged()
                    hasMore = false
                }
                updateEmptyState()
            }

            override fun onFailure(call: Call<CommentReactionsListResponse>, t: Throwable) {
                if (seq != requestSeq) return
                isLoading = false
                binding.swipeRefresh.isRefreshing = false
                binding.progressBar.visibility = View.GONE
                if (reset) {
                    reactors.clear()
                    reactorAdapter.notifyDataSetChanged()
                }
                updateEmptyState()
            }
        })
    }

    private fun updateEmptyState() {
        val empty = reactors.isEmpty()
        binding.nullLay.root.visibility = if (empty) View.VISIBLE else View.GONE
        binding.rvReactors.visibility = if (empty) View.GONE else View.VISIBLE
        if (empty) {
            binding.nullLay.nullImage.visibility = View.VISIBLE
            binding.nullLay.nullImage.setImageDrawable(
                ContextCompat.getDrawable(this, R.drawable.no_notification)
            )
            binding.nullLay.nullText.setText(R.string.comment_reactions_empty)
        }
    }

    private fun openProfile(reactor: CommentReactionsListResponse.Reactor) {
        val userId = reactor.userId ?: return
        startActivity(
            Intent(this, OthersProfileActivity::class.java).apply {
                putExtra(Constants.TAG_USER_ID, userId)
                putExtra(Constants.TAG_USER_IMAGE, reactor.userImage)
            }
        )
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        AppUtils.showSnack(applicationContext, binding.parentLay, isConnected)
    }

    private class FilterAdapter(
        private val items: List<CommentReaction>,
        private val onSelect: (String) -> Unit
    ) : RecyclerView.Adapter<FilterAdapter.VH>() {

        private var selected: String = ""

        fun setSelected(emoji: String) {
            selected = emoji
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_comment_reaction_filter, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val emoji = item.reaction.orEmpty()
            holder.chip.text = String.format(Locale.US, "%s %d", emoji, item.count)
            holder.chip.textLocale = Locale.US
            val isSelected = emoji == selected
            holder.chip.setBackgroundResource(
                if (isSelected) R.drawable.bg_reaction_filter_chip_selected
                else R.drawable.bg_reaction_filter_chip
            )
            val lp = holder.chip.layoutParams as? ViewGroup.MarginLayoutParams
            lp?.marginEnd = (8 * holder.itemView.resources.displayMetrics.density).toInt()
            holder.chip.layoutParams = lp
            holder.chip.setOnClickListener { onSelect(emoji) }
        }

        class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val chip: TextView = itemView as TextView
        }
    }

    private class ReactorAdapter(
        private val items: List<CommentReactionsListResponse.Reactor>,
        private val onClick: (CommentReactionsListResponse.Reactor) -> Unit
    ) : RecyclerView.Adapter<ReactorAdapter.VH>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_comment_reactor, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val context = holder.itemView.context
            Glide.with(context)
                .load(item.userImage)
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.imgAvatar)

            holder.txtName.text = item.name.orEmpty()
            val handle = item.userName.orEmpty()
            holder.txtUserName.text = when {
                handle.isEmpty() -> ""
                handle.startsWith("@") -> handle
                else -> "@$handle"
            }
            // Black full-alpha textColor keeps emoji crisp (white/theme color makes them look dull)
            holder.txtReaction.setTextColor(0xFF000000.toInt())
            holder.txtReaction.setShadowLayer(0f, 0f, 0f, 0)
            holder.txtReaction.alpha = 1f
            holder.txtReaction.text = item.reaction.orEmpty()

            val rtl = LocaleManager.isRtlLanguage(context)
            val dir = if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            holder.itemView.layoutDirection = dir
            holder.txtName.textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            holder.txtUserName.textAlignment = View.TEXT_ALIGNMENT_VIEW_START

            holder.itemView.setOnClickListener { onClick(item) }
        }

        class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imgAvatar: RoundedImageView = itemView.findViewById(R.id.imgAvatar)
            val txtName: TextView = itemView.findViewById(R.id.txtName)
            val txtUserName: TextView = itemView.findViewById(R.id.txtUserName)
            val txtReaction: TextView = itemView.findViewById(R.id.txtReaction)
        }
    }
}
