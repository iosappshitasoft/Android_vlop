package com.app.alhawanajd;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.external.TimeAgo;
import com.app.helper.NetworkReceiver;
import com.app.model.CommentActionResponse;
import com.app.model.GetSet;
import com.app.model.HomeResponse;
import com.app.model.VideoCommentResponse;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repost list rows with Reply / Delete / Like.
 * Nested comments use {@link RepostCommentAdapter} (not CommentAdapter).
 */
public class RepostUsersAdapter extends RecyclerView.Adapter<RepostUsersAdapter.ViewHolder> {

    public interface Listener {
        void onUserClick(HomeResponse.Result.RepostedData data);

        void onDeleteClick(HomeResponse.Result.RepostedData data);

        void onAddCommentClick(HomeResponse.Result.RepostedData data);

        void onEditThoughtClick(HomeResponse.Result.RepostedData data);

        void onCommentAction(HomeResponse.Result.RepostedData repost,
                             VideoCommentResponse.Result comment,
                             int commentPosition,
                             String type);
    }

    private final Context context;
    private final List<HomeResponse.Result.RepostedData> list;
    private final Listener listener;
    private final String videoId;
    private final String publisherId;
    private final TimeAgo timeAgo;
    private final ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
    private final Map<String, RepostCommentAdapter> commentAdapters = new HashMap<>();

    public RepostUsersAdapter(Context context, List<HomeResponse.Result.RepostedData> list) {
        this(context, list, null, null, null);
    }

    public RepostUsersAdapter(Context context, List<HomeResponse.Result.RepostedData> list, Listener listener) {
        this(context, list, listener, null, null);
    }

    public RepostUsersAdapter(Context context,
                              List<HomeResponse.Result.RepostedData> list,
                              Listener listener,
                              String videoId,
                              String publisherId) {
        this.context = context;
        this.list = list != null ? list : new ArrayList<>();
        this.listener = listener;
        this.videoId = videoId;
        this.publisherId = publisherId;
        this.timeAgo = new TimeAgo(context);
    }

    public void setItems(List<HomeResponse.Result.RepostedData> items) {
        list.clear();
        commentAdapters.clear();
        if (items != null) {
            list.addAll(items);
        }
        notifyDataSetChanged();
    }

    public void addItems(List<HomeResponse.Result.RepostedData> items) {
        if (items == null || items.isEmpty()) return;
        int start = list.size();
        list.addAll(items);
        notifyItemRangeInserted(start, items.size());
    }

    public void putOwnFirst(HomeResponse.Result.RepostedData own) {
        if (own == null || own.getUserId() == null) return;
        for (int i = 0; i < list.size(); i++) {
            HomeResponse.Result.RepostedData item = list.get(i);
            if (item != null && own.getUserId().equals(item.getUserId())) {
                if (i == 0) return;
                list.remove(i);
                break;
            }
        }
        list.add(0, own);
        notifyDataSetChanged();
    }

    public HomeResponse.Result.RepostedData findByRepostId(String repostId) {
        if (TextUtils.isEmpty(repostId)) return null;
        for (HomeResponse.Result.RepostedData item : list) {
            if (item != null && repostId.equals(item.getRepostId())) return item;
        }
        return null;
    }

    public int indexOfRepostId(String repostId) {
        if (TextUtils.isEmpty(repostId)) return -1;
        for (int i = 0; i < list.size(); i++) {
            HomeResponse.Result.RepostedData item = list.get(i);
            if (item != null && repostId.equals(item.getRepostId())) return i;
        }
        return -1;
    }

    public RepostCommentAdapter getCommentAdapter(String repostId) {
        return commentAdapters.get(repostId);
    }

