package com.app.alhawanajd.profile;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_MEDIA_IMAGES;
import static android.Manifest.permission.READ_MEDIA_VIDEO;
import static android.app.Activity.RESULT_OK;
import static android.view.View.GONE;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.app.alhawanajd.App;
import com.app.alhawanajd.BuildConfig;
import com.app.alhawanajd.EditFieldActivity;
import com.app.alhawanajd.FollowersActivity;
import com.app.alhawanajd.ImageViewActivity;
import com.app.alhawanajd.LikedVideosFragment;
import com.app.alhawanajd.LoginActivity;
import com.app.alhawanajd.MultipleVideoActivity;
import com.app.alhawanajd.MyFavouriteVideosFragment;
import com.app.alhawanajd.MyVideosFragment;
import com.app.alhawanajd.NewEditProfileActivity;
import com.app.alhawanajd.R;
import com.app.alhawanajd.RepostedVideosFragment;
import com.app.alhawanajd.SettingsActivity;
import com.app.alhawanajd.home.ExpandableSpannableHelper;
import com.app.alhawanajd.search.SearchUserActivity;
import com.app.db.DBHelper;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.helper.PermissionsUtils;
import com.app.helper.ProfilePageSwipeRefreshLayout;
import com.app.helper.StorageUtils;
import com.app.helper.callback.OnOkCancelClickListener;
import com.app.model.GetSet;
import com.app.model.ProfileRequest;
import com.app.model.ProfileResponse;
import com.app.model.event.GetProfileEvent;
import com.app.model.event.ProfileScrollToTopEvent;
import com.app.model.playlist.GetPlaylistDetailRequest;
import com.app.model.playlist.GetPlaylistDetailResponse;
import com.app.model.playlist.PlaylistDetailVideo;
import com.app.model.playlist.PlaylistListItem;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.FileUtil;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.app.utils.api.CommonApi;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import droidninja.filepicker.FilePickerBuilder;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;
import android.view.WindowManager;
import android.graphics.BitmapFactory;

import androidx.activity.result.ActivityResult;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

