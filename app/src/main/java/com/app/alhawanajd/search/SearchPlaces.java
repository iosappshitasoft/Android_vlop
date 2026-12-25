package com.app.alhawanajd.search;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.CircularProgressDrawable;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.alhawanajd.App;
import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.R;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.model.GetSet;
import com.app.model.SearchPlacesRes;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.bumptech.glide.Glide;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

/**
 * Search → Places tab. Same activities/search flow as other search fragments (type=places).
 */
public class SearchPlaces extends Fragment implements Observer {

    private static final String TAG = SearchPlaces.class.getSimpleName();

    private Context mContext;
    private ApiInterface apiInterface;
    private RecyclerView recyclerView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private SwipeRefreshLayout mSwipeRefreshLayout;
    private PlacesAdapter adapter;

    private final ArrayList<SearchPlacesRes.Result> placesList = new ArrayList<>();
    private int limit = 30;
    private int offset = 0;
    private boolean isLoading;
    private boolean isScroll;
    private int lastVisibleItem;
    private int totalItemCount;
    private int visibleThreshold = 1;

    /** placeName|lat|lng → Google Places photo URL (or "" if none). */
    private final Map<String, String> placePhotoCache = new ConcurrentHashMap<>();
    private final ExecutorService placePhotoExecutor = Executors.newFixedThreadPool(2);
    private final OkHttpClient placePhotoHttp = new OkHttpClient();

    public SearchPlaces() {
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_places, container, false);
        initView(view);
        return view;
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        mSwipeRefreshLayout.setColorSchemeColors(
                ContextCompat.getColor(requireActivity(), R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        recyclerView.setLayoutManager(
                new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false));
        adapter = new PlacesAdapter(placesList);
        recyclerView.setAdapter(adapter);

        mSwipeRefreshLayout.setOnRefreshListener(() -> swipeRefresh(true));
        setScrollMethod();

        placesList.clear();
        isLoading = true;
        swipeRefresh(true);
    }

