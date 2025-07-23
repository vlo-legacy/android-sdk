package com.chatsdk.adapter;

import java.util.List;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Group;

public class GroupAdapter extends BaseAdapter {
    private List<Group> groups;
    private LayoutInflater inflater;
    private Context context;

    private int mode = MODE_CHOOSE_SINGLE;
    public static final int MODE_CHOOSE_SINGLE = 0;
    public static final int MODE_CHOOSE_MULTI = 1;

    public GroupAdapter(Context ctx, List<Group> groups, int mode) {
        this.context = ctx;
        this.groups = groups;
        this.mode = mode;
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
        convertView = inflater.inflate(R.layout.chatsdk_item_group, null);
        holder.tvName = (TextView) convertView.findViewById(R.id.contactName);
        holder.tvNumMember = (TextView) convertView.findViewById(R.id.tv_num_member);
        holder.tvIconChannel = (TextView) convertView.findViewById(R.id.tv_icon_channel);
        holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
        holder.vContactRow = convertView.findViewById(R.id.v_contact_row);
        convertView.setTag(holder);

        String name = group.getGroupName();
        holder.vContactRow.setVisibility(View.VISIBLE);
        holder.tvName.setText(name);
        if (group.getNumMember() > 1)
            holder.tvNumMember.setText(group.getNumMember() + " " + context.getString(R.string.chatsdk_members));
        else
            holder.tvNumMember.setText(group.getNumMember() + " " + context.getString(R.string.chatsdk_member));

        if(mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT){
            holder.tvIconChannel.setVisibility(convertView.VISIBLE);
            holder.imAvatar.setVisibility(convertView.GONE);
        }else if(mode == ContactAdapter.MODE_CHOOSE_MULTI) {
            holder.tvIconChannel.setVisibility(convertView.GONE);
            holder.imAvatar.setVisibility(convertView.VISIBLE);
            Utils.displayAvatarGroup(context, group, holder.imAvatar);
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvNumMember;
        TextView tvIconChannel;
        ImageView imAvatar;
        View vContactRow;
    }
}
