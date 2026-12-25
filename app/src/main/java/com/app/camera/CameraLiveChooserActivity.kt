package com.app.camera

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.app.alhawanajd.BaseActivity
import com.app.alhawanajd.R
import com.app.camera.audioimage.ImageAndAudioMixerActivity
import com.app.camera.textpost.TextPostActivity
import com.app.utils.Constants


class CameraLiveChooserActivity : BaseActivity() {

    private lateinit var tabCamera: TextView
    private lateinit var tabLive: TextView
    private lateinit var imgCamera: ImageView
    private lateinit var imgLive: ImageView
    private lateinit var tabAudio: TextView
    private lateinit var imgAudio: ImageView

    private lateinit var tabImage: TextView
    private lateinit var imgImage: ImageView
    private lateinit var tabText: TextView
    private lateinit var imgText: ImageView
    private lateinit var tabAds: TextView
    private lateinit var imgAds: ImageView
    var isAdsMode = false
        private set


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera_live_chooser)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        tabCamera = findViewById(R.id.tabCamera)
        imgCamera = findViewById(R.id.imgCamera)
        tabImage = findViewById(R.id.tabImage)
        imgImage = findViewById(R.id.imgImage)
        tabText = findViewById(R.id.tabText)
        imgText = findViewById(R.id.imgText)
        tabAds = findViewById(R.id.tabAds)
        imgAds = findViewById(R.id.imgAds)

        loadFragment(newCameraFragment(false))
        selectCameraTab()

        tabCamera.setOnClickListener {
            isAdsMode = false
            selectCameraTab()
        }

        tabAds.setOnClickListener {
            isAdsMode = true
            updateTabUI(5)
        }

        tabImage.setOnClickListener {
            // Launch image+audio flow; Camera tab stays selected when returning (onResume)
            val intent = Intent(this, ImageAndAudioMixerActivity::class.java)
            attachIncomingSound(intent)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        tabText.setOnClickListener {
            val intent = Intent(this, TextPostActivity::class.java)
            attachIncomingSound(intent)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    override fun onResume() {
        super.onResume()
        // After Reshoot / Image / Text return — keep Camera or Ads tab selected
        updateTabUI(if (isAdsMode) 5 else 0)
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // TODO("Not yet implemented")
    }

    private fun selectCameraTab() {
        updateTabUI(0)
    }

    private fun newCameraFragment(isAds: Boolean = false): CameraFragmentNew {
        val fragment = CameraFragmentNew()
        val args = intent.extras?.let { Bundle(it) } ?: Bundle()
        args.putBoolean("is_ads_mode", isAds)
        fragment.arguments = args
        return fragment
    }

    private fun attachIncomingSound(target: Intent) {
        intent.getBundleExtra(Constants.TAG_SOUND_DATA)?.let {
            target.putExtra(Constants.TAG_SOUND_DATA, it)
        }
        intent.getStringExtra(Constants.TAG_SELECT_HASH_TAG)?.let {
            target.putExtra(Constants.TAG_SELECT_HASH_TAG, it)
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameContainer, fragment)
            .commit()
    }

    private fun updateTabUI(selected: Int) {
        val unselectedColor = Color.parseColor("#94A3B8")
        tabCamera.setTextColor(if (selected == 0) Color.WHITE else unselectedColor)
        tabImage.setTextColor(if (selected == 3) Color.WHITE else unselectedColor)
        tabText.setTextColor(if (selected == 4) Color.WHITE else unselectedColor)
        tabAds.setTextColor(if (selected == 5) Color.WHITE else unselectedColor)
        imgCamera.visibility = if (selected == 0) View.VISIBLE else View.INVISIBLE
        imgImage.visibility = if (selected == 3) View.VISIBLE else View.INVISIBLE
        imgText.visibility = if (selected == 4) View.VISIBLE else View.INVISIBLE
        imgAds.visibility = if (selected == 5) View.VISIBLE else View.INVISIBLE
    }
}
