package com.app.alhawanajd

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.alhawanajd.databinding.ActivityGenderBinding
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.ProfileRequest
import com.app.model.ProfileResponse
import com.app.utils.AppUtils
import com.app.utils.Constants
import com.app.utils.SharedPref
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GenderActivity : BaseFragmentActivity() {

    companion object {
        const val FIELD_TYPE = "field_type"
        const val FIELD_VALUE = "field_value"
        const val EXTRA_GENDER = "extra_gender"

        private const val VALUE_RATHER_NOT = "rather not say"
    }

    private lateinit var bind: ActivityGenderBinding
    private lateinit var api: ApiInterface
    private var selectedGender: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityGenderBinding.inflate(layoutInflater)
        api = ApiClient.getClient().create(ApiInterface::class.java)
        setContentView(bind.root)

        ViewCompat.setOnApplyWindowInsetsListener(bind.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        selectedGender = (intent.getStringExtra(EXTRA_GENDER) ?: GetSet.getGender() ?: "")
            .trim()
            .lowercase()

        updateSelectionUi()

        bind.cancelBtn.setOnClickListener { finish() }
        bind.saveBtn.setOnClickListener {
            App.preventMultipleClick(it)
            saveGender()
        }

        bind.maleLay.setOnClickListener {
            selectedGender = Constants.TAG_MALE
            updateSelectionUi()
        }
        bind.femaleLay.setOnClickListener {
            selectedGender = Constants.TAG_FEMALE
            updateSelectionUi()
        }
        bind.ratherNotLay.setOnClickListener {
            selectedGender = VALUE_RATHER_NOT
            updateSelectionUi()
        }
    }

    private fun updateSelectionUi() {
        val isMale = selectedGender == Constants.TAG_MALE
        val isFemale = selectedGender == Constants.TAG_FEMALE
        val isRatherNot = selectedGender == VALUE_RATHER_NOT ||
                selectedGender.contains("rather")

        bind.maleLay.setBackgroundResource(
            if (isMale) R.drawable.bg_gender_option_selected else R.drawable.bg_gender_option
        )
        bind.femaleLay.setBackgroundResource(
            if (isFemale) R.drawable.bg_gender_option_selected else R.drawable.bg_gender_option
        )
        bind.ratherNotLay.setBackgroundResource(
            if (isRatherNot) R.drawable.bg_gender_option_selected else R.drawable.bg_gender_option
        )

        bind.maleCheck.visibility = if (isMale) View.VISIBLE else View.GONE
        bind.femaleCheck.visibility = if (isFemale) View.VISIBLE else View.GONE
        bind.ratherNotCheck.visibility = if (isRatherNot) View.VISIBLE else View.GONE
    }

    private fun displayGender(): String = when {
        selectedGender == Constants.TAG_MALE -> getString(R.string.male)
        selectedGender == Constants.TAG_FEMALE -> getString(R.string.female)
        selectedGender == VALUE_RATHER_NOT || selectedGender.contains("rather") ->
            getString(R.string.rather_not_to_say)
        else -> selectedGender
    }

    private fun saveGender() {
        if (selectedGender.isEmpty()) {
            App.makeToast(getString(R.string.gender_alert))
            return
        }
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, bind.root, false)
            return
        }

        showLoading()
        val request = ProfileRequest().apply {
            userId = GetSet.getUserId()
            profileId = GetSet.getUserId()
            gender = selectedGender
        }

        api.getProfile(request).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(
                call: Call<ProfileResponse>,
                response: Response<ProfileResponse>
            ) {
                hideLoading()
                val profile = response.body()
                if (response.isSuccessful && profile != null &&
                    profile.status == Constants.TAG_TRUE
                ) {
                    GetSet.setGender(selectedGender)
                    SharedPref.putString(SharedPref.GENDER, selectedGender)
                    App.makeToast(getString(R.string.profile_updated_successfully))

                    val result = Intent().apply {
                        putExtra(FIELD_TYPE, Constants.TAG_GENDER)
                        putExtra(FIELD_VALUE, displayGender())
                    }
                    setResult(Activity.RESULT_OK, result)
                    finish()
                } else {
                    App.makeToast(profile?.message ?: "Failed to update profile.")
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                hideLoading()
                App.makeToast("Network error: ${t.message}")
            }
        })
    }

    private fun showLoading() {
        window.setFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        )
    }

    private fun hideLoading() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        AppUtils.showSnack(this, bind.root, isConnected)
    }
}
