package com.app.alhawanajd;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.external.TimeAgo;
import com.app.helper.NetworkReceiver;
import com.app.model.CommentActionResponse;
import com.app.model.GetSet;
import com.app.model.VideoCommentResponse;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Dedicated adapter for comments under a repost row.
 * Does NOT reuse CommentAdapter / item_video_comment.
 */
public class RepostCommentAdapter extends RecyclerView.Adapter<RepostCommentAdapter.Holder> {

    public interface Listener {
        void onReply(VideoCommentResponse.Result comment);

        void onEdit(VideoCommentResponse.Result comment);

        void onDeleted(VideoCommentResponse.Result comment);

        void onUserClick(String userId);
    }

    private final Context context;
    private final ArrayList<VideoCommentResponse.Result> items = new ArrayList<>();
    private final String videoId;
    private final String publisherId;
    private final Listener listener;
    private final TimeAgo timeAgo;
    private final ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

    public RepostCommentAdapter(Context context,
                                List<VideoCommentResponse.Result> comments,
                                String videoId,
                                String publisherId,
                                Listener listener) {
        this.context = context;
        this.videoId = videoId;
        this.publisherId = publisherId;
        this.listener = listener;
        this.timeAgo = new TimeAgo(context);
        applyParents(comments);
        loadAllReplies();
    }

    public void setComments(List<VideoCommentResponse.Result> comments) {
        applyParents(comments);
        notifyDataSetChanged();
        loadAllReplies();
    }

    private void applyParents(List<VideoCommentResponse.Result> comments) {
        items.clear();
        if (comments == null) return;
        for (VideoCommentResponse.Result c : comments) {
            if (c != null && !c.isReply()) {
                c.setPreviewLoaded(false);
                c.setRepliesExpanded(true);
                items.add(c);
            }
        }
    }

    /** Always load & show every reply (no More / Hide). */
    private void loadAllReplies() {
        List<VideoCommentResponse.Result> parents = new ArrayList<>(items);
        for (VideoCommentResponse.Result parent : parents) {
            if (parent == null || parent.isReply()) continue;
            if (!"0".equals(parent.getReplyCountText())
                    && !parent.isRepliesLoading()
                    && (!com.app.model.ApiCounts.isPlainNumber(parent.getReplyCountText())
                    || countVisibleReplies(parent) < parent.getReplyCount())) {
                fetchAllReplies(parent);
            }
        }
    }

    public VideoCommentResponse.Result findByCommentId(String commentId) {
        if (TextUtils.isEmpty(commentId)) return null;
        for (VideoCommentResponse.Result item : items) {
            if (item != null && commentId.equals(item.getCommentId())) return item;
        }
        return null;
    }

    public void loadReplies(VideoCommentResponse.Result parent) {
        fetchAllReplies(parent);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_repost_comment, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        VideoCommentResponse.Result data = items.get(position);
        if (data == null) return;

        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        if (lp != null) {
            lp.setMarginStart(data.isReply() ? dp(20) : 0);
            holder.itemView.setLayoutParams(lp);
        }

        Glide.with(context)
                .load(data.getUserImage())
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.avatar);

        holder.userName.setText(!TextUtils.isEmpty(data.getName()) ? data.getName() : "");
        holder.commentText.setText(data.getComment() != null ? data.getComment() : "");
        holder.time.setText(formatTime(data.getCommentPostedTime()));
        holder.txtEdited.setVisibility(data.isEdited() ? View.VISIBLE : View.GONE);

        boolean isOwner = data.getUserId() != null && data.getUserId().equals(GetSet.getUserId());
        // No Edit on repost comments
        holder.btnEdit.setVisibility(View.GONE);
        holder.btnEdit.setOnClickListener(null);
        // Delete on own comments including @mention replies
        holder.btnDelete.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        holder.btnDelete.setOnClickListener(isOwner
                ? v -> deleteComment(data, holder.getAbsoluteAdapterPosition())
                : null);

        // Never show More / Hide replies — all replies are listed
        if (holder.btnViewReplies != null) {
            holder.btnViewReplies.setVisibility(View.GONE);
            holder.btnViewReplies.setOnClickListener(null);
        }

