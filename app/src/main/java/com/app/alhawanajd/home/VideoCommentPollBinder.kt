package com.app.alhawanajd.home

import android.app.Activity
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.model.GetSet
import com.app.model.poll.PollResult
import com.app.model.poll.PollResultsRequest
import com.app.model.poll.PollResultsResponse
import com.app.model.poll.VotePollRequest
import com.app.utils.Constants
import com.app.utils.api.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

/**
 * Binds video poll UI inside the comments bottom sheet.
 * Additive helper — does not alter comment list / send flow.
 */
object VideoCommentPollBinder {

    fun interface VisibilityListener {
        fun onChanged(visible: Boolean)
    }

    @JvmStatic
    @JvmOverloads
    fun bind(
        sheetOrPollRoot: View,
        videoId: String?,
        apiInterface: ApiInterface?,
        activity: Activity?,
        onVisibilityChanged: VisibilityListener? = null
    ) {
        if (activity == null || apiInterface == null || TextUtils.isEmpty(videoId)) {
            return
        }
        val pollLay = resolvePollLay(sheetOrPollRoot) ?: return
        val questionView = pollLay.findViewById<TextView>(R.id.txtPollQuestion) ?: return
        val optionsContainer = pollLay.findViewById<LinearLayout>(R.id.pollOptionsContainer) ?: return
        val voteCountView = pollLay.findViewById<TextView>(R.id.txtPollVoteCount) ?: return

        setPollVisible(pollLay, false, onVisibilityChanged)
        optionsContainer.removeAllViews()

        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) return

