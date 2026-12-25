package com.app.alhawanajd;

import static com.app.alhawanajd.App.dpToPx;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.textview.MaterialTextView;
import com.app.alhawanajd.App;
import com.app.alhawanajd.ChatActivity;
import com.app.alhawanajd.R;
import com.app.db.DBHelper;
import com.app.external.TimeAgo;
import com.app.alhawanajd.profile.OthersProfileActivity;
import com.app.helper.DmWebSocketHelper;
import com.app.helper.LocaleManager;
import com.app.helper.NetworkReceiver;
import com.app.livedata.MessageLiveModel;
import com.app.model.ChatResponse;
import com.app.model.GetSet;
import com.app.model.NotificationResponse;
import com.app.model.Report;
import com.app.model.dm.DmMessage;
import com.app.model.dm.DmUpdateStatusResponse;
import com.app.utils.AdminData;
import com.app.utils.AppUtils;
import com.app.utils.Constants;
import com.app.utils.SharedPref;
import com.app.utils.api.ApiClient;
import com.app.utils.api.ApiInterface;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


public class NotificationFragment extends Fragment {

    private static final String TAG = NotificationFragment.class.getSimpleName();

    private ImageView btnBack;
    private TextView txtTitle;
    private TextView txtSubTitle;
//    private ShimmerFrameLayout shimmerLayout;
    private ImageView btnSettings;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    String deleted_status;
    private Context mContext;
    ApiInterface apiInterface;
    LinearLayoutManager mLayoutManager;
    NotificationAdapter notificationAdapter;
    boolean isLoading = true;
    int visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold = 20, currentPage = 0;
    ArrayList<NotificationResponse.Result> listNotification = new ArrayList<>();
    ArrayList<NotificationResponse.Result> displayedNotifications = new ArrayList<>();
    private List<ChatResponse> messageList = new ArrayList<>();
    private ChatInboxAdapter chatAdapter;
    private MessageLiveModel liveModel;
    /** Prevents overlapping inbox API calls (onResume / tab / pull). */
    private boolean dmInboxLoading = false;
    private Call<com.app.model.dm.DmConversationListResponse> dmInboxCall;
    private final DmWebSocketHelper.Listener dmInboxSocketListener = new DmWebSocketHelper.Listener() {
        @Override
        public void onDmConnected() {
            // no-op
        }

        @Override
        public void onDmEvent(String event, JSONObject data) {
            if (!isAdded() || getActivity() == null) return;
            getActivity().runOnUiThread(() -> handleInboxDmSocketEvent(event, data));
        }

        @Override
        public void onDmClosed() {
            // no-op — helper reconnects
        }

        @Override
        public void onDmError(String description) {
            // no-op
        }
    };

    private LinearLayout tabMessages, tabAlerts;
    private TextView txtTabMessages, txtTabAlerts;
    private View indicatorMessages, indicatorAlerts;
    private View searchLay;
    private android.widget.EditText edtSearch;
    private String searchQuery = "";
    private View chipScroll;
    private TextView chipAll, chipSystem, chipBroadcast, chipAdvertisements;
    private SwipeRefreshLayout messagesSwipeRefresh;
    private RecyclerView messagesRecyclerView;
    private View notificationsHubLay;
    private View rowActivityFollowers;
    private View rowSystemNotifications;
    private boolean isMessagesTab = true;
    private String notifFilter = "all";

    private String from = "";