        holder.btnLike.clearColorFilter();
        holder.btnLike.setImageResource(data.isLiked()
                ? R.drawable.ic_comment_like_fill
                : R.drawable.ic_comment_like);
        String likeText = data.getLikeCountText();
        if (likeText != null && !likeText.trim().isEmpty() && !"0".equals(likeText.trim())) {
            holder.txtLikeCount.setVisibility(View.VISIBLE);
            holder.txtLikeCount.setText(likeText.trim());
        } else {
            holder.txtLikeCount.setVisibility(View.GONE);
            holder.txtLikeCount.setText("");
        }

        View.OnClickListener openUser = v -> {
            if (listener != null && !TextUtils.isEmpty(data.getUserId())) {
                listener.onUserClick(data.getUserId());
            }
        };
        holder.avatar.setOnClickListener(openUser);
        holder.userName.setOnClickListener(openUser);

        holder.btnReply.setOnClickListener(v -> {
            if (listener != null) listener.onReply(data);
        });
        holder.btnLike.setOnClickListener(v -> toggleLike(data, holder.getAbsoluteAdapterPosition()));
    }

    private void toggleLike(VideoCommentResponse.Result data, int position) {
        // Same gate as CommentAdapter.ensureLoggedIn
        if (Constants.Login_method.equals("skip") || TextUtils.isEmpty(GetSet.getUserId())) {
            return;
        }
        if (data == null || TextUtils.isEmpty(data.getCommentId())) return;
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(context, context.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        // Optimistic toggle so like → unlike feels instant (API is toggle)
        final boolean wasLiked = data.isLiked();
        final int wasCount = data.getLikeCount();
        data.setLiked(!wasLiked);
        data.setLikeCount(Math.max(0, wasCount + (wasLiked ? -1 : 1)));
        if (position >= 0 && position < items.size()) notifyItemChanged(position);

        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", data.getCommentId());
        apiInterface.likeComment(map).enqueue(new Callback<CommentActionResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommentActionResponse> call,
                                   @NonNull Response<CommentActionResponse> response) {
                CommentActionResponse body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                    // Prefer server values when present; otherwise keep optimistic toggle
                    if (body.getIsLiked() != null) {
                        data.setLiked(body.isLiked());
                        data.setLikeCount(body.getLikeCountText());
                    }
                    int pos = position;
                    if (pos < 0 || pos >= items.size()) {
                        pos = items.indexOf(data);
                    }
                    if (pos >= 0) notifyItemChanged(pos);
                } else {
                    data.setLiked(wasLiked);
                    data.setLikeCount(wasCount);
                    int pos = items.indexOf(data);
                    if (pos >= 0) notifyItemChanged(pos);
                    if (body != null && !TextUtils.isEmpty(body.getMessage())) {
                        Toasty.error(context, body.getMessage(), Toasty.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                data.setLiked(wasLiked);
                data.setLikeCount(wasCount);
                int pos = items.indexOf(data);
                if (pos >= 0) notifyItemChanged(pos);
            }
        });
    }

    private void deleteComment(VideoCommentResponse.Result data, int position) {
        if (!GetSet.isIsLogged() || TextUtils.isEmpty(GetSet.getUserId())) return;
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(context, context.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("video_id", videoId);
        map.put("comment_id", data.getCommentId());
        apiInterface.deleteComment(map).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                Map<String, String> body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.get(Constants.TAG_STATUS))) {
                    if (!data.isReply()) removeReplies(data);
                    items.remove(data);
                    notifyDataSetChanged();
                    if (listener != null) listener.onDeleted(data);
                } else if (body != null && body.get("message") != null) {
                    Toasty.error(context, body.get("message"), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
            }
        });
    }

    /** Fetch every reply for a parent and insert them all. */
    private void fetchAllReplies(VideoCommentResponse.Result parent) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId()) || parent.isRepliesLoading()) return;
        if (!NetworkReceiver.isConnected()) return;
        parent.setRepliesLoading(true);
        Map<String, String> map = new HashMap<>();
        map.put("comment_id", parent.getCommentId());
        map.put("user_id", GetSet.getUserId() != null ? GetSet.getUserId() : "");
        map.put("offset", "0");
        map.put("limit", String.valueOf(Math.max(parent.getReplyCount(), 50)));
        apiInterface.getCommentReplies(map).enqueue(new Callback<VideoCommentResponse>() {
            @Override
            public void onResponse(@NonNull Call<VideoCommentResponse> call,
                                   @NonNull Response<VideoCommentResponse> response) {
                parent.setRepliesLoading(false);
                VideoCommentResponse body = response.body();
                if (body == null || !Constants.TAG_TRUE.equals(body.getStatus()) || body.getResult() == null) {
                    return;
                }
                if (!"0".equals(body.getReplyCountText())) {
                    parent.setReplyCount(body.getReplyCountText());
                } else if (parent.getReplyCount() < body.getResult().size()) {
                    parent.setReplyCount(body.getResult().size());
                }

                List<VideoCommentResponse.Result> fetched = new ArrayList<>();
                for (VideoCommentResponse.Result reply : body.getResult()) {
                    if (reply == null) continue;
                    if (TextUtils.isEmpty(reply.getComment()) && TextUtils.isEmpty(reply.getName())) continue;
                    if (TextUtils.isEmpty(reply.getParentId())) {
                        reply.setParentId(parent.getCommentId());
                    }
                    if (!containsComment(reply.getCommentId())) {
                        fetched.add(reply);
                    }
                }
                if (fetched.isEmpty()) {
                    parent.setPreviewLoaded(countVisibleReplies(parent) > 0);
                    parent.setRepliesExpanded(true);
                    return;
                }

                int parentIndex = items.indexOf(parent);
                if (parentIndex < 0) return;
                // Keep existing + append any missing so all replies stay visible
                int insertAt = parentIndex + 1 + countVisibleReplies(parent);
                items.addAll(insertAt, fetched);

                parent.setPreviewLoaded(true);
                parent.setRepliesExpanded(true);
                notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<VideoCommentResponse> call, @NonNull Throwable t) {
                parent.setRepliesLoading(false);
            }
        });
    }

    private void removeReplies(VideoCommentResponse.Result parent) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId())) return;
        Iterator<VideoCommentResponse.Result> it = items.iterator();
        while (it.hasNext()) {
            VideoCommentResponse.Result item = it.next();
            if (parent.getCommentId().equals(item.getParentId())) it.remove();
        }
    }

    private int countVisibleReplies(VideoCommentResponse.Result parent) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId())) return 0;
        int count = 0;
        for (VideoCommentResponse.Result item : items) {
            if (item != null && parent.getCommentId().equals(item.getParentId())) count++;
        }
        return count;
    }

    private boolean containsComment(String commentId) {
        return findByCommentId(commentId) != null;
    }

    private String formatTime(String postedTime) {
        if (TextUtils.isEmpty(postedTime) || "null".equalsIgnoreCase(postedTime.trim())) {
            return context.getString(R.string.now_label);
        }
        long millis = AppUtils.utcToMillis(postedTime.trim());
        if (millis <= 0) return context.getString(R.string.now_label);
        if (System.currentTimeMillis() - millis < 60_000L) {
            return context.getString(R.string.now_label);
        }
        String ago = timeAgo.timeAgo(millis);
        return TextUtils.isEmpty(ago) ? context.getString(R.string.now_label) : ago;
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        ShapeableImageView avatar;
        TextView userName, commentText, time, btnReply, btnEdit, btnDelete, txtEdited, btnViewReplies, txtLikeCount;
        ImageView btnLike;

        Holder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.repostCommentAvatar);
            userName = itemView.findViewById(R.id.repostCommentUserName);
            commentText = itemView.findViewById(R.id.repostCommentText);
            time = itemView.findViewById(R.id.repostCommentTime);
            btnReply = itemView.findViewById(R.id.btnRepostCommentReply);
            btnEdit = itemView.findViewById(R.id.btnRepostCommentEdit);
            btnDelete = itemView.findViewById(R.id.btnRepostCommentDelete);
            txtEdited = itemView.findViewById(R.id.txtRepostCommentEdited);
            btnViewReplies = itemView.findViewById(R.id.btnRepostViewReplies);
            btnLike = itemView.findViewById(R.id.btnRepostCommentLike);
            txtLikeCount = itemView.findViewById(R.id.txtRepostCommentLikeCount);
        }
    }
}
