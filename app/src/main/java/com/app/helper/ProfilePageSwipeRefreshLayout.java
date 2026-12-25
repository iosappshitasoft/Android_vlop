package com.app.helper;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/**
 * Profile page swipe-refresh:
 * - Pull starting above TabLayout → page/profile refresh (parent).
 * - Pull on/below TabLayout → do not intercept; child tab SwipeRefresh handles it.
 */
public class ProfilePageSwipeRefreshLayout extends SwipeRefreshLayout {

    private View tabAnchor;
    private boolean appBarFullyExpanded = true;
    private boolean allowParentPageRefresh = true;

    public ProfilePageSwipeRefreshLayout(@NonNull Context context) {
        super(context);
        init();
    }

    public ProfilePageSwipeRefreshLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setOnChildScrollUpCallback((parent, child) -> {
            // true = child can scroll up → this layout will NOT start refresh
            return !allowParentPageRefresh || !appBarFullyExpanded;
        });
    }

    /** TabLayout (or any view whose top marks end of header refresh zone). */
    public void setTabAnchor(@Nullable View tabAnchor) {
        this.tabAnchor = tabAnchor;
    }

    public void setAppBarFullyExpanded(boolean expanded) {
        this.appBarFullyExpanded = expanded;
        setEnabled(expanded);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
            allowParentPageRefresh = isTouchAboveTabs(ev.getRawY());
        }
        return super.dispatchTouchEvent(ev);
    }

    private boolean isTouchAboveTabs(float rawY) {
        if (tabAnchor == null || tabAnchor.getVisibility() != View.VISIBLE) {
            return true;
        }
        int[] loc = new int[2];
        tabAnchor.getLocationOnScreen(loc);
        return rawY < loc[1];
    }
}
