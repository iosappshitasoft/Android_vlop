package com.app.alhawanajd.profile;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.app.alhawanajd.LikedVideosFragment;
import com.app.alhawanajd.MyFavouriteVideosFragment;
import com.app.alhawanajd.NewEditProfileActivity;
import com.app.alhawanajd.RepostedVideosFragment;
import com.app.alhawanajd.SettingsActivity;
import com.app.alhawanajd.search.SearchUserActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;
import com.app.alhawanajd.R;
import com.app.db.DBHelper;
import com.app.alhawanajd.App;
import com.app.alhawanajd.BaseFragmentActivity;
import com.app.alhawanajd.ChatActivity;
import com.app.alhawanajd.FollowersActivity;
import com.app.alhawanajd.ImageViewActivity;
import com.app.alhawanajd.LoginActivity;
import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.MyVideosFragment;
import com.app.alhawanajd.SingleImageActivity;
import com.app.alhawanajd.home.ExpandableSpannableHelper;
import com.app.model.playlist.GetPlaylistDetailRequest;
import com.app.model.playlist.GetPlaylistDetailResponse;
import com.app.model.playlist.PlaylistDetailVideo;
import com.app.model.playlist.PlaylistListItem;
import com.app.alhawanajd.home.eventbus.FollowingFollowFollowing;
import com.app.alhawanajd.home.eventbus.ForYouFollowFollowing;
import com.app.alhawanajd.home.eventbus.OtherProfileToFollowingProfile;
import com.app.alhawanajd.home.eventbus.OtherProfileToForYouProfile;
import com.app.alhawanajd.home.eventbus.OtherProfileUpdate;
import com.app.helper.AppWebSocket;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.ProfilePageSwipeRefreshLayout;
import com.app.model.CommonResponse;
import com.app.model.FollowRequest;
import com.app.model.GetSet;
import com.app.model.NotificationSettingsRequest;
import com.app.model.ProfileRequest;
import com.app.model.ProfileResponse;
import com.app.model.ReportResponse;
import com.app.utils.AdminData;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.DevicePref;
import com.app.utils.Logging;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiCallback;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.app.utils.api.CommonApi;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


public class OthersProfileActivity extends BaseFragmentActivity implements View.OnClickListener, ApiCallback {

    private static final String TAG = OthersProfileActivity.class.getSimpleName();
    private Context mContext;
    private ProfilePageSwipeRefreshLayout swipeRefreshLayout;
    private AppBarLayout appBarLayout;
    private LinearLayout contentLay  , full_screen;
    private ImageView btnBack,btnNotification, btnShare;
    private ImageView btnSettings,btnSettingsnew;
    private TextView txtTitle;
    private ShapeableImageView profileImage;
    private ImageView premiumImage;
    private LinearLayout nameLay;
    private TextView txtName;
    private ImageView genderImage;
    private TextView txtUserName;
    private TextView userBio,txtLink;
    private LinearLayout displayCountLay;
    private LinearLayout heartLay;
    private TextView txtHeartCount;
    private View divider;
    private LinearLayout fansLay;
    private TextView txtFollowersCount;
    private LinearLayout followingLay;
    private TextView txtFollowingsCount;
    private TextView txtPostsCount;
    private ImageView btnFindFriends;
    private LinearLayout editLay,shareprofile;
    private LinearLayout giftsLay;
    private LinearLayout coinsLay;
    private LinearLayout messageLay;
    private LinearLayout followLay, downArrowLay;
    private ConstraintLayout profileEditLay;
    private ConstraintLayout profileMessageLay;
    private ImageView btnFollow;
    private TextView txtFollowBack;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private RelativeLayout premiumLay;
    private MaterialCardView renewalLay, subscribeLay;
    private MaterialButton btnRenewal;
    private Button btnSubscribe;
    private TextView txtPrimeTitle, txtPrice;
    private ProgressBar progressBar;
    FrameLayout fragment_container;

    ProgressDialog pdLoading;
    private ApiInterface apiInterface;
    private ProfileResponse profile;
    private String profileId = "", from = "", profileUserName = "" , delete_status ="" , activate_status="";
    public String chatId;
    private String blockStatus = Constants.TAG_FALSE;
    boolean videoEnabled = false;
    private HomePagerAdapter pagerAdapter;
    private int NUM_OF_TABS = 2;
    private boolean isOwnProfile = false;
    private BottomSheetDialog menuDialog, reportDialog;
    private BottomSheetDialog followForNotifDialog, notificationSettingsDialog;
    /** Notification preference for this profile's posts: 0=None, 1=All, 2=Personalised */
    private static final int NOTIF_STATUS_NONE = 0;
    private static final int NOTIF_STATUS_ALL = 1;
    private static final int NOTIF_STATUS_PERSONALISED = 2;
    private int postNotificationStatus = NOTIF_STATUS_ALL;
    private RecyclerView reportsView;
    private UserReportAdapter reportAdapter;
    private RecyclerView rvProfilePlaylists;
    private List<PlaylistListItem> profilePlaylists;
    private ProgressDialog playlistOpenDialog;
    private boolean playlistOpening;
    private DBHelper dbHelper;
    private ImageView more_icon;
    private boolean isProfileUpdated = false;
    private boolean isFollowApiRunning = false;
    boolean isBioVisible = false;
    LinearLayout bioLayout,linkLayout;
    TextView txtBio;
    ImageView arrowIcon;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(OtherProfileUpdate event) {
        Timber.d("onMessageEvent: %s", event.id);
        getProfile(event.id, "");
        if (btnFollow != null) btnFollow.setEnabled(false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_others_profile);
        mContext = this;
        from = getIntent().getStringExtra(Constants.TAG_FROM);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        profileId = getIntent().getStringExtra(Constants.TAG_USER_ID);
        profileUserName = getIntent().getStringExtra(Constants.TAG_USER_NAME) == null ? "" : getIntent().getStringExtra(Constants.TAG_USER_NAME);

        Log.d(TAG, "onCreate11111111111111111: "+from);
        dbHelper = DBHelper.getInstance(this);
        chatId = GetSet.getUserId() + profileId;
        blockStatus = dbHelper.getBlockStatus(chatId);
        findViews();
        initView();
        if (getIntent().hasExtra(Constants.TAG_INTENT_DATA)) {
            String jsonData = getIntent().getStringExtra(Constants.TAG_INTENT_DATA);
            profile = new Gson().fromJson(jsonData, ProfileResponse.class);
            setProfileView(profile);
        }

        getProfile(profileId, profileUserName);

//        btnSettings.setOnClickListener(v -> {
//            Log.d("TAG", "Settings Clicked");
//            Toast.makeText(this, "Clicked!", Toast.LENGTH_SHORT).show();
//        });

    }

    private void findViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        appBarLayout = findViewById(R.id.appBarLay);
        contentLay = findViewById(R.id.contentLay);
        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);
        btnNotification = findViewById(R.id.btnNotification);
//        btnSettings = findViewById(R.id.btnSettings);
        more_icon = findViewById(R.id.more_icon);
        txtBio = findViewById(R.id.txtBio);
