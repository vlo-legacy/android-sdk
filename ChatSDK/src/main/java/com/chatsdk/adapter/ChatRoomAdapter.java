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
import com.chatsdk.database.model.AzRoom;

import java.util.List;

/**
 * Created by VuVan on 05/04/2016.
 */
public class ChatRoomAdapter extends BaseAdapter {

    private LayoutInflater inflater;
    private Context context;
    private List<AzRoom> listRoom;

    public ChatRoomAdapter(Context ctx, List<AzRoom> listRoom) {
        this.context = ctx;
        this.listRoom = listRoom;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return listRoom.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setUpdateMember(int state, int roomId){
        try {
            for (AzRoom room : listRoom){
                if(room.getRoomId() == roomId){
                    room.setState(state);
                }
            }
            notifyDataSetChanged();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        final ViewHolder holder = new ViewHolder();
        final AzRoom room = listRoom.get(position);
        convertView = inflater.inflate(R.layout.azstack_item_group, null);
        holder.tvName = (TextView) convertView.findViewById(R.id.contactName);
        holder.tvNumMember = (TextView) convertView.findViewById(R.id.tv_num_member);
        holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
        holder.imGroup = (ImageView) convertView.findViewById(R.id.imv_icon_group);
        holder.vContactRow = convertView.findViewById(R.id.v_contact_row);
        convertView.setTag(holder);

        holder.vContactRow.setVisibility(View.VISIBLE);
        holder.imGroup.setVisibility(View.GONE);

        holder.tvNumMember.setText(room.getRoomDescription());
        holder.tvName.setText(room.getRoomName());
//        if(room.getState() == 0) {
//            holder.tvName.setText(room.getRoomName() + "  " + "(" + room.getTotalMember() + ")");
//        }else if(room.getState() == 1){
//            // join room
//            holder.tvName.setText(room.getRoomName() + "  " + "(" + RoomManager.getInstance().getListMembers().size() + ")");
//        }
//        else if(room.getState() == 2){
//            // leave room
//            holder.tvName.setText(room.getRoomName() + "  " + "(" + RoomManager.getInstance().getListMembers().size() + ")");
//        }
//        else if(room.getState() == 3){
//            // leave room response
//            holder.tvName.setText(room.getRoomName() + "  " + "(" + (RoomManager.getInstance().getListMembers().size() - 1) + ")");
//        }

        Utils.displayAvatarRoom(context, room, holder.imAvatar, true);
        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvNumMember;
        ImageView imAvatar;
        ImageView imGroup;
        View vContactRow;
    }
}
