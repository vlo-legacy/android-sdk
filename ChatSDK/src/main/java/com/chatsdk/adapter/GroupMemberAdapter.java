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

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

public class GroupMemberAdapter extends BaseAdapter {
    private List<AzContact> users;
    private LayoutInflater inflater;
    private Context context;
    private int adminId;

    public GroupMemberAdapter(Context ctx, List<AzContact> users, int adminId) {
        this.context = ctx;
        this.users = users;
        this.adminId = adminId;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public int getCount() {
        return users.size();
    }

    public Object getItem(int position) {
        return position;
    }

    public long getItemId(int position) {
        return position;
    }

    public AzContact get(int position) {
        return users.get(position);
    }

    public void remove(int position) {
        users.remove(position);
    }

    public void setUser(List<AzContact> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    public List<AzContact> getUsers() {
        return users;
    }

    @SuppressLint({"ViewHolder", "InflateParams"})
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder holder = new ViewHolder();
        AzContact user = users.get(position);
        if (AzOptions.CODE_TYPE == 0)
            convertView = inflater.inflate(R.layout.azstack_row_group_member, null);
        else if (AzOptions.CODE_TYPE == 1)
            convertView = inflater.inflate(R.layout.emma_row_group_member, null);
        holder.tvName = (TextView) convertView.findViewById(R.id.contactName);
        holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
        holder.imAdmin = convertView.findViewById(R.id.im_admin);
        holder.tvStatus = (TextView) convertView.findViewById(R.id.tv_status);
        convertView.setTag(holder);

        holder.tvName.setText(user.getName());
        if (user.getUserId() == adminId) {
            holder.imAdmin.setVisibility(View.VISIBLE);
        } else {
            holder.imAdmin.setVisibility(View.GONE);
        }
        Utils.displayAvatar(context, user, holder.imAvatar);

        int status = user.getStatus();
        if (user.getUserId() == -1) {
            holder.tvStatus.setVisibility(View.VISIBLE);
            holder.tvStatus.setText(context.getString(R.string.chatsdk_online));
            holder.tvStatus.setTextColor(context.getResources().getColor(R.color.chatsdk_app_color));
        } else {
            if (status != Constant.STATUS_OFFLINE) {
                holder.tvStatus.setVisibility(View.VISIBLE);
                holder.tvStatus.setText(context.getString(R.string.chatsdk_online));
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.chatsdk_app_color));
            } else {
                long lastVisitDate = user.getLastVisitDate();
                if (lastVisitDate == 0) {
                } else {
                    holder.tvStatus.setVisibility(View.VISIBLE);
                    String strStatus = Utils.getTimeString(lastVisitDate, context);
                    holder.tvStatus.setText(context.getString(R.string.chatsdk_last_online) + " " + strStatus);
                }
            }
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        ImageView imAvatar;
        View imAdmin;
        TextView tvStatus;
    }
}