//        btnSettingsnew = findViewById(R.id.btnSettingsnew);
//        txtTitle = findViewById(R.id.txtTitle);
        profileImage = findViewById(R.id.profileImage);
        premiumImage = findViewById(R.id.premiumImage);
        nameLay = findViewById(R.id.nameLay);
        txtName = findViewById(R.id.txtName);
        genderImage = findViewById(R.id.genderImage);
        txtUserName = findViewById(R.id.txtUserName);
        userBio = findViewById(R.id.userBio);
        displayCountLay = findViewById(R.id.displayCountLay);
        heartLay = findViewById(R.id.heartLay);
        txtHeartCount = findViewById(R.id.txtHeartCount);
        divider = findViewById(R.id.divider_views);
        fansLay = findViewById(R.id.fansLay);
        txtFollowersCount = findViewById(R.id.txtFollowersCount);
        followingLay = findViewById(R.id.followingLay);
        txtFollowingsCount = findViewById(R.id.txtFollowingsCount);
        txtPostsCount = findViewById(R.id.txtPostsCount);
        profileMessageLay = findViewById(R.id.profileMessageLay);
        profileEditLay = findViewById(R.id.profileEditLay);
        editLay = findViewById(R.id.editLay);
        shareprofile = findViewById(R.id.shareprofile);
        btnFindFriends = findViewById(R.id.btnFindFriends);
        giftsLay = findViewById(R.id.giftsLay);
        coinsLay = findViewById(R.id.coinsLay);
        messageLay = findViewById(R.id.messageLay);
        followLay = findViewById(R.id.followLay);
        btnFollow = findViewById(R.id.btnFollow);
        bioLayout = findViewById(R.id.bioLayout);
        linkLayout = findViewById(R.id.linkLayout);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        rvProfilePlaylists = findViewById(R.id.rvProfilePlaylists);
        if (rvProfilePlaylists != null) {
            rvProfilePlaylists.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvProfilePlaylists.setNestedScrollingEnabled(false);
        }
        premiumLay = findViewById(R.id.premiumLay);
        renewalLay = findViewById(R.id.renewalLay);
        subscribeLay = findViewById(R.id.subscribeLay);
        btnSubscribe = findViewById(R.id.btnSubscribe);
        txtPrimeTitle = findViewById(R.id.txtPrimeTitle);
        txtPrice = findViewById(R.id.txtPrice);
        btnRenewal = findViewById(R.id.btnRenewal);
        progressBar = findViewById(R.id.progressBar);
        full_screen = findViewById(R.id.full_screen);
        fragment_container = findViewById(R.id.fragment_container);

        txtLink = findViewById(R.id.txtLink);
        downArrowLay = findViewById(R.id.downArrowLay);
        txtFollowBack = findViewById(R.id.txtFollowBack);
        arrowIcon = findViewById(R.id.arrowIcon);

    }

    public void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        SlidrInterface slidrInterface = Slidr.attach(this, config);
        profileMessageLay.setVisibility(View.VISIBLE);
        Log.d(TAG, "profileId: "+profileId);

        profileEditLay.setVisibility(View.GONE);
       // tabLayout.setVisibility(View.GONE);

        // Waiting for API Data so the Views are disabled
        fansLay.setEnabled(false);
        profileImage.setEnabled(false);
        premiumImage.setEnabled(false);
        fansLay.setEnabled(false);
        followingLay.setEnabled(false);
        btnFollow.setEnabled(false);
        messageLay.setEnabled(false);
        editLay.setVisibility(View.GONE);
        txtBio.setVisibility(View.VISIBLE);
        bioLayout.setVisibility(View.VISIBLE);
        btnFindFriends.setVisibility(View.GONE);
        shareprofile.setVisibility(View.GONE);
        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
           // btnNotification.setRotation(180);
        } else {
            btnBack.setRotation(0);
          //  btnNotification.setRotation(0);
        }
        btnNotification.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);

        pdLoading = new ProgressDialog(OthersProfileActivity.this, R.style.CameraAlertDialog);
        pdLoading.setCancelable(false);

        btnBack.setImageResource(R.drawable.back);
        btnBack.setVisibility(View.VISIBLE);
//        btnSettings.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.menu));
//        btnSettings.setVisibility(View.GONE);

        contentLay.setVisibility(View.GONE);
        appBarLayout.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);

        setupSwipeRefresh();

        profileImage.setOnClickListener(this);
        fansLay.setOnClickListener(this);
        followingLay.setOnClickListener(this);
        btnFollow.setOnClickListener(this);
        downArrowLay.setOnClickListener(this);
        followLay.setOnClickListener(this);
        txtFollowBack.setOnClickListener(this);
        btnBack.setOnClickListener(this);
        messageLay.setOnClickListener(this);
        btnShare.setOnClickListener(this);
        btnNotification.setOnClickListener(this);
