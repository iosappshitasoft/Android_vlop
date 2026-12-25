package com.app.alhawanajd.search

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.app.alhawanajd.BaseFragmentActivity
import com.app.alhawanajd.MultipleVideoActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.app.helper.NetworkReceiver
import com.app.model.GetSet
import com.app.model.SearchPlacesRes
import com.app.model.SpecificPlaceDataRes
import com.app.utils.Constants
import com.app.utils.api.ApiClient
import com.app.utils.api.ApiInterface
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Place detail from Search → Places.
 * Loads videos via activities/specificplacedata.
 * Video tap → MultipleVideo (getallvideos).
 */
class PlaceDetailActivity : BaseFragmentActivity() {

    companion object {
        const val EXTRA_PLACE_NAME = "extra_place_name"
        const val EXTRA_PLACE_LOCATION = "extra_place_location"
        const val EXTRA_PLACE_POST_COUNT = "extra_place_post_count"
        const val EXTRA_PLACE_LAT = "extra_place_lat"
        const val EXTRA_PLACE_LNG = "extra_place_lng"

        private const val PAGE_LIMIT = 10
    }

    private lateinit var recycler: RecyclerView
    private lateinit var txtPostCount: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var ivPlaceIcon: ImageView
    private lateinit var adapter: PlaceVideoAdapter

    private var placeName: String = "Place"
    private var placeLocation: String = ""
    private var lat: Double = PlaceMapActivity.DEFAULT_LAT
    private var lng: Double = PlaceMapActivity.DEFAULT_LNG

    private val videos = ArrayList<SearchPlacesRes.PlaceVideo>()
    private var offset = 0
    private var isLoading = false
    private var hasMore = true

