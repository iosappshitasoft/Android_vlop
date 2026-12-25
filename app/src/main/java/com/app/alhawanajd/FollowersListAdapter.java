package com.app.alhawanajd;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.app.model.FollowersResponse;
import com.app.model.GetSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FollowersListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_FOOTER = 1;

    public interface Listener {
        void onUserClicked(FollowersResponse.FollowersList item);

        void onFollowClicked(FollowersResponse.FollowersList item);
    }

    private final Context context;
    private final List<FollowersResponse.FollowersList> source;
    private final List<FollowersResponse.FollowersList> visible = new ArrayList<>();
    private final boolean defaultFollowed;
    private final Listener listener;
    private boolean showLoading;
    private String query = "";

    public FollowersListAdapter(Context context, List<FollowersResponse.FollowersList> source,
                                boolean defaultFollowed, Listener listener) {
        this.context = context;
        this.source = source;
        this.defaultFollowed = defaultFollowed;
        this.listener = listener;
        rebuild();
    }

    public void setQuery(String query) {
        this.query = query != null ? query.trim() : "";
        rebuild();
        notifyDataSetChanged();
    }

    public void showLoading(boolean value) {
        showLoading = value;
    }

    public void refresh() {
        rebuild();
        notifyDataSetChanged();
    }

    private void rebuild() {
        visible.clear();
        String needle = query.toLowerCase(Locale.US);
        for (FollowersResponse.FollowersList item : source) {
            if (item == null) continue;
            if (TextUtils.isEmpty(needle) || matches(item, needle)) {
                visible.add(item);
            }
        }
    }

    private boolean matches(FollowersResponse.FollowersList item, String needle) {
        String name = item.getName() != null ? item.getName().toLowerCase(Locale.US) : "";
        String userName = item.getUserName() != null ? item.getUserName().toLowerCase(Locale.US) : "";
        return name.contains(needle) || userName.contains(needle);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_FOOTER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading, parent, false);
            return new FooterViewHolder(v);
        }
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_followers, parent, false);
        return new ItemViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof FooterViewHolder) {
            FooterViewHolder footer = (FooterViewHolder) holder;
            footer.progressBar.setIndeterminate(true);
            footer.progressBar.setVisibility(View.VISIBLE);
            return;
        }

        ItemViewHolder itemHolder = (ItemViewHolder) holder;
        FollowersResponse.FollowersList item = visible.get(position);
        String displayName = item.getName() != null ? item.getName() : "";
        String userName = !TextUtils.isEmpty(item.getUserName()) ? item.getUserName() : displayName;
        itemHolder.userName.setText(userName);
        itemHolder.txtName.setText(displayName);
        itemHolder.txtName.setVisibility(TextUtils.isEmpty(displayName) ? View.GONE : View.VISIBLE);

        Glide.with(context)
                .load(item.getUserImage())
                .apply(new RequestOptions()
                        .error(R.drawable.default_profile_image)
                        .placeholder(R.drawable.default_profile_image))
                .into(itemHolder.userImage);

        boolean ownUser = item.getUserId() != null && item.getUserId().equals(GetSet.getUserId());
        if (ownUser) {
            itemHolder.btnFollow.setVisibility(View.GONE);
        } else {
            itemHolder.btnFollow.setVisibility(View.VISIBLE);
            boolean followed = item.isFollow(defaultFollowed);
            itemHolder.btnFollow.setText(followed ? R.string.following : R.string.follow);
            itemHolder.btnFollow.setBackgroundResource(followed
                    ? R.drawable.bg_following_action
                    : R.drawable.bg_follow_action);
        }

        itemHolder.itemLay.setOnClickListener(v -> {
            if (listener != null) listener.onUserClicked(item);
        });
        itemHolder.btnFollow.setOnClickListener(v -> {
            if (listener != null) listener.onFollowClicked(item);
        });
    }

    @Override
    public int getItemViewType(int position) {
        if (showLoading && isPositionFooter(position)) return VIEW_TYPE_FOOTER;
        return VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        int count = visible.size();
        if (showLoading) count++;
        return count;
    }

    public boolean isPositionFooter(int position) {
        return showLoading && position == getItemCount() - 1;
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        View itemLay;
        ImageView userImage;
        TextView userName;
        TextView txtName;
        TextView btnFollow;

        ItemViewHolder(View view) {
            super(view);
            itemLay = view.findViewById(R.id.itemLay);
            userImage = view.findViewById(R.id.userImage);
            userName = view.findViewById(R.id.userName);
            txtName = view.findViewById(R.id.txtName);
            btnFollow = view.findViewById(R.id.btnFollow);
        }
    }

    static class FooterViewHolder extends RecyclerView.ViewHolder {
        ProgressBar progressBar;

        FooterViewHolder(View parent) {
            super(parent);
            progressBar = parent.findViewById(R.id.progressBar);
        }
    }
}
