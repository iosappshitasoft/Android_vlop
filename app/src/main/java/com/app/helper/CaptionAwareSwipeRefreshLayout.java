package com.app.helper;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.alhawanajd.R;

/**
 * SwipeRefresh that does not steal vertical drags starting on the video caption.
 * Scroll-up on the description was triggering pull-to-refresh / first-page reload.
 */
public class CaptionAwareSwipeRefreshLayout extends SwipeRefreshLayout {

    private boolean captionGesture;

    public CaptionAwareSwipeRefreshLayout(@NonNull Context context) {
        super(context);
    }

    public CaptionAwareSwipeRefreshLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                captionGesture = isTouchOnVisibleCaption(ev);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                captionGesture = false;
                break;
            default:
                break;
        }
        if (captionGesture) {
            // Never start pull-to-refresh while dragging the caption (up or down).
            return false;
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (captionGesture) {
            if (ev.getActionMasked() == MotionEvent.ACTION_UP
                    || ev.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                captionGesture = false;
            }
            return false;
        }
        return super.onTouchEvent(ev);
    }

    private boolean isTouchOnVisibleCaption(MotionEvent ev) {
        RecyclerView rv = findVideoRecycler(this);
        if (rv != null) {
            for (int i = 0; i < rv.getChildCount(); i++) {
                View item = rv.getChildAt(i);
                View caption = item.findViewById(R.id.descriptionScroll);
                if (caption instanceof MaxHeightNestedScrollView
                        && ((MaxHeightNestedScrollView) caption).containsMotionEvent(ev)) {
                    return true;
                }
            }
            return false;
        }
        // Fallback: any visible descriptionScroll under this tree.
        return findCaptionUnderTouch(this, ev) != null;
    }

    @Nullable
    private RecyclerView findVideoRecycler(View root) {
        if (root instanceof RecyclerView) {
            return (RecyclerView) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                RecyclerView found = findVideoRecycler(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Nullable
    private View findCaptionUnderTouch(View root, MotionEvent ev) {
        if (root.getId() == R.id.descriptionScroll
                && root instanceof MaxHeightNestedScrollView
                && ((MaxHeightNestedScrollView) root).containsMotionEvent(ev)) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findCaptionUnderTouch(group.getChildAt(i), ev);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
