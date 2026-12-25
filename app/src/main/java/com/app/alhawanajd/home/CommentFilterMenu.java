package com.app.alhawanajd.home;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupWindow;

import com.app.alhawanajd.R;

public final class CommentFilterMenu {

    public static final String SORT_TOP = "top";
    public static final String SORT_NEWEST = "newest";
    public static final String SORT_FROM_CREATOR = "from_creator";

    public interface OnSortSelectedListener {
        void onSortSelected(String sort);
    }

    private CommentFilterMenu() {
    }

    public static void bind(Context context, View sheetView, String currentSort,
                            OnSortSelectedListener listener) {
        if (context == null || sheetView == null) return;
        View anchor = sheetView.findViewById(R.id.btnCommentFilter);
        if (anchor == null) return;
        final int[] selected = {rowIdForSort(currentSort)};
        anchor.setOnClickListener(v -> show(context, anchor, selected, listener));
    }

    /** @deprecated use {@link #bind(Context, View, String, OnSortSelectedListener)} */
    public static void bind(Context context, View sheetView) {
        bind(context, sheetView, SORT_TOP, null);
    }

    private static void show(Context context, View anchor, int[] selected,
                             OnSortSelectedListener listener) {
        View content = LayoutInflater.from(context).inflate(R.layout.popup_comment_filter, null, false);
        PopupWindow popup = new PopupWindow(content,
                (int) (220f * context.getResources().getDisplayMetrics().density),
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(12f * context.getResources().getDisplayMetrics().density);
        bindRow(content, popup, selected, R.id.rowCommentFilterTop, SORT_TOP, listener);
        bindRow(content, popup, selected, R.id.rowCommentFilterNewest, SORT_NEWEST, listener);
        bindRow(content, popup, selected, R.id.rowCommentFilterCreator, SORT_FROM_CREATOR, listener);
        updateChecks(content, selected[0]);
        popup.showAsDropDown(anchor, 0, (int) (6f * context.getResources().getDisplayMetrics().density));
    }

    private static void bindRow(View content, PopupWindow popup, int[] selected, int rowId,
                                String sortKey, OnSortSelectedListener listener) {
        View row = content.findViewById(rowId);
        if (row == null) return;
        row.setOnClickListener(v -> {
            selected[0] = rowId;
            updateChecks(content, selected[0]);
            popup.dismiss();
            if (listener != null) {
                listener.onSortSelected(sortKey);
            }
        });
    }

    private static int rowIdForSort(String sort) {
        if (SORT_NEWEST.equals(sort)) return R.id.rowCommentFilterNewest;
        if (SORT_FROM_CREATOR.equals(sort)) return R.id.rowCommentFilterCreator;
        return R.id.rowCommentFilterTop;
    }

    private static void updateChecks(View content, int selectedRowId) {
        setCheck(content, R.id.imgCommentFilterTop, selectedRowId == R.id.rowCommentFilterTop);
        setCheck(content, R.id.imgCommentFilterNewest, selectedRowId == R.id.rowCommentFilterNewest);
        setCheck(content, R.id.imgCommentFilterCreator, selectedRowId == R.id.rowCommentFilterCreator);
    }

    private static void setCheck(View content, int checkId, boolean visible) {
        ImageView check = content.findViewById(checkId);
        if (check != null) {
            check.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }
}
