package com.app.alhawanajd.Video

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.model.GetSet
import com.app.model.poll.CreatePollRequest
import com.app.model.poll.DeletePollRequest
import com.app.model.poll.EditPollRequest
import com.app.model.poll.PollApiResponse
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

/**
 * Video poll page.
 * Create: full-width Create Poll (iOS)
 * Editing existing: Cancel | Save
 * Existing: Edit | Delete
 */
class CreateVideoPollActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_STREAM_NAME = "extra_stream_name"
        const val EXTRA_POLL_ID = "extra_poll_id"
        const val EXTRA_POLL_QUESTION = "extra_poll_question"
        const val EXTRA_POLL_OPTIONS = "extra_poll_options"
        const val EXTRA_POLL_DELETED = "extra_poll_deleted"
        private const val MAX_OPTIONS = 4
        private const val MAX_QUESTION = 200
        private const val MAX_OPTION = 80
    }

    private lateinit var optionsContainer: LinearLayout
    private lateinit var btnAddOption: View
    private lateinit var etQuestion: EditText
    private lateinit var tvQuestionCount: TextView
    private lateinit var btnBack: ImageView
    private lateinit var txtTitle: TextView
    private lateinit var btnCreatePoll: MaterialButton
    private lateinit var createButtonsLay: View
    private lateinit var manageButtonsLay: View
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var btnEdit: MaterialButton
    private lateinit var btnDelete: MaterialButton

    private var streamName: String = ""
    private var pollId: String = ""
    private var isExistingPoll = false
    private var isEditingExisting = false
    private var apiInterface: ApiInterface? = null
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_video_poll)

        streamName = intent.getStringExtra(EXTRA_STREAM_NAME).orEmpty()
        pollId = intent.getStringExtra(EXTRA_POLL_ID).orEmpty()
        isExistingPoll = !TextUtils.isEmpty(pollId)

        if (TextUtils.isEmpty(streamName)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        bindViews()
        preloadOptions()
        wireClicks()
        applyBottomMode()
    }

    private fun bindViews() {
        btnBack = findViewById(R.id.btnBack)
        txtTitle = findViewById(R.id.txtTitle)
        etQuestion = findViewById(R.id.etQuestion)
        tvQuestionCount = findViewById(R.id.tvQuestionCount)
        optionsContainer = findViewById(R.id.optionsContainer)
        btnAddOption = findViewById(R.id.btnAddOption)
        btnCreatePoll = findViewById(R.id.btnCreatePoll)
        createButtonsLay = findViewById(R.id.createButtonsLay)
        manageButtonsLay = findViewById(R.id.manageButtonsLay)
        btnCancel = findViewById(R.id.btnCancel)
        btnSave = findViewById(R.id.btnSave)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)

        tvQuestionCount.text = formatCount(R.string.poll_question_count, 0)
        etQuestion.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val len = (s?.length ?: 0).coerceAtMost(MAX_QUESTION)
                tvQuestionCount.text = formatCount(R.string.poll_question_count, len)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }
    }

    /** Western digits for counters (match iOS) — e.g. 0/200 not ٠/٢٠٠ */
    private fun formatCount(stringRes: Int, value: Int): String {
        return String.format(Locale.US, getString(stringRes), value)
    }

    private fun preloadOptions() {
        val question = intent.getStringExtra(EXTRA_POLL_QUESTION).orEmpty()
        val options = intent.getStringArrayListExtra(EXTRA_POLL_OPTIONS)

        if (!TextUtils.isEmpty(question)) {
            etQuestion.setText(question)
            tvQuestionCount.text =
                formatCount(R.string.poll_question_count, question.length.coerceAtMost(MAX_QUESTION))
        }

        if (options != null && options.isNotEmpty()) {
            options.forEach { addOptionRow(it) }
            while (optionsContainer.childCount < 2) addOptionRow()
        } else {
            addOptionRow()
            addOptionRow()
        }

        if (isExistingPoll && !isEditingExisting) {
            setFormEditable(false)
        }
    }

    private fun wireClicks() {
        btnBack.setOnClickListener { finish() }
        btnAddOption.setOnClickListener { addOptionRow() }

        btnCreatePoll.setOnClickListener { submitPoll() }
        btnCancel.setOnClickListener {
            if (isExistingPoll && isEditingExisting) {
                // Cancel edit → back to Edit | Delete
                isEditingExisting = false
                setFormEditable(false)
                applyBottomMode()
            } else {
                finish()
            }
        }
        btnSave.setOnClickListener { submitPoll() }

        btnEdit.setOnClickListener {
            isEditingExisting = true
            setFormEditable(true)
            applyBottomMode()
        }
        btnDelete.setOnClickListener { deletePoll() }
    }

    private fun applyBottomMode() {
        val isNewCreate = !isExistingPoll
        val isEditing = isExistingPoll && isEditingExisting
        val showManage = isExistingPoll && !isEditingExisting

        // New create → iOS-style single Create button + title
        btnCreatePoll.visibility = if (isNewCreate) View.VISIBLE else View.GONE
        createButtonsLay.visibility = if (isEditing) View.VISIBLE else View.GONE
        manageButtonsLay.visibility = if (showManage) View.VISIBLE else View.GONE

        txtTitle.setText(
            when {
                isNewCreate -> R.string.create_new_poll
                else -> R.string.title_poll
            }
        )

        val formEditable = isNewCreate || isEditing
        btnAddOption.visibility = when {
            !formEditable -> View.GONE
            optionsContainer.childCount >= MAX_OPTIONS -> View.GONE
            else -> View.VISIBLE
        }
    }

    private fun setFormEditable(editable: Boolean) {
        etQuestion.isEnabled = editable
        for (i in 0 until optionsContainer.childCount) {
            val row = optionsContainer.getChildAt(i)
            row.findViewById<EditText>(R.id.etOptionText).isEnabled = editable
            val ivRemove = row.findViewById<ImageView>(R.id.ivRemoveOption)
            if (!editable) {
                ivRemove.visibility = View.GONE
            } else if (i >= 2) {
                ivRemove.visibility = View.VISIBLE
            }
        }
    }

    private fun addOptionRow(prefill: String = "") {
        if (optionsContainer.childCount >= MAX_OPTIONS) {
            Toast.makeText(this, R.string.poll_max_options, Toast.LENGTH_SHORT).show()
            return
        }
        val index = optionsContainer.childCount
        val letter = optionLetter(index)
        val row = LayoutInflater.from(this)
            .inflate(R.layout.item_video_poll_option, optionsContainer, false)
        val tvLabel = row.findViewById<TextView>(R.id.tvOptionLabel)
        val etOption = row.findViewById<EditText>(R.id.etOptionText)
        val tvCount = row.findViewById<TextView>(R.id.tvCharCount)
        val ivRemove = row.findViewById<ImageView>(R.id.ivRemoveOption)

        tvLabel.text = letter
        etOption.hint = getString(R.string.poll_option_hint, letter)
        if (prefill.isNotEmpty()) {
            etOption.setText(prefill)
            tvCount.text = formatCount(R.string.poll_option_count, prefill.length.coerceAtMost(MAX_OPTION))
        } else {
            tvCount.text = formatCount(R.string.poll_option_count, 0)
        }

        val canRemove = index >= 2 && (!isExistingPoll || isEditingExisting)
        ivRemove.visibility = if (canRemove) View.VISIBLE else View.GONE
        ivRemove.setOnClickListener {
            optionsContainer.removeView(row)
            refreshOptionLabels()
        }

        etOption.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val len = (s?.length ?: 0).coerceAtMost(MAX_OPTION)
                tvCount.text = formatCount(R.string.poll_option_count, len)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        optionsContainer.addView(row)
        applyBottomMode()
    }

    /** Localized A/B/C/D (Arabic: أ/ب/ج/د). */
    private fun optionLetter(index: Int): String {
        val letters = resources.getStringArray(R.array.poll_option_letters)
        return if (index in letters.indices) letters[index] else ('A' + index).toString()
    }

    private fun refreshOptionLabels() {
        for (i in 0 until optionsContainer.childCount) {
            val row = optionsContainer.getChildAt(i)
            val letter = optionLetter(i)
            row.findViewById<TextView>(R.id.tvOptionLabel).text = letter
            row.findViewById<EditText>(R.id.etOptionText).hint =
                getString(R.string.poll_option_hint, letter)
            val ivRemove = row.findViewById<ImageView>(R.id.ivRemoveOption)
            val canRemove = i >= 2 && (!isExistingPoll || isEditingExisting)
            ivRemove.visibility = if (canRemove) View.VISIBLE else View.GONE
            ivRemove.setOnClickListener {
                optionsContainer.removeView(row)
                refreshOptionLabels()
            }
        }
        applyBottomMode()
    }

    private fun collectOptions(): List<String> {
        val list = ArrayList<String>()
        for (i in 0 until optionsContainer.childCount) {
            val text = optionsContainer.getChildAt(i)
                .findViewById<EditText>(R.id.etOptionText).text?.toString()?.trim().orEmpty()
            if (text.isNotEmpty()) list.add(text)
        }
        return list
    }

    private fun collectOptionsForResult(): ArrayList<String> {
        return ArrayList(collectOptions())
    }

    private fun submitPoll() {
        val question = etQuestion.text?.toString()?.trim().orEmpty()
        if (question.isEmpty()) {
            Toast.makeText(this, R.string.poll_question_required, Toast.LENGTH_SHORT).show()
            return
        }
        val options = collectOptions()
        if (options.size < 2) {
            Toast.makeText(this, R.string.poll_need_two_options, Toast.LENGTH_SHORT).show()
            return
        }
        if (options.size > MAX_OPTIONS) {
            Toast.makeText(this, R.string.poll_max_options, Toast.LENGTH_SHORT).show()
            return
        }

        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(streamName)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        showLoading()
        if (isExistingPoll && !TextUtils.isEmpty(pollId)) {
            val body = EditPollRequest(
                userId = userId,
                pollId = pollId,
                question = question,
                options = options
            )
            apiInterface?.editPoll(body)?.enqueue(pollCallback(question, isCreate = false))
        } else {
            val body = CreatePollRequest(
                userId = userId,
                streamName = streamName,
                question = question,
                options = options
            )
            apiInterface?.createPoll(body)?.enqueue(pollCallback(question, isCreate = true))
        }
    }

    private fun pollCallback(question: String, isCreate: Boolean) =
        object : Callback<PollApiResponse> {
            override fun onResponse(call: Call<PollApiResponse>, response: Response<PollApiResponse>) {
                hideLoading()
                val res = response.body()
                if (response.isSuccessful && Constants.TAG_TRUE.equals(res?.status, ignoreCase = true)) {
                    val successMsg = if (isCreate) {
                        res?.message ?: getString(R.string.poll_created_success)
                    } else {
                        res?.message ?: getString(R.string.poll_saved)
                    }
                    Toast.makeText(this@CreateVideoPollActivity, successMsg, Toast.LENGTH_SHORT).show()
                    if (isCreate) {
                        pollId = res?.result?.pollId.orEmpty()
                    }
                    val data = Intent().apply {
                        putExtra(EXTRA_POLL_ID, pollId)
                        putExtra(EXTRA_POLL_QUESTION, question)
                        putExtra(EXTRA_STREAM_NAME, streamName)
                        putStringArrayListExtra(EXTRA_POLL_OPTIONS, collectOptionsForResult())
                        putExtra(EXTRA_POLL_DELETED, false)
                    }
                    setResult(RESULT_OK, data)
                    finish()
                } else {
                    Toast.makeText(
                        this@CreateVideoPollActivity,
                        res?.message ?: getString(R.string.something_went_wrong),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<PollApiResponse>, t: Throwable) {
                hideLoading()
                Toast.makeText(
                    this@CreateVideoPollActivity,
                    R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private fun deletePoll() {
        if (TextUtils.isEmpty(pollId)) {
            setResult(RESULT_OK, Intent().putExtra(EXTRA_POLL_DELETED, true))
            finish()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }
        showLoading()
        apiInterface?.deletePoll(DeletePollRequest(userId, pollId))
            ?.enqueue(object : Callback<PollApiResponse> {
                override fun onResponse(call: Call<PollApiResponse>, response: Response<PollApiResponse>) {
                    hideLoading()
                    val res = response.body()
                    if (response.isSuccessful && Constants.TAG_TRUE.equals(res?.status, ignoreCase = true)) {
                        Toast.makeText(
                            this@CreateVideoPollActivity,
                            res?.message ?: getString(R.string.poll_deleted_success),
                            Toast.LENGTH_SHORT
                        ).show()
                        setResult(
                            RESULT_OK,
                            Intent()
                                .putExtra(EXTRA_POLL_DELETED, true)
                                .putExtra(EXTRA_POLL_ID, pollId)
                        )
                        finish()
                    } else {
                        Toast.makeText(
                            this@CreateVideoPollActivity,
                            res?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<PollApiResponse>, t: Throwable) {
                    hideLoading()
                    Toast.makeText(
                        this@CreateVideoPollActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun showLoading() {
        if (progressDialog == null) {
            progressDialog = ProgressDialog(this, R.style.CameraAlertDialog).apply {
                setCancelable(false)
                setMessage(getString(R.string.msg_please_wait))
            }
        }
        progressDialog?.show()
    }

    private fun hideLoading() {
        try {
            progressDialog?.dismiss()
        } catch (_: Exception) {
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
    }
}
