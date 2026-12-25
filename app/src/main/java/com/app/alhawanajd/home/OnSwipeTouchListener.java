package com.app.alhawanajd.home;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;


import com.google.android.exoplayer2.ui.StyledPlayerView;

public class OnSwipeTouchListener implements View.OnTouchListener {

    private final GestureDetector gestureDetector;
    private final ScaleGestureDetector scaleGestureDetector;
    private long swipeData = 0;

    // Zoom related variables
    private View videoSurfaceView;
    private float scaleFactor = 1.0f;
    private static final float MIN_ZOOM = 0.1f;
    private static final float MAX_ZOOM = 3.0f;

    // Long press for 2x speed variables
    private Handler longPressHandler;
    private Runnable longPressRunnable;
    private boolean isLongPressing = false;
    private boolean isSpeedChanged = false;
    private static final long LONG_PRESS_TIMEOUT = 500; // 500ms for long press
    private float initialTouchX = 0f;
    private float initialTouchY = 0f;
    private float initialRawX = 0f;
    private float initialRawY = 0f;
    /** Long-press cancel slop (videos). Photo lock uses scaledTouchSlop so RV cannot win first. */
    private static final float TOUCH_SLOP = 50f;
    private final int scaledTouchSlop;
    private final float easySwipeDistancePx;
    /** View that received the current gesture (for long-press side checks). */
    private View touchTargetView;

    /**
     * Photo slideshow: allow gentle horizontal drag (not only fast fling) to change image.
     * Videos keep default fling-only behavior when false.
     */
    private boolean easyHorizontalSwipe = false;
    private boolean horizontalDragActive = false;
    private boolean horizontalSwipeHandled = false;

    public OnSwipeTouchListener(Context context) {
        gestureDetector = new GestureDetector(context, new GestureListener());
        scaleGestureDetector = new ScaleGestureDetector(context, new ScaleListener());
        longPressHandler = new Handler(Looper.getMainLooper());
        ViewConfiguration vc = ViewConfiguration.get(context);
        scaledTouchSlop = Math.max(vc.getScaledTouchSlop(), 1);
        // Soft distance (~20dp) so light left/right drag changes photo without a hard fling
        float density = context.getResources().getDisplayMetrics().density;
        easySwipeDistancePx = 20f * density;
    }

    /** Enable soft left/right swipe (photo carousel). No-op for normal video feed. */
    public void setEasyHorizontalSwipe(boolean enabled) {
        this.easyHorizontalSwipe = enabled;
    }

    /**
     * When a parent intercepts a gesture that started on a child (e.g. like button),
     * re-seed down coords so photo swipe still measures correctly.
     */
    public void seedGestureDown(float rawX, float rawY) {
        initialRawX = rawX;
        initialRawY = rawY;
        initialTouchX = rawX;
        initialTouchY = rawY;
        horizontalDragActive = false;
        horizontalSwipeHandled = false;
    }

    public boolean isEasyHorizontalSwipe() {
        return easyHorizontalSwipe;
    }

    // Constructor with video surface view for zoom functionality
    public OnSwipeTouchListener(Context context, View videoSurfaceView) {
        this(context);
        this.videoSurfaceView = videoSurfaceView;
    }

    // Set the long value to pass during swipe
    public void setSwipeData(long swipeData) {
        this.swipeData = swipeData;
    }

    // Set video surface view for zoom functionality
    public void setVideoSurfaceView(StyledPlayerView videoSurfaceView) {
        this.videoSurfaceView = videoSurfaceView;
    }

    @Override
    public boolean onTouch(final View view, final MotionEvent motionEvent) {
        touchTargetView = view;
        // Handle scale gesture first
        boolean scaleHandled = scaleGestureDetector.onTouchEvent(motionEvent);

        // Handle long press for 2x speed
        handleLongPressForSpeed(view, motionEvent);

        // Photo: track soft horizontal drag so parent RV doesn't steal the gesture
        boolean photoSwipe = handleEasyHorizontalSwipe(view, motionEvent);

        // Request parent to not intercept touch events during scaling or long pressing
        if (scaleGestureDetector.isInProgress() || isLongPressing || horizontalDragActive) {
            if (view.getParent() != null) {
                view.getParent().requestDisallowInterceptTouchEvent(true);
            }
        } else {
            // Check for touch event end to reset parent intercept
            if (motionEvent.getAction() == MotionEvent.ACTION_UP ||
                    motionEvent.getAction() == MotionEvent.ACTION_CANCEL) {
                if (view.getParent() != null) {
                    view.getParent().requestDisallowInterceptTouchEvent(false);
                }
            }
        }

        // If not scaling and not long pressing, handle other gestures
        if (!scaleGestureDetector.isInProgress() && !isLongPressing) {
            boolean gesture = gestureDetector.onTouchEvent(motionEvent);
            return gesture || scaleHandled || photoSwipe || horizontalDragActive;
        }

        return scaleHandled || isLongPressing || photoSwipe;
    }

