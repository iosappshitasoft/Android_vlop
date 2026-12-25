package com.app.alhawanajd;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.alhawanajd.profile.MyProfileActivity;
import com.app.alhawanajd.profile.OthersProfileActivity;
import com.app.helper.NetworkReceiver;
import com.app.model.FollowRequest;
import com.app.model.FollowersResponse;
import com.app.model.GetSet;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FollowersFragment extends Fragment {

    private static final String TAG = FollowersFragment.class.getSimpleName();
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView txtError;
    private EditText edtSearchFollowers;

    private Context context;
    private ApiInterface apiInterface;
    int currentPage = 0, limit = 20;
    private final List<FollowersResponse.FollowersList> followersList = new ArrayList<>();
    private FollowersListAdapter adapter;
    private final int visibleThreshold = 10;
    private int visibleItemCount;
    private int totalItemCount;
    private int firstVisibleItem;
    private int previousTotal;
    private LinearLayoutManager mLayoutManager;
    String partnerId;
    private boolean isLoading = true;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_followers, container, false);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        partnerId = getArguments().getString(Constants.TAG_PARTNER_ID);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findViews(view);
        initView();
    }

    private void findViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        txtError = view.findViewById(R.id.txtError);
        edtSearchFollowers = view.findViewById(R.id.edtSearchFollowers);
    }

    private void initView() {
        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.colorBlack));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);

        adapter = new FollowersListAdapter(getActivity(), followersList, false, new FollowersListAdapter.Listener() {
            @Override
            public void onUserClicked(FollowersResponse.FollowersList item) {
                openProfile(item);
            }

            @Override
            public void onFollowClicked(FollowersResponse.FollowersList item) {
                toggleFollow(item);
            }
        });
        mLayoutManager = new LinearLayoutManager(getActivity());
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setAdapter(adapter);

        if (edtSearchFollowers != null) {
            edtSearchFollowers.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    adapter.setQuery(s != null ? s.toString() : "");
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        swipeRefreshLayout.setOnRefreshListener(() -> {
            currentPage = 0;
            getFollowersList(currentPage);
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                visibleItemCount = recyclerView.getChildCount();
                totalItemCount = mLayoutManager.getItemCount();
                firstVisibleItem = mLayoutManager.findFirstVisibleItemPosition();
                if (dy > 0) {
                    if (isLoading) {
                        if (totalItemCount > previousTotal) {
                            isLoading = false;
                            previousTotal = totalItemCount;
                            currentPage++;
                        }
                    }
                    if (!isLoading && (totalItemCount - visibleItemCount)
                            <= (firstVisibleItem + visibleThreshold)) {
                        getFollowersList(currentPage);
                        isLoading = true;
                    }
                }
            }
        });

        swipeRefresh(true);
        getFollowersList(currentPage = 0);
    }

    private void openProfile(FollowersResponse.FollowersList item) {
        if (item == null || item.getUserId() == null) return;
        if (item.getUserId().equals(GetSet.getUserId())) {
            Intent profile = new Intent(getActivity(), MyProfileActivity.class);
            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
            startActivity(profile);
        } else {
            Intent profile = new Intent(getActivity(), OthersProfileActivity.class);
            profile.putExtra(Constants.TAG_USER_ID, item.getUserId());
            profile.putExtra(Constants.TAG_USER_IMAGE, item.getUserImage());
            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
            startActivity(profile);
        }
    }

    private void toggleFollow(FollowersResponse.FollowersList item) {
        if (item == null) return;
        boolean followNow = !item.isFollow(false);
        item.setFollow(followNow);
        adapter.refresh();
        followUnFollowUser(item.getUserId(), followNow);
    }

    private void followUnFollowUser(String otherUserId, boolean follow) {
        if (!NetworkReceiver.isConnected()) return;
        FollowRequest followRequest = new FollowRequest();
        if (otherUserId != null) followRequest.setUserId(otherUserId);
        followRequest.setFollowerId(GetSet.getUserId());
        followRequest.setType(follow ? Constants.TAG_FOLLOW_USER : Constants.TAG_UNFOLLOW_USER);
        apiInterface.followUser(followRequest).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
            }

            @Override
            public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                call.cancel();
            }
        });
    }

    private void getFollowersList(int offset) {
        if (NetworkReceiver.isConnected()) {
            txtError.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(true);
            }
            String currentUserId = GetSet.getUserId() != null ? GetSet.getUserId() : "";
            Call<FollowersResponse> call = apiInterface.getFollowers(currentUserId, partnerId, offset * 20, limit);
            call.enqueue(new Callback<FollowersResponse>() {
                @Override
                public void onResponse(@NotNull Call<FollowersResponse> call, @NotNull Response<FollowersResponse> response) {
                    if (swipeRefreshLayout.isRefreshing()) {
                        followersList.clear();
                    }
                    if (response.isSuccessful() && response.body() != null
                            && Constants.TAG_TRUE.equals(response.body().getStatus())
                            && response.body().getFollowersList() != null) {
                        txtError.setVisibility(View.GONE);
                        followersList.addAll(response.body().getFollowersList());
                    }
                    txtError.setVisibility(followersList.size() == 0 ? View.VISIBLE : View.GONE);
                    recyclerView.setVisibility(followersList.size() > 0 ? View.VISIBLE : View.GONE);
                    if (context != null) {
                        txtError.setText(context.getString(R.string.no_followers_yet));
                    }
                    adapter.showLoading(false);
                    if (swipeRefreshLayout.isRefreshing()) {
                        swipeRefresh(false);
                        isLoading = true;
                    }
                    adapter.refresh();
                }

                @Override
                public void onFailure(Call<FollowersResponse> call, Throwable t) {
                    call.cancel();
                    if (currentPage != 0)
                        currentPage--;
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(false);
            } else {
                if (followersList.size() == 0) {
                    txtError.setVisibility(View.VISIBLE);
                    txtError.setText(context.getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (FollowersActivity.hasInterestChange) {
            FollowersActivity.hasInterestChange = false;
            swipeRefresh(true);
            getFollowersList(currentPage = 0);
        }
    }

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.PRIME_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            swipeRefresh(true);
            getFollowersList(currentPage = 0);
        }
    }
}
