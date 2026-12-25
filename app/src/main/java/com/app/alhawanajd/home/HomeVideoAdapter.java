package com.app.alhawanajd.home;


import static android.view.View.GONE;
import static android.view.View.VISIBLE;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.BidiFormatter;
import android.text.InputType;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Html;
import android.text.Layout;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.emoji2.emojipicker.EmojiPickerView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.airbnb.lottie.LottieAnimationView;
import com.app.Zego.activity.StartLiveActivity;
import com.app.Zego.internal.sdk.ZEGOSDKManager;
import com.app.Zego.internal.sdk.basic.ZEGOSDKCallBack;

import com.app.alhawanajd.ConvertGiftActivity;
import com.app.alhawanajd.GemsStoreActivity;
import com.app.alhawanajd.RepostUsersAdapter;
import com.app.alhawanajd.home.eventbus.ExpandableTextView;
import com.app.alhawanajd.home.eventbus.SpeedChangeEndEvent;
import com.app.alhawanajd.home.eventbus.SpeedChangeStartEvent;
import com.app.alhawanajd.home.eventbus.VideoZoomEvent;
import com.app.helper.LocaleManager;
import com.app.helper.callback.AdapterSpeedChanger;
import com.app.model.RepostListResponse;
import com.app.model.RepostResponse;
import com.app.utils.TranslateUtil;
import com.app.utils.api.CommonApi;
import android.graphics.drawable.Drawable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textview.MaterialTextView;
import com.google.common.base.CharMatcher;
import com.google.gson.Gson;


import com.hendraanggrian.appcompat.socialview.widget.SocialAutoCompleteTextView;
import com.app.alhawanajd.R;
//import com.app.addon.livestream.StreamListActivity;
import com.app.data.model.Mention2;
import com.app.data.model.Tagged;
import com.app.db.DBHelper;
import com.app.alhawanajd.App;
import com.app.alhawanajd.LoginActivity;
import com.app.alhawanajd.MainActivity;
import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.VideoListActivity;
import com.app.alhawanajd.home.eventbus.FollowingUpdateGiftMessageCount;
import com.app.alhawanajd.home.eventbus.ForYouVideoLike;
import com.app.alhawanajd.profile.MyProfileActivity;
import com.app.alhawanajd.profile.OthersProfileActivity;
import com.app.helper.LinkEllipseTextView;
import com.app.helper.MySpannable;
import com.app.helper.NetworkReceiver;
import com.app.helper.OnVerticalScrollListener;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.helper.callback.NetworkResultCallback;

import com.app.model.FollowRequest;
import com.app.model.GetSet;
import com.app.model.Gift;
import com.app.model.HomeResponse;
import com.app.model.MusicListResponse;
import com.app.model.ProfileRequest;
import com.app.model.ProfileResponse;
import com.app.model.FollowersResponse;
import com.app.model.UserList;

import com.app.model.CommentActionResponse;
import com.app.model.VideoCommentResponse;
import com.app.utils.AdminData;
import com.app.utils.Constants;
import com.app.utils.DevicePref;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import es.dmoral.toasty.Toasty;
import me.relex.circleindicator.CircleIndicator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class HomeVideoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements AdapterItemClickListener, AdapterSpeedChanger {

    private boolean globalAssetsVisible = true;
    /**
     * When true (Picture-in-Picture), never show like / comment / profile / caption chrome
     * — including photo posts that otherwise re-show overlays after slideshow bind.
     */
    private static volatile boolean pipChromeHidden = false;

    public static void setPipChromeHidden(boolean hidden) {
        pipChromeHidden = hidden;
    }

    public static boolean isPipChromeHidden() {
        return pipChromeHidden;
    }

    /** Respect PiP: never force-show social overlays while chrome is hidden. */
    public static void setSocialOverlayVisibility(View view, boolean wantVisible) {
        if (view == null) return;
        view.setVisibility((wantVisible && !pipChromeHidden) ? View.VISIBLE : View.GONE);
    }
    private final String TAG = HomeVideoAdapter.class.getSimpleName();
    FragmentActivity mActivity;
    private final int VIEW_TYPE_NORMAL = 0;
    private final int VIEW_TYPE_LOADING = 1;
    private ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
    private final static int MAX_LINES_COLLAPSED = 3;
    private final boolean INITIAL_IS_COLLAPSED = true;
    private boolean isCollapsed = INITIAL_IS_COLLAPSED;
    private boolean longpress = false;
    private ProfileResponse profile;
    String block_status;
    private VideoAdapterListener adapterListener;
    private AdapterItemClickListener clickListener;
    private AdapterSpeedChanger speecChangeListener;
    ArrayList<HomeResponse.Result> mHomeApiResponse = new ArrayList<>();
    public int targetPosition;
    RequestManager requestManager;
    public Boolean likePrevent = false;
    private boolean loading;
    private String apiType;
    private String from, from_key;

    /*GiftLayout*/
    public LinearLayoutManager layoutManager;
    private LinearLayout sendLay , btnSendGift;
    private TextView txtAttachmentName, txtSend, sheettitle, respostDesc;
    private int giftPosition = 0;
    private BottomSheetDialog giftDialog;
    private ViewPager viewPager;
    private CircleIndicator pagerIndicator;
    private final int ITEM_LIMIT = 8;
    RelativeLayout mainLay;
    FrameLayout likeLay;
    private RecyclerView recyclerView;
    private RelativeLayout giftNullLay;
    private ImageView giftNullImage;
    private TextView giftNullText;
    List<Gift> tempGiftList = new ArrayList<>();
    GiftAdapter giftAdapter;
    LinearLayoutManager stickerLayoutManager;
    private int SelectedVideoPosition = -1;

    /*Comment List*/
    private ArrayList<VideoCommentResponse.Result> commentList = new ArrayList<>();
    private boolean searchUser = true;
    private String tagged_user_id = null, tagged_user_name = null, tagcomment = null;
    public ArrayList<String> list_tagged_user_names = new ArrayList<>();
    public ArrayList<String> list_tagged_user_ids = new ArrayList<>();
    private LinearLayout noCommentLay;
    private TextView commentCount, sendComment, noCommands, addComment, txtCommentsDisabled;
    private ImageView ivCommentFilter;
    private View btnCommentFilter;
    private boolean userCanComment = true;
    public BottomSheetDialog commentListDialog, commentEditDialog;
    private SocialAutoCompleteTextView mCommentsEditText;
    private RecyclerView commentRec;
    private CommentAdapter commendAdapter;
    /** Optional poll header; null when sheet has no poll support path. */
    private CommentPollHeaderAdapter commentPollHeaderAdapter;
    private LinearLayoutManager linearLayoutManager;
    private int lastAvailableHeight = 0;
    View viewEmptyPlace;
    private boolean commentComposerExpanded;
    private Runnable collapseCommentComposer;
    private View activeCommentSheet;
    private BottomSheetBehavior<?> activeCommentBehavior;
    private int activeCommentSheetHeight;
    private int activeCommentScreenHeight;

    // Bottomsheet
    private RelativeLayout sendCommCommentsEditTextLay, sendCommentLay;
    //    private LinearLayout rootView;
    private LinearLayout headerBottom;
    private SwipeRefreshLayout mSwipeVideoComment = null;
    private OnVerticalScrollListener videoScrollListener;
    private int lastOffsetVideo = -1;
    private String loadMoreCheckVideoCommand = "initial";
    private int currentPage = 0;
    /** True while comments pull-to-refresh / post reload is in flight. */
    private boolean commentRefreshInFlight;
    private final ArrayList<Mention2> mentionsCache = new ArrayList<>();
    private Call<UserList> mentionSearchCall;
    private Call<FollowersResponse> mentionFollowingsCall;
    /** Comment list sort: top | newest | from_creator (default top). */
    private String commentSort = CommentFilterMenu.SORT_TOP;
    private String replyParentId;
    private String replyToId;
    private String replyToUserId;
    private String editingCommentId;
    private String commentDraftVideoId;
    private String commentDraftText;

    RoundedImageView profileImageNew;

    public HomeVideoAdapter(FragmentActivity mActivity, ArrayList<HomeResponse.Result> homeApiResponse, RequestManager requestManager, String apiType, AdapterItemClickListener clickListener, String from_key,AdapterSpeedChanger speecChangeListener) {
        this.mActivity = mActivity;
        this.mHomeApiResponse = homeApiResponse;
        this.requestManager = requestManager;
        this.clickListener = clickListener;
        this.apiType = apiType;
        this.from_key = from_key;
        this.speecChangeListener = speecChangeListener;
    }

    public HomeVideoAdapter(FragmentActivity mActivity, ArrayList<HomeResponse.Result> homeApiResponse, RequestManager requestManager, String apiType, AdapterItemClickListener clickListener, String from, String from_key,AdapterSpeedChanger speecChangeListener) {
        this.mActivity = mActivity;
        this.mHomeApiResponse = homeApiResponse;
        this.requestManager = requestManager;
        this.clickListener = clickListener;
        this.apiType = apiType;
        this.from = from;
        this.from_key = from_key;
        this.speecChangeListener = speecChangeListener;
    }

    private void setUserRepostedText(TextView view, String name) {
        if (view == null) return;
        String displayName = name == null ? "" : name.trim();
        view.setText(mActivity.getString(R.string.user_reposted,
                BidiFormatter.getInstance().unicodeWrap(displayName)));
    }

    public boolean isLoading() {
        return loading;
    }

    public void showLoader() {
        if (isLoading()) {
            IllegalStateException e = new IllegalStateException("Already loading");
            Log.w(TAG, e.getMessage(), e);
            return;
        }
        loading = true;
        // Hide after loaded
        notifyItemInserted(mHomeApiResponse.size());
    }

    public void hideLoader() {
        if (!loading) {
            IllegalStateException e = new IllegalStateException("Not currently loading");
            Log.w(TAG, e.getMessage(), e);
            return;
        }
        loading = false;
        notifyItemRemoved(mHomeApiResponse.size() + 1);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_NORMAL) {
            return new VideoViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_foryou, parent, false));
        } else {
            return new LoadingViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading_holder, parent, false));
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (isLoadingView(position)) {
            return VIEW_TYPE_LOADING;
        } else {
            return VIEW_TYPE_NORMAL;
        }
    }


    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        if (holder instanceof VideoViewHolder) {
            isCollapsed = INITIAL_IS_COLLAPSED;
            ((VideoViewHolder) holder).onBind(mHomeApiResponse.get(position));
        }
    }

    @Override
    public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        if (holder instanceof VideoViewHolder) {
            VideoViewHolder vh = (VideoViewHolder) holder;
            vh.toggleAssets(globalAssetsVisible);
            // Photo items are often detached (not recycled) when scrolling to videos —
            // restart slideshow + dots when coming back into view.
            vh.resumePhotoSlideshow();
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder holder) {
        if (holder instanceof VideoViewHolder) {
            // Pause only — keep urls/dots so resume works without a full rebind
            ((VideoViewHolder) holder).pausePhotoSlideshow();
        }
        super.onViewDetachedFromWindow(holder);
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        if (holder instanceof VideoViewHolder) {
            ((VideoViewHolder) holder).clearPhotoSlideshow();
        }
        super.onViewRecycled(holder);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos, @NonNull List<Object> payloads) {
        // Skip full rebind on payload updates so the playing video surface is not detached.
        if (payloads == null || payloads.isEmpty()) {
            super.onBindViewHolder(holder, pos, payloads);
        }
        Log.d("HomeVideoAdapter", "Coming from class: " + mActivity.getClass().getSimpleName());
        //MainActivity or MultipleVideoActivity
        Log.d(TAG, "onBindViewHolderassss: " + payloads +" from_key : " + from_key);
        ImageView btnBack = holder.itemView.findViewById(R.id.btnBack);
        // Prefer fragment-level btnBack in ForYouVideoFragment; keep item back for MultipleVideoActivity
        // so it stays above the ExoPlayer surface on all devices. Hide entirely while in PiP.
        boolean inPip = isPipChromeHidden()
                || (mActivity instanceof MultipleVideoActivity
                && ((MultipleVideoActivity) mActivity).isEnteringOrInPip())
                || (mActivity instanceof MainActivity
                && ((MainActivity) mActivity).isEnteringOrInPip());
        if (btnBack != null) {
            if (inPip) {
                btnBack.setVisibility(View.GONE);
            } else if (mActivity instanceof MultipleVideoActivity) {
                btnBack.setVisibility(View.VISIBLE);
                btnBack.bringToFront();
                if (LocaleManager.isRtlLanguage(mActivity)) {
                    btnBack.setRotation(180);
                } else {
                    btnBack.setRotation(0);
                }
                btnBack.setOnClickListener(v -> mActivity.onBackPressed());
            } else {
                btnBack.setVisibility(View.GONE);
            }
        }
        // PiP: never show back / left action column (videos + photos)
        if (inPip) {
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.leftSideView), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.leftSideVieww), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.bottomLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.videoTextLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.moreLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.photoDotsLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.userLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.heartLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.commentLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.giftLay), false);
            setSocialOverlayVisibility(holder.itemView.findViewById(R.id.teststreaming), false);
        }


        if (holder instanceof VideoViewHolder) {
            int position = holder.getAbsoluteAdapterPosition();
            Log.d(TAG, "onBindViewHolder11111111: "+new Gson().toJson(mHomeApiResponse));
            VideoViewHolder videoViewHolder = ((VideoViewHolder) holder);


            if (mHomeApiResponse.get(position).getPlaytype() == null || mHomeApiResponse.get(position).getPlaytype().equals("ad")) {

                if (mHomeApiResponse.get(position).getLink_type().equals("Images")) {
                    if (mHomeApiResponse.get(position).getImages() != null && mHomeApiResponse.get(position).getImages().size() > 0) {
                        videoViewHolder.bottomPagerAdapter = new RecyclerViewAdapter(mHomeApiResponse.get(position).getImages(), mHomeApiResponse.get(position).getAndroidUrl());
                        layoutManager = new LinearLayoutManager(mActivity, LinearLayoutManager.HORIZONTAL, false);
                        videoViewHolder.bottomPager.setLayoutManager(layoutManager);
                        videoViewHolder.bottomPager.setAdapter(videoViewHolder.bottomPagerAdapter);
                        videoViewHolder.bottomPager.setHasFixedSize(true);
                        videoViewHolder.bottomPagerAdapter.notifyDataSetChanged();
                    }
                }

            }
            if (payloads.size() > 0) {
                Bundle payload = (Bundle) payloads.get(0);

                Timber.tag(TAG).d("onBindViewHolder pay: %s", payload);

                final String likesCount = payload.getString("likes_count", null);
                final String repostCount = payload.getString("repost_count", null);
                final String likesStatus = payload.getString("likes_status", null);
                final String giftCount = payload.getString("gift_count", null);
                final String updateGiftCount = payload.getString("update_gift_count", null);
                final String videoCommentCount = payload.getString("video_comment_count", null);
                final String follow = payload.getString("follow", null);
                final String Report = payload.getString("Report", null);
                final String Fav = payload.getString("Fav", null);
                final String videoDescription = payload.getString("video_description", null);
                final String publishMode = payload.getString("mode", null);

               /* if (likesCount != null) {
                    if (likesStatus.equals("true")) {
                        ((VideoViewHolder) holder).heart.setImageResource(R.drawable.heart_new_selected_2);
                    } else {
                        ((VideoViewHolder) holder).heart.setImageResource(R.drawable.vlop_heart_unselect);
                    }
                    ((VideoViewHolder) holder).heartAni.cancelAnimation();
                    ((VideoViewHolder) holder).heartAni.clearAnimation();
                    ((VideoViewHolder) holder).heartAni.setVisibility(View.GONE);
                    ((VideoViewHolder) holder).txt_heart_count.setText(likesCount);
                    ((VideoViewHolder) holder).heart.setVisibility(View.VISIBLE);
                    ((VideoViewHolder) holder).txt_heart_count.setVisibility(View.VISIBLE);

                }*/

           /*     Log.d(TAG, "onBindViewHolder1234: "+mHomeApiResponse.get(position).getRepostedData());
                if(mHomeApiResponse.get(position).getRepostedData()!=null){
                    if (!mHomeApiResponse.get(position).getRepostedData().isEmpty()){
                        repostTextLay.setVisibility(VISIBLE);
                        respostDesc.setText(mHomeApiResponse.get(position).getRepostedData().get(0).getDescription());

                        Glide.with(mActivity)
                                .load(mHomeApiResponse.get(position).getRepostedData().get(0).getUserImage())
                                .placeholder(R.drawable.default_profile_image)
                                .into(respostProfileImage);
//                        respostProfileImage
                    }
                }*/
                if (likesCount != null) {
                    VideoViewHolder vh = (VideoViewHolder) holder;

                    // update heart drawable safely
                    boolean liked = "true".equalsIgnoreCase(likesStatus);
                    int newIcon = liked ? R.drawable.heart_new_selected_2 : R.drawable.vlop_heart_unselect;

                    // only change icon if needed (prevents flicker)
                    if (vh.heart.getTag() == null || (int) vh.heart.getTag() != newIcon) {
                        vh.heart.setImageResource(newIcon);
                        vh.heart.setTag(newIcon);
                    }

                    // cancel any animation currently running
                    vh.heartAni.cancelAnimation();
                    vh.heartAni.clearAnimation();
                    vh.heartAni.setVisibility(View.GONE);

                    // update like count only if different (prevents relayout flicker)
                    CharSequence currentLikes = vh.txt_heart_count.getText();
                    if (!TextUtils.equals(currentLikes, likesCount)) {
                        vh.txt_heart_count.setText(likesCount);
                    }

                    vh.heart.setVisibility(View.VISIBLE);
                    vh.txt_heart_count.setVisibility(View.VISIBLE);
                } else if (repostCount !=null) {
                    ((VideoViewHolder) holder).repostcount.setText(repostCount);

                } else if (giftCount != null) {
                    VideoViewHolder giftHolder = (VideoViewHolder) holder;
                    giftHolder.giftLay.clearAnimation();
                    ObjectAnimator anim = ObjectAnimator
                            .ofFloat(giftHolder.giftLay, "translationX", 0, 25, -25, 25, -25, 15, -15, 10, -6, 0)
                            .setDuration(2000);
                    anim.start();
                    String giftIconUrl = payload.getString("gift_icon", null);
                //  playGiftSendAnimation(giftHolder.giftSendImage, giftIconUrl); //foor animated gift
                    giftHolder.txt_gift_count.setText(giftCount);

                } else if (videoCommentCount != null) {
                    ((VideoViewHolder) holder).txt_comment_count.setText(videoCommentCount);
                } else if (follow != null) {
                    if (follow.equals("true")) {
                        ((VideoViewHolder) holder).profileFollowIcon.setVisibility(View.GONE);
//                        ((VideoViewHolder) holder).followButton.setVisibility(View.GONE);
                        ((VideoViewHolder) holder).followButton2.setVisibility(View.GONE);
                    } else {
                        ((VideoViewHolder) holder).profileFollowIcon.setVisibility(View.VISIBLE);
//                        ((VideoViewHolder) holder).followButton.setVisibility(View.VISIBLE);
                        ((VideoViewHolder) holder).followButton2.setVisibility(View.GONE);
                    }
                } else if (updateGiftCount != null)
                    ((VideoViewHolder) holder).txt_gift_count.setText(updateGiftCount);
                else if (!TextUtils.isEmpty(videoDescription)) {
                    String getHash = videoDescription;
                   /*   ((VideoViewHolder) holder).txt_description.setIsLinkable(true);
                   ((VideoViewHolder) holder).txt_description.setText(getHash);
                    MovementMethod m = ((VideoViewHolder) holder).txt_description.getMovementMethod();
                    if ((m == null) || !(m instanceof LinkMovementMethod)) {
                        if (((VideoViewHolder) holder).txt_description.getLinksClickable()) {
                            ((VideoViewHolder) holder).txt_description.setMovementMethod(LinkMovementMethod.getInstance());
                        }
                    }

                    ((VideoViewHolder) holder).txt_description.setOnTextLinkClickListener(new LinkEllipseTextView.TextLinkClickListener() {
                        @Override
                        public void onTextLinkClick(View textView, String clickedString) {
                            if (clickedString.contains("@")) {
                            } else if (clickedString.contains("#")) {
                                String user_param = clickedString.replace("#", "");
                                Intent intent = new Intent(mActivity, VideoListActivity.class);
                                intent.putExtra(Constants.TAG_TITLE, user_param);
                                intent.putExtra(Constants.TAG_FROM, Constants.TAG_RELATED_HASHTAG);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(intent);
                                clickListener.onItemClicked(false, position, Constants.TAG_PLAYBACK);
                            }
                        }
                    });

                    ((VideoViewHolder) holder).txt_description.setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View view, MotionEvent motionEvent) {
                            view.getParent().requestDisallowInterceptTouchEvent(true);
                            switch (motionEvent.getAction()) {
                                case MotionEvent.ACTION_UP:
                                    view.getParent().requestDisallowInterceptTouchEvent(false);
                                    break;
                            }
                            return false;
                        }
                    });

                    DisplayMetrics displayMetrics = new DisplayMetrics();
                    mActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);

                    int screenHalf = (displayMetrics.widthPixels * 35 / 100) - App.dpToPx(mActivity, 0);
                    ((VideoViewHolder) holder).txt_description.setMaxHeight(screenHalf); */
                }
            }
        }
    }

    private boolean isLoadingView(int position) {
        return loading && position == mHomeApiResponse.size();
    }

    @Override
    public int getItemCount() {
        return loading ? mHomeApiResponse.size() + 1 : mHomeApiResponse.size();
    }

    public void setLikePrevent(boolean b) {
        likePrevent = b;
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {
        Log.d(TAG, "onItemClicked111111111111: "+type);
        if (type.equals(Constants.TAG_GIFT) || "gift_send".equals(type)) {
            Gift gift = (Gift) o;
            giftPosition = position;
            if (txtAttachmentName != null) {
                txtAttachmentName.setText(gift.getGiftTitle());
            }
            if (giftAdapter != null) {
                giftAdapter.setSelectedPosition(position);
            }
            if ("gift_send".equals(type)) {
                sendSelectedGiftFromSheet();
            }
        } else if (type.equals(Constants.TAG_COMMENT)) {
            String tagItem = (String) o;
            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
            profile.putExtra(Constants.TAG_USER_NAME, tagItem);
            profile.putExtra(Constants.TAG_USER_IMAGE, "");
            mActivity.startActivityForResult(profile, Constants.COMMENT_MUSIC_REQUEST_CODE);
        } else if (type.equals("refresh")) {
            mSwipeVideoComment.setEnabled(false);
            mSwipeVideoComment.setRefreshing(false);

            setCommentHeaderTitle(String.valueOf(commentList.size()));
            if (commentCount != null && userCanComment) {
                commentCount.startAnimation(AnimationUtils.loadAnimation(mActivity.getApplicationContext(), R.anim.anim_zoom_out));
            }
            /*Bundle payload = new Bundle();
            mHomeApiResponse.get(position).setVideoCommentCounts(String.valueOf(commentList.size()));
            payload.putString("video_comment_count", String.valueOf(commentList.size()));
            notifyItemChanged(position, payload);*/
            mSwipeVideoComment.setEnabled(true);
            mSwipeVideoComment.setRefreshing(true);
        } else if (type.equals(Constants.TAG_USERS)) {
            VideoCommentResponse.Result item = (VideoCommentResponse.Result) o;
            Intent profile;
            if (commentList.get(position).getUserId().equals(GetSet.getUserId())) {
                profile = new Intent(mActivity, MyProfileActivity.class);
            } else {
                profile = new Intent(mActivity, OthersProfileActivity.class);
                profile.putExtra(Constants.TAG_USER_ID, item.getUserId());
                profile.putExtra(Constants.TAG_USER_IMAGE, item.getUserImage());
            }
            mActivity.startActivityForResult(profile, Constants.COMMENT_MUSIC_REQUEST_CODE);
        }
    }

    @Override
    public void onItemPlaybackSpeed(Object o, int position, String videoId, float speed, String type) {


        if(type.equals("playbackspeed")){

        }
    }

    @Override
    public void onItemPlaybackSpeed(Object o, int position, String videoId, String speed, String type) {
        if(type.equals("caption")){

        }
    }

    @Override
    public void onItemReposted(Object o, int position, String videoId, String action, String desc) {

//        speecChangeListener.onItemReposted(o,position, videoId,action, desc);


    }

  /*  @Override
    public void onItemPlaybackSpeed(Object o, int position, float speed, String type) {

        if(type.equals("playbackspeed")){

        }

    }*/

    private class LoadingViewHolder extends RecyclerView.ViewHolder {

        public LoadingViewHolder(@NonNull @NotNull View itemView) {
            super(itemView);
        }
    }


    public class VideoViewHolder extends RecyclerView.ViewHolder implements VideoAdapterListener {

        //private final ScaleAnimation scaleAnimation;
        public ConstraintLayout parentLay;
        public ProgressBar progressBar;
        public SeekBar progress_duration;
        public ImageView video_thumbnail, profileImage, video_play_pause, profileFollowIcon, repostAvatarBadge, repostAvatarBadge2, repostAvatarBadge3;
        View thoughtBubbleLay, thoughtBubbleLay2, thoughtBubbleLay3, repostAvatarSlot1, repostAvatarSlot2, repostAvatarSlot3;
        View repostBubble, repostCountClusterLay, repostCountAvatarCluster, repostCountBubbleLay, repostCountBubbleTail;
        TextView respostDesc2, respostDesc3, repostCountLabel;
        RoundedImageView repostCountImage1, repostCountImage2, repostCountImage3;
        ImageView repostEditPencil, repostCountInnerPencil;
        public TextView txt_toggle,userName, txt_title, txt_heart_count, txt_gift_count, txt_comment_count, txtAudioTitle, txtVideoLocation, txtPromoCtaLabel;
        public View videoLocationLay, btnPromoCta;
        public LinkEllipseTextView txt_description,txt_description_new,txt_full_description, txt_translated_content;
        public View descriptionScroll;
        public ExpandableTextView txt_description_1;
        public Button add_button;
        public LinearLayout heartLay, videoCommentLay,repostLay, giftLay, moreLay, bottomLay, audioLay, musicLay;
        public FrameLayout mediaContainer, frame;
        public LinearLayout leftSideView, leftSideVieww;
        public View videoTextLay;

        String repostDescription,repostId;
        String updatedText,repostUserImage;
        ConstraintLayout repostTextLay;
        TextView respostDesc;
        RoundedImageView respostProfileImage, respostProfileImage2, respostProfileImage3;
        public LottieAnimationView heartAni;
        public LottieAnimationView lottieAudio;
        public ShapeableImageView heart, giftImageView;
        public ImageView giftSendImage;
        public LottieAnimationView icFavHeart;
        public RoundedImageView liveStreaming;
        public String audio_url;
        RecyclerView bottomPager;
        RecyclerViewAdapter bottomPagerAdapter;

        //        AppCompatButton followButton;
        TextView followButton, followButton2;
        // BlurView blurredBackground;
        // RelativeLayout blurframe;
        // BlurView blurView;
        TextView marqueeText;
        LinearLayout newadlayout;
        FrameLayout likeLay;
        LinearLayout teststreaming;
        ImageView repostIcon;

        Boolean isReposted = false;

        Dialog repostDialog;

        MaterialTextView repostcount;

        private final android.os.Handler photoSlideHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        private Runnable photoSlideRunnable;
        private int photoSlideIndex;
        private final java.util.ArrayList<String> photoSlideUrls = new java.util.ArrayList<>();
        private long photoSlideDelayMs = 3000L;
        /** Prevents double L/R photo change from one gesture (jump / skip). */
        private long lastPhotoManualSwipeAtMs = 0L;
        private LinearLayout photoDotsLay;
        /** Bound photo post — kept across detach so we can resume without rebind. */
        private HomeResponse.Result boundPhotoItem;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);

            itemView.setTag(this);

            icFavHeart = itemView.findViewById(R.id.ic_fav_heart);
            repostIcon = itemView.findViewById(R.id.repostIcon);
            newadlayout = null;
            mediaContainer = itemView.findViewById(R.id.mediaContainer);
            video_thumbnail = itemView.findViewById(R.id.mediaCoverImage);
            photoDotsLay = itemView.findViewById(R.id.photoDotsLay);
            // video_thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
            txt_description = itemView.findViewById(R.id.txt_description);
            descriptionScroll = itemView.findViewById(R.id.descriptionScroll);
            txt_description_1 = itemView.findViewById(R.id.txt_description_1);
            txt_description_new = itemView.findViewById(R.id.txt_description_new);
            txt_toggle = itemView.findViewById(R.id.txt_toggle);
            txt_full_description = itemView.findViewById(R.id.txt_full_description);
            txt_translated_content = itemView.findViewById(R.id.txt_translated_content);
            add_button = itemView.findViewById(R.id.add_button);
            frame = itemView.findViewById(R.id.frame);
            profileImage = itemView.findViewById(R.id.profileImage);
            profileImageNew = itemView.findViewById(R.id.profileImageNew);
            repostTextLay = itemView.findViewById(R.id.repostTextLay);
            respostDesc = itemView.findViewById(R.id.respostDesc);
            respostProfileImage = itemView.findViewById(R.id.respostProfileImage);
            respostProfileImage2 = itemView.findViewById(R.id.respostProfileImage2);
            respostProfileImage3 = itemView.findViewById(R.id.respostProfileImage3);
            repostAvatarBadge = itemView.findViewById(R.id.repostAvatarBadge);
            repostAvatarBadge2 = itemView.findViewById(R.id.repostAvatarBadge2);
            repostAvatarBadge3 = itemView.findViewById(R.id.repostAvatarBadge3);
            thoughtBubbleLay = itemView.findViewById(R.id.thoughtBubbleLay);
            thoughtBubbleLay2 = itemView.findViewById(R.id.thoughtBubbleLay2);
            thoughtBubbleLay3 = itemView.findViewById(R.id.thoughtBubbleLay3);
            respostDesc2 = itemView.findViewById(R.id.respostDesc2);
            respostDesc3 = itemView.findViewById(R.id.respostDesc3);
            repostAvatarSlot1 = itemView.findViewById(R.id.repostAvatarSlot1);
            repostAvatarSlot2 = itemView.findViewById(R.id.repostAvatarSlot2);
            repostAvatarSlot3 = itemView.findViewById(R.id.repostAvatarSlot3);
            repostBubble = itemView.findViewById(R.id.repostBubble);
            repostCountClusterLay = itemView.findViewById(R.id.repostCountClusterLay);
            repostCountAvatarCluster = itemView.findViewById(R.id.repostCountAvatarCluster);
            repostCountBubbleLay = itemView.findViewById(R.id.repostCountBubbleLay);
            repostCountBubbleTail = itemView.findViewById(R.id.repostCountBubbleTail);
            repostCountImage1 = itemView.findViewById(R.id.repostCountImage1);
            repostCountImage2 = itemView.findViewById(R.id.repostCountImage2);
            repostCountImage3 = itemView.findViewById(R.id.repostCountImage3);
            repostCountLabel = itemView.findViewById(R.id.repostCountLabel);
            repostCountInnerPencil = itemView.findViewById(R.id.repostCountInnerPencil);
            repostEditPencil = itemView.findViewById(R.id.repostEditPencil);
            txt_title = itemView.findViewById(R.id.txt_title);
            userName = itemView.findViewById(R.id.userName);
            videoLocationLay = itemView.findViewById(R.id.videoLocationLay);
            txtVideoLocation = itemView.findViewById(R.id.txtVideoLocation);
            btnPromoCta = itemView.findViewById(R.id.btnPromoCta);
            txtPromoCtaLabel = itemView.findViewById(R.id.txtPromoCtaLabel);
            txt_heart_count = itemView.findViewById(R.id.txt_heart_count);
            repostcount = itemView.findViewById(R.id.repostcount);
            txt_gift_count = itemView.findViewById(R.id.txt_gift_count);
            txt_comment_count = itemView.findViewById(R.id.txt_comment_count);
            giftLay = itemView.findViewById(R.id.giftLay);
            heartLay = itemView.findViewById(R.id.heartLay);
            videoCommentLay = itemView.findViewById(R.id.commentLay);
            repostLay = itemView.findViewById(R.id.repostLay);
            video_play_pause = itemView.findViewById(R.id.video_play_pause);
            progressBar = itemView.findViewById(R.id.progressBar);
            parentLay = itemView.findViewById(R.id.parentLay);
            progress_duration = itemView.findViewById(R.id.progress_duration);
            profileFollowIcon = itemView.findViewById(R.id.profileFollowIcon);
            followButton = itemView.findViewById(R.id.followButton);
            followButton2 = itemView.findViewById(R.id.followButton2);
            leftSideView = itemView.findViewById(R.id.leftSideView);
            videoTextLay = itemView.findViewById(R.id.videoTextLay);
            leftSideVieww = itemView.findViewById(R.id.leftSideVieww);
            moreLay = itemView.findViewById(R.id.moreLay);
            heartAni = itemView.findViewById(R.id.heartAni);
            heart = itemView.findViewById(R.id.imgheart);
            giftImageView = itemView.findViewById(R.id.giftImageView);
            giftSendImage = itemView.findViewById(R.id.giftSendImage);
            txtAudioTitle = itemView.findViewById(R.id.txtAudioTitle);
            liveStreaming = itemView.findViewById(R.id.liveStreaming);
            lottieAudio = itemView.findViewById(R.id.lottieAudio);
            audioLay = itemView.findViewById(R.id.audioLay);
            musicLay = itemView.findViewById(R.id.musicLay);
            bottomLay = itemView.findViewById(R.id.bottomLay);
            bottomPager = itemView.findViewById(R.id.bottom_pager);
            mainLay = itemView.findViewById(R.id.mainLay);
            likeLay = itemView.findViewById(R.id.likeLay);
            // blurView = itemView.findViewById(R.id.blurView);
            //  blurredBackground = itemView.findViewById(R.id.blurredBackground);
            marqueeText = null;
            //  blurframe = itemView.findViewById(R.id.blurframe);
            likeLay = itemView.findViewById(R.id.likeLay);
            teststreaming = itemView.findViewById(R.id.teststreaming);

        }

        public void makeTextViewResizable(final TextView tv, final int maxLine, final String expandText, final boolean viewMore) {

            if (tv.getTag() == null) {
                tv.setTag(tv.getText());
            }
            ViewTreeObserver vto = tv.getViewTreeObserver();
            vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {

                @SuppressWarnings("deprecation")
                @Override
                public void onGlobalLayout() {

                    ViewTreeObserver obs = tv.getViewTreeObserver();
                    obs.removeGlobalOnLayoutListener(this);
                    if (maxLine == 0) {
                        int lineEndIndex = tv.getLayout().getLineEnd(0);
                        String text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + expandText;
                        tv.setText(text);
                        tv.setMovementMethod(LinkMovementMethod.getInstance());
                        tv.setText(
                                addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, maxLine, expandText,
                                        viewMore), TextView.BufferType.SPANNABLE);
                    } else if (maxLine > 0 && tv.getLineCount() >= maxLine) {
                        int lineEndIndex = tv.getLayout().getLineEnd(maxLine - 1);
                        String text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + expandText;
                        tv.setText(text);
                        tv.setMovementMethod(LinkMovementMethod.getInstance());
                        tv.setText(
                                addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, maxLine, expandText,
                                        viewMore), TextView.BufferType.SPANNABLE);
                    } else {
                        int lineEndIndex = tv.getLayout().getLineEnd(tv.getLayout().getLineCount() - 1);
                        String text = tv.getText().subSequence(0, lineEndIndex) + " " + expandText;
                        tv.setText(text);
                        tv.setMovementMethod(LinkMovementMethod.getInstance());
                        tv.setText(
                                addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, lineEndIndex, expandText,
                                        viewMore), TextView.BufferType.SPANNABLE);
                    }
                }
            });

        }


        private SpannableStringBuilder addClickablePartTextViewResizable(final Spanned strSpanned, final TextView tv,
                                                                         final int maxLine, final String spanableText, final boolean viewMore) {
            String str = strSpanned.toString();
            SpannableStringBuilder ssb = new SpannableStringBuilder(strSpanned);

            if (str.contains(spanableText)) {


                ssb.setSpan(new MySpannable(false) {
                    @Override
                    public void onClick(View widget) {
                        if (viewMore) {
                            tv.setLayoutParams(tv.getLayoutParams());
                            tv.setText(tv.getTag().toString(), TextView.BufferType.SPANNABLE);
                            tv.invalidate();
                            makeTextViewResizable(tv, -1, mActivity.getResources().getString(R.string.read_less1), false);
                        } else {
                            tv.setLayoutParams(tv.getLayoutParams());
                            tv.setText(tv.getTag().toString(), TextView.BufferType.SPANNABLE);
                            tv.invalidate();
                            makeTextViewResizable(tv, 3,  mActivity.getResources().getString(R.string.read_more1), true);
                        }
                    }
                }, str.indexOf(spanableText), str.indexOf(spanableText) + spanableText.length(), 0);

            }
            return ssb;

        }


        private void bindFixedAdViews() {
            if (newadlayout != null && marqueeText != null) {
                return;
            }
            View overlay = findOverlayView(itemView, R.id.newadlayout);
            if (overlay instanceof LinearLayout) {
                newadlayout = (LinearLayout) overlay;
            }
            View marquee = findOverlayView(itemView, R.id.marqueeText);
            if (marquee instanceof TextView) {
                marqueeText = (TextView) marquee;
            }
        }

        private View findOverlayView(View start, int id) {
            View current = start;
            while (current.getParent() instanceof View) {
                View parent = (View) current.getParent();
                View found = parent.findViewById(id);
                if (found != null && found != start && !isDescendantOf(start, found)) {
                    return found;
                }
                current = parent;
            }
            return mActivity != null ? mActivity.findViewById(id) : null;
        }

        private boolean isDescendantOf(View ancestor, View child) {
            ViewParent parent = child.getParent();
            while (parent instanceof View) {
                if (parent == ancestor) {
                    return true;
                }
                parent = parent.getParent();
            }
            return false;
        }

        void onBind(HomeResponse.Result videoItem) {
            bindFixedAdViews();

            Log.d(TAG, "onBind1111111: "+new Gson().toJson(videoItem));
            if (videoItem.getPlaytype() == null || videoItem.getPlaytype().equals("ad")) {
                if (videoItem.getLink_type()!=null && videoItem.getLink_type().equals("Images")) {
                    if (videoItem.getImages() != null && videoItem.getImages().size() > 0) {
                        bottomPagerAdapter = new RecyclerViewAdapter(videoItem.getImages(), videoItem.getAndroidUrl());
                        layoutManager = new LinearLayoutManager(mActivity, LinearLayoutManager.HORIZONTAL, false);
                        bottomPager.setLayoutManager(layoutManager);
                        bottomPager.setAdapter(bottomPagerAdapter);
                        bottomPager.setHasFixedSize(true);
                        bottomPagerAdapter.notifyDataSetChanged();
                    }
                }
            }

            Log.d(TAG, "onBind_repost_Data: "+new Gson().toJson(videoItem.getRepostedData()));
            isReposted = false;
            updatedText = "";
            repostDescription = "";
            repostId = null;
            if (videoItem.getRepostedData() != null && !videoItem.getRepostedData().isEmpty()) {

                repostTextLay.setVisibility(View.VISIBLE);

                respostDesc.setText("");
                String currentUserId = GetSet.getUserId();
                HomeResponse.Result.RepostedData matchedData = null;
                final boolean[] isUserReposted = {false};

                Log.d("REPOST_CHECK", "Total Repost List = " + videoItem.getRepostedData().size());

//                repostcount.setText(videoItem.getRepostedData().size());
                for (HomeResponse.Result.RepostedData data : videoItem.getRepostedData()) {

                    Log.d("REPOST_CHECK",
                            "Checking User = " + currentUserId +
                                    " | repostUser = " + data.getUserId() +
                                    " | Desc = " + data.getDescription());

                    if (data.getUserId() != null && data.getUserId().equals(currentUserId)) {
                        isReposted = true;
                        repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                        matchedData = data;
                        isUserReposted[0] = true;
                        break;
                    }
                }

                if (matchedData != null && isUserReposted[0]) {
                    repostDescription = matchedData.getDescription();
                    repostId = matchedData.getRepostId();
                    String ownImage = matchedData.getUserImage();
                    if (TextUtils.isEmpty(ownImage)) {
                        ownImage = GetSet.getUserImage();
                    }
                    repostUserImage = ownImage;
                    Log.d(TAG, "onBinduserImage: "+ownImage);
                } else {
                    isReposted = false;
                    repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                    repostUserImage = GetSet.getUserImage();
                }

                bindRepostAvatarsFromHome(videoItem.getRepostedData());

                bindOwnRepostEditClick(isUserReposted[0], videoItem.getVideoId());
                if (repostTextLay != null) {
                    String listVideoId = videoItem.getVideoId();
                    repostTextLay.setClickable(true);
                    repostTextLay.setOnClickListener(v -> openRepostListSheet(listVideoId));
                }

            } else {

                Log.d(TAG, "onBind2222222222222222: ");
                repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                repostTextLay.setVisibility(View.GONE);
                bindOwnRepostEditClick(false, null);
            }




            Timber.tag(TAG).d("apiType: onBind: %s", apiType);

            if (/*videoItem.isAssetsVisible()*/globalAssetsVisible) {
                setSocialOverlayVisibility(leftSideView, true);
                setSocialOverlayVisibility(bottomLay, true);
                setSocialOverlayVisibility(videoTextLay, true);
                setSocialOverlayVisibility(newadlayout, false);
                setSocialOverlayVisibility(progress_duration, true);
            } else {
                setSocialOverlayVisibility(leftSideView, false);
                setSocialOverlayVisibility(bottomLay, false);
                setSocialOverlayVisibility(videoTextLay, false);
                setSocialOverlayVisibility(newadlayout, false);
                setSocialOverlayVisibility(progress_duration, false);
            }
            // Dots stay hidden until startPhotoSlideshow (photos only); videos never show them
            hidePhotoDots();

            video_thumbnail.setScaleType(ImageView.ScaleType.FIT_CENTER);


            final boolean isPhotoPost = Constants.TAG_PHOTO.equals(videoItem.getPlaytype());
            if ((videoItem.getPlaytype() == null
                    || Constants.TAG_VIDEO.equals(videoItem.getPlaytype())
                    || isPhotoPost)) {
                if (isPhotoPost) {
                    ensurePhotoCoverVisible();
                    boundPhotoItem = videoItem;
                    startPhotoSlideshow(videoItem);
                } else {
                    clearPhotoSlideshow();
                    video_thumbnail.setVisibility(View.VISIBLE);
                    video_thumbnail.setAlpha(1f);
                    loadVideoCover(videoItem.getStreamThumbnail());
                }
                //  leftSideView.setVisibility(View.VISIBLE);
                //  leftSideVieww.setVisibility(View.VISIBLE);
                add_button.setVisibility(View.GONE);
                frame.setVisibility(View.GONE);

                if (GetSet.getUserId() != null && GetSet.getUserId().equals(videoItem.getPublisherId())) {
                    profileFollowIcon.setVisibility(View.GONE);
                    followButton.setVisibility(View.GONE);
                    // followButton2.setVisibility(View.GONE);
                }
                else {
                    if (videoItem.getFollowedUser() == null) {
                        profileFollowIcon.setVisibility(View.VISIBLE);
                        followButton.setVisibility(View.GONE);
                        // followButton2.setVisibility(View.VISIBLE);
                    } else {
                        if (videoItem.getFollowedUser()) {// If API come true that user already follow
                            profileFollowIcon.setVisibility(View.GONE);
                            followButton.setVisibility(View.GONE);
                            // followButton2.setVisibility(View.GONE);
                        } else {
                            profileFollowIcon.setVisibility(View.VISIBLE);
                            followButton.setVisibility(View.GONE);
                            //  followButton2.setVisibility(View.VISIBLE);


                        }
                    }
                }

                Glide.with(itemView.getContext())
                        .load(videoItem.getPublisherImage())
                        .placeholder(R.drawable.default_profile_image)
                        .into(profileImage);

                Glide.with(itemView.getContext())
                        .load(videoItem.getPublisherImage())
                        .placeholder(R.drawable.default_profile_image)
                        .into(profileImageNew);

//                respostDesc.setText("You reposted");

         /*       Glide.with(itemView.getContext())
                        .load(videoItem.getPublisherImage())
                        .placeholder(R.drawable.default_profile_image)
                        .into(respostProfileImage);*/

                videoTextLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(v.getContext(), OthersProfileActivity.class);
                        intent.putExtra(Constants.TAG_USER_ID, videoItem.getPublisherId());
                        intent.putExtra(Constants.TAG_USER_NAME, videoItem.getPostedBy());
                        v.getContext().startActivity(intent);
                    }
                });


                String currentLanguageCode = Locale.getDefault().getLanguage();

                OnSwipeTouchListener swipeListener = new OnSwipeTouchListener(mActivity, mediaContainer) {
                    @Override
                    public void onSwipeRight(long data) {
                        // Photo posts only: previous image (one step per gesture)
                        if (isPhotoPost) {
                            manualPhotoSwipe(-1);
                        }
                    }

                    @Override
                    public void onSwipeLeft(long data) {
                        // Photo posts only: next image (one step per gesture)
                        if (isPhotoPost) {
                            manualPhotoSwipe(+1);
                        }
                    }

                    @Override
                    public void singleTab() {
                        // handle single tap
                        Log.e(TAG,"SINGLE TAP");
                    }

                    @Override
                    public void doubleTab() {
                        // handle double tap
                        Log.e(TAG,"SINGLE TAP");
                    }

                    @Override
                    public void onVideoLongPress() {
                        // Same sheet as more button — works even when assets are hidden
                        if (Constants.Login_method.equals("skip")) {
                            loginview();
                            return;
                        }
                        int pos = getAbsoluteAdapterPosition();
                        if (pos == RecyclerView.NO_POSITION) return;
                        App.preventMultipleClick(mainLay);
                        HomeBottomDialog bottomDialog = new HomeBottomDialog(mActivity);
                        bottomDialog.openMenu(mHomeApiResponse, pos, VideoViewHolder.this);
                    }

                    @Override
                    public void onZoomChanged(float zoomLevel) {
                        super.onZoomChanged(zoomLevel);
                        Log.d(TAG, "onZoomChanged: " + zoomLevel);

                        EventBus.getDefault().post(new VideoZoomEvent(zoomLevel));
                        hideViewsOnZoom(zoomLevel);


                    }

                    @Override
                    public void onSpeedChangeStart() {
                        super.onSpeedChangeStart();
                        // Post event to EventBus

                        hideViewsOnZoom(2);
                        EventBus.getDefault().post(new VideoZoomEvent(2)); //  > 1 for hide bottom tab,
                        EventBus.getDefault().post(new SpeedChangeStartEvent(getAdapterPosition()));


                    }

                    @Override
                    public void onSpeedChangeEnd() {
                        super.onSpeedChangeEnd();
                        // Post event to EventBus
                        hideViewsOnZoom(0);
                        EventBus.getDefault().post(new VideoZoomEvent(0));  // <1 for show bottom tab,
                        EventBus.getDefault().post(new SpeedChangeEndEvent(getAdapterPosition()));

                    }
                };

                // swipeListener.setSwipeData(120L); // Pass your long value here
                swipeListener.setSwipeData(300L);
                // Photos: soft L/R drag to change image (videos keep old gesture behavior)
                boolean photoCarousel = isPhotoPost && photoSlideUrls.size() > 1;
                swipeListener.setEasyHorizontalSwipe(photoCarousel);
                if (mainLay instanceof PhotoSwipeRelativeLayout) {
                    PhotoSwipeRelativeLayout photoLay = (PhotoSwipeRelativeLayout) mainLay;
                    photoLay.setPhotoSwipeEnabled(photoCarousel);
                    photoLay.setPhotoSwipeTouchListener(swipeListener);
                } else {
                    mainLay.setOnTouchListener(swipeListener);
                }
                if (marqueeText != null) marqueeText.setSelected(true); // Required for marquee to start
                Log.e(TAG,"currentlangugae code :"+ currentLanguageCode +" addstatus :" + AdminData.ad_status);
                String lang = LocaleManager.getLanguageCode(mActivity.getApplicationContext());
                Log.e(TAG,"currentlangugae lang :"+ lang +" addstatus :" + AdminData.ad_status);

                if ("1".equals(AdminData.ad_status)) {
                    if (newadlayout != null) newadlayout.setVisibility(View.GONE);

                    if (marqueeText != null) {
                        if ("ar".equalsIgnoreCase(lang)) {
                            // Arabic → Right-to-left marquee
                            marqueeText.setText(AdminData.arabic_ad_key);
                            marqueeText.setTextDirection(View.TEXT_DIRECTION_RTL);
                            // marqueeText.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
                        } else {
                            // English and others → Left-to-right marquee
                            marqueeText.setText(AdminData.english_ad_key);
                            marqueeText.setTextDirection(View.TEXT_DIRECTION_LTR);
                            //marqueeText.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                        }

                        // Common marquee properties
                        marqueeText.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                        marqueeText.setSingleLine(true);
                        marqueeText.setMarqueeRepeatLimit(-1);

                        // 👇 Key part: request focus to make marquee actually scroll
                        marqueeText.setSelected(true);
                    }

                } else {
                    if (newadlayout != null) newadlayout.setVisibility(View.GONE);
                }


                if (Boolean.TRUE.equals(videoItem.getIsLiked())) {
                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2));
                } else {
                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect));
                }

                //bottomLay
                //video_thumbnail
                //videoItem.getStreamThumbnail()
                Log.e(TAG, "VIDEOtHUMBNAIL : " + videoItem.getStreamThumbnail());
                Log.e(TAG, "VideoUrl : " + videoItem.getPlaybackUrl());
                Log.e(TAG, "Videourl1 : " + videoItem.getAndroidUrl());
                Log.e(TAG, "Videourl2 : " + videoItem.getStreamThumbnail());


                txt_title.setText(String.format("@%s", videoItem.getPostedBy()));
                userName.setText(videoItem.getPostedBy());

                String videoLocation = videoItem.getLocation();
                if (videoLocationLay != null && txtVideoLocation != null) {
                    if (!TextUtils.isEmpty(videoLocation)) {
                        txtVideoLocation.setText(videoLocation.trim());
                       // videoLocationLay.setVisibility(View.VISIBLE);
                    } else {
                        txtVideoLocation.setText("");
                        //videoLocationLay.setVisibility(View.GONE);
                    }
                }

                if (btnPromoCta != null && txtPromoCtaLabel != null) {
                    android.content.Context promoContext = itemView.getContext();
                    String promoUrl = videoItem.getPromotionUrl();
                    String promoCta = videoItem.getPromotionCta();
                    if (TextUtils.isEmpty(promoUrl)) {
                        com.app.utils.PromotionLinkManager.PromotionLink localPromo =
                                com.app.utils.PromotionLinkManager.getLinkForVideo(promoContext, videoItem.getVideoId());
                        if (localPromo != null) {
                            promoUrl = localPromo.getUrl();
                            promoCta = localPromo.getCtaKey();
                        }
                    }
                    if (!TextUtils.isEmpty(promoUrl)) {
                        final String targetUrl = com.app.utils.PromotionLinkManager.normalizeUrl(promoUrl);
                        txtPromoCtaLabel.setText(com.app.utils.PromotionLinkManager.getCtaDisplayText(promoContext, promoCta));
                        btnPromoCta.setVisibility(View.VISIBLE);
                        btnPromoCta.setOnClickListener(v -> {
                            try {
                                Intent browserIntent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(targetUrl));
                                promoContext.startActivity(browserIntent);
                            } catch (Exception e) {
                                Log.e(TAG, "Failed to open promo url: " + targetUrl, e);
                            }
                        });
                    } else {
                        txtPromoCtaLabel.setText(R.string.cta_shop_now);
                        btnPromoCta.setVisibility(View.VISIBLE);
                        btnPromoCta.setOnClickListener(null);
                    }
                }

                txt_heart_count.setText(videoItem.getLikes());
                txt_gift_count.setText(videoItem.getVideoGiftCounts());
                txt_comment_count.setText(videoItem.getVideoCommentCounts());
                // Don't restart gift overlay on normal rebind; send flow triggers it via payload.

                if(videoItem.getRepostCount()!=null){
                    repostcount.setText("" +videoItem.getRepostCount());
                }
                else{
                    repostcount.setText("0");
                }

                // Cap expanded caption height; longer text scrolls inside descriptionScroll.
                applyCaptionMaxHeight(txt_description, descriptionScroll);
                // ExpandableSpannableHelper.setExpandableText(txt_description_new, videoItem.getVideoDescription(), 2);
                String getHash = videoItem.getVideoDescription();
                String fullText = videoItem.getVideoDescription();
                //   boolean isExpanded = videoItem.isExpanded();
                // txt_description.setIsLinkable(true);



                // txt_description.setText(getHash); - commentes on oct17


                // Check if text setup was already done for this view (using tag)
                String setupTag = (String) txt_description.getTag(R.id.txt_description);
                String currentDescription = videoItem.getVideoDescription();

                if (setupTag == null || !setupTag.equals(currentDescription)) {
                    // Mark that we're setting up this description
                    txt_description.setTag(R.id.txt_description, currentDescription);

                    String originalDescription = videoItem.getVideoDescription();
                    final String[] detectedLang = {""};        // store detected language globally
                    final String[] translatedText = {""};      // store translated text
                    final String[] originalText = {originalDescription};
                    final boolean[] showingOriginal = {true};  // start with original shown

                    txt_description.setIsLinkable(true);
                    txt_description.setIsEndEllipsable(true);
                    txt_description.setMaxLines(2);


                    TranslateUtil.translateText(originalDescription, "en", new TranslateUtil.TranslationCallback() {
                        @Override
                        public void onTranslated(String translated, String original, String lang) {
                            if (translated != null) {
                                Log.d("TranslatedText", "Translated: " + translated);
                                Log.d("TranslatedText", "Original: " + original);
                                Log.d("TranslatedText", "Detected Language: " + lang);

                                detectedLang[0] = lang;
                                translatedText[0] = translated;
                                originalText[0] = original;

                                // UI updates on main thread
                                mActivity.runOnUiThread(() -> {
                                    // Always show original text initially
                                    //txt_description.setText(originalText[0]);
                                    // applyTextDirection(txt_description, lang);
                                    applyReadMoreIfNeeded(txt_description, originalText[0]);

                                    if ("en".equals(lang)) {
                                        // English → hide toggle button
                                        txt_translated_content.setVisibility(View.GONE);
                                    } else {
                                        // Arabic or other → show toggle button
                                        txt_translated_content.setVisibility(View.VISIBLE);
                                        txt_translated_content.setText(mActivity.getString(R.string.show_translated_content));
                                    }

                                    // Apply "See More / See Less"
                              /*  txt_description.post(() -> {
                                    Layout layout = txt_description.getLayout();
                                    if (layout != null && layout.getLineCount() > 2) {
                                        addReadMore(txt_description.getText().toString(), txt_description);
                                    }
                                });*/
                                });
                            } else {
                                Log.e("TranslatedText", "Translation failed");
                            }
                        }
                    });

                    // Translation toggle click
                    txt_translated_content.setOnClickListener(v -> {
                        if (showingOriginal[0]) {
                            // Show translated text
                            //txt_description.setText(translatedText[0]);
                            // applyTextDirection(txt_description, detectedLang[0]);
                            applyReadMoreIfNeeded(txt_description, translatedText[0]);
                            txt_translated_content.setText(mActivity.getString(R.string.show_original_content));
                            showingOriginal[0] = false;
                        } else {
                            // Show original text
                            //txt_description.setText(originalText[0]);
                            // applyTextDirection(txt_description, detectedLang[0]);
                            applyReadMoreIfNeeded(txt_description, originalText[0]);
                            txt_translated_content.setText(mActivity.getString(R.string.show_translated_content));
                            showingOriginal[0] = true;
                        }

                    });

                    txt_description.setOnTextLinkClickListener((textView, clickedString) -> {
                        if (clickedString.contains("#") && clickedString.startsWith("#")) {
                            String hashtag = clickedString.substring(1);
                            Intent intent = new Intent(mActivity, VideoListActivity.class);
                            intent.putExtra(Constants.TAG_TITLE, hashtag);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_RELATED_HASHTAG);
                            mActivity.startActivity(intent);
                            clickListener.onItemClicked(false, getAbsoluteAdapterPosition(), Constants.TAG_PLAYBACK);
                        }
                    });

                    // More/Less handled by LinkEllipseTextView (primary color + click).
                    txt_description.setOnTextMoreClickListener(null);
                }

               /* String setupTag = (String) txt_description.getTag(R.id.txt_description);
                String currentDescription = videoItem.getVideoDescription();

                if (setupTag == null || !setupTag.equals(currentDescription)) {
                    txt_description.setTag(R.id.txt_description, currentDescription);

                    String originalDescription = videoItem.getVideoDescription();
                    final String[] detectedLang = {""};
                    final String[] translatedText = {""};
                    final String[] originalText = {originalDescription};
                    final boolean[] showingOriginal = {true};
                    final boolean[] isExpanded = {false};

                    txt_description.setIsLinkable(true);
                    txt_description.setIsEndEllipsable(true);
                    txt_description.setMaxLines(2);

                    // helper to remove previously appended markers (More / Less)
                    final java.util.function.Function<String, String> stripMarkers = (s) -> {
                        if (s == null) return "";
                        // Remove trailing "..More", " More", " Less", "Less", "…More" etc.
                        return s.replaceAll("\\s*(\\.\\.|…)?\\s*(More|Less)\\s*$", "");
                    };

                    // Helper method to update description text with More/Less toggle
                    Runnable updateDescription = () -> {
                        String baseText = showingOriginal[0] ? originalText[0] : translatedText[0];
                        if (baseText == null) {
                            txt_description.setText("");
                            return;
                        }

                        // Ensure we start from clean base (no leftover " More"/" Less")
                        String cleanBase = stripMarkers.apply(baseText);

                        txt_description.setIsEndEllipsable(true);
                        txt_description.setMaxLines(isExpanded[0] ? Integer.MAX_VALUE : 2);
                        txt_description.setText(cleanBase);

                        // measure and then append marker if needed
                        txt_description.post(() -> {
                            Layout layout = txt_description.getLayout();
                            if (layout != null && layout.getLineCount() > 2) {
                                if (isExpanded[0]) {
                                    txt_description.setIsEndEllipsable(false);
                                    txt_description.setMaxLines(Integer.MAX_VALUE);
                                    txt_description.setText(cleanBase + " Less");
                                } else {
                                    txt_description.setIsEndEllipsable(true);
                                    txt_description.setMaxLines(2);
                                    txt_description.setText(cleanBase + " More");
                                }
                            } else {
                                // fits without truncation -> show plain base text
                                txt_description.setIsEndEllipsable(false);
                                txt_description.setMaxLines(Integer.MAX_VALUE);
                                txt_description.setText(cleanBase);
                            }
                        });
                    };

                    // Translation API call
                    TranslateUtil.translateText(originalDescription, "en", new TranslateUtil.TranslationCallback() {
                        @Override
                        public void onTranslated(String translated, String original, String lang) {
                            mActivity.runOnUiThread(() -> {
                                detectedLang[0] = lang;
                                translatedText[0] = (translated != null) ? translated : "";
                                originalText[0] = original != null ? original : originalText[0];
                                showingOriginal[0] = true;
                                isExpanded[0] = false;

                                if ("en".equals(lang)) {
                                    txt_translated_content.setVisibility(View.GONE);
                                } else {
                                    txt_translated_content.setVisibility(View.VISIBLE);
                                    txt_translated_content.setText(mActivity.getString(R.string.show_translated_content));
                                }

                                updateDescription.run();
                            });
                        }
                    });

                    // Toggle translation click
                    txt_translated_content.setOnClickListener(v -> {
                        showingOriginal[0] = !showingOriginal[0];
                        isExpanded[0] = false;

                        if (showingOriginal[0]) {
                            txt_translated_content.setText(mActivity.getString(R.string.show_translated_content));
                        } else {
                            txt_translated_content.setText(mActivity.getString(R.string.show_original_content));
                        }

                        updateDescription.run();
                    });

                    // Handle "More" / "Less" toggle
                    txt_description.setOnTextMoreClickListener((textView, clickedString) -> {
                        isExpanded[0] = !isExpanded[0];
                        updateDescription.run();
                    });

                    // Hashtag click
                    txt_description.setOnTextLinkClickListener((textView, clickedString) -> {
                        if (clickedString.contains("#") && clickedString.startsWith("#")) {
                            String hashtag = clickedString.substring(1);
                            Intent intent = new Intent(mActivity, VideoListActivity.class);
                            intent.putExtra(Constants.TAG_TITLE, hashtag);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_RELATED_HASHTAG);
                            mActivity.startActivity(intent);
                            clickListener.onItemClicked(false, getAbsoluteAdapterPosition(), Constants.TAG_PLAYBACK);
                        }
                    });

                    // Show original description immediately while translation loads
                    updateDescription.run();
                }*/

                final GestureDetector gestureDetector = new GestureDetector(itemView.getContext(), new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        if(GetSet.isLogged()) {
                            if (!Boolean.TRUE.equals(videoItem.getIsLiked())) {
                                if (!likePrevent) {
                                    likePrevent = true;
                                    clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_LIKE);
                                    heartFun(getAbsoluteAdapterPosition());
                                }

                            }
                            icFavHeart.setVisibility(VISIBLE);

                            icFavHeart.addAnimatorListener(new Animator.AnimatorListener() {
                                @Override
                                public void onAnimationStart(Animator animation) {
                                    Timber.i("onAnimationStart:");
                                }

                                @Override
                                public void onAnimationEnd(Animator animation) {
                                    Timber.i("onAnimationEnd");
                                    icFavHeart.clearAnimation();
                                    icFavHeart.setVisibility(GONE);
                                }

                                @Override
                                public void onAnimationCancel(Animator animation) {
                                    Timber.i("onAnimationCancel");
                                    icFavHeart.clearAnimation();
                                    icFavHeart.setVisibility(GONE);

                                }

                                @Override
                                public void onAnimationRepeat(Animator animation) {
                                    Timber.i("onAnimationRepeat");
                                }
                            });

                            icFavHeart.post(() -> {
                                icFavHeart.playAnimation();
                                icFavHeart.startAnimation(AnimationUtils.loadAnimation(itemView.getContext(), R.anim.heart_animation)); // need clear animation
                            });
                        }

                        return super.onDoubleTap(e);
                    }

                    @Override
                    public boolean onSingleTapConfirmed(MotionEvent e) {
                        if (icFavHeart.getVisibility() != VISIBLE) {
                            clickListener.onItemClicked(null, 0, Constants.TAG_SINGLE_TAP);
                        }
                        return super.onSingleTapConfirmed(e);
                    }
                });


                //Added for sep9 for livestreaming
                teststreaming.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Toast.makeText(mActivity , mActivity.getString(R.string.come_soon) , Toast.LENGTH_SHORT).show();
                        //For testing I added static username
                       /* Log.e(TAG, "TestLiveStreaming ");
                        Log.e(TAG, "userId :  " + GetSet.getUserId());
                        Log.e(TAG, "userName :  " + GetSet.getName());
                        signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
                            Log.e(TAG, "Error code : " + errorCode + "," + message);
                            if (errorCode == 0 || errorCode == 6000111) {
                                Intent giftIntent = new Intent(mActivity, StartLiveActivity.class);
                                giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(giftIntent);
                            }
                        });*/
                       /* Intent giftIntent = new Intent(mActivity, PkLiveStreamingActivity.class);
                        mActivity.startActivity(giftIntent);*/
                    }
                });


                likeLay.setOnTouchListener((v, event) -> {
                    gestureDetector.onTouchEvent(event);
                    return true;
                });

                audioLay.setVisibility(View.GONE);
                musicLay.setVisibility(View.GONE);

                txtAudioTitle.setSelected(false);

                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) bottomLay.getLayoutParams();
                HomeResponse.Soundtracks soundtracks = videoItem.getSoundtracks();
                // Photo posts: always show musicLay. Videos: only when sound_id is present.
                final boolean showMusicLay = isPhotoPost
                        || (soundtracks != null && !TextUtils.isEmpty(soundtracks.getSoundId()));
                if (showMusicLay) {
                    params.bottomMargin = 0;
                    audioLay.setVisibility(GONE);
                    musicLay.setVisibility(View.VISIBLE);
                    txtAudioTitle.setSelected(true);
                    String soundName = "";
                    if (soundtracks != null) {
                        if (!TextUtils.isEmpty(soundtracks.getSoundBy())) {
                            soundName = mActivity.getResources().getString(R.string.original_audio_by) + " " +
                                    soundtracks.getSoundBy();
                        } else if (!TextUtils.isEmpty(soundtracks.getTitle())) {
                            soundName = soundtracks.getTitle();
                        }
                    }
                    if (TextUtils.isEmpty(soundName)) {
                        soundName = mActivity.getResources().getString(R.string.original_audio_by);
                    }
                    LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) txtAudioTitle.getLayoutParams();
                    if (soundName.length() <= 30) {
                        layoutParams.width = (int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0) * 0.4);
//                        txtAudioTitle.setMaxWidth((int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0) * 0.4));
                    } else {
                        layoutParams.width = (int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0) * 0.6);
//                        txtAudioTitle.setMaxWidth((int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0)));
                    }
                    txtAudioTitle.setLayoutParams(layoutParams);
                    txtAudioTitle.setText(soundName);
                } else {
                    //commented on jan9  params.bottomMargin = (int) mActivity.getResources().getDimension(R.dimen.activity_vertical_margin);
                }
                //commented on jan9 bottomLay.setLayoutParams(params);

                giftLay.setOnClickListener(v -> {
                    App.preventMultipleClick(giftLay);
                    Toast.makeText(mActivity , mActivity.getString(R.string.come_soon) , Toast.LENGTH_SHORT).show();

                   /* if (GetSet.getUserId() != null && GetSet.getUserId().equals(videoItem.getPublisherId())) {
                        Intent giftIntent = new Intent(mActivity, ConvertGiftActivity.class);
                        giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(giftIntent);
                    } else {
                        if (clickListener != null) {
                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_GIFT);
                        }
                        SelectedVideoPosition = getAbsoluteAdapterPosition();
                        openGiftDialogNew();
                    }*/
                });

                videoCommentLay.setOnClickListener(v -> {
                    App.preventMultipleClick(videoCommentLay);
                    if (clickListener != null) {
                        App.preventMultipleClick(videoCommentLay);
                        // Do not force shrink on click; let onSlide drive scaling continuously
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_COMMENT);
                        openCommentList(videoItem.getPublisherId(), videoItem.getVideoId(), getAbsoluteAdapterPosition(), leftSideView);
                    }
                });

                repostLay.setOnClickListener(v->{
                    App.preventMultipleClick(repostLay);

                    if(GetSet.isIsLogged()){
                        if(clickListener!=null){
                            App.preventMultipleClick(repostLay);
                            if(isReposted){
                                callRepostAPI(videoItem.getVideoId(), "", "delete");
                            }
                            else{
                                callRepostAPI(videoItem.getVideoId(), "", "create");
                            }

                        }}
                    else{
                        loginview();
                    }
                });

                progressBar.setVisibility(GONE);
             /*   heartLay.setOnClickListener(v -> {

                    if (!likePrevent) {
                        String abc = videoItem.getLikes();
                        int inum = Integer.parseInt(abc);
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_LIKE);
                        likePrevent = true;
                        heartFun(getAbsoluteAdapterPosition());
                        if (!videoItem.getIsLiked()) {
                            // txt_heart_count.setVisibility(View.INVISIBLE);

                            // txt_heart_count.setVisibility(View.INVISIBLE);

                            if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect))) {

                                String aq = String.valueOf(inum + 1);
                                heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2));
                                txt_heart_count.setText(aq);
                            } else {
                                heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect));
                                txt_heart_count.setText(String.valueOf(inum));
                            }


                        } else {
                            if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2))) {
                                String aq = String.valueOf(inum - 1);
                                heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect));
                                txt_heart_count.setText(aq);
                            } else {
                                heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2));
                                txt_heart_count.setText(String.valueOf(inum));

                            }
                        }

                    } else {
                        Log.d(TAG, "onBind: not_view");
                        if (Constants.Login_method.equals("skip")) {
                            loginview();
                        }

                    }
                });
*/

                heartLay.setOnClickListener(v -> {
                    int adapterPosition = getAbsoluteAdapterPosition();
                    if (adapterPosition == RecyclerView.NO_POSITION) return;

                    if (!likePrevent) {
                        String abc = videoItem.getLikes();
                        int inum = 0;
                        try {
                            inum = Integer.parseInt(abc);
                        } catch (NumberFormatException e) {
                            inum = 0;
                        }

                        // Notify external listener (your existing network / analytics entry point)
                        clickListener.onItemClicked(videoItem, adapterPosition, Constants.TAG_LIKE);

                        // Prevent rapid double taps (keeps your existing guard)
                        likePrevent = true;

                        // Local helper that you already use
                        heartFun(adapterPosition);

                        // Compute new liked state and new count based on current model
                        boolean currentlyLiked = Boolean.TRUE.equals(videoItem.getIsLiked());

                        boolean newLikedState = !currentlyLiked;
                        int newCount = inum;
                        if (newLikedState) newCount = inum + 1;
                        else newCount = Math.max(inum - 1, 0);

                        // Update model (so later views / logic read correct state)
                        try {
                            videoItem.setIsLiked(newLikedState);
                            videoItem.setLikes(String.valueOf(newCount));
                        } catch (Exception ignored) {
                            // If setters aren't present, we still update UI and send payload below.
                        }

                        // ---- Update UI immediately (same look-and-feel as your existing code) ----
                        try {
                            if (!currentlyLiked) {
                                // was not liked
                                if (heart.getDrawable().getConstantState() != mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect).getConstantState()) {
                                    // if drawable differs, still set to selected and increment
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2));
                                    txt_heart_count.setText(String.valueOf(newCount));
                                } else {
                                    // same branch as your old logic: toggle to selected and show increment
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2));
                                    txt_heart_count.setText(String.valueOf(newCount));
                                }
                            } else {
                                // was liked
                                if (heart.getDrawable().getConstantState() != mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2).getConstantState()) {
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2));
                                    txt_heart_count.setText(String.valueOf(inum));
                                } else {
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect));
                                    txt_heart_count.setText(String.valueOf(newCount));
                                }
                            }
                        } catch (Exception e) {
                            // Fallback: just set icon and count
                            heart.setImageDrawable(newLikedState ? mActivity.getResources().getDrawable(R.drawable.heart_new_selected_2)
                                    : mActivity.getResources().getDrawable(R.drawable.vlop_heart_unselect));
                            txt_heart_count.setText(String.valueOf(newCount));
                        }

                        // Keep visibility same as before
                        heart.setVisibility(View.VISIBLE);
                        txt_heart_count.setVisibility(View.VISIBLE);

                        // ---- Send partial update payload so adapter does NOT full-rebind the item ----
                        Bundle payload = new Bundle();
                        payload.putString("likes_count", String.valueOf(newCount));
                        payload.putString("likes_status", String.valueOf(newLikedState));
                        // IMPORTANT: use adapterPosition from getAbsoluteAdapterPosition() to be safe
                        notifyItemChanged(adapterPosition, payload);

                        // Note: your clickListener already triggers server request. When server confirms,
                        // it should also call notifyItemChanged(pos, payloadFromServer) — that will also
                        // be handled as a partial update and won't rebind description.
                    } else {
                        Log.d(TAG, "onBind: not_view");
                        if (Constants.Login_method.equals("skip")) {
                            loginview();
                        }
                    }
                });

                // Normal long-press opens HomeBottomDialog (same as more button)
                parentLay.setOnLongClickListener(v -> {
                    if (Constants.Login_method.equals("skip")) {
                        loginview();
                        return true;
                    }
                    App.preventMultipleClick(parentLay);
                    HomeBottomDialog bottomDialog = new HomeBottomDialog(mActivity);
                    bottomDialog.openMenu(mHomeApiResponse, getAbsoluteAdapterPosition(), this);
                    return true;
                });

                liveStreaming.setVisibility(Constants.ADDON_LIVE_STREAM ? View.VISIBLE : View.GONE);
                //Addon Live Stream
                liveStreaming.setOnClickListener(v -> {

                    if (Constants.Login_method.equals("skip")) {
                        loginview();
                    } else {
                        /*Intent liveStreaming = new Intent(mActivity, StreamListActivity.class);
                        liveStreaming.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                        liveStreaming.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                        liveStreaming.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                        liveStreaming.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                        liveStreaming.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                        mActivity.startActivity(liveStreaming);*/
                    }
                });

                moreLay.setOnClickListener(v -> {
                    if (Constants.Login_method.equals("skip")) {
                        loginview();
                    } else {
                        App.preventMultipleClick(moreLay);
                        HomeBottomDialog bottomDialog = new HomeBottomDialog(mActivity);
                        bottomDialog.openMenu(mHomeApiResponse, getAbsoluteAdapterPosition(), this);
                    }
                });

               /*commented by shankari
                if (videoItem.getSoundtracks().getSoundId() == null)
                    lottieAudio.setVisibility(View.GONE);
                else if (videoItem.getSoundtracks().getSoundId().equals(""))
                    lottieAudio.setVisibility(View.GONE);
                else
                    lottieAudio.setVisibility(View.VISIBLE);*/

                audioLay.setOnClickListener(v -> {
                    App.preventMultipleClick(audioLay);
                    /*if (videoItem.getPublisherId() != null) {
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), "sound");
                    }*/

                    HomeResponse.Soundtracks st = videoItem.getSoundtracks();
                    if (st != null && st.isUseAudio() && !TextUtils.isEmpty(st.getSoundId())) {
                        HomeResponse.Result item = videoItem;
                        //    clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_SOUND);
                        MusicListResponse.Result musicItem = buildMusicItemFromVideo(item);
                        Intent intent = new Intent(mActivity, VideoListActivity.class);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_MUSIC);
                        intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(musicItem));
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivityForResult(intent, Constants.MUSIC_REQUEST_CODE);
                    } else {
                        App.makeToast(mActivity.getString(R.string.audio_disabled_description));
                    }
                });

                musicLay.setOnClickListener(v -> {
                    App.preventMultipleClick(musicLay);
                    /*if (videoItem.getPublisherId() != null) {
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), "sound");
                    }*/

                    HomeResponse.Soundtracks st = videoItem.getSoundtracks();
                    if (st != null && st.isUseAudio() && !TextUtils.isEmpty(st.getSoundId())) {
                        HomeResponse.Result item = videoItem;
                        //    clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_SOUND);
                        MusicListResponse.Result musicItem = buildMusicItemFromVideo(item);
                        Intent intent = new Intent(mActivity, VideoListActivity.class);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_MUSIC);
                        intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(musicItem));
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivityForResult(intent, Constants.MUSIC_REQUEST_CODE);
                    } else {
                        App.makeToast(mActivity.getString(R.string.audio_disabled_description));
                    }
                });

                profileFollowIcon.setOnClickListener(v -> {
                    Log.d(TAG, "yessss: ");
                    getProfile(GetSet.getUserId(), videoItem.getPublisherId(), profileFollowIcon, videoItem, getAbsoluteAdapterPosition(), followButton);
                    // getProfile(GetSet.getUserId(), videoItem.getPublisherId(), profileFollowIcon, videoItem, getAbsoluteAdapterPosition(), followButton2);

                });

                followButton.setOnClickListener(v -> {
                    getProfile(GetSet.getUserId(), videoItem.getPublisherId(), profileFollowIcon, videoItem, getAbsoluteAdapterPosition(), followButton);
                });

//                followButton2.setOnClickListener(v -> {
//                    getProfile(GetSet.getUserId(), videoItem.getPublisherId(), profileFollowIcon, videoItem, getAbsoluteAdapterPosition(), followButton2);
//
//                });

                profileImage.setOnClickListener(v -> {
                    if (videoItem.getPublisherId() != null) {
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                    }
                });

//                profileImageNew.setOnClickListener(v -> {
//                    if (videoItem.getPublisherId() != null) {
//                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
//                    }
//                });
                profileImageNew.setOnClickListener(v -> {
                    if (videoItem.getPublisherId() != null) {

                        // ✅ Easy way to hide views directly
                        View imageButton = ((Activity) v.getContext()).findViewById(R.id.imageButton);
                        View relativeLive = ((Activity) v.getContext()).findViewById(R.id.relativeLive);
                        View toplay = ((Activity) v.getContext()).findViewById(R.id.toplay);

                        if (imageButton != null) imageButton.setVisibility(View.GONE);
                        if (relativeLive != null) relativeLive.setVisibility(View.GONE);


                        // ✅ Open profile activity
                        Intent intent = new Intent(v.getContext(), OthersProfileActivity.class);
                        intent.putExtra(Constants.TAG_USER_ID, videoItem.getPublisherId());
                        intent.putExtra(Constants.TAG_USER_NAME, videoItem.getPostedBy());
                        v.getContext().startActivity(intent);
                    }
                });

                profileImage.setOnClickListener(v -> {
                    if (videoItem.getPublisherId() != null) {
                        // ✅ Easy way to hide views directly
                        View imageButton = ((Activity) v.getContext()).findViewById(R.id.imageButton);
                        View relativeLive = ((Activity) v.getContext()).findViewById(R.id.relativeLive);
                        View toplay = ((Activity) v.getContext()).findViewById(R.id.toplay);

                        if (imageButton != null) imageButton.setVisibility(View.GONE);
                        if (relativeLive != null) relativeLive.setVisibility(View.GONE);

                        // ✅ Open profile activity
                        Intent intent = new Intent(v.getContext(), OthersProfileActivity.class);
                        intent.putExtra(Constants.TAG_USER_ID, videoItem.getPublisherId());
                        intent.putExtra(Constants.TAG_USER_NAME, videoItem.getPostedBy());
                        v.getContext().startActivity(intent);
                    }
                });


                txt_title.setOnClickListener(v -> {
                    if (Constants.FOR_YOU.equals(apiType)) {
                        String playtype = videoItem.getPlaytype();
                        if (Constants.TAG_VIDEO.equals(playtype) || Constants.TAG_PHOTO.equals(playtype)) {
                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                        }
                    } else {
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                    }
                });

//                userName.setOnClickListener(v -> {
//                    if (apiType.equals(Constants.FOR_YOU)) {
//                        if (videoItem.getPlaytype().equals("video"))
//                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
//                    } else {
//                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
//                    }
//                });

            }
            else {
                clearPhotoSlideshow();
                icFavHeart.setVisibility(View.GONE);
                audioLay.setVisibility(View.GONE);
                /*requestManager
                        .load(videoItem.getStreamThumbnail() != null ? videoItem.getStreamThumbnail() : R.drawable.novideo_placeholder)
                        .fitCenter()
                        .into(video_thumbnail);*/
            /*    Glide.with(mActivity).load(videoItem.getStreamThumbnail() != null ? videoItem.getStreamThumbnail() : R.drawable.novideo_placeholder)
                        .fitCenter()
                        .into(video_thumbnail);*/

                Glide.with(mActivity).load(videoItem.getStreamThumbnail())
                        .into(video_thumbnail);

                leftSideView.setVisibility(View.GONE);
                //  leftSideVieww.setVisibility(View.GONE);

                if ("Button".equals(videoItem.getLink_type())) {
                    parentLay.setOnLongClickListener(v -> {
                        return false;
                    });
                    txt_title.setOnClickListener(v -> {
                        return;
                    });
                    userName.setOnClickListener(v -> {
                        return;
                    });
                    add_button.setVisibility(View.VISIBLE);
                    Log.d(TAG, "onBind: textcolor" + videoItem.getText_color());
                    add_button.setTextColor(Color.parseColor(videoItem.getText_color()));
                    add_button.setBackgroundColor(Color.parseColor(videoItem.getButton_color()));
                    frame.setVisibility(View.GONE);
                } else {
                    parentLay.setOnLongClickListener(v -> {
                        return false;
                    });
                    txt_title.setOnClickListener(v -> {
                        return;
                    });
                    userName.setOnClickListener(v -> {
                        return;
                    });
                    frame.setVisibility(View.VISIBLE);
                    add_button.setVisibility(View.GONE);
                }

                txt_title.setText(videoItem.getPostedBy());
                userName.setText(videoItem.getPostedBy());
                //  txt_description.setText(videoItem.getVideoDescription());

                audio_url = videoItem.getAndroidUrl();
                Log.d(TAG, "onBind_audio_url: " + audio_url);


            }


              /*  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    Bitmap bitmap = Bitmap.createBitmap(blurframe.getWidth(), blurframe.getHeight(), Bitmap.Config.ARGB_8888);
                    blurframe.draw(new Canvas(bitmap));

                    RenderScript renderScript = RenderScript.create(mActivity);
                    Allocation input = Allocation.createFromBitmap(renderScript, bitmap);
                    Allocation output = Allocation.createTyped(renderScript, input.getType());
                    ScriptIntrinsicBlur blurScript = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
                    blurScript.setRadius(10f); // Set blur radius
                    blurScript.setInput(input);
                    blurScript.forEach(output);
                    output.copyTo(bitmap);

                    blurframe.setBackground(new BitmapDrawable(mActivity.getResources(), bitmap));
                    renderScript.destroy();
                }*/

           /* float radius = 20f;
            View decorView = mActivity.getWindow().getDecorView();
            ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);
            Drawable windowBackground = decorView.getBackground();
            blurredBackground.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                    .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                    .setBlurRadius(radius)
                    .setBlurEnabled(true);*/

            Log.e(TAG, "SHANKARI : " + videoItem.getStreamThumbnail());
           /* Glide.with(mActivity).load(videoItem.getStreamThumbnail())
                    .centerCrop()
                    .into(video_thumbnail);*/

       /*     Glide.with(mActivity).load(videoItem.getStreamThumbnail())
                    .fitCenter()
                    .into(video_thumbnail);
*/

            Glide.with(mActivity).load(videoItem.getStreamThumbnail())
                    .into(video_thumbnail);
         /*   Blurry.with(mActivity)
                    .radius(10) // Adjust the radius for desired blur effect
                    .sampling(2) // Adjust for better performance if needed
                    .async()
                    .capture(video_thumbnail)
                    .into(blurredBackground);*/

            /*video_thumbnail.setDrawingCacheEnabled(true);
            video_thumbnail.buildDrawingCache(true);

            video_thumbnail.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    video_thumbnail.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                    Bitmap bitmap = getBitmapFromView(video_thumbnail);
                    if (bitmap != null) {
                        Bitmap blurredBitmap = BlurBuilder.blur(mActivity, bitmap);
                        blurredBackground.setImageBitmap(blurredBitmap);
                    }
                }
            });
*/

            add_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoItem.getAndroidUrl()));
                        mActivity.startActivity(browserIntent);
                        Log.d(TAG, "onClick_browserIntent: " + browserIntent);
                    } catch (Exception e) {
                        Toasty.error(mActivity, R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
                    }
                }
            });
            toggleAssets(globalAssetsVisible);
        }

        /** Stop timer only — keep urls/index/dots for resume after scroll-away. */
        void pausePhotoSlideshow() {
            if (photoSlideRunnable != null) {
                photoSlideHandler.removeCallbacks(photoSlideRunnable);
                photoSlideRunnable = null;
            }
        }

        /** Full reset when recycling or binding a non-photo item. */
        void clearPhotoSlideshow() {
            pausePhotoSlideshow();
            photoSlideIndex = 0;
            photoSlideUrls.clear();
            boundPhotoItem = null;
            hidePhotoDots();
        }

        /** @deprecated use pause/clear; kept as alias for call sites expecting stop. */
        private void stopPhotoSlideshow() {
            pausePhotoSlideshow();
            photoSlideIndex = 0;
            photoSlideUrls.clear();
            hidePhotoDots();
        }

        /** Auto-advance cover image for playtype=photo posts. */
        private void startPhotoSlideshow(HomeResponse.Result videoItem) {
            pausePhotoSlideshow();
            photoSlideUrls.clear();
            photoSlideIndex = 0;
            if (videoItem == null || video_thumbnail == null) return;
            boundPhotoItem = videoItem;
            final java.util.List<HomeResponse.Image> images = videoItem.getImages();
            if (images != null) {
                for (HomeResponse.Image img : images) {
                    if (img != null && !TextUtils.isEmpty(img.getImage_url())) {
                        photoSlideUrls.add(img.getImage_url());
                    }
                }
            }
            if (photoSlideUrls.isEmpty() && !TextUtils.isEmpty(videoItem.getStreamThumbnail())) {
                photoSlideUrls.add(videoItem.getStreamThumbnail());
            }
            if (photoSlideUrls.isEmpty()) {
                hidePhotoDots();
                return;
            }

            int seconds = videoItem.getSlideDuration() != null && videoItem.getSlideDuration() > 0
                    ? videoItem.getSlideDuration() : 3;
            photoSlideDelayMs = seconds * 1000L;

            setupPhotoDots(photoSlideUrls.size());
            showPhotoAt(0, false);

            if (photoSlideUrls.size() <= 1) return;
            schedulePhotoAutoAdvance();
        }

        /**
         * Called when the row is attached again after scrolling away.
         * Restores dots + auto-advance without requiring a full onBind.
         */
        void resumePhotoSlideshow() {
            if (boundPhotoItem == null || !Constants.TAG_PHOTO.equals(boundPhotoItem.getPlaytype())) {
                return;
            }
            if (photoSlideUrls.isEmpty()) {
                startPhotoSlideshow(boundPhotoItem);
                return;
            }
            ensurePhotoCoverVisible();
            if (photoDotsLay != null && photoDotsLay.getChildCount() != photoSlideUrls.size()
                    && photoSlideUrls.size() > 1) {
                setupPhotoDots(photoSlideUrls.size());
            }
            updatePhotoDots(photoSlideIndex);
            syncPhotoDotsVisibility(globalAssetsVisible);
            loadPhotoSlide(photoSlideUrls.get(photoSlideIndex));
            if (photoSlideUrls.size() > 1) {
                schedulePhotoAutoAdvance();
            }
        }

        /**
         * Home-feed covers fill the player area (under the status bar). Thumbnail files are often
         * not portrait even when the video is, so image size cannot be used. Landscape playback
         * switches this back to fitCenter once the video size is known.
         */
        private void loadVideoCover(String url) {
            if (video_thumbnail == null || TextUtils.isEmpty(url)) return;
            boolean homeFeed = mActivity == null
                    || !"MultipleVideoActivity".equals(mActivity.getClass().getSimpleName());
            video_thumbnail.setScaleType(homeFeed
                    ? ImageView.ScaleType.CENTER_CROP
                    : ImageView.ScaleType.FIT_CENTER);
            Glide.with(mActivity)
                    .load(url)
                    .into(video_thumbnail);
        }

        /** Cancel video cover-hide animations and force the photo ImageView on screen. */
        private void ensurePhotoCoverVisible() {
            if (video_thumbnail == null) return;
            video_thumbnail.animate().cancel();
            video_thumbnail.setVisibility(View.VISIBLE);
            video_thumbnail.setAlpha(1f);
            video_thumbnail.setScaleType(ImageView.ScaleType.FIT_CENTER);
            // Do NOT bringToFront() the cover — that stacks the image over leftSideView /
            // bottomLay (profile, likes, caption). Keep overlays above the photo.
            View overlayRoot = itemView.findViewById(R.id.mainLay);
            if (overlayRoot != null) {
                overlayRoot.bringToFront();
            }
            if (leftSideView != null) {
                setSocialOverlayVisibility(leftSideView, globalAssetsVisible);
                if (!isPipChromeHidden()) leftSideView.bringToFront();
            }
            if (bottomLay != null) {
                setSocialOverlayVisibility(bottomLay, globalAssetsVisible);
                if (!isPipChromeHidden() && globalAssetsVisible) bottomLay.bringToFront();
            }
            if (photoDotsLay != null) {
                if (isPipChromeHidden()) {
                    photoDotsLay.setVisibility(View.GONE);
                } else {
                    photoDotsLay.bringToFront();
                }
            }
        }

        private void schedulePhotoAutoAdvance() {
            pausePhotoSlideshow();
            if (photoSlideUrls.size() <= 1) return;
            photoSlideRunnable = () -> {
                // Detached / recycled: pause only — do NOT clear state (resume on attach)
                if (getBindingAdapterPosition() == RecyclerView.NO_POSITION || !isPhotoSlideSafe()) {
                    pausePhotoSlideshow();
                    return;
                }
                showPhotoAt(photoSlideIndex + 1, true);
            };
            photoSlideHandler.postDelayed(photoSlideRunnable, photoSlideDelayMs);
        }

        /** index may be out of range; wraps. restartTimer resets auto-advance after swipe. */
        private void showPhotoAt(int index, boolean restartTimer) {
            if (photoSlideUrls.isEmpty()) return;
            int size = photoSlideUrls.size();
            photoSlideIndex = ((index % size) + size) % size;
            updatePhotoDots(photoSlideIndex);
            loadPhotoSlide(photoSlideUrls.get(photoSlideIndex));
            if (restartTimer) {
                schedulePhotoAutoAdvance();
            }
        }

        /** Exactly one photo step per gesture — never skip / jump feed items. */
        private void manualPhotoSwipe(int delta) {
            if (photoSlideUrls.size() <= 1) return;
            if (delta == 0) return;
            long now = android.os.SystemClock.elapsedRealtime();
            // Short debounce only against duplicate callbacks from the same gesture
            if (now - lastPhotoManualSwipeAtMs < 280L) {
                return;
            }
            lastPhotoManualSwipeAtMs = now;
            // Clamp delta to a single step (never jump multiple images)
            int step = delta > 0 ? 1 : -1;
            showPhotoAt(photoSlideIndex + step, true);
        }

        private void setupPhotoDots(int count) {
            if (photoDotsLay == null) return;
            photoDotsLay.removeAllViews();
            // Indicator only for multi-image photo posts — never for video
            if (count <= 1) {
                photoDotsLay.setVisibility(View.GONE);
                return;
            }
            float density = photoDotsLay.getResources().getDisplayMetrics().density;
            int inactiveSize = Math.round(8 * density);
            int margin = Math.round(4 * density);
            for (int i = 0; i < count; i++) {
                View dot = new View(photoDotsLay.getContext());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(inactiveSize, inactiveSize);
                lp.setMargins(margin, 0, margin, 0);
                lp.gravity = android.view.Gravity.CENTER_VERTICAL;
                dot.setLayoutParams(lp);
                dot.setBackgroundResource(R.drawable.bg_photo_dot_inactive);
                photoDotsLay.addView(dot);
            }
            // Respect current assets visibility
            photoDotsLay.setVisibility(globalAssetsVisible ? View.VISIBLE : View.GONE);
            updatePhotoDots(photoSlideIndex);
        }

        private void updatePhotoDots(int selected) {
            if (photoDotsLay == null || photoDotsLay.getChildCount() == 0) return;
            float density = photoDotsLay.getResources().getDisplayMetrics().density;
            int activeSize = Math.round(11 * density);
            int inactiveSize = Math.round(8 * density);
            int margin = Math.round(4 * density);
            for (int i = 0; i < photoDotsLay.getChildCount(); i++) {
                View dot = photoDotsLay.getChildAt(i);
                boolean active = i == selected;
                int size = active ? activeSize : inactiveSize;
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dot.getLayoutParams();
                if (lp == null) {
                    lp = new LinearLayout.LayoutParams(size, size);
                } else {
                    lp.width = size;
                    lp.height = size;
                }
                lp.setMargins(margin, 0, margin, 0);
                lp.gravity = android.view.Gravity.CENTER_VERTICAL;
                dot.setLayoutParams(lp);
                dot.setBackgroundResource(active
                        ? R.drawable.bg_photo_dot_active
                        : R.drawable.bg_photo_dot_inactive);
            }
        }

        private void hidePhotoDots() {
            if (photoDotsLay == null) return;
            photoDotsLay.removeAllViews();
            photoDotsLay.setVisibility(View.GONE);
        }

        /** Show dots only for multi-image photo posts when assets are visible. */
        private void syncPhotoDotsVisibility(boolean assetsVisible) {
            if (photoDotsLay == null) return;
            boolean show = assetsVisible && photoSlideUrls.size() > 1;
            photoDotsLay.setVisibility(show ? View.VISIBLE : View.GONE);
        }

        private boolean isPhotoSlideSafe() {
            if (mActivity == null || mActivity.isFinishing() || mActivity.isDestroyed()) return false;
            return video_thumbnail != null && video_thumbnail.getWindowToken() != null;
        }

        private void loadPhotoSlide(String url) {
            if (TextUtils.isEmpty(url) || video_thumbnail == null) return;
            if (!isPhotoSlideSafe()) {
                // Bind can run before attach — load once the view is on screen
                video_thumbnail.post(() -> {
                    if (isPhotoSlideSafe() && !photoSlideUrls.isEmpty()
                            && photoSlideIndex >= 0 && photoSlideIndex < photoSlideUrls.size()) {
                        loadPhotoSlideNow(photoSlideUrls.get(photoSlideIndex));
                    }
                });
                return;
            }
            loadPhotoSlideNow(url);
        }

        private void loadPhotoSlideNow(String url) {
            if (video_thumbnail == null || TextUtils.isEmpty(url)) return;
            ensurePhotoCoverVisible();
            try {
                Glide.with(video_thumbnail)
                        .load(url)
                        .fitCenter()
                        .into(video_thumbnail);
            } catch (IllegalArgumentException destroyed) {
                // View/Activity gone — retry via application context without clearing the target
                try {
                    Glide.with(video_thumbnail.getContext().getApplicationContext())
                            .load(url)
                            .fitCenter()
                            .into(video_thumbnail);
                } catch (Exception ignored) {
                    pausePhotoSlideshow();
                }
            } catch (Exception ignored) {
                pausePhotoSlideshow();
            }
        }

        private void openRepostEditSheet(String videoId, String repostText,String UserImage) {
            repostDialog = new Dialog(mActivity);
            repostDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            repostDialog.setContentView(R.layout.repost_edit_sheet);

            Window window = repostDialog.getWindow();
            if (window != null) {


                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));


                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setGravity(Gravity.CENTER);

                // NO DIM BEHIND VIDEO (TikTok style)
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(0f);
            }

            EditText repostEditText = repostDialog.findViewById(R.id.repostEditText);
            TextView saveBtn = repostDialog.findViewById(R.id.repostAddBtn);
            RoundedImageView repostUserImage = repostDialog.findViewById(R.id.repostUserImage);
            ImageView btnExpandRepost = repostDialog.findViewById(R.id.btnExpandRepost);
            View editContainer = repostDialog.findViewById(R.id.editContainer);
            View repostInputRow = repostDialog.findViewById(R.id.repostInputRow);

            String imageUrl = UserImage;
            if (TextUtils.isEmpty(imageUrl)) {
                imageUrl = GetSet.getUserImage();
            }
            Log.d(TAG, "openRepostEditSheet: "+imageUrl);
            Glide.with(mActivity)
                    .load(TextUtils.isEmpty(imageUrl) ? null : imageUrl)
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .into(repostUserImage);

            String prefill = repostText;
            if (prefill == null
                    || prefill.trim().isEmpty()
                    || prefill.equals(mActivity.getString(R.string.add_a_thought))
                    || prefill.equals(mActivity.getString(R.string.you_reposted))) {
                prefill = "";
            }
            repostEditText.setText(prefill);
            repostEditText.setSelection(prefill.length());
            setupExpandableTypingInput(repostEditText, btnExpandRepost, editContainer, repostInputRow,
                    repostUserImage, null, null);

            saveBtn.setOnClickListener(v -> {
                updatedText = repostEditText.getText().toString().trim();
                applyOwnRepostThought(updatedText);
                String ownId = resolveOwnRepostId();
                if (!TextUtils.isEmpty(ownId)) {
                    // iOS edit: must send non-empty repost_id
                    repostId = ownId;
                    callRepostAPI(videoId, updatedText, "edit");
                } else {
                    // iOS create: no repost_id, optional description
                    callRepostAPI(videoId, updatedText, "create");
                }
                App.hideKeyboardActivity(mActivity);
            });

            repostDialog.setCanceledOnTouchOutside(true);
            repostDialog.show();
        }

        private void bindRepostAvatarsFromHome(List<HomeResponse.Result.RepostedData> list) {
            List<RepostChip> chips = new ArrayList<>();
            if (list != null) {
                String me = GetSet.getUserId();
                LinkedHashSet<String> seen = new LinkedHashSet<>();
                RepostChip mine = null;
                List<RepostChip> others = new ArrayList<>();
                for (HomeResponse.Result.RepostedData item : list) {
                    if (item == null) continue;
                    String userId = item.getUserId() != null ? item.getUserId() : item.getUserImage();
                    if (userId == null || !seen.add(userId)) continue;
                    boolean isMine = me != null && me.equals(item.getUserId());
                    RepostChip chip = new RepostChip(item.getUserId(), item.getDisplayName(), item.getUserImage(), item.getDescription(), isMine);
                    if (isMine) mine = chip;
                    else if (others.size() < 3) others.add(chip);
                }
                if (mine != null) chips.add(mine);
                for (RepostChip chip : others) {
                    if (chips.size() >= 3) break;
                    chips.add(chip);
                }
                bindRepostAvatars(chips, uniqueRepostCount(seen.size()));
                return;
            }
            bindRepostAvatars(chips, 0);
        }

        private void bindRepostAvatarsFromResponse(List<RepostResponse.RepostData> list) {
            List<RepostChip> chips = new ArrayList<>();
            if (list != null) {
                String me = GetSet.getUserId();
                LinkedHashSet<String> seen = new LinkedHashSet<>();
                RepostChip mine = null;
                List<RepostChip> others = new ArrayList<>();
                for (RepostResponse.RepostData item : list) {
                    if (item == null) continue;
                    String userId = item.getUserId() != null ? item.getUserId() : item.getUserImage();
                    if (userId == null || !seen.add(userId)) continue;
                    boolean isMine = me != null && me.equals(item.getUserId());
                    RepostChip chip = new RepostChip(item.getUserId(), item.getDisplayName(), item.getUserImage(), item.getDescription(), isMine);
                    if (isMine) mine = chip;
                    else if (others.size() < 3) others.add(chip);
                }
                if (mine != null) chips.add(mine);
                for (RepostChip chip : others) {
                    if (chips.size() >= 3) break;
                    chips.add(chip);
                }
                bindRepostAvatars(chips, uniqueRepostCount(seen.size()));
                return;
            }
            bindRepostAvatars(chips, 0);
        }

        private int uniqueRepostCount(int uniqueFromList) {
            int count = uniqueFromList;
            int pos = getBindingAdapterPosition();
            if (pos >= 0 && pos < mHomeApiResponse.size()) {
                try {
                    int apiCount = Integer.parseInt(mHomeApiResponse.get(pos).getRepostCount());
                    if (apiCount > count) count = apiCount;
                } catch (Exception ignored) {
                }
            }
            return count;
        }

        private String resolveOwnRepostImage() {
            if (!TextUtils.isEmpty(GetSet.getUserImage())) {
                return GetSet.getUserImage();
            }
            return repostUserImage;
        }

        private void bindOwnRepostEditClick(boolean isMine, String videoId) {
            View.OnClickListener openEdit = null;
            if (isMine && videoId != null) {
                openEdit = v -> openRepostEditSheet(videoId, repostDescription, resolveOwnRepostImage());
            }
            if (thoughtBubbleLay != null) {
                thoughtBubbleLay.setOnClickListener(openEdit);
                thoughtBubbleLay.setClickable(isMine);
            }
        }

        private void applyOwnRepostThought(String text) {
            String thought = text != null ? text.trim() : "";
            updatedText = thought;
            repostDescription = thought;
            bindRepostThought(true, thought);
            int pos = getBindingAdapterPosition();
            if (pos >= 0 && pos < mHomeApiResponse.size()) {
                List<HomeResponse.Result.RepostedData> list = mHomeApiResponse.get(pos).getRepostedData();
                if (list != null) {
                    String me = GetSet.getUserId();
                    for (HomeResponse.Result.RepostedData item : list) {
                        if (item != null && me != null && me.equals(item.getUserId())) {
                            item.setDescription(thought);
                            break;
                        }
                    }
                    bindRepostAvatarsFromHome(list);
                }
            }
        }

        private void bindRepostThought(boolean isMine, String description) {
            bindChipThought(thoughtBubbleLay, respostDesc, isMine, description);
        }

        private void bindChipThought(View bubble, TextView text, boolean isMine, String description) {
            if (bubble == null || text == null) return;
            boolean hasDesc = description != null && !description.trim().isEmpty();
            if (isMine) {
                bubble.setVisibility(View.VISIBLE);
                if (hasDesc) {
                    text.setText(description.trim());
                    text.setTextColor(mActivity.getResources().getColor(R.color.colorBlack));
                } else {
                    text.setText(mActivity.getString(R.string.add_a_thought));
                    text.setTextColor(mActivity.getResources().getColor(R.color.colorGrey5));
                }
            } else if (hasDesc) {
                bubble.setVisibility(View.VISIBLE);
                text.setText(description.trim());
                text.setTextColor(mActivity.getResources().getColor(R.color.colorBlack));
            } else {
                bubble.setVisibility(View.GONE);
                text.setText("");
            }
        }

        private void openRepostUserProfile(String userId, String userName) {
            if (TextUtils.isEmpty(userId)) return;
            if (!GetSet.isIsLogged()) {
                loginview();
                return;
            }
            View imageButton = mActivity.findViewById(R.id.imageButton);
            View relativeLive = mActivity.findViewById(R.id.relativeLive);
            if (imageButton != null) imageButton.setVisibility(View.GONE);
            if (relativeLive != null) relativeLive.setVisibility(View.GONE);
            Intent intent = new Intent(mActivity, OthersProfileActivity.class);
            intent.putExtra(Constants.TAG_USER_ID, userId);
            intent.putExtra(Constants.TAG_USER_NAME, userName != null ? userName : "");
            mActivity.startActivity(intent);
        }

        private void bindRepostProfileClick(View view, RepostChip chip) {
            if (view == null) return;
            if (chip == null || TextUtils.isEmpty(chip.userId)) {
                view.setOnClickListener(null);
                view.setClickable(false);
                return;
            }
            view.setClickable(true);
            view.setOnClickListener(v -> openRepostListSheet(currentRepostVideoId()));
        }

        private String currentRepostVideoId() {
            int pos = getBindingAdapterPosition();
            if (pos >= 0 && pos < mHomeApiResponse.size()) {
                return mHomeApiResponse.get(pos).getVideoId();
            }
            return null;
        }

        private void openRepostListSheet(String videoId) {
            if (TextUtils.isEmpty(videoId) || mActivity == null) return;

            View sheetView = LayoutInflater.from(mActivity).inflate(R.layout.repost_users_bottom_sheet, null);
            final BottomSheetDialog dialog = new BottomSheetDialog(mActivity, R.style.VideoCommentNewDialog1);
            dialog.setContentView(sheetView);

            // Match comments bottom sheet height / gap handling so bottom composer is not clipped
            final int screenHeight = mActivity.getResources().getDisplayMetrics().heightPixels;
            final int sheetHeight = (int) (screenHeight * 0.65f);
            final View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
                lp.height = sheetHeight;
                bottomSheet.setLayoutParams(lp);
                bottomSheet.setBackgroundColor(Color.TRANSPARENT);
                bottomSheet.setPadding(0, 0, 0, 0);
                if (bottomSheet.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams marginParams =
                            (ViewGroup.MarginLayoutParams) bottomSheet.getLayoutParams();
                    marginParams.setMargins(0, 0, 0, 0);
                    marginParams.bottomMargin = 0;
                    bottomSheet.setLayoutParams(marginParams);
                }
                ViewParent parent = bottomSheet.getParent();
                if (parent instanceof View) {
                    View parentView = (View) parent;
                    parentView.setPadding(0, 0, 0, 0);
                    if (parentView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams params =
                                (ViewGroup.MarginLayoutParams) parentView.getLayoutParams();
                        params.setMargins(0, 0, 0, 0);
                        params.bottomMargin = 0;
                        parentView.setLayoutParams(params);
                    }
                }
            }
            sheetView.setPadding(0, 0, 0, 0);

            final BottomSheetBehavior<FrameLayout> behavior = dialog.getBehavior();
            behavior.setPeekHeight(sheetHeight);
            behavior.setSkipCollapsed(false);
            // Swipe down dismisses; keep resting height fixed (no expand to full screen)
            behavior.setDraggable(true);
            behavior.setHideable(true);
            behavior.setFitToContents(false);
            behavior.setHalfExpandedRatio(0.65f);
            behavior.setExpandedOffset(Math.max(0, screenHeight - sheetHeight));
            behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheetView, int newState) {
                    if (newState == BottomSheetBehavior.STATE_EXPANDED
                            || newState == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheetView, float slideOffset) {
                }
            });

            TextView subtitle = sheetView.findViewById(R.id.repostsdesc);
            ImageView closeBtn = sheetView.findViewById(R.id.btnCloseReposts);
            SwipeRefreshLayout swipeRefresh = sheetView.findViewById(R.id.repostSwipeRefresh);
            RecyclerView rv = sheetView.findViewById(R.id.repostUserListRv);
            // Match comments sheet: disable nested scrolling so BottomSheet/Coordinator
            // does not steal flings (fixes stuck / jumpy scroll)
            rv.setLayoutManager(new LinearLayoutManager(mActivity));
            rv.setNestedScrollingEnabled(false);
            ViewCompat.setNestedScrollingEnabled(rv, false);
            rv.setHasFixedSize(false);
            rv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            rv.setItemAnimator(null);
            View composerLay = sheetView.findViewById(R.id.addRepostThoughtLay);
            ShapeableImageView composerImage = sheetView.findViewById(R.id.repostComposerImage);
            View commentComposerLay = sheetView.findViewById(R.id.repostCommentComposerLay);
            EditText edtRepostComment = sheetView.findViewById(R.id.edtRepostComment);
            TextView btnSendRepostComment = sheetView.findViewById(R.id.btnSendRepostComment);
            TextView txtRepostCommentMode = sheetView.findViewById(R.id.txtRepostCommentMode);
            ImageView btnExpandRepostComment = sheetView.findViewById(R.id.btnExpandRepostComment);
            ImageView btnRepostCommentEmoji = sheetView.findViewById(R.id.btnRepostCommentEmoji);
            EmojiPickerView repostCommentEmojiPicker = sheetView.findViewById(R.id.repostCommentEmojiPicker);
            View repostCommentInputRow = sheetView.findViewById(R.id.repostCommentInputRow);
            final boolean[] repostComposerExpanded = {false};
            final Runnable[] collapseRepostExpand = {null};
            collapseRepostExpand[0] = setupExpandableTypingInput(edtRepostComment, btnExpandRepostComment,
                    commentComposerLay, repostCommentInputRow, null, btnSendRepostComment,
                    repostComposerExpanded);
            setupRepostCommentEmoji(edtRepostComment, btnRepostCommentEmoji, repostCommentEmojiPicker);

            // Allow composer to draw above the list when lifted over the keyboard
            if (sheetView instanceof ViewGroup) {
                ((ViewGroup) sheetView).setClipChildren(false);
                ((ViewGroup) sheetView).setClipToPadding(false);
            }

            Runnable restoreRepostSheetBottom = () -> {
                if (bottomSheet != null) {
                    bottomSheet.setTranslationY(0f);
                    ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
                    if (lp != null) {
                        lp.height = sheetHeight;
                        bottomSheet.setLayoutParams(lp);
                    }
                }
                if (composerLay != null) composerLay.setTranslationY(0f);
                if (commentComposerLay != null) commentComposerLay.setTranslationY(0f);
                behavior.setPeekHeight(sheetHeight);
                if (behavior.getState() != BottomSheetBehavior.STATE_COLLAPSED
                        && behavior.getState() != BottomSheetBehavior.STATE_HIDDEN) {
                    behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
                if (sheetView != null) sheetView.requestLayout();
            };

            Runnable collapseRepostComposerUi = () -> {
                if (collapseRepostExpand[0] != null) collapseRepostExpand[0].run();
                if (repostCommentEmojiPicker != null) {
                    repostCommentEmojiPicker.setVisibility(View.GONE);
                }
                if (edtRepostComment != null) {
                    edtRepostComment.clearFocus();
                    InputMethodManager imm =
                            (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(edtRepostComment.getWindowToken(), 0);
                    }
                }
                App.hideKeyboardActivity(mActivity);
                // Keep only one bar: if reply composer is open, never show thought bar too
                if (commentComposerLay != null && commentComposerLay.getVisibility() == View.VISIBLE
                        && composerLay != null) {
                    composerLay.setVisibility(View.GONE);
                }
                restoreRepostSheetBottom.run();
            };

            // Nav-bar padding only — keyboard lift is done via translationY like comments
            applyRepostSheetBottomInsets(sheetView, composerLay, commentComposerLay);

            int bindPos = getBindingAdapterPosition();
            String publisherId = null;
            if (bindPos >= 0 && bindPos < mHomeApiResponse.size()) {
                publisherId = mHomeApiResponse.get(bindPos).getPublisherId();
            }

            // Sheet-local state for repost comments (does not touch video comment sheet state)
            final String[] activeRepostId = {null};
            final String[] replyParentIdLocal = {null};
            final String[] replyToIdLocal = {null};
            final String[] replyToUserIdLocal = {null};
            final String[] editingCommentIdLocal = {null};

            final List<HomeResponse.Result.RepostedData> sheetList = new ArrayList<>();
            final int limit = Constants.MAX_LIMIT;
            final int[] offset = {0};
            final boolean[] loading = {false};
            final boolean[] hasMore = {true};

            final RepostUsersAdapter[] sheetAdapterRef = new RepostUsersAdapter[1];
            sheetAdapterRef[0] = new RepostUsersAdapter(mActivity, sheetList, new RepostUsersAdapter.Listener() {
                @Override
                public void onUserClick(HomeResponse.Result.RepostedData data) {
                    if (data == null) return;
                    openRepostUserProfile(data.getUserId(), data.getDisplayName());
                }

                @Override
                public void onDeleteClick(HomeResponse.Result.RepostedData data) {
                    if (data != null && !TextUtils.isEmpty(data.getRepostId())) {
                        repostId = data.getRepostId();
                    } else {
                        String resolved = resolveOwnRepostId();
                        if (!TextUtils.isEmpty(resolved)) {
                            repostId = resolved;
                        }
                    }
                    callRepostAPI(videoId, "", "delete");
                    dialog.dismiss();
                }

                @Override
                public void onAddCommentClick(HomeResponse.Result.RepostedData data) {
                    if (!GetSet.isIsLogged()) {
                        loginview();
                        return;
                    }
                    if (data == null || TextUtils.isEmpty(data.getRepostId())) return;
                    activeRepostId[0] = data.getRepostId();
                    // Parent Reply = new top-level comment on this repost (not nested reply)
                    replyParentIdLocal[0] = null;
                    replyToIdLocal[0] = null;
                    replyToUserIdLocal[0] = null;
                    editingCommentIdLocal[0] = null;
                    showRepostCommentComposer(commentComposerLay, composerLay, edtRepostComment,
                            txtRepostCommentMode, null, false);
                }

                @Override
                public void onEditThoughtClick(HomeResponse.Result.RepostedData data) {
                    if (!GetSet.isIsLogged()) {
                        loginview();
                        return;
                    }
                    dialog.dismiss();
                    if (data != null && !TextUtils.isEmpty(data.getRepostId())) {
                        repostId = data.getRepostId();
                    }
                    String thought = data != null ? data.getDescription() : repostDescription;
                    String image = data != null && !TextUtils.isEmpty(data.getUserImage())
                            ? data.getUserImage() : resolveOwnRepostImage();
                    openRepostEditSheet(videoId, thought, image);
                }

                @Override
                public void onCommentAction(HomeResponse.Result.RepostedData repost,
                                           VideoCommentResponse.Result comment,
                                           int commentPosition,
                                           String type) {
                    if ("REPLY".equals(type) && comment != null) {
                        if (!GetSet.isIsLogged()) {
                            loginview();
                            return;
                        }
                        activeRepostId[0] = repost != null ? repost.getRepostId() : null;
                        replyParentIdLocal[0] = !TextUtils.isEmpty(comment.getParentId())
                                ? comment.getParentId() : comment.getCommentId();
                        replyToIdLocal[0] = comment.getCommentId();
                        replyToUserIdLocal[0] = comment.getUserId();
                        editingCommentIdLocal[0] = null;
                        String replyName = !TextUtils.isEmpty(comment.getName()) ? comment.getName() : "";
                        showRepostCommentComposer(commentComposerLay, composerLay, edtRepostComment, txtRepostCommentMode, replyName, false);
                        if (edtRepostComment != null && !TextUtils.isEmpty(replyName)) {
                            edtRepostComment.setText("@" + replyName + " ");
                            edtRepostComment.setSelection(edtRepostComment.getText().length());
                        }
                    } else if ("EDIT".equals(type) && comment != null) {
                        if (!GetSet.isIsLogged()) {
                            loginview();
                            return;
                        }
                        activeRepostId[0] = repost != null ? repost.getRepostId() : null;
                        editingCommentIdLocal[0] = comment.getCommentId();
                        replyParentIdLocal[0] = null;
                        replyToIdLocal[0] = null;
                        replyToUserIdLocal[0] = null;
                        showRepostCommentComposer(commentComposerLay, composerLay, edtRepostComment,
                                txtRepostCommentMode, null, true);
                        if (edtRepostComment != null) {
                            edtRepostComment.setText(comment.getComment() != null ? comment.getComment() : "");
                            edtRepostComment.setSelection(edtRepostComment.getText().length());
                        }
                    } else if ("DELETED".equals(type)) {
                        // Nested CommentAdapter already removed the row; refresh counts from server
                        offset[0] = 0;
                        hasMore[0] = true;
                        loading[0] = false;
                        loadRepostListPage(videoId, offset, limit, loading, hasMore,
                                sheetAdapterRef[0], subtitle, swipeRefresh, composerLay, true);
                    }
                }
            }, videoId, publisherId);
            final RepostUsersAdapter sheetAdapter = sheetAdapterRef[0];
            rv.setAdapter(sheetAdapter);

            if (closeBtn != null) {
                closeBtn.setOnClickListener(v -> dialog.dismiss());
            }

            if (composerImage != null) {
                Glide.with(mActivity)
                        .load(TextUtils.isEmpty(GetSet.getUserImage()) ? null : GetSet.getUserImage())
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(composerImage);
            }

            View.OnClickListener openThought = v -> {
                if (!GetSet.isIsLogged()) {
                    loginview();
                    return;
                }
                dialog.dismiss();
                openRepostEditSheet(videoId, repostDescription, resolveOwnRepostImage());
            };
            updateRepostComposerVisibility(composerLay, commentComposerLay, null);
            if (composerLay != null) composerLay.setOnClickListener(openThought);
            View thoughtBox = sheetView.findViewById(R.id.addRepostThoughtBox);
            if (thoughtBox != null) thoughtBox.setOnClickListener(openThought);
            View thoughtHint = sheetView.findViewById(R.id.addRepostThoughtHint);
            if (thoughtHint != null) thoughtHint.setOnClickListener(openThought);

            if (btnSendRepostComment != null) {
                btnSendRepostComment.setOnClickListener(v -> {
                    if (!GetSet.isIsLogged()) {
                        loginview();
                        return;
                    }
                    String text = edtRepostComment != null ? edtRepostComment.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(text) || TextUtils.isEmpty(activeRepostId[0])) return;
                    // Match comments: collapse expand + close keyboard before/with send
                    collapseRepostComposerUi.run();
                    postOrEditRepostComment(videoId, activeRepostId[0], text,
                            replyParentIdLocal[0], replyToIdLocal[0], replyToUserIdLocal[0],
                            editingCommentIdLocal[0], () -> {
                                activeRepostId[0] = null;
                                replyParentIdLocal[0] = null;
                                replyToIdLocal[0] = null;
                                replyToUserIdLocal[0] = null;
                                editingCommentIdLocal[0] = null;
                                hideRepostCommentComposer(commentComposerLay, composerLay, edtRepostComment, txtRepostCommentMode);
                                restoreRepostSheetBottom.run();
                                offset[0] = 0;
                                hasMore[0] = true;
                                loading[0] = false;
                                loadRepostListPage(videoId, offset, limit, loading, hasMore,
                                        sheetAdapter, subtitle, swipeRefresh, composerLay, true);
                            });
                });
            }

            final boolean[] refreshInFlight = {false};
            final Runnable[] refreshTimeout = {null};
            final float[] repostTouchDownY = {0f};
            final boolean[] repostTouchAtTop = {true};
            final int repostTouchSlop = android.view.ViewConfiguration.get(mActivity).getScaledTouchSlop();
            // At top + drag down → close sheet. Scrolled → list owns the gesture.
            final Runnable syncSheetDragWithList = () -> {
                if (refreshInFlight[0]) {
                    behavior.setDraggable(false);
                } else {
                    behavior.setDraggable(!rv.canScrollVertically(-1));
                }
            };

            if (swipeRefresh != null) {
                swipeRefresh.setColorSchemeColors(ContextCompat.getColor(mActivity, R.color.colorPrimary));
                // Don't let pull-to-refresh steal top drag-down (sheet dismiss owns that gesture)
                swipeRefresh.setOnChildScrollUpCallback((parent, child) -> true);

                swipeRefresh.setOnRefreshListener(() -> {
                    // Always reload from API on refresh
                    offset[0] = 0;
                    hasMore[0] = true;
                    loading[0] = false;
                    refreshInFlight[0] = true;
                    behavior.setDraggable(false);
                    swipeRefresh.setRefreshing(true);

                    if (refreshTimeout[0] != null) {
                        swipeRefresh.removeCallbacks(refreshTimeout[0]);
                    }
                    refreshTimeout[0] = () -> {
                        if (!refreshInFlight[0]) return;
                        refreshInFlight[0] = false;
                        loading[0] = false;
                        setRepostSwipeRefreshing(swipeRefresh, false);
                        syncSheetDragWithList.run();
                    };
                    swipeRefresh.postDelayed(refreshTimeout[0], 12000L);

                    loadRepostListPage(videoId, offset, limit, loading, hasMore,
                            sheetAdapter, subtitle, swipeRefresh, composerLay, true,
                            () -> {
                                refreshInFlight[0] = false;
                                if (refreshTimeout[0] != null) {
                                    swipeRefresh.removeCallbacks(refreshTimeout[0]);
                                    refreshTimeout[0] = null;
                                }
                                syncSheetDragWithList.run();
                            });
                });

                // Unstick cancelled pull spinner only
                swipeRefresh.setOnTouchListener((v, event) -> {
                    int action = event.getActionMasked();
                    if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                            && !refreshInFlight[0]) {
                        v.postDelayed(() -> {
                            if (!refreshInFlight[0] && swipeRefresh != null
                                    && !swipeRefresh.isRefreshing()) {
                                forceStopRepostSwipeRefresh(swipeRefresh);
                            }
                            syncSheetDragWithList.run();
                        }, 350);
                    }
                    return false;
                });
            }
            syncSheetDragWithList.run();

            rv.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
                @Override
                public boolean onInterceptTouchEvent(@NonNull RecyclerView recyclerView, @NonNull MotionEvent e) {
                    int action = e.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        repostTouchDownY[0] = e.getY();
                        repostTouchAtTop[0] = !recyclerView.canScrollVertically(-1);
                        if (refreshInFlight[0] || !repostTouchAtTop[0]) {
                            // Scrolled (or refreshing): list owns the gesture
                            behavior.setDraggable(false);
                            ViewParent parent = recyclerView.getParent();
                            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                            if (swipeRefresh != null) {
                                ViewParent srlParent = swipeRefresh.getParent();
                                if (srlParent != null) srlParent.requestDisallowInterceptTouchEvent(true);
                            }
                        } else {
                            // At top: allow sheet to take a downward drag
                            behavior.setDraggable(true);
                        }
                    } else if (action == MotionEvent.ACTION_MOVE && repostTouchAtTop[0] && !refreshInFlight[0]) {
                        float dy = e.getY() - repostTouchDownY[0];
                        if (dy > repostTouchSlop) {
                            // Drag down from top → dismiss sheet
                            behavior.setDraggable(true);
                            ViewParent parent = recyclerView.getParent();
                            if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                            if (swipeRefresh != null) {
                                ViewParent srlParent = swipeRefresh.getParent();
                                if (srlParent != null) srlParent.requestDisallowInterceptTouchEvent(false);
                            }
                        } else if (dy < -repostTouchSlop) {
                            // Drag up from top → scroll list content
                            behavior.setDraggable(false);
                            ViewParent parent = recyclerView.getParent();
                            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                            if (swipeRefresh != null) {
                                ViewParent srlParent = swipeRefresh.getParent();
                                if (srlParent != null) srlParent.requestDisallowInterceptTouchEvent(true);
                            }
                        }
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        recyclerView.post(syncSheetDragWithList);
                    }
                    return false;
                }
            });

            rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                    // Scroll repost list → close keyboard / emoji (keep typed text)
                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                        collapseRepostComposerUi.run();
                    }
                }

                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    syncSheetDragWithList.run();
                    if (dy != 0 && recyclerView.getScrollState() == RecyclerView.SCROLL_STATE_DRAGGING) {
                        collapseRepostComposerUi.run();
                    }
                    if (dy <= 0 || loading[0] || !hasMore[0]) return;
                    LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                    if (lm == null) return;
                    if (lm.findLastVisibleItemPosition() >= sheetAdapter.getItemCount() - 3) {
                        loadRepostListPage(videoId, offset, limit, loading, hasMore, sheetAdapter, subtitle, swipeRefresh, composerLay, false);
                    }
                }
            });

            dialog.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                    boolean emojiOpen = repostCommentEmojiPicker != null
                            && repostCommentEmojiPicker.getVisibility() == View.VISIBLE;
                    if (emojiOpen || repostComposerExpanded[0]
                            || (edtRepostComment != null && edtRepostComment.hasFocus())) {
                        // First back: hide keyboard / emoji / expand and pin sheet to bottom
                        collapseRepostComposerUi.run();
                        return true;
                    }
                }
                return false;
            });
            final int[] lastRepostComposerLift = {-1};
            final ViewTreeObserver.OnGlobalLayoutListener[] liftLayoutListener = {null};
            dialog.setOnShowListener(d -> {
                Window window = dialog.getWindow();
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                    WindowManager.LayoutParams lp = window.getAttributes();
                    lp.dimAmount = 0f;
                    // Same as comments: lift composer manually; don't resize the sheet
                    lp.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING;
                    window.setAttributes(lp);
                    WindowCompat.setDecorFitsSystemWindows(window, false);
                }
                if (window == null) return;
                final View decor = window.getDecorView();
                if (bottomSheet != null) bottomSheet.setTranslationY(0f);

                final Runnable liftRepostComposerAboveKeyboard = () -> {
                    if (!dialog.isShowing()) return;
                    int ime = 0;
                    int nav = 0;
                    WindowInsetsCompat rootInsets = ViewCompat.getRootWindowInsets(decor);
                    if (rootInsets != null) {
                        ime = rootInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
                        nav = rootInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                    }
                    Rect visible = new Rect();
                    decor.getWindowVisibleDisplayFrame(visible);
                    int screen = Math.max(decor.getRootView().getHeight(), screenHeight);
                    int keypad = Math.max(0, screen - visible.bottom);
                    int fromFrame = keypad > screen * 0.15f ? keypad : 0;
                    int lift = Math.max(ime, fromFrame);
                    if (nav > 0 && lift > nav) {
                        lift -= nav;
                    }
                    // Skip work during list scroll when lift hasn't changed (smooth scroll)
                    if (lift == lastRepostComposerLift[0]) return;
                    lastRepostComposerLift[0] = lift;
                    float target = -lift;
                    // Lift whichever composer is currently visible (same as sendCommentLay)
                    if (commentComposerLay != null
                            && commentComposerLay.getVisibility() == View.VISIBLE) {
                        commentComposerLay.setTranslationY(target);
                        if (composerLay != null) composerLay.setTranslationY(0f);
                    } else if (composerLay != null
                            && composerLay.getVisibility() == View.VISIBLE) {
                        composerLay.setTranslationY(target);
                        if (commentComposerLay != null) commentComposerLay.setTranslationY(0f);
                    } else {
                        if (composerLay != null) composerLay.setTranslationY(0f);
                        if (commentComposerLay != null) commentComposerLay.setTranslationY(0f);
                    }
                };

                ViewCompat.setOnApplyWindowInsetsListener(decor, (v, insets) -> {
                    decor.post(liftRepostComposerAboveKeyboard);
                    return insets;
                });
                liftLayoutListener[0] = liftRepostComposerAboveKeyboard::run;
                decor.getViewTreeObserver().addOnGlobalLayoutListener(liftLayoutListener[0]);
                ViewCompat.requestApplyInsets(decor);
            });
            dialog.setOnDismissListener(d -> {
                lastRepostComposerLift[0] = -1;
                try {
                    Window window = dialog.getWindow();
                    if (window != null && liftLayoutListener[0] != null) {
                        window.getDecorView().getViewTreeObserver()
                                .removeOnGlobalLayoutListener(liftLayoutListener[0]);
                    }
                } catch (Exception ignored) {
                }
            });
            dialog.show();
            if (swipeRefresh != null) {
                swipeRefresh.post(() -> loadRepostListPage(videoId, offset, limit, loading, hasMore, sheetAdapter, subtitle, swipeRefresh, composerLay, true));
            } else {
                loadRepostListPage(videoId, offset, limit, loading, hasMore, sheetAdapter, subtitle, swipeRefresh, composerLay, true);
            }
        }

        /** Pads repost bottom composers above nav bar only (keyboard uses translationY lift). */
        private void applyRepostSheetBottomInsets(View sheetRoot, View thoughtComposer, View commentComposer) {
            if (sheetRoot == null) return;
            final int thoughtPadL = thoughtComposer != null ? thoughtComposer.getPaddingLeft() : 0;
            final int thoughtPadT = thoughtComposer != null ? thoughtComposer.getPaddingTop() : 0;
            final int thoughtPadR = thoughtComposer != null ? thoughtComposer.getPaddingRight() : 0;
            final int thoughtPadB = thoughtComposer != null ? thoughtComposer.getPaddingBottom() : 0;
            final int commentPadL = commentComposer != null ? commentComposer.getPaddingLeft() : 0;
            final int commentPadT = commentComposer != null ? commentComposer.getPaddingTop() : 0;
            final int commentPadR = commentComposer != null ? commentComposer.getPaddingRight() : 0;
            final int commentPadB = commentComposer != null ? commentComposer.getPaddingBottom() : 0;

            ViewCompat.setOnApplyWindowInsetsListener(sheetRoot, (v, insets) -> {
                int nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                if (thoughtComposer != null) {
                    thoughtComposer.setPadding(thoughtPadL, thoughtPadT, thoughtPadR, thoughtPadB + nav);
                }
                if (commentComposer != null) {
                    commentComposer.setPadding(commentPadL, commentPadT, commentPadR, commentPadB + nav);
                }
                return insets;
            });
            ViewCompat.requestApplyInsets(sheetRoot);
            sheetRoot.post(() -> ViewCompat.requestApplyInsets(sheetRoot));
        }

        private void showRepostCommentComposer(View commentComposerLay, View thoughtComposerLay,
                                               EditText edt, TextView modeTxt, String replyName, boolean editing) {
            if (thoughtComposerLay != null) thoughtComposerLay.setVisibility(View.GONE);
            if (commentComposerLay != null) commentComposerLay.setVisibility(View.VISIBLE);
            // Keep emoji button visible for reply/add/edit — same as video comments
            ImageView emojiBtn = commentComposerLay != null
                    ? commentComposerLay.findViewById(R.id.btnRepostCommentEmoji) : null;
            if (emojiBtn != null) emojiBtn.setVisibility(View.VISIBLE);
            View emojiPicker = commentComposerLay != null
                    ? commentComposerLay.findViewById(R.id.repostCommentEmojiPicker) : null;
            if (emojiPicker != null) emojiPicker.setVisibility(View.GONE);
            if (modeTxt != null) {
                modeTxt.setVisibility(View.GONE);
                modeTxt.setText("");
             /*   if (editing) {
                    modeTxt.setVisibility(View.VISIBLE);
                    modeTxt.setText(mActivity.getString(R.string.editing_comment));
                } else if (!TextUtils.isEmpty(replyName)) {
                    modeTxt.setVisibility(View.VISIBLE);
                    modeTxt.setText(mActivity.getString(R.string.replying_to_user, replyName));
                } else {
                    modeTxt.setVisibility(View.GONE);
                    modeTxt.setText("");
                }*/
            }
            if (edt != null && !editing) {
                edt.setText("");
                edt.requestFocus();
                InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(edt, InputMethodManager.SHOW_IMPLICIT);
            } else if (edt != null) {
                edt.requestFocus();
                InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(edt, InputMethodManager.SHOW_IMPLICIT);
            }
        }

        private void hideRepostCommentComposer(View commentComposerLay, View thoughtComposerLay,
                                               EditText edt, TextView modeTxt) {
            if (commentComposerLay != null) commentComposerLay.setVisibility(View.GONE);
            View emojiPicker = commentComposerLay != null
                    ? commentComposerLay.findViewById(R.id.repostCommentEmojiPicker) : null;
            if (emojiPicker != null) emojiPicker.setVisibility(View.GONE);
            ImageView expandBtn = commentComposerLay != null
                    ? commentComposerLay.findViewById(R.id.btnExpandRepostComment) : null;
            if (expandBtn != null) {
                expandBtn.setImageResource(R.drawable.ic_comment_expand);
                expandBtn.setVisibility(View.GONE);
            }
            if (edt != null) {
                edt.setMaxLines(4);
                edt.setMinHeight((int) (44f * edt.getResources().getDisplayMetrics().density));
                edt.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                edt.setText("");
                edt.clearFocus();
            }
            if (modeTxt != null) {
                modeTxt.setVisibility(View.GONE);
                modeTxt.setText("");
            }
            App.hideKeyboardActivity(mActivity);
            updateRepostComposerVisibility(thoughtComposerLay, commentComposerLay, null);
        }

        private void postOrEditRepostComment(String videoId, String repostId, String comment,
                                             String parentId, String replyToId, String replyToUserId,
                                             String editingCommentId, Runnable onSuccess) {
            if (!NetworkReceiver.isConnected()) {
                Toasty.error(mActivity, mActivity.getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
                return;
            }
            if (!TextUtils.isEmpty(editingCommentId)) {
                Map<String, String> map = new HashMap<>();
                map.put("user_id", GetSet.getUserId());
                map.put("comment_id", editingCommentId);
                map.put("comment", comment);
                apiInterface.editComment(map).enqueue(new Callback<CommentActionResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<CommentActionResponse> call,
                                           @NonNull Response<CommentActionResponse> response) {
                        CommentActionResponse body = response.body();
                        if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                            if (onSuccess != null) onSuccess.run();
                        } else if (body != null && !TextUtils.isEmpty(body.getMessage())) {
                            Toasty.error(mActivity, body.getMessage(), Toasty.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                        Toasty.error(mActivity, mActivity.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            Map<String, String> map = new HashMap<>();
            map.put("user_id", GetSet.getUserId());
            map.put("video_id", videoId);
            map.put("comment", comment);
            map.put("repost_id", repostId);
            if (!TextUtils.isEmpty(parentId)) {
                map.put("parent_id", parentId);
                if (!TextUtils.isEmpty(replyToId)) map.put("reply_to_id", replyToId);
                if (!TextUtils.isEmpty(replyToUserId)) map.put("reply_to_user_id", replyToUserId);
            }
            Timber.d("postOrEditRepostComment params: %s", App.getGsonPrettyInstance().toJson(map));
            apiInterface.postComments(map).enqueue(new Callback<CommentActionResponse>() {
                @Override
                public void onResponse(@NonNull Call<CommentActionResponse> call,
                                       @NonNull Response<CommentActionResponse> response) {
                    CommentActionResponse body = response.body();
                    if (body != null && Constants.TAG_TRUE.equals(body.getStatus())) {
                        if (onSuccess != null) onSuccess.run();
                    } else if (body != null && !TextUtils.isEmpty(body.getMessage())) {
                        Toasty.error(mActivity, body.getMessage(), Toasty.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                    Toasty.error(mActivity, mActivity.getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
                }
            });
        }

        private void setRepostSwipeRefreshing(SwipeRefreshLayout swipeRefresh, boolean refreshing) {
            if (swipeRefresh == null) return;
            swipeRefresh.post(() -> swipeRefresh.setRefreshing(refreshing));
        }

        /** Unstick SwipeRefresh circle after a cancelled pull (not during API refresh). */
        private void forceStopRepostSwipeRefresh(SwipeRefreshLayout swipeRefresh) {
            if (swipeRefresh == null) return;
            swipeRefresh.setRefreshing(false);
            boolean enabled = swipeRefresh.isEnabled();
            swipeRefresh.setEnabled(false);
            swipeRefresh.setEnabled(enabled);
        }

        /**
         * Thought bar ("Add to your repost…") vs reply/comment bar — never both.
         * While reply composer is open, keep thought bar hidden (incl. after refresh).
         */
        private void updateRepostComposerVisibility(View thoughtComposerLay, View commentComposerLay,
                                                    List<HomeResponse.Result.RepostedData> list) {
            if (thoughtComposerLay == null) return;
            if (commentComposerLay != null && commentComposerLay.getVisibility() == View.VISIBLE) {
                thoughtComposerLay.setVisibility(View.GONE);
                return;
            }
            boolean hasThought = !TextUtils.isEmpty(repostDescription);
            if (!hasThought && list != null) {
                String me = GetSet.getUserId();
                for (HomeResponse.Result.RepostedData item : list) {
                    if (item != null && me != null && me.equals(item.getUserId())
                            && !TextUtils.isEmpty(item.getDescription())) {
                        hasThought = true;
                        break;
                    }
                }
            }
            thoughtComposerLay.setVisibility(hasThought ? View.GONE : View.VISIBLE);
        }

        private void loadRepostListPage(String videoId, int[] offset, int limit, boolean[] loading, boolean[] hasMore,
                                        RepostUsersAdapter sheetAdapter, TextView subtitle,
                                        SwipeRefreshLayout swipeRefresh, View composerLay, boolean reset) {
            loadRepostListPage(videoId, offset, limit, loading, hasMore, sheetAdapter, subtitle,
                    swipeRefresh, composerLay, reset, null);
        }

        private void loadRepostListPage(String videoId, int[] offset, int limit, boolean[] loading, boolean[] hasMore,
                                        RepostUsersAdapter sheetAdapter, TextView subtitle,
                                        SwipeRefreshLayout swipeRefresh, View composerLay, boolean reset,
                                        Runnable onFinished) {
            if (loading[0] || !hasMore[0]) {
                if (reset) setRepostSwipeRefreshing(swipeRefresh, false);
                if (onFinished != null) onFinished.run();
                return;
            }
            if (!NetworkReceiver.isConnected()) {
                if (reset) {
                    applyLocalRepostListFallback(sheetAdapter, subtitle, composerLay);
                }
                hasMore[0] = false;
                setRepostSwipeRefreshing(swipeRefresh, false);
                if (onFinished != null) onFinished.run();
                return;
            }
            loading[0] = true;
            if (reset) {
                setRepostSwipeRefreshing(swipeRefresh, true);
            }
            Call<RepostListResponse> call = apiInterface.getRepostList(
                    GetSet.getToken(),
                    videoId,
                    GetSet.getUserId() != null ? GetSet.getUserId() : "",
                    String.valueOf(limit),
                    String.valueOf(offset[0]),
                    "10"
            );
            call.enqueue(new Callback<RepostListResponse>() {
                @Override
                public void onResponse(@NotNull Call<RepostListResponse> call, @NotNull Response<RepostListResponse> response) {
                    loading[0] = false;
                    setRepostSwipeRefreshing(swipeRefresh, false);
                    if (onFinished != null) onFinished.run();
                    if (response.body() == null || !Constants.TAG_TRUE.equals(response.body().getStatus())) {
                        if (reset) {
                            applyLocalRepostListFallback(sheetAdapter, subtitle, composerLay);
                        }
                        hasMore[0] = false;
                        return;
                    }
                    RepostListResponse body = response.body();
                    setRepostsSubtitle(subtitle, body.getCount(), body.getPublisherFollowingRepostCount());
                    List<HomeResponse.Result.RepostedData> mapped = mapRepostList(body.getResult());
                    HomeResponse.Result.RepostedData own = takeOwnRepost(mapped);
                    if (own != null) {
                        isReposted = true;
                        if (!TextUtils.isEmpty(own.getRepostId())) {
                            repostId = own.getRepostId();
                        }
                        if (own.getDescription() != null) {
                            repostDescription = own.getDescription();
                        }
                        if (!TextUtils.isEmpty(own.getUserImage())) {
                            repostUserImage = own.getUserImage();
                        }
                    }
                    if (reset) {
                        if (own != null) mapped.add(0, own);
                        sheetAdapter.setItems(mapped);
                        updateRepostComposerVisibility(composerLay,
                                findRepostCommentComposer(composerLay), mapped);
                    } else {
                        sheetAdapter.addItems(mapped);
                        if (own != null) sheetAdapter.putOwnFirst(own);
                    }
                    if (mapped.isEmpty() || mapped.size() < limit) {
                        hasMore[0] = false;
                    } else {
                        offset[0] += limit;
                    }
                }

                @Override
                public void onFailure(@NotNull Call<RepostListResponse> call, @NotNull Throwable t) {
                    loading[0] = false;
                    setRepostSwipeRefreshing(swipeRefresh, false);
                    if (onFinished != null) onFinished.run();
                    if (reset) {
                        applyLocalRepostListFallback(sheetAdapter, subtitle, composerLay);
                    }
                    hasMore[0] = false;
                }
            });
        }

        private void applyLocalRepostListFallback(RepostUsersAdapter sheetAdapter, TextView subtitle, View composerLay) {
            int pos = getBindingAdapterPosition();
            List<HomeResponse.Result.RepostedData> local = null;
            if (pos >= 0 && pos < mHomeApiResponse.size()) {
                local = mHomeApiResponse.get(pos).getRepostedData();
            }
            int count = local != null ? local.size() : 0;
            setRepostsSubtitle(subtitle, count, 0);
            sheetAdapter.setItems(moveOwnRepostToFront(local));
            updateRepostComposerVisibility(composerLay, findRepostCommentComposer(composerLay), local);
        }

        @Nullable
        private View findRepostCommentComposer(View thoughtComposerLay) {
            if (thoughtComposerLay == null) return null;
            ViewParent parent = thoughtComposerLay.getParent();
            if (parent instanceof View) {
                return ((View) parent).findViewById(R.id.repostCommentComposerLay);
            }
            return null;
        }

        private void setRepostsSubtitle(TextView subtitle, int totalCount, int followingCount) {
            if (subtitle == null) return;
            subtitle.setText(mActivity.getString(R.string.reposts_count_subtitle,
                    formatRepostCount(totalCount),
                    formatRepostCount(followingCount)));
        }

        private HomeResponse.Result.RepostedData takeOwnRepost(List<HomeResponse.Result.RepostedData> list) {
            if (list == null || list.isEmpty()) return null;
            String me = GetSet.getUserId();
            if (TextUtils.isEmpty(me)) return null;
            for (int i = 0; i < list.size(); i++) {
                HomeResponse.Result.RepostedData item = list.get(i);
                if (item != null && me.equals(item.getUserId())) {
                    return list.remove(i);
                }
            }
            return null;
        }

        private List<HomeResponse.Result.RepostedData> moveOwnRepostToFront(List<HomeResponse.Result.RepostedData> list) {
            if (list == null || list.isEmpty()) return list;
            List<HomeResponse.Result.RepostedData> ordered = new ArrayList<>(list);
            HomeResponse.Result.RepostedData own = takeOwnRepost(ordered);
            if (own != null) ordered.add(0, own);
            return ordered;
        }

        private List<HomeResponse.Result.RepostedData> mapRepostList(List<RepostListResponse.Result> apiList) {
            List<HomeResponse.Result.RepostedData> mapped = new ArrayList<>();
            if (apiList == null) return mapped;
            for (RepostListResponse.Result item : apiList) {
                if (item == null) continue;
                HomeResponse.Result.RepostedData data = new HomeResponse.Result.RepostedData();
                data.setRepostId(item.getRepostId());
                data.setUserId(item.getUserId());
                data.setUserImage(item.getProfileImage());
                data.setDisplayName(item.getDisplayName());
                data.setDescription(item.getDescription());
                data.setCommentCount(item.getCommentCount());
                data.setComments(item.getComments());
                data.setCreatedAt(item.getCreatedAt());
                data.setLiked(item.isLiked());
                data.setLikeCount(item.getLikeCount());
                data.setCommentId(item.getCommentId());
                mapped.add(data);
            }
            return mapped;
        }

        private String formatRepostCount(int count) {
            if (count >= 1000000) {
                return String.format(Locale.US, "%.1fM", count / 1000000f);
            }
            if (count >= 1000) {
                return String.format(Locale.US, "%.1fK", count / 1000f);
            }
            return String.valueOf(count);
        }

        private void bindRepostAvatars(List<RepostChip> chips, int uniqueCount) {
            int chipCount = chips != null ? chips.size() : 0;
            boolean mineOnly = Boolean.TRUE.equals(isReposted)
                    && uniqueCount <= 1
                    && chipCount == 1
                    && chips.get(0).isMine;
            boolean oneOther = uniqueCount <= 1 && chipCount == 1 && !chips.get(0).isMine;
            boolean showCountCluster = uniqueCount >= 2 && chipCount >= 2;
            boolean showCompact = showCountCluster || mineOnly || oneOther;
            if (repostBubble != null) {
                repostBubble.setVisibility(showCompact ? View.GONE : View.VISIBLE);
            }
            if (repostCountClusterLay != null) {
                repostCountClusterLay.setVisibility(showCompact ? View.VISIBLE : View.GONE);
            }
            if (mineOnly) {
                bindOwnSaySomethingCluster(chips.get(0));
                return;
            }
            if (oneOther) {
                bindSingleUserRepostCluster(chips.get(0));
                return;
            }
            if (showCountCluster) {
                bindRepostCountCluster(chips, uniqueCount);
                return;
            }
            RoundedImageView[] views = {respostProfileImage, respostProfileImage2, respostProfileImage3};
            View[] slots = {repostAvatarSlot1, repostAvatarSlot2, repostAvatarSlot3};
            ImageView[] badges = {repostAvatarBadge, repostAvatarBadge2, repostAvatarBadge3};
            View[] bubbles = {thoughtBubbleLay, thoughtBubbleLay2, thoughtBubbleLay3};
            TextView[] texts = {respostDesc, respostDesc2, respostDesc3};
            int max = Math.min(3, chipCount);
            for (int i = 0; i < views.length; i++) {
                boolean show = i < max;
                RepostChip chip = show ? chips.get(i) : null;
                if (views[i] != null) {
                    views[i].setVisibility(show ? View.VISIBLE : View.GONE);
                    if (show) {
                        String image = chip.image != null ? chip.image.trim() : "";
                        Glide.with(mActivity)
                                .load(TextUtils.isEmpty(image) ? null : image)
                                .placeholder(R.drawable.default_profile_image)
                                .error(R.drawable.default_profile_image)
                                .into(views[i]);
                    }
                }
                if (slots[i] != null && i > 0) {
                    slots[i].setVisibility(show ? View.VISIBLE : View.GONE);
                }
                if (badges[i] != null) {
                    badges[i].setVisibility(show ? View.VISIBLE : View.GONE);
                }
                if (chip != null) {
                    bindChipThought(bubbles[i], texts[i], chip.isMine, chip.description);
                    bindRepostProfileClick(views[i], chip);
                    bindRepostProfileClick(badges[i], chip);
                    if (!chip.isMine) {
                        bindRepostProfileClick(bubbles[i], chip);
                    }
                } else {
                    bindChipThought(bubbles[i], texts[i], false, null);
                    bindRepostProfileClick(views[i], null);
                    bindRepostProfileClick(badges[i], null);
                    bindRepostProfileClick(bubbles[i], null);
                }
            }
        }

        private int dpToPx(int dp) {
            return (int) (dp * mActivity.getResources().getDisplayMetrics().density);
        }

        private void setRepostAvatarClusterWidth(int dp) {
            if (repostCountAvatarCluster == null) return;
            ViewGroup.LayoutParams lp = repostCountAvatarCluster.getLayoutParams();
            if (lp == null) return;
            lp.width = dpToPx(dp);
            repostCountAvatarCluster.setLayoutParams(lp);
        }

        private void setRepostCountBubbleMargins(int startDp, int endDp) {
            if (repostCountBubbleLay == null) return;
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) repostCountBubbleLay.getLayoutParams();
            if (lp == null) return;
            lp.setMarginStart(dpToPx(startDp));
            lp.setMarginEnd(dpToPx(endDp));
            repostCountBubbleLay.setLayoutParams(lp);
        }

        private void bindOwnSaySomethingCluster(RepostChip mine) {
            if (repostCountClusterLay != null) {
                repostCountClusterLay.setBackground(null);
            }
            setRepostAvatarClusterWidth(30);
            setRepostCountBubbleMargins(6, 0);
            if (repostCountBubbleTail != null) {
                repostCountBubbleTail.setVisibility(View.GONE);
            }
            if (repostCountBubbleLay != null) {
                repostCountBubbleLay.setBackgroundResource(R.drawable.bg_repost_count_speech);
                repostCountBubbleLay.setPaddingRelative(dpToPx(14), 0, dpToPx(12), 0);
            }
            if (repostCountInnerPencil != null) {
                repostCountInnerPencil.setVisibility(View.VISIBLE);
            }
            if (repostEditPencil != null) {
                repostEditPencil.setVisibility(View.GONE);
            }
            if (repostCountImage1 != null) {
                repostCountImage1.setVisibility(View.VISIBLE);
                String image = mine.image != null ? mine.image.trim() : "";
                if (TextUtils.isEmpty(image)) {
                    image = resolveOwnRepostImage();
                }
                Glide.with(mActivity)
                        .load(TextUtils.isEmpty(image) ? null : image)
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(repostCountImage1);
            }
            if (repostCountImage2 != null) {
                repostCountImage2.setVisibility(View.GONE);
            }
            if (repostCountImage3 != null) {
                repostCountImage3.setVisibility(View.GONE);
            }
            boolean hasDesc = mine.description != null && !mine.description.trim().isEmpty();
            if (repostCountInnerPencil != null) {
                repostCountInnerPencil.setVisibility(hasDesc ? View.GONE : View.VISIBLE);
            }
            if (repostCountLabel != null) {
                repostCountLabel.setBackground(null);
                if (hasDesc) {
                    repostCountLabel.setText(mine.description.trim());
                    repostCountLabel.setTextColor(Color.parseColor("#222222"));
                } else {
                    repostCountLabel.setText(mActivity.getString(R.string.say_something_chip));
                    repostCountLabel.setTextColor(Color.parseColor("#666666"));
                }
            }
            String videoId = currentRepostVideoId();
            if (repostCountClusterLay != null) {
                if (hasDesc) {
                    repostCountClusterLay.setOnClickListener(v -> openRepostListSheet(videoId));
                } else {
                    repostCountClusterLay.setOnClickListener(v -> {
                        if (videoId != null) {
                            openRepostEditSheet(videoId, mine.description, resolveOwnRepostImage());
                        }
                    });
                }
            }
        }

        private void bindSingleUserRepostCluster(RepostChip chip) {
            if (repostCountClusterLay != null) {
                repostCountClusterLay.setBackground(null);
            }
            setRepostAvatarClusterWidth(30);
            setRepostCountBubbleMargins(6, 0);
            if (repostCountBubbleTail != null) {
                repostCountBubbleTail.setVisibility(View.GONE);
            }
            if (repostCountBubbleLay != null) {
                repostCountBubbleLay.setBackgroundResource(R.drawable.bg_repost_count_speech);
                repostCountBubbleLay.setPaddingRelative(dpToPx(14), 0, dpToPx(12), 0);
            }
            if (repostCountInnerPencil != null) {
                repostCountInnerPencil.setVisibility(View.GONE);
            }
            if (repostEditPencil != null) {
                repostEditPencil.setVisibility(View.GONE);
            }
            if (repostCountImage1 != null) {
                repostCountImage1.setVisibility(View.VISIBLE);
                String image = chip.image != null ? chip.image.trim() : "";
                Glide.with(mActivity)
                        .load(TextUtils.isEmpty(image) ? null : image)
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(repostCountImage1);
            }
            if (repostCountImage2 != null) {
                repostCountImage2.setVisibility(View.GONE);
            }
            if (repostCountImage3 != null) {
                repostCountImage3.setVisibility(View.GONE);
            }
            if (repostCountLabel != null) {
                repostCountLabel.setBackground(null);
                repostCountLabel.setTextColor(Color.parseColor("#111111"));
                String name = chip.displayName != null ? chip.displayName.trim() : "";
                if (TextUtils.isEmpty(name)) {
                    repostCountLabel.setText(mActivity.getString(R.string.reposted));
                } else {
                    repostCountLabel.setText(mActivity.getString(R.string.user_reposted, name));
                }
            }
            String videoId = currentRepostVideoId();
            if (repostCountClusterLay != null) {
                repostCountClusterLay.setOnClickListener(v -> openRepostListSheet(videoId));
            }
        }

        private void bindRepostCountCluster(List<RepostChip> chips, int uniqueCount) {
            if (repostCountClusterLay != null) {
                repostCountClusterLay.setBackground(null);
            }
            int avatarCount = chips != null ? Math.min(3, chips.size()) : 0;
            setRepostAvatarClusterWidth(avatarCount <= 1 ? 30 : 30 + ((avatarCount - 1) * 16));
            setRepostCountBubbleMargins(6, 0);
            if (repostCountBubbleTail != null) {
                repostCountBubbleTail.setVisibility(View.GONE);
            }
            if (repostCountBubbleLay != null) {
                repostCountBubbleLay.setBackgroundResource(R.drawable.bg_repost_count_speech);
                repostCountBubbleLay.setPaddingRelative(dpToPx(14), 0, dpToPx(12), 0);
            }
            if (repostCountInnerPencil != null) {
                repostCountInnerPencil.setVisibility(View.GONE);
            }
            RoundedImageView[] countImages = {repostCountImage1, repostCountImage2, repostCountImage3};
            for (int i = 0; i < countImages.length; i++) {
                if (countImages[i] == null) continue;
                boolean show = chips != null && i == 0 && avatarCount > 0;
                countImages[i].setVisibility(show ? View.VISIBLE : View.GONE);
                if (show) {
                    String image = chips.get(i).image != null ? chips.get(i).image.trim() : "";
                    Glide.with(mActivity)
                            .load(TextUtils.isEmpty(image) ? null : image)
                            .placeholder(R.drawable.default_profile_image)
                            .error(R.drawable.default_profile_image)
                            .into(countImages[i]);
                }
            }
            if (repostCountLabel != null) {
                repostCountLabel.setBackground(null);
                repostCountLabel.setTextColor(Color.parseColor("#111111"));
                repostCountLabel.setText(mActivity.getString(R.string.repost_count_label, formatRepostCount(uniqueCount)));
            }
            /*if (repostEditPencil != null) {
                repostEditPencil.setVisibility(View.VISIBLE);
            }*/
            String videoId = currentRepostVideoId();
            if (repostCountClusterLay != null) {
                repostCountClusterLay.setOnClickListener(v -> openRepostListSheet(videoId));
            }
            if (repostEditPencil != null) {
                boolean isMine = Boolean.TRUE.equals(isReposted);
                repostEditPencil.setOnClickListener(v -> {
                    if (isMine && videoId != null) {
                        openRepostEditSheet(videoId, repostDescription, resolveOwnRepostImage());
                    } else {
                        openRepostListSheet(videoId);
                    }
                });
            }
        }

        private void bindRepostCount(RepostResponse data) {
            String count = data != null ? data.getRepost_count() : "0";
            if (count == null || count.trim().isEmpty()) count = "0";
            if (repostcount != null) {
                repostcount.setText(count);
            }
            int pos = getBindingAdapterPosition();
            if (pos >= 0 && pos < mHomeApiResponse.size()) {
                mHomeApiResponse.get(pos).setRepostCount(count);
            }
        }

        private List<RepostResponse.RepostData> excludeOwnRepost(List<RepostResponse.RepostData> list) {
            if (list == null) return null;
            List<RepostResponse.RepostData> others = new ArrayList<>();
            String me = GetSet.getUserId();
            for (RepostResponse.RepostData item : list) {
                if (item == null) continue;
                if (me != null && me.equals(item.getUser_id())) continue;
                others.add(item);
            }
            return others;
        }

        private void removeOwnRepostFromHomeItem() {
            int pos = getBindingAdapterPosition();
            if (pos < 0 || pos >= mHomeApiResponse.size()) return;
            List<HomeResponse.Result.RepostedData> list = mHomeApiResponse.get(pos).getRepostedData();
            if (list == null) return;
            String me = GetSet.getUserId();
            List<HomeResponse.Result.RepostedData> remaining = new ArrayList<>();
            for (HomeResponse.Result.RepostedData item : list) {
                if (item == null) continue;
                if (me != null && me.equals(item.getUserId())) continue;
                remaining.add(item);
            }
            mHomeApiResponse.get(pos).setRepostedData(remaining);
        }

        private void syncLocalRepostedData(List<RepostResponse.RepostData> list, boolean forceOwnDescEmpty) {
            int pos = getBindingAdapterPosition();
            if (pos < 0 || pos >= mHomeApiResponse.size()) return;
            List<HomeResponse.Result.RepostedData> local = new ArrayList<>();
            String me = GetSet.getUserId();
            if (list != null) {
                for (RepostResponse.RepostData item : list) {
                    if (item == null) continue;
                    HomeResponse.Result.RepostedData mapped = new HomeResponse.Result.RepostedData();
                    mapped.setRepostId(item.getRepost_id());
                    mapped.setUserId(item.getUser_id());
                    mapped.setUserImage(item.getUser_image());
                    mapped.setDisplayName(item.getDisplay_name());
                    String desc = item.getDescription();
                    if (forceOwnDescEmpty && me != null && me.equals(item.getUser_id())) {
                        desc = "";
                    }
                    mapped.setDescription(desc);
                    local.add(mapped);
                }
            }
            mHomeApiResponse.get(pos).setRepostedData(local);
        }

        private String resolveOwnRepostId() {
            if (!TextUtils.isEmpty(repostId)) {
                return repostId;
            }
            int pos = getBindingAdapterPosition();
            if (pos < 0 || pos >= mHomeApiResponse.size()) {
                return null;
            }
            List<HomeResponse.Result.RepostedData> list = mHomeApiResponse.get(pos).getRepostedData();
            String me = GetSet.getUserId();
            if (list == null || TextUtils.isEmpty(me)) {
                return null;
            }
            for (HomeResponse.Result.RepostedData item : list) {
                if (item != null && me.equals(item.getUserId()) && !TextUtils.isEmpty(item.getRepostId())) {
                    return item.getRepostId();
                }
            }
            return null;
        }

        private void saveOwnRepostIdFromResponse(List<RepostResponse.RepostData> list) {
            if (list == null || list.isEmpty()) return;
            String me = GetSet.getUserId();
            RepostResponse.RepostData matched = null;
            if (!TextUtils.isEmpty(me)) {
                for (RepostResponse.RepostData item : list) {
                    if (item == null) continue;
                    if (me.equals(item.getUser_id()) && !TextUtils.isEmpty(item.getRepost_id())) {
                        matched = item;
                        break;
                    }
                }
            }
            // Fallback when response has a single entry without reliable user_id match
            if (matched == null && list.size() == 1
                    && list.get(0) != null
                    && !TextUtils.isEmpty(list.get(0).getRepost_id())) {
                matched = list.get(0);
            }
            if (matched == null) return;
            repostId = matched.getRepost_id();
            if (!TextUtils.isEmpty(matched.getUser_image())) {
                repostUserImage = matched.getUser_image();
            } else if (TextUtils.isEmpty(repostUserImage)) {
                repostUserImage = GetSet.getUserImage();
            }
            Log.d(TAG, "Saved repostId: " + repostId + " " + repostUserImage);
        }

        private void callRepostAPI(String videoId, String desc, String action) {

            showLoader();

            if (("edit".equals(action) || "delete".equals(action)) && TextUtils.isEmpty(repostId)) {
                String resolved = resolveOwnRepostId();
                if (!TextUtils.isEmpty(resolved)) {
                    repostId = resolved;
                }
            }

            // Match iOS: edit/delete require repost_id; only fall back to create when not already reposted
            if ("edit".equals(action) && TextUtils.isEmpty(repostId)) {
                if (Boolean.TRUE.equals(isReposted)) {
                    hideLoader();
                    Log.e(TAG, "Repost edit aborted: missing repost_id");
                    return;
                }
                action = "create";
            }

            final String finalAction = action;
            boolean isDelete = "delete".equals(finalAction);
            boolean needsRepostId = "edit".equals(finalAction) || isDelete;

            // iOS: create/edit both send repost_desc; delete sends empty
            String repostDes = isDelete ? "" : (desc != null ? desc : "");

            if (needsRepostId && TextUtils.isEmpty(repostId)) {
                hideLoader();
                Log.e(TAG, "Repost aborted: missing repost_id for action=" + finalAction);
                return;
            }

            Map<String, String> params = new HashMap<>();
            params.put("video_id", videoId != null ? videoId : "");
            params.put("repost_userid", GetSet.getUserId() != null ? GetSet.getUserId() : "");
            params.put("repost_action", finalAction);
            params.put("repost_desc", repostDes);
            // iOS create omits repost_id; edit/delete include it
            if (needsRepostId) {
                params.put("repost_id", repostId);
            }

            Call<RepostResponse> call = apiInterface.repostVideo(GetSet.getToken(), params);
            Log.e(TAG, "Repost params: " + params);

            call.enqueue(new Callback<RepostResponse>() {
                @Override
                public void onResponse(Call<RepostResponse> call, Response<RepostResponse> response) {
                    Log.e(TAG,"Repost res for edit : " + new Gson().toJson(response.body()));
                    if (response.isSuccessful() && response.body() != null) {

                        RepostResponse data = response.body();

                        hideLoader();
                        if (data.getStatus().equals("true")) {
                            Log.d(TAG, "onResponse11111111: "+finalAction);
                            if(finalAction.equals("create")){
                                Toast.makeText(mActivity, mActivity.getString(R.string.Reposted_Successfully), Toast.LENGTH_SHORT).show();

                                // Keep typed thought when create was used to add description
                                boolean createdWithThought = !TextUtils.isEmpty(desc);
                                if (createdWithThought) {
                                    updatedText = desc;
                                    repostDescription = desc;
                                } else {
                                    updatedText = "";
                                    repostDescription = "";
                                }
                                isReposted = true;
                                // find my own repost_id and save to repostId variable
                                if (data.getRepostData() != null) {
                                    saveOwnRepostIdFromResponse(data.getRepostData());
                                    syncLocalRepostedData(data.getRepostData(), !createdWithThought);
                                    if (createdWithThought) {
                                        int pos = getBindingAdapterPosition();
                                        if (pos >= 0 && pos < mHomeApiResponse.size()) {
                                            List<HomeResponse.Result.RepostedData> local =
                                                    mHomeApiResponse.get(pos).getRepostedData();
                                            String me = GetSet.getUserId();
                                            if (local != null && me != null) {
                                                for (HomeResponse.Result.RepostedData d : local) {
                                                    if (d != null && me.equals(d.getUserId())) {
                                                        d.setDescription(desc);
                                                        break;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    bindRepostAvatarsFromResponse(data.getRepostData());
                                    applyOwnRepostThought(createdWithThought ? desc : "");
                                }


                                repostTextLay.setVisibility(VISIBLE);
                                Log.d(TAG, "onResponse11111: "+respostDesc.getText().toString());
                                bindOwnRepostEditClick(true, videoId);
                                repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));

                                if (repostDialog != null && repostDialog.isShowing()) {
                                    repostDialog.dismiss();
                                }
                                App.hideKeyboardActivity(mActivity);

                                bindRepostCount(data);

                            }
                            else if(finalAction.equals("edit")){
                                if (repostDialog != null && repostDialog.isShowing()) {
                                    repostDialog.dismiss();
                                }
                                App.hideKeyboardActivity(mActivity);
                                repostTextLay.setVisibility(VISIBLE);
                                isReposted = true;
                                repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                                bindOwnRepostEditClick(true, videoId);
                                applyOwnRepostThought(updatedText);

                                if (data.getRepostData() != null) {
                                    saveOwnRepostIdFromResponse(data.getRepostData());
                                    syncLocalRepostedData(data.getRepostData(), false);
                                    bindRepostAvatarsFromResponse(data.getRepostData());
                                    applyOwnRepostThought(updatedText);
                                }
                                bindRepostCount(data);


                            } else if (finalAction.equals("delete")) {
                                Toast.makeText(mActivity, mActivity.getString(R.string.Reposted_removed), Toast.LENGTH_SHORT).show();
                                isReposted = false;
                                updatedText = "";
                                repostDescription = "";
                                repostId = null;
                                bindOwnRepostEditClick(false, null);
                                repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                                removeOwnRepostFromHomeItem();

                                List<RepostResponse.RepostData> list = data.getRepostData();
                                List<RepostResponse.RepostData> others = excludeOwnRepost(list);

                                if (others != null && !others.isEmpty()) {

                                    repostTextLay.setVisibility(VISIBLE);

                                    RepostResponse.RepostData first = others.get(0);
                                    bindRepostCount(data);
                                    String otherDesc = first.getDescription();
                                    String name = first.getDisplayName();
                                    Log.d(TAG, "Description: "+otherDesc+"  name: "+name);

                                    Log.d(TAG, "onResponse1111111: "+first.getUser_image());
                                    syncLocalRepostedData(others, false);
                                    bindRepostAvatarsFromResponse(others);
                                }


                                else
                                {
                                    syncLocalRepostedData(null, false);
                                    bindRepostCount(data);
                                    bindRepostAvatarsFromResponse(null);
                                    repostTextLay.setVisibility(GONE);
                                }
                            }


                        } else {
                            Toast.makeText(mActivity, data.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    else {
                        hideLoader();
                        Toast.makeText(mActivity, "Repost failed!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<RepostResponse> call, Throwable t) {
                    Log.e(TAG,"Repost res for edit : " + t.getMessage());

                    hideLoader();
                    Toast.makeText(mActivity, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void applyAssetsVisibilityToBoundHolders() {
            ViewParent parent = itemView.getParent();
            if (parent instanceof RecyclerView) {
                RecyclerView rv = (RecyclerView) parent;
                for (int i = 0; i < rv.getChildCount(); i++) {
                    RecyclerView.ViewHolder vh = rv.getChildViewHolder(rv.getChildAt(i));
                    if (vh instanceof VideoViewHolder) {
                        ((VideoViewHolder) vh).toggleAssets(globalAssetsVisible);
                    }
                }
            } else {
                toggleAssets(globalAssetsVisible);
            }
        }

        private void toggleAssets(boolean show) {
            boolean want = show && !isPipChromeHidden();
            setSocialOverlayVisibility(leftSideView, want);
            setSocialOverlayVisibility(bottomLay, want);
            setSocialOverlayVisibility(videoTextLay, want);
            if (newadlayout != null) {
                setSocialOverlayVisibility(newadlayout, false);
            }
            setSocialOverlayVisibility(progress_duration, want);
            // Photo dots follow assets; videos never show them (photoSlideUrls empty)
            syncPhotoDotsVisibility(want);
        }

        void hideViewsOnZoom(float scaleLeve) {
            boolean want = scaleLeve <= 1 && !isPipChromeHidden();
            setSocialOverlayVisibility(progress_duration, want);
            setSocialOverlayVisibility(leftSideView, want);
            setSocialOverlayVisibility(videoTextLay, want);
            setSocialOverlayVisibility(newadlayout, false);
            syncPhotoDotsVisibility(want);
        }

        private Bitmap getBitmapFromView(View view) {
            Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            view.draw(canvas);
            return bitmap;
        }

        private void loginview() {
            if (icFavHeart.getVisibility() != View.VISIBLE) {
                clickListener.onItemClicked(null, 0, Constants.TAG_SINGLE_TAP);
                if (mActivity instanceof MainActivity) {
                    ((MainActivity) mActivity).pauseHomeVideoAudio();
                }
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(mActivity).clearDB();
                Intent logout = new Intent(mActivity, LoginActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                mActivity.startActivity(logout);
            }

        }


        private void addReadMoreWithHashtags(LinkEllipseTextView textView, String fullText, int maxLines) {
            textView.post(() -> {
                Layout layout = textView.getLayout();
                if (layout == null) return;

                int lineCount = layout.getLineCount();
                if (lineCount <= maxLines) return;

                int endIndex = layout.getLineEnd(maxLines - 1);
                String visibleText = fullText.substring(0, Math.min(endIndex, fullText.length()));
                String moreText = "... more";

                SpannableStringBuilder ssb = new SpannableStringBuilder(visibleText + moreText);

                // 🔹 clickable "more"
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        showFullTextWithLess(textView, fullText, maxLines);
                    }
                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setColor(Color.parseColor("#FF4081"));
                        ds.setUnderlineText(false);
                    }
                }, ssb.length() - "more".length(), ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                textView.setText(ssb);
                textView.setMovementMethod(LinkMovementMethod.getInstance());
            });
        }

        private void showFullTextWithLess(LinkEllipseTextView textView, String fullText, int maxLines) {
            String lessText = " less";
            SpannableStringBuilder ssb = new SpannableStringBuilder(fullText + lessText);

            // 🔹 clickable "less"
            ssb.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    textView.setText(fullText);
                    addReadMoreWithHashtags(textView, fullText, maxLines);
                }
                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    ds.setColor(Color.parseColor("#FF4081"));
                    ds.setUnderlineText(false);
                }
            }, ssb.length() - "less".length(), ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            textView.setText(ssb);
            textView.setMovementMethod(LinkMovementMethod.getInstance());
        }


        private void addReadMore(final String text, final LinkEllipseTextView textView) {
            int maxLength = 100;
            String displayText;
            if (text == null) {
                textView.setText("");
                return;
            }

            // If text is shorter than 100, just show it without "Read More"
            if (text.length() <= maxLength) {
                displayText = text;
                textView.setText(displayText);
                return;
            }

            // Otherwise, show truncated text with "Read More"
            displayText = text.substring(0, Math.min(maxLength, text.length())) + mActivity.getResources().getString(R.string.read_more1);
            SpannableString ss = new SpannableString(displayText);

            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(View view) {
                    addReadLess(text, textView);
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    ds.setColor(mActivity.getResources().getColor(R.color.colorYellow));
                }
            };

            // Apply span only on the "Read More" part
            String readMoreText = mActivity.getResources().getString(R.string.read_more1);
            int start = ss.length() - readMoreText.length();
            ss.setSpan(clickableSpan, start, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            textView.setText(ss);
            textView.setMovementMethod(LinkMovementMethod.getInstance());
        }

        private void addReadLess(final String text, final LinkEllipseTextView textView) {
            SpannableString ss = new SpannableString(text + mActivity.getResources().getString(R.string.read_less1));
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(View view) {
                    addReadMore(text, textView);
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        ds.setColor(mActivity.getResources().getColor(R.color.colorYellow));
                    } else {
                        ds.setColor(mActivity.getResources().getColor(R.color.colorYellow));
                    }
                }
            };
            ss.setSpan(clickableSpan, ss.length() - 6, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            textView.setText(ss);
            textView.setMovementMethod(LinkMovementMethod.getInstance());
        }

        @Override
        public void setFavourite(boolean favourite, ArrayList<HomeResponse.Result> result, int adapterPosition) {
            mHomeApiResponse.get(adapterPosition).setVideoIsFavorite(favourite);
//            notifyItemChanged(adapterPosition);
        }

        @Override
        public void setPlayback(boolean b, int adapterPosition, String tagPlayback) {
            clickListener.onItemClicked(b, adapterPosition, Constants.TAG_PLAYBACK);
        }

        @Override
        public void setVideoReport(boolean b, int adapterPosition) {
            mHomeApiResponse.get(adapterPosition).setIsVideoReported(b);
//            notifyItemChanged(adapterPosition);
        }

        @Override
        public void checkStoragePermissions() {
            clickListener.onItemClicked(true, getAbsoluteAdapterPosition(), Constants.TAG_PERMISSION);
        }

        @Override
        public void moveToIntent(Intent intent) {
//            clickListener.onItemClicked(intent, getAbsoluteAdapterPosition(), Constants.TAG_INTENT);
            if (intent.hasExtra(Constants.TAG_EDIT)) {
                clickListener.onItemClicked(intent, getAbsoluteAdapterPosition(), Constants.TAG_EDIT);
            } else {
                mActivity.startActivity(intent);
            }
        }

        @Override
        public void setVideoDeleted(boolean isDeleted, String videoId) {
            if (isDeleted) {
                clickListener.onItemClicked(videoId, getAbsoluteAdapterPosition(), Constants.TAG_DELETE);
            }
        }

        @Override
        public void setVideoPlayBackSpeed(boolean speedChanged, String videoId, int adapterPosition, String playbackSpeed, float tagPlaybackSpeed) {
            if(speedChanged){
                speecChangeListener.onItemPlaybackSpeed(true,adapterPosition,videoId,tagPlaybackSpeed,playbackSpeed);
            }
        }

        @Override
        public void setVideoCaption(boolean captionEnabled, String videoId, int adapterPosition, String typeCaption, String playBackUrl) {

            if(captionEnabled){
                speecChangeListener.onItemPlaybackSpeed(captionEnabled,adapterPosition,videoId,typeCaption,playBackUrl);
            }
        }

        @Override
        public boolean areFeedAssetsVisible() {
            return globalAssetsVisible;
        }

        @Override
        public void setFeedAssetsVisible(boolean visible) {
            globalAssetsVisible = visible;
            applyAssetsVisibilityToBoundHolders();
            EventBus.getDefault().post(new VideoZoomEvent(visible ? 0 : 2));
            Toasty.info(mActivity,
                    mActivity.getResources().getString(visible
                            ? R.string.show_all_asset
                            : R.string.hide_all_assets),
                    Toast.LENGTH_SHORT).show();
        }

        @Override
        public void reposted(boolean nowReposted, String videoId, int adapterPosition, String action) {
            // Sync UI after share-sheet Repost / Delete repost (same as repostLay)
            Log.d(TAG, "reposted from share sheet: " + action + " now=" + nowReposted);
            if ("create".equals(action) || nowReposted) {
                isReposted = true;
                if (repostIcon != null) {
                    repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                }
                if (repostTextLay != null) repostTextLay.setVisibility(VISIBLE);
                bindOwnRepostEditClick(true, videoId);
                applyOwnRepostThought("");
                try {
                    int count = Integer.parseInt(repostcount != null && repostcount.getText() != null
                            ? repostcount.getText().toString().trim() : "0");
                    if (repostcount != null) repostcount.setText(String.valueOf(count + 1));
                } catch (Exception ignored) {
                    if (repostcount != null) repostcount.setText("1");
                }
                int pos = getBindingAdapterPosition();
                if (pos >= 0 && pos < mHomeApiResponse.size()) {
                    List<HomeResponse.Result.RepostedData> list = mHomeApiResponse.get(pos).getRepostedData();
                    if (list != null) {
                        String me = GetSet.getUserId();
                        for (HomeResponse.Result.RepostedData d : list) {
                            if (d != null && me != null && me.equals(d.getUserId())) {
                                if (!TextUtils.isEmpty(d.getRepostId())) {
                                    repostId = d.getRepostId();
                                }
                                if (!TextUtils.isEmpty(d.getUserImage())) {
                                    repostUserImage = d.getUserImage();
                                }
                                break;
                            }
                        }
                        bindRepostAvatarsFromHome(list);
                    }
                }
            } else {
                isReposted = false;
                repostId = null;
                repostDescription = "";
                updatedText = "";
                if (repostIcon != null) {
                    repostIcon.setImageDrawable(mActivity.getDrawable(R.drawable.vlog_repost));
                }
                bindOwnRepostEditClick(false, null);
                removeOwnRepostFromHomeItem();
                try {
                    int count = Integer.parseInt(repostcount != null && repostcount.getText() != null
                            ? repostcount.getText().toString().trim() : "0");
                    if (repostcount != null) repostcount.setText(String.valueOf(Math.max(0, count - 1)));
                } catch (Exception ignored) {
                }
                int pos = getBindingAdapterPosition();
                if (pos >= 0 && pos < mHomeApiResponse.size()) {
                    List<HomeResponse.Result.RepostedData> list = mHomeApiResponse.get(pos).getRepostedData();
                    if (list == null || list.isEmpty()) {
                        if (repostTextLay != null) repostTextLay.setVisibility(View.GONE);
                        bindRepostAvatarsFromHome(null);
                    } else {
                        if (repostTextLay != null) repostTextLay.setVisibility(VISIBLE);
                        bindRepostAvatarsFromHome(list);
                    }
                }
            }
            if (speecChangeListener != null) {
                String desc = respostDesc != null && respostDesc.getText() != null
                        ? respostDesc.getText().toString() : "";
                speecChangeListener.onItemReposted(nowReposted, adapterPosition, videoId, action, desc);
            }
        }



      /*  @Override
        public void reposted(boolean reposted, String videoId, int adapterPosition, String action) {
            clickListener.onItemClicked(videoId, getAbsoluteAdapterPosition(), Constants.TAG_REPOST);

        }*/


    }

    private void openRepostUsersBottomSheet(List<HomeResponse.Result.RepostedData> originalList) {

        BottomSheetDialog dialog = new BottomSheetDialog(mActivity);
        View view = LayoutInflater.from(mActivity)
                .inflate(R.layout.repost_users_bottom_sheet, null);

        RecyclerView rv = view.findViewById(R.id.repostUserListRv);
        rv.setLayoutManager(new LinearLayoutManager(mActivity));

        String currentUserId = GetSet.getUserId();

        List<HomeResponse.Result.RepostedData> sortedList = new ArrayList<>();

        // Add current user first
        for (HomeResponse.Result.RepostedData data : originalList) {
            if (data.getUserId().equals(currentUserId)) {
                sortedList.add(data);
                break;
            }
        }

        // Add other users
        for (HomeResponse.Result.RepostedData data : originalList) {
            if (!data.getUserId().equals(currentUserId)) {
                sortedList.add(data);
            }
        }

        rv.setAdapter(new RepostUsersAdapter(mActivity, sortedList));

        dialog.setContentView(view);
        dialog.show();
    }

    private String selectedGiftCategory = "all";
    private int giftSheetItemWidth;
    private int giftSheetSpanCount = 4;

    private void openGiftDialogNew() {
        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_gift_home, null);
        giftDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentDialog);
        giftDialog.setContentView(sheetView);
        giftDialog.setCancelable(true);
        giftDialog.setCanceledOnTouchOutside(true);

        final int screenHeight = mActivity.getResources().getDisplayMetrics().heightPixels;
        final int sheetHeightPx = (int) (screenHeight * 0.72f);
        final View bottomSheet = giftDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            bottomSheet.setLayoutParams(lp);
            bottomSheet.setBackgroundResource(android.R.color.transparent);
            bottomSheet.setPadding(0, 0, 0, 0);
            // Allow giftHeaderArt to draw half above the purple sheet
            if (bottomSheet instanceof ViewGroup) {
                ((ViewGroup) bottomSheet).setClipChildren(false);
                ((ViewGroup) bottomSheet).setClipToPadding(false);
            }
            if (bottomSheet.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) bottomSheet.getParent();
                parent.setPadding(0, 0, 0, 0);
                parent.setClipChildren(false);
                parent.setClipToPadding(false);
            }
        }
        if (sheetView instanceof ViewGroup) {
            ((ViewGroup) sheetView).setClipChildren(false);
            ((ViewGroup) sheetView).setClipToPadding(false);
        }
        BottomSheetBehavior<FrameLayout> behavior = giftDialog.getBehavior();
        behavior.setDraggable(true);
        behavior.setHideable(true);
        behavior.setPeekHeight(sheetHeightPx);
        behavior.setSkipCollapsed(false);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);

        giftDialog.setOnDismissListener(dialogInterface -> {
            giftPosition = 0;
            selectedGiftCategory = "all";
            if (giftAdapter != null) {
                giftAdapter.setSelectedPosition(RecyclerView.NO_POSITION);
            }
        });

        sendLay = sheetView.findViewById(R.id.sendLay);
        txtAttachmentName = sheetView.findViewById(R.id.txtAttachmentName);
        txtSend = sheetView.findViewById(R.id.txtSend);
        btnSendGift = sheetView.findViewById(R.id.btnSendGift);
        sheettitle = sheetView.findViewById(R.id.sheettitle);
        recyclerView = sheetView.findViewById(R.id.recyclerView);
        giftNullLay = sheetView.findViewById(R.id.nullLay);
        giftNullImage = sheetView.findViewById(R.id.nullImage);
        giftNullText = sheetView.findViewById(R.id.nullText);
        TextView txtGiftBalance = sheetView.findViewById(R.id.txtGiftBalance);
        TextView chipAll = sheetView.findViewById(R.id.chipGiftAll);
        TextView chipPopular = sheetView.findViewById(R.id.chipGiftPopular);
        TextView chipSaudi = sheetView.findViewById(R.id.chipGiftSaudi);
        TextView chipPremium = sheetView.findViewById(R.id.chipGiftPremium);

        if (txtGiftBalance != null) {
            try {
                txtGiftBalance.setText(java.text.NumberFormat.getNumberInstance(java.util.Locale.US)
                        .format(GetSet.getGems() != null ? GetSet.getGems().longValue() : 0L));
            } catch (Exception e) {
                txtGiftBalance.setText(String.valueOf(GetSet.getGems() != null ? GetSet.getGems().intValue() : 0));
            }
        }

        if (giftNullText != null) {
            giftNullText.setText(mActivity.getString(R.string.no_gift_founded));
            giftNullText.setTextColor(ContextCompat.getColor(mActivity, R.color.colorWhite));
        }
        if (giftNullImage != null) {
            giftNullImage.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.gift));
        }

        DisplayMetrics displayMetrics = Resources.getSystem().getDisplayMetrics();
        int screenWidth = displayMetrics.widthPixels;
        giftSheetSpanCount = 4;
        int spacing = (int) (16 * displayMetrics.density);
        int horizontalPadding = (int) (24 * displayMetrics.density);
        int totalSpacing = spacing * (giftSheetSpanCount - 1) + horizontalPadding;
        giftSheetItemWidth = Math.max((screenWidth - totalSpacing) / giftSheetSpanCount, (int) (72 * displayMetrics.density));

        View.OnClickListener chipClick = v -> {
            selectedGiftCategory = "all";
            if (v.getId() == R.id.chipGiftPopular) selectedGiftCategory = "popular";
            else if (v.getId() == R.id.chipGiftSaudi) selectedGiftCategory = "saudi";
            else if (v.getId() == R.id.chipGiftPremium) selectedGiftCategory = "premium";
            updateGiftCategoryChips(chipAll, chipPopular, chipSaudi, chipPremium);
            bindGiftDialogList(giftSheetItemWidth, giftSheetSpanCount);
        };
        if (chipAll != null) chipAll.setOnClickListener(chipClick);
        if (chipPopular != null) chipPopular.setOnClickListener(chipClick);
        if (chipSaudi != null) chipSaudi.setOnClickListener(chipClick);
        if (chipPremium != null) chipPremium.setOnClickListener(chipClick);
        updateGiftCategoryChips(chipAll, chipPopular, chipSaudi, chipPremium);

        // Footer button is Recharge (Figma)
        if (btnSendGift != null) {
            btnSendGift.setOnClickListener(v -> {
                Intent recharge = new Intent(mActivity, GemsStoreActivity.class);
                recharge.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                mActivity.startActivity(recharge);
            });
        }
        if (txtSend != null) {
            txtSend.setOnClickListener(v -> sendSelectedGiftFromSheet());
        }

        bindGiftDialogList(giftSheetItemWidth, giftSheetSpanCount);
        giftDialog.show();

        CommonApi.getGiftsList(mActivity, () -> {
            if (mActivity == null || mActivity.isFinishing() || giftDialog == null || !giftDialog.isShowing()) {
                return;
            }
            mActivity.runOnUiThread(() -> bindGiftDialogList(giftSheetItemWidth, giftSheetSpanCount));
        });
    }

    private void updateGiftCategoryChips(TextView chipAll, TextView chipPopular,
                                         TextView chipSaudi, TextView chipPremium) {
        styleGiftChip(chipAll, "all".equals(selectedGiftCategory));
        styleGiftChip(chipPopular, "popular".equals(selectedGiftCategory));
        styleGiftChip(chipSaudi, "saudi".equals(selectedGiftCategory));
        styleGiftChip(chipPremium, "premium".equals(selectedGiftCategory));
    }

    private void styleGiftChip(TextView chip, boolean selected) {
        if (chip == null) return;
        chip.setBackgroundResource(selected
                ? R.drawable.bg_gift_chip_selected
                : R.drawable.bg_gift_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(mActivity, R.color.colorWhite));
        chip.setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private void sendSelectedGiftFromSheet() {
        if (giftAdapter == null || giftAdapter.getSelectedPosition() == RecyclerView.NO_POSITION
                || tempGiftList == null || tempGiftList.isEmpty()
                || giftPosition < 0 || giftPosition >= tempGiftList.size()) {
            App.makeToast(mActivity.getString(R.string.select_gift_tosend));
            return;
        }
        Gift selected = tempGiftList.get(giftPosition);
        // Keep AdminData index aligned for sendGift() which uses AdminData.giftList.get(giftPosition)
        if (AdminData.giftList != null) {
            for (int i = 0; i < AdminData.giftList.size(); i++) {
                Gift g = AdminData.giftList.get(i);
                if (g != null && selected.getGiftId() != null && selected.getGiftId().equals(g.getGiftId())) {
                    giftPosition = i;
                    break;
                }
            }
        }
        String premium = GetSet.getPremiumMember();
        boolean isPremium = premium != null && premium.equals(Constants.TAG_TRUE);
        long needed = isPremium ? selected.getGiftGemsPrime() : selected.getGiftGems();
        if (GetSet.getGems() < needed) {
            App.makeToast(mActivity.getString(R.string.not_enough_gems));
            return;
        }
        sendGift();
        if (txtAttachmentName != null) {
            txtAttachmentName.setText("");
        }
    }

    /** Bind Gifts sheet from AdminData.giftList (appdefault `gifts`). */
    private void bindGiftDialogList(int itemWidth, int spanCount) {
        if (AdminData.giftList == null) {
            AdminData.giftList = new ArrayList<>();
        }
        int previousSelection = giftAdapter != null ? giftAdapter.getSelectedPosition() : RecyclerView.NO_POSITION;
        tempGiftList = filterGiftsByCategory(AdminData.giftList, selectedGiftCategory);

        if (giftNullLay != null && recyclerView != null) {
            if (!tempGiftList.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                giftNullLay.setVisibility(View.GONE);
            } else {
                giftNullLay.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        }

        if (recyclerView == null) {
            return;
        }
        giftAdapter = new GiftAdapter(mActivity, tempGiftList, this, itemWidth);
        if (previousSelection >= 0 && previousSelection < tempGiftList.size()) {
            giftAdapter.setSelectedPosition(previousSelection);
        }
        recyclerView.setLayoutManager(new GridLayoutManager(mActivity, spanCount));
        recyclerView.setAdapter(giftAdapter);
        giftAdapter.notifyDataSetChanged();
    }

    /** Soft client filter until gift categories exist in API. */
    private List<Gift> filterGiftsByCategory(List<Gift> source, String category) {
        List<Gift> out = new ArrayList<>();
        if (source == null) return out;
        if (category == null || "all".equals(category)) {
            out.addAll(source);
            return out;
        }
        for (Gift g : source) {
            if (g == null) continue;
            String title = g.getGiftTitle() != null ? g.getGiftTitle().toLowerCase(java.util.Locale.US) : "";
            if ("saudi".equals(category) && (title.contains("saudi") || title.contains("arab") || title.contains("teapot") || title.contains("suruma"))) {
                out.add(g);
            } else if ("premium".equals(category) && g.getGiftGems() >= 50) {
                out.add(g);
            } else if ("popular".equals(category) && g.getGiftGems() > 0 && g.getGiftGems() <= 80) {
                out.add(g);
            }
        }
        // If filter empty, fall back to full list so sheet is never blank
        if (out.isEmpty()) {
            out.addAll(source);
        }
        return out;
    }


    public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private final int spanCount;
        private final int spacing;
        private final boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column

            // Debugging the offsets and spacing
            // Log.d("GridSpacing", "Position: " + position + ", Column: " + column);

            if (includeEdge) {
                // Left spacing
                outRect.left = spacing - column * spacing / spanCount;

                // Right spacing
                outRect.right = (column + 1) * spacing / spanCount;

                // Top spacing (for the first row)
                if (position < spanCount) {
                    outRect.top = spacing;
                }
                // Bottom spacing for all rows
                outRect.bottom = spacing;
            } else {
                // Left spacing for items not in the first column
                outRect.left = column * spacing / spanCount;

                // Right spacing for items not in the last column
                outRect.right = spacing - (column + 1) * spacing / spanCount;

                // Top spacing for all except the first row
                if (position >= spanCount) {
                    outRect.top = spacing;
                }
            }
        }
    }


    private void openGiftDialog() {

        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_gift_home, null);
        giftDialog = new BottomSheetDialog(mActivity, R.style.BottomSheetDialog); // Style here
        giftDialog.setContentView(sheetView);

        giftDialog.setOnDismissListener(dialogInterface -> {

        });

        viewPager = sheetView.findViewById(R.id.viewPager);
        sendLay = sheetView.findViewById(R.id.sendLay);
        txtAttachmentName = sheetView.findViewById(R.id.txtAttachmentName);
        txtSend = sheetView.findViewById(R.id.txtSend);
        pagerIndicator = sheetView.findViewById(R.id.pagerIndicator);
        giftNullLay = sheetView.findViewById(R.id.nullLay);
        giftNullImage = sheetView.findViewById(R.id.nullImage);
        giftNullText = sheetView.findViewById(R.id.nullText);

        giftNullText.setText(mActivity.getString(R.string.no_gift_founded));
        giftNullText.setTextColor(ContextCompat.getColor(mActivity, R.color.colorWhite));
        giftNullImage.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.gift));
        sendLay.setVisibility(View.GONE);

        setViewPager();
        giftDialog.show();

        txtSend.setOnClickListener(view -> {
            sendGift();
            sendLay.setVisibility(View.GONE);
            txtAttachmentName.setText("");
        });
    }

    private void setViewPager() {
        int count;
        if (AdminData.giftList != null && AdminData.giftList.size() <= ITEM_LIMIT) {
            count = 1;
        } else {
            count = AdminData.giftList.size() % ITEM_LIMIT == 0 ? AdminData.giftList.size() / ITEM_LIMIT : (AdminData.giftList.size() / ITEM_LIMIT) + 1;
        }


        if (giftNullLay != null) {
            if (!AdminData.giftList.isEmpty()) {
                viewPager.setVisibility(View.VISIBLE);
                giftNullLay.setVisibility(View.GONE);
                pagerIndicator.setVisibility(View.VISIBLE);
            } else {
                giftNullLay.setVisibility(View.VISIBLE);
                viewPager.setVisibility(View.INVISIBLE);
                pagerIndicator.setVisibility(View.GONE);
            }
        }

        ViewPagerAdapter pagerAdapter = new ViewPagerAdapter(mActivity, count, Constants.TYPE_GIFTS);
        viewPager.setAdapter(pagerAdapter);
        pagerIndicator.setViewPager(viewPager);
        viewPager.setCurrentItem(0);

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                loadItems();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    public class ViewPagerAdapter extends PagerAdapter {
        private final Context context;
        private int count = 0;
        private String type = "";

        public ViewPagerAdapter(Context context, int count, String type) {
            this.context = context;
            this.type = type;
            this.count = count;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.layout_stickers, container, false);
            recyclerView = itemView.findViewById(R.id.recyclerView);

            loadItems();

            container.addView(itemView, 0);
            return itemView;
        }

        @Override
        public int getCount() {
            return count;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup view, int position, @NonNull Object object) {
            view.removeView((View) object);
        }
    }

    private void loadItems() {
        /*Set Array list by 8*/
        int start = viewPager.getCurrentItem() * ITEM_LIMIT;
        int end = start + (ITEM_LIMIT - 1);

        if (end > AdminData.giftList.size()) {
            end = AdminData.giftList.size() - 1;
        } else if (AdminData.giftList.size() <= end) {
            end = AdminData.giftList.size() - 1;
        }
        loadGifts(start, end);
    }

    private void loadGifts(int start, int end) {

        tempGiftList = new ArrayList<>();

        /*tempGiftList used only for display, For send AdminData.giftList used*/

        for (int i = start; i <= end; i++) {
            tempGiftList.add(AdminData.giftList.get(i));
        }
        giftAdapter = new GiftAdapter(mActivity, tempGiftList, this, 70);
        Timber.d("loadGifts: %s", new Gson().toJson(tempGiftList));
        stickerLayoutManager = new GridLayoutManager(mActivity, 2, GridLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(stickerLayoutManager);
        ((SimpleItemAnimator) Objects.requireNonNull(recyclerView.getItemAnimator())).setSupportsChangeAnimations(false);
        recyclerView.setAdapter(giftAdapter);
        giftAdapter.notifyDataSetChanged();

    }

    private static final long GIFT_OVERLAY_DURATION_MS = 5000L;

    /**
     * Show selected gift icon on giftSendImage with floating 3D tumble, then hide after 5s.
     */
    private void playGiftSendAnimation(ImageView giftSendImage, String giftIconUrl) {
        if (giftSendImage == null) {
            return;
        }
        Object existing = giftSendImage.getTag(R.id.giftSendImage);
        if (existing instanceof Animator) {
            ((Animator) existing).cancel();
        }
        Object pendingHide = giftSendImage.getTag(R.id.txt_gift_count);
        if (pendingHide instanceof Runnable) {
            giftSendImage.removeCallbacks((Runnable) pendingHide);
        }
        giftSendImage.animate().cancel();
        giftSendImage.setVisibility(View.VISIBLE);
        giftSendImage.setAlpha(1f);
        giftSendImage.setScaleX(1f);
        giftSendImage.setScaleY(1f);
        giftSendImage.setRotation(0f);
        giftSendImage.setRotationX(0f);
        giftSendImage.setRotationY(0f);
        giftSendImage.setTranslationY(0f);
        giftSendImage.setTranslationX(0f);

        if (giftIconUrl != null && !giftIconUrl.trim().isEmpty()) {
            Glide.with(giftSendImage.getContext())
                    .load(giftIconUrl)
                    .into(giftSendImage);
        } else {
            giftSendImage.setImageResource(R.drawable.gift_primary);
        }

        giftSendImage.post(() -> {
            if (giftSendImage.getWindowToken() == null) return;

            int w = giftSendImage.getWidth();
            int h = giftSendImage.getHeight();
            if (w <= 0 || h <= 0) {
                ViewGroup.LayoutParams lp = giftSendImage.getLayoutParams();
                w = lp != null ? lp.width : 0;
                h = lp != null ? lp.height : 0;
            }
            giftSendImage.setPivotX(Math.max(w, 1) / 2f);
            giftSendImage.setPivotY(Math.max(h, 1) / 2f);

            float density = giftSendImage.getResources().getDisplayMetrics().density;
            giftSendImage.setCameraDistance(Math.max(w, 180) * density * 12f);
            giftSendImage.setLayerType(View.LAYER_TYPE_HARDWARE, null);

            float bob = 14f * density;

            ObjectAnimator floatY = ObjectAnimator.ofFloat(
                    giftSendImage, View.TRANSLATION_Y, 0f, -bob, 0f, bob * 0.55f, 0f);
            floatY.setDuration(2800);
            floatY.setRepeatCount(ValueAnimator.INFINITE);
            floatY.setRepeatMode(ValueAnimator.RESTART);
            floatY.setInterpolator(new AccelerateDecelerateInterpolator());

            ObjectAnimator tumbleX = ObjectAnimator.ofFloat(giftSendImage, View.ROTATION_X, 0f, 360f);
            tumbleX.setDuration(3600);
            tumbleX.setRepeatCount(ValueAnimator.INFINITE);
            tumbleX.setRepeatMode(ValueAnimator.RESTART);
            tumbleX.setInterpolator(new LinearInterpolator());

            ObjectAnimator wobbleY = ObjectAnimator.ofFloat(giftSendImage, View.ROTATION_Y, -32f, 32f);
            wobbleY.setDuration(2200);
            wobbleY.setRepeatCount(ValueAnimator.INFINITE);
            wobbleY.setRepeatMode(ValueAnimator.REVERSE);
            wobbleY.setInterpolator(new AccelerateDecelerateInterpolator());

            ObjectAnimator twistZ = ObjectAnimator.ofFloat(giftSendImage, View.ROTATION, -10f, 10f);
            twistZ.setDuration(1800);
            twistZ.setRepeatCount(ValueAnimator.INFINITE);
            twistZ.setRepeatMode(ValueAnimator.REVERSE);
            twistZ.setInterpolator(new AccelerateDecelerateInterpolator());

            ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                    giftSendImage,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 0.94f, 1.1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.94f, 1.1f));
            pulse.setDuration(1400);
            pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setRepeatMode(ValueAnimator.REVERSE);
            pulse.setInterpolator(new AccelerateDecelerateInterpolator());

            AnimatorSet set = new AnimatorSet();
            set.playTogether(floatY, tumbleX, wobbleY, twistZ, pulse);
            giftSendImage.setTag(R.id.giftSendImage, set);
            set.start();
        });

        Runnable hideGift = () -> {
            Object animTag = giftSendImage.getTag(R.id.giftSendImage);
            if (animTag instanceof Animator) {
                ((Animator) animTag).cancel();
            }
            giftSendImage.animate().cancel();
            giftSendImage.setLayerType(View.LAYER_TYPE_NONE, null);
            giftSendImage.setRotation(0f);
            giftSendImage.setRotationX(0f);
            giftSendImage.setRotationY(0f);
            giftSendImage.setTranslationY(0f);
            giftSendImage.setTranslationX(0f);
            giftSendImage.setScaleX(1f);
            giftSendImage.setScaleY(1f);
            giftSendImage.setVisibility(View.GONE);
            giftSendImage.setTag(R.id.giftSendImage, null);
            giftSendImage.setTag(R.id.txt_gift_count, null);
        };
        giftSendImage.setTag(R.id.txt_gift_count, hideGift);
        giftSendImage.postDelayed(hideGift, GIFT_OVERLAY_DURATION_MS);
    }

    public void sendGift() {
        if (NetworkReceiver.isConnected()) {
            if (SelectedVideoPosition >= 0) {
                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                map.put(Constants.TAG_VIDEO_ID, String.valueOf(mHomeApiResponse.get(SelectedVideoPosition).getVideoId()));
                map.put(Constants.TAG_GIFT_ID, AdminData.giftList.get(giftPosition).getGiftId());
                map.put(Constants.TAG_GEMS_EARNINGS, "" + AdminData.giftList.get(giftPosition).getGiftGems());
                map.put(Constants.TAG_GEMS_COUNT, "" + (SharedPref.getString(SharedPref.IS_PREMIUM_MEMBER, "false").equals("true") ?
                        AdminData.giftList.get(giftPosition).getGiftGemsPrime() : AdminData.giftList.get(giftPosition).getGiftGems()));
                Timber.d("sendGift: %s", App.getGsonPrettyInstance().toJson(map));

                Call<Map<String, String>> call = apiInterface.sendGift(map);
                call.enqueue(new Callback<Map<String, String>>() {

                    @Override
                    public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                        if (response.isSuccessful()) {
                            if (response.body() != null && response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                                Timber.d("onResponse: %s", App.getGsonPrettyInstance().toJson(response.body()));
                                giftDialog.dismiss();
                                // update home following video
                                EventBus.getDefault().post(new FollowingUpdateGiftMessageCount(mHomeApiResponse.get(SelectedVideoPosition).getVideoId(), "gift", response.body().get("giftcount")));

                                Bundle payload = new Bundle();
                                payload.putString("gift_count", response.body().get("giftcount"));
                                String giftIcon = AdminData.giftList != null
                                        && giftPosition >= 0
                                        && giftPosition < AdminData.giftList.size()
                                        ? AdminData.giftList.get(giftPosition).getGiftIcon()
                                        : null;
                                if (giftIcon != null) {
                                    payload.putString("gift_icon", giftIcon);
                                }
                                mHomeApiResponse.get(SelectedVideoPosition).setVideoGiftCounts(response.body().get("giftcount"));
                                notifyItemChanged(SelectedVideoPosition, payload);


                            } else if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast("Account is blocked");
                                GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(mActivity).clearDB();
                                Intent logout = new Intent(mActivity, LoginActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mActivity.startActivity(logout);
                            }
                        }
                    }

                    @Override

                    public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {

                    }
                });
            }

        } else {
            Toasty.error(mActivity, mActivity.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    /*private void openCommentList(String publisherId, String videoId, int adapterPosition) {

        commentList.clear();
        tagged_user_id = "";
        tagged_user_name = "";
        list_tagged_user_ids.clear();
        list_tagged_user_names.clear();

        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_video_commend_view, null);
        // commentListDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentDialog); // Style here
        commentListDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentNewDialog); // Style here
        commentListDialog.setContentView(sheetView);

        commentListDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);

        addComment = sheetView.findViewById(R.id.addComment);
        commentCount = sheetView.findViewById(R.id.commentCount);
        bindCommentSortFilter(sheetView, videoId, adapterPosition);
        commentRec = sheetView.findViewById(R.id.commentRec);
        sendCommentLay = sheetView.findViewById(R.id.sendCommentLay);
//        rootView = sheetView.findViewById(R.id.rootView);
        headerBottom = sheetView.findViewById(R.id.headerBottom);
        mSwipeVideoComment = sheetView.findViewById(R.id.mSwipeVideoComment);
        ImageView btnClose = sheetView.findViewById(R.id.btnClose);
        noCommands = sheetView.findViewById(R.id.noCommands);
        noCommentLay = sheetView.findViewById(R.id.noCommentLay);
        txtCommentsDisabled = sheetView.findViewById(R.id.txtCommentsDisabled);
        ivCommentFilter = sheetView.findViewById(R.id.ivCommentFilter);
        btnCommentFilter = sheetView.findViewById(R.id.btnCommentFilter);
        userCanComment = true;
        if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        // Hide filter until API confirms comments are allowed (avoids flash when off)
        if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.GONE);
        if (btnCommentFilter != null) {
            btnCommentFilter.setClickable(false);
            btnCommentFilter.setEnabled(false);
        }


        mSwipeVideoComment.setColorSchemeColors(ContextCompat.getColor(mActivity.getApplicationContext(), R.color.colorPrimary));

        commentListDialog.show();


        commendAdapter = new CommentAdapter(mActivity, commentList, publisherId, videoId, adapterPosition, new AdapterItemClickListener() {
            @Override
            public void onItemClicked(Object o, int position, String type) {
                if (type.equals(Constants.TAG_USER_NAME)) {
                    String userName = (String) o;
                    if (userName.equals(GetSet.getUserName())) {
                        Intent profile = new Intent(mActivity.getApplicationContext(), MyProfileActivity.class);
                        profile.putExtra(Constants.TAG_EDIT, true);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    } else {
                        Intent profile = new Intent(mActivity.getApplicationContext(), OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_NAME, userName);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    }
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                } else {
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                    if (type.equals(Constants.TAG_USERS)) {
                        String userId = (String) o;
                        if (userId.equals(GetSet.getUserId())) {
                            Intent profile = new Intent(mActivity, MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_EDIT, true);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        } else {
                            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, userId);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        }
                    }
                }
            }
        });
        linearLayoutManager = new LinearLayoutManager(mActivity.getApplicationContext());
        commentRec.setLayoutManager(linearLayoutManager);
        commendAdapter.setCommentSort(commentSort);
        commentRec.setAdapter(commendAdapter);

        mSwipeVideoComment.setOnRefreshListener(() -> swipeRefresh(true, videoId, adapterPosition));


        //addComment.setVisibility(View.INVISIBLE/);
        videoScrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                if (commentList.size() <= lastOffsetVideo) return;
                else lastOffsetVideo = commentList.size();

                loadMoreCheckVideoCommand = "loadmore";
                Log.e("videoDialog", "-" + "cmmentapicall");
                getCommand(lastOffsetVideo, videoId, adapterPosition);

            }
        };
        commentRec.addOnScrollListener(videoScrollListener);


        sendCommentLay.setVisibility(View.INVISIBLE);
        swipeRefresh(true, videoId, adapterPosition);

        btnClose.setOnClickListener(v -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            commentListDialog.setDismissWithAnimation(true);
            if (commentListDialog.isShowing()) commentListDialog.dismiss();
            if (commentEditDialog != null && commentEditDialog.isShowing())
                commentEditDialog.dismiss();
        });

        sendCommentLay.setOnClickListener(v -> {
            topBottomSheet(videoId, adapterPosition, addComment.getText().toString());
        });

        commentListDialog.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
//                    Timber.i("keyCode check %s" , VideoCommentSentDialog.isShowing());
                if (commentEditDialog != null && commentEditDialog.isShowing()) {
                    commentEditDialog.dismiss();
                    return true;
                } else {
                    return false;
                }
            }
            Timber.i("keyCode check %s", "return");
            return false;
        });

        commentListDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            }
        });

        commentListDialog.setOnDismissListener(dialogInterface -> {
            EventBus.getDefault().post(new VideoZoomEvent(0f, 0));
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);      });
    }
*/

    /*@SuppressLint("InflateParams")
    private void openCommentList(String publisherId, String videoId, int adapterPosition) {
        // reset state
        commentList.clear();
        tagged_user_id = "";
        tagged_user_name = "";
        list_tagged_user_ids.clear();
        list_tagged_user_names.clear();

        // inflate sheet layout
        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_video_commend_view, null);

        // create dialog
        final BottomSheetDialog commentListDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentNewDialog);
        commentListDialog.setContentView(sheetView);

        // ------------- IMPORTANT: force dialog to be half-screen -------------
        // compute desired half-height (50% of screen)
        int screenHeight = mActivity.getResources().getDisplayMetrics().heightPixels;
        final int halfHeightPx = (int) (screenHeight * 0.50f); // change 0.50f to 0.55f for 55% etc.

        // Get the bottom sheet view (the parent of sheetView)
        final View bottomSheet = commentListDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            // set explicit height so the sheet doesn't expand to full screen
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            lp.height = halfHeightPx;
            bottomSheet.setLayoutParams(lp);
        }

        // Grab behavior
        final BottomSheetBehavior<FrameLayout> behavior = commentListDialog.getBehavior();
        // make it draggable and skip collapsed not used here so user can expand if needed
        behavior.setDraggable(true);

        // Set the peek height to half screen and start collapsed (so initial shown = half)
        behavior.setPeekHeight(halfHeightPx);
        behavior.setSkipCollapsed(false);
        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // ---------------- Bind views ----------------
        addComment = sheetView.findViewById(R.id.addComment);
        commentCount = sheetView.findViewById(R.id.commentCount);
        bindCommentSortFilter(sheetView, videoId, adapterPosition);
        commentRec = sheetView.findViewById(R.id.commentRec);
        sendCommentLay = sheetView.findViewById(R.id.sendCommentLay);
        headerBottom = sheetView.findViewById(R.id.headerBottom);
        mSwipeVideoComment = sheetView.findViewById(R.id.mSwipeVideoComment);
        ImageView btnClose = sheetView.findViewById(R.id.btnClose);
        noCommands = sheetView.findViewById(R.id.noCommands);
        noCommentLay = sheetView.findViewById(R.id.noCommentLay);
        txtCommentsDisabled = sheetView.findViewById(R.id.txtCommentsDisabled);
        ivCommentFilter = sheetView.findViewById(R.id.ivCommentFilter);
        btnCommentFilter = sheetView.findViewById(R.id.btnCommentFilter);
        userCanComment = true;
        if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        // Hide filter until API confirms comments are allowed (avoids flash when off)
        if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.GONE);
        if (btnCommentFilter != null) {
            btnCommentFilter.setClickable(false);
            btnCommentFilter.setEnabled(false);
        }

        mSwipeVideoComment.setColorSchemeColors(ContextCompat.getColor(mActivity.getApplicationContext(), R.color.colorPrimary));
        commentCount.setText(mActivity.getString(R.string.comments)); // or set real count later

        // Setup Recycler
        linearLayoutManager = new LinearLayoutManager(mActivity.getApplicationContext());
        commendAdapter = new CommentAdapter(mActivity, commentList, publisherId, videoId, adapterPosition, new AdapterItemClickListener() {
            @Override
            public void onItemClicked(Object o, int position, String type) {
                // reuse your logic (navigate to profile etc.)
                if (type.equals(Constants.TAG_USER_NAME)) {
                    String userName = (String) o;
                    if (userName.equals(GetSet.getUserName())) {
                        Intent profile = new Intent(mActivity.getApplicationContext(), MyProfileActivity.class);
                        profile.putExtra(Constants.TAG_EDIT, true);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    } else {
                        Intent profile = new Intent(mActivity.getApplicationContext(), OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_NAME, userName);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    }
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                } else {
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                    if (type.equals(Constants.TAG_USERS)) {
                        String userId = (String) o;
                        if (userId.equals(GetSet.getUserId())) {
                            Intent profile = new Intent(mActivity, MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_EDIT, true);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        } else {
                            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, userId);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        }
                    }
                }
            }
        });
        commentRec.setLayoutManager(linearLayoutManager);
        commendAdapter.setCommentSort(commentSort);
        commentRec.setAdapter(commendAdapter);

        // scroll listener for pagination
        videoScrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                if (commentList.size() <= lastOffsetVideo) return;
                else lastOffsetVideo = commentList.size();

                loadMoreCheckVideoCommand = "loadmore";
                Timber.d("Loading more comments");
                getCommand(lastOffsetVideo, videoId, adapterPosition);
            }
        };
        commentRec.addOnScrollListener(videoScrollListener);

        // send comment
        sendCommentLay.setVisibility(View.INVISIBLE);
        sendCommentLay.setOnClickListener(v -> {
            String text = addComment.getText().toString().trim();
            if (!text.isEmpty()) topBottomSheet(videoId, adapterPosition, text);
        });

        // close button
        btnClose.setOnClickListener(v -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            commentListDialog.setDismissWithAnimation(true);
            if (commentListDialog.isShowing()) commentListDialog.dismiss();
            if (commentEditDialog != null && commentEditDialog.isShowing())
                commentEditDialog.dismiss();
        });

        // handle back key when dialog is open (keep existing behavior)
        commentListDialog.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                if (commentEditDialog != null && commentEditDialog.isShowing()) {
                    commentEditDialog.dismiss();
                    return true;
                } else {
                    return false;
                }
            }
            return false;
        });

        // ----------------- Sync video animation with sheet -----------------
        // Live update while dragging: slideOffset ranges 0.0 (collapsed) -> 1.0 (expanded)
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheetView, int newState) {
                // When user fully expands/collapses we may want to ensure final state
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    // collapsed = half-screen initial
                    EventBus.getDefault().post(new VideoZoomEvent(1f));
                } else if (newState == BottomSheetBehavior.STATE_HIDDEN || newState == BottomSheetBehavior.STATE_DRAGGING) {
                    // nothing
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    // fully expanded (if user drags up) -> you may want to shrink video more
                    EventBus.getDefault().post(new VideoZoomEvent(1f));
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheetView, float slideOffset) {
                // slideOffset: 0 -> collapsed (half), 1 -> fully expanded (if user pulls)
                // We want mapping 0 -> 1f (video shrunk), and if user drags further maybe keep same.
                // To allow a reversed mapping (so at collapsed video is shrunk),
                // we transform the offset: when sheet is shown collapsed -> slideOffset is 0.0,
                // but we still want video shrunk. So we will map offsetRange [-1..1] to zoomValue.
                // Simpler: treat slideOffset 0..1 as progressive and post (1 - (1 - minZoom) * slideOffset)
                // BUT to ensure at collapsed (0) the video is shrunk, just post 1f on show,
                // and here we post a value between 1f and 0f only if needed.
                float normalized = slideOffset; // 0..1
                // We want videoScaleFactor t such that t=1 (shrunk) when collapsed (normalized=0),
                // and t=0 (full-screen) when sheet dismissed. But onSlide occurs only while visible.
                // We'll invert normalized: t = 1 - normalized; then clamp.
                float t = 1f - Math.max(0f, Math.min(1f, normalized));
                // However this will produce t near 1 when collapsed and approaching 0 when fully expanded (if sheet covers full screen)
                // To ensure we don't send exactly 0 on expand, clamp min to 0f
                EventBus.getDefault().post(new VideoZoomEvent(t));
            }
        });

        // When the sheet is shown, shrink video (we want animation immediately)
        commentListDialog.setOnShowListener(dialog -> {
            int screenHe = mActivity.getResources().getDisplayMetrics().heightPixels;
            int availableVideoHeight = screenHe - halfHeightPx;
            // send zoom event with scale=1f (shrunk) and available height in px
            EventBus.getDefault().post(new VideoZoomEvent(1f, availableVideoHeight));
        });

        // When dismissed -> restore video and clean up
        commentListDialog.setOnDismissListener(dialogInterface -> {
            EventBus.getDefault().post(new VideoZoomEvent(0f, 0));
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            // remove callback to avoid leaks
            try {
                behavior.removeBottomSheetCallback(null); // no-op; if you kept a reference store it and remove
            } catch (Exception ignored) {}
        });

        // finally show
        commentListDialog.show();

        // initial load
        swipeRefresh(true, videoId, adapterPosition);
    }
*/

    //working on center
 /*   @SuppressLint("InflateParams")
    private void openCommentList(String publisherId, String videoId, int adapterPosition) {
        // reset state
        commentList.clear();
        tagged_user_id = "";
        tagged_user_name = "";
        list_tagged_user_ids.clear();
        list_tagged_user_names.clear();

        // inflate sheet layout
        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_video_commend_view, null);

        // create dialog
        final BottomSheetDialog commentListDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentNewDialog);
        commentListDialog.setContentView(sheetView);

        // ------------- IMPORTANT: force dialog to be half-screen -------------
        final int screenHeight = mActivity.getResources().getDisplayMetrics().heightPixels;
        final int halfHeightPx = (int) (screenHeight * 0.50f); // adjust 0.50f -> 0.55f if you want larger sheet

        // Get the bottom sheet view (the parent of sheetView)
        final View bottomSheet = commentListDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            // set explicit height so the sheet doesn't expand to full screen initially
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            lp.height = halfHeightPx;
            bottomSheet.setLayoutParams(lp);
        }

        // Grab behavior
        final BottomSheetBehavior<FrameLayout> behavior = commentListDialog.getBehavior();
        behavior.setDraggable(true);
        behavior.setPeekHeight(halfHeightPx);
        behavior.setSkipCollapsed(false);
        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // ---------------- Bind views ----------------
        addComment = sheetView.findViewById(R.id.addComment);
        commentCount = sheetView.findViewById(R.id.commentCount);
        bindCommentSortFilter(sheetView, videoId, adapterPosition);
        commentRec = sheetView.findViewById(R.id.commentRec);
        sendCommentLay = sheetView.findViewById(R.id.sendCommentLay);
        headerBottom = sheetView.findViewById(R.id.headerBottom);
        mSwipeVideoComment = sheetView.findViewById(R.id.mSwipeVideoComment);
        ImageView btnClose = sheetView.findViewById(R.id.btnClose);
        noCommands = sheetView.findViewById(R.id.noCommands);
        noCommentLay = sheetView.findViewById(R.id.noCommentLay);
        txtCommentsDisabled = sheetView.findViewById(R.id.txtCommentsDisabled);
        ivCommentFilter = sheetView.findViewById(R.id.ivCommentFilter);
        btnCommentFilter = sheetView.findViewById(R.id.btnCommentFilter);
        userCanComment = true;
        if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        // Hide filter until API confirms comments are allowed (avoids flash when off)
        if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.GONE);
        if (btnCommentFilter != null) {
            btnCommentFilter.setClickable(false);
            btnCommentFilter.setEnabled(false);
        }

        mSwipeVideoComment.setColorSchemeColors(ContextCompat.getColor(mActivity.getApplicationContext(), R.color.colorPrimary));
        commentCount.setText(mActivity.getString(R.string.comments)); // or set real count later

        // Setup Recycler
        linearLayoutManager = new LinearLayoutManager(mActivity.getApplicationContext());
        commendAdapter = new CommentAdapter(mActivity, commentList, publisherId, videoId, adapterPosition, new AdapterItemClickListener() {
            @Override
            public void onItemClicked(Object o, int position, String type) {
                // reuse your logic (navigate to profile etc.)
                if (type.equals(Constants.TAG_USER_NAME)) {
                    String userName = (String) o;
                    if (userName.equals(GetSet.getUserName())) {
                        Intent profile = new Intent(mActivity.getApplicationContext(), MyProfileActivity.class);
                        profile.putExtra(Constants.TAG_EDIT, true);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    } else {
                        Intent profile = new Intent(mActivity.getApplicationContext(), OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_NAME, userName);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    }
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                } else {
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                    if (type.equals(Constants.TAG_USERS)) {
                        String userId = (String) o;
                        if (userId.equals(GetSet.getUserId())) {
                            Intent profile = new Intent(mActivity, MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_EDIT, true);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        } else {
                            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, userId);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        }
                    }
                }
            }
        });
        commentRec.setLayoutManager(linearLayoutManager);
        commendAdapter.setCommentSort(commentSort);
        commentRec.setAdapter(commendAdapter);

        // scroll listener for pagination
        videoScrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                if (commentList.size() <= lastOffsetVideo) return;
                else lastOffsetVideo = commentList.size();

                loadMoreCheckVideoCommand = "loadmore";
                Timber.d("Loading more comments");
                getCommand(lastOffsetVideo, videoId, adapterPosition);
            }
        };
        commentRec.addOnScrollListener(videoScrollListener);

        // send comment
        sendCommentLay.setVisibility(View.INVISIBLE);
        sendCommentLay.setOnClickListener(v -> {
            String text = addComment.getText().toString().trim();
            if (!text.isEmpty()) topBottomSheet(videoId, adapterPosition, text);
        });

        // close button
        btnClose.setOnClickListener(v -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            commentListDialog.setDismissWithAnimation(true);
            if (commentListDialog.isShowing()) commentListDialog.dismiss();
            if (commentEditDialog != null && commentEditDialog.isShowing())
                commentEditDialog.dismiss();
        });

        // handle back key when dialog is open (keep existing behavior)
        commentListDialog.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                if (commentEditDialog != null && commentEditDialog.isShowing()) {
                    commentEditDialog.dismiss();
                    return true;
                } else {
                    return false;
                }
            }
            return false;
        });

        // ----------------- Sync video animation with sheet -----------------
        // Live update while dragging: compute available height above the sheet using bsv.getTop()
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheetView, int newState) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED || newState == BottomSheetBehavior.STATE_EXPANDED) {
                    // When collapsed/expanded send a final event: t=1 (shrunk) and accurate avail height
                    int avail = (bottomSheetView.getTop() > 0) ? bottomSheetView.getTop() : Math.max(0, screenHeight - halfHeightPx);
                    EventBus.getDefault().post(new VideoZoomEvent(1f, avail));
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheetView, float slideOffset) {
                // slideOffset: 0 -> collapsed(peek) , 1 -> fully expanded
                float normalized = Math.max(0f, Math.min(1f, slideOffset));
                // t: 1 (collapsed/peek) -> 0 (fully expanded)
                float t = 1f - normalized;
                // available height above sheet is the sheet's top Y coordinate
                int availableVideoHeight = Math.max(0, bottomSheetView.getTop());
                EventBus.getDefault().post(new VideoZoomEvent(t, availableVideoHeight));
            }
        });

        // When the sheet is shown, post initial available height (screen - peek)
        commentListDialog.setOnShowListener(dialog -> {
            int availableVideoHeight = Math.max(0, screenHeight - halfHeightPx);
            EventBus.getDefault().post(new VideoZoomEvent(1f, availableVideoHeight));
        });

        // When dismissed -> restore video and clean up
        commentListDialog.setOnDismissListener(dialogInterface -> {
            EventBus.getDefault().post(new VideoZoomEvent(0f, 0));
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            // No direct removeBottomSheetCallback() here because we used an anonymous; GC will clear when dialog dismissed
        });

        // finally show
        commentListDialog.show();

        // initial load
        swipeRefresh(true, videoId, adapterPosition);
    }
*/

    @SuppressLint("InflateParams")
    private void openCommentList(String publisherId, String videoId, int adapterPosition, LinearLayout leftSideView) {
        // reset state
        commentList.clear();
        tagged_user_id = "";
        tagged_user_name = "";
        list_tagged_user_ids.clear();
        list_tagged_user_names.clear();
        replyParentId = null;
        replyToId = null;
        replyToUserId = null;
        editingCommentId = null;

        // inflate sheet layout
        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_video_commend_view, null);

        // create dialog
        final BottomSheetDialog commentListDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentNewDialog1);
        commentListDialog.setContentView(sheetView);

        // ------------- IMPORTANT: force dialog to be 50/50 split like screenshot - no gaps, video fills top half completely -------------
        final int screenHeight = mActivity.getResources().getDisplayMetrics().heightPixels;
        // Slightly taller so poll + comments have room; still leaves video visible above
        final int halfHeightPx = (int) (screenHeight * 0.72f);
        final int fullScreenHeight = screenHeight;

        // Get the bottom sheet view (the parent of sheetView)
        final View bottomSheet = commentListDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            // set explicit height so the sheet doesn't expand to full screen initially
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            lp.height = halfHeightPx;
            bottomSheet.setLayoutParams(lp);

            // Remove any padding/margin gaps between video and dialog
            bottomSheet.setPadding(0, 0, 0, 0);
            if (bottomSheet instanceof ViewGroup) {
                ((ViewGroup) bottomSheet).setClipToPadding(false);
                ((ViewGroup) bottomSheet).setClipChildren(false);
            }

            // Ensure dialog fills to bottom with no gaps
            if (bottomSheet.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams marginParams = (ViewGroup.MarginLayoutParams) bottomSheet.getLayoutParams();
                marginParams.setMargins(0, 0, 0, 0);
                marginParams.bottomMargin = 0;
                bottomSheet.setLayoutParams(marginParams);
            }

            // Remove gaps from parent container (CoordinatorLayout)
            ViewParent parent = bottomSheet.getParent();
            if (parent instanceof View) {
                View parentView = (View) parent;
                parentView.setPadding(0, 0, 0, 0);
                if (parentView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) parentView.getLayoutParams();
                    params.setMargins(0, 0, 0, 0);
                    params.bottomMargin = 0;
                    parentView.setLayoutParams(params);
                }
            }
        }

        // Also remove padding from the sheet view itself
        sheetView.setPadding(0, 0, 0, 0);

        // Aggressively remove all bottom gaps
        if (sheetView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) sheetView.getLayoutParams();
            params.setMargins(0, 0, 0, 0);
            params.bottomMargin = 0;
            sheetView.setLayoutParams(params);
        }

        // Remove gaps from the root container
        View rootContainer = sheetView.findViewById(R.id.headerBottom);
        if (rootContainer != null) {
            rootContainer.setPadding(0, 0, 0, 0);
            if (rootContainer.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) rootContainer.getLayoutParams();
                params.setMargins(0, 0, 0, 0);
                params.bottomMargin = 0;
                rootContainer.setLayoutParams(params);
            }
        }


        // Remove gaps from sendCommentLay at the bottom
        View sendCommentLayView = sheetView.findViewById(R.id.sendCommentLay);
        if (sendCommentLayView != null) {
            sendCommentLayView.setPadding(sendCommentLayView.getPaddingLeft(), sendCommentLayView.getPaddingTop(),
                    sendCommentLayView.getPaddingRight(), 0); // Remove bottom padding
            if (sendCommentLayView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) sendCommentLayView.getLayoutParams();
                params.bottomMargin = 0;
                sendCommentLayView.setLayoutParams(params);
            }
        }

        // Grab behavior
        final BottomSheetBehavior<FrameLayout> behavior = commentListDialog.getBehavior();
        behavior.setPeekHeight(halfHeightPx);
        behavior.setSkipCollapsed(false); // Allow collapsed state
        // Swipe down dismisses; keep resting height fixed (no expand to full screen)
        behavior.setDraggable(true);
        behavior.setHideable(true);
        behavior.setFitToContents(false); // Allow flexible sizing
        behavior.setHalfExpandedRatio(0.7f); // Set half-expanded to 50% like screenshot
        // Expanded top aligned to same height as collapsed peek → drag-up does not grow the sheet
        behavior.setExpandedOffset(Math.max(0, screenHeight - halfHeightPx));
        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED); // Start collapsed at 50% to show video
        activeCommentSheet = bottomSheet;
        activeCommentBehavior = behavior;
        activeCommentSheetHeight = halfHeightPx;
        activeCommentScreenHeight = screenHeight;
        commentComposerExpanded = false;
        collapseCommentComposer = null;
        // ---------------- Bind views ----------------
        addComment = sheetView.findViewById(R.id.addComment);
        mCommentsEditText = sheetView.findViewById(R.id.addComment);
        commentCount = sheetView.findViewById(R.id.commentCount);
        bindCommentSortFilter(sheetView, videoId, adapterPosition);
        EditText edtSearchComment = sheetView.findViewById(R.id.edtSearchComment);
        commentRec = sheetView.findViewById(R.id.commentRec);
        sendCommentLay = sheetView.findViewById(R.id.sendCommentLay);
        headerBottom = sheetView.findViewById(R.id.headerBottom);
        mSwipeVideoComment = sheetView.findViewById(R.id.mSwipeVideoComment);
        ImageView btnClose = sheetView.findViewById(R.id.btnClose);
        noCommands = sheetView.findViewById(R.id.noCommands);
        noCommentLay = sheetView.findViewById(R.id.noCommentLay);
        txtCommentsDisabled = sheetView.findViewById(R.id.txtCommentsDisabled);
        ivCommentFilter = sheetView.findViewById(R.id.ivCommentFilter);
        btnCommentFilter = sheetView.findViewById(R.id.btnCommentFilter);
        userCanComment = true;
        if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        // Hide filter until API confirms comments are allowed (avoids flash when off)
        if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.GONE);
        if (btnCommentFilter != null) {
            btnCommentFilter.setClickable(false);
            btnCommentFilter.setEnabled(false);
        }
        viewEmptyPlace = sheetView.findViewById(R.id.viewEmptyPlace);
        ListView tagUserList = sheetView.findViewById(R.id.userListView);
        View btnTagUser = sheetView.findViewById(R.id.btnTagUser);
        ImageView btnSendComment = sheetView.findViewById(R.id.btnSendComment);
        ImageView btnEmoji = sheetView.findViewById(R.id.btnEmoji);
        ImageView btnGiphy = sheetView.findViewById(R.id.btnGiphy);
        EmojiPickerView emojiPicker = sheetView.findViewById(R.id.emojiPicker);
        ShapeableImageView commentProfileImage = sheetView.findViewById(R.id.commentProfileImage);
        setupMentionSearch(tagUserList, mCommentsEditText);

        if (commentProfileImage != null) {
            Glide.with(mActivity)
                    .load(GetSet.getUserImage())
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .into(commentProfileImage);
        }
        setupTikTokCommentBar(sheetView, mCommentsEditText, commentProfileImage);
        restoreCommentDraft(videoId);
        if (mCommentsEditText != null) {
            mCommentsEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    updateCommentDraft(videoId, s != null ? s.toString() : "");
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        mSwipeVideoComment.setColorSchemeColors(ContextCompat.getColor(mActivity.getApplicationContext(), R.color.colorPrimary));
        commentCount.setText(mActivity.getString(R.string.comments)); // or set real count later

        // Poll as RV header only — CommentAdapter / load / send flow unchanged
        commentPollHeaderAdapter = new CommentPollHeaderAdapter();
        View pollHeaderView = LayoutInflater.from(mActivity)
                .inflate(R.layout.layout_comment_video_poll, null, false);
        commentPollHeaderAdapter.attach(pollHeaderView);
        VideoCommentPollBinder.bind(pollHeaderView, videoId, apiInterface, mActivity, visible -> {
            if (commentPollHeaderAdapter != null) {
                commentPollHeaderAdapter.setShowing(visible);
            }
            // Keep list visible so poll header can scroll even when there are 0 comments
            if (visible && commentRec != null) {
                commentRec.setVisibility(View.VISIBLE);
                if (noCommentLay != null && (commendAdapter == null || commendAdapter.getParentCount() == 0)) {
                    noCommentLay.setVisibility(View.GONE);
                }
            }
        });

        // Setup Recycler
        linearLayoutManager = new LinearLayoutManager(mActivity.getApplicationContext());
        commendAdapter = new CommentAdapter(mActivity, commentList, publisherId, videoId, adapterPosition, new AdapterItemClickListener() {
            @Override
            public void onItemClicked(Object o, int position, String type) {
                // reuse your logic (navigate to profile etc.)
                if (type.equals(Constants.TAG_USER_NAME)) {
                    String userName = (String) o;
                    if (userName.equals(GetSet.getUserName())) {
                        Intent profile = new Intent(mActivity.getApplicationContext(), MyProfileActivity.class);
                        profile.putExtra(Constants.TAG_EDIT, true);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    } else {
                        Intent profile = new Intent(mActivity.getApplicationContext(), OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_NAME, userName);
                        profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(profile);
                    }
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                } else if ("REPLY".equals(type)) {
                    editingCommentId = null;
                    String replyName = "";
                    if (o instanceof VideoCommentResponse.Result) {
                        VideoCommentResponse.Result item = (VideoCommentResponse.Result) o;
                        // Nested reply → keep top parent; top-level → parent is this comment
                        if (item.isReply() && !TextUtils.isEmpty(item.getParentId())) {
                            replyParentId = item.getParentId();
                        } else {
                            replyParentId = item.getCommentId();
                        }
                        // Always set reply_to_* so GIF/text replies show "name ▶ @user"
                        replyToId = item.getCommentId();
                        replyToUserId = item.getUserId();
                        replyName = item.getName() != null ? item.getName().trim() : "";
                    } else {
                        replyName = o != null ? String.valueOf(o).trim() : "";
                    }
                    if (mCommentsEditText != null && !TextUtils.isEmpty(replyName)) {
                        mCommentsEditText.requestFocus();
                        String current = mCommentsEditText.getText() != null ? mCommentsEditText.getText().toString() : "";
                        String mention = "@" + replyName + " ";
                        if (!current.contains(mention)) {
                            mCommentsEditText.append(TextUtils.isEmpty(current) || current.endsWith(" ") ? mention : " " + mention);
                        }
                        InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(mCommentsEditText, InputMethodManager.SHOW_IMPLICIT);
                        }
                    }
                } else if ("EDIT".equals(type) && o instanceof VideoCommentResponse.Result) {
                    VideoCommentResponse.Result item = (VideoCommentResponse.Result) o;
                    replyParentId = null;
                    replyToId = null;
                    replyToUserId = null;
                    editingCommentId = item.getCommentId();
                    if (mCommentsEditText != null) {
                        mCommentsEditText.requestFocus();
                        mCommentsEditText.setText(item.getComment() != null ? item.getComment() : "");
                        mCommentsEditText.setSelection(mCommentsEditText.getText() != null ? mCommentsEditText.getText().length() : 0);
                        InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(mCommentsEditText, InputMethodManager.SHOW_IMPLICIT);
                        }
                    }
                } else if ("REFRESH_START".equals(type)) {
                    commentRefreshInFlight = true;
                    if (mSwipeVideoComment != null) {
                        mSwipeVideoComment.setEnabled(true);
                        // post so the indicator paints even if called mid-layout after delete
                        mSwipeVideoComment.post(() -> {
                            if (mSwipeVideoComment != null) {
                                mSwipeVideoComment.setRefreshing(true);
                            }
                        });
                    }
                    if (activeCommentBehavior != null) {
                        activeCommentBehavior.setDraggable(false);
                    }
                } else if ("REFRESH_END".equals(type)) {
                    commentRefreshInFlight = false;
                    if (mSwipeVideoComment != null) {
                        mSwipeVideoComment.setRefreshing(false);
                        mSwipeVideoComment.setEnabled(true);
                    }
                    if (commentRec != null && activeCommentBehavior != null) {
                        commentRec.post(() -> {
                            if (activeCommentBehavior == null) return;
                            activeCommentBehavior.setDraggable(isCommentContentAtTop());
                        });
                    }
                } else if ("PINNED".equals(type) || "DELETED".equals(type)) {
                    if (o != null && !TextUtils.isEmpty(String.valueOf(o))) {
                        String newCount = String.valueOf(o);
                        setCommentHeaderTitle(newCount);
                        if (adapterPosition >= 0 && adapterPosition < mHomeApiResponse.size()) {
                            mHomeApiResponse.get(adapterPosition).setVideoCommentCounts(newCount);
                        }
                        if (commendAdapter != null) {
                            try {
                                commendAdapter.setTotalCommentCount(Integer.parseInt(newCount.trim()));
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        EventBus.getDefault().post(new CommentDialogStateEvent(newCount));
                    }
                    commentRefreshInFlight = false;
                    if (mSwipeVideoComment != null) {
                        mSwipeVideoComment.setRefreshing(false);
                        mSwipeVideoComment.setEnabled(true);
                    }
                    if (commentRec != null && activeCommentBehavior != null) {
                        commentRec.post(() -> {
                            if (activeCommentBehavior == null) return;
                            activeCommentBehavior.setDraggable(isCommentContentAtTop());
                        });
                    }
                } else if ("LOGIN".equals(type)) {
                    GetSet.reset();
                    SharedPref.clearAll();
                    DBHelper.getInstance(mActivity).clearDB();
                    Intent logout = new Intent(mActivity, LoginActivity.class);
                    logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivity.startActivity(logout);
                } else {
                    clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                    if (type.equals(Constants.TAG_USERS)) {
                        String userId = (String) o;
                        if (userId.equals(GetSet.getUserId())) {
                            Intent profile = new Intent(mActivity, MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_EDIT, true);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        } else {
                            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, userId);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        }
                    }
                }
            }
        });
        // commentRec.setLayoutManager(linearLayoutManager);
        // commentRec.setAdapter(commendAdapter);

// set the adapter once (ConcatAdapter only wraps poll header + existing CommentAdapter)
        if (commentRec.getAdapter() == null) {
            commentRec.setLayoutManager(linearLayoutManager);
            commendAdapter.setCommentSort(commentSort);
            if (commentPollHeaderAdapter != null) {
                commentRec.setAdapter(new ConcatAdapter(commentPollHeaderAdapter, commendAdapter));
            } else {
                commentRec.setAdapter(commendAdapter);
            }
            // Keep false so BottomSheetBehavior does not nest-scroll / jump with the list
            commentRec.setNestedScrollingEnabled(false);
            ViewCompat.setNestedScrollingEnabled(commentRec, false);
            // GIF / reply heights vary — fixed size breaks scroll after expand
            commentRec.setHasFixedSize(false);
            RecyclerView.ItemAnimator animator = commentRec.getItemAnimator();
            if (animator != null) {
                animator.setChangeDuration(0);
                animator.setAddDuration(0);
                animator.setRemoveDuration(0);
            }
        } else {
            // adapter already set: do not re-set it
        }
        // Seed adapter total only — do NOT set header count until API returns
        // is_user_can_comment (avoids flashing "N Comments" when comments are off)
        if (commendAdapter != null && adapterPosition >= 0 && adapterPosition < mHomeApiResponse.size()) {
            String seedCount = mHomeApiResponse.get(adapterPosition).getVideoCommentCounts();
            if (!TextUtils.isEmpty(seedCount)) {
                try {
                    commendAdapter.setTotalCommentCount(Integer.parseInt(seedCount.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        // Neutral header until comment API decides can-comment + count
        if (commentCount != null) {
            commentCount.setText(mActivity.getString(R.string.comments));
        }
        if (ivCommentFilter != null) {
            ivCommentFilter.setVisibility(View.GONE);
        }

        // At top + drag down → close sheet (programmatic dismiss — more reliable than
        // hoping BottomSheet re-intercepts mid-gesture). Scrolled → list owns the gesture.
        final float[] commentTouchDownY = {0f};
        final boolean[] commentTouchAtTop = {true};
        final boolean[] commentDismissTriggered = {false};
        final int commentTouchSlop = android.view.ViewConfiguration.get(mActivity).getScaledTouchSlop();
        final float commentDismissPullPx = Math.max(commentTouchSlop * 3f,
                56f * mActivity.getResources().getDisplayMetrics().density);

        final java.util.function.BooleanSupplier isCommentListAtTop = this::isCommentContentAtTop;

        final Runnable dismissCommentSheet = () -> {
            if (commentListDialog == null || !commentListDialog.isShowing()) return;
            if (commentDismissTriggered[0]) return;
            commentDismissTriggered[0] = true;
            if (commentRec != null) commentRec.stopScroll();
            behavior.setHideable(true);
            behavior.setDraggable(true);
            try {
                behavior.setState(BottomSheetBehavior.STATE_HIDDEN);
            } catch (Exception ignored) {
                commentListDialog.dismiss();
            }
        };

        final Runnable syncCommentSheetDragWithList = () -> {
            if (commentRec == null) return;
            if (commentRefreshInFlight
                    || (mSwipeVideoComment != null && mSwipeVideoComment.isRefreshing())) {
                behavior.setDraggable(false);
                // Keep resting height locked if refresh briefly toggled drag mid-gesture
                if (behavior.getState() != BottomSheetBehavior.STATE_HIDDEN
                        && behavior.getState() != BottomSheetBehavior.STATE_COLLAPSED) {
                    behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
                return;
            }
            // At top → sheet can be dragged closed; scrolled → list scroll only
            boolean atTop = isCommentListAtTop.getAsBoolean();
            behavior.setDraggable(atTop);
            // Never leave sheet mid-drag after list scroll — always snap back to peek height
            if (!atTop && behavior.getState() != BottomSheetBehavior.STATE_HIDDEN
                    && behavior.getState() != BottomSheetBehavior.STATE_COLLAPSED) {
                behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            }
        };

        // Header / handle: always allow drag-to-close (never blocked by list scroll state)
        View commentHeaderLay = sheetView.findViewById(R.id.commentHeaderLay);
        View commentSheetHandle = sheetView.findViewById(R.id.commentSheetHandle);
        View.OnTouchListener headerAlwaysDragClose = (v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                behavior.setHideable(true);
                behavior.setDraggable(true);
                ViewParent parent = v.getParent();
                if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
            }
            return false;
        };
        if (commentHeaderLay != null) commentHeaderLay.setOnTouchListener(headerAlwaysDragClose);
        if (commentSheetHandle != null) commentSheetHandle.setOnTouchListener(headerAlwaysDragClose);

        if (mSwipeVideoComment != null) {
            // Block pull-to-refresh from eating top drag-down (sheet dismiss owns that gesture)
            mSwipeVideoComment.setOnChildScrollUpCallback((parent, child) -> true);
            mSwipeVideoComment.setOnRefreshListener(() -> {
                commentRefreshInFlight = true;
                behavior.setDraggable(false);
                swipeRefresh(true, videoId, adapterPosition);
            });
            mSwipeVideoComment.setOnTouchListener((v, event) -> {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    commentTouchDownY[0] = event.getY();
                    commentTouchAtTop[0] = isCommentListAtTop.getAsBoolean();
                    commentDismissTriggered[0] = false;
                    if (commentTouchAtTop[0] && !commentRefreshInFlight) {
                        behavior.setDraggable(true);
                    }
                } else if (action == MotionEvent.ACTION_MOVE
                        && commentTouchAtTop[0] && !commentRefreshInFlight
                        && !commentDismissTriggered[0]) {
                    float dy = event.getY() - commentTouchDownY[0];
                    if (dy >= commentDismissPullPx) {
                        dismissCommentSheet.run();
                        return true;
                    }
                } else if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                        && !commentRefreshInFlight) {
                    v.postDelayed(() -> {
                        if (!commentRefreshInFlight && mSwipeVideoComment != null
                                && !mSwipeVideoComment.isRefreshing()) {
                            boolean enabled = mSwipeVideoComment.isEnabled();
                            mSwipeVideoComment.setRefreshing(false);
                            mSwipeVideoComment.setEnabled(false);
                            mSwipeVideoComment.setEnabled(enabled);
                        }
                        syncCommentSheetDragWithList.run();
                    }, 350);
                }
                return false;
            });
        }

        commentRec.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView recyclerView, @NonNull MotionEvent e) {
                int action = e.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    commentTouchDownY[0] = e.getY();
                    commentTouchAtTop[0] = isCommentListAtTop.getAsBoolean();
                    commentDismissTriggered[0] = false;
                    if (commentRefreshInFlight || !commentTouchAtTop[0]) {
                        // Scrolled (or refreshing): list owns the gesture
                        behavior.setDraggable(false);
                        ViewParent parent = recyclerView.getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        if (mSwipeVideoComment != null) {
                            ViewParent srlParent = mSwipeVideoComment.getParent();
                            if (srlParent != null) srlParent.requestDisallowInterceptTouchEvent(true);
                        }
                    } else {
                        // At top: allow sheet drag / pull-to-dismiss
                        behavior.setDraggable(true);
                    }
                } else if (action == MotionEvent.ACTION_MOVE && commentTouchAtTop[0] && !commentRefreshInFlight) {
                    float dy = e.getY() - commentTouchDownY[0];
                    if (dy >= commentDismissPullPx) {
                        // Reliable close: don't wait for BottomSheet to steal the gesture
                        dismissCommentSheet.run();
                        return true;
                    }
                    if (dy > commentTouchSlop) {
                        behavior.setDraggable(true);
                        ViewParent parent = recyclerView.getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                        if (mSwipeVideoComment != null) {
                            ViewParent srlParent = mSwipeVideoComment.getParent();
                            if (srlParent != null) srlParent.requestDisallowInterceptTouchEvent(false);
                        }
                    } else if (dy < -commentTouchSlop) {
                        // Drag up from top → scroll list content
                        behavior.setDraggable(false);
                        ViewParent parent = recyclerView.getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        if (mSwipeVideoComment != null) {
                            ViewParent srlParent = mSwipeVideoComment.getParent();
                            if (srlParent != null) srlParent.requestDisallowInterceptTouchEvent(true);
                        }
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    recyclerView.post(syncCommentSheetDragWithList);
                }
                return false;
            }
        });

        // scroll listener for pagination
        videoScrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                Log.e(TAG, "VIDEO_DBG : onScrolledToBottom1 ");
                int parentCount = commendAdapter != null ? commendAdapter.getParentCount() : commentList.size();
                if (parentCount <= lastOffsetVideo) return;
                lastOffsetVideo = parentCount;
                loadMoreCheckVideoCommand = "loadmore";
                Timber.d("Loading more comments");
                getCommand(lastOffsetVideo, videoId, adapterPosition);
            }
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                Log.e(TAG, "VIDEO_DBG : onScrollStateChanged1 ");
                // While list is scrolling / flinging: lock sheet so it cannot jump
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING
                        || newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    behavior.setDraggable(false);
                } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    syncCommentSheetDragWithList.run();
                }
            }

            @Override
            public void onScrolledUp(int dx, int dy) {
                // Do not toggle sheet drag on every pixel — causes jump/jitter
                if (behavior.getState() == BottomSheetBehavior.STATE_DRAGGING
                        || behavior.getState() == BottomSheetBehavior.STATE_SETTLING) {
                    behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
            }

            @Override
            public void onScrolledDown(int dx, int dy) {
                if (behavior.getState() == BottomSheetBehavior.STATE_DRAGGING
                        || behavior.getState() == BottomSheetBehavior.STATE_SETTLING) {
                    behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
            }
        };
        commentRec.addOnScrollListener(videoScrollListener);
        // Sheet starts stable; list owns scroll until finger is idle at top
        behavior.setDraggable(false);
        syncCommentSheetDragWithList.run();

        if (edtSearchComment != null) {
            edtSearchComment.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (commendAdapter != null) {
                        commendAdapter.setSearchQuery(s != null ? s.toString() : "");
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        sendCommentLay.setVisibility(View.INVISIBLE);
        commendAdapter.setOnCommentsReadyListener(this::showCommentList);
        showCommentLoading();
        swipeRefresh(true, videoId, adapterPosition);

        // send comment
        final int emojiPickerHeightPx = emojiPicker != null && emojiPicker.getLayoutParams() != null
                && emojiPicker.getLayoutParams().height > 0
                ? emojiPicker.getLayoutParams().height
                : (int) (320f * mActivity.getResources().getDisplayMetrics().density);
        final Runnable[] emojiScrollBinder = new Runnable[1];

        final Runnable hideEmojiLay = () -> {
            if (emojiPicker == null) return;
            if (emojiScrollBinder[0] != null) {
                emojiPicker.removeCallbacks(emojiScrollBinder[0]);
                emojiScrollBinder[0] = null;
            }
            if (emojiPicker.getVisibility() != View.VISIBLE) return;
            emojiPicker.setVisibility(View.GONE);
            if (mSwipeVideoComment != null) mSwipeVideoComment.setEnabled(true);
            syncCommentSheetDragWithList.run();
            updateCommentSheetHeight(bottomSheet, behavior, halfHeightPx, screenHeight);
        };

        final Runnable showEmojiLay = () -> {
            if (emojiPicker == null || mCommentsEditText == null) return;
            InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
            behavior.setDraggable(false);
            if (mSwipeVideoComment != null) {
                mSwipeVideoComment.setEnabled(false);
                mSwipeVideoComment.setRefreshing(false);
            }
            if (imm != null) {
                imm.hideSoftInputFromWindow(mCommentsEditText.getWindowToken(), 0);
            }
            int navBottom = getNavigationBarInset(commentListDialog != null
                    ? commentListDialog.getWindow() : null);
            int targetHeight = Math.min(screenHeight, halfHeightPx + emojiPickerHeightPx + navBottom);
            updateCommentSheetHeight(bottomSheet, behavior, targetHeight, screenHeight);
            emojiPicker.setVisibility(View.VISIBLE);
            prepareEmojiPickerImmediateScroll(emojiPicker, emojiScrollBinder);
            mCommentsEditText.clearFocus();
        };

        final Runnable liftSheetForKeyboard = () -> {
            int targetHeight = Math.min(screenHeight, halfHeightPx + emojiPickerHeightPx);
            updateCommentSheetHeight(bottomSheet, behavior, targetHeight, screenHeight);
        };

        final Runnable restoreSheetIfNoEmoji = () -> {
            if (emojiPicker != null && emojiPicker.getVisibility() == View.VISIBLE) return;
            updateCommentSheetHeight(bottomSheet, behavior, halfHeightPx, screenHeight);
        };

        final int commentKeyboardGapPx = (int) (24f * mActivity.getResources().getDisplayMetrics().density);
        final Runnable[] pendingCommentGap = new Runnable[1];
        final Runnable showCommentKeyboardSpace = () -> {
            if (sendCommentLay == null) return;
            if (pendingCommentGap[0] != null) {
                sendCommentLay.removeCallbacks(pendingCommentGap[0]);
                pendingCommentGap[0] = null;
            }
        };
        final Runnable hideCommentKeyboardSpace = () -> {
            if (sendCommentLay == null) return;
            if (pendingCommentGap[0] != null) {
                sendCommentLay.removeCallbacks(pendingCommentGap[0]);
                pendingCommentGap[0] = null;
            }
            sendCommentLay.setTranslationY(0f);
        };

        // Scroll comments list → dismiss keyboard / emoji (keep typed text)
        final Runnable hideKeyboardOnCommentScroll = () -> {
            hideEmojiLay.run();
            hideCommentKeyboardSpace.run();
            restoreSheetIfNoEmoji.run();
            if (mCommentsEditText != null) {
                mCommentsEditText.clearFocus();
            }
            if (edtSearchComment != null) {
                edtSearchComment.clearFocus();
            }
            InputMethodManager imm =
                    (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                View tokenView = mCommentsEditText != null ? mCommentsEditText
                        : (edtSearchComment != null ? edtSearchComment : commentRec);
                if (tokenView != null) {
                    imm.hideSoftInputFromWindow(tokenView.getWindowToken(), 0);
                }
            }
            App.hideKeyboardActivity(mActivity);
        };
        if (commentRec != null) {
            commentRec.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                        hideKeyboardOnCommentScroll.run();
                    }
                }

                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    if (dy != 0 && recyclerView.getScrollState() == RecyclerView.SCROLL_STATE_DRAGGING) {
                        hideKeyboardOnCommentScroll.run();
                    }
                }
            });
        }

        if (mCommentsEditText instanceof CommentAutoCompleteTextView) {
            ((CommentAutoCompleteTextView) mCommentsEditText).setOnBackImeListener(
                    hideCommentKeyboardSpace::run);
        }

        if (edtSearchComment != null) {
            edtSearchComment.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    hideEmojiLay.run();
                    hideCommentKeyboardSpace.run();
                    liftSheetForKeyboard.run();
                } else {
                    restoreSheetIfNoEmoji.run();
                }
            });
            edtSearchComment.setOnClickListener(v -> {
                hideEmojiLay.run();
                hideCommentKeyboardSpace.run();
                edtSearchComment.requestFocus();
                liftSheetForKeyboard.run();
                InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(edtSearchComment, InputMethodManager.SHOW_IMPLICIT);
                }
            });
        }

        if (btnTagUser != null) {
            btnTagUser.setOnClickListener(v -> {
                if (mCommentsEditText == null) return;
                hideEmojiLay.run();
                showCommentKeyboardSpace.run();
                mCommentsEditText.setShowSoftInputOnFocus(true);
                mCommentsEditText.requestFocus();
                String current = mCommentsEditText.getText() != null ? mCommentsEditText.getText().toString() : "";
                if (TextUtils.isEmpty(current) || current.endsWith(" ") || current.endsWith("\n")) {
                    mCommentsEditText.append("@");
                } else if (!current.endsWith("@")) {
                    mCommentsEditText.append(" @");
                }
                showCommentIme(mCommentsEditText);
            });
        }
        if (btnSendComment != null) {
            btnSendComment.setOnClickListener(v -> {
                if (commentComposerExpanded && collapseCommentComposer != null) {
                    collapseCommentComposer.run();
                }
                hideEmojiLay.run();
                hideCommentKeyboardSpace.run();
                restoreSheetIfNoEmoji.run();
                InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    if (mCommentsEditText != null) {
                        imm.hideSoftInputFromWindow(mCommentsEditText.getWindowToken(), 0);
                    }
                    if (edtSearchComment != null) {
                        edtSearchComment.clearFocus();
                        imm.hideSoftInputFromWindow(edtSearchComment.getWindowToken(), 0);
                    }
                }
                sendTaggedComment(videoId, adapterPosition);
            });
        }

        if (emojiPicker != null) {
            emojiPicker.setOnEmojiPickedListener(item -> {
                if (mCommentsEditText == null) return;
                int start = Math.max(mCommentsEditText.getSelectionStart(), 0);
                int end = Math.max(mCommentsEditText.getSelectionEnd(), 0);
                mCommentsEditText.getText().replace(
                        Math.min(start, end), Math.max(start, end), item.getEmoji());
            });
        }

        if (btnEmoji != null) {
            btnEmoji.setOnClickListener(v -> {
                if (mCommentsEditText == null || emojiPicker == null) return;
                InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (emojiPicker.getVisibility() == View.VISIBLE) {
                    hideEmojiLay.run();
                    showCommentKeyboardSpace.run();
                    mCommentsEditText.requestFocus();
                    if (imm != null) {
                        imm.showSoftInput(mCommentsEditText, InputMethodManager.SHOW_IMPLICIT);
                    }
                } else {
                    hideCommentKeyboardSpace.run();
                    showEmojiLay.run();
                }
            });
        }

        if (btnGiphy != null) {
            btnGiphy.setOnClickListener(v -> {
                if (mCommentsEditText == null) return;
                hideEmojiLay.run();
                hideCommentKeyboardSpace.run();
                InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(mCommentsEditText.getWindowToken(), 0);
                }
                int giphyHeight = activeCommentSheetHeight > 0
                        ? activeCommentSheetHeight
                        : (int) (mActivity.getResources().getDisplayMetrics().heightPixels * 0.65f);
                if (activeCommentSheet != null && activeCommentSheet.getHeight() > 0) {
                    giphyHeight = activeCommentSheet.getHeight();
                }
                GiphyPickerHelper.show(mActivity, giphyHeight, (originalUrl, width, height) -> {
                    // Send as type=gif via postcomment — do not insert URL into text field.
                    postGifComment(originalUrl, width, height, videoId, adapterPosition);
                });
            });
        }

        if (mCommentsEditText != null) {
            mCommentsEditText.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    hideEmojiLay.run();
                    showCommentKeyboardSpace.run();
                } else {
                    hideCommentKeyboardSpace.run();
                }
            });
            mCommentsEditText.setOnClickListener(v -> {
                hideEmojiLay.run();
                showCommentKeyboardSpace.run();
                mCommentsEditText.setShowSoftInputOnFocus(true);
                showCommentIme(mCommentsEditText);
            });
        }

        // close button
        btnClose.setOnClickListener(v -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            commentListDialog.setDismissWithAnimation(true);
            if (commentListDialog.isShowing()) commentListDialog.dismiss();
            if (commentEditDialog != null && commentEditDialog.isShowing())
                commentEditDialog.dismiss();
        });

        // handle back key when dialog is open (keep existing behavior)
        commentListDialog.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                if (emojiPicker != null && emojiPicker.getVisibility() == View.VISIBLE) {
                    hideEmojiLay.run();
                    return true;
                }
                if (commentEditDialog != null && commentEditDialog.isShowing()) {
                    commentEditDialog.dismiss();
                    return true;
                }
            }
            return false;
        });

        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheetView, int newState) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED
                        || newState == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                    // Keep fixed half-sheet height; only swipe-down (HIDDEN) should leave this size
                    behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                    int avail = Math.max(0, bottomSheetView.getTop());
                    EventBus.getDefault().post(new VideoZoomEvent(1f, avail));
                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    int avail = Math.max(0, bottomSheetView.getTop());
                    EventBus.getDefault().post(new VideoZoomEvent(1f, avail));
                } else if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    // BottomSheetDialog cancels itself; ensure same cleanup as close / tap-outside
                    if (commentListDialog.isShowing()) {
                        commentListDialog.dismiss();
                    }
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheetView, float slideOffset) {
                if (slideOffset < 0f) {
                    // Sliding toward dismiss: gradually restore video area
                    int avail = Math.max(0, bottomSheetView.getTop());
                    EventBus.getDefault().post(new VideoZoomEvent(1f + slideOffset, avail));
                }
            }
        });
        commentListDialog.setOnShowListener(dialog -> {
          /*  int availableVideoHeight = Math.max(0, screenHeight - halfHeightPx);
            lastAvailableHeight = availableVideoHeight; // store initial value
            EventBus.getDefault().post(new VideoZoomEvent(1f, availableVideoHeight));
*/
            Window window = commentListDialog.getWindow();
            if (window != null) {
                // defensive: remove the dim flag and set dim amount to 0
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.dimAmount = 0f;
                lp.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING;
                window.setAttributes(lp);
                WindowCompat.setDecorFitsSystemWindows(window, false);
            }

            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(Color.TRANSPARENT);
                // also remove background drawable if any
                bottomSheet.setBackground(null);
                // If you want rounded corners from your layout, ensure the root view inside bottom sheet
                // provides that shape; otherwise bottomSheet background must be transparent.
            }

            // 3) Also ensure the content root has no opaque background
            View content = commentListDialog.findViewById(android.R.id.content);
            if (content != null) {
                content.setBackgroundColor(Color.TRANSPARENT);
            }

            // 4) Post the initial zoom event (as you already do)
            int availableVideoHeight = Math.max(0, screenHeight - halfHeightPx);
            lastAvailableHeight = availableVideoHeight; // store initial value
            EventBus.getDefault().post(new VideoZoomEvent(1f, availableVideoHeight));

            if (window != null && bottomSheet != null) {
                final View decor = window.getDecorView();
                bottomSheet.setTranslationY(0f);
                final Runnable liftComposerAboveKeyboard = () -> {
                    if (!commentListDialog.isShowing() || sendCommentLay == null) return;
                    if (commentComposerExpanded) {
                        positionExpandedCommentSheet();
                        return;
                    }
                    if (activeCommentSheet != null) activeCommentSheet.setTranslationY(0f);
                    int ime = 0;
                    int nav = 0;
                    WindowInsetsCompat rootInsets = ViewCompat.getRootWindowInsets(decor);
                    if (rootInsets != null) {
                        ime = rootInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
                        nav = rootInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                    }
                    Rect visible = new Rect();
                    decor.getWindowVisibleDisplayFrame(visible);
                    int screen = Math.max(decor.getRootView().getHeight(), screenHeight);
                    int keypad = Math.max(0, screen - visible.bottom);
                    int fromFrame = keypad > screen * 0.15f ? keypad : 0;
                    int lift = Math.max(ime, fromFrame);
                    if (nav > 0 && lift > nav) {
                        lift -= nav;
                    }
                    float target = -lift;
                    if (sendCommentLay.getTranslationY() != target) {
                        sendCommentLay.setTranslationY(target);
                    }
                    if (tagUserList != null) {
                        tagUserList.setTranslationY(0f);
                    }
                };
                ViewCompat.setOnApplyWindowInsetsListener(decor, (v, insets) -> {
                    decor.post(liftComposerAboveKeyboard);
                    return insets;
                });
                decor.getViewTreeObserver().addOnGlobalLayoutListener(liftComposerAboveKeyboard::run);
                ViewCompat.requestApplyInsets(decor);
            }
        });

        // When dismissed -> restore video and clean up
        commentListDialog.setOnDismissListener(dialogInterface -> {
            saveCommentDraft(videoId);
            commentComposerExpanded = false;
            collapseCommentComposer = null;
            hideCommentKeyboardSpace.run();
            //  EventBus.getDefault().post(new VideoZoomEvent(0f, 0));
            // EventBus.getDefault().post(new CommentDialogStateEvent(false));

            clickListener.onItemClicked(false, adapterPosition, "COMMENT_CLOSE");
            setSocialOverlayVisibility(leftSideView, true);
            EventBus.getDefault().post(new VideoZoomEvent(0f, fullScreenHeight));
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            // No direct removeBottomSheetCallback() here because we used an anonymous; GC will clear when dialog dismissed
        });

        viewEmptyPlace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
                commentListDialog.setDismissWithAnimation(true);
                if (commentListDialog.isShowing()) commentListDialog.dismiss();
                if (commentEditDialog != null && commentEditDialog.isShowing())
                    commentEditDialog.dismiss();

                setSocialOverlayVisibility(leftSideView, true);
                EventBus.getDefault().post(new VideoZoomEvent(0f, fullScreenHeight));
                clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            }
        });


        // initial load
        // swipeRefresh(true, videoId, adapterPosition);

        //EventBus.getDefault().post(new CommentDialogStateEvent(true));
        clickListener.onItemClicked(true, adapterPosition, "COMMENT_OPEN");
        if (commentListDialog.getWindow() != null) {
            WindowCompat.setDecorFitsSystemWindows(commentListDialog.getWindow(), false);
            commentListDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        }
        // finally show — keep left action rail visible behind the sheet (unless PiP)
        commentListDialog.show();
        setSocialOverlayVisibility(leftSideView, true);
    }

    private int getNavigationBarInset(Window window) {
        if (window == null) return 0;
        WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(window.getDecorView());
        if (insets == null) return 0;
        return insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
    }

    /**
     * Bind scroll guards immediately and keep retrying briefly — EmojiPickerView creates its
     * inner RecyclerView asynchronously, which caused the "stuck then scrolls" delay.
     */
    private void prepareEmojiPickerImmediateScroll(EmojiPickerView emojiPicker, Runnable[] binderSlot) {
        if (emojiPicker == null) return;
        applyEmojiPickerInsets(emojiPicker);
        // Disable nested scrolling so BottomSheetBehavior cannot consume the first flings
        emojiPicker.setNestedScrollingEnabled(false);
        installEmojiScrollGuard(emojiPicker);

        if (binderSlot != null) {
            if (binderSlot[0] != null) {
                emojiPicker.removeCallbacks(binderSlot[0]);
            }
            final int[] tries = {0};
            binderSlot[0] = new Runnable() {
                @Override
                public void run() {
                    boolean ready = installEmojiScrollGuard(emojiPicker);
                    if (ready || tries[0]++ >= 12) {
                        binderSlot[0] = null;
                        return;
                    }
                    emojiPicker.post(this);
                }
            };
            emojiPicker.post(binderSlot[0]);
        }
    }

    private void applyEmojiPickerInsets(EmojiPickerView emojiPicker) {
        if (emojiPicker == null) return;
        int navBottom = 0;
        if (commentListDialog != null && commentListDialog.getWindow() != null) {
            navBottom = getNavigationBarInset(commentListDialog.getWindow());
        }
        if (navBottom <= 0) {
            navBottom = (int) (16f * mActivity.getResources().getDisplayMetrics().density);
        }
        emojiPicker.setPadding(
                emojiPicker.getPaddingLeft(),
                emojiPicker.getPaddingTop(),
                emojiPicker.getPaddingRight(),
                navBottom);
        emojiPicker.setClipToPadding(false);
    }

    /** @return true when an inner RecyclerView was found and guarded */
    private boolean installEmojiScrollGuard(View view) {
        if (view == null) return false;
        boolean foundRv = false;
        view.setOnTouchListener((v, event) -> {
            // Block ALL ancestors (SwipeRefresh / BottomSheet / Coordinator) for this gesture
            ViewParent parent = v.getParent();
            while (parent != null) {
                parent.requestDisallowInterceptTouchEvent(true);
                parent = parent.getParent();
            }
            return false;
        });
        if (view instanceof RecyclerView) {
            foundRv = true;
            RecyclerView rv = (RecyclerView) view;
            // Nested scroll OFF = sheet won't steal; local scroll stays instant
            rv.setNestedScrollingEnabled(false);
            rv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            Object tagged = rv.getTag(R.id.emojiPicker);
            if (!(tagged instanceof Boolean) || !((Boolean) tagged)) {
                rv.setTag(R.id.emojiPicker, Boolean.TRUE);
                rv.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
                    @Override
                    public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                        ViewParent parent = rv.getParent();
                        while (parent != null) {
                            parent.requestDisallowInterceptTouchEvent(true);
                            parent = parent.getParent();
                        }
                        return false;
                    }
                });
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (installEmojiScrollGuard(group.getChildAt(i))) {
                    foundRv = true;
                }
            }
        }
        return foundRv;
    }

    /** @deprecated use {@link #prepareEmojiPickerImmediateScroll} */
    private void applyEmojiPickerInsetsAndScroll(EmojiPickerView emojiPicker) {
        prepareEmojiPickerImmediateScroll(emojiPicker, null);
    }

    private void updateCommentSheetHeight(View bottomSheet, BottomSheetBehavior<?> behavior,
                                          int height, int screenHeight) {
        if (bottomSheet == null || behavior == null) return;
        ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
        if (lp != null) {
            lp.height = height;
            bottomSheet.setLayoutParams(lp);
        }
        behavior.setPeekHeight(height);
        behavior.setExpandedOffset(Math.max(0, screenHeight - height));
        if (behavior.getState() != BottomSheetBehavior.STATE_COLLAPSED
                && behavior.getState() != BottomSheetBehavior.STATE_HIDDEN) {
            behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }
        lastAvailableHeight = Math.max(0, screenHeight - height);
        EventBus.getDefault().post(new VideoZoomEvent(1f, lastAvailableHeight));
    }

    private void shrinkVideo(FrameLayout mediaContainer, float ratio) {
        int screenHeight = mediaContainer.getContext().getResources().getDisplayMetrics().heightPixels;
        int targetHeight = (int) (screenHeight * ratio);
        animateVideoResize(mediaContainer, targetHeight);
    }

    private void expandVideo(FrameLayout mediaContainer) {
        int screenHeight = mediaContainer.getContext().getResources().getDisplayMetrics().heightPixels;
        animateVideoResize(mediaContainer, screenHeight);
    }

    private void animateVideoResize(FrameLayout mediaContainer, int targetHeight) {
        ValueAnimator animator = ValueAnimator.ofInt(mediaContainer.getHeight(), targetHeight);
        animator.setDuration(250);
        animator.addUpdateListener(animation -> {
            ViewGroup.LayoutParams params = mediaContainer.getLayoutParams();
            params.height = (int) animation.getAnimatedValue();
            mediaContainer.setLayoutParams(params);
        });
        animator.start();
    }



    private void topBottomSheet(String videoId, int adapterPosition, String setText) {

        View commentSentDialog = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_comment_sent, null);
        commentEditDialog = new BottomSheetDialog(mActivity, R.style.SecondaryBottomSheet);

        commentEditDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        commentEditDialog.setContentView(commentSentDialog);
        commentEditDialog.getBehavior().setHideable(true);
        commentEditDialog.setCanceledOnTouchOutside(true);

        mCommentsEditText = commentSentDialog.findViewById(R.id.socialAutoCompleteTextView);
        sendComment = commentSentDialog.findViewById(R.id.sendComment);

        mCommentsEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                commentEditDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            } else {
                commentEditDialog.dismiss();
            }
        });
        lastOffsetVideo = 0;
        mCommentsEditText.requestFocus();
        ListView mentionsList = commentSentDialog.findViewById(R.id.userListView);
        setupMentionSearch(mentionsList, mCommentsEditText);

//            userRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//            commentUserAdapter = new CommentUserAdapter(liveUser);
//            userRecyclerView.setAdapter(commentUserAdapter);
//            userRecyclerView.setHasFixedSize(true);

        mCommentsEditText.setText(setText);
        InputMethodManager imm = (InputMethodManager) mActivity.getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(mCommentsEditText, InputMethodManager.SHOW_IMPLICIT);
        lastOffsetVideo = 0;
        if (mActivity != null && !mActivity.isFinishing()) {
            commentEditDialog.show();
        }
        mCommentsEditText.requestFocus();

        sendComment.setOnClickListener(v -> {

            if (Constants.Login_method.equals("skip")) {
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(mActivity).clearDB();
                Intent logout = new Intent(mActivity, LoginActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                mActivity.startActivity(logout);
            } else {
                if (!Objects.requireNonNull(mCommentsEditText.getText()).toString().isEmpty()) {
                    postComments(mCommentsEditText.getText().toString(), videoId, adapterPosition);
                    mCommentsEditText.setText("");
                    addComment.setText("");
                }
            }
        });

        commentEditDialog.setOnCancelListener(dialog -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            App.hideKeyboardActivity(mActivity);
            /*videoCommandBottomDialog.setDismissWithAnimation(true);
            videoCommandBottomDialog.dismiss();*/
            commentEditDialog.dismiss();
        });
    }

    private void sendTaggedComment(String videoId, int adapterPosition) {
        if (Constants.Login_method.equals("skip")) {
            GetSet.reset();
            SharedPref.clearAll();
            DBHelper.getInstance(mActivity).clearDB();
            Intent logout = new Intent(mActivity, LoginActivity.class);
            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            mActivity.startActivity(logout);
            return;
        }
        if (mCommentsEditText == null || TextUtils.isEmpty(mCommentsEditText.getText())) return;
        postComments(mCommentsEditText.getText().toString(), videoId, adapterPosition);
        mCommentsEditText.setText("");
        if (addComment != null) addComment.setText("");
        clearCommentDraft(videoId);
    }

    private void showCommentIme(View view) {
        if (view == null || mActivity == null) return;
        view.requestFocus();
        InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void showMentionDropDown(SocialAutoCompleteTextView editText) {
        if (editText == null || editText.getAdapter() == null || editText.getAdapter().getCount() == 0) {
            if (editText != null) editText.dismissDropDown();
            return;
        }
        editText.post(() -> {
            if (!editText.isAttachedToWindow() || editText.getAdapter() == null) return;
            float density = editText.getResources().getDisplayMetrics().density;
            int row = (int) (64f * density);
            int count = Math.min(editText.getAdapter().getCount(), 4);
            int height = row * count;
            int[] location = new int[2];
            editText.getLocationOnScreen(location);
            int spaceAbove = Math.max(row, location[1] - (int) (12f * density));
            height = Math.min(height, spaceAbove);
            editText.setDropDownHeight(height);
            editText.setDropDownVerticalOffset(-(height + editText.getHeight()));
            if (editText.getWidth() > 0) {
                editText.setDropDownWidth(editText.getWidth());
            }
            editText.showDropDown();
        });
    }

    private void setupMentionSearch(ListView mentionsList, SocialAutoCompleteTextView editText) {
        if (editText == null) return;
        if (mentionsList != null) mentionsList.setVisibility(View.GONE);
        TagUserAdapter adapter = new TagUserAdapter(mActivity);
        editText.setMentionAdapter(adapter);
        editText.setAdapter(adapter);
        editText.setMentionColor(ContextCompat.getColor(mActivity, R.color.colorPrimary));
        editText.setThreshold(1);
        int dropDownHeight = (int) (220f * mActivity.getResources().getDisplayMetrics().density);
        editText.setDropDownHeight(dropDownHeight);
        editText.setDropDownBackgroundResource(android.R.color.white);
        Toast[] singleTonToast = new Toast[1];
        Handler mainHandler = new Handler(Looper.getMainLooper());
        final long[] lastEdited = {0};
        Runnable inputFinishChecker = () -> {
            if (System.currentTimeMillis() <= lastEdited[0] + 300) return;
            if (TextUtils.isEmpty(editText.getText()) || !searchUser) {
                adapter.setUsers(null);
                editText.dismissDropDown();
                return;
            }
            String s = editText.getText().toString();
            if ((s.length() - s.replace("@", "").length()) > 5) {
                if (singleTonToast[0] != null) singleTonToast[0].cancel();
                singleTonToast[0] = Toasty.info(mActivity.getApplicationContext(), "Only 5 tags allowed");
                singleTonToast[0].show();
                return;
            }
            int cursor = editText.getSelectionEnd();
            if (!isInActiveMention(s, cursor)) {
                adapter.setUsers(null);
                editText.dismissDropDown();
                return;
            }
            final String q = getMentionsSuggestionQuery(s, cursor);
            NetworkResultCallback<List<UserList.Result>> applyUsers = result -> {
                adapter.setUsers(result);
                if (result != null) {
                    for (UserList.Result user : result) {
                        mentionsCache.add(new Mention2(user.getUserId(), user.getUsername(),
                                user.getName(), user.getAvatar()));
                    }
                }
                if (adapter.getCount() > 0) {
                    showMentionDropDown(editText);
                } else {
                    editText.dismissDropDown();
                }
            };
            // TikTok-style: bare "@" → following list; typed query → showall search
            if (TextUtils.isEmpty(q)) {
                getFollowingUsersForMention(applyUsers);
            } else {
                getLiveUsersForQuery(q, applyUsers);
            }
        };

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
               /* mainHandler.removeCallbacks(inputFinishChecker);
                if (s != null && s.length() >= 250) {
                    Toasty.info(mActivity.getApplicationContext(), R.string.max_reached, Toasty.LENGTH_SHORT).show();
                }*/
            }

            @Override
            public void afterTextChanged(Editable s) {
                lastEdited[0] = System.currentTimeMillis();
                mainHandler.postDelayed(inputFinishChecker, 400);
            }
        });

        editText.setOnItemClickListener((parent, view, position, id) -> {
            UserList.Result user = adapter.getItem(position);
            if (user == null) return;
            // Always insert API user_name only (e.g. Arunkumars), never display name
            String selected = !TextUtils.isEmpty(user.getUserName())
                    ? user.getUserName().trim()
                    : (user.getUsername() != null ? user.getUsername().toString().trim() : "");
            if (TextUtils.isEmpty(selected)) return;
            mentionsCache.add(new Mention2(user.getUserId(), selected,
                    user.getName(), user.getAvatar()));
            final String username = selected.startsWith("@") ? selected.substring(1) : selected;
            // After AutoComplete finishes, force "@Arunkumars " (not "@arun@Arunkumars")
            editText.post(() -> applySelectedMention(editText, username));
            editText.dismissDropDown();
            editText.setShowSoftInputOnFocus(true);
            showCommentIme(editText);
            searchUser = false;
            mainHandler.postDelayed(() -> searchUser = true, 1000);
        });
    }

    /**
     * Replace typed @query (and any doubled @arun@Arunkumars) with a single "@user_name ".
     */
    private void applySelectedMention(SocialAutoCompleteTextView editText, String username) {
        if (editText == null || editText.getText() == null || TextUtils.isEmpty(username)) return;
        String text = editText.getText().toString();
        int cursor = editText.getSelectionEnd();
        if (cursor < 0) cursor = text.length();
        if (cursor > text.length()) cursor = text.length();

        int end = cursor;
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) {
            end--;
        }
        while (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
            end++;
        }

        int start = end;
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }

        // If previous token is also an @mention left from typed query, include it
        // e.g. "@arun @Arunkumars" or glued "@arun@Arunkumars"
        int probe = start - 1;
        while (probe >= 0 && Character.isWhitespace(text.charAt(probe))) {
            probe--;
        }
        if (probe >= 0) {
            int prevEnd = probe + 1;
            int prevStart = prevEnd;
            while (prevStart > 0 && !Character.isWhitespace(text.charAt(prevStart - 1))) {
                prevStart--;
            }
            if (prevStart < text.length() && text.charAt(prevStart) == '@') {
                start = prevStart;
            }
        }

        // Glued case: "@arun@Arunkumars" — start already at first '@'
        if (start < end && text.charAt(start) != '@') {
            int at = text.lastIndexOf('@', end - 1);
            if (at >= 0 && at >= start) start = at;
            else if (at >= 0) start = at;
        }

        String insert = "@" + username + " ";
        editText.getText().replace(start, end, insert);
        try {
            editText.setSelection(Math.min(start + insert.length(), editText.length()));
        } catch (Exception ignored) {
        }
        editText.setMentionColor(ContextCompat.getColor(mActivity, R.color.colorPrimary));
        searchUser = false;
    }

    /** True when cursor is inside an unfinished @mention (no space after @). */
    private boolean isInActiveMention(@NonNull String s, int cursor) {
        int position = Math.min(cursor, s.length()) - 1;
        while (position >= 0) {
            char c = s.charAt(position);
            if (CharMatcher.whitespace().matches(c)) {
                return false;
            } else if (c == '@') {
                return true;
            }
            position--;
        }
        return false;
    }

    @NonNull
    private String getMentionsSuggestionQuery(@NonNull String s, int position) {
        final int end = position;
        int start = -1;
        position--;
        while (position >= 0) {
            char c = s.charAt(position);
            if (CharMatcher.whitespace().matches(c)) {
                return "";  // User just typed space, we don't show suggestions
            } else if (c == '@') {
                if (start != -1) return s.substring(start, end);
                else return "";
            } else {
                start = position;
                position--;
            }
        }
        return "";
    }

    /** Default @ list: people I follow (followingslist). */
    public void getFollowingUsersForMention(
            @NonNull NetworkResultCallback<List<UserList.Result>> callback
    ) {
        if (!NetworkReceiver.isConnected()) {
            callback.onResult(new ArrayList<>());
            return;
        }
        String uid = GetSet.getUserId() != null ? GetSet.getUserId() : "";
        if (TextUtils.isEmpty(uid)) {
            callback.onResult(new ArrayList<>());
            return;
        }
        if (mentionSearchCall != null) {
            mentionSearchCall.cancel();
        }
        if (mentionFollowingsCall != null) {
            mentionFollowingsCall.cancel();
        }
        mentionFollowingsCall = apiInterface.getFollowings(uid, uid, 0, 20);
        mentionFollowingsCall.enqueue(new Callback<FollowersResponse>() {
            @Override
            public void onResponse(@NonNull Call<FollowersResponse> call,
                                   @NonNull Response<FollowersResponse> response) {
                List<UserList.Result> mapped = new ArrayList<>();
                if (response.isSuccessful() && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().getStatus())
                        && response.body().getFollowersList() != null) {
                    for (FollowersResponse.FollowersList item : response.body().getFollowersList()) {
                        if (item == null) continue;
                        UserList.Result user = new UserList.Result();
                        user.setUserId(item.getUserId());
                        user.setUserName(item.getUserName());
                        user.setName(item.getName());
                        user.setUserImage(item.getUserImage());
                        mapped.add(user);
                    }
                }
                callback.onResult(mapped);
            }

            @Override
            public void onFailure(@NonNull Call<FollowersResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    callback.onResult(new ArrayList<>());
                }
                Timber.e(t, "getFollowingUsersForMention failed");
            }
        });
    }

    /** Typed @query search via accounts/showall. */
    public void getLiveUsersForQuery(
            @NonNull String q,
            @NonNull NetworkResultCallback<List<UserList.Result>> callback
    ) {
        if (NetworkReceiver.isConnected()) {
            Map<String, String> map = new HashMap<>();
            map.put("user_id", GetSet.getUserId());
            map.put("search_key", q);
            map.put("offset", "0");
            map.put("limit", "10");

            if (mentionFollowingsCall != null) {
                mentionFollowingsCall.cancel();
            }
            if (mentionSearchCall != null) {
                mentionSearchCall.cancel();
            }
            mentionSearchCall = apiInterface.getUsers(map);
            mentionSearchCall.enqueue(new Callback<UserList>() {
                @Override
                public void onResponse(@NonNull Call<UserList> call, @NonNull Response<UserList> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getResult() != null) {
                        callback.onResult(response.body().getResult());
                    } else {
                        callback.onResult(new ArrayList<>());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UserList> call, @NonNull Throwable t) {
                    if (!call.isCanceled()) {
                        callback.onResult(new ArrayList<>());
                    }
                    Timber.e(t);
                }
            });
        }
    }

    public void getReplacedText(EditText editText, String selected,
                                int lastCursorPosition) {
        String toString = editText.getText().toString();
        StringBuilder builder = new StringBuilder(toString);
        int end = lastCursorPosition;
        int start = -1;
        lastCursorPosition--;
        while (lastCursorPosition >= 0) {
            char c = toString.charAt(lastCursorPosition);
            if (c == '@') {
                start = lastCursorPosition; // keep the @ already typed / inserted by btnTagUser
                break;
            } else {
                start = lastCursorPosition;
                lastCursorPosition--;
            }
        }
        if (start < 0) start = 0;
        String username = selected.startsWith("@") ? selected.substring(1) : selected;
        String insert = "@" + username;
        if (!insert.endsWith(" ")) insert = insert + " ";
        builder.replace(start, end, insert);
        editText.setText(builder.toString());
        try {
            editText.setSelection(Math.min(start + insert.length(), editText.getText().length()));
        } catch (Exception ignored) {
        }
//        editText.setSelection(builder.toString().length());
        searchUser = false;
    }

    private void saveCommentDraft(String videoId) {
        if (TextUtils.isEmpty(videoId) || mCommentsEditText == null) return;
        String text = mCommentsEditText.getText() != null ? mCommentsEditText.getText().toString() : "";
        if (TextUtils.isEmpty(text.trim())) {
            if (videoId.equals(commentDraftVideoId)) {
                commentDraftVideoId = null;
                commentDraftText = null;
            }
            return;
        }
        commentDraftVideoId = videoId;
        commentDraftText = text;
    }

    private void restoreCommentDraft(String videoId) {
        if (mCommentsEditText == null) return;
        if (!TextUtils.isEmpty(videoId) && videoId.equals(commentDraftVideoId)
                && !TextUtils.isEmpty(commentDraftText)) {
            mCommentsEditText.setText(commentDraftText);
            int end = mCommentsEditText.getText() != null ? mCommentsEditText.getText().length() : 0;
            mCommentsEditText.setSelection(end);
        }
    }

    private void updateCommentDraft(String videoId, String text) {
        if (TextUtils.isEmpty(videoId)) return;
        if (TextUtils.isEmpty(text != null ? text.trim() : "")) {
            if (videoId.equals(commentDraftVideoId)) {
                commentDraftVideoId = null;
                commentDraftText = null;
            }
            return;
        }
        commentDraftVideoId = videoId;
        commentDraftText = text;
    }

    private void clearCommentDraft(String videoId) {
        if (videoId != null && videoId.equals(commentDraftVideoId)) {
            commentDraftVideoId = null;
            commentDraftText = null;
        }
    }

    private void showCommentLoading() {
        commentRefreshInFlight = true;
        if (commentRec != null) commentRec.setVisibility(View.GONE);
        if (noCommentLay != null) noCommentLay.setVisibility(View.GONE);
        if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        // Keep title as label only + hide filter until API returns is_user_can_comment
        if (commentCount != null) {
            commentCount.setText(mActivity.getString(R.string.comments));
        }
        if (ivCommentFilter != null) {
            ivCommentFilter.setVisibility(View.GONE);
        }
        if (mSwipeVideoComment != null) {
            mSwipeVideoComment.setEnabled(true);
            mSwipeVideoComment.setRefreshing(true);
        }
        if (activeCommentBehavior != null) {
            activeCommentBehavior.setDraggable(false);
        }
    }

    /** Header: count + filter only when comments allowed; otherwise label-only (EN/AR). */
    private void setCommentHeaderTitle(@Nullable String countText) {
        if (commentCount == null) return;
        if (!userCanComment) {
            commentCount.setText(mActivity.getString(R.string.comments));
            if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.GONE);
            if (btnCommentFilter != null) {
                btnCommentFilter.setClickable(false);
                btnCommentFilter.setEnabled(false);
            }
            return;
        }
        if (!TextUtils.isEmpty(countText)) {
            commentCount.setText(countText + " " + mActivity.getString(R.string.comments));
        } else {
            commentCount.setText(mActivity.getString(R.string.comments));
        }
        if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.VISIBLE);
        if (btnCommentFilter != null) {
            btnCommentFilter.setClickable(true);
            btnCommentFilter.setEnabled(true);
        }
    }

    private void applyUserCanComment(Boolean canCommentFlag) {
        userCanComment = Boolean.TRUE.equals(canCommentFlag);
        if (sendCommentLay != null) {
            sendCommentLay.setVisibility(userCanComment ? View.VISIBLE : View.GONE);
        }
        if (!userCanComment) {
            // Comments off: title text only (EN/AR), no count; hide list + empty + input
            setCommentHeaderTitle(null);
            if (commentRec != null) commentRec.setVisibility(View.GONE);
            if (noCommentLay != null) noCommentLay.setVisibility(View.GONE);
            if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.VISIBLE);
        } else {
            if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
            if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.VISIBLE);
            if (btnCommentFilter != null) {
                btnCommentFilter.setClickable(true);
                btnCommentFilter.setEnabled(true);
            }
        }
    }

    private boolean isCommentContentAtTop() {
        if (commentRec == null) return true;
        // Poll header still partially off-screen → not at top (let list finish scrolling)
        if (commentPollHeaderAdapter != null && commentPollHeaderAdapter.isShowing()
                && commentRec.getLayoutManager() instanceof LinearLayoutManager) {
            LinearLayoutManager lm = (LinearLayoutManager) commentRec.getLayoutManager();
            int first = lm.findFirstVisibleItemPosition();
            if (first > 0) return false;
            View poll = lm.findViewByPosition(0);
            if (poll != null && poll.getTop() < -2) return false;
        }
        if (commentRec.computeVerticalScrollOffset() <= 2) return true;
        return !commentRec.canScrollVertically(-1);
    }

    private void showCommentList(boolean hasComments) {
        commentRefreshInFlight = false;
        if (mSwipeVideoComment != null) {
            mSwipeVideoComment.setRefreshing(false);
            // Stay enabled for pull-to-refresh; OnChildScrollUpCallback blocks it while scrolled
            mSwipeVideoComment.setEnabled(true);
        }
        // Comments disabled: never show items — only the centered message
        if (!userCanComment) {
            if (commentRec != null) commentRec.setVisibility(View.GONE);
            if (noCommentLay != null) noCommentLay.setVisibility(View.GONE);
            if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.VISIBLE);
            if (sendCommentLay != null) sendCommentLay.setVisibility(View.GONE);
            if (ivCommentFilter != null) ivCommentFilter.setVisibility(View.GONE);
            if (commentCount != null) {
                commentCount.setText(mActivity.getString(R.string.comments));
            }
        } else if (hasComments) {
            if (noCommentLay != null) noCommentLay.setVisibility(View.GONE);
            if (commentRec != null) commentRec.setVisibility(View.VISIBLE);
            if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        } else if (commentPollHeaderAdapter != null && commentPollHeaderAdapter.isShowing()) {
            // Poll-only: keep RV so poll stays scrollable; hide empty overlay
            if (noCommentLay != null) noCommentLay.setVisibility(View.GONE);
            if (commentRec != null) commentRec.setVisibility(View.VISIBLE);
            if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        } else {
            if (commentRec != null) commentRec.setVisibility(View.GONE);
            if (noCommentLay != null) noCommentLay.setVisibility(View.VISIBLE);
            if (txtCommentsDisabled != null) txtCommentsDisabled.setVisibility(View.GONE);
        }
        // Re-sync sheet drag after list content (incl. GIF replies) settles
        if (commentRec != null && activeCommentBehavior != null) {
            commentRec.post(() -> {
                if (activeCommentBehavior == null) return;
                if (commentRefreshInFlight
                        || (mSwipeVideoComment != null && mSwipeVideoComment.isRefreshing())) {
                    activeCommentBehavior.setDraggable(false);
                    return;
                }
                activeCommentBehavior.setDraggable(isCommentContentAtTop());
            });
        }
    }

    public void getCommand(int currentPage, String videoId, int adapterPosition) {

        if (noCommentLay.getVisibility() == View.VISIBLE) noCommentLay.setVisibility(View.GONE);
        if ("initial".equals(loadMoreCheckVideoCommand)) {
            showCommentLoading();
        }

        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> map = new HashMap<>();
            if (Constants.Login_method.equals("skip")) {
                map.put(Constants.TAG_USER_ID, "");
            } else {
                map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            }
            map.put(Constants.TAG_VIDEO_ID, videoId);
            map.put(Constants.TAG_OFFSET, String.valueOf(currentPage));
            map.put(Constants.TAG_LIMIT, "10");
            map.put("sort", commentSort != null ? commentSort : CommentFilterMenu.SORT_TOP);

            Timber.d("getCommentParams: %s", new Gson().toJson(map));

            Call<VideoCommentResponse> call = apiInterface.getVideoComments(map);
            call.enqueue(new Callback<VideoCommentResponse>() {
                @Override
                public void onResponse(@NotNull Call<VideoCommentResponse> call, @NotNull Response<VideoCommentResponse> response) {
                    if (response.body() == null || response.body().getStatus() == null) return;

                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                        noCommentLay.setVisibility(View.GONE);
                        applyUserCanComment(response.body().getIsUserCanComment());

                        if (loadMoreCheckVideoCommand.equals("initial")) {
                            commentRec.addOnScrollListener(videoScrollListener);

                          /*  Bundle payload = new Bundle();
                            mHomeApiResponse.get(adapterPosition).setVideoCommentCounts(response.body().getCommentCountText());
                            payload.putString("video_comment_count", response.body().getCommentCountText());
                            notifyItemChanged(adapterPosition, payload);
*/
                            // ((VideoViewHolder) holder).txt_comment_count.setText(String.valueOf(response.body().getCommentcount()));
                            Log.e(TAG,"VIDEO_DEBUG : "+ response.body().getCommentCountText()  +"   test");
                            EventBus.getDefault().post(new CommentDialogStateEvent(response.body().getCommentCountText()));

                            setCommentHeaderTitle(response.body().getCommentCountText());
                            //commentCount.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));
                            if (commendAdapter != null && response.body().getCommentcount() != null) {
                                commendAdapter.setTotalCommentCount(response.body().getCommentcount());
                            }

                        }

                        // Comments off → only centered text, do not bind/show items
                        if (!userCanComment) {
                            showCommentList(false);
                            return;
                        }

                        boolean initialLoad = "initial".equals(loadMoreCheckVideoCommand);
                        commendAdapter.applyParentComments(response.body().getResult(), initialLoad);
                        if (initialLoad && commendAdapter.isWaitingForPreview()) {
                            if (mSwipeVideoComment != null) {
                                mSwipeVideoComment.setEnabled(true);
                                mSwipeVideoComment.setRefreshing(true);
                            }
                        }

                    } else if (response.body().getStatus().equals(Constants.TAG_FALSE)) {
                        swipeRefresh(false, videoId, adapterPosition);
                        mSwipeVideoComment.setEnabled(false);

                        applyUserCanComment(response.body().getIsUserCanComment());
                        Timber.d("getcommand onResponse canComment=%s", userCanComment);

                        if (!userCanComment || commentList.size() == 0) {
                            showCommentList(false);
                        } else {
                            showCommentList(true);
                        }
                    } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                        App.makeToast("Account is blocked");
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(mActivity).clearDB();
                        Intent logout = new Intent(mActivity, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        mActivity.startActivity(logout);
                    }

                }

                @Override
                public void onFailure(@NotNull Call<VideoCommentResponse> call, @NotNull Throwable t) {
                    call.cancel();
                    showCommentList(commentList != null && !commentList.isEmpty());
                    App.makeToast(mActivity.getString(R.string.something_went_wrong));
                }
            });
        } else {
            showCommentList(commentList != null && !commentList.isEmpty());
            Toasty.error(mActivity.getApplicationContext(), mActivity.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void swipeRefresh(final boolean refresh, String videoId, int adapterPosition) {

        mSwipeVideoComment.setRefreshing(refresh);

        if (refresh) {
            lastOffsetVideo = 0;
            currentPage = 0;
            loadMoreCheckVideoCommand = "initial";
            getCommand(currentPage, videoId, adapterPosition);
        }
    }

    private void bindCommentSortFilter(View sheetView, String videoId, int adapterPosition) {
        commentSort = CommentFilterMenu.SORT_TOP;
        CommentFilterMenu.bind(mActivity, sheetView, commentSort, sort -> {
            commentSort = sort != null ? sort : CommentFilterMenu.SORT_TOP;
            if (commendAdapter != null) {
                commendAdapter.setCommentSort(commentSort);
            }
            swipeRefresh(true, videoId, adapterPosition);
        });
    }

    public void postComments(final String comments, String videoId, int adapterPosition) {
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }
        if (!TextUtils.isEmpty(editingCommentId)) {
            editComment(comments, videoId, adapterPosition);
            return;
        }

        List<String> mentionNames = mCommentsEditText != null ? mCommentsEditText.getMentions() : new ArrayList<>();
        Tagged tagged = getTagged(mentionsCache, mentionNames);
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("video_id", videoId);
        String taggedIds = tagged.getCommaSeparatedTaggedIdList();
        if (!TextUtils.isEmpty(taggedIds)) {
            map.put("tagged_user_id", taggedIds);
            map.put("tagged_id", taggedIds);
        }
        map.put("type", "text");
        map.put("comment", comments);
        if (!TextUtils.isEmpty(replyParentId)) {
            map.put("parent_id", replyParentId);
            if (!TextUtils.isEmpty(replyToId)) {
                map.put("reply_to_id", replyToId);
            }
            if (!TextUtils.isEmpty(replyToUserId)) {
                map.put("reply_to_user_id", replyToUserId);
            }
        }
        Timber.d("postComments: params %s", App.getGsonPrettyInstance().toJson(map));
        enqueuePostComment(map, videoId, adapterPosition);
    }

    /** Post a GIPHY comment (type=gif) without changing text-comment flow. */
    private void postGifComment(String gifUrl, int width, int height, String videoId, int adapterPosition) {
        if (Constants.Login_method.equals("skip")) {
            GetSet.reset();
            SharedPref.clearAll();
            DBHelper.getInstance(mActivity).clearDB();
            Intent logout = new Intent(mActivity, LoginActivity.class);
            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            mActivity.startActivity(logout);
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(mActivity.getApplicationContext(),
                    mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection),
                    Toasty.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(gifUrl)) return;

        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("video_id", videoId);
        map.put("type", "gif");
        map.put("gif_url", gifUrl);
        map.put("width", String.valueOf(width > 0 ? width : 300));
        map.put("height", String.valueOf(height > 0 ? height : 200));
        map.put("comment", "");
        if (!TextUtils.isEmpty(replyParentId)) {
            map.put("parent_id", replyParentId);
            if (!TextUtils.isEmpty(replyToId)) {
                map.put("reply_to_id", replyToId);
            }
            if (!TextUtils.isEmpty(replyToUserId)) {
                map.put("reply_to_user_id", replyToUserId);
            }
        }
        Timber.d("postGifComment: params %s", App.getGsonPrettyInstance().toJson(map));
        clearCommentComposerInput(videoId);
        enqueuePostComment(map, videoId, adapterPosition);
    }

    /** Clear Add comment field after reply/send (text or giphy). */
    private void clearCommentComposerInput(String videoId) {
        if (mCommentsEditText != null) {
            mCommentsEditText.setText("");
        }
        if (addComment != null) {
            addComment.setText("");
        }
        clearCommentDraft(videoId);
    }

    private void enqueuePostComment(Map<String, String> map, String videoId, int adapterPosition) {
        loadMoreCheckVideoCommand = "initial";
        commentRefreshInFlight = true;
        if (mSwipeVideoComment != null) {
            mSwipeVideoComment.setEnabled(true);
            mSwipeVideoComment.setRefreshing(true);
        }
        if (activeCommentBehavior != null) {
            activeCommentBehavior.setDraggable(false);
        }
        if (commentEditDialog != null && commentEditDialog.isShowing()) {
            commentEditDialog.dismiss();
        }
        App.hideKeyboardActivity(mActivity);
        clearCommentComposerInput(videoId);

        final String postedParentId = replyParentId;
        replyParentId = null;
        replyToId = null;
        replyToUserId = null;

        Call<CommentActionResponse> call3 = apiInterface.postComments(map);
        call3.enqueue(new Callback<CommentActionResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommentActionResponse> call, @NonNull Response<CommentActionResponse> response) {
                CommentActionResponse data = response.body();
                if (data != null && Constants.TAG_TRUE.equals(data.getStatus())) {
                    list_tagged_user_ids.clear();
                    list_tagged_user_names.clear();
                    tagcomment = "";
                    tagged_user_name = "";
                    tagged_user_id = "";
                    lastOffsetVideo = 0;
                    currentPage = 0;
                    if (!"0".equals(data.getCommentCountText())) {
                        setCommentHeaderTitle(data.getCommentCountText());
                        if (commentCount != null && userCanComment) {
                            commentCount.startAnimation(AnimationUtils.loadAnimation(mActivity.getApplicationContext(), R.anim.anim_zoom_out));
                        }
                    }
                    if (commendAdapter != null) {
                        commendAdapter.setTotalCommentCount(data.getCommentCount());
                    }
                    if (adapterPosition >= 0 && adapterPosition < mHomeApiResponse.size()
                            && !TextUtils.isEmpty(data.getCommentCountText())) {
                        mHomeApiResponse.get(adapterPosition).setVideoCommentCounts(data.getCommentCountText());
                    }
                    if (!TextUtils.isEmpty(data.getCommentCountText())) {
                        EventBus.getDefault().post(new CommentDialogStateEvent(data.getCommentCountText()));
                    }
                    VideoCommentResponse.Result parent = commendAdapter != null
                            ? commendAdapter.findByCommentId(TextUtils.isEmpty(data.getParentId()) ? postedParentId : data.getParentId())
                            : null;
                    if (parent != null) {
                        parent.setReplyCount(parent.getReplyCount() + 1);
                        parent.setRepliesExpanded(true);
                        commendAdapter.loadReplies(parent);
                        // Reply path must not leave SwipeRefresh spinning / stealing scroll
                        commentRefreshInFlight = false;
                        if (mSwipeVideoComment != null) {
                            mSwipeVideoComment.setRefreshing(false);
                            mSwipeVideoComment.setEnabled(true);
                        }
                        if (commentRec != null && activeCommentBehavior != null) {
                            commentRec.post(() -> {
                                if (activeCommentBehavior == null) return;
                                activeCommentBehavior.setDraggable(isCommentContentAtTop());
                            });
                        }
                    } else {
                        if (commentRec != null) {
                            if (videoScrollListener != null) {
                                commentRec.removeOnScrollListener(videoScrollListener);
                            }
                            commentRec.scrollToPosition(0);
                            if (videoScrollListener != null) {
                                commentRec.addOnScrollListener(videoScrollListener);
                            }
                        }
                        loadMoreCheckVideoCommand = "initial";
                        getCommand(0, videoId, adapterPosition);
                    }
                } else if (data != null && !TextUtils.isEmpty(data.getMessage())) {
                    commentRefreshInFlight = false;
                    if (mSwipeVideoComment != null) mSwipeVideoComment.setRefreshing(false);
                    Toasty.error(mActivity, data.getMessage(), Toasty.LENGTH_SHORT).show();
                } else {
                    commentRefreshInFlight = false;
                    if (mSwipeVideoComment != null) mSwipeVideoComment.setRefreshing(false);
                }
            }

            @Override
            public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                call.cancel();
                commentRefreshInFlight = false;
                if (mSwipeVideoComment != null) mSwipeVideoComment.setRefreshing(false);
                Timber.d("onFailure: %s", "response- failure");
            }
        });
    }

    private void editComment(String comments, String videoId, int adapterPosition) {
        Map<String, String> map = new HashMap<>();
        map.put("user_id", GetSet.getUserId());
        map.put("comment_id", editingCommentId);
        map.put("comment", comments);
        List<String> mentionNames = mCommentsEditText != null ? mCommentsEditText.getMentions() : new ArrayList<>();
        Tagged tagged = getTagged(mentionsCache, mentionNames);
        String taggedIds = tagged.getCommaSeparatedTaggedIdList();
        if (!TextUtils.isEmpty(taggedIds)) {
            map.put("tagged_user_id", taggedIds);
        }
        final String editId = editingCommentId;
        editingCommentId = null;
        App.hideKeyboardActivity(mActivity);
        apiInterface.editComment(map).enqueue(new Callback<CommentActionResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommentActionResponse> call, @NonNull Response<CommentActionResponse> response) {
                CommentActionResponse data = response.body();
                if (data != null && Constants.TAG_TRUE.equals(data.getStatus())) {
                    VideoCommentResponse.Result item = commendAdapter != null ? commendAdapter.findByCommentId(editId) : null;
                    if (item != null) {
                        if (!TextUtils.isEmpty(data.getComment())) item.setComment(data.getComment());
                        else item.setComment(comments);
                        item.setEdited(true);
                        commendAdapter.notifyDataSetChanged();
                    } else {
                        getCommand(0, videoId, adapterPosition);
                    }
                } else if (data != null && !TextUtils.isEmpty(data.getMessage())) {
                    Toasty.error(mActivity, data.getMessage(), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CommentActionResponse> call, @NonNull Throwable t) {
                Timber.e(t);
            }
        });
    }

    public static Tagged getTagged(ArrayList<Mention2> mentionsCache, List<String> mentions) {
        Timber.d("getTagged: %s %s", new Gson().toJson(mentionsCache), mentions);
        final Tagged tagged = new Tagged();
        ArrayList<Mention2> tempList = new ArrayList<Mention2>(new LinkedHashSet<Mention2>(mentionsCache));
        for (String name : mentions) {
            Timber.d("Comparing: %s with %s", tempList, name);
            for (Mention2 mention2 : tempList) {
                if (name.equals(mention2.getUsername().toString().trim())) {
                    if (!tagged.getTaggedIdsList().contains(mention2)) {
                        final Mention2 m2 = mention2;
                        tagged.addTaggedEntry(m2.getId(), m2.getUsername().toString());
                    }
                }
            }
        }
        return tagged;
    }

    private void followAPI(String publisherId, String publisherImage, ImageView profileFollowIcon, HomeResponse.Result videoItem, int position, TextView followButton2) {

        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(publisherId);
            followRequest.setFollowerId(GetSet.getUserId());
            followRequest.setType(Constants.TAG_FOLLOW_USER);


            Timber.d("followUnfollowUser: %s", App.getGsonPrettyInstance().toJson(followRequest));

            Call<Map<String, String>> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    Map<String, String> followResponse = response.body();

                    if (followResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                        String userType = "";
                        if (GetSet.getUserId() != null) {
                            userType = (publisherId).equals(GetSet.getUserId()) ? "" : publisherId;
                            Timber.i("userType %s", userType);
                        }

                        EventBus.getDefault().post(new FollowingProfileUpdate(publisherId, publisherImage, userType));

                        Timber.d("onResponse: %s=> ", App.getGsonPrettyInstance().toJson(followResponse));
                        clickListener.onItemClicked(videoItem, position, Constants.TAG_FOLLOWFROM_OTHERS);
                        profileFollowIcon.clearAnimation();
                        profileFollowIcon.setVisibility(View.GONE);
                        followButton2.setVisibility(View.GONE);

                        Bundle payload = new Bundle();
                        for (int i = 0; i < mHomeApiResponse.size(); i++) {
                            if (mHomeApiResponse.get(i).getPublisherId().equals(publisherId)) {
                                mHomeApiResponse.get(i).setFollowedUser(true);
                                payload.putString("follow", "true");
                                notifyItemChanged(i, payload);
                            }
                        }
                    }
                }

                @Override
                public void onFailure
                        (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private MusicListResponse.Result buildMusicItemFromVideo(HomeResponse.Result item) {
        MusicListResponse.Result musicItem = new MusicListResponse.Result();
        if (item == null || item.getSoundtracks() == null) return musicItem;
        musicItem.setSoundId(item.getSoundtracks().getSoundId());
        musicItem.setSoundBy(item.getSoundtracks().getSoundBy());
        musicItem.setTitle(item.getSoundtracks().getTitle());
        musicItem.setSoundUrl(item.getSoundtracks().getSoundUrl());
        musicItem.setIsFavorite(Boolean.TRUE.equals(item.getSoundtracks().getIsFavorite()));
        musicItem.setCoverImage(item.getSoundtracks().getCoverImage());
        musicItem.setDuration(item.getSoundtracks().getDuration());
        musicItem.setPostedBy(item.getPostedBy());
        return musicItem;
    }

    private void getProfile(String getUserId, String publisherId, ImageView
            profileFollowIcon, HomeResponse.Result videoItem, int position, TextView followButton2) {

        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(publisherId);
            Timber.d("getProfilechat params: %s", App.getGsonPrettyInstance().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    if (response.isSuccessful()) {
                        profile = response.body();
                        if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                            block_status = profile.getBlockedByMe();
                            Log.d(TAG, "onResponse_block_status: " + block_status);
                            if (block_status != null) {
                                if (block_status.equals("true")) {
                                    Toast.makeText(mActivity, "User Blocked...", Toast.LENGTH_SHORT).show();
                                } else {
                                    profileFollowIcon.startAnimation(AnimationUtils.loadAnimation(mActivity, R.anim.anim_zoom_out));
                                    followAPI(videoItem.getPublisherId(), videoItem.getPublisherImage(), profileFollowIcon, videoItem, position, followButton2);
                                    clickListener.onItemClicked(videoItem, position, Constants.TAG_FOLLOW);
                                }
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void heartFun(int adapterPosition) {
        if (NetworkReceiver.isConnected()) {

            Map<String, String> map = new HashMap<>();

            map.put("user_id", GetSet.getUserId());
            map.put("video_id", mHomeApiResponse.get(adapterPosition).getVideoId());
            map.put("token", GetSet.getAuthToken());

            Call<Map<String, String>> call = apiInterface.getHeartStatus(map);

            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {

                    Timber.d("onResponse: %s", response.body());

                    if (response.body() != null && response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {


                        Timber.d("onResponse: %s", response.body());
                        likePrevent = false;

                        String userType = "", publisherId = mHomeApiResponse.get(adapterPosition).getPublisherId();

                        if (GetSet.getUserId() != null) {
                            userType = (publisherId).equals(GetSet.getUserId()) ? "" : publisherId;
                            Timber.i("userType %s", userType);
                        }

                        Bundle payload = new Bundle();
                        if (response.body().get("message").equals("UnLiked Successfully")) {
                            EventBus.getDefault().post(new ForYouVideoLike((mHomeApiResponse.get(adapterPosition).getVideoId()), "unliked", response.body().get("likecount")));
                            mHomeApiResponse.get(adapterPosition).setIsLiked(false);
                            payload.putString("likes_status", "false");
                        } else {
                            EventBus.getDefault().post(new ForYouVideoLike((mHomeApiResponse.get(adapterPosition).getVideoId()), "liked", response.body().get("likecount")));
                            mHomeApiResponse.get(adapterPosition).setIsLiked(true);
                            payload.putString("likes_status", "true");
                        }
                        payload.putString("likes_count", response.body().get("likecount"));
                        mHomeApiResponse.get(adapterPosition).setLikes(response.body().get("likecount"));
                        notifyItemChanged(adapterPosition, payload);
                        EventBus.getDefault().post(new FollowingProfileUpdate(mHomeApiResponse.get(adapterPosition).getPublisherId(), mHomeApiResponse.get(adapterPosition).getPublisherImage(), userType));
                    } else if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                        App.makeToast("Account is blocked");
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(mActivity).clearDB();
                        Intent logout = new Intent(mActivity, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        mActivity.startActivity(logout);
                    }
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {


                }
            });

        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void addReadMore(final String text, final LinkEllipseTextView textView) {
        addReadMore(text, textView, 100);
    }

    private void addReadMore(final String text, final LinkEllipseTextView textView, int cutIndex) {
        if (textView == null) return;
        if (TextUtils.isEmpty(text)) {
            textView.setText("");
            return;
        }
        int safeCut = Math.max(0, Math.min(cutIndex, text.length()));
        if (safeCut >= text.length()) {
            textView.setText(text);
            return;
        }
        String more = " " + mActivity.getString(R.string.read_more);
        String visible = text.substring(0, safeCut).trim();
        if (TextUtils.isEmpty(visible)) {
            textView.setText(text);
            return;
        }
        SpannableString ss = new SpannableString(visible + more);
        int start = Math.max(0, ss.length() - more.length());
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                addReadLess(text, textView);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ds.setColor(ContextCompat.getColor(mActivity, R.color.colorPrimary));
                } else {
                    ds.setColor(mActivity.getResources().getColor(R.color.colorPrimary));
                }
            }
        };
        if (start < ss.length()) {
            ss.setSpan(clickableSpan, start, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        textView.setText(ss);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void addReadLess(final String text, final LinkEllipseTextView textView) {
        if (textView == null) return;
        String safeText = text != null ? text : "";
        String less = " " + mActivity.getString(R.string.read_less);
        SpannableString ss = new SpannableString(safeText + less);
        int start = Math.max(0, ss.length() - less.length());
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                applyReadMoreIfNeeded(textView, safeText);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ds.setColor(ContextCompat.getColor(mActivity, R.color.colorPrimary));
                } else {
                    ds.setColor(mActivity.getResources().getColor(R.color.colorPrimary));
                }
            }
        };
        if (start < ss.length()) {
            ss.setSpan(clickableSpan, start, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        // Expand within capped scroll height — long captions scroll inside.
        textView.setIsEndEllipsable(false);
        textView.setMaxLines(Integer.MAX_VALUE);
        applyCaptionMaxHeight(textView, textView.getParent() instanceof View ? (View) textView.getParent() : null);
        textView.setText(ss);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    public interface VideoAdapterListener {

        void setFavourite(boolean favourite, ArrayList<HomeResponse.Result> result, int adapterPosition);

        void setPlayback(boolean b, int adapterPosition, String tagPlayback);

        void setVideoReport(boolean b, int adapterPosition);

        void checkStoragePermissions();

        void moveToIntent(Intent intent);

        void setVideoDeleted(boolean isDeleted, String videoId);

        void setVideoPlayBackSpeed(boolean speedChanged,String videoId,int adapterPosition,String playbackSpeed, float tagPlaybackSpeed);

        void setVideoCaption(boolean captionEnabled,String videoId,int adapterPosition,String typeCaption,String playBackUrl);
        void reposted(boolean reposted,String videoId,int adapterPosition,String action);

        /** Current feed overlay chrome visibility (like/comment/caption/etc.). */
        boolean areFeedAssetsVisible();

        /** Show/hide all feed assets (same as former swipe left/right). */
        void setFeedAssetsVisible(boolean visible);
    }

    public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder> {
        List<HomeResponse.Image> mHomeApiResponse = new ArrayList<>();

        String androidUrl = "";

        public RecyclerViewAdapter(List<HomeResponse.Image> mHomeApiResponse, String url) {
            this.mHomeApiResponse = mHomeApiResponse;
            androidUrl = url;
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.recycleview_bottom, parent, false);
            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, int pos) {
            int position = holder.getAbsoluteAdapterPosition();
            ((MyViewHolder) holder).onBind(mHomeApiResponse.get(position));
            //  HomeResponse.Result item = mHomeApiResponse.get(position);
            if (holder instanceof MyViewHolder) {
                HomeResponse.Image itemm = mHomeApiResponse.get(holder.getAbsoluteAdapterPosition());


                holder.add_image.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "onClick: " + androidUrl);
                        try {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                                    Uri.parse(androidUrl));
                            mActivity.startActivity(browserIntent);
                            //  Log.d(TAG, "onClick_item: "+item.getAndroidUrl());
                        } catch (Exception e) {
                            Toasty.error(mActivity, R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }

        private final int limit = 2;

        @Override
        public int getItemCount() {
          /*  if(mHomeApiResponse.size() > limit){
                return limit;
            }
            else
            {*/
            return mHomeApiResponse.size();
            //  }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

            ImageView add_image;

            public MyViewHolder(View view) {
                super(view);

                add_image = view.findViewById(R.id.add_image);
            }


            @Override
            public void onClick(View view) {

            }

            void onBind(HomeResponse.Image videoItem) {

                Glide.with(mActivity)
                        .load(videoItem.getImage_url())
                        .placeholder(R.drawable.image_placeholderads)
                        .error(R.drawable.image_placeholderads)
                        .override(200, 150) // resizes the image to these dimensions (in pixel)
                        .centerCrop()
                        //   .apply(new RequestOptions().override(150, 150))
                        .into(add_image);
                Log.d(TAG, "onBind_getImage_url: " + videoItem.getImage_url());
                /*if(videoItem.getLink_type()!=null && videoItem.getLink_type().equals("Images")){
                    Log.d(TAG, "onBindViewHolder:imagesize " + videoItem.getImages().size());
                    if(videoItem.getImages().size() > 0){
                        for (int i=0; i < videoItem.getImages().size(); i++){
                            Log.d(TAG, "onBindViewHolder:image " + videoItem.getImages().get(i).getImage_url());

                        }
                    }
                }*/
            }
        }
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (userID != null && !userID.trim().isEmpty()) {
            Log.e(TAG, "TestLiveStreaming : 1");
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        }
    }


    private void applyTextDirection(TextView textView, String langCode) {
        if (langCode != null && (langCode.startsWith("ar") )) {
            // Arabic, Farsi, Urdu, Hebrew → RTL
            textView.setTextDirection(View.TEXT_DIRECTION_RTL);
            textView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            textView.setGravity(Gravity.RIGHT);
        } else {
            // Default → LTR
            textView.setTextDirection(View.TEXT_DIRECTION_LTR);
            textView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            textView.setGravity(Gravity.LEFT);
        }
    }


    /**
     * Collapsed caption via LinkEllipseTextView native More/Less (primary color, clickable).
     * Do not layer addReadMore spannables — remakeText() would strip them to plain white text.
     */
    private void applyReadMoreIfNeeded(final LinkEllipseTextView tv, final String fullText) {
        if (tv == null) return;
        if (fullText == null) {
            tv.setText("");
            return;
        }
        applyCaptionMaxHeight(tv, tv.getParent() instanceof View ? (View) tv.getParent() : null);
        tv.setIsLinkable(true);
        tv.setIsEndEllipsable(true);
        tv.setMaxLines(2);
        tv.setText(fullText);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setHighlightColor(android.graphics.Color.TRANSPARENT);
    }

    /** Limit caption box height; overflow scrolls inside MaxHeightNestedScrollView. */
    private void applyCaptionMaxHeight(LinkEllipseTextView tv, View scrollContainer) {
        DisplayMetrics dm = new DisplayMetrics();
        mActivity.getWindowManager().getDefaultDisplay().getMetrics(dm);
        int maxHeight = Math.min((int) (dm.heightPixels * 0.28f), (int) (250f * dm.density));
        if (maxHeight < (int) (120f * dm.density)) {
            maxHeight = (int) (120f * dm.density);
        }
        if (scrollContainer instanceof com.app.helper.MaxHeightNestedScrollView) {
            com.app.helper.MaxHeightNestedScrollView scroll =
                    (com.app.helper.MaxHeightNestedScrollView) scrollContainer;
            scroll.setMaxHeightCompat(maxHeight);
            scroll.setNestedScrollingEnabled(false);
            scroll.bindCaptionTouch(tv);
            // Start collapsed (2 lines / wrap); expand pins height on More.
            scroll.setExpanded(false);
        }
        if (tv != null) {
            // Full text height so the scroll view can scroll when expanded.
            tv.setMaxHeight(Integer.MAX_VALUE);
        }
    }

    private void setCommentBoxExpanded(View commentBar, View inputRow, View inputBox, View input, boolean expanded) {
        if (commentBar != null) {
            ViewGroup.LayoutParams barLp = commentBar.getLayoutParams();
            barLp.height = expanded ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
            commentBar.setLayoutParams(barLp);
            commentBar.setElevation(expanded ? 0f : 8f * commentBar.getResources().getDisplayMetrics().density);
            if (commentBar instanceof ViewGroup && ((ViewGroup) commentBar).getChildCount() > 0) {
                View column = ((ViewGroup) commentBar).getChildAt(0);
                ViewGroup.LayoutParams columnLp = column.getLayoutParams();
                columnLp.height = expanded ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
                column.setLayoutParams(columnLp);
            }
        }
        if (inputRow != null && inputRow.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams rowLp = (LinearLayout.LayoutParams) inputRow.getLayoutParams();
            rowLp.height = expanded ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT;
            rowLp.weight = expanded ? 1f : 0f;
            inputRow.setLayoutParams(rowLp);
        }
        if (inputBox != null) {
            ViewGroup.LayoutParams boxLp = inputBox.getLayoutParams();
            boxLp.height = expanded ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
            inputBox.setLayoutParams(boxLp);
        }
        if (input != null) {
            ViewGroup.LayoutParams inputLp = input.getLayoutParams();
            inputLp.height = expanded ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
            input.setLayoutParams(inputLp);
        }
    }

    /** Emoji button always visible on repost reply/comment composer (matches video comments). */
    private void setupRepostCommentEmoji(EditText input, ImageView btnEmoji, EmojiPickerView emojiPicker) {
        if (input == null || btnEmoji == null || emojiPicker == null) return;
        btnEmoji.setVisibility(View.VISIBLE);
        emojiPicker.setVisibility(View.GONE);

        emojiPicker.setOnEmojiPickedListener(item -> {
            int start = Math.max(input.getSelectionStart(), 0);
            int end = Math.max(input.getSelectionEnd(), 0);
            if (input.getText() != null) {
                input.getText().replace(Math.min(start, end), Math.max(start, end), item.getEmoji());
            }
        });

        btnEmoji.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) mActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (emojiPicker.getVisibility() == View.VISIBLE) {
                emojiPicker.setVisibility(View.GONE);
                input.requestFocus();
                if (imm != null) {
                    imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                }
            } else {
                if (imm != null) {
                    imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                }
                emojiPicker.setVisibility(View.VISIBLE);
                prepareEmojiPickerImmediateScroll(emojiPicker, null);
            }
        });

        input.setOnClickListener(v -> {
            if (emojiPicker.getVisibility() == View.VISIBLE) {
                emojiPicker.setVisibility(View.GONE);
            }
        });
        input.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && emojiPicker.getVisibility() == View.VISIBLE) {
                emojiPicker.setVisibility(View.GONE);
            }
        });
    }

    /**
     * Same expand-while-typing UX as comments, for repost thought / repost-comment composers.
     * @return runnable that collapses expand (safe no-op if already collapsed)
     */
    private Runnable setupExpandableTypingInput(TextView input, ImageView expandBtn, View container,
                                                View inputRow, View avatar, View trailingAction,
                                                boolean[] expandedOut) {
        if (input == null) {
            return () -> {};
        }
        final int collapsedMin = (int) (44f * input.getResources().getDisplayMetrics().density);
        final int expandedMin = (int) (140f * input.getResources().getDisplayMetrics().density);
        final boolean[] expanded = expandedOut != null ? expandedOut : new boolean[]{false};
        expanded[0] = false;
        Runnable apply = () -> {
            if (expanded[0]) {
                input.setGravity(Gravity.TOP | Gravity.START);
                input.setMaxLines(12);
                input.setMinHeight(expandedMin);
            } else {
                input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                input.setMaxLines(4);
                input.setMinHeight(collapsedMin);
            }
            ViewGroup.LayoutParams inputLp = input.getLayoutParams();
            if (inputLp != null) {
                inputLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                input.setLayoutParams(inputLp);
            }
            if (inputRow != null) {
                ViewGroup.LayoutParams rowLp = inputRow.getLayoutParams();
                if (rowLp != null) {
                    rowLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    inputRow.setLayoutParams(rowLp);
                }
            }
            if (container != null) {
                ViewGroup.LayoutParams containerLp = container.getLayoutParams();
                if (containerLp != null) {
                    containerLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    container.setLayoutParams(containerLp);
                }
            }
            boolean typing = input.getText() != null && input.getText().length() > 0;
            if (avatar != null) {
                avatar.setVisibility(expanded[0] || typing ? View.GONE : View.VISIBLE);
            }
            if (trailingAction != null && expanded[0]) {
                trailingAction.setVisibility(View.VISIBLE);
            }
            if (expandBtn != null) {
                expandBtn.setImageResource(expanded[0]
                        ? R.drawable.ic_comment_collapse
                        : R.drawable.ic_comment_expand);
                input.post(() -> {
                    boolean showIcon = expanded[0] || input.getLineCount() > 1;
                    expandBtn.setVisibility(showIcon ? View.VISIBLE : View.GONE);
                });
            }
        };
        Runnable collapse = () -> {
            if (!expanded[0]) {
                apply.run();
                return;
            }
            expanded[0] = false;
            apply.run();
        };
        if (expandBtn != null) {
            expandBtn.setOnClickListener(v -> {
                expanded[0] = !expanded[0];
                apply.run();
            });
        }
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                apply.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        apply.run();
        return collapse;
    }

    private void setCommentChromeVisible(View sheetView, View header, View divider, View handle, boolean show) {
        int visibility = show ? View.VISIBLE : View.GONE;
        if (header != null) header.setVisibility(visibility);
        if (divider != null) divider.setVisibility(visibility);
        if (handle != null) handle.setVisibility(visibility);
        View empty = sheetView.findViewById(R.id.viewEmptyPlace);
        if (empty != null) empty.setVisibility(visibility);
        View list = sheetView.findViewById(R.id.mSwipeVideoComment);
        if (list != null) list.setVisibility(visibility);
    }

    private void positionExpandedCommentSheet() {
        if (activeCommentSheet == null || activeCommentBehavior == null) return;
        Rect visible = new Rect();
        activeCommentSheet.getWindowVisibleDisplayFrame(visible);
        int screen = activeCommentScreenHeight > 0
                ? activeCommentScreenHeight
                : activeCommentSheet.getResources().getDisplayMetrics().heightPixels;
        int keyboardTop = visible.bottom > 0 ? visible.bottom : screen;
        int keyboard = Math.max(0, screen - keyboardTop);
        float density = activeCommentSheet.getResources().getDisplayMetrics().density;
        int videoPeek = (int) (72f * density);
        if (keyboard > screen * 0.15f) {
            int height = Math.max((int) (220f * density), keyboardTop - videoPeek);
            updateCommentSheetHeight(activeCommentSheet, activeCommentBehavior, height, screen);
            activeCommentSheet.setTranslationY(keyboardTop - screen);
        } else {
            int height = (int) (screen * 0.78f);
            updateCommentSheetHeight(activeCommentSheet, activeCommentBehavior, height, screen);
            activeCommentSheet.setTranslationY(0f);
        }
        if (sendCommentLay != null) sendCommentLay.setTranslationY(0f);
    }

    private void setupTikTokCommentBar(View sheetView, TextView input, View profileImage) {
        if (sheetView == null || input == null) return;
        ImageView expand = sheetView.findViewById(R.id.btnExpandComment);
        LinearLayout toolBar = sheetView.findViewById(R.id.commentToolBar);
        View tools = sheetView.findViewById(R.id.commentTools);
        View spacer = sheetView.findViewById(R.id.commentToolSpacer);
        View send = sheetView.findViewById(R.id.btnSendComment);
        View inputRow = sheetView.findViewById(R.id.commentInputRow);
        View inputBox = sheetView.findViewById(R.id.commentInputBox);
        View commentHeader = sheetView.findViewById(R.id.commentHeaderLay);
        View commentDivider = sheetView.findViewById(R.id.commentHeaderDivider);
        View sheetHandle = sheetView.findViewById(R.id.commentSheetHandle);
        if (toolBar == null || tools == null || spacer == null || send == null) return;

        int direction = LocaleManager.isRtlLanguage(mActivity)
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR;
        View commentBar = sheetView.findViewById(R.id.sendCommentLay);
        if (commentBar != null) commentBar.setLayoutDirection(direction);
        toolBar.setLayoutDirection(direction);
        tools.setLayoutDirection(direction);

        final int collapsedMin = (int) (44f * input.getResources().getDisplayMetrics().density);
        final boolean[] expanded = {false};
        Runnable apply = () -> {
            commentComposerExpanded = expanded[0];
            if (expanded[0]) {
                input.setGravity(Gravity.TOP | Gravity.START);
                input.setMaxLines(12);
                input.setMinHeight(collapsedMin);
            } else {
                input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                input.setMaxLines(4);
                input.setMinHeight(collapsedMin);
            }
            setCommentBoxExpanded(commentBar, inputRow, inputBox, input, expanded[0]);
            setCommentChromeVisible(sheetView, commentHeader, commentDivider, sheetHandle, !expanded[0]);
            boolean typing = input.getText() != null && input.getText().length() > 0;
            if (profileImage != null) {
                profileImage.setVisibility(expanded[0] || typing ? View.GONE : View.VISIBLE);
            }
            if (expand != null) {
                expand.setImageResource(expanded[0]
                        ? R.drawable.ic_comment_collapse
                        : R.drawable.ic_comment_expand);
                input.post(() -> {
                    boolean showIcon = expanded[0] || input.getLineCount() > 1;
                    expand.setVisibility(showIcon ? View.VISIBLE : View.GONE);
                });
            }
            if (expanded[0]) {
                positionExpandedCommentSheet();
            }
        };
        collapseCommentComposer = () -> {
            if (!expanded[0]) return;
            expanded[0] = false;
            apply.run();
            if (activeCommentSheet != null && activeCommentBehavior != null) {
                activeCommentSheet.setTranslationY(0f);
                updateCommentSheetHeight(activeCommentSheet, activeCommentBehavior,
                        activeCommentSheetHeight, activeCommentScreenHeight);
            }
        };
        if (expand != null) {
            expand.setOnClickListener(v -> {
                if (expanded[0]) {
                    collapseCommentComposer.run();
                } else {
                    expanded[0] = true;
                    apply.run();
                }
            });
        }
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                apply.run();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        apply.run();
    }

    private static class RepostChip {
        final String userId;
        final String displayName;
        final String image;
        final String description;
        final boolean isMine;

        RepostChip(String userId, String displayName, String image, String description, boolean isMine) {
            this.userId = userId;
            this.displayName = displayName;
            this.image = image;
            this.description = description;
            this.isMine = isMine;
        }
    }

}