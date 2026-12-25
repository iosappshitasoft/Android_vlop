package com.app.alhawanajd.search.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.App;
import com.app.alhawanajd.R;
import com.app.external.avloading.AVLoadingIndicatorView;
import com.app.helper.NetworkReceiver;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.GetSet;
import com.app.model.UserList;
import com.app.utils.Constants;
import com.app.utils.api.ApiInterface;
import com.bumptech.glide.Glide;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchUserAdapter2 extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = SearchUserAdapter2.class.getSimpleName();
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    List<UserList.Result> usersList = new ArrayList<>();
    private boolean showLoading = false;
    private Context mContext;
    private AdapterItemClickListener clickListener;
    ApiInterface apiInterface;

    public SearchUserAdapter2(Context context, List<UserList.Result> peopleLists, AdapterItemClickListener clickListener, ApiInterface apiInterface) {
        this.usersList = peopleLists;
        this.mContext = context;
        this.clickListener = clickListener;
        this.apiInterface = apiInterface;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_user_2, parent, false);
            return new MyViewHolder(view);
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
            return new LoadingViewHolder(view);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(RecyclerView.@NotNull ViewHolder viewHolder, int pos) {
        int position = viewHolder.getAbsoluteAdapterPosition();
        if (!(viewHolder instanceof MyViewHolder) || position < 0 || position >= usersList.size()) {
            return;
        }

        final UserList.Result item = usersList.get(position);
        MyViewHolder holder = (MyViewHolder) viewHolder;

        String displayName = item.getName() != null ? item.getName().trim() : "";
        String userName = item.getUserName() != null ? item.getUserName().trim() : "";
        if (TextUtils.isEmpty(displayName)) {
            displayName = userName;
        }
        holder.fullName.setText(displayName);
        if (TextUtils.isEmpty(userName)) {
            holder.userName.setVisibility(View.GONE);
        } else {
            holder.userName.setVisibility(View.VISIBLE);
            holder.userName.setText(userName.startsWith("@") ? userName : String.format("@%s", userName));
        }

        if (holder.follwby != null) {
            if (item.isNewAcct()) {
                holder.follwby.setText(mContext.getString(R.string.just_joined_app,
                        mContext.getString(R.string.app_name)));
            } else {
                holder.follwby.setText(mContext.getString(R.string.people_you_may_know));
            }
        }
        if (holder.suggestedHeaderLay != null) {
            holder.suggestedHeaderLay.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        }

        if (item.getUserId() != null && item.getUserId().equals(GetSet.getUserId())) {
            holder.txtFollow.setText(mContext.getString(R.string.view_txt));
            holder.txtFollow.setBackgroundResource(R.drawable.bg_following);
         //   holder.txtRemove.setVisibility(View.GONE);
        } else {
          //  holder.txtRemove.setVisibility(View.VISIBLE);
            if (Constants.Login_method.equals("skip")) {
                holder.btnFollowLay.setVisibility(View.GONE);
            } else {
                holder.btnFollowLay.setVisibility(View.VISIBLE);
                if (item.isFollow()) {
                    Log.d(TAG, "onBindViewHolderyess: ");
                    holder.txtFollow.setText(mContext.getString(R.string.following));
                    holder.txtFollow.setBackgroundResource(R.drawable.bg_following);
                } else {
                    holder.txtFollow.setText(mContext.getString(R.string.follow_new));
                    holder.txtFollow.setBackgroundResource(R.drawable.bg_follow1);
                }
            }
        }

        List<UserList.Post> posts = item.getRecentPost();
        boolean hasPosts = posts != null && !posts.isEmpty();
        holder.recyclerView.setVisibility(hasPosts ? View.VISIBLE : View.GONE);

        if (holder.recyclerView.getLayoutManager() == null) {
            holder.recyclerView.setLayoutManager(
                    new LinearLayoutManager(holder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        }

        RecentPostVideoAdapter adapter = new RecentPostVideoAdapter(
                holder.itemView.getContext(),
                posts,
                apiInterface,
                item.getUserId(),
                item.isNewAcct() || hasPosts
        );
        holder.recyclerView.setAdapter(adapter);
        holder.recyclerView.post(() -> {
            int width = holder.recyclerView.getWidth();
            if (width <= 0) return;
            // Always size like a 4-up row so 1/2/3 posts stay the same small size
            int gaps = 3 * dp(2);
            adapter.setItemWidthPx((width - gaps) / 4);
        });

        String imageUrl = item.getUserImage() != null ? item.getUserImage().trim() : "";
        Glide.with(mContext).load(TextUtils.isEmpty(imageUrl) ? null : imageUrl)
                .placeholder(R.drawable.social_icon_svg)
                .error(R.drawable.social_icon_svg)
                .into(holder.userImage);
        holder.premiumImage.setVisibility(item.isPrimeMember() ? View.VISIBLE : View.GONE);

        holder.itemCardView.setOnClickListener(view -> {
            App.preventMultipleClick(holder.itemCardView);
            clickListener.onItemClicked(item, position, Constants.TAG_USERS);
        });
        holder.txtFollow.setOnClickListener(view -> {
            if (item.getUserId() != null && item.getUserId().equals(GetSet.getUserId())) {
                clickListener.onItemClicked(item, position, Constants.TAG_USERS);
            } else {
                item.setFollow(!item.isFollow());
                notifyItemChanged(position);
                clickListener.onItemClicked(item, position, Constants.TAG_FOLLOW);
            }
        });
        holder.btnRemove.setOnClickListener(view -> {
            App.preventMultipleClick(holder.btnRemove);
            int removePos = holder.getAbsoluteAdapterPosition();
            if (removePos == RecyclerView.NO_POSITION || removePos >= usersList.size()) return;
            removeSuggestion(usersList.get(removePos), removePos, holder.btnRemove);
        });
        if (holder.btnMore != null) {
            holder.btnMore.setOnClickListener(view -> {
                App.preventMultipleClick(holder.btnMore);
                clickListener.onItemClicked(item, position, Constants.TAG_MORE);
            });
        }
    }

    /** POST /activities/removesuggestion — hide suggested user, then remove from list. */
    private void removeSuggestion(UserList.Result item, int position, View removeBtn) {
        if (item == null || TextUtils.isEmpty(item.getUserId())) return;
        if (TextUtils.isEmpty(GetSet.getUserId())) return;
        if (apiInterface == null) return;
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        if (removeBtn != null) {
            removeBtn.setEnabled(false);
        }

        Map<String, String> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("removed_user_id", item.getUserId());

        apiInterface.removeSuggestion(body).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                Map<String, String> res = response.body();
                boolean ok = response.isSuccessful()
                        && res != null
                        && Constants.TAG_TRUE.equalsIgnoreCase(String.valueOf(res.get(Constants.TAG_STATUS)));
                if (ok) {
                    int pos = position;
                    if (pos < 0 || pos >= usersList.size() || usersList.get(pos) != item) {
                        pos = usersList.indexOf(item);
                    }
                    if (pos >= 0) {
                        usersList.remove(pos);
                        notifyItemRemoved(pos);
                        notifyItemRangeChanged(0, usersList.size());
                    }
                } else {
                    if (removeBtn != null) removeBtn.setEnabled(true);
                    String msg = res != null ? res.get("message") : null;
                    Toasty.error(mContext,
                            !TextUtils.isEmpty(msg) ? msg : mContext.getString(R.string.something_went_wrong),
                            Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                if (removeBtn != null) removeBtn.setEnabled(true);
                Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            }
        });
    }

    private int dp(int value) {
        return Math.round(value * mContext.getResources().getDisplayMetrics().density);
    }

    @Override
    public int getItemViewType(int position) {
        return usersList.get(position) == null ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        return usersList == null ? 0 : usersList.size();
    }

    public boolean isPositionFooter(int position) {
        return position == getItemCount() - 1 && showLoading;
    }

    public void showLoading(boolean value) {
        showLoading = value;
    }

    public class LoadingViewHolder extends RecyclerView.ViewHolder {
        public AVLoadingIndicatorView progressBar;
        FrameLayout progressLay;

        public LoadingViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressBarNew);
            progressLay = view.findViewById(R.id.progressLay);
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView userImage, premiumImage, btnMore;
        TextView fullName, userName, follwby;
        FrameLayout itemCardView;
        private LinearLayout btnFollow, btnFollowLay, suggestedHeaderLay;
        private TextView txtFollow, btnRemove;
        RecyclerView recyclerView;

        public MyViewHolder(View view) {
            super(view);
            userImage = view.findViewById(R.id.userImage);
            premiumImage = view.findViewById(R.id.premiumImage);
            fullName = view.findViewById(R.id.fullName);
            userName = view.findViewById(R.id.userName);
            follwby = view.findViewById(R.id.follwby);
            itemCardView = view.findViewById(R.id.itemCardView);
            btnFollow = view.findViewById(R.id.btnFollow);
            btnFollowLay = view.findViewById(R.id.btnFollowlay);
            suggestedHeaderLay = view.findViewById(R.id.suggestedHeaderLay);
            btnRemove = view.findViewById(R.id.txtRemove);
            txtFollow = view.findViewById(R.id.txtFollow);
            recyclerView = view.findViewById(R.id.recyclerView2);
            btnMore = view.findViewById(R.id.btnMore);
        }
    }
}
