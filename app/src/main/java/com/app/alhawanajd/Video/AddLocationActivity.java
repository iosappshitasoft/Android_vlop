package com.app.alhawanajd.Video;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.BaseFragmentActivity;
import com.app.alhawanajd.R;
import com.app.alhawanajd.adapter.AddLocationAdapter;
import com.app.helper.LocaleManager;
import com.app.model.LocationPlace;
import com.app.utils.Constants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TikTok-style Add location.
 * Uses Places API (New) when enabled; falls back to classic Nearby Search
 * (this project key currently blocks places.googleapis.com).
 */
public class AddLocationActivity extends BaseFragmentActivity {

    private static final int REQ_LOCATION = 4411;
    private static final long SEARCH_DEBOUNCE_MS = 350L;
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 10000;
    private static final double NEARBY_RADIUS_M = 5000.0;
    private static final int NEARBY_MAX_RESULTS = 20;
    private static final String PLACES_NEARBY_URL =
            "https://places.googleapis.com/v1/places:searchNearby";
    private static final String PLACES_FIELD_MASK =
            "places.displayName,places.formattedAddress,places.shortFormattedAddress,places.location";
    private static final String[] NEARBY_INCLUDED_TYPES = new String[]{
            "tourist_attraction",
            "restaurant",
            "cafe",
            "shopping_mall",
            "park",
            "museum",
            "lodging",
            "store"
    };

    private EditText edtSearch;
    private TextView txtSection, txtEmpty;
    private ProgressBar progress;
    private AddLocationAdapter adapter;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private Runnable pendingSearch;
    private LocationListener locationListener;
    private LocationManager locationManager;

