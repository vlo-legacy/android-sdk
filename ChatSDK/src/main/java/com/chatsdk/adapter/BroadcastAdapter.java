package com.chatsdk.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.database.model.Group;

import java.util.List;

public class BroadcastAdapter extends BaseAdapter {
    private List<Group> groups;
    private LayoutInflater inflater;
    private Context context;

    private int mode = MODE_CHOOSE_SINGLE;
    public static final int MODE_CHOOSE_SINGLE = 0;
    public static final int MODE_CHOOSE_MULTI = 1;

    public BroadcastAdapter(Context ctx, List<Group> groups) {
        this.context = ctx;
        this.groups = groups;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public int getCount() {
        return groups.size();
    }

    public Object getItem(int position) {
        return position;
    }

    public long getItemId(int position) {
        return position;
    }

    public Group get(int position) {
        return groups.get(position);
    }

    public void setGroups(List<Group> groups) {
        this.groups = groups;
        notifyDataSetChanged();
    }

    public List<Group> getGroups() {
        return groups;
    }

    @SuppressLint({"ViewHolder", "InflateParams"})
    public View getView(final int position, View convertView, ViewGroup parent) {
        final ViewHolder holder = new ViewHolder();

        final Group group = groups.get(position);
        convertView = inflater.inflate(R.layout.chatsdk_row_favorite_conversations, null);
        holder.tvName = (TextView) convertView.findViewById(R.id.tv_name);
        holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
        convertView.setTag(holder);

        String name = group.getGroupName();
        holder.tvName.setText(name);
        holder.imAvatar.setImageResource(R.drawable.ic_broadcast);
//        Utils.displayAvatarGroup(context, group, holder.imAvatar);

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        ImageView imAvatar;
    }
}
