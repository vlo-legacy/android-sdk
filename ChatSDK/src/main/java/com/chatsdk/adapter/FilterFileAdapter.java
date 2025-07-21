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
import com.chatsdk.common.Common;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

import java.util.List;

public class FilterFileAdapter extends BaseAdapter {

    private Context mContext;
    private LayoutInflater mInflater;
    private List<AzContact> contacts;
    private List<String> datas;
    private int mode;
    private FilterFileAdapterListener listener;
    private int currentPosMemberSelected = 0, currentPosChatSelected = 0, currentPosTypeFileSelected = 0;

    public FilterFileAdapter(Context context, List<AzContact> contacts, List<String> datas, int mode, FilterFileAdapterListener listener, int currentPosMemberSelected, int currentPosChatSelected, int currentPosTypeFileSelected) {
        mContext = context;
        mInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.contacts = contacts;
        this.datas = datas;
        this.mode = mode;
        this.listener = listener;
        this.currentPosMemberSelected = currentPosMemberSelected;
        this.currentPosChatSelected = currentPosChatSelected;
        this.currentPosTypeFileSelected = currentPosTypeFileSelected;
    }

    @Override
    public int getCount() {
        if (mode == 0)
            return datas.size();
        else if (mode == 1)
            return contacts.size();
        else
            return datas.size();
    }

    @Override
    public Object getItem(int position) {
        if (mode == 0) {
            return datas.get(position);
        } else if (mode == 1) {
            return contacts.get(position);
        } else {
            return datas.get(position);
        }
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setContacts(List<AzContact> contacts) {
        this.contacts = contacts;
        notifyDataSetChanged();
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(final int position, View convertView, ViewGroup viewGroup) {
        final ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = mInflater.inflate(R.layout.azstack_row_file_filter, null);
            holder.tvName = (TextView) convertView.findViewById(R.id.tv_name);
            holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
            holder.imIconChat = (ImageView) convertView.findViewById(R.id.im_icon_chat);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (mode == 0) {
            if (position == 0) {
                holder.imIconChat.setImageResource(R.drawable.emma_ic_row_filter_all_chat);
            } else {
                holder.imIconChat.setImageResource(R.drawable.emma_ic_row_filter_chat);
            }
            holder.imIconChat.setVisibility(View.VISIBLE);
            holder.imAvatar.setVisibility(View.GONE);
            holder.tvName.setText(datas.get(position));

            if (position == 0) {
//                holder.tvName.setTypeface(null, Typeface.BOLD);
                holder.tvName.setText(R.string.chatsdk_view_from_all_chats);
//                holder.tvName.setTextSize(13);
                holder.tvName.setTextColor(mContext.getResources().getColor(R.color.chatsdk_app_color));
            } else {
//                holder.tvName.setTextSize(16);
//                holder.tvName.setTypeface(null, Typeface.NORMAL);
                holder.tvName.setTextColor(mContext.getResources().getColor(R.color.chatsdk_text_color));
            }

            convertView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    listener.onConversationClick(holder.tvName.getText().toString(), position);
                }
            });
        } else if (mode == 1) {
            AzContact contact = contacts.get(position);
            holder.tvName.setText(contact.getName());
            Utils.displayAvatar(mContext, contact, holder.imAvatar);

            if (position == 0) {
                holder.imIconChat.setImageResource(R.drawable.emma_ic_row_filter_all_member);
                holder.imIconChat.setVisibility(View.VISIBLE);
                holder.imAvatar.setVisibility(View.GONE);
//                holder.tvName.setTextSize(13);
//                holder.tvName.setTypeface(null, Typeface.BOLD);
                holder.tvName.setText(R.string.chatsdk_view_from_all_members);
                holder.tvName.setTextColor(mContext.getResources().getColor(R.color.chatsdk_app_color));
            } else {
                holder.imIconChat.setVisibility(View.GONE);
                holder.imAvatar.setVisibility(View.VISIBLE);
//                holder.tvName.setTextSize(16);
//                holder.tvName.setTypeface(null, Typeface.NORMAL);
                holder.tvName.setTextColor(mContext.getResources().getColor(R.color.chatsdk_text_color));
            }

            convertView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    listener.onMemberClick(holder.tvName.getText().toString(), position);
                }
            });
        } else if (mode == 2) {
            holder.imIconChat.setVisibility(View.VISIBLE);
            if (position == 0)
                holder.imIconChat.setImageResource(R.drawable.azstack_filter_all_file);
            else if (position == 1)
                holder.imIconChat.setImageResource(R.drawable.azstack_filter_audio);
            else if (position == 2)
                holder.imIconChat.setImageResource(R.drawable.azstack_filter_image);
            else if (position == 3)
                holder.imIconChat.setImageResource(R.drawable.azstack_filter_file);
            holder.imAvatar.setVisibility(View.GONE);
            holder.tvName.setText(datas.get(position));

            if (position == 0) {
//                holder.tvName.setTextSize(13);
//                holder.tvName.setTypeface(null, Typeface.BOLD);
                holder.tvName.setTextColor(mContext.getResources().getColor(R.color.chatsdk_app_color));
            } else {
//                holder.tvName.setTextSize(16);
//                holder.tvName.setTypeface(null, Typeface.NORMAL);
                holder.tvName.setTextColor(mContext.getResources().getColor(R.color.chatsdk_text_color));
            }

            convertView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String text = holder.tvName.getText().toString();
                    if (mode == 0) {
                        if (position == 0)
                            text = Common.context.getString(R.string.chatsdk_all_chat);
                    } else if (mode == 1) {
                        if (position == 0)
                            text = Common.context.getString(R.string.chatsdk_all_member);
                    }
                    listener.onFileTypeClick(text, position);
                }
            });
        }

        return convertView;
    }

    private class ViewHolder {
        TextView tvName;
        ImageView imAvatar, imIconChat;
    }


    public interface FilterFileAdapterListener {
        public void onMemberClick(String text, int position);

        public void onConversationClick(String text, int position);

        public void onFileTypeClick(String text, int position);
    }
}
