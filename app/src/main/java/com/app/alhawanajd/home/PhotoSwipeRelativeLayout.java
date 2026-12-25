package com.app.alhawanajd.home;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.widget.RelativeLayout;

/**
 * Feed overlay root. When photo carousel mode is on, intercepts horizontal drags
 * so right-side icons / the vertical pager cannot steal left/right photo swipes.
 */
public class PhotoSwipeRelativeLayout extends RelativeLayout {

    private boolean photoSwipeEnabled = false;
    private OnSwipeTouchListener photoSwipeListener;
    private boolean interceptingHorizontal = false;
    private boolean seededForIntercept = false;
    private float downRawX;
    private float downRawY;
    private final int touchSlop;

    public PhotoSwipeRelativeLayout(Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public PhotoSwipeRelativeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public PhotoSwipeRelativeLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setPhotoSwipeEnabled(boolean enabled) {
        this.photoSwipeEnabled = enabled;
        if (!enabled) {
            interceptingHorizontal = false;
            seededForIntercept = false;
        }
    }

    public void setPhotoSwipeTouchListener(OnSwipeTouchListener listener) {
        this.photoSwipeListener = listener;
        setOnTouchListener(listener);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!photoSwipeEnabled || photoSwipeListener == null) {
            return super.onInterceptTouchEvent(ev);
        }

        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                interceptingHorizontal = false;
                seededForIntercept = false;
                downRawX = ev.getRawX();
                downRawY = ev.getRawY();
                break;
            case MotionEvent.ACTION_MOVE: {
                float dx = ev.getRawX() - downRawX;
                float dy = ev.getRawY() - downRawY;
                if (!interceptingHorizontal
                        && Math.abs(dx) > touchSlop
                        && Math.abs(dx) > Math.abs(dy)) {
                    interceptingHorizontal = true;
                    ViewParent parent = getParent();
                    while (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(true);
                        parent = parent.getParent();
                    }
                    return true;
                }
                break;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                interceptingHorizontal = false;
                seededForIntercept = false;
                break;
        }
        return interceptingHorizontal || super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (photoSwipeEnabled && photoSwipeListener != null && interceptingHorizontal) {
            if (!seededForIntercept) {
                // Gesture may have started on a child; re-seed from original DOWN
                photoSwipeListener.seedGestureDown(downRawX, downRawY);
                seededForIntercept = true;
            }
            photoSwipeListener.onTouch(this, event);
            if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                interceptingHorizontal = false;
                seededForIntercept = false;
            }
            return true;
        }
        if (photoSwipeEnabled && photoSwipeListener != null) {
            return photoSwipeListener.onTouch(this, event) || super.onTouchEvent(event);
        }
        return super.onTouchEvent(event);
    }
}
