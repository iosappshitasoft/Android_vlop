package com.app.alhawanajd.home;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.alhawanajd.R;
import com.app.model.UserList;
import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TagUserAdapter extends ArrayAdapter<UserList.Result> {

    private final List<UserList.Result> source = new ArrayList<>();
    private Filter mentionFilter;

    public TagUserAdapter(@NonNull Context context) {
        super(context, 0);
    }

    public void setUsers(@Nullable List<UserList.Result> users) {
        synchronized (source) {
            source.clear();
            if (users != null) {
                source.addAll(users);
            }
        }
        publish(new ArrayList<>(source));
    }

    private void publish(@NonNull List<UserList.Result> users) {
        setNotifyOnChange(false);
        super.clear();
        super.addAll(users);
        if (users.isEmpty()) {
            notifyDataSetInvalidated();
        } else {
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public Filter getFilter() {
        if (mentionFilter == null) {
            mentionFilter = new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    List<UserList.Result> snapshot;
                    synchronized (source) {
                        snapshot = new ArrayList<>(source);
                    }
                    FilterResults results = new FilterResults();
                    results.values = snapshot;
                    results.count = snapshot.size();
                    return results;
                }

                @Override
                @SuppressWarnings("unchecked")
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    List<UserList.Result> list = results.values instanceof List
                            ? (List<UserList.Result>) results.values
                            : Collections.emptyList();
                    publish(list);
                }

                @Override
                public CharSequence convertResultToString(Object resultValue) {
                    // Must be user_name only (no '@'). Tokenizer keeps leading '@'
                    // so "@arun" + "Arunkumars" → "@Arunkumars".
                    if (resultValue instanceof UserList.Result) {
                        String name = ((UserList.Result) resultValue).getUserName();
                        if (TextUtils.isEmpty(name)) {
                            CharSequence u = ((UserList.Result) resultValue).getUsername();
                            name = u != null ? u.toString() : "";
                        }
                        return name != null ? name.trim() : "";
                    }
                    return "";
                }
            };
        }
        return mentionFilter;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_tag_user, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        UserList.Result user = getItem(position);
        if (user != null) {
            String name = user.getName() != null ? user.getName().trim() : "";
            String username = user.getUserName() != null ? user.getUserName().trim() : "";
            holder.name.setText(!TextUtils.isEmpty(name) ? name : username);
            holder.username.setText(username);

            String image = user.getUserImage();
            if (TextUtils.isEmpty(image) || image.trim().endsWith("/img/accounts/")) {
                holder.image.setImageResource(R.drawable.default_profile_image);
            } else {
                Glide.with(getContext())
                        .load(image.trim())
                        .placeholder(R.drawable.default_profile_image)
                        .error(R.drawable.default_profile_image)
                        .into(holder.image);
            }
        }
        return convertView;
    }

    private static class ViewHolder {
        final ShapeableImageView image;
        final TextView name;
        final TextView username;

        ViewHolder(View itemView) {
            image = itemView.findViewById(R.id.tagUserImage);
            name = itemView.findViewById(R.id.tagUserName);
            username = itemView.findViewById(R.id.tagUserUsername);
        }
    }
}