//        btnSettings.setOnClickListener(this);
//        btnSettingsnew.setOnClickListener(this);
        if (editLay != null) editLay.setOnClickListener(this);
        if (shareprofile != null) shareprofile.setOnClickListener(this);
        if (btnFindFriends != null) btnFindFriends.setOnClickListener(this);
        more_icon.setOnClickListener(view -> {
            Log.d(TAG, "onClickyess12: ");
            App.preventMultipleClick(more_icon);
            if (isOwnProfile) {
                Intent settings = new Intent(OthersProfileActivity.this, SettingsActivity.class);
                settings.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(settings);
                return;
            }
            if (menuDialog != null && !menuDialog.isShowing()) {
                TextView txtReport = menuDialog.findViewById(R.id.txtReport);
                TextView txtBlock = menuDialog.findViewById(R.id.txtBlock);

                if (blockStatus != null) {
                    if (blockStatus.equals(Constants.TAG_FALSE))
                        txtBlock.setText(getString(R.string.block));
                    else txtBlock.setText(getString(R.string.unblock));
                }
                if (profile.getReport() == null) {
                } else if (profile.getReport())
                    txtReport.setText(getString(R.string.unreported));
                else txtReport.setText(getString(R.string.report_user));

                menuDialog.show();
            }
        });
    }


    @Override
    protected void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
        }
    }

    private void setupSwipeRefresh() {
        if (swipeRefreshLayout == null) return;
        swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.colorPrimary));
        swipeRefreshLayout.setOnRefreshListener(() -> getProfile(profileId, profileUserName));
        swipeRefreshLayout.setTabAnchor(tabLayout);
        // Above tabs → whole-page profile refresh.
        // On/below tabs → active tab's own SwipeRefresh refreshes that tab only.
        if (appBarLayout != null) {
            appBarLayout.addOnOffsetChangedListener((appBar, verticalOffset) ->
                    swipeRefreshLayout.setAppBarFullyExpanded(verticalOffset == 0));
        }
    }

    private void stopSwipeRefresh() {
        if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void getProfile(String getUserId, String userName) {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(getUserId);
          /*  if (!userName.equals("")){ request.setUser_name(userName);}
            else {request.setProfileId(getUserId);}*/
            Timber.d("getProfile params: %s", App.getGsonPrettyInstance().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    Log.d(TAG, "onResponsedelete_status_other: "+"delete_status");
                    stopSwipeRefresh();

                    if (response.isSuccessful()) {
                        profile = response.body();
                        if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                            delete_status = profile.getDeleted_status();
                            activate_status = profile.getActivate_status();
                            Log.d(TAG, "onResponsedelete_status_other: "+delete_status);

                            if (delete_status.equals("1")){
                                full_screen.setVisibility(View.GONE);
                                contentLay.setVisibility(View.GONE);
                                opendeleteDialog();
                            }
                            if (activate_status.equals("false")){
                                full_screen.setVisibility(View.GONE);
                                contentLay.setVisibility(View.GONE);
                                opendeactivateDialog();
                            }
                            if (profileId == null) {
                                profileId = profile.getUserId();
                            }
                            else if (profileId.equals(""))
                                profileId = profile.getUserId();
                            isOwnProfile = isOwnProfile(profile);
                            NUM_OF_TABS = isOwnProfile ? 5 : 2;
                            applyOwnProfileItems(isOwnProfile);
                            if (!isOwnProfile && !GetSet.getUserId().equals(profile.getUserId())) {
                                blockStatus = profile.getBlockedByMe();
                                chatId = GetSet.getUserId() + profileId;
                            }

                            initViewPager();
                            // Successful API: null playlists means none (don't keep stale chips)
                            if (profile.getPlaylists() == null) {
                                profile.setPlaylists(new java.util.ArrayList<>());
                            }
                            setProfileView(profile);
                            contentLay.setVisibility(View.VISIBLE);
                            appBarLayout.setVisibility(View.VISIBLE);
                            progressBar.setVisibility(View.GONE);
                            initReportDialog();
                            /*progressBar.setAlpha(0.0f);
                            contentLay.animate()
                                    .alpha(1.0f)
                                    .setListener(null);*/
                        }else if (profile.getStatus().equals(com.app.utils.Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            com.app.model.GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(OthersProfileActivity.this).clearDB();
                            Intent logout = new Intent(OthersProfileActivity.this, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                    }
                }

                @Override
                public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                    call.cancel();
                    stopSwipeRefresh();
                }
            });
        } else {
            stopSwipeRefresh();
        }
    }

    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(OthersProfileActivity.this);
        builder.setMessage(getString(R.string.notification_del_acc));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                finish();
            }
        });
       /* builder.setNegativeButton(getString(R.string.no_txt), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });*/
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setCancelable(false);
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    private void opendeactivateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(OthersProfileActivity.this);
        builder.setMessage(getString(R.string.deactive_admin));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                finish();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setCancelable(false);
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    private boolean isOwnProfile(ProfileResponse profileResponse) {
        if (profileResponse == null) return false;
        String responseUserId = profileResponse.getUserId();
        String responseProfileId = profileResponse.getProfileId();
        if (!TextUtils.isEmpty(responseUserId) && responseUserId.equals(responseProfileId)) {
            return true;
        }
        return !TextUtils.isEmpty(GetSet.getUserId()) && GetSet.getUserId().equals(responseUserId);
    }

    private void applyOwnProfileItems(boolean ownProfile) {
        if (profileMessageLay != null) {
            profileMessageLay.setVisibility(ownProfile ? View.GONE : View.VISIBLE);
        }
        if (editLay != null) {
            editLay.setVisibility(ownProfile ? View.VISIBLE : View.GONE);
        }
        if (shareprofile != null) {
            shareprofile.setVisibility(ownProfile ? View.VISIBLE : View.GONE);
        }
        if (btnFindFriends != null) {
            btnFindFriends.setVisibility(ownProfile ? View.VISIBLE : View.GONE);
        }
        if (profileEditLay != null) {
            profileEditLay.setVisibility(View.GONE);
        }
    }

    private void setProfileView(ProfileResponse profile) {

        if (!TextUtils.isEmpty(profile.getYoutubeLink())) {
            downArrowLay.setVisibility(View.VISIBLE);
            Log.d(TAG, "setProfileView22222: ");
            linkLayout.setVisibility(View.VISIBLE);
            txtLink.setText(profile.getYoutubeLink());
        }

        if (profile.getPremiumMember().equals(Constants.TAG_TRUE))
            premiumImage.setVisibility(View.VISIBLE);
        else
            premiumImage.setVisibility(View.GONE);


        txtName.setText(profile.getName());
//        if (GetSet.getUserId() == null || GetSet.getUserId().equals(profile.getUserId())) {
//            txtTitle.setText(mContext.getString(R.string.my_profile));
//        } else {
//            txtTitle.setText(profile.getName());
//        }
        if (TextUtils.isEmpty(profile.getBio())) {
            ExpandableSpannableHelper.setLinkedText(txtBio, "");
        } else {
            ExpandableSpannableHelper.setLinkedText(txtBio, profile.getBio());
        }
        if (txtUserName != null) {
            if (!TextUtils.isEmpty(profile.getUserName())) {
                String userName = profile.getUserName();
                if (!userName.startsWith("@")) {
                    userName = "@" + userName;
                }
                txtUserName.setText(userName);
                txtUserName.setVisibility(View.VISIBLE);
            } else {
                txtUserName.setVisibility(View.GONE);
            }
        }
        txtHeartCount.setText(profile.getLikes());


        //commented on NOv27
        /*if (LocaleManager.isRTL()) {
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            llp.setMargins(50, 0, 0, 0); // llp.setMargins(left, top, right, bottom);
            userBio.setLayoutParams(llp);
        }

        if (TextUtils.isEmpty(profile.getBio())) userBio.setVisibility(View.GONE);
        else {
            userBio.setText(profile.getBio());
            userBio.setVisibility(View.VISIBLE);
        }*/

        txtFollowersCount.setText(String.valueOf(profile.getFollowers() != null ? profile.getFollowers() : "0"));
        txtFollowingsCount.setText(String.valueOf(profile.getFollowings() != null ? profile.getFollowings() : "0"));
        if (txtPostsCount != null) {
            txtPostsCount.setText(String.valueOf(profile.getVideosCount() != null ? profile.getVideosCount() : 0));
        }
        if (profile.getGender() != null) {
            genderImage.setVisibility(View.VISIBLE);
            genderImage.setImageDrawable(profile.getGender().equals(Constants.TAG_MALE) ?
                    getResources().getDrawable(R.drawable.men) : getResources().getDrawable(R.drawable.women));
        } else {
            genderImage.setVisibility(View.INVISIBLE);
        }

//        txtOtherUserVCount.setText(String.valueOf(profile.getVideosCount() != null ? profile.getVideosCount() : "0"));
        setFollowStatus(profile.getFollow());
        syncPostNotificationStatusFromProfile();
        if (btnFollow != null) btnFollow.setEnabled(true);
        // Click event activated
        fansLay.setEnabled(true);
        profileImage.setEnabled(true);
        premiumImage.setEnabled(true);
        fansLay.setEnabled(true);
        followingLay.setEnabled(true);
        btnFollow.setEnabled(true);
        messageLay.setEnabled(true);

        Glide.with(getApplicationContext())
                .load(profile.getUserImage())
                .error(R.drawable.default_profile_image)
                .placeholder(R.drawable.default_profile_image)
                /*.addListener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable @org.jetbrains.annotations.Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        Log.e(TAG, "Profile Image: onLoadFailed: " + e.getMessage(), e);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        return false;
                    }
                })*/
                .into(profileImage);

        bindProfilePlaylists(profile.getPlaylists());
    }

    /** Horizontal playlists under tabs — from profile API "playlists". Only on My Videos tab. */
    private void bindProfilePlaylists(List<PlaylistListItem> playlists) {
        // null = incomplete payload — keep cached chips (avoid flicker / blank while API loads)
        if (playlists == null) {
            updateProfilePlaylistsVisibility();
            return;
        }
        profilePlaylists = playlists;
        if (rvProfilePlaylists == null) return;
        if (playlists.isEmpty()) {
            rvProfilePlaylists.setAdapter(null);
            updateProfilePlaylistsVisibility();
            return;
        }
        rvProfilePlaylists.setAdapter(new ProfilePlaylistsChipAdapter(
                playlists,
                this::onProfilePlaylistChipClicked,
                this::openAllPlaylists
        ));
        updateProfilePlaylistsVisibility();
    }

    private void updateProfilePlaylistsVisibility() {
        if (rvProfilePlaylists == null) return;
        boolean onMyVideos = viewPager != null && viewPager.getCurrentItem() == 0;
        boolean hasPlaylists = profilePlaylists != null && !profilePlaylists.isEmpty();
        rvProfilePlaylists.setVisibility(onMyVideos && hasPlaylists ? View.VISIBLE : View.GONE);
    }

    private void openAllPlaylists() {
        Intent intent = new Intent(this, PlaylistsListActivity.class);
        if (!TextUtils.isEmpty(profileId)) {
            intent.putExtra(PlaylistsListActivity.EXTRA_PROFILE_USER_ID, profileId);
        }
        startActivity(intent);
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    private void onProfilePlaylistChipClicked(PlaylistListItem item) {
        if (item == null || TextUtils.isEmpty(item.getPlaylistId())) return;
        int count = item.getVideoCount() != null ? item.getVideoCount() : 0;
        if (count <= 0) {
            Toast.makeText(this, R.string.no_videos_found, Toast.LENGTH_SHORT).show();
            return;
        }
        openPlaylistInMultipleVideo(item.getPlaylistId(),
                item.getName() != null ? item.getName() : "");
    }

    private void openPlaylistInMultipleVideo(String playlistId, String playlistName) {
        if (playlistOpening) return;
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show();
            return;
        }
        String ownerId = !TextUtils.isEmpty(profileId) ? profileId : GetSet.getUserId();
        if (TextUtils.isEmpty(ownerId) || apiInterface == null) {
            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            return;
        }
        playlistOpening = true;
        if (playlistOpenDialog == null) {
            playlistOpenDialog = new ProgressDialog(this);
            playlistOpenDialog.setMessage(getString(R.string.msg_please_wait));
            playlistOpenDialog.setCancelable(false);
        }
        playlistOpenDialog.show();

        apiInterface.getPlaylistDetailVideos(new GetPlaylistDetailRequest(ownerId, playlistId, 0, 30))
                .enqueue(new Callback<GetPlaylistDetailResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<GetPlaylistDetailResponse> call,
                                           @NotNull Response<GetPlaylistDetailResponse> response) {
                        playlistOpening = false;
                        if (playlistOpenDialog != null) playlistOpenDialog.dismiss();
                        GetPlaylistDetailResponse body = response.body();
                        PlaylistDetailVideo first = (body != null && body.getResult() != null
                                && !body.getResult().isEmpty()) ? body.getResult().get(0) : null;
                        String videoId = first != null ? first.getVideoId() : null;
                        if (response.isSuccessful()
                                && body != null
                                && Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())
                                && !TextUtils.isEmpty(videoId)) {
                            String name = !TextUtils.isEmpty(body.getName()) ? body.getName() : playlistName;
                            int count = body.getCount() != null ? body.getCount()
                                    : (body.getResult() != null ? body.getResult().size() : 0);
                            Intent intent = new Intent(OthersProfileActivity.this, MultipleVideoActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            // Playlist open only → myvideos for getallvideos (not other_profile)
                            intent.putExtra(Constants.TAG_TYPE, Constants.TAG_MYVIDEOS);
                            intent.putExtra(Constants.TAG_TAGID, ownerId);
                            intent.putExtra(Constants.TAG_VIDEO_ID, videoId);
                            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, first.getThumbnail());
                            intent.putExtra(Constants.TAG_POSITION, 1);
                            intent.putExtra(Constants.TAG_PLAYLIST_ID, playlistId);
                            intent.putExtra(Constants.TAG_PLAYLIST_NAME, name);
                            intent.putExtra(Constants.TAG_PLAYLIST_COUNT, count);
                            startActivity(intent);
                            overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                        } else {
                            Toast.makeText(OthersProfileActivity.this,
                                    body != null && !TextUtils.isEmpty(body.getMessage())
                                            ? body.getMessage()
                                            : getString(R.string.something_went_wrong),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NotNull Call<GetPlaylistDetailResponse> call, @NotNull Throwable t) {
                        playlistOpening = false;
                        if (playlistOpenDialog != null) playlistOpenDialog.dismiss();
                        Toast.makeText(OthersProfileActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /*private void initViewPager() {
        if (pagerAdapter != null) {
            pagerAdapter.resetViewPager();
        }
        pagerAdapter = new HomePagerAdapter(OthersProfileActivity.this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(1);
        viewPager.setCurrentItem(0);
    }*/

    private void initViewPager() {

        // Create / reset adapter
        if (pagerAdapter != null) {
            pagerAdapter.resetViewPager();
        }
        pagerAdapter = new HomePagerAdapter(OthersProfileActivity.this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(NUM_OF_TABS);
        viewPager.setCurrentItem(0, false);

        // Attach TabLayout and set icons (icon-only tabs)
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (isOwnProfile) {
                switch (position) {
                    case 0:
                        tab.setIcon(R.drawable.calc);
                        break;
                    case 1:
                        tab.setIcon(R.drawable.img_1_private_unselected);
                        break;
                    case 2:
                        tab.setIcon(R.drawable.img_1_repost_unselected);
                        break;
                    case 3:
                        tab.setIcon(R.drawable.img_1_bookmark_unselected);
                        break;
                    case 4:
                        tab.setIcon(R.drawable.heart_inactive);
                        break;
                }
            } else {
                switch (position) {
                    case 0:
                        tab.setIcon(R.drawable.calc); // same calendar icon as NewProfileFragment
                        break;
                    case 1:
                        tab.setIcon(R.drawable.img_1_repost_unselected);
                        break;
                }
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateProfilePlaylistsVisibility();
            }
        });
        updateProfilePlaylistsVisibility();
    }

    private void initReportDialog() {
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_profile, null);
        menuDialog = new BottomSheetDialog(this, R.style.SimpleBottomDialog); // Style here
        menuDialog.setContentView(sheetView);
        BottomSheetBehavior<View> mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
        int maxHeight = (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
        mBehavior.setPeekHeight(maxHeight);
        sheetView.requestLayout();
        menuDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        menuDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });
        TextView txtBlock = sheetView.findViewById(R.id.txtBlock);
        TextView txtReport = sheetView.findViewById(R.id.txtReport);
        TextView shareprofile = sheetView.findViewById(R.id.shareprofile);

        if (profile.getReport() == null) {
        } else if (profile.getReport())
            txtReport.setText(getString(R.string.unreported));
        else txtReport.setText(getString(R.string.report_user));

        if (blockStatus != null) {
            if (blockStatus.equals(Constants.TAG_FALSE))
                txtBlock.setText(getString(R.string.block));
            else txtBlock.setText(getString(R.string.unblock));
        }

        shareprofile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openDefaultShareSheet(profile);
            }
        });

        txtBlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                JSONObject json = new JSONObject();
                try {
                    json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
                    json.put(Constants.TAG_RECEIVER_ID, profileId);
                    json.put(Constants.TAG_BLOCKED, true);
                    Logging.i(TAG, "blockUser: " + json);
                    AppWebSocket.getInstance(OthersProfileActivity.this).send(json.toString());
                    blockUnBlockUser(profileId);
                    if (dbHelper.isChatIdExists(chatId)) {
                        dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_TRUE);
                        dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                        dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                    } else {
                        dbHelper.insertBlockStatus(chatId, profileId, profileUserName, profile.getUserImage(), Constants.TAG_TRUE);
                        if (dbHelper.isChatIdExists(chatId)) {
                            dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                            dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                        }
                    }
                    EventBus.getDefault().postSticky(profileId);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        txtReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                 //unreported - Undo Report
                if (txtReport.getText().toString().equals(getString(R.string.unreported)))
                    reportUser(profileId, "", "");
                else openReportDialog();
            }
        });
    }
    /** Share button only — system share sheet. Do not use from profileImage click. */
    private void openDefaultShareSheet(ProfileResponse profile) {
        if (profile == null) return;
        String profileLink = profile.getShare_profile_link();
        if (TextUtils.isEmpty(profileLink)) return;

        String name = !TextUtils.isEmpty(profile.getName()) ? profile.getName() : GetSet.getName();
        String image = !TextUtils.isEmpty(profile.getUserImage()) ? profile.getUserImage() : GetSet.getUserImage();
        String title = AppUtils.sharePreviewTitle(this, name);
        Log.d(TAG, "openDefaultShareSheet link: " + profileLink);
        AppUtils.sharePhoto(this, image, title, profileLink, getString(R.string.share_link));
    }

    /** Used by profile image flow — leave as-is. */
    private void shareMyProfile(ProfileResponse profile) {
        if (profile == null) return;
        String profileLink = profile.getShare_profile_link();
        if (TextUtils.isEmpty(profileLink)) return;

        String name = !TextUtils.isEmpty(profile.getName()) ? profile.getName() : GetSet.getName();
        String image = !TextUtils.isEmpty(profile.getUserImage()) ? profile.getUserImage() : GetSet.getUserImage();
        String title = AppUtils.sharePreviewTitle(this, name);
        Log.d(TAG, "shareMyProfilelinkkk: "+profileLink);
        Intent intent = new Intent(this, ImageViewActivity.class);
        intent.putExtra(Constants.TAG_FROM, Constants.TAG_SHARE);
        intent.putExtra(Constants.TAG_USER_IMAGE, image);
        intent.putExtra(Constants.TAG_LINK, profileLink);
        intent.putExtra(Constants.TAG_NAME, name);
        intent.putExtra(Constants.TAG_TITLE, title);
        startActivity(intent);
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    private void blockUnBlockUser(String partnerId) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put(Constants.TAG_BLOCK_USER_ID, partnerId);
            if (LocaleManager.isRTL()) {
                requestMap.put(Constants.TAG_LANGUAGE_CODE, "ar");
            }else{
                requestMap.put(Constants.TAG_LANGUAGE_CODE, "en");
            }
            Call<HashMap<String, String>> call = apiInterface.blockUser(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        menuDialog.dismiss();
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            /*if (blockStatus.equals(Constants.TAG_FALSE))
                                blockStatus = Constants.TAG_TRUE;
                            else blockStatus = Constants.TAG_FALSE;

*/
                            if (responseMap.get(Constants.TAG_BLOCK_STATUS).equals("1")) {
                                blockStatus = Constants.TAG_TRUE;
                                App.makeToast(getString(R.string.user_blocked_successfully));
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, "true");
                                } else {
                                    dbHelper.insertBlockStatus(chatId, profileId, profileUserName, profile.getUserImage(), Constants.TAG_TRUE);
                                }
                            } else {
                                blockStatus = Constants.TAG_FALSE;
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_FALSE);
                                } else {
                                    dbHelper.insertBlockStatus(chatId, profileId, profileUserName, profile.getUserImage(), Constants.TAG_TRUE);
                                }

                                App.makeToast(getString(R.string.unblocked_successfully));
                            }
                            //    Log.i(TAG, "onResponse: " + responseMap);
                            isProfileUpdated = true;
                            App.makeToast(responseMap.get(Constants.TAG_MESSAGE));
                        }
                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    call.cancel();
                    t.printStackTrace();
                }
            });
        }
    }

    private void openReportDialog() {
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_user_report, null);
        reportDialog = new BottomSheetDialog(this, R.style.VideoCommentNewDialog); // Style here
        reportDialog.setContentView(sheetView);
        BottomSheetBehavior mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
        int maxHeight = (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
        mBehavior.setPeekHeight(maxHeight);
        sheetView.requestLayout();
        reportsView = sheetView.findViewById(R.id.reportView);
        reportDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {

            }
        });

        loadReports();
    }

    private void loadReports() {
        reportAdapter = new UserReportAdapter(mContext, AdminData.userReportList, profileId, new ApiCallback() {
            @Override
            public void onResponse(Object apiResponse) {
                if (apiResponse instanceof ReportResponse) {
                    ReportResponse reportResponse = (ReportResponse) apiResponse;
                    Toast.makeText(mContext, reportResponse.getMessage(), Toast.LENGTH_SHORT).show();

                    if (reportDialog != null && reportDialog.isShowing()) {
                        reportDialog.dismiss();
                    }

                    CommonApi.getProfile(profileId, new ApiCallback() {
                        @Override
                        public void onResponse(Object profileApiResponse) {
                            if (profileApiResponse instanceof ProfileResponse) {
                                Log.e(TAG,"After report profile response" + App.getGsonPrettyInstance().toJson(profileApiResponse));
                                    profile.setReport(((ProfileResponse) profileApiResponse).getReport());

                                    // update txtReport text if menuDialog exists
                                    if (menuDialog != null) {
                                        TextView txtReport = menuDialog.findViewById(R.id.txtReport);
                                        if (txtReport != null) {
                                            if (profile.getReport()) {
                                                txtReport.setText(getString(R.string.unreported)); // Undo Report
                                            } else {
                                                txtReport.setText(getString(R.string.report_user));
                                            }
                                        }
                                    }

                                    // close dialogs
                                    if (menuDialog != null && menuDialog.isShowing()) {
                                        menuDialog.dismiss();
                                    }
                                    if (reportDialog != null && reportDialog.isShowing()) {
                                        reportDialog.dismiss();
                                    }
                                }
                        }

                        @Override
                        public void onFailure(Throwable t) {

                        }
                    });

                }
            }

            @Override
            public void onFailure(Throwable t) {
                if (reportDialog != null && reportDialog.isShowing()) {
                    reportDialog.dismiss();
                }
                Toast.makeText(mContext, t.getMessage(), Toast.LENGTH_SHORT).show();

            }
        });
        reportsView.setLayoutManager(new LinearLayoutManager(mContext));
        reportsView.setAdapter(reportAdapter);
        reportAdapter.notifyDataSetChanged();
        reportDialog.show();
    }

    @Override
    public void onResponse(Object apiResponse) {
        if (menuDialog != null && menuDialog.isShowing())
            menuDialog.cancel();
        Response<ReportResponse> response = (Response<ReportResponse>) apiResponse;
        if (response.isSuccessful()) {
            ReportResponse responseMap = response.body();
            if (responseMap.getStatus().equals(Constants.TAG_TRUE)) {
                profile.setReport(!profile.getReport());
                Toast.makeText(mContext, responseMap.getMessage(), Toast.LENGTH_LONG).show();
                Log.d(TAG, "onResponse_Message: "+responseMap.getMessage());
            }
        }
    }

    @Override
    public void onFailure(Throwable t) {
        if (menuDialog != null && menuDialog.isShowing())
            menuDialog.cancel();
    }

    private void reportUser(String partnerId, String title, String reprotId) {
        if (NetworkReceiver.isConnected()) {
            CommonApi.reportUser(partnerId, title, reprotId, new ApiCallback() {
                @Override
                public void onResponse(Object apiResponse) {
                    if (menuDialog != null && menuDialog.isShowing())
                        menuDialog.cancel();

                    ReportResponse responseMap = (ReportResponse) apiResponse; // correct cast
                    Log.d(TAG, "onResponse_response: " + new Gson().toJson(responseMap));

                    CommonApi.getProfile(profileId, new ApiCallback() {
                        @Override
                        public void onResponse(Object profileApiResponse) {
                            if (profileApiResponse instanceof ProfileResponse) {
                                Log.e(TAG,"After report profile response" + App.getGsonPrettyInstance().toJson(profileApiResponse));
                                if (responseMap.getStatus().equals(Constants.TAG_TRUE)) {
                                    profile.setReport(((ProfileResponse) profileApiResponse).getReport());
                                    Toast.makeText(mContext, responseMap.getMessage(), Toast.LENGTH_LONG).show();
                                    Log.d(TAG, "onResponse_getMessage: " + responseMap.getMessage());

                                    // update txtReport text if menuDialog exists
                                    if (menuDialog != null) {
                                        TextView txtReport = menuDialog.findViewById(R.id.txtReport);
                                        if (txtReport != null) {
                                            if (profile.getReport()) {
                                                txtReport.setText(getString(R.string.unreported)); // Undo Report
                                            } else {
                                                txtReport.setText(getString(R.string.report_user));
                                            }
                                        }
                                    }

                                    // close dialogs
                                    if (menuDialog != null && menuDialog.isShowing()) {
                                        menuDialog.dismiss();
                                    }
                                    if (reportDialog != null && reportDialog.isShowing()) {
                                        reportDialog.dismiss();
                                    }
                                }

                            }
                        }

                        @Override
                        public void onFailure(Throwable t) {

                        }
                    });

                }

                @Override
                public void onFailure(Throwable t) {
                    t.printStackTrace();
                }
            });
        }
    }

    private boolean isFollowingUser() {
        if (profile == null || profile.getFollow() == null) {
            return false;
        }
        String follow = profile.getFollow();
        return follow.equalsIgnoreCase(Constants.TAG_TRUE)
                || follow.equalsIgnoreCase(Constants.TAG_FOLLOW_USER);
    }

    private void followUnFollowUser() {
        if (isFollowApiRunning || profile == null || GetSet.getUserId() == null) {
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(getApplicationContext(), getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        isFollowApiRunning = true;
        progressBar.setVisibility(View.VISIBLE);
        FollowRequest followRequest = new FollowRequest();
        if (profileId != null) followRequest.setUserId(profileId);
        else followRequest.setUser_name(profileUserName);
        followRequest.setFollowerId(GetSet.getUserId());

        if (isFollowingUser())
            followRequest.setType(Constants.TAG_UNFOLLOW_USER);
        else
            followRequest.setType(Constants.TAG_FOLLOW_USER);

        Call<Map<String, String>> call = apiInterface.followUser(followRequest);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                isFollowApiRunning = false;
                progressBar.setVisibility(View.GONE);
                Map<String, String> followResponse = response.body();
                if (response.isSuccessful() && followResponse != null
                        && Constants.TAG_TRUE.equals(followResponse.get(Constants.TAG_STATUS))) {
                    isProfileUpdated = true;
                    txtFollowersCount.startAnimation(AnimationUtils.loadAnimation(getBaseContext(), R.anim.anim_zoom_in));
                    Integer getCount = com.app.model.ApiCounts.numberOrNull(txtFollowersCount.getText().toString().replace("-", "0").trim());
                    String message = followResponse.get(Constants.TAG_MESSAGE);
                    boolean followed = Constants.TAG_FOLLOW_USER.equals(followRequest.getType())
                            || (message != null && message.toLowerCase().contains("followed successfully")
                            && !message.toLowerCase().contains("unfollowed"));
                    boolean unfollowed = Constants.TAG_UNFOLLOW_USER.equals(followRequest.getType())
                            || (message != null && message.toLowerCase().contains("unfollowed"));

                    if (followed && !unfollowed) {
                        if (getCount != null) {
                            txtFollowersCount.setText(String.valueOf(getCount + 1));
                        }
                        profile.setFollow(Constants.TAG_TRUE);
                    } else if (unfollowed) {
                        if (getCount != null && getCount != 0) {
                            txtFollowersCount.setText(String.valueOf(getCount - 1));
                        } else if (getCount != null) {
                            txtFollowersCount.setText("0");
                        }
                        profile.setFollow(Constants.TAG_FALSE);
                    }
                    if (isFollowingUser()) {
                        EventBus.getDefault().post(new ForYouFollowFollowing(false, profileId));
                        EventBus.getDefault().post(new FollowingFollowFollowing(false, profileId));
                    } else {
                        EventBus.getDefault().post(new ForYouFollowFollowing(true, profileId));
                        EventBus.getDefault().post(new FollowingFollowFollowing(true, profileId));
                    }
                    setFollowStatus(profile.getFollow());

                    EventBus.getDefault().post(new OtherProfileToForYouProfile(profileId));
                    EventBus.getDefault().post(new OtherProfileToFollowingProfile(profileId));
                    txtFollowersCount.startAnimation(AnimationUtils.loadAnimation(OthersProfileActivity.this, R.anim.anim_zoom_out));
                }
            }

            @Override
            public void onFailure
                    (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                isFollowApiRunning = false;
                progressBar.setVisibility(View.GONE);
                call.cancel();
            }
        });
    }

    private void setFollowStatus(String follow) {
        if (follow != null) {
            if (follow.equals(Constants.TAG_TRUE)) {
                if(profileId.equalsIgnoreCase("676518e390396c9189355004")){
                    followLay.setVisibility(View.GONE);
                }
                followLay.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_secondary_outline));
                btnFollow.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.added));
                txtFollowBack.setText(getString(R.string.followings));
            } else {
                if(profileId.equalsIgnoreCase("676518e390396c9189355004")){
                    followLay.setVisibility(View.GONE);
                }
                followLay.setBackground(ContextCompat.getDrawable(mContext, R.drawable.follow_round_corner));
                btnFollow.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.add_friend));
                txtFollowBack.setText(getString(R.string.follow_new));
            }
        }
    }

    /** Bell: not following → follow sheet; already following → notification settings. */
    private void openProfileNotificationFlow() {
        if (profile == null) {
            return;
        }
        if (isFollowingUser()) {
            showNotificationSettingsSheet();
        } else {
            showFollowForNotificationsSheet();
        }
    }

    private String getDisplayProfileName() {
        if (profile == null) return "";
        if (!TextUtils.isEmpty(profile.getName())) return profile.getName();
        if (!TextUtils.isEmpty(profile.getUserName())) return profile.getUserName();
        return "";
    }

    private void showFollowForNotificationsSheet() {
        if (profile == null) return;
        if (followForNotifDialog != null && followForNotifDialog.isShowing()) {
            followForNotifDialog.dismiss();
        }
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_follow_for_notifications, null);
        followForNotifDialog = new BottomSheetDialog(this, R.style.ProfileNotifBottomDialog);
        followForNotifDialog.setContentView(sheetView);
        View followSheetContainer = followForNotifDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (followSheetContainer != null) {
            followSheetContainer.setBackgroundResource(android.R.color.transparent);
        }

        String name = getDisplayProfileName();
        TextView txtSheetName = sheetView.findViewById(R.id.txtSheetName);
        TextView txtPrompt = sheetView.findViewById(R.id.txtFollowNotifPrompt);
        ShapeableImageView imgProfile = sheetView.findViewById(R.id.imgFollowNotifProfile);
        View btnClose = sheetView.findViewById(R.id.btnCloseFollowNotif);
        View btnSheetFollow = sheetView.findViewById(R.id.btnSheetFollow);

        txtSheetName.setText(name);
        txtPrompt.setText(getString(R.string.follow_to_set_up_notifications, name));
        Glide.with(this)
                .load(profile.getUserImage())
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(imgProfile);

        btnClose.setOnClickListener(v -> followForNotifDialog.dismiss());
        btnSheetFollow.setOnClickListener(v -> {
            App.preventMultipleClick(btnSheetFollow);
            followUserThenOpenNotificationSettings();
        });

        followForNotifDialog.show();
    }

    private void syncPostNotificationStatusFromProfile() {
        if (profile == null) {
            postNotificationStatus = NOTIF_STATUS_ALL;
            return;
        }
        postNotificationStatus = profile.getPostNotificationSettingsStatusInt();
    }

    private void showNotificationSettingsSheet() {
        if (profile == null) return;
        if (notificationSettingsDialog != null && notificationSettingsDialog.isShowing()) {
            notificationSettingsDialog.dismiss();
        }
        if (followForNotifDialog != null && followForNotifDialog.isShowing()) {
            followForNotifDialog.dismiss();
        }

        // Restore previous selection from /api/accounts/profile
        syncPostNotificationStatusFromProfile();

        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_notification_settings, null);
        notificationSettingsDialog = new BottomSheetDialog(this, R.style.ProfileNotifBottomDialog);
        notificationSettingsDialog.setContentView(sheetView);
        View settingsSheetContainer = notificationSettingsDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (settingsSheetContainer != null) {
            settingsSheetContainer.setBackgroundResource(android.R.color.transparent);
        }

        String name = getDisplayProfileName();
        TextView txtPostsLabel = sheetView.findViewById(R.id.txtPostsLabel);
        View btnClose = sheetView.findViewById(R.id.btnCloseNotifSettings);
        View rowAll = sheetView.findViewById(R.id.rowNotifAll);
        View rowPersonalised = sheetView.findViewById(R.id.rowNotifPersonalised);
        View rowNone = sheetView.findViewById(R.id.rowNotifNone);
        android.widget.RadioButton radioAll = sheetView.findViewById(R.id.radioNotifAll);
        android.widget.RadioButton radioPersonalised = sheetView.findViewById(R.id.radioNotifPersonalised);
        android.widget.RadioButton radioNone = sheetView.findViewById(R.id.radioNotifNone);

        txtPostsLabel.setText(getString(R.string.users_posts, name));
        applyNotifRadioUi(radioAll, radioPersonalised, radioNone, postNotificationStatus);

        btnClose.setOnClickListener(v -> notificationSettingsDialog.dismiss());

        // Radios are display-only; row click drives API.
        // All → status 1, Personalised → status 2, None → status 0
        bindNotificationOptionRow(rowAll, radioAll, NOTIF_STATUS_ALL,
                radioAll, radioPersonalised, radioNone);
        bindNotificationOptionRow(rowPersonalised, radioPersonalised, NOTIF_STATUS_PERSONALISED,
                radioAll, radioPersonalised, radioNone);
        bindNotificationOptionRow(rowNone, radioNone, NOTIF_STATUS_NONE,
                radioAll, radioPersonalised, radioNone);

        notificationSettingsDialog.show();
    }

    /**
     * Row click updates UI and calls notificationsettings with:
     * All=1, Personalised=2, None=0.
     */
    private void bindNotificationOptionRow(View row,
                                           android.widget.RadioButton radio,
                                           final int status,
                                           android.widget.RadioButton radioAll,
                                           android.widget.RadioButton radioPersonalised,
                                           android.widget.RadioButton radioNone) {
        if (row == null) return;

        if (radio != null) {
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setFocusableInTouchMode(false);
            radio.setOnClickListener(null);
            radio.setOnTouchListener((v, event) -> {
                if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                    row.performClick();
                }
                return true;
            });
        }

        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> {
            applyNotifRadioUi(radioAll, radioPersonalised, radioNone, status);
            updateNotificationSettings(status);
        });
    }

    private void applyNotifRadioUi(android.widget.RadioButton radioAll,
                                   android.widget.RadioButton radioPersonalised,
                                   android.widget.RadioButton radioNone,
                                   int status) {
        if (radioAll != null) radioAll.setChecked(status == NOTIF_STATUS_ALL);
        if (radioPersonalised != null) radioPersonalised.setChecked(status == NOTIF_STATUS_PERSONALISED);
        if (radioNone != null) radioNone.setChecked(status == NOTIF_STATUS_NONE);
    }

    private void restoreNotifRadioUi(int status) {
        if (notificationSettingsDialog == null || !notificationSettingsDialog.isShowing()) return;
        applyNotifRadioUi(
                notificationSettingsDialog.findViewById(R.id.radioNotifAll),
                notificationSettingsDialog.findViewById(R.id.radioNotifPersonalised),
                notificationSettingsDialog.findViewById(R.id.radioNotifNone),
                status
        );
    }

    /** Follow only (from first sheet), then open notification settings on success. */
    private void followUserThenOpenNotificationSettings() {
        if (isFollowApiRunning || profile == null || GetSet.getUserId() == null) {
            return;
        }
        if (isFollowingUser()) {
            showNotificationSettingsSheet();
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(getApplicationContext(), getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        isFollowApiRunning = true;
        progressBar.setVisibility(View.VISIBLE);
        FollowRequest followRequest = new FollowRequest();
        if (profileId != null) followRequest.setUserId(profileId);
        else followRequest.setUser_name(profileUserName);
        followRequest.setFollowerId(GetSet.getUserId());
        followRequest.setType(Constants.TAG_FOLLOW_USER);

        Call<Map<String, String>> call = apiInterface.followUser(followRequest);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                isFollowApiRunning = false;
                progressBar.setVisibility(View.GONE);
                Map<String, String> followResponse = response.body();
                if (response.isSuccessful() && followResponse != null
                        && Constants.TAG_TRUE.equals(followResponse.get(Constants.TAG_STATUS))) {
                    isProfileUpdated = true;
                    Integer getCount = com.app.model.ApiCounts.numberOrNull(
                            txtFollowersCount.getText().toString().replace("-", "0").trim());
                    if (getCount != null) {
                        txtFollowersCount.setText(String.valueOf(getCount + 1));
                    }
                    profile.setFollow(Constants.TAG_TRUE);
                    setFollowStatus(profile.getFollow());
                    EventBus.getDefault().post(new ForYouFollowFollowing(false, profileId));
                    EventBus.getDefault().post(new FollowingFollowFollowing(false, profileId));
                    EventBus.getDefault().post(new OtherProfileToForYouProfile(profileId));
                    EventBus.getDefault().post(new OtherProfileToFollowingProfile(profileId));
                    showNotificationSettingsSheet();
                } else {
                    Toasty.error(getApplicationContext(), getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                isFollowApiRunning = false;
                progressBar.setVisibility(View.GONE);
                call.cancel();
                Toasty.error(getApplicationContext(), getString(R.string.something_went_wrong), Toasty.LENGTH_SHORT).show();
            }
        });
    }

    private void updateNotificationSettings(int status) {
        if (profile == null || GetSet.getUserId() == null || TextUtils.isEmpty(profileId)) {
            Timber.e("updateNotificationSettings skipped: profile/user/profileId missing");
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toasty.error(getApplicationContext(), getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            return;
        }

        final int previousStatus = postNotificationStatus;
        postNotificationStatus = status;

        // user_id = logged-in user, follower_id = profile user being viewed
        NotificationSettingsRequest request = new NotificationSettingsRequest(
                GetSet.getUserId(),
                profileId,
                "post",
                status
        );
        Timber.d("updateNotificationSettings user_id=%s follower_id=%s status=%s",
                GetSet.getUserId(), profileId, status);

        Call<CommonResponse> call = apiInterface.updateNotificationSettings(request);
        call.enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(@NotNull Call<CommonResponse> call,
                                   @NotNull Response<CommonResponse> response) {
                CommonResponse body = response.body();
                boolean ok = response.isSuccessful()
                        && (body == null
                        || body.getStatus() == null
                        || Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())
                        || "1".equals(body.getStatus()));
                if (ok) {
                    postNotificationStatus = status;
                    if (profile != null) {
                        profile.setPostNottificationSettingsStatus(String.valueOf(status));
                    }
                    if (notificationSettingsDialog != null && notificationSettingsDialog.isShowing()) {
                        notificationSettingsDialog.dismiss();
                    }
                    getProfile(profileId, profileUserName);
                } else {
                    postNotificationStatus = previousStatus;
                    restoreNotifRadioUi(previousStatus);
                }
            }

            @Override
            public void onFailure(@NotNull Call<CommonResponse> call, @NotNull Throwable t) {
                postNotificationStatus = previousStatus;
                restoreNotifRadioUi(previousStatus);
                call.cancel();
                Timber.e(t, "updateNotificationSettings failed status=%s", status);
            }
        });
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.downArrowLay:{
                isBioVisible = !isBioVisible;

                if (isBioVisible) {
                    bioLayout.setVisibility(View.VISIBLE);
                    arrowIcon.setImageResource(R.drawable.arrow_d);
                } else {
                    bioLayout.setVisibility(View.GONE);
                    arrowIcon.setImageResource(R.drawable.arrow_u);
                }
            }
            break;
            case R.id.fansLay: {
                App.preventMultipleClick(fansLay);
                if (blockStatus == null || blockStatus.equals(Constants.TAG_FALSE)) {
                    Intent followersIntent = new Intent(OthersProfileActivity.this, FollowersActivity.class);
                    followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
                    followersIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                    followersIntent.putExtra(Constants.TAG_FOLLOWERS_COUNT, String.valueOf(profile.getFollowers()));
                    followersIntent.putExtra(Constants.TAG_FOLLOWING_COUNT, String.valueOf(profile.getFollowings()));
                    followersIntent.putExtra(Constants.TAG_USER_NAME, profile.getUserName());
                    startActivity(followersIntent);
                } else {
                    App.makeToast(mContext.getString(R.string.unblock_description));
                }
            }
            break;
            case R.id.followingLay:
                App.preventMultipleClick(followingLay);
                Log.d(TAG, "onClick_blockStatus: "+blockStatus);
                if (blockStatus == null || blockStatus.equals(Constants.TAG_FALSE)) {
                    Intent followingsIntent = new Intent(OthersProfileActivity.this, FollowersActivity.class);
                    followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
                    followingsIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                    followingsIntent.putExtra(Constants.TAG_FOLLOWERS_COUNT, String.valueOf(profile.getFollowers()));
                    followingsIntent.putExtra(Constants.TAG_FOLLOWING_COUNT, String.valueOf(profile.getFollowings()));
                    followingsIntent.putExtra(Constants.TAG_USER_NAME, profile.getUserName());
                    startActivity(followingsIntent);
                } else {
                    App.makeToast(mContext.getString(R.string.unblock_description));
                }
                break;
            case R.id.followLay:
            case R.id.txtFollowBack:
            case R.id.btnFollow:
                App.preventMultipleClick(followLay);
                App.preventMultipleClick(txtFollowBack);
                if (blockStatus == null || blockStatus.equals(Constants.TAG_FALSE)) {
                    followUnFollowUser();
                } else {
                    App.makeToast(mContext.getString(R.string.unblock_description));
                }
                break;

            case R.id.editLay: {
                App.preventMultipleClick(editLay);
                Intent profileIntent = new Intent(OthersProfileActivity.this, NewEditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profile);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                break;
            }
            case R.id.shareprofile:
                App.preventMultipleClick(shareprofile);
                openDefaultShareSheet(profile);
                break;
            case R.id.btnFindFriends: {
                Intent friendsIntent = new Intent(OthersProfileActivity.this, SearchUserActivity.class);
                friendsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(friendsIntent);
                break;
            }
            case R.id.btnBack:
                App.preventMultipleClick(btnBack);
                onBackPressed();
                break;
            case R.id.btnShare:
                App.preventMultipleClick(btnShare);
                openDefaultShareSheet(profile);
                break;
            case R.id.btnNotification:
                App.preventMultipleClick(btnNotification);
                openProfileNotificationFlow();
                break;
