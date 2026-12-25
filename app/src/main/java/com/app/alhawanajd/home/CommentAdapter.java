package com.app.alhawanajd.home;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Pair;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.App;
import com.app.alhawanajd.R;
import com.app.external.TimeAgo;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.CommentActionResponse;
import com.app.model.CommentReactResponse;
import com.app.model.CommentReaction;
import com.app.model.GetSet;
import com.app.model.Report;
import com.app.model.VideoCommentResponse;
import com.app.utils.AdminData;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.TranslateUtil;
import com.app.external.video_trimmer.utils.CustomProgressView;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.app.view.CustomSpannableTextView;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private static final String TAG = CommentAdapter.class.getSimpleName();
    private static final int PREVIEW_REPLY_LIMIT = 2;
    private static final Pattern MENTION_PATTERN = Pattern.compile("(?:\u2066)?@[^\\s@]+(?:\u2069)?");
    /** Long-press reaction picker emojis */
    private static final String[] REACTION_EMOJIS = {"👍", "❤️", "😂", "😮", "😢", "😡"};
    private static final int[] REACTION_EMOJI_IDS = {
            R.id.emojiLike, R.id.emojiHeart, R.id.emojiLaugh,
            R.id.emojiWow, R.id.emojiSad, R.id.emojiAngry
    };
    private final ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
    private CustomProgressView blockProgress;
    Context mContext;
    ArrayList<VideoCommentResponse.Result> commendList;
    String getVideoId, publisherId;
    int getPosition;
    TimeAgo timeAgo;
    private AdapterItemClickListener clickListener;
    private String searchQuery = "";
    private OnCommentsReadyListener commentsReadyListener;
    private int pendingPreviewFetches = 0;
    private boolean waitingForPreview = false;
    private final Map<String, String> translatedCache = new HashMap<>();
    private final Map<String, Boolean> showingTranslated = new HashMap<>();
    /** Comment sort: top | newest | from_creator (default top). */
    private String commentSort = CommentFilterMenu.SORT_TOP;
    /** Blocks another delete until current delete API + list refresh finishes. */
    private boolean deleteInProgress = false;
    /** Server total comments (parents + replies); kept in sync on local delete/add. */
    private int totalCommentCount = -1;

    public interface OnCommentsReadyListener {
        void onCommentsReady(boolean hasComments);
    }

    public void setCommentSort(String sort) {
        this.commentSort = TextUtils.isEmpty(sort) ? CommentFilterMenu.SORT_TOP : sort;
    }

    public void setTotalCommentCount(int count) {
        this.totalCommentCount = Math.max(0, count);
    }

    public int getTotalCommentCount() {
        return totalCommentCount;
    }

    public void setOnCommentsReadyListener(OnCommentsReadyListener commentsReadyListener) {
        this.commentsReadyListener = commentsReadyListener;
    }

    public boolean isWaitingForPreview() {
        return waitingForPreview || pendingPreviewFetches > 0;
    }

    public CommentAdapter(Context mContext, ArrayList<VideoCommentResponse.Result> commendList, String publisherId, String videoId, int adapterPosition, AdapterItemClickListener clickListener) {
        this.mContext = mContext;
        this.commendList = commendList;
        this.getVideoId = videoId;
        this.getPosition = adapterPosition;
        this.publisherId = publisherId;
        this.clickListener = clickListener;
        timeAgo = new TimeAgo(mContext);
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CommentViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_comment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int pos) {
        // Use local adapter position (not absolute) — ConcatAdapter poll header offsets absolute index
        int bindPos = pos;
        if (bindPos == RecyclerView.NO_POSITION) {
            bindPos = holder.getBindingAdapterPosition();
        }
        final int position = bindPos;
        VideoCommentResponse.Result data = getItem(position);
        if (data == null) return;

        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        if (lp != null) {
            lp.setMarginStart(data.isReply() ? (int) (36 * mContext.getResources().getDisplayMetrics().density) : 0);
            holder.itemView.setLayoutParams(lp);
        }

        Glide.with(mContext)
                .load(data.getUserImage())
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.profileImageNew);

        String senderName = !TextUtils.isEmpty(data.getName()) ? data.getName() : "";
        boolean isGifCommentEarly = data.isGif() || !TextUtils.isEmpty(data.getGifUrl());
        // GIF replies hide the text row — show "name ▶ @replyTo" in the header (like text @mention).
        bindUserNameWithReplyTarget(holder, senderName, data.getReplyToName(), isGifCommentEarly);
        int creatorVisibility = data.isCreator() ? View.VISIBLE : View.GONE;
      //  holder.txtCreatorDot.setVisibility(creatorVisibility);
        holder.txtCreator.setVisibility(creatorVisibility);
        if (holder.imgCommentPinned != null) {
            holder.imgCommentPinned.setVisibility(data.isPinned() ? View.VISIBLE : View.GONE);
        }

        holder.messageDateandTime.setText(formatCommentPostedTime(data.getCommentPostedTime()));
        holder.txtEdited.setVisibility(data.isEdited() ? View.VISIBLE : View.GONE);

        String displayComment = data.getComment() != null ? data.getComment() : "";
        // tagged_user from API is user_id list (e.g. "6aded7eb..."), not display names — do not @-prefix them
        // For GIF replies, reply target is shown in the name row — don't duplicate in body.
        if (!TextUtils.isEmpty(data.getReplyToName()) && !isGifCommentEarly
                && !looksLikeUserId(data.getReplyToName())) {
            displayComment = ensureAtMention(displayComment, data.getReplyToName());
        }
        final String commentText = keepAtBeforeName(displayComment);
        final String commentKey = !TextUtils.isEmpty(data.getCommentId())
                ? data.getCommentId()
                : ("pos_" + position);
        // Prefer API type/gif_url; keep URL-in-text fallback for older comments.
        String gifUrl = null;
        if (data.isGif() && !TextUtils.isEmpty(data.getGifUrl())) {
            gifUrl = data.getGifUrl();
        } else {
            gifUrl = extractGiphyUrl(commentText);
        }
        boolean isGifComment = data.isGif() || !TextUtils.isEmpty(gifUrl);
        if (isGifComment && !isGifCommentEarly) {
            bindUserNameWithReplyTarget(holder, senderName, data.getReplyToName(), true);
        }
        if (holder.imgCommentGif != null) {
            if (!TextUtils.isEmpty(gifUrl)) {
                holder.imgCommentGif.setVisibility(View.VISIBLE);
                int[] size = applyGifSize(holder.imgCommentGif, data.getWidth(), data.getHeight(), data.isReply());
                Glide.with(mContext)
                        .asGif()
                        .load(gifUrl)
                        .override(size[0], size[1])
                        .fitCenter()
                        .into(holder.imgCommentGif);
                // Hide empty/URL-only text when this is a GIF comment.
                String withoutUrl = !TextUtils.isEmpty(gifUrl)
                        ? commentText.replace(gifUrl, "").trim()
                        : commentText.trim();
                if (data.isGif() || TextUtils.isEmpty(withoutUrl)) {
                    holder.userComment.setVisibility(View.GONE);
                } else if (Boolean.TRUE.equals(showingTranslated.get(commentKey))
                        && translatedCache.containsKey(commentKey)) {
                    holder.userComment.setVisibility(View.VISIBLE);
                    bindCommentText(holder, data, translatedCache.get(commentKey), position);
                } else {
                    holder.userComment.setVisibility(View.VISIBLE);
                    bindCommentText(holder, data, withoutUrl, position);
                }
            } else {
                holder.imgCommentGif.setVisibility(View.GONE);
                holder.imgCommentGif.setImageDrawable(null);
                holder.userComment.setVisibility(View.VISIBLE);
                if (Boolean.TRUE.equals(showingTranslated.get(commentKey)) && translatedCache.containsKey(commentKey)) {
                    bindCommentText(holder, data, translatedCache.get(commentKey), position);
                } else {
                    bindCommentText(holder, data, commentText, position);
                }
            }
        } else if (Boolean.TRUE.equals(showingTranslated.get(commentKey)) && translatedCache.containsKey(commentKey)) {
            bindCommentText(holder, data, translatedCache.get(commentKey), position);
        } else {
            bindCommentText(holder, data, commentText, position);
        }
        if (holder.btnTranslateComment != null) {
            String translatableBody = stripBidiMarks(MENTION_PATTERN.matcher(commentText).replaceAll(" ")).trim();
            if (data.isGif()) {
                translatableBody = "";
            } else if (!TextUtils.isEmpty(gifUrl)) {
                translatableBody = stripBidiMarks(MENTION_PATTERN.matcher(
                        commentText.replace(gifUrl, " ")).replaceAll(" ")).trim();
            }
            holder.btnTranslateComment.setVisibility(
                    hasTranslatableLetters(translatableBody) ? View.VISIBLE : View.GONE);
        }

        boolean canDelete = data.getUserId() != null
                && (data.getUserId().equals(GetSet.getUserId()) || (publisherId != null && publisherId.equals(GetSet.getUserId())));
        holder.deleteIcon.setVisibility(canDelete ? View.VISIBLE : View.GONE);
        boolean isOwner = data.getUserId() != null && data.getUserId().equals(GetSet.getUserId());
        // GIF comments: no Edit / Copy (text actions don't apply)
        holder.btnEdit.setVisibility(isOwner && !isGifComment ? View.VISIBLE : View.GONE);
        if (holder.btnCopy != null) {
            holder.btnCopy.setVisibility(isGifComment ? View.GONE : View.VISIBLE);
        }

        holder.btnCommentLike.setImageResource(data.isLiked() ? R.drawable.ic_comment_like_fill : R.drawable.ic_comment_like);
        holder.btnCommentDislike.setImageResource(data.isDisliked() ? R.drawable.ic_comment_dislike_fill : R.drawable.ic_comment_dislike);
        bindCount(holder.txtCommentLikeCount, data.getLikeCountText());
        bindCount(holder.txtCommentDislikeCount, data.getDislikeCountText());

        bindMoreRepliesRow(holder, data);
        bindCommentReactions(holder, data, position);

        holder.btnCommentLike.setOnClickListener(v -> {
            if (!ensureLoggedIn()) return;
            toggleLike(data, position);
        });
        holder.btnCommentDislike.setOnClickListener(v -> {
            if (!ensureLoggedIn()) return;
            toggleDislike(data, position);
        });
        holder.btnReply.setOnClickListener(v -> clickListener.onItemClicked(data, position, "REPLY"));
        holder.btnEdit.setOnClickListener(v -> {
            if (isGifComment) return;
            clickListener.onItemClicked(data, position, "EDIT");
        });
        if (holder.btnCopy != null) {
            holder.btnCopy.setOnClickListener(v -> {
                if (isGifComment) return;
                copyComment(data.getComment());
            });
        }
        if (holder.btnTranslateComment != null) {
            holder.btnTranslateComment.setOnClickListener(v ->
                    translateOrToggleComment(holder, data, commentText, commentKey, position));
        }
        // Pin only on my videos; reactions available to any logged-in user via same long-press popup
        boolean canPin = !TextUtils.isEmpty(publisherId)
                && !TextUtils.isEmpty(GetSet.getUserId())
                && publisherId.equals(GetSet.getUserId())
                && !TextUtils.isEmpty(data.getCommentId());
        boolean canReact = !TextUtils.isEmpty(data.getCommentId());
        View.OnLongClickListener longPress = v -> {
            if (!ensureLoggedIn()) return true;
            showPinCommentDialog(data, position);
            return true;
        };
        if (canPin || canReact) {
            holder.userComment.setOnLongClickListener(longPress);
            holder.userComment.setLongClickable(true);
            if (holder.imgCommentGif != null) {
                holder.imgCommentGif.setOnLongClickListener(longPress);
                holder.imgCommentGif.setLongClickable(true);
            }
        } else {
            holder.userComment.setOnLongClickListener(null);
            holder.userComment.setLongClickable(false);
            if (holder.imgCommentGif != null) {
                holder.imgCommentGif.setOnLongClickListener(null);
                holder.imgCommentGif.setLongClickable(false);
            }
        }
        View.OnClickListener moreClick = v -> {
            VideoCommentResponse.Result parent = data.isReply() ? findParentComment(data) : data;
            if (parent == null) return;
            int shown = countVisibleReplies(parent);
            int total = Math.max(parent.getReplyCount(), shown);
            if (shown < total) {
                loadMoreReplies(parent);
            } else {
                collapseToPreview(parent);
            }
        };
        holder.btnViewReplies.setOnClickListener(moreClick);
        if (holder.moreRepliesLay != null) {
            holder.moreRepliesLay.setOnClickListener(moreClick);
        }
        holder.profileImage.setOnClickListener(v ->
                clickListener.onItemClicked(data.getUserId(), position, Constants.TAG_USERS));
        holder.profileImageNew.setOnClickListener(v ->
                clickListener.onItemClicked(data.getUserId(), position, Constants.TAG_USERS));
        holder.userName.setOnClickListener(v ->
                clickListener.onItemClicked(data.getUserId(), position, Constants.TAG_USERS));
    }

    /** GIF reply header: "sender ▶ @replyTo" (matches text-reply @mention UX). */
    private void bindUserNameWithReplyTarget(CommentViewHolder holder, String senderName,
                                            String replyToName, boolean showReplyInHeader) {
        if (holder == null || holder.userName == null) return;
        String name = senderName != null ? senderName : "";
        String replyName = !TextUtils.isEmpty(replyToName)
                ? (replyToName.startsWith("@") ? replyToName.substring(1).trim() : replyToName.trim())
                : "";
        if (!showReplyInHeader || TextUtils.isEmpty(replyName)) {
            holder.userName.setText(name);
            return;
        }
        String arrow = " ▶ ";
        String mention = "@" + replyName;
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append(name);
        int arrowStart = sb.length();
        sb.append(arrow);
        sb.setSpan(new ForegroundColorSpan(0xFF9A9A9A), arrowStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int mentionStart = sb.length();
        sb.append(mention);
        sb.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.colorPrimary)),
                mentionStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new StyleSpan(Typeface.BOLD), mentionStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.userName.setText(sb);
    }

    private String keepAtBeforeName(String comment) {
        if (TextUtils.isEmpty(comment) || !LocaleManager.isRtlLanguage(mContext)) return comment;
        return comment.replaceAll("@([^\\s@]+)", "\u2066@$1\u2069");
    }

    private String ensureAtMention(String comment, String rawName) {
        if (TextUtils.isEmpty(comment) || TextUtils.isEmpty(rawName)) return comment;
        String name = rawName.startsWith("@") ? rawName.substring(1).trim() : rawName.trim();
        if (TextUtils.isEmpty(name) || comment.contains("@" + name)) return comment;
        int index = comment.indexOf(name);
        if (index < 0) return comment;
        if (index > 0 && comment.charAt(index - 1) == '@') return comment;
        return comment.substring(0, index) + "@" + comment.substring(index);
    }

    /** API tagged_user values are mongo-style user ids. */
    private static boolean looksLikeUserId(@Nullable String value) {
        if (TextUtils.isEmpty(value)) return false;
        return value.matches("^[a-fA-F0-9]{20,}$");
    }

    private void addMentionTag(List<Pair<String, View.OnClickListener>> tagsList, String rawName,
                               @Nullable String profileId, int position) {
        if (TextUtils.isEmpty(rawName) || tagsList == null || clickListener == null) return;
        if (looksLikeUserId(rawName)) return; // never link "@6aded7eb..." as visible mention
        String name = rawName.startsWith("@") ? rawName.substring(1).trim() : rawName.trim();
        if (TextUtils.isEmpty(name)) return;
        String token = "@" + name;
        for (Pair<String, View.OnClickListener> existing : tagsList) {
            if (existing.first != null && token.equalsIgnoreCase(existing.first)) return;
        }
        final String id = !TextUtils.isEmpty(profileId) ? profileId.trim() : null;
        tagsList.add(Pair.create(token, v -> {
            if (!TextUtils.isEmpty(id)) {
                // Same path as avatar click → OthersProfile with profile_id
                clickListener.onItemClicked(id, position, Constants.TAG_USERS);
            } else {
                clickListener.onItemClicked(name, position, Constants.TAG_USER_NAME);
            }
        }));
    }

    private void addMentionTag(List<Pair<String, View.OnClickListener>> tagsList, String rawName, int position) {
        addMentionTag(tagsList, rawName, null, position);
    }

    private void bindCount(TextView view, String countText) {
        if (view == null) return;
        String value = countText == null ? "" : countText.trim();
        if (value.isEmpty() || "0".equals(value)) {
            view.setText("");
            view.setVisibility(View.GONE);
            return;
        }
        view.setVisibility(View.VISIBLE);
        view.setText(value);
    }

    private void copyComment(String comment) {
        if (TextUtils.isEmpty(comment)) return;
        ClipboardManager clipboard = (ClipboardManager) mContext.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("comment", comment));
            Toasty.info(mContext, mContext.getString(R.string.copy), Toasty.LENGTH_SHORT).show();
        }
    }

    private boolean isVideoOwner() {
        return !TextUtils.isEmpty(publisherId)
                && !TextUtils.isEmpty(GetSet.getUserId())
                && publisherId.equals(GetSet.getUserId());
    }

    /** True for my own comment / reply — hide Report & Block. */
    private boolean isOwnComment(VideoCommentResponse.Result data) {
        return data != null
                && !TextUtils.isEmpty(data.getUserId())
                && !TextUtils.isEmpty(GetSet.getUserId())
                && data.getUserId().equals(GetSet.getUserId());
    }

    private void showPinCommentDialog(VideoCommentResponse.Result data, int position) {
        if (data == null || TextUtils.isEmpty(data.getCommentId())) return;
        if (!ensureLoggedIn()) return;
        boolean canPin = isVideoOwner();
        boolean pinned = data.isPinned();
        boolean ownComment = isOwnComment(data);
        // Report: any video, others' comments only
        boolean showReport = !ownComment;
        // Block: same as Pin — only on my posted videos, and not my own comment
        boolean showBlock = canPin && !ownComment;

        // Separate layouts (not joined): pin card + reactions card with gap
        LinearLayout container = new LinearLayout(mContext);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        int gapPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10,
                mContext.getResources().getDisplayMetrics());

        final View pinRow;
        TextView txtAction = null;
        ImageView imgAction = null;
        if (canPin) {
            pinRow = LayoutInflater.from(mContext).inflate(R.layout.dialog_pin_comment, container, false);
            txtAction = pinRow.findViewById(R.id.txtPinCommentAction);
            imgAction = pinRow.findViewById(R.id.imgPinCommentAction);
            if (txtAction != null) {
                txtAction.setText(mContext.getString(pinned ? R.string.unpin_comment : R.string.pin_comment));
            }
            if (imgAction != null) {
                imgAction.setImageResource(R.drawable.ic_comment_pin);
                imgAction.setAlpha(pinned ? 0.45f : 1f);
            }
            // Width matched to reactions bar after measure (same perfect width)
            LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            container.addView(pinRow, pinLp);
        } else {
            pinRow = null;
        }

        final View reportRow;
        final boolean alreadyReported = data.isReported();
        if (showReport) {
            reportRow = LayoutInflater.from(mContext)
                    .inflate(R.layout.dialog_report_comment, container, false);
            TextView txtReportLabel = reportRow.findViewById(R.id.txtReportCommentAction);
            if (txtReportLabel != null) {
                // getcomment is_reported → Report vs Undo Report
                txtReportLabel.setText(mContext.getString(
                        alreadyReported ? R.string.unreported : R.string.report_comment));
            }
            LinearLayout.LayoutParams reportLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (canPin) {
                reportLp.topMargin = gapPx;
            }
            container.addView(reportRow, reportLp);
        } else {
            reportRow = null;
        }

        final View blockRow;
        if (showBlock) {
            blockRow = LayoutInflater.from(mContext)
                    .inflate(R.layout.dialog_block_comment, container, false);
            LinearLayout.LayoutParams blockLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blockLp.topMargin = gapPx;
            container.addView(blockRow, blockLp);
        } else {
            blockRow = null;
        }

        View reactionsView = LayoutInflater.from(mContext)
                .inflate(R.layout.dialog_comment_reactions, container, false);
        LinearLayout.LayoutParams reactLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (canPin || showReport || showBlock) {
            reactLp.topMargin = gapPx;
        }
        container.addView(reactionsView, reactLp);

        // Match action card widths to reactions lay width
        reactionsView.post(() -> {
            int reactWidth = reactionsView.getWidth();
            if (reactWidth <= 0) return;
            if (pinRow != null) {
                ViewGroup.LayoutParams lp = pinRow.getLayoutParams();
                lp.width = reactWidth;
                pinRow.setLayoutParams(lp);
            }
            if (reportRow != null) {
                ViewGroup.LayoutParams reportParams = reportRow.getLayoutParams();
                reportParams.width = reactWidth;
                reportRow.setLayoutParams(reportParams);
            }
            if (blockRow != null) {
                ViewGroup.LayoutParams blockParams = blockRow.getLayoutParams();
                blockParams.width = reactWidth;
                blockRow.setLayoutParams(blockParams);
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(mContext)
                .setView(container)
                .create();

        // Old pin flow unchanged — only on pin card
        if (canPin && pinRow != null) {
            View.OnClickListener pinClick = v -> {
                dialog.dismiss();
                togglePinComment(data, position);
            };
            pinRow.setOnClickListener(pinClick);
            if (txtAction != null) txtAction.setOnClickListener(pinClick);
            if (imgAction != null) imgAction.setOnClickListener(pinClick);
        }

        if (showReport && reportRow != null) {
            View.OnClickListener reportClick = v -> {
                dialog.dismiss();
                if (alreadyReported) {
                    // Undo report: same reportcomment API / params (toggle)
                    reportComment(data, "", "", true);
                } else {
                    showCommentReportSheet(data);
                }
            };
            reportRow.setOnClickListener(reportClick);
            View txtReport = reportRow.findViewById(R.id.txtReportCommentAction);
            View imgReport = reportRow.findViewById(R.id.imgReportCommentAction);
            if (txtReport != null) txtReport.setOnClickListener(reportClick);
            if (imgReport != null) imgReport.setOnClickListener(reportClick);
        }

        if (showBlock && blockRow != null) {
            View.OnClickListener blockClick = v -> {
                dialog.dismiss();
                blockComment(data);
            };
            blockRow.setOnClickListener(blockClick);
            View txtBlock = blockRow.findViewById(R.id.txtBlockCommentAction);
            View imgBlock = blockRow.findViewById(R.id.imgBlockCommentAction);
            if (txtBlock != null) txtBlock.setOnClickListener(blockClick);
            if (imgBlock != null) imgBlock.setOnClickListener(blockClick);
        }

        // Reactions on separate layout
        for (int i = 0; i < REACTION_EMOJIS.length && i < REACTION_EMOJI_IDS.length; i++) {
            final String emoji = REACTION_EMOJIS[i];
            TextView emojiView = reactionsView.findViewById(REACTION_EMOJI_IDS[i]);
            if (emojiView == null) continue;
            emojiView.setAlpha(1f);
            emojiView.setTextColor(0xFF000000);
            emojiView.setIncludeFontPadding(false);
            boolean isMine = !TextUtils.isEmpty(data.getMyReaction()) && emoji.equals(data.getMyReaction());
            emojiView.setScaleX(isMine ? 1.12f : 1f);
            emojiView.setScaleY(isMine ? 1.12f : 1f);
            emojiView.setOnClickListener(v -> {
                dialog.dismiss();
                reactToComment(data, position, emoji);
            });
        }

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    /** Render reaction chips under userComment from getcomment / reactcomment data. */
    private void bindCommentReactions(CommentViewHolder holder, VideoCommentResponse.Result data, int position) {
        if (holder.reactionsLay == null) return;
        holder.reactionsLay.removeAllViews();
        List<CommentReaction> reactions = data != null ? data.getReactions() : null;
        if (reactions == null || reactions.isEmpty()) {
            holder.reactionsLay.setVisibility(View.GONE);
            return;
        }
        holder.reactionsLay.setVisibility(View.VISIBLE);
        int padH = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8,
                mContext.getResources().getDisplayMetrics());
        int padV = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4,
                mContext.getResources().getDisplayMetrics());
        int gap = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6,
                mContext.getResources().getDisplayMetrics());
        String myReaction = data.getMyReaction();
        for (CommentReaction reaction : reactions) {
            if (reaction == null || TextUtils.isEmpty(reaction.getReaction()) || reaction.getCount() <= 0) {
                continue;
            }
            TextView chip = new TextView(mContext);
            chip.setText(reaction.getReaction() + " " + reaction.getCount());
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setPadding(padH, padV, padH, padV);
            boolean selected = !TextUtils.isEmpty(myReaction) && myReaction.equals(reaction.getReaction());
            chip.setBackgroundResource(selected
                    ? R.drawable.bg_comment_reaction_chip_selected
                    : R.drawable.bg_comment_reaction_chip);
            chip.setTextColor(0xFF333333);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(gap);
            chip.setLayoutParams(lp);
            final String emoji = reaction.getReaction();
            chip.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                if (!ensureLoggedIn()) return;
                CommentReactionsActivity.start(
                        mContext,
                        data.getCommentId(),
                        getVideoId,
                        emoji,
                        data.getReactionTotal(),
                        data.getReactions()
                );
            });
            holder.reactionsLay.addView(chip);
        }
        if (holder.reactionsLay.getChildCount() == 0) {
            holder.reactionsLay.setVisibility(View.GONE);
        }
    }

    /** POST /chats/reactcomment — same emoji again removes reaction. */
    private void reactToComment(VideoCommentResponse.Result data, int position, String emoji) {
        if (data == null || TextUtils.isEmpty(data.getCommentId()) || TextUtils.isEmpty(emoji)) return;
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", data.getCommentId());
        map.put("reaction", emoji);
        Timber.d("reactToComment params=%s", map);
        apiInterface.reactComment(map).enqueue(new Callback<CommentReactResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommentReactResponse> call,
                                   @NonNull Response<CommentReactResponse> response) {
                CommentReactResponse body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                    data.setMyReaction(body.getMyReaction());
                    data.setReactions(body.getReactions());
                    data.setReactionTotal(body.getReactionTotal());
                    int idx = position;
                    if (idx < 0 || idx >= commendList.size()
                            || commendList.get(idx) == null
                            || !data.getCommentId().equals(commendList.get(idx).getCommentId())) {
                        idx = findCommentIndexById(data.getCommentId());
                    }
                    if (idx >= 0) {
                        notifyItemChanged(idx);
                    }
                } else if (body != null && !TextUtils.isEmpty(body.getMessage())) {
                    Toasty.error(mContext, body.getMessage(), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CommentReactResponse> call, @NonNull Throwable t) {
                Timber.e(t, "reactToComment failed");
                Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            }
        });
    }

    private int findCommentIndexById(String commentId) {
        if (TextUtils.isEmpty(commentId) || commendList == null) return -1;
        for (int i = 0; i < commendList.size(); i++) {
            VideoCommentResponse.Result item = commendList.get(i);
            if (item != null && commentId.equals(item.getCommentId())) return i;
        }
        return -1;
    }

    private void togglePinComment(VideoCommentResponse.Result data, int position) {
        if (data == null || TextUtils.isEmpty(data.getCommentId())) return;
        if (!isVideoOwner()) return;
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        final boolean wasPinned = data.isPinned();
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", data.getCommentId());
        Call<Map<String, String>> call = wasPinned
                ? apiInterface.unpinComment(map)
                : apiInterface.pinComment(map);
        Timber.d("togglePinComment pinned=%s params=%s", wasPinned, map);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                Map<String, String> body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.get(Constants.TAG_STATUS))) {
                    // Refresh list from server so pin order / is_pinned updates immediately
                    refreshCommentsAndReplies("PINNED");
                } else if (body != null && body.get("message") != null) {
                    Toasty.error(mContext, body.get("message"), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                Timber.e(t, "togglePinComment failed");
                Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            }
        });
    }

    /** Open report reasons from appdefault `comment_reports`, then POST reportcomment. */
    private void showCommentReportSheet(VideoCommentResponse.Result data) {
        if (data == null || TextUtils.isEmpty(data.getCommentId())) return;
        if (!ensureLoggedIn()) return;

        List<Report> reasons = AdminData.commentReportList;
        if (reasons == null || reasons.isEmpty()) {
            Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            return;
        }

        View sheetView = LayoutInflater.from(mContext).inflate(R.layout.bottom_sheet_comment_report, null);
        final BottomSheetDialog reportDialog = new BottomSheetDialog(mContext, R.style.VideoCommentNewDialog);
        reportDialog.setContentView(sheetView);

        RecyclerView reportView = sheetView.findViewById(R.id.reportView);
        reportView.setLayoutManager(new LinearLayoutManager(mContext));
        reportView.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View item = LayoutInflater.from(mContext).inflate(R.layout.item_user_report, parent, false);
                return new RecyclerView.ViewHolder(item) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                final Report item = reasons.get(position);
                TextView txt = holder.itemView.findViewById(R.id.txtReport);
                View row = holder.itemView.findViewById(R.id.itemReportLay);
                String lang = LocaleManager.getLanguageCode(mContext);
                String label;
                if (lang != null && lang.toLowerCase().startsWith("ar")) {
                    label = item.getArabic_title();
                    if (TextUtils.isEmpty(label)) label = item.getArabic_name();
                    if (TextUtils.isEmpty(label)) label = item.getTitle();
                } else {
                    label = item.getTitle();
                    if (TextUtils.isEmpty(label)) label = item.getName();
                }
                final String reportTitle = label != null ? label : "";
                if (txt != null) txt.setText(reportTitle);
                if (row != null) {
                    row.setOnClickListener(v -> {
                        App.preventMultipleClick(v);
                        if (reportDialog.isShowing()) reportDialog.dismiss();
                        reportComment(data, item.getId(), reportTitle, false);
                    });
                }
            }

            @Override
            public int getItemCount() {
                return reasons.size();
            }
        });

        reportDialog.show();
    }

    /** POST chats/reportcomment — report or undo (same endpoint / params). */
    private void reportComment(VideoCommentResponse.Result data, String reportId, String reportTitle,
                               boolean isUnreport) {
        if (data == null || TextUtils.isEmpty(data.getCommentId())) return;
        if (!ensureLoggedIn()) return;
        // Report requires a reason id; undo uses same API with empty report_id (like video undo)
        if (!isUnreport && TextUtils.isEmpty(reportId)) {
            Timber.e("reportComment aborted: empty report_id title=%s", reportTitle);
            Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", data.getCommentId());
        map.put("report_id", reportId != null ? reportId : "");
        if (!isUnreport && !TextUtils.isEmpty(reportTitle)) {
            map.put("report", reportTitle);
        }

        showBlockProgress();
        Timber.tag(TAG).d("reportComment unreport=%s params=%s", isUnreport, map);
        apiInterface.reportComment(map).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                hideBlockProgress();
                Map<String, String> body = response.body();
                Timber.tag(TAG).d("reportComment code=%s body=%s error=%s",
                        response.code(),
                        body,
                        response.errorBody() != null ? "present" : "null");
                if (body != null && Constants.TAG_TRUE.equalsIgnoreCase(body.get(Constants.TAG_STATUS))) {
                    data.setReported(!isUnreport);
                    String msg = body.get("message");
                    String fallback = isUnreport
                            ? mContext.getString(R.string.undo_report_successfully)
                            : mContext.getString(R.string.reported_successfully);
                    Toasty.success(mContext,
                            !TextUtils.isEmpty(msg) ? msg : fallback,
                            Toasty.LENGTH_SHORT).show();
                } else if (body != null && body.get("message") != null) {
                    Toasty.error(mContext, body.get("message"), Toasty.LENGTH_SHORT).show();
                } else {
                    Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                hideBlockProgress();
                Timber.e(t, "reportComment failed");
                Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            }
        });
    }

    /** POST chats/blockcomment — video publisher / repost owner. Hides comment (deleted=1). */
    private void blockComment(VideoCommentResponse.Result data) {
        if (data == null || TextUtils.isEmpty(data.getCommentId())) return;
        if (!ensureLoggedIn()) return;
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        if (deleteInProgress) return;

        final String commentId = data.getCommentId();
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", commentId);

        deleteInProgress = true;
        showBlockProgress();
        Timber.d("blockComment params=%s", map);
        apiInterface.blockComment(map).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                hideBlockProgress();
                Map<String, String> body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.get(Constants.TAG_STATUS))) {
                    VideoCommentResponse.Result target = findByCommentId(commentId);
                    if (target != null) {
                        removeCommentLocally(target);
                    }
                    String count = null;
                    if (totalCommentCount >= 0) {
                        count = String.valueOf(totalCommentCount);
                    }
                    if (clickListener != null) {
                        clickListener.onItemClicked(count, getPosition, "DELETED");
                    }
                    String msg = body.get("message");
                    if (!TextUtils.isEmpty(msg)) {
                        Toasty.success(mContext, msg, Toasty.LENGTH_SHORT).show();
                    }
                    deleteInProgress = false;
                } else {
                    deleteInProgress = false;
                    if (body != null && body.get("message") != null) {
                        Toasty.error(mContext, body.get("message"), Toasty.LENGTH_SHORT).show();
                    } else {
                        Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                hideBlockProgress();
                deleteInProgress = false;
                Timber.e(t, "blockComment failed");
                Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            }
        });
    }

    private void showBlockProgress() {
        try {
            if (blockProgress == null) {
                blockProgress = new CustomProgressView(mContext);
            }
            if (!blockProgress.isShowing()) {
                blockProgress.show();
            }
        } catch (Exception e) {
            Timber.e(e, "showBlockProgress");
        }
    }

    private void hideBlockProgress() {
        try {
            if (blockProgress != null && blockProgress.isShowing()) {
                blockProgress.dismiss();
            }
        } catch (Exception e) {
            Timber.e(e, "hideBlockProgress");
        }
    }

    /** Reload getcomment, then getreplies for parents with replies (after pin/delete). */
    private void refreshCommentsAndReplies(String notifyType) {
        if (TextUtils.isEmpty(getVideoId)) {
            deleteInProgress = false;
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            deleteInProgress = false;
            return;
        }

        // Show SwipeRefresh while getcomment / getreplies reload
        if (clickListener != null) {
            clickListener.onItemClicked(null, getPosition, "REFRESH_START");
        }

        // Remember which parents were fully expanded so we can reload their replies
        final List<String> expandedParentIds = new ArrayList<>();
        for (VideoCommentResponse.Result item : commendList) {
            if (item != null && !item.isReply() && item.isRepliesExpanded()
                    && !TextUtils.isEmpty(item.getCommentId())) {
                expandedParentIds.add(item.getCommentId());
            }
        }

        Map<String, String> map = new HashMap<>();
        map.put(Constants.TAG_USER_ID, GetSet.getUserId() != null ? GetSet.getUserId() : "");
        map.put(Constants.TAG_VIDEO_ID, getVideoId);
        map.put(Constants.TAG_OFFSET, "0");
        map.put(Constants.TAG_LIMIT, "10");
        map.put("sort", commentSort != null ? commentSort : CommentFilterMenu.SORT_TOP);
        Timber.d("refreshCommentsAndReplies getcomment: %s notify=%s", map, notifyType);
        apiInterface.getVideoComments(map).enqueue(new Callback<VideoCommentResponse>() {
            @Override
            public void onResponse(@NonNull Call<VideoCommentResponse> call,
                                   @NonNull Response<VideoCommentResponse> response) {
                VideoCommentResponse body = response.body();
                if (body == null || !Constants.TAG_TRUE.equals(body.getStatus())) {
                    deleteInProgress = false;
                    if (clickListener != null) {
                        clickListener.onItemClicked(null, getPosition, "REFRESH_END");
                    }
                    return;
                }
                applyParentComments(body.getResult(), true);
                // applyParentComments already prefetches getreplies previews;
                // restore fully expanded parents with a full getreplies reload
                if (!expandedParentIds.isEmpty()) {
                    for (VideoCommentResponse.Result parent : new ArrayList<>(commendList)) {
                        if (parent == null || parent.isReply() || TextUtils.isEmpty(parent.getCommentId())) {
                            continue;
                        }
                        if (expandedParentIds.contains(parent.getCommentId())) {
                            loadReplies(parent);
                        }
                    }
                }
                deleteInProgress = false;
                if (clickListener != null) {
                    Object count = body.getCommentcount();
                    String type = !TextUtils.isEmpty(notifyType) ? notifyType : "PINNED";
                    clickListener.onItemClicked(count != null ? String.valueOf(count) : null, getPosition, type);
                }
            }

            @Override
            public void onFailure(@NonNull Call<VideoCommentResponse> call, @NonNull Throwable t) {
                Timber.e(t, "refreshCommentsAndReplies getcomment failed");
                deleteInProgress = false;
                if (clickListener != null) {
                    clickListener.onItemClicked(null, getPosition, "REFRESH_END");
                }
            }
        });
    }

    private void bindCommentText(CommentViewHolder holder, VideoCommentResponse.Result data,
                                 String displayComment, int position) {
        holder.userComment.setText(displayComment);
        applyCommentDirection(holder.userComment);

        final List<Pair<String, View.OnClickListener>> tagsList = new ArrayList<>();
        // API tagged_user = user ids paired in order with @names in comment text
        List<String> taggedIds = data.getTaggedUser() != null
                ? new ArrayList<>(data.getTaggedUser()) : new ArrayList<>();
        String replyName = data.getReplyToName();
        if (!TextUtils.isEmpty(replyName) && replyName.startsWith("@")) {
            replyName = replyName.substring(1).trim();
        }
        Matcher mentionMatcher = Pattern.compile("@([^\\s@]+)").matcher(displayComment);
        int tagIdx = 0;
        while (mentionMatcher.find()) {
            String mentionName = mentionMatcher.group(1);
            if (looksLikeUserId(mentionName)) continue;
            String profileId = null;
            if (!TextUtils.isEmpty(replyName) && mentionName.equalsIgnoreCase(replyName)
                    && !TextUtils.isEmpty(data.getReplyToUserId())) {
                profileId = data.getReplyToUserId();
            } else if (tagIdx < taggedIds.size()) {
                profileId = taggedIds.get(tagIdx++);
            }
            addMentionTag(tagsList, mentionName, profileId, position);
        }
        if (tagsList.size() > 0) {
            holder.userComment.makeLinks(tagsList);
        }
        // Re-apply after spannable links so direction stays app-language based
        applyCommentDirection(holder.userComment);
    }

    private void translateOrToggleComment(CommentViewHolder holder, VideoCommentResponse.Result data,
                                         String displayComment, String commentKey, int position) {
        if (TextUtils.isEmpty(commentKey) || holder.userComment == null) return;

        if (Boolean.TRUE.equals(showingTranslated.get(commentKey))) {
            showingTranslated.put(commentKey, false);
            bindCommentText(holder, data, displayComment, position);
            return;
        }

        String cached = translatedCache.get(commentKey);
        if (!TextUtils.isEmpty(cached)) {
            showingTranslated.put(commentKey, true);
            bindCommentText(holder, data, cached, position);
            return;
        }

        final String original = stripBidiMarks(
                !TextUtils.isEmpty(displayComment) ? displayComment : data.getComment());
        if (TextUtils.isEmpty(original)) return;

        List<String> mentions = new ArrayList<>();
        String masked = maskMentions(original, mentions);
        String translatable = stripBidiMarks(MENTION_PATTERN.matcher(original).replaceAll(" ")).trim();

        if (holder.btnTranslateComment != null) {
            holder.btnTranslateComment.setEnabled(false);
        }

        if (!hasTranslatableLetters(translatable)) {
            if (holder.btnTranslateComment != null) {
                holder.btnTranslateComment.setEnabled(true);
            }
            return;
        }

        String targetLang = containsArabic(translatable) ? "en" : "ar";
        TranslateUtil.translateText(masked, targetLang, (translated, sourceText, detectedLang) -> {
            if (holder.userComment == null) return;
            holder.userComment.post(() -> {
                if (holder.btnTranslateComment != null) {
                    holder.btnTranslateComment.setEnabled(true);
                }
                if (TextUtils.isEmpty(translated)) {
                    Toasty.error(mContext, mContext.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
                    return;
                }
                final String restored = keepAtBeforeName(restoreMentions(translated, mentions));
                if (TextUtils.isEmpty(restored) || restored.equals(original) || restored.equals(displayComment)) {
                    return;
                }
                translatedCache.put(commentKey, restored);
                showingTranslated.put(commentKey, true);
                bindCommentText(holder, data, restored, position);
            });
        });
    }

    private String maskMentions(String text, List<String> mentions) {
        if (TextUtils.isEmpty(text)) return "";
        Matcher matcher = MENTION_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String mention = stripBidiMarks(matcher.group());
            mentions.add(mention);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(" «U" + (mentions.size() - 1) + "» "));
        }
        matcher.appendTail(sb);
        return sb.toString().trim();
    }

    private String restoreMentions(String text, List<String> mentions) {
        if (TextUtils.isEmpty(text) || mentions == null || mentions.isEmpty()) {
            return text;
        }
        String result = text;
        for (int i = 0; i < mentions.size(); i++) {
            String mention = mentions.get(i);
            String[] tokens = {
                    "«U" + i + "»",
                    "« U" + i + " »",
                    "<<U" + i + ">>",
                    "<U" + i + ">"
            };
            boolean replaced = false;
            for (String token : tokens) {
                if (result.contains(token)) {
                    result = result.replace(token, mention);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                result = mention + " " + result;
            }
        }
        return result.replaceAll("\\s+", " ").trim();
    }

    private String stripBidiMarks(String text) {
        if (TextUtils.isEmpty(text)) return text;
        return text.replace("\u2066", "").replace("\u2069", "").replace("\u200E", "").replace("\u200F", "");
    }

    private boolean hasTranslatableLetters(String text) {
        if (TextUtils.isEmpty(text)) return false;
        for (int i = 0; i < text.length(); ) {
            int cp = Character.codePointAt(text, i);
            if (Character.isLetter(cp)) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    /** Align by app language only — ignore comment text language (EN/AR/mixed). */
    private void applyCommentDirection(TextView view) {
        if (view == null) return;
        boolean rtl = LocaleManager.isRtlLanguage(mContext);
        int layoutDir = rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
        view.setLayoutDirection(layoutDir);
        view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        view.setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        view.setGravity(android.view.Gravity.START);
    }

    private boolean containsArabic(String text) {
        if (TextUtils.isEmpty(text)) return false;
        for (int i = 0; i < text.length(); ) {
            int cp = Character.codePointAt(text, i);
            if (cp >= 0x0600 && cp <= 0x06FF) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    private boolean ensureLoggedIn() {
        if (Constants.Login_method.equals("skip") || TextUtils.isEmpty(GetSet.getUserId())) {
            clickListener.onItemClicked(null, getPosition, "LOGIN");
            return false;
        }
        return true;
    }

    private void toggleLike(VideoCommentResponse.Result data, int position) {
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", data.getCommentId());
        apiInterface.likeComment(map).enqueue(new Callback<CommentActionResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommentActionResponse> call, @NonNull Response<CommentActionResponse> response) {
                CommentActionResponse body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                    data.setLiked(body.isLiked());
                    data.setDisliked(body.isDisliked());
                    data.setLikeCount(body.getLikeCountText());
                    data.setDislikeCount(body.getDislikeCountText());
                    notifyItemChanged(position);
                } else if (body != null && !TextUtils.isEmpty(body.getMessage())) {
                    Toasty.error(mContext, body.getMessage(), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                Timber.e(t);
            }
        });
    }

    private void toggleDislike(VideoCommentResponse.Result data, int position) {
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", data.getCommentId());
        apiInterface.dislikeComment(map).enqueue(new Callback<CommentActionResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommentActionResponse> call, @NonNull Response<CommentActionResponse> response) {
                CommentActionResponse body = response.body();
                if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                    data.setLiked(body.isLiked());
                    data.setDisliked(body.isDisliked());
                    data.setLikeCount(body.getLikeCountText());
                    data.setDislikeCount(body.getDislikeCountText());
                    notifyItemChanged(position);
                } else if (body != null && !TextUtils.isEmpty(body.getMessage())) {
                    Toasty.error(mContext, body.getMessage(), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                Timber.e(t);
            }
        });
    }

    public void applyParentComments(List<VideoCommentResponse.Result> comments, boolean replace) {
        if (replace) {
            commendList.clear();
            pendingPreviewFetches = 0;
            waitingForPreview = true;
        }
        if (comments != null) {
            for (VideoCommentResponse.Result item : comments) {
                if (item == null || item.isReply()) continue;
                item.setPreviewLoaded(false);
                item.setRepliesExpanded(false);
                item.setRepliesLoading(false);
                commendList.add(item);
            }
        }
        notifyDataSetChanged();
        prefetchPreviewReplies();
        if (replace && pendingPreviewFetches == 0) {
            notifyCommentsReady();
        }
    }

    public void prefetchPreviewReplies() {
        if (commendList == null || commendList.isEmpty()) return;
        removeUnloadedReplies();
        List<VideoCommentResponse.Result> parents = new ArrayList<>();
        for (VideoCommentResponse.Result item : new ArrayList<>(commendList)) {
            if (item != null && !item.isReply() && !"0".equals(item.getReplyCountText())
                    && !item.isRepliesLoading() && !item.isPreviewLoaded()
                    && countVisibleReplies(item) == 0) {
                parents.add(item);
            }
        }
        for (VideoCommentResponse.Result parent : parents) {
            fetchReplies(parent, 0, PREVIEW_REPLY_LIMIT, false, true);
        }
    }

    private void removeUnloadedReplies() {
        Iterator<VideoCommentResponse.Result> iterator = commendList.iterator();
        boolean changed = false;
        while (iterator.hasNext()) {
            VideoCommentResponse.Result item = iterator.next();
            if (item != null && item.isReply()) {
                VideoCommentResponse.Result parent = findParentComment(item);
                if (parent == null || !parent.isPreviewLoaded()) {
                    iterator.remove();
                    changed = true;
                }
            }
        }
        if (changed) {
            notifyDataSetChanged();
        }
    }

    public void loadReplies(VideoCommentResponse.Result parent) {
        if (parent == null) return;
        fetchReplies(parent, 0, Math.max(parent.getReplyCount(), PREVIEW_REPLY_LIMIT), true, true);
    }

    public void loadMoreReplies(VideoCommentResponse.Result parent) {
        if (parent == null) return;
        int shown = countVisibleReplies(parent);
        int remaining = Math.max(parent.getReplyCount() - shown, 10);
        fetchReplies(parent, shown, remaining, true, false);
    }

    public void collapseToPreview(VideoCommentResponse.Result parent) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId())) return;
        int kept = 0;
        Iterator<VideoCommentResponse.Result> iterator = commendList.iterator();
        while (iterator.hasNext()) {
            VideoCommentResponse.Result item = iterator.next();
            if (parent.getCommentId().equals(item.getParentId())) {
                if (kept < PREVIEW_REPLY_LIMIT) {
                    kept++;
                } else {
                    iterator.remove();
                }
            }
        }
        parent.setRepliesExpanded(false);
        parent.setPreviewLoaded(kept > 0);
        notifyDataSetChanged();
    }

    public void collapseReplies(VideoCommentResponse.Result parent) {
        removeReplies(parent);
        if (parent != null) {
            parent.setRepliesExpanded(false);
            parent.setPreviewLoaded(false);
        }
        notifyDataSetChanged();
    }

    private void fetchReplies(VideoCommentResponse.Result parent, int offset, int limit,
                              boolean expandAll, boolean replaceExisting) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId()) || parent.isRepliesLoading()) {
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mContext, mContext.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        parent.setRepliesLoading(true);
        if (waitingForPreview) {
            pendingPreviewFetches++;
        }
        Map<String, String> map = new HashMap<>();
        map.put("comment_id", parent.getCommentId());
        map.put("user_id", GetSet.getUserId() != null ? GetSet.getUserId() : "");
        map.put("offset", String.valueOf(Math.max(offset, 0)));
        map.put("limit", String.valueOf(Math.max(limit, PREVIEW_REPLY_LIMIT)));
        map.put("sort", commentSort != null ? commentSort : CommentFilterMenu.SORT_TOP);
        apiInterface.getCommentReplies(map).enqueue(new Callback<VideoCommentResponse>() {
            @Override
            public void onResponse(@NonNull Call<VideoCommentResponse> call, @NonNull Response<VideoCommentResponse> response) {
                parent.setRepliesLoading(false);
                VideoCommentResponse body = response.body();
                if (body == null || !Constants.TAG_TRUE.equals(body.getStatus()) || body.getResult() == null) {
                    onPreviewFetchFinished();
                    return;
                }
                int parentIndex = commendList.indexOf(parent);
                if (parentIndex < 0) {
                    onPreviewFetchFinished();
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
                    if (TextUtils.isEmpty(reply.getComment()) && TextUtils.isEmpty(reply.getName())) {
                        continue;
                    }
                    if (TextUtils.isEmpty(reply.getParentId())) {
                        reply.setParentId(parent.getCommentId());
                    }
                    fetched.add(reply);
                }
                if (fetched.isEmpty()) {
                    onPreviewFetchFinished();
                    return;
                }
                if (!expandAll && fetched.size() > PREVIEW_REPLY_LIMIT) {
                    fetched = new ArrayList<>(fetched.subList(0, PREVIEW_REPLY_LIMIT));
                }
                if (replaceExisting) {
                    removeReplies(parent);
                    parentIndex = commendList.indexOf(parent);
                    if (parentIndex < 0) {
                        onPreviewFetchFinished();
                        return;
                    }
                    commendList.addAll(parentIndex + 1, fetched);
                } else {
                    List<VideoCommentResponse.Result> toAdd = new ArrayList<>();
                    for (VideoCommentResponse.Result reply : fetched) {
                        if (!containsComment(reply.getCommentId())) {
                            toAdd.add(reply);
                        }
                    }
                    int insertAt = parentIndex + 1 + countVisibleReplies(parent);
                    commendList.addAll(insertAt, toAdd);
                }
                int visible = countVisibleReplies(parent);
                parent.setPreviewLoaded(visible > 0);
                parent.setRepliesExpanded(expandAll && visible >= parent.getReplyCount());
                notifyDataSetChanged();
                onPreviewFetchFinished();
            }

            @Override
            public void onFailure(@NonNull Call<VideoCommentResponse> call, @NonNull Throwable t) {
                parent.setRepliesLoading(false);
                Timber.e(t);
                onPreviewFetchFinished();
            }
        });
    }

    private void onPreviewFetchFinished() {
        if (pendingPreviewFetches > 0) {
            pendingPreviewFetches--;
        }
        if (waitingForPreview && pendingPreviewFetches == 0) {
            notifyCommentsReady();
        }
    }

    private void notifyCommentsReady() {
        waitingForPreview = false;
        pendingPreviewFetches = 0;
        if (commentsReadyListener != null) {
            commentsReadyListener.onCommentsReady(getParentCount() > 0);
        }
    }

    private void removeReplies(VideoCommentResponse.Result parent) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId())) return;
        Iterator<VideoCommentResponse.Result> iterator = commendList.iterator();
        while (iterator.hasNext()) {
            VideoCommentResponse.Result item = iterator.next();
            if (parent.getCommentId().equals(item.getParentId())) {
                iterator.remove();
            }
        }
    }

    /**
     * Remove deleted comment (and its replies if parent) from the list immediately.
     * @return how many comments were removed from the total count (parent + replies)
     */
    private int removeCommentLocally(VideoCommentResponse.Result target) {
        if (target == null || TextUtils.isEmpty(target.getCommentId())) return 0;
        int removedFromTotal;
        if (target.isReply()) {
            removedFromTotal = 1;
            VideoCommentResponse.Result parent = findParentComment(target);
            commendList.remove(target);
            if (parent != null) {
                int remaining = Math.max(0, parent.getReplyCount() - 1);
                parent.setReplyCount(remaining);
                parent.setPreviewLoaded(countVisibleReplies(parent) > 0);
            }
        } else {
            int replyTotal = Math.max(target.getReplyCount(), countVisibleReplies(target));
            removedFromTotal = 1 + Math.max(0, replyTotal);
            removeReplies(target);
            commendList.remove(target);
        }
        if (totalCommentCount >= 0) {
            totalCommentCount = Math.max(0, totalCommentCount - removedFromTotal);
        }
        notifyDataSetChanged();
        if (commentsReadyListener != null) {
            commentsReadyListener.onCommentsReady(getParentCount() > 0);
        }
        return removedFromTotal;
    }

    private int countVisibleReplies(VideoCommentResponse.Result parent) {
        if (parent == null || TextUtils.isEmpty(parent.getCommentId()) || parent.isReply()) {
            return 0;
        }
        int count = 0;
        for (VideoCommentResponse.Result item : commendList) {
            if (item != null && parent.getCommentId().equals(item.getParentId())) {
                count++;
            }
        }
        return count;
    }

    private void bindMoreRepliesRow(CommentViewHolder holder, VideoCommentResponse.Result data) {
        if (holder.moreRepliesLay == null || holder.btnViewReplies == null) return;
        holder.moreRepliesLay.setVisibility(View.GONE);
        if (data == null || !data.isReply() || !isLastVisibleReply(data)) return;
        VideoCommentResponse.Result parent = findParentComment(data);
        if (parent == null) return;
        int visible = countVisibleReplies(parent);
        int total = Math.max(parent.getReplyCount(), visible);
        if (total <= PREVIEW_REPLY_LIMIT) return;
        holder.moreRepliesLay.setVisibility(View.VISIBLE);
        holder.btnViewReplies.setText(visible < total
                ? mContext.getString(R.string.more)
                : mContext.getString(R.string.hide_replies));
    }

    private VideoCommentResponse.Result findParentComment(VideoCommentResponse.Result reply) {
        if (reply == null || TextUtils.isEmpty(reply.getParentId())) return null;
        return findByCommentId(reply.getParentId());
    }

    private boolean isLastVisibleReply(VideoCommentResponse.Result reply) {
        if (reply == null || TextUtils.isEmpty(reply.getParentId()) || TextUtils.isEmpty(reply.getCommentId())) {
            return false;
        }
        VideoCommentResponse.Result last = null;
        for (VideoCommentResponse.Result item : commendList) {
            if (item != null && reply.getParentId().equals(item.getParentId())) {
                last = item;
            }
        }
        return last != null && reply.getCommentId().equals(last.getCommentId());
    }

    private boolean containsComment(String commentId) {
        if (TextUtils.isEmpty(commentId)) return false;
        for (VideoCommentResponse.Result item : commendList) {
            if (item != null && commentId.equals(item.getCommentId())) return true;
        }
        return false;
    }

    public int getParentCount() {
        int count = 0;
        for (VideoCommentResponse.Result item : commendList) {
            if (item != null && !item.isReply()) count++;
        }
        return count;
    }

    public VideoCommentResponse.Result findByCommentId(String commentId) {
        if (TextUtils.isEmpty(commentId)) return null;
        for (VideoCommentResponse.Result item : commendList) {
            if (item != null && commentId.equals(item.getCommentId())) return item;
        }
        return null;
    }

    private String formatCommentPostedTime(String postedTime) {
        if (TextUtils.isEmpty(postedTime) || "null".equalsIgnoreCase(postedTime.trim())) {
            return mContext.getString(R.string.now_label);
        }
        long millis = AppUtils.utcToMillis(postedTime.trim());
        if (millis <= 0) {
            return mContext.getString(R.string.now_label);
        }
        // Fresh / slightly-future (clock skew) → "Just now"
        if (System.currentTimeMillis() - millis < 60_000L) {
            return mContext.getString(R.string.now_label);
        }
        String ago = timeAgo.timeAgo(millis);
        return TextUtils.isEmpty(ago) ? mContext.getString(R.string.now_label) : ago;
    }

    private VideoCommentResponse.Result getItem(int position) {
        if (TextUtils.isEmpty(searchQuery)) {
            if (position < 0 || position >= commendList.size()) return null;
            return commendList.get(position);
        }
        int visible = 0;
        for (VideoCommentResponse.Result item : commendList) {
            if (matchesSearch(item)) {
                if (visible == position) return item;
                visible++;
            }
        }
        return null;
    }

    @Override
    public int getItemCount() {
        if (TextUtils.isEmpty(searchQuery)) return commendList.size();
        int count = 0;
        for (VideoCommentResponse.Result item : commendList) {
            if (matchesSearch(item)) count++;
        }
        return count;
    }

    public void setSearchQuery(String query) {
        searchQuery = query == null ? "" : query.trim();
        notifyDataSetChanged();
    }

    private boolean matchesSearch(VideoCommentResponse.Result item) {
        if (item == null) return false;
        String q = searchQuery.toLowerCase();
        String name = item.getName() != null ? item.getName().toLowerCase() : "";
        String comment = item.getComment() != null ? item.getComment().toLowerCase() : "";
        return name.contains(q) || comment.contains(q);
    }

    /** Pull first giphy media URL from comment text, if present. */
    private String extractGiphyUrl(String comment) {
        if (TextUtils.isEmpty(comment)) return null;
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(https?://(?:media\\d*\\.)?giphy\\.com/\\S+)", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(comment);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * Size GIF from API width/height ratio, scaled to fill the comment content column.
     * Small API sizes are scaled up; large ones scaled down. Max height capped.
     * @return int[]{widthPx, heightPx} for Glide.override
     */
    private int[] applyGifSize(ImageView imageView, Integer apiWidth, Integer apiHeight, boolean isReply) {
        float density = mContext.getResources().getDisplayMetrics().density;
        int screenW = mContext.getResources().getDisplayMetrics().widthPixels;

        // avatar 36 + gap 12 + side padding ~16; replies add 36dp indent
        float chromeDp = 36f + 12f + 16f + (isReply ? 36f : 0f);
        int maxW = Math.max(1, screenW - (int) (chromeDp * density));
        int maxH = (int) (220f * density);
        int minW = (int) (140f * density);

        int srcW = apiWidth != null && apiWidth > 0 ? apiWidth : 0;
        int srcH = apiHeight != null && apiHeight > 0 ? apiHeight : 0;
        float ratio = (srcW > 0 && srcH > 0) ? ((float) srcH / (float) srcW) : 0.75f;

        // Fill comment column width (consistent size for parent + reply)
        int targetW = Math.max(minW, maxW);
        int targetH = Math.max(1, Math.round(targetW * ratio));
        if (targetH > maxH) {
            targetH = maxH;
            targetW = Math.max(minW, Math.round(targetH / ratio));
        }

        if (imageView != null) {
            ViewGroup.LayoutParams lp = imageView.getLayoutParams();
            if (lp != null) {
                lp.width = targetW;
                lp.height = targetH;
                imageView.setLayoutParams(lp);
            }
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setAdjustViewBounds(true);
        }
        return new int[]{targetW, targetH};
    }

    public class CommentViewHolder extends RecyclerView.ViewHolder {

        RoundedImageView profileImage;
        ImageView deleteIcon;
        ImageView btnCommentLike;
        ImageView btnCommentDislike;
        ImageView imgCommentGif;
        TextView userName;
        TextView txtCreatorDot;
        TextView txtCreator;
        ImageView imgCommentPinned;
        TextView messageDateandTime;
        TextView btnReply;
        TextView btnEdit;
        TextView btnCopy;
        ImageView btnTranslateComment;
        TextView btnViewReplies;
        View moreRepliesLay;
        TextView txtCommentLikeCount;
        TextView txtCommentDislikeCount;
        TextView txtEdited;
        CustomSpannableTextView userComment;
        LinearLayout reactionsLay;
        ShapeableImageView profileImageNew;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);

            profileImage = itemView.findViewById(R.id.profileImage);
            profileImageNew = itemView.findViewById(R.id.profileImageNew);
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
            btnCommentLike = itemView.findViewById(R.id.btnCommentLike);
            btnCommentDislike = itemView.findViewById(R.id.btnCommentDislike);
            txtCommentLikeCount = itemView.findViewById(R.id.txtCommentLikeCount);
            txtCommentDislikeCount = itemView.findViewById(R.id.txtCommentDislikeCount);
            txtEdited = itemView.findViewById(R.id.txtEdited);
            userName = itemView.findViewById(R.id.userName);
            txtCreatorDot = itemView.findViewById(R.id.txtCreatorDot);
            txtCreator = itemView.findViewById(R.id.txtCreator);
            imgCommentPinned = itemView.findViewById(R.id.imgCommentPinned);
            userComment = itemView.findViewById(R.id.userComment);
            reactionsLay = itemView.findViewById(R.id.reactionsLay);
            imgCommentGif = itemView.findViewById(R.id.imgCommentGif);
            messageDateandTime = itemView.findViewById(R.id.messageDateandTime);
            btnReply = itemView.findViewById(R.id.btnReply);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnCopy = itemView.findViewById(R.id.btncopy);
            btnTranslateComment = itemView.findViewById(R.id.btnTranslateComment);
            moreRepliesLay = itemView.findViewById(R.id.moreRepliesLay);
            btnViewReplies = itemView.findViewById(R.id.btnViewReplies);

            deleteIcon.setOnClickListener(v -> {
                App.preventMultipleClick(deleteIcon);
                if (!ensureLoggedIn()) return;
                // Wait until previous delete finishes (avoids wrong comment_id race)
                if (deleteInProgress) return;
                if (NetworkReceiver.isConnected()) {
                    VideoCommentResponse.Result deleteItem = getItem(getBindingAdapterPosition());
                    if (deleteItem == null || TextUtils.isEmpty(deleteItem.getCommentId())) return;

                    final String commentId = deleteItem.getCommentId();
                    Map<String, String> map = new HashMap<>();
                    map.put("user_id", GetSet.getUserId());
                    map.put("video_id", getVideoId);
                    map.put("comment_id", commentId);

                    deleteInProgress = true;
                    Timber.d("delete Comments: params %s", map);
                    Call<Map<String, String>> call3 = apiInterface.deleteComment(map);
                    call3.enqueue(new Callback<Map<String, String>>() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onResponse(@NonNull Call<Map<String, String>> call, @NonNull Response<Map<String, String>> response) {
                            try {
                                Map<String, String> data = response.body();
                                Timber.d("delete onResponse: %s", new Gson().toJson(response.body()));
                                if (data != null && Constants.TAG_TRUE.equals(data.get(Constants.TAG_STATUS))) {
                                    // Remove row locally (no full-list refresh — avoids id race)
                                    VideoCommentResponse.Result target = findByCommentId(commentId);
                                    if (target != null) {
                                        removeCommentLocally(target);
                                    }
                                    String count = data.get("commentcount");
                                    if (TextUtils.isEmpty(count)) {
                                        count = data.get("comment_count");
                                    }
                                    if (TextUtils.isEmpty(count) && totalCommentCount >= 0) {
                                        count = String.valueOf(totalCommentCount);
                                    }
                                    if (!TextUtils.isEmpty(count)) {
                                        try {
                                            setTotalCommentCount(Integer.parseInt(count.trim()));
                                        } catch (NumberFormatException ignored) {
                                        }
                                    }
                                    if (clickListener != null) {
                                        clickListener.onItemClicked(count, getPosition, "DELETED");
                                    }
                                    deleteInProgress = false;
                                } else {
                                    deleteInProgress = false;
                                    if (data != null && data.get("message") != null) {
                                        Toasty.error(mContext, data.get("message"), Toasty.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (Exception e) {
                                deleteInProgress = false;
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, String>> call, Throwable t) {
                            deleteInProgress = false;
                            call.cancel();
                            Timber.d("onFailure: %s", "response- failure");
                        }
                    });

                } else {
                    Toasty.error(mContext, mContext.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
                }
            });
        }
    }

    public void replaceComments(List<VideoCommentResponse.Result> newComments) {
        applyParentComments(newComments, true);
    }

    public void addComments(List<VideoCommentResponse.Result> more) {
        applyParentComments(more, false);
    }
}