    /** Soft L/R photo swipe — lock parents early so the feed cannot steal and jump items. */
    private boolean handleEasyHorizontalSwipe(View view, MotionEvent motionEvent) {
        if (!easyHorizontalSwipe || isLongPressing || isSpeedChanged
                || scaleGestureDetector.isInProgress()) {
            return false;
        }
        switch (motionEvent.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                horizontalDragActive = false;
                horizontalSwipeHandled = false;
                break;
            case MotionEvent.ACTION_MOVE: {
                // Prefer raw coords so child offsets / bringToFront do not distort dx
                float dx = motionEvent.getRawX() - initialRawX;
                float dy = motionEvent.getRawY() - initialRawY;
                float absDx = Math.abs(dx);
                float absDy = Math.abs(dy);

                // Lock as soon as system touch-slop says horizontal — before RV/PagerSnap steals
                if (!horizontalDragActive
                        && absDx > scaledTouchSlop
                        && absDx > absDy) {
                    horizontalDragActive = true;
                    cancelLongPress();
                    disallowParentIntercept(view);
                }

                if (horizontalDragActive) {
                    disallowParentIntercept(view);
                    // Fire once during drag (not only on UP) so CANCEL after parent fight cannot skip
                    if (!horizontalSwipeHandled
                            && absDx >= easySwipeDistancePx
                            && absDx > absDy) {
                        horizontalSwipeHandled = true;
                        if (dx > 0) {
                            onSwipeRight(swipeData);
                        } else {
                            onSwipeLeft(swipeData);
                        }
                    }
                    return true;
                }
                return false;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                boolean consumed = horizontalDragActive || horizontalSwipeHandled;
                // If drag was horizontal but short, still try one step on finger-up
                if (motionEvent.getActionMasked() == MotionEvent.ACTION_UP
                        && horizontalDragActive
                        && !horizontalSwipeHandled) {
                    float dx = motionEvent.getRawX() - initialRawX;
                    float dy = motionEvent.getRawY() - initialRawY;
                    if (Math.abs(dx) >= easySwipeDistancePx && Math.abs(dx) > Math.abs(dy)) {
                        horizontalSwipeHandled = true;
                        if (dx > 0) {
                            onSwipeRight(swipeData);
                        } else {
                            onSwipeLeft(swipeData);
                        }
                        consumed = true;
                    }
                }
                horizontalDragActive = false;
                return consumed;
            }
        }
        return false;
    }

    /** Block RecyclerView / snap helper / nested parents for this gesture. */
    private void disallowParentIntercept(View view) {
        ViewParent parent = view != null ? view.getParent() : null;
        while (parent != null) {
            parent.requestDisallowInterceptTouchEvent(true);
            parent = parent.getParent();
        }
    }

    private void handleLongPressForSpeed(View view, MotionEvent motionEvent) {
        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_DOWN:
                initialTouchX = motionEvent.getX();
                initialTouchY = motionEvent.getY();
                initialRawX = motionEvent.getRawX();
                initialRawY = motionEvent.getRawY();

                // Check if touch is on the left side of the view
                if (isLeftSideTouch(view, motionEvent)) {
                    startLongPressTimer();
                }
                break;

            case MotionEvent.ACTION_MOVE:
                // Cancel long press if user moves finger too much
                if (longPressRunnable != null) {
                    float deltaX = Math.abs(motionEvent.getX() - initialTouchX);
                    float deltaY = Math.abs(motionEvent.getY() - initialTouchY);

                    if (deltaX > TOUCH_SLOP || deltaY > TOUCH_SLOP) {
                        cancelLongPress();
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                cancelLongPress();
                if (isSpeedChanged) {
                    onSpeedChangeEnd(); // Reset to normal speed
                    isSpeedChanged = false;
                }
                isLongPressing = false;
                break;
        }
    }

    private boolean isLeftSideTouch(View view, MotionEvent motionEvent) {
        float touchX = motionEvent.getX();
        float viewWidth = view.getWidth();

        // Check if layout is RTL
        boolean isRTL = view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

        if (isRTL) {
            // For RTL, long press should work on right side (which is the start side in RTL)
            return touchX > (viewWidth * 0.5f);
        } else {
            // For LTR, long press works on left side
            return touchX < (viewWidth * 0.5f);
        }
    }

    private void startLongPressTimer() {
        if (longPressRunnable != null) {
            longPressHandler.removeCallbacks(longPressRunnable);
        }

        longPressRunnable = new Runnable() {
            @Override
            public void run() {
                // Long press detected on left side
                isLongPressing = true;
                isSpeedChanged = true;
                onSpeedChangeStart(); // Change to 2x speed
            }
        };

        longPressHandler.postDelayed(longPressRunnable, LONG_PRESS_TIMEOUT);
    }

    private void cancelLongPress() {
        if (longPressRunnable != null) {
            longPressHandler.removeCallbacks(longPressRunnable);
            longPressRunnable = null;
        }
    }

    private final class GestureListener extends GestureDetector.SimpleOnGestureListener {

        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onSingleTapConfirmed(MotionEvent e) {
            // Don't trigger single tap if we're in speed change mode
            if (!isSpeedChanged) {
                singleTab();
            }
            return true;
        }

        @Override
        public boolean onDoubleTap(MotionEvent e) {
            // Don't trigger double tap if we're in speed change mode
            if (!isSpeedChanged) {
                doubleTab();
            }
            return true;
        }

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public void onLongPress(MotionEvent e) {
            View sideView = touchTargetView != null ? touchTargetView : videoSurfaceView;
            // Preserve old left-side hold → 2x speed; open options sheet elsewhere
            if (sideView != null && isLeftSideTouch(sideView, e)) {
                return;
            }
            if (!isSpeedChanged) {
                onVideoLongPress();
            }
        }

        // Detect swipe direction and call appropriate method
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            // Don't trigger swipe if we're in speed change mode
            if (isSpeedChanged || isLongPressing) {
                return false;
            }
            // Photo mode uses distance swipe on ACTION_UP only — never also fling
            // (both firing was skipping / jumping multiple photos)
            if (easyHorizontalSwipe) {
                return horizontalSwipeHandled;
            }
            if (horizontalSwipeHandled) {
                return true;
            }

            boolean result = false;

            try {
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();

                if (Math.abs(diffX) > Math.abs(diffY)) {
                    // Horizontal swipe (videos — unchanged)
                    if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        horizontalSwipeHandled = true;
                        if (diffX > 0) {
                            onSwipeRight(swipeData);
                        } else {
                            onSwipeLeft(swipeData);
                        }
                        result = true;
                    }
                } else {
                    // Vertical swipe
                    if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffY > 0) {
                            onSwipeDown();
                        } else {
                            onSwipeUp();
                        }
                        result = true;
                    }
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }

