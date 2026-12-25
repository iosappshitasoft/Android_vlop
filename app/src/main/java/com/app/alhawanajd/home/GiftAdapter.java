package com.app.alhawanajd.home;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.app.alhawanajd.LoginActivity;
import com.app.alhawanajd.R;
import com.app.alhawanajd.databinding.ItemGiftsBinding;
import com.app.alhawanajd.databinding.ItemLoadingBinding;
import com.app.db.DBHelper;
import com.app.helper.callback.AdapterItemClickListener;
import com.app.model.GetSet;
import com.app.model.Gift;
import com.app.utils.Constants;
import com.app.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import timber.log.Timber;

public class GiftAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    private final Context context;
    private final List<Gift> giftList;
    private boolean showLoading = false;
    private final AdapterItemClickListener clickListener;
    private final int itemWidth;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public GiftAdapter(Context context, List<Gift> giftList, AdapterItemClickListener clickListener, int itemWidth) {
        Timber.d("GiftAdapter: instance %s", giftList);
        this.context = context;
        this.giftList = giftList;
        this.clickListener = clickListener;
        this.itemWidth = itemWidth;
    }

    public void setSelectedPosition(int position) {
        int previous = selectedPosition;
        selectedPosition = position;
        if (previous != RecyclerView.NO_POSITION) {
            notifyItemChanged(previous);
        }
        if (selectedPosition != RecyclerView.NO_POSITION) {
            notifyItemChanged(selectedPosition);
        }
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    @Override
    public @NotNull RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == VIEW_TYPE_ITEM) {
            ItemGiftsBinding binding = ItemGiftsBinding.inflate(inflater, parent, false);
            return new MyViewHolder(binding);
        } else {
            ItemLoadingBinding loadingBinding = ItemLoadingBinding.inflate(inflater, parent, false);
            return new FooterViewHolder(loadingBinding);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.@NotNull ViewHolder holder, int position) {
        if (holder instanceof MyViewHolder) {
            MyViewHolder myViewHolder = (MyViewHolder) holder;
            if (position >= giftList.size()) return;

            final Gift gift = giftList.get(position);

            ViewGroup.LayoutParams layoutParams = myViewHolder.itemView.getLayoutParams();
            layoutParams.width = itemWidth;
            myViewHolder.itemView.setLayoutParams(layoutParams);

            boolean selected = position == selectedPosition;
            myViewHolder.binding.itemLay.setBackgroundResource(
                    selected ? R.drawable.bg_gift_card_selected : R.drawable.bg_gift_card);
            // Selected: hide price, show Send; scale icon only (layout size stays 54dp)
            myViewHolder.binding.giftPriceLay.setVisibility(selected ? View.GONE : View.VISIBLE);
            myViewHolder.binding.txtSendGft.setVisibility(selected ? View.VISIBLE : View.GONE);
            float iconScale = selected ? 1.18f : 1f;
            myViewHolder.binding.giftImage.setScaleX(iconScale);
            myViewHolder.binding.giftImage.setScaleY(iconScale);

            myViewHolder.binding.selectionBackgroundLay.setVisibility(View.VISIBLE);
            myViewHolder.binding.progressBar.setVisibility(View.VISIBLE);
            myViewHolder.binding.giftImage.setVisibility(View.INVISIBLE);

            if (gift.getGiftIcon() != null && !gift.getGiftIcon().trim().isEmpty()) {
                Glide.with(context)
                        .load(gift.getGiftIcon())
                        .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.ALL)
                                .error(R.drawable.gift_primary)
                                .placeholder(R.drawable.gift_primary))
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                myViewHolder.binding.progressBar.setVisibility(View.GONE);
                                myViewHolder.binding.giftImage.setImageDrawable(context.getDrawable(R.drawable.gift_primary));
                                myViewHolder.binding.giftImage.setVisibility(View.VISIBLE);
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                myViewHolder.binding.progressBar.setVisibility(View.GONE);
                                myViewHolder.binding.giftImage.setVisibility(View.VISIBLE);
                                return false;
                            }
                        })
                        .into(myViewHolder.binding.giftImage);
            } else {
                myViewHolder.binding.progressBar.setVisibility(View.GONE);
                myViewHolder.binding.giftImage.setImageResource(R.drawable.gift_primary);
                myViewHolder.binding.giftImage.setVisibility(View.VISIBLE);
            }
            myViewHolder.binding.txtGiftName.setText(gift.getGiftTitle());
            String premium = GetSet.getPremiumMember();
            boolean isPremium = premium != null && premium.equals(Constants.TAG_TRUE);
            myViewHolder.binding.txtGiftPrice.setText("" + (isPremium ? gift.getGiftGemsPrime() : gift.getGiftGems()));

        } else if (holder instanceof FooterViewHolder) {
            FooterViewHolder footerHolder = (FooterViewHolder) holder;
            footerHolder.binding.progressBar.setIndeterminate(true);
            footerHolder.binding.progressBar.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (showLoading && isPositionFooter(position))
            return VIEW_TYPE_FOOTER;
        return VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        int itemCount = giftList.size();
        if (showLoading)
            itemCount++;
        return itemCount;
    }

    public boolean isPositionFooter(int position) {
        return position == getItemCount() - 1 && showLoading;
    }

    public void showLoading(boolean value) {
        showLoading = value;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private final ItemGiftsBinding binding;

        public MyViewHolder(ItemGiftsBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.itemLay.setOnClickListener(v -> onViewClicked(false));
            binding.txtSendGft.setOnClickListener(v -> onViewClicked(true));
        }

        public void onViewClicked(boolean sendNow) {
            int position = getAbsoluteAdapterPosition();
            if (position == RecyclerView.NO_POSITION || position >= giftList.size()) return;

            if ("skip".equals(Constants.Login_method)) {
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(context).clearDB();
                Intent logout = new Intent(context, LoginActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(logout);
                return;
            }

            setSelectedPosition(position);
            clickListener.onItemClicked(
                    giftList.get(position),
                    position,
                    sendNow ? "gift_send" : Constants.TAG_GIFT);
        }
    }

    public class FooterViewHolder extends RecyclerView.ViewHolder {
        private final ItemLoadingBinding binding;

        public FooterViewHolder(ItemLoadingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
