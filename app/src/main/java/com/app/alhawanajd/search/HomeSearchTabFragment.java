package com.app.alhawanajd.search;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.app.alhawanajd.R;
import com.app.helper.FragmentObserver;
import com.app.helper.NetworkReceiver;
import com.app.model.event.GetSearchEvent;
import com.app.utils.AppUtils;
import com.google.android.material.tabs.TabLayout;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

/**
 * Hosts the Home Search (SearchActivity) experience inside the second bottom navigation tab.
 */
public class HomeSearchTabFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager viewPager;
    private ImageView btnBack, searchimg;
    private TextView toolbarTitle;
    private View toolbar;
    private EditText edtSearch;
    private ViewPagerAdapter adapter;
    private Typeface typeface;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Context context = requireContext();
        SearchActivity.searchQuery = "";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(context, R.font.font_regular);
        }

        viewPager = view.findViewById(R.id.fragment_home_viewpager);
        tabLayout = view.findViewById(R.id.tabs);
        edtSearch = view.findViewById(R.id.edtSearch);
        searchimg = view.findViewById(R.id.searchimg);
        btnBack = view.findViewById(R.id.btnBack);
        toolbarTitle = view.findViewById(R.id.toolbarTitle);
        toolbar = view.findViewById(R.id.toolbar);

        // Hide top back arrow and heading in bottom-tab mode
        if (btnBack != null) btnBack.setVisibility(View.INVISIBLE);
        if (toolbarTitle != null) toolbarTitle.setVisibility(View.INVISIBLE);
        if (toolbar != null) toolbar.setVisibility(View.GONE);

        // Add status bar top spacing so search bar sits cleanly below status bar
        View appBarLayout = view.findViewById(R.id.appBarLayout);
        if (appBarLayout != null) {
            int topPad = (int) (36 * getResources().getDisplayMetrics().density);
            appBarLayout.setPadding(appBarLayout.getPaddingLeft(), topPad,
                    appBarLayout.getPaddingRight(), appBarLayout.getPaddingBottom());
        }

        setupViewPager(viewPager);
        tabLayout.setupWithViewPager(viewPager);
        changeTabsFont();

        searchimg.setOnClickListener(v -> {
            edtSearch.requestFocus();
            edtSearch.post(() -> {
                InputMethodManager imm =
                        (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(edtSearch, InputMethodManager.SHOW_IMPLICIT);
                }
            });
        });

        edtSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                if (getActivity() != null) {
                    AppUtils.hideKeyboard(getActivity());
                }
                SearchActivity.searchQuery = edtSearch.getText().toString().trim();
                updateFragments();
            }
            return false;
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable editable) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                searchRunnable = () -> {
                    String query = editable.toString().trim();
                    SearchActivity.searchQuery = query.isEmpty() ? "" : query;
                    updateFragments();
                };
                searchHandler.postDelayed(searchRunnable, 500);
            }
        });

        viewPager.setCurrentItem(0);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!NetworkReceiver.isConnected() && getView() != null && getActivity() != null) {
            AppUtils.showSnack(getActivity(), getView().findViewById(R.id.parentLay), false);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    private void changeTabsFont() {
        ViewGroup vg = (ViewGroup) tabLayout.getChildAt(0);
        if (vg == null) return;
        int tabsCount = vg.getChildCount();
        for (int j = 0; j < tabsCount; j++) {
            ViewGroup vgTab = (ViewGroup) vg.getChildAt(j);
            int tabChildsCount = vgTab.getChildCount();
            for (int i = 0; i < tabChildsCount; i++) {
                View tabViewChild = vgTab.getChildAt(i);
                if (tabViewChild instanceof TextView) {
                    TextView tv = (TextView) tabViewChild;
                    tv.setTypeface(typeface);
                    tv.setSingleLine(true);
                    tv.setMaxLines(1);
                    tv.setEllipsize(null);
                    tv.setHorizontallyScrolling(true);
                }
            }
        }
    }

    private void setupViewPager(ViewPager viewPager) {
        adapter = new ViewPagerAdapter(getChildFragmentManager());
        adapter.addFragment(new SearchUserFragment(), getString(R.string.search_user));
        adapter.addFragment(new SearchVideos(), getString(R.string.search_video));
        adapter.addFragment(new SearchSounds(), getString(R.string.search_sound));
        adapter.addFragment(new SearchPlaces(), getString(R.string.search_places));
        adapter.addFragment(new SearchHashTag(), getString(R.string.search_hashtag));
        adapter.addFragment(new SearchPhotos(), getString(R.string.search_photos));
        viewPager.setAdapter(adapter);

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}

            @Override
            public void onPageSelected(int position) {
                switch (position) {
                    case 0:
                    default:
                        edtSearch.setHint(getString(R.string.search_for_users));
                        break;
                    case 1:
                        edtSearch.setHint(getString(R.string.search_for_videos));
                        break;
                    case 2:
                        edtSearch.setHint(getString(R.string.search_for_sounds));
                        break;
                    case 3:
                        edtSearch.setHint(getString(R.string.search_for_places));
                        break;
                    case 4:
                        edtSearch.setHint(getString(R.string.search_for_hashtag));
                        break;
                    case 5:
                        edtSearch.setHint(getString(R.string.search_for_photos));
                        break;
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {}
        });
    }

    private void updateFragments() {
        if (adapter != null) {
            adapter.updateFragments();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getLiveStreams(GetSearchEvent searchEvent) {
        updateFragments();
    }

    static class ViewPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();
        private final Observable mObservers = new FragmentObserver();

        public ViewPagerAdapter(@NonNull FragmentManager manager) {
            super(manager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            if (mFragmentList.get(position) instanceof Observer) {
                mObservers.addObserver((Observer) mFragmentList.get(position));
            }
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        public void addFragment(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }

        public void updateFragments() {
            mObservers.notifyObservers();
        }
    }
}
