package com.app.alhawanajd.search;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.R;
import com.app.alhawanajd.SpacesItemDecoration;
import com.app.alhawanajd.VideosAdapter1;
import com.app.helper.NetworkReceiver;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.GetSet;
import com.app.model.VideoListResponse;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

/**
 * Search tab for photo posts — activities/search with type=photo.
 */
public class SearchPhotos extends Fragment implements Observer, AdapterItemClickListener {

    private static final String TAG = SearchPhotos.class.getSimpleName();
    private Context mContext;
    private ApiInterface apiInterface;
    private RecyclerView recyclerView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private final ArrayList<VideoListResponse.Result> photoList = new ArrayList<>();
    private SwipeRefreshLayout mSwipeRefreshLayout;
    private VideosAdapter1 photosAdapter;
    private int limit = Constants.MAX_LIMIT;
    private int offset = 0;
    private boolean isLoading;
    private boolean isScroll = false;
    private int lastVisibleItem;
    private int totalItemCount;
    private int visibleThreshold = 1;
    private GridLayoutManager layoutManager;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    public SearchPhotos() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_videos, container, false);
        initView(view);
        return view;
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);

        nullImage.setImageResource(R.drawable.no_videos);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        recyclerView.setHasFixedSize(true);
        mSwipeRefreshLayout.setColorSchemeColors(
                ContextCompat.getColor(requireActivity(), R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        layoutManager = new GridLayoutManager(mContext, 2);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.getLayoutManager().setAutoMeasureEnabled(true);

        photosAdapter = new VideosAdapter1(getActivity(), photoList, this, "search_photo",
                R.layout.item_search_photo_grid);
        recyclerView.setAdapter(photosAdapter);

        int spacingInPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 2, mContext.getResources().getDisplayMetrics());
        recyclerView.addItemDecoration(new SpacesItemDecoration(spacingInPx));

        photosAdapter.notifyDataSetChanged();
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return photosAdapter.isFooter(position) ? layoutManager.getSpanCount() : 1;
            }
        });

        photoList.clear();

        mSwipeRefreshLayout.setOnRefreshListener(() -> {
            offset = 0;
            swipeRefresh(true);
        });

        setScrollMethod();
        swipeRefresh(true);
    }

    private void setScrollMethod() {
        final LinearLayoutManager linearLayoutManager =
                (LinearLayoutManager) recyclerView.getLayoutManager();
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (linearLayoutManager == null) return;
                totalItemCount = linearLayoutManager.getItemCount();
                lastVisibleItem = linearLayoutManager.findLastVisibleItemPosition();
                if (dy >= 0 && !isLoading && totalItemCount <= (lastVisibleItem + visibleThreshold)) {
                    photoList.add(null);
                    photosAdapter.notifyItemInserted(photoList.size() - 1);
                    offset++;
                    isScroll = true;
                    getSearchPhotos();
                    isLoading = true;
                }
            }
        });
    }

    private void getSearchPhotos() {
        if (!NetworkReceiver.isConnected()) {
            swipeRefresh(false);
            nullImage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
            nullLay.setVisibility(View.VISIBLE);
            nullText.setText(getResources().getText(R.string.no_internet_connection));
            return;
        }

        HashMap<String, String> map = new HashMap<>();
        map.put(Constants.TAG_USER_ID, GetSet.getUserId() == null ? "" : GetSet.getUserId());
        map.put(Constants.TAG_TOKEN, GetSet.getAuthToken() == null ? "" : GetSet.getAuthToken());
        map.put(Constants.TAG_LIMIT, "" + limit);
        map.put(Constants.TAG_OFFSET, "" + (offset * limit));
        map.put(Constants.TAG_TYPE, Constants.TAG_SEARCH_PHOTO);

        if (!TextUtils.isEmpty(SearchActivity.searchQuery)) {
            map.put(Constants.TAG_TEXT, SearchActivity.searchQuery);
        }

        if (offset > 0) {
            enableSwipeRefresh(false);
        }

        Call<VideoListResponse> call = apiInterface.getSearchVideo(map);
        call.enqueue(new Callback<VideoListResponse>() {
            @Override
            public void onResponse(@NotNull Call<VideoListResponse> call,
                                   @NotNull Response<VideoListResponse> response) {
                swipeRefresh(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (offset == 0) {
                        photoList.clear();
                        photosAdapter.notifyDataSetChanged();
                    }
                    if ("true".equals(response.body().getStatus())) {
                        if (isScroll) {
                            removeLoadMore();
                        }
                        List<VideoListResponse.Result> resultList = response.body().getResult();
                        if (resultList != null) {
                            photoList.addAll(resultList);
                            isLoading = resultList.isEmpty();
                            photosAdapter.notifyDataSetChanged();
                        } else {
                            isLoading = true;
                        }
                    } else {
                        if (isScroll) {
                            removeLoadMore();
                        }
                        isLoading = true;
                    }
                    Timber.d("%s totalItems: %d", TAG, photoList.size());
                } else {
                    isLoading = true;
                }
                enableSwipeRefresh(true);
                setNullLay();
            }

            @Override
            public void onFailure(@NotNull Call<VideoListResponse> call, @NotNull Throwable t) {
                call.cancel();
                Timber.e(t);
                enableSwipeRefresh(true);
                swipeRefresh(false);
                if (offset != 0) offset--;
                removeLoadMore();
            }
        });
    }

    private void enableSwipeRefresh(boolean enable) {
        if (mSwipeRefreshLayout != null) mSwipeRefreshLayout.setEnabled(enable);
    }

    private void swipeRefresh(final boolean refresh) {
        if (mSwipeRefreshLayout != null) mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            offset = 0;
            totalItemCount = 0;
            lastVisibleItem = 0;
            getSearchPhotos();
        }
    }

    private void removeLoadMore() {
        if (!photoList.isEmpty() && photoList.get(photoList.size() - 1) == null) {
            photoList.remove(photoList.size() - 1);
            photosAdapter.notifyItemRemoved(photoList.size());
        }
    }

    private void setNullLay() {
        if (photoList.isEmpty()) {
            nullImage.setImageResource(R.drawable.no_videos);
            nullText.setText(getString(R.string.no_photos_found));
            nullLay.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            nullLay.setVisibility(View.GONE);
        }
    }

    @Override
    public void update(Observable observable, Object o) {
        swipeRefresh(true);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000) {
            swipeRefresh(true);
        }
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {
        if (!(o instanceof VideoListResponse.Result)) return;
        VideoListResponse.Result item = (VideoListResponse.Result) o;
        Intent intent = new Intent(getContext(), MultipleVideoActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        // getallvideos type=photo, offset=1 (match iOS)
        intent.putExtra(Constants.TAG_TYPE, Constants.TAG_PHOTO);
        intent.putExtra(Constants.TAG_TAGID, SearchActivity.searchQuery);
        intent.putExtra(Constants.TAG_VIDEO_ID, item.getVideoId());
        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getStreamThumbnail());
        int openPosition = item.getPosition() > 0 ? item.getPosition() : (position + 1);
        intent.putExtra(Constants.TAG_POSITION, openPosition);
        startActivity(intent);
    }
}
