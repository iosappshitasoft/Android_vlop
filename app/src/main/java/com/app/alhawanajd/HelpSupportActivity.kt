package com.app.alhawanajd

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import com.app.alhawanajd.databinding.ActivityHelpSupportBinding
import com.app.helper.LocaleManager
import com.app.utils.AdminData
import com.app.utils.AppUtils
import com.app.utils.Logging
import com.r0adkll.slidr.Slidr
import com.r0adkll.slidr.model.SlidrConfig
import com.r0adkll.slidr.model.SlidrPosition

class HelpSupportActivity : BaseFragmentActivity() {

    private lateinit var binding: ActivityHelpSupportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpSupportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = android.graphics.Color.parseColor("#0D2240")
        window.navigationBarColor = android.graphics.Color.parseColor("#060B14")

        Slidr.attach(
            this,
            SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400f)
                .distanceThreshold(0.25f)
                .build()
        )

        binding.btnBack.rotation = if (LocaleManager.isRTL()) 180f else 0f
        binding.btnBack.setOnClickListener {
            App.preventMultipleClick(it)
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnContactUs.setOnClickListener {
            if (App.isPreventMultipleClick()) return@setOnClickListener
            App.preventMultipleClick(it)
            sendEmail()
        }
    }

    private fun sendEmail() {
        try {
            var reportContent = ""

            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(AdminData.contactEmail))
                putExtra(Intent.EXTRA_SUBJECT, "Feedback")
                putExtra(Intent.EXTRA_TEXT, reportContent)
            }

            try {
                startActivity(Intent.createChooser(emailIntent, "Email"))
            } catch (e: Exception) {
                App.makeToast(e.message)
            }

        } catch (e: Exception) {
            Logging.e("TAG", "sendEmail: ${e.message}")
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        AppUtils.showSnack(applicationContext, binding.parentLay, isConnected)
    }
}