    public NotificationFragment() {
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    private void applyLayoutDirection(View view) {
        if (view == null) return;
        Context localeContext = mContext != null ? mContext : view.getContext();
        int direction = LocaleManager.isRtlLanguage(localeContext)
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR;
        view.setLayoutDirection(direction);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_notification, container, false);
        applyLayoutDirection(rootView);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        return rootView;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            from = getArguments().getString(Constants.TAG_FROM, "");
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;

            Toolbar toolbar = v.findViewById(R.id.toolbar);
            if (toolbar != null) {
                if ("mainactivity".equalsIgnoreCase(from)) {
                    // Apply padding ONLY for MainActivity
                    toolbar.setPadding(0, topInset, 0, 0);
                } else {
                    // No padding for other sources
                    toolbar.setPadding(0, 0, 0, 0);
                }
            }

            return insets;
        });
        findViews(view);
        initView();
    }

    private void findViews(View rootView) {
        btnBack = rootView.findViewById(R.id.btnBack);
//        shimmerLayout = rootView.findViewById(R.id.shimmerLayout);
//        txtTitle = rootView.findViewById(R.id.txtTitle);
        txtSubTitle = rootView.findViewById(R.id.txtSubTitle);
        btnSettings = rootView.findViewById(R.id.btnSettings);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullLay = rootView.findViewById(R.id.nullLay);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);
        tabMessages = rootView.findViewById(R.id.tabMessages);
        tabAlerts = rootView.findViewById(R.id.tabAlerts);
        searchLay = rootView.findViewById(R.id.searchLay);
        edtSearch = rootView.findViewById(R.id.edtSearch);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s != null ? s.toString().trim().toLowerCase(java.util.Locale.getDefault()) : "";
                    if (chatAdapter != null) {
                        chatAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }
        txtTabMessages = rootView.findViewById(R.id.txtTabMessages);
        txtTabAlerts = rootView.findViewById(R.id.txtTabAlerts);
        indicatorMessages = rootView.findViewById(R.id.indicatorMessages);
        indicatorAlerts = rootView.findViewById(R.id.indicatorAlerts);
        chipScroll = rootView.findViewById(R.id.chipScroll);
        chipAll = rootView.findViewById(R.id.chipAll);
        chipSystem = rootView.findViewById(R.id.chipSystem);
        chipBroadcast = rootView.findViewById(R.id.chipBroadcast);
        chipAdvertisements = rootView.findViewById(R.id.chipAdvertisements);
        messagesSwipeRefresh = rootView.findViewById(R.id.messagesSwipeRefresh);
        messagesRecyclerView = rootView.findViewById(R.id.messagesRecyclerView);
        notificationsHubLay = rootView.findViewById(R.id.notificationsHubLay);
        rowActivityFollowers = rootView.findViewById(R.id.rowActivityFollowers);
        rowSystemNotifications = rootView.findViewById(R.id.rowSystemNotifications);
    }

    private void initView() {
        nullLay.setVisibility(View.GONE);
//        shimmerLayout.setVisibility(View.GONE);

//        txtTitle.setText(mContext.getString(R.string.notification));


        if("mainactivity".equals(from)){
            btnBack.setVisibility(View.INVISIBLE);
        }
        else{
            btnBack.setVisibility(View.VISIBLE);
        }

        // Flip back icon in Arabic (RTL)
        btnBack.setRotation(LocaleManager.isRTL() ? 180 : 0);

        btnBack.setOnClickListener(v -> {
            App.preventMultipleClick(btnBack);
            if (getActivity() == null) return;
            // Pop fragment (e.g. from OthersProfile) or finish host activity
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
                if ("otherprofile".equals(from)) {
                    View container = getActivity().findViewById(R.id.fragment_container);
                    if (container != null) {
                        container.setVisibility(View.GONE);
                    }
                }
            } else {
                getActivity().onBackPressed();
            }
        });
        recyclerView.setHasFixedSize(true);
        swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(mContext, R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        mLayoutManager = new LinearLayoutManager(mContext);
        recyclerView.setLayoutManager(mLayoutManager);
        notificationAdapter = new NotificationAdapter(mContext, displayedNotifications);
        recyclerView.setAdapter(notificationAdapter);
        setupChatList();
        setupInboxTabs();

        float horizontalMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, mContext.getResources().getDisplayMetrics());
        float verticalMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, mContext.getResources().getDisplayMetrics());

        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                int position = parent.getChildViewHolder(view).getAbsoluteAdapterPosition();
                int itemCount = state.getItemCount();
                outRect.top = (int) verticalMargin;
                if (position == (itemCount - 1)) {
                    outRect.bottom = (int) verticalMargin;
                } else {
                    outRect.bottom = 0;
                }
                outRect.left = (int) horizontalMargin;
                outRect.right = (int) horizontalMargin;
            }
        });

        swipeRefresh(true);
        swipeRefreshLayout.setOnRefreshListener(() -> swipeRefresh(true));
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> selectInboxTab(true));
        }
        selectInboxTab(true);
    }

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getNotificationData(currentPage);
        }
    }

    private void getNotificationData(int currentPage) {

        if (NetworkReceiver.isConnected()) {

            HashMap<String, String> map = new HashMap<>();
            if (GetSet.getUserId() == null){
                map.put(Constants.TAG_USER_ID, "");
            }else {
                map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            }

            if (GetSet.getAuthToken() == null){
                map.put(Constants.TAG_TOKEN, "");
            }else {
                map.put(Constants.TAG_TOKEN, GetSet.getAuthToken());
            }

            map.put(Constants.TAG_LIMIT, "10");
            map.put(Constants.TAG_OFFSET, String.valueOf(currentPage));
            map.put(Constants.TAG_LANGUAGE_CODE, LocaleManager.isRtlLanguage(mContext) ? "ar" : "en");
            Timber.d("getNotifications(: params=> %s", App.getGsonPrettyInstance().toJson(map));

            retrofit2.Call<NotificationResponse> call = apiInterface.getNotifications(map);
            call.enqueue(new Callback<NotificationResponse>() {
                @Override
                public void onResponse(@NotNull retrofit2.Call<NotificationResponse> call, @NotNull Response<NotificationResponse> response) {
                    swipeRefreshLayout.setRefreshing(false);
                    if (response.isSuccessful()) {
                        NotificationResponse getResponse = response.body();
                        Timber.d("getNotifications response: %s",
                                App.getGsonPrettyInstance().toJson(getResponse));

//                        Timber.d("getNotifications response: %s", App.getGsonPrettyInstance().toJson(getResponse));
                        if (Objects.requireNonNull(getResponse).getStatus().equals(Constants.TAG_TRUE)) {


                            if (swipeRefreshLayout.isRefreshing() || currentPage == 0) {
                                listNotification.clear();
                            }

                            listNotification.addAll(getResponse.getResult());


                            applyNotificationFilter();
                            if (swipeRefreshLayout.isRefreshing()) {
                                swipeRefresh(false);
                                isLoading = true;
                            }
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(mContext, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                        setNullLay();
                    }
                }

                @Override
                public void onFailure
                        (@NotNull Call<NotificationResponse> call, @NotNull Throwable t) {
                    swipeRefreshLayout.setRefreshing(false);
                    call.cancel();
                    t.printStackTrace();
                }
            });
        } else {
            setNullLay();
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void setNullLay() {
        // Old alerts empty-state UI is hidden while the new notifications hub is shown
        if (isMessagesTab || (notificationsHubLay != null && notificationsHubLay.getVisibility() == View.VISIBLE)) {
            nullLay.setVisibility(View.GONE);
            return;
        }
        if (displayedNotifications.size() == 0) {
            nullImage.setVisibility(View.VISIBLE);
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_notification));
            nullLay.setVisibility(View.VISIBLE);
            nullText.setText(R.string.notification_empty);
            recyclerView.setVisibility(View.GONE);
        } else {
            nullImage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            nullLay.setVisibility(View.GONE);
        }
    }

    private void setupInboxTabs() {
        tabMessages.setOnClickListener(v -> selectInboxTab(true));
        tabAlerts.setOnClickListener(v -> selectInboxTab(false));
        chipAll.setOnClickListener(v -> selectChip("all"));
        chipSystem.setOnClickListener(v -> selectChip("system"));
        chipBroadcast.setOnClickListener(v -> selectChip("broadcast"));
        chipAdvertisements.setOnClickListener(v -> selectChip("advertisement"));
        if (rowActivityFollowers != null) {
            rowActivityFollowers.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                startActivity(new Intent(mContext, ActivityFeedActivity.class));
            });
        }
        if (rowSystemNotifications != null) {
            rowSystemNotifications.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                startActivity(new Intent(mContext, SystemNotificationsActivity.class));
            });
        }
    }

    private void selectInboxTab(boolean messages) {
        isMessagesTab = messages;
        int selectedColor = ContextCompat.getColor(mContext, R.color.colorWhite);
        int unselectedColor = Color.parseColor("#B0B8C8");
        tabMessages.setBackgroundResource(messages ? R.drawable.bg_inbox_tab_selected : 0);
        tabAlerts.setBackgroundResource(messages ? 0 : R.drawable.bg_inbox_tab_selected);
        txtTabMessages.setTextColor(messages ? selectedColor : unselectedColor);
        txtTabAlerts.setTextColor(messages ? unselectedColor : selectedColor);
        txtTabMessages.setTypeface(ResourcesCompat.getFont(mContext, messages ? R.font.outfit_semibold : R.font.outfit_medium));
        txtTabAlerts.setTypeface(ResourcesCompat.getFont(mContext, messages ? R.font.outfit_medium : R.font.outfit_semibold));
        if (searchLay != null) {
            searchLay.setVisibility(messages ? View.VISIBLE : View.GONE);
        }
        messagesSwipeRefresh.setVisibility(messages ? View.VISIBLE : View.GONE);
        // Keep old alerts list / empty state hidden — show new hub instead
        swipeRefreshLayout.setVisibility(View.GONE);
        // swipeRefreshLayout.setVisibility(messages ? View.GONE : View.VISIBLE); // OLD
        if (notificationsHubLay != null) {
            notificationsHubLay.setVisibility(messages ? View.GONE : View.VISIBLE);
        }
       // chipScroll.setVisibility(messages ? View.GONE : View.VISIBLE);
        if (messages) {
            nullLay.setVisibility(View.GONE);
            // Silent refresh — keep current rows visible (no clear → flicker)
            loadChatList(false);
        } else {
            nullLay.setVisibility(View.GONE);
            // OLD alerts list logic kept (list still loads); UI stays hidden behind notificationsHubLay
            applyNotificationFilter();
            if (listNotification.isEmpty()) {
                swipeRefresh(true);
            }
        }
    }

    private void selectChip(String filter) {
        notifFilter = filter;
        chipAll.setBackgroundResource(filter.equals("all") ? R.drawable.bg_inbox_chip_selected : R.drawable.bg_inbox_chip_unselected);
        chipSystem.setBackgroundResource(filter.equals("system") ? R.drawable.bg_inbox_chip_selected : R.drawable.bg_inbox_chip_unselected);
        chipBroadcast.setBackgroundResource(filter.equals("broadcast") ? R.drawable.bg_inbox_chip_selected : R.drawable.bg_inbox_chip_unselected);
        chipAdvertisements.setBackgroundResource(filter.equals("advertisement") ? R.drawable.bg_inbox_chip_selected : R.drawable.bg_inbox_chip_unselected);
        applyNotificationFilter();
    }

    private void applyNotificationFilter() {
        displayedNotifications.clear();
        for (NotificationResponse.Result item : listNotification) {
            if (matchesFilter(item)) {
                displayedNotifications.add(item);
            }
        }
        if (notificationAdapter != null) {
            notificationAdapter.notifyDataSetChanged();
        }
        setNullLay();
    }

    private boolean matchesFilter(NotificationResponse.Result item) {
        if (item == null) return false;
        String type = item.getType() == null ? "" : item.getType().toLowerCase();
        switch (notifFilter) {
            case "system":
                return type.contains("system") || type.contains("admin") || type.contains("alert")
                        || type.contains("notice") || type.contains("official");
            case "broadcast":
                return type.contains("broadcast") || type.contains("live") || type.contains("stream");
            case "advertisement":
                return type.contains("ad") || type.contains("promo") || type.contains("sponsor");
            default:
                return true;
        }
    }

    private void setupChatList() {
        liveModel = new ViewModelProvider(this).get(MessageLiveModel.class);
        chatAdapter = new ChatInboxAdapter();
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(mContext));
        messagesRecyclerView.setHasFixedSize(true);
        messagesRecyclerView.setItemAnimator(null); // avoid blink on DiffUtil rebind
        messagesRecyclerView.setAdapter(chatAdapter);
        messagesSwipeRefresh.setColorSchemeColors(ContextCompat.getColor(mContext, R.color.colorPrimary));
        messagesSwipeRefresh.setOnRefreshListener(() -> loadChatList(true));
        // First open — show admin stub only if list is empty, then fetch DMs
        loadChatList(false);
    }

    /**
     * @param userPull true = pull-to-refresh spinner; false = silent refresh (keep list visible).
     */
    private void loadChatList(boolean userPull) {
        // Never wipe DM rows before the API returns — that causes hide/show flicker.
        if (messageList.isEmpty()) {
            ensureAdminRowVisible();
        }
        fetchDmInboxList(userPull);
    }

    private void ensureAdminRowVisible() {
        ChatResponse adminChat = findAdminChatFromDb();
        if (adminChat == null) {
            adminChat = buildFallbackAdminChat();
        }
        messageList.clear();
        messageList.add(adminChat);
        if (chatAdapter != null) {
            chatAdapter.notifyDataSetChanged();
        }
    }

    /** Loads TikTok-style DM inbox; Admin row above stays from local DB. */
    private void fetchDmInboxList(boolean userPull) {
        if (!NetworkReceiver.isConnected()) {
            stopInboxRefreshing();
            return;
        }
        if (apiInterface == null) {
            apiInterface = ApiClient.getClient().create(ApiInterface.class);
        }
        if (GetSet.getUserId() == null || GetSet.getUserId().isEmpty()) {
            stopInboxRefreshing();
            return;
        }
        // Skip duplicate silent refresh while a request is in flight
        if (dmInboxLoading && !userPull) {
            return;
        }
        if (dmInboxCall != null) {
            dmInboxCall.cancel();
            dmInboxCall = null;
        }
        dmInboxLoading = true;
        // Only show swipe spinner for explicit pull — not onResume / tab switch
        if (userPull && messagesSwipeRefresh != null) {
            messagesSwipeRefresh.setRefreshing(true);
        } else if (messagesSwipeRefresh != null) {
            messagesSwipeRefresh.setRefreshing(false);
        }
        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("offset", 0);
        body.put("limit", 50);
        dmInboxCall = apiInterface.dmConversationList(body);
        dmInboxCall.enqueue(new Callback<com.app.model.dm.DmConversationListResponse>() {
            @Override
            public void onResponse(@NotNull Call<com.app.model.dm.DmConversationListResponse> call,
                                   @NotNull Response<com.app.model.dm.DmConversationListResponse> response) {
                dmInboxLoading = false;
                dmInboxCall = null;
                if (!isAdded() || call.isCanceled()) return;
                // Keep Admin at index 0; replace only DM rows after it.
                List<ChatResponse> next = new ArrayList<>();
                ChatResponse admin;
                if (!messageList.isEmpty()
                        && messageList.get(0).getChatType() != null
                        && messageList.get(0).getChatType().equals(Constants.TAG_ADMIN)) {
                    admin = messageList.get(0);
                } else {
                    admin = findAdminChatFromDb();
                    if (admin == null) {
                        admin = buildFallbackAdminChat();
                    }
                }
                next.add(admin);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getResult() != null) {
                    for (com.app.model.dm.DmConversationItem item : response.body().getResult()) {
                        if (item == null) continue;
                        next.add(com.app.model.dm.DmMapper.toInboxItem(item));
                    }
                }
                applyInboxListDiff(next);
                stopInboxRefreshing();
            }

            @Override
            public void onFailure(@NotNull Call<com.app.model.dm.DmConversationListResponse> call,
                                  @NotNull Throwable t) {
                dmInboxLoading = false;
                dmInboxCall = null;
                if (call.isCanceled()) return;
                Timber.e(t, "dmConversationList failed");
                stopInboxRefreshing();
            }
        });
    }

    private void stopInboxRefreshing() {
        if (messagesSwipeRefresh != null) {
            messagesSwipeRefresh.setRefreshing(false);
        }
    }

    /** Diff update — keeps visible rows stable instead of full notifyDataSetChanged blink. */
    private void applyInboxListDiff(List<ChatResponse> next) {
        if (chatAdapter == null) {
            messageList.clear();
            messageList.addAll(next);
            return;
        }
        final List<ChatResponse> oldList = new ArrayList<>(messageList);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return oldList.size();
            }

            @Override
            public int getNewListSize() {
                return next.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return TextUtils.equals(inboxItemKey(oldList.get(oldItemPosition)),
                        inboxItemKey(next.get(newItemPosition)));
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                ChatResponse a = oldList.get(oldItemPosition);
                ChatResponse b = next.get(newItemPosition);
                if (a == null || b == null) return a == b;
                return TextUtils.equals(a.getUserName(), b.getUserName())
                        && TextUtils.equals(a.getUserImage(), b.getUserImage())
                        && TextUtils.equals(a.getMessage(), b.getMessage())
                        && TextUtils.equals(a.getMessageType(), b.getMessageType())
                        && TextUtils.equals(a.getChatTime(), b.getChatTime())
                        && a.getUnreadCount() == b.getUnreadCount()
                        && a.getOnlineStatus() == b.getOnlineStatus()
                        && a.isMuted() == b.isMuted()
                        && a.isPinned() == b.isPinned()
                        && a.isBlocked() == b.isBlocked()
                        && a.isReported() == b.isReported();
            }
        });
        messageList.clear();
        messageList.addAll(next);
        diff.dispatchUpdatesTo(chatAdapter);
    }

    private static String inboxItemKey(ChatResponse chat) {
        if (chat == null) return "";
        if (chat.getChatType() != null && chat.getChatType().equals(Constants.TAG_ADMIN)) {
            return "admin";
        }
        if (!TextUtils.isEmpty(chat.getChatId())) {
            return "c:" + chat.getChatId();
        }
        return "u:" + (chat.getUserId() != null ? chat.getUserId() : "");
    }

    /** Keep AlHawaNajd Team row from local DB when present; do not surface other DB chats. */
    private ChatResponse findAdminChatFromDb() {
        try {
            List<ChatResponse> recents = DBHelper.getInstance(mContext).getAllRecentMessages();
            if (recents == null) return null;
            for (ChatResponse chat : recents) {
                if (chat != null && chat.getChatType() != null
                        && chat.getChatType().equals(Constants.TAG_ADMIN)) {
                    return chat;
                }
            }
        } catch (Exception e) {
            Timber.e(e, "findAdminChatFromDb");
        }
        return null;
    }

    private ChatResponse buildFallbackAdminChat() {
        ChatResponse admin = new ChatResponse();
        admin.setChatType(Constants.TAG_ADMIN);
        admin.setUserId(GetSet.getUserId());
        admin.setChatId(GetSet.getUserId());
        admin.setUserName(getString(R.string.app_name) + " " + getString(R.string.team));
        admin.setMessage("");
        admin.setMessageType(Constants.TAG_TEXT);
        admin.setChatTime("");
        return admin;
    }

    @Override
    public void onResume() {
        super.onResume();
        attachDmInboxSocket();
        if (isMessagesTab) {
            // Silent refresh — do not clear / hide existing inbox rows
            loadChatList(false);
        }
    }

    @Override
    public void onPause() {
        detachDmInboxSocket();
        super.onPause();
    }

    private void attachDmInboxSocket() {
        DmWebSocketHelper helper = DmWebSocketHelper.getInstance();
        helper.addListener(dmInboxSocketListener);
        // Recover if background left a stuck/half-dead DM socket; no-op when already open
        helper.ensureConnectedAfterForeground();
    }

    private void detachDmInboxSocket() {
        DmWebSocketHelper.getInstance().removeListener(dmInboxSocketListener);
    }

    /**
     * iOS-style instant inbox: patch row from socket when conversation exists;
     * full reload only if conversation is not in the list yet.
     */
    private void handleInboxDmSocketEvent(String event, JSONObject data) {
        if (!isAdded() || data == null || TextUtils.isEmpty(event)) return;
        if (!isMessagesTab) return;
        switch (event) {
            case Constants.DM_EVENT_MESSAGE_NEW:
                applyInboxIncomingPreview(data, false);
                break;
            case Constants.DM_EVENT_MESSAGE_ACK:
            case Constants.DM_EVENT_SHARE_ACK:
                applyInboxIncomingPreview(data, true);
                break;
            case Constants.DM_EVENT_MESSAGE_READ: {
                String cid = data.optString("conversation_id", "");
                if (!TextUtils.isEmpty(cid)) {
                    clearInboxUnread(cid);
                }
                break;
            }
            case Constants.DM_EVENT_PRESENCE: {
                // Socket 7 (server → client) — Logcat filter: DM_SOCKET
                DmWebSocketHelper.printSocket("presence (listen)", data);
                String userId = data.optString("user_id", "");
                boolean online = data.optBoolean("is_online", false)
                        || data.optBoolean("online", false)
                        || "online".equalsIgnoreCase(data.optString("status", ""));
                if (!TextUtils.isEmpty(userId)) {
                    updateInboxPresence(userId, online);
                }
                break;
            }
            default:
                break;
        }
    }

    private void applyInboxIncomingPreview(@NonNull JSONObject data, boolean fromSelfAck) {
        String conversationId = data.optString("conversation_id", "");
        JSONObject msgObj = data.optJSONObject("message");
        if (msgObj == null) msgObj = data.optJSONObject("result");
        if (TextUtils.isEmpty(conversationId) && msgObj != null) {
            conversationId = msgObj.optString("conversation_id", "");
        }
        if (TextUtils.isEmpty(conversationId)) {
            conversationId = data.optString("chat_id", "");
        }
        if (TextUtils.isEmpty(conversationId)) {
            loadChatList(false);
            return;
        }

        int index = findInboxIndexByConversationId(conversationId);
        if (index < 0) {
            // New conversation not in list yet — reload like iOS
            loadChatList(false);
            return;
        }

        ChatResponse chat = messageList.get(index);
        if (chat == null) {
            loadChatList(false);
            return;
        }

        String type = data.optString("type", "");
        String text = data.optString("text", "");
        String createdAt = data.optString("created_at", "");
        String senderId = data.optString("sender_id", "");
        if (msgObj != null) {
            if (TextUtils.isEmpty(type)) type = msgObj.optString("type", "");
            if (TextUtils.isEmpty(text)) text = msgObj.optString("text", "");
            if (TextUtils.isEmpty(createdAt)) createdAt = msgObj.optString("created_at", "");
            if (TextUtils.isEmpty(senderId)) senderId = msgObj.optString("sender_id", "");
        }
        String normalized = com.app.model.dm.DmMapper.normalizeType(type);
        chat.setMessageType(normalized);
        if (Constants.TAG_IMAGE.equals(normalized)
                || Constants.TAG_VIDEO.equals(normalized)
                || Constants.TAG_GIF.equals(normalized)
                || Constants.TAG_AUDIO.equals(normalized)
                || "sticker".equals(normalized)) {
            chat.setMessage("");
        } else {
            chat.setMessage(text != null ? text : "");
        }
        if (!TextUtils.isEmpty(createdAt)) {
            chat.setChatTime(createdAt);
        } else {
            chat.setChatTime(AppUtils.getCurrentUTCTime(mContext != null ? mContext : requireContext()));
        }
        chat.setSender_id(senderId);
        chat.setMessageId(data.optString("message_id",
                msgObj != null ? msgObj.optString("message_id", "") : ""));

        boolean mine = fromSelfAck
                || TextUtils.equals(senderId, GetSet.getUserId())
                || data.optBoolean("is_sender", false);
        if (mine) {
            chat.setUnreadCount(0);
        } else {
            boolean viewingThisChat = App.getCurrentActivity() instanceof ChatActivity
                    && conversationId.equals(((ChatActivity) App.getCurrentActivity()).getConversationId());
            if (!viewingThisChat) {
                chat.setUnreadCount(Math.max(0, chat.getUnreadCount()) + 1);
            }
        }

        // Move updated chat under Admin (+ pinned rows if this chat isn't pinned)
        messageList.remove(index);
        int insertAt = 0;
        if (!messageList.isEmpty()
                && messageList.get(0) != null
                && Constants.TAG_ADMIN.equals(messageList.get(0).getChatType())) {
            insertAt = 1;
        }
        if (!chat.isPinned()) {
            while (insertAt < messageList.size()) {
                ChatResponse row = messageList.get(insertAt);
                if (row != null
                        && !Constants.TAG_ADMIN.equals(row.getChatType())
                        && row.isPinned()) {
                    insertAt++;
                } else {
                    break;
                }
            }
        }
        messageList.add(Math.min(insertAt, messageList.size()), chat);
        int newIndex = Math.min(insertAt, messageList.size() - 1);
        if (chatAdapter != null) {
            if (index != newIndex) {
                chatAdapter.notifyItemMoved(index, newIndex);
            }
            chatAdapter.notifyItemChanged(newIndex);
        }
    }

    private int findInboxIndexByConversationId(String conversationId) {
        if (TextUtils.isEmpty(conversationId) || messageList == null) return -1;
        for (int i = 0; i < messageList.size(); i++) {
            ChatResponse c = messageList.get(i);
            if (c == null) continue;
            if (Constants.TAG_ADMIN.equals(c.getChatType())) continue;
            if (conversationId.equals(c.getChatId())) return i;
        }
        return -1;
    }

    private void clearInboxUnread(String conversationId) {
        int index = findInboxIndexByConversationId(conversationId);
        if (index < 0) return;
        ChatResponse chat = messageList.get(index);
        if (chat == null || chat.getUnreadCount() == 0) return;
        chat.setUnreadCount(0);
        if (chatAdapter != null) chatAdapter.notifyItemChanged(index);
    }

    private void updateInboxPresence(String userId, boolean online) {
        if (messageList == null || TextUtils.isEmpty(userId)) return;
        for (int i = 0; i < messageList.size(); i++) {
            ChatResponse c = messageList.get(i);
            if (c == null || Constants.TAG_ADMIN.equals(c.getChatType())) continue;
            if (userId.equals(c.getUserId()) || userId.equals(c.getReceiverId())) {
                if (c.getOnlineStatus() != online) {
                    c.setOnlineStatus(online);
                    if (chatAdapter != null) chatAdapter.notifyItemChanged(i);
                }
                break;
            }
        }
    }

    public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

        Context mContext;
        ArrayList<NotificationResponse.Result> listNotification;
        TimeAgo timeAgo;

        public NotificationAdapter(Context mContext, ArrayList<NotificationResponse.Result> listNotification) {
            this.mContext = mContext;
            this.listNotification = listNotification;
            timeAgo = new TimeAgo(mContext);
        }

        @NonNull
        @Override
        public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(mContext).inflate(R.layout.item_notification, parent, false);
            applyLayoutDirection(itemView);
            return new NotificationViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(@NonNull NotificationViewHolder holder, int pos) {
            int position = holder.getAbsoluteAdapterPosition();
            Glide.with(NotificationFragment.this)
                    .load(listNotification.get(position).getUserImage())
                    .placeholder(R.drawable.default_profile_image)
                    .into(holder.profileImage);
            holder.thumbNail.setPadding(dpToPx(mContext, 0), dpToPx(mContext, 0), dpToPx(mContext, 0), dpToPx(mContext, 0));
            String type = listNotification.get(position).getType();
            String videoThumb = listNotification.get(position).getVideoThumbnail();
            boolean showThumb = type != null
                    && !type.equalsIgnoreCase("follow")
                    && !TextUtils.isEmpty(videoThumb)
                    && !"null".equalsIgnoreCase(videoThumb.trim());
            holder.thumbNail.setVisibility(showThumb ? View.VISIBLE : View.GONE);
            if (showThumb) {
                holder.thumbNail.bringToFront();
                Glide.with(NotificationFragment.this)
                        .load(videoThumb)
                        .placeholder(R.drawable.novideo_placeholder)
                        .into(holder.thumbNail);
            }

            String[] name = listNotification.get(position).getUserName().split("_");
            deleted_status = listNotification.get(position).getDeleted_status();
            Log.d(TAG, "onBindViewHolderdelete: "+deleted_status);

            holder.userName.setText(name[0]);
            if (listNotification.get(position).getType().equals("like") ||
                    listNotification.get(position).getType().equals("gift") ||
                    listNotification.get(position).getType().equals("comment")) {
//                String sourceString = <"<b>"> + listNotification.get(position).getVideo_description() + "</b> ";


//                holder.comment.setText(listNotification.get(position).getMessage() +  " " + listNotification.get(position).getVideo_description());
                holder.comment.setText(getStyledText(listNotification.get(position).getMessage(), listNotification.get(position).getVideo_description(), " "));
            } else holder.comment.setText(listNotification.get(position).getMessage());

            holder.time.setText(AppUtils.getTimeAgo(mContext, listNotification.get(position).getTime()));

        }

        @NonNull
        public SpannableStringBuilder getStyledText(@NonNull String normalText,
                                                    @NonNull String boldText,
                                                    @NonNull String delimiter) {
            SpannableStringBuilder sb = new SpannableStringBuilder();
            if (TextUtils.isEmpty(normalText)) return sb;

            if (!TextUtils.isEmpty(boldText)) {
                sb.append(normalText).append(delimiter).append(boldText);
                final int start = normalText.length() + delimiter.length();
                final int end = start + boldText.length();
                final StyleSpan span = new StyleSpan(Typeface.BOLD);
                sb.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                sb.append(normalText);
            }
            return sb;
        }

        @Override
        public int getItemCount() {
            return listNotification.size();
        }

        public class NotificationViewHolder extends RecyclerView.ViewHolder {

            RoundedImageView profileImage;
            RoundedImageView thumbNail;
            LinearLayout notificationDetailLayout;
            MaterialTextView userName, comment, time;


            public NotificationViewHolder(@NonNull View itemView) {
                super(itemView);
                profileImage = itemView.findViewById(R.id.profileImage);
                thumbNail = itemView.findViewById(R.id.thumbNail);
                notificationDetailLayout = itemView.findViewById(R.id.notificationDetailLayout);
                userName = itemView.findViewById(R.id.userName);
                comment = itemView.findViewById(R.id.txtcomment);
                time = itemView.findViewById(R.id.time);

                applyLayoutDirection(itemView);

                thumbNail.setOnClickListener(v -> {
                    App.preventMultipleClick(thumbNail);
                    if (listNotification.get(getAbsoluteAdapterPosition()).getType().equals("follow")) {
                        Intent profile = new Intent(mContext, OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_ID, listNotification.get(getAbsoluteAdapterPosition()).getUserId());
                        profile.putExtra(Constants.TAG_USER_IMAGE, listNotification.get(getAbsoluteAdapterPosition()).getUserImage());
                        startActivity(profile);
                    } else {
                        // Notification video → MultipleVideo at clicked video (old flows unchanged)
                        Intent intent = new Intent(mContext, MultipleVideoActivity.class);
                        intent.putExtra(Constants.TAG_TYPE, Constants.TAG_VIDEOS);
                        intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAbsoluteAdapterPosition()).getVideoId());
                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                        intent.putExtra(Constants.TAG_POSITION, 1);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                        intent.putExtra(Constants.EXTRA_FROM_NOTIFICATION_VIDEO, true);
                        startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                    }

                });

                profileImage.setOnClickListener(v -> {
                    if (listNotification.get(getAbsoluteAdapterPosition()).getDeleted_status().equals("0")){
                        App.preventMultipleClick(profileImage);
                        otherProfileActivity();
                    }else{
                        opendeleteDialog();
                    }
                });

                userName.setOnClickListener(v -> {
                    if (listNotification.get(getAbsoluteAdapterPosition()).getDeleted_status().equals("0")){
                        App.preventMultipleClick(userName);
                        otherProfileActivity();
                    }else{
                        opendeleteDialog();
                    }

                });

                comment.setOnClickListener(v -> {
                    if (listNotification.get(getAbsoluteAdapterPosition()).getDeleted_status().equals("0")){
                        App.preventMultipleClick(comment);
                        otherProfileActivity();
                    }else{
                        if (listNotification.get(getAbsoluteAdapterPosition()).getType().equals("follow")) {
                            Intent profile = new Intent(mContext, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, listNotification.get(getAbsoluteAdapterPosition()).getUserId());
                            profile.putExtra(Constants.TAG_USER_IMAGE, listNotification.get(getAbsoluteAdapterPosition()).getUserImage());
                            startActivity(profile);
                        } else {
                            // Notification video → MultipleVideo at clicked video (old flows unchanged)
                            Intent intent = new Intent(mContext, MultipleVideoActivity.class);
                            intent.putExtra(Constants.TAG_TYPE, Constants.TAG_VIDEOS);
                            intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAbsoluteAdapterPosition()).getVideoId());
                            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                            intent.putExtra(Constants.TAG_POSITION, 1);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                            intent.putExtra(Constants.EXTRA_FROM_NOTIFICATION_VIDEO, true);
                            startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                        }
                    }

                });


            }

            private void opendeleteDialog() {
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setMessage(getString(R.string.notification_del_acc));
                builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
       /* builder.setNegativeButton(getStringR.string.no_txt), new DialogInterface.OnClickListener() {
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
                    typeface = ResourcesCompat.getFont(getContext(), R.font.font_regular);
                }
                TextView textView = dialog.findViewById(android.R.id.message);
                textView.setTypeface(typeface);

                Button btn1 = dialog.findViewById(android.R.id.button1);
                btn1.setTypeface(typeface);

                Button btn2 = dialog.findViewById(android.R.id.button2);
                btn2.setTypeface(typeface);

            }

            public void otherProfileActivity() {
                Intent profile = new Intent(mContext, OthersProfileActivity.class);
                profile.putExtra(Constants.TAG_USER_ID, listNotification.get(getAbsoluteAdapterPosition()).getUserId());
                profile.putExtra(Constants.TAG_USER_IMAGE, listNotification.get(getAbsoluteAdapterPosition()).getUserImage());
                startActivity(profile);
            }
        }
    }

    private class ChatInboxAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int VIEW_TYPE_ITEM = 0;
        private static final int VIEW_TYPE_ADMIN = 1;

        ChatInboxAdapter() {
            setHasStableIds(true);
        }

        private List<ChatResponse> getFilteredMessages() {
            if (searchQuery == null || searchQuery.isEmpty()) {
                return messageList;
            }
            List<ChatResponse> filtered = new ArrayList<>();
            for (ChatResponse c : messageList) {
                String name = c.getUserName() != null ? c.getUserName().toLowerCase(java.util.Locale.getDefault()) : "";
                String msg = c.getMessage() != null ? c.getMessage().toLowerCase(java.util.Locale.getDefault()) : "";
                if (name.contains(searchQuery) || msg.contains(searchQuery)) {
                    filtered.add(c);
                }
            }
            return filtered;
        }

        @Override
        public long getItemId(int position) {
            List<ChatResponse> list = getFilteredMessages();
            if (position < 0 || position >= list.size()) return RecyclerView.NO_ID;
            return inboxItemKey(list.get(position)).hashCode();
        }

        @Override
        public int getItemViewType(int position) {
            ChatResponse chat = getFilteredMessages().get(position);
            if (chat.getChatType() != null && chat.getChatType().equals(Constants.TAG_ADMIN)) {
                return VIEW_TYPE_ADMIN;
            }
            return VIEW_TYPE_ITEM;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ADMIN) {
                View itemView = LayoutInflater.from(mContext).inflate(R.layout.item_admin_message, parent, false);
                applyLayoutDirection(itemView);
                return new AdminHolder(itemView);
            }
            View itemView = LayoutInflater.from(mContext).inflate(R.layout.item_inbox_chat, parent, false);
            applyLayoutDirection(itemView);
            return new ChatHolder(itemView);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            ChatResponse chat = getFilteredMessages().get(position);
            if (holder instanceof ChatHolder) {
                ChatHolder h = (ChatHolder) holder;
                h.txtName.setText(chat.getUserName());
                h.iconPinned.setVisibility(chat.isPinned() ? View.VISIBLE : View.GONE);
                h.iconMuted.setVisibility(chat.isMuted() ? View.VISIBLE : View.GONE);

                String msgType = chat.getMessageType() != null ? chat.getMessageType() : "";
                if (Constants.TAG_IMAGE.equals(msgType)) {
                    h.iconPhoto.setVisibility(View.VISIBLE);
                    h.iconPhoto.setImageResource(R.drawable.ic_gallery_outline);
                    h.txtMessage.setText(getString(R.string.image));
                } else if (Constants.TAG_VIDEO.equals(msgType)) {
                    h.iconPhoto.setVisibility(View.VISIBLE);
                    h.iconPhoto.setImageResource(R.drawable.ic_chat_attach_videos);
                    h.txtMessage.setText(getString(R.string.video));
                } else if (Constants.TAG_GIF.equals(msgType)) {
                    h.iconPhoto.setVisibility(View.VISIBLE);
                    h.iconPhoto.setImageResource(R.drawable.ic_gallery_outline);
                    h.txtMessage.setText(getString(R.string.gif));
                } else if ("sticker".equals(msgType)) {
                    h.iconPhoto.setVisibility(View.VISIBLE);
                    h.iconPhoto.setImageResource(R.drawable.ic_chat_attach_stickers);
                    h.txtMessage.setText(getString(R.string.stickers));
                } else if (Constants.TAG_AUDIO.equals(msgType)) {
                    h.iconPhoto.setVisibility(View.VISIBLE);
                    h.iconPhoto.setImageResource(R.drawable.ic_inbox_audio);
                    h.txtMessage.setText(getString(R.string.audio));
                } else {
                    h.iconPhoto.setVisibility(View.GONE);
                    h.txtMessage.setText(chat.getMessage());
                }

                boolean hasUnread = chat.getUnreadCount() > 0;
                int timeColor = ContextCompat.getColor(mContext,
                        hasUnread ? R.color.colorPrimary : R.color.grayclr);
                h.txtChatTime.setTextColor(timeColor);
                if (TextUtils.isEmpty(chat.getChatTime())) {
                    h.txtChatTime.setVisibility(View.GONE);
                } else {
                    h.txtChatTime.setVisibility(View.VISIBLE);
                    h.txtChatTime.setText(AppUtils.getTimeAgo(mContext, chat.getChatTime()));
                }

                if (hasUnread) {
                    h.txtUnread.setVisibility(View.VISIBLE);
                    h.txtUnread.setText(String.valueOf(chat.getUnreadCount()));
                } else {
                    h.txtUnread.setVisibility(View.GONE);
                }

              //  h.iconOnline.setVisibility(chat.getOnlineStatus() ? View.VISIBLE : View.GONE);

                Glide.with(mContext)
                        .load(chat.getUserImage())
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(h.profileImage);
            } else if (holder instanceof AdminHolder) {
                AdminHolder h = (AdminHolder) holder;
                h.txtName.setText(chat.getUserName());
                String adminMessage = AdminData.resolveAdminMessage(chat.getMessageId(), chat.getMessage());
                if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE)) {
                    h.txtMessage.setText(getString(R.string.image));
                } else {
                    h.txtMessage.setText(adminMessage);
                }
                if (TextUtils.isEmpty(adminMessage)) {
                    h.txtChatTime.setVisibility(View.INVISIBLE);
                } else {
                    h.txtChatTime.setVisibility(View.VISIBLE);
                    h.txtChatTime.setText(AppUtils.getTimeAgo(mContext, chat.getChatTime()));
                }
                h.adminImage.setImageResource(R.drawable.vlop_admin);
            }
        }

        @Override
        public int getItemCount() {
            return getFilteredMessages().size();
        }

        class ChatHolder extends RecyclerView.ViewHolder {
            RoundedImageView profileImage;
            ImageView iconOnline, iconPhoto, iconPinned, iconMuted;
            TextView txtName, txtMessage, txtChatTime, txtUnread;

            ChatHolder(@NonNull View itemView) {
                super(itemView);
                profileImage = itemView.findViewById(R.id.profileImage);
                iconOnline = itemView.findViewById(R.id.iconOnline);
                iconPhoto = itemView.findViewById(R.id.iconPhoto);
                iconPinned = itemView.findViewById(R.id.iconPinned);
                iconMuted = itemView.findViewById(R.id.iconMuted);
                txtName = itemView.findViewById(R.id.txtName);
                txtMessage = itemView.findViewById(R.id.txtMessage);
                txtChatTime = itemView.findViewById(R.id.txtChatTime);
                txtUnread = itemView.findViewById(R.id.txtUnread);
                itemView.setOnClickListener(v -> openChat(getAbsoluteAdapterPosition(), false));
                itemView.setOnLongClickListener(v -> {
                    int pos = getAbsoluteAdapterPosition();
                    if (pos < 0 || pos >= messageList.size()) return true;
                    showInboxChatOptions(v, messageList.get(pos), pos);
                    return true;
                });
                profileImage.setOnClickListener(v -> {
                    int pos = getAbsoluteAdapterPosition();
                    if (pos < 0 || pos >= messageList.size()) return;
                    ChatResponse selected = messageList.get(pos);
                    if (TextUtils.isEmpty(selected.getUserId())) return;
                    Intent profile = new Intent(mContext, OthersProfileActivity.class);
                    profile.putExtra(Constants.TAG_USER_ID, selected.getUserId());
                    profile.putExtra(Constants.TAG_USER_IMAGE, selected.getUserImage());
                    startActivity(profile);
                });
            }
        }

        class AdminHolder extends RecyclerView.ViewHolder {
            ImageView adminImage;
            TextView txtName, txtMessage, txtChatTime;

            AdminHolder(@NonNull View itemView) {
                super(itemView);
                adminImage = itemView.findViewById(R.id.adminImage);
                txtName = itemView.findViewById(R.id.txtName);
                txtMessage = itemView.findViewById(R.id.txtMessage);
                txtChatTime = itemView.findViewById(R.id.txtChatTime);
                itemView.setOnClickListener(v -> openChat(getAbsoluteAdapterPosition(), true));
            }
        }

        private void openChat(int position, boolean admin) {
            if (position < 0 || position >= messageList.size()) return;
            ChatResponse chat = messageList.get(position);
            Intent chatIntent = new Intent(mContext, ChatActivity.class);
            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            if (admin) {
                chatIntent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
                chatIntent.putExtra(Constants.TAG_PARTNER_NAME, chat.getUserName());
            } else {
                chatIntent.putExtra(Constants.TAG_PARTNER_ID, chat.getUserId());
                chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, chat.getUserImage());
                chatIntent.putExtra(Constants.TAG_PARTNER_NAME, chat.getUserName());
                // Avoid Offline → Active now flash: pass inbox is_online immediately
                chatIntent.putExtra(Constants.TAG_ONLINE_STATUS, chat.getOnlineStatus());
                if (!TextUtils.isEmpty(chat.getChatId())) {
                    chatIntent.putExtra(Constants.TAG_CONVERSATION_ID, chat.getChatId());
                }
            }
            startActivity(chatIntent);
        }
    }

    /**
     * Inbox long-press menu (no Archive): Pin/Unpin, Mute/Unmute, Block, Report, Delete.
     * Mute/pin/block/report use same POST /dm/updatestatus as ChatSettingsActivity.
     */
    private void showInboxChatOptions(@NonNull View anchor, @NonNull ChatResponse chat, int position) {
        if (!isAdded() || mContext == null) return;
        if (TextUtils.isEmpty(chat.getChatId())) {
            Toast.makeText(mContext, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            return;
        }

        View content = LayoutInflater.from(mContext).inflate(R.layout.layout_inbox_chat_options, null, false);
        TextView txtPin = content.findViewById(R.id.txtPin);
        ImageView ivPin = content.findViewById(R.id.ivPin);
        TextView txtMute = content.findViewById(R.id.txtMute);
        TextView txtBlock = content.findViewById(R.id.txtBlock);
        TextView txtReport = content.findViewById(R.id.txtReport);
        View rowPin = content.findViewById(R.id.rowPin);
        View rowMute = content.findViewById(R.id.rowMute);
        View rowBlock = content.findViewById(R.id.rowBlock);
        View rowReport = content.findViewById(R.id.rowReport);
        View rowDelete = content.findViewById(R.id.rowDelete);

        txtPin.setText(chat.isPinned() ? R.string.unpin_comment : R.string.pin_comment);
        ivPin.setImageResource(chat.isPinned() ? R.drawable.video_unpin : R.drawable.ic_comment_pin);
        ivPin.setColorFilter(Color.parseColor("#222222"));
        txtMute.setText(chat.isMuted() ? R.string.unmute_messages : R.string.mute_messages);
        txtBlock.setText(chat.isBlocked() ? R.string.unblock : R.string.block);
        txtReport.setText(chat.isReported() ? R.string.unreported : R.string.report_comment);

        final PopupWindow popup = new PopupWindow(
                content,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(12f);
        popup.setFocusable(true);

        rowPin.setOnClickListener(v -> {
            popup.dismiss();
            updateInboxDmStatus(chat, position, "pin", !chat.isPinned(), null, null);
        });
        rowMute.setOnClickListener(v -> {
            popup.dismiss();
            updateInboxDmStatus(chat, position, "mute", !chat.isMuted(), null, null);
        });
        rowBlock.setOnClickListener(v -> {
            popup.dismiss();
            if (chat.isBlocked()) {
                updateInboxDmStatus(chat, position, "block", false, null, null);
            } else {
                showInboxBlockConfirm(chat, position);
            }
        });
        rowReport.setOnClickListener(v -> {
            popup.dismiss();
            if (chat.isReported()) {
                updateInboxDmStatus(chat, position, "report", false, null, null);
            } else {
                openInboxReportSheet(chat, position);
            }
        });
        rowDelete.setOnClickListener(v -> {
            popup.dismiss();
            confirmDeleteInboxChat(chat, position);
        });

        content.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        int x = loc[0] + (anchor.getWidth() / 2) - (content.getMeasuredWidth() / 2);
        int y = loc[1] + anchor.getHeight() - dpToPx(mContext, 8);
        if (x < dpToPx(mContext, 12)) x = dpToPx(mContext, 12);
        popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y);
    }

    private void showInboxBlockConfirm(@NonNull ChatResponse chat, int position) {
        if (!isAdded() || mContext == null) return;
        Dialog dialog = new Dialog(mContext);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_chat_block_confirm);
        dialog.setCancelable(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.78f),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        String name = !TextUtils.isEmpty(chat.getUserName()) ? chat.getUserName() : getString(R.string.app_name);
        TextView txtMsg = dialog.findViewById(R.id.txtBlockMessage);
        if (txtMsg != null) {
            txtMsg.setText(getString(R.string.dm_block_message, name));
        }
        View btnCancel = dialog.findViewById(R.id.btnBlockCancel);
        View btnConfirm = dialog.findViewById(R.id.btnBlockConfirm);
        if (btnCancel != null) btnCancel.setOnClickListener(v -> dialog.dismiss());
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                dialog.dismiss();
                updateInboxDmStatus(chat, position, "block", true, null, null);
            });
        }
        dialog.show();
    }

    private void openInboxReportSheet(@NonNull ChatResponse chat, int position) {
        if (!isAdded() || mContext == null) return;
        List<Report> reasons = AdminData.userReportList;
        if (reasons == null || reasons.isEmpty()) {
            reasons = AdminData.reportList;
        }
        if (reasons == null || reasons.isEmpty()) {
            Toast.makeText(mContext, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            return;
        }
        View sheetView = LayoutInflater.from(mContext).inflate(R.layout.bottom_sheet_user_report, null);
        BottomSheetDialog sheet = new BottomSheetDialog(mContext, R.style.VideoCommentNewDialog);
        sheet.setContentView(sheetView);
        RecyclerView reportsView = sheetView.findViewById(R.id.reportView);
        reportsView.setLayoutManager(new LinearLayoutManager(mContext));
        final List<Report> finalReasons = reasons;
        reportsView.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_user_report, parent, false);
                return new RecyclerView.ViewHolder(view) { };
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
                Report report = finalReasons.get(pos);
                TextView txt = holder.itemView.findViewById(R.id.txtReport);
                String lang = LocaleManager.getLanguageCode(mContext);
                String label;
                if (lang != null && lang.toLowerCase().startsWith("ar")) {
                    label = !TextUtils.isEmpty(report.getArabic_name())
                            ? report.getArabic_name()
                            : report.getArabic_title();
                } else {
                    label = !TextUtils.isEmpty(report.getName()) ? report.getName() : report.getTitle();
                }
                txt.setText(label != null ? label : "");
                holder.itemView.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    sheet.dismiss();
                    updateInboxDmStatus(chat, position, "report", true, report.getId(), label);
                });
            }

            @Override
            public int getItemCount() {
                return finalReasons.size();
            }
        });
        sheet.show();
    }

    private void confirmDeleteInboxChat(@NonNull ChatResponse chat, int position) {
        if (!isAdded() || mContext == null) return;
        new AlertDialog.Builder(mContext)
                .setMessage(R.string.dm_delete_chat_confirm)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    // Local remove until a dedicated delete-conversation API is provided
                    if (position >= 0 && position < messageList.size()
                            && TextUtils.equals(messageList.get(position).getChatId(), chat.getChatId())) {
                        messageList.remove(position);
                        if (chatAdapter != null) chatAdapter.notifyItemRemoved(position);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Same contract as ChatSettingsActivity: POST /dm/updatestatus */
    private void updateInboxDmStatus(@NonNull ChatResponse chat,
                                     int position,
                                     @NonNull String type,
                                     boolean value,
                                     @Nullable String reportId,
                                     @Nullable String reportText) {
        if (!isAdded() || mContext == null) return;
        if (TextUtils.isEmpty(GetSet.getUserId()) || TextUtils.isEmpty(chat.getChatId())) {
            Toast.makeText(mContext, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(mContext, R.string.no_internet_connection, Toast.LENGTH_SHORT).show();
            return;
        }
        if (apiInterface == null) {
            apiInterface = ApiClient.getClient().create(ApiInterface.class);
        }

        HashMap<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("conversation_id", chat.getChatId());
        body.put("type", type);
        body.put("value", value);
        if ("report".equals(type) && value) {
            if (!TextUtils.isEmpty(reportId)) body.put("report_id", reportId);
            if (!TextUtils.isEmpty(reportText)) body.put("report", reportText);
        }

        apiInterface.dmUpdateStatus(body).enqueue(new Callback<DmUpdateStatusResponse>() {
            @Override
            public void onResponse(@NotNull Call<DmUpdateStatusResponse> call,
                                   @NotNull Response<DmUpdateStatusResponse> response) {
                if (!isAdded()) return;
                DmUpdateStatusResponse res = response.body();
                if (!response.isSuccessful() || res == null || !res.isSuccess()) {
                    String msg = res != null ? res.getMessage() : null;
                    Toast.makeText(mContext,
                            !TextUtils.isEmpty(msg) ? msg : getString(R.string.something_went_wrong),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                switch (type) {
                    case "mute":
                        chat.setMuted(value);
                        break;
                    case "pin":
                        chat.setPinned(value);
                        break;
                    case "block":
                        chat.setBlocked(value);
                        Toast.makeText(mContext,
                                value ? R.string.user_blocked_successfully : R.string.unblocked_successfully,
                                Toast.LENGTH_SHORT).show();
                        break;
                    case "report":
                        chat.setReported(value);
                        Toast.makeText(mContext,
                                value ? R.string.dm_report_success : R.string.dm_unreport_success,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
                if (chatAdapter != null && position >= 0 && position < messageList.size()) {
                    chatAdapter.notifyItemChanged(position);
                }
            }

            @Override
            public void onFailure(@NotNull Call<DmUpdateStatusResponse> call, @NotNull Throwable t) {
                if (!isAdded()) return;
                Timber.e(t, "inbox dmUpdateStatus failed");
                Toast.makeText(mContext, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            }
        });
    }

}