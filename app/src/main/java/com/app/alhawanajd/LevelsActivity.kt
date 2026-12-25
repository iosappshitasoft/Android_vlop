package com.app.alhawanajd

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.app.alhawanajd.databinding.ActivityLevelsBinding
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.MyLevelsResponse
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LevelsActivity : BaseFragmentActivity() {

    private lateinit var binding: ActivityLevelsBinding
    private lateinit var apiInterface: ApiInterface
    private lateinit var levelDots: List<View>
    private var myLevelsCall: Call<MyLevelsResponse>? = null
    private var currentUserLevel: Int = 0
    private var myCoins: Long = 0L
    private val rewardsAdapter = RewardsAdapter()

    private data class LevelCard(
        val roman: String,
        val range: String,
        val badgeRes: Int,
        val backgroundRes: Int
    )

    private data class LevelReward(
        val level: Int,
        val levelLabel: String,
        val title: String,
        val threshold: String,
        val badgeRes: Int,
        val locked: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLevelsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        levelDots = listOf(binding.dot1, binding.dot2, binding.dot3, binding.dot4, binding.dot5, binding.dot6)

        if (LocaleManager.isRTL()) {
            binding.btnBack.rotation = 180f
        }

        binding.btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.btnViewMoreRewards.setOnClickListener {
            Toast.makeText(this, getString(R.string.come_soon), Toast.LENGTH_SHORT).show()
        }
        binding.cardPersonaEnigma.setOnClickListener {
            Toast.makeText(this, getString(R.string.come_soon), Toast.LENGTH_SHORT).show()
        }
        binding.cardPersonaGuardian.setOnClickListener {
            Toast.makeText(this, getString(R.string.come_soon), Toast.LENGTH_SHORT).show()
        }

        bindHeader()
        bindLevelCards()
        setupRewardsList()
        fetchMyLevels()
    }

    private fun bindHeader() {
        val name = when {
            !GetSet.getName().isNullOrBlank() -> GetSet.getName()
            !GetSet.getUserName().isNullOrBlank() -> GetSet.getUserName()
            else -> getString(R.string.app_name)
        }
        binding.txtUserName.text = name

        val imageUrl = GetSet.getUserImage()?.takeIf { it.isNotBlank() }
            ?: GetSet.getImageUrl()?.takeIf { it.isNotBlank() }

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.default_profile_image)
            .error(R.drawable.default_profile_image)
            .transform(CircleCrop())
            .into(binding.imgProfile)

        updateHeaderLevel(0, null)
    }

    private fun updateHeaderLevel(level: Int, @Suppress("UNUSED_PARAMETER") title: String?) {
        currentUserLevel = level.coerceAtLeast(0)
        binding.txtHeaderLevel.text = currentUserLevel.toString()
        Glide.with(this)
            .load(badgeForLevel(currentUserLevel))
            .into(binding.imgHeaderBadge)
    }

    private fun bindLevelCards() {
        val levelCards = listOf(
            LevelCard("I", getString(R.string.levels_range_1_9), R.drawable.ic_level_badge_1, R.drawable.bg_level_hero_card_1),
            LevelCard("II", getString(R.string.levels_range_10_19), R.drawable.ic_level_badge_2, R.drawable.bg_level_hero_card_2),
            LevelCard("III", getString(R.string.levels_range_20_29), R.drawable.ic_level_badge_3, R.drawable.bg_level_hero_card_3),
            LevelCard("IV", getString(R.string.levels_range_30_39), R.drawable.ic_level_badge_4, R.drawable.bg_level_hero_card_4),
            LevelCard("V", getString(R.string.levels_range_40_49), R.drawable.ic_level_badge_5, R.drawable.bg_level_hero_card_5),
            LevelCard("VI", getString(R.string.levels_range_50_59), R.drawable.ic_level_badge_6, R.drawable.bg_level_hero_card_6)
        )

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val snapHelper = PagerSnapHelper()

        binding.rvLevelCards.layoutManager = layoutManager
        binding.rvLevelCards.adapter = LevelCardsAdapter(levelCards)
        binding.rvLevelCards.clipToPadding = true
        snapHelper.attachToRecyclerView(binding.rvLevelCards)
        updateSelectedDot(0)

        binding.rvLevelCards.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val snappedView = snapHelper.findSnapView(layoutManager) ?: return
                    val position = layoutManager.getPosition(snappedView)
                    if (position != RecyclerView.NO_POSITION) {
                        updateSelectedDot(position)
                    }
                }
            }
        })
    }

    private fun updateSelectedDot(selectedIndex: Int) {
        levelDots.forEachIndexed { index, view ->
            view.visibility = if (index == selectedIndex) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun setupRewardsList() {
        // No static reward rows — list is filled only from /accounts/my_levels
        binding.rvRewards.layoutManager = LinearLayoutManager(this)
        binding.rvRewards.adapter = rewardsAdapter
        rewardsAdapter.submit(emptyList())
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun fetchMyLevels() {
        val userId = GetSet.getUserId()
        if (userId.isNullOrBlank()) {
            Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
            return
        }
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            return
        }

        myLevelsCall?.cancel()
        setLoading(true)
        val body = hashMapOf("user_id" to userId)
        myLevelsCall = apiInterface.getMyLevels(body)
        myLevelsCall?.enqueue(object : Callback<MyLevelsResponse> {
            override fun onResponse(call: Call<MyLevelsResponse>, response: Response<MyLevelsResponse>) {
                if (isFinishing || call.isCanceled) return
                setLoading(false)
                val data = response.body()
                if (!response.isSuccessful || data == null || !data.isSuccess) {
                    Toast.makeText(
                        this@LevelsActivity,
                        data?.message?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.something_went_wrong),
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
                applyMyLevels(data)
            }

            override fun onFailure(call: Call<MyLevelsResponse>, t: Throwable) {
                if (isFinishing || call.isCanceled) return
                setLoading(false)
                Toast.makeText(
                    this@LevelsActivity,
                    getString(R.string.something_went_wrong),
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun applyMyLevels(data: MyLevelsResponse) {
        myCoins = data.myCoins
        updateHeaderLevel(data.level, data.title)

        val rewards = data.levels.map { item ->
            val levelNum = item.level
            val locked = levelNum > data.level || myCoins < item.goal
            LevelReward(
                level = levelNum,
                levelLabel = "Lvl.$levelNum",
                title = item.title?.takeIf { it.isNotBlank() }
                    ?: getString(R.string.levels_gifter_badge),
                threshold = item.goal.toString(),
                badgeRes = badgeForLevel(levelNum),
                locked = locked
            )
        }
        rewardsAdapter.submit(rewards)
    }

    private fun badgeForLevel(level: Int): Int {
        return when (((level - 1).coerceAtLeast(0) % 6) + 1) {
            1 -> R.drawable.ic_level_badge_1
            2 -> R.drawable.ic_level_badge_2
            3 -> R.drawable.ic_level_badge_3
            4 -> R.drawable.ic_level_badge_4
            5 -> R.drawable.ic_level_badge_5
            else -> R.drawable.ic_level_badge_6
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        if (isConnected && rewardsAdapter.itemCount == 0) {
            fetchMyLevels()
        }
    }

    override fun onDestroy() {
        myLevelsCall?.cancel()
        myLevelsCall = null
        super.onDestroy()
    }

    private inner class LevelCardsAdapter(
        private val items: List<LevelCard>
    ) : RecyclerView.Adapter<LevelCardsAdapter.LevelCardViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LevelCardViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_level_hero_card, parent, false)
            // Full-width page so the next card never peeks
            val width = parent.measuredWidth.takeIf { it > 0 } ?: parent.width
            if (width > 0) {
                view.layoutParams = RecyclerView.LayoutParams(
                    width,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            return LevelCardViewHolder(view)
        }

        override fun onBindViewHolder(holder: LevelCardViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class LevelCardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val cardLevel: View = itemView.findViewById(R.id.cardLevel)
            private val txtLevelRoman: TextView = itemView.findViewById(R.id.txtLevelRoman)
            private val txtLevelRange: TextView = itemView.findViewById(R.id.txtLevelRange)
            private val imgCurrentBadge: ImageView = itemView.findViewById(R.id.imgCurrentBadge)

            fun bind(item: LevelCard) {
                txtLevelRoman.text = item.roman
                txtLevelRange.text = item.range
                imgCurrentBadge.setImageResource(item.badgeRes)
                cardLevel.setBackgroundResource(item.backgroundRes)
            }
        }
    }

    private inner class RewardsAdapter : RecyclerView.Adapter<RewardsAdapter.RewardViewHolder>() {
        private val items = mutableListOf<LevelReward>()

        fun submit(newItems: List<LevelReward>) {
            items.clear()
            items.addAll(newItems)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RewardViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_level_reward, parent, false)
            return RewardViewHolder(view)
        }

        override fun onBindViewHolder(holder: RewardViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class RewardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tagLocked: View = itemView.findViewById(R.id.tagLocked)
            private val txtRewardLevel: TextView = itemView.findViewById(R.id.txtRewardLevel)
            private val txtRewardTitle: TextView = itemView.findViewById(R.id.txtRewardTitle)
            private val txtRewardThreshold: TextView = itemView.findViewById(R.id.txtRewardThreshold)
            private val imgRewardBadge: ImageView = itemView.findViewById(R.id.imgRewardBadge)

            fun bind(item: LevelReward) {
                txtRewardLevel.text = item.levelLabel
                txtRewardTitle.text = item.title
                txtRewardThreshold.text = item.threshold
                imgRewardBadge.setImageResource(item.badgeRes)
                tagLocked.visibility = if (item.locked) View.VISIBLE else View.GONE
            }
        }
    }
}
