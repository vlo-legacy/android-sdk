package com.chatsdk.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

import java.util.List;

/**
 * Created by VuVan on 05/04/2016.
 */
public class ChatRoomMemberAdapter extends BaseAdapter {

    private LayoutInflater inflater;
    private Context context;
    private List<AzContact> listMemberRoom;

    public ChatRoomMemberAdapter(Context ctx, List<AzContact> listMemberRoom) {
        this.context = ctx;
        this.listMemberRoom = listMemberRoom;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return listMemberRoom.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setList(AzContact member){
        listMemberRoom.remove(member);
        notifyDataSetChanged();
    }

    @Override
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        final ViewHolder holder = new ViewHolder();
        final AzContact contact = listMemberRoom.get(position);

        convertView = inflater.inflate(R.layout.azstack_row_contact, null);
        holder.tvName = (TextView) convertView.findViewById(R.id.contactName);
        holder.tvStatus = (TextView) convertView.findViewById(R.id.tv_mind);
        holder.tvHeader = (TextView) convertView.findViewById(R.id.tv_header);
        holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
        holder.vContactRow = convertView.findViewById(R.id.v_contact_row);
        convertView.setTag(holder);

        holder.vContactRow.setVisibility(View.VISIBLE);
        holder.tvStatus.setVisibility(View.GONE);
        holder.tvHeader.setVisibility(View.GONE);

        holder.tvName.setText(contact.getName());
        Utils.displayAvatar(context, contact, holder.imAvatar);
        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvStatus;
        TextView tvHeader;
        ImageView imAvatar;
        View vContactRow;
    }
}
