package com.app.alhawanajd.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.R;
import com.app.model.coin_exchange.ExchangesList;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CoinsExchangeAdapter extends RecyclerView.Adapter<CoinsExchangeAdapter.PurchaseViewHolder> {

    public interface CoinExchangeClick {
        void onCoinExchangeClick(ExchangesList exchangesList);
    }

    private final Context context;
    private final String type;
    private final String currencySymbol;
    private List<ExchangesList> exchangeList = new ArrayList<>();
    private CoinExchangeClick coinExchangeClick;
    private int previousPosition = -1;

    public CoinsExchangeAdapter(Context context, String type, String currencySymbol) {
        this.context = context;
        this.type = type != null ? type : "";
        this.currencySymbol = currencySymbol != null ? currencySymbol : "$";
    }

    public void setItems(List<ExchangesList> exchangeList) {
        this.exchangeList = exchangeList != null ? exchangeList : new ArrayList<>();
        previousPosition = -1;
        for (int i = 0; i < this.exchangeList.size(); i++) {
            if (this.exchangeList.get(i) != null && this.exchangeList.get(i).isSelected()) {
                previousPosition = i;
                break;
            }
        }
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(CoinExchangeClick coinExchangeClick) {
        this.coinExchangeClick = coinExchangeClick;
    }

    @NonNull
    @Override
    public PurchaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.item_coins, parent, false);
        return new PurchaseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PurchaseViewHolder holder, int position) {
        ExchangesList data = exchangeList.get(position);
        String coinText;
        if ("game".equals(type)) {
            coinText = data.displayAmount();
        } else {
            // Show package "coins" from coinexchange API
            double coins = data.displayCoins();
            if (coins % 1.0 == 0) {
                coinText = String.valueOf((long) coins);
            } else {
                coinText = String.valueOf(coins);
                if (coinText.endsWith(".0")) {
                    coinText = coinText.substring(0, coinText.length() - 2);
                }
            }
        }
        holder.mTvCoins.setText(coinText);
        holder.txtAmount.setText(context.getString(R.string.coins));

        boolean selected = data.isSelected();
        holder.mCardView.setStrokeWidth(0);
        holder.mCardView.setCardBackgroundColor(android.graphics.Color.TRANSPARENT);
        if (holder.coinItemBg != null) {
            holder.coinItemBg.setAlpha(1f);
            holder.coinItemBg.setBackgroundResource(
                    selected ? R.drawable.bg_exchange_coin_item_selected
                            : R.drawable.bg_exchange_coin_item);
        }
        holder.mTvCoins.setTextColor(0xFFFFFFFF);
        holder.txtAmount.setTextColor(0xFFD6C9D8);
        if (holder.imgCheck != null) {
            holder.imgCheck.setVisibility(selected ? View.VISIBLE : View.GONE);
        }

        holder.mCardView.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) {
                return;
            }
            if (previousPosition != -1 && previousPosition < exchangeList.size()) {
                exchangeList.get(previousPosition).setSelected(false);
                notifyItemChanged(previousPosition);
            }
            previousPosition = adapterPosition;
            data.setSelected(true);
            if (coinExchangeClick != null) {
                coinExchangeClick.onCoinExchangeClick(data);
            }
            notifyItemChanged(adapterPosition);
        });
    }

    @Override
    public int getItemCount() {
        return exchangeList.size();
    }

    public void clearSelection() {
        if (previousPosition != -1 && previousPosition < exchangeList.size()) {
            exchangeList.get(previousPosition).setSelected(false);
        }
        for (ExchangesList item : exchangeList) {
            item.setSelected(false);
        }
        previousPosition = -1;
        notifyDataSetChanged();
    }

    static class PurchaseViewHolder extends RecyclerView.ViewHolder {
        final TextView txtAmount;
        final TextView mTvCoins;
        final MaterialCardView mCardView;
        final View coinItemBg;
        final ImageView imgCoin;
        final ImageView imgCheck;

        PurchaseViewHolder(View parent) {
            super(parent);
            mTvCoins = parent.findViewById(R.id.mTvCoins);
            txtAmount = parent.findViewById(R.id.txt_amount);
            mCardView = parent.findViewById(R.id.mCardView);
            coinItemBg = parent.findViewById(R.id.coinItemBg);
            imgCoin = parent.findViewById(R.id.imgCoin);
            imgCheck = parent.findViewById(R.id.imgCheck);
        }
    }
}
