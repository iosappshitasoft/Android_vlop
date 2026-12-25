package com.app.alhawanajd.profile

import android.app.ProgressDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.playlist.CreatePlaylistRequest
import com.app.model.playlist.EditPlaylistRequest
import com.app.model.playlist.PlaylistApiResponse
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Name a new playlist (createplaylist) or change an existing name (editplaylist).
 */
class NamePlaylistActivity : BaseActivity() {

    companion object {
        const val EXTRA_PLAYLIST_NAME = "extra_playlist_name"
        const val EXTRA_PLAYLIST_ID = "extra_playlist_id"
        /** When true: Change playlist name UI + editplaylist API. */
        const val EXTRA_IS_EDIT = "extra_is_edit"
        private const val MAX_NAME = 25
    }

    private lateinit var etPlaylistName: EditText
    private lateinit var btnClear: ImageView
    private lateinit var tvCharCount: TextView
    private lateinit var btnNext: MaterialButton
    private lateinit var apiInterface: ApiInterface
    private var progressDialog: ProgressDialog? = null
    private var submitting = false

    private var isEditMode = false
    private var playlistId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_name_playlist)

        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        isEditMode = intent.getBooleanExtra(EXTRA_IS_EDIT, false)
        playlistId = intent.getStringExtra(EXTRA_PLAYLIST_ID).orEmpty()
        val existingName = intent.getStringExtra(EXTRA_PLAYLIST_NAME).orEmpty()

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val txtTitle = findViewById<TextView>(R.id.txtTitle)
        etPlaylistName = findViewById(R.id.etPlaylistName)
        btnClear = findViewById(R.id.btnClear)
        tvCharCount = findViewById(R.id.tvCharCount)
        btnNext = findViewById(R.id.btnNext)

        if (LocaleManager.isRtlLanguage(this)) {
            btnBack.rotation = 180f
        }

        if (isEditMode) {
            txtTitle.setText(R.string.change_playlist_name)
            btnNext.setText(R.string.done)
            if (existingName.isNotEmpty()) {
                etPlaylistName.setText(existingName)
                etPlaylistName.setSelection(existingName.length.coerceAtMost(MAX_NAME))
            }
        }

        val initialLen = (etPlaylistName.text?.length ?: 0).coerceAtMost(MAX_NAME)
        tvCharCount.text = formatCharCount(initialLen)
        btnClear.visibility = if (initialLen > 0) View.VISIBLE else View.GONE

        btnBack.setOnClickListener { finish() }
        btnClear.setOnClickListener { etPlaylistName.setText("") }

        etPlaylistName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val len = (s?.length ?: 0).coerceAtMost(MAX_NAME)
                tvCharCount.text = formatCharCount(len)
                btnClear.visibility = if (len > 0) View.VISIBLE else View.GONE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnNext.setOnClickListener {
            val name = etPlaylistName.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                Toast.makeText(this, R.string.playlist_name_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (isEditMode) {
                editPlaylist(name)
            } else {
                createPlaylist(name)
            }
        }
    }

    private fun createPlaylist(name: String) {
        if (submitting) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        submitting = true
        showLoading()
        apiInterface.createPlaylist(CreatePlaylistRequest(userId, name))
            .enqueue(object : Callback<PlaylistApiResponse> {
                override fun onResponse(
                    call: Call<PlaylistApiResponse>,
                    response: Response<PlaylistApiResponse>
                ) {
                    submitting = false
                    hideLoading()
                    val body = response.body()
                    val newId = body?.result?.playlistId
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                        && !TextUtils.isEmpty(newId)
                    ) {
                        val intent = Intent(
                            this@NamePlaylistActivity,
                            SelectPlaylistVideosActivity::class.java
                        )
                        intent.putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_ID, newId)
                        intent.putExtra(
                            SelectPlaylistVideosActivity.EXTRA_PLAYLIST_NAME,
                            body.result?.name ?: name
                        )
                        startActivity(intent)
                        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
                        finish()
                    } else {
                        Toast.makeText(
                            this@NamePlaylistActivity,
                            body?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<PlaylistApiResponse>, t: Throwable) {
                    submitting = false
                    hideLoading()
                    Toast.makeText(
                        this@NamePlaylistActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun editPlaylist(name: String) {
        if (submitting) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        val userId = GetSet.getUserId()
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(playlistId)) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
            return
        }

        submitting = true
        showLoading()
        apiInterface.editPlaylist(EditPlaylistRequest(userId, playlistId, name))
            .enqueue(object : Callback<PlaylistApiResponse> {
                override fun onResponse(
                    call: Call<PlaylistApiResponse>,
                    response: Response<PlaylistApiResponse>
                ) {
                    submitting = false
                    hideLoading()
                    val body = response.body()
                    if (response.isSuccessful
                        && body != null
                        && Constants.TAG_TRUE.equals(body.status, ignoreCase = true)
                    ) {
                        val updated = body.result?.name ?: name
                        Toast.makeText(
                            this@NamePlaylistActivity,
                            body.message ?: getString(R.string.playlist_updated),
                            Toast.LENGTH_SHORT
                        ).show()
                        val data = Intent()
                        data.putExtra(EXTRA_PLAYLIST_NAME, updated)
                        data.putExtra(EXTRA_PLAYLIST_ID, playlistId)
                        setResult(RESULT_OK, data)
                        finish()
                    } else {
                        Toast.makeText(
                            this@NamePlaylistActivity,
                            body?.message ?: getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<PlaylistApiResponse>, t: Throwable) {
                    submitting = false
                    hideLoading()
                    Toast.makeText(
                        this@NamePlaylistActivity,
                        R.string.something_went_wrong,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun showLoading() {
        if (progressDialog == null) {
            progressDialog = ProgressDialog(this).apply {
                setMessage(getString(R.string.msg_please_wait))
                setCancelable(false)

                setOnShowListener {
                    val progressBar = findViewById<ProgressBar>(
                        android.R.id.progress
                    )

                    progressBar?.indeterminateTintList =
                        ColorStateList.valueOf(
                            ContextCompat.getColor(
                                this@NamePlaylistActivity,
                                R.color.colorPrimary
                            )
                        )
                }
            }
        }
        progressDialog?.show()
    }

    private fun hideLoading() {
        progressDialog?.dismiss()
    }

    /** Keep Western digits (0/25) even when app language is Arabic. */
    private fun formatCharCount(len: Int): String {
        return String.format(
            java.util.Locale.US,
            getString(R.string.playlist_name_count),
            len,
            MAX_NAME
        )
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }
}
