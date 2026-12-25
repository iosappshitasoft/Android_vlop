package com.app.alhawanajd.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.R;
import com.app.model.purchase_history.Results;
import com.app.utils.AppUtils;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class PurchaseHistoryAdapter extends RecyclerView.Adapter<PurchaseHistoryAdapter.PurchaseViewHolder> {

    public interface OnTransactionItemClick {
        void onItemClick(Results results);
    }

    private final Context context;
    private List<Results> purchaseList = new ArrayList<>();
    private OnTransactionItemClick onItemClickListener;
    private final boolean game;

    public PurchaseHistoryAdapter(Context context, boolean game) {
        this.context = context;
        this.game = game;
    }

    public void setItems(List<Results> purchaseList) {
        this.purchaseList = purchaseList != null ? purchaseList : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnTransactionItemClick onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public PurchaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.item_transaction_history, parent, false);
        return new PurchaseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PurchaseViewHolder holder, int position) {
        Results data = purchaseList.get(position);
        String title = data.getTransactionMessage() != null ? data.getTransactionMessage() : "";
        holder.txtTitle.setText(title);

        boolean coinExchange = data.isCoinExchange();
        if (coinExchange) {
            // coinexchange → show transaction_coins + coin icon (gold)
            int coins = data.getTransactionCoins() != null ? data.getTransactionCoins() : 0;
            holder.txtAmount.setText(String.valueOf(coins));
            holder.txtAmount.setTextColor(Color.parseColor("#FFD52A"));
            if (holder.imgCoinAmount != null) {
                holder.imgCoinAmount.setVisibility(View.VISIBLE);
            }
        } else {
            // other types → show transaction_amount as currency (green / red)
            String amount = data.getTransactionAmount() != null ? data.getTransactionAmount() : "";
            String displayAmount = formatAmount(amount);
            holder.txtAmount.setText(displayAmount);
            boolean isDebit = displayAmount.trim().startsWith("-");
            holder.txtAmount.setTextColor(Color.parseColor(isDebit ? "#FF4545" : "#00D978"));
            if (holder.imgCoinAmount != null) {
                holder.imgCoinAmount.setVisibility(View.GONE);
            }
        }

        boolean isDebit = !coinExchange
                && holder.txtAmount.getText() != null
                && holder.txtAmount.getText().toString().trim().startsWith("-");
        holder.txnIcon.setImageResource(resolveTxnIcon(title, data.getTransactionType(), isDebit));

        holder.txtDate.setText(formatTransactionDate(data.getTransactionOn()));
        holder.cardMainLay.setOnClickListener(v -> {
            if (!game && onItemClickListener != null) {
                onItemClickListener.onItemClick(data);
            }
        });
    }

    private String formatAmount(String amount) {
        if (TextUtils.isEmpty(amount)) return "";
        String trimmed = amount.trim();
        if (trimmed.startsWith("$") || trimmed.startsWith("+") || trimmed.startsWith("-")) {
            return trimmed;
        }
        // Plain number from API → show as $xx.xx
        try {
            double value = Double.parseDouble(trimmed);
            return String.format(Locale.US, "$%.2f", value);
        } catch (Exception e) {
            return "$" + trimmed;
        }
    }

    /**
     * API: 2026-11-23T17:15:00.242+05:30
     * UI:  23 Nov 2026 · 5:15 PM  (same as Rewards screenshot)
     */
    private String formatTransactionDate(String date) {
        if (TextUtils.isEmpty(date)) return "";
        String raw = date.trim();
        if (raw.contains("·") || raw.contains("•")) {
            return raw;
        }

        // Keep wall-clock from offset (+05:30 → 5:15 PM), do not shift by device TZ
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                java.time.OffsetDateTime odt = java.time.OffsetDateTime.parse(raw);
                return odt.format(java.time.format.DateTimeFormatter.ofPattern(
                        "d MMM yyyy · h:mm a", Locale.ENGLISH));
            } catch (Exception ignored) {
            }
            try {
                java.time.ZonedDateTime zdt = java.time.ZonedDateTime.parse(raw);
                return zdt.format(java.time.format.DateTimeFormatter.ofPattern(
                        "d MMM yyyy · h:mm a", Locale.ENGLISH));
            } catch (Exception ignored) {
            }
            try {
                java.time.Instant instant = java.time.Instant.parse(raw);
                return java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy · h:mm a", Locale.ENGLISH)
                        .withZone(java.time.ZoneId.systemDefault())
                        .format(instant);
            } catch (Exception ignored) {
            }
        }

        long millis = parseTransactionMillis(raw);
        if (millis <= 0) return raw;
        SimpleDateFormat out = new SimpleDateFormat("d MMM yyyy · h:mm a", Locale.ENGLISH);
        out.setTimeZone(TimeZone.getDefault());
        return out.format(new Date(millis));
    }

    /** Fallback parse for pre-O / odd patterns. */
    private long parseTransactionMillis(String value) {
        if (TextUtils.isEmpty(value)) return 0;
        String raw = value.trim();

        long viaUtils = AppUtils.utcToMillis(raw);
        if (viaUtils > 0) return viaUtils;

        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                "yyyy-MM-dd'T'HH:mm:ssZ",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"
        };
        for (String pattern : patterns) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                format.setLenient(false);
                Date parsed = format.parse(raw);
                if (parsed != null) return parsed.getTime();
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    private int resolveTxnIcon(String title, String type, boolean isDebit) {
        String t = title != null ? title.toLowerCase(Locale.US) : "";
        String ty = type != null ? type.toLowerCase(Locale.US) : "";
        if (ty.contains("withdraw") || t.contains("withdraw")) {
            return R.drawable.ic_rewards_withdraw;
        }
        if (ty.contains("coinexchange") || t.contains("exchange") || t.contains("converted")) {
            return R.drawable.ic_rewards_exchange_gold;
        }
        if (t.contains("video")) {
            return R.drawable.ic_rewards_play;
        }
        if (isDebit) {
            return R.drawable.ic_rewards_exchange_gold;
        }
        return R.drawable.ic_rewards_gift;
    }

    @Override
    public int getItemCount() {
        return purchaseList.size();
    }

    static class PurchaseViewHolder extends RecyclerView.ViewHolder {
        final TextView txtAmount;
        final TextView txtTitle;
        final TextView txtDate;
        final ImageView txnIcon;
        final ImageView imgCoinAmount;
        final MaterialCardView cardMainLay;

        PurchaseViewHolder(View parent) {
            super(parent);
            txtTitle = parent.findViewById(R.id.title);
            txtDate = parent.findViewById(R.id.txt_date);
            txtAmount = parent.findViewById(R.id.txt_amount);
            txnIcon = parent.findViewById(R.id.txnIcon);
            imgCoinAmount = parent.findViewById(R.id.imgCoinAmount);
            cardMainLay = parent.findViewById(R.id.cardMainLay);
        }
    }
}