        val body = PollResultsRequest(userId = userId, videoId = videoId)
        apiInterface.pollResults(body).enqueue(object : Callback<PollResultsResponse> {
            override fun onResponse(
                call: Call<PollResultsResponse>,
                response: Response<PollResultsResponse>
            ) {
                if (activity.isFinishing) return
                val res = response.body()
                if (!response.isSuccessful
                    || !Constants.TAG_TRUE.equals(res?.status, ignoreCase = true)
                ) {
                    setPollVisible(pollLay, false, onVisibilityChanged)
                    return
                }
                val poll = res?.result?.firstOrNull()
                if (poll == null || poll.options.isNullOrEmpty()) {
                    setPollVisible(pollLay, false, onVisibilityChanged)
                    return
                }
                renderPoll(
                    activity,
                    apiInterface,
                    pollLay,
                    questionView,
                    optionsContainer,
                    voteCountView,
                    poll,
                    onVisibilityChanged
                )
            }

            override fun onFailure(call: Call<PollResultsResponse>, t: Throwable) {
                if (!activity.isFinishing) {
                    setPollVisible(pollLay, false, onVisibilityChanged)
                }
            }
        })
    }

    private fun resolvePollLay(root: View): View? {
        return if (root.id == R.id.videoPollLay) root else root.findViewById(R.id.videoPollLay)
    }

    private fun setPollVisible(
        pollLay: View,
        visible: Boolean,
        onVisibilityChanged: VisibilityListener?
    ) {
        if (onVisibilityChanged != null) {
            if (visible) pollLay.visibility = View.VISIBLE
            onVisibilityChanged.onChanged(visible)
        } else {
            pollLay.visibility = if (visible) View.VISIBLE else View.GONE
        }
    }

    private fun renderPoll(
        activity: Activity,
        apiInterface: ApiInterface,
        pollLay: View,
        questionView: TextView,
        optionsContainer: LinearLayout,
        voteCountView: TextView,
        poll: PollResult,
        onVisibilityChanged: VisibilityListener?
    ) {
        setPollVisible(pollLay, true, onVisibilityChanged)
        questionView.text = poll.question.orEmpty()
        optionsContainer.removeAllViews()

        val hasVoted = poll.hasVoted == true || poll.isEnded == true
        val myOptionId = poll.myOptionId
        val inflater = LayoutInflater.from(activity)

        poll.options?.forEach { option ->
            val row = inflater.inflate(R.layout.item_comment_poll_option, optionsContainer, false)
            val txt = row.findViewById<TextView>(R.id.txtOptionText)
            val percentTv = row.findViewById<TextView>(R.id.txtOptionPercent)
            val fillView = row.findViewById<View>(R.id.pollFillView)
            txt.text = option.text.orEmpty()

            val pct = (option.percent ?: 0).coerceIn(0, 100)
            val isMine = hasVoted && !TextUtils.isEmpty(myOptionId)
                    && myOptionId.equals(option.optionId, ignoreCase = true)

            if (hasVoted) {
                percentTv.visibility = View.VISIBLE
                // Western digits always (match iOS) — do not localize % to Arabic-Indic
                percentTv.textDirection = View.TEXT_DIRECTION_LTR
                percentTv.text = String.format(Locale.US, "%d%%", pct)
                // Selected = full purple border + grey track (iOS). Lavender only = percent fill.
                row.setBackgroundResource(
                    if (isMine) R.drawable.bg_comment_poll_option_selected
                    else R.drawable.bg_comment_poll_option
                )
                applyRoundedClip(row)
                fillView.visibility = View.VISIBLE
                // Keep fill under border so purple outline stays a full line around the bar
                applyPercentFill(row, fillView, pct, insetForBorder = isMine)
                if (poll.isEnded != true) {
                    row.setOnClickListener {
                        // Tap own selected option → cancel vote; other options → change vote
                        if (isMine) {
                            cancelVote(
                                activity,
                                apiInterface,
                                pollLay,
                                questionView,
                                optionsContainer,
                                voteCountView,
                                poll.pollId,
                                onVisibilityChanged
                            )
                        } else {
                            vote(
                                activity,
                                apiInterface,
                                pollLay,
                                questionView,
                                optionsContainer,
                                voteCountView,
                                poll.pollId,
                                option.optionId,
                                onVisibilityChanged
                            )
                        }
                    }
                } else {
                    row.setOnClickListener(null)
                }
            } else {
                percentTv.visibility = View.GONE
                fillView.visibility = View.GONE
                val lp = fillView.layoutParams
                lp.width = 0
                fillView.layoutParams = lp
                row.setBackgroundResource(R.drawable.bg_comment_poll_option)
                applyRoundedClip(row)
                row.setOnClickListener {
                    vote(
                        activity,
                        apiInterface,
                        pollLay,
                        questionView,
                        optionsContainer,
                        voteCountView,
                        poll.pollId,
                        option.optionId,
                        onVisibilityChanged
                    )
                }
            }
            optionsContainer.addView(row)
        }

        val total = poll.totalVotes ?: 0
        if (hasVoted || total > 0) {
            voteCountView.visibility = View.VISIBLE
            // Keep Arabic label words; force Western digits like iOS
            val pattern = if (total == 1) {
                activity.getString(R.string.poll_vote_count)
            } else {
                activity.getString(R.string.poll_votes_count)
            }
            voteCountView.text = String.format(Locale.US, pattern, total)
        } else {
            voteCountView.visibility = View.GONE
        }
    }

    /** Clip row to 10dp rounded rect so border/fill corners stay smooth. */
    private fun applyRoundedClip(row: View) {
        val radius = 10f * row.resources.displayMetrics.density
        row.outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(view: View, outline: android.graphics.Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, radius)
            }
        }
        row.clipToOutline = true
    }

    /** Lavender fill width = percent only; LTR from left, Arabic/RTL from right. */
    private fun applyPercentFill(row: View, fillView: View, pct: Int, insetForBorder: Boolean = false) {
        val apply = {
            val parentW = row.width
            val parentH = row.height
            if (parentW > 0 && parentH > 0) {
                val density = row.resources.displayMetrics.density
                val inset = if (insetForBorder) (2 * density).toInt() else 0
                val corner = if (insetForBorder) 8f * density else 10f * density
                val usableW = (parentW - inset * 2).coerceAtLeast(0)
                val fillW = ((usableW * pct) / 100f).toInt().coerceAtLeast(if (pct > 0) 1 else 0)
                val fullWidth = pct >= 100 || fillW >= usableW
                val endR = if (fullWidth) corner else 0f
                val isRtl = LocaleManager.isRtlLanguage(row.context)
                // LTR: round left / square right until full. RTL: round right / square left until full.
                val radii = if (isRtl) {
                    floatArrayOf(endR, endR, corner, corner, corner, corner, endR, endR)
                } else {
                    floatArrayOf(corner, corner, endR, endR, endR, endR, corner, corner)
                }
                val fillBg = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                    setColor(0xFFE0D4E4.toInt())
                    cornerRadii = radii
                }
                fillView.background = fillBg

                val lp = fillView.layoutParams
                if (lp is android.widget.RelativeLayout.LayoutParams) {
                    lp.topMargin = inset
                    lp.bottomMargin = inset
                    lp.removeRule(android.widget.RelativeLayout.ALIGN_PARENT_START)
                    lp.removeRule(android.widget.RelativeLayout.ALIGN_PARENT_END)
                    lp.removeRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT)
                    lp.removeRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT)
                    lp.removeRule(android.widget.RelativeLayout.ALIGN_PARENT_TOP)
                    lp.removeRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM)
                    if (isRtl) {
                        lp.leftMargin = 0
                        lp.rightMargin = inset
                        lp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT)
                    } else {
                        lp.leftMargin = inset
                        lp.rightMargin = 0
                        lp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT)
                    }
                    lp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL)
                }
                lp.width = fillW
                lp.height = (parentH - inset * 2).coerceAtLeast(0)
                fillView.layoutParams = lp
            }
        }
        if (row.width > 0) {
            apply()
        } else {
            row.post { apply() }
        }
    }

    private fun vote(
        activity: Activity,
        apiInterface: ApiInterface,
        pollLay: View,
        questionView: TextView,
        optionsContainer: LinearLayout,
        voteCountView: TextView,
        pollId: String?,
        optionId: String?,
        onVisibilityChanged: VisibilityListener?
    ) {
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(pollId) || TextUtils.isEmpty(optionId)) return

        apiInterface.votePoll(VotePollRequest(userId = userId, pollId = pollId!!, optionId = optionId!!))
            .enqueue(voteCallback(
                activity, apiInterface, pollLay, questionView, optionsContainer, voteCountView, onVisibilityChanged
            ))
    }

    /** Remove current user's vote — same endpoint, action = "cancel". */
    private fun cancelVote(
        activity: Activity,
        apiInterface: ApiInterface,
        pollLay: View,
        questionView: TextView,
        optionsContainer: LinearLayout,
        voteCountView: TextView,
        pollId: String?,
        onVisibilityChanged: VisibilityListener?
    ) {
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(pollId)) return

        apiInterface.votePoll(
            VotePollRequest(userId = userId, pollId = pollId!!, action = "cancel")
        ).enqueue(voteCallback(
            activity, apiInterface, pollLay, questionView, optionsContainer, voteCountView, onVisibilityChanged
        ))
    }

    private fun voteCallback(
        activity: Activity,
        apiInterface: ApiInterface,
        pollLay: View,
        questionView: TextView,
        optionsContainer: LinearLayout,
        voteCountView: TextView,
        onVisibilityChanged: VisibilityListener?
    ): Callback<com.app.model.poll.PollApiResponse> {
        return object : Callback<com.app.model.poll.PollApiResponse> {
            override fun onResponse(
                call: Call<com.app.model.poll.PollApiResponse>,
                response: Response<com.app.model.poll.PollApiResponse>
            ) {
                if (activity.isFinishing) return
                val res = response.body()
                if (response.isSuccessful
                    && Constants.TAG_TRUE.equals(res?.status, ignoreCase = true)
                    && res?.result != null
                ) {
                    renderPoll(
                        activity,
                        apiInterface,
                        pollLay,
                        questionView,
                        optionsContainer,
                        voteCountView,
                        res.result!!,
                        onVisibilityChanged
                    )
                } else if (res?.result != null && res.result!!.isEnded == true) {
                    renderPoll(
                        activity,
                        apiInterface,
                        pollLay,
                        questionView,
                        optionsContainer,
                        voteCountView,
                        res.result!!,
                        onVisibilityChanged
                    )
                    if (!TextUtils.isEmpty(res.message)) {
                        Toast.makeText(activity, res.message, Toast.LENGTH_SHORT).show()
                    }
                } else if (!TextUtils.isEmpty(res?.message)) {
                    Toast.makeText(activity, res?.message, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.app.model.poll.PollApiResponse>, t: Throwable) {
                if (!activity.isFinishing) {
                    Toast.makeText(activity, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
