package com.chatsdk.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.chatsdk.R;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

import java.util.List;

/**
 * Created by luannguyen on 11/23/2015.
 */
public class ContactSelectedAdapter extends BaseAdapter {

    private List<AzContact> data;
    private LayoutInflater mLayoutInflater;
    private Context mContext;
    private int selectedPos = -1;

    public ContactSelectedAdapter(Context context, List<AzContact> contacts) {
        mContext = context;
        data = contacts;
        mLayoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public int getSelectedPos() {
        return selectedPos;
    }

    public void setSelectedPos(int selectedPos) {
        this.selectedPos = selectedPos;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = mLayoutInflater.inflate(R.layout.azstack_selected_contact_row, null);
            holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
            holder.imOverlay = (ImageView) convertView.findViewById(R.id.im_overlay);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final AzContact contact = data.get(position);
        Utils.displayAvatar(mContext, contact, holder.imAvatar);
        convertView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((OnSelectedContactClick) (mContext)).onSelectedContactClick(contact.getUserId(), position);
            }
        });

        if (selectedPos == position) {
            holder.imOverlay.setVisibility(View.VISIBLE);
        } else {
            holder.imOverlay.setVisibility(View.GONE);
        }

        return convertView;
    }

    private class ViewHolder {
        ImageView imAvatar;
        ImageView imOverlay;
    }

    public interface OnSelectedContactClick {
        public void onSelectedContactClick(int userId, int selectedPos);
    }
}