import droidninja.filepicker.FilePickerConst;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class NewProfileFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = NewProfileFragment.class.getSimpleName();

    // Views that actually exist in new_profile_fragment.xml
    private ProfilePageSwipeRefreshLayout swipeRefreshLayout;
    private AppBarLayout appBarLayout;
    private ShapeableImageView profileImage;
    private TextView txtName;
    private ImageView genderImage;
    private TextView txtUserName;
    private TextView userBio;

    private LinearLayout displayCountLay;
    private LinearLayout heartLay;
    private TextView txtHeartCount;
    private View divider;
    private LinearLayout fansLay;
    private TextView txtFollowersCount;
    private LinearLayout followingLay;
    private TextView txtFollowingsCount;
    private TextView txtPostsCount;

    private TextView editLay,addBioButton;

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ProgressBar progressBar;
    private RecyclerView rvProfilePlaylists;
    private View contentScroll;

    private ImageView btnFindFriends,plusAddBioIcon, plusIconName;
    private ImageView shareprofile;
    private ImageView playlistAdd;
    private ImageView more_icon,btnChangePhoto, topBarProfileIcon;
    private ProgressDialog playlistOpenDialog;
    private boolean playlistOpening;
    @Nullable
    private java.util.List<PlaylistListItem> profilePlaylists;

    // Non-UI
    private Context mContext;
    private ApiInterface apiInterface;
    private StorageUtils storageUtils;
    private ProfileResponse profileResponse;
    private boolean isVideoDeleted = false;
    private final int NUM_OF_TABS = 6;
    private HomePagerAdapter pagerAdapter;
    private String userId = null;
    private boolean fromEdit = false;
    private String typeWay = "";
    private Bitmap qrBitMap;
    private File currentPhotoFile;
    private Uri mCurrentPhotoUri;
    private ActivityResultLauncher<String[]> cameraPermissionResult;
    private ActivityResultLauncher<String[]> storagePermissionResult;
    private ActivityResultLauncher<Intent> galleryLauncherResult;
    private ActivityResultLauncher<Intent> cameraLauncherResult;   // <-- NEW
    private ActivityResultLauncher<Intent> cropLauncherResult;
    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    public NewProfileFragment() {
        // Required empty public constructor
    }
    private static final int EDIT_FIELD_REQUEST_CODE = 2000;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_USER_ID)) {
            userId = getArguments().getString(Constants.TAG_USER_ID);
        }
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_EDIT)) {
            fromEdit = getArguments().getBoolean(Constants.TAG_EDIT, false);
        }
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_TYPE)) {
            typeWay = getArguments().getString(Constants.TAG_TYPE);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.new_profile_fragment, container, false);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        storageUtils = StorageUtils.getInstance(mContext);
        isVideoDeleted = false;

        Bundle args = getArguments();
        if (args != null) {
            String argUserId = args.getString("userId");
            if (argUserId != null) {
                // TODO: use argUserId if needed
            }
        }

        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findViews(view);
        initView();
        initViewPager();
        initPermissions();
        initActivityResult();
    }

    private void findViews(View view) {
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        appBarLayout = view.findViewById(R.id.appBarLay);
        profileImage = view.findViewById(R.id.profileImage);
        txtName = view.findViewById(R.id.txtName);
        genderImage = view.findViewById(R.id.genderImage);
        txtUserName = view.findViewById(R.id.txtUserName);
        userBio = view.findViewById(R.id.userBio);

        displayCountLay = view.findViewById(R.id.displayCountLay);
        heartLay = view.findViewById(R.id.heartLay);
        txtHeartCount = view.findViewById(R.id.txtHeartCount);
        divider = view.findViewById(R.id.divider_views);
        fansLay = view.findViewById(R.id.fansLay);
        txtFollowersCount = view.findViewById(R.id.txtFollowersCount);
        followingLay = view.findViewById(R.id.followingLay);
        txtFollowingsCount = view.findViewById(R.id.txtFollowingsCount);
        txtPostsCount = view.findViewById(R.id.txtPostsCount);

        editLay = view.findViewById(R.id.editLay);
        addBioButton = view.findViewById(R.id.addBioButton);
        plusAddBioIcon = view.findViewById(R.id.plusAddBioIcon);
        plusIconName = view.findViewById(R.id.plusIconName);

        tabLayout = view.findViewById(R.id.tabLayout);
        viewPager = view.findViewById(R.id.viewPager);
        progressBar = view.findViewById(R.id.progressBar);
        contentScroll = view.findViewById(R.id.contentScroll);
        rvProfilePlaylists = view.findViewById(R.id.rvProfilePlaylists);
        if (rvProfilePlaylists != null) {
            rvProfilePlaylists.setLayoutManager(
                    new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
            rvProfilePlaylists.setNestedScrollingEnabled(false);
        }

        btnFindFriends = view.findViewById(R.id.btnFindFriends);
        shareprofile = view.findViewById(R.id.shareprofile);
        playlistAdd = view.findViewById(R.id.playlistAdd);
        more_icon = view.findViewById(R.id.more_icon);
        btnChangePhoto = view.findViewById(R.id.btnChangePhoto);
        topBarProfileIcon = view.findViewById(R.id.topBarProfileIcon);

        // Push AppBarLayout down a bit (status bar spacing)
       /* int topMarginInPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 40, getResources().getDisplayMetrics());

        ViewGroup.MarginLayoutParams params =
                (ViewGroup.MarginLayoutParams) appBarLayout.getLayoutParams();
        params.topMargin = topMarginInPx;
        appBarLayout.setLayoutParams(params);*/

     /*   int topMarginInPx = getStatusBarHeight();
        ViewGroup.MarginLayoutParams params =
                (ViewGroup.MarginLayoutParams) appBarLayout.getLayoutParams();
        params.topMargin = topMarginInPx;
        appBarLayout.setLayoutParams(params);*/
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    private void initView() {
        progressBar.setVisibility(GONE);

        editLay.setVisibility(View.VISIBLE);
        shareprofile.setVisibility(View.VISIBLE);
        // playlist_add.png is black artwork — force white tint so it shows on black top bar
        if (playlistAdd != null) {
            ImageViewCompat.setImageTintList(
                    playlistAdd,
                    ContextCompat.getColorStateList(mContext, android.R.color.white));
            ImageViewCompat.setImageTintMode(playlistAdd, android.graphics.PorterDuff.Mode.SRC_IN);
        }

        setupSwipeRefresh();
        initClickListener();
    }

    private void setupSwipeRefresh() {
        if (swipeRefreshLayout == null) return;
        swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(mContext, R.color.colorPrimary));
        swipeRefreshLayout.setOnRefreshListener(this::getProfile);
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

    private void initClickListener() {
        btnFindFriends.setOnClickListener(this);
        profileImage.setOnClickListener(this);
        editLay.setOnClickListener(this);
        heartLay.setOnClickListener(this);
        fansLay.setOnClickListener(this);
        followingLay.setOnClickListener(this);

        plusIconName.setOnClickListener(v -> {
            App.preventMultipleClick(plusIconName);
            Intent intent = new Intent(getActivity(), EditFieldActivity.class);
            intent.putExtra(EditFieldActivity.FIELD_TYPE, Constants.TAG_NAME);
            intent.putExtra(EditFieldActivity.FIELD_VALUE, GetSet.getName());
            startActivityForResult(intent, EDIT_FIELD_REQUEST_CODE);
        });

        plusAddBioIcon.setOnClickListener(v ->{
            App.preventMultipleClick(plusAddBioIcon);
            Intent intent = new Intent(getActivity(), EditFieldActivity.class);
            intent.putExtra(EditFieldActivity.FIELD_TYPE, Constants.TAG_BIO);
            intent.putExtra(EditFieldActivity.FIELD_VALUE, GetSet.getBio());
            startActivityForResult(intent, EDIT_FIELD_REQUEST_CODE);
        });
        addBioButton.setOnClickListener(v -> {
            App.preventMultipleClick(addBioButton);
            Intent intent = new Intent(getActivity(), EditFieldActivity.class);
            intent.putExtra(EditFieldActivity.FIELD_TYPE, Constants.TAG_BIO);
            intent.putExtra(EditFieldActivity.FIELD_VALUE, GetSet.getBio());
            startActivityForResult(intent, EDIT_FIELD_REQUEST_CODE);
        });

        btnChangePhoto.setOnClickListener(v->{
            App.preventMultipleClick(btnChangePhoto);
            openPickerDialog();
        });

        topBarProfileIcon.setOnClickListener(v ->{
            App.preventMultipleClick(topBarProfileIcon);
            Intent profileIntent = new Intent(getActivity(), NewEditProfileActivity.class);
            profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
            startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
            requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
        });

        more_icon.setOnClickListener(v -> {
            Log.d(TAG, "Settings clicked");
            App.preventMultipleClick(more_icon);
            Intent primeIntent = new Intent(getActivity(), SettingsActivity.class);
            primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(primeIntent);
        });

        shareprofile.setOnClickListener(v -> {
            Log.d(TAG, "Share profile clicked");
            App.preventMultipleClick(shareprofile);
            shareMyProfile(profileResponse);
        });

        if (playlistAdd != null) {
            playlistAdd.setOnClickListener(v -> {
                App.preventMultipleClick(playlistAdd);
                Intent intent = new Intent(getActivity(), NamePlaylistActivity.class);
                startActivity(intent);
                requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
            });
        }
    }

    private void initViewPager() {
        if (!isAdded()) return;

        // Create / reset adapter
        if (pagerAdapter != null) {
            pagerAdapter.resetViewPager();
        }
        pagerAdapter = new HomePagerAdapter(requireActivity());
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(NUM_OF_TABS);
        viewPager.setCurrentItem(0, false);

        // Attach TabLayout and set icons (icon-only tabs)
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {

                case 0:
                    tab.setIcon(R.drawable.vlop_profile_home);   // left icon
                    break;
                case 1:
                    tab.setIcon(R.drawable.vlop_profile_lock);       // second icon
                    break;
                case 2:
                    tab.setIcon(R.drawable.vlop_profile_tag);      // saved
                    break;
                case 3:
                    tab.setIcon(R.drawable.vlop_repost);    // repost
                    break;
                case 4:
                    tab.setIcon(R.drawable.vlop_profile_like);    // likes
                    break;
                case 5:
                    tab.setIcon(R.drawable.vlop_profile_tag);      // draft
                    break;
            }
        }).attach();
// Reduce all tab icon sizes to 20dp
        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = tabLayout.getTabAt(i);

            if (tab != null && tab.getIcon() != null) {
                Drawable icon = DrawableCompat.wrap(tab.getIcon()).mutate();
                icon.setBounds(0, 0, dpToPx(10), dpToPx(10));
                tab.setIcon(icon);
            }
        }

        // Hide Draft tab only (keep adapter/fragment code for later)
       // hideDraftTab();

        // Saved / Draft tabs: refresh API on every select (swipe or tap). offscreenPageLimit
        // keeps fragments alive so stale lists would otherwise remain until app restart.
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateProfilePlaylistsVisibility();
                if (position == 2) {
                    refreshSavedTab();
                } else if (position == 5) {
                    // Draft tab hidden — skip refresh / bounce off if swiped
                   /* if (viewPager.getCurrentItem() == 5) {
                        viewPager.setCurrentItem(4, false);
                    }*/
                    refreshDraftTab();
                }
            }
        });
    }

    /** Hide Draft tab UI without removing DraftVideosFragment from the pager. */
    private void hideDraftTab() {
        if (tabLayout == null) return;
        TabLayout.Tab draftTab = tabLayout.getTabAt(5);
        if (draftTab != null && draftTab.view != null) {
            draftTab.view.setVisibility(View.GONE);
        }
    }

    private void refreshSavedTab() {
        if (!isAdded() || pagerAdapter == null) return;
        Fragment saved = findPagerFragment(2);
        if (saved instanceof MyFavouriteVideosFragment) {
            ((MyFavouriteVideosFragment) saved).refreshFavourites();
        }
    }

    private void refreshDraftTab() {
        if (!isAdded() || pagerAdapter == null) return;
        Fragment draft = findPagerFragment(5);
        if (draft instanceof DraftVideosFragment) {
            ((DraftVideosFragment) draft).refreshDrafts();
        }
    }

    @Nullable
    private Fragment findPagerFragment(int position) {
        if (pagerAdapter == null) return null;
        String tag = "f" + pagerAdapter.getItemId(position);
        Fragment f = requireActivity().getSupportFragmentManager().findFragmentByTag(tag);
        if (f == null) {
            f = getChildFragmentManager().findFragmentByTag(tag);
        }
        return f;
    }


    private void shareMyProfile(ProfileResponse profile) {
        if (profile == null || getActivity() == null) return;

        String profileLink = profile.getShare_profile_link();
        if (TextUtils.isEmpty(profileLink)) return;
        String name = !TextUtils.isEmpty(profile.getName()) ? profile.getName() : GetSet.getName();
        String image = !TextUtils.isEmpty(profile.getUserImage()) ? profile.getUserImage() : GetSet.getUserImage();
        String title = AppUtils.sharePreviewTitle(requireContext(), name);
        Log.d(TAG, "shareMyProfile link: " + profileLink);
        AppUtils.sharePhoto(requireContext(), image, title, profileLink, getString(R.string.share_link));
    }

    public class HomePagerAdapter extends FragmentStateAdapter {

        public HomePagerAdapter(@NonNull FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                default:
                    return new MyVideosFragment(
                            GetSet.getUserId(),
                            getString(R.string.videos_txt),
                            Constants.TAG_OWN_PROFILE,
                            /*"profile"*/Constants.TAG_MYVIDEOS
                    );

                case 1:
                    return new MyVideosFragment(
                            GetSet.getUserId(),
                            getString(R.string.liked),
                            Constants.TAG_OWN_PROFILE,
                            Constants.TAG_PRIVATE_VIDEO
                    );

                case 2:
                    return new MyFavouriteVideosFragment(
                            GetSet.getUserId(),
                            getString(R.string.videos_txt),
                            Constants.TAG_OWN_PROFILE,
                            Constants.TAG_BOOKMARKS_VIDEO
                    );
                case 3:
                    return new RepostedVideosFragment(GetSet.getUserId(), /*getString(R.string.liked_videos)*/getString(R.string.repost), Constants.TAG_OWN_PROFILE);
                case 4:
                    return new LikedVideosFragment(
                            GetSet.getUserId(),
                            getString(R.string.liked),
                            Constants.TAG_OWN_PROFILE
                    );
                case 5:
                    return new DraftVideosFragment(GetSet.getUserId());
            }
        }

        @Override
        public int getItemCount() {
            return NUM_OF_TABS; // 6 (includes Draft)
        }

        public void resetViewPager() {
            // no-op for now
        }
    }

    private void initProfile() {
        if (GetSet.getUserId() != null) {
            profileResponse = new ProfileResponse();
            profileResponse.setUserId(GetSet.getUserId());
            profileResponse.setName(GetSet.getName());
            profileResponse.setUserName(GetSet.getUserName());
            profileResponse.setUserImage(GetSet.getUserImage());
            profileResponse.setDob(GetSet.getDob());
            profileResponse.setGender(GetSet.getGender());
            profileResponse.setFollowings(GetSet.getFollowingCount());
            profileResponse.setFollowers(GetSet.getFollowersCount());
            profileResponse.setAvailableGems(GetSet.getGems());
            profileResponse.setAvailableGifts(Integer.valueOf("" + GetSet.getGifts()));
            profileResponse.setVideosCount(Integer.valueOf("" + GetSet.getVideos()));
            profileResponse.setPremiumMember(GetSet.getPremiumMember());
            profileResponse.setPremiumExpiryDate(GetSet.getPremiumExpiry());
            profileResponse.setBio(GetSet.getBio());
            profileResponse.setLikes(GetSet.getLikes());
            profileResponse.setAge(Integer.valueOf(GetSet.getAge()));
            profileResponse.setShare_profile_link(GetSet.getShare_profile_link());
            setProfile(profileResponse);
        }
    }

    private void getProfile() {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call,
                                       @NotNull Response<ProfileResponse> response) {
                    stopSwipeRefresh();
                    if (response.isSuccessful() &&
                            response.body() != null &&
                            response.body().getStatus().equals(Constants.TAG_TRUE)) {

                        ProfileResponse profile = response.body();
                        profileResponse = profile;

                        Log.d("getProfile", new Gson().toJson(profile));

                        // Update GetSet / SharedPref (same as before)
                        GetSet.setUserId(profile.getUserId());
                        GetSet.setName(profile.getName());
                        GetSet.setUserName(profile.getUserName());
                        GetSet.setDob(profile.getDob());
                        GetSet.setGetPhonenumber(profile.getPhone_number());
                        GetSet.setAge(String.valueOf(profile.getAge()));
                        GetSet.setGender(profile.getGender());
                        // Keep a real local/uploaded avatar if API still returns folder-only URL
                        if (hasRealProfileImage(profile.getUserImage())) {
                            GetSet.setUserImage(profile.getUserImage());
                        } else if (!hasRealProfileImage(GetSet.getUserImage())) {
                            GetSet.setUserImage(profile.getUserImage());
                        } else {
                            profile.setUserImage(GetSet.getUserImage());
                        }
                        if (!TextUtils.isEmpty(profile.getShare_profile_link())) {
                            GetSet.setShare_profile_link(profile.getShare_profile_link());
                        }
                        GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                        GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                        GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0L);
                        GetSet.setGems(profile.getAvailableGems() != null ? (profile.getAvailableGems()) : 0F);
                        GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0L);
                        GetSet.setPremiumMember(profile.getPremiumMember());
                        GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                        GetSet.setPrivacyContactMe(String.valueOf(profile.getUserCanMessage()));
                        GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                        GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                        GetSet.setGiftEarnings(String.valueOf(profile.getGiftEarnings()));
                        GetSet.setReferalLink(profile.getReferalLink());
                        GetSet.setCreatedAt(profile.getCreatedAt());
                        GetSet.setBio(profile.getBio());
                        GetSet.setLikes(profile.getLikes());
                        GetSet.setAge(String.valueOf(profile.getAge()));
                        GetSet.setPostCommand(profile.getCommentPrivacy());
                        GetSet.setSendMessage(profile.getMessagePrivacy());
                        GetSet.setPaypal_id(profile.getPaypalId());
                        /*GetSet.setInstagram_link(profile.getInstagramLink());
                        GetSet.setYoutube_link(profile.getYoutubeLink());*/
                        if (response.body().getInstagramLink() != null) {
                            GetSet.setInstagram_link(profile.getInstagramLink());
                        } else {
                            GetSet.setInstagram_link("");
                        }

                        if (response.body().getYoutubeLink() != null) {
                            GetSet.setYoutube_link(profile.getYoutubeLink());
                        } else {
                            GetSet.setYoutube_link("");
                        }

                        if (response.body().getExternalLink() != null) {
                            GetSet.setExternal_link(profile.getExternalLink());
                            SharedPref.putString(SharedPref.EXTERNAL_LINK, profile.getExternalLink());
                        } else {
                            GetSet.setExternal_link("");
                            SharedPref.putString(SharedPref.EXTERNAL_LINK, "");
                        }


                        SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());
                        SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                        SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                        SharedPref.putString(SharedPref.NAME, GetSet.getName());
                        SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                        SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                        SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                        SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                        SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                        if (!TextUtils.isEmpty(GetSet.getShare_profile_link())) {
                            SharedPref.putString(SharedPref.PROFILE_SHARE_URL, GetSet.getShare_profile_link());
                        }
                        SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                        SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                        SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                        SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                        SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                        SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory());
                        SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                        SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                        SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                        SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                        SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                        SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                        SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                        SharedPref.putBoolean(SharedPref.INTEREST_NOTIFICATION, GetSet.getInterestNotification());
                        SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                        SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                        SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());
                        SharedPref.putString(SharedPref.INTEREST_LIST, profile.getInterestList());
                        SharedPref.putString(SharedPref.INTEREST_IDLIST, profile.getInterestIdList());
                        SharedPref.putString(SharedPref.PHONE_NUMBER, profile.getPhone_number());
                        SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                        SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());

                        if (profile.getVideosCount() != null &&
                                Long.parseLong(String.valueOf(profile.getVideosCount())) > 0) {
                            isVideoDeleted = false;
                        }
                        // Successful API: null playlists means none (don't keep stale chips)
                        if (profile.getPlaylists() == null) {
                            profile.setPlaylists(new java.util.ArrayList<>());
                        }
                        setProfile(profile);

                    } else if (response.body() != null &&
                            response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {

                        App.makeToast(getString(R.string.Account_block));
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(mContext).clearDB();
                        Intent logout = new Intent(mContext, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK |
                                Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                    } else {
                        initProfile();
                    }
                }

                @Override
                public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                    Log.e(TAG, "getProfile: " + t.getMessage());
                    call.cancel();
                    stopSwipeRefresh();
                    initProfile();
                }
            });
        } else {
            stopSwipeRefresh();
        }
    }

    private void setProfile(ProfileResponse profile) {
        if (profile != null && getActivity() != null && mContext != null) {
            Timber.tag(TAG).d("setProfile: %s", profile.getName());

            txtName.setText(profile.getName());

            String avatarUrl = profile.getUserImage();
            Glide.with(mContext)
                    .load(hasRealProfileImage(avatarUrl) ? avatarUrl : R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .into(profileImage);

            if (TextUtils.isEmpty(profile.getBio())) {
                userBio.setVisibility(View.GONE);
              /*  if (plusAddBioIcon != null) plusAddBioIcon.setVisibility(View.VISIBLE);
                if (addBioButton != null) addBioButton.setVisibility(View.VISIBLE);*/
            } else {
                ExpandableSpannableHelper.setLinkedText(userBio, profile.getBio());
                userBio.setVisibility(View.VISIBLE);
               /* if (plusAddBioIcon != null) plusAddBioIcon.setVisibility(View.GONE);
                if (addBioButton != null) addBioButton.setVisibility(View.GONE);*/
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

            txtFollowersCount.setText(String.valueOf(
                    profile.getFollowers()));
            txtFollowingsCount.setText(String.valueOf(
                    profile.getFollowings()));
            if (txtPostsCount != null) {
                txtPostsCount.setText(String.valueOf(
                        profile.getVideosCount() != null ? profile.getVideosCount() : 0));
            }

            genderImage.setImageResource(profile.getGender().equals(Constants.TAG_MALE)
                    ? R.drawable.men
                    : R.drawable.women);

            txtHeartCount.setText(String.valueOf(
                    profile.getLikes()));

            bindProfilePlaylists(profile.getPlaylists());
        }
    }

    /** Horizontal playlists under tabs — from profile API "playlists". Only on My Videos tab. */
    private void bindProfilePlaylists(@Nullable java.util.List<PlaylistListItem> playlists) {
        // null = incomplete payload (e.g. initProfile onResume) — keep cached chips so they
        // don't disappear while getProfile() is in flight / fails.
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

    /** Playlist chips stay hidden on the profile page. */
    private void updateProfilePlaylistsVisibility() {
        if (rvProfilePlaylists == null) return;
        rvProfilePlaylists.setVisibility(View.GONE);
        setContentTopMarginDp(4);
    }

    private void setContentTopMarginDp(int dp) {
        if (contentScroll == null || contentScroll.getLayoutParams() == null) return;
        ViewGroup.MarginLayoutParams lp =
                (ViewGroup.MarginLayoutParams) contentScroll.getLayoutParams();
        int px = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
        if (lp.topMargin == px) return;
        lp.topMargin = px;
        contentScroll.setLayoutParams(lp);
    }

    private void openAllPlaylists() {
        if (getActivity() == null) return;
        startActivity(new Intent(getActivity(), PlaylistsListActivity.class));
        requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    private void onProfilePlaylistChipClicked(PlaylistListItem item) {
        if (item == null || TextUtils.isEmpty(item.getPlaylistId()) || getActivity() == null) return;
        int count = item.getVideoCount() != null ? item.getVideoCount() : 0;
        if (count <= 0) {
            Intent intent = new Intent(getActivity(), SelectPlaylistVideosActivity.class);
            intent.putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_ID, item.getPlaylistId());
            intent.putExtra(SelectPlaylistVideosActivity.EXTRA_PLAYLIST_NAME, item.getName());
            startActivity(intent);
            requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
            return;
        }
        openPlaylistInMultipleVideo(item.getPlaylistId(), item.getName() != null ? item.getName() : "");
    }

    /** Same as PlaylistsListActivity: fetch getplaylistvideos → MultipleVideoActivity + sheet. */
    private void openPlaylistInMultipleVideo(String playlistId, String playlistName) {
        if (playlistOpening || getActivity() == null) return;
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(mContext, R.string.no_internet_connection, Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = GetSet.getUserId();
        if (TextUtils.isEmpty(userId) || apiInterface == null) {
            Toast.makeText(mContext, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            return;
        }
        playlistOpening = true;
        if (playlistOpenDialog == null) {
            playlistOpenDialog = new ProgressDialog(requireActivity());
            playlistOpenDialog.setMessage(getString(R.string.msg_please_wait));
            playlistOpenDialog.setCancelable(false);

            playlistOpenDialog.setOnShowListener(dialog -> {
                ProgressBar progressBar = playlistOpenDialog.findViewById(android.R.id.progress);

                if (progressBar != null) {
                    progressBar.setIndeterminateTintList(
                            ColorStateList.valueOf(
                                    ContextCompat.getColor(requireContext(), R.color.colorPrimary)
                            )
                    );
                }
            });
        }

        playlistOpenDialog.show();
        playlistOpenDialog.show();

        apiInterface.getPlaylistDetailVideos(new GetPlaylistDetailRequest(userId, playlistId, 0, 30))
                .enqueue(new Callback<GetPlaylistDetailResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<GetPlaylistDetailResponse> call,
                                           @NotNull Response<GetPlaylistDetailResponse> response) {
                        playlistOpening = false;
                        if (playlistOpenDialog != null) playlistOpenDialog.dismiss();
                        if (!isAdded()) return;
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
                            Intent intent = new Intent(getActivity(), MultipleVideoActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            intent.putExtra(Constants.TAG_TYPE, Constants.TAG_MYVIDEOS);
                            intent.putExtra(Constants.TAG_TAGID, userId);
                            intent.putExtra(Constants.TAG_VIDEO_ID, videoId);
                            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, first.getThumbnail());
                            intent.putExtra(Constants.TAG_POSITION, 1);
                            intent.putExtra(Constants.TAG_PLAYLIST_ID, playlistId);
                            intent.putExtra(Constants.TAG_PLAYLIST_NAME, name);
                            intent.putExtra(Constants.TAG_PLAYLIST_COUNT, count);
                            startActivity(intent);
                            requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                        } else {
                            Toast.makeText(mContext,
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
                        if (!isAdded()) return;
                        Toast.makeText(mContext, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onClick(View view) {
        if (App.isPreventMultipleClick())
            return;

        switch (view.getId()) {
            case R.id.btnFindFriends: {
                Intent intent1 = new Intent(getActivity(), SearchUserActivity.class);
                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent1);
                break;
            }
            case R.id.profileImage: {
                App.preventMultipleClick(profileImage);
                // Prefer GetSet (updated immediately after upload) over stale profileResponse
                String userImage = GetSet.getUserImage();
                if (!hasRealProfileImage(userImage) && profileResponse != null) {
                    userImage = profileResponse.getUserImage();
                }
                // No real photo (empty or base CDN path without file name) → camera/gallery picker
                if (!hasRealProfileImage(userImage)) {
                    openPickerDialog();
                    break;
                }
                Intent intent = new Intent(getActivity(), ImageViewActivity.class);
                intent.putExtra(Constants.TAG_USER_IMAGE, userImage);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
                String profileLink = profileResponse != null ? profileResponse.getShare_profile_link() : null;
                if (TextUtils.isEmpty(profileLink)) profileLink = GetSet.getShare_profile_link();
                if (TextUtils.isEmpty(profileLink)) {
                    profileLink = SharedPref.getString(SharedPref.PROFILE_SHARE_URL, null);
                }
                if (!TextUtils.isEmpty(profileLink)) {
                    intent.putExtra(Constants.TAG_LINK, profileLink);
                }
                intent.putExtra(Constants.TAG_NAME, GetSet.getName());
                startActivityForResult(intent, Constants.INTENT_REQUEST_CODE);
                animateZoom(getActivity());
                break;
            }
            case R.id.editLay: {
                App.preventMultipleClick(editLay);
                Intent profileIntent = new Intent(getActivity(), NewEditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                break;
            }
            case R.id.followingLay: {
                App.preventMultipleClick(followingLay);
                Intent followersIntent = new Intent(getActivity(), FollowersActivity.class);
                followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
                followersIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId());
                followersIntent.putExtra(Constants.TAG_FOLLOWERS_COUNT, profileResponse != null ? profileResponse.getFollowers() : "0");
                followersIntent.putExtra(Constants.TAG_FOLLOWING_COUNT, profileResponse != null ? profileResponse.getFollowings() : "0");
                followersIntent.putExtra(Constants.TAG_USER_NAME, profileResponse != null ? profileResponse.getUserName() : GetSet.getUserName());
                startActivity(followersIntent);
                break;
            }
            case R.id.fansLay: {
                App.preventMultipleClick(fansLay);
                Intent followingsIntent = new Intent(getActivity(), FollowersActivity.class);
                followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
                followingsIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId());
                followingsIntent.putExtra(Constants.TAG_FOLLOWERS_COUNT, profileResponse != null ? profileResponse.getFollowers() : "0");
                followingsIntent.putExtra(Constants.TAG_FOLLOWING_COUNT, profileResponse != null ? profileResponse.getFollowings() : "0");
                followingsIntent.putExtra(Constants.TAG_USER_NAME, profileResponse != null ? profileResponse.getUserName() : GetSet.getUserName());
                startActivity(followingsIntent);
                break;
            }
            case R.id.heartLay: {
                // if you want something on likes click, add here
                break;
            }
            default:
                break;
        }
    }

    public static void animateZoom(Context context) {
        ((Activity) context).
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        initProfile();
        getProfile();
        CommonApi.getAppDefaultData(mContext);
        // Returning to Profile while Draft is already selected (e.g. after upload → home → profile)
        if (viewPager != null && viewPager.getCurrentItem() == 5) {
            refreshDraftTab();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfileUpdated(GetProfileEvent profileEvent) {
        Timber.d("onProfileUpdated: updated");
        setProfile(profileEvent.getProfileResponse());
    }

    /** Bottom-nav profile re-tap: expand header and scroll content back to start. */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfileScrollToTop(ProfileScrollToTopEvent event) {
        scrollProfileToTop();
    }

    public void scrollProfileToTop() {
        if (!isAdded() || getView() == null) return;

        if (appBarLayout != null) {
            appBarLayout.setExpanded(true, true);
        }
        if (contentScroll instanceof NestedScrollView) {
            NestedScrollView nested = (NestedScrollView) contentScroll;
            nested.fling(0);
            nested.smoothScrollTo(0, 0);
        }

        // Active tab grid / nested scroll (My Videos, Liked, etc.)
        for (Fragment child : getChildFragmentManager().getFragments()) {
            if (child == null || !child.isVisible() || child.getView() == null) continue;
            View root = child.getView();
            NestedScrollView tabScroll = root.findViewById(R.id.nested_scroll);
            if (tabScroll != null) {
                tabScroll.fling(0);
                tabScroll.smoothScrollTo(0, 0);
            }
            RecyclerView tabRv = root.findViewById(R.id.recyclerView);
            if (tabRv != null) {
                tabRv.stopScroll();
                tabRv.scrollToPosition(0);
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == Constants.INTENT_REQUEST_CODE) {
            if (mContext != null) {
                Glide.with(mContext)
                        .load(GetSet.getUserImage())
                        .error(R.drawable.default_profile_image)
                        .placeholder(R.drawable.default_profile_image)
                        .into(profileImage);
            }
        } else if (resultCode == RESULT_OK && requestCode == Constants.PROFILE_REQUEST_CODE) {
            if (mContext != null && data != null) {
                profileResponse = (ProfileResponse) data.getSerializableExtra(Constants.TAG_PROFILE_DATA);
                setProfile(profileResponse);
            }
        }else if (resultCode == Activity.RESULT_OK && requestCode == EDIT_FIELD_REQUEST_CODE && data != null) {
            String fieldType = data.getStringExtra(EditFieldActivity.FIELD_TYPE);
            String updatedValue = data.getStringExtra(EditFieldActivity.FIELD_VALUE);

            if (fieldType != null && updatedValue != null) {
                switch (fieldType) {
                    case Constants.TAG_NAME:
                        txtName.setText(updatedValue);
                        break;
                    case Constants.TAG_BIO:
                        if (TextUtils.isEmpty(updatedValue)) {
                            userBio.setVisibility(View.GONE);
                        } else {
                            ExpandableSpannableHelper.setLinkedText(userBio, updatedValue);
                            userBio.setVisibility(View.VISIBLE);
                        }
                        break;
                }
            }
        }

    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.mContext = context;
    }

    public void updateProfile() {
        getProfile();
    }

    /**
     * API sometimes returns the CDN folder only (e.g. .../img/accounts/) with no file name —
     * treat that the same as empty so the picker opens.
     */
    private boolean hasRealProfileImage(@Nullable String url) {
        if (TextUtils.isEmpty(url)) return false;
        String trimmed = url.trim();
        if (trimmed.endsWith("/")) return false;
        if (trimmed.equalsIgnoreCase(Constants.USER_IMAGE_URL)
                || trimmed.equalsIgnoreCase(Constants.USER_IMAGE_URL.replaceAll("/+$", ""))) {
            return false;
        }
        int slash = trimmed.lastIndexOf('/');
        if (slash < 0 || slash >= trimmed.length() - 1) return false;
        return !TextUtils.isEmpty(trimmed.substring(slash + 1).trim());
    }

    private void openPickerDialog() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(requireContext(), READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(requireContext(), READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {
                requestCameraPermission();
            } else {
                pickImage();
            }
        } else {
            // For Android 12 and below just go to picker (you already handle other perms)
            pickImage();
        }
    }

    private void requestCameraPermission() {
        cameraPermissionResult.launch(new String[]{CAMERA, READ_MEDIA_IMAGES, READ_MEDIA_VIDEO});
    }

    private void pickImage() {
        View contentView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_profile_photo_picker, null);

        // Floating centered popup — transparent window (no white corner artifacts)
        android.app.Dialog pickerDialog =
                new android.app.Dialog(requireContext(), R.style.ProfilePhotoPickerDialog);
        pickerDialog.setCanceledOnTouchOutside(true);
        pickerDialog.setCancelable(true);
        pickerDialog.setContentView(contentView);
        if (pickerDialog.getWindow() != null) {
            android.view.Window window = pickerDialog.getWindow();
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            window.getDecorView().setBackgroundColor(android.graphics.Color.TRANSPARENT);
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(android.view.Gravity.CENTER);
        }
        // Clip card to rounded outline so corners stay clean
        contentView.setClipToOutline(true);
        if (contentView.getBackground() != null) {
            contentView.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
        }

        View layoutCamera = contentView.findViewById(R.id.container_camera_option);
        View layoutGallery = contentView.findViewById(R.id.container_gallery_option);
        View layoutCancel = contentView.findViewById(R.id.container_photo_view);

        layoutCancel.setOnClickListener(v -> pickerDialog.dismiss());

        // Camera
        layoutCamera.setOnClickListener(v -> {
            Intent captureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            captureIntent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            if (captureIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                File photoFile = null;
                try {
                    currentPhotoFile = FileUtil.createImageFile(requireContext());
                    photoFile = currentPhotoFile;
                } catch (IOException ex) {
                    Timber.e(ex);
                }

                if (photoFile != null) {
                    mCurrentPhotoUri = FileProvider.getUriForFile(
                            requireContext(),
                            getString(R.string.file_provider_authority),
                            photoFile);

                    captureIntent.putExtra(MediaStore.EXTRA_OUTPUT, mCurrentPhotoUri);
                    cameraLauncherResult.launch(captureIntent);
                }
            }
            pickerDialog.dismiss();
        });

        // Gallery via FilePicker
        layoutGallery.setOnClickListener(v -> {
            FilePickerBuilder.getInstance()
                    .setMaxCount(1)
                    .setActivityTheme(R.style.MainTheme)
                    .setActivityTitle(getString(R.string.please_select_media))
                    .enableVideoPicker(false)
                    .enableImagePicker(true)
                    .enableCameraSupport(false)
                    .showGifs(false)
                    .showFolderView(false)
                    .enableSelectAll(false)
                    .withOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
                    .pickPhoto(this, galleryLauncherResult);

            pickerDialog.dismiss();
        });

        pickerDialog.show();
    }


    private void initPermissions() {

        cameraPermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                Timber.d("cameraPermissionResult: %s", result);
                boolean granted = true;
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }
                Timber.d("granted: %s", granted);

                if (granted) {

                } else {
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), x.getKey())) {
                                cameraPermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                PermissionsUtils.openPermissionDialog(getContext(), new OnOkCancelClickListener() {
                                    @Override
                                    public void onOkClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, getString(R.string.camera_permission_error));
                            }
                            break;
                        }
                    }
                }

            }
        });

        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {
//                    pickGalleryImage();
                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), x.getKey())) {
                                storagePermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                PermissionsUtils.openPermissionDialog(getContext(), new OnOkCancelClickListener() {
                                    @Override
                                    public void onOkClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, getString(R.string.storage_error));
                            }
                            break;
                        }
                    }
                }

            }
        });
    }

    private void initActivityResult() {

        // Handles result from FilePickerBuilder.pickPhoto(...)
        galleryLauncherResult = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            ArrayList<Uri> selectedPhotos =
                                    result.getData().getParcelableArrayListExtra(FilePickerConst.KEY_SELECTED_MEDIA);
                            if (selectedPhotos != null && !selectedPhotos.isEmpty()) {
                                Uri selectedImageUri = selectedPhotos.get(0);
                                // Open crop before upload
                                launchProfilePhotoCrop(selectedImageUri);
                            }
                        }
                    }
                });

        // Handles result from cameraLauncherResult.launch(captureIntent)
        cameraLauncherResult = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK && mCurrentPhotoUri != null) {
                            launchProfilePhotoCrop(mCurrentPhotoUri);
                        }
                    }
                });

        // After ProfilePhotoCropActivity Save → compress + upload cropped image
        cropLauncherResult = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            String path = result.getData().getStringExtra(ProfilePhotoCropActivity.RESULT_IMAGE_PATH);
                            String uriStr = result.getData().getStringExtra(ProfilePhotoCropActivity.RESULT_IMAGE_URI);
                            if (!TextUtils.isEmpty(path)) {
                                compressImage(Uri.fromFile(new File(path)));
                            } else if (!TextUtils.isEmpty(uriStr)) {
                                compressImage(Uri.parse(uriStr));
                            }
                        }
                    }
                });
    }

    private void launchProfilePhotoCrop(Uri imageUri) {
        if (imageUri == null || !isAdded()) return;
        Intent intent = new Intent(requireContext(), ProfilePhotoCropActivity.class);
        intent.putExtra(ProfilePhotoCropActivity.EXTRA_IMAGE_URI, imageUri.toString());
        cropLauncherResult.launch(intent);
    }

    private void compressImage(Uri imageUri) {
        try {
            // Decode the image from the given URI
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);

            if (originalBitmap != null) {
                // Resize to at most 800x800
                Bitmap resizedBitmap = resizeBitmap(originalBitmap, 800, 800);

                // Compress to JPEG (80% quality)
                String fileName = "TEMP_" + System.currentTimeMillis() + ".jpg";
                File compressedFile = new File(requireContext().getCacheDir(), fileName);
                FileOutputStream outputStream = new FileOutputStream(compressedFile);

                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);

                outputStream.flush();
                outputStream.close();

                byte[] imageBytes = readFileToByteArray11(compressedFile);

                // Upload to server
                uploadImage(imageBytes);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Bitmap resizeBitmap(Bitmap originalBitmap, int maxWidth, int maxHeight) {
        int width = originalBitmap.getWidth();
        int height = originalBitmap.getHeight();

        float aspectRatio = (float) width / height;

        if (width > maxWidth || height > maxHeight) {
            if (aspectRatio > 1) { // Landscape
                width = maxWidth;
                height = (int) (maxWidth / aspectRatio);
            } else { // Portrait
                height = maxHeight;
                width = (int) (maxHeight * aspectRatio);
            }
        }

        return Bitmap.createScaledBitmap(originalBitmap, width, height, true);
    }

    // Helper method to read a file into a byte array
    private byte[] readFileToByteArray11(File file) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;

        while ((bytesRead = fileInputStream.read(buffer)) != -1) {
            byteArrayOutputStream.write(buffer, 0, bytesRead);
        }

        fileInputStream.close();
        return byteArrayOutputStream.toByteArray();
    }

    private void uploadImage(byte[] imageBytes) {
        showLoading();

        RequestBody requestFile =
                RequestBody.create(MediaType.parse("image/*"), imageBytes);
        MultipartBody.Part body =
                MultipartBody.Part.createFormData(Constants.TAG_PROFILE_IMAGE, "image.jpg", requestFile);
        RequestBody userid =
                RequestBody.create(MediaType.parse("multipart/form-data"), GetSet.getUserId());

        Call<Map<String, String>> call3 = apiInterface.uploadProfileImage(body, userid);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call,
                                   @NotNull Response<Map<String, String>> response) {
                hideLoading();
                Map<String, String> data = response.body();
                if (data != null &&
                        data.get(Constants.TAG_STATUS) != null &&
                        data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                    // Save new URL in GetSet + SharedPref + local profile (same as ImageViewActivity)
                    String fileName = data.get(Constants.TAG_USER_IMAGE);
                    String fullUrl = Constants.USER_IMAGE_URL + fileName;
                    GetSet.setUserImage(fullUrl);
                    SharedPref.putString(SharedPref.USER_IMAGE, fullUrl);
                    if (profileResponse != null) {
                        profileResponse.setUserImage(fullUrl);
                    }

                    Timber.d("getUserImage: %s", GetSet.getUserImage());

                    // Update the UI profile image
                    if (mContext != null) {
                        Glide.with(mContext)
                                .load(fullUrl)
                                .error(R.drawable.default_profile_image)
                                .placeholder(R.drawable.default_profile_image)
                                .into(profileImage);
                    }
                }
            }

            @Override
            public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                call.cancel();
                hideLoading();
                Timber.e(t, "uploadProfileImage failed");
            }
        });
    }

    private void showLoading() {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        Activity activity = getActivity();
        if (activity != null) {
            activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        }
    }

    private void hideLoading() {
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        Activity activity = getActivity();
        if (activity != null) {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