            return result;
        }
    }

    // Scale gesture listener for pinch zoom
    private final class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();

            // Limit zoom range
            scaleFactor = Math.min(scaleFactor, MAX_ZOOM);

            // Apply scale to the video surface view
            if (videoSurfaceView != null) {
                videoSurfaceView.setScaleX(scaleFactor);
                videoSurfaceView.setScaleY(scaleFactor);
                onZoomChanged(scaleFactor); // Callback for zoom change
            }

            return true;
        }

        @Override
        public boolean onScaleBegin(ScaleGestureDetector detector) {
            // Cancel long press if scaling starts
            cancelLongPress();
            onZoomStart();
            return true;
        }

        @Override
        public void onScaleEnd(ScaleGestureDetector detector) {
            // Auto-reset zoom out to normal size when user lifts fingers
            if (scaleFactor < 1.0f) {
                animateZoomToNormal();
            }
            onZoomEnd();
        }
    }

    // Zoom utility methods
    public void resetZoom() {
        scaleFactor = 1.0f;
        if (videoSurfaceView != null) {
            videoSurfaceView.setScaleX(scaleFactor);
            videoSurfaceView.setScaleY(scaleFactor);
            onZoomChanged(scaleFactor);
        }
    }

    // Animate zoom to normal size (for zoom out auto-reset)
    private void animateZoomToNormal() {
        if (videoSurfaceView == null) return;

        // Create smooth animation back to normal size
        videoSurfaceView.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(300) // 300ms animation
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        scaleFactor = 1.0f;
                        onZoomChanged(scaleFactor);
                    }
                })
                .start();
    }

    public float getCurrentZoom() {
        return scaleFactor;
    }

    public void setZoom(float zoom) {
        scaleFactor = Math.max(MIN_ZOOM, Math.min(zoom, MAX_ZOOM));
        if (videoSurfaceView != null) {
            videoSurfaceView.setScaleX(scaleFactor);
            videoSurfaceView.setScaleY(scaleFactor);
            onZoomChanged(scaleFactor);
        }
    }

    // Speed control utility methods
    public boolean isInSpeedMode() {
        return isSpeedChanged;
    }

    public void forceStopSpeedMode() {
        cancelLongPress();
        if (isSpeedChanged) {
            onSpeedChangeEnd();
            isSpeedChanged = false;
        }
        isLongPressing = false;
    }

    // Methods to override
    public void onSwipeRight(long data) {}
    public void onSwipeLeft(long data) {}
    public void onSwipeUp() {}
    public void onSwipeDown() {}
    public void doubleTab() {}
    public void singleTab() {}

    // Zoom callback methods to override
    public void onZoomChanged(float zoomLevel) {}
    public void onZoomStart() {}
    public void onZoomEnd() {}

    // New speed change callback methods to override
    public void onSpeedChangeStart() {} // Called when long press triggers 2x speed
    public void onSpeedChangeEnd() {}   // Called when user releases and speed returns to normal

    /** Normal long-press (non left-side) — open HomeBottomDialog. Override in feed. */
    public void onVideoLongPress() {}
}
