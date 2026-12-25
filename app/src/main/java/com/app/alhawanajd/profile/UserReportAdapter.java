package com.app.alhawanajd.profile;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.R;
import com.app.alhawanajd.App;
import com.app.helper.LocaleManager;
import com.app.model.Report;
import com.app.utils.api.ApiCallback;
import com.app.utils.api.CommonApi;

import java.util.ArrayList;
import java.util.List;

public class UserReportAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final Context context;
    private List<Report> reportList = new ArrayList<>();
    private RecyclerView.ViewHolder viewHolder;
    private ApiCallback apiCallback;
    private String profileId;

    public UserReportAdapter(Context context, List<Report> reportList, String profileId, ApiCallback apiCallback) {
        this.context = context;
        this.reportList = reportList;
        this.profileId = profileId;
        this.apiCallback = apiCallback;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context)
                .inflate(R.layout.item_user_report, parent, false);
        viewHolder = new UserReportAdapter.MyViewHolder(itemView);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        if (position == RecyclerView.NO_POSITION || position >= reportList.size()) return;
        String lang = LocaleManager.getLanguageCode(context);
        Report item = reportList.get(position);
        String label;
        if (lang != null && lang.toLowerCase().startsWith("ar")) {
            label = item.getArabic_name();
            if (label == null || label.trim().isEmpty()) label = item.getArabic_title();
        } else {
            label = item.getName();
            if (label == null || label.trim().isEmpty()) label = item.getTitle();
        }
        ((MyViewHolder) holder).txtReport.setText(label != null ? label : "");
        ((MyViewHolder) holder).itemReportLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(view);
                int index = holder.getAbsoluteAdapterPosition();
                if (index == RecyclerView.NO_POSITION || index >= reportList.size()) return;
                Report report = reportList.get(index);
                // Prefer visible label fields from getUserReportsNew (name/arabic_name)
                String reportText;
                if (lang != null && lang.toLowerCase().startsWith("ar")) {
                    reportText = report.getArabic_name();
                    if (reportText == null || reportText.trim().isEmpty()) {
                        reportText = report.getArabic_title();
                    }
                } else {
                    reportText = report.getName();
                    if (reportText == null || reportText.trim().isEmpty()) {
                        reportText = report.getTitle();
                    }
                }
                if (reportText == null || reportText.trim().isEmpty()) {
                    // Last resort: whatever is shown on the row
                    CharSequence shown = ((MyViewHolder) holder).txtReport.getText();
                    reportText = shown != null ? shown.toString().trim() : "";
                }
                if (reportText.isEmpty()) return;
                CommonApi.reportUser(profileId, reportText.trim(), report.getId(), new ApiCallback() {
                    @Override
                    public void onResponse(Object response) {
                        if (apiCallback != null) apiCallback.onResponse(response);
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        if (apiCallback != null) apiCallback.onFailure(t);
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView txtReport;
        LinearLayout itemReportLay;

        public MyViewHolder(View view) {
            super(view);
            txtReport = view.findViewById(R.id.txtReport);
            itemReportLay = view.findViewById(R.id.itemReportLay);
        }
    }
}