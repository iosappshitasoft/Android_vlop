package com.app.alhawanajd.search

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.app.alhawanajd.BaseFragmentActivity
import com.app.alhawanajd.R
import com.app.helper.LocaleManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior

/**
 * Place map from PlaceDetail btnMap.
 * Directions sheet is embedded (always open) so btnBack keeps working.
 */
class PlaceMapActivity : BaseFragmentActivity(), OnMapReadyCallback {

    companion object {
        const val EXTRA_PLACE_NAME = "extra_place_name"
        const val EXTRA_PLACE_LOCATION = "extra_place_location"
        const val EXTRA_PLACE_LAT = "extra_place_lat"
        const val EXTRA_PLACE_LNG = "extra_place_lng"

        /** Default: Riyadh Season / Boulevard area (static). */
        const val DEFAULT_LAT = 24.7670
        const val DEFAULT_LNG = 46.6410
    }

    private lateinit var mapView: MapView
    private var googleMap: GoogleMap? = null
    private lateinit var sheetBehavior: BottomSheetBehavior<View>

    private var placeName: String = "Place"
    private var placeLocation: String = ""
    private var lat: Double = DEFAULT_LAT
    private var lng: Double = DEFAULT_LNG

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_place_map)

        val root = findViewById<View>(android.R.id.content)
        val rtl = LocaleManager.isRtlLanguage(this)
        root.layoutDirection =
            if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR

        placeName = intent.getStringExtra(EXTRA_PLACE_NAME).orEmpty().ifEmpty { "Place" }
        placeLocation = intent.getStringExtra(EXTRA_PLACE_LOCATION).orEmpty()
        lat = intent.getDoubleExtra(EXTRA_PLACE_LAT, DEFAULT_LAT)
        lng = intent.getDoubleExtra(EXTRA_PLACE_LNG, DEFAULT_LNG)

        findViewById<ImageView>(R.id.btnBack).apply {
            // Arabic: stay at start (end of physical left in RTL) + mirror arrow (same as Search)
            scaleX = if (rtl) -1f else 1f
            setOnClickListener { finish() }
        }

        val sheet = findViewById<View>(R.id.directionsSheet)
        sheetBehavior = BottomSheetBehavior.from(sheet).apply {
            isDraggable = false
            isHideable = false
            skipCollapsed = true
            state = BottomSheetBehavior.STATE_EXPANDED
        }

        findViewById<LinearLayout>(R.id.rowGoogleMaps).setOnClickListener {
            openInGoogleMaps()
        }
        findViewById<LinearLayout>(R.id.rowCopyAddress).setOnClickListener {
            copyAddress()
        }

        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        val target = LatLng(lat, lng)
        map.uiSettings.isMapToolbarEnabled = false
        map.uiSettings.isMyLocationButtonEnabled = false
        map.addMarker(
            MarkerOptions()
                .position(target)
                .title(placeName)
                .icon(bitmapDescriptorFromVector(R.drawable.bg_map_marker_purple))
        )
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, 14.5f))
        map.setOnMarkerClickListener {
            keepSheetOpen()
            true
        }
        map.setOnMapClickListener { keepSheetOpen() }
    }

    private fun keepSheetOpen() {
        if (::sheetBehavior.isInitialized) {
            sheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    private fun openInGoogleMaps() {
        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(placeName)})")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }
        try {
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val web = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
                )
                startActivity(web)
            }
        } catch (_: Exception) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyAddress() {
        val text = listOf(placeName, placeLocation)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifEmpty { "$lat, $lng" }
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("address", text))
        Toast.makeText(this, R.string.address_copied, Toast.LENGTH_SHORT).show()
    }

    private fun bitmapDescriptorFromVector(resId: Int): BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(this, resId)
            ?: return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_MAGENTA)
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 96
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 96
        drawable.setBounds(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawable.draw(Canvas(bitmap))
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    override fun onNetworkChanged(isConnected: Boolean) {
        // no-op
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