    private void setScrollMethod() {
        final LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (lm == null) return;
                totalItemCount = lm.getItemCount();
                lastVisibleItem = lm.findLastVisibleItemPosition();
                if (dy >= 0
                        && !mSwipeRefreshLayout.isRefreshing()
                        && !isLoading
                        && totalItemCount <= (lastVisibleItem + visibleThreshold)) {
                    placesList.add(null);
                    adapter.notifyItemInserted(placesList.size() - 1);
                    offset++;
                    isScroll = true;
                    getPlaces();
                    isLoading = true;
                }
            }
        });
    }

    @Override
    public void update(Observable observable, Object o) {
        placesList.clear();
        swipeRefresh(true);
    }

    @Override
    public void onDestroy() {
        placePhotoExecutor.shutdownNow();
        super.onDestroy();
    }

    private void swipeRefresh(boolean refresh) {
        mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            offset = 0;
            totalItemCount = 0;
            lastVisibleItem = 0;
            isScroll = false;
            getPlaces();
        }
    }

    private void getPlaces() {
        if (!NetworkReceiver.isConnected()) {
            swipeRefresh(false);
            recyclerView.setVisibility(View.GONE);
            nullLay.setVisibility(View.VISIBLE);
            if (nullImage != null) nullImage.setVisibility(View.GONE);
            if (nullText != null) {
                nullText.setText(getResources().getText(R.string.no_internet_connection));
            }
            return;
        }

        String query = SearchActivity.searchQuery != null ? SearchActivity.searchQuery : "";
        HashMap<String, String> map = new HashMap<>();
        map.put(Constants.TAG_OFFSET, String.valueOf(offset * limit));
        map.put(Constants.TAG_USER_ID, GetSet.getUserId() != null ? GetSet.getUserId() : "");
        map.put(Constants.TAG_LIMIT, String.valueOf(limit));
        map.put("query", query);
        map.put(Constants.TAG_TEXT, query);
        map.put(Constants.TAG_TYPE, Constants.TAG_SEARCH_PLACES);
        map.put(Constants.TAG_TOKEN, GetSet.getAuthToken() != null ? GetSet.getAuthToken() : "");
        map.put("search_key", query);
        map.put(Constants.TAG_LANGUAGE_CODE, LocaleManager.isRTL() ? "ar" : "en");
        Timber.tag(TAG).d("getPlaces params: %s", App.getGsonPrettyInstance().toJson(map));

        if (offset > 0) {
            enableSwipeRefresh(false);
        }

        apiInterface.getSearchPlaces(map).enqueue(new Callback<SearchPlacesRes>() {
            @Override
            public void onResponse(@NotNull Call<SearchPlacesRes> call,
                                   @NotNull Response<SearchPlacesRes> response) {
                swipeRefresh(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (offset == 0) {
                        placesList.clear();
                        adapter.notifyDataSetChanged();
                    }
                    if (Constants.TAG_TRUE.equalsIgnoreCase(response.body().getStatus())) {
                        if (isScroll) {
                            removeLoadMore();
                        }
                        List<SearchPlacesRes.Result> resultList = response.body().getResult();
                        if (resultList != null && !resultList.isEmpty()) {
                            placesList.addAll(resultList);
                            recyclerView.setVisibility(View.VISIBLE);
                            isLoading = false;
                            adapter.notifyDataSetChanged();
                        } else {
                            isLoading = true;
                        }
                    } else {
                        if (isScroll) {
                            removeLoadMore();
                        }
                        isLoading = true;
                    }
                } else {
                    isLoading = true;
                    if (isScroll) {
                        removeLoadMore();
                    }
                }
                enableSwipeRefresh(true);
                setNullLay();
            }

            @Override
            public void onFailure(@NotNull Call<SearchPlacesRes> call, @NotNull Throwable t) {
                Timber.tag(TAG).e(t, "getPlaces failed");
                enableSwipeRefresh(true);
                swipeRefresh(false);
                if (offset != 0) offset--;
                removeLoadMore();
                call.cancel();
                setNullLay();
            }
        });
    }

    private void enableSwipeRefresh(boolean enable) {
        mSwipeRefreshLayout.setEnabled(enable);
    }

    private void setNullLay() {
        if (placesList.isEmpty()) {
            if (nullImage != null) {
                nullImage.setImageDrawable(
                        ContextCompat.getDrawable(mContext, R.drawable.ic_location));
            }
            if (nullText != null) {
                nullText.setText(mContext.getString(R.string.no_places));
            }
            nullLay.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            nullLay.setVisibility(View.GONE);
        }
    }

    private void removeLoadMore() {
        if (!placesList.isEmpty() && placesList.get(placesList.size() - 1) == null) {
            placesList.remove(placesList.size() - 1);
            adapter.notifyItemRemoved(placesList.size());
        }
        isScroll = false;
    }

    /**
     * Real Google Places photo for the location (not Static Map).
     * Resolve photo_reference via Text Search using place name + lat/lng.
     * Shows a loader inside ivPlaceIcon while fetching (no ic_location).
     */
    private void loadPlacePhotoIcon(ImageView imageView, String placeName, double lat, double lng) {
        if (imageView == null) return;
        showPlaceIconLoader(imageView);
        if (TextUtils.isEmpty(placeName) || (lat == 0.0 && lng == 0.0)) return;

        final String cacheKey = placeName + "|" + lat + "|" + lng;
        imageView.setTag(R.id.ivPlaceIcon, cacheKey);

        String cached = placePhotoCache.get(cacheKey);
        if (cached != null) {
            if (!TextUtils.isEmpty(cached)) {
                bindPlacePhoto(imageView, cacheKey, cached);
            } else {
                imageView.setImageDrawable(null);
            }
            return;
        }

        placePhotoExecutor.execute(() -> {
            String photoUrl = fetchPlacePhotoUrl(placeName, lat, lng);
            placePhotoCache.put(cacheKey, photoUrl != null ? photoUrl : "");
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (TextUtils.isEmpty(photoUrl)) {
                    Object tag = imageView.getTag(R.id.ivPlaceIcon);
                    if (tag != null && cacheKey.equals(String.valueOf(tag))) {
                        imageView.setImageDrawable(null);
                    }
                    return;
                }
                bindPlacePhoto(imageView, cacheKey, photoUrl);
            });
        });
    }

    private void showPlaceIconLoader(ImageView imageView) {
        CircularProgressDrawable progress = new CircularProgressDrawable(imageView.getContext());
        progress.setStrokeWidth(3.5f);
        progress.setCenterRadius(12f);
        progress.setColorSchemeColors(
                ContextCompat.getColor(imageView.getContext(), R.color.colorPrimary));
        progress.start();
        imageView.setScaleType(ImageView.ScaleType.CENTER);
        imageView.setImageDrawable(progress);
    }

    private void bindPlacePhoto(ImageView imageView, String cacheKey, String photoUrl) {
        if (imageView == null || TextUtils.isEmpty(photoUrl)) return;
        Object tag = imageView.getTag(R.id.ivPlaceIcon);
        if (tag == null || !cacheKey.equals(String.valueOf(tag))) return;
        if (!isAdded()) return;
        CircularProgressDrawable progress = new CircularProgressDrawable(imageView.getContext());
        progress.setStrokeWidth(3.5f);
        progress.setCenterRadius(12f);
        progress.setColorSchemeColors(
                ContextCompat.getColor(imageView.getContext(), R.color.colorPrimary));
        progress.start();
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Glide.with(imageView)
                .load(photoUrl)
                .centerCrop()
                .placeholder(progress)
                .into(imageView);
    }

    /** Places Text Search → first photo_reference → Photo API URL. */
    private String fetchPlacePhotoUrl(String placeName, double lat, double lng) {
        try {
            String url = "https://maps.googleapis.com/maps/api/place/textsearch/json"
                    + "?query=" + URLEncoder.encode(placeName, "UTF-8")
                    + "&location=" + lat + "," + lng
                    + "&radius=5000"
                    + "&key=" + Constants.GOOGLE_MAPS_API_KEY;
            Request request = new Request.Builder().url(url).get().build();
            try (okhttp3.Response response = placePhotoHttp.newCall(request).execute()) {
                if (response.body() == null) return null;
                String json = response.body().string();
                JSONObject root = new JSONObject(json);
                if (!"OK".equals(root.optString("status"))) return null;
                JSONArray results = root.optJSONArray("results");
                if (results == null || results.length() == 0) return null;
                JSONObject first = results.optJSONObject(0);
                if (first == null) return null;
                JSONArray photos = first.optJSONArray("photos");
                if (photos == null || photos.length() == 0) return null;
                String ref = photos.optJSONObject(0).optString("photo_reference");
                if (TextUtils.isEmpty(ref)) return null;
                return "https://maps.googleapis.com/maps/api/place/photo"
                        + "?maxwidth=200"
                        + "&photo_reference=" + URLEncoder.encode(ref, "UTF-8")
                        + "&key=" + Constants.GOOGLE_MAPS_API_KEY;
            }
        } catch (Exception e) {
            Timber.tag(TAG).w(e, "fetchPlacePhotoUrl failed for %s", placeName);
            return null;
        }
    }

    private static String formatViewCount(int viewers) {
        if (viewers >= 1_000_000) {
            return String.format(Locale.US, "%.1fM", viewers / 1_000_000f);
        }
        if (viewers >= 1_000) {
            return String.format(Locale.US, "%.1fK", viewers / 1_000f)
                    .replace(".0K", "K");
        }
        return String.valueOf(viewers);
    }

    private class PlacesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int VIEW_TYPE_ITEM = 0;
        private static final int VIEW_TYPE_FOOTER = 1;
        private final ArrayList<SearchPlacesRes.Result> items;

        PlacesAdapter(ArrayList<SearchPlacesRes.Result> items) {
            this.items = items;
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position) == null ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.livza_progress, parent, false);
                return new FooterVH(v);
            }
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_search_place, parent, false);
            return new PlaceVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            if (!(holder instanceof PlaceVH)) return;
            SearchPlacesRes.Result item = items.get(position);
            if (item == null) return;

            PlaceVH h = (PlaceVH) holder;
            String name = !TextUtils.isEmpty(item.getPlaceName()) ? item.getPlaceName() : "";
            String count = !TextUtils.isEmpty(item.getVideoCount()) ? item.getVideoCount() : "0";
            h.txtPlaceName.setText(name);
            h.txtPostCount.setText(getString(R.string.music_posts_count, count));

            SearchPlacesRes.PlaceVideo first =
                    (item.getVideos() != null && !item.getVideos().isEmpty())
                            ? item.getVideos().get(0) : null;
            String location = first != null && !TextUtils.isEmpty(first.getLocation())
                    ? first.getLocation() : "";
            if (TextUtils.equals(location, name) || TextUtils.isEmpty(location)) {
                h.txtPlaceLocation.setVisibility(View.GONE);
            } else {
                h.txtPlaceLocation.setVisibility(View.VISIBLE);
                h.txtPlaceLocation.setText(location);
            }

            if (h.previewAdapter == null) {
                h.previewAdapter = new PreviewAdapter();
                h.previewLay.setLayoutManager(
                        new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
                h.previewLay.setAdapter(h.previewAdapter);
                h.previewLay.setHasFixedSize(true);
            }
            final String placeNameFinal = name;
            double lat = first != null ? first.getLat() : PlaceMapActivity.DEFAULT_LAT;
            double lng = first != null ? first.getLng() : PlaceMapActivity.DEFAULT_LNG;
            String locForDetail = !TextUtils.isEmpty(location) ? location : name;

            View.OnClickListener openPlace = v -> {
                Intent intent = new Intent(mContext, PlaceDetailActivity.class);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_NAME, name);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_LOCATION, locForDetail);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_POST_COUNT, count);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_LAT, lat);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_LNG, lng);
                startActivity(intent);
            };
            h.previewAdapter.submit(item.getVideos(),
                    (video, index) -> openPlaceMultipleVideo(placeNameFinal, video, index),
                    openPlace);
            loadPlacePhotoIcon(h.ivPlaceIcon, name, lat, lng);
            h.headerLay.setOnClickListener(openPlace);
            h.btnNext.setOnClickListener(openPlace);
        }

        private void openPlaceMultipleVideo(String placeName,
                                            SearchPlacesRes.PlaceVideo video,
                                            int index) {
            if (video == null || TextUtils.isEmpty(video.getVideoId())) return;
            Intent intent = new Intent(mContext, MultipleVideoActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            // Places-only MultVideo: getallvideos type=places + places=<name>
            intent.putExtra(Constants.TAG_TYPE, Constants.TAG_PLACES);
            intent.putExtra(Constants.TAG_PLACES, placeName);
            intent.putExtra(Constants.TAG_VIDEO_ID, video.getVideoId());
            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, video.getStreamThumbnail());
            intent.putExtra(Constants.TAG_POSITION, index + 1);
            startActivity(intent);
        }

        @Override
        public int getItemCount() {
            return items == null ? 0 : items.size();
        }

        class PlaceVH extends RecyclerView.ViewHolder {
            final View headerLay;
            final ImageView ivPlaceIcon;
            final ImageView btnNext;
            final TextView txtPlaceName;
            final TextView txtPlaceLocation;
            final TextView txtPostCount;
            final RecyclerView previewLay;
            PreviewAdapter previewAdapter;

            PlaceVH(@NonNull View itemView) {
                super(itemView);
                headerLay = itemView.findViewById(R.id.headerLay);
                ivPlaceIcon = itemView.findViewById(R.id.ivPlaceIcon);
                btnNext = itemView.findViewById(R.id.btnNext);
                txtPlaceName = itemView.findViewById(R.id.txtPlaceName);
                txtPlaceLocation = itemView.findViewById(R.id.txtPlaceLocation);
                txtPostCount = itemView.findViewById(R.id.txtPostCount);
                previewLay = itemView.findViewById(R.id.previewLay);
                // Arabic RTL → flip chevron (same as SearchActivity back)
                btnNext.setScaleX(LocaleManager.isRTL() ? -1f : 1f);
            }
        }

        class FooterVH extends RecyclerView.ViewHolder {
            FooterVH(@NonNull View itemView) {
                super(itemView);
            }
        }
    }

    private interface OnPreviewClick {
        void onClick(SearchPlacesRes.PlaceVideo video, int index);
    }

    private static class PreviewAdapter extends RecyclerView.Adapter<PreviewAdapter.PreviewVH> {
        private static final int MAX_NORMAL = 5; // items 1–5; 6th = See more when more exist
        private static final int TYPE_VIDEO = 0;
        private static final int TYPE_SEE_MORE = 1;

        private final List<SearchPlacesRes.PlaceVideo> items = new ArrayList<>();
        private OnPreviewClick clickListener;
        private View.OnClickListener seeMoreListener;
        private boolean showSeeMore;
        private int itemWidthPx = -1;

        void submit(List<SearchPlacesRes.PlaceVideo> data,
                    OnPreviewClick listener,
                    View.OnClickListener onSeeMore) {
            items.clear();
            if (data != null) items.addAll(data);
            clickListener = listener;
            seeMoreListener = onSeeMore;
            showSeeMore = items.size() > MAX_NORMAL;
            notifyDataSetChanged();
        }

        @Override
        public int getItemViewType(int position) {
            return (showSeeMore && position == MAX_NORMAL) ? TYPE_SEE_MORE : TYPE_VIDEO;
        }

        @NonNull
        @Override
        public PreviewVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_search_place_preview, parent, false);
            if (itemWidthPx <= 0) {
                float density = parent.getResources().getDisplayMetrics().density;
                int sidePad = (int) (32 * density);
                int gap = (int) (6 * density);
                int parentW = parent.getMeasuredWidth() > 0
                        ? parent.getMeasuredWidth()
                        : parent.getResources().getDisplayMetrics().widthPixels - sidePad;
                itemWidthPx = Math.max((int) (100 * density), parentW / 3 - gap);
            }
            RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) v.getLayoutParams();
            if (lp == null) {
                lp = new RecyclerView.LayoutParams(itemWidthPx, ViewGroup.LayoutParams.MATCH_PARENT);
            } else {
                lp.width = itemWidthPx;
                lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            }
            v.setLayoutParams(lp);
            return new PreviewVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PreviewVH holder, int position) {
            if (getItemViewType(position) == TYPE_SEE_MORE) {
                // 6th slot: blurred thumb of next video + "See more"
                SearchPlacesRes.PlaceVideo blurSrc =
                        items.size() > MAX_NORMAL ? items.get(MAX_NORMAL) : items.get(items.size() - 1);
                String thumb = blurSrc != null ? blurSrc.getStreamThumbnail() : null;
                Glide.with(holder.ivThumb.getContext())
                        .load(thumb)
                        .centerCrop()
                        .transform(new jp.wasabeef.glide.transformations.BlurTransformation(25, 3))
                        .placeholder(R.drawable.novideo_placeholder)
                        .error(R.drawable.novideo_placeholder)
                        .into(holder.ivThumb);
                holder.seeMoreDim.setVisibility(View.VISIBLE);
                holder.txtSeeMore.setVisibility(View.VISIBLE);
                holder.viewCountLay.setVisibility(View.GONE);
                holder.itemView.setOnClickListener(seeMoreListener);
                return;
            }

            SearchPlacesRes.PlaceVideo item = items.get(position);
            holder.seeMoreDim.setVisibility(View.GONE);
            holder.txtSeeMore.setVisibility(View.GONE);
            holder.viewCountLay.setVisibility(View.VISIBLE);
            Glide.with(holder.ivThumb.getContext())
                    .load(item.getStreamThumbnail())
                    .centerCrop()
                    .placeholder(R.drawable.novideo_placeholder)
                    .error(R.drawable.novideo_placeholder)
                    .into(holder.ivThumb);
            holder.txtViewCount.setText(formatViewCount(item.getViewers()));
            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onClick(item, holder.getBindingAdapterPosition());
                }
            });
        }

        @Override
        public int getItemCount() {
            if (items.isEmpty()) return 0;
            if (showSeeMore) return MAX_NORMAL + 1; // 5 videos + See more
            return items.size();
        }

        static class PreviewVH extends RecyclerView.ViewHolder {
            final ImageView ivThumb;
            final TextView txtViewCount;
            final View seeMoreDim;
            final TextView txtSeeMore;
            final View viewCountLay;

            PreviewVH(@NonNull View itemView) {
                super(itemView);
                ivThumb = itemView.findViewById(R.id.ivThumb);
                txtViewCount = itemView.findViewById(R.id.txtViewCount);
                seeMoreDim = itemView.findViewById(R.id.seeMoreDim);
                txtSeeMore = itemView.findViewById(R.id.txtSeeMore);
                viewCountLay = itemView.findViewById(R.id.viewCountLay);
            }
        }
    }
}
