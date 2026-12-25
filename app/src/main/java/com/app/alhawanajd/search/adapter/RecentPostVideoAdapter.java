package com.app.alhawanajd.search.adapter;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.App;
import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.R;
import com.app.model.GetSet;
import com.app.model.ProfileRequest;
import com.app.model.ProfileResponse;
import com.app.model.UserList;
import com.app.utils.Constants;
import com.app.utils.api.ApiInterface;
import com.bumptech.glide.Glide;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class RecentPostVideoAdapter extends RecyclerView.Adapter<RecentPostVideoAdapter.Holder> {

    private static final int MAX_POSTS = 4;

    private final Context context;
    private final String TAG = "RecentPostVideoAdapter";
    private final List<UserList.Post> list = new ArrayList<>();
    private final ApiInterface apiInterface;
    private final String profileUserId;
    private final boolean showNewBadge;
    private int itemWidthPx = 0;

    public RecentPostVideoAdapter(Context context, List<UserList.Post> list, ApiInterface apiInterface) {
        this(context, list, apiInterface, null, false);
    }

    public RecentPostVideoAdapter(Context context, List<UserList.Post> list, ApiInterface apiInterface,
                                  String profileUserId, boolean showNewBadge) {
        this.context = context;
        this.apiInterface = apiInterface;
        this.profileUserId = profileUserId;
        this.showNewBadge = showNewBadge;
        setPosts(list);
    }

    public void setPosts(List<UserList.Post> posts) {
        this.list.clear();
        if (posts != null) {
            int count = Math.min(MAX_POSTS, posts.size());
            for (int i = 0; i < count; i++) {
                if (posts.get(i) != null) {
                    this.list.add(posts.get(i));
                }
            }
        }
        notifyDataSetChanged();
    }

    public void setItemWidthPx(int itemWidthPx) {
        this.itemWidthPx = itemWidthPx;
        notifyDataSetChanged();
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.video_preview, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        UserList.Post item = list.get(position);
        if (item == null) return;

        if (itemWidthPx > 0) {
            ViewGroup.LayoutParams lp = holder.itemView.getLayoutParams();
            if (lp != null) {
                lp.width = itemWidthPx;
                lp.height = (int) (itemWidthPx * 1.3f);
                holder.itemView.setLayoutParams(lp);
            }
        }

        String thumb = item.getThumbnail();
        if (TextUtils.isEmpty(thumb)) {
            holder.img.setImageResource(R.drawable.video_placeholder);
        } else {
            String imageUrl = thumb;
            if (!thumb.startsWith("http://") && !thumb.startsWith("https://")) {
                imageUrl = "https://d3pqf70msuvtmp.cloudfront.net/img/streams/" + thumb;
            }
            Log.e(TAG, "onBindViewHolder: " + imageUrl);
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.video_placeholder)
                    .error(R.drawable.video_placeholder)
                    .into(holder.img);
        }

        if (holder.txtNew != null) {
            holder.txtNew.setVisibility(showNewBadge ? View.VISIBLE : View.GONE);
        }

        holder.itemView.setOnClickListener(view -> {
            int clickPos = holder.getAbsoluteAdapterPosition();
            if (clickPos == RecyclerView.NO_POSITION) clickPos = position;
            String publisherId = !TextUtils.isEmpty(item.getPublisher_id())
                    ? item.getPublisher_id()
                    : profileUserId;
            if (TextUtils.isEmpty(publisherId)) {
                openVideo(item, clickPos);
            } else {
                getProfile(publisherId, item, clickPos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtNew;

        Holder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgBackground);
            txtNew = itemView.findViewById(R.id.txtNew);
        }
    }

    private void openVideo(UserList.Post item, int position) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        Intent intent = new Intent(context, MultipleVideoActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        intent.putExtra(Constants.TAG_TYPE, Constants.TAG_MYVIDEOS);
        intent.putExtra(Constants.TAG_TAGID,
                !TextUtils.isEmpty(profileUserId) ? profileUserId : item.getPublisher_id());
        intent.putExtra(Constants.TAG_VIDEO_ID, item.getId());
        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getThumbnail());
        intent.putExtra(Constants.TAG_POSITION, position + 1);
        intent.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE);
        context.startActivity(intent);
    }

    private void getProfile(String getUserId, UserList.Post item, int position) {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(getUserId);
            Timber.d("getProfile params: %s", App.getGsonPrettyInstance().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    ProfileResponse profile = response.body();
                    if (profile == null) {
                        openVideo(item, position);
                        return;
                    }
                    String blocked_status = profile.getBlockedByMe();
                    Log.d(TAG, "onResponse_blockedstatus: " + blocked_status);

                    if (Constants.TAG_TRUE.equals(profile.getStatus())) {
                        if (blocked_status == null || Constants.TAG_FALSE.equals(blocked_status)) {
                            openVideo(item, position);
                        } else {
                            App.makeToast(context.getString(R.string.unblock_description));
                        }
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    openVideo(item, position);
                }
            });
        } else {
            openVideo(item, position);
        }
    }
}
