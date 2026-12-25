package com.app.alhawanajd

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.Report
import com.app.model.dm.DmChatDetailsResponse
import com.app.model.dm.DmUpdateStatusResponse
import com.app.utils.AdminData
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.makeramen.roundedimageview.RoundedImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.HashMap

/**
 * Chat options for DM: mute / pin / report / block via
 * POST /dm/chatdetails and POST /dm/updatestatus.
 */
class ChatSettingsActivity : BaseActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var userImage: RoundedImageView
    private lateinit var txtName: TextView
    private lateinit var txtBlock: TextView
    private lateinit var txtReport: TextView
    private lateinit var switchMute: ImageView
    private lateinit var switchPin: ImageView
    private lateinit var rowMute: LinearLayout
    private lateinit var rowPin: LinearLayout
    private lateinit var rowReport: LinearLayout
    private lateinit var rowBlock: LinearLayout
    private lateinit var progressBar: ProgressBar

    private var partnerId: String = ""
    private var partnerName: String = ""
    private var partnerImage: String = ""
    private var conversationId: String = ""
    private var isBlocked: Boolean = false
    private var isMuted: Boolean = false
    private var isPinned: Boolean = false
    private var isReported: Boolean = false
    private var statusUpdating: Boolean = false

    private val api: ApiInterface by lazy { ApiClient.getClient().create(ApiInterface::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_settings)

        btnBack = findViewById(R.id.btnBack)
        userImage = findViewById(R.id.userImage)
        txtName = findViewById(R.id.txtName)
        txtBlock = findViewById(R.id.txtBlock)
        txtReport = findViewById(R.id.txtReport)
        switchMute = findViewById(R.id.switchMute)
        switchPin = findViewById(R.id.switchPin)
        rowMute = findViewById(R.id.rowMute)
        rowPin = findViewById(R.id.rowPin)
        rowReport = findViewById(R.id.rowReport)
        rowBlock = findViewById(R.id.rowBlock)
        progressBar = findViewById(R.id.progressBar)

        partnerId = intent.getStringExtra(EXTRA_PARTNER_ID).orEmpty()
        partnerName = intent.getStringExtra(EXTRA_PARTNER_NAME).orEmpty()
        partnerImage = intent.getStringExtra(EXTRA_PARTNER_IMAGE).orEmpty()
        conversationId = intent.getStringExtra(EXTRA_CONVERSATION_ID).orEmpty()
        isBlocked = intent.getBooleanExtra(EXTRA_IS_BLOCKED, false)
        isMuted = intent.getBooleanExtra(EXTRA_IS_MUTED, false)
        isPinned = intent.getBooleanExtra(EXTRA_IS_PINNED, false)
        isReported = intent.getBooleanExtra(EXTRA_IS_REPORTED, false)

        val ivReportChevron = findViewById<ImageView>(R.id.ivReportChevron)
        val ivBlockChevron = findViewById<ImageView>(R.id.ivBlockChevron)
        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
            ivReportChevron.scaleX = -1f
            ivBlockChevron.scaleX = -1f
            // Mirror custom switch drawables for Arabic (thumb ON/OFF side)
            switchMute.scaleX = -1f
            switchPin.scaleX = -1f
        } else {
            ivReportChevron.scaleX = 1f
            ivBlockChevron.scaleX = 1f
            switchMute.scaleX = 1f
            switchPin.scaleX = 1f
        }

        txtName.text = if (!TextUtils.isEmpty(partnerName)) partnerName else getString(R.string.app_name)
        refreshUi()

        Glide.with(this)
            .load(partnerImage)
            .placeholder(R.drawable.default_profile_image)
            .error(R.drawable.default_profile_image)
            .into(userImage)

        btnBack.setOnClickListener { finishWithState() }

        rowMute.setOnClickListener { toggleStatus(TYPE_MUTE, !isMuted) }
        switchMute.setOnClickListener { toggleStatus(TYPE_MUTE, !isMuted) }

        rowPin.setOnClickListener { toggleStatus(TYPE_PIN, !isPinned) }
        switchPin.setOnClickListener { toggleStatus(TYPE_PIN, !isPinned) }

        rowReport.setOnClickListener {
            if (isReported) {
                // Turn off report
                toggleStatus(TYPE_REPORT, false)
            } else {
                openReportSheet()
            }
        }

        rowBlock.setOnClickListener {
            if (isBlocked) {
                toggleStatus(TYPE_BLOCK, false)
            } else {
                showBlockConfirmDialog()
            }
        }

        loadChatDetails()
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        finishWithState()
    }

    private fun finishWithState() {
        setResult(
            RESULT_OK,
            Intent()
                .putExtra(EXTRA_ACTION, ACTION_STATE_SYNC)
                .putExtra(EXTRA_IS_BLOCKED, isBlocked)
                .putExtra(EXTRA_IS_MUTED, isMuted)
                .putExtra(EXTRA_IS_PINNED, isPinned)
                .putExtra(EXTRA_IS_REPORTED, isReported)
        )
        finish()
    }

    private fun refreshUi() {
        updateBlockLabel()
        updateReportLabel()
        updateMuteSwitch()
        updatePinSwitch()
    }

    private fun loadChatDetails() {
        if (TextUtils.isEmpty(conversationId) || TextUtils.isEmpty(GetSet.getUserId())) return
        if (!NetworkReceiver.isConnected()) return

        setLoading(true)
        val body = HashMap<String, Any>()
        body["user_id"] = GetSet.getUserId()
        body["conversation_id"] = conversationId

        // POST /dm/chatdetails — load mute/pin/block/report on open
        api.dmChatDetails(body).enqueue(object : Callback<DmChatDetailsResponse> {
            override fun onResponse(
                call: Call<DmChatDetailsResponse>,
                response: Response<DmChatDetailsResponse>
            ) {
                setLoading(false)
                if (isFinishing) return
                val bodyRes = response.body()
                if (!response.isSuccessful || bodyRes == null || !bodyRes.isSuccess) return

                isMuted = bodyRes.isMuted
                isPinned = bodyRes.isPinned
                isBlocked = bodyRes.isBlocked
                isReported = bodyRes.isReported

                bodyRes.oppositeUser?.let { opposite ->
                    if (!TextUtils.isEmpty(opposite.name)) {
                        partnerName = opposite.name
                        txtName.text = partnerName
                    }
                    if (!TextUtils.isEmpty(opposite.profileImage)) {
                        partnerImage = opposite.profileImage
                        Glide.with(this@ChatSettingsActivity)
                            .load(partnerImage)
                            .placeholder(R.drawable.default_profile_image)
                            .error(R.drawable.default_profile_image)
                            .into(userImage)
                    }
                }
                refreshUi()
            }

            override fun onFailure(call: Call<DmChatDetailsResponse>, t: Throwable) {
                setLoading(false)
                // Keep intent extras
            }
        })
    }

    private fun toggleStatus(type: String, value: Boolean, reportId: String? = null, reportText: String? = null) {
        if (statusUpdating) return
        if (TextUtils.isEmpty(conversationId) || TextUtils.isEmpty(GetSet.getUserId())) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }

        statusUpdating = true
        setLoading(true)
        val body = HashMap<String, Any>()
        body["user_id"] = GetSet.getUserId()
        body["conversation_id"] = conversationId
        body["type"] = type
        body["value"] = value
        if (TYPE_REPORT == type && value) {
            if (!TextUtils.isEmpty(reportId)) body["report_id"] = reportId!!
            if (!TextUtils.isEmpty(reportText)) body["report"] = reportText!!
        }

        api.dmUpdateStatus(body).enqueue(object : Callback<DmUpdateStatusResponse> {
            override fun onResponse(
                call: Call<DmUpdateStatusResponse>,
                response: Response<DmUpdateStatusResponse>
            ) {
                statusUpdating = false
                setLoading(false)
                if (isFinishing) return
                val res = response.body()
                if (!response.isSuccessful || res == null || !res.isSuccess) {
                    Toast.makeText(
                        this@ChatSettingsActivity,
                        res?.message?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.something_went_wrong),
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
                when (type) {
                    TYPE_MUTE -> {
                        isMuted = value
                        updateMuteSwitch()
                    }
                    TYPE_PIN -> {
                        isPinned = value
                        updatePinSwitch()
                    }
                    TYPE_BLOCK -> {
                        isBlocked = value
                        updateBlockLabel()
                        Toast.makeText(
                            this@ChatSettingsActivity,
                            if (isBlocked) R.string.user_blocked_successfully
                            else R.string.unblocked_successfully,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    TYPE_REPORT -> {
                        isReported = value
                        updateReportLabel()
                        Toast.makeText(
                            this@ChatSettingsActivity,
                            if (isReported) R.string.dm_report_success else R.string.dm_unreport_success,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            override fun onFailure(call: Call<DmUpdateStatusResponse>, t: Throwable) {
                statusUpdating = false
                setLoading(false)
                if (isFinishing) return
                Toast.makeText(
                    this@ChatSettingsActivity,
                    R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun setLoading(loading: Boolean) {
        if (!::progressBar.isInitialized) return
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showBlockConfirmDialog() {
        if (isFinishing || statusUpdating) return
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_chat_block_confirm)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.78f).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val name = if (!TextUtils.isEmpty(partnerName)) partnerName else getString(R.string.app_name)
        dialog.findViewById<TextView>(R.id.txtBlockMessage).text =
            getString(R.string.dm_block_message, name)

        dialog.findViewById<TextView>(R.id.btnBlockCancel).setOnClickListener {
            dialog.dismiss()
        }
        dialog.findViewById<TextView>(R.id.btnBlockConfirm).setOnClickListener {
            dialog.dismiss()
            toggleStatus(TYPE_BLOCK, true)
        }
        dialog.show()
    }

    private fun openReportSheet() {
        var reasons: List<Report> = AdminData.userReportList
        if (reasons.isNullOrEmpty()) {
            reasons = AdminData.reportList
        }
        if (reasons.isNullOrEmpty()) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_user_report, null)
        val sheet = BottomSheetDialog(this, R.style.VideoCommentNewDialog)
        sheet.setContentView(sheetView)
        val reportsView = sheetView.findViewById<RecyclerView>(R.id.reportView)
        reportsView.layoutManager = LinearLayoutManager(this)
        reportsView.adapter = DmReportPickAdapter(reasons) { report ->
            sheet.dismiss()
            val lang = LocaleManager.getLanguageCode(this)
            var label = if (lang != null && lang.lowercase().startsWith("ar")) {
                report.arabic_name?.takeIf { it.isNotBlank() } ?: report.arabic_title
            } else {
                report.name?.takeIf { it.isNotBlank() } ?: report.title
            }
            if (label.isNullOrBlank()) label = ""
            toggleStatus(TYPE_REPORT, true, report.id, label)
        }
        sheet.show()
    }

    private fun updateMuteSwitch() {
        switchMute.setImageResource(
            if (isMuted) R.drawable.new_ic_switch_on else R.drawable.new_ic_switch_off
        )
    }

    private fun updatePinSwitch() {
        switchPin.setImageResource(
            if (isPinned) R.drawable.new_ic_switch_on else R.drawable.new_ic_switch_off
        )
    }

    private fun updateBlockLabel() {
        txtBlock.text = if (isBlocked) getString(R.string.unblock) else getString(R.string.block)
    }

    private fun updateReportLabel() {
        txtReport.text = if (isReported) getString(R.string.unreported) else getString(R.string.report_comment)
    }

    private class DmReportPickAdapter(
        private val items: List<Report>,
        private val onPick: (Report) -> Unit
    ) : RecyclerView.Adapter<DmReportPickAdapter.Holder>() {

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): Holder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_user_report, parent, false)
            return Holder(view)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val report = items[position]
            val ctx = holder.itemView.context
            val lang = LocaleManager.getLanguageCode(ctx)
            val label = if (lang != null && lang.lowercase().startsWith("ar")) {
                report.arabic_name?.takeIf { it.isNotBlank() }
                    ?: report.arabic_title?.takeIf { it.isNotBlank() }
                    ?: ""
            } else {
                report.name?.takeIf { it.isNotBlank() }
                    ?: report.title?.takeIf { it.isNotBlank() }
                    ?: ""
            }
            holder.txtReport.text = label
            holder.itemReportLay.setOnClickListener {
                App.preventMultipleClick(it)
                onPick(report)
            }
        }

        override fun getItemCount(): Int = items.size

        class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtReport: TextView = itemView.findViewById(R.id.txtReport)
            val itemReportLay: View = itemView.findViewById(R.id.itemReportLay)
        }
    }

    companion object {
        const val EXTRA_PARTNER_ID = "chat_settings_partner_id"
        const val EXTRA_PARTNER_NAME = "chat_settings_partner_name"
        const val EXTRA_PARTNER_IMAGE = "chat_settings_partner_image"
        const val EXTRA_CONVERSATION_ID = "chat_settings_conversation_id"
        const val EXTRA_IS_BLOCKED = "chat_settings_is_blocked"
        const val EXTRA_IS_MUTED = "chat_settings_is_muted"
        const val EXTRA_IS_PINNED = "chat_settings_is_pinned"
        const val EXTRA_IS_REPORTED = "chat_settings_is_reported"
        const val EXTRA_ACTION = "chat_settings_action"
        const val ACTION_REPORT = "report"
        const val ACTION_BLOCK = "block"
        const val ACTION_STATE_SYNC = "state_sync"

        const val TYPE_MUTE = "mute"
        const val TYPE_PIN = "pin"
        const val TYPE_BLOCK = "block"
        const val TYPE_REPORT = "report"
    }
}
