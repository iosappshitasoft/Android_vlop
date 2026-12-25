package com.app.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.OverScroller;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/**
 * Caption scroll box for the video feed.
 * Blocks video-list / pull-to-refresh while dragging, scrolls both directions,
 * and flings smoothly on release.
 */
public class MaxHeightNestedScrollView extends ScrollView {

    private int maxHeight;
    private float lastRawY;
    private float downRawX;
    private float downRawY;
    private boolean dragging;
    private boolean gestureActive;
    private final int touchSlop;
    private final int minFlingVelocity;
    private final int maxFlingVelocity;
    private final Rect hitRect = new Rect();
    private VelocityTracker velocityTracker;
    private SwipeRefreshLayout lockedSwipeRefresh;
    private boolean swipeWasEnabled = true;

    public MaxHeightNestedScrollView(@NonNull Context context) {
        super(context);
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVelocity = vc.getScaledMinimumFlingVelocity();
        maxFlingVelocity = vc.getScaledMaximumFlingVelocity();
        init();
    }

    public MaxHeightNestedScrollView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVelocity = vc.getScaledMinimumFlingVelocity();
        maxFlingVelocity = vc.getScaledMaximumFlingVelocity();
        init();
    }

    public MaxHeightNestedScrollView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVelocity = vc.getScaledMinimumFlingVelocity();
        maxFlingVelocity = vc.getScaledMaximumFlingVelocity();
        init();
    }

    private void init() {
        setFillViewport(false);
        setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        setNestedScrollingEnabled(false);
        setSmoothScrollingEnabled(true);
        maxHeight = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 160f, getResources().getDisplayMetrics());
    }

    public void setMaxHeightCompat(int maxHeight) {
        int value = Math.max(maxHeight, 0);
        if (this.maxHeight != value) {
            this.maxHeight = value;
            requestLayout();
        }
    }

    public int getMaxHeightCompat() {
        return maxHeight;
    }

    public boolean containsMotionEvent(@NonNull MotionEvent event) {
        if (getVisibility() != VISIBLE || getWidth() <= 0 || getHeight() <= 0) {
            return false;
        }
        getGlobalVisibleRect(hitRect);
        return hitRect.contains((int) event.getRawX(), (int) event.getRawY());
    }

    /** True while a finger gesture started on this caption. */
    public boolean isCaptionGestureActive() {
        return gestureActive || dragging;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Cap at maxHeight but never force a taller size than the child content.
        if (maxHeight > 0) {
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (maxHeight > 0 && getMeasuredHeight() > maxHeight) {
            setMeasuredDimension(getMeasuredWidth(), maxHeight);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    public void bindCaptionTouch(@Nullable TextView caption) {
        if (caption == null) return;
        caption.setOnTouchListener((v, event) -> handleCaptionTouch(event));
        // Do not set OnTouchListener on the ScrollView itself — that blocks native handling.
    }

    private boolean handleCaptionTouch(MotionEvent event) {
        if (velocityTracker == null) {
            velocityTracker = VelocityTracker.obtain();
        }
        velocityTracker.addMovement(event);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                gestureActive = true;
                dragging = false;
                lastRawY = event.getRawY();
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                // Stop any previous fling, then lock feed + refresh immediately.
                abortAnimatedScroll();
                lockParents(true);
                // Keep DOWN for More / hashtag clicks.
                return false;

            case MotionEvent.ACTION_MOVE: {
                lockParents(true);
                float dx = event.getRawX() - downRawX;
                float dyFromDown = event.getRawY() - downRawY;
                // Finger moving down (scroll content up) is the same direction as pull-to-refresh —
                // claim it earlier so refresh/video cannot steal.
                boolean fingerDown = dyFromDown > 0;
                int slop = fingerDown ? Math.max(1, touchSlop / 2) : touchSlop;

                if (!dragging
                        && Math.abs(dyFromDown) > slop
                        && Math.abs(dyFromDown) > Math.abs(dx)) {
                    dragging = true;
                }

                if (dragging) {
                    float dy = lastRawY - event.getRawY();
                    lastRawY = event.getRawY();
                    int target = getScrollY() + Math.round(dy);
                    target = Math.max(0, Math.min(target, getScrollRange()));
                    scrollTo(0, target);
                    // Always consume after drag starts — up AND down.
                    return true;
                }

                lastRawY = event.getRawY();
                return false;
            }

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                boolean wasDragging = dragging;
                if (wasDragging && velocityTracker != null) {
                    velocityTracker.computeCurrentVelocity(1000, maxFlingVelocity);
                    float yVel = velocityTracker.getYVelocity();
                    if (Math.abs(yVel) > minFlingVelocity && getScrollRange() > 0) {
                        // Finger up => negative velocity => content should move down (increase scrollY).
                        fling(-(int) yVel);
                    }
                }
                dragging = false;
                gestureActive = false;
                recycleVelocity();
                lockParents(false);
                return wasDragging;
            }

            default:
                return false;
        }
    }

    private int getScrollRange() {
        View child = getChildAt(0);
        if (child == null) return 0;
        return Math.max(0, child.getHeight() - (getHeight() - getPaddingTop() - getPaddingBottom()));
    }

    private void abortAnimatedScroll() {
        // Stop ongoing fling without public API dependency issues.
        try {
            OverScroller scroller = null;
            java.lang.reflect.Field field = ScrollView.class.getDeclaredField("mScroller");
            field.setAccessible(true);
            Object value = field.get(this);
            if (value instanceof OverScroller) {
                scroller = (OverScroller) value;
            }
            if (scroller != null) {
                scroller.forceFinished(true);
            }
        } catch (Throwable ignored) {
            // Fallback: zero-delta scroll stops most animations.
            scrollBy(0, 0);
        }
    }

    private void recycleVelocity() {
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            lockParents(true);
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (!gestureActive && !dragging) {
                lockParents(false);
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        if (disallowIntercept) {
            lockParents(true);
            return;
        }
        super.requestDisallowInterceptTouchEvent(false);
    }

    private void lockParents(boolean lock) {
        ViewParent parent = getParent();
        while (parent != null) {
            parent.requestDisallowInterceptTouchEvent(lock);
            if (parent instanceof RecyclerView) {
                RecyclerView rv = (RecyclerView) parent;
                rv.requestDisallowInterceptTouchEvent(lock);
                if (lock) {
                    rv.stopScroll();
                }
            }
            if (parent instanceof SwipeRefreshLayout) {
                SwipeRefreshLayout srl = (SwipeRefreshLayout) parent;
                if (lock) {
                    if (lockedSwipeRefresh == null) {
                        lockedSwipeRefresh = srl;
                        swipeWasEnabled = srl.isEnabled();
                    }
                    // Pull-to-refresh was stealing scroll-up on the first video.
                    srl.setEnabled(false);
                }
            }
            parent = parent.getParent();
        }
        if (!lock && lockedSwipeRefresh != null) {
            lockedSwipeRefresh.setEnabled(swipeWasEnabled);
            lockedSwipeRefresh = null;
        }
    }

    public void setExpanded(boolean expanded) {
        // Always wrap content so short captions do not leave empty space.
        // onMeasure already caps height at maxHeight so long captions scroll.
        ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp != null && lp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            setLayoutParams(lp);
        }
        post(() -> scrollTo(0, 0));
        requestLayout();
    }

    @Override
    protected void onDetachedFromWindow() {
        recycleVelocity();
        if (lockedSwipeRefresh != null) {
            lockedSwipeRefresh.setEnabled(swipeWasEnabled);
            lockedSwipeRefresh = null;
        }
        super.onDetachedFromWindow();
    }
}
