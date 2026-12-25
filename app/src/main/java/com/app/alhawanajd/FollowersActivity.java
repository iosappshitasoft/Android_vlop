package com.app.alhawanajd;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.app.alhawanajd.databinding.ActivityFollowersBinding;
import com.app.alhawanajd.R;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.model.GetSet;
import com.app.utils.AppUtils;
import com.app.utils.Constants;

import java.util.Locale;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

@SuppressLint("NonConstantResourceId")
public class FollowersActivity extends BaseFragmentActivity {

    private static final String TAG = FollowersActivity.class.getSimpleName();

    private ActivityFollowersBinding binding;

    String partnerId;
    FollowingsFragment followingsFragment;
    FollowersFragment followersFragment;
    private String followersCountText;
    private String followingCountText;
    SlidrInterface slidrInterface;
//    @BindView(R.id.adView)
//    AdView adView;
    public static boolean hasInterestChange, hasFriendChange;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      /*  setContentView(R.layout.activity_followers);
        ButterKnife.bind(this);*/
        binding = ActivityFollowersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        partnerId = getIntent().getStringExtra(Constants.TAG_PARTNER_ID);
        followersCountText = readCountText(Constants.TAG_FOLLOWERS_COUNT, GetSet.getFollowersCount());
        followingCountText = readCountText(Constants.TAG_FOLLOWING_COUNT, GetSet.getFollowingCount());
        SlidrConfig config = new SlidrConfig.Builder()
                .primaryColor(getResources().getColor(R.color.colorBlack))
                .secondaryColor(getResources().getColor(R.color.colorBlack))
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        slidrInterface = Slidr.attach(this, config);
        initView();
    }

    private void initView() {
        String userName = getIntent().getStringExtra(Constants.TAG_USER_NAME);
        if (TextUtils.isEmpty(userName) && partnerId != null && partnerId.equals(GetSet.getUserId())) {
            userName = GetSet.getUserName();
        }
        binding.txtTitle.setText(userName != null ? userName : "");

        // EN: Following first (left). AR/RTL: Following first appears on the right.
        if (LocaleManager.isRTL()) {
            binding.tabFollowers.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            binding.viewpager.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        } else {
            binding.tabFollowers.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            binding.viewpager.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        }

        ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager());
        binding.viewpager.setOffscreenPageLimit(1);
        binding.viewpager.setAdapter(adapter);
        binding.tabFollowers.setupWithViewPager(binding.viewpager);

        binding.viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                enableSliding(position == 0);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

        // Tabs: 0 Following (left), 1 Followers (right)
        if ((getIntent().getStringExtra(Constants.TAG_ID) != null) &&
                (getIntent().getStringExtra(Constants.TAG_ID).equals(Constants.TAG_FOLLOWERS))) {
            binding.viewpager.setCurrentItem(1);
        } else {
            binding.viewpager.setCurrentItem(0);
        }

        if (GetSet.getPremiumMember()!=null && GetSet.getPremiumMember().equals(Constants.TAG_FALSE))
//            loadAd();

        binding.btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });

        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }

    }

//    private void loadAd() {
//        if (AdminData.isAdEnabled()) {
////            MobileAds.initialize(this, AdminData.googleAdsId);
//            AdRequest adRequest = new AdRequest.Builder().build();
//            adView.loadAd(adRequest);
//            adView.setAdListener(new AdListener() {
//                @Override
//                public void onAdLoaded() {
//                    // Code to be executed when an ad finishes loading.
//                }
//
//                @Override
//                public void onAdOpened() {
//                    // Code to be executed when an ad opens an overlay that
//                    // covers the screen.
//                }
//
//                @Override
//                public void onAdClicked() {
//                    // Code to be executed when the user clicks on an ad.
//                }
//
//                @Override
//                public void onAdClosed() {
//                    // Code to be executed when the user is about to return
//                    // to the app after tapping on an ad.
//                }
//            });
//        }
//    }

    private String readCountText(String extraKey, String fallback) {
        String extra = getIntent().getStringExtra(extraKey);
        if (TextUtils.isEmpty(extra) && partnerId != null && partnerId.equals(GetSet.getUserId())) {
            extra = fallback;
        }
        if (TextUtils.isEmpty(extra)) return "0";
        extra = extra.trim();
        if (com.app.model.ApiCounts.isPlainNumber(extra)) {
            return formatCountLabel(com.app.model.ApiCounts.number(extra));
        }
        return extra;
    }

    private int readCount(String extraKey, String fallback) {
        String extra = getIntent().getStringExtra(extraKey);
        if (TextUtils.isEmpty(extra) && partnerId != null && partnerId.equals(GetSet.getUserId())) {
            extra = fallback;
        }
        try {
            return Integer.parseInt(extra != null ? extra.trim() : "0");
        } catch (Exception ignored) {
            return 0;
        }
    }

    private String formatCountLabel(int count) {
        if (count < 1000) return String.valueOf(count);
        if (count < 1000000) {
            if (count % 1000 == 0) return (count / 1000) + "K";
            return String.format(Locale.US, "%.1fK", count / 1000f).replace(".0K", "K");
        }
        if (count % 1000000 == 0) return (count / 1000000) + "M";
        return String.format(Locale.US, "%.1fM", count / 1000000f).replace(".0M", "M");
    }

   /* @SuppressLint("NonConstantResourceId")
    @OnClick(R.id.btnBack)
    public void onViewClicked() {
        onBackPressed();
    }
*/
    public class ViewPagerAdapter extends FragmentStatePagerAdapter {
        private static final int NUM_PAGES = 2;

        public ViewPagerAdapter(FragmentManager fm) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @Override
        public Fragment getItem(int position) {
            // Design: Following (left) | Followers (right)
            if (position == 0) {
                followingsFragment = new FollowingsFragment();
                Bundle bundle = new Bundle();
                bundle.putString(Constants.TAG_PARTNER_ID, partnerId);
                followingsFragment.setArguments(bundle);
                return followingsFragment;
            }
            followersFragment = new FollowersFragment();
            Bundle bundle = new Bundle();
            bundle.putString(Constants.TAG_PARTNER_ID, partnerId);
            followersFragment.setArguments(bundle);
            return followersFragment;
        }

        @Override
        public int getCount() {
            return NUM_PAGES;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            if (position == 0) return getString(R.string.tab_following_count, followingCountText);
            return getString(R.string.tab_followers_count, followersCountText);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public void enableSliding(boolean enable) {
        if (enable)
            slidrInterface.unlock();
        else
            slidrInterface.lock();
    }

}
