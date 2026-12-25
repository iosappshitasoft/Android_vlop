package com.app.alhawanajd

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.databinding.ActivityActivityFeedBinding
import com.app.alhawanajd.profile.OthersProfileActivity
import com.app.external.TimeAgo
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.CategorizeNotificationsRequest
import com.app.model.CategorizedNotification
import com.app.model.CategorizedNotificationResponse
import com.app.model.CategorizedNotificationUser
import com.app.model.FollowRequest
import com.app.model.GetSet
import com.app.model.NewFollower
import com.app.model.NewFollowersRequest
import com.app.model.NewFollowersResponse
import com.app.utils.AppUtils
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView
import com.r0adkll.slidr.Slidr
import com.r0adkll.slidr.model.SlidrConfig
import com.r0adkll.slidr.model.SlidrPosition
import es.dmoral.toasty.Toasty
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ActivityFeedActivity : BaseFragmentActivity() {

    companion object {
        private const val PAGE_LIMIT = 30
        private const val TAB_ACTIVITY = 0
        private const val TAB_FOLLOWERS = 1
    }

    private data class FilterOption(
        val type: String,
        val labelRes: Int,
        val iconRes: Int
    )

    private lateinit var binding: ActivityActivityFeedBinding
    private lateinit var api: ApiInterface
    private lateinit var adapter: ActivityFeedAdapter
    private lateinit var followersAdapter: NewFollowersAdapter
    private lateinit var timeAgo: TimeAgo

    private val items = mutableListOf<CategorizedNotification>()
    private val followerItems = mutableListOf<NewFollower>()
    private var selectedTab = TAB_ACTIVITY
    private var activityFilterType = "all"
    private var offset = 0
    private var isLoading = false
    private var hasMore = true
    private var isFilterOpen = false
    private var emptyMessage: String? = null
    private var requestSeq = 0

    private val filterOptions = listOf(
        FilterOption("all", R.string.activity_filter_activity, R.drawable.ic_activity_filter_activity),
        FilterOption("like", R.string.activity_filter_like, R.drawable.ic_activity_filter_likes),
        FilterOption("comment", R.string.activity_filter_comment, R.drawable.ic_activity_filter_comments),
        FilterOption("mention", R.string.activity_filter_mention, R.drawable.ic_activity_filter_mentions)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivityFeedBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyAppLayoutDirection(binding.root)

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
        timeAgo = TimeAgo(this)

        binding.btnBack.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        binding.btnBack.setOnClickListener {
            App.preventMultipleClick(it)
            onBackPressedDispatcher.onBackPressed()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isFilterOpen) {
                    hideFilterMenu()
                } else {
                    finish()
                }
            }
        })

        adapter = ActivityFeedAdapter(
            items = items,
            timeAgo = timeAgo,
            onAvatarClick = { item -> openProfile(item) },
            onUserNameClick = { user -> openProfileUser(user) },
            onItemClick = { item -> openItem(item) }
        )
        followersAdapter = NewFollowersAdapter(
            items = followerItems,
            timeAgo = timeAgo,
            onItemClick = { follower -> openFollowerProfile(follower) },
            onFollowClick = { follower, position -> followBack(follower, position) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || isLoading || !hasMore) return
                val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
                val count = if (selectedTab == TAB_FOLLOWERS) followerItems.size else items.size
                if (lm.findLastVisibleItemPosition() >= count - 4) {
                    loadCurrentTab(reset = false)
                }
            }
        })

        binding.swipeRefresh.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.colorPrimary)
        )
        binding.swipeRefresh.setOnRefreshListener { loadCurrentTab(reset = true, showSwipeRefresh = true) }

        setupFilterRows()
        binding.filterDim.setOnClickListener { hideFilterMenu() }
        binding.filterPanel.setOnClickListener { /* consume */ }

        binding.tabActivity.setOnClickListener {
            if (selectedTab == TAB_ACTIVITY) {
                toggleFilterMenu()
            } else {
                hideFilterMenu()
                selectTab(TAB_ACTIVITY)
            }
        }
        binding.imgFilterArrow.setOnClickListener { toggleFilterMenu() }
        binding.tabFollowers.setOnClickListener {
            hideFilterMenu()
            selectTab(TAB_FOLLOWERS)
        }

        selectTab(TAB_ACTIVITY)
    }

    private fun setupFilterRows() {
        val rows = listOf(
            binding.rowFilterActivity,
            binding.rowFilterLikes,
            binding.rowFilterComments,
            binding.rowFilterMentions
        )
        filterOptions.forEachIndexed { index, option ->
            val row = rows[index]
            row.imgFilterIcon.setImageResource(option.iconRes)
            row.txtFilterLabel.setText(option.labelRes)
            row.root.setOnClickListener {
                val changed = activityFilterType != option.type
                activityFilterType = option.type
                hideFilterMenu()
                refreshFilterChecks()
                if (changed) {
                    loadNotifications(reset = true, showSwipeRefresh = true)
                }
            }
        }
        refreshFilterChecks()
    }

    private fun refreshFilterChecks() {
        val rows = listOf(
            binding.rowFilterActivity,
            binding.rowFilterLikes,
            binding.rowFilterComments,
            binding.rowFilterMentions
        )
        filterOptions.forEachIndexed { index, option ->
            rows[index].imgFilterCheck.visibility =
                if (activityFilterType == option.type) View.VISIBLE else View.GONE
        }
    }

    private fun selectTab(tab: Int) {
        selectedTab = tab
        val selectedColor = ContextCompat.getColor(this, R.color.colorWhite)
        val unselectedColor = Color.parseColor("#8F8F8F")
        val isActivity = tab == TAB_ACTIVITY

        binding.txtTabActivity.setTextColor(if (isActivity) selectedColor else unselectedColor)
        binding.txtTabFollowers.setTextColor(if (isActivity) unselectedColor else selectedColor)
        binding.txtTabActivity.typeface =
            ResourcesCompat.getFont(this, if (isActivity) R.font.outfit_semibold else R.font.outfit_medium)
        binding.txtTabFollowers.typeface =
            ResourcesCompat.getFont(this, if (isActivity) R.font.outfit_medium else R.font.outfit_semibold)
        binding.indicatorActivity.visibility = if (isActivity) View.VISIBLE else View.INVISIBLE
        binding.indicatorFollowers.visibility = if (isActivity) View.INVISIBLE else View.VISIBLE
        binding.imgFilterArrow.visibility = if (isActivity) View.VISIBLE else View.GONE
        binding.txtTabActivity.setText(R.string.activity_feed_tab)

        if (isActivity) {
            binding.recyclerView.adapter = adapter
        } else {
            binding.recyclerView.adapter = followersAdapter
        }
        loadCurrentTab(reset = true, showSwipeRefresh = true)
    }

    private fun loadCurrentTab(reset: Boolean, showSwipeRefresh: Boolean = reset) {
        if (selectedTab == TAB_FOLLOWERS) {
            loadNewFollowers(reset, showSwipeRefresh)
        } else {
            loadNotifications(reset, showSwipeRefresh)
        }
    }

    private fun toggleFilterMenu() {
        if (isFilterOpen) hideFilterMenu() else showFilterMenu()
    }

    private fun showFilterMenu() {
        if (selectedTab != TAB_ACTIVITY) {
            selectTab(TAB_ACTIVITY)
        }
        isFilterOpen = true
        refreshFilterChecks()
        binding.filterOverlay.visibility = View.VISIBLE
        binding.imgFilterArrow.animate().rotation(180f).setDuration(180).start()
        ImageViewCompat.setImageTintList(
            binding.imgFilterArrow,
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorPrimary))
        )
    }

    private fun hideFilterMenu() {
        if (!isFilterOpen) return
        isFilterOpen = false
        binding.filterOverlay.visibility = View.GONE
        binding.imgFilterArrow.animate().rotation(0f).setDuration(180).start()
        ImageViewCompat.setImageTintList(
            binding.imgFilterArrow,
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorWhite))
        )
    }

    private fun beginLoad(reset: Boolean, showSwipeRefresh: Boolean, listEmpty: Boolean): Int? {
        if (isLoading && !reset) return null
        if (!NetworkReceiver.isConnected()) {
            binding.swipeRefresh.isRefreshing = false
            binding.progressBar.visibility = View.GONE
            return -1
        }
        if (reset) {
            offset = 0
            hasMore = true
            emptyMessage = null
            if (showSwipeRefresh) {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = true
            } else if (listEmpty) {
                binding.progressBar.visibility = View.VISIBLE
            }
        } else if (!hasMore) {
            return null
        }
        isLoading = true
        return ++requestSeq
    }

    private fun finishLoad() {
        isLoading = false
        binding.swipeRefresh.isRefreshing = false
        binding.progressBar.visibility = View.GONE
    }

    private fun loadNotifications(reset: Boolean, showSwipeRefresh: Boolean = reset) {
        val seq = beginLoad(reset, showSwipeRefresh, items.isEmpty()) ?: return
        if (seq < 0) {
            if (reset) {
                items.clear()
                adapter.notifyDataSetChanged()
            }
            emptyMessage = getString(R.string.activity_empty)
            updateEmptyState()
            return
        }

        val request = CategorizeNotificationsRequest(
            userId = GetSet.getUserId().orEmpty(),
            type = activityFilterType,
            offset = offset,
            limit = PAGE_LIMIT,
            languageCode = if (LocaleManager.isRtlLanguage(this)) "ar" else "en"
        )

        api.getCategorizedNotifications(request).enqueue(object : Callback<CategorizedNotificationResponse> {
            override fun onResponse(
                call: Call<CategorizedNotificationResponse>,
                response: Response<CategorizedNotificationResponse>
            ) {
                if (seq != requestSeq || selectedTab != TAB_ACTIVITY) return
                finishLoad()

                val body = response.body()
                val ok = response.isSuccessful &&
                    body?.status.equals(Constants.TAG_TRUE, ignoreCase = true)
                if (ok) {
                    val page = body?.result.orEmpty()
                    if (reset) items.clear()
                    items.addAll(page)
                    offset = items.size
                    hasMore = page.size >= PAGE_LIMIT
                    emptyMessage = if (items.isEmpty()) {
                        body?.message?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.activity_empty)
                    } else null
                    adapter.notifyDataSetChanged()
                } else {
                    if (reset) {
                        items.clear()
                        adapter.notifyDataSetChanged()
                    }
                    hasMore = false
                    emptyMessage = body?.message?.takeIf { it.isNotBlank() }
                        ?: getString(R.string.activity_empty)
                }
                updateEmptyState()
            }

            override fun onFailure(call: Call<CategorizedNotificationResponse>, t: Throwable) {
                if (seq != requestSeq || selectedTab != TAB_ACTIVITY) return
                finishLoad()
                if (reset) {
                    items.clear()
                    adapter.notifyDataSetChanged()
                }
                emptyMessage = getString(R.string.activity_empty)
                updateEmptyState()
            }
        })
    }

    private fun loadNewFollowers(reset: Boolean, showSwipeRefresh: Boolean = reset) {
        val seq = beginLoad(reset, showSwipeRefresh, followerItems.isEmpty()) ?: return
        if (seq < 0) {
            if (reset) {
                followerItems.clear()
                followersAdapter.notifyDataSetChanged()
            }
            emptyMessage = getString(R.string.activity_new_followers_empty)
            updateEmptyState()
            return
        }

        val request = NewFollowersRequest(
            userId = GetSet.getUserId().orEmpty(),
            offset = offset,
            limit = PAGE_LIMIT
        )

        api.getNewFollowers(request).enqueue(object : Callback<NewFollowersResponse> {
            override fun onResponse(
                call: Call<NewFollowersResponse>,
                response: Response<NewFollowersResponse>
            ) {
                if (seq != requestSeq || selectedTab != TAB_FOLLOWERS) return
                finishLoad()

                val body = response.body()
                val ok = response.isSuccessful &&
                    body?.status.equals(Constants.TAG_TRUE, ignoreCase = true)
                if (ok) {
                    val page = body?.result.orEmpty()
                    if (reset) followerItems.clear()
                    followerItems.addAll(page)
                    offset = followerItems.size
                    hasMore = page.size >= PAGE_LIMIT
                    emptyMessage = if (followerItems.isEmpty()) {
                        getString(R.string.activity_new_followers_empty)
                    } else null
                    followersAdapter.notifyDataSetChanged()
                } else {
                    if (reset) {
                        followerItems.clear()
                        followersAdapter.notifyDataSetChanged()
                    }
                    hasMore = false
                    emptyMessage = getString(R.string.activity_new_followers_empty)
                }
                updateEmptyState()
            }

            override fun onFailure(call: Call<NewFollowersResponse>, t: Throwable) {
                if (seq != requestSeq || selectedTab != TAB_FOLLOWERS) return
                finishLoad()
                if (reset) {
                    followerItems.clear()
                    followersAdapter.notifyDataSetChanged()
                }
                emptyMessage = getString(R.string.activity_new_followers_empty)
                updateEmptyState()
            }
        })
    }

    private fun updateEmptyState() {
        val empty = if (selectedTab == TAB_FOLLOWERS) {
            followerItems.isEmpty()
        } else {
            items.isEmpty()
        }
        binding.nullLay.root.visibility = if (empty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (empty) View.GONE else View.VISIBLE
        if (empty) {
            binding.nullLay.nullImage.visibility = View.VISIBLE
            binding.nullLay.nullImage.setImageDrawable(
                ContextCompat.getDrawable(this, R.drawable.no_notification)
            )
            binding.nullLay.nullText.text = emptyMessage
                ?: getString(
                    if (selectedTab == TAB_FOLLOWERS) R.string.activity_new_followers_empty
                    else R.string.activity_empty
                )
        }
    }

    private fun openProfile(item: CategorizedNotification) {
        openProfileUser(item.users?.firstOrNull() ?: return)
    }

    private fun openProfileUser(user: CategorizedNotificationUser) {
        if (user.deletedStatus != null && user.deletedStatus != 0) return
        val userId = user.userId ?: return
        if (userId == GetSet.getUserId()) {
            startActivity(
                Intent(this, com.app.alhawanajd.profile.MyProfileActivity::class.java).apply {
                    putExtra(Constants.TAG_EDIT, true)
                }
            )
            return
        }
        startActivity(
            Intent(this, OthersProfileActivity::class.java).apply {
                putExtra(Constants.TAG_USER_ID, userId)
                putExtra(Constants.TAG_USER_IMAGE, user.userImage)
                putExtra(Constants.TAG_USER_NAME, user.userName)
            }
        )
    }

    private fun openFollowerProfile(follower: NewFollower) {
        if (follower.deletedStatus != null && follower.deletedStatus != 0) return
        val userId = follower.userId ?: return
        startActivity(
            Intent(this, OthersProfileActivity::class.java).apply {
                putExtra(Constants.TAG_USER_ID, userId)
                putExtra(Constants.TAG_USER_IMAGE, follower.userImage)
                putExtra(Constants.TAG_USER_NAME, follower.name ?: follower.userName)
            }
        )
    }

    private fun followBack(follower: NewFollower, position: Int) {
        val targetId = follower.userId ?: return
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(this, getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show()
            return
        }

        val followNow = follower.isFollowingBack != true
        // Same payload as OthersProfileActivity / FollowingsFragment
        val request = FollowRequest().apply {
            userId = targetId
            followerId = GetSet.getUserId()
            type = if (followNow) Constants.TAG_FOLLOW_USER else Constants.TAG_UNFOLLOW_USER
        }
        api.followUser(request).enqueue(object : Callback<Map<String, String>> {
            override fun onResponse(
                call: Call<Map<String, String>>,
                response: Response<Map<String, String>>
            ) {
                val body = response.body()
                if (response.isSuccessful &&
                    body != null &&
                    Constants.TAG_TRUE.equals(body[Constants.TAG_STATUS], ignoreCase = true)
                ) {
                    if (position in followerItems.indices) {
                        followerItems[position] = follower.copy(
                            isFollowingBack = followNow,
                            mutualFollow = if (followNow) 1 else 0
                        )
                        followersAdapter.notifyItemChanged(position)
                    }
                } else {
                    val msg = body?.get(Constants.TAG_MESSAGE)
                    if (!msg.isNullOrBlank()) {
                        Toasty.error(this@ActivityFeedActivity, msg, Toasty.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                call.cancel()
                Toasty.error(
                    this@ActivityFeedActivity,
                    getString(R.string.something_went_wrong),
                    Toasty.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun openItem(item: CategorizedNotification) {
        val type = item.type.orEmpty()
        val videoId = item.videoId
        val hasVideo = !videoId.isNullOrBlank() && !videoId.equals("null", true)

        if (type.equals("follow", true) || !hasVideo) {
            openProfile(item)
            return
        }

        // Notification video → MultipleVideo feed starting at this video (no auto comments)
        startActivity(
            Intent(this, MultipleVideoActivity::class.java).apply {
                putExtra(Constants.TAG_TYPE, Constants.TAG_VIDEOS)
                putExtra(Constants.TAG_VIDEO_ID, videoId)
                putExtra(Constants.TAG_VIDEO_THUMBANIL, item.videoThumbnail)
                putExtra(Constants.TAG_POSITION, 1)
                putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE)
                putExtra(Constants.EXTRA_FROM_NOTIFICATION_VIDEO, true)
            }
        )
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        AppUtils.showSnack(applicationContext, binding.parentLay, isConnected)
    }

    private fun applyAppLayoutDirection(view: View) {
        val rtl = LocaleManager.isRtlLanguage(this)
        view.layoutDirection =
            if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
    }

    private class ActivityFeedAdapter(
        private val items: List<CategorizedNotification>,
        private val timeAgo: TimeAgo,
        private val onAvatarClick: (CategorizedNotification) -> Unit,
        private val onUserNameClick: (CategorizedNotificationUser) -> Unit,
        private val onItemClick: (CategorizedNotification) -> Unit
    ) : RecyclerView.Adapter<ActivityFeedAdapter.VH>() {

        private val timeColor = Color.parseColor("#8E8E8E")

        private fun applyAppLanguageDirection(view: View, textView: TextView) {
            val rtl = LocaleManager.isRtlLanguage(view.context)
            // Row mirrors in RTL (avatar/thumb), but message stays LTR so API order is kept:
            // "Arun Kumar ذكرك في مقطع فيديو" — name first, not flipped.
            view.layoutDirection =
                if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            textView.textDirection = View.TEXT_DIRECTION_LTR
            textView.textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            textView.gravity = android.view.Gravity.START
            textView.textLocale = java.util.Locale.US
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_activity_feed, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val users = item.users.orEmpty()
            val user = users.firstOrNull()
            val second = users.getOrNull(1)
            val context = holder.itemView.context

            applyAppLanguageDirection(holder.itemView, holder.txtMessage)

            // Grouped overlapping avatars when 2+ users (follow/like/etc.)
            val grouped = users.size > 1
            val frontLp = holder.imgAvatar.layoutParams as? FrameLayout.LayoutParams
            if (grouped) {
                val size = (40 * context.resources.displayMetrics.density).toInt()
                frontLp?.width = size
                frontLp?.height = size
                frontLp?.gravity = android.view.Gravity.BOTTOM or android.view.Gravity.START
                holder.imgAvatar.layoutParams = frontLp
                holder.imgAvatarSecond.visibility = View.VISIBLE
                Glide.with(context)
                    .load(second?.userImage)
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .into(holder.imgAvatarSecond)
            } else {
                val size = (48 * context.resources.displayMetrics.density).toInt()
                frontLp?.width = size
                frontLp?.height = size
                frontLp?.gravity = android.view.Gravity.CENTER
                holder.imgAvatar.layoutParams = frontLp
                holder.imgAvatarSecond.visibility = View.GONE
            }

            Glide.with(context)
                .load(user?.userImage)
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.imgAvatar)

            holder.txtMessage.text = buildMessage(item)
            holder.txtMessage.movementMethod = LinkMovementMethod.getInstance()
            holder.txtMessage.highlightColor = Color.TRANSPARENT

            val isFollow = item.type.equals("follow", true)
            val thumb = item.videoThumbnail
            val hasThumb = !isFollow &&
                !thumb.isNullOrBlank() &&
                !thumb.equals("null", true)

            if (isFollow) {
                holder.thumbContainer.visibility = View.GONE
            } else if (hasThumb) {
                holder.thumbContainer.visibility = View.VISIBLE
                holder.imgThumb.visibility = View.VISIBLE
                holder.emptyThumbLay.visibility = View.GONE
                Glide.with(context)
                    .load(thumb)
                    .placeholder(R.drawable.novideo_placeholder)
                    .into(holder.imgThumb)
            } else {
                holder.thumbContainer.visibility = View.VISIBLE
                holder.imgThumb.visibility = View.GONE
                holder.emptyThumbLay.visibility = View.VISIBLE
            }

            holder.imgAvatar.setOnClickListener { onAvatarClick(item) }
            holder.imgAvatarSecond.setOnClickListener { onAvatarClick(item) }
            holder.avatarStack.setOnClickListener { onAvatarClick(item) }
            holder.itemView.setOnClickListener { onItemClick(item) }
        }

        private fun buildMessage(item: CategorizedNotification): CharSequence {
            val message = item.message.orEmpty()
            val users = item.users.orEmpty()
            val millis = AppUtils.utcToMillis(item.time)
            val ago = if (millis > 0) timeAgo.timeAgo(millis) else ""

            val sb = SpannableStringBuilder()
            if (message.isNotEmpty()) {
                sb.append(message)
                val sorted = users
                    .filter { !it.userName.isNullOrBlank() && !it.userId.isNullOrBlank() }
                    .sortedByDescending { it.userName!!.length }
                for (u in sorted) {
                    val name = u.userName!!.trim()
                    var from = 0
                    while (from < sb.length) {
                        val start = sb.indexOf(name, from)
                        if (start < 0) break
                        val end = start + name.length
                        val existing = sb.getSpans(start, end, ClickableSpan::class.java)
                        if (existing.isEmpty()) {
                            sb.setSpan(
                                StyleSpan(Typeface.BOLD),
                                start,
                                end,
                                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            )
                            sb.setSpan(
                                object : ClickableSpan() {
                                    override fun onClick(widget: View) {
                                        onUserNameClick(u)
                                    }

                                    override fun updateDrawState(ds: TextPaint) {
                                        ds.isUnderlineText = false
                                        ds.typeface = Typeface.DEFAULT_BOLD
                                    }
                                },
                                start,
                                end,
                                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            )
                        }
                        from = end
                    }
                }
            } else {
                val first = users.firstOrNull()
                val userName = first?.userName.orEmpty()
                if (userName.isNotEmpty()) {
                    sb.append(userName)
                    sb.setSpan(StyleSpan(Typeface.BOLD), 0, userName.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    if (first != null) {
                        sb.setSpan(
                            object : ClickableSpan() {
                                override fun onClick(widget: View) {
                                    onUserNameClick(first)
                                }

                                override fun updateDrawState(ds: TextPaint) {
                                    ds.isUnderlineText = false
                                    ds.typeface = Typeface.DEFAULT_BOLD
                                }
                            },
                            0,
                            userName.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }
            }

            if (!TextUtils.isEmpty(ago)) {
                val timeStart = sb.length
                // LTR mark keeps "1h"/"3d" from mixing into Arabic bidi
                sb.append("  ").append('\u200E').append(ago)
                sb.setSpan(
                    ForegroundColorSpan(timeColor),
                    timeStart,
                    sb.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            return sb
        }

        class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val avatarStack: FrameLayout = itemView.findViewById(R.id.avatarStack)
            val imgAvatar: RoundedImageView = itemView.findViewById(R.id.imgAvatar)
            val imgAvatarSecond: RoundedImageView = itemView.findViewById(R.id.imgAvatarSecond)
            val txtMessage: TextView = itemView.findViewById(R.id.txtMessage)
            val thumbContainer: View = itemView.findViewById(R.id.thumbContainer)
            val imgThumb: RoundedImageView = itemView.findViewById(R.id.imgThumb)
            val emptyThumbLay: View = itemView.findViewById(R.id.emptyThumbLay)
        }
    }

    private class NewFollowersAdapter(
        private val items: List<NewFollower>,
        private val timeAgo: TimeAgo,
        private val onItemClick: (NewFollower) -> Unit,
        private val onFollowClick: (NewFollower, Int) -> Unit
    ) : RecyclerView.Adapter<NewFollowersAdapter.VH>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_new_follower, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val context = holder.itemView.context
            val rtl = LocaleManager.isRtlLanguage(context)
            holder.itemView.layoutDirection =
                if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR

            Glide.with(context)
                .load(item.userImage)
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.imgAvatar)

            val name = item.name?.takeIf { it.isNotBlank() }
                ?: item.userName.orEmpty()
            holder.txtName.text = name

            val millis = AppUtils.utcToMillis(item.followedAt)
            val agoRaw = if (millis > 0) timeAgo.timeAgo(millis) else ""
            val ago = when {
                agoRaw.isEmpty() || agoRaw == "1s" -> context.getString(R.string.activity_time_now)
                else -> agoRaw
            }
            holder.txtSubtitle.text =
                context.getString(R.string.activity_started_following_you_time, ago)

            val followingBack = item.isFollowingBack == true
            holder.btnFollow.visibility = View.VISIBLE
            if (followingBack) {
                holder.btnFollow.setText(R.string.following)
                holder.btnFollow.setBackgroundResource(R.drawable.bg_new_follower_following_btn)
            } else {
                holder.btnFollow.setText(R.string.follow)
                holder.btnFollow.setBackgroundResource(R.drawable.bg_new_follower_follow_btn)
            }
            holder.btnFollow.setOnClickListener {
                App.preventMultipleClick(it)
                onFollowClick(item, holder.bindingAdapterPosition)
            }
            holder.itemView.setOnClickListener { onItemClick(item) }
            holder.imgAvatar.setOnClickListener { onItemClick(item) }
            holder.txtName.setOnClickListener { onItemClick(item) }
        }

        class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imgAvatar: RoundedImageView = itemView.findViewById(R.id.imgAvatar)
            val txtName: TextView = itemView.findViewById(R.id.txtName)
            val txtSubtitle: TextView = itemView.findViewById(R.id.txtSubtitle)
            val btnFollow: TextView = itemView.findViewById(R.id.btnFollow)
        }
    }
}