    public void refreshComments(String repostId, List<VideoCommentResponse.Result> comments, int commentCount) {
        int index = indexOfRepostId(repostId);
        if (index < 0) return;
        HomeResponse.Result.RepostedData data = list.get(index);
        data.setComments(comments != null ? new ArrayList<>(comments) : new ArrayList<>());
        data.setCommentCount(commentCount);
        commentAdapters.remove(repostId);
        notifyItemChanged(index);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_repost_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HomeResponse.Result.RepostedData data = list.get(position);
        boolean isMine = data.getUserId() != null && data.getUserId().equals(GetSet.getUserId());

        holder.name.setText(data.getDisplayName());

        String desc = data.getDescription();
        if (!TextUtils.isEmpty(desc)) {
            holder.desc.setVisibility(View.VISIBLE);
            holder.desc.setText(desc);
        } else {
            holder.desc.setVisibility(View.GONE);
            holder.desc.setText("");
        }

        if (holder.txtRepostTime != null) {
            holder.txtRepostTime.setText(formatRepostTime(data.getCreatedAt()));
        }

        if (holder.btnReplyRepost != null) {
            holder.btnReplyRepost.setOnClickListener(v -> {
                if (listener != null) listener.onAddCommentClick(data);
            });
        }

        if (holder.btnDeleteRepostText != null) {
            holder.btnDeleteRepostText.setVisibility(isMine ? View.VISIBLE : View.GONE);
            holder.btnDeleteRepostText.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(data);
            });
        }
        if (holder.deleteBtn != null) {
            holder.deleteBtn.setVisibility(View.GONE);
        }

        // Edit not used on repost rows
        if (holder.btnEditRepostText != null) {
            holder.btnEditRepostText.setVisibility(View.GONE);
            holder.btnEditRepostText.setOnClickListener(null);
        }

        bindLike(holder, data);

        if (holder.chatIcon != null) holder.chatIcon.setVisibility(View.GONE);

        Glide.with(context)
                .load(data.getUserImage())
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.profile);

        holder.profile.setOnClickListener(v -> {
            if (listener != null) listener.onUserClick(data);
        });
        holder.name.setOnClickListener(v -> {
            if (listener != null) listener.onUserClick(data);
        });

        bindNestedComments(holder, data);
    }

    private void bindLike(ViewHolder holder, HomeResponse.Result.RepostedData data) {
        if (holder.btnRepostLike == null) return;
        holder.btnRepostLike.clearColorFilter();
        holder.btnRepostLike.setImageResource(data.isLiked()
                ? R.drawable.ic_comment_like_fill
                : R.drawable.ic_comment_like);
        holder.btnRepostLike.setOnClickListener(v -> toggleRepostLike(holder, data));
        String likeText = data.getLikeCountText();
        if (holder.txtRepostLikeCount != null) {
            if (likeText != null && !likeText.trim().isEmpty() && !"0".equals(likeText.trim())) {
                holder.txtRepostLikeCount.setVisibility(View.VISIBLE);
                holder.txtRepostLikeCount.setText(likeText.trim());
            } else {
                holder.txtRepostLikeCount.setVisibility(View.GONE);
                holder.txtRepostLikeCount.setText("");
            }
        }
    }

    private void toggleRepostLike(ViewHolder holder, HomeResponse.Result.RepostedData data) {
        if (Constants.Login_method.equals("skip") || TextUtils.isEmpty(GetSet.getUserId())) {
            return;
        }
        // Repost like uses repost_id only (never comment_id)
        String repostId = data.getRepostId();
        if (TextUtils.isEmpty(repostId)) {
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(context, context.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        final boolean wasLiked = data.isLiked();
        final int wasCount = data.getLikeCount();
        data.setLiked(!wasLiked);
        data.setLikeCount(Math.max(0, wasCount + (wasLiked ? -1 : 1)));
        bindLike(holder, data);

        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("repost_id", repostId);
        apiInterface.likeRepost(map).enqueue(new Callback<CommentActionResponse>() {
            @Override
            public void onResponse(Call<CommentActionResponse> call, Response<CommentActionResponse> response) {
                CommentActionResponse body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                    if (body.getIsLiked() != null) {
                        data.setLiked(body.isLiked());
                    }
                    // Always take like_count from likerepost response when present
                    data.setLikeCount(body.getLikeCountText());
                    bindLike(holder, data);
                } else {
                    data.setLiked(wasLiked);
                    data.setLikeCount(wasCount);
                    int pos = holder.getAbsoluteAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos);
                }
            }

            @Override
            public void onFailure(Call<CommentActionResponse> call, Throwable t) {
                data.setLiked(wasLiked);
                data.setLikeCount(wasCount);
                int pos = holder.getAbsoluteAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos);
            }
        });
    }

    private String formatRepostTime(String createdAt) {
        if (TextUtils.isEmpty(createdAt) || "null".equalsIgnoreCase(createdAt.trim())) {
            return context.getString(R.string.now_label);
        }
        long millis = AppUtils.utcToMillis(createdAt.trim());
        if (millis <= 0) return context.getString(R.string.now_label);
        if (System.currentTimeMillis() - millis < 60_000L) {
            return context.getString(R.string.now_label);
        }
        String ago = timeAgo.timeAgo(millis);
        return TextUtils.isEmpty(ago) ? context.getString(R.string.now_label) : ago;
    }

    private void bindNestedComments(ViewHolder holder, HomeResponse.Result.RepostedData data) {
        if (holder.commentsRv == null) return;
        List<VideoCommentResponse.Result> comments = data.getComments();
        boolean hasComments = comments != null && !comments.isEmpty();
        holder.commentsRv.setVisibility(hasComments ? View.VISIBLE : View.GONE);
        if (!hasComments || TextUtils.isEmpty(videoId)) {
            holder.commentsRv.setAdapter(null);
            return;
        }

        if (holder.commentsRv.getLayoutManager() == null) {
            holder.commentsRv.setLayoutManager(new LinearLayoutManager(context) {
                @Override
                public boolean canScrollVertically() {
                    return false;
                }
            });
        }
        holder.commentsRv.setNestedScrollingEnabled(false);
        holder.commentsRv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        holder.commentsRv.setItemAnimator(null);

        String repostId = data.getRepostId() != null ? data.getRepostId() : ("pos_" + holder.getAbsoluteAdapterPosition());
        RepostCommentAdapter nested = new RepostCommentAdapter(context, comments, videoId, publisherId,
                new RepostCommentAdapter.Listener() {
                    @Override
                    public void onReply(VideoCommentResponse.Result comment) {
                        if (listener != null) {
                            listener.onCommentAction(data, comment, 0, "REPLY");
                        }
                    }

                    @Override
                    public void onEdit(VideoCommentResponse.Result comment) {
                        if (listener != null) {
                            listener.onCommentAction(data, comment, 0, "EDIT");
                        }
                    }

                    @Override
                    public void onDeleted(VideoCommentResponse.Result comment) {
                        if (listener != null) {
                            listener.onCommentAction(data, comment, 0, "DELETED");
                        }
                    }

                    @Override
                    public void onUserClick(String userId) {
                        if (listener != null) {
                            HomeResponse.Result.RepostedData stub = new HomeResponse.Result.RepostedData();
                            stub.setUserId(userId);
                            stub.setDisplayName(userId);
                            listener.onUserClick(stub);
                        }
                    }
                });
        commentAdapters.put(repostId, nested);
        holder.commentsRv.setAdapter(nested);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView profile, chatIcon, deleteBtn, btnRepostLike;
        TextView name, desc, txtRepostTime, btnReplyRepost, btnDeleteRepostText, btnEditRepostText;
        TextView txtRepostLikeCount;
        RecyclerView commentsRv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            profile = itemView.findViewById(R.id.profileImage);
            chatIcon = itemView.findViewById(R.id.chatIcons);
            name = itemView.findViewById(R.id.userName);
            desc = itemView.findViewById(R.id.repostedText);
            deleteBtn = itemView.findViewById(R.id.btnDeleteRepost);
            txtRepostTime = itemView.findViewById(R.id.txtRepostTime);
            btnReplyRepost = itemView.findViewById(R.id.btnReplyRepost);
            btnDeleteRepostText = itemView.findViewById(R.id.btnDeleteRepostText);
            btnEditRepostText = itemView.findViewById(R.id.btnEditRepostText);
            btnRepostLike = itemView.findViewById(R.id.btnRepostLike);
            txtRepostLikeCount = itemView.findViewById(R.id.txtRepostLikeCount);
            commentsRv = itemView.findViewById(R.id.repostCommentsRv);
        }
    }
}