//            case R.id.btnSettings:
////            case R.id.btnSettingsnew:
//            {
//                Log.d(TAG, "onClickyess: ");
//                App.preventMultipleClick(btnSettings);
//                if (menuDialog != null && !menuDialog.isShowing()) {
//                    TextView txtReport = menuDialog.findViewById(R.id.txtReport);
//                    TextView txtBlock = menuDialog.findViewById(R.id.txtBlock);
//
//                    if (blockStatus != null) {
//                        if (blockStatus.equals(Constants.TAG_FALSE))
//                            txtBlock.setText(getString(R.string.block));
//                        else txtBlock.setText(getString(R.string.unblock));
//                    }
//                    if (profile.getReport() == null) {
//                    } else if (profile.getReport())
//                        txtReport.setText(getString(R.string.unreported));
//                    else txtReport.setText(getString(R.string.report_user));
//
//                    menuDialog.show();
//                }
//            }
//            break;
            case R.id.messageLay:
                Log.d(TAG, "onClickyesas: ");
                App.preventMultipleClick(messageLay);
                if (Constants.Login_method.equals("skip")){
                    GetSet.reset();
                    SharedPref.clearAll();
                    DBHelper.getInstance(OthersProfileActivity.this).clearDB();
                    Intent logout = new Intent(OthersProfileActivity.this, LoginActivity.class);
                    logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(logout);
                }else {
                    if (blockStatus.equals(Constants.TAG_FALSE)) {
                        messageCheck();
                    } else {
                        App.makeToast(mContext.getString(R.string.unblock_description));
                    }
                }
                break;
            case R.id.profileImage:
                App.preventMultipleClick(profileImage);
                shareMyProfile(profile);
                /*if (blockStatus == null ||blockStatus.equals(Constants.TAG_FALSE)) {
                    Intent singleImage = new Intent(OthersProfileActivity.this, SingleImageActivity.class);
                    singleImage.putExtra("image", String.valueOf(profile.getUserImage()));
                    startActivity(singleImage);
                    overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                } else {
                    App.makeToast(mContext.getString(R.string.unblock_description));
                }*/
                break;

            default:
                break;
        }
    }

    private void messageCheck() {

        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_PROFILE_ID, profile.getUserId());

            Call<Map<String, String>> call = apiInterface.messagecheck(map);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {

                    if (response.body() != null) {
                        if (response.body().get("status").equals("true")) {
                            Intent chatIntent = new Intent(OthersProfileActivity.this, ChatActivity.class);
                            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
                            chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());

                            startActivity(chatIntent);

/*                            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
*//*                            chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());*//*
                            startActivity(chatIntent);*/
                        } else {
                            App.dialog(OthersProfileActivity.this, "", getResources().getString(R.string.user_alert_message), getResources().getColor(R.color.colorBlack));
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
            Toasty.error(OthersProfileActivity.this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }

    }

  /*  public class HomePagerAdapter extends FragmentStateAdapter {
        public HomePagerAdapter(FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {

                case 0:
                default: {
                    if (profileId.equals(""))
                        profileId = profileUserName;
                    Log.d(TAG, "createFragment_blockStatus: "+blockStatus);
                    return new MyVideosFragment(profileId, getString(R.string.videos_txt), Constants.TAG_OTHER_PROFILE ,  profileUserName
                    );

                }
                case 1: {
                    return new LikedVideosFragment(GetSet.getUserId(), getString(R.string.liked_videos), Constants.TAG_OWN_PROFILE);
                }
                case 2: {
                    return new FavSoundFragment(GetSet.getUserId());
                }

            }
        }

        @Override
        public int getItemCount() {
            return NUM_OF_TABS;
        }

        public void resetViewPager() {

        }
    }*/

    public class HomePagerAdapter extends FragmentStateAdapter {

        public HomePagerAdapter(@NonNull FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            if (isOwnProfile) {
                String ownId = GetSet.getUserId();
                switch (position) {
                    case 1:
                        return new MyVideosFragment(ownId, getString(R.string.liked),
                                Constants.TAG_OWN_PROFILE, Constants.TAG_PRIVATE_VIDEO);
                    case 2:
                        return new RepostedVideosFragment(ownId, getString(R.string.repost),
                                Constants.TAG_OWN_PROFILE);
                    case 3:
                        return new MyFavouriteVideosFragment(ownId, getString(R.string.videos_txt),
                                Constants.TAG_OWN_PROFILE, Constants.TAG_BOOKMARKS_VIDEO);
                    case 4:
                        return new LikedVideosFragment(ownId, getString(R.string.liked),
                                Constants.TAG_OWN_PROFILE);
                    case 0:
                    default:
                        return new MyVideosFragment(ownId, getString(R.string.videos_txt),
                                Constants.TAG_OWN_PROFILE, Constants.TAG_MYVIDEOS);
                }
            }
            switch (position) {
                case 0:
                default:
                if (profileId.equals("")){
                    profileId = profileUserName;
                }
                Log.d(TAG, "createFragment_blockStatus: "+blockStatus);
                return new MyVideosFragment(profileId, getString(R.string.videos_txt), Constants.TAG_OTHER_PROFILE ,  Constants.TAG_MYVIDEOS);

                case 1:
                    return new RepostedVideosFragment(profileId, getString(R.string.repost), Constants.TAG_OTHER_PROFILE);
            }
        }

        @Override
        public int getItemCount() {
            return NUM_OF_TABS;
        }

        public void resetViewPager() {
            // no-op for now
        }
    }


    @Override
    protected void onDestroy() {
        //unregisterNetworkReceiver();
        super.onDestroy();
        /*if (!this.isDestroyed()) {
            Glide.with(getApplicationContext()).pauseRequests();
        }*/
    }

    @Override
    public void onBackPressed() {

        fragment_container.setVisibility(View.GONE);
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();

            // After popping, if NO fragments in back stack -> hide container
            if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
                View container = findViewById(R.id.fragment_container);
                if (container != null) {
                    container.setVisibility(View.GONE);
                }
            }

        } else if (from != null && from.equals(Constants.TAG_SINGLE_VIDEO)) {
            if (isProfileUpdated) {
                Intent intent = new Intent();
                intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(profile));
                setResult(RESULT_OK, intent);
            }
            finish();
        } else if (profile != null) {
            Intent intent = new Intent();
            intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(profile));
            setResult(RESULT_OK, intent);
            finish();
        }  else {
            super.onBackPressed();
        }
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);

    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
    }

    /*@Override
    public void onNetworkChanged(boolean isConnected) {
        //AppUtils.showSnack(this, parentLay, isConnected);
    }*/

}


