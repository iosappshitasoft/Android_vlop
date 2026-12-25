package com.app.alhawanajd

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.helper.LocaleManager
import com.app.model.GetSet
import com.app.model.ranking.RankingRequest
import com.app.model.ranking.RankingResponse
import com.app.model.ranking.RankingUser
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

/**
 * Gift / Creator ranking — Hourly | Weekly | Monthly.
 * Top 3 → static podium; ranks 4+ → RecyclerView.
 * Gifters → POST ranking/gifters ; Creators → POST ranking/creators
 */
class GiftRankActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RANK_TYPE = "extra_rank_type"
        const val TYPE_GIFT = "gift"
        const val TYPE_CREATORS = "creators"
    }

    private enum class Tab { HOURLY, WEEKLY, MONTHLY }

    private lateinit var btnBack: ImageButton
    private lateinit var txtTitle: TextView
    private lateinit var txtSubtitle: TextView
    private lateinit var tabsLay: LinearLayout
    private lateinit var tabHourly: TextView
    private lateinit var tabWeekly: TextView
    private lateinit var tabMonthly: TextView
    private lateinit var tabIndicator: View
    private lateinit var timerChip: View
    private lateinit var txtRefreshTimer: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtEmptyRank: TextView
    private lateinit var rankScroll: View

    private lateinit var imgRank1: ImageView
    private lateinit var imgRank2: ImageView
    private lateinit var imgRank3: ImageView
    private lateinit var txtRank1Name: TextView
    private lateinit var txtRank2Name: TextView
    private lateinit var txtRank3Name: TextView
    private lateinit var txtRank1Coins: TextView
    private lateinit var txtRank2Coins: TextView
    private lateinit var txtRank3Coins: TextView
    private lateinit var rank1Lay: View
    private lateinit var rank2Lay: View
    private lateinit var rank3Lay: View

    private lateinit var rvRankList: RecyclerView
    private lateinit var adapter: GiftRankAdapter

    private var selectedTab = Tab.HOURLY
    private var rankType: String = TYPE_GIFT
    private var apiInterface: ApiInterface? = null
    private var activeCall: Call<RankingResponse>? = null

    private val timerHandler = Handler(Looper.getMainLooper())
    private var remainingSeconds: Long = 0L
    private val tickRunnable = object : Runnable {
        override fun run() {
            if (isFinishing) return
            if (remainingSeconds <= 0L) {
                stopRefreshCountdown()
                // Time finished → reload ranking for current tab
                loadRanking()
                return
            }
            remainingSeconds -= 1L
            renderRefreshLabel(remainingSeconds)
            timerHandler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gift_rank)

        rankType = intent.getStringExtra(EXTRA_RANK_TYPE) ?: TYPE_GIFT
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        bindViews()
        setupTabs()
        setupList()
        selectTab(Tab.HOURLY)
    }

    override fun onDestroy() {
        stopRefreshCountdown()
        activeCall?.cancel()
        super.onDestroy()
    }

    private fun bindViews() {
        btnBack = findViewById(R.id.btnBack)
        txtTitle = findViewById(R.id.txtTitle)
        txtSubtitle = findViewById(R.id.txtSubtitle)
        tabsLay = findViewById(R.id.tabsLay)
        tabHourly = findViewById(R.id.tabHourly)
        tabWeekly = findViewById(R.id.tabWeekly)
        tabMonthly = findViewById(R.id.tabMonthly)
        tabIndicator = findViewById(R.id.tabIndicator)
        timerChip = findViewById(R.id.timerChip)
        txtRefreshTimer = findViewById(R.id.txtRefreshTimer)
        progressBar = findViewById(R.id.progressBar)
        txtEmptyRank = findViewById(R.id.txtEmptyRank)
        rankScroll = findViewById(R.id.rankScroll)

        imgRank1 = findViewById(R.id.imgRank1)
        imgRank2 = findViewById(R.id.imgRank2)
        imgRank3 = findViewById(R.id.imgRank3)
        txtRank1Name = findViewById(R.id.txtRank1Name)
        txtRank2Name = findViewById(R.id.txtRank2Name)
        txtRank3Name = findViewById(R.id.txtRank3Name)
        txtRank1Coins = findViewById(R.id.txtRank1Coins)
        txtRank2Coins = findViewById(R.id.txtRank2Coins)
        txtRank3Coins = findViewById(R.id.txtRank3Coins)
        rank1Lay = findViewById(R.id.rank1Lay)
        rank2Lay = findViewById(R.id.rank2Lay)
        rank3Lay = findViewById(R.id.rank3Lay)
        rvRankList = findViewById(R.id.rvRankList)

        btnBack.setOnClickListener { finish() }
        // RTL: flip chevron so back points toward exit (right in Arabic)
        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
            btnBack.scaleX = 1f
        } else {
            btnBack.rotation = 0f
            btnBack.scaleX = 1f
        }
    }

    private fun setupTabs() {
        tabHourly.setOnClickListener { selectTab(Tab.HOURLY) }
        tabWeekly.setOnClickListener { selectTab(Tab.WEEKLY) }
        tabMonthly.setOnClickListener { selectTab(Tab.MONTHLY) }
    }

    private fun setupList() {
        adapter = GiftRankAdapter()
        rvRankList.layoutManager = LinearLayoutManager(this)
        rvRankList.adapter = adapter
        rvRankList.isNestedScrollingEnabled = false
    }

    private fun selectTab(tab: Tab) {
        selectedTab = tab
        val active = ContextCompat.getColor(this, android.R.color.white)
        val muted = 0x99FFFFFF.toInt()

        tabHourly.setTextColor(if (tab == Tab.HOURLY) active else muted)
        tabWeekly.setTextColor(if (tab == Tab.WEEKLY) active else muted)
        tabMonthly.setTextColor(if (tab == Tab.MONTHLY) active else muted)

        tabHourly.paint.isFakeBoldText = tab == Tab.HOURLY
        tabWeekly.paint.isFakeBoldText = tab == Tab.WEEKLY
        tabMonthly.paint.isFakeBoldText = tab == Tab.MONTHLY
        tabHourly.invalidate()
        tabWeekly.invalidate()
        tabMonthly.invalidate()

        moveIndicatorUnder(tab)

        when (tab) {
            Tab.HOURLY -> {
                txtTitle.setText(R.string.hourly_ranking)
                txtSubtitle.setText(R.string.rank_subtitle_hourly)
            }
            Tab.WEEKLY -> {
                txtTitle.setText(R.string.weekly_ranking)
                txtSubtitle.setText(R.string.rank_subtitle_weekly)
            }
            Tab.MONTHLY -> {
                txtTitle.setText(R.string.monthly_ranking)
                txtSubtitle.setText(R.string.rank_subtitle_monthly)
            }
        }
        loadRanking()
    }

    /** Centers indicator under tab — works for LTR and RTL (Arabic). */
    private fun moveIndicatorUnder(tab: Tab) {
        val target = when (tab) {
            Tab.HOURLY -> tabHourly
            Tab.WEEKLY -> tabWeekly
            Tab.MONTHLY -> tabMonthly
        }
        val run = Runnable {
            if (target.width == 0 || tabIndicator.width == 0) {
                tabsLay.post { moveIndicatorUnder(tab) }
                return@Runnable
            }
            val parent = tabIndicator.parent as? View ?: return@Runnable
            val targetLoc = IntArray(2)
            val parentLoc = IntArray(2)
            target.getLocationInWindow(targetLoc)
            parent.getLocationInWindow(parentLoc)
            val targetCenterInParent = (targetLoc[0] - parentLoc[0]) + target.width / 2f
            val desiredLeft = targetCenterInParent - tabIndicator.width / 2f
            // translationX is offset from laid-out left (start-constrained; flips in RTL)
            val dx = desiredLeft - tabIndicator.left
            tabIndicator.animate()
                .translationX(dx)
                .setDuration(200L)
                .start()
        }
        if (target.width == 0 || tabIndicator.width == 0) {
            tabsLay.post(run)
        } else {
            run.run()
        }
    }

    private fun periodType(): String = when (selectedTab) {
        Tab.HOURLY -> "hourly"
        Tab.WEEKLY -> "weekly"
        Tab.MONTHLY -> "monthly"
    }

    /** Loads ranking for current tab; refresh timer always comes from API response. */
    private fun loadRanking() {
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || apiInterface == null) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        activeCall?.cancel()
        showProgress(true)

        val body = RankingRequest(
            userId = userId,
            type = periodType(),
            limit = 50
        )
        val call = if (rankType == TYPE_CREATORS) {
            apiInterface!!.rankingCreators(body)
        } else {
            apiInterface!!.rankingGifters(body)
        }
        activeCall = call

        call.enqueue(object : Callback<RankingResponse> {
            override fun onResponse(
                call: Call<RankingResponse>,
                response: Response<RankingResponse>
            ) {
                if (isFinishing) return
                showProgress(false)
                val res = response.body()
                if (!response.isSuccessful
                    || !Constants.TAG_TRUE.equals(res?.status, ignoreCase = true)
                ) {
                    clearRankingUi()
                    if (!TextUtils.isEmpty(res?.message)) {
                        Toast.makeText(this@GiftRankActivity, res?.message, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            this@GiftRankActivity,
                            R.string.something_went_wrong,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return
                }
                bindRanking(res!!)
            }

            override fun onFailure(call: Call<RankingResponse>, t: Throwable) {
                if (call.isCanceled || isFinishing) return
                showProgress(false)
                clearRankingUi()
                Toast.makeText(
                    this@GiftRankActivity,
                    R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun bindRanking(res: RankingResponse) {
        updateRefreshTimer(res.remainingNextRoundedTime)
        val list = res.result.orEmpty()
        if (list.isEmpty()) {
            showEmptyState(true)
            bindPodium(emptyList())
            adapter.submit(emptyList())
            return
        }
        showEmptyState(false)
        bindPodium(list)
        val rest = if (list.size > 3) list.subList(3, list.size) else emptyList()
        adapter.submit(rest.map { user ->
            GiftRankItem(
                rank = user.userRank ?: 0,
                name = displayName(user),
                status = giftStatus(user.giftCount),
                coins = formatCoins(user.totalCoins ?: 0L),
                imageUrl = user.userImage
            )
        })
    }

    private fun showEmptyState(empty: Boolean) {
        if (empty) {
            txtEmptyRank.setText(
                if (rankType == TYPE_CREATORS) R.string.rank_empty_creators
                else R.string.rank_empty_gifters
            )
            txtEmptyRank.visibility = View.VISIBLE
            rankScroll.visibility = View.GONE
        } else {
            txtEmptyRank.visibility = View.GONE
            rankScroll.visibility = View.VISIBLE
        }
    }

    private fun bindPodium(list: List<RankingUser>) {
        bindPodiumSlot(list.getOrNull(0), rank1Lay, imgRank1, txtRank1Name, txtRank1Coins)
        bindPodiumSlot(list.getOrNull(1), rank2Lay, imgRank2, txtRank2Name, txtRank2Coins)
        bindPodiumSlot(list.getOrNull(2), rank3Lay, imgRank3, txtRank3Name, txtRank3Coins)
    }

    private fun bindPodiumSlot(
        user: RankingUser?,
        lay: View,
        img: ImageView,
        nameTv: TextView,
        coinsTv: TextView
    ) {
        if (user == null) {
            lay.visibility = View.INVISIBLE
            nameTv.text = ""
            coinsTv.text = ""
            img.setImageResource(R.drawable.default_profile_image)
            return
        }
        lay.visibility = View.VISIBLE
        nameTv.text = displayName(user)
        coinsTv.text = formatCoins(user.totalCoins ?: 0L)
        loadAvatar(img, user.userImage)
    }

    private fun clearRankingUi() {
        bindPodium(emptyList())
        adapter.submit(emptyList())
        showEmptyState(true)
    }

    private fun displayName(user: RankingUser): String {
        return when {
            !TextUtils.isEmpty(user.userName) -> user.userName!!
            !TextUtils.isEmpty(user.userUsername) -> user.userUsername!!
            else -> getString(R.string.app_name)
        }
    }

    private fun giftStatus(count: Int?): String {
        val c = count ?: 0
        return if (c <= 0) "" else String.format(Locale.US, getString(R.string.rank_gifts_count), c)
    }

    private fun loadAvatar(imageView: ImageView, url: String?) {
        if (TextUtils.isEmpty(url)) {
            imageView.setImageResource(R.drawable.default_profile_image)
            return
        }
        Glide.with(imageView)
            .load(url)
            .placeholder(R.drawable.default_profile_image)
            .error(R.drawable.default_profile_image)
            .into(imageView)
    }

    private fun formatCoins(coins: Long): String {
        return when {
            coins >= 1_000_000_000L ->
                String.format(Locale.US, "%.1fB", coins / 1_000_000_000.0)
            coins >= 1_000_000L ->
                String.format(Locale.US, "%.1fM", coins / 1_000_000.0)
            coins >= 1_000L ->
                String.format(Locale.US, "%.1fK", coins / 1_000.0)
            else -> coins.toString()
        }.replace(".0", "")
    }

    /**
     * Always set / restart countdown from API `remaining_next_rounded_time`
     * on every tab response (hourly / weekly / monthly).
     * Shows chip and ticks every 1s; at 0 → reload API.
     */
    private fun updateRefreshTimer(secondsFromApi: Long?) {
        stopRefreshCountdown()
        val sec = (secondsFromApi ?: 0L).coerceAtLeast(0L)
        timerChip.visibility = View.VISIBLE
        remainingSeconds = sec
        renderRefreshLabel(remainingSeconds)
        if (sec > 0L) {
            timerHandler.postDelayed(tickRunnable, 1000L)
        }
    }

    private fun stopRefreshCountdown() {
        timerHandler.removeCallbacks(tickRunnable)
        remainingSeconds = 0L
    }

    private fun renderRefreshLabel(sec: Long) {
        val s = sec.coerceAtLeast(0L)
        val days = s / 86400
        val hours = (s % 86400) / 3600
        val mins = (s % 3600) / 60
        val secs = s % 60
        val label = when {
            days > 0 -> String.format(Locale.US, "%dd %dh %dm %ds", days, hours, mins, secs)
            hours > 0 -> String.format(Locale.US, "%dh %dm %ds", hours, mins, secs)
            mins > 0 -> String.format(Locale.US, "%dm %ds", mins, secs)
            else -> String.format(Locale.US, "%ds", secs)
        }
        txtRefreshTimer.text = getString(R.string.rank_refresh_in, label)
    }
}
