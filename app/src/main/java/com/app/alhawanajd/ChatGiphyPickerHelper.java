package com.app.alhawanajd;

import android.app.Activity;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.app.model.GiphyResponse;
import com.app.utils.Constants;
import com.app.utils.api.ApiClient;
import com.app.utils.api.GiphyApi;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Chat-only GIPHY / Stickers picker (separate from home comment sheet).
 * Tabs: GIPHY + Stickers. {@code openStickersTab=true} selects Stickers first.
 */
public final class ChatGiphyPickerHelper {

    public interface Listener {
        /** {@code isSticker} follows the tab active when the item was tapped. */
        void onGifSelected(@NonNull String originalUrl, int width, int height, boolean isSticker);
    }

    private static final int LIMIT = 10;
    private static final int OFFSET_STEP = 10;
    private static final String RATING = "g";
    private static final String BUNDLE = "messaging_non_clips";

    private ChatGiphyPickerHelper() {
    }

    public static void show(@NonNull Activity activity, boolean openStickersTab, @NonNull Listener listener) {
        int defaultHeight = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.65f);
        show(activity, defaultHeight, openStickersTab, listener);
    }

    public static void show(@NonNull Activity activity, int sheetHeightHintPx,
                            boolean openStickersTab, @NonNull Listener listener) {
        BottomSheetDialog dialog = new BottomSheetDialog(activity, R.style.VideoCommentNewDialog1);
        View sheet = LayoutInflater.from(activity).inflate(R.layout.bottom_sheet_chat_giphy_picker, null, false);
        dialog.setContentView(sheet);

        final int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
        final int sheetHeightPx = sheetHeightHintPx > 0
                ? sheetHeightHintPx
                : (int) (screenHeight * 0.65f);
        final View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        applyCommentSheetChrome(bottomSheet, sheet, sheetHeightPx);

        final BottomSheetBehavior<FrameLayout> behavior = dialog.getBehavior();
        behavior.setPeekHeight(sheetHeightPx);
        behavior.setSkipCollapsed(false);
        behavior.setHideable(true);
        behavior.setFitToContents(false);
        behavior.setHalfExpandedRatio(0.7f);
        behavior.setExpandedOffset(Math.max(0, screenHeight - sheetHeightPx));
        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        // Default locked — unlock only when user touches header (search / handle / tabs)
        behavior.setDraggable(false);
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheetView, int newState) {
                // Keep fixed peek height; allow HIDDEN (dismiss) from header drag
                if (newState == BottomSheetBehavior.STATE_EXPANDED
                        || newState == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                    behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
                if (newState == BottomSheetBehavior.STATE_COLLAPSED
                        || newState == BottomSheetBehavior.STATE_HIDDEN) {
                    behavior.setDraggable(false);
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheetView, float slideOffset) {
            }
        });

        LinearLayout headerLay = sheet.findViewById(R.id.giphyHeaderLay);
        View handle = sheet.findViewById(R.id.giphySheetHandle);
        EditText edtSearch = sheet.findViewById(R.id.edtGiphySearch);
        TabLayout tabs = sheet.findViewById(R.id.giphyTabs);
        RecyclerView recycler = sheet.findViewById(R.id.giphyRecycler);
        ProgressBar progress = sheet.findViewById(R.id.giphyProgress);
        TextView empty = sheet.findViewById(R.id.giphyEmpty);

        // Swipe down anywhere on header (handle / search / GIPHY+STICKERS tabs) closes sheet.
        // Touching the GIF grid never closes — only scrolls items.
        bindHeaderSwipeToDismiss(headerLay, dialog, behavior);
        bindHeaderSwipeToDismiss(handle, dialog, behavior);
        bindHeaderSwipeToDismiss(edtSearch, dialog, behavior);
        bindHeaderSwipeToDismiss(tabs, dialog, behavior);
        recycler.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                behavior.setDraggable(false);
            }
            return false;
        });

        tabs.addTab(tabs.newTab().setText(R.string.giphy));
        tabs.addTab(tabs.newTab().setText(R.string.stickers));

        final boolean[] stickersTab = {openStickersTab};

        List<GiphyResponse.GifItem> items = new ArrayList<>();
        GiphyGridAdapter adapter = new GiphyGridAdapter(items, item -> {
            String url = item.getOriginalUrl();
            if (!TextUtils.isEmpty(url)) {
                listener.onGifSelected(url, item.getOriginalWidth(), item.getOriginalHeight(), stickersTab[0]);
                dialog.dismiss();
            }
        });
        StaggeredGridLayoutManager grid = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        grid.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS);
        recycler.setLayoutManager(grid);
        // Nested scroll off so BottomSheet does not steal GIF flings
        recycler.setNestedScrollingEnabled(false);
        ViewCompat.setNestedScrollingEnabled(recycler, false);
        recycler.setOverScrollMode(View.OVER_SCROLL_NEVER);
        recycler.setHasFixedSize(false);
        recycler.setItemAnimator(null);
        recycler.setAdapter(adapter);
        final String[] query = {""};
        final int[] offset = {0};
        final boolean[] loading = {false};
        final boolean[] hasMore = {true};
        final Call<?>[] inFlight = {null};
        Handler searchHandler = new Handler(Looper.getMainLooper());
        final Runnable[] searchRunnable = {null};

        GiphyApi api = ApiClient.getGiphyClient().create(GiphyApi.class);

        final Runnable[] loadRef = {null};
        loadRef[0] = () -> {
            if (loading[0] || !hasMore[0]) return;
            loading[0] = true;
            if (inFlight[0] != null) {
                inFlight[0].cancel();
            }
            final boolean isRefresh = offset[0] == 0;
            if (isRefresh) {
                progress.setVisibility(View.VISIBLE);
            }
            empty.setVisibility(View.GONE);
            String q = query[0] != null ? query[0].trim() : "";
            final int requestOffset = offset[0];
            Call<GiphyResponse> call;
            if (TextUtils.isEmpty(q)) {
                call = stickersTab[0]
                        ? api.trendingStickers(Constants.KEY_GIPHY_COMMENTS, LIMIT, requestOffset, RATING, BUNDLE)
                        : api.trendingGifs(Constants.KEY_GIPHY_COMMENTS, LIMIT, requestOffset, RATING, BUNDLE);
            } else {
                call = stickersTab[0]
                        ? api.searchStickers(Constants.KEY_GIPHY_COMMENTS, q, LIMIT, requestOffset, RATING, BUNDLE)
                        : api.searchGifs(Constants.KEY_GIPHY_COMMENTS, q, LIMIT, requestOffset, RATING, BUNDLE);
            }
            inFlight[0] = call;
            call.enqueue(new Callback<GiphyResponse>() {
                @Override
                public void onResponse(@NonNull Call<GiphyResponse> call, @NonNull Response<GiphyResponse> response) {
                    loading[0] = false;
                    progress.setVisibility(View.GONE);
                    List<GiphyResponse.GifItem> page = response.isSuccessful() && response.body() != null
                            ? response.body().getData()
                            : new ArrayList<>();
                    if (isRefresh) {
                        items.clear();
                    }
                    int start = items.size();
                    items.addAll(page);
                    if (isRefresh) {
                        adapter.notifyDataSetChanged();
                    } else if (!page.isEmpty()) {
                        adapter.notifyItemRangeInserted(start, page.size());
                    }
                    hasMore[0] = page.size() >= LIMIT;
                    if (hasMore[0]) {
                        offset[0] = requestOffset + OFFSET_STEP;
                    }
                    empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                }

                @Override
                public void onFailure(@NonNull Call<GiphyResponse> call, @NonNull Throwable t) {
                    if (call.isCanceled()) return;
                    loading[0] = false;
                    progress.setVisibility(View.GONE);
                    if (isRefresh) {
                        items.clear();
                        adapter.notifyDataSetChanged();
                        empty.setVisibility(View.VISIBLE);
                    }
                }
            });
        };

        Runnable resetAndLoad = () -> {
            offset[0] = 0;
            hasMore[0] = true;
            loading[0] = false;
            if (inFlight[0] != null) {
                inFlight[0].cancel();
                inFlight[0] = null;
            }
            items.clear();
            adapter.notifyDataSetChanged();
            loadRef[0].run();
        };

        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0 || loading[0] || !hasMore[0]) return;
                int[] lastVisible = grid.findLastVisibleItemPositions(null);
                int maxLast = 0;
                for (int pos : lastVisible) {
                    if (pos > maxLast) maxLast = pos;
                }
                if (maxLast >= items.size() - 4) {
                    loadRef[0].run();
                }
            }
        });

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                stickersTab[0] = tab.getPosition() == 1;
                resetAndLoad.run();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        edtSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                query[0] = edtSearch.getText() != null ? edtSearch.getText().toString() : "";
                resetAndLoad.run();
                return true;
            }
            return false;
        });
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable[0] != null) {
                    searchHandler.removeCallbacks(searchRunnable[0]);
                }
                searchRunnable[0] = () -> {
                    query[0] = s != null ? s.toString() : "";
                    resetAndLoad.run();
                };
                searchHandler.postDelayed(searchRunnable[0], 400);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        dialog.setOnShowListener(d -> {
            Window window = dialog.getWindow();
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.dimAmount = 0f;
                window.setAttributes(lp);
                WindowCompat.setDecorFitsSystemWindows(window, false);
            }
            View bottom = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            applyCommentSheetChrome(bottom, sheet, sheetHeightPx);
            if (bottom != null) {
                BottomSheetBehavior.from(bottom).setPeekHeight(sheetHeightPx);
                BottomSheetBehavior.from(bottom).setDraggable(false);
                BottomSheetBehavior.from(bottom).setHideable(true);
                BottomSheetBehavior.from(bottom).setState(BottomSheetBehavior.STATE_COLLAPSED);
            }
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);
            View content = dialog.findViewById(android.R.id.content);
            if (content != null) {
                content.setBackgroundColor(Color.TRANSPARENT);
            }
        });

        // Select initial tab without double-loading: selectTab fires onTabSelected → resetAndLoad
        if (openStickersTab && tabs.getTabCount() > 1) {
            TabLayout.Tab stickers = tabs.getTabAt(1);
            if (stickers != null) {
                stickers.select();
            } else {
                resetAndLoad.run();
            }
        } else {
            resetAndLoad.run();
        }
        dialog.show();
    }

    /**
     * Swipe-down from header areas (search, handle, GIPHY/STICKERS tabs) dismisses the sheet.
     * TabLayout eats nested BottomSheet drags, so we drive dismiss manually here.
     */
    private static void bindHeaderSwipeToDismiss(View target, BottomSheetDialog dialog,
                                                 BottomSheetBehavior<?> behavior) {
        if (target == null || dialog == null || behavior == null) return;
        final float[] downRawY = {0f};
        final float[] downRawX = {0f};
        final boolean[] dragging = {false};
        final int touchSlop = ViewConfiguration.get(target.getContext()).getScaledTouchSlop();

        target.setOnTouchListener((v, event) -> {
            View sheetView = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRawY[0] = event.getRawY();
                    downRawX[0] = event.getRawX();
                    dragging[0] = false;
                    behavior.setDraggable(true);
                    return false;
                case MotionEvent.ACTION_MOVE: {
                    float dy = event.getRawY() - downRawY[0];
                    float dx = Math.abs(event.getRawX() - downRawX[0]);
                    if (!dragging[0] && dy > touchSlop && dy > dx) {
                        dragging[0] = true;
                        behavior.setDraggable(true);
                    }
                    if (dragging[0] && sheetView != null) {
                        sheetView.setTranslationY(Math.max(0f, dy));
                        return true; // consume so tabs don't switch while dismissing
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (dragging[0] && sheetView != null) {
                        float dy = event.getRawY() - downRawY[0];
                        float threshold = Math.max(touchSlop * 6f, sheetView.getHeight() * 0.12f);
                        if (dy > threshold) {
                            dialog.dismiss();
                        } else {
                            sheetView.animate().translationY(0f).setDuration(180).start();
                        }
                        dragging[0] = false;
                        behavior.setDraggable(false);
                        return true;
                    }
                    if (sheetView != null) {
                        sheetView.setTranslationY(0f);
                    }
                    behavior.setDraggable(false);
                    return false;
                }
                default:
                    return false;
            }
        });
    }

    /** Match comments sheet: transparent container so rounded white body + 60dp gap show correctly. */
    private static void applyCommentSheetChrome(View bottomSheet, View sheet, int sheetHeightPx) {
        if (bottomSheet != null) {
            bottomSheet.setBackgroundColor(Color.TRANSPARENT);
            bottomSheet.setBackground(null);
            ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
            if (lp != null) {
                lp.height = sheetHeightPx;
                bottomSheet.setLayoutParams(lp);
            }
            bottomSheet.setPadding(0, 0, 0, 0);
            if (bottomSheet instanceof ViewGroup) {
                ((ViewGroup) bottomSheet).setClipToPadding(false);
                ((ViewGroup) bottomSheet).setClipChildren(false);
            }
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
        if (sheet != null) {
            sheet.setBackgroundColor(Color.TRANSPARENT);
            sheet.setPadding(0, 0, 0, 0);
            if (sheet.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params =
                        (ViewGroup.MarginLayoutParams) sheet.getLayoutParams();
                params.setMargins(0, 0, 0, 0);
                params.bottomMargin = 0;
                sheet.setLayoutParams(params);
            }
        }
    }

    private static final class GiphyGridAdapter extends RecyclerView.Adapter<GiphyGridAdapter.Holder> {
        interface Click {
            void onClick(GiphyResponse.GifItem item);
        }

        private final List<GiphyResponse.GifItem> data;
        private final Click click;

        GiphyGridAdapter(List<GiphyResponse.GifItem> data, Click click) {
            this.data = data;
            this.click = click;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_giphy, parent, false);
            StaggeredGridLayoutManager.LayoutParams lp =
                    new StaggeredGridLayoutManager.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setFullSpan(false);
            view.setLayoutParams(lp);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            GiphyResponse.GifItem item = data.get(position);
            int padding = Math.round(12f * holder.itemView.getResources().getDisplayMetrics().density);
            int screenW = holder.itemView.getResources().getDisplayMetrics().widthPixels;
            int cellW = Math.max(1, (screenW - padding) / 2);
            float ratio = item.getAspectRatio();
            int cellH = Math.max(Math.round(80f * holder.itemView.getResources().getDisplayMetrics().density),
                    Math.round(cellW * ratio));
            // Cap extreme tall GIFs so one item does not dominate the sheet.
            int maxH = Math.round(cellW * 2.2f);
            if (cellH > maxH) cellH = maxH;

            ViewGroup.LayoutParams lp = holder.itemView.getLayoutParams();
            if (!(lp instanceof StaggeredGridLayoutManager.LayoutParams)) {
                lp = new StaggeredGridLayoutManager.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, cellH);
                ((StaggeredGridLayoutManager.LayoutParams) lp).setFullSpan(false);
            } else {
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                lp.height = cellH;
            }
            holder.itemView.setLayoutParams(lp);

            ViewGroup.LayoutParams imgLp = holder.img.getLayoutParams();
            if (imgLp != null) {
                imgLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                imgLp.height = cellH - holder.itemView.getPaddingTop() - holder.itemView.getPaddingBottom();
                holder.img.setLayoutParams(imgLp);
            }
            holder.img.setScaleType(ImageView.ScaleType.FIT_XY);
            holder.img.setAdjustViewBounds(false);
            Glide.with(holder.img.getContext())
                    .asGif()
                    .load(item.getPreviewUrl())
                    .apply(new RequestOptions()
                            .override(cellW, cellH)
                            .fitCenter()
                            .diskCacheStrategy(DiskCacheStrategy.DATA))
                    .into(holder.img);
            holder.itemView.setOnClickListener(v -> click.onClick(item));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static final class Holder extends RecyclerView.ViewHolder {
            final ImageView img;

            Holder(@NonNull View itemView) {
                super(itemView);
                img = itemView.findViewById(R.id.imgGiphy);
            }
        }
    }
}