    private double userLat = 0;
    private double userLng = 0;
    private boolean hasLocation = false;
    private final AtomicInteger requestSeq = new AtomicInteger(0);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_location);

        ImageView btnClose = findViewById(R.id.btnCloseLocation);
        edtSearch = findViewById(R.id.edtSearchLocation);
        txtSection = findViewById(R.id.txtLocationSection);
        txtEmpty = findViewById(R.id.txtLocationEmpty);
        progress = findViewById(R.id.locationProgress);
        RecyclerView rv = findViewById(R.id.locationListRv);

        if (LocaleManager.isRTL() && btnClose != null) {
            btnClose.setRotation(0);
        }
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        adapter = new AddLocationAdapter(place -> {
            Intent data = new Intent();
            data.putExtra(Constants.TAG_LOCATION_NAME, place.getName());
            data.putExtra(Constants.TAG_LOCATION_ADDRESS, place.getAddress());
            data.putExtra(Constants.TAG_LOCATION_LAT, place.getLat());
            data.putExtra(Constants.TAG_LOCATION_LNG, place.getLng());
            setResult(RESULT_OK, data);
            finish();
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (pendingSearch != null) uiHandler.removeCallbacks(pendingSearch);
                final String q = s != null ? s.toString().trim() : "";
                pendingSearch = () -> {
                    if (TextUtils.isEmpty(q)) {
                        txtSection.setText(R.string.nearby_places);
                        loadNearbyPlaces();
                    } else {
                        txtSection.setText(R.string.search_results);
                        searchPlaces(q);
                    }
                };
                uiHandler.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ensureLocationAndLoad();
    }

    private void ensureLocationAndLoad() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    REQ_LOCATION);
            return;
        }
        fetchCurrentLocationThenNearby();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            boolean granted = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                fetchCurrentLocationThenNearby();
            } else {
                Toast.makeText(this, R.string.location_permission_needed, Toast.LENGTH_SHORT).show();
                setLoading(false);
                showEmpty(true);
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchCurrentLocationThenNearby() {
        setLoading(true);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            setLoading(false);
            showEmpty(true);
            return;
        }
        try {
            Location best = null;
            for (String provider : locationManager.getProviders(true)) {
                Location loc = locationManager.getLastKnownLocation(provider);
                if (loc == null) continue;
                if (best == null
                        || loc.getAccuracy() < best.getAccuracy()
                        || (best.getAccuracy() == 0 && loc.getTime() > best.getTime())) {
                    best = loc;
                }
            }
            if (best != null) {
                userLat = best.getLatitude();
                userLng = best.getLongitude();
                hasLocation = true;
                loadNearbyPlaces();
            }

            final boolean alreadyLoadingNearby = hasLocation;
            locationListener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    userLat = location.getLatitude();
                    userLng = location.getLongitude();
                    hasLocation = true;
                    stopLocationUpdates();
                    if (!alreadyLoadingNearby && isSearchEmpty()) {
                        loadNearbyPlaces();
                    }
                }

                @Override
                public void onProviderEnabled(@NonNull String provider) {
                }

                @Override
                public void onProviderDisabled(@NonNull String provider) {
                }

                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {
                }
            };
            boolean requested = false;
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER, 0, 0, locationListener, Looper.getMainLooper());
                requested = true;
            }
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER, 0, 0, locationListener, Looper.getMainLooper());
                requested = true;
            }
            if (!hasLocation && !requested) {
                setLoading(false);
                Toast.makeText(this, R.string.location_permission_needed, Toast.LENGTH_SHORT).show();
                showEmpty(true);
                return;
            }
            uiHandler.postDelayed(() -> {
                stopLocationUpdates();
                if (!hasLocation && isSearchEmpty()) {
                    setLoading(false);
                    showEmpty(true);
                }
            }, 8000);
        } catch (SecurityException se) {
            setLoading(false);
            showEmpty(true);
        }
    }

    private boolean isSearchEmpty() {
        return edtSearch == null || TextUtils.isEmpty(edtSearch.getText().toString().trim());
    }

    @SuppressLint("MissingPermission")
    private void stopLocationUpdates() {
        if (locationManager != null && locationListener != null) {
            try {
                locationManager.removeUpdates(locationListener);
            } catch (Exception ignored) {
            }
            locationListener = null;
        }
    }

    private void loadNearbyPlaces() {
        if (!hasLocation) {
            setLoading(false);
            showEmpty(true);
            return;
        }
        final int seq = requestSeq.incrementAndGet();
        setLoading(true);
        showEmpty(false);
        final double lat = userLat;
        final double lng = userLng;
        executor.execute(() -> {
            List<LocationPlace> places = fetchGoogleNearby(lat, lng);
            uiHandler.post(() -> {
                if (seq != requestSeq.get()) return;
                setLoading(false);
                adapter.setItems(places);
                showEmpty(places == null || places.isEmpty());
            });
        });
    }

    private void searchPlaces(String query) {
        final int seq = requestSeq.incrementAndGet();
        setLoading(true);
        showEmpty(false);
        adapter.setItems(new ArrayList<>());
        final double lat = userLat;
        final double lng = userLng;
        final boolean bias = hasLocation;
        executor.execute(() -> {
            List<LocationPlace> places = fetchGoogleTextSearch(query, bias ? lat : null, bias ? lng : null);
            final List<LocationPlace> result = places != null ? places : new ArrayList<>();
            uiHandler.post(() -> {
                if (seq != requestSeq.get()) return;
                setLoading(false);
                adapter.setItems(result);
                showEmpty(result.isEmpty());
            });
        });
    }

    /**
     * Classic Nearby Search first (current key blocks Places API New / 403).
     * New API used only if classic returns empty (e.g. after key is updated).
     */
    private List<LocationPlace> fetchGoogleNearby(double lat, double lng) {
        List<LocationPlace> fromLegacy = fetchNearbyPlacesLegacyPopular(lat, lng);
        if (fromLegacy != null && !fromLegacy.isEmpty()) {
            return fromLegacy;
        }
        return fetchNearbyPlacesNewApi(lat, lng);
    }

    private List<LocationPlace> fetchNearbyPlacesNewApi(double lat, double lng) {
        LinkedHashMap<String, LocationPlace> unique = new LinkedHashMap<>();
        try {
            JSONObject body = new JSONObject();
            body.put("maxResultCount", NEARBY_MAX_RESULTS);
            body.put("rankPreference", "POPULARITY");
            JSONArray types = new JSONArray();
            for (String type : NEARBY_INCLUDED_TYPES) {
                types.put(type);
            }
            body.put("includedTypes", types);
            JSONObject center = new JSONObject();
            center.put("latitude", lat);
            center.put("longitude", lng);
            JSONObject circle = new JSONObject();
            circle.put("center", center);
            circle.put("radius", NEARBY_RADIUS_M);
            JSONObject restriction = new JSONObject();
            restriction.put("circle", circle);
            body.put("locationRestriction", restriction);

            String json = httpPostPlaces(PLACES_NEARBY_URL, body.toString());
            parsePlacesNewResults(json, unique);
        } catch (Exception ignored) {
        }
        return new ArrayList<>(unique.values());
    }

    /**
     * Classic Places Nearby Search — one request per type (API allows a single type),
     */
    private List<LocationPlace> fetchNearbyPlacesLegacyPopular(double lat, double lng) {
        Map<String, ScoredPlace> unique = new LinkedHashMap<>();
        try {
            for (String type : NEARBY_INCLUDED_TYPES) {
                String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json"
                        + "?location=" + lat + "," + lng
                        + "&radius=" + ((int) NEARBY_RADIUS_M)
                        + "&type=" + URLEncoder.encode(type, "UTF-8")
                        + "&key=" + Constants.GOOGLE_MAPS_API_KEY;
                mergeLegacyNearby(httpGet(url), unique);
                // Enough candidates for a popularity-sorted top 20
                if (unique.size() >= NEARBY_MAX_RESULTS) break;
            }
            // Untyped prominence pass if still thin
            if (unique.size() < 8) {
                String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json"
                        + "?location=" + lat + "," + lng
                        + "&radius=" + ((int) NEARBY_RADIUS_M)
                        + "&key=" + Constants.GOOGLE_MAPS_API_KEY;
                mergeLegacyNearby(httpGet(url), unique);
            }
        } catch (Exception ignored) {
        }
        List<ScoredPlace> scored = new ArrayList<>(unique.values());
        Collections.sort(scored, new Comparator<ScoredPlace>() {
            @Override
            public int compare(ScoredPlace a, ScoredPlace b) {
                int byRatings = Integer.compare(b.userRatingsTotal, a.userRatingsTotal);
                if (byRatings != 0) return byRatings;
                return Double.compare(b.rating, a.rating);
            }
        });
        List<LocationPlace> out = new ArrayList<>();
        for (ScoredPlace sp : scored) {
            out.add(sp.place);
            if (out.size() >= NEARBY_MAX_RESULTS) break;
        }
        return out;
    }

    private List<LocationPlace> fetchGoogleTextSearch(String query, Double lat, Double lng) {
        LinkedHashMap<String, LocationPlace> unique = new LinkedHashMap<>();
        try {
            // Classic text search first — reliable with current API key
            StringBuilder url = new StringBuilder(
                    "https://maps.googleapis.com/maps/api/place/textsearch/json?query=");
            url.append(URLEncoder.encode(query, "UTF-8"));
            if (lat != null && lng != null) {
                url.append("&location=").append(lat).append(",").append(lng);
                url.append("&radius=50000");
            }
            url.append("&key=").append(Constants.GOOGLE_MAPS_API_KEY);
            parseLegacyPlacesResults(httpGet(url.toString()), unique);

            if (unique.isEmpty()) {
                JSONObject body = new JSONObject();
                body.put("textQuery", query);
                body.put("maxResultCount", NEARBY_MAX_RESULTS);
                if (lat != null && lng != null) {
                    JSONObject center = new JSONObject();
                    center.put("latitude", lat);
                    center.put("longitude", lng);
                    JSONObject circle = new JSONObject();
                    circle.put("center", center);
                    circle.put("radius", 50000.0);
                    JSONObject bias = new JSONObject();
                    bias.put("circle", circle);
                    body.put("locationBias", bias);
                }
                parsePlacesNewResults(
                        httpPostPlaces("https://places.googleapis.com/v1/places:searchText", body.toString()),
                        unique);
            }
        } catch (Exception ignored) {
        }
        return new ArrayList<>(unique.values());
    }

    /** Places API (New) response: { "places": [ { displayName, formattedAddress, location } ] } */
    private void parsePlacesNewResults(String json, LinkedHashMap<String, LocationPlace> unique)
            throws Exception {
        if (TextUtils.isEmpty(json)) return;
        JSONObject root = new JSONObject(json);
        if (root.has("error")) return;
        JSONArray places = root.optJSONArray("places");
        if (places == null) return;
        for (int i = 0; i < places.length(); i++) {
            JSONObject o = places.optJSONObject(i);
            if (o == null) continue;
            String name = "";
            JSONObject displayName = o.optJSONObject("displayName");
            if (displayName != null) {
                name = displayName.optString("text");
            }
            if (TextUtils.isEmpty(name)) continue;
            String address = firstNonEmpty(
                    o.optString("shortFormattedAddress"),
                    o.optString("formattedAddress"));
            double plat = 0, plng = 0;
            JSONObject location = o.optJSONObject("location");
            if (location != null) {
                plat = location.optDouble("latitude", 0);
                plng = location.optDouble("longitude", 0);
            }
            LocationPlace place = new LocationPlace(name, address, plat, plng);
            unique.put(keyOf(place), place);
            if (unique.size() >= 40) break;
        }
    }

    private void mergeLegacyNearby(String json, Map<String, ScoredPlace> unique) throws Exception {
        if (TextUtils.isEmpty(json)) return;
        JSONObject root = new JSONObject(json);
        String status = root.optString("status");
        if (!"OK".equals(status) && !"ZERO_RESULTS".equals(status)) {
            return;
        }
        JSONArray results = root.optJSONArray("results");
        if (results == null) return;
        for (int i = 0; i < results.length(); i++) {
            JSONObject o = results.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("name");
            if (TextUtils.isEmpty(name)) continue;
            // Skip huge area/geocode-style hits without a real place id types often
            JSONArray types = o.optJSONArray("types");
            if (types != null && types.length() == 1 && "political".equals(types.optString(0))) {
                continue;
            }
            String address = firstNonEmpty(o.optString("vicinity"), o.optString("formatted_address"));
            double plat = 0, plng = 0;
            JSONObject geometry = o.optJSONObject("geometry");
            if (geometry != null) {
                JSONObject loc = geometry.optJSONObject("location");
                if (loc != null) {
                    plat = loc.optDouble("lat", 0);
                    plng = loc.optDouble("lng", 0);
                }
            }
            LocationPlace place = new LocationPlace(name, address, plat, plng);
            String key = keyOf(place);
            int ratings = o.optInt("user_ratings_total", 0);
            double rating = o.optDouble("rating", 0);
            ScoredPlace existing = unique.get(key);
            if (existing == null || ratings > existing.userRatingsTotal) {
                unique.put(key, new ScoredPlace(place, ratings, rating));
            }
        }
    }

    private void parseLegacyPlacesResults(String json, LinkedHashMap<String, LocationPlace> unique)
            throws Exception {
        if (TextUtils.isEmpty(json)) return;
        JSONObject root = new JSONObject(json);
        String status = root.optString("status");
        if (!"OK".equals(status) && !"ZERO_RESULTS".equals(status)) {
            return;
        }
        JSONArray results = root.optJSONArray("results");
        if (results == null) return;
        for (int i = 0; i < results.length(); i++) {
            JSONObject o = results.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("name");
            if (TextUtils.isEmpty(name)) continue;
            String address = firstNonEmpty(o.optString("vicinity"), o.optString("formatted_address"));
            double plat = 0, plng = 0;
            JSONObject geometry = o.optJSONObject("geometry");
            if (geometry != null) {
                JSONObject loc = geometry.optJSONObject("location");
                if (loc != null) {
                    plat = loc.optDouble("lat", 0);
                    plng = loc.optDouble("lng", 0);
                }
            }
            LocationPlace place = new LocationPlace(name, address, plat, plng);
            unique.put(keyOf(place), place);
            if (unique.size() >= 40) break;
        }
    }

    private static final class ScoredPlace {
        final LocationPlace place;
        final int userRatingsTotal;
        final double rating;

        ScoredPlace(LocationPlace place, int userRatingsTotal, double rating) {
            this.place = place;
            this.userRatingsTotal = userRatingsTotal;
            this.rating = rating;
        }
    }

    private static String keyOf(LocationPlace p) {
        return (p.getName() + "|" + p.getAddress()).toLowerCase();
    }

    private String httpPostPlaces(String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("X-Goog-Api-Key", Constants.GOOGLE_MAPS_API_KEY);
            conn.setRequestProperty("X-Goog-FieldMask", PLACES_FIELD_MASK);
            conn.setRequestProperty("User-Agent", "AlHawaNajd-Android/1.0");
            byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(bytes.length);
            OutputStream os = conn.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
            int code = conn.getResponseCode();
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(),
                    StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            if (code < 200 || code >= 300) return null;
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private String httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "AlHawaNajd-Android/1.0");
            if (conn.getResponseCode() != 200) return null;
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (String v : values) {
            if (v != null && !v.trim().isEmpty() && !"null".equalsIgnoreCase(v)) {
                return v.trim();
            }
        }
        return "";
    }

    private void setLoading(boolean loading) {
        if (progress != null) progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showEmpty(boolean empty) {
        if (txtEmpty != null) txtEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
        if (pendingSearch != null) uiHandler.removeCallbacks(pendingSearch);
        requestSeq.incrementAndGet();
        executor.shutdownNow();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }
}