    private val placePhotoExecutor = Executors.newSingleThreadExecutor()
    private val placePhotoHttp = OkHttpClient()
    private var placePhotoLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_place_detail)

        val root = findViewById<View>(android.R.id.content)
        val rtl = LocaleManager.isRtlLanguage(this)
        root.layoutDirection =
            if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR

        placeName = intent.getStringExtra(EXTRA_PLACE_NAME).orEmpty().ifEmpty { "Place" }
        placeLocation = intent.getStringExtra(EXTRA_PLACE_LOCATION).orEmpty()
        val postCount = intent.getStringExtra(EXTRA_PLACE_POST_COUNT).orEmpty().ifEmpty { "0" }
        lat = intent.getDoubleExtra(EXTRA_PLACE_LAT, PlaceMapActivity.DEFAULT_LAT)
        lng = intent.getDoubleExtra(EXTRA_PLACE_LNG, PlaceMapActivity.DEFAULT_LNG)

        // start+mirror in Arabic (same as SearchActivity) — not Locale.getDefault() isRTL()
        findViewById<ImageView>(R.id.btnBack).apply {
            scaleX = if (rtl) -1f else 1f
            setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
        findViewById<TextView>(R.id.txtToolbarTitle).text = placeName
        findViewById<TextView>(R.id.txtPlaceName).text = placeName
        findViewById<TextView>(R.id.txtPlaceLocation).apply {
            if (placeLocation.isBlank() || placeLocation == placeName) {
                visibility = View.GONE
            } else {
                visibility = View.VISIBLE
                text = placeLocation
            }
        }
        txtPostCount = findViewById(R.id.txtPostCount)
        txtPostCount.text = getString(R.string.music_posts_count, postCount)
        progressBar = findViewById(R.id.progressBar)
        ivPlaceIcon = findViewById(R.id.ivPlaceIcon)
        loadPlacePhotoIcon(placeName, lat, lng)

        findViewById<ImageView>(R.id.btnMap).setOnClickListener {
            val mapIntent = Intent(this, PlaceMapActivity::class.java).apply {
                putExtra(PlaceMapActivity.EXTRA_PLACE_NAME, placeName)
                putExtra(PlaceMapActivity.EXTRA_PLACE_LOCATION, placeLocation.ifEmpty { placeName })
                putExtra(PlaceMapActivity.EXTRA_PLACE_LAT, lat)
                putExtra(PlaceMapActivity.EXTRA_PLACE_LNG, lng)
            }
            startActivity(mapIntent)
        }

        recycler = findViewById(R.id.recyclerVideos)
        val glm = GridLayoutManager(this, 3)
        recycler.layoutManager = glm
        adapter = PlaceVideoAdapter(videos) { item, position ->
            openPlaceMultipleVideo(item, position)
        }
        recycler.adapter = adapter
        recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || isLoading || !hasMore) return
                val last = glm.findLastVisibleItemPosition()
                if (last >= adapter.itemCount - 3) {
                    loadPlaceVideos(false)
                }
            }
        })

        loadPlaceVideos(true)
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    private fun openPlaceMultipleVideo(item: SearchPlacesRes.PlaceVideo, position: Int) {
        val intent = Intent(this, MultipleVideoActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            // Places-only MultVideo: getallvideos type=places + places=<name>
            putExtra(Constants.TAG_TYPE, Constants.TAG_PLACES)
            putExtra(Constants.TAG_PLACES, placeName)
            putExtra(Constants.TAG_VIDEO_ID, item.videoId)
            putExtra(Constants.TAG_VIDEO_THUMBANIL, item.streamThumbnail)
            putExtra(Constants.TAG_POSITION, position + 1)
        }
        startActivity(intent)
    }

    /** Google Places photo for place icon — loader inside ImageView (no ic_location). */
    private fun loadPlacePhotoIcon(name: String, placeLat: Double, placeLng: Double) {
        if (!::ivPlaceIcon.isInitialized) return
        showPlaceIconLoader(ivPlaceIcon)
        if (name.isBlank() || (placeLat == 0.0 && placeLng == 0.0)) return

        placePhotoExecutor.execute {
            val photoUrl = fetchPlacePhotoUrl(name, placeLat, placeLng)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (photoUrl.isNullOrBlank()) {
                    ivPlaceIcon.setImageDrawable(null)
                    return@runOnUiThread
                }
                placePhotoLoaded = true
                val progress = createPlaceIconLoader(ivPlaceIcon)
                ivPlaceIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(ivPlaceIcon)
                    .load(photoUrl)
                    .centerCrop()
                    .placeholder(progress)
                    .into(ivPlaceIcon)
            }
        }
    }

    private fun showPlaceIconLoader(imageView: ImageView) {
        val progress = createPlaceIconLoader(imageView)
        imageView.scaleType = ImageView.ScaleType.CENTER
        imageView.setImageDrawable(progress)
    }

    private fun createPlaceIconLoader(imageView: ImageView): CircularProgressDrawable {
        return CircularProgressDrawable(imageView.context).apply {
            strokeWidth = 3.5f
            centerRadius = 14f
            setColorSchemeColors(ContextCompat.getColor(imageView.context, R.color.colorPrimary))
            start()
        }
    }

    private fun fetchPlacePhotoUrl(name: String, placeLat: Double, placeLng: Double): String? {
        return try {
            val url = "https://maps.googleapis.com/maps/api/place/textsearch/json" +
                "?query=" + URLEncoder.encode(name, "UTF-8") +
                "&location=$placeLat,$placeLng" +
                "&radius=5000" +
                "&key=" + Constants.GOOGLE_MAPS_API_KEY
            val request = Request.Builder().url(url).get().build()
            placePhotoHttp.newCall(request).execute().use { response ->
                val json = response.body?.string() ?: return null
                val root = JSONObject(json)
                if (root.optString("status") != "OK") return null
                val first = root.optJSONArray("results")?.optJSONObject(0) ?: return null
                val ref = first.optJSONArray("photos")
                    ?.optJSONObject(0)
                    ?.optString("photo_reference")
                if (ref.isNullOrBlank()) return null
                "https://maps.googleapis.com/maps/api/place/photo" +
                    "?maxwidth=400" +
                    "&photo_reference=" + URLEncoder.encode(ref, "UTF-8") +
                    "&key=" + Constants.GOOGLE_MAPS_API_KEY
            }
        } catch (_: Exception) {
            null
        }
    }

    override fun onDestroy() {
        placePhotoExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun loadPlaceVideos(refresh: Boolean) {
        if (isLoading) return
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show()
            return
        }
        if (refresh) {
            offset = 0
            hasMore = true
        }
        if (!hasMore) return

        isLoading = true
        if (refresh || videos.isEmpty()) {
            showProgress(true)
        }

        val api = ApiClient.getClient().create(ApiInterface::class.java)
        val body = HashMap<String, Any>()
        body[Constants.TAG_PLACES] = placeName
        body[Constants.TAG_USER_ID] = GetSet.getUserId() ?: ""
        body[Constants.TAG_LIMIT] = PAGE_LIMIT
        body[Constants.TAG_OFFSET] = offset

        api.getSpecificPlaceData(body).enqueue(object : Callback<SpecificPlaceDataRes> {
            override fun onResponse(
                call: Call<SpecificPlaceDataRes>,
                response: Response<SpecificPlaceDataRes>
            ) {
                isLoading = false
                showProgress(false)
                val bodyRes = response.body()
                if (!response.isSuccessful
                    || bodyRes == null
                    || !Constants.TAG_TRUE.equals(bodyRes.status, ignoreCase = true)
                ) {
                    if (refresh && videos.isEmpty()) {
                        Toast.makeText(
                            this@PlaceDetailActivity,
                            R.string.something_went_wrong,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return
                }

                val placeItem = bodyRes.result?.firstOrNull()
                val list = parsePlaceVideos(placeItem)
                if (refresh) {
                    videos.clear()
                }
                videos.addAll(list)
                adapter.notifyDataSetChanged()

                val count = placeItem?.videoCount
                if (!count.isNullOrBlank()) {
                    txtPostCount.text = getString(R.string.music_posts_count, count)
                } else if (refresh) {
                    txtPostCount.text =
                        getString(R.string.music_posts_count, videos.size.toString())
                }

                val first = videos.firstOrNull()
                if (first != null) {
                    if (first.lat != 0.0) lat = first.lat
                    if (first.lng != 0.0) lng = first.lng
                    if (!placePhotoLoaded) {
                        loadPlacePhotoIcon(placeName, lat, lng)
                    }
                }

                hasMore = list.size >= PAGE_LIMIT
                if (hasMore) {
                    offset += PAGE_LIMIT
                }
            }

            override fun onFailure(call: Call<SpecificPlaceDataRes>, t: Throwable) {
                isLoading = false
                showProgress(false)
                Toast.makeText(
                    this@PlaceDetailActivity,
                    R.string.something_went_wrong,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun parsePlaceVideos(
        placeItem: SpecificPlaceDataRes.PlaceItem?
    ): List<SearchPlacesRes.PlaceVideo> {
        val arr = placeItem?.videos ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SearchPlacesRes.PlaceVideo>>() {}.type
            Gson().fromJson(arr, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private class PlaceVideoAdapter(
        private val items: List<SearchPlacesRes.PlaceVideo>,
        private val onClick: (SearchPlacesRes.PlaceVideo, Int) -> Unit
    ) : RecyclerView.Adapter<PlaceVideoAdapter.VH>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_place_detail_video, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            Glide.with(holder.ivThumb)
                .load(item.streamThumbnail)
                .centerCrop()
                .placeholder(R.drawable.novideo_placeholder)
                .error(R.drawable.novideo_placeholder)
                .into(holder.ivThumb)
            holder.txtViewCount.text = formatViewCount(item.viewers)
            holder.itemView.setOnClickListener { onClick(item, position) }
        }

        override fun getItemCount(): Int = items.size

        private fun formatViewCount(viewers: Int): String {
            if (viewers >= 1_000_000) {
                return String.format(Locale.US, "%.1fM", viewers / 1_000_000f)
            }
            if (viewers >= 1_000) {
                return String.format(Locale.US, "%.1fK", viewers / 1_000f)
                    .replace(".0K", "K")
            }
            return viewers.toString()
        }

        class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val ivThumb: ImageView = itemView.findViewById(R.id.ivThumb)
            val txtViewCount: TextView = itemView.findViewById(R.id.txtViewCount)
        }
    }
}
