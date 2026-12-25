package com.app.alhawanajd

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.app.alhawanajd.profile.OthersProfileActivity
import com.app.external.TimeAgo
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.CategorizeNotificationsRequest
import com.app.model.CategorizedNotification
import com.app.model.CategorizedNotificationResponse
import com.app.model.CategorizedNotificationUser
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

/**
 * System notifications hub → activities/categorizenotifications with type=moderation.
 * Card UI: avatar + name + thumb, title, grey body + time.
 */
class SystemNotificationsActivity : BaseFragmentActivity() {

    companion object {
        private const val PAGE_LIMIT = 30
        private const val TYPE_MODERATION = "moderation"
    }

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var nullLay: View
    private lateinit var api: ApiInterface
    private lateinit var adapter: SystemNotifAdapter
    private lateinit var timeAgo: TimeAgo

    private val items = mutableListOf<CategorizedNotification>()
    private var offset = 0
    private var isLoading = false
    private var hasMore = true
    private var requestSeq = 0
    private var emptyMessage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_system_notifications)

        val parentLay = findViewById<View>(R.id.parentLay)
        applyAppLayoutDirection(parentLay)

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

        val btnBack = findViewById<View>(R.id.btnBack)
        btnBack.scaleX = if (LocaleManager.isRTL()) -1f else 1f
        btnBack.setOnClickListener {
            App.preventMultipleClick(it)
            finish()
        }

        swipeRefresh = findViewById(R.id.swipeRefresh)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        nullLay = findViewById(R.id.nullLay)

        adapter = SystemNotifAdapter(
            items = items,
            timeAgo = timeAgo,
            onItemClick = { openItem(it) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || isLoading || !hasMore) return
                val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
                if (lm.findLastVisibleItemPosition() >= items.size - 4) {
                    loadNotifications(reset = false)
                }
            }
        })

        swipeRefresh.setColorSchemeColors(ContextCompat.getColor(this, R.color.colorPrimary))
        swipeRefresh.setOnRefreshListener { loadNotifications(reset = true, showSwipeRefresh = true) }

        loadNotifications(reset = true)
    }

    private fun beginLoad(reset: Boolean, showSwipeRefresh: Boolean, listEmpty: Boolean): Int? {
        if (isLoading) return null
        if (!NetworkReceiver.isConnected()) {
            emptyMessage = getString(R.string.no_internet_connection)
            updateEmptyState()
            swipeRefresh.isRefreshing = false
            return -1
        }
        if (GetSet.getUserId().isNullOrEmpty()) {
            emptyMessage = getString(R.string.something_went_wrong)
            updateEmptyState()
            swipeRefresh.isRefreshing = false
            return -1
        }
        isLoading = true
        if (reset) {
            offset = 0
            hasMore = true
        }
        if (showSwipeRefresh) {
            swipeRefresh.isRefreshing = true
        } else if (listEmpty) {
            progressBar.visibility = View.VISIBLE
        }
        return ++requestSeq
    }

    private fun finishLoad() {
        isLoading = false
        swipeRefresh.isRefreshing = false
        progressBar.visibility = View.GONE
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
            type = TYPE_MODERATION,
            offset = offset,
            limit = PAGE_LIMIT,
            languageCode = if (LocaleManager.isRtlLanguage(this)) "ar" else "en"
        )

        api.getCategorizedNotifications(request)
            .enqueue(object : Callback<CategorizedNotificationResponse> {
                override fun onResponse(
                    call: Call<CategorizedNotificationResponse>,
                    response: Response<CategorizedNotificationResponse>
                ) {
                    if (seq != requestSeq) return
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
                    if (seq != requestSeq) return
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

    private fun updateEmptyState() {
        nullLay.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        val nullText = nullLay.findViewById<TextView>(R.id.nullText)
        if (nullText != null && !emptyMessage.isNullOrBlank()) {
            nullText.text = emptyMessage
        }
    }

    private fun openItem(item: CategorizedNotification) {
        val videoId = item.videoId
        val hasVideo = !videoId.isNullOrBlank() && !videoId.equals("null", true)
        if (!hasVideo) {
            val user = item.users?.firstOrNull()
            if (user != null) openProfileUser(user)
            return
        }
        // Notification video → MultipleVideo feed starting at this video (old SingleVideo path untouched)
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

    private fun openProfileUser(user: CategorizedNotificationUser) {
        val userId = user.userId ?: return
        if (userId == GetSet.getUserId()) return
        startActivity(
            Intent(this, OthersProfileActivity::class.java).apply {
                putExtra(Constants.TAG_USER_ID, userId)
                putExtra(Constants.TAG_USER_IMAGE, user.userImage)
            }
        )
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        AppUtils.showSnack(applicationContext, findViewById(R.id.parentLay), isConnected)
    }

    private fun applyAppLayoutDirection(view: View) {
        val rtl = LocaleManager.isRtlLanguage(this)
        view.layoutDirection =
            if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
    }

    private class SystemNotifAdapter(
        private val items: List<CategorizedNotification>,
        private val timeAgo: TimeAgo,
        private val onItemClick: (CategorizedNotification) -> Unit
    ) : RecyclerView.Adapter<SystemNotifAdapter.VH>() {

        private val bodyColor = Color.parseColor("#B0B0B0")
        private val timeColor = Color.parseColor("#8E8E8E")

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val imgAvatar: RoundedImageView = view.findViewById(R.id.imgAvatar)
            val txtName: TextView = view.findViewById(R.id.txtName)
            val imgThumb: RoundedImageView = view.findViewById(R.id.imgThumb)
            val txtTitle: TextView = view.findViewById(R.id.txtTitle)
            val txtMessage: TextView = view.findViewById(R.id.txtMessage)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_system_notification, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val context = holder.itemView.context
            val user = item.users?.firstOrNull()

            val rtl = LocaleManager.isRtlLanguage(context)
            holder.itemView.layoutDirection =
                if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR

            // Brand / sender — fallback to app name like design mock
            val name = user?.userName?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.app_name)
          //  holder.txtName.text = name

            val avatarUrl = user?.userImage
            if (!TextUtils.isEmpty(avatarUrl) && !avatarUrl.equals("null", true)) {
                Glide.with(context)
                    .load(avatarUrl)
                    .placeholder(R.mipmap.app_icon_new_foreground)
                    .error(R.mipmap.app_icon_new_foreground)
                    .into(holder.imgAvatar)
            } else {
                Glide.with(context).clear(holder.imgAvatar)
                holder.imgAvatar.setImageResource(R.mipmap.app_icon_new_foreground)
            }

            val thumb = item.videoThumbnail
            val hasThumb = !thumb.isNullOrBlank() && !thumb.equals("null", true)
            if (hasThumb) {
                holder.imgThumb.visibility = View.VISIBLE
                Glide.with(context)
                    .load(thumb)
                    .placeholder(R.drawable.novideo_placeholder)
                    .error(R.drawable.novideo_placeholder)
                    .centerCrop()
                    .into(holder.imgThumb)
            } else {
                holder.imgThumb.visibility = View.GONE
                Glide.with(context).clear(holder.imgThumb)
            }

            val title = item.videoDescription?.trim().orEmpty()
            if (title.isNotEmpty() && !title.equals("null", true)) {
                holder.txtTitle.visibility = View.VISIBLE
                holder.txtTitle.text = title
            } else {
                holder.txtTitle.visibility = View.GONE
                holder.txtTitle.text = ""
            }

            holder.txtMessage.text = buildBodyWithTime(item)
            holder.itemView.setOnClickListener { onItemClick(item) }
        }

        private fun buildBodyWithTime(item: CategorizedNotification): CharSequence {
            val message = item.message.orEmpty().trim()
            val millis = AppUtils.utcToMillis(item.time)
            val ago = if (millis > 0) timeAgo.timeAgo(millis) else ""

            val sb = SpannableStringBuilder()
            if (message.isNotEmpty()) {
                sb.append(message)
                sb.setSpan(
                    ForegroundColorSpan(bodyColor),
                    0,
                    sb.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            if (ago.isNotEmpty()) {
                if (sb.isNotEmpty()) sb.append("  ")
                val start = sb.length
                sb.append(ago)
                sb.setSpan(
                    ForegroundColorSpan(timeColor),
                    start,
                    sb.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            return sb
        }
    }
}
